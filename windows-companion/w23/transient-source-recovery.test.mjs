import test from "node:test";
import assert from "node:assert/strict";
import { createTransientSourceRecovery } from "./transient-source-recovery.mjs";
import { createDeferredTrackRecovery } from "./deferred-track-recovery.mjs";
import { createRouteSourceReloadCoordinator } from "./route-source-reload-coordinator.mjs";

const pause = ms => new Promise(resolve => setTimeout(resolve, ms));

test("W76: 13 KARAT Ty id=106040459 recovers after one local HTTP timeout", async () => {
  let current="106040459", active=true, tries=0, reloads=0;
  const events=[];
  const recovery=createTransientSourceRecovery({
    active:()=>active,
    currentTrackId:()=>current,
    prime:async id=>{ assert.equal(id,"106040459"); tries++; return tries===2; },
    reload:async()=>{ reloads++; return true; },
    onEvent:(code,id)=>events.push([code,id]),
    delays:[2,2], confirmationDelayMs:0
  });
  assert.equal(recovery.schedule("106040459"),true);
  assert.equal(recovery.schedule("106040459"),false,"duplicate local misses dedupe");
  await pause(50);
  assert.equal(tries,2);
  assert.equal(reloads,1,"Yandex source refresh exactly once");
  assert.equal(recovery.pendingCount,0);
  assert.ok(events.some(x=>x[0]==="SOURCE_RECOVERY_RELOAD_OK"&&x[1]==="106040459"));
});

test("W96: verified decoder cancels pending redundant 403 reload before it can pop",async()=>{
  const events=[], id="40371622";
  let primeCalls=0, reloadCalls=0;
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=>id,
    prime:async()=>{primeCalls++;return true;},
    reload:async()=>{reloadCalls++;return true;},
    delays:[45],onEvent:(code,track)=>events.push([code,track])
  });
  assert.equal(recovery.schedule(id),true);
  assert.equal(recovery.confirmedCurrentSource(id),true);
  assert.equal(recovery.pendingCount,0);
  assert.equal(recovery.confirmedCurrentSource(id),false);
  await pause(90);
  assert.equal(primeCalls,0);
  assert.equal(reloadCalls,0);
  assert.ok(events.some(([code,track])=>code==="SOURCE_RECOVERY_DECODER_ALREADY_PLAYING"&&track===id));
});
test("W96: wrong or stale decoder proof cannot stop actual recovery",async()=>{
  let current="89285816", calls=0;
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=>current,
    prime:async()=>{calls++;return true;},
    reload:async()=>true, delays:[10]
  });
  assert.equal(recovery.schedule(current),true);
  assert.equal(recovery.confirmedCurrentSource("40371622"),false);
  current="109";
  assert.equal(recovery.confirmedCurrentSource("89285816"),false);
  await pause(30);
  assert.equal(calls,0,"do not fetch or reload for switched-away tracks");
});
test("W99: verified source cancels a retry while its fresh grant is resolving",async()=>{
  let started, finish, reloads=0;
  const entered=new Promise(resolve=>started=resolve);
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=>"40371622",
    prime:()=>{started();return new Promise(resolve=>{finish=resolve})},
    reload:async()=>{reloads++;return true;},delays:[1]
  });
  recovery.schedule("40371622");
  await entered;
  assert.equal(recovery.confirmedCurrentSource("40371622"),true);
  finish(true);
  await pause(10);
  assert.equal(reloads,0,"confirmed current decoder must not be reloaded a second time");
  assert.equal(recovery.pendingCount,0);
});
test("W99: verified source cannot interrupt a reload that already started",async()=>{
  let started, finish, reloads=0;
  const entered=new Promise(resolve=>started=resolve);
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=>"40371622",
    prime:async()=>true,
    reload:()=>{reloads++;started();return new Promise(resolve=>{finish=resolve})},
    delays:[1], confirmationDelayMs:0
  });
  recovery.schedule("40371622");
  await entered;
  assert.equal(recovery.confirmedCurrentSource("40371622"),false);
  finish(true);
  await pause(10);
  assert.equal(reloads,1);
  assert.equal(recovery.pendingCount,0);
});

test("W103: fresh decoder confirmation during post-prime grace suppresses redundant reload",async()=>{
  const id="40371622", events=[];
  let primes=0, reloads=0;
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=>id,
    prime:async()=>{primes++;return true;},
    reload:async()=>{reloads++;return true;},
    delays:[1],confirmationDelayMs:90,
    onEvent:(code,track)=>events.push([code,track])
  });
  assert.equal(recovery.schedule(id),true);
  await pause(20);
  assert.equal(primes,1,"the fresh grant was resolved");
  assert.equal(recovery.confirmedCurrentSource(id),true,
    "CDP-confirmed current CELIKOM decoder cancels the post-prime window");
  await pause(110);
  assert.equal(reloads,0,"a redundant player reload is never started");
  assert.equal(recovery.pendingCount,0);
  assert.ok(events.some(([code,track])=>
    code==="SOURCE_RECOVERY_DECODER_ALREADY_PLAYING"&&track===id));
});
test("W103: a track switch during post-prime grace suppresses the stale reload",async()=>{
  const id="40371622";
  let current=id, primes=0, reloads=0;
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=>current,
    prime:async()=>{primes++;return true;},
    reload:async()=>{reloads++;return true;},
    delays:[1],confirmationDelayMs:70
  });
  assert.equal(recovery.schedule(id),true);
  await pause(20);
  current="106040459";
  await pause(90);
  assert.equal(primes,1);
  assert.equal(reloads,0,"a retry must never reload a track that is no longer current");
  assert.equal(recovery.pendingCount,0);
});
test("W103: without fresh decoder confirmation, recovery reload proceeds after grace",async()=>{
  const id="40371622";
  let reloads=0;
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=>id,
    prime:async()=>true,
    reload:async()=>{reloads++;return true;},
    delays:[1],confirmationDelayMs:30
  });
  assert.equal(recovery.schedule(id),true);
  await pause(60);
  assert.equal(reloads,1,"stuck expired source still recovers after the bounded grace");
  assert.equal(recovery.pendingCount,0);
});
test("W76: no source reload if user switched songs before delayed retry",async()=>{
  let current="106040459", calls=0;
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=>current,
    prime:async()=>{calls++;return true;},
    reload:async()=>{throw Error("wrong song reload");},
    delays:[8]
  });
  assert.equal(recovery.schedule(current),true);
  current="27323616";
  await pause(35);
  assert.equal(calls,0);
  assert.equal(recovery.pendingCount,0);
});
test("W76: no reload after Stop, logout or route invalidation while resolving",async()=>{
  let active=true, finish;
  let reloads=0;
  const recovery=createTransientSourceRecovery({
    active:()=>active,currentTrackId:()=> "106040459",
    prime:()=>new Promise(resolve=>{finish=resolve;}),
    reload:async()=>{reloads++;return true;},
    delays:[2]
  });
  recovery.schedule("106040459");
  await pause(15);
  active=false;
  recovery.cancel();
  finish(true);
  await pause(10);
  assert.equal(reloads,0);
  assert.equal(recovery.pendingCount,0);
});
test("W76: absent replacement never schedules recovery by itself",async()=>{
  let reloads=0;
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=> "106040459",
    prime:async()=>{throw Error("no request expected");},
    reload:async()=>{reloads++;return true;}
  });
  assert.equal(recovery.schedule("not-a-track"),false);
  assert.equal(recovery.pendingCount,0);
  assert.equal(reloads,0);
});
test("W76: at most two retry attempts after sustained network outage",async()=>{
  let attempts=0;
  const events=[];
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=> "106040459",
    prime:async()=>{attempts++;return false;},
    reload:async()=>{throw Error("must not reload");},
    onEvent:(code)=>events.push(code),delays:[1,1]
  });
  recovery.schedule("106040459");
  // The retry chain uses two real timers and an async continuation. Give
  // Windows CI scheduler contention enough headroom without changing delays.
  await pause(150);
  assert.equal(attempts,2);
  assert.ok(events.includes("SOURCE_RECOVERY_EXHAUSTED"));
  assert.equal(recovery.pendingCount,0);
});

test("W152 route handoff pauses pending source reload and resumes only after route validation",async()=>{
  const id="106040459";
  let current=id,primes=0,reloads=0;
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=>current,
    prime:async()=>{primes++;return true;},
    reload:async()=>{reloads++;return true;},
    delays:[20],confirmationDelayMs:0
  });
  assert.equal(recovery.schedule(id),true);
  recovery.setPaused(true);
  await pause(35);
  assert.equal(primes,0,"route transition must not issue recovery requests mid-handoff");
  assert.equal(reloads,0,"route transition must not reload the player");
  recovery.setPaused(false);
  await pause(35);
  assert.equal(primes,1,"recovery resumes against the fresh route");
  assert.equal(reloads,1,"only one source refresh is issued after route recovery");
  assert.equal(recovery.pendingCount,0);
});


test("authoritative original terminates transient recovery without reload or exhaustion", async () => {
  const events=[];
  let attempts=0, reloads=0;
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=>"123",
    prime:async()=>{attempts++;return "original";},
    reload:async()=>{reloads++;return true;},delays:[1,1],
    onEvent:code=>events.push(code)
  });
  recovery.schedule("123");
  await pause(80);
  assert.equal(attempts,1);
  assert.equal(reloads,0);
  assert.equal(recovery.pendingCount,0);
  assert.ok(events.includes("SOURCE_RECOVERY_ORIGINAL"));
  assert.ok(!events.includes("SOURCE_RECOVERY_EXHAUSTED"));
});
test("next track cancels paused obsolete jobs before route recovery resumes", async () => {
  let current="123", primes=[];
  const recovery=createTransientSourceRecovery({
    active:()=>true,currentTrackId:()=>current,
    prime:async id=>{primes.push(id);return "original";},
    reload:async()=>false,delays:[1]
  });
  recovery.setPaused(true);
  recovery.schedule("123");
  current="456";
  recovery.cancelObsolete(current);
  assert.equal(recovery.pendingCount,0);
  recovery.schedule(current);
  recovery.setPaused(false);
  await pause(80);
  assert.deepEqual(primes,["456"]);
  assert.equal(recovery.pendingCount,0);
});

test("W201: route revalidation coalesces with a deferred reload already in flight", async () => {
  const id = "69125202";
  let current = id, recoveryEpoch = 24, reloadCalls = 0, releaseReload;
  let enteredReload;
  const entered = new Promise(resolve => { enteredReload = resolve; });
  const heldReload = new Promise(resolve => { releaseReload = resolve; });
  let sourceRecovery = null, deferredRecovery = null;
  const routeReload = createRouteSourceReloadCoordinator({
    currentTrackId: () => current,
    epoch: () => recoveryEpoch,
    reload: async trackId => {
      reloadCalls++;
      assert.equal(trackId, id);
      enteredReload();
      return heldReload;
    },
    onRestored: trackId => {
      deferredRecovery?.cancel(trackId);
      sourceRecovery?.cancelTrack(trackId);
    }
  });
  const events = [];
  sourceRecovery = createTransientSourceRecovery({
    active: () => true,
    currentTrackId: () => current,
    prime: async () => true,
    reload: trackId => routeReload.request(trackId),
    delays: [1],
    confirmationDelayMs: 0,
    onEvent: (code, trackId) => events.push([code, trackId])
  });
  deferredRecovery = createDeferredTrackRecovery({
    currentTrackId: () => current,
    active: () => true,
    schedule: trackId => sourceRecovery.schedule(trackId)
  });
  assert.equal(deferredRecovery.record(id), true);
  assert.equal(deferredRecovery.check(), true);
  await entered;
  const routeRequest = routeReload.request(id);
  releaseReload(true);
  assert.equal(await routeRequest, "coalesced");
  await pause(25);
  assert.equal(reloadCalls, 1, "both recovery paths issue one QUALITY_CHANGE");
  assert.equal(sourceRecovery.pendingCount, 0);
  assert.equal(deferredRecovery.candidateCount, 0);
  assert.ok(events.some(([code, trackId]) =>
    code === "SOURCE_RECOVERY_RELOAD_OK" && trackId === id));
});

test("W201: an already-restored current source suppresses a later deferred retry", async () => {
  const id = "69125202";
  let current = id, reloadCalls = 0;
  let sourceRecovery = null, deferredRecovery = null;
  const events = [];
  const routeReload = createRouteSourceReloadCoordinator({
    currentTrackId: () => current,
    epoch: () => 24,
    reload: async () => { reloadCalls++; return true; },
    onRestored: trackId => {
      deferredRecovery?.cancel(trackId);
      sourceRecovery?.cancelTrack(trackId);
    }
  });
  sourceRecovery = createTransientSourceRecovery({
    active: () => true,
    currentTrackId: () => current,
    prime: async trackId =>
      routeReload.wasRestored(trackId) ? "already-restored" : true,
    reload: trackId => routeReload.request(trackId),
    delays: [1],
    confirmationDelayMs: 0,
    onEvent: code => events.push(code)
  });
  deferredRecovery = createDeferredTrackRecovery({
    currentTrackId: () => current,
    active: () => true,
    schedule: trackId => sourceRecovery.schedule(trackId)
  });
  deferredRecovery.record(id);
  assert.equal(await routeReload.request(id), true);
  assert.equal(deferredRecovery.candidateCount, 0);
  assert.equal(deferredRecovery.check(), false);
  assert.equal(sourceRecovery.schedule(id), true);
  await pause(25);
  assert.equal(reloadCalls, 1, "a completed route reload cannot be repeated");
  assert.equal(sourceRecovery.pendingCount, 0);
  assert.ok(events.includes("SOURCE_RECOVERY_ALREADY_RESTORED"));
});

test("W201: route completion cancels a deferred retry still in its confirmation window", async () => {
  const id = "69125202";
  let reloadCalls = 0, primeCalls = 0;
  let sourceRecovery = null;
  const events = [];
  const routeReload = createRouteSourceReloadCoordinator({
    currentTrackId: () => id,
    epoch: () => 24,
    reload: async () => { reloadCalls++; return true; },
    onRestored: trackId => sourceRecovery?.cancelTrack(trackId)
  });
  sourceRecovery = createTransientSourceRecovery({
    active: () => true,
    currentTrackId: () => id,
    prime: async () => { primeCalls++; return true; },
    reload: trackId => routeReload.request(trackId),
    delays: [1],
    confirmationDelayMs: 90,
    onEvent: code => events.push(code)
  });
  assert.equal(sourceRecovery.schedule(id), true);
  await pause(20);
  assert.equal(primeCalls, 1);
  assert.equal(await routeReload.request(id), true);
  await pause(105);
  assert.equal(reloadCalls, 1, "route completion cancels the later retry timer");
  assert.equal(sourceRecovery.pendingCount, 0);
  assert.ok(events.includes("SOURCE_RECOVERY_ALREADY_RESTORED"));
});

test("W201: a track switch while a deferred retry is resolving prevents stale reload", async () => {
  const id = "69125202", other = "106040459";
  let current = id, finishPrime, enterPrime, reloadCalls = 0;
  const entered = new Promise(resolve => { enterPrime = resolve; });
  const routeReload = createRouteSourceReloadCoordinator({
    currentTrackId: () => current,
    epoch: () => 24,
    reload: async () => { reloadCalls++; return true; }
  });
  const recovery = createTransientSourceRecovery({
    active: () => true,
    currentTrackId: () => current,
    prime: () => {
      enterPrime();
      return new Promise(resolve => { finishPrime = resolve; });
    },
    reload: trackId => routeReload.request(trackId),
    delays: [1],
    confirmationDelayMs: 0
  });
  assert.equal(recovery.schedule(id), true);
  await entered;
  current = other;
  finishPrime(true);
  await pause(25);
  assert.equal(reloadCalls, 0, "a retry cannot reload a track that is no longer current");
  assert.equal(recovery.pendingCount, 0);
});

test("W201: a new recovery epoch permits one fresh source reload", async () => {
  const id = "69125202";
  let recoveryEpoch = 24, reloadCalls = 0;
  const routeReload = createRouteSourceReloadCoordinator({
    currentTrackId: () => id,
    epoch: () => recoveryEpoch,
    reload: async () => { reloadCalls++; return true; }
  });
  assert.equal(await routeReload.request(id), true);
  assert.equal(await routeReload.request(id), "already-restored");
  recoveryEpoch++;
  assert.equal(await routeReload.request(id), true);
  assert.equal(reloadCalls, 2);
});

test("W201: completed route recovery history remains bounded", async () => {
  let current = "1", reloads = 0;
  const routeReload = createRouteSourceReloadCoordinator({
    currentTrackId: () => current,
    epoch: () => 24,
    reload: async () => { reloads++; return true; }
  });
  for (let i = 1; i <= 70; i++) {
    current = String(i);
    assert.equal(await routeReload.request(current), true);
  }
  current = "1";
  assert.equal(await routeReload.request("1"), true,
    "an old entry is evicted and can be revalidated again");
  assert.equal(reloads, 71);
});

test('W215 newer source failure upgrades a lookup job and survives its natural mapping',async()=>{
  let reloads=0;
  const r=createTransientSourceRecovery({prime:async()=>true,reload:async()=>{reloads++;return true;},
    currentTrackId:()=> '123',active:()=>true,delays:[0],confirmationDelayMs:0});
  assert.equal(r.schedule('123','lookup'),true);
  assert.equal(r.schedule('123','expired'),false);
  assert.equal(r.completeLookup('123'),false);
  await new Promise(done=>setTimeout(done,30));assert.equal(reloads,1);r.cancel();
});
test('W215 completion consumes only obsolete lookup work, including an in-flight prime',async()=>{
  let release,reloads=0;
  const r=createTransientSourceRecovery({prime:()=>new Promise(done=>release=done),
    reload:async()=>{reloads++;return true;},currentTrackId:()=> '123',active:()=>true,delays:[0],confirmationDelayMs:0});
  r.schedule('123','lookup');await new Promise(done=>setTimeout(done,10));
  assert.equal(r.completeLookup('123'),true);release(true);
  await new Promise(done=>setTimeout(done,15));assert.equal(reloads,0);r.cancel();
});
test('W215 waiting for native readiness spends no prime/reload attempts and remains bounded',async()=>{
  let ready=false,primes=0,reloads=0;
  const r=createTransientSourceRecovery({prime:async()=>{primes++;return true;},
    reload:async()=>{reloads++;return true;},currentTrackId:()=> '123',active:()=>true,
    ready:()=>ready,waitBudgetMs:400,delays:[0],confirmationDelayMs:0});
  r.schedule('123','lookup');await new Promise(done=>setTimeout(done,30));
  assert.equal(primes,0);assert.equal(reloads,0);ready=true;
  await new Promise(done=>setTimeout(done,130));assert.equal(primes,1);assert.equal(reloads,1);r.cancel();
});

test('W215 unready recovery expires without spending attempts and Next removes obsolete waits',async()=>{
  let id='123',calls=0;const events=[];
  const r=createTransientSourceRecovery({prime:async()=>{calls++;return true;},reload:async()=>{calls++;return true;},
    active:()=>true,currentTrackId:()=>id,ready:()=>false,waitBudgetMs:30,delays:[0],onEvent:c=>events.push(c)});
  r.schedule('123','expired');await pause(60);assert.equal(calls,0);assert.equal(r.pendingCount,0);
  assert.ok(events.includes('SOURCE_RECOVERY_WAIT_EXHAUSTED'));
  r.schedule('123','lookup');id='456';r.cancelObsolete(id);await pause(40);assert.equal(calls,0);assert.equal(r.pendingCount,0);r.cancel();
});

test('W215 readiness flapping cannot restart the bounded waiting window',async()=>{
  let time=0,ready=false,calls=0,serial=0;const jobs=new Map(),events=[];
  const advance=async delta=>{
    const end=time+delta;
    while(true){
      const next=[...jobs.entries()].sort((a,b)=>a[1].at-b[1].at)[0];
      if(!next||next[1].at>end)break;
      jobs.delete(next[0]);time=next[1].at;await next[1].run();
    }
    time=end;
  };
  const r=createTransientSourceRecovery({prime:async()=>{calls++;return true;},reload:async()=>{calls++;return true;},
    active:()=>true,currentTrackId:()=> '123',ready:()=>ready,now:()=>time,waitBudgetMs:300,delays:[120],
    timer:(run,delay)=>{const id=++serial;jobs.set(id,{run,at:time+delay});return id;},clearTimer:id=>jobs.delete(id),onEvent:c=>events.push(c)});
  r.schedule('123','expired');ready=true;await advance(100);ready=false;await advance(201);
  assert.equal(calls,0);assert.equal(r.pendingCount,0);assert.equal(jobs.size,0);
  assert.ok(events.includes('SOURCE_RECOVERY_WAIT_EXHAUSTED'));r.cancel();
});
