/**
 * CELIKOM W22: independent source-only adapter for Yandex renderer file-info.
 * Does not patch/launch Yandex. Requires a separately approved host adapter.
 * Resource response research: MIT https://github.com/S4YN3X/FkCensor
 * Uses CELIKOM's own grant validator, NOT PulseSync Client or GPL SDK.
 */
import { exactTrackId, validateCelikomGrant } from '../w15/source-controller.mjs';

const DEFAULT_DEADLINE_MS = 1250;
// Only background recovery can take longer; foreground Next never stalls.
const RECOVERY_DEADLINE_MS = 4500;
const NEGATIVE_TTL_MS = 3000;
const POSITIVE_SAFETY_MS = 12000;
const MAX_CACHE = 24;

function validId(raw) {
  const id = typeof raw === 'number' && Number.isSafeInteger(raw)
    ? String(raw) : typeof raw === 'string' ? raw : '';
  return exactTrackId({ id });
}
// W48 read-only structure witness. Never export field contents, URLs,
// ciphertext, crypto material, Yandex metadata, or signed CELIKOM grants.
// Static shape hints do not prove the native decoder accepted the source.
function observeOriginalFileInfo(info, emit, id) {
  if (!info || typeof info !== 'object' || Array.isArray(info)) return;
  if (Object.prototype.hasOwnProperty.call(info, 'key'))
    emit('FILEINFO_NATIVE_KEY_FIELD', id);
  if (Object.prototype.hasOwnProperty.call(info, 'iv'))
    emit('FILEINFO_NATIVE_IV_FIELD', id);
  if (Object.prototype.hasOwnProperty.call(info, 'transport'))
    emit('FILEINFO_NATIVE_TRANSPORT_FIELD', id);
  if (Object.prototype.hasOwnProperty.call(info, 'urls'))
    emit(Array.isArray(info.urls) ? 'FILEINFO_NATIVE_URLS_ARRAY' : 'FILEINFO_NATIVE_URLS_OTHER', id);
  if (typeof info.codec === 'string') {
    const c = info.codec.trim().toLowerCase();
    emit(c === 'mp3' || c === 'mpeg' ? 'FILEINFO_NATIVE_CODEC_MP3' :
      c.startsWith('aac') || c.startsWith('mp4a') ? 'FILEINFO_NATIVE_CODEC_AAC' :
      'FILEINFO_NATIVE_CODEC_OTHER', id);
  }
}

// W56: Yandex's DownloadInfoSource.src appends "?vsid=...&source_index=..."
// to urls[0] even when it already contains CELIKOM's signed query. Without
// an inert trailing field that becomes "sid=7?vsid=...", which fails PHP's
// strict SID/HMAC checks. Attach this ONLY to an already-validated native
// playback URL; NEVER alter the grant, signer, native renderer or PHP checks.
// Any Yandex-appended "?..." is swallowed by this ignored field's value,
// while token/expires/sid remain exactly as issued. Ordinary Yandex source
// links are not touched.
const NATIVE_SIGNED_QUERY_GUARD = "celikom_native_query_guard=0";
function nativePlaybackUrl(validatedSignedUrl) {
  if (typeof validatedSignedUrl !== "string" ||
      !validatedSignedUrl.startsWith("https://") ||
      !validatedSignedUrl.includes("?token=") ||
      !validatedSignedUrl.includes("&expires=") ||
      validatedSignedUrl.includes("#") ||
      validatedSignedUrl.includes("celikom_native_query_guard")) {
    throw new TypeError("W56_UNVALIDATED_SIGNED_SOURCE");
  }
  return validatedSignedUrl + "&" + NATIVE_SIGNED_QUERY_GUARD;
}

function toDownloadInfo(original, trackId, url, mimeType, quality) {
  const mediaUrl = nativePlaybackUrl(url);
  const result = { ...(original && typeof original === 'object' && !('error' in original) ? original : {}) };
  delete result.key;
  delete result.iv;
  // Keep Yandex's player/clock/queue/transport controls; replace source only.
  return {
    ...result, trackId, realId: trackId,
    codec: mimeType === 'audio/mp4' ? 'aac-mp4' : 'mp3',
    transport: 'raw', quality: result.quality || quality || 'nq',
    // A replaced MP3 must not retain the native AAC stream's reported
    // bitrate. Keep the same nominal MP3-320 contract as F_ckCensor (MIT).
    // This is a compatibility experiment; owner audio remains UNVERIFIED.
    gain: false, bitrate: mimeType === 'audio/mpeg' ? 320
      : (Number.isFinite(result.bitrate) && result.bitrate > 0) ? result.bitrate : undefined,
    urls: [mediaUrl], url: mediaUrl
  };
}

/**
 * Hooks one already-discovered resource prototype. Another version-gated,
 * consented integration component must discover it within Yandex.
 */
export function createNativeResourceAdapter({ resolve, allowedOrigin, now = Date.now,
  deadlineMs = DEFAULT_DEADLINE_MS, onEvent = () => {},
  currentTrackId: readCurrentTrackId = null }) {
  if (typeof resolve !== 'function' ||
      !(typeof allowedOrigin === 'string' || typeof allowedOrigin === 'function') ||
      !Number.isInteger(deadlineMs) || deadlineMs < 10 || deadlineMs > 8000 ||
      (readCurrentTrackId !== null && typeof readCurrentTrackId !== 'function'))
    throw new TypeError('W22_BAD_ADAPTER_CONTRACT');

  let enabled = false, disposed = false, lifecycleRevision = 0, current = null;
  let prototype = null, originalSingle = null, originalBatch = null;
  let ownSingle = null, ownBatch = null;
  const pending = new Map();
  const trackRevisions = new Map();
  const cache = new Map();
  const mappedTracks = new Set();
  const sourceClassifications = new Map();
  let status = 'OFF';
  function emit(code, id = null) {
    try { onEvent(code, id); } catch { /* Diagnostics must never block the player. */ }
  }
  function setClassification(id, classification) {
    if (!id) return;
    if (sourceClassifications.size >= MAX_CACHE && !sourceClassifications.has(id))
      sourceClassifications.delete(sourceClassifications.keys().next().value);
    sourceClassifications.delete(id);
    sourceClassifications.set(id, classification);
  }
  function markMapped(id) {
    if (!id) return;
    if (mappedTracks.size >= MAX_CACHE && !mappedTracks.has(id))
      mappedTracks.delete(mappedTracks.values().next().value);
    mappedTracks.delete(id);
    mappedTracks.add(id);
  }
  function hasMappedTrack(raw) {
    const id = validId(raw);
    return !!id && mappedTracks.has(id);
  }
  function forgetMappedTrack(raw) {
    const id = validId(raw);
    if (id) {
      mappedTracks.delete(id);
      setClassification(id, 'ORIGINAL');
    }
  }
  function hasConfirmedOriginal(raw) {
    const id = validId(raw);
    return !!id && classificationForTrack(id) === 'ORIGINAL' && fromCache(id) === null;
  }
  function classificationForTrack(raw) {
    const id = validId(raw);
    return id ? sourceClassifications.get(id) || 'UNKNOWN' : 'UNKNOWN';
  }

  function trackRevisionFor(id) { return trackRevisions.get(id) || 0; }
  function cancelTrack(id) {
    if (!id) return;
    trackRevisions.set(id, trackRevisionFor(id) + 1);
    const op = pending.get(id);
    if (op) {
      op.abort.abort();
      if (pending.get(id) === op) pending.delete(id);
    }
  }
  function cancelAll() {
    lifecycleRevision++;
    for (const op of pending.values()) op.abort.abort();
    pending.clear();
    trackRevisions.clear();
  }
  function observedCurrentTrack() {
    if (typeof readCurrentTrackId !== 'function')
      return { available: false, observerAttached: false, id: null };
    let raw;
    try { raw = readCurrentTrackId(); }
    catch { return { available: false, observerAttached: true, id: null }; }
    // undefined means the pinned observer is not available (legacy fallback).
    // null means it is attached but temporarily has no readable queue ID;
    // preserve the last selected ID instead of treating a prefetch as current.
    if (raw === undefined)
      return { available: false, observerAttached: false, id: null };
    if (raw === null)
      return { available: false, observerAttached: true, id: null };
    return { available: true, observerAttached: true, id: validId(raw) };
  }
  function syncCurrentTrack() {
    const observed = observedCurrentTrack();
    if (observed.available) trackChanged(observed.id);
    return observed;
  }
  function removeCache() { cache.clear(); }
  function trackChanged(raw) {
    if (disposed) return;
    const id = validId(raw);
    if (current !== id) {
      const previous = current;
      current = id;
      // A real entity transition invalidates only work for the track that
      // stopped being current. Other file-info prefetches keep their own jobs.
      if (previous) cancelTrack(previous);
      emit('TRACK_CHANGED', id);
      status = enabled ? 'ORIGINAL' : 'OFF';
    }
  }
  function enable() {
    if (disposed) return;
    if (!enabled) { enabled = true; cancelAll(); status = 'ORIGINAL'; }
  }
  function disable() {
    if (disposed) return;
    enabled = false;
    cancelAll(); removeCache(); status = 'OFF';
  }
  function original() { disable(); }

  function fromCache(id) {
    const entry = cache.get(id);
    if (!entry) return undefined;
    if (entry.until <= now()) { cache.delete(id); return undefined; }
    return entry.grant;
  }
  function setCache(id, grant) {
    if (cache.size >= MAX_CACHE) cache.delete(cache.keys().next().value);
    cache.set(id, {
      grant,
      until: grant ? grant.expiresAt - POSITIVE_SAFETY_MS : now() + NEGATIVE_TTL_MS
    });
  }
  async function lookup(id, lifecycleAtStart, trackRevisionAtStart, background = false) {
    if (!enabled || disposed || lifecycleAtStart !== lifecycleRevision ||
        trackRevisionAtStart !== trackRevisionFor(id)) return null;
    const cached = fromCache(id);
    if (cached !== undefined) {
      setClassification(id, cached ? 'ACTIVE_REPLACEMENT_CANDIDATE' : 'ORIGINAL');
      emit('CACHE_HIT', id);
      return cached;
    }
    let job = pending.get(id);
    if (job && (job.lifecycleRevision !== lifecycleAtStart ||
        job.trackRevision !== trackRevisionAtStart)) {
      job.abort.abort();
      if (pending.get(id) === job) pending.delete(id);
      job = null;
    }
    if (!job) {
      emit('RESOLVE_START', id);
      const abort = new AbortController();
      let timer;
      const timeout = new Promise(resolveTimeout => {
        timer = setTimeout(() => {
          emit(background ? 'RESOLVE_BACKGROUND_TIMEOUT' : 'RESOLVE_TIMEOUT', id);
          abort.abort(); resolveTimeout(null);
        }, background ? RECOVERY_DEADLINE_MS : deadlineMs);
      });
      const request = Promise.resolve().then(() => resolve(id, abort.signal, { background }))
        .catch(() => ({transient:true}));
      const cancelled = new Promise(resolveCancelled => {
        abort.signal.addEventListener('abort', () => resolveCancelled(null), { once: true });
      });
      const promise = Promise.race([request, timeout, cancelled]).then(grant => {
        if (!abort.signal.aborted && grant?.transient === true) {
          if (enabled && !disposed && lifecycleRevision === lifecycleAtStart &&
              trackRevisionAtStart === trackRevisionFor(id)) {
            setClassification(id, 'UNKNOWN');
            emit(background ? 'RESOLVE_BACKGROUND_TRANSIENT' : 'RESOLVE_TRANSIENT', id);
          }
          return null;
        }
        const origin = typeof allowedOrigin === 'function' ? allowedOrigin() : allowedOrigin;
        const validated = validateCelikomGrant(grant, id, origin, now());
        const usable = validated && (grant?.mimeType === 'audio/mpeg' || grant?.mimeType === 'audio/mp4')
          ? { ...grant, signedUrl: validated } : null;
        if (!abort.signal.aborted && enabled && !disposed &&
            lifecycleRevision === lifecycleAtStart &&
            trackRevisionAtStart === trackRevisionFor(id)) {
          if (usable || grant === null) setCache(id, usable);
          setClassification(id, grant === null ? 'ORIGINAL' :
            usable ? 'ACTIVE_REPLACEMENT_CANDIDATE' : 'UNKNOWN');
        }
        return fromCache(id) ?? null;
      }).finally(() => {
        clearTimeout(timer);
        if (pending.get(id)?.promise === promise) pending.delete(id);
      });
      job = { promise, abort, lifecycleRevision: lifecycleAtStart,
        trackRevision: trackRevisionAtStart };
      pending.set(id, job);
    }
    return job.promise;
  }
  function revisionIsCurrent(id, lifecycleAtStart, trackRevisionAtStart) {
    if (!enabled || disposed || lifecycleRevision !== lifecycleAtStart ||
        trackRevisionFor(id) !== trackRevisionAtStart) return false;
    // Observe real queue transitions so stale current work is cancelled, but
    // do not reject a valid file-info result merely because it belongs to a
    // prefetched track rather than the current audible track.
    syncCurrentTrack();
    return enabled && !disposed && lifecycleRevision === lifecycleAtStart &&
      trackRevisionFor(id) === trackRevisionAtStart;
  }
  async function prime(rawTrackId) {
    const id = validId(rawTrackId);
    if (!id || !enabled || disposed) return false;
    const lifecycleAtStart = lifecycleRevision;
    const trackRevisionAtStart = trackRevisionFor(id);
    const grant = await lookup(id, lifecycleAtStart, trackRevisionAtStart, true);
    return !!(grant && revisionIsCurrent(id, lifecycleAtStart, trackRevisionAtStart));
  }
  async function revalidate(rawTrackId) {
    const id = validId(rawTrackId);
    if (!id || !enabled || disposed || mappedTracks.has(id)) return false;
    const cached = fromCache(id);
    if (cached) return true;
    const stale = pending.get(id);
    if (stale) {
      stale.abort.abort();
      if (pending.get(id) === stale) pending.delete(id);
    }
    cache.delete(id);
    const lifecycleAtStart = lifecycleRevision;
    const trackRevisionAtStart = trackRevisionFor(id);
    const grant = await lookup(id, lifecycleAtStart, trackRevisionAtStart, true);
    return !!(grant && revisionIsCurrent(id, lifecycleAtStart, trackRevisionAtStart));
  }
  // An expired native 403 is stronger than a normal cache hit: discard the
  // old signed grant and resolve again. The renderer caller independently
  // verifies that this ID is still the exact current Yandex entity.
  async function refreshExpired(rawTrackId) {
    const id = validId(rawTrackId);
    if (!id || !enabled || disposed) return false;
    cache.delete(id);
    const lifecycleAtStart = lifecycleRevision;
    const trackRevisionAtStart = trackRevisionFor(id);
    const grant = await lookup(id, lifecycleAtStart, trackRevisionAtStart, true);
    return !!(grant && revisionIsCurrent(id, lifecycleAtStart, trackRevisionAtStart));
  }
  function isLive(id, lifecycleAtStart, trackRevisionAtStart) {
    return revisionIsCurrent(id, lifecycleAtStart, trackRevisionAtStart);
  }
  function attach(proto) {
    if (disposed || prototype || !proto || typeof proto.getFileInfo !== 'function')
      throw new Error('W22_UNSUPPORTED_RESOURCE');
    prototype = proto;
    originalSingle = proto.getFileInfo;
    originalBatch = typeof proto.getFileInfoBatch === 'function' ? proto.getFileInfoBatch : null;

    ownSingle = async function (params, ...rest) {
      const id = validId(params?.trackId);
      if (!enabled || !id || disposed) return originalSingle.call(this, params, ...rest);
      const observed = syncCurrentTrack();
      // Legacy endpoint fallback has no current-player observer. Keep its
      // historical single-request behavior, but never infer current identity
      // from a request while the pinned player observer is available.
      if (!observed.observerAttached && id !== current) trackChanged(id);
      emit('NATIVE_FILEINFO_REQUEST', id);
      const lifecycleAtStart = lifecycleRevision;
      const trackRevisionAtStart = trackRevisionFor(id);
      const native = Promise.resolve().then(() => originalSingle.call(this, params, ...rest))
        .then(value => { emit('NATIVE_FILEINFO_OK', id); return { value }; },
              error => { emit('NATIVE_FILEINFO_ERROR', id); return { error }; });
      const grant = await lookup(id, lifecycleAtStart, trackRevisionAtStart);
      if (!grant || !isLive(id, lifecycleAtStart, trackRevisionAtStart)) {
        if (isLive(id, lifecycleAtStart, trackRevisionAtStart))
          emit(classificationForTrack(id) === 'ORIGINAL' ? 'SOURCE_ORIGINAL' : 'SOURCE_UNKNOWN', id);
        const base = await native;
        if (isLive(id, lifecycleAtStart, trackRevisionAtStart))
          status = enabled ? 'ORIGINAL' : 'OFF';
        if ('error' in base) throw base.error;
        return base.value;
      }
      // Never fabricate metadata: owner W28 shows late genuine Yandex responses
      // arriving after the old 130 ms synthetic-response cutoff.
      const watch = setTimeout(() => emit('NATIVE_FILEINFO_WAIT', id), 130);
      const base = await native;
      clearTimeout(watch);
      if ('error' in base) throw base.error;
      if (!isLive(id, lifecycleAtStart, trackRevisionAtStart)) return base.value;
      const value = base.value;
      if (!value || typeof value !== 'object' || Array.isArray(value)) {
        emit('FILEINFO_SHAPE_MISSING', id);
        status = 'ORIGINAL';
        return value;
      }
      const field = value.fileInfo && typeof value.fileInfo === 'object'
        ? 'fileInfo' : value.downloadInfo && typeof value.downloadInfo === 'object'
          ? 'downloadInfo' : null;
      if (!field || Array.isArray(value[field])) {
        emit('FILEINFO_SHAPE_MISSING', id);
        status = 'ORIGINAL';
        return value;
      }
      emit(field === 'fileInfo' ? 'FILEINFO_SHAPE_FILE' : 'FILEINFO_SHAPE_DOWNLOAD', id);
      observeOriginalFileInfo(value[field], emit, id);
      const replacement = toDownloadInfo(value[field], id, grant.signedUrl, grant.mimeType, params?.quality);
      markMapped(id);
      setClassification(id, 'ACTIVE_REPLACEMENT');
      emit('SOURCE_ACTIVE_REPLACEMENT', id);
      // Preserve Yandex native player: same decoder, URL-only replacement.
      // gainApplied reflects a verified offline server-render, NOT an in-process
      // DSP claim. Never set native boolean 'gain' to numeric admin dB.
      if (Number.isFinite(grant.gainDb) && grant.gainDb >= -12 &&
          grant.gainDb <= 12 && grant.gainDb !== 0)
        emit(grant.gainApplied === true ? 'GAIN_OFFLINE_VARIANT_MAPPED' :
          'GAIN_CONFIGURED_NATIVE_DSP_NOT_APPLIED', id);
      emit('SOURCE_MAPPED', id);
      status = 'SOURCE_MAPPING_RETURNED_NOT_AUDIO_VERIFIED';
      return { ...value, [field]: replacement };
    };
    proto.getFileInfo = ownSingle;

    if (originalBatch) {
      ownBatch = async function (params, ...rest) {
        const raw = Array.isArray(params?.trackIds)
          ? params.trackIds : typeof params?.trackIds === 'string' ? params.trackIds.split(',') : [];
        const ids = [...new Set(raw.map(validId).filter(Boolean))];
        if (!enabled || disposed || ids.length === 0) return originalBatch.call(this, params, ...rest);
        emit('SOURCE_BATCH_REQUEST', ids[0]);
        syncCurrentTrack();
        const lifecycleAtStart = lifecycleRevision;
        // Batch is a prefetch surface. Its IDs are lookup keys, never player
        // identity transitions; only the independently observed entity is current.
        const native = Promise.resolve().then(() => originalBatch.call(this, params, ...rest))
          .then(value => ({ value }), error => ({ error }));
        const preferred = current && ids.includes(current) ? [current] : [];
        const selected = [...new Set([...preferred, ...ids])].slice(0, 3);
        const revisions = new Map(selected.map(id => [id, trackRevisionFor(id)]));
        const results = await Promise.all(selected.map(async id =>
          [id, await lookup(id, lifecycleAtStart, revisions.get(id))]));
        const result = await native;
        syncCurrentTrack();
        if (!enabled || disposed || lifecycleRevision !== lifecycleAtStart) {
          if ('error' in result) throw result.error;
          return result.value;
        }
        const hits = results.filter(([id, grant]) => !!grant && ids.includes(id) &&
          trackRevisionFor(id) === revisions.get(id) && fromCache(id) === grant);
        if (hits.length === 0) {
          for (const id of selected)
            emit(classificationForTrack(id) === 'ORIGINAL' ? 'SOURCE_ORIGINAL' : 'SOURCE_UNKNOWN', id);
          if ('error' in result) throw result.error;
          return result.value;
        }
        // Never create imaginary official file-info batches or append missing IDs.
        if ('error' in result) {
          emit('BATCH_FILEINFO_ERROR', hits[0]?.[0] || null);
          throw result.error;
        }
        const base = result.value;
        if (!base || typeof base !== 'object' || Array.isArray(base)) {
          emit('SOURCE_BATCH_ORIGINAL', hits[0]?.[0] || null);
          return base;
        }
        const field = Array.isArray(base.fileInfos) ? 'fileInfos'
          : Array.isArray(base.downloadInfos) ? 'downloadInfos' : null;
        if (!field) {
          emit('SOURCE_BATCH_ORIGINAL', hits[0]?.[0] || null);
          return base;
        }
        const list = [...base[field]];
        let mapped = false;
        for (const [id, grant] of hits) {
          const index = list.findIndex(x => x && validId(x.trackId) === id);
          if (index < 0 || !list[index] || typeof list[index] !== 'object') continue;
          observeOriginalFileInfo(list[index], emit, id);
          list[index] = toDownloadInfo(list[index],
            id, grant.signedUrl, grant.mimeType, params?.quality);
          markMapped(id);
          setClassification(id, 'ACTIVE_REPLACEMENT');
          emit('SOURCE_ACTIVE_REPLACEMENT', id);
          mapped = true;
        }
        if (!mapped) {
          emit('SOURCE_BATCH_ORIGINAL', hits[0]?.[0] || null);
          return base;
        }
        for (const [id, grant] of hits) {
          if (Number.isFinite(grant.gainDb) && grant.gainDb >= -12 &&
              grant.gainDb <= 12 && grant.gainDb !== 0)
            emit(grant.gainApplied === true ? 'GAIN_OFFLINE_VARIANT_MAPPED' :
              'GAIN_CONFIGURED_NATIVE_DSP_NOT_APPLIED', id);
        }
        emit('SOURCE_BATCH_MAPPED', hits[0]?.[0] || null);
        status = 'SOURCE_MAPPING_RETURNED_NOT_AUDIO_VERIFIED';
        return { ...base, [field]: list };
      };
      proto.getFileInfoBatch = ownBatch;
    }
    return adapter;
  }
  function dispose() {
    if (disposed) return;
    disable(); disposed = true;
    mappedTracks.clear();
    sourceClassifications.clear();
    if (prototype) {
      if (prototype.getFileInfo === ownSingle) prototype.getFileInfo = originalSingle;
      if (originalBatch && prototype.getFileInfoBatch === ownBatch)
        prototype.getFileInfoBatch = originalBatch;
    }
    prototype = null;
  }
  const adapter = Object.freeze({ attach, prime, revalidate, refreshExpired, enable, disable, original,
    trackChanged, hasMappedTrack, forgetMappedTrack, classificationForTrack, hasConfirmedOriginal, dispose,
    get status() { return status; },
    get enabled() { return enabled && !disposed; }
  });
  return adapter;
}
