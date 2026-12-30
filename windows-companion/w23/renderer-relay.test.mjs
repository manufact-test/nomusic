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
function createRenderer({
  hostname="desktop",protocol="musicapplication:",originValue="null",withPlayer=false,clock=Date,moduleId=7123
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
      const source={src:result.downloadInfo.urls[0],url:result.downloadInfo.url,data:result.downloadInfo};
      if(params?.entity) params.entity.mediaSourceData=source;
      return source;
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
      if(cross.currentAudioElement?.value){
        cross.currentAudioElement.value.src=source.src;
        cross.currentAudioElement.value.currentSrc=source.src;
        cross.currentAudioElement.value.readyState=4;
      }
      return source;
    }
  }
  const requireFn=id=>id==="native-resource"?{Resource}:
    id===moduleId && withPlayer?{VE:NativeYandexPlayer}:null;
  requireFn.m={"native-resource":function resourceFactory(){return '"get-file-info"';}};
  if(withPlayer)requireFn.m[moduleId]=function actualYandexPlaybackFactory(){/* signed player: reloadEntity playbackState mediaController */};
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
    URL,AbortController,WeakRef,fetch:undefined,Date:clock,
    setInterval:fn=>{intervals.push(fn);return intervals.length;},clearInterval:()=>{},
    setTimeout,clearTimeout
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


test("W215 a transient bridge miss completes the same native request without original-first reload",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123",position:67.4});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  let returned=false;
  const first=new r.Resource().getFileInfo({trackId:"123"}).then(v=>{returned=true;return v;});
  await tick();const initial=r.window.__celikomBridgeNativeDrain();
  assert.equal(initial.length,1);
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,{transient:true});
  await new Promise(resolve=>setTimeout(resolve,150));
  assert.equal(returned,false,"a temporary network miss is not a ready original source");
  const retry=r.window.__celikomBridgeNativeDrain();assert.equal(retry.length,1);
  assert.equal(retry[0].trackId,"123");assert.equal(retry[0].recovery,false);
  r.window.__celikomBridgeNativeReceive(retry[0].requestId,makeGrant("123"));
  assert.ok((await first).downloadInfo.url.startsWith(origin));
  r.window.__celikomBridgeNativeCheckDeferred();
  await new Promise(resolve=>setTimeout(resolve,900));
  assert.deepEqual(player.reloadReasons,[]);
  assert.equal(player.state.playerState.progress.value.position,67.4);
  assert.equal(player.state.playerState.status.value,"playing");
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
  const codes=[];
  for(let page; (page=r.window.__celikomBridgeNativeDrainDiagnostics()).length;)
    codes.push(...page.map(x=>x[0]));
  assert.ok(codes.includes("SOURCE_DEFERRED_WAITING"));
  assert.ok(codes.includes("SOURCE_DEFERRED_PROMOTED"));
  assert.ok(codes.includes("SOURCE_RECOVERY_RELOAD_OK"));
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


test("W210 natural current mapping consumes waiting VPN deferred candidate",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123"});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,makeGrant("123"));
  await first;
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true});
  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="456";
  void player.state;
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true});
  assert.ok(r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>x[0]==="SOURCE_DEFERRED_WAITING"&&x[1]==="456"));
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:true});
  const natural=new r.Resource().getFileInfo({trackId:"456"});
  await tick();
  const requests=r.window.__celikomBridgeNativeDrain();
  for(const req of requests)r.window.__celikomBridgeNativeReceive(req.requestId,makeGrant(req.trackId));
  await natural;
  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),"456");
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false});
  r.window.__celikomBridgeNativeCheckDeferred();
  assert.ok(!r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>x[0]==="SOURCE_DEFERRED_PROMOTED"&&x[1]==="456"));
  assert.deepEqual(player.reloadReasons,[]);
  r.handlers.beforeunload();
});

test("W215 Loading natural mapping consumes obsolete lookup recovery",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123"});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,makeGrant("123"));
  await first;
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true});
  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="456";
  void player.state;
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true});
  assert.ok(r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>x[0]==="SOURCE_DEFERRED_WAITING"&&x[1]==="456"));
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:true});
  player.snapshot.playerState.status.value="loading";
  const natural=new r.Resource().getFileInfo({trackId:"456"});
  await tick();
  const requests=r.window.__celikomBridgeNativeDrain();
  for(const req of requests)r.window.__celikomBridgeNativeReceive(req.requestId,makeGrant(req.trackId));
  await natural;
  player.snapshot.playerState.status.value="playing";
  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),"456");
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false});
  r.window.__celikomBridgeNativeCheckDeferred();
  assert.ok(!r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>x[0]==="SOURCE_DEFERRED_PROMOTED"&&x[1]==="456"));
  await new Promise(resolve=>setTimeout(resolve,1000));
  assert.deepEqual(player.reloadReasons,[]);
  r.handlers.beforeunload();
});
test("W215 natural mapping cancels an already promoted lookup job",async()=>{
  const r=createRenderer({withPlayer:true});
  const player=new r.NativeYandexPlayer({trackId:"123"});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});
  void player.state; r.runIntervals();
  const first=new r.Resource().getFileInfo({trackId:"123"});
  await tick();
  const initial=r.window.__celikomBridgeNativeDrain();
  r.window.__celikomBridgeNativeReceive(initial[0].requestId,makeGrant("123"));
  await first;
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true});
  player.snapshot.queueState.currentEntity.value.entity.data.meta.id="456";
  void player.state;
  r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true});
  assert.ok(r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>x[0]==="SOURCE_DEFERRED_WAITING"&&x[1]==="456"));
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:true});
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false});
  r.window.__celikomBridgeNativeCheckDeferred();
  const natural=new r.Resource().getFileInfo({trackId:"456"});
  await tick();
  const requests=r.window.__celikomBridgeNativeDrain();
  for(const req of requests)r.window.__celikomBridgeNativeReceive(req.requestId,makeGrant(req.trackId));
  await natural;
  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),"456");
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false});
  r.window.__celikomBridgeNativeCheckDeferred();

  await new Promise(resolve=>setTimeout(resolve,1000));
  assert.deepEqual(player.reloadReasons,[]);
  r.handlers.beforeunload();
});

for (const status of ['playing','paused']) {
  test(`W215 VPN suspension and Next preserve ${status} inside the same source request`,async()=>{
    const r=createRenderer({withPlayer:true}),p=new r.NativeYandexPlayer({trackId:'123',status,position:23.4});
    void p.state;r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});r.runIntervals();
    r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true});
    p.snapshot.queueState.currentEntity.value.entity.data.meta.id='456';void p.state;
    let completed=false;const pending=new r.Resource().getFileInfo({trackId:'456'}).then(v=>{completed=true;return v;});
    await new Promise(done=>setTimeout(done,30));assert.equal(completed,false);
    assert.equal(r.window.__celikomBridgeNativeDrain().length,0);
    r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false});
    await tick();r.runIntervals();
    const requests=r.window.__celikomBridgeNativeDrain();assert.equal(requests.length,1);
    r.window.__celikomBridgeNativeReceive(requests[0].requestId,makeGrant('456'));
    const result=await pending;await tick();r.runIntervals();
    assert.equal(result.downloadInfo.trackId,'456');assert.equal(result.downloadInfo.url,makeGrant('456').audioUrl+'&celikom_native_query_guard=0');
    assert.deepEqual(p.reloadReasons,[]);assert.equal(p.snapshot.playerState.status.value,status);
    assert.equal(p.snapshot.playerState.progress.value.position,23.4);r.handlers.beforeunload();
  });
}
for (const signedIn of [true,false]) {
  test(`W215 ${signedIn?'Stop':'logout'} cancels a source request suspended for VPN`,async()=>{
    const r=createRenderer({withPlayer:true}),p=new r.NativeYandexPlayer({trackId:'123'});void p.state;
    r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});r.runIntervals();
    r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin,networkRecoveryPending:true});
    const pending=new r.Resource().getFileInfo({trackId:'123'});await tick();
    r.window.__celikomBridgeNativeSetState({enabled:false,signedIn,apiOrigin:origin,networkRecoveryPending:false});
    assert.equal((await pending).downloadInfo.url,'https://official.yandex.example/stream');
    assert.equal(r.window.__celikomBridgeNativeDrain().length,0);assert.deepEqual(p.reloadReasons,[]);r.handlers.beforeunload();
  });
}

for(const status of ['playing','paused']){
 test(`W216 current Basta with cached Skriptonit is repaired once, preserving ${status} and seek`,async()=>{
  const r=createRenderer({withPlayer:true}),p=new r.NativeYandexPlayer({trackId:'48592437',status,position:73.4});
  void p.state;r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});r.runIntervals();
  const mapped=new r.Resource().getFileInfo({trackId:'48592437'});await tick();
  for(const req of r.window.__celikomBridgeNativeDrain())r.window.__celikomBridgeNativeReceive(req.requestId,makeGrant(req.trackId));
  const data=(await mapped).downloadInfo;
  const entity=p.snapshot.queueState.currentEntity.value.entity;
  entity.mediaSourceData={data};entity.data.meta.id='48591588';void p.state;
  r.window.__celikomBridgeNativeCheckDeferred();await tick();
  assert.equal(r.window.__celikomBridgeNativeStatus(),'NATIVE_RECOVERING');
  const req=r.window.__celikomBridgeNativeDrain();assert.equal(req.length,1);assert.equal(req[0].trackId,'48591588');
  r.window.__celikomBridgeNativeReceive(req[0].requestId,makeGrant('48591588'));
  await tick();await tick();await tick();
  assert.deepEqual(p.reloadReasons,['QUALITY_CHANGE']);
  assert.equal(entity.mediaSourceData.data.trackId,'48591588');
  assert.equal(entity.mediaSourceData.data.url,makeGrant('48591588').audioUrl+'&celikom_native_query_guard=0');
  assert.equal(p.snapshot.playerState.status.value,status);assert.equal(p.snapshot.playerState.progress.value.position,73.4);
  for(let i=0;i<5;i++)r.window.__celikomBridgeNativeCheckDeferred();await tick();
  assert.deepEqual(p.reloadReasons,['QUALITY_CHANGE']);assert.equal(r.window.__celikomBridgeNativeDrain().length,0);
  const codes=[];for(let page;(page=r.window.__celikomBridgeNativeDrainDiagnostics()).length;)codes.push(...page.map(x=>x[0]));
  assert.ok(codes.includes('CURRENT_SOURCE_IDENTITY_MISMATCH'));assert.ok(codes.includes('CURRENT_SOURCE_IDENTITY_REPAIRED'));
  assert.equal(r.window.__celikomBridgeNativeStatus(),'NATIVE_MAPPING_ACCEPTED');r.handlers.beforeunload();
 });
}
test('W216 Stop during wrong-song repair cannot reload after a late grant',async()=>{
 const r=createRenderer({withPlayer:true}),p=new r.NativeYandexPlayer({trackId:'123'});void p.state;
 r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});r.runIntervals();
 const first=new r.Resource().getFileInfo({trackId:'123'});await tick();
 for(const q of r.window.__celikomBridgeNativeDrain())r.window.__celikomBridgeNativeReceive(q.requestId,makeGrant(q.trackId));
 const entity=p.snapshot.queueState.currentEntity.value.entity;entity.mediaSourceData={data:(await first).downloadInfo};entity.data.meta.id='456';void p.state;
 r.window.__celikomBridgeNativeCheckDeferred();await tick();const requests=r.window.__celikomBridgeNativeDrain();
 assert.equal(requests.length,1);r.window.__celikomBridgeNativeSetState({enabled:false,signedIn:true,apiOrigin:origin});
 r.window.__celikomBridgeNativeReceive(requests[0].requestId,makeGrant('456'));await tick();await tick();
 assert.deepEqual(p.reloadReasons,[]);assert.equal(r.window.__celikomBridgeNativeStatus(),'ORIGINAL');r.handlers.beforeunload();
});
test('W216 genuine original audio is never corrected based on its metadata alone',async()=>{
 const r=createRenderer({withPlayer:true}),p=new r.NativeYandexPlayer({trackId:'123'});void p.state;
 r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});r.runIntervals();
 p.snapshot.queueState.currentEntity.value.entity.mediaSourceData={data:{trackId:'456',urls:['https://official.yandex.example/native']}};
 r.window.__celikomBridgeNativeCheckDeferred();await tick();assert.deepEqual(p.reloadReasons,[]);
 assert.equal(r.window.__celikomBridgeNativeDrain().length,0);r.handlers.beforeunload();
});

test('W216 an authoritative missing replacement restores the actual original song while paused',async()=>{
 const r=createRenderer({withPlayer:true}),p=new r.NativeYandexPlayer({trackId:'123',status:'paused',position:49});void p.state;
 r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});r.runIntervals();
 const first=new r.Resource().getFileInfo({trackId:'123'});await tick();
 for(const q of r.window.__celikomBridgeNativeDrain())r.window.__celikomBridgeNativeReceive(q.requestId,makeGrant(q.trackId));
 const entity=p.snapshot.queueState.currentEntity.value.entity;entity.mediaSourceData={data:(await first).downloadInfo};entity.data.meta.id='456';void p.state;
 r.window.__celikomBridgeNativeCheckDeferred();await tick();
 const qs=r.window.__celikomBridgeNativeDrain();assert.equal(qs.length,1);r.window.__celikomBridgeNativeReceive(qs[0].requestId,null);
 await tick();await tick();await tick();
 assert.deepEqual(p.reloadReasons,['QUALITY_CHANGE']);assert.equal(entity.mediaSourceData.data.trackId,'456');
 assert.equal(entity.mediaSourceData.data.url,'https://official.yandex.example/stream');
 assert.equal(p.snapshot.playerState.status.value,'paused');assert.equal(p.snapshot.playerState.progress.value.position,49);
 assert.equal(r.window.__celikomBridgeNativeStatus(),'NATIVE_CONNECTED');r.handlers.beforeunload();
});
test('W216 Next during identity repair cancels the obsolete B refresh',async()=>{
 const r=createRenderer({withPlayer:true}),p=new r.NativeYandexPlayer({trackId:'123'});void p.state;
 r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});r.runIntervals();
 const first=new r.Resource().getFileInfo({trackId:'123'});await tick();
 for(const q of r.window.__celikomBridgeNativeDrain())r.window.__celikomBridgeNativeReceive(q.requestId,makeGrant(q.trackId));
 const entity=p.snapshot.queueState.currentEntity.value.entity;entity.mediaSourceData={data:(await first).downloadInfo};entity.data.meta.id='456';void p.state;
 r.window.__celikomBridgeNativeCheckDeferred();await tick();const requests=r.window.__celikomBridgeNativeDrain();assert.equal(requests.length,1);
 entity.data.meta.id='789';entity.mediaSourceData=null;void p.state;
 r.window.__celikomBridgeNativeReceive(requests[0].requestId,makeGrant('456'));await tick();await tick();
 assert.deepEqual(p.reloadReasons,[]);r.handlers.beforeunload();
});

test('W216 unresolved native identity repair is bounded and cannot start a reload loop',async()=>{
 const r=createRenderer({withPlayer:true}),p=new r.NativeYandexPlayer({trackId:'123'});void p.state;
 r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});r.runIntervals();
 const first=new r.Resource().getFileInfo({trackId:'123'});await tick();
 for(const q of r.window.__celikomBridgeNativeDrain())r.window.__celikomBridgeNativeReceive(q.requestId,makeGrant(q.trackId));
 const entity=p.snapshot.queueState.currentEntity.value.entity;entity.mediaSourceData={data:(await first).downloadInfo};entity.data.meta.id='456';void p.state;
 p.reloadEntity=async reason=>{p.reloadReasons.push(reason);throw Error('genuine vendor failure');};
 r.window.__celikomBridgeNativeCheckDeferred();await tick();
 const requests=r.window.__celikomBridgeNativeDrain();assert.equal(requests.length,1);
 r.window.__celikomBridgeNativeReceive(requests[0].requestId,makeGrant('456'));
 await tick();await tick();await tick();await tick();
 assert.equal(r.window.__celikomBridgeNativeStatus(),'NATIVE_SOURCE_FAILED');
 assert.deepEqual(p.reloadReasons,['QUALITY_CHANGE','QUALITY_CHANGE']);
 for(let i=0;i<5;i++)r.window.__celikomBridgeNativeCheckDeferred();await tick();
 assert.equal(r.window.__celikomBridgeNativeDrain().length,0);
 assert.equal(p.reloadReasons.length,2);r.handlers.beforeunload();
});

for(const status of ['playing','paused']){
 test(`W216 stable audible-source A under queue B is repaired despite B historical mapping and correct cache, ${status}`,async()=>{
  let now=Date.now();class Clock extends Date{static now(){return now;}}
  const r=createRenderer({withPlayer:true,clock:Clock}),p=new r.NativeYandexPlayer({trackId:'48591588',status,position:91});void p.state;
  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});r.runIntervals();
  const map=async id=>{const wait=new r.Resource().getFileInfo({trackId:id});await tick();for(const q of r.window.__celikomBridgeNativeDrain())r.window.__celikomBridgeNativeReceive(q.requestId,makeGrant(q.trackId));return (await wait).downloadInfo;};
  const correctB=await map('48591588');
  p.snapshot.queueState.currentEntity.value.entity.data.meta.id='48592437';void p.state;const oldA=await map('48592437');
  const entry=p.snapshot.queueState.currentEntity.value.entity;entry.data.meta.id='48591588';entry.mediaSourceData={data:correctB};void p.state;
  const cross=p.mediaController.currentMediaPlayer.value;
  cross.currentAudioElement={value:{src:oldA.url+'?vsid=test&source_index=0',currentSrc:oldA.url+'?vsid=test&source_index=0',readyState:4}};
  cross.isCrossing={value:false};
  r.window.__celikomBridgeNativeCheckDeferred();await tick();assert.deepEqual(p.reloadReasons,[],'no correction during a short native transition');
  now+=750;r.window.__celikomBridgeNativeCheckDeferred();await tick();await tick();await tick();
  assert.deepEqual(p.reloadReasons,['QUALITY_CHANGE']);
  assert.equal(cross.currentAudioElement.value.src,correctB.url);assert.equal(entry.data.meta.id,'48591588');
  assert.equal(p.snapshot.playerState.status.value,status);assert.equal(p.snapshot.playerState.progress.value.position,91);
  for(let i=0;i<5;i++)r.window.__celikomBridgeNativeCheckDeferred();await tick();assert.equal(p.reloadReasons.length,1);
  r.handlers.beforeunload();
 });
}

test("W218 official 5.132 address attaches actual live provider instead of endpoint fallback",async()=>{
 const r=createRenderer({withPlayer:true,moduleId:27277}),p=new r.NativeYandexPlayer();
 r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin});void p.state;
 r.runIntervals();await tick();
 assert.ok(r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>x[0]==="RESOURCE_HOOK_LIVE_MEDIA_PROVIDER_ATTACHED"));
 r.handlers.beforeunload();
});
