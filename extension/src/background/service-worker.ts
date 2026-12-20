import { createPopupWorkspace } from "./popup-workspace.js";
import { buildSupportReport } from "../popup/song-report.js";
import { startAccessError } from "../auth/start-access.js";
import { redactDiagnostics, publicPlaybackState } from "../auth/diagnostic-access.js";
import { COMMANDS, normalizeEnabled, type ExtensionState } from "../shared/messages.js";
import { createControllerBootstrap } from "./controller-bootstrap.js";
import { createApiBroker } from "../api/api-broker.js";
import { createAuthBroker } from "../auth/auth-broker.js";
import { createActionIcon } from "./action-icon.js";
import { createMusicTabs } from "./music-tabs.js";
import { registerTabRecovery } from "./tab-recovery.js";
import { createUploadBroker } from "./upload-broker.js";
import { createPlaybackJournal } from "./playback-journal.js";
import { createUploadJournal } from "../upload/upload-journal.js";

const popupWorkspace = createPopupWorkspace(chrome);
chrome.action.onClicked?.addListener(tab => { void popupWorkspace.open(tab).catch(() => undefined); });

const VERSION = chrome.runtime.getManifest().version;
const DEFAULT_STATE: ExtensionState = Object.freeze({
  enabled: false,
  phase: "STOPPED",
  version: VERSION
});
const bootstrap = createControllerBootstrap(chrome);
const musicTabs = createMusicTabs(chrome, bootstrap);
const userAuth = createAuthBroker(chrome);
const actionIcon = createActionIcon(chrome);
const resolveApi = createApiBroker(chrome, { withAccess: userAuth.withEntitledAccess, withReadAccess: userAuth.withEntitledReadAccess, warmPublicConfig: true });
const uploadBroker = createUploadBroker(chrome);
const uploadJournal = createUploadJournal(chrome.storage.local);
const playbackJournal = createPlaybackJournal(chrome.storage.local);
void playbackJournal.record({event:"worker-start"});
const UPLOAD_STATE_KEY = "celikom_background_upload_v1";
let uploadStatusQueue = Promise.resolve();
let intentGeneration = 0;
let accessCheck: Promise<string> | null = null;
let accessValidUntil = 0;
let accessRetryAt = 0;
let connectivityLeaseTimer = null;
function clearConnectivityLeaseTimer() {
  if (connectivityLeaseTimer !== null) { clearTimeout(connectivityLeaseTimer); connectivityLeaseTimer = null; }
}
// A VPN route may change without a Chrome online/visibility event. The next
// bounded authorization retry must discard GET transport from the old route.
let resetTransportOnRetry = false;
let accessEpoch = 0;
let lastPagePulseAt = 0, lastRecoveryHintAt = 0, lastRecoveryHintReason = "";
async function playbackAccess(force = false): Promise<string> {
  if (!force && accessValidUntil > Date.now()) return "allowed";
  if (accessRetryAt > Date.now()) return "unavailable";
  const generation = intentGeneration;
  const epoch = accessEpoch;
  if (!accessCheck) {
    if (resetTransportOnRetry) {
      resetTransportOnRetry = false;
      userAuth.resetTransport?.(); resolveApi.resetTransport?.();
    }
    const pending = userAuth.entitlement().then((result) => {
    if (generation !== intentGeneration || epoch !== accessEpoch) return "unavailable";
    if (!result.allowed) {
      accessValidUntil = 0; clearConnectivityLeaseTimer();
      void userAuth.recordAccessDecision?.("denied", result.reason === "service_incident" ? "service_incident" : "server_denied");
      return result.reason === "service_incident" ? "incident" : "denied";
    }
    accessValidUntil = result.source === "promo" && result.valid_until === null ? Date.now() + 10000 : Math.min(Date.now() + 10000, Date.parse(result.valid_until));
    clearConnectivityLeaseTimer();
    if (accessValidUntil <= Date.now()) { void userAuth.recordAccessDecision?.("denied", "grant_expired"); return "denied"; }
    // A confirmed server decision, not a browser online hint, releases an
    // access suspension. The existing heartbeat continues to enforce auth.
    if (accessRetryAt > 0) {
      accessRetryAt = 0;
      void userAuth.recordAccessDecision?.("recovered", "verified_access");
      void musicTabs.send({ type: "CELIKOM_ACCESS_STATE", state: "allowed", recovered: true }).catch(() => undefined);
    }
    return "allowed";
  }).catch((error) => {
    if (generation !== intentGeneration || epoch !== accessEpoch) return "unavailable";
    if (["invalid_session", "account_disabled", "email_unverified", "access_denied"].includes(error?.message)) {
      void userAuth.recordAccessDecision?.("denied", error.message);
      accessValidUntil = 0; clearConnectivityLeaseTimer(); return "denied";
    }
    void userAuth.recordAccessDecision?.("unavailable", ["auth_network_error", "auth_timeout", "auth_route_blocked"].includes(error?.message) ? error.message : "auth_unavailable");
    resetTransportOnRetry = true;
    accessRetryAt = Date.now() + 5000; return accessValidUntil > Date.now() ? "allowed" : "unavailable";
  }).finally(() => { if (accessCheck === pending) accessCheck = null; });
    accessCheck = pending;
  }
  return accessCheck;
}

function resetConnectivity(tabId = null) {
  const notify = state => Number.isInteger(tabId)
    ? chrome.tabs.sendMessage(tabId,{type:"CELIKOM_ACCESS_STATE",state,recovered:state==="allowed"}).catch(()=>undefined)
    : musicTabs.send({type:"CELIKOM_ACCESS_STATE",state,recovered:state==="allowed"}).catch(()=>undefined);
  // A route hint does not revoke a still-valid server grant. Keep only its
  // ORIGINAL deadline (max 10s), never extend it without a fresh server decision.
  if (accessValidUntil <= Date.now()) actionIcon.clear();
  clearConnectivityLeaseTimer();
  accessEpoch++; accessRetryAt = 0; accessCheck = null; resetTransportOnRetry = false;
  userAuth.resetTransport?.(); resolveApi.resetTransport?.();
  const epoch = accessEpoch, generation = intentGeneration;
  void (async () => {
    if (!await readEnabled() || epoch !== accessEpoch || generation !== intentGeneration) return;
    if (accessValidUntil > Date.now()) {
      connectivityLeaseTimer = setTimeout(() => {
        if (epoch !== accessEpoch || generation !== intentGeneration) return;
        connectivityLeaseTimer = null;
        void (async () => {
          if (accessValidUntil > Date.now() || !await readEnabled()
            || epoch !== accessEpoch || generation !== intentGeneration) return;
          actionIcon.clear(); await notify("unavailable");
        })().catch(() => undefined);
      }, accessValidUntil - Date.now());
    } else await notify("unavailable");
    const access = await playbackAccess(true);
    if (epoch !== accessEpoch || generation !== intentGeneration || !await readEnabled()) return;
    if (access === "denied") { actionIcon.clear(); void userAuth.recordAccessDecision?.("disabled", "server_denied"); await chrome.storage.local.set({ enabled: false }); return; }
    // A transient failure may consume the existing grant, but is not a
    // verified recovery and cannot renew the deadline or restart a decoder.
    if (access === "allowed" && accessRetryAt > 0) return;
    await notify(access);
  })().catch(() => undefined);
}
// Connectivity events are hints to revalidate, never permission to play offline.
if (typeof globalThis.addEventListener === "function") {
  globalThis.addEventListener("online", resetConnectivity);
  globalThis.addEventListener("offline", resetConnectivity);
}

async function readEnabled(): Promise<boolean> {
  const stored = await chrome.storage.local.get("enabled");
  return normalizeEnabled(stored.enabled);
}

registerTabRecovery(chrome, bootstrap, readEnabled, {record:playbackJournal.record});

async function readControllerStatus(retry = false) {
  return musicTabs.connection(retry);
}

async function readState(retry = false, full = false): Promise<ExtensionState> {
  const enabled = await readEnabled();
  const connection = await readControllerStatus(retry);
  const controller = connection.status;
  const state: ExtensionState = {
    ...DEFAULT_STATE,
    ...controller,
    enabled,
    phase: enabled ? connection.error ? "ERROR" : controller?.phase || "CONNECTING" : "STOPPED",
    version: VERSION,
    network: [...(userAuth.networkDiagnostics?.() || []),...(resolveApi.networkDiagnostics?.() || [])].sort((a,b)=>a.at-b.at).slice(-24),
    connection: {
      controllerPresent: Boolean(controller),
      recovered: connection.recovered || false,
      error: connection.error || null,
      detail: connection.detail || null
    },
    bridge: controller?.bridge || { ready: false, healthy: false },
    track: controller?.track || null
  };
  actionIcon.showFor(connection.tabId,enabled && !connection.error && state.bridge?.healthy===true && !state.startupError && !state.replacementError && !state.suspended && !["ERROR","CONNECTING"].includes(state.phase));
  if (full) {
    if (!controller || connection.error) void playbackJournal.record({event:"controller-missing", enabled, reason:connection.error}, connection.tabId);
    state["accessHistory"] = await userAuth.accessDiagnostics?.() || [];
    state["playbackJournal"] = await playbackJournal.snapshot();
  }
  return full ? state : publicPlaybackState(state) as ExtensionState;
}

async function sendToActiveTab(message: object): Promise<unknown> {
  return musicTabs.send(message);
}

chrome.runtime.onInstalled.addListener(async () => {
  const stored = await chrome.storage.local.get("enabled");
  if (typeof stored.enabled !== "boolean") await chrome.storage.local.set({ enabled: DEFAULT_STATE.enabled });
  await userAuth.installationId();
  await bootstrap.ensureOpenTabs();
});

chrome.runtime.onStartup.addListener(() => {
  void bootstrap.ensureOpenTabs().catch(() => undefined);
});

chrome.runtime.onMessage.addListener((message: unknown, sender, sendResponse) => {
  const type = typeof message === "object" && message !== null && "type" in message
    ? (message as { type?: unknown }).type
    : null;

  // Only the original extension popup can perform privileged UI actions.
  const trustedUi = sender?.id === chrome.runtime.id &&
    sender?.url === chrome.runtime.getURL("popup/popup.html");

  // Only the extension-owned popup may inspect or change user intent.
  // Content scripts have a separate, narrowly scoped heartbeat/API channel.
  const popupCommand = [COMMANDS.reloadMismatchedPlayer, COMMANDS.getStatus, COMMANDS.setEnabled, COMMANDS.setTestTrack,
    COMMANDS.restoreOriginal, "CELIKOM_DIAGNOSTICS_GET", "CELIKOM_SUPPORT_STATUS_GET", "CELIKOM_ADD_TRACK_OPENED", "CELIKOM_AUTH"].includes(type as string);
  if (popupCommand && !trustedUi) {
    sendResponse({ ok: false, error: "invalid_sender" }); return false;
  }

  if (type === "CELIKOM_UPLOAD_STATUS") {
    if (sender?.id !== chrome.runtime.id ||
        sender?.url !== chrome.runtime.getURL("popup/upload-worker.html")) {
      sendResponse({ok:false,error:"invalid_sender"}); return false;
    }
    const report = message as {id?:unknown;trackId?:unknown;phase?:unknown;percent?:unknown;code?:unknown;sent?:unknown;httpStatus?:unknown;retryAfterSeconds?:unknown};
    const phases = ["connecting","waiting","transferring","server_wait","completed","duplicate","failed","cancelled"];
    if (typeof report.id !== "string" ||
        !/^[a-f0-9]{8}-[a-f0-9]{4}-[1-8][a-f0-9]{3}-[89ab][a-f0-9]{3}-[a-f0-9]{12}$/i.test(report.id) ||
        typeof report.trackId !== "string" || !/^[1-9]\d{0,23}$/.test(report.trackId) ||
        !phases.includes(String(report.phase))) {
      sendResponse({ok:false,error:"invalid_report"}); return false;
    }
    const data = {
      id: report.id, trackId: report.trackId, phase: String(report.phase),
      percent: Number.isInteger(report.percent) ? Math.min(100,Math.max(0,Number(report.percent))) : 0,
      code: typeof report.code === "string" && /^[a-z0-9_]{2,40}$/.test(report.code) ? report.code : "",
      httpStatus:Number.isInteger(report.httpStatus)&&Number(report.httpStatus)>=0&&Number(report.httpStatus)<=599?Number(report.httpStatus):0,
      retryAt:Number.isInteger(report.retryAfterSeconds)&&Number(report.retryAfterSeconds)>0&&Number(report.retryAfterSeconds)<=3600?Date.now()+Number(report.retryAfterSeconds)*1000:0,
      at: Date.now()
    };
    uploadStatusQueue = uploadStatusQueue.catch(()=>{}).then(async()=>{
      await chrome.storage.local.set({[UPLOAD_STATE_KEY]:data});
      await uploadJournal.record(data.id,data.phase,{trackId:data.trackId,percent:data.percent,
        code:data.code,httpStatus:Number(report.httpStatus)||0,
        sent:Number.isSafeInteger(report.sent)?Number(report.sent):0});
    });
    void uploadStatusQueue.then(()=>sendResponse({ok:true})).catch(()=>sendResponse({ok:false,error:"upload_journal_unavailable"}));
    return true;
  }

  if (type === "CELIKOM_UPLOAD_BEGIN" || type === "CELIKOM_UPLOAD_CANCEL") {
    if (!trustedUi) { sendResponse({ok:false,error:"invalid_sender"}); return false; }
    const data = message as {task?:{id?:unknown};id?:unknown};
    const action = type === "CELIKOM_UPLOAD_BEGIN"
      ? uploadBroker.begin(data.task)
      : uploadBroker.cancel(data.id);
    void action.then(sendResponse).catch(() =>
      sendResponse({ok:false,error:"upload_background_unavailable"}));
    return true;
  }

  if (type === "CELIKOM_AUTH") {
    if (!trustedUi) {
      sendResponse({ ok: false, error: "invalid_sender" }); return false;
    }
    const m = message as { action?: unknown };
    if (typeof m.action !== "string") { sendResponse({ ok: false, error: "invalid_request" }); return false; }
    if (m.action === "logout" || m.action === "login" || m.action === "verify-email") {
      intentGeneration++;
      actionIcon.clear();
      accessValidUntil = 0; clearConnectivityLeaseTimer();
      accessRetryAt = 0;
      void chrome.storage.local.set({ enabled: false });
    }
    if (m.action === "promo-redeem") { accessValidUntil = 0; accessRetryAt = 0; }
    void userAuth.perform(m.action, message as object).then(sendResponse)
      .catch(() => sendResponse({ ok: false, error: "auth_unavailable" }));
    return true;
  }

  if (type==="CELIKOM_PLAYBACK_RECORD") {
    let valid=false;
    try { valid=sender?.id===chrome.runtime.id && Number.isInteger(sender.tab?.id)
      && new URL(sender?.url||"").origin==="https://music.yandex.ru"; } catch {}
    if (!valid) {sendResponse({ok:false});return false;}
    void playbackJournal.record((message as {entry?:unknown}).entry,sender.tab.id)
      .then(()=>sendResponse({ok:true})).catch(()=>sendResponse({ok:false}));
    return true;
  }

  if(type==="CELIKOM_RECOVERY_HINT"){
    let valid=false;try{valid=sender?.id===chrome.runtime.id&&new URL(sender?.url||"").origin==="https://music.yandex.ru";}catch{}
    const hint=message as {reason?:unknown;needsRecovery?:unknown};
    if(!valid||!["document","visible","online","track","retry"].includes(String(hint.reason))){sendResponse({ok:false});return false;}
    const receivedAt=Date.now(),idle=lastPagePulseAt>0&&receivedAt-lastPagePulseAt>5000;
    void (async()=>{
      if(!await readEnabled()){sendResponse({ok:true,rechecking:false});return;}
      const now=Date.now();
      const needed=hint.reason==="online"||hint.needsRecovery===true||idle||accessRetryAt>now;
      const duplicate=(hint.reason===lastRecoveryHintReason&&now-lastRecoveryHintAt<1000)
        || (["track","retry"].includes(String(hint.reason)) && (accessCheck!==null || now-lastRecoveryHintAt<5000));
      if(needed&&!duplicate){lastRecoveryHintAt=now;lastRecoveryHintReason=String(hint.reason);resetConnectivity(sender.tab?.id);}
      lastPagePulseAt=now;sendResponse({ok:true,rechecking:needed&&!duplicate});
    })().catch(()=>sendResponse({ok:false}));return true;
  }

  if (type === "CELIKOM_CONTEXT_PING") {
    // Respond only to the extension's own content script on Yandex Music.
    // The actual installed worker, not an abandoned content script, is the
    // authority for whether MAIN can keep the original audio muted.
    let validOrigin = false;
    try { validOrigin = new URL(sender?.url || "").origin === "https://music.yandex.ru"; }
    catch (_error) { /* denied */ }
    if (sender?.id !== chrome.runtime.id || !validOrigin) {
      sendResponse({ ok: false }); return false;
    }
    // Worker liveness must not wait for network authorization. MAIN's safety
    // lease continues only while this installed worker answers; denial still
    // asynchronously disables the controller and restores original playback.
    sendResponse({ ok: true, version: VERSION });
    lastPagePulseAt=Date.now();
    const pulse = message as { enabled?: unknown; healthy?: unknown; phase?: unknown; replacementError?: unknown; suspended?: unknown; startupError?: unknown };
    void playbackJournal.record({event:"worker-pulse",phase:pulse.phase,enabled:pulse.enabled,healthy:pulse.healthy,suspended:pulse.suspended},sender.tab?.id);
    const connected=pulse.enabled === true && pulse.healthy === true && pulse.replacementError !== true && pulse.suspended !== true && !pulse.startupError && !["ERROR","CONNECTING"].includes(String(pulse.phase));
    // An unhealthy page must turn gray immediately, even while auth is pending.
    if(!connected)actionIcon.update(sender.tab?.id,false);
    void (async () => {
      if (!await readEnabled()) { actionIcon.clear(); return; }
      const epoch = accessEpoch;
      const access = await playbackAccess();
      if (epoch !== accessEpoch || !await readEnabled()) return;
      if (access === "denied") { actionIcon.clear(); void userAuth.recordAccessDecision?.("disabled", "server_denied"); await chrome.storage.local.set({ enabled: false }); return; }
      await chrome.tabs.sendMessage(sender.tab?.id, { type: "CELIKOM_ACCESS_STATE", state: access }).catch(() => undefined);
      if (access !== "allowed") { actionIcon.update(sender.tab?.id, false); return; }
      void resolveApi.warmPublicConfig?.();
      actionIcon.update(sender.tab?.id, connected);
    })().catch(() => actionIcon.update(sender.tab?.id, false));
    return false;
  }

  if (type === "CELIKOM_API_RESOLVE" || type === "CELIKOM_API_EVENT") {
    void resolveApi(message, sender).then(sendResponse).catch(() => sendResponse({ ok: false, error: "api_unavailable" }));
    return true;
  }

  if (type === "CELIKOM_SUPPORT_STATUS_GET") {
    // Popup-only limited snapshot: private full diagnostic access is NOT granted.
    void readState(false,true).then(state => sendResponse({
      ...publicPlaybackState(state),
      supportReport: buildSupportReport(state, VERSION),
      network: (state.network || []).filter(row =>
        ["config","auth/me","entitlement","tracks/version-status","resolve","rewards"].includes(row.endpoint)
      ).slice(-20).map(row => ({endpoint:row.endpoint,httpStatus:row.httpStatus,
        result:row.result,elapsedMs:row.elapsedMs,at:row.at}))
    })).catch(() => sendResponse({ok:false,error:"status_unavailable"}));
    return true;
  }
  if (type === "CELIKOM_DIAGNOSTICS_GET") {
    void userAuth.withDiagnosticsAccess(async () => redactDiagnostics({...await readState(false,true),uploads:await uploadJournal.snapshot()}))
      .then(state => sendResponse({ok:true,state})).catch(() => sendResponse({ok:false,error:"access_denied"}));
    return true;
  }
  if (type === COMMANDS.reloadMismatchedPlayer) {
    void musicTabs.reloadMismatchedPlayer(message).then(sendResponse);
    return true;
  }
  if (type === COMMANDS.getStatus) {
    void readState().then(sendResponse);
    return true;
  }
  if (type === COMMANDS.setEnabled) {
    const enabled = normalizeEnabled((message as { enabled?: unknown }).enabled);
    const generation = ++intentGeneration;
    void (async () => {
      accessValidUntil = 0; clearConnectivityLeaseTimer();
      accessRetryAt = 0;
      if (enabled) {
        // Explicit retry discards stale read checks retained by the worker
        // after a popup closes; existing POSTs are never automatically replayed.
        accessEpoch++; accessCheck = null; resetTransportOnRetry = false;
        userAuth.resetTransport?.(); resolveApi.resetTransport?.();
        void resolveApi.warmPublicConfig?.();
        const preview = await userAuth.perform("account-preview", {});
        if (preview.localSession === false) {
          sendResponse({ ...DEFAULT_STATE, accessError: "sign_in_required" }); return;
        }
        const connection = await readControllerStatus(true);
        if (!connection.status?.track?.id || !connection.status?.player) {
          sendResponse({ ...await readState(), accessError: "track_required" }); return;
        }
        try {
          const result = await userAuth.entitlement(true);
          if (!result.allowed && result.reason !== "service_incident") { sendResponse({ ...await readState(), accessError: result.reason }); return; }
          if (result.reason === "service_incident") await musicTabs.send({ type: "CELIKOM_ACCESS_STATE", state: "incident" });
        } catch (error) { sendResponse({ ...await readState(), accessError: startAccessError((error as Error)?.message) }); return; }
      }
      // A delayed Start must never undo a later Stop/login/logout.
      if (generation !== intentGeneration) { sendResponse(await readState()); return; }
      await chrome.storage.local.set({ enabled });
      if (!enabled) actionIcon.clear();
      if (enabled) await sendToActiveTab({ type: COMMANDS.retryReplacement });
      sendResponse(await readState(enabled));
    })().catch(() => sendResponse({ ...DEFAULT_STATE, accessError: "auth_unavailable" }));
    return true;
  }
  if (type === COMMANDS.setTestTrack) {
    const raw = String((message as { trackId?: unknown }).trackId || "").trim();
    if (raw && !/^\d{1,24}$/.test(raw)) { sendResponse({ ok: false, error: "invalid-track-id" }); return false; }
    void chrome.storage.local.set({ testTrackId: raw }).then(async () => sendResponse(await readState()));
    return true;
  }
  if (type === COMMANDS.restoreOriginal) {
    // Preserve the latest explicit bypass even if an earlier Start is awaiting access.
    intentGeneration++;
    void sendToActiveTab({ type: COMMANDS.restoreOriginal }).then((result) => sendResponse(result || { ok: true }));
    return true;
  }
  if (type === "CELIKOM_ADD_TRACK_OPENED") { void sendToActiveTab({ type }).then(sendResponse); return true; }
  return false;
});

