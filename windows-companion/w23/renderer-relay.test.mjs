import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import vm from "node:vm";

const bundle = fs.readFileSync(new URL("./dist/renderer.js", import.meta.url), "utf8");
const origin = "https://api.celikom.example";
const expiry = Math.floor((Date.now()+120000)/1000);
const makeGrant = (id="123") => ({
  trackId:id,approved:true,entitled:true,mimeType:"audio/mpeg",
  audioUrl:origin+"/api/v1/audio/"+id+"?token="+"a".repeat(64)+"&expires="+expiry,
  expiresAt:expiry*1000
});
const makeGrantWithExpiry = (id, expiresAt, token="a") => {
  const expirySeconds=Math.floor(expiresAt/1000);
  const normalizedExpiresAt=expirySeconds*1000;
  return {
    trackId:id,approved:true,entitled:true,mimeType:"audio/mpeg",
    audioUrl:origin+"/api/v1/audio/"+id+"?token="+token.repeat(64)+
      "&expires="+expirySeconds,
    expiresAt:normalizedExpiresAt
  };
};
function createRenderer({
  hostname="desktop",protocol="musicapplication:",originValue="null",withPlayer=false,clock=Date
}={}) {
  const logs=[],handlers={},intervals=[];
  const downloadInfo = (id,batch=false) => {
    const url=batch && String(id)==="456"?"https://official.yandex.example/next":"https://official.yandex.example/stream";
    return {trackId:String(id),key:"yandex-drm",url,urls:[url],codec:"aac"};
  };
  class Resource {
    async getFileInfo(params) {
      const id=params?.trackId ?? params?.entity?.data?.meta?.id;
      return {responseTime:13,downloadInfo:downloadInfo(String(id))};
    }
    async getFileInfoBatch(params) {
      const raw=Array.isArray(params?.trackIds)?params.trackIds:
        typeof params?.trackIds==="string"?params.trackIds.split(","):[];
      return {downloadInfos:raw.map(id=>downloadInfo(String(id),true))};
    }
    async getFileInfoBatchRequest(params) { return this.getFileInfoBatch(params); }
    async getMediaSource(params) {
      const result=await this.getFileInfo(params);
      return {src:result.downloadInfo.urls[0],url:result.downloadInfo.url};
    }
    async getMediaSourceBatch(params) {
      const ids=(params?.entities||[]).map(entity=>String(entity?.data?.meta?.id||""));
      const result=await this.getFileInfoBatchRequest({trackIds:ids.join(",")});
      return result.downloadInfos.map(item=>({src:item.urls[0]}));
    }
    pause() {return "YANDEX_PAUSED"}
    seek() {return "YANDEX_SEEKED"}
  }
  class MediaProvider {
    constructor() { this.getFileInfoProvider=new Resource(); }
    getMediaSource(params) { return this.getFileInfoProvider.getMediaSource(params); }
    getMediaSourceBatch(params) { return this.getFileInfoProvider.getMediaSourceBatch(params); }
  }
  class YandexMediaPlayer {
    constructor() { this.mediaProvider=new MediaProvider(); }
    getMediaSource(params) { return this.mediaProvider.getMediaSource(params); }
    reload(entity) { return this.getMediaSource({entity,disableCache:true}); }
  }
  class CrossMediaController {
    constructor() {
      this.firstMediaPlayer=new YandexMediaPlayer();
      this.secondMediaPlayer=new YandexMediaPlayer();
      this.currentMediaPlayer=this.firstMediaPlayer;
    }
  }
  const originalPause=Resource.prototype.pause,originalSeek=Resource.prototype.seek;
  class NativeYandexPlayer {
    constructor({trackId="123",status="playing",position=57.1}={}) {
      this.reloadReasons=[];
      this.mediaSources=[];
      const cross=new CrossMediaController();
      const currentMediaPlayer={value:cross};
      const mediaPlayersStore={value:{audio:cross}};
      this.mediaController={currentMediaPlayer,mediaPlayersStore};
      this.snapshot={
        queueState:{currentEntity:{value:{entity:{data:{meta:{id:trackId}}}}}},
        playerState:{status:{value:status},progress:{value:{position}}},
        currentMediaPlayer,mediaPlayersStore
      };
    }
    get playbackState() { return this.snapshot; }
    get state() { return this.playbackState; }
    async reloadEntity(reason) {
      this.reloadReasons.push(reason);
      const entity=this.state.queueState.currentEntity.value.entity;
      const cross=this.mediaController.currentMediaPlayer.value;
      const source=await cross.currentMediaPlayer.reload(entity);
      this.mediaSources.push(source.src);
      return source;
    }
  }
  const requireFn=id=>id==="native-resource"?{Resource}:
    id===7123 && withPlayer?{VE:NativeYandexPlayer}:null;
  requireFn.m={"native-resource":function resourceFactory(){return '"get-file-info"';}};
  if(withPlayer)requireFn.m[7123]=function actualYandexPlaybackFactory(){};
  const chunks=[];
  chunks.push=packet=>{packet[2](requireFn);return 1;};
  chunks.pop=()=>null;
  const window={
    location:{hostname,protocol,origin:originValue},
    webpackChunk_N_E:chunks,
    addEventListener:(type,fn)=>{handlers[type]=fn;}
  };
  const context={
    window,console:{info:(...args)=>logs.push(args.join(" "))},
    URL,AbortController,WeakRef,fetch:undefined,
    setInterval:fn=>{intervals.push(fn);return intervals.length;},clearInterval:()=>{},
    setTimeout,clearTimeout,Date:clock
  };
  vm.runInNewContext(bundle,context,{timeout:2000});
  return {window,Resource,MediaProvider,YandexMediaPlayer,CrossMediaController,
    NativeYandexPlayer,logs,handlers,originalPause,originalSeek,
    runIntervals:()=>intervals.forEach(fn=>fn())};
}
async function tick() {
  await new Promise(resolve=>setImmediate(resolve));
}

test("real bundled renderer integrates one approved source, keeps Yandex pause/seek",async()=>{
  const r=createRenderer();
  assert.equal(typeof r.window.__celikomBridgeNativeSetState,"function");
  assert.ok(r.logs.some(s=>s.includes("Native endpoint fallback attached")));
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin
  });
  const player=new r.Resource();
  const pending=player.getFileInfo({trackId:"123"});
  await tick();
  const requests=r.window.__celikomBridgeNativeDrain();
  assert.equal(requests.length,1);
  assert.equal(requests[0].trackId,"123");
  r.window.__celikomBridgeNativeReceive(requests[0].requestId,makeGrant("123"));
  const result=await pending;
  assert.equal(result.responseTime,13);
  assert.equal(result.downloadInfo.url,makeGrant("123").audioUrl+"&celikom_native_query_guard=0");
  assert.equal(result.downloadInfo.key,undefined);
  assert.equal(r.window.__celikomBridgeNativeStatus(),"NATIVE_MAPPING_ACCEPTED");
  assert.strictEqual(r.Resource.prototype.pause,r.originalPause);
  assert.strictEqual(r.Resource.prototype.seek,r.originalSeek);
  assert.equal(player.pause(),"YANDEX_PAUSED");
  assert.equal(player.seek(),"YANDEX_SEEKED");
  r.handlers.beforeunload();
  assert.equal(r.window.__celikomBridgeNativeDrain,undefined);
});
test("native Next with no approved grant returns Yandex original stream",async()=>{
  const r=createRenderer();
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin
  });
  const pending=new r.Resource().getFileInfo({trackId:"456"});
  await tick();
  const req=r.window.__celikomBridgeNativeDrain();
  assert.equal(req.length,1);
  assert.equal(req[0].trackId,"456");
  r.window.__celikomBridgeNativeReceive(req[0].requestId,null);
  const result=await pending;
  assert.equal(result.downloadInfo.url,"https://official.yandex.example/stream");
  r.handlers.beforeunload();
});
test("native batch-first request performs exact-ID source injection",async()=>{
  const r=createRenderer();
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin
  });
  const pending=new r.Resource().getFileInfoBatchRequest({trackIds:["123","456"]});
  await tick();
  const req=r.window.__celikomBridgeNativeDrain();
  assert.deepEqual([...req.map(x=>x.trackId)],["123","456"]);
  for(const item of req) {
    r.window.__celikomBridgeNativeReceive(item.requestId,
      item.trackId==="123"?makeGrant("123"):null);
  }
  const result=await pending;
  assert.equal(result.downloadInfos[0].url,makeGrant("123").audioUrl+"&celikom_native_query_guard=0");
  assert.equal(result.downloadInfos[1].url,"https://official.yandex.example/next");
  r.handlers.beforeunload();
});
test("stop during native relay keeps Yandex source and clears queued requests",async()=>{
  const r=createRenderer();
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  const pending=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin});
  assert.equal(r.window.__celikomBridgeNativeDrain().length,0);
  const output=await pending;
  assert.equal(output.downloadInfo.key,"yandex-drm");
  r.handlers.beforeunload();
});
test("W58 real renderer Stop blocks all future grants while already-returned Yandex media source is immutable",async()=>{
  const r=createRenderer(),player=new r.Resource();
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  const prior=player.getFileInfo({trackId:"123"});
  await tick();
  const queue=r.window.__celikomBridgeNativeDrain();
  assert.equal(queue.length,1);
  r.window.__celikomBridgeNativeReceive(queue[0].requestId,makeGrant("123"));
  const resident=await prior;
  assert.equal(resident.downloadInfo.url,makeGrant("123").audioUrl+"&celikom_native_query_guard=0");
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin});
  assert.equal(r.window.__celikomBridgeNativeStatus(),"ORIGINAL");
  const same=await player.getFileInfo({trackId:"123"});
  const next=await player.getFileInfo({trackId:"456"});
  const batch=await player.getFileInfoBatch({trackIds:["123","456"]});
  assert.equal(same.downloadInfo.url,"https://official.yandex.example/stream");
  assert.equal(next.downloadInfo.url,"https://official.yandex.example/stream");
  assert.equal(batch.downloadInfos[0].url,"https://official.yandex.example/stream");
  assert.equal(r.window.__celikomBridgeNativeDrain().length,0);
  assert.equal(resident.downloadInfo.url,makeGrant("123").audioUrl+"&celikom_native_query_guard=0",
    "file-info already delivered to Yandex is not retrospectively changed");
  r.handlers.beforeunload();
});

test("W60 START/STOP re-requests current source through real Yandex position-preserving reload",async()=>{
  const r=createRenderer({withPlayer:true}),player=new r.NativeYandexPlayer();
  const initialGetter=Object.getOwnPropertyDescriptor(r.NativeYandexPlayer.prototype,"state").get;
  assert.ok(r.window.__celikomBridgeNativeDrain);
  // Initial state on Yandex startup must not cause an unrequested second play.
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals(); // Yandex UI reads its existing playback observable.
  console.log("W188_LIVE_HOOK_DIAGNOSTICS", r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]).join(","));
  await tick();
  assert.equal(player.reloadReasons.length,0);
  // The first native source is already approved and has been consumed.
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  assert.equal(initial.length,1);
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,makeGrant("123"));
  assert.equal((await first).downloadInfo.url,
    makeGrant("123").audioUrl+"&celikom_native_query_guard=0");
  // STOP must replace the ALREADY-LOADED source, not merely future grants.
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin});
  await tick();
  await tick();
  assert.deepEqual(player.mediaSources,["https://official.yandex.example/stream"]);
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"]);
  assert.equal(player.state.playerState.progress.value.position,57.1);
  assert.equal(player.state.playerState.status.value,"playing");
  assert.equal(r.window.__celikomBridgeNativeStatus(),"ORIGINAL");
  // START must reload the same current track again, now with CELIKOM source.
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  await tick();
  const jobs=r.window.__celikomBridgeNativeDrain();
  assert.equal(jobs.length,1);
  assert.equal(jobs[0].trackId,"123");
  r.window.__celikomBridgeNativeReceive(jobs[0].requestId,makeGrant("123"));
  await tick();
  await tick();
  assert.equal(player.mediaSources.length,2);
  assert.equal(player.mediaSources[1],
    makeGrant("123").audioUrl+"&celikom_native_query_guard=0");
  assert.equal(player.state.playerState.status.value,"playing");
  assert.equal(player.state.playerState.progress.value.position,57.1);
  const diagnosticCodes=r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]);
  assert.ok(diagnosticCodes.includes("NATIVE_TOGGLE_RELOAD_REQUEST"));
  assert.ok(diagnosticCodes.includes("NATIVE_TOGGLE_RELOAD_OK"));
  r.handlers.beforeunload();
  assert.equal(r.NativeYandexPlayer.prototype.reloadEntity.name,"reloadEntity");
  assert.notStrictEqual(initialGetter,undefined);
});

test("W99 verified CELIKOM source-left schedules one bounded current-track recovery",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:82.25});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  assert.equal(initial.length,1);
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,makeGrant("123"));
  assert.ok((await first).downloadInfo.url.includes("/api/v1/audio/123?"));
  assert.equal(r.window.__celikomBridgeNativeRecoverSourceLeft("456"),false,
    "never recover an unrelated/prefetched track");
  assert.equal(r.window.__celikomBridgeNativeRecoverSourceLeft("123"),true);
  const scheduledDiagnostics=r.window.__celikomBridgeNativeDrainDiagnostics();
  assert.ok(scheduledDiagnostics.some(x=>
    x[0]==="SOURCE_LEFT_CURRENT_RECOVERY_SCHEDULED"&&x[1]==="123"),
    "the recovery schedule must be visible before its asynchronous retry");
  assert.equal(r.window.__celikomBridgeNativeRecoverSourceLeft("123"),false,
    "one source-left transition cannot create duplicate recovery timers");
  await new Promise(resolve=>setTimeout(resolve,720));
  // The recovery prime and the subsequent position-preserving Yandex reload
  // can each ask for an exact-ID grant. Drain both bridge turns, not just the
  // first one, before asserting the decoder source.
  for (let i=0;i<4;i++) {
    await tick();
    const retryJobs=r.window.__celikomBridgeNativeDrain();
    for (const job of retryJobs)
      r.window.__celikomBridgeNativeReceive(job.requestId,makeGrant("123"));
    await tick();
  }
  await new Promise(resolve=>setTimeout(resolve,220));
  for (let i=0;i<4;i++) {
    await tick();
    const reloadJobs=r.window.__celikomBridgeNativeDrain();
    for (const job of reloadJobs)
      r.window.__celikomBridgeNativeReceive(job.requestId,makeGrant("123"));
    await tick();
  }
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"]);
  assert.equal(player.mediaSources[0],
    makeGrant("123").audioUrl+"&celikom_native_query_guard=0");
  assert.equal(player.state.playerState.progress.value.position,82.25);
  assert.equal(player.state.playerState.status.value,"playing");
  r.handlers.beforeunload();
});

test("W131 verified source-left invalidates stale mapping before VPN state-off",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:82.25});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  assert.equal(initial.length,1);
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,makeGrant("123"));
  assert.ok((await first).downloadInfo.url.includes("/api/v1/audio/123?"));

  // Main-process CDP invokes this only after proving that the current decoder
  // left its previously verified CELIKOM signed source.
  assert.equal(r.window.__celikomBridgeNativeRecoverSourceLeft("123"),true);
  // A VPN/entitlement state transition races the scheduled recovery. Because
  // the decoder is already on the original source, Stop must not issue a
  // second QUALITY_CHANGE reload that would interrupt it with an audible pop.
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin});
  await tick();await tick();
  assert.deepEqual(player.reloadReasons,[]);
  assert.equal(player.state.playerState.progress.value.position,82.25);
  assert.equal(player.state.playerState.status.value,"playing");
  const codes=r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]);
  assert.ok(codes.includes("SOURCE_LEFT_CURRENT_RECOVERY_SCHEDULED"));
  assert.ok(codes.includes("NATIVE_ORIGINAL_SOURCE_NO_RELOAD"));
  assert.ok(!codes.includes("NATIVE_ORIGINAL_SOURCE_RESTORE"));
  r.handlers.beforeunload();
});

test("W132 VPN A-to-B revalidation keeps a source-left original track untouched",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:82.25});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  assert.equal(initial.length,1);
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,makeGrant("123"));
  assert.ok((await first).downloadInfo.url.includes("/api/v1/audio/123?"));

  // CDP has already proved the current decoder returned to Yandex original.
  assert.equal(r.window.__celikomBridgeNativeRecoverSourceLeft("123"),true);

  // VPN A→B: entitlement check temporarily suspends future replacements.
  // It must not reload a decoder that has already returned to original.
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin});
  await tick();await tick();
  assert.deepEqual(player.reloadReasons,[]);
  assert.equal(player.state.playerState.progress.value.position,82.25);
  assert.equal(player.state.playerState.status.value,"playing");

  // VPN B is healthy again. A fresh authenticated resolve says this exact
  // track has no active replacement. Revalidation must leave Yandex in place.
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  await tick();
  const revalidate=r.window.__celikomBridgeNativeDrain();
  assert.equal(revalidate.length,1);
  assert.equal(revalidate[0].trackId,"123");
  r.window.__celikomBridgeNativeReceive(revalidate[0].requestId,null);
  await tick();await tick();
  assert.deepEqual(player.reloadReasons,[]);
  assert.equal(player.state.playerState.progress.value.position,82.25);
  assert.equal(player.state.playerState.status.value,"playing");

  const codes=r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]);
  assert.ok(codes.includes("SOURCE_LEFT_CURRENT_RECOVERY_SCHEDULED"));
  assert.ok(codes.includes("NATIVE_ORIGINAL_SOURCE_NO_RELOAD"));
  assert.ok(!codes.includes("NATIVE_ORIGINAL_SOURCE_RESTORE"));
  assert.ok(!codes.includes("NATIVE_REPLACEMENT_SOURCE_RELOAD"));
  r.handlers.beforeunload();
});

test("W89 unfetched signed source: exactly one current-track native reload, preserve queue, position and pause",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:82.25});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const original=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const job=r.window.__celikomBridgeNativeDrain();
  assert.equal(job.length,1);
  r.window.__celikomBridgeNativeReceive(job[0].requestId,makeGrant("123"));
  await original;
  assert.equal(r.window.__celikomBridgeNativeRefreshUnfetched("456"),false,
    "never reload an unrelated/preloaded song");
  assert.equal(r.window.__celikomBridgeNativeRefreshUnfetched("123"),true);
  assert.equal(r.window.__celikomBridgeNativeRefreshUnfetched("123"),false,
    "duplicate signed-media observer events cannot cause a reload loop");
  await tick();
  await tick();
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"]);
  assert.equal(player.mediaSources[0],
    makeGrant("123").audioUrl+"&celikom_native_query_guard=0");
  assert.equal(player.state.playerState.progress.value.position,82.25);
  assert.equal(player.state.playerState.status.value,"playing");
  assert.ok(r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>
    x[0]==="SOURCE_UNFETCHED_CURRENT_REFRESH_OK"&&x[1]==="123"));
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin});
  assert.equal(r.window.__celikomBridgeNativeRefreshUnfetched("123"),false,
    "explicit Stop prevents any source-refresh attempt");
  r.handlers.beforeunload();
  assert.equal(r.window.__celikomBridgeNativeRefreshUnfetched,undefined);
});

test("W60 paused native Yandex reload retains pause and position without auto-play",async()=>{
  const r=createRenderer({withPlayer:true});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  const p=new r.NativeYandexPlayer({trackId:"123",status:"paused",position:99.2});
  void p.state; r.runIntervals();
  const pending=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const request=r.window.__celikomBridgeNativeDrain();
  assert.equal(request.length,1);
  r.window.__celikomBridgeNativeReceive(request[0].requestId,makeGrant("123"));
  await pending;
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin});
  await tick();await tick();
  assert.equal(p.mediaSources[0],"https://official.yandex.example/stream");
  assert.equal(p.state.playerState.status.value,"paused");
  assert.equal(p.state.playerState.progress.value.position,99.2);
  r.handlers.beforeunload();
});

test("untrusted scheme never installs CELIKOM API into a foreign renderer",()=>{
  const r=createRenderer({hostname:"evil",protocol:"musicapplication:"});
  assert.equal(r.window.__celikomBridgeNativeDrain,undefined);
  assert.equal(r.Resource.prototype.getFileInfo.name,"getFileInfo");
});

test("diagnostic queue reports native mapping as NOT audio verification and never contains a signed URL",async()=>{
  const r=createRenderer();
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  const pending=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  for (const item of r.window.__celikomBridgeNativeDrain())
    r.window.__celikomBridgeNativeReceive(item.requestId,makeGrant(item.trackId));
  await pending;
  const events=r.window.__celikomBridgeNativeDrainDiagnostics();
  const code=events.map(([value])=>value);
  assert.ok(code.includes("RESOURCE_HOOK_ENDPOINT_FALLBACK") || code.includes("RESOURCE_HOOK_LIVE_MEDIA_PROVIDER_ATTACHED"));
  assert.ok(code.includes("RENDERER_STATE_ON"));
  assert.ok(code.includes("SOURCE_MAPPED"));
  assert.ok(code.includes("FILEINFO_NATIVE_KEY_FIELD"));
  assert.ok(code.includes("FILEINFO_NATIVE_CODEC_AAC"));
  assert.ok(events.some(([value,id])=>value==="SOURCE_MAPPED"&&id==="123"));
  assert.ok(events.some(([value,id])=>value==="FILEINFO_NATIVE_KEY_FIELD"&&id==="123"));
  assert.ok(!code.includes("PLAYER_AUDIO_AUDIBLE"),"source mapping must not be called audible playback");
  const serialized=JSON.stringify(events);
  assert.ok(!serialized.includes("token=")&&!serialized.includes("api.celikom.example"));
  r.handlers.beforeunload();
});

test("W48 structural native file-info witness exports only field presence, never crypto values",async()=>{
  const r=createRenderer();
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  const pending=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const req=r.window.__celikomBridgeNativeDrain();
  for(const item of req) r.window.__celikomBridgeNativeReceive(item.requestId,makeGrant(item.trackId));
  await pending;
  const events=r.window.__celikomBridgeNativeDrainDiagnostics();
  const names=events.map(x=>x[0]);
  assert.ok(names.includes("FILEINFO_NATIVE_KEY_FIELD"));
  assert.ok(names.includes("FILEINFO_NATIVE_CODEC_AAC"));
  assert.ok(!JSON.stringify(events).includes("yandex-drm"));
  assert.ok(!JSON.stringify(events).includes("official.yandex.example"));
  assert.ok(!JSON.stringify(events).includes("token="));
  assert.ok(!names.includes("PLAYER_ENGINE_STARTED"));
  assert.ok(!names.includes("PLAYER_AUDIO_AUDIBLE"));
  r.handlers.beforeunload();
});

test("W50 renderer bundle cannot generate the old false-positive 32-byte audio probe",()=>{
  assert.ok(!bundle.includes("AUDIO_PROBE_STARTED"),"no synthetic audio probe codes in owner bundle");
  assert.ok(!bundle.includes("bytes=0-31"),"no separate diagnostic audio GET");
  assert.ok(bundle.includes("PLAYER_AUDIO_RESOURCE_TIMING_SEEN"),
    "resource timing is attributed to native media or preloading only");
});


test("W76: local bridge timeout recovers already-playing Yandex source without restarting player",async()=>{
  const r=createRenderer({withPlayer:true});
  const nativePlayer=new r.NativeYandexPlayer({trackId:"123",position:67.4});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void nativePlayer.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  assert.equal(initial.length,1);
  assert.equal(initial[0].trackId,"123");
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,{transient:true});
  assert.equal((await first).downloadInfo.url,"https://official.yandex.example/stream",
    "first failure must play original, not stall playback");
  await new Promise(resolve=>setTimeout(resolve,760));
  const retries=r.window.__celikomBridgeNativeDrain();
  assert.equal(retries.length,1);
  assert.equal(retries[0].trackId,"123");
  assert.equal(retries[0].recovery,true,
    "only recovery is authorized a longer transport deadline");
  r.window.__celikomBridgeNativeReceive(retries[0].requestId,makeGrant("123"));
  await new Promise(resolve=>setTimeout(resolve,220));
  assert.deepEqual(nativePlayer.reloadReasons,["QUALITY_CHANGE"],
    "native Yandex already-playing entity reloads only its existing source");
  assert.equal(nativePlayer.mediaSources[0],
    makeGrant("123").audioUrl+"&celikom_native_query_guard=0");
  assert.equal(nativePlayer.state.playerState.progress.value.position,67.4);
  assert.equal(nativePlayer.state.playerState.status.value,"playing");
  const codes=r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]);
  assert.ok(codes.includes("RESOLVE_TRANSIENT"));
  assert.ok(codes.includes("SOURCE_RECOVERY_RELOAD_OK"));
  r.handlers.beforeunload();
});

test("W76: real missing song never schedules background reload",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"456"});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"456"});
  await tick();
  const req=r.window.__celikomBridgeNativeDrain();
  assert.equal(req.length,1);
  r.window.__celikomBridgeNativeReceive(req[0].requestId,null);
  assert.equal((await first).downloadInfo.url,"https://official.yandex.example/stream");
  await new Promise(resolve=>setTimeout(resolve,720));
  assert.equal(r.window.__celikomBridgeNativeDrain().length,0,
    "not found remains valid original and does not add recovery load");
  assert.equal(player.reloadReasons.length,0);
  r.handlers.beforeunload();
});

test("W98 VPN state transitions leave a confirmed ORIGINAL current song untouched",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"456",position:18.4});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"456"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  assert.equal(initial.length,1);
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,null);
  assert.equal((await first).downloadInfo.url,"https://official.yandex.example/stream");
  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  await tick();await tick();
  assert.deepEqual(player.reloadReasons,[]);
  assert.equal(player.state.playerState.progress.value.position,18.4);
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  await tick();
  const revalidate=r.window.__celikomBridgeNativeDrain();
  assert.equal(revalidate.length,1);
  assert.equal(revalidate[0].trackId,"456");
  r.window.__celikomBridgeNativeReceive(revalidate[0].requestId,null);
  await tick();await tick();
  assert.deepEqual(player.reloadReasons,[],
    "a fresh authenticated not-found response must not recreate the original decoder");
  const codes=r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]);
  assert.ok(codes.includes("SOURCE_ORIGINAL"));
  assert.ok(codes.includes("NATIVE_ORIGINAL_SOURCE_NO_RELOAD"));
  r.handlers.beforeunload();
});

test("W76: Stop after temporary failure cancels recovery without touching unknown current source",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123"});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const req=r.window.__celikomBridgeNativeDrain();
  r.window.__celikomBridgeNativeReceive(req[0].requestId,{transient:true});
  await first;
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin});
  await new Promise(resolve=>setTimeout(resolve,730));
  assert.equal(r.window.__celikomBridgeNativeDrain().length,0);
  assert.deepEqual(player.reloadReasons,[],
    "a transient miss is UNKNOWN, not permission to reload an original track");
  assert.deepEqual(player.mediaSources,[]);
  const codes=r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]);
  assert.ok(codes.includes("NATIVE_UNKNOWN_SOURCE_NO_RELOAD"));
  r.handlers.beforeunload();
});


test("W76: expired signed media 403 callback checks current ID and honestly reports recovery",async()=>{
  const r=createRenderer({withPlayer:true});
  const p=new r.NativeYandexPlayer({trackId:"123",position:24.5});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void p.state; r.runIntervals();
  assert.equal(r.window.__celikomBridgeNativeRecoverExpired("456"),false,
    "stale prefetched previous song must not force player reload");
  assert.equal(r.window.__celikomBridgeNativeRecoverExpired("123"),true);
  assert.equal(r.window.__celikomBridgeNativeRecoverExpired("123"),false,
    "repeated expired range requests must not start another recovery cycle");
  assert.equal(r.window.__celikomBridgeNativeStatus(),"NATIVE_RECOVERING");
  await new Promise(resolve=>setTimeout(resolve,720));
  const req=r.window.__celikomBridgeNativeDrain();
  assert.equal(req.length,1);
  assert.equal(req[0].trackId,"123");
  assert.equal(req[0].recovery,true);
  r.window.__celikomBridgeNativeReceive(req[0].requestId,makeGrant("123"));
  await new Promise(resolve=>setTimeout(resolve,220));
  assert.deepEqual(p.reloadReasons,["QUALITY_CHANGE"]);
  assert.equal(p.state.playerState.progress.value.position,24.5);
  assert.equal(r.window.__celikomBridgeNativeStatus(),"NATIVE_MAPPING_ACCEPTED");
  r.handlers.beforeunload();
});
test("W76: expired callback cannot wake a stopped or unobserved player",async()=>{
  const r=createRenderer({withPlayer:true});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  assert.equal(r.window.__celikomBridgeNativeRecoverExpired("123"),false,
    "before Yandex state observer attaches it cannot identify current player");
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin});
  assert.equal(r.window.__celikomBridgeNativeRecoverExpired("123"),false);
  r.handlers.beforeunload();
});


test("W77: Kishlak-style transient batch prefetch remains pending until song actually plays",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:55.8});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const batch=new r.Resource().getFileInfoBatchRequest({trackIds:["123","456"]});
  await tick();
  const first=r.window.__celikomBridgeNativeDrain();
  assert.equal(first.length,2);
  for(const req of first) r.window.__celikomBridgeNativeReceive(
    req.requestId,req.trackId==="456"?{transient:true}:makeGrant("123"));
  const result=await batch;
  assert.equal(result.downloadInfos[1].url,"https://official.yandex.example/next",
    "Yandex uses original while next track is merely prefetched");
  assert.equal(r.window.__celikomBridgeNativeCheckDeferred(),false);
  await new Promise(resolve=>setTimeout(resolve,720));
  assert.equal(r.window.__celikomBridgeNativeDrain().length,0,
    "a prefetched next track must never reload while another song plays");
  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="456";
  player.snapshot.playerState.progress.value.position=18.3;
  void player.state; r.runIntervals();
  assert.equal(r.window.__celikomBridgeNativeCheckDeferred(),true,
    "observed Yandex current song activates the deferred retry");
  assert.equal(r.window.__celikomBridgeNativeStatus(),"NATIVE_RECOVERING");
  assert.equal(r.window.__celikomBridgeNativeCheckDeferred(),false,
    "one retry cycle only even under frequent status polls");
  await new Promise(resolve=>setTimeout(resolve,710));
  const recovery=r.window.__celikomBridgeNativeDrain();
  assert.equal(recovery.length,1);
  assert.equal(recovery[0].trackId,"456");
  assert.equal(recovery[0].recovery,true);
  r.window.__celikomBridgeNativeReceive(recovery[0].requestId,makeGrant("456"));
  await new Promise(resolve=>setTimeout(resolve,220));
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"]);
  assert.equal(player.mediaSources[0],makeGrant("456").audioUrl+
    "&celikom_native_query_guard=0");
  assert.equal(player.state.playerState.progress.value.position,18.3);
  assert.equal(player.state.playerState.status.value,"playing");
  const codes=r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]);
  assert.ok(codes.includes("SOURCE_DEFERRED_WAITING"));
  assert.ok(codes.includes("SOURCE_DEFERRED_PROMOTED"));
  assert.ok(codes.includes("SOURCE_RECOVERY_RELOAD_OK"));
  r.handlers.beforeunload();
});

test("W205 successful later batch prefetch cancels stale deferred recovery before Next",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:55.8});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const provider=player.mediaController.currentMediaPlayer.value
    .currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const observed=[];
  const collect=()=>observed.push(...r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]));

  // The VPN route makes the first prefetch for B transient. W77 correctly
  // records B, but it must remain only a candidate while A is current.
  const failedPrefetch=provider.getFileInfoBatchRequest({trackIds:["456"]});
  await tick();
  const first=r.window.__celikomBridgeNativeDrain();
  assert.equal(first.length,1);
  assert.equal(first[0].trackId,"456");
  r.window.__celikomBridgeNativeReceive(first[0].requestId,{transient:true});
  const original=await failedPrefetch;
  assert.equal(original.downloadInfos[0].url,"https://official.yandex.example/next");
  collect();
  assert.ok(observed.includes("SOURCE_DEFERRED_WAITING"));
  assert.equal(r.window.__celikomBridgeNativeCheckDeferred(),false,
    "a prefetched B cannot recover while A remains current");

  // Once the route is usable, a later exact batch lookup successfully maps B.
  // That positive mapping supersedes the earlier transient candidate.
  const successfulPrefetch=provider.getFileInfoBatchRequest({trackIds:["456"]});
  await tick();
  const retry=r.window.__celikomBridgeNativeDrain();
  assert.equal(retry.length,1);
  assert.equal(retry[0].trackId,"456");
  r.window.__celikomBridgeNativeReceive(retry[0].requestId,makeGrant("456"));
  const mapped=await successfulPrefetch;
  assert.ok(mapped.downloadInfos[0].url.includes("/api/v1/audio/456?"));
  collect();
  assert.ok(observed.includes("SOURCE_ACTIVE_REPLACEMENT"));

  // When Next later makes B current, the stale transient must already be gone:
  // no delayed W76 retry and no extra Yandex QUALITY_CHANGE reload.
  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="456";
  void player.state; r.runIntervals();
  assert.equal(r.window.__celikomBridgeNativeCheckDeferred(),false,
    "a successfully mapped B must not be promoted from the old deferred queue");
  await new Promise(resolve=>setTimeout(resolve,760));
  collect();
  assert.deepEqual(player.reloadReasons,[]);
  assert.ok(!observed.includes("SOURCE_DEFERRED_PROMOTED"));
  assert.ok(!observed.includes("NATIVE_TOGGLE_RELOAD_REQUEST"));
  r.handlers.beforeunload();
});

test("W77: Stop clears old prefetch failure and forbids future reload",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123"});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const batch=new r.Resource().getFileInfoBatchRequest({trackIds:["123","456"]});
  await tick();
  for(const req of r.window.__celikomBridgeNativeDrain())
    r.window.__celikomBridgeNativeReceive(
      req.requestId,req.trackId==="456"?{transient:true}:null);
  await batch;
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin});
  await tick();await tick();
  const prior=player.reloadReasons.length;
  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="456";
  void player.state; r.runIntervals();
  assert.equal(r.window.__celikomBridgeNativeCheckDeferred(),false);
  await new Promise(resolve=>setTimeout(resolve,720));
  assert.equal(r.window.__celikomBridgeNativeDrain().length,0);
  assert.equal(player.reloadReasons.length,prior);
  r.handlers.beforeunload();
});

test("W152 VPN A-to-B preserves an already-playing exact CELIKOM decoder without double source reload",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:82.25});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const grants=r.window.__celikomBridgeNativeDrain();
  assert.equal(grants.length,1);
  r.window.__celikomBridgeNativeReceive(grants[0].requestId,makeGrant("123"));
  const mapped=await first;
  assert.equal(mapped.downloadInfo.url,makeGrant("123").audioUrl+"&celikom_native_query_guard=0");

  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  await tick();await tick();
  assert.deepEqual(player.reloadReasons,[],
    "temporary route suspension must not reload the mapped source back to Yandex original");

  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,
    networkRecoveryPending:true,preserveCurrentSource:true,preserveCurrentTrackId:"123"
  });
  await tick();await tick();
  assert.deepEqual(player.reloadReasons,[],
    "a still-current signed decoder witness suppresses the redundant re-enable reload");
  assert.equal(player.state.playerState.progress.value.position,82.25);
  assert.equal(player.state.playerState.status.value,"playing");

  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false
  });
  await tick();
  assert.ok(r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>
    x[0]==="NATIVE_ROUTE_RECOVERY_SOURCE_KEPT"));
  r.handlers.beforeunload();
});

test("W227 fast VPN route restoration leaves original Yandex songs fully untouched",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",status:"playing",position:35.5});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const original=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const [initial]=r.window.__celikomBridgeNativeDrain();
  r.window.__celikomBridgeNativeReceive(initial.requestId,null);
  await original;
  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false
  });
  await tick();
  // An original current song may be deferred until the network settles;
  // any signed resolver response is irrelevant to its existing decoder.
  await new Promise(resolve=>setTimeout(resolve,850));
  for(const item of r.window.__celikomBridgeNativeDrain())
    r.window.__celikomBridgeNativeReceive(item.requestId,null);
  await tick(); await tick();
  assert.deepEqual(player.reloadReasons,[],
    "CELIKOM cannot trigger reload on a Yandex original at VPN A-to-B");
  assert.equal(player.state.playerState.status.value,"playing");
  assert.equal(player.state.playerState.progress.value.position,35.5);
  r.handlers.beforeunload();
});

test("W227 VPN fast recovery revalidates the signed current source without double reload",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",status:"playing",position:87.25});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const [initial]=r.window.__celikomBridgeNativeDrain();
  r.window.__celikomBridgeNativeReceive(initial.requestId,makeGrant("123"));
  await first;

  // Common A->B race: no enabled/recoveryPending=true pulse reaches the
  // renderer before the host announces the new authenticated route.
  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false
  });
  await tick();
  const [fresh]=r.window.__celikomBridgeNativeDrain();
  assert.equal(fresh?.trackId,"123");
  assert.equal(fresh?.recovery,true);
  r.window.__celikomBridgeNativeReceive(fresh.requestId,makeGrant("123"));
  await tick(); await tick();
  assert.deepEqual(player.reloadReasons,[],
    "fresh signed approval must not interrupt an already-mapped current decoder");
  assert.equal(player.state.playerState.status.value,"playing");
  assert.equal(player.state.playerState.progress.value.position,87.25);
  const events=r.window.__celikomBridgeNativeDrainDiagnostics();
  assert.ok(events.some(x=>x[0]==="NATIVE_ROUTE_CURRENT_SOURCE_REVALIDATED_KEPT"));
  r.handlers.beforeunload();
});

test("W227 VPN transient revalidation never forces the running replacement to original",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",status:"paused",position:26.75});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const [initial]=r.window.__celikomBridgeNativeDrain();
  r.window.__celikomBridgeNativeReceive(initial.requestId,makeGrant("123"));
  await first;
  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false
  });
  await tick();
  const [retry]=r.window.__celikomBridgeNativeDrain();
  assert.equal(retry?.trackId,"123");
  r.window.__celikomBridgeNativeReceive(retry.requestId,{transient:true});
  await tick(); await tick();
  await new Promise(resolve=>setTimeout(resolve,950));
  assert.deepEqual(player.reloadReasons,[],
    "timeout while switching VPN must not cause original->replacement bounce");
  assert.equal(player.state.playerState.status.value,"paused");
  assert.equal(player.state.playerState.progress.value.position,26.75);
  assert.ok(r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>
    x[0]==="NATIVE_ROUTE_CURRENT_SOURCE_UNCONFIRMED_HELD"));
  r.handlers.beforeunload();
});

test("W227 authenticated no-version after VPN still restores Yandex original exactly once",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",status:"paused",position:26.75});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const [initial]=r.window.__celikomBridgeNativeDrain();
  r.window.__celikomBridgeNativeReceive(initial.requestId,makeGrant("123"));
  await first;
  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false
  });
  await tick();
  const [fresh]=r.window.__celikomBridgeNativeDrain();
  assert.equal(fresh?.trackId,"123");
  r.window.__celikomBridgeNativeReceive(fresh.requestId,null);
  await tick(); await tick();
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"],
    "fresh authoritative catalog miss must not keep an old CELIKOM stream");
  assert.equal(player.state.playerState.status.value,"paused");
  r.handlers.beforeunload();
});

test("W157 no-kUrl VPN hold keeps only the same mapped PLAYING current track and stays neutral",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:63.5});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const request=r.window.__celikomBridgeNativeDrain();
  assert.equal(request.length,1);
  r.window.__celikomBridgeNativeReceive(request[0].requestId,makeGrant("123"));
  await first;

  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  await tick();
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:true,
    preserveCurrentSource:true,preserveCurrentTrackId:"123"
  });
  await tick();
  assert.deepEqual(player.reloadReasons,[]);
  assert.ok(r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>
    x[0]==="NATIVE_ROUTE_RECOVERY_SOURCE_KEPT"&&x[1]==="123"));
  assert.equal(r.window.__celikomBridgeNativeStatus(),"NATIVE_CONNECTED",
    "the no-kUrl continuity hint must not promote mapping into verified source status");
  r.handlers.beforeunload();
});

test("W158 track 144530503 same-source VPN burst retains mapped PAUSED track and stays neutral",async()=>{
  const r=createRenderer({withPlayer:true});
  const trackId="144530503";
  const player=new r.NativeYandexPlayer({trackId,status:"paused",position:64.25});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId});
  await tick();
  const request=r.window.__celikomBridgeNativeDrain();
  assert.equal(request.length,1);
  r.window.__celikomBridgeNativeReceive(request[0].requestId,makeGrant(trackId));
  await first;
  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),trackId);
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  await tick();
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:true,
    preserveCurrentSource:true,preserveCurrentTrackId:trackId
  });
  await tick();
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false
  });
  await tick();
  assert.deepEqual(player.reloadReasons,[],
    "same already-mapped PAUSED current track must never revalidate/reload after VPN restoration");
  assert.equal(player.state.playerState.progress.value.position,64.25);
  const diagnostics=r.window.__celikomBridgeNativeDrainDiagnostics();
  assert.ok(diagnostics.some(x=>x[0]==="NATIVE_ROUTE_RECOVERY_SOURCE_HELD"));
  assert.ok(diagnostics.some(x=>x[0]==="NATIVE_ROUTE_RECOVERY_SOURCE_KEPT"));
  assert.ok(!diagnostics.some(x=>x[0]==="NATIVE_CURRENT_SOURCE_REVALIDATE"));
  assert.equal(r.window.__celikomBridgeNativeStatus(),"NATIVE_CONNECTED",
    "paused no-kUrl mapping is not source verification");
  r.handlers.beforeunload();
});

test("W158 mapped current source diagnostic distinguishes a rejected hold without URLs",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123"});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const pending=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const [request]=r.window.__celikomBridgeNativeDrain();
  r.window.__celikomBridgeNativeReceive(request.requestId,makeGrant("123"));
  await pending;
  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:true,
    preserveCurrentSource:false,preserveCurrentTrackId:""
  });
  await tick();
  const diagnostics=r.window.__celikomBridgeNativeDrainDiagnostics();
  assert.ok(diagnostics.some(x=>x[0]==="NATIVE_ROUTE_HOLD_NO_WITNESS"),
    "a rejected host continuity witness must explain why the actual mapped source reloads");
  assert.ok(diagnostics.every(x=>!JSON.stringify(x).includes("token=")),
    "hold diagnostics never disclose signed source URLs");
  for(const item of r.window.__celikomBridgeNativeDrain())
    r.window.__celikomBridgeNativeReceive(item.requestId,null);
  r.handlers.beforeunload();
});

test("W157 no-kUrl VPN hold cannot carry the previous ID across Next",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:63.5});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const request=r.window.__celikomBridgeNativeDrain();
  assert.equal(request.length,1);
  r.window.__celikomBridgeNativeReceive(request[0].requestId,makeGrant("123"));
  await first;

  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  await tick();
  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="456";
  player.state;
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:true,
    preserveCurrentSource:true,preserveCurrentTrackId:"123"
  });
  await tick();
  const next=r.window.__celikomBridgeNativeDrain();
  assert.equal(next.length,1);
  assert.equal(next[0].trackId,"456",
    "Next must resolve only the new current ID, never reuse the old hold");
  assert.ok(!r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>
    x[0]==="NATIVE_ROUTE_RECOVERY_SOURCE_KEPT"));
  r.window.__celikomBridgeNativeReceive(next[0].requestId,null);
  await tick();
  assert.deepEqual(player.reloadReasons,[]);
  r.handlers.beforeunload();
});

test("W198 approved current-track ticket bypasses negative cache and refreshes only the exact song",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:38.2});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  assert.equal(r.window.__celikomBridgeNativeCurrentTrack()?.id,"123");
  assert.equal(r.window.__celikomBridgeNativeCurrentTrack()?.playbackState,"PLAYING");

  const original=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const first=r.window.__celikomBridgeNativeDrain();
  assert.equal(first.length,1);
  r.window.__celikomBridgeNativeReceive(first[0].requestId,null);
  await original;
  assert.deepEqual(player.reloadReasons,[]);
  assert.equal(r.window.__celikomBridgeNativeStatus(),"NATIVE_CONNECTED");
  r.window.__celikomBridgeNativeDrainDiagnostics();

  // A stale ticket for another song is consumed but never reloads this player.
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,
    currentTrackRevalidationId:"456",currentTrackRevalidationEpoch:1
  });
  assert.equal(r.window.__celikomBridgeNativeDrain().length,0);
  assert.deepEqual(player.reloadReasons,[]);
  r.window.__celikomBridgeNativeDrainDiagnostics();

  // The exact current track gets a fresh resolve despite its still-live negative cache.
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,
    currentTrackRevalidationId:"123",currentTrackRevalidationEpoch:2
  });
  await tick(); await tick();
  const approvalEvents=r.window.__celikomBridgeNativeDrainDiagnostics();
  const fresh=r.window.__celikomBridgeNativeDrain();
  assert.equal(fresh.length,1,JSON.stringify(approvalEvents));
  assert.equal(fresh[0].trackId,"123");
  assert.equal(fresh[0].recovery,true);
  r.window.__celikomBridgeNativeReceive(fresh[0].requestId,makeGrant("123"));
  await new Promise(resolve=>setTimeout(resolve,240));
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"]);
  assert.equal(player.state.queueState.currentEntity.value.entity.data.meta.id,"123");
  assert.equal(player.state.playerState.status.value,"playing");

  // Repeated native state pulses with the same ticket cannot reload twice.
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,
    currentTrackRevalidationId:"123",currentTrackRevalidationEpoch:2
  });
  await tick();
  assert.equal(r.window.__celikomBridgeNativeDrain().length,0);
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"]);
  r.handlers.beforeunload();
});

test("W198 VPN Next during route recovery is revalidated only when the same current track returns",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:63.5});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  assert.equal(initial.length,1);
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,makeGrant("123"));
  await first;

  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="456";
  player.snapshot.playerState.status.value="paused";
  void player.state; r.runIntervals();
  assert.equal(r.window.__celikomBridgeNativeCurrentTrack()?.id,"456",
    "the exact paused Yandex entity is observable before the bridge state pulse");
  assert.equal(r.window.__celikomBridgeNativeCurrentTrack()?.playbackState,"PAUSED");
  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),"");
  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  const candidateEvents=r.window.__celikomBridgeNativeDrainDiagnostics();
  assert.ok(candidateEvents.some(x=>x[0]==="SOURCE_DEFERRED_WAITING"&&x[1]==="456"),
    JSON.stringify(candidateEvents));
  assert.ok(candidateEvents.some(x=>x[0]==="NATIVE_ROUTE_TRACK_CHANGED_PAUSED"&&x[1]==="456"),
    "owner's VPN→Next paused transition is reported before any CELIKOM reload");

  // Yandex briefly hides the current entity during the reconnect.
  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="";
  void player.state; r.runIntervals();
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false
  });
  assert.deepEqual(player.reloadReasons,[],
    "no source reload is allowed while the current Yandex entity is unavailable");

  // The same paused entity becomes observable after the route has settled.
  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="456";
  void player.state;
  r.runIntervals();
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false
  });
  await new Promise(resolve=>setTimeout(resolve,1100));
  const recoveryEvents=r.window.__celikomBridgeNativeDrainDiagnostics();
  const recovery=r.window.__celikomBridgeNativeDrain();
  assert.equal(recovery.length,1,JSON.stringify(recoveryEvents));
  assert.equal(recovery[0].trackId,"456");
  assert.equal(recovery[0].recovery,true);
  r.window.__celikomBridgeNativeReceive(recovery[0].requestId,makeGrant("456"));
  await new Promise(resolve=>setTimeout(resolve,240));
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"]);
  assert.equal(player.state.playerState.status.value,"paused",
    "the existing Yandex source refresh preserves the user's paused state");
  assert.equal(player.state.queueState.currentEntity.value.entity.data.meta.id,"456");
  const events=[...candidateEvents,...recoveryEvents,...r.window.__celikomBridgeNativeDrainDiagnostics()];
  assert.ok(events.some(x=>x[0]==="SOURCE_DEFERRED_PROMOTED"&&x[1]==="456"));
  assert.ok(events.some(x=>x[0]==="SOURCE_RECOVERY_RELOAD_OK"&&x[1]==="456"));

  // A later expired-range callback for the same track must not invalidate the
  // successful route reload or start a second source refresh.
  assert.equal(r.window.__celikomBridgeNativeRecoverExpired("456"),true);
  const expiredEvents=r.window.__celikomBridgeNativeDrainDiagnostics();
  assert.ok(expiredEvents.some(x=>
    x[0]==="SOURCE_EXPIRED_403_ALREADY_RESTORED"&&x[1]==="456"),
    JSON.stringify(expiredEvents));
  await new Promise(resolve=>setTimeout(resolve,900));
  assert.equal(r.window.__celikomBridgeNativeDrain().length,0,
    "a completed route reload must suppress any new expired-source resolve");
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"],
    "expired retry must not reload the already-restored current source twice");
  r.handlers.beforeunload();
});

test("W157 no-kUrl VPN hold fails closed after Manual Stop or unavailable player state",async()=>{
  for(const status of ["stopped","invalid"]){
    const r=createRenderer({withPlayer:true});
    const player=new r.NativeYandexPlayer({trackId:"123",position:63.5});
    r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
    void player.state; r.runIntervals();
    const first=new r.Resource().getFileInfo({trackId:"123"});
    await tick();
    const request=r.window.__celikomBridgeNativeDrain();
    assert.equal(request.length,1);
    r.window.__celikomBridgeNativeReceive(request[0].requestId,makeGrant("123"));
    await first;

    r.window.__celikomBridgeNativeSetState({
      enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
    });
    await tick();
    player.snapshot.playerState.status.value=status;
    player.state;
    r.window.__celikomBridgeNativeSetState({
      enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:true,
      preserveCurrentSource:true,preserveCurrentTrackId:"123"
    });
    await tick();
    assert.ok(!r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>
      x[0]==="NATIVE_ROUTE_RECOVERY_SOURCE_KEPT"),
      status+": a stopped/invalid player cannot retain the source hold");
    const pending=r.window.__celikomBridgeNativeDrain();
    for(const item of pending)
      r.window.__celikomBridgeNativeReceive(item.requestId,null);
    await tick();
    assert.deepEqual(player.reloadReasons,[]);
    r.handlers.beforeunload();
  }
});

test("W152/W157 no-kUrl source loss uses only one bounded current-track refresh",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:41.5});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const grants=r.window.__celikomBridgeNativeDrain();
  assert.equal(grants.length,1);
  r.window.__celikomBridgeNativeReceive(grants[0].requestId,makeGrant("123"));
  await first;

  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  await tick();
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,
    networkRecoveryPending:true,preserveCurrentSource:false,preserveCurrentTrackId:""
  });
  await tick();
  const revalidate=r.window.__celikomBridgeNativeDrain();
  assert.equal(revalidate.length,1,"only the fresh current-track grant is requested");
  r.window.__celikomBridgeNativeReceive(revalidate[0].requestId,makeGrant("123"));
  await new Promise(resolve=>setTimeout(resolve,220));
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"],
    "a lost current decoder is refreshed once, not first to original and then back to CELIKOM");
  assert.equal(player.state.playerState.progress.value.position,41.5);
  r.handlers.beforeunload();
});

test("W152 My Wave track identity prevents preserving the previous song's decoder",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:55.4});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const grants=r.window.__celikomBridgeNativeDrain();
  assert.equal(grants.length,1);
  r.window.__celikomBridgeNativeReceive(grants[0].requestId,makeGrant("123"));
  await first;

  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="456";
  void player.state; r.runIntervals();
  r.window.__celikomBridgeNativeSetState({
    enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true
  });
  await tick();
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin,
    networkRecoveryPending:true,preserveCurrentSource:true,preserveCurrentTrackId:"123"
  });
  await tick();
  const next=r.window.__celikomBridgeNativeDrain();
  assert.equal(next.length,1);
  assert.equal(next[0].trackId,"456",
    "the preserved decoder identity from the previous My Wave song cannot suppress current-track resolution");
  r.window.__celikomBridgeNativeReceive(next[0].requestId,null);
  await tick();
  assert.deepEqual(player.reloadReasons,[],
    "the original My Wave song is not reloaded as if it were the previous CELIKOM replacement");
  r.handlers.beforeunload();
});

test("W202 file-info prefetch cannot cancel or relabel the actual current track",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"27323613",position:82.25});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const provider=player.mediaController.currentMediaPlayer.value
    .currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const currentPending=provider.getFileInfo({trackId:"27323613"});
  await tick();
  const currentJob=r.window.__celikomBridgeNativeDrain();
  assert.equal(currentJob.length,1);
  assert.equal(currentJob[0].trackId,"27323613");
  const prefetchPending=provider.getFileInfo({trackId:"42884423"});
  await tick();
  const prefetchJob=r.window.__celikomBridgeNativeDrain();
  assert.equal(prefetchJob.length,1);
  assert.equal(prefetchJob[0].trackId,"42884423");
  r.window.__celikomBridgeNativeReceive(prefetchJob[0].requestId,makeGrant("42884423"));
  const prefetchResult=await prefetchPending;
  assert.ok(prefetchResult.downloadInfo.url.includes("/api/v1/audio/42884423?"),
    "the exact B prefetch may be mapped without becoming the current audible track");
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"27323613");
  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),"");
  r.window.__celikomBridgeNativeReceive(currentJob[0].requestId,makeGrant("27323613"));
  const currentResult=await currentPending;
  assert.ok(currentResult.downloadInfo.url.includes("/api/v1/audio/27323613?"));
  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),"27323613");
  const events=r.window.__celikomBridgeNativeDrainDiagnostics();
  assert.ok(!events.some(([code,id])=>code==="TRACK_CHANGED"&&id==="42884423"));
  assert.ok(!JSON.stringify(events).includes("token="));
  r.handlers.beforeunload();
});

test("W202 real Next invalidates the old current resolve but leaves prefetch jobs independent",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"27323613",position:31.5});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const provider=player.mediaController.currentMediaPlayer.value
    .currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const previous=provider.getFileInfo({trackId:"27323613"});
  await tick();
  const oldJob=r.window.__celikomBridgeNativeDrain();
  assert.equal(oldJob.length,1);
  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="42884423";
  void player.state;
  const next=provider.getFileInfo({trackId:"42884423"});
  await tick();
  const nextJob=r.window.__celikomBridgeNativeDrain();
  assert.equal(nextJob.length,1);
  assert.equal(nextJob[0].trackId,"42884423");
  r.window.__celikomBridgeNativeReceive(nextJob[0].requestId,makeGrant("42884423"));
  const nextResult=await next;
  assert.ok(nextResult.downloadInfo.url.includes("/api/v1/audio/42884423?"));
  r.window.__celikomBridgeNativeReceive(oldJob[0].requestId,makeGrant("27323613"));
  assert.equal((await previous).downloadInfo.url,"https://official.yandex.example/stream");
  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),"42884423");
  r.handlers.beforeunload();
});

test("W202 batch prefetch never changes the actual current-player identity",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"27323613"});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const provider=player.mediaController.currentMediaPlayer.value
    .currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const batch=provider.getFileInfoBatchRequest({trackIds:["42884423"]});
  await tick();
  const jobs=r.window.__celikomBridgeNativeDrain();
  assert.equal(jobs.length,1);
  assert.equal(jobs[0].trackId,"42884423");
  r.window.__celikomBridgeNativeReceive(jobs[0].requestId,makeGrant("42884423"));
  const result=await batch;
  assert.ok(result.downloadInfos[0].url.includes("/api/v1/audio/42884423?"));
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"27323613");
  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),"");
  r.handlers.beforeunload();
});

test("W202 expired 403 fetches a fresh grant for the exact current song and reloads through QUALITY_CHANGE",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const r=createRenderer({withPlayer:true,clock:FakeDate});
  const player=new r.NativeYandexPlayer({trackId:"27323613",position:82.25});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const provider=player.mediaController.currentMediaPlayer.value
    .currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const expiredAt=clockNow+20000;
  const first=provider.getFileInfo({trackId:"27323613"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  assert.equal(initial.length,1);
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,
    makeGrantWithExpiry("27323613",expiredAt,"a"));
  assert.ok((await first).downloadInfo.url.includes("token="+"a".repeat(64)));
  clockNow=expiredAt+1;
  assert.equal(r.window.__celikomBridgeNativeRecoverExpired("42884423"),false);
  assert.equal(r.window.__celikomBridgeNativeRecoverExpired("27323613"),true);
  assert.equal(r.window.__celikomBridgeNativeRecoverExpired("27323613"),false);
  await tick();
  const freshRequest=r.window.__celikomBridgeNativeDrain();
  assert.equal(freshRequest.length,1);
  assert.equal(freshRequest[0].trackId,"27323613");
  assert.equal(freshRequest[0].recovery,true);
  r.window.__celikomBridgeNativeReceive(freshRequest[0].requestId,
    makeGrantWithExpiry("27323613",clockNow+180000,"b"));
  await new Promise(resolve=>setTimeout(resolve,900));
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"]);
  assert.ok(player.mediaSources[0].includes("token="+"b".repeat(64)));
  assert.equal(player.state.playerState.progress.value.position,82.25);
  assert.equal(player.state.playerState.status.value,"playing");
  const codes=r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]);
  assert.ok(codes.includes("SOURCE_EXPIRED_NATIVE_403"));
  assert.ok(codes.includes("SOURCE_EXPIRED_403_FRESH_GRANT_READY"));
  assert.ok(codes.includes("SOURCE_RECOVERY_RELOAD_OK"));
  assert.ok(codes.includes("SOURCE_EXPIRED_403_REJECTED_NOT_CURRENT"));
  assert.ok(codes.includes("SOURCE_EXPIRED_403_DUPLICATE_THROTTLED"));
  r.handlers.beforeunload();
});


test("W202 expired 403 coalesces with an existing current-track recovery and refreshes the source once",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const r=createRenderer({withPlayer:true,clock:FakeDate});
  const player=new r.NativeYandexPlayer({trackId:"27323613",position:63.75});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const provider=player.mediaController.currentMediaPlayer.value
    .currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const expiredAt=clockNow+20000;
  const first=provider.getFileInfo({trackId:"27323613"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  assert.equal(initial.length,1);
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,
    makeGrantWithExpiry("27323613",expiredAt,"a"));
  await first;
  clockNow=expiredAt+1;

  assert.equal(r.window.__celikomBridgeNativeRecoverSourceLeft("27323613"),true);
  assert.equal(r.window.__celikomBridgeNativeRecoverExpired("27323613"),true,
    "the expired 403 joins the already pending same-track recovery");
  await tick();
  const fresh=r.window.__celikomBridgeNativeDrain();
  assert.equal(fresh.length,1,"the in-flight resolver is shared, not duplicated");
  assert.equal(fresh[0].trackId,"27323613");
  assert.equal(fresh[0].recovery,true);
  r.window.__celikomBridgeNativeReceive(fresh[0].requestId,
    makeGrantWithExpiry("27323613",clockNow+180000,"b"));
  await new Promise(resolve=>setTimeout(resolve,900));

  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"]);
  assert.ok(player.mediaSources[0].includes("token="+"b".repeat(64)));
  assert.equal(player.state.playerState.progress.value.position,63.75);
  const codes=r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]);
  assert.ok(codes.includes("SOURCE_EXPIRED_NATIVE_403"));
  assert.ok(codes.includes("SOURCE_EXPIRED_403_RECOVERY_COALESCED"));
  assert.ok(codes.includes("SOURCE_EXPIRED_403_FRESH_GRANT_READY"));
  r.handlers.beforeunload();
});

test("W202 a completed route restore suppresses a duplicate expired-403 QUALITY_CHANGE",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"27323613",position:44.5});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const provider=player.mediaController.currentMediaPlayer.value
    .currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const first=provider.getFileInfo({trackId:"27323613"});
  await tick();
  const request=r.window.__celikomBridgeNativeDrain();
  assert.equal(request.length,1);
  r.window.__celikomBridgeNativeReceive(request[0].requestId,makeGrant("27323613"));
  await first;
  assert.equal(r.window.__celikomBridgeNativeRecoverSourceLeft("27323613"),true);
  await new Promise(resolve=>setTimeout(resolve,900));
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"]);
  assert.equal(r.window.__celikomBridgeNativeRecoverExpired("27323613"),true);
  await new Promise(resolve=>setTimeout(resolve,100));
  assert.deepEqual(player.reloadReasons,["QUALITY_CHANGE"]);
  const codes=r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]);
  assert.ok(codes.includes("SOURCE_EXPIRED_NATIVE_403"));
  assert.ok(codes.includes("SOURCE_EXPIRED_403_ALREADY_RESTORED"));
  r.handlers.beforeunload();
});
test("W204 selected Yandex VE keeps its queue ID during Loading without selecting a new Loading instance",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"27323613",status:"playing"});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; // W60 selects the real active instance while it is playable.
  player.snapshot.playerState.status.value="loading";
  void player.state; // Its queue ID remains readable from that same selected instance.
  r.runIntervals();
  const provider=player.mediaController.currentMediaPlayer.value
    .currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const pending=provider.getFileInfo({trackId:"27323613"});
  await tick();
  const request=r.window.__celikomBridgeNativeDrain();
  assert.equal(request.length,1);
  assert.equal(request[0].trackId,"27323613");
  r.window.__celikomBridgeNativeReceive(request[0].requestId,makeGrant("27323613"));
  const result=await pending;
  assert.ok(result.downloadInfo.url.includes("/api/v1/audio/27323613?"),
    "the already selected current queue entity can still receive its exact replacement during Loading");
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"",
    "the public playback observer must continue to hide a non-playing state");
  const events=r.window.__celikomBridgeNativeDrainDiagnostics().map(x=>x[0]);
  assert.ok(events.includes("SOURCE_ACTIVE_REPLACEMENT"));
  r.handlers.beforeunload();
});


test("W204 secondary Loading VE cannot steal current identity and exact single prefetch still maps", async () => {
  const r = createRenderer({withPlayer:true});
  const active = new r.NativeYandexPlayer({
    trackId:"27323613", status:"playing", position:82.25
  });
  const secondary = new r.NativeYandexPlayer({
    trackId:"42884423", status:"loading", position:0
  });
  r.window.__celikomBridgeNativeSetState({
    enabled:true, signedIn:true, apiOrigin:origin
  });
  void active.state;
  void secondary.state;
  r.runIntervals();
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"27323613",
    "secondary Loading VE must not replace the active queue entity");

  const activeCross = active.mediaController.currentMediaPlayer.value;
  // Switch to the second crossfade provider after the hook was attached to
  // the first; Yandex 5.129 instances share the same provider prototype.
  activeCross.currentMediaPlayer = activeCross.secondMediaPlayer;
  const activeProvider = activeCross.currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const secondaryProvider = secondary.mediaController.currentMediaPlayer.value
    .currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const currentPending = activeProvider.getFileInfo({trackId:"27323613"});
  await tick();
  const currentJobs = r.window.__celikomBridgeNativeDrain();
  assert.equal(currentJobs.length,1);
  assert.equal(currentJobs[0].trackId,"27323613");

  const prefetch = secondaryProvider.getFileInfo({trackId:"42884423"});
  await tick();
  const prefetchJobs = r.window.__celikomBridgeNativeDrain();
  assert.equal(prefetchJobs.length,1);
  assert.equal(prefetchJobs[0].trackId,"42884423");
  r.window.__celikomBridgeNativeReceive(prefetchJobs[0].requestId,makeGrant("42884423"));
  const prefetched = await prefetch;
  assert.ok(prefetched.downloadInfo.url.includes("/api/v1/audio/42884423?"));
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"27323613",
    "mapping B cannot change the actual current entity A");

  r.window.__celikomBridgeNativeReceive(currentJobs[0].requestId,makeGrant("27323613"));
  const current = await currentPending;
  assert.ok(current.downloadInfo.url.includes("/api/v1/audio/27323613?"));
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"27323613");

  // Once Yandex actually selects B, its previously prefetched grant is now
  // consumed for B as current; A cannot remain the current source identity.
  active.snapshot.queueState.currentEntity.value.entity.data.meta.id="42884423";
  active.snapshot.playerState.status.value="playing";
  void active.state;
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"42884423");
  const promoted = await activeProvider.getFileInfo({trackId:"42884423"});
  assert.ok(promoted.downloadInfo.url.includes("/api/v1/audio/42884423?"));
  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),"42884423");

  assert.deepEqual(active.reloadReasons,[],
    "prefetch and source mapping must not trigger Play/Pause/Seek/QUALITY_CHANGE");
  assert.deepEqual(secondary.reloadReasons,[]);
  r.handlers.beforeunload();
});


test("W208 cold-start Loading attaches the provider before first track identity becomes playable",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",status:"loading"});
  r.window.__celikomBridgeNativeSetState({
    enabled:true,signedIn:true,apiOrigin:origin
  });

  // W60 sees the same Yandex state getter, but must not publish Loading as
  // current-track identity. Its separate provider candidate enables early hook attachment.
  void player.state;
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"");
  r.runIntervals();

  const provider=player.mediaController.currentMediaPlayer.value
    .currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const pending=provider.getFileInfo({trackId:"123"});
  await tick();
  const requests=r.window.__celikomBridgeNativeDrain();
  assert.equal(requests.length,1,
    "the first current-song file-info request must reach CELIKOM during Loading");
  assert.equal(requests[0].trackId,"123");
  r.window.__celikomBridgeNativeReceive(requests[0].requestId,makeGrant("123"));
  const mapped=await pending;
  assert.equal(mapped.downloadInfo.url,
    makeGrant("123").audioUrl+"&celikom_native_query_guard=0");
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"",
    "early provider attachment must not promote a Loading VE into current identity");

  player.snapshot.playerState.status.value="playing";
  void player.state;
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"123");

  const secondary=new r.NativeYandexPlayer({trackId:"456",status:"loading"});
  void secondary.state;
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"123",
    "a secondary Loading VE cannot steal the selected current track");

  // Its provider shares the pinned prototype, so a B prefetch is still exact
  // and cannot relabel the active A queue entity.
  const secondaryProvider=secondary.mediaController.currentMediaPlayer.value
    .currentMediaPlayer.mediaProvider.getFileInfoProvider;
  const prefetch=secondaryProvider.getFileInfo({trackId:"456"});
  await tick();
  const prefetchRequests=r.window.__celikomBridgeNativeDrain();
  assert.equal(prefetchRequests.length,1);
  assert.equal(prefetchRequests[0].trackId,"456");
  r.window.__celikomBridgeNativeReceive(prefetchRequests[0].requestId,makeGrant("456"));
  const prefetched=await prefetch;
  assert.equal(prefetched.downloadInfo.url,
    makeGrant("456").audioUrl+"&celikom_native_query_guard=0");
  assert.equal(r.window.__celikomBridgeNativeCurrentTrackId(),"123");
  r.handlers.beforeunload();
});
