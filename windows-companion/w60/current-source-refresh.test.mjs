import test from "node:test";
import assert from "node:assert/strict";
import {createCurrentSourceRefresh} from "./current-source-refresh.mjs";

function harness({status="playing",trackId="123",hasModule=true,moduleId=7123}={}) {
  class NativeYandexPlayback {
    constructor() {
      this.calls=[];
      this.snapshot={
        queueState:{currentEntity:{value:{entity:{data:{meta:{id:trackId,
          title:"Раскол", artists:[{name:"Исполнитель"}],durationMs:178000}}}}}},
        playerState:{status:{value:status},progress:{value:{position:73.42}}}
      };
    }
    get state() {return this.snapshot}
    async reloadEntity(reason) {this.calls.push(reason)}
    play() {return "OFFICIAL_YANDEX_PLAY"}
    pause() {return "OFFICIAL_YANDEX_PAUSE"}
    seek() {return "OFFICIAL_YANDEX_SEEK"}
  }
  const getter=Object.getOwnPropertyDescriptor(NativeYandexPlayback.prototype,"state").get;
  function webpackRequire(id) {return id===moduleId && hasModule ? {VE:NativeYandexPlayback}:null}
  webpackRequire.m=hasModule?{[moduleId]:function actualPlayerFactory(){/* signed player: reloadEntity playbackState mediaController */}}:{};
  return {NativeYandexPlayback,webpackRequire,getter};
}

test("W60 signed vendor class observer reloads current source without changing state/controls", async()=>{
  const h=harness(),events=[];
  const r=createCurrentSourceRefresh({onEvent:c=>events.push(c)});
  assert.equal(r.attach(h.webpackRequire),true);
  assert.equal(r.attached,true);
  const player=new h.NativeYandexPlayback();
  const state=player.state;
  assert.strictEqual(state,player.snapshot,"getter identity-preserving return");
  assert.equal(await r.request(),true);
  assert.deepEqual(player.calls,["QUALITY_CHANGE"]);
  assert.equal(player.snapshot.playerState.status.value,"playing");
  assert.equal(player.snapshot.playerState.progress.value.position,73.42);
  assert.equal(player.play(),"OFFICIAL_YANDEX_PLAY");
  assert.equal(player.pause(),"OFFICIAL_YANDEX_PAUSE");
  assert.equal(player.seek(),"OFFICIAL_YANDEX_SEEK");
  assert.ok(events.includes("NATIVE_TOGGLE_RELOAD_OK"));
  assert.ok(events.every(x=>/^[A-Z_]{3,48}$/.test(x)), "no track IDs or URLs logged");
  r.dispose();
  assert.strictEqual(Object.getOwnPropertyDescriptor(h.NativeYandexPlayback.prototype,"state").get,h.getter);
});

test("W60 paused Yandex remains paused and at the same position",async()=>{
  const h=harness({status:"paused"}),r=createCurrentSourceRefresh();
  assert.equal(r.attach(h.webpackRequire),true);
  const player=new h.NativeYandexPlayback();
  void player.state;
  assert.equal(await r.request(),true);
  assert.equal(player.calls.length,1);
  assert.equal(player.snapshot.playerState.status.value,"paused");
  assert.equal(player.snapshot.playerState.progress.value.position,73.42);
  r.dispose();
});

test("W60 no player, unsupported vendor and idle playback are safe no-ops",async()=>{
  const h=harness({hasModule:false}),r=createCurrentSourceRefresh();
  assert.equal(r.attach(h.webpackRequire),false);
  assert.equal(await r.request(),false);
  r.dispose();
  const h2=harness({status:"idle"}),events=[];
  const r2=createCurrentSourceRefresh({onEvent:c=>events.push(c)});
  assert.equal(r2.attach(h2.webpackRequire),true);
  const p=new h2.NativeYandexPlayback();
  void p.state;
  assert.equal(await r2.request(),false);
  assert.deepEqual(p.calls,[]);
  assert.ok(events.includes("NATIVE_TOGGLE_RELOAD_DEFERRED"));
  r2.dispose();
});

test("W60 quick toggles serialize official Yandex reloads and latest state wins",async()=>{
  const h=harness(),r=createCurrentSourceRefresh();
  assert.equal(r.attach(h.webpackRequire),true);
  const player=new h.NativeYandexPlayback();
  let release;
  player.reloadEntity=reason=>{player.calls.push(reason);return new Promise(resolve=>{release=resolve})};
  void player.state;
  const first=r.request();
  await new Promise(resolve=>setImmediate(resolve));
  assert.equal(player.calls.length,1);
  const second=r.request();
  release();
  await first;
  await new Promise(resolve=>setImmediate(resolve));
  assert.equal(player.calls.length,2);
  release();
  assert.equal(await second,true);
  r.dispose();
});

test("W60 pending callbacks cannot revive disposed binding or capture user data",async()=>{
  const h=harness(),r=createCurrentSourceRefresh();
  assert.equal(r.attach(h.webpackRequire),true);
  const player=new h.NativeYandexPlayback();
  void player.state;
  const pending=r.request();
  r.dispose();
  assert.equal(await pending,false);
  assert.equal(player.calls.length,0);
});

test("W60 malicious current-entity getter must not break original playback getter",async()=>{
  const h=harness(),r=createCurrentSourceRefresh();
  assert.equal(r.attach(h.webpackRequire),true);
  const p=new h.NativeYandexPlayback();
  const original=p.snapshot;
  Object.defineProperty(original.queueState.currentEntity,"value",
    {get(){throw Error("vendor entity metadata denied")}});
  assert.strictEqual(p.state,original);
  assert.equal(await r.request(),false);
  r.dispose();
});


test("W62 passive current-song identity is read-only and never a preloaded song",async()=>{
  const h=harness({status:"playing",trackId:"148222333"});
  const r=createCurrentSourceRefresh();
  assert.equal(r.attach(h.webpackRequire),true);
  const player=new h.NativeYandexPlayback();
  assert.equal(r.currentTrackId(),"","no player observed yet");
  void player.state;
  assert.equal(r.currentTrackId(),"148222333");
  assert.deepEqual(player.calls,[],"observing ID does not reload or touch media");
  player.snapshot.playerState.status.value="idle";
  assert.equal(r.currentTrackId(),"","stale paused track is not reported");
  player.snapshot.playerState.status.value="paused";
  assert.equal(r.currentTrackId(),"148222333","paused current entity remains observable");
  r.dispose();
  assert.equal(r.currentTrackId(),"","dispose clears all metadata");
});

test("W63 exact current song yields safe title artist duration without control mutations",()=>{
  const h=harness({trackId:"34483761"}),r=createCurrentSourceRefresh();
  assert.equal(r.attach(h.webpackRequire),true);
  const p=new h.NativeYandexPlayback();
  void p.state;
  assert.deepEqual(r.currentTrack(),{
    id:"34483761",title:"Раскол",artist:"Исполнитель",durationMs:178000,
    playbackState:"PLAYING"
  });
  assert.deepEqual(p.calls,[]);
  p.snapshot.queueState.currentEntity.value.entity.data.meta.title=
    "Name".repeat(150);
  assert.equal(r.currentTrack().title.length,180,"bounded presentation only");
  p.snapshot.queueState.currentEntity.value.entity.data.meta.id="bad";
  assert.equal(r.currentTrack(),null,"cannot expose untrusted identifier");
  r.dispose();
  assert.equal(r.currentTrack(),null);
});

test("W66 song and artist metadata keep uppercase D, digits and Unicode intact",()=>{
  const h=harness({trackId:"34483761"}),r=createCurrentSourceRefresh();
  assert.equal(r.attach(h.webpackRequire),true);
  const p=new h.NativeYandexPlayback();
  const meta=p.snapshot.queueState.currentEntity.value.entity.data.meta;
  meta.title="Город и Туман";
  meta.artists=[{name:"kavabanga Depo kolibri"}];
  void p.state;
  assert.deepEqual(r.currentTrack(),{
    id:"34483761",title:"Город и Туман",
    artist:"kavabanga Depo kolibri",durationMs:178000,
    playbackState:"PLAYING"
  });
  meta.title="TRITIA 10AGE 02468 ABCDFHJLNPRTVXZ";
  meta.artists=[{name:"中文 русский DÉPÔ 0123456789"}];
  assert.equal(r.currentTrack().title,meta.title);
  assert.equal(r.currentTrack().artist,meta.artists[0].name);
  meta.title="D\u0000evil\n";
  assert.equal(r.currentTrack().title,"D evil");
  assert.deepEqual(p.calls,[],"display-only observation never reloads media");
  r.dispose();
});


test("W77: exact current ID guard rejects async stale track before source reload",async()=>{
  const h=harness({trackId:"102494056"}),r=createCurrentSourceRefresh();
  assert.equal(r.attach(h.webpackRequire),true);
  const p=new h.NativeYandexPlayback();
  void p.state;
  const queued=r.request("102494056");
  p.snapshot.queueState.currentEntity.value.entity.data.meta.id="103624638";
  assert.equal(await queued,false,"recovery ticket no longer matches playing Yandex song");
  assert.deepEqual(p.calls,[],"must never reload unrelated track");
  assert.equal(await r.request("102494056"),false);
  assert.equal(await r.request("../nope"),false);
  assert.deepEqual(p.calls,[]);
  assert.equal(await r.request("103624638"),true);
  assert.deepEqual(p.calls,["QUALITY_CHANGE"]);
  r.dispose();
});

test("W141 stopped current entity is explicit but cannot trigger a reload",async()=>{
  const h=harness({status:"stopped",trackId:"34483761"}),r=createCurrentSourceRefresh();
  assert.equal(r.attach(h.webpackRequire),true);
  const p=new h.NativeYandexPlayback();
  void p.state;
  assert.equal(r.currentTrackId(),"34483761");
  assert.deepEqual(r.currentTrack(),{
    id:"34483761",title:"Раскол",artist:"Исполнитель",
    durationMs:178000,playbackState:"STOPPED"
  });
  assert.equal(await r.request(),false);
  assert.deepEqual(p.calls,[]);
  r.dispose();
});

test('W215 Loading identity reads the selected player without selecting a prefetched Loading player',async()=>{
  const h=harness(),r=createCurrentSourceRefresh();r.attach(h.webpackRequire);
  const selected=new h.NativeYandexPlayback();void selected.state;
  selected.snapshot.playerState.status.value='loading';
  const prefetch=new h.NativeYandexPlayback();prefetch.snapshot.queueState.currentEntity.value.entity.data.meta.id='456';
  prefetch.snapshot.playerState.status.value='loading';void prefetch.state;
  assert.equal(r.currentTrackId(),'');assert.equal(r.currentEntityTrackId(),'123');
  assert.equal(await r.request('123'),false);assert.deepEqual(selected.calls,[]);assert.deepEqual(prefetch.calls,[]);
  selected.snapshot.playerState.status.value='paused';void selected.state;
  assert.equal(r.currentTrackId(),'123');assert.equal(r.currentEntityTrackId(),'123');r.dispose();
});

test('W216 source ownership inspects only the selected entry and exports IDs only',()=>{
 const h=harness(),r=createCurrentSourceRefresh();r.attach(h.webpackRequire);const p=new h.NativeYandexPlayback();void p.state;
 p.snapshot.queueState.currentEntity.value.entity.mediaSourceData={data:{trackId:'456',urls:['private-url-not-exported']}};
 assert.deepEqual(r.sourceOwnership(data=>data?.trackId),{id:'123',sourceId:'456'});
 p.snapshot.playerState.status.value='loading';assert.equal(r.sourceOwnership(data=>data?.trackId),null);
 r.dispose();assert.equal(r.sourceOwnership(data=>data?.trackId),null);
});

test('W216 actual CURRENT audio source overrides a matching cached entity, without touching preloaded players',()=>{
 const h=harness(),r=createCurrentSourceRefresh();r.attach(h.webpackRequire);const p=new h.NativeYandexPlayback();void p.state;
 const entry=p.snapshot.queueState.currentEntity.value.entity;entry.mediaSourceData={data:{owner:'123'}};
 const audio={src:'old',currentSrc:'old',readyState:4};
 const cross={currentAudioElement:{value:audio},isCrossing:{value:false},secondMediaPlayer:{currentAudioElement:{value:{src:'other'}}}};
 p.mediaController={currentMediaPlayer:{value:cross}};
 const identify=data=>typeof data==='string'?({old:'456',new:'123'}[data]||''):data?.owner;
 assert.deepEqual(r.sourceOwnership(identify),{id:'123',sourceId:'456',kind:'audio'});
 audio.src='new';assert.equal(r.sourceOwnership(identify),null,'assigned and current URLs differ during native loading');
 audio.currentSrc='new';assert.deepEqual(r.sourceOwnership(identify),{id:'123',sourceId:'123',kind:'audio'});
 cross.isCrossing.value=true;assert.equal(r.sourceOwnership(identify),null,'native crossfade is not corrected');
 cross.isCrossing.value=false;audio.src=audio.currentSrc='original';assert.equal(r.sourceOwnership(identify),null,'original playback is not replaced based on stale cached data');
 r.dispose();
});

test("W218 signed 5.132 module address preserves paused source-only reload",async()=>{
 const h=harness({moduleId:27277,status:"paused"}),r=createCurrentSourceRefresh();
 assert.equal(r.attach(h.webpackRequire),true);const p=new h.NativeYandexPlayback();void p.state;
 assert.equal(await r.request(),true);assert.deepEqual(p.calls,["QUALITY_CHANGE"]);
 assert.equal(p.snapshot.playerState.status.value,"paused");assert.equal(p.snapshot.playerState.progress.value.position,73.42);r.dispose();
});
