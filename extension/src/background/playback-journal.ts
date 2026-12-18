// Device-local, bounded recovery evidence. Never persist URLs, metadata text,
// runtime error strings, credentials, response bodies or audio bytes.
const KEY = "celikom_playback_journal_v1";
const events = new Set(["tab-lifecycle", "sample", "prepare", "activated", "buffer-starved", "buffer-resume-wait", "buffer-resume-ready", "master-seek-wait", "master-seek-ready", "controller-start", "controller-destroy", "startup-error", "worker-start", "worker-pulse", "worker-unreachable", "bridge-timeout", "controller-missing", "settings-start", "settings-stop", "connection:document", "connection:online", "connection:offline", "connection:change", "connection:visible", "connection:track", "connection:retry", "restore"]);
const phases = new Set(["IDLE", "STOPPED", "READY", "OBSERVING", "CONNECTING", "ERROR", "PREPARING", "REPLACEMENT_ACTIVE", "RESTORING"]);
const streamPhases = new Set(["idle", "source-open", "headers", "body", "retry-wait", "buffering", "streaming", "complete", "cached", "timeout"]);
const reasons = new Set(["state-changed", "manual-original", "controller-destroyed", "explicit-retry", "master-ended", "master-error", "replacement-ended", "bridge-timeout", "bridge-unhealthy", "bridge-request-timeout", "snapshot-stale", "master-clock-stalled", "master-seek-wait", "audio-token-expired", "remote-stream-network", "remote-stream-http", "remote-stream-timeout", "remote-stream-range", "remote-stream-format", "remote-stream-route-blocked", "remote-buffer-error", "remote-buffer-timeout", "replacement-buffer-timeout", "replacement-buffer-starved", "replacement-load-timeout", "replacement-media-error", "replacement-play-blocked", "mid-song-join-timeout", "complete-join-timeout", "api_network_error", "api_server_error", "api_unavailable", "api_access_denied", "api_forbidden", "api_access_missing", "access_reconnecting", "service_incident", "page_reconnecting", "guard-state-changed", "master-binding-changed", "worker-unreachable", "worker-check-timeout", "pagehide", "invalidated", "tab-loading", "tab-navigated", "tab-discarded", "tab-removed", "no-music-tab", "unsupported-page", "stale-page-controller", "controller-start-failed", "controller-start-timeout", "bridge-connect-timeout", "script-injection-failed", "invalid-bootstrap-manifest", "other"]);
const number = (v, max=1e13) => Number.isFinite(v) && Math.abs(v)<=max ? Math.round(v) : null;
export function playbackJournalEntry(input, tabId = null, now = Date.now()) {
  if (!input || typeof input !== "object") return null;
  let event = input.event, reason = input.reason;
  if (typeof event === "string" && event.startsWith("restore:")) { reason=event.slice(8).replace(/^guard-lost:/, ""); event="restore"; }
  if (!events.has(event)) return null;
  const row = {at:now, event, tabId:Number.isSafeInteger(tabId)?tabId:null,
    documentId:typeof input.documentId==="string" && /^[a-f0-9-]{16,80}$/i.test(input.documentId)?input.documentId:null,
    phase:phases.has(input.phase)?input.phase:null,
    trackId:typeof input.trackId==="string" && /^[1-9]\d{0,23}$/.test(input.trackId)?input.trackId:null,
    generation:number(input.generation), enabled:input.enabled===true, healthy:input.healthy===true,
    suspended:input.suspended===true, guard:input.guard===true,
    reason:reason ? reasons.has(reason)?reason:"other":null};
  for (const key of ["master", "replacement"]) {
    const value=input[key];
    row[key]=value && typeof value==="object" ? {timeMs:number(value.timeMs), readyState:number(value.readyState,4),
      paused:value.paused===true, seeking:value.seeking===true} : null;
  }
  const stream=input.stream;
  row["stream"]=stream && typeof stream==="object" ? {
    phase:streamPhases.has(stream.phase)?stream.phase:null, offset:number(stream.offset), receivedBytes:number(stream.receivedBytes),
    partialBytes:number(stream.partialBytes), lastProgressAt:number(stream.lastProgressAt),
    requestAt:number(stream.requestAt), rangeDeadlineAt:number(stream.rangeDeadlineAt), recoveryUntil:number(stream.recoveryUntil), httpStatus:number(stream.httpStatus,599),
    bufferAheadMs:number(stream.bufferAheadMs), attempts:number(stream.attempts,3)
  } : null;
  return row;
}
export function createPlaybackJournal(storage) {
  let pending = Promise.resolve();
  const last = new Map();
  async function read() {
    try {
      const stored=(await storage?.get(KEY))?.[KEY];
      const clean=rows=>Array.isArray(rows)?rows.filter(row=>Number.isFinite(row?.at) && row.at>Date.now()-7*86400000 && row.at<=Date.now())
        .slice(-128).map(row=>playbackJournalEntry(row,row.tabId,row.at)).filter(Boolean):[];
      return {recent:clean(stored?.recent).slice(-96), incidents:clean(stored?.incidents).slice(-24)};
    } catch { return {recent:[], incidents:[]}; }
  }
  function record(input, tabId=null) {
    const row=playbackJournalEntry(input,tabId);
    if (!row || !storage) return Promise.resolve();
    if (["sample","worker-pulse","controller-missing"].includes(row.event)) {
      const key=`${row.tabId}:${row.event}`, old=last.get(key);
      const shape=JSON.stringify({...row,at:0,
        master:row.master?{...row.master,timeMs:0}:null, replacement:row.replacement?{...row.replacement,timeMs:0}:null});
      if (old && old.shape===shape && row.at-old.at<10000) return Promise.resolve();
      if(last.size>48)last.clear();
      last.set(key,{shape,at:row.at});
    }
    pending=pending.catch(()=>{}).then(async()=>{
      const data=await read();
      data.recent=[...data.recent,row].slice(-96);
      if (["tab-lifecycle","restore","buffer-starved","buffer-resume-wait","master-seek-wait","controller-destroy","startup-error","worker-unreachable","bridge-timeout","controller-missing"].includes(row.event))
        data.incidents=[...data.incidents,row].slice(-24);
      await storage.set({[KEY]:data});
    }).catch(()=>{});
    return pending;
  }
  return {record,snapshot:async()=>{await pending;return read();}};
}
