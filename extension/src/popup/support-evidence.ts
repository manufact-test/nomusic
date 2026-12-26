// Explicit support submission only. No raw stacks, URLs, credentials or device IDs.
const phases = ['IDLE','STOPPED','READY','OBSERVING','CONNECTING','ERROR','PREPARING','REPLACEMENT_ACTIVE','RESTORING'];
const events = ['tab-lifecycle','sample','prepare','activated','buffer-starved','buffer-resume-wait','buffer-resume-ready','master-seek-wait','master-seek-ready','controller-start','controller-destroy','startup-error','worker-start','worker-pulse','worker-unreachable','bridge-timeout','controller-missing','settings-start','settings-stop','connection:document','connection:online','connection:offline','connection:change','connection:visible','connection:track','connection:retry','restore'];
const reasons = ["state-changed", "manual-original", "controller-destroyed", "explicit-retry", "master-ended", "master-error", "replacement-ended", "bridge-timeout", "bridge-unhealthy", "bridge-request-timeout", "snapshot-stale", "master-clock-stalled", "master-seek-wait", "audio-token-expired", "remote-stream-network", "remote-stream-http", "remote-stream-timeout", "remote-stream-range", "remote-stream-format", "remote-stream-route-blocked", "remote-buffer-error", "remote-buffer-timeout", "replacement-buffer-timeout", "replacement-buffer-starved", "replacement-load-timeout", "replacement-media-error", "replacement-play-blocked", "mid-song-join-timeout", "complete-join-timeout", "api_network_error", "api_server_error", "api_unavailable", "api_access_denied", "api_forbidden", "api_access_missing", "access_reconnecting", "service_incident", "page_reconnecting", "guard-state-changed", "master-binding-changed", "worker-unreachable", "worker-check-timeout", "pagehide", "invalidated", "tab-loading", "tab-navigated", "tab-discarded", "tab-removed", "no-music-tab", "unsupported-page", "stale-page-controller", "controller-start-failed", "controller-start-timeout", "bridge-connect-timeout", "script-injection-failed", "invalid-bootstrap-manifest", "other"];
const mediaEvents = ['play','pause','load'].flatMap(x=>['call:'+x,'return:'+x,'throw:'+x]).concat(['play','playing','pause','waiting','stalled','suspend','emptied','loadstart','loadedmetadata','loadeddata','canplay','canplaythrough','seeking','seeked','ended','error','abort'].map(x=>'event:'+x));
const accessStates = ['refresh_started','refresh_ok','refresh_failed','read_retry','denied','unavailable','recovered','disabled'];
const accessReasons = ['access_rejected','session_rotated','invalid_session','account_disabled','email_unverified','access_denied','auth_network_error','auth_timeout','auth_route_blocked','auth_unavailable','server_denied','grant_expired','service_incident','verified_access'];
const streamPhases = ['idle','source-open','headers','body','retry-wait','buffering','streaming','complete','cached','timeout'];
const uploadPhases = ['connecting','waiting','transferring','server_wait','completed','duplicate','failed','cancelled'];
const id = v => typeof v==='string' && /^[1-9]\d{0,23}$/.test(v) ? v : undefined;
const number = (v,max=86400000,min=0) => typeof v==='number' && Number.isFinite(v) && v>=min && v<=max ? Math.round(v) : undefined;
const pick = (v,values) => values.includes(v) ? v : undefined;
const list = v => Array.isArray(v) ? v : [];
const clean = value => Object.fromEntries(Object.entries(value).filter(([,v])=>v!==undefined));
function flags(input, keys) { return Object.fromEntries(keys.filter(k=>typeof input?.[k]==='boolean').map(k=>[k,input[k]])); }
function media(input, seconds=false) {
  if(!input || typeof input!=='object')return undefined;
  return clean({...flags(input,['paused','seeking','ended','muted']),timeMs:number(seconds?(typeof input.currentTime==='number'?input.currentTime*1000:undefined):input.timeMs),
    durationMs:number(seconds?(typeof input.duration==='number'?input.duration*1000:undefined):input.durationMs),readyState:number(input.readyState,4),networkState:number(input.networkState,3),errorCode:number(input.errorCode,4)});
}
function stream(input, now) {
  if(!input || typeof input!=='object')return undefined;
  return clean({phase:pick(input.phase,streamPhases),receivedBytes:number(input.receivedBytes,67108864),partialBytes:number(input.partialBytes,67108864),
    offset:number(input.offset,67108864),attempts:number(input.attempts,100),httpStatus:number(input.httpStatus,599),bufferAheadMs:number(input.bufferAheadMs),
    progressAgeMs:age(input.lastProgressAt,now),requestAgeMs:age(input.requestAt,now)});
}
function age(at,now) {return typeof at==='number'&&Number.isFinite(at)&&at>0&&at<=now?number(now-at,604800000):undefined;}
function timeline(row,scope,now) {
  if(!row || typeof row!=='object' || age(row.at,now)===undefined)return null;
  let event=row.event,reason=row.reason;
  if(typeof event==='string'&&event.startsWith('restore:')){reason=event.slice(8).replace(/^guard-lost:/,'');event='restore';}
  if(!events.includes(event))return null;
  return clean({ageMs:age(row.at,now),scope,event,reason:reason?pick(reason,reasons)||'other':undefined,phase:pick(row.phase,phases),trackId:id(row.trackId),detectedTrackId:id(row.detectedTrackId),
    ...flags(row,['enabled','healthy','suspended','guard']),master:media(row.master),replacement:media(row.replacement),stream:stream(row.stream,now),
    driftMs:number(row.synchronization?.driftMs,86400000,-86400000)});
}
export function buildSupportEvidence(state, now=Date.now()) {
  state=state&&typeof state==='object'?state:{};
  const mediaRows=list(state.mediaCausality).slice(-64).filter(row=>row && mediaEvents.includes(row.event) && age(row.at,now)!==undefined);
  // Keep the initiating calls/errors alongside recent events, not just the noisy tail.
  const important=mediaRows.filter(r=>/^(call:|throw:)|^event:(error|waiting|stalled|emptied)$/.test(r.event)).slice(-6);
  const selected=[...new Set([...important,...mediaRows.slice(-6)])].sort((a,b)=>a.at-b.at).slice(-12);
  const evidence: any = {schemaVersion:1,capturedAtMs:now,scope:'document-and-local',
    collection:{controllerPresent:state.connection?.controllerPresent===true,originalAvailable:!!state.player,
      replacementAvailable:!!state.replacementPlayer,mediaHistoryAvailable:Array.isArray(state.mediaCausality),
      localHistoryAvailable:Array.isArray(state.playbackJournal?.recent)},
    trackId:id(state.track?.id),
    current:clean({original:media(state.player,true),replacement:media(state.replacementPlayer,true),
      driftMs:number(state.driftMs,86400000,-86400000),stream:stream(state.replacementPlayer?.stream,now)}),
    media:selected.map(row=>clean({ageMs:age(row.at,now),event:row.event,...media(row),...flags(row,['hidden','sourceChanged']),
      trackId:id(row.boundTrackId),resourceRevision:number(row.resourceRevision,1e9),sourceKind:pick(row.sourceKind,['empty','blob','data','network','other']),
      sincePlayMs:number(row.sincePlayMs,604800000),sincePauseMs:number(row.sincePauseMs,604800000),sinceLoadMs:number(row.sinceLoadMs,604800000),
      failure:pick(row.failure,['AbortError','NotAllowedError','NotSupportedError','InvalidStateError','other']),
      callers:[...new Set(list(row.caller).map(x=>pick(x?.hint,['celikom-script','other-extension','yandex-script','other-web-script','unknown'])).filter(Boolean))].slice(0,3),
      bufferedMs:list(row.bufferedMs).slice(0,3).filter(r=>Array.isArray(r)&&r.length===2&&number(r[0])!==undefined&&number(r[1])!==undefined&&r[1]>=r[0]).map(r=>r.map(x=>Math.round(x)))})),
    timeline:[...list(state.playback?.timeline).slice(-4).map(r=>timeline(r,'document',now)),
      ...list(state.playbackJournal?.recent).slice(-4).map(r=>timeline(r,'local',now)),
      ...list(state.playbackJournal?.incidents).slice(-4).map(r=>timeline(r,'incident',now))].filter(Boolean).sort((a,b)=>b.ageMs-a.ageMs),
    access:list(state.accessHistory).slice(-6).filter(r=>r&&accessStates.includes(r.state)&&accessReasons.includes(r.reason)&&age(r.at,now)!==undefined)
      .map(r=>({ageMs:age(r.at,now),state:r.state,reason:r.reason})),
    uploads:list(state.uploads).slice(0,2).flatMap(task=>list(task?.events).slice(-3).filter(r=>r&&uploadPhases.includes(r.phase)&&age(r.at,now)!==undefined)
      .map(r=>clean({ageMs:age(r.at,now),trackId:id(task.trackId),phase:r.phase,percent:number(r.percent,100),sent:number(r.sent,33554432),httpStatus:number(r.httpStatus,599)}))),
    truncated:mediaRows.length>selected.length || list(state.playback?.timeline).length>4 || list(state.playbackJournal?.recent).length>4 || list(state.playbackJournal?.incidents).length>4 || list(state.accessHistory).length>6 || list(state.uploads).length>2 || list(state.uploads).some(t=>list(t?.events).length>3)};
  return clean(evidence);
}

export function boundSupportReport(report, maxBytes=6500) {
  const d=report.diagnostics, e=d.extension;
  const bytes=()=>new TextEncoder().encode(JSON.stringify(report)).length;
  // Preserve current state and coverage flags; shorten only explicit diagnostic histories.
  while(bytes()>maxBytes) {
    const candidates=[e?.media,e?.timeline,d.trace,d.network,e?.access,e?.uploads].filter(Array.isArray);
    const rows=candidates.find(x=>x.length>1)||candidates.find(x=>x.length);
    if(!rows)break;
    rows.shift();if(e)e.truncated=true;
  }
  return report;
}
