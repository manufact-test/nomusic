(function startCelikomController(root) {
  "use strict";

  const bridgeFactory = root.__CELIKOM_PLAYER_BRIDGE_V1__;
  const engineFactory = root.__CELIKOM_REPLACEMENT_CONTROLLER_V1__;
  if (!bridgeFactory || !engineFactory) return;

  const CONTROLLER_KEY = "__CELIKOM_CONTENT_CONTROLLER_V2__";
  if (root[CONTROLLER_KEY]) {
    root[CONTROLLER_KEY].wake();
    return;
  }

  const COMMANDS = Object.freeze({
    getControllerStatus: "CELIKOM_CONTROLLER_STATUS_GET",
    restoreOriginal: "CELIKOM_RESTORE_ORIGINAL",
    controllerPing: "CELIKOM_CONTROLLER_PING"
  });

  class CelikomController {
    constructor() {
      this.bridge = bridgeFactory.createPlayerBridge(root, {
        canRecoverAliveFailure: (error) => {
          if (/extension context invalidated/i.test(error?.message || "")) return false;
          try { return chrome.runtime.getManifest().version === root.__CELIKOM_PLAYER_CORE_V1__?.VERSION; }
          catch (_error) { return false; }
        },
        confirmAlive: async () => {
          // Unlike an isolated-world timer, an actual worker reply proves the
          // extension is still installed/enabled. Never log response metadata.
          const answer = await chrome.runtime.sendMessage({ type: "CELIKOM_CONTEXT_PING",
            enabled: this.enabled, phase: this.getPhase(), replacementError: Boolean(this.engine?.lastError), healthy: this.bridge.isHealthy(), suspended: this.engine?.suspended === true, startupError: this.startupError || null });
          return answer?.ok === true && answer.version === chrome.runtime.getManifest().version;
        }
      });
      this.enabled = false;
      this.settingsRevision = 0;
      this.snapshot = null;
      this.lastEvent = "startup";
      this.logs = [];
      this.destroyed = false;
      this.startupError = null;
      this.recoveryHintPending=false;this.lastRecoveryHint=null;this.lastAutomaticHintAt=0;
      this.mainVersion = null;
      this.testTrackId = "";
      this.apiConfigured = null;
      this.engine = new engineFactory.ReplacementController(this.bridge, root, {
        log: (message) => this.log(message),
        onEvent: (name, properties) => this.event(name, properties),
        onDiagnostic: (entry) => this.persistPlayback(entry),
        resolveAsset: async (trackId, options = {}) => {
          let timer;
          const response = await Promise.race([
            chrome.runtime.sendMessage({ type: "CELIKOM_API_RESOLVE", service: "yandex", trackId, forceRefresh: options.fresh === true }),
            new Promise((_,reject)=>{timer=root.setTimeout(()=>reject(new Error("api_network_error")),30000);})
          ]).finally(()=>root.clearTimeout(timer));
          this.apiConfigured = response?.configured ?? this.apiConfigured;
          if (!response?.ok) {
            const permitted = ["api_access_missing", "api_access_denied", "api_forbidden", "api_network_error",
              "api_server_error", "api_http_error", "invalid_api_response", "invalid_audio_url",
              "invalid_api_config", "extension_update_required", "invalid_api_sender"];
            throw new Error(permitted.includes(response?.error) ? response.error : "api_unavailable");
          }
          return response.asset;
        }
      });
      this.syncTimer = null;
      this.onRuntimeMessage = this.onRuntimeMessage.bind(this);
      this.onStorageChanged = this.onStorageChanged.bind(this);
    }

    log(message) {
      this.logs.push(`${new Date().toISOString()} ${String(message)}`);
      this.logs = this.logs.slice(-40);
    }

    event(name, properties = {}) {
      try { void chrome.runtime.sendMessage({ type: "CELIKOM_API_EVENT", name, properties }).catch(() => undefined); }
      catch (_error) { /* telemetry must never interfere with playback */ }
    }

    persistPlayback(entry) {
      try {
        void chrome.runtime.sendMessage({type:"CELIKOM_PLAYBACK_RECORD", entry:{...entry,
          documentId:this.bridge.sessionId, enabled:this.enabled, healthy:this.bridge.isHealthy(), suspended:this.engine?.suspended===true}}
        ).catch(()=>undefined);
      } catch {} // Dead contexts cannot write; the preceding checkpoints remain.
    }

    async start() {
      this.persistPlayback({event:"controller-start"});
      // Expose diagnostics even if storage or bridge initialization fails.
      chrome.runtime.onMessage.addListener(this.onRuntimeMessage);
      chrome.storage.onChanged.addListener(this.onStorageChanged);
      const revision = this.settingsRevision;
      const stored = await chrome.storage.local.get(["enabled", "testTrackId"]);
      if (revision === this.settingsRevision) {
        this.enabled = stored.enabled === true;
        this.testTrackId = stored.testTrackId || "";
      }
      this.engine.configure(this.enabled, this.testTrackId);
      this.bridge.on("READY", (payload) => {
        this.mainVersion = payload?.bridgeVersion || null;
        this.log("MAIN-world bridge ready");
        this.engine.publishPolicy();
        this.bridge.getSnapshot()
          .then((snapshot) => this.handleSnapshot(snapshot, "request"))
          .catch((error) => this.log(error.message));
      });
      this.bridge.on("PLAYER_SNAPSHOT", (snapshot) => this.handleSnapshot(snapshot, "snapshot"));
      this.bridge.on("PLAYER_EVENT", (event) => {
        this.lastEvent = event?.type || "UNKNOWN";
        if (event?.snapshot && (!this.snapshot || event.snapshot.observedAt >= this.snapshot.observedAt)) { this.snapshot = event.snapshot; this.engine.update(event.snapshot, event.type); }
      });
      this.bridge.on("GUARD_RELEASED", (event) => {
        if (["intro-start-timeout", "intro-user-cancelled", "intro-user-seek"].includes(event.reason) && this.engine.releaseIntroWait(event.token)) return;
        if (event.token === this.engine.operation?.token) this.engine.abort(`guard-lost:${event.reason}`, event.reason !== "master-binding-changed" || event.detail?.reason === "media-source-changed", event.detail);
      });
      this.bridge.on("EXTENSION_UNAVAILABLE", () => {
        this.persistPlayback({event:"worker-unreachable"});
        this.log("Installed extension unavailable; emergency original restore");
        this.destroy("worker-unreachable");
      });
      this.bridge.on("BRIDGE_TIMEOUT", (payload) => {
        this.persistPlayback({event:"bridge-timeout"});
        this.log(`bridge timeout · ${Math.round(payload?.elapsedMs || 0)} ms`);
        this.engine.abort("bridge-timeout", true);
      });
      this.bridge.start();
      this.connectionHint("document");
      this.onlineWake=()=>this.connectionHint("online");
      this.offlineRecord=()=>this.engine.recordPlayback("connection:offline");
      this.routeRecord=()=>{this.engine.recordPlayback("connection:change");this.connectionHint("online");};
      root.addEventListener("offline",this.offlineRecord);
      root.navigator?.connection?.addEventListener?.("change",this.routeRecord);
      this.visibleWake=()=>{if(!document.hidden)this.connectionHint("visible");};
      root.addEventListener("online",this.onlineWake);
      document.addEventListener("visibilitychange",this.visibleWake);
      this.syncTimer = root.setInterval(() => {
        try {
          this.engine.tick();
          this.engine.recordPlayback("sample");
          if ((this.engine.suspended || this.engine.canRecoverConnection()) && Date.now()-this.lastAutomaticHintAt>=5000) {
            this.lastAutomaticHintAt=Date.now(); this.connectionHint("retry");
          }
        } catch (error) { this.persistPlayback({event:"startup-error",reason:"other"}); this.engine.abort(`sync-error:${error.message}`, true); }
      }, 500);
      root.addEventListener("pagehide", (event) => {
        if (event.persisted) {
          this.engine.suspendAccess(true, "page_reconnecting");
          this.bridge.post("RELEASE_NOW", { reason: "page-cached" });
        } else this.destroy("pagehide");
      });
      root.addEventListener("pageshow", (event) => {
        if (event.persisted) {
          this.bridge.ready = false;
          this.bridge.lastSequence = 0;
          this.wake(); this.bridge.heartbeat();
        }
      });
      this.markDocument();
      this.log("Stage 4 controller started");
    }

    markDocument() {
      if (document.documentElement) document.documentElement.dataset.celikomController = "player-integration-v1";
      else document.addEventListener("DOMContentLoaded", () => this.markDocument(), { once: true });
    }

    handleSnapshot(snapshot, source) {
      if (!snapshot || this.destroyed) return;
      if (this.snapshot && snapshot.observedAt < this.snapshot.observedAt) return;
      const changed = snapshot.track?.id && snapshot.track.id !== this.snapshot?.track?.id;
      this.snapshot = snapshot;
      this.lastEvent = source;
      this.engine.update(snapshot);
      if (changed && (this.engine.suspended || this.engine.canRecoverConnection())) this.connectionHint("track");
    }

    onStorageChanged(changes, areaName) {
      if (areaName !== "local") return;
      if ("enabled" in changes || "testTrackId" in changes) this.settingsRevision++;
      if ("enabled" in changes) { this.persistPlayback({event:changes.enabled.newValue===true?"settings-start":"settings-stop"}); this.enabled = changes.enabled.newValue === true; this.log(this.enabled ? "CELIKOM started" : "CELIKOM stopped"); this.event(this.enabled ? "celikom_started" : "celikom_stopped"); }
      if ("testTrackId" in changes) this.testTrackId = changes.testTrackId.newValue || "";
      if (this.startupError) return;
      this.engine.configure(this.enabled, this.testTrackId);
      if (!this.enabled) this.bridge.post("RELEASE_NOW", { reason: "celikom-stopped" });
    }

    onRuntimeMessage(message, _sender, sendResponse) {
      const type = message && typeof message === "object" ? message.type : null;
      if (type === "CELIKOM_ACCESS_STATE" && _sender?.id === chrome.runtime.id) {
        this.engine.suspendAccess(message.state !== "allowed", message.state === "incident" ? "service_incident" : "access_reconnecting");
        if(message.state==="allowed"&&message.recovered===true)this.engine.recoverConnection();
        sendResponse({ ok: true }); return false;
      }
      if (type === COMMANDS.getControllerStatus || type === COMMANDS.controllerPing) {
        sendResponse({ ok: true, status: this.getDiagnostics() });
        return false;
      }
      if (type === COMMANDS.restoreOriginal) {
        // A stale popup click must not create manual bypass for a song which
        // is already playing as original, or cancel its preparation.
        if (!this.enabled || this.engine.suspended || this.engine.phase !== "REPLACEMENT_ACTIVE" || !this.engine.operation) {
          sendResponse({ ok: true, restored: false }); return false;
        }
        this.lastEvent = "ORIGINAL_RESTORED";
        this.engine.manualRestore();
        this.bridge.post("RELEASE_NOW", { reason: "manual-original" });
        this.event("manual_original");
        sendResponse({ ok: true, stage: 3, restored: true });
        return false;
      }
      if (type === "CELIKOM_ADD_TRACK_OPENED") { this.event("add_track_opened"); sendResponse({ ok: true }); return false; }
      if (type === "CELIKOM_REPLACEMENT_RETRY") {
        if (this.startupError) { sendResponse({ ok: false, error: this.startupError }); return false; }
        this.engine.configure(this.enabled, this.testTrackId, true);
        sendResponse({ ok: true });
        return false;
      }
      return false;
    }

    getPhase() {
      if (!this.enabled) return "STOPPED";
      if (this.startupError) return "ERROR";
      if (!this.bridge.ready) return "CONNECTING";
      if (this.engine.phase !== "IDLE") return this.engine.phase;
      if (this.snapshot?.track?.id && this.snapshot?.player) return "READY";
      return "OBSERVING";
    }

    getDiagnostics() {
      return {
        celikomVersion: chrome.runtime.getManifest().version,
        buildVersion: root.__CELIKOM_PLAYER_CORE_V1__?.VERSION || null,
        stage: 4,
        enabled: this.enabled,
        phase: this.getPhase(),
        startupError: this.startupError,
        settings: { enabled: this.enabled, testTrackId: this.testTrackId, driftThresholdMs: 350 },
        authorizationRefreshCount: this.engine.authorizationRefreshCount,
        active: this.engine.operation ? { generation: this.engine.operation.generation, trackId: this.engine.operation.trackId, mediaId: this.engine.operation.mediaId } : null,
        manualBypass: this.engine.manualBypass,
        replacementError: this.engine.lastError,
        suspended: this.engine.suspended,
        recovering: Boolean(this.engine.retryBlock),
        guardActive: Boolean(this.snapshot?.guard?.active),
        driftMs: this.engine.driftMs,
        preparation: this.engine.phase === "PREPARING" && this.engine.operation ? { stage:this.engine.operation.stage, completeFileJoin:this.engine.operation.completeJoin===true, elapsedMs:Math.max(0,Date.now()-(this.engine.operation.resumeStartedAt||this.engine.operation.startedAt)), stream:this.engine.operation.player?.streamState || null } : null,
        availability: this.engine.negativeResolution?.trackId === this.snapshot?.track?.id ? "unavailable" : this.engine.operation?.asset?.found ? "available" : "unknown",
        replacementPlayer: this.engine.operation?.player?.diagnostics?.() || null,
        playback: { startupHistory: this.engine.startupHistory, activationCount: this.engine.activationCount, restoreCount: this.engine.restoreCount, lastRestore: this.engine.lastRestore, restoreHistory: this.engine.restoreHistory, historyScope:"current-document", timeline:this.engine.playbackHistory, incidents:this.engine.incidents },
        api: { configured: this.apiConfigured, mode: this.testTrackId ? "synthetic-demo" : "remote", replacementId: this.engine.operation?.asset?.replacementId || null },
        track: this.snapshot?.track || null,
        player: this.snapshot?.player || null,
        mediaCandidates: this.snapshot?.mediaCandidates || [],
        bridge: {
          ready: this.bridge.ready,
          healthy: this.bridge.isHealthy(),
          lastSeenAt: this.bridge.lastSeenAt || null,
          protocolVersion: 1,
          bridgeVersion: this.mainVersion
        },
        lastEvent: this.lastEvent,
        lastRecoveryHint:this.lastRecoveryHint,
        page: `${location.origin}${location.pathname}`,
        transitionTrace: this.snapshot?.transitionTrace || [],
        mediaCausality: this.snapshot?.mediaCausality || [],
        recentLog: this.logs.slice(-20)
      };
    }

    connectionHint(reason) {
      if(this.destroyed||!this.enabled||this.startupError)return;
      this.engine.recordPlayback(`connection:${reason}`);
      if(reason!=="document")this.wake();
      if(this.recoveryHintPending)return;
      this.recoveryHintPending=true;
      let timer;
      Promise.race([
        Promise.resolve().then(()=>chrome.runtime.sendMessage({type:"CELIKOM_RECOVERY_HINT",reason,
          needsRecovery:this.engine.suspended||this.engine.canRecoverConnection()})),
        new Promise((_,reject)=>{timer=root.setTimeout(()=>reject(new Error("recovery-hint-timeout")),3000);})
      ]).then(reply=>{
          if(!this.destroyed&&reply?.rechecking){this.lastRecoveryHint={reason,at:Date.now()};this.log(`Connection recheck · ${reason}`);}
        }).catch(()=>undefined).finally(()=>{root.clearTimeout(timer);this.recoveryHintPending=false;if(!this.destroyed&&reason!=="document")this.bridge.heartbeat();});
    }

    wake() {
      if (this.destroyed || this.startupError) return;
      // On extension reload Chrome invalidates the old isolated-world APIs,
      // but its timers/callbacks may still execute until the page is reloaded.
      // An unavailable storage API is not a recoverable playback failure.
      try {
        if (!chrome.storage?.local?.get) {
          this.destroy();
          return;
        }
        this.bridge.connect();
        const revision = this.settingsRevision;
        void chrome.storage.local.get(["enabled", "testTrackId"]).then((stored) => {
          if (this.destroyed || revision !== this.settingsRevision) return;
          this.enabled = stored.enabled === true;
          this.testTrackId = stored.testTrackId || "";
          this.engine.configure(this.enabled, this.testTrackId);
        }).catch((error) => {
          if (/extension context invalidated/i.test(String(error?.message || ""))) {
            this.destroy();
            return;
          }
          this.log(`settings failed: ${error?.message || "unavailable"}`);
        });
      } catch (error) {
        // Chrome can throw synchronously from chrome.storage.local.get() even
        // when the property still exists but its old extension context died.
        this.destroy();
      }
    }

    destroy(reason="controller-destroyed") {
      if (this.destroyed) return;
      this.persistPlayback({event:"controller-destroy",reason,phase:this.getPhase(),trackId:this.snapshot?.track?.id});
      this.destroyed = true;
      root.removeEventListener("online",this.onlineWake);
      root.removeEventListener("offline",this.offlineRecord);
      root.navigator?.connection?.removeEventListener?.("change",this.routeRecord);
      document.removeEventListener("visibilitychange",this.visibleWake);
      // Never allow a dead Chrome extension context to interrupt fail-open.
      // Cleanup must continue even if chrome.runtime.* throws on disable.
      try { this.engine.destroy(); } catch (_error) { /* MAIN fallback below */ }
      root.clearInterval(this.syncTimer);
      try { chrome.runtime.onMessage.removeListener(this.onRuntimeMessage); } catch (_error) { /* invalidated */ }
      try { chrome.storage.onChanged.removeListener(this.onStorageChanged); } catch (_error) { /* invalidated */ }
      try { this.bridge.destroy(); } catch (_error) { /* stale Chrome context */ }
    }
  }

  const controller = new CelikomController();
  Object.defineProperty(root, CONTROLLER_KEY, {
    value: controller,
    configurable: false,
    enumerable: false,
    writable: false
  });
  controller.start().catch((error) => {
    controller.persistPlayback({event:"startup-error",reason:"other"});
    controller.startupError = String(error?.message || error);
    controller.log(`startup failed: ${controller.startupError}`);
  });
})(globalThis);

