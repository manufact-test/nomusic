import {vendorPlayerModuleId} from "./vendor-player-module.mjs";
import { createNativeResourceAdapter } from "../w22/native-resource-adapter.mjs";
import { createCurrentSourceRefresh } from "../w60/current-source-refresh.mjs";
import { createLiveMediaProviderHook } from "./live-media-provider-hook.mjs";
import { createTransientSourceRecovery } from "./transient-source-recovery.mjs";
import { createDeferredTrackRecovery } from "./deferred-track-recovery.mjs";
import { createRouteSourceReloadCoordinator } from "./route-source-reload-coordinator.mjs";

// Runs inside Yandex's already running renderer. The Electron main process
// handles the localhost connection; this view never fetches localhost itself.
(() => {
  "use strict";
  if (window.__celikomBridgeNativeDrain) return;
  const approved = new Set([
    "https://desktop.app.music.yandex.net",
    "https://music.yandex.ru",
    "https://next.music.yandex.ru",
    "https://music.yandex.com"
  ]);
  const nativeScheme = window.location.protocol.replace(/[^a-z]/gi, "").toLowerCase();
  if (!approved.has(window.location.origin) &&
      !(nativeScheme === "musicapplication" &&
        window.location.hostname.toLowerCase() === "desktop")) return;

  let apiOrigin = "", stopped = false, attached = false, stateSeen = false;
  let lastNativeState = null;
  let stateTransitionGeneration = 0;
  // W175: after native attach/enable, revalidate only the exact current
  // PLAYING/PAUSED entity once after Yandex has settled its cached source.
  let initialCurrentSourceCheck = null;
  // W178: a newly selected current entity may have its original source cached
  // without a post-attach getFileInfo call. Never inspect prefetched tracks.
  let currentCatchup = null;
  let networkRecoveryPending = false;
  let routeRecoveryEpoch = 0;
  // Read-only witness for the owner's VPN→Next unexpectedly-paused report.
  // No automatic Play: a real manual pause is indistinguishable without
  // an authenticated vendor Next-intent event.
  let lastPreRoutePlayingTrackId = "";
  let routeGraceUntil = 0, routePausedReportedId = "";
  let lastCurrentTrackRevalidationEpoch = 0;
  let pendingCount = 0, sequence = 0, lastReported = "";
  const queued = [], pending = new Map();
  const MAX_QUEUE = 24;
  const diagnosticQueue = [];
  function report(code, trackId = null) {
    if (!/^[A-Z_]{3,48}$/.test(code)) return;
    const id = typeof trackId === "string" && /^[1-9][0-9]{0,17}$/.test(trackId)
      ? trackId : null;
    diagnosticQueue.push([code, id]);
    if (diagnosticQueue.length > 256) diagnosticQueue.shift();
  }
  window.__celikomBridgeNativeDrainDiagnostics = () => diagnosticQueue.splice(0, 48);
  // W50: stop the diagnostic 32-byte GET. W45 CORS is already proven live.
  // All future signed-audio network requests can now be attributed by a
  // passive Network observer to Yandex's own media pipeline or preloading.
  // Do not copy blockedURIs (which can contain signed audio URLs) to logs.
  if (typeof document !== "undefined" && document?.addEventListener) {
    document.addEventListener("securitypolicyviolation", event => {
      if (!apiOrigin || typeof event?.blockedURI !== "string") return;
      try {
        if (new URL(event.blockedURI).origin === apiOrigin)
          report("AUDIO_CSP_BLOCKED");
      } catch {}
    }, true);
  }

  // Only report observable media DOM events. WebAudio-only playback is explicitly
  // marked as unobserved in the exported diagnostics.
  if (typeof document !== "undefined" && document?.addEventListener) {
    for (const name of ["play", "pause", "playing", "error", "waiting",
                        "stalled", "seeking", "seeked", "ended"]) {
      document.addEventListener(name, event => {
        if (event?.target?.tagName === "AUDIO")
          report("MEDIA_" + name.toUpperCase());
      }, true);
    }
  }
  // Resource Timing may not disclose HTTP status on cross-origin media.
  // Never record the name, full URL, query string, response headers or tokens.
  if (typeof PerformanceObserver !== "undefined") {
    try {
      const observer = new PerformanceObserver(list => {
        for (const entry of list.getEntries()) {
          if (!apiOrigin || typeof entry.name !== "string") continue;
          try {
            const url = new URL(entry.name);
            if (url.origin !== apiOrigin ||
                (!url.pathname.startsWith("/api/v1/audio/") ||
                 !/^[A-Za-z0-9_-]{1,128}$/.test(url.pathname.slice(14)))) continue;
            // A PerformanceObserver entry may be OUR own independent 32-byte
            // probe, not a request made by Yandex's audio decoder. It must
            // never be counted as evidence the real player fetched or played.
            // No CELIKOM diagnostic fetch exists in W50. Still not proof
            // of audible playback: it can be native preloading.
            report("PLAYER_AUDIO_RESOURCE_TIMING_SEEN");
          } catch {}
        }
      });
      observer.observe({ type: "resource", buffered: false });
      window.addEventListener("beforeunload", () => observer.disconnect(), { once: true });
    } catch {}
  }

  let sourceRecovery = null, deferredRecovery = null;
  const adapter = createNativeResourceAdapter({
    onEvent: (code, id) => {
      report(code, id);
      // Completion supersedes only an older lookup miss, never an independent
      // expired/source-left recovery. Identity does not depend on Playing/Loading.
      if (code === "SOURCE_ACTIVE_REPLACEMENT" || code === "SOURCE_ORIGINAL") {
        deferredRecovery?.cancel(id);
        if (sourceRecovery?.completeLookup(id)) {
          if (deferredSourceTrack === id) deferredSourceTrack = null;
          if (deferredSourceFailedTrack === id) deferredSourceFailedTrack = null;
        }
      }
      if (code === "RESOLVE_TRANSIENT" || code === "RESOLVE_TIMEOUT") {
        // A current already-mapped decoder is not a failed prefetch. Its
        // transient bridge timeout must not queue a delayed QUALITY_CHANGE.
        // Existing 403/source-left recovery still has its own explicit path.
        if (adapter.hasMappedTrack(id) &&
            playerSourceRefresh.currentTrackId() === id) {
          report("NATIVE_ROUTE_CURRENT_SOURCE_UNCONFIRMED_HELD", id);
          return;
        }
        deferredRecovery?.record(id);
        deferredRecovery?.check();
      }
    },
    currentEntityId: () => playerSourceRefresh.currentEntityTrackId(),
    selectionBudgetMs: 4500,
    allowedOrigin: () => apiOrigin,
    resolve: (trackId, signal, opts = {}) => new Promise(resolve => {
      if (stopped || signal.aborted || pending.size >= MAX_QUEUE) {
        resolve(null); return;
      }
      const requestId = String(++sequence);
      const finish = result => {
        if (!pending.has(requestId)) return;
        pending.delete(requestId);
        signal.removeEventListener("abort", abort);
        resolve(result);
      };
      const abort = () => { report("RESOLVE_ABORTED", trackId); finish(null); };
      pending.set(requestId, { finish, trackId });
      signal.addEventListener("abort", abort, { once: true });
      queued.push({ requestId, trackId, recovery: opts.background === true, deadlineAt: opts.deadlineAt });
      report("RESOLVE_QUEUED", trackId);
    })
  });

  window.__celikomBridgeNativeDrain = (capacity = 6) => {
    if (stopped) return [];
    const items = [];
    const limit = Number.isSafeInteger(capacity) ? Math.max(0, Math.min(6, capacity)) : 6;
    while (queued.length > 0 && items.length < limit) {
      const candidate = queued.shift();
      if (pending.has(candidate.requestId)) {
        report("RESOLVE_DEQUEUED", candidate.trackId);
        items.push(candidate);
      }
    }
    return items;
  };
  window.__celikomBridgeNativeReceive = (requestId, grant) => {
    if (stopped || typeof requestId !== "string") return;
    const job = pending.get(requestId);
    if (job) {
      report("RESOLVE_REPLY_RECEIVED", job.trackId);
      job.finish(grant ?? null);
    }
  };
  const playerSourceRefresh = createCurrentSourceRefresh({onEvent: report});
  const liveMediaProviderHook = createLiveMediaProviderHook({onEvent: (code,id) => {
    report(code,id);
    if (code === "SOURCE_HANDOFF_IDENTITY_BLOCKED") {
      adapter.forgetMappedTrack(id);
      identityJob = {id,sourceId:"",generation:stateTransitionGeneration,pending:false,failed:true};
    }
  }});
  let expiredSourceTrack = null, expiredSourceFailedTrack = null;
  let identityJob = null, identityCandidate = null;
  let deferredSourceTrack = null, deferredSourceFailedTrack = null;
  let lastExpiredAttemptTrack = null, lastExpiredAttemptAt = 0;
  let lastUnfetchedAttemptTrack = null, lastUnfetchedAttemptAt = 0;
  let lastSourceLeftAttemptTrack = null, lastSourceLeftAttemptAt = 0;
  const routeSourceReload = createRouteSourceReloadCoordinator({
    currentTrackId: () => playerSourceRefresh.currentTrackId(),
    epoch: () => routeRecoveryEpoch,
    reload: id => playerSourceRefresh.request(id),
    onRestored: id => {
      deferredRecovery?.cancel(id);
      sourceRecovery?.cancelTrack(id);
      if (deferredSourceTrack === id || deferredSourceFailedTrack === id) {
        deferredSourceTrack = null;
        deferredSourceFailedTrack = null;
      }
      if (expiredSourceTrack === id || expiredSourceFailedTrack === id) {
        expiredSourceTrack = null;
        expiredSourceFailedTrack = null;
      }
    }
  });
  // Only an approved, CURRENT song may request one bounded source refresh
  // when main-process CDP saw mapping but no GET to CELIKOM's media URL.
  // This is NOT used as proof that the new audio actually became audible.
  window.__celikomBridgeNativeRefreshUnfetched = trackId => {
    if (typeof trackId !== "string" || !/^[1-9][0-9]{0,23}$/.test(trackId) ||
        playerSourceRefresh.currentTrackId() !== trackId ||
        !adapter.enabled || adapter.hasPendingSelection(trackId) || !attached || stopped || networkRecoveryPending ||
        !playerSourceRefresh.attached) return false;
    const now = Date.now();
    if (lastUnfetchedAttemptTrack === trackId &&
        now - lastUnfetchedAttemptAt < 120000) return false;
    lastUnfetchedAttemptTrack = trackId;
    lastUnfetchedAttemptAt = now;
    report("SOURCE_UNFETCHED_CURRENT_REFRESH", trackId);
    void playerSourceRefresh.request(trackId).then(
      ok => report(ok ? "SOURCE_UNFETCHED_CURRENT_REFRESH_OK" :
        "SOURCE_UNFETCHED_CURRENT_REFRESH_DEFERRED", trackId),
      () => report("SOURCE_UNFETCHED_CURRENT_REFRESH_DEFERRED", trackId));
    return true;
  };
  sourceRecovery = createTransientSourceRecovery({
    prime: async id => {
      if (routeSourceReload.wasRestored(id)) return "already-restored";
      const granted = await adapter.prime(id);
      if (routeSourceReload.wasRestored(id)) return "already-restored";
      // A definitive no-version response is not a failed recovery. Only
      // terminate deferred recovery (not a previously mapped expired source).
      return granted ? true : deferredSourceTrack === id &&
        adapter.hasConfirmedOriginal(id) ? "original" : false;
    },
    reload: id => routeSourceReload.request(id),
    currentTrackId: () => playerSourceRefresh.currentEntityTrackId(),
    ready: id => !networkRecoveryPending && !adapter.hasPendingSelection(id) &&
      playerSourceRefresh.currentTrackId() === id,
    active: () => !stopped && attached && adapter.enabled && playerSourceRefresh.attached,
    onEvent: (code, id) => {
      report(code, id);
      if (code === "SOURCE_RECOVERY_RELOAD_OK" ||
          code === "SOURCE_RECOVERY_DECODER_ALREADY_PLAYING" ||
          code === "SOURCE_RECOVERY_ALREADY_RESTORED") {
        if (expiredSourceTrack === id) {
          expiredSourceTrack = null;
          expiredSourceFailedTrack = null;
        }
        if (deferredSourceTrack === id) {
          deferredSourceTrack = null;
          deferredSourceFailedTrack = null;
        }
      }
      if (code === "SOURCE_RECOVERY_ORIGINAL" || code === "SOURCE_RECOVERY_NO_LONGER_CURRENT") {
        if (deferredSourceTrack === id) deferredSourceTrack = null;
        if (deferredSourceFailedTrack === id) deferredSourceFailedTrack = null;
        if (expiredSourceTrack === id) expiredSourceTrack = null;
        if (expiredSourceFailedTrack === id) expiredSourceFailedTrack = null;
      }
      if (code === "SOURCE_RECOVERY_EXHAUSTED" || code === "SOURCE_RECOVERY_WAIT_EXHAUSTED") {
        if (expiredSourceTrack === id) {
          expiredSourceFailedTrack = id;
          expiredSourceTrack = null;
        }
        if (deferredSourceTrack === id) {
          deferredSourceFailedTrack = id;
          deferredSourceTrack = null;
        }
      }
    }
  });
  // W99: if a previously verified current CELIKOM decoder unexpectedly
  // switches to Yandex's original source while still playing, reuse the
  // existing bounded recovery path. Exact current-track + live entitlement
  // are rechecked; original songs that were never mapped are never touched.
  window.__celikomBridgeNativeRecoverSourceLeft = trackId => {
    if (typeof trackId !== "string" || !/^[1-9][0-9]{0,23}$/.test(trackId) ||
        playerSourceRefresh.currentTrackId() !== trackId ||
        !attached || stopped || !playerSourceRefresh.attached) return false;
    // The main-process CDP witness calls this only after a previously verified
    // current CELIKOM decoder has switched away from its signed source. Drop
    // the stale mapping before checking the enabled state: a simultaneous
    // VPN/entitlement transition must not reload an original decoder again.
    adapter.forgetMappedTrack(trackId);
    if (!adapter.enabled) {
      report("SOURCE_LEFT_CURRENT_ALREADY_ORIGINAL", trackId);
      return false;
    }
    const now = Date.now();
    if (lastSourceLeftAttemptTrack === trackId &&
        now - lastSourceLeftAttemptAt < 15000) return false;
    routeSourceReload.invalidate(trackId);
    if (!sourceRecovery.schedule(trackId, "source-left")) return false;
    lastSourceLeftAttemptTrack = trackId;
    lastSourceLeftAttemptAt = now;
    report("SOURCE_LEFT_CURRENT_RECOVERY_SCHEDULED", trackId);
    return true;
  };
  deferredRecovery = createDeferredTrackRecovery({
    currentTrackId: () => playerSourceRefresh.currentTrackId(),
    active: () => !stopped && attached && playerSourceRefresh.attached &&
      (adapter.enabled || networkRecoveryPending),
    canSchedule: () => !networkRecoveryPending && adapter.enabled &&
      !adapter.hasPendingSelection(playerSourceRefresh.currentTrackId()),
    schedule: id => sourceRecovery.schedule(id, "lookup"),
    onEvent: (code, id) => {
      report(code, id);
      if (code === "SOURCE_DEFERRED_PROMOTED") {
        deferredSourceTrack = id;
        deferredSourceFailedTrack = null;
      }
    }
  });
  function checkCurrentSourceOwnership() {
    if (stopped || !attached || !adapter.enabled || networkRecoveryPending) return;
    const witness = playerSourceRefresh.sourceOwnership(data => adapter.identifyMappedSource(data));
    if (!witness) {
      const current = playerSourceRefresh.currentEntityTrackId();
      const original = identityJob && playerSourceRefresh.sourceOwnership(data => {
        const value = data?.trackId;
        return typeof value === "number" && Number.isSafeInteger(value) ? String(value) :
          typeof value === "string" && /^[1-9][0-9]{0,23}$/.test(value) ? value : "";
      });
      if (identityCandidate && current && current !== identityCandidate.id) identityCandidate = null;
      if (identityJob && (current && current !== identityJob.id ||
          original && original.id === original.sourceId)) identityJob = null;
      return;
    }
    if (witness.id === witness.sourceId) {
      if (identityJob?.id === witness.id) report("CURRENT_SOURCE_IDENTITY_REPAIRED", witness.id);
      identityJob = null; identityCandidate = null; return;
    }
    const {id, sourceId} = witness;
    if (adapter.hasPendingSelection(id)) return;
    if (witness.kind === "audio") {
      if (!identityCandidate || identityCandidate.id !== id || identityCandidate.sourceId !== sourceId)
        identityCandidate = {id,sourceId,since:Date.now()};
      // Allow the native queue/crossfade handoff to settle. Only a stable,
      // matching assigned+current audio URL may trigger this correction.
      if (Date.now() - identityCandidate.since < 600) return;
    }
    const generation = stateTransitionGeneration;
    if (identityJob?.id === id && identityJob.sourceId === sourceId &&
        identityJob.generation === generation) return;
    const job = identityJob = {id,sourceId,generation,pending:true,failed:false};
    report("CURRENT_SOURCE_IDENTITY_MISMATCH", id);
    report("CURRENT_SOURCE_IDENTITY_OBSERVED", sourceId);
    const live = () => identityJob === job && !stopped && adapter.enabled &&
      !networkRecoveryPending && generation === stateTransitionGeneration &&
      playerSourceRefresh.currentTrackId() === id;
    void (async () => {
      for (let attempt = 0; attempt < 2 && live(); attempt++) {
        adapter.forgetMappedTrack(id);
        const found = await adapter.revalidate(id);
        if (!live()) return;
        const fresh = playerSourceRefresh.sourceOwnership(data => adapter.identifyMappedSource(data));
        if (!fresh || fresh.id !== id || fresh.sourceId === id) return;
        if (adapter.hasPendingSelection(id)) { if (identityJob === job) identityJob = null; return; }
        // A known foreign A stream must not remain B's source just because
        // the CELIKOM grant is temporarily unavailable. The ordinary native
        // selection still waits its bounded VPN budget and can return genuine B.
        if (!found && !adapter.hasConfirmedOriginal(id))
          report("CURRENT_SOURCE_IDENTITY_NATIVE_FALLBACK", id);
        routeSourceReload.invalidate(id);
        const ok = await routeSourceReload.request(id);
        if (!live()) return;
        const after = playerSourceRefresh.sourceOwnership(data => adapter.identifyMappedSource(data));
        if (ok && (!after || after.id === id && after.sourceId === id)) {
          report("CURRENT_SOURCE_IDENTITY_REPAIRED", id);
          if (identityJob === job) identityJob = null;
          return;
        }
      }
      if (live()) { job.failed = true; report("CURRENT_SOURCE_IDENTITY_REPAIR_FAILED", id); }
    })().catch(() => {
      if (live()) { job.failed = true; report("CURRENT_SOURCE_IDENTITY_REPAIR_FAILED", id); }
    }).finally(() => { job.pending = false; });
  }
  function checkInitialCurrentSource() {
    const check = initialCurrentSourceCheck;
    if (!check || stopped || !attached || !adapter.enabled ||
        networkRecoveryPending || !playerSourceRefresh.attached ||
        Date.now() - check.startedAt < 3500) return "";
    const current = playerSourceRefresh.currentTrack();
    if (!current || (current.playbackState !== "PLAYING" &&
        current.playbackState !== "PAUSED")) return "";
    // One bounded attempt per initial enable/attach generation. Existing
    // mappings, known-original songs and prefetched tracks never reload.
    initialCurrentSourceCheck = null;
    const trackId = current.id;
    if (identityJob?.id === trackId && identityJob.generation === stateTransitionGeneration || adapter.hasPendingSelection(trackId) || sourceRecovery.hasPending(trackId) ||
        deferredRecovery.hasPending(trackId)) return trackId;
    if (adapter.hasMappedTrack(trackId) ||
        adapter.classificationForTrack(trackId) !== "UNKNOWN") return trackId;
    report("NATIVE_INITIAL_SOURCE_REVALIDATE", trackId);
    void adapter.prime(trackId).then(found => {
      if (!found) {
        report("NATIVE_INITIAL_SOURCE_NO_GRANT", trackId);
        return;
      }
      if (stopped || !attached || !adapter.enabled ||
          networkRecoveryPending || check.generation !== stateTransitionGeneration ||
          playerSourceRefresh.currentTrackId() !== trackId ||
          adapter.hasMappedTrack(trackId)) return;
      // Use the existing source-only QUALITY_CHANGE path. Do not change
      // queue, position, pause state, autoplay or player architecture.
      report("NATIVE_INITIAL_SOURCE_RELOAD", trackId);
      void playerSourceRefresh.request(trackId).then(ok => {
        if (check.generation === stateTransitionGeneration && !stopped)
          report(ok ? "NATIVE_INITIAL_SOURCE_RELOAD_OK" :
            "NATIVE_INITIAL_SOURCE_RELOAD_DEFERRED", trackId);
      });
    }).catch(() => {
      if (!stopped && check.generation === stateTransitionGeneration)
        report("NATIVE_INITIAL_SOURCE_REVALIDATE_FAILED", trackId);
    });
    return trackId;
  }
  function checkCurrentCatchup(initialAttemptId) {
    if (stopped || !attached || !adapter.enabled ||
        networkRecoveryPending || !playerSourceRefresh.attached) {
      currentCatchup = null;
      return;
    }
    const current = playerSourceRefresh.currentTrack();
    if (!current || (current.playbackState !== "PLAYING" &&
        current.playbackState !== "PAUSED")) {
      currentCatchup = null;
      return;
    }
    const now = Date.now(), generation = stateTransitionGeneration;
    if (!currentCatchup || currentCatchup.id !== current.id ||
        currentCatchup.generation !== generation) {
      currentCatchup = { id: current.id, firstSeenAt: now,
        generation, attempted: false };
    }
    if (initialAttemptId === current.id) currentCatchup.attempted = true;
    // The W175 initial attach check owns its first 3.5-second window.
    // W178 gets one bounded attempt for each later current ID; no polling loop.
    if (deferredSourceTrack === current.id) {
      currentCatchup.attempted = true;
      return;
    }
    if (identityJob?.id === current.id && identityJob.generation === stateTransitionGeneration || adapter.hasPendingSelection(current.id) || sourceRecovery.hasPending(current.id) ||
        deferredRecovery.hasPending(current.id)) return;
    if (initialCurrentSourceCheck || currentCatchup.attempted ||
        now - currentCatchup.firstSeenAt < 3500) return;
    currentCatchup.attempted = true;
    const id = current.id;
    if (adapter.hasMappedTrack(id) ||
        adapter.classificationForTrack(id) !== "UNKNOWN") return;
    report("NATIVE_CURRENT_CATCHUP_REVALIDATE", id);
    void adapter.prime(id).then(found => {
      if (!found) {
        report("NATIVE_CURRENT_CATCHUP_NO_GRANT", id);
        return;
      }
      if (stopped || !attached || !adapter.enabled ||
          networkRecoveryPending || generation !== stateTransitionGeneration ||
          playerSourceRefresh.currentTrackId() !== id ||
          adapter.hasMappedTrack(id)) return;
      report("NATIVE_CURRENT_CATCHUP_RELOAD", id);
      void playerSourceRefresh.request(id).then(ok => {
        if (!stopped && generation === stateTransitionGeneration)
          report(ok ? "NATIVE_CURRENT_CATCHUP_RELOAD_OK" :
            "NATIVE_CURRENT_CATCHUP_RELOAD_DEFERRED", id);
      });
    }).catch(() => {
      if (!stopped && generation === stateTransitionGeneration)
        report("NATIVE_CURRENT_CATCHUP_FAILED", id);
    });
  }
  window.__celikomBridgeNativeCheckDeferred = () => {
    sourceRecovery.cancelObsolete(playerSourceRefresh.currentTrackId());
    checkCurrentSourceOwnership();
    const deferred = deferredRecovery.check();
    const initialAttemptId = checkInitialCurrentSource();
    checkCurrentCatchup(initialAttemptId);
    return deferred;
  };
  // Only CDP-verified current decoder source may suppress a waiting or
  // post-prime 403 refresh. HTTP206 alone/prefetch/mapping never qualify.
  window.__celikomBridgeNativeConfirmedCurrentSource = trackId => {
    if (typeof trackId !== "string" || !/^[1-9][0-9]{0,23}$/.test(trackId) ||
        stopped || !attached || !adapter.enabled ||
        playerSourceRefresh.currentTrackId() !== trackId)
      return false;
    return sourceRecovery.confirmedCurrentSource(trackId);
  };
  // On native media GET 403 for a previously valid but expired grant, allow
  // the main-process witness to request recovery of EXACT current track only.
  // Never touch another track, queue, pause button or URLs from CDP.
  window.__celikomBridgeNativeRecoverExpired = trackId => {
    if (typeof trackId !== "string" || !/^[1-9][0-9]{0,23}$/.test(trackId) ||
        playerSourceRefresh.currentTrackId() !== trackId ||
        !adapter.enabled || !attached || stopped) return false;
    // Yandex may retry the same stale URL in multiple range requests. Never
    // spawn unlimited recovery loops or repeatedly disturb a loaded player.
    const now = Date.now();
    if (lastExpiredAttemptTrack === trackId &&
        now - lastExpiredAttemptAt < 60000) return false;
    routeSourceReload.invalidate(trackId);
    if (!sourceRecovery.schedule(trackId, "expired")) return false;
    lastExpiredAttemptTrack = trackId;
    lastExpiredAttemptAt = now;
    expiredSourceTrack = trackId;
    expiredSourceFailedTrack = null;
    report("SOURCE_EXPIRED_NATIVE_403", trackId);
    return true;
  };
  // Only the actual current player entity, never a prefetched song.
  // No player controls or media source are changed by this UI-only observer.
  window.__celikomBridgeNativeCurrentTrackId = () => playerSourceRefresh.currentTrackId();
  window.__celikomBridgeNativeCurrentTrack = () => playerSourceRefresh.currentTrack();
  // Read-only current-entity mapping witness for a native status pulse that
  // lagged behind a VPN route change. Not audio/source verification.
  window.__celikomBridgeNativeMappedCurrentTrackId = () => {
    const current = playerSourceRefresh.currentTrack();
    return current && (current.playbackState === "PLAYING" ||
        current.playbackState === "PAUSED") && adapter.hasMappedTrack(current.id)
      ? current.id : "";
  };

  window.__celikomBridgeNativeSetState = next => {
    if (stopped) return;
    lastNativeState = next && typeof next === "object" ? {
      apiOrigin: next.apiOrigin,
      enabled: next.enabled === true,
      signedIn: next.signedIn === true,
      preserveCurrentSource: next.preserveCurrentSource === true,
      preserveCurrentTrackId: typeof next.preserveCurrentTrackId === "string" ? next.preserveCurrentTrackId : "",
      networkRecoveryPending: next.networkRecoveryPending === true
    } : null;
    const wasAttached = attached;
    const previousActive = adapter.enabled;
    const currentTrack = playerSourceRefresh.currentTrack();
    const currentTrackId = currentTrack?.id || "";
    const currentPlaybackState = currentTrack?.playbackState || "UNKNOWN";
    const currentWasMapped = currentTrackId ? adapter.hasMappedTrack(currentTrackId) : false;
    let origin = "";
    try {
      const uri = new URL(next?.apiOrigin);
      if (uri.protocol === "https:" && uri.pathname === "/" &&
          !uri.username && !uri.password && !uri.search && !uri.hash &&
          uri.origin === next.apiOrigin) origin = uri.origin;
    } catch {}
    const originChanged = origin !== apiOrigin;
    const wasNetworkRecoveryPending = networkRecoveryPending;
    const nextNetworkRecoveryPending = !originChanged &&
      next?.networkRecoveryPending === true;
    const recoveryStateChanged = networkRecoveryPending !== nextNetworkRecoveryPending;
    networkRecoveryPending = nextNetworkRecoveryPending;
    adapter.setNetworkHint(networkRecoveryPending);
    if (originChanged || next?.signedIn !== true) {
      lastPreRoutePlayingTrackId = "";
      routeGraceUntil = 0;
      routePausedReportedId = "";
    } else {
      if (!wasNetworkRecoveryPending && networkRecoveryPending) {
        lastPreRoutePlayingTrackId = currentPlaybackState === "PLAYING" ? currentTrackId : "";
        routeGraceUntil = 0;
        routePausedReportedId = "";
      } else if (wasNetworkRecoveryPending && !networkRecoveryPending &&
          lastPreRoutePlayingTrackId) {
        routeGraceUntil = Date.now() + 60000;
      }
      if (!networkRecoveryPending && Date.now() >= routeGraceUntil) {
        lastPreRoutePlayingTrackId = "";
      } else if (lastPreRoutePlayingTrackId && currentTrackId &&
          currentTrackId !== lastPreRoutePlayingTrackId &&
          currentPlaybackState === "PAUSED" &&
          currentTrackId !== routePausedReportedId) {
        routePausedReportedId = currentTrackId;
        report("NATIVE_ROUTE_TRACK_CHANGED_PAUSED", currentTrackId);
      }
    }
    if (originChanged) {
      sourceRecovery.cancel();
      deferredRecovery.cancel();
      deferredSourceTrack = null;
      deferredSourceFailedTrack = null;
      expiredSourceTrack = null;
      expiredSourceFailedTrack = null;
      lastExpiredAttemptTrack = null;
      lastExpiredAttemptAt = 0;
      lastSourceLeftAttemptTrack = null;
      lastSourceLeftAttemptAt = 0;
      apiOrigin = origin;
      adapter.disable();
    }
    // A Next selected during VPN handoff is an exact current-player candidate,
    // not a prefetch. Retain its ID until the route is valid; promotion still
    // verifies that the same Yandex entity is current and the bridge is enabled.
    if (!originChanged && !!origin && next?.signedIn === true &&
        (nextNetworkRecoveryPending ||
         (wasNetworkRecoveryPending && next?.enabled === true)) &&
        currentTrackId &&
        (currentPlaybackState === "PLAYING" || currentPlaybackState === "PAUSED") &&
        !currentWasMapped && !adapter.hasConfirmedOriginal(currentTrackId)) {
      deferredRecovery.record(currentTrackId);
    }
    if (recoveryStateChanged) {
      sourceRecovery.setPaused(networkRecoveryPending);
      report(networkRecoveryPending ? "NATIVE_ROUTE_RECOVERY_PAUSED" :
        "NATIVE_ROUTE_RECOVERY_RESUMED");
    }
    const shouldEnable = next?.enabled === true && next?.signedIn === true &&
      !!origin && attached;
    if (shouldEnable) adapter.enable();
    else {
      if (networkRecoveryPending) {
        // Keep the currently loaded signed decoder untouched while entitlement
        // is being revalidated on the new VPN route. No new grants are issued
        // until the existing bridge becomes enabled again.
        sourceRecovery.setPaused(true);
      } else {
        sourceRecovery.cancel();
        deferredRecovery.cancel();
        deferredSourceTrack = null;
        deferredSourceFailedTrack = null;
        expiredSourceTrack = null;
        expiredSourceFailedTrack = null;
        lastExpiredAttemptTrack = null;
        lastExpiredAttemptAt = 0;
        lastSourceLeftAttemptTrack = null;
        lastSourceLeftAttemptAt = 0;
      }
      if (networkRecoveryPending) adapter.suspendForNetwork();
      else adapter.disable();
    }
    const nextActive = adapter.enabled;
    const transitionChanged = previousActive !== nextActive || originChanged;
    if (transitionChanged || recoveryStateChanged) routeRecoveryEpoch++;
    const currentTrackRevalidationEpoch =
      Number.isSafeInteger(next?.currentTrackRevalidationEpoch) &&
      next.currentTrackRevalidationEpoch > 0
        ? next.currentTrackRevalidationEpoch : 0;
    const currentTrackRevalidationId =
      typeof next?.currentTrackRevalidationId === "string" &&
      /^[1-9][0-9]{0,23}$/.test(next.currentTrackRevalidationId)
        ? next.currentTrackRevalidationId : "";
    let approvalRevalidationStarted = false;
    // Consume a ticket only when this exact current Yandex entity is playable.
    // Keep it pending through VPN recovery or a temporary ID-less player pulse.
    if (currentTrackRevalidationEpoch > 0 &&
        currentTrackRevalidationEpoch !== lastCurrentTrackRevalidationEpoch &&
        !networkRecoveryPending && nextActive && currentTrackId &&
        (currentPlaybackState === "PLAYING" || currentPlaybackState === "PAUSED")) {
      lastCurrentTrackRevalidationEpoch = currentTrackRevalidationEpoch;
      if (currentTrackRevalidationId === currentTrackId &&
          !adapter.hasMappedTrack(currentTrackId)) {
        approvalRevalidationStarted = true;
        report("NATIVE_CURRENT_TRACK_APPROVAL_REVALIDATE", currentTrackId);
        void adapter.revalidate(currentTrackId).then(found => {
          if (!found) {
            report("NATIVE_CURRENT_TRACK_APPROVAL_REVALIDATE_MISS", currentTrackId);
            if (adapter.classificationForTrack(currentTrackId) !== "ORIGINAL" &&
                !adapter.hasMappedTrack(currentTrackId) && !stopped && adapter.enabled) {
              deferredRecovery.record(currentTrackId);
              if (!networkRecoveryPending) deferredRecovery.check();
            }
            return;
          }
          if (adapter.hasMappedTrack(currentTrackId)) return;
          if (stopped || !adapter.enabled || networkRecoveryPending ||
              playerSourceRefresh.currentTrackId() !== currentTrackId) {
            report("NATIVE_CURRENT_TRACK_APPROVAL_REVALIDATE_STALE", currentTrackId);
            return;
          }
          if (adapter.hasPendingSelection(currentTrackId)) {
            deferredRecovery.record(currentTrackId);
            return;
          }
          report("NATIVE_CURRENT_TRACK_APPROVAL_RELOAD", currentTrackId);
          void playerSourceRefresh.request(currentTrackId).then(ok => {
            report(ok ? "NATIVE_CURRENT_TRACK_APPROVAL_RELOAD_OK" :
              "NATIVE_CURRENT_TRACK_APPROVAL_RELOAD_DEFERRED", currentTrackId);
          }, () => report("NATIVE_CURRENT_TRACK_APPROVAL_RELOAD_DEFERRED", currentTrackId));
        }, () => report("NATIVE_CURRENT_TRACK_APPROVAL_REVALIDATE_MISS", currentTrackId));
      }
    }
    // The exact current candidate owns its bounded recovery; do not start a
    // second W175/W178 source check for the same track.
    const deferredRecoveryScheduled = !approvalRevalidationStarted &&
      !networkRecoveryPending && nextActive && currentTrackId &&
      !adapter.hasMappedTrack(currentTrackId)
        ? deferredRecovery.check() : false;
    const transitionGeneration = transitionChanged
      ? ++stateTransitionGeneration : stateTransitionGeneration;
    if (transitionChanged) {
      // The first state may arrive before the W188 provider hook attaches.
      // Schedule one delayed check only for an initial/re-enabled current entity.
      initialCurrentSourceCheck = nextActive &&
        (!stateSeen || !currentTrackId || !wasAttached)
          ? { generation: transitionGeneration, startedAt: Date.now() }
          : null;
      if (!nextActive) currentCatchup = null;
    }
    if (approvalRevalidationStarted || deferredRecoveryScheduled) {
      initialCurrentSourceCheck = null;
      if (currentCatchup?.id === currentTrackId)
        currentCatchup.attempted = true;
    }

    // ORIGINAL songs are transparent: a VPN/entitlement state transition
    // must not call QUALITY_CHANGE unless CELIKOM previously returned a
    // replacement for this exact current Yandex entity. On re-enable, first
    // ask the authenticated resolver; only a confirmed grant can trigger a
    // source refresh. No local/offline entitlement is inferred here.
    if (stateSeen && transitionChanged && attached && playerSourceRefresh.attached) {
      if (!currentTrackId) {
        report("NATIVE_STATE_CURRENT_SOURCE_UNKNOWN");
      } else if (previousActive && !nextActive) {
        if (networkRecoveryPending) {
          report(currentWasMapped && (currentPlaybackState === "PLAYING" ||
            currentPlaybackState === "PAUSED")
              ? "NATIVE_ROUTE_RECOVERY_SOURCE_HELD" :
                "NATIVE_ROUTE_HOLD_NOT_MAPPED", currentTrackId);
        } else if (currentWasMapped) {
          report("NATIVE_ORIGINAL_SOURCE_RESTORE", currentTrackId);
          void playerSourceRefresh.request(currentTrackId).then(ok => {
            if (transitionGeneration !== stateTransitionGeneration) return;
            if (ok) adapter.forgetMappedTrack(currentTrackId);
            report(ok ? "NATIVE_ORIGINAL_SOURCE_RESTORED" :
              "NATIVE_ORIGINAL_SOURCE_RESTORE_DEFERRED", currentTrackId);
          });
        } else {
          report(adapter.classificationForTrack(currentTrackId) === "ORIGINAL"
            ? "NATIVE_ORIGINAL_SOURCE_NO_RELOAD" : "NATIVE_UNKNOWN_SOURCE_NO_RELOAD",
            currentTrackId);
        }
      } else if (nextActive && (!previousActive || originChanged)) {
        const preservedTrack = next?.preserveCurrentSource === true &&
          next?.preserveCurrentTrackId === currentTrackId &&
          (currentPlaybackState === "PLAYING" || currentPlaybackState === "PAUSED");
        // W227: route recovery can finish before the first enabled pulse.
        // A mapped PLAYING/PAUSED current source needs signed revalidation,
        // but a successful grant must not trigger a redundant QUALITY_CHANGE.
        const routeJustRecovered = wasNetworkRecoveryPending &&
          !networkRecoveryPending && currentWasMapped &&
          (currentPlaybackState === "PLAYING" || currentPlaybackState === "PAUSED");
        if (approvalRevalidationStarted && currentTrackId) {
          // The exact approval ticket owns this source-only refresh.
        } else if (deferredRecoveryScheduled && currentTrackId) {
          report("NATIVE_ROUTE_RECOVERY_TRACK_DEFERRED", currentTrackId);
        } else if (networkRecoveryPending && preservedTrack && currentWasMapped) {
          // This is a no-reload continuity hold, not source verification.
          // Keep the existing mapped source untouched; host status remains
          // UNKNOWN until the native decoder exposes exact signed kUrl proof.
          report("NATIVE_ROUTE_RECOVERY_SOURCE_KEPT", currentTrackId);
        } else {
          // A SOURCE_HELD transition alone is not evidence that the host
          // retained the same player. Make rejected holds diagnosable without
          // logging the URL, cookie, signed grant or private media bytes.
          if (currentWasMapped || next?.preserveCurrentSource === true) {
            report(!networkRecoveryPending ? "NATIVE_ROUTE_HOLD_EARLY_CLEAR" :
              next?.preserveCurrentSource !== true ? "NATIVE_ROUTE_HOLD_NO_WITNESS" :
              next?.preserveCurrentTrackId !== currentTrackId ?
                "NATIVE_ROUTE_HOLD_TRACK_CHANGED" :
              (currentPlaybackState !== "PLAYING" && currentPlaybackState !== "PAUSED") ?
                "NATIVE_ROUTE_HOLD_NOT_PLAYING" : "NATIVE_ROUTE_HOLD_NOT_MAPPED",
              currentTrackId);
          }
          report("NATIVE_CURRENT_SOURCE_REVALIDATE", currentTrackId);
          void adapter.prime(currentTrackId).then(found => {
          if (transitionGeneration !== stateTransitionGeneration || stopped ||
              !adapter.enabled ||
              playerSourceRefresh.currentTrackId() !== currentTrackId) {
            report("NATIVE_CURRENT_SOURCE_REVALIDATE_STALE", currentTrackId);
            return;
          }
          if (adapter.hasPendingSelection(currentTrackId)) {
            // The native request owns this result; its completion clears lookup
            // recovery. Never reload beside that pending source selection.
            deferredRecovery.record(currentTrackId);
            report("NATIVE_ROUTE_RECOVERY_TRACK_DEFERRED", currentTrackId);
            return;
          }
          if (found) {
            if (routeJustRecovered && adapter.hasMappedTrack(currentTrackId)) {
              // Exact same current entity; fresh grant is approved. A CDP
              // source-left callback can still invalidate this mapping.
              report("NATIVE_ROUTE_CURRENT_SOURCE_REVALIDATED_KEPT", currentTrackId);
              return;
            }
            report("NATIVE_REPLACEMENT_SOURCE_RELOAD", currentTrackId);
            void routeSourceReload.request(currentTrackId).then(result => {
              if (transitionGeneration !== stateTransitionGeneration) return;
              if (result === "coalesced" || result === "already-restored") {
                report("NATIVE_ROUTE_CURRENT_SOURCE_REVALIDATED_KEPT", currentTrackId);
                return;
              }
              report(result ? "NATIVE_REPLACEMENT_SOURCE_RELOAD_OK" :
                "NATIVE_REPLACEMENT_SOURCE_RELOAD_DEFERRED", currentTrackId);
            });
          } else if (currentWasMapped && routeJustRecovered &&
              adapter.hasMappedTrack(currentTrackId) &&
              adapter.classificationForTrack(currentTrackId) === "UNKNOWN") {
            // Route timeout is not a definitive catalog miss or denial.
            // Keep the already-running decoder untouched; entitlement has
            // its own route recheck, and Next/403/source-left revalidate IDs.
            report("NATIVE_ROUTE_CURRENT_SOURCE_UNCONFIRMED_HELD", currentTrackId);
            // Do not schedule W76 here: its positive retry would eventually
            // reload an already-running player. Natural Next and independent
            // explicit 403/source-left flows still revalidate their own ID.
          } else if (currentWasMapped) {
            // An authenticated no-version response or explicit disable means
            // the old CELIKOM source must not be used for future playback.
            report("NATIVE_ORIGINAL_SOURCE_RESTORE", currentTrackId);
            void playerSourceRefresh.request(currentTrackId).then(ok => {
              if (transitionGeneration !== stateTransitionGeneration) return;
              if (ok) adapter.forgetMappedTrack(currentTrackId);
              report(ok ? "NATIVE_ORIGINAL_SOURCE_RESTORED" :
                "NATIVE_ORIGINAL_SOURCE_RESTORE_DEFERRED", currentTrackId);
            });
          } else {
            report(adapter.classificationForTrack(currentTrackId) === "ORIGINAL"
              ? "NATIVE_ORIGINAL_SOURCE_NO_RELOAD" : "NATIVE_UNKNOWN_SOURCE_NO_RELOAD",
              currentTrackId);
          }
        });
        }
      }
    }
    stateSeen = true;
    const status = adapter.enabled ? "NATIVE_CONNECTED" : "ORIGINAL";
    if (status !== lastReported) {
      lastReported = status;
      report(adapter.enabled ? "RENDERER_STATE_ON" : "RENDERER_STATE_OFF");
      console.info("[CELIKOM] Native bridge state received");
    }
  };
  window.__celikomBridgeNativeStatus = () => {
    if (stopped || !attached || !adapter.enabled) return "ORIGINAL";
    const currentId = playerSourceRefresh.currentTrackId();
    if (identityJob?.id === currentId && identityJob.generation === stateTransitionGeneration)
      return identityJob.failed ? "NATIVE_SOURCE_FAILED" : "NATIVE_RECOVERING";
    if ((expiredSourceTrack && expiredSourceTrack === currentId) ||
        (deferredSourceTrack && deferredSourceTrack === currentId))
      return "NATIVE_RECOVERING";
    if ((expiredSourceFailedTrack && expiredSourceFailedTrack === currentId) ||
        (deferredSourceFailedTrack && deferredSourceFailedTrack === currentId))
      return "NATIVE_SOURCE_FAILED";
    return adapter.status === "SOURCE_MAPPING_RETURNED_NOT_AUDIO_VERIFIED"
      ? "NATIVE_MAPPING_ACCEPTED" : "NATIVE_CONNECTED";
  };

  function activateLateNativeState() {
    if (!lastNativeState?.enabled || !lastNativeState?.signedIn || !apiOrigin) return;
    // Apply bridge state without replaying a player transition: a full SetState
    // replay can start a second QUALITY_CHANGE while Yandex resolves the same track.
    adapter.enable();
    sourceRecovery.setPaused(networkRecoveryPending);
    const current = playerSourceRefresh.currentTrack();
    const currentId = current?.id || "";
    // The provider may attach after the first native state was delivered.
    // This is the W175 initial-attach path without replaying SetState or
    // issuing a duplicate QUALITY_CHANGE.
    initialCurrentSourceCheck = currentId &&
      (current?.playbackState === "PLAYING" || current?.playbackState === "PAUSED")
        ? { generation: stateTransitionGeneration, startedAt: Date.now() }
        : null;
    currentCatchup = null;
    if (currentId && adapter.hasMappedTrack(currentId))
      report("NATIVE_LATE_ATTACH_MAPPED_SOURCE_HELD", currentId);
    else if (currentId)
      report("NATIVE_LATE_ATTACH_WAITING_FOR_FILEINFO", currentId);
    lastReported = "NATIVE_CONNECTED";
    report("RENDERER_STATE_ON");
    console.info("[CELIKOM] Native bridge state received");
  }

  function attachEndpointFallback(webpackRequire) {
    if (attached || stopped) return attached;
    for (const id in webpackRequire.m) {
      let source;
      try { source = webpackRequire.m[id].toString(); } catch { continue; }
      if (!source.includes('"get-file-info"') &&
          !source.includes('"resources/v2/file-info"')) continue;
      let module;
      try { module = webpackRequire(id); } catch { continue; }
      for (const name in module) {
        const klass = module[name];
        if (typeof klass !== "function" || !klass.prototype ||
            typeof klass.prototype.getFileInfo !== "function") continue;
        if (!adapter.attach(klass.prototype)) continue;
        attached = true;
        report("RESOURCE_HOOK_ENDPOINT_FALLBACK");
        activateLateNativeState();
        console.info("[CELIKOM] Native endpoint fallback attached");
        return true;
      }
    }
    return false;
  }
  function findResource() {
    if (attached || stopped) return attached;
    const chunks = window.webpackChunk_N_E;
    if (!Array.isArray(chunks)) return false;
    let webpackRequire;
    try {
      const tag = Symbol("celikom");
      chunks.push([[tag], {}, r => { webpackRequire = r; }]);
      chunks.pop();
    } catch { return false; }
    if (!webpackRequire?.m || typeof webpackRequire !== "function") return false;
    playerSourceRefresh.attach(webpackRequire);
    liveMediaProviderHook.attach(webpackRequire);
    try {
      if (liveMediaProviderHook.attachAdapter(adapter)) {
        attached = true;
        report("RESOURCE_HOOK_LIVE_MEDIA_PROVIDER_ATTACHED");
        activateLateNativeState();
        console.info("[CELIKOM] Native live media-provider connector attached");
        return true;
      }
    } catch {}
    // Wait for the current player/mediaProvider instance. Do not bind the
    // unrelated endpoint wrapper while the pinned player class is present.
    if (vendorPlayerModuleId(webpackRequire) !== null) return false;
    return attachEndpointFallback(webpackRequire);
  }

  const finder = setInterval(() => {
    if (findResource()) clearInterval(finder);
  }, 300);
  let attempts = 0;
  const deadline = setInterval(() => {
    if (attached || ++attempts >= 35) {
      clearInterval(deadline);
      if (!attached && !stopped) {
        let webpackRequire;
        try {
          const tag = Symbol("celikom");
          window.webpackChunk_N_E.push([[tag], {}, r => { webpackRequire = r; }]);
          window.webpackChunk_N_E.pop();
        } catch {}
        if (webpackRequire?.m && vendorPlayerModuleId(webpackRequire) === null)
          attachEndpointFallback(webpackRequire);
      }
      if (!attached) { report("RESOURCE_HOOK_MISSING"); clearInterval(finder); }
    }
  }, 1000);
  findResource();
  window.addEventListener("beforeunload", () => {
    stopped = true;
    sourceRecovery.cancel();
    deferredRecovery.cancel();
    clearInterval(finder);
    clearInterval(deadline);
    for (const job of pending.values()) job.finish(null);
    queued.length = 0;
    liveMediaProviderHook.dispose();
    playerSourceRefresh.dispose();
    adapter.dispose();
    delete window.__celikomBridgeNativeDrain;
    delete window.__celikomBridgeNativeReceive;
    delete window.__celikomBridgeNativeSetState;
    delete window.__celikomBridgeNativeStatus;
    delete window.__celikomBridgeNativeCurrentTrackId;
    delete window.__celikomBridgeNativeCurrentTrack;
    delete window.__celikomBridgeNativeMappedCurrentTrackId;
    delete window.__celikomBridgeNativeRecoverExpired;
    delete window.__celikomBridgeNativeRecoverSourceLeft;
    delete window.__celikomBridgeNativeConfirmedCurrentSource;
    delete window.__celikomBridgeNativeRefreshUnfetched;
    delete window.__celikomBridgeNativeCheckDeferred;
    delete window.__celikomBridgeNativeDrainDiagnostics;
  }, { once: true });
})();
