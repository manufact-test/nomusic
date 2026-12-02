import test from "node:test";
import assert from "node:assert/strict";
import { createLiveMediaProviderHook } from "./live-media-provider-hook.mjs";
import { createCurrentSourceRefresh } from "../w60/current-source-refresh.mjs";

test("W188 follows the official 5.129 VE -> MediaController -> MediaPlayer -> getFileInfoProvider chain", async () => {
  class FileInfoProvider {
    async getFileInfo(params) {
      return { id: params.trackId, entityId: params.entity?.data?.meta?.id };
    }
    async getFileInfoBatchRequest(params) { return { trackIds: params.trackIds }; }
    async getMediaSource(params) { return this.getFileInfo(params); }
  }
  class MediaProvider {
    constructor() { this.getFileInfoProvider = new FileInfoProvider(); }
    getMediaSource(params) { return this.getFileInfoProvider.getMediaSource(params); }
  }
  class YandexMediaPlayer { constructor() { this.mediaProvider = new MediaProvider(); } }
  class CrossMediaPlayer {
    constructor() {
      this.firstMediaPlayer = new YandexMediaPlayer();
      this.secondMediaPlayer = new YandexMediaPlayer();
      this.currentMediaPlayer = this.firstMediaPlayer;
    }
  }
  class Player {
    constructor() {
      const cross = new CrossMediaPlayer();
      const currentMediaPlayer = { value: cross };
      const mediaPlayersStore = { value: { audio: cross } };
      this.mediaController = { currentMediaPlayer, mediaPlayersStore };
      this.playbackState = { currentMediaPlayer, mediaPlayersStore,
        playerState: { status: { value: "playing" } },
        queueState: { currentEntity: { value: {
          entity: { data: { meta: { id: "144530503" } } }
        } } } };
    }
    get state() { return this.playbackState; }
    reloadEntity() {}
  }
  const requireFn = id => id === 7123 ? { VE: Player } : null;
  requireFn.m = { 7123() {} };
  const events = [];
  const adapter = {
    attach(proto) {
      const single = proto.getFileInfo;
      proto.getFileInfo = function(params, ...rest) { return single.call(this, params, ...rest); };
      const batch = proto.getFileInfoBatch;
      if (typeof batch === "function")
        proto.getFileInfoBatch = function(params, ...rest) { return batch.call(this, params, ...rest); };
      return this;
    }
  };
  const hook = createLiveMediaProviderHook({ onEvent: code => events.push(code) });
  assert.equal(hook.attach(requireFn), true);
  const player = new Player();
  void player.state;
  const provider = player.mediaController.currentMediaPlayer.value.currentMediaPlayer
    .mediaProvider.getFileInfoProvider;
  const proto = Object.getPrototypeOf(provider);
  const originalSingle = Object.getOwnPropertyDescriptor(proto, "getFileInfo");
  const originalBatch = Object.getOwnPropertyDescriptor(proto, "getFileInfoBatchRequest");
  assert.equal(hook.findFileInfoProvider(), provider);
  assert.equal(hook.attachAdapter(adapter), true);
  const entity = { data: { meta: { id: "144530503" } } };
  const result = await provider.getFileInfo({ entity, quality: "nq" });
  assert.equal(result.id, "144530503");
  assert.equal(result.entityId, "144530503");
  const batch = await provider.getFileInfoBatchRequest({ trackIds: "144530503,123" });
  assert.equal(batch.trackIds, "144530503,123");
  assert.ok(events.includes("LIVE_PLAYER_STATE_OBSERVER_READY"));
  assert.ok(events.includes("LIVE_PLAYER_INSTANCE_SEEN"));
  assert.ok(events.includes("LIVE_MEDIA_PROVIDER_FOUND"));
  assert.ok(events.includes("LIVE_MEDIA_PROVIDER_ARGUMENT_ADAPTER_READY"));
  hook.dispose();
  assert.deepEqual(Object.getOwnPropertyDescriptor(proto, "getFileInfo"), originalSingle);
  assert.deepEqual(Object.getOwnPropertyDescriptor(proto, "getFileInfoBatchRequest"), originalBatch);
});


test("W204 live provider follows the shared authoritative VE across secondary reads and crossfade", async () => {
  class FileInfoProvider {
    async getFileInfo(params) { return { id: params.trackId }; }
    async getFileInfoBatchRequest(params) { return { trackIds: params.trackIds }; }
    async getMediaSource(params) { return this.getFileInfo(params); }
  }
  class MediaProvider {
    constructor() { this.getFileInfoProvider = new FileInfoProvider(); }
    getMediaSource(params) { return this.getFileInfoProvider.getMediaSource(params); }
  }
  class YandexMediaPlayer { constructor() { this.mediaProvider = new MediaProvider(); } }
  class CrossMediaPlayer {
    constructor() {
      this.firstMediaPlayer = new YandexMediaPlayer();
      this.secondMediaPlayer = new YandexMediaPlayer();
      this.currentMediaPlayer = this.firstMediaPlayer;
    }
  }
  class Player {
    constructor(id) {
      const cross = new CrossMediaPlayer();
      const currentMediaPlayer = { value: cross };
      const mediaPlayersStore = { value: { audio: cross } };
      this.mediaController = { currentMediaPlayer, mediaPlayersStore };
      this.playbackState = { currentMediaPlayer, mediaPlayersStore,
        playerState: { status: { value: "playing" } },
        queueState: { currentEntity: { value: {
          entity: { data: { meta: { id } } }
        } } } };
    }
    get state() { return this.playbackState; }
    reloadEntity() {}
  }
  const requireFn = id => id === 7123 ? { VE: Player } : null;
  requireFn.m = { 7123() {} };
  const active = new Player("27323613");
  const secondary = new Player("42884423");
  let selected = active;
  const events = [];
  const hook = createLiveMediaProviderHook({
    getProviderPlayer: () => selected,
    onEvent: code => events.push(code)
  });
  assert.equal(hook.attach(requireFn), true);
  const originalState = Object.getOwnPropertyDescriptor(Player.prototype, "state");
  const activeCross = active.mediaController.currentMediaPlayer.value;
  const activeFirst = activeCross.firstMediaPlayer.mediaProvider.getFileInfoProvider;
  const activeSecond = activeCross.secondMediaPlayer.mediaProvider.getFileInfoProvider;
  const secondaryFirst = secondary.mediaController.currentMediaPlayer.value
    .firstMediaPlayer.mediaProvider.getFileInfoProvider;
  const prototype = Object.getPrototypeOf(activeFirst);
  assert.strictEqual(Object.getPrototypeOf(activeSecond), prototype);
  assert.strictEqual(Object.getPrototypeOf(secondaryFirst), prototype);
  void secondary.state;
  assert.strictEqual(hook.findFileInfoProvider(), activeFirst,
    "secondary VE reads cannot take over the W60-selected player");
  const adapter = {
    attach(proto) {
      const single = proto.getFileInfo;
      const batch = proto.getFileInfoBatchRequest;
      proto.getFileInfo = function(params, ...rest) { return single.call(this, params, ...rest); };
      proto.getFileInfoBatchRequest = function(params, ...rest) {
        return batch.call(this, params, ...rest);
      };
      return true;
    }
  };
  assert.equal(hook.attachAdapter(adapter), true);
  activeCross.currentMediaPlayer = activeCross.secondMediaPlayer;
  assert.strictEqual(hook.findFileInfoProvider(), activeSecond,
    "crossfade current-provider switch stays on the shared patched prototype");
  selected = secondary;
  assert.strictEqual(hook.findFileInfoProvider(), secondaryFirst,
    "a real W60 player selection moves both identity and provider lookup together");
  assert.equal((await secondaryFirst.getFileInfo({ trackId: "42884423" })).id, "42884423");
  assert.ok(events.includes("LIVE_PLAYER_STATE_OBSERVER_READY"));
  assert.ok(events.includes("LIVE_PLAYER_INSTANCE_SEEN"));
  hook.dispose();
  assert.deepEqual(Object.getOwnPropertyDescriptor(Player.prototype, "state"), originalState,
    "shared mode does not install or leave a second state getter patch");
});


test("W208 cold-start provider hook attaches from a Loading candidate without stealing W60 current identity", async () => {
  class FileInfoProvider {
    async getFileInfo(params) { return { id: params.trackId }; }
    async getFileInfoBatchRequest(params) { return { trackIds: params.trackIds }; }
    async getMediaSource(params) { return this.getFileInfo(params); }
  }
  class MediaProvider {
    constructor() { this.getFileInfoProvider = new FileInfoProvider(); }
    getMediaSource(params) { return this.getFileInfoProvider.getMediaSource(params); }
  }
  class YandexMediaPlayer { constructor() { this.mediaProvider = new MediaProvider(); } }
  class CrossMediaPlayer {
    constructor() {
      this.firstMediaPlayer = new YandexMediaPlayer();
      this.secondMediaPlayer = new YandexMediaPlayer();
      this.currentMediaPlayer = this.firstMediaPlayer;
    }
  }
  class Player {
    constructor(id, status) {
      const cross = new CrossMediaPlayer();
      const currentMediaPlayer = { value: cross };
      const mediaPlayersStore = { value: { audio: cross } };
      this.mediaController = { currentMediaPlayer, mediaPlayersStore };
      this.playbackState = {
        currentMediaPlayer, mediaPlayersStore,
        playerState: { status: { value: status } },
        queueState: { currentEntity: { value: {
          entity: { data: { meta: { id } } }
        } } }
      };
    }
    get state() { return this.playbackState; }
    reloadEntity() {}
  }
  const requireFn = id => id === 7123 ? { VE: Player } : null;
  requireFn.m = { 7123() {} };

  const sourceRefresh = createCurrentSourceRefresh();
  assert.equal(sourceRefresh.attach(requireFn), true);
  const events = [];
  const hook = createLiveMediaProviderHook({
    getProviderPlayer: () => sourceRefresh.providerDiscoveryPlayerInstance(),
    onEvent: code => events.push(code)
  });
  assert.equal(hook.attach(requireFn), true);

  const secondary = new Player("42884423", "loading");
  void secondary.state; // A secondary Loading VE is observed before the real player.
  assert.equal(sourceRefresh.currentPlayerInstance(), null,
    "Loading cannot become W60's authoritative current player");
  assert.strictEqual(sourceRefresh.providerDiscoveryPlayerInstance(), secondary,
    "the bootstrap candidate is used only for provider discovery");

  const secondaryProvider = secondary.mediaController.currentMediaPlayer.value
    .firstMediaPlayer.mediaProvider.getFileInfoProvider;
  assert.strictEqual(hook.findFileInfoProvider(), secondaryProvider);

  const calls = [];
  const adapter = {
    attach(shim) {
      const original = shim.getFileInfo;
      shim.getFileInfo = function(params, ...rest) {
        calls.push(params.trackId);
        return original.call(this, params, ...rest);
      };
      return true;
    }
  };
  assert.equal(hook.attachAdapter(adapter), true);

  const active = new Player("27323613", "loading");
  void active.state;
  const activeProvider = active.mediaController.currentMediaPlayer.value
    .firstMediaPlayer.mediaProvider.getFileInfoProvider;
  assert.strictEqual(Object.getPrototypeOf(activeProvider),
    Object.getPrototypeOf(secondaryProvider),
    "the pinned Yandex provider prototype is shared across VE instances");
  assert.equal(sourceRefresh.currentPlayerInstance(), null);
  assert.strictEqual(sourceRefresh.providerDiscoveryPlayerInstance(), secondary,
    "a later Loading VE cannot replace the first bootstrap candidate");

  const mapped = await activeProvider.getFileInfo({ trackId: "27323613" });
  assert.deepEqual(mapped, { id: "27323613" });
  assert.deepEqual(calls, ["27323613"],
    "the active first-track request is intercepted even before W60 can select a playable VE");

  active.playbackState.playerState.status.value = "playing";
  void active.state;
  assert.strictEqual(sourceRefresh.currentPlayerInstance(), active,
    "W60 selects the actual player only after it becomes playable");
  assert.strictEqual(sourceRefresh.providerDiscoveryPlayerInstance(), active);
  assert.strictEqual(hook.findFileInfoProvider(), activeProvider);

  void secondary.state;
  assert.strictEqual(sourceRefresh.currentPlayerInstance(), active,
    "a secondary Loading instance cannot steal current identity");
  assert.strictEqual(hook.findFileInfoProvider(), activeProvider);

  hook.dispose();
  sourceRefresh.dispose();
  assert.ok(events.includes("LIVE_MEDIA_PROVIDER_FOUND"));
  assert.ok(events.includes("LIVE_MEDIA_PROVIDER_ARGUMENT_ADAPTER_READY"));
});
