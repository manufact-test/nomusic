import assert from "node:assert/strict";
import test from "node:test";
await import("../dist/unpacked/player/core.js");
await import("../dist/unpacked/player/original-audio-guard.js");
await import("../dist/unpacked/player/sync-engine.js");
await import("../dist/unpacked/player/replacement-player.js");
await import("../dist/unpacked/player/fail-open-controller.js");
await import("../dist/unpacked/player/replacement-controller.js");
const { OriginalAudioGuard } = globalThis.__CELIKOM_ORIGINAL_GUARD_V1__;
const { SyncEngine, targetTime, projectTime, driftAt } = globalThis.__CELIKOM_SYNC_ENGINE_V1__;
const { ReplacementController } = globalThis.__CELIKOM_REPLACEMENT_CONTROLLER_V1__;
const { ReplacementPlayer } = globalThis.__CELIKOM_REPLACEMENT_PLAYER_V1__;
const settle = async () => { for (let i = 0; i < 20; i++) await Promise.resolve(); };
const deferred = () => { let resolve, reject; const promise = new Promise((yes, no) => { resolve = yes; reject = no; }); return { promise, resolve, reject }; };

class Media extends EventTarget {
  constructor() { super(); this.physicalVolume = 0.5; this.physicalMuted = false; this.currentTime = 0; this.duration = 4; this.paused = true; this.readyState = 4; this.dataset = {}; }
  get volume() { return this.physicalVolume; }
  set volume(value) { if (value < 0 || value > 1) throw new RangeError("volume"); this.physicalVolume = Number(value); queueMicrotask(() => this.dispatchEvent(new Event("volumechange"))); }
  get muted() { return this.physicalMuted; }
  set muted(value) { if (this.physicalMuted === Boolean(value)) return; this.physicalMuted = Boolean(value); queueMicrotask(() => this.dispatchEvent(new Event("volumechange"))); }
  play() { this.paused = false; return Promise.resolve(); }
  pause() { this.paused = true; }
  load() {}
  remove() { this.removed = true; }
  removeAttribute(name) { if (name === "src") this.src = ""; }
}

test("guard preserves logical volume/mute while silencing physical original", async () => {
  const media = new Media(); const guard = new OriginalAudioGuard();
  guard.engage(media, "m1", "s:1");
  assert.equal(media.physicalMuted, true);
  assert.equal(media.muted, false, "site sees user intent, not forced mute");
  media.volume = 0.012; media.muted = true;
  await settle();
  assert.equal(guard.state().volume, 0.012);
  assert.equal(guard.state().muted, true);
  media.muted = false;
  assert.equal(media.physicalMuted, true, "site cannot unmute original while guarded");
  guard.release("s:1"); await settle();
  assert.equal(media.volume, 0.012); assert.equal(media.muted, false);
  assert.equal(Object.hasOwn(media, "muted"), false);
});
test("guard restores initially muted media and rejects stale release leases", () => {
  const media = new Media(); media.muted = true;
  const guard = new OriginalAudioGuard();
  guard.engage(media, "m1", "s:2"); guard.engage(media, "m1", "s:2");
  assert.equal(guard.release("s:1").released, false);
  assert.throws(() => guard.engage(media, "m1", "s:3"), /leased/);
  guard.release("s:2"); assert.equal(media.muted, true);
});
test("guard tracks native prototype volume writes without mistaking own mute for user intent", async () => {
  const media = new Media(); const guard = new OriginalAudioGuard();
  guard.engage(media, "m", "t"); await settle();
  Object.getOwnPropertyDescriptor(Media.prototype, "volume").set.call(media, 0.2);
  Object.getOwnPropertyDescriptor(Media.prototype, "muted").set.call(media, false);
  await settle();
  assert.equal(media.physicalMuted, true); assert.equal(media.volume, 0.2); assert.equal(media.muted, false);
  guard.release(); assert.equal(media.physicalMuted, false);
});
test("uninterceptable original properties fail before any mute mutation", () => {
  const media = new Media(); Object.defineProperty(media, "muted", { value: false, configurable: false });
  const guard = new OriginalAudioGuard();
  assert.throws(() => guard.engage(media, "m", "t"), /guarded safely/);
  assert.equal(media.physicalMuted, false); assert.equal(guard.state().active, false);
});
test("sync projects only a running ready clock and wraps only explicit synthetic assets", () => {
  const state = { currentTime: 5, playbackRate: 2, duration: 20, readyState: 4 };
  assert.equal(projectTime(state, 1000, 1500), 6);
  for (const extra of [{ paused: true }, { seeking: true }, { ended: true }, { readyState: 2 }]) assert.equal(projectTime({ ...state, ...extra }, 1000, 1500), 5);
  assert.equal(projectTime(state, 1000, 9000), 8, "projection is bounded");
  assert.equal(targetTime(19, 4, true), 3);
  assert.throws(() => targetTime(19, 4, false), /ended/);
  assert.equal(driftAt(0.02, 3.98, 4, true), 40);
});

function snapshot(id = "2", extra = {}) {
  return { observedAt: Date.now(), track: { id, confidence: 260, ambiguous: false, metadata: { title: "Track 2", artist: "Artist 2", durationMs: 200000 } }, player: { mediaId: "master", resourceRevision: 1, paused: false, ended: false, seeking: false, readyState: 4, currentTime: 7, duration: 200, volume: 0.012, muted: false, playbackRate: 1 }, ...extra };
}
function fixture({ loadGate, guardGate, joinGate, bufferGate, bufferWait, rejectGuard = false, playerThrows = false, resolveAsset } = {}) {
  const players = []; const requests = []; let current = snapshot(); let healthy = true;
  const bridge = {
    sessionId: "session-123", isHealthy: () => healthy, getSnapshot: async () => current,
    request: async (type, payload) => {
      requests.push({ type, ...payload });
      if (type === "GUARD_ENGAGE") {
        if (guardGate) await guardGate.promise;
        if (rejectGuard) throw new Error("guard rejected");
        return { snapshot: current };
      }
      return { released: true };
    },
    post: (type, payload) => requests.push({ type, ...payload })
  };
  const environment = { chrome: { runtime: { getURL: (name) => `chrome-extension://test/${name}` } }, document: { hidden: false } };
  const engine = new ReplacementController(bridge, environment, { resolveAsset, createPlayer: (fatal) => {
    if (playerThrows) throw new Error("constructor failed");
    const player = {
      audio: new Media(), demoLoop: true, fatal, destroyed: false,
      prepare: async (asset) => { if (!asset.demoLoop) { player.audio.duration = 200; player.demoLoop = false; } if (loadGate) await loadGate.promise; },
      prepareMidSongPosition: async (_snapshot, refreshSnapshot) => {
        player.alignmentStarted = true;
        if (joinGate) await joinGate.promise;
        const latest = await refreshSnapshot();
        player.alignedAt = latest.player.currentTime;
        return true;
      },
      applyState: (state) => { player.audio.volume = state.volume; player.audio.muted = state.muted; player.audio.playbackRate = state.playbackRate; },
      play: () => { player.audio.paused = false; }, pause: () => { player.audio.paused = true; },
      destroy: () => { player.destroyed = true; player.audio.paused = true; }
    };
    if (bufferGate) player.waitForPlaybackBuffer = () => bufferGate.promise;
    if (bufferWait) player.waitForPlaybackBuffer = bufferWait;
    players.push(player); return player;
  } });
  engine.configure(true, "2");
  const update = (next, event) => { current = next; engine.update(next, event); };
  return { engine, bridge, players, requests, update, unhealthy: () => { healthy = false; } };
}
test('temporary master failure recovers same track from fresh healthy state without overriding manual original',async()=>{
 const f=fixture();f.update(snapshot());await settle();
 assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
 f.update(snapshot(),'ERROR');await settle();
 assert.equal(f.engine.blockedTrackId,'2');assert.equal(f.players[0].destroyed,true);
 f.engine.retryBlock.at=Date.now()-1;f.engine.retryBlock.observedAt=Date.now()-1;
 f.update(snapshot());await settle();assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
 assert.equal(f.engine.activationCount,2);
 f.engine.manualRestore();await settle();
 f.engine.suspendAccess(true,'access_reconnecting');f.engine.suspendAccess(false);f.update(snapshot());await settle();
 assert.equal(f.engine.operation,null);assert.equal(f.engine.manualBypass.trackId,'2');
});
test('transient access suspension releases audio but keeps desired enable and restarts on authorization',async()=>{
 const f=fixture();f.update(snapshot());await settle();
 f.engine.suspendAccess(true,'access_reconnecting');await settle();
 assert.equal(f.engine.enabled,true);assert.equal(f.engine.operation,null);assert.equal(f.players[0].destroyed,true);
 f.update(snapshot());await settle();assert.equal(f.engine.operation,null);
 f.engine.suspendAccess(true,'service_incident');f.engine.configure(true,'2',true);
 assert.equal(f.engine.lastError,'service_incident');assert.equal(f.engine.suspended,true);
 f.engine.suspendAccess(false);await settle();assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
});
test('stalled master fails open and only recovers after its clock advances; Stop stays stopped',async()=>{
 const f=fixture();f.update(snapshot());await settle();
 f.engine.masterClock.advancedAt=Date.now()-5000;f.engine.tick();await settle();
 assert.equal(f.engine.lastError,'master-clock-stalled');assert.equal(f.engine.operation,null);
 f.engine.retryBlock.at=Date.now()-1;f.engine.retryBlock.observedAt=Date.now()-1;
 f.update(snapshot());await settle();assert.equal(f.engine.operation,null,'fresh snapshot alone does not mean playback resumed');
 const next=snapshot();next.player.currentTime=8;f.update(next);await settle();
 assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
 f.engine.configure(false,'2');await settle();
 f.engine.suspendAccess(true,'service_incident');f.engine.suspendAccess(false);f.update(snapshot());await settle();
 assert.equal(f.engine.operation,null);assert.equal(f.engine.enabled,false);
});
test("A(original) → B(replacement) → C(original) uses exact ID and one player", async () => {
  const f = fixture(); f.update(snapshot("1")); await settle(); assert.equal(f.players.length, 0);
  f.update(snapshot("2")); await settle(); assert.equal(f.engine.phase, "REPLACEMENT_ACTIVE");
  assert.equal(f.players[0].audio.volume, 0.012);
  f.update(snapshot("3")); assert.equal(f.players[0].destroyed, true); await settle();
  assert.equal(f.engine.phase, "IDLE"); assert.equal(f.players.length, 1);
});
test("manual original stays bypassed on same track; unrelated settings do not rearm", async () => {
  const f = fixture(); f.update(snapshot()); await settle(); f.engine.manualRestore(); await settle();
  for (let i = 0; i < 10; i++) { f.update(snapshot()); f.engine.configure(true, "2"); f.engine.tick(); }
  await settle(); assert.equal(f.players.length, 1); assert.equal(f.engine.manualBypass.trackId, "2");
  f.engine.configure(true, "2", true); await settle(); assert.equal(f.players.length, 2);
  f.engine.manualRestore(); await settle(); f.update(snapshot("3")); assert.equal(f.engine.manualBypass, null);
});
test("unknown track never clears manual bypass; next exact track does", async () => {
  const f = fixture(); f.update(snapshot()); await settle(); f.engine.manualRestore(); await settle();
  f.update(snapshot(null)); f.update(snapshot()); await settle(); assert.equal(f.players.length, 1);
  f.update(snapshot("3")); f.update(snapshot()); await settle(); assert.equal(f.players.length, 2);
});
test("rapid next → next → previous invalidates old loads and never guards a stale track", async () => {
  const gate = deferred(); const f = fixture({ loadGate: gate });
  f.update(snapshot()); f.update(snapshot("3")); await settle(); f.update(snapshot("4")); f.update(snapshot());
  gate.resolve(); await settle();
  assert.equal(f.players.length, 2); assert.equal(f.players[0].destroyed, true);
  assert.equal(f.requests.filter((r) => r.type === "GUARD_ENGAGE").length, 1);
  assert.equal(f.engine.phase, "REPLACEMENT_ACTIVE");
});
test("disable while loading cancels replacement before acquiring any guard", async () => {
  const gate = deferred(); const f = fixture({ loadGate: gate }); f.update(snapshot());
  f.engine.configure(false, "2"); gate.resolve(); await settle();
  assert.equal(f.engine.phase, "IDLE"); assert.equal(f.players[0].destroyed, true);
  assert.equal(f.requests.some((r) => r.type === "GUARD_ENGAGE"), false);
});
test("late guard acknowledgement after manual restore is released by its own lease", async () => {
  const gate = deferred(); const f = fixture({ guardGate: gate }); f.update(snapshot()); await settle();
  f.engine.manualRestore(); await settle(); gate.resolve(); await settle();
  assert.equal(f.engine.phase, "IDLE"); assert.equal(f.players[0].audio.paused, true);
  assert.equal(f.requests.at(-1).type, "RELEASE_NOW");
  assert.equal(f.requests.at(-1).token, "session-123:1");
});
test("stale error from disposed replacement cannot affect a later generation", async () => {
  const f = fixture(); f.update(snapshot()); await settle(); const old = f.players[0];
  f.update(snapshot("3")); await settle(); f.update(snapshot()); await settle(); old.fatal("old media error");
  assert.equal(f.engine.phase, "REPLACEMENT_ACTIVE"); assert.equal(f.players[1].destroyed, false);
});
test("seek + pause immediately positions and pauses replacement, then resume follows master", async () => {
  const f = fixture(); f.update(snapshot()); await settle();
  const paused = snapshot(); paused.player.currentTime = 18; paused.player.paused = true;
  f.update(paused, "SEEK"); assert.equal(f.players[0].audio.currentTime, 2); assert.equal(f.players[0].audio.paused, true);
  paused.player.paused = false; f.update(paused, "PLAY"); assert.equal(f.players[0].audio.paused, false);
});

test("native seek with HAVE_METADATA keeps one guarded operation and pauses while buffering", async () => {
  const f = fixture(); f.update(snapshot()); await settle(); const generation = f.engine.operation.generation;
  const seeking = snapshot(); seeking.player.readyState = 1; seeking.player.seeking = true; seeking.player.currentTime = 80;
  f.update(seeking, "SEEK"); await settle();
  assert.equal(f.engine.phase, "REPLACEMENT_ACTIVE");
  assert.equal(f.engine.operation.generation, generation);
  assert.equal(f.players[0].audio.paused, true);
  seeking.player.seeking = false; f.update(seeking, "SEEK"); await settle();
  assert.equal(f.players.length, 1); assert.equal(f.engine.operation.generation, generation);
  seeking.player.readyState = 4; f.update(seeking, "PLAY");
  assert.equal(f.players[0].audio.paused, false);
  assert.equal(f.engine.activationCount, 1); assert.equal(f.engine.restoreCount, 0);
});
test("metadata-only buffering keeps a lease only while track, media and duration remain bound", async () => {
  for (const mutate of [s => { s.player.readyState = 0; }, s => { s.player.mediaId = "other"; }, s => { s.track.ambiguous = true; }, s => { s.player.duration = 15; }]) {
    const f = fixture(); f.update(snapshot()); await settle();
    const changed = snapshot(); changed.player.readyState = 1; mutate(changed);
    f.update(changed); await settle();
    assert.equal(f.players[0].destroyed, true);
    assert.equal(f.engine.phase, "IDLE"); assert.equal(f.engine.restoreCount, 1);
  }
  const f = fixture(); const initial = snapshot(); initial.player.readyState = 1;
  f.update(initial); await settle(); assert.equal(f.players.length, 0, "new admission needs playable data");
  f.update(snapshot()); await settle();
  const buffering = snapshot(); buffering.player.readyState = 1; buffering.observedAt -= 10000;
  f.engine.snapshot = buffering; f.engine.tick();
  assert.equal(f.engine.restoreCount, 0); assert.equal(f.players[0].audio.paused, true);
});
test("temporary missing track metadata preserves a replacement only while its native resource is unchanged", async () => {
  const f = fixture(); f.update(snapshot()); await settle();
  const operation = f.engine.operation, replacement = f.players[0];
  const unknown = snapshot(null);
  unknown.track.ambiguous = true;
  unknown.track.evidence = "awaiting-track-refresh";
  f.update(unknown); await settle();
  assert.equal(f.engine.operation, operation);
  assert.equal(f.engine.phase, "REPLACEMENT_ACTIVE");
  assert.equal(replacement.destroyed, false);
  assert.equal(f.engine.restoreCount, 0);

  const changedResource = snapshot(null);
  changedResource.player.resourceRevision = 2;
  f.update(changedResource); await settle();
  assert.equal(replacement.destroyed, true);
  assert.equal(f.engine.operation, null);
  assert.equal(f.engine.restoreCount, 1);

  const changedMetadataFixture = fixture(); changedMetadataFixture.update(snapshot()); await settle();
  const changedMetadata = snapshot(null); changedMetadata.track.ambiguous = true;
  changedMetadata.track.evidence = "awaiting-track-refresh";
  changedMetadata.track.metadata.title = "Next song";
  changedMetadataFixture.update(changedMetadata); await settle();
  assert.equal(changedMetadataFixture.players[0].destroyed, true,
    "a different visible title must not be mistaken for a temporary metadata gap");

  const ambiguousFixture = fixture(); ambiguousFixture.update(snapshot()); await settle();
  const ambiguous = snapshot(null); ambiguous.track.ambiguous = true; ambiguous.track.evidence = "candidate-conflict";
  ambiguousFixture.update(ambiguous); await settle();
  assert.equal(ambiguousFixture.players[0].destroyed, true,
    "unrelated candidate ambiguity must still fail open");
});
test("guard denial and player construction errors fail open without automatic retry storms", async () => {
  for (const options of [{ rejectGuard: true }, { playerThrows: true }]) {
    const f = fixture(options); f.update(snapshot()); await settle();
    assert.equal(f.engine.phase, "IDLE"); assert.ok(f.engine.lastError);
    const count = f.players.length; f.update(snapshot()); f.engine.tick(); await settle(); assert.equal(f.players.length, count);
  }
});
test("ambiguity, mismatched media duration and unhealthy bridge cannot engage a guard", async () => {
  for (const mutate of [s => { s.track.ambiguous = true; }, s => { s.player.duration = 15; }, s => { s.track.confidence = 20; }]) {
    const f = fixture(); const s = snapshot(); mutate(s); f.update(s); await settle(); assert.equal(f.players.length, 0);
  }
  const f = fixture(); f.update(snapshot()); await settle(); f.unhealthy(); f.engine.tick();
  assert.equal(f.players[0].destroyed, true); await settle(); assert.equal(f.engine.phase, "IDLE");
});
test("sync cooldown prevents correction ping-pong; force seek bypasses cooldown", () => {
  const f = fixture(); const s = snapshot(); s.observedAt = 1000;
  const p = { audio: new Media(), demoLoop: true, applyState() {}, play() {}, pause() {} };
  const sync = new SyncEngine(); sync.sync(p, s, true, 1000); assert.equal(p.audio.currentTime, 3);
  p.audio.currentTime = 1; sync.sync(p, s, false, 1100); assert.equal(p.audio.currentTime, 1);
  s.player.paused = true; s.player.currentTime = 10; sync.sync(p, s, true, 1200); assert.equal(p.audio.currentTime, 2);
});
test("native ReplacementPlayer cancels loads, rejects blocked play and stays paused after late play", async () => {
  const media = new Media(); const fatal = [];
  const env = { document: { createElement: () => media, documentElement: { append() {} } }, setTimeout, clearTimeout, AbortController, URL, fetch: async () => ({ ok: true, blob: async () => new Blob(["synthetic fixture"]) }) };
  const player = new ReplacementPlayer(env, (reason) => fatal.push(reason));
  await player.prepare({ url: "chrome-extension://test/assets/test-audio.mp3", demoLoop: true });
  assert.equal(media.loop, true); assert.equal(media.muted, true);
  media.play = () => Promise.reject(new Error("NotAllowedError")); player.play(); await settle();
  assert.deepEqual(fatal, ["replacement-play-blocked"]);
  const gate = deferred(); media.play = () => gate.promise;
  player.play(); player.pause(); gate.resolve(); await settle(); assert.equal(media.paused, true);
  player.destroy(); assert.equal(media.removed, true); assert.equal(media.muted, true);
  const loading = new Media(); loading.readyState = 0;
  const p2 = new ReplacementPlayer({ ...env, document: { ...env.document, createElement: () => loading } }, () => {});
  const ready = p2.prepare({ url: "local", demoLoop: true }); p2.destroy(); await assert.rejects(ready, /cancelled/);
});

test("long native pause keeps the guard and replacement available for resume", async () => {
  const f = fixture(); const s = snapshot(); s.player.paused = true; s.observedAt = Date.now() - 20000;
  f.update(s); await settle(); f.engine.tick();
  assert.equal(f.engine.phase, "REPLACEMENT_ACTIVE"); assert.equal(f.players[0].audio.paused, true);
});
test("failed restore acknowledgement sends a token-scoped emergency signal", async () => {
  const f = fixture(); f.update(snapshot()); await settle();
  f.bridge.request = async () => { throw new Error("connection lost"); };
  f.engine.manualRestore(); assert.equal(f.players[0].destroyed, true); await settle();
  assert.equal(f.requests.at(-1).type, "RELEASE_NOW"); assert.equal(f.engine.phase, "IDLE");
});
test("destroy while demo fetch resolves does not leak or attach a playable asset", async () => {
  const gate = deferred(); const media = new Media(); let created = 0;
  const env = { document: { createElement: () => media, documentElement: { append() {} } }, setTimeout, clearTimeout, AbortController, fetch: () => gate.promise,
    URL: { createObjectURL: () => { created++; return "blob:test"; }, revokeObjectURL() {} } };
  const player = new ReplacementPlayer(env, () => {});
  const ready = player.prepare({ url: "packaged", demoLoop: true }); player.destroy();
  gate.resolve({ ok: true, blob: async () => new Blob(["fixture"]) });
  await assert.rejects(ready, /cancelled/); assert.equal(created, 0); assert.equal(media.paused, true);
});

const remoteAsset = () => ({ found: true, url: "https://celikom.example/api/v1/audio/7?token=fixture", durationMs: 200000, replacementId: 7, version: 1, expiresAt: Date.now() + 600000, demoLoop: false });

test("remote resolve keeps original unguarded until a validated real file is ready", async () => {
  const gate = deferred(); const f = fixture({ resolveAsset: () => gate.promise });
  f.engine.configure(true, ""); f.update(snapshot()); await settle();
  assert.equal(f.requests.some(r => r.type === "GUARD_ENGAGE"), false); assert.equal(f.players.length, 0);
  gate.resolve(remoteAsset()); await settle();
  assert.equal(f.engine.phase, "REPLACEMENT_ACTIVE"); assert.equal(f.players[0].demoLoop, false);
  assert.equal(f.players[0].audio.currentTime >= 7, true, "real file position is never modulo-wrapped");
  f.engine.manualRestore(); await settle(); f.update(snapshot());
  assert.equal(f.players.length, 1, "remote mode preserves manual bypass");
});
test("negative resolve is cached without acquiring a guard or counting a restoration", async () => {
  let calls = 0; const f = fixture({ resolveAsset: async () => { calls++; return { found: false, retryAfterMs: 15000 }; } });
  f.engine.configure(true, ""); f.update(snapshot()); await settle();
  for (let i = 0; i < 20; i++) { f.update(snapshot()); f.engine.tick(); }
  await settle(); assert.equal(calls, 1); assert.equal(f.players.length, 0); assert.equal(f.engine.restoreCount, 0);
});
test("remote errors, mismatched duration and expired tokens fail open and hold automatic retry", async () => {
  for (const resolver of [async () => { throw new Error("api_unavailable"); }, async () => ({ ...remoteAsset(), durationMs: 15000 }), async () => ({ ...remoteAsset(), expiresAt: Date.now() - 1 })]) {
    const f = fixture({ resolveAsset: resolver }); f.engine.configure(true, ""); f.update(snapshot()); await settle();
    assert.equal(f.requests.some(r => r.type === "GUARD_ENGAGE"), false);
    assert.equal(f.engine.phase, "IDLE"); assert.ok(f.engine.lastError);
    f.update(snapshot()); await settle(); assert.equal(f.players.length, 0);
  }
});
test("track change during API resolve discards a late asset without muting the new track", async () => {
  const gate = deferred(); let calls = 0;
  const f = fixture({ resolveAsset: () => ++calls === 1 ? gate.promise : Promise.resolve({ found: false }) });
  f.engine.configure(true, ""); f.update(snapshot()); await settle(); f.update(snapshot("3"));
  await settle(); gate.resolve(remoteAsset()); await settle();
  assert.equal(f.players.length, 0); assert.equal(f.requests.some(r => r.type === "GUARD_ENGAGE"), false);
});

test("mid-song activation waits for decoder positioning before acquiring the original guard", async () => {
  const gate = deferred(), f = fixture({ joinGate: gate });
  const start = snapshot(); start.player.currentTime = 137;
  f.update(start); await settle();
  assert.equal(f.engine.phase, "PREPARING");
  assert.equal(f.players[0].alignmentStarted, true);
  assert.equal(f.requests.some(r => r.type === "GUARD_ENGAGE"), false,
    "the original must remain audible until the replacement seek is decoded");
  gate.resolve(); await settle();
  assert.equal(f.engine.phase, "REPLACEMENT_ACTIVE");
  assert.equal(f.requests.some(r => r.type === "GUARD_ENGAGE"), true);
  assert.equal(f.players[0].alignedAt, 137);
});
test("a slow intro load that advances beyond five seconds uses the same pre-guard mid-song alignment", async () => {
  const loadGate = deferred(), joinGate = deferred(), f = fixture({ loadGate, joinGate });
  const start = snapshot(); start.player.currentTime = 0.1;
  f.update(start); await settle();
  const late = snapshot(); late.player.currentTime = 6;
  f.update(late);
  loadGate.resolve(); await settle();
  assert.equal(f.players[0].alignmentStarted, true);
  assert.equal(f.requests.some(r => r.type === "GUARD_ENGAGE"), false);
  joinGate.resolve(); await settle();
  assert.equal(f.engine.phase, "REPLACEMENT_ACTIVE");
  assert.equal(f.players[0].alignedAt, 6);
});
test("selected track descriptor is warmed before Yandex creates its native audio element", async () => {
  let calls = 0;
  const f = fixture({ resolveAsset: async () => { calls++; return remoteAsset(); } });
  const metadataOnly = snapshot(); metadataOnly.player = null;
  f.update(metadataOnly);
  f.engine.configure(true, "");
  await settle();
  assert.equal(calls, 1);
  assert.equal(f.engine.warmedAsset?.trackId, "2");
  assert.equal(f.engine.warmedAsset?.mediaId, null);

  await new Promise(resolve => setTimeout(resolve, 3));
  f.update(snapshot()); await settle();
  assert.equal(f.engine.phase, "REPLACEMENT_ACTIVE");
  assert.equal(calls, 1, "the prepared descriptor must be reused, not resolved after Play");
  assert.ok(f.engine.startupHistory.at(-1).warmLeadMs > 0);
});
test("ReplacementPlayer aligns a mid-song seek while remaining muted until the caller hands off", async () => {
  class SeekingMedia extends EventTarget {
    constructor() {
      super(); this.dataset = {}; this._time = 0; this.duration = 200; this.readyState = 4;
      this.seeking = false; this.paused = true; this.muted = true; this.volume = 1; this.playbackRate = 1;
    }
    get currentTime() { return this._time; }
    set currentTime(value) {
      this._time = value; this.seeking = true; this.readyState = 1;
      setTimeout(() => {
        this.seeking = false; this.readyState = 4;
        this.dispatchEvent(new Event("seeked")); this.dispatchEvent(new Event("canplay"));
      }, 10);
    }
    pause() { this.paused = true; }
    load() {}
    removeAttribute() {}
    remove() {}
  }
  const media = new SeekingMedia();
  const env = { document: { createElement: () => media }, setTimeout, clearTimeout, AbortController, URL };
  const player = new ReplacementPlayer(env, () => {});
  const master = { observedAt: Date.now(), player: { currentTime: 137, duration: 200, playbackRate: 1,
    paused: true, seeking: false, ended: false, readyState: 4 } };
  const aligned = await player.prepareMidSongPosition(master, async () => master);
  assert.equal(aligned, true);
  assert.equal(media.currentTime, 137);
  assert.equal(media.seeking, false);
  assert.equal(media.muted, true, "positioning must not make replacement audible before guard handoff");
  player.destroy();
});
async function remoteStreamFixture(statuses = [], onRetry = null) {
  const media = new Media(); media.readyState = 0;
  let source; let revoked = false; let cancelledBodies = 0; const calls = []; const chunks = []; const fatals = [];
  class FakeSourceBuffer extends EventTarget {
    constructor() { super(); this.buffered = { length: 0 }; }
    appendBuffer(bytes) {
      chunks.push(bytes.byteLength);
      queueMicrotask(() => {
        media.readyState = 4;
        media.duration = source.duration;
        media.dispatchEvent(new Event("canplay"));
        this.dispatchEvent(new Event("updateend"));
      });
    }
  }
  class FakeMediaSource extends EventTarget {
    static isTypeSupported(type) { return type === "audio/mpeg"; }
    constructor() { super(); source = this; this.readyState = "closed"; }
    addSourceBuffer(type) { assert.equal(type, "audio/mpeg"); return new FakeSourceBuffer(); }
    endOfStream() { this.readyState = "ended"; }
  }
  media.load = () => {
    if (source && source.readyState === "closed") queueMicrotask(() => {
      source.readyState = "open"; source.dispatchEvent(new Event("sourceopen"));
    });
  };
  const signed = "https://private.example/api/v1/audio/1?token=private-must-not-appear";
  const bytesTotal = 600000;
  const env = {
    document: { createElement: () => media, documentElement: { append() {} } },
    setTimeout: (fn, delay) => {
      if(delay===15000&&statuses.includes("stall"))return setTimeout(fn,0);
      if (delay === 500 || delay === 1000) {
        onRetry?.();
        return setTimeout(fn, 0);
      }
      return setTimeout(fn, delay);
    }, clearTimeout, AbortController, MediaSource: FakeMediaSource,
    URL: {
      createObjectURL(value) {
        assert.equal(value, source);
        return "blob:https://music.yandex.ru/media-source";
      },
      revokeObjectURL(value) { assert.equal(value, "blob:https://music.yandex.ru/media-source"); revoked = true; }
    },
    fetch: async (_url, options) => {
      assert.equal(_url, signed);
      assert.equal(options.redirect, "error");
      const requested = /^bytes=(\d+)-(\d+)$/.exec(options.headers.Range);
      assert(requested, "every request is a bounded HTTP Range");
      const from = Number(requested[1]), to = Math.min(Number(requested[2]), bytesTotal - 1);
      calls.push([from, to]);
      const entry = statuses[calls.length - 1] ?? 206;
      if(entry==="network")throw new TypeError("Failed to fetch");
      if(entry==="stall")return new Promise((_,reject)=>options.signal.addEventListener("abort",()=>reject(Object.assign(new Error("aborted"),{name:"AbortError"})),{once:true}));
      const status = typeof entry === "object" ? entry.status : entry === "body-error" ? 206 : entry;
      if (status !== 206) return { status, headers: new Headers(typeof entry === "object" ? {"content-type":entry.contentType} : {}), body: { cancel: async () => { cancelledBodies++; } } };
      const bytes = new Uint8Array(to - from + 1);
      return {
        status: 206,
        headers: new Headers({ "Content-Type": "audio/mpeg", "Content-Range": "bytes " + from + "-" + to + "/" + bytesTotal,
          "ETag": typeof entry==='object'&&entry.etag ? entry.etag : '"'+'a'.repeat(64)+'-1"' }),
        arrayBuffer: async () => {
          if(entry==="body-error")throw new TypeError("Failed to fetch response body");
          return typeof entry==="object"&&entry.shortBody ? bytes.buffer.slice(1) : bytes.buffer;
        }
      };
    }
  };
  const player = new ReplacementPlayer(env, (reason, detail) => fatals.push({ reason, detail }));
  await player.prepare({ url: signed, demoLoop: false, durationMs: 180872, replacementId:1, version:1, mimeType:'audio/mpeg' });
  return { player, calls, chunks, fatals, source, get revoked() { return revoked; }, get cancelledBodies() { return cancelledBodies; } };
}

test("remote MP3 uses CSP-allowed MediaSource blob and bounded verified 206 byte ranges", async () => {
  const f = await remoteStreamFixture();
  const { player, calls, chunks, fatals, source } = f;
  assert.equal(player.audio.src, "blob:https://music.yandex.ru/media-source");
  assert.equal(player.audio.duration, 180.872);
  await new Promise(resolve => setTimeout(resolve, 15));
  assert.deepEqual(calls, [[0, 65535], [65536, 589823], [589824, 599999]]);
  assert.deepEqual(chunks, [65536, 524288, 10176]);
  assert.equal(source.readyState, "ended");
  assert.deepEqual(fatals, []);
  player.destroy();
  assert.equal(f.revoked, true);
  assert.equal(player.audio.removed, true);
  assert.equal(JSON.stringify(calls).includes("private-must-not-appear"), false);
});


test("transient 503 retries the SAME next range without discarding buffered audio", async () => {
  const f = await remoteStreamFixture([206, 503, 503, 206]);
  await f.player.streamTask;
  assert.deepEqual(f.calls, [[0,65535], [65536,589823], [65536,589823], [65536,589823], [589824,599999]]);
  assert.deepEqual(f.chunks, [65536,524288,10176]);
  assert.equal(f.cancelledBodies, 2);
  assert.deepEqual(f.fatals, []);
  assert.equal(f.source.readyState, "ended");
  f.player.destroy();
});

test('temporary transport loss retries the same range and retains the playing decoder',async()=>{
 const f=await remoteStreamFixture([206,'network',206]);
 const audio=f.player.audio,source=f.player.mediaSource;
 f.player.applyState({volume:1,muted:false,playbackRate:1});f.player.play();
 await f.player.streamTask;
 assert.deepEqual(f.calls,[[0,65535],[65536,589823],[65536,589823],[589824,599999]]);
 assert.deepEqual(f.chunks,[65536,524288,10176]);
 assert.equal(f.player.audio,audio);assert.equal(f.player.mediaSource,source);
 assert.equal(audio.paused,false);assert.equal(f.player.destroyed,false);assert.deepEqual(f.fatals,[]);
 f.player.destroy();
});

test('failed 206 bodies retry without appending partial or duplicate bytes',async()=>{
 const f=await remoteStreamFixture([206,'body-error','body-error',206]);
 await f.player.streamTask;
 assert.deepEqual(f.calls,[[0,65535],[65536,589823],[65536,589823],[65536,589823],[589824,599999]]);
 assert.deepEqual(f.chunks,[65536,524288,10176]);
 assert.equal(f.source.readyState,'ended');assert.deepEqual(f.fatals,[]);
 f.player.destroy();
});

test('persistent body transport failures are bounded and remain recoverable network errors',async()=>{
 const f=await remoteStreamFixture([206,'body-error','body-error','body-error']);
 await f.player.streamTask;
 assert.equal(f.calls.length,4);assert.deepEqual(f.chunks,[65536]);
 assert.equal(f.fatals.length,1);assert.equal(f.fatals[0].reason,'remote-stream-network');
 assert.equal(f.fatals[0].detail.offset,65536);assert.equal(f.fatals[0].detail.attempts,3);
 f.player.destroy();
});

test('Stop during a body retry prevents another signed read or late fatal callback',async()=>{
 let player;const f=await remoteStreamFixture([206,'body-error'],()=>player.destroy());player=f.player;
 await f.player.streamTask;
 assert.equal(f.calls.length,2);assert.deepEqual(f.fatals,[]);assert.equal(f.revoked,true);
});

test('a short completed body remains a protocol failure and is never retried as network loss',async()=>{
 const f=await remoteStreamFixture([206,{status:206,shortBody:true}]);await f.player.streamTask;
 assert.equal(f.calls.length,2);assert.equal(f.fatals[0].reason,'remote-stream-range');
 assert.deepEqual(f.chunks,[65536]);f.player.destroy();
});

test('revoked access after a transport retry still fails immediately without further reads',async()=>{
 const f=await remoteStreamFixture([206,'body-error',403]);await f.player.streamTask;
 assert.equal(f.calls.length,3);assert.equal(f.fatals[0].reason,'remote-stream-http');
 assert.equal(f.fatals[0].detail.httpStatus,403);f.player.destroy();
});

test('network failure before the first range can recover without recreating the decoder',async()=>{
 const f=await remoteStreamFixture(['network',206]);await f.player.streamTask;
 assert.deepEqual(f.calls.slice(0,2),[[0,65535],[0,65535]]);
 assert.deepEqual(f.chunks,[65536,524288,10176]);assert.deepEqual(f.fatals,[]);f.player.destroy();
});

test('content identity change after a failed body is rejected before committing any new bytes',async()=>{
 const f=await remoteStreamFixture([206,'body-error',{status:206,etag:'"'+'b'.repeat(64)+'-1"'}]);
 await f.player.streamTask;assert.equal(f.calls.length,3);
 assert.deepEqual(f.chunks,[65536]);assert.equal(f.fatals[0].reason,'remote-stream-range');f.player.destroy();
});

test('the range deadline expiring during transport backoff remains a timeout rather than a completed stream',async()=>{
 let player;const f=await remoteStreamFixture([206,'body-error'],()=>{player.streamState.phase='timeout';player.fetchAbort.abort();});player=f.player;
 await f.player.streamTask;assert.equal(f.calls.length,2);
 assert.equal(f.fatals.length,1);assert.equal(f.fatals[0].reason,'remote-stream-timeout');f.player.destroy();
});

test("persistent 503 exhausts bounded retries with sanitized status and offset", async () => {
  const f = await remoteStreamFixture([206,503,503,503]);
  await f.player.streamTask;
  assert.equal(f.calls.length,4);
  assert.deepEqual(f.fatals,[{reason:'remote-stream-http',detail:{httpStatus:503,offset:65536,attempts:3}}]);
  assert.deepEqual(f.chunks,[65536]);
  f.player.destroy();
});

test("revoked 403 and unexpected 200 fail open immediately without retry", async () => {
  for (const status of [403,200]) {
    const f = await remoteStreamFixture([206,status]);
    await f.player.streamTask;
    assert.equal(f.calls.length,2);
    assert.deepEqual(f.fatals,[{reason:'remote-stream-http',detail:{httpStatus:status,offset:65536,attempts:1}}]);
    f.player.destroy();
  }
});

test("destroy during retry cancels the delayed request and reports no late fatal", async () => {
  let player;
  const f = await remoteStreamFixture([206,503],()=>player.destroy());
  player=f.player;
  await f.player.streamTask;
  assert.equal(f.calls.length,2);
  assert.deepEqual(f.fatals,[]);
  assert.equal(f.revoked,true);
});

test('stream network loss retries same exact track with a newly resolved asset after restoration',async()=>{
 let resolves=0;const requests=[];const f=fixture({resolveAsset:async(id,options)=>{resolves++;requests.push(options);return remoteAsset();}});
 f.engine.configure(true,'');f.update(snapshot());await settle();assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
 f.engine.abort('remote-stream-network',true);await settle();assert.equal(f.players[0].destroyed,true);assert.equal(f.engine.operation,null);
 const first=f.engine.retryBlock.at-Date.now();assert.ok(first>4000&&first<=5000);
 f.update(snapshot());await settle();assert.equal(resolves,1,'no immediate retry storm');
 f.engine.retryBlock.at=Date.now()-1;f.engine.retryBlock.observedAt=Date.now()-1;
 f.update(snapshot());await settle();assert.equal(resolves,2);assert.equal(requests.at(-1).fresh,true);assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
 f.engine.abort('remote-stream-network',true);await settle();assert.ok(f.engine.retryBlock.at-Date.now()>9000,'backoff increases');
 f.engine.manualRestore();f.engine.retryBlock.at=Date.now()-1;f.engine.retryBlock.observedAt=Date.now()-1;
 f.update(snapshot());await settle();assert.equal(resolves,2,'manual original remains authoritative');
});
test('network retry never includes forbidden HTTP or malformed audio',async()=>{
 for(const [reason,detail] of [['remote-stream-http',{httpStatus:403}],['remote-stream-format',null],['replacement-media-error',{mediaErrorCode:3}]]){
  const f=fixture();f.update(snapshot());await settle();f.engine.abort(reason,true,detail);await settle();
  assert.equal(f.engine.retryBlock,null);assert.equal(f.engine.blockedTrackId,'2');
 }
});

test('HTML route block releases stream and is distinguished from revoked JSON access',async()=>{
 const f=await remoteStreamFixture([206,{status:403,contentType:'text/html'}]);await f.player.streamTask;
 assert.equal(f.calls.length,2);assert.equal(f.fatals[0].reason,'remote-stream-route-blocked');assert.equal(f.fatals[0].detail.httpStatus,403);f.player.destroy();
});

test('late ENDED for a reused master cannot block the newly selected track',async()=>{
 const f=fixture({resolveAsset:async()=>remoteAsset()});f.engine.configure(true,'');
 f.update(snapshot('48592437'));await settle();assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
 f.engine.abort('guard-lost:master-binding-changed',false,{reason:'master-ended'});await settle();
 f.update(snapshot('48591588'),'ENDED');await settle();
 f.update(snapshot('48591588'),'PLAY');await settle();
 assert.equal(f.engine.lastError,null);
 assert.equal(f.engine.blockedTrackId,null);
 assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
 assert.equal(f.engine.operation.trackId,'48591588');
});

test('six natural track endings advance automatically with no sticky master-ended error',async()=>{
 const f=fixture({resolveAsset:async()=>remoteAsset()});f.engine.configure(true,'');
 for(const id of ['61','62','63','64','65','66']) {
  const playing=snapshot(id);f.update(playing,'PLAY');await settle();
  assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE',id);
  const ended=snapshot(id);ended.player.ended=true;ended.player.currentTime=200;
  f.update(ended,'ENDED');await settle();
  assert.equal(f.engine.operation,null);assert.equal(f.engine.lastError,null,'natural ending is not an error');
  assert.equal(f.engine.blockedTrackId,null);
 }
});

test("cancelled native play and an old rejection after pause/resume do not block replacement", async () => {
  const media = new Media(), fatal = [];
  const env = {document:{createElement:()=>media,documentElement:{append(){}}},setTimeout,clearTimeout,AbortController,URL,fetch:async()=>({ok:true,blob:async()=>new Blob(["fixture"])})};
  const player = new ReplacementPlayer(env,reason=>fatal.push(reason));
  await player.prepare({url:"local",demoLoop:true});
  try {
    // MAIN can pause before the corresponding isolated snapshot arrives.
    media.play = () => Promise.reject(new DOMException("interrupted by pause", "AbortError"));
    player.play(); await settle();
    assert.deepEqual(fatal, []);
    const pending = deferred(); media.play = () => pending.promise;
    player.play(); await settle();
    player.pause(); player.play();
    media.play = Media.prototype.play;
    pending.reject(new DOMException("old attempt", "NotAllowedError")); await settle();
    assert.deepEqual(fatal, [], "a previous play attempt cannot fail the resumed intent");
    media.play = Media.prototype.play;
    player.play(); await settle(); assert.equal(media.paused,false);
    player.pause();
    media.play = () => Promise.reject(new DOMException("real autoplay denial", "NotAllowedError"));
    player.play(); await settle();
    assert.deepEqual(fatal,["replacement-play-blocked"], "actual current autoplay failures still fail open");
  } finally { player.destroy(); }
});

test("guard lease handoff never unmutes native audio and preserves latest user intent", () => {
  const media=new Media(),guard=new OriginalAudioGuard();guard.engage(media,"m","s:1");media.volume=.2;
  guard.transfer(media,"m","s:1","s:3");assert.equal(media.physicalMuted,true);assert.equal(media.muted,false);
  assert.equal(guard.release("s:1").released,false);assert.equal(media.physicalMuted,true);
  guard.release("s:3");assert.equal(media.physicalMuted,false);assert.equal(media.volume,.2);
});

test('A delayed popup Retry shares the existing resolution instead of cancelling its progress',async()=>{
 const old=deferred();let count=0;
 const f=fixture({resolveAsset:()=>{count++;return old.promise;}});
 f.engine.configure(false,'');f.update(snapshot());f.engine.configure(true,'');await settle();
 assert.equal(f.engine.phase,'PREPARING');const first=f.engine.operation;
 f.engine.configure(true,'',true);await settle();
 assert.equal(f.engine.operation,first);assert.equal(count,1);assert.equal(f.engine.activationCount,0);
 old.resolve({found:true,durationMs:200000,expiresAt:Date.now()+60000});await settle();
 assert.equal(f.engine.operation,first);assert.equal(f.engine.activationCount,1);f.engine.destroy();await settle();
});

test('Duplicate Start retains a pending decoder, but Stop still fences its late readiness',async()=>{
 const gate=deferred(),f=fixture({loadGate:gate});f.update(snapshot());await settle();
 assert.equal(f.engine.phase,'PREPARING');const previous=f.players[0];
 f.engine.configure(true,'2',true);assert.equal(previous.destroyed,false);await settle();
 assert.equal(f.players.length,1);assert.equal(f.engine.operation.player,previous);
 f.engine.configure(false,'2');assert.equal(previous.destroyed,true);
 gate.resolve();await settle();assert.equal(f.engine.activationCount,0);assert.equal(f.engine.operation,null);
 f.engine.destroy();await settle();
});
test('A stalled later MP3 range is bounded and fails open with network progress',async()=>{
 const f=await remoteStreamFixture([206,'stall']);await new Promise(resolve=>setTimeout(resolve,25));
 assert.equal(f.fatals[0]?.reason,'remote-stream-timeout');assert.equal(f.fatals[0].detail.offset,65536);
 assert.equal(f.fatals[0].detail.receivedBytes,65536);assert.equal(f.fatals[0].detail.phase,'timeout');f.player.destroy();
});

test('verified transition reserves existing silence while loading; Stop cancels the reservation and late completion',async()=>{
 const gate=deferred(),f=fixture({loadGate:gate,resolveAsset:async()=>remoteAsset()});
 f.engine.configure(true,'');f.update(snapshot('2',{guard:{transitioning:true}}));await settle();
 assert.equal(f.engine.phase,'PREPARING');assert.equal(f.requests.find(r=>r.preparing)?.type,'GUARD_ENGAGE');
 assert.equal(f.players[0].audio.paused,true);
 f.engine.configure(false,'');await settle();
 assert.equal(f.requests.at(-1).type,'GUARD_RELEASE');assert.equal(f.players[0].destroyed,true);
 gate.resolve();await settle();assert.equal(f.engine.operation,null);assert.equal(f.players[0].audio.paused,true);
});
test('negative transition verdict releases the temporary native mute without loading or acquiring a lease',async()=>{
 const f=fixture({resolveAsset:async()=>({found:false})});f.engine.configure(true,'');
 f.update(snapshot('2',{guard:{transitioning:true}}));await settle();
 assert.equal(f.requests.at(-1).type,'GUARD_TRANSITION_END');assert.equal(f.players.length,0);assert.equal(f.engine.phase,'IDLE');
});

test('fresh verified connection clears transient network backoff immediately while preserving manual bypass and Stop',async()=>{
 const f=fixture({resolveAsset:async()=>remoteAsset()});f.engine.configure(true,'');f.update(snapshot());await settle();
 f.engine.abort('api_network_error',true);await settle();assert.ok(f.engine.retryBlock.at>Date.now());
 f.engine.recoverConnection();await settle();assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');assert.equal(f.engine.activationCount,2);
 f.engine.manualRestore();await settle();const count=f.players.length;f.engine.recoverConnection();await settle();assert.equal(f.players.length,count);assert.equal(f.engine.manualBypass.trackId,'2');
 f.engine.configure(false,'');await settle();f.engine.recoverConnection();assert.equal(f.engine.operation,null);assert.equal(f.engine.enabled,false);
});
test('connection hints cannot bypass duration or signed access failure blocks',async()=>{
 for(const reason of ['replacement_duration_or_token_invalid','remote-stream-http','api_forbidden']){
  const f=fixture({resolveAsset:async()=>remoteAsset()});f.engine.configure(true,'');f.update(snapshot());await settle();
  f.engine.abort(reason,true);await settle();const count=f.players.length;f.engine.recoverConnection();await settle();assert.equal(f.players.length,count,reason);assert.equal(f.engine.blockedTrackId,'2');
 }
});

test('incident: seeks during loading retain one download and activate at the final position', async t=>{
 t.mock.timers.enable({apis:['Date'],now:1793731938000});
 const gate=deferred();const f=fixture({loadGate:gate});f.update(snapshot());await settle();
 const first=f.engine.operation;
 for(const time of [20,38]){const seeking=snapshot();Object.assign(seeking.player,{currentTime:time,seeking:true,readyState:1});f.update(seeking,'SEEK');assert.equal(f.engine.operation,first);}
 gate.resolve();await settle();assert.equal(f.engine.phase,'PREPARING');assert.equal(f.players.length,1);assert.equal(f.engine.activationCount,0);
 const ready=snapshot();ready.player.currentTime=38;f.update(ready,'SEEK');await settle();
 assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');assert.equal(f.players.length,1);assert.equal(f.engine.restoreCount,0);assert.equal(f.engine.activationCount,1);
 assert.equal(f.players[0].audio.currentTime,2);
});
test('incident: seeking finishes before loading without restarting preparation',async()=>{
 const gate=deferred();const f=fixture({loadGate:gate});f.update(snapshot());await settle();const op=f.engine.operation;
 const seeking=snapshot();Object.assign(seeking.player,{currentTime:20,seeking:true,readyState:1});f.update(seeking,'SEEK');
 const ready=snapshot();ready.player.currentTime=20;f.update(ready,'SEEK');assert.equal(f.engine.operation,op);
 gate.resolve();await settle();assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');assert.equal(f.players.length,1);assert.equal(f.engine.restoreCount,0);
});
test('incident: Stop or new track while prepared master is seeking prevents late activation',async()=>{
 for(const stop of [true,false]){
 const gate=deferred();const f=fixture({loadGate:gate});f.update(snapshot());await settle();
 const seeking=snapshot();Object.assign(seeking.player,{currentTime:20,seeking:true,readyState:1});f.update(seeking,'SEEK');gate.resolve();await settle();
 if(stop)f.engine.configure(false,'2');else f.update(snapshot('3'));await settle();
 if(stop)f.update(snapshot());await settle();assert.equal(f.players[0].destroyed,true);assert.equal(f.engine.activationCount,0);
 assert.equal(f.requests.filter(x=>x.type==='GUARD_ENGAGE').length,0);
 }
});

test('verified metadata warms audio before native readiness without engaging the guard early',async()=>{
 const f=fixture({resolveAsset:async()=>remoteAsset()});f.engine.configure(true,'');
 const metadata=snapshot('2',{guard:{transitioning:false}});Object.assign(metadata.player,{readyState:1,paused:true,currentTime:0.1});
 f.update(metadata);await settle();
 assert.equal(f.players.length,1);assert.equal(f.engine.operation.loaded,true);
 assert.equal(f.engine.activationCount,0);assert.equal(f.players[0].audio.paused,true);
 assert.equal(f.requests.some(r=>r.type==='GUARD_ENGAGE'),false,'metadata loading cannot seize an original lease');
 const ready=snapshot();Object.assign(ready.player,{currentTime:0.1,paused:true});f.update(ready);await settle();
 assert.equal(f.players.length,1,'activation reuses the prepared decoder');assert.equal(f.engine.activationCount,1);
 assert.equal(f.players[0].audio.paused,true,'native pause is retained');
 ready.player.paused=false;f.update(ready,'PLAY');await settle();assert.equal(f.players[0].audio.paused,false);
 f.engine.destroy();await settle();
});

test('Stop during metadata warmup disposes audio and fences late decoder completion',async()=>{
 const gate=deferred(),f=fixture({loadGate:gate,resolveAsset:async()=>remoteAsset()});f.engine.configure(true,'');
 const metadata=snapshot();Object.assign(metadata.player,{readyState:1,paused:true,currentTime:0.1});f.update(metadata);await settle();
 const previous=f.players[0];assert(previous);f.engine.configure(false,'');await settle();
 assert.equal(previous.destroyed,true);gate.resolve();await settle();assert.equal(f.engine.activationCount,0);
 assert.equal(f.engine.operation,null);assert.equal(f.requests.some(r=>r.type==='GUARD_ENGAGE'),false);
 f.engine.destroy();await settle();
});

test('ambiguous and duration-mismatched metadata never starts a warmup request',async()=>{
 let resolves=0;const f=fixture({resolveAsset:async()=>{resolves++;return remoteAsset();}});f.engine.configure(true,'');
 const metadata=snapshot();Object.assign(metadata.player,{readyState:1,paused:true,currentTime:0.1});metadata.track.ambiguous=true;
 f.update(metadata);await settle();metadata.track.ambiguous=false;metadata.player.duration=198;
 f.update(metadata);await settle();assert.equal(resolves,0);assert.equal(f.players.length,0);
 f.engine.destroy();await settle();
});

test('join timing history retains 48 recent activations without URLs or credentials',async()=>{
 const f=fixture({resolveAsset:async()=>remoteAsset()});f.engine.configure(true,'');
 for(let i=1;i<=50;i++){f.update(snapshot(String(i)));await settle();}
 assert.equal(f.engine.startupHistory.length,48);assert.equal(f.engine.startupHistory[0].trackId,'3');
 assert.equal(f.engine.startupHistory.at(-1).trackId,'50');
 for(const row of f.engine.startupHistory){assert(row.prepareMs>=0);assert(row.resolveMs>=0);assert(row.loadMs>=0);assert.equal(row.masterTimeMs,7000);}
 assert(!JSON.stringify(f.engine.startupHistory).includes('https:'));
 f.engine.destroy();await settle();
});


test('metadata-only existing handoff keeps its prior admission and reservation rules',async()=>{
 const f=fixture({resolveAsset:async()=>remoteAsset()});f.engine.configure(true,'');
 const metadata=snapshot('2',{guard:{transitioning:true}});Object.assign(metadata.player,{readyState:1,paused:true,currentTime:0.1});
 f.update(metadata);await settle();assert.equal(f.players.length,0);
 metadata.player.readyState=4;f.update(metadata);await settle();
 assert.equal(f.engine.activationCount,1);assert.equal(f.requests.some(r=>r.type==='GUARD_ENGAGE'&&r.preparing),true);
 f.engine.destroy();await settle();
});

test('intro timeout renews a released lease while retaining one in-flight decoder',async()=>{
 const loadGate=deferred(),f=fixture({loadGate});f.update(snapshot());await settle();
 const operation=f.engine.operation,token=operation.token;
 assert.equal(f.engine.releaseIntroWait('stale'),false);
 assert.equal(f.engine.releaseIntroWait(token),true);
 assert.equal(f.engine.operation,operation);assert.notEqual(operation.token,token);
 loadGate.resolve();await settle();
 assert.equal(f.players.length,1);assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
 assert.equal(f.requests.filter(r=>r.type==='GUARD_ENGAGE').at(-1).token,operation.token);
 assert.equal(f.engine.releaseIntroWait(operation.token),false);
 f.engine.destroy();
});
test('live adoption uses legacy guard and sync without the rejected prepareJoin path',async()=>{
 const f=fixture(),create=f.engine.createPlayer;
 f.engine.createPlayer=fatal=>{const p=create(fatal);p.prepareJoin=()=>{throw Error('rejected live-join path invoked');};return p;};
 f.update(snapshot());await settle();
 assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
 assert.equal(f.requests.filter(r=>r.type==='GUARD_ENGAGE').length,1);
 assert.equal(typeof ReplacementPlayer.prototype.prepareJoin,'undefined');
 assert.equal(f.players.length,1);f.engine.destroy();
});

test('newly approved mid-song MP3 uses complete-file preparation and fresh alignment before original guard',async()=>{
 const f=fixture(),create=f.engine.createPlayer,gate=deferred();let complete=false,aligns=0;
 f.engine.resolveAsset=async()=>({...remoteAsset(),mimeType:'audio/mpeg'});
 f.engine.createPlayer=fatal=>{const p=create(fatal),prepare=p.prepare;p.prepare=async(asset,options)=>{complete=options.completeMp3;await prepare(asset);};p.prepareCompleteJoin=async(_snapshot,refresh)=>{aligns++;await gate.promise;const s=await refresh();p.audio.currentTime=s.player.currentTime;};return p;};
 f.engine.configure(true,'');f.engine.negativeResolution={trackId:'2',until:Date.now()-1};f.update(snapshot());await settle();
 assert.equal(complete,true);assert.equal(f.requests.some(r=>r.type==='GUARD_ENGAGE'),false);
 const moved=snapshot();moved.player.currentTime=25;f.update(moved);gate.resolve();await settle();
 assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');assert.equal(f.players.length,1);assert.equal(aligns,1);
 assert.ok(Math.abs(f.players[0].audio.currentTime-25)<.1);f.engine.destroy();
});
test('complete-file mode cannot alter accepted guarded intro preparation',async()=>{
 const f=fixture(),create=f.engine.createPlayer;let complete;
 f.engine.resolveAsset=async()=>({...remoteAsset(),mimeType:'audio/mpeg'});
 f.engine.createPlayer=fatal=>{const p=create(fatal),prepare=p.prepare;p.prepare=async(asset,options)=>{complete=options.completeMp3;await prepare(asset);};p.prepareCompleteJoin=()=>{throw Error('intro must never use complete join');};return p;};
 f.engine.configure(true,'');const s=snapshot();s.player.currentTime=.1;s.guard={active:true};f.update(s);await settle();
 assert.equal(complete,false);assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');f.engine.destroy();
});

test('rapid pause/resume fulfils the newer play intent after pending gain resume without another snapshot',async()=>{
 const media=new Media(),gate=deferred(),p=new ReplacementPlayer({document:{createElement:()=>media}},()=>assert.fail('unexpected fatal'));
 p.gainContext={state:'suspended',resume:async()=>{await gate.promise;p.gainContext.state='running';}};
 p.play();await settle();p.pause();p.play();gate.resolve();await settle();
 assert.equal(media.paused,false,'no500ms/background poll is needed to fulfil resume');
 p.gainContext=null;p.destroy();
});
test('a current AbortError can be retried once for a queued later PLAY, but a later pause always wins',async()=>{
 for(const paused of [false,true]){
  const media=new Media(),gate=deferred(),p=new ReplacementPlayer({document:{createElement:()=>media}},()=>assert.fail('unexpected fatal'));
  let calls=0;media.play=()=>++calls===1?gate.promise:Media.prototype.play.call(media);
  p.play();await settle();p.play();if(paused)p.pause();
  gate.reject(new DOMException('native pause interrupted play','AbortError'));await settle();
  assert.equal(media.paused,paused);assert.equal(calls,paused?1:2);p.destroy();
 }
});
test('late intro decoder seek finishes while original remains audible, before the guard request',async()=>{
 let prime,finish;
 const gate=deferred(),g=fixture({loadGate:gate});
 g.update(snapshot('2',{player:{...snapshot().player,currentTime:.1}}));await settle();
 const gp=g.players[0];gp.prepareIntroPosition=async()=>{prime=true;await new Promise(r=>finish=r);return true;};
 g.update(snapshot('2',{player:{...snapshot().player,currentTime:.7}}));gate.resolve();await settle();
 assert.equal(prime,true);assert.equal(g.requests.filter(x=>x.type==='GUARD_ENGAGE').length,0);
 assert.equal(g.engine.phase,'PREPARING');finish();await settle();
 assert.equal(g.requests.filter(x=>x.type==='GUARD_ENGAGE').length,1);assert.equal(g.engine.phase,'REPLACEMENT_ACTIVE');g.engine.destroy();
});
test('a Stop during intro alignment disposes the player and a late decoder callback cannot acquire a guard',async()=>{
 const gate=deferred(),aligned=deferred(),f=fixture({loadGate:gate});
 f.update(snapshot('2',{player:{...snapshot().player,currentTime:.1}}));await settle();
 f.players[0].prepareIntroPosition=()=>aligned.promise;
 f.update(snapshot('2',{player:{...snapshot().player,currentTime:.7}}));gate.resolve();await settle();
 f.engine.configure(false,'2');aligned.resolve(true);await settle();
 assert.equal(f.players[0].destroyed,true);assert.equal(f.requests.filter(x=>x.type==='GUARD_ENGAGE').length,0);
});
test('fully buffered paused audio renews both descriptor and signed access without destroying position or reacquiring the guard',async()=>{
 let calls=0;const f=fixture({resolveAsset:async()=>{calls++;return {...remoteAsset(),expiresAt:Date.now()+600000};}});
 f.engine.configure(true,'');const paused=snapshot('2');paused.player.paused=true;paused.player.currentTime=165.735;
 f.update(paused);await settle();
 const operation=f.engine.operation,player=f.players[0];let probes=0;
 player.canRevalidateAuthorization=()=>true;player.revalidateAuthorization=async()=>{probes++;return true;};
 operation.asset.expiresAt=Date.now()+1000;player.audio.currentTime=165.735;
 const before=f.requests.filter(x=>x.type==='GUARD_ENGAGE').length;
 f.engine.tick();await settle();
 assert.equal(calls,2);assert.equal(probes,1);assert.equal(f.engine.operation,operation);assert.equal(f.engine.restoreCount,0);
 assert.equal(f.engine.authorizationRefreshCount,1);assert.equal(player.audio.currentTime,165.735);
 assert.equal(f.requests.filter(x=>x.type==='GUARD_ENGAGE').length,before);
 const resumed=snapshot('2');resumed.player.currentTime=165.735;f.update(resumed,'PLAY');await settle();
 assert.equal(f.engine.operation,operation);assert.equal(f.players.length,1);f.engine.destroy();
});
test('an expired paused grant cannot play while renewal is pending, and explicit revocation fails open immediately',async()=>{
 for(const denied of [false,true]){
  const grant=deferred();let calls=0;
  const f=fixture({resolveAsset:()=>++calls===1?remoteAsset():grant.promise});f.engine.configure(true,'');
  const paused=snapshot();paused.player.paused=true;f.update(paused);await settle();
  const operation=f.engine.operation;operation.player.canRevalidateAuthorization=()=>true;operation.player.revalidateAuthorization=async()=>true;
  operation.asset.expiresAt=Date.now()-1;f.engine.tick();await settle();
  assert.equal(f.engine.operation,operation);assert.equal(operation.player.audio.paused,true);
  if(denied){grant.reject(Error('api_forbidden'));await settle();assert.equal(f.engine.operation,null);assert.equal(f.engine.lastError,'api_forbidden');}
  else{f.update(snapshot(),'PLAY');await settle();assert.equal(f.engine.operation,null);grant.resolve(remoteAsset());await settle();assert.equal(f.engine.operation,null);}
  f.engine.destroy();
 }
});

test('actual intro seek stays muted until ready and is cancelled on destroy',async()=>{
 const media=new Media(),p=new ReplacementPlayer({document:{createElement:()=>media},setTimeout,clearTimeout},()=>assert.fail('unexpected fatal'));
 media.duration=200;media.seeking=true;media.readyState=1;
 const state=snapshot();state.player.currentTime=.7;media.currentTime=.7;
 const pending=p.prepareIntroPosition(state,async()=>state);await settle();assert.equal(media.muted,true);
 media.seeking=false;media.readyState=4;media.dispatchEvent(new Event('seeked'));
 assert.equal(await pending,true);assert.equal(media.paused,true,'only the normal activation plays audio');
 media.seeking=true;const cancelled=p.prepareIntroPosition(state,async()=>state);
 const checked=assert.rejects(cancelled,/cancelled/);p.destroy();await checked;
});

test('paused signed-authorization renewal with a late result never resurrects an old track',async()=>{
 const grant=deferred();let calls=0;
 const f=fixture({resolveAsset:()=>++calls===1?remoteAsset():grant.promise});f.engine.configure(true,'');
 const paused=snapshot();paused.player.paused=true;f.update(paused);await settle();
 const old=f.engine.operation;old.player.canRevalidateAuthorization=()=>true;old.player.revalidateAuthorization=async()=>true;
 old.asset.expiresAt=Date.now()+5000;f.engine.tick();await settle();
 f.engine.manualRestore();grant.resolve(remoteAsset());await settle();
 assert.equal(f.engine.operation,null);assert.equal(f.engine.authorizationRefreshCount,0);assert.equal(old.player.destroyed,true);
});

test('user seek during loading keeps the established seek path and never enters intro priming',async()=>{
 const gate=deferred(),f=fixture({loadGate:gate});
 f.update(snapshot('2',{player:{...snapshot().player,currentTime:.1}}));await settle();
 f.players[0].prepareIntroPosition=()=>assert.fail('user seek is not a late intro');
 f.update(snapshot('2',{player:{...snapshot().player,currentTime:2}}),'SEEK');gate.resolve();await settle();
 assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');f.engine.destroy();
});
test('a native seek during intro alignment does not permanently block the track',async()=>{
 const gate=deferred(),aligned=deferred(),f=fixture({loadGate:gate});
 f.update(snapshot('2',{player:{...snapshot().player,currentTime:.1}}));await settle();
 f.players[0].prepareIntroPosition=()=>aligned.promise;
 f.update(snapshot('2',{player:{...snapshot().player,currentTime:.7}}));gate.resolve();await settle();
 f.update(snapshot('2',{player:{...snapshot().player,currentTime:42,seeking:true,readyState:1}}),'SEEK');
 aligned.resolve(false);await settle();assert.equal(f.engine.blockedTrackId,null);assert(f.engine.operation);
 f.update(snapshot('2',{player:{...snapshot().player,currentTime:42}}));await settle();
 assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');f.engine.destroy();
});
test('paused audio with a confirmed removed replacement releases immediately rather than retaining its old signed grant',async()=>{
 let calls=0;const f=fixture({resolveAsset:async()=>++calls===1?remoteAsset():({found:false,retryAfterMs:15000})});f.engine.configure(true,'');
 const paused=snapshot();paused.player.paused=true;f.update(paused);await settle();
 f.engine.operation.player.canRevalidateAuthorization=()=>true;f.engine.operation.asset.expiresAt=Date.now()+9000;
 f.engine.tick();await settle();assert.equal(f.engine.operation,null);assert.equal(f.engine.negativeResolution.trackId,'2');assert.equal(calls,2);
});

test('metadata refresh keeps advancing the watchdog clock but still detects a real stall',async()=>{
 const f=fixture();f.update(snapshot());await settle();const operation=f.engine.operation;
 const missing=snapshot(null);missing.track.ambiguous=true;missing.track.evidence='awaiting-track-refresh';
 f.engine.masterClock.advancedAt=Date.now()-5000;
 missing.player.currentTime=12;f.update(missing);f.engine.tick();await settle();
 assert.equal(f.engine.operation,operation,'advancing native audio must survive a metadata gap longer than four seconds');
 assert.equal(f.engine.restoreCount,0);
 f.engine.masterClock.advancedAt=Date.now()-5000;
 f.update({...missing,observedAt:Date.now()});f.engine.tick();await settle();
 assert.equal(f.engine.operation,null,'an unchanged native clock must still fail open');
 assert.equal(f.engine.lastError,'master-clock-stalled');
});

test('Stop during missing metadata disposes the replacement and releases its guard',async()=>{
 const f=fixture();f.update(snapshot());await settle();
 const missing=snapshot(null);missing.track.ambiguous=true;missing.track.evidence='awaiting-track-refresh';
 f.update(missing);f.engine.configure(false,'2');await settle();
 assert.equal(f.engine.operation,null);
 assert.equal(f.players[0].destroyed,true);
 assert.equal(f.requests.some(r=>r.type==='GUARD_RELEASE'&&r.token==='session-123:1'),true);
});

test('seek near the beginning during initial loading waits for decoder alignment before muting',async()=>{
 const loadGate=deferred(),joinGate=deferred(),f=fixture({loadGate,joinGate});
 const intro=snapshot();intro.player.currentTime=.1;f.update(intro);await settle();
 const sought=snapshot();sought.player.currentTime=2;f.update(sought,'SEEK');
 loadGate.resolve();await settle();
 assert.equal(f.players[0].alignmentStarted,true);
 assert.equal(f.requests.some(r=>r.type==='GUARD_ENGAGE'),false);
 joinGate.resolve();await settle();assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
});

test('playback journal preserves pre-interruption decoder state after teardown and stays bounded',async()=>{
 const f=fixture();f.update(snapshot());await settle();
 f.players[0].diagnostics=()=>({readyState:1,buffered:[[0,80]],mediaEvents:[{event:'waiting'}]});
 f.engine.recordPlayback('connection:online');
 f.engine.abort('remote-stream-network',true);await settle();
 const incident=f.engine.incidents.at(-1);
 assert.equal(incident.event,'restore:remote-stream-network');
 assert.equal(incident.audio.mediaEvents[0].event,'waiting');
 assert.ok(incident.context.some(x=>x.event==='connection:online'));
 assert.equal(f.engine.restoreHistory.at(-1).classification,'interruption');
 for(let i=0;i<230;i++)f.engine.recordPlayback('connection:online');
 assert.equal(f.engine.playbackHistory.length,180);
 assert.ok(incident.context.some(x=>x.replacement),'retained context survives the rolling timeline');
});
test('normal track transitions are classified separately from audible failure candidates',async()=>{
 const f=fixture();f.update(snapshot());await settle();
 f.update(snapshot('3'));await settle();
 assert.equal(f.engine.restoreHistory.at(-1).classification,'track-change');
 assert.equal(f.engine.incidents.length,0);
});
test('stable playback samples are throttled while state changes remain visible',async()=>{
 const f=fixture();f.update(snapshot());await settle();f.engine.recordPlayback('sample');
 const count=f.engine.playbackHistory.length;
 for(let i=0;i<100;i++)f.engine.recordPlayback('sample');
 assert.equal(f.engine.playbackHistory.length,count);
 f.players[0].audio.readyState=1;f.engine.recordPlayback('sample');
 assert.equal(f.engine.playbackHistory.length,count+1);
});

test('underrun releases original before catch-up seek and retries automatically with fresh state',async t=>{
 t.mock.timers.enable({apis:['Date'],now:1000000});
 const f=fixture({resolveAsset:async()=>({found:true,url:'https://fixture.invalid/audio',mimeType:'audio/mpeg',durationMs:200000,expiresAt:2000000})});
 f.engine.configure(true,'');f.update(snapshot());await settle();
 const first=f.players[0];assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
 first.audio.readyState=2;const before=first.audio.currentTime;f.update(snapshot());
 t.mock.timers.tick(1001);const next=snapshot();next.player.currentTime+=1.001;f.update(next);await settle();
 assert.equal(f.engine.lastError,'replacement-buffer-starved');assert.equal(first.destroyed,true);
 assert.equal(first.audio.currentTime,before,'starved decoder is never chased with a seek');
 assert(f.requests.some(row=>row.type==='GUARD_RELEASE'));assert(f.engine.retryBlock);
 t.mock.timers.tick(5001);f.update(snapshot());await settle();assert.equal(f.engine.activationCount,2);
 f.engine.destroy();
});
test('a lost snapshot reply retries while manual Original and Stop remain authoritative',async t=>{
 t.mock.timers.enable({apis:['Date'],now:1000000});
 for(const control of ['retry','stop','original']){
  const f=fixture();let unavailable=true;
  f.bridge.getSnapshot=async()=>{if(unavailable)throw Error('Bridge request timed out: GET_SNAPSHOT');return snapshot()};
  f.update(snapshot());await settle();assert.equal(f.engine.lastError,'bridge-request-timeout');assert(f.engine.retryBlock);
  if(control==='stop')f.engine.configure(false,'2');
  if(control==='original')f.engine.manualRestore();
  unavailable=false;t.mock.timers.tick(5001);f.update(snapshot());await settle();
  assert.equal(f.engine.activationCount,control==='retry'?1:0);f.engine.destroy();
 }
});

test('forward buffer gate precedes original mute and a track skip cancels late admission',async()=>{
 for(const skip of [false,true]){
  const gate=deferred(),f=fixture({bufferGate:gate});f.update(snapshot());await settle();
  assert.equal(f.engine.phase,'PREPARING');assert.equal(f.requests.some(row=>row.type==='GUARD_ENGAGE'),false);
  if(skip){f.engine.configure(true,'');f.engine.resolveAsset=async()=>({found:false});f.update(snapshot('3'));await settle();}
  gate.resolve();await settle();
  assert.equal(f.requests.some(row=>row.type==='GUARD_ENGAGE'),!skip);assert.equal(f.engine.activationCount,skip?0:1);
  f.engine.destroy();
 }
});

test('known beginning buffers during native initial seek without acquiring an audio guard',async()=>{
 const f=fixture();const initial=snapshot();Object.assign(initial.player,{currentTime:.1,paused:true,seeking:true,readyState:1});
 f.update(initial);await settle();assert.equal(f.players.length,1);assert.equal(f.engine.phase,'PREPARING');
 assert.equal(f.requests.some(row=>row.type==='GUARD_ENGAGE'),false);
 assert.equal(f.players[0].audio.paused,true);
 Object.assign(initial.player,{seeking:false,readyState:4});initial.observedAt=Date.now();f.update(initial);await settle();
 assert.equal(f.players.length,1);assert.equal(f.engine.activationCount,1);f.engine.destroy();
});
test('prolonged native seek releases only the old mute, retains decoder and rejoins with a fresh lease',async t=>{
 t.mock.timers.enable({apis:['Date'],now:1000000});
 const f=fixture();f.update(snapshot());await settle();const operation=f.engine.operation,player=f.players[0],oldToken=operation.token;
 let seeking=snapshot();Object.assign(seeking.player,{currentTime:60,seeking:true,readyState:1});f.update(seeking,'SEEK');await settle();
 t.mock.timers.tick(1501);seeking={...seeking,observedAt:Date.now()};f.update(seeking);await settle();
 assert.equal(f.engine.phase,'PREPARING');assert.equal(operation.stage,'waiting-native-seek');
 assert.equal(player.destroyed,false);assert.equal(player.audio.paused,true);assert.notEqual(operation.token,oldToken);
 assert(f.requests.some(row=>row.type==='GUARD_RELEASE'&&row.token===oldToken&&row.reason==='master-seek-wait'));
 assert.equal(f.engine.activationCount,1);
 const ready=snapshot();Object.assign(ready.player,{currentTime:60});f.update(ready);await settle();
 assert.equal(f.players.length,1);assert.equal(f.engine.activationCount,2);assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');
 assert.equal(player.alignedAt,60);assert.equal(f.requests.filter(row=>row.type==='GUARD_ENGAGE').at(-1).token,operation.token);
 f.engine.destroy();
});
test('Stop, Original, denial and resource change cancel retained seek recovery',async t=>{
 t.mock.timers.enable({apis:['Date'],now:1000000});
 for(const control of ['stop','original','denial','source']){
  const f=fixture();f.update(snapshot());await settle();const player=f.players[0];
  const seeking=snapshot();Object.assign(seeking.player,{currentTime:60,seeking:true,readyState:1});f.update(seeking,'SEEK');
  t.mock.timers.tick(1501);seeking.observedAt=Date.now();f.update(seeking);await settle();assert.equal(f.engine.phase,'PREPARING');
  if(control==='stop')f.engine.configure(false,'2');
  if(control==='original')f.engine.manualRestore();
  if(control==='denial')f.engine.suspendAccess(true,'api_forbidden');
  const ready=snapshot();if(control==='source')ready.player.resourceRevision++;
  f.update(ready);await settle();assert.equal(player.destroyed,true);assert.equal(f.engine.activationCount,control==='source'?2:1);
  if(control==='source')assert.notEqual(f.engine.operation.player,player);
  f.engine.destroy();
 }
});

test('seek during buffer reserve retains one operation and waits for current readiness before activation',async()=>{
 let refresh,finish;
 const f=fixture({bufferWait:async(_snapshot,read)=>{refresh=read;await new Promise(r=>finish=r);return Boolean(await read());}});
 f.update(snapshot());await settle();const operation=f.engine.operation,player=f.players[0];assert(refresh);
 const seeking=snapshot();Object.assign(seeking.player,{currentTime:15,seeking:true,readyState:1});f.update(seeking,'SEEK');
 assert.equal(await refresh(),null);finish();await settle();
 assert.equal(f.engine.operation,operation);assert.equal(player.destroyed,false);assert.equal(f.engine.lastError,null);assert.equal(f.engine.retryBlock,null);
 assert.equal(f.engine.activationCount,0);player.waitForPlaybackBuffer=async()=>true;
 const ready=snapshot();ready.player.currentTime=15;f.update(ready,'SEEK');await settle();
 assert.equal(f.engine.operation,operation);assert.equal(f.players.length,1);assert.equal(f.engine.activationCount,1);
 f.engine.destroy();
});

test('positive preparation preceding native admission is relayed later once without another load',async()=>{
 const gate=deferred(),f=fixture({loadGate:gate});
 const loading=snapshot();Object.assign(loading.player,{currentTime:.1,paused:true,seeking:true,readyState:1});
 f.update(loading);await settle();const operation=f.engine.operation;
 assert.equal(f.players.length,1);assert.equal(f.requests.some(row=>row.preparing),false);
 const admitted=snapshot('2',{guard:{transitioning:true,token:'session-123:admission:1'}});
 Object.assign(admitted.player,{currentTime:.1,paused:true});f.update(admitted);await settle();
 assert.equal(f.requests.filter(row=>row.preparing).length,1);
 for(let i=0;i<5;i++){f.update(admitted);f.engine.tick();}await settle();
 assert.equal(f.requests.filter(row=>row.preparing).length,1,'generic snapshots do not repeat or renew reservation');
 gate.resolve();await settle();assert.equal(f.players.length,1);assert.equal(f.engine.operation,operation);
 assert.equal(f.engine.activationCount,1);f.engine.destroy();
});
test('late admission relay cannot resurrect Stop, manual Original or denied access',async()=>{
 for(const control of ['stop','original','denied']){
  const gate=deferred(),f=fixture({loadGate:gate});const loading=snapshot();
  Object.assign(loading.player,{currentTime:.1,paused:true,seeking:true,readyState:1});f.update(loading);await settle();
  if(control==='stop')f.engine.configure(false,'2');
  if(control==='original')f.engine.manualRestore();
  if(control==='denied')f.engine.suspendAccess(true,'api_forbidden');
  const admitted=snapshot('2',{guard:{transitioning:true,token:'late-admission'}});Object.assign(admitted.player,{currentTime:.1,paused:true});
  f.update(admitted);gate.resolve();await settle();assert.equal(f.requests.some(row=>row.preparing),false);
  assert.equal(f.engine.activationCount,0);f.engine.destroy();
 }
});
test('paused beginning is positioned before final mute instead of seeking the newly sounding decoder',async()=>{
 const gate=deferred(),f=fixture({loadGate:gate});const initial=snapshot();Object.assign(initial.player,{currentTime:.1,paused:true});
 f.update(initial);await settle();let aligned=false;
 f.players[0].prepareIntroPosition=async()=>{assert.equal(f.requests.some(row=>row.type==='GUARD_ENGAGE'&&!row.preparing),false);aligned=true;return true};
 gate.resolve();await settle();assert.equal(aligned,true);assert.equal(f.engine.activationCount,1);f.engine.destroy();
});


test('audio underrun retains verified data, releases original and rejoins only after reserve; Stop and skip win',async t=>{
 t.mock.timers.enable({apis:['Date'],now:1000000});
 for(const action of ['resume','stop','original','skip','expiry']){
  let reserve=Promise.resolve(true),waits=0;
  const f=fixture({resolveAsset:async()=>({found:true,url:'https://fixture.invalid/audio',mimeType:'audio/mpeg',durationMs:200000,expiresAt:2000000}),bufferWait:()=>{waits++;return reserve;}});
  f.engine.configure(true,'');f.update(snapshot());await settle();
  const player=f.players[0],operation=f.engine.operation,token=operation.token,before=player.audio.currentTime;
  let ready;reserve=new Promise(resolve=>ready=resolve);player.audio.readyState=2;
  f.update(snapshot());t.mock.timers.tick(1001);f.update(snapshot());await settle();
  assert.equal(f.engine.phase,'PREPARING');assert.equal(f.engine.operation,operation);
  assert.equal(player.destroyed,false);assert.equal(player.audio.paused,true);assert.equal(player.audio.currentTime,before);
  assert.equal(f.players.length,1);assert.equal(waits,2);assert.equal(f.engine.lastError,null);
  assert(f.requests.some(r=>r.type==='GUARD_RELEASE'&&r.token===token&&r.reason==='replacement-buffer-starved'));
  assert.notEqual(operation.token,token);
  if(action==='stop')f.engine.configure(false,'');
  if(action==='original')f.engine.manualRestore();
  if(action==='skip')f.update(snapshot('3'));
  if(action==='expiry')operation.asset.expiresAt=Date.now()-1;
  player.audio.readyState=4;ready(true);await settle();
  if(action==='resume'){
   assert.equal(f.engine.phase,'REPLACEMENT_ACTIVE');assert.equal(f.engine.operation,operation);
   assert.equal(f.engine.activationCount,2);assert.equal(f.players.length,1);assert.equal(player.destroyed,false);
  }else if(action==='expiry'){
   assert.equal(f.engine.lastError,'audio-token-expired');assert.equal(player.destroyed,true);
   assert.equal(f.requests.filter(r=>r.type==='GUARD_ENGAGE').length,1);
  }else{assert.equal(player.destroyed,true);assert.notEqual(f.engine.operation,operation);}
  f.engine.destroy();
 }
});
