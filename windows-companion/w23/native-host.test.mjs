import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import vm from "node:vm";
import { EventEmitter } from "node:events";

const source = fs.readFileSync(new URL("./host.cjs", import.meta.url), "utf8");

async function runHost(url, { queue = [], token = "b".repeat(64),
  debuggerDriver = null, stateOverride = null, tokenFileStats = null,
  grantOverride = null, grantSequence = [], currentTrack = null, clock = Date,
  rendererStatus = "ORIGINAL", mappedCurrentTrackId = "", cpuUsage = null,
  secondaryTrack = null, primaryAudible = null, resolveGate = null,
  expiredRecoveryResult = true } = {}) {
  const diagnostics = [], evaluated = [], network = [];
  const tokenReads = { count: 0 };
  let drained = false, pump = () => {}, timerIntervalMs = 0;
  let viewDestroyed = false;
  const viewEvents = new Map();
  const view = {
    isDestroyed: () => viewDestroyed,
    ...(typeof primaryAudible === "boolean"
      ? {isCurrentlyAudible: () => primaryAudible} : {}),
    getURL: () => url,
    debugger: debuggerDriver,
    on: (name, handler) => { const handlers = viewEvents.get(name) || []; handlers.push(handler); viewEvents.set(name, handlers); },
    executeJavaScript: async script => {
      evaluated.push(script);
      if (script.includes("return !!window.__celikomBridgeNativeDrain")) return true;
      if (script.includes("__celikomBridgeNativeDrain?.(")) {
        if (drained) return [];
        drained = true;
        const capacity = Number(script.match(/__celikomBridgeNativeDrain\?\.\(([1-6])\)/)?.[1] || 6);
        return queue.splice(0, capacity);
      }
      if (script.includes("__celikomBridgeNativeStatus?.()")) return rendererStatus;
      if (script.includes("__celikomBridgeNativeMappedCurrentTrackId?.()"))
        return mappedCurrentTrackId;
      if (script.includes("__celikomBridgeNativeRecoverExpired?.("))
        return expiredRecoveryResult;
      if (script.includes("__celikomBridgeNativeCurrentTrack?.()"))
        return currentTrack;
      return true;
    }
  };
  const fakeFs = {
    mkdirSync: () => {},
    statSync: file => file.endsWith("native-bridge.key")
      ? (tokenFileStats ?? {mtimeMs:1,ctimeMs:1,size:64})
      : (()=>{throw Object.assign(new Error("NOT_FOUND"),{code:"ENOENT"});})(),
    readFileSync: file => {
      if (file.includes("renderer.js")) return "window.__celikomBridgeNativeDrain=()=>[];";
      tokenReads.count++;
      return token;
    },
    appendFileSync: (_file, line) => diagnostics.push(line.trim())
  };
  const fakeHttp = {
    request: (options, callback) => {
      const captured = { ...options };
      network.push(captured);
      const req = new EventEmitter();
      req.write = data => { captured.body = String(data); };
      req.end = () => {
        const respond = () => {
          const resp = new EventEmitter();
          resp.statusCode = 200;
          resp.resume = () => {};
          callback(resp);
          const stateValue = typeof stateOverride === "function"
            ? stateOverride() : stateOverride;
          const value = options.path.startsWith("/v1/resolve")
            ? {found:true,grant:grantSequence.length ? grantSequence.shift() :
              grantOverride ?? {
                trackId:"123",approved:true,entitled:true,
                audioUrl:"https://api.celikom.example/api/v1/audio/1?token="+ "a".repeat(64) + "&expires=1800000180",
                expiresAt:1800000180000,mimeType:"audio/mpeg"
              }}
            : (typeof stateOverride === "function" ? stateValue :
              stateOverride ?? {enabled:false,signedIn:false,apiOrigin:""});
          resp.emit("data", Buffer.from(JSON.stringify(value)));
          resp.emit("end");
        };
        if (resolveGate && options.path.startsWith("/v1/resolve"))
          void resolveGate.then(respond);
        else queueMicrotask(respond);
      };
      req.destroy = () => req.emit("error",new Error("closed"));
      return req;
    }
  };
  const fakePath = {join: (...parts) => parts.join("\\")};
  // W141: second valid Yandex renderer can be the ONLY audible one.
  // The first, previously observed renderer must not repaint the owner's UI.
  const secondaryView = secondaryTrack ? {
    isDestroyed:()=>false,
    isCurrentlyAudible:()=>true,
    getURL:()=>url,
    on:()=>{},
    executeJavaScript:async script => {
      if (script.includes("__celikomBridgeNativeCurrentTrack?.()"))
        return secondaryTrack;
      if (script.includes("__celikomBridgeNativeStatus?.()"))
        return "NATIVE_CONNECTED";
      if (script.includes("__celikomBridgeNativeDrain?.(")) return [];
      if (script.includes("__celikomBridgeNativeDrainDiagnostics?.()")) return [];
      return true;
    }
  } : null;
  const fakeElectron = {
    app:{getAppPath:()=>"/virtual",on:()=>{}},
    webContents:{getAllWebContents:()=>
      secondaryView ? [view,secondaryView] : [view]}
  };
  const context = {
    require: name => name==="electron" ? fakeElectron :
      name==="node:fs" ? fakeFs :
      name==="node:path" ? fakePath :
      name==="node:http" ? fakeHttp : null,
    process:{
      env:{
        LOCALAPPDATA:"C:\\Users\\test",
        CELIKOM_W23_DEV_DIAG:"diagnostics.log"
      },
      ...(typeof cpuUsage === "function" ? {cpuUsage} : {})
    },
    URL,WeakMap,WeakSet,Set,JSON,Buffer,Date:clock,Promise,console,encodeURIComponent,
    setInterval:(callback,intervalMs)=>{pump=callback;timerIntervalMs=intervalMs;callback();return{unref(){}}}
  };
  vm.runInNewContext(source,context,{timeout:1200});
  await new Promise(resolve=>setTimeout(resolve,35));
  return {diagnostics,evaluated,network,tokenReads,timerIntervalMs,pulse:() => pump(),
    pushQueue: items => { queue.push(...items); drained=false; },
    emitView: (name,...args) => {
      if (name === "destroyed") viewDestroyed = true;
      for(const handler of viewEvents.get(name) || []) handler({},...args);
    },
    witnessCount: name => (viewEvents.get(name)||[]).length
  };
}

test("trusted native Yandex scheme connects via Electron main process",async()=>{
  for (const url of [
    "musicapplication://desktop/",
    "musicapplication://Desktop/",
    "MUSICAPPLICATION://DESKTOP/"
  ]) {
    const {diagnostics,evaluated,network}=await runHost(url);
    assert.ok(diagnostics.includes("APPROVED_VIEW"),url);
    assert.ok(diagnostics.includes("RENDERER_INJECTED"),url);
    assert.ok(diagnostics.includes("BOOTSTRAP_KEY_PRESENT"),url);
    assert.ok(diagnostics.includes("LOCAL_STATE_OK"),url);
    assert.ok(diagnostics.includes("RENDERER_STATE_DELIVERED"),url);
    assert.ok(network.some(r=>r.path==="/v1/state"),url);
    assert.ok(network.every(r=>r.host==="127.0.0.1" && r.port===21471),url);
    assert.ok(evaluated.every(js=>!js.includes("b".repeat(64))),"token never leaked to renderer");
  }
});
test("W169 main-process CDP callbacks and asynchronous pulses cannot throw", async () => {
  assert.ok(source.includes("function scheduleTick(view)"));
  assert.ok(source.includes('tick(view).catch(() => note("NATIVE_RELAY_TICK_EXCEPTION"))'));
  assert.equal((source.match(/void tick\(view\)/g)||[]).length,1,
    "every pulse entry point uses the guarded scheduler");
  const debug = new EventEmitter();
  let attached = false;
  debug.isAttached = () => attached;
  debug.attach = () => { attached = true; };
  debug.detach = () => { attached = false; };
  debug.sendCommand = async () => {};
  const r = await runHost("musicapplication://desktop/",{debuggerDriver:debug});
  assert.equal(attached,true);
  const broken = {};
  Object.defineProperty(broken,"properties",{get(){throw Error("malformed vendor event");}});
  assert.doesNotThrow(() => debug.emit("message",{}, "Media.playerPropertiesChanged",broken));
  assert.ok(r.diagnostics.includes("NATIVE_CDP_EVENT_EXCEPTION"));
  assert.ok(!r.diagnostics.join("\n").includes("malformed vendor event"));
});

test("W120 keeps the established 300ms native relay cadence pending objective profiling",async()=>{
  const r=await runHost("musicapplication://desktop/");
  assert.equal(r.timerIntervalMs,300);
});
test("W198 owner-facing current-track metadata is sampled within 501ms without faster heartbeat posts",async()=>{
  let fakeNow=Date.now();
  class ControlledDate extends Date { static now(){return fakeNow;} }
  const currentTrack={id:"123",title:"Old song",artist:"Artist",durationMs:140000,
    playbackState:"PLAYING"};
  const r=await runHost("musicapplication://desktop/",{
    clock:ControlledDate,currentTrack,primaryAudible:true
  });
  const heartbeatTracks=()=>r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body).trackId);
  assert.ok(heartbeatTracks().includes("123"),"the initial current song is published");
  currentTrack.id="456";
  currentTrack.title="New song";
  fakeNow+=499;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,45));
  assert.ok(!heartbeatTracks().includes("456"),
    "a new snapshot is not sampled before the 500ms UI cadence");
  fakeNow+=2;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,45));
  assert.ok(heartbeatTracks().includes("456"),
    "the new song reaches the owner-facing heartbeat after the bounded 500ms sample");
  assert.ok(heartbeatTracks().length<=2,
    "faster local sampling does not create extra unchanged server heartbeat posts");
});
test("W120 unchanged state is not resent into the Yandex renderer",async()=>{
  let fakeNow=Date.now();
  class ControlledDate extends Date { static now(){return fakeNow;} }
  const r=await runHost("musicapplication://desktop/",{clock:ControlledDate});
  const deliveries=()=>r.evaluated.filter(x=>
    x.includes("window.__celikomBridgeNativeSetState(")).length;
  assert.equal(deliveries(),1);
  fakeNow+=1000;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,35));
  assert.equal(deliveries(),1,"same authoritative state is delivered only once");
});
test("W120 high native-host CPU is preserved as a fixed, privacy-safe incident",async()=>{
  let fakeNow=Date.now(), cpuMicros=0;
  class ControlledDate extends Date { static now(){return fakeNow;} }
  const r=await runHost("musicapplication://desktop/",{
    clock:ControlledDate,
    cpuUsage:()=>({user:cpuMicros,system:0})
  });
  fakeNow+=30000;
  cpuMicros=25000000;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,35));
  assert.ok(r.diagnostics.some(x=>x.includes("|NATIVE_ELECTRON_CPU_HIGH")));
  assert.ok(r.diagnostics.every(x=>!x.includes("25000000")),
    "raw process CPU counters never enter diagnostics");
});
test("W98 unchanged bridge capability key is not synchronously reread on every host pulse",async()=>{
  const r=await runHost("musicapplication://desktop/");
  assert.equal(r.tokenReads.count,1);
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,35));
  assert.equal(r.tokenReads.count,1,
    "the bridge key is cached briefly while its file identity is unchanged");
});

test("unrelated or spoofed desktop renderer never gets native bridge",async()=>{
  for(const url of [
    "https://unrelated.example/",
    "musicapplication://evil/",
    "file:///C:/index.html"
  ]) {
    const {evaluated,network}=await runHost(url);
    assert.equal(evaluated.length,0,url);
    assert.equal(network.length,0,url);
  }
});
test("W91 native observer verifies variant signed fields without leaking media URL",async()=>{
  const grant={
    trackId:"123",approved:true,entitled:true,gainApplied:true,gainDb:11.5,
    audioUrl:"https://api.celikom.example/api/v1/audio/139?token="+"e".repeat(64)+
      "&expires="+Math.floor(Date.now()/1000+120)+"&sid=7&variant=windows_gain_v1",
    expiresAt:Math.floor(Date.now()/1000+120)*1000,mimeType:"audio/mpeg"
  };
  const {debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}], debuggerDriver:debug,
    grantOverride:grant,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  debug.emit("message",{},"Network.requestWillBeSent",{
    requestId:"variant-g",request:{url:grant.audioUrl,method:"GET"},type:"Media"
  });
  assert.ok(r.diagnostics.some(s=>s.includes("PLAYER_URL_MATCH")));
  debug.emit("message",{},"Network.requestWillBeSent",{
    requestId:"variant-b",request:{url:grant.audioUrl.replace("windows_gain_v1","other"),method:"GET"},type:"Media"
  });
  assert.ok(r.diagnostics.some(s=>s.includes("PLAYER_URL_QUERY_CHANGED")));
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
});

test("W54 current decoder reports a mid-track loss of the Windows gain variant",async()=>{
  const variant=w54GainGrant("139",true);
  const raw=w54GainGrant("139",false);
  const {debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    debuggerDriver:debug,grantOverride:variant,grantSequence:[variant,raw],
    queue:[{requestId:"1",trackId:"123"}],
    currentTrack:{id:"123",title:"Big City synthetic",artist:"Artist",durationMs:190000},
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"gain-transition-current",
    properties:[{name:"kUrl",value:variant.audioUrl},{name:"kIsPlaying",value:"true"}]
  });
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_CURRENT_GAIN_VARIANT_URL_SELECTED|track=123")),
    "the initial current decoder uses the offline Windows gain sidecar");
  r.pushQueue([{requestId:"2",trackId:"123"}]);
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,60));
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"gain-transition-current",properties:[{name:"kUrl",value:raw.audioUrl}]
  });
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_CURRENT_GAIN_VARIANT_URL_MISSING|track=123")),
    "if the same current track is re-resolved to raw CELIKOM audio, the missing gain variant is visible");
  assert.ok(!r.diagnostics.some(x=>x.includes("PLAYER_CURRENT_SOURCE_LEFT_CELIKOM")),
    "raw signed CELIKOM audio is still CELIKOM; the loss is specifically its gain variant");
  assert.ok(!JSON.stringify(r.diagnostics).includes(variant.audioUrl) &&
    !JSON.stringify(r.diagnostics).includes(raw.audioUrl),
    "neither signed URL nor token enters diagnostics");
});
test("approved exact-ID grant is relayed, not CELIKOM login tokens",async()=>{
  const {diagnostics,evaluated,network}=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}]
  });
  assert.ok(network.some(r=>r.path==="/v1/resolve?track_id=123"));
  assert.ok(diagnostics.includes("LOCAL_RESOLVE_REPLY"));
  assert.ok(evaluated.some(s=>s.includes("__celikomBridgeNativeReceive")));
  assert.ok(evaluated.every(s=>!s.includes("b".repeat(64))),"bridge capability never injected");
});
test("foreign track ID cannot trigger a localhost resolve request",async()=>{
  const {network}=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123/../../admin"}]
  });
  assert.equal(network.filter(r=>r.path.startsWith("/v1/resolve")).length,0);
});

test("normal native diagnostic events contain only code/id, no signed audio URL",async()=>{
  const {diagnostics}=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}]
  });
  assert.ok(diagnostics.some(x=>/\\|RESOLVE_REQUEST\\|track=123$/.test(x)));
  assert.ok(diagnostics.every(x=>!x.includes("token=")&&!x.includes("audioUrl")));
});

test("W48 genuine Electron media events reveal fast start-pause and real audible state", async () => {
  const r=await runHost("musicapplication://desktop/");
  assert.equal(r.witnessCount("media-started-playing"),1);
  assert.equal(r.witnessCount("media-paused"),1);
  assert.equal(r.witnessCount("audio-state-changed"),1);
  r.emitView("media-started-playing");
  r.emitView("media-paused");
  r.emitView("audio-state-changed",false);
  r.emitView("audio-state-changed",true);
  const codes=r.diagnostics;
  for(const code of ["PLAYER_ENGINE_STARTED","PLAYER_ENGINE_PAUSED",
    "PLAYER_ENGINE_FAST_PAUSE","PLAYER_AUDIO_SILENT","PLAYER_AUDIO_AUDIBLE"]) {
    assert.ok(codes.includes(code),code);
  }
  assert.ok(codes.every(line=>!line.includes("token=")&&!line.includes("audioUrl")));
});
test("W48 untrusted Yandex-like renderer receives no media observer", async () => {
  const r=await runHost("musicapplication://evil/");
  for(const name of ["media-started-playing","media-paused","audio-state-changed"])
    assert.equal(r.witnessCount(name),0);
  r.emitView("media-started-playing");
  assert.ok(!r.diagnostics.includes("PLAYER_ENGINE_STARTED"));
});
test("W48 media witness attaches once per view across repeated host tick cycles", async () => {
  const r=await runHost("musicapplication://desktop/");
  for(const name of ["media-started-playing","media-paused","audio-state-changed"])
    assert.equal(r.witnessCount(name),1);
});

test("W48 passive Media CDP reports player error and fixed events without sensitive payload",async()=>{
  const debug=new EventEmitter();
  const sent=[];
  let attached=false;
  debug.isAttached=()=>attached;
  debug.attach=version=>{ assert.equal(version,"1.3"); attached=true; };
  debug.detach=()=>{attached=false;};
  debug.sendCommand=async (name,params)=>{ sent.push({name,params}); };
  const r=await runHost("musicapplication://desktop/",{debuggerDriver:debug});
  assert.ok(r.diagnostics.includes("PLAYER_CDP_READY"));
  assert.ok(sent.some(x=>x.name==="Media.enable"));
  const networkEnable=sent.find(x=>x.name==="Network.enable");
  assert.ok(networkEnable);
  assert.deepEqual(JSON.parse(JSON.stringify(networkEnable.params)),{
    maxTotalBufferSize:2*1024*1024,
    maxResourceBufferSize:128*1024,
    maxPostDataSize:0
  });
  debug.emit("message",{}, "Media.playerErrorsRaised",
    {errors:[{message:"TOKEN_SECRET_EXAMPLE",errorCode:"DRM-PRIVATE"}]});
  debug.emit("message",{}, "Media.playerEventsAdded",
    {events:[{value:'{"event":"kPlay"}'},{value:'{"event":"kPause"}'}]});
  debug.emit("message",{}, "Media.playerPropertiesChanged",
    {properties:[{name:"kIsPlaying",value:"true"},{name:"kIsPlaying",value:"false"}]});
  debug.emit("message",{}, "Media.playerMessagesLogged",
    {messages:[{level:"error",message:"PRIVATE_SIGNED_AUDIO_URL"}]});
  for(const code of ["PLAYER_CDP_PIPELINE_ERROR","PLAYER_CDP_EVENT_START",
    "PLAYER_CDP_EVENT_PAUSE","PLAYER_CDP_STATE_PLAYING",
    "PLAYER_CDP_STATE_NOT_PLAYING","PLAYER_CDP_ERROR_MESSAGE"])
    assert.ok(r.diagnostics.includes(code),code);
  const exported=JSON.stringify(r.diagnostics);
  assert.ok(!exported.includes("TOKEN_SECRET_EXAMPLE"));
  assert.ok(!exported.includes("PRIVATE_SIGNED_AUDIO_URL"));
  assert.ok(!exported.includes("DRM-PRIVATE"));
});
test("W48 read-only CDP witness skips a debug session already attached",async()=>{
  const debug=new EventEmitter();
  let attachCalls=0;
  debug.isAttached=()=>true;
  debug.attach=()=>{attachCalls++;};
  debug.sendCommand=async()=>{throw Error("MUST_NOT_SEND");};
  const r=await runHost("musicapplication://desktop/",{debuggerDriver:debug});
  assert.equal(attachCalls,0);
  assert.ok(r.diagnostics.includes("PLAYER_CDP_UNAVAILABLE"));
});

test("W50 CDP tracks only Yandex's real signed audio request after no CELIKOM probe",async()=>{
  const debug=new EventEmitter();
  let attached=false;const commands=[];
  debug.isAttached=()=>attached;
  debug.attach=()=>{attached=true;};
  debug.detach=()=>{attached=false;};
  debug.sendCommand=async cmd=>{commands.push(cmd);};
  const r=await runHost("musicapplication://desktop/",{
    debuggerDriver:debug,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  assert.ok(commands.includes("Media.enable"));
  assert.ok(commands.includes("Network.enable"));
  assert.ok(r.diagnostics.includes("PLAYER_NET_READY"));
  const media="https://api.celikom.example/api/v1/audio/42498653?token="+
    "a".repeat(64)+"&expires=1800000180&sid=7";
  debug.emit("message",{},"Network.requestWillBeSent",{
    requestId:"req1",request:{url:media,method:"GET"},type:"Fetch"
  });
  debug.emit("message",{},"Network.responseReceived",{
    requestId:"req1",response:{status:206,headers:{"Content-Type":"audio/mpeg"}}
  });
  debug.emit("message",{},"Network.loadingFinished",{requestId:"req1"});
  assert.ok(r.diagnostics.some(line=>line.endsWith("|PLAYER_NET_REQUEST|resource_id=42498653")),JSON.stringify({diag:r.diagnostics,network:r.network}));
  assert.ok(r.diagnostics.some(line=>line.endsWith("|PLAYER_NET_GET|resource_id=42498653")));
  assert.ok(r.diagnostics.some(line=>line.endsWith("|PLAYER_NET_FETCH|resource_id=42498653")));
  assert.ok(r.diagnostics.some(line=>line.endsWith("|PLAYER_NET_HTTP_PARTIAL|resource_id=42498653")));
  assert.ok(r.diagnostics.some(line=>line.endsWith("|PLAYER_NET_FINISHED|resource_id=42498653")));
  assert.ok(r.diagnostics.every(x=>!x.includes("token=")&&!x.includes("expires=")
    &&!x.includes("api.celikom.example")&&!x.includes("Content-Type")));
});
test("W50 identifies actual CORS credential and CSP failures without showing request URLs",async()=>{
  const debug=new EventEmitter();let connected=false;
  debug.isAttached=()=>connected;debug.attach=()=>{connected=true;};
  debug.detach=()=>{connected=false;};debug.sendCommand=async()=>{};
  const r=await runHost("musicapplication://desktop/",{
    debuggerDriver:debug,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  const media="https://api.celikom.example/api/v1/audio/85025192?token="+
    "b".repeat(64)+"&expires=1800000180";
  debug.emit("message",{},"Network.requestWillBeSent",{
    requestId:"req2",request:{url:media,method:"GET"},type:"Media"
  });
  debug.emit("message",{},"Network.loadingFailed",{
    requestId:"req2",
    corsErrorStatus:{corsError:"InvalidAllowCredentials",failedParameter:"SECRET"}
  });
  for(const code of ["PLAYER_NET_REQUEST","PLAYER_NET_MEDIA","PLAYER_NET_FAILED",
    "PLAYER_NET_CORS_BLOCKED","PLAYER_NET_CORS_CREDENTIALS"])
    assert.ok(r.diagnostics.some(line=>line.endsWith("|"+code+"|resource_id=85025192")),code+" "+JSON.stringify({diag:r.diagnostics,network:r.network}));
  debug.emit("message",{},"Network.requestWillBeSent",{
    requestId:"req3",request:{url:media,method:"GET"},type:"Fetch"
  });
  debug.emit("message",{},"Network.loadingFailed",{
    requestId:"req3",blockedReason:"csp",errorText:"PASSWORD OR SIGNED URL"
  });
  assert.ok(r.diagnostics.some(line=>line.endsWith("|PLAYER_NET_CSP_BLOCKED|resource_id=85025192")));
  assert.ok(!JSON.stringify(r.diagnostics).includes("SECRET"));
  assert.ok(!JSON.stringify(r.diagnostics).includes("PASSWORD"));
});
test("W50 network observer ignores all foreign, unsigned, unknown and auth URLs",async()=>{
  const debug=new EventEmitter();let connected=false;
  debug.isAttached=()=>connected;debug.attach=()=>{connected=true;};
  debug.detach=()=>{connected=false;};debug.sendCommand=async()=>{};
  const r=await runHost("musicapplication://desktop/",{
    debuggerDriver:debug,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  for(const uri of [
    "https://another.example/api/v1/audio/9?token=secret",
    "https://api.celikom.example/api/v1/auth/login?token=secret",
    "https://api.celikom.example/api/v1/audio/9extra?token=secret",
    "https://evil.example/track.mp3"
  ])debug.emit("message",{},"Network.requestWillBeSent",{
    requestId:uri,request:{url:uri,method:"GET"},type:"Fetch"
  });
  assert.ok(!r.diagnostics.some(x=>x.startsWith("PLAYER_NET_REQUEST")));
  assert.ok(!r.diagnostics.some(x=>x.includes("secret")));
});

function w52Grant(resourceId, trackId="123", seconds=120, sid="7") {
  const expires = Math.floor(Date.now()/1000) + seconds;
  const audioUrl = "https://api.celikom.example/api/v1/audio/" + resourceId +
    "?token=" + "e".repeat(64) + "&expires=" + expires +
    (sid ? "&sid=" + sid : "");
  return { trackId, approved:true, entitled:true, audioUrl,
    expiresAt: expires * 1000, mimeType:"audio/mpeg" };
}
function w54GainGrant(resourceId, gainApplied, trackId="123", gainDb=11.5) {
  const expires = Math.floor(Date.now()/1000) + 120;
  const audioUrl = "https://api.celikom.example/api/v1/audio/" + resourceId +
    "?token=" + "f".repeat(64) + "&expires=" + expires + "&sid=7" +
    (gainApplied ? "&variant=windows_gain_v1" : "");
  return { trackId, approved:true, entitled:true, gainDb, gainApplied, audioUrl,
    expiresAt: expires * 1000, mimeType:"audio/mpeg" };
}
function w52Debugger(body = '{"error":"invalid_audio_token"}') {
  const debug = new EventEmitter(), commands = [];
  let attached = false;
  debug.isAttached = () => attached;
  debug.attach = () => { attached=true; };
  debug.detach = () => { attached=false; };
  debug.sendCommand = async (command, args) => {
    commands.push([command,args]);
    if (command === "Network.getResponseBody") return {body,base64Encoded:false};
    return {};
  };
  return {debug,commands};
}
function w55DomDebugger(sourceUrl) {
  const debug = new EventEmitter(), commands = [];
  let attached = false;
  debug.isAttached = () => attached;
  debug.attach = () => { attached=true; };
  debug.detach = () => { attached=false; };
  debug.sendCommand = async (command, args) => {
    commands.push([command,args]);
    if (command === "DOM.getDocument") return {root:{nodeId:1}};
    if (command === "DOM.pushNodesByBackendIdsToFrontend") return {nodeIds:[77]};
    if (command === "DOM.getAttributes") return {attributes:["src",sourceUrl]};
    return {};
  };
  return {debug,commands};
}
test("W52 compares actual native Media URL to in-memory signed grant, never writes the grant", async () => {
  const grant = w52Grant("139");
  const {debug,commands} = w52Debugger();
  const r = await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}], debuggerDriver:debug,
    grantOverride:grant,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  const requests = [
    ["full", grant.audioUrl, "PLAYER_URL_MATCH"],
    ["missing",grant.audioUrl.split("?")[0], "PLAYER_URL_QUERY_MISSING"],
    ["changed",grant.audioUrl.replace("sid=7","sid=8"),"PLAYER_URL_QUERY_CHANGED"],
    ["unknown",grant.audioUrl.replace("/139?","/89?"),"PLAYER_URL_EXPECTATION_MISSING"]
  ];
  for(const [requestId,url,expected] of requests) {
    debug.emit("message",{},"Network.requestWillBeSent",{
      requestId, request:{url,method:"GET"}, type:"Media"
    });
    const id = requestId === "unknown" ? "89" : "139";
    assert.ok(r.diagnostics.some(x=>x.endsWith("|"+expected+"|resource_id="+id)),
      expected+" "+JSON.stringify(r.diagnostics));
  }
  assert.ok(r.diagnostics.some(x=>x.endsWith("|RESOLVE_REQUEST|track=123")));
  assert.ok(!r.diagnostics.some(x=>x.includes("|PLAYER_NET_REQUEST|track=")));
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
  assert.ok(!JSON.stringify(r.diagnostics).includes("sid=7"));
  assert.ok(!JSON.stringify(r.diagnostics).includes("token="));
  assert.ok(!commands.some(([name])=>name==="Network.getResponseBody"),
    "URL comparison alone must not inspect response bodies");
});
test("W52 categorizes only bounded real native audio 403 JSON responses", async () => {
  for (const [body,classification] of [
    ['{"error":"invalid_audio_token"}',"PLAYER_403_PHP_INVALID_AUDIO_TOKEN"],
    ['{"error":"access_denied"}',"PLAYER_403_PHP_ACCESS_DENIED"],
    ['{"error":"some_unknown_error"}',"PLAYER_403_JSON_UNCLASSIFIED"]
  ]) {
    const grant = w52Grant("139");
    const {debug,commands} = w52Debugger(body);
    const r = await runHost("musicapplication://desktop/",{
      queue:[{requestId:"1",trackId:"123"}], debuggerDriver:debug,
      grantOverride:grant,
      stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
    });
    debug.emit("message",{},"Network.requestWillBeSent",{
      requestId:"native1", request:{url:grant.audioUrl,method:"GET"}, type:"Media"
    });
    debug.emit("message",{},"Network.responseReceived",{
      requestId:"native1",
      response:{status:403,headers:{"Content-Type":"application/json; charset=utf-8","Content-Length":"31"}}
    });
    debug.emit("message",{},"Network.loadingFinished",{requestId:"native1"});
    await new Promise(resolve=>setTimeout(resolve,5));
    assert.ok(r.diagnostics.some(x=>x.endsWith("|"+classification+"|resource_id=139")),
      classification+" "+JSON.stringify(r.diagnostics));
    assert.equal(commands.filter(([name])=>name==="Network.getResponseBody").length,1);
    assert.ok(!JSON.stringify(r.diagnostics).includes(body));
  }
});
test("W52 never reads foreign, successful, HTML, or oversized 403 response bodies",async()=>{
  const grant=w52Grant("139"), {debug,commands}=w52Debugger("PRIVATE_TOKEN_EXAMPLE");
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}], debuggerDriver:debug,
    grantOverride:grant,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  for (const [requestId,url,status,headers] of [
    ["success",grant.audioUrl,206,{"Content-Type":"audio/mpeg"}],
    ["html",grant.audioUrl,403,{"Content-Type":"text/html"}],
    ["oversized",grant.audioUrl,403,{"Content-Type":"application/json","Content-Length":"1000"}],
    ["foreign","https://not-celikom.example/api/v1/audio/139",403,{"Content-Type":"application/json"}]
  ]) {
    debug.emit("message",{},"Network.requestWillBeSent",{
      requestId, request:{url,method:"GET"},type:"Media"
    });
    debug.emit("message",{},"Network.responseReceived",{
      requestId,response:{status,headers}
    });
    debug.emit("message",{},"Network.loadingFinished",{requestId});
  }
  await new Promise(resolve=>setTimeout(resolve,5));
  assert.equal(commands.filter(([name])=>name==="Network.getResponseBody").length,0);
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_403_HTML|resource_id=139")));
  assert.ok(!JSON.stringify(r.diagnostics).includes("PRIVATE_TOKEN_EXAMPLE"));
});
test("W52 expired expected grant is distinguished without leaking signed URL",async()=>{
  const grant=w52Grant("139","123",30), {debug}=w52Debugger();
  let fakeNow=Date.now();
  class FakeDate extends Date {static now(){return fakeNow;}}
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}], debuggerDriver:debug,
    grantOverride:grant,clock:FakeDate,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  fakeNow=grant.expiresAt+1;
  debug.emit("message",{},"Network.requestWillBeSent",{
    requestId:"tooLate", request:{url:grant.audioUrl,method:"GET"},type:"Media"
  });
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_URL_EXPIRED_AT_REQUEST|resource_id=139")));
  debug.emit("message",{},"Network.responseReceived",{
    requestId:"tooLate",response:{status:403,headers:{
      "Content-Type":"application/json","Content-Length":"31"
    }}
  });
  debug.emit("message",{},"Network.loadingFinished",{requestId:"tooLate",encodedDataLength:31});
  await new Promise(resolve=>setTimeout(resolve,8));
  assert.ok(r.diagnostics.some(x=>x.endsWith("|SOURCE_EXPIRED_RECOVERY_DISPATCHED|track=123")));
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
});

test("W53 retains repeated 403 and URL classifications per resource, without leaking URLs",async()=>{
  const grant=w52Grant("139"),{debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}],debuggerDriver:debug,grantOverride:grant,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  for(const [rid,url] of [["native1",grant.audioUrl],["native2",grant.audioUrl]]) {
    debug.emit("message",{},"Network.requestWillBeSent",{
      requestId:rid,request:{url,method:"GET"},type:"Media"
    });
    debug.emit("message",{},"Network.responseReceived",{
      requestId:rid,response:{status:403,headers:{"Content-Type":"text/html"}}
    });
    debug.emit("message",{},"Network.loadingFinished",{requestId:rid});
  }
  assert.equal(r.diagnostics.filter(x=>x.endsWith("|PLAYER_URL_MATCH|resource_id=139")).length,2);
  assert.equal(r.diagnostics.filter(x=>x.endsWith("|PLAYER_403_HTML|resource_id=139")).length,2);
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
});
test("W53 body classifier is bounded by known header size or actual transfer length",async()=>{
  const grant=w52Grant("139"),{debug,commands}=w52Debugger('{"error":"invalid_audio_token"}');
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}],debuggerDriver:debug,grantOverride:grant,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  for(const [rid,bytes] of [["unbounded",undefined],["too-large",40000],["bounded",240]]) {
    debug.emit("message",{},"Network.requestWillBeSent",{
      requestId:rid,request:{url:grant.audioUrl,method:"GET"},type:"Media"
    });
    debug.emit("message",{},"Network.responseReceived",{
      requestId:rid,response:{status:403,headers:{"Content-Type":"application/json"}}
    });
    debug.emit("message",{},"Network.loadingFinished",
      {requestId:rid,...(bytes===undefined?{}:{encodedDataLength:bytes})});
  }
  await new Promise(resolve=>setTimeout(resolve,6));
  assert.equal(commands.filter(([cmd])=>cmd==="Network.getResponseBody").length,1,
    "unknown and oversized JSON must not be requested for body inspection");
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_403_PHP_INVALID_AUDIO_TOKEN|resource_id=139")));
});

test("W53 signed fields are distinguished from harmless order or unrelated query",async()=>{
  const grant=w52Grant("139"), {debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}],debuggerDriver:debug,grantOverride:grant,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  const expected=new URL(grant.audioUrl),token=expected.searchParams.get("token");
  const exp=expected.searchParams.get("expires"),sid=expected.searchParams.get("sid");
  for(const [requestId,url,classification] of [
    ["reordered","https://api.celikom.example/api/v1/audio/139?sid="+sid+
      "&expires="+exp+"&token="+token,"PLAYER_URL_SIGNED_FIELDS_INTACT"],
    ["additional",grant.audioUrl+"&locale=en","PLAYER_URL_SIGNED_FIELDS_INTACT"],
    ["damaged",grant.audioUrl.replace("sid="+sid,"sid="+sid+"?vsid=abc"),
      "PLAYER_URL_QUERY_CHANGED"],
    ["duplicate",grant.audioUrl+"&sid=8","PLAYER_URL_QUERY_CHANGED"]
  ]){
    debug.emit("message",{},"Network.requestWillBeSent",{
      requestId,request:{url,method:"GET"},type:"Media"
    });
    assert.ok(r.diagnostics.some(x=>x.endsWith("|"+classification+"|resource_id=139")),classification);
  }
  assert.ok(!JSON.stringify(r.diagnostics).includes(token));
  assert.ok(!JSON.stringify(r.diagnostics).includes(sid+"?vsid"));
});

test("W66 host sanitizer cannot discard D or other letters, still rejects controls",()=>{
  const sourceRegex = source.match(/value\.length <= 720 && !\/([^\n]+)\/\.test\(value\)/);
  assert.ok(sourceRegex,"host has expected bounded display metadata filter");
  const invalid=new RegExp(sourceRegex[1]);
  for (const safe of ["D","TRITIA","kavabanga Depo kolibri",
      "ABCDFHJLNPRTVXZ 02468", "中文 и русский"]) {
    assert.equal(invalid.test(safe),false,"safe title/artist preserved: "+safe);
  }
  assert.equal(invalid.test("\u0000"),true,"NUL still rejected");
  assert.equal(invalid.test("\n"),true,"line break still rejected");
});

test("W84 passive decoder witness requires current player URL + signed grant + playback", async () => {
  const grant = w52Grant("139");
  const {debug,commands} = w52Debugger();
  const r = await runHost("musicapplication://desktop/",{
    debuggerDriver:debug, grantOverride:grant,
    queue:[{requestId:"1",trackId:"123"}],
    currentTrack:{id:"123",title:"Track",artist:"Artist",durationMs:180000},
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  const evidence = () => r.diagnostics.filter(x =>
    x.endsWith("|PLAYER_DECODER_CELIKOM_SOURCE_MATCHED|track=123"));
  // A signed grant and a successful network GET are not playing evidence.
  debug.emit("message",{},"Network.requestWillBeSent",{
    requestId:"w84-a",request:{url:grant.audioUrl,method:"GET"},type:"Media"
  });
  assert.equal(evidence().length,0);
  // A player using the original Yandex URL cannot be counted as CELIKOM.
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"player-a",properties:[
      {name:"kUrl",value:"https://music.yandex.ru/original"},
      {name:"kIsPlaying",value:"true"}]
  });
  assert.equal(evidence().length,0);
  // A modified or missing HMAC is also not valid evidence.
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"player-a",properties:[
      {name:"kUrl",value:grant.audioUrl.replace("sid=7","sid=8")},
      {name:"kIsPlaying",value:"true"}]
  });
  assert.equal(evidence().length,0);
  // Exact signed current media player URL + IsPlaying is corroborating
  // source evidence, but not proof speakers are audible.
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"player-a",properties:[{name:"kUrl",value:grant.audioUrl}]
  });
  assert.equal(evidence().length,1);
  assert.ok(r.evaluated.some(s=>s.includes("__celikomBridgeNativeConfirmedCurrentSource?.") &&
    s.includes("123")),
    "W96 only verified current decoder may suppress redundant scheduled retry");
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"player-a",properties:[{name:"kIsPlaying",value:"true"}]
  });
  assert.equal(evidence().length,1, "identical event cannot spam diagnostics");
  debug.emit("message",{},"Media.playerErrorsRaised",{
    playerId:"player-a",errors:[{message:"secret signed url"}]
  });
  assert.ok(r.diagnostics.some(x =>
    x.endsWith("|PLAYER_DECODER_CELIKOM_PIPELINE_ERROR|track=123")),
    "only a known current CELIKOM decoder may get a source-specific pipeline error");
  debug.emit("message",{},"Media.playerDestroyed",{playerId:"player-a"});
  assert.equal(evidence().length,1);
  const dumped=JSON.stringify(r.diagnostics);
  assert.ok(!dumped.includes(grant.audioUrl));
  assert.ok(!dumped.includes("token="));
  assert.ok(!dumped.includes("sid=7"));
  assert.ok(commands.every(([name])=>name!=="Media.getResponseBody" && name!=="Runtime.evaluate"));
});

test("W133 verified playback heartbeat downgrades immediately when current decoder leaves CELIKOM", async () => {
  let clockNow = Date.now();
  class FakeDate extends Date {
    constructor(...args) { super(...(args.length ? args : [clockNow])); }
    static now() { return clockNow; }
  }
  const grant = w52Grant("139", "123");
  const {debug} = w52Debugger();
  const r = await runHost("musicapplication://desktop/", {
    debuggerDriver:debug,
    grantOverride:grant,
    queue:[{requestId:"1",trackId:"123"}],
    currentTrack:{id:"123",title:"Track",artist:"Artist",durationMs:180000},
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"},
    clock:FakeDate
  });
  const heartbeatStatuses = () => r.network
    .filter(request => request.path === "/v1/heartbeat")
    .map(request => JSON.parse(request.body).status);

  // Only a current signed URL + kIsPlaying can produce the green heartbeat.
  debug.emit("message",{}, "Media.playerPropertiesChanged", {
    playerId:"current-source",
    properties:[
      {name:"kUrl",value:grant.audioUrl},
      {name:"kIsPlaying",value:"true"}
    ]
  });
  clockNow += 2600;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,50));
  assert.ok(heartbeatStatuses().includes("NATIVE_SOURCE_VERIFIED"),
    "the current signed decoder first becomes verified");

  const beforeSourceLeft = heartbeatStatuses().length;
  debug.emit("message",{}, "Media.playerPropertiesChanged", {
    playerId:"current-source",
    properties:[{name:"kUrl",value:"https://official.yandex.example/original"}]
  });
  await new Promise(resolve=>setTimeout(resolve,50));
  const afterSourceLeft = heartbeatStatuses().slice(beforeSourceLeft);
  assert.ok(afterSourceLeft.includes("NATIVE_MAPPING_ACCEPTED"),
    "source-left immediately clears the green status without waiting for the 2.2s sampler");
  assert.equal(afterSourceLeft.at(-1),"NATIVE_MAPPING_ACCEPTED");

  // If the exact signed source becomes current again, the next native sample
  // must be able to restore green; the immediate downgrade cannot stick.
  debug.emit("message",{}, "Media.playerPropertiesChanged", {
    playerId:"current-source",
    properties:[{name:"kUrl",value:grant.audioUrl},{name:"kIsPlaying",value:"true"}]
  });
  clockNow += 2600;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,50));
  assert.equal(heartbeatStatuses().at(-1),"NATIVE_SOURCE_VERIFIED");

  assert.ok(!JSON.stringify(r.network).includes(grant.audioUrl),
    "the immediate heartbeat never contains a signed media URL");
});

test("W134 every current-decoder proof invalidation immediately downgrades the verified heartbeat", async t => {
  const scenarios = [
    ["pause", ({debug}) => debug.emit("message",{}, "Media.playerPropertiesChanged", {
      playerId:"current-source",properties:[{name:"kIsPlaying",value:"false"}]
    })],
    ["player destroyed", ({debug}) => debug.emit("message",{}, "Media.playerDestroyed", {
      playerId:"current-source"
    })],
    ["decoder pipeline error", ({debug}) => debug.emit("message",{}, "Media.playerErrorsRaised", {
      playerId:"current-source",errors:[{level:"error"}]
    })],
    ["CDP observer detached", ({debug}) => debug.emit("detach")]
  ];

  for (const [name,invalidate] of scenarios) await t.test(name, async () => {
    let clockNow = Date.now();
    class FakeDate extends Date {
      constructor(...args) { super(...(args.length ? args : [clockNow])); }
      static now() { return clockNow; }
    }
    const grant = w52Grant("139","123");
    const {debug} = w52Debugger();
    const r = await runHost("musicapplication://desktop/", {
      debuggerDriver:debug,
      grantOverride:grant,
      queue:[{requestId:"1",trackId:"123"}],
      currentTrack:{id:"123",title:"Track",artist:"Artist",durationMs:180000},
      rendererStatus:"NATIVE_MAPPING_ACCEPTED",
      stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"},
      clock:FakeDate
    });
    const statuses = () => r.network.filter(x => x.path === "/v1/heartbeat")
      .map(x => JSON.parse(x.body).status);

    debug.emit("message",{}, "Media.playerPropertiesChanged", {
      playerId:"current-source",
      properties:[
        {name:"kUrl",value:grant.audioUrl},
        {name:"kIsPlaying",value:"true"}
      ]
    });
    clockNow += 2600;
    r.pulse();
    await new Promise(resolve=>setTimeout(resolve,50));
    assert.equal(statuses().at(-1),"NATIVE_SOURCE_VERIFIED",
      "scenario must start from a genuinely verified current decoder");

    const before = statuses().length;
    invalidate({debug});
    await new Promise(resolve=>setTimeout(resolve,50));
    const transition = statuses().slice(before);
    assert.ok(transition.includes("NATIVE_MAPPING_ACCEPTED"),
      "proof invalidation must immediately remove the green status");
    assert.equal(transition.at(-1),"NATIVE_MAPPING_ACCEPTED");
    assert.ok(!JSON.stringify(r.network).includes(grant.audioUrl),
      "heartbeat payloads must never contain the signed media URL");
    assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl),
      "diagnostics must never contain the signed media URL");
  });
});

test("W166 direct src on the exact Media player plus its own kPlay event verifies CELIKOM without kUrl",async()=>{
  let clockNow=Date.now();
  class ControlledDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const grant=w52Grant("139","123");
  const {debug,commands}=w55DomDebugger(grant.audioUrl);
  const r=await runHost("musicapplication://desktop/",{
    debuggerDriver:debug,grantOverride:grant,
    queue:[{requestId:"1",trackId:"123"}],
    currentTrack:{id:"123",title:"Track",artist:"Artist",durationMs:180000,
      playbackState:"PLAYING"},
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"},
    clock:ControlledDate
  });
  debug.emit("message",{}, "Media.playerCreated",{
    player:{playerId:"dom-current",domNodeId:101}
  });
  await new Promise(resolve=>setTimeout(resolve,15));
  debug.emit("message",{}, "Media.playerEventsAdded",{
    playerId:"dom-current",events:[{value:'{"event":"kPlay"}'}]
  });
  clockNow+=2600;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,60));
  const statuses=()=>r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}").status);
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_DOM_MEDIA_NODE_SEEN")));
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_DOM_SOURCE_ATTRIBUTE_SEEN")));
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_DOM_SOURCE_CELIKOM_MATCHED|track=123")));
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_DECODER_CELIKOM_SOURCE_MATCHED|track=123")));
  assert.equal(statuses().at(-1),"NATIVE_SOURCE_VERIFIED");
  assert.ok(commands.some(([name])=>name==="DOM.getDocument"));
  assert.ok(commands.some(([name])=>name==="DOM.pushNodesByBackendIdsToFrontend"));
  assert.ok(commands.some(([name])=>name==="DOM.getAttributes"));
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
  assert.ok(!JSON.stringify(r.network).includes(grant.audioUrl));

  debug.emit("message",{}, "DOM.attributeModified",{
    nodeId:77,name:"src",value:"https://music.yandex.example/original"
  });
  await new Promise(resolve=>setTimeout(resolve,60));
  assert.equal(statuses().at(-1),"NATIVE_MAPPING_ACCEPTED",
    "changing the exact Media element away from the signed CELIKOM source removes green immediately");
  assert.ok(r.evaluated.some(x=>x.includes("__celikomBridgeNativeRecoverSourceLeft?.(\"123\")")));
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
});

test("W166 blob Media src and a matching network prefetch never become decoder proof",async()=>{
  const grant=w52Grant("139","123");
  const {debug}=w55DomDebugger("blob:https://music.yandex.example/opaque-media");
  const r=await runHost("musicapplication://desktop/",{
    debuggerDriver:debug,grantOverride:grant,
    queue:[{requestId:"1",trackId:"123"}],
    currentTrack:{id:"123",title:"Track",artist:"Artist",durationMs:180000,
      playbackState:"PLAYING"},
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  debug.emit("message",{}, "Media.playerCreated",{
    player:{playerId:"dom-blob",domNodeId:102}
  });
  await new Promise(resolve=>setTimeout(resolve,15));
  debug.emit("message",{}, "Media.playerEventsAdded",{
    playerId:"dom-blob",events:[{value:'{"event":"kPlay"}'}]
  });
  debug.emit("message",{}, "Network.requestWillBeSent",{
    requestId:"prefetch",request:{url:grant.audioUrl,method:"GET"},type:"Media"
  });
  await new Promise(resolve=>setTimeout(resolve,35));
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,60));
  const statuses=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}").status);
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_DOM_SOURCE_BLOB_SEEN")));
  assert.ok(!r.diagnostics.some(x=>x.endsWith("|PLAYER_DOM_SOURCE_CELIKOM_MATCHED|track=123")));
  assert.notEqual(statuses.at(-1),"NATIVE_SOURCE_VERIFIED",
    "blob MediaSource and a separate network prefetch are not exact source proof");
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
  assert.ok(!JSON.stringify(r.network).includes(grant.audioUrl));
});

test("W130 diagnostics distinguish CDP player properties from kUrl visibility without exporting URL", async () => {
  const {debug} = w52Debugger();
  const r = await runHost("musicapplication://desktop/", {
    debuggerDriver:debug,
    queue:[],
    currentTrack:null,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  const seen = code => r.diagnostics.some(x => x.includes("|" + code));
  debug.emit("message",{}, "Media.playerPropertiesChanged", {
    playerId:"player-properties-only",
    properties:[{name:"kIsPlaying",value:"true"}]
  });
  assert.ok(seen("PLAYER_CDP_PROPERTIES_SEEN"),
    "the host records that CDP player properties are available");
  assert.ok(!seen("PLAYER_CDP_URL_PROPERTY_SEEN"),
    "properties without kUrl do not imply decoder URL visibility");
  const privateUrl = "https://media.celikom.example/private/audio?token=secret&sid=hidden";
  debug.emit("message",{}, "Media.playerPropertiesChanged", {
    playerId:"player-url-property",
    properties:[{name:"kUrl",value:privateUrl}]
  });
  assert.ok(seen("PLAYER_CDP_URL_PROPERTY_SEEN"),
    "the host records kUrl field visibility without relying on a successful match");
  assert.ok(!JSON.stringify(r.diagnostics).includes(privateUrl));
  assert.ok(!JSON.stringify(r.diagnostics).includes("token=secret"));
  assert.ok(!JSON.stringify(r.diagnostics).includes("sid=hidden"));
});

test("W127 current decoder proof is reconciled when queue identity arrives after CDP properties", async () => {
  let clockNow = Date.now();
  class FakeDate extends Date {
    constructor(...args) { super(...(args.length ? args : [clockNow])); }
    static now() { return clockNow; }
  }
  const grant = w52Grant("139", "123");
  const {debug} = w52Debugger();
  const currentTrack = {id:null,title:"",artist:"",durationMs:180000};
  const r = await runHost("musicapplication://desktop/", {
    debuggerDriver:debug, grantOverride:grant,
    queue:[{requestId:"1",trackId:"123"}],
    currentTrack,
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"},
    clock:FakeDate
  });
  const evidence = () => r.diagnostics.filter(x =>
    x.endsWith("|PLAYER_DECODER_CELIKOM_SOURCE_MATCHED|track=123"));
  // The decoder event can precede Yandex's current queue identity. It must
  // not be attributed to a previous/unknown track at this point.
  debug.emit("message",{}, "Media.playerPropertiesChanged", {
    playerId:"player-race",
    properties:[
      {name:"kUrl",value:grant.audioUrl},
      {name:"kIsPlaying",value:"true"}
    ]
  });
  assert.equal(evidence().length,0,
    "a signed current decoder URL without matching current queue identity is not yet attributed");
  currentTrack.id = "123";
  currentTrack.title = "Track";
  currentTrack.artist = "Artist";
  // The native host samples current queue identity on its established 2.2s
  // status cadence. Reconciliation must recover the already-observed decoder.
  clockNow += 2600;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,50));
  assert.equal(evidence().length,1,
    "the retained exact signed decoder witness is reconciled when the current track becomes known");
  assert.ok(r.evaluated.some(s=>s.includes("__celikomBridgeNativeConfirmedCurrentSource?.") &&
    s.includes("123")),
    "the delayed proof also cancels only a still-pending redundant source recovery");
  assert.ok(r.network.some(x=>x.path==="/v1/heartbeat" &&
    x.body?.includes('"status":"NATIVE_SOURCE_VERIFIED"')),
    "the exact current track receives the verified-only heartbeat");
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl),
    "signed source URLs remain excluded from diagnostics");
});

test("W99 only a verified playing CELIKOM decoder source loss requests bounded recovery",async()=>{
  const grant=w52Grant("139","123");
  const {debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}],
    debuggerDriver:debug,grantOverride:grant,
    currentTrack:{id:"123",title:"Big City synthetic",artist:"Artist",durationMs:190000},
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"source-left",properties:[
      {name:"kUrl",value:grant.audioUrl},
      {name:"kIsPlaying",value:"true"}
    ]
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"source-left",properties:[
      {name:"kUrl",value:"https://official.yandex.example/stream"}
    ]
  });
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_CURRENT_SOURCE_LEFT_CELIKOM|track=123")));
  assert.ok(r.evaluated.some(x=>x.includes('__celikomBridgeNativeRecoverSourceLeft?.("123")')),
    "only a formerly verified current CELIKOM source loss requests renderer recovery");
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
});

test("W99 paused decoder source loss does not request recovery",async()=>{
  const grant=w52Grant("139","123");
  const {debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}],
    debuggerDriver:debug,grantOverride:grant,
    currentTrack:{id:"123",title:"Big City synthetic",artist:"Artist",durationMs:190000},
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"paused-left",properties:[
      {name:"kUrl",value:grant.audioUrl},
      {name:"kIsPlaying",value:"true"}
    ]
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"paused-left",properties:[
      {name:"kUrl",value:"https://official.yandex.example/stream"},
      {name:"kIsPlaying",value:"false"}
    ]
  });
  assert.ok(!r.evaluated.some(x=>x.includes("__celikomBridgeNativeRecoverSourceLeft")),
    "paused decoder loss never triggers an automatic source reload");
});

test("W99 volume witness is independent of CDP property array order",async()=>{
  const grant=w52Grant("139","123");
  const {debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}],
    debuggerDriver:debug,grantOverride:grant,
    currentTrack:{id:"123",title:"Big City synthetic",artist:"Artist",durationMs:190000},
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"current-order",properties:[
      {name:"kVolume",value:"1.0"},
      {name:"kIsPlaying",value:"true"},
      {name:"kUrl",value:grant.audioUrl}
    ]
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"current-order",properties:[{name:"kVolume",value:"0.5"}]
  });
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_CURRENT_NATIVE_VOLUME_DROP|track=123")),
    "the first volume baseline must be captured even when kVolume arrives first");
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
});
test("W92 passive same-current decoder source and volume change witness",async()=>{
  const grant=w52Grant("139","123");
  const {debug,commands}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    debuggerDriver:debug,grantOverride:grant,
    queue:[{requestId:"1",trackId:"123"}],
    currentTrack:{id:"123",title:"Big City synthetic",artist:"Artist",durationMs:190000},
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"current-a",properties:[
      {name:"kUrl",value:grant.audioUrl},{name:"kIsPlaying",value:"true"},
      {name:"kVolume",value:"1.0"}]
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"current-a",properties:[{name:"kVolume",value:"0.5"}]
  });
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_CURRENT_NATIVE_VOLUME_DROP|track=123")));
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"current-a",properties:[{name:"kUrl",value:"https://music.yandex.ru/original"}]
  });
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_CURRENT_SOURCE_LEFT_CELIKOM|track=123")));
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
  assert.ok(commands.every(([name])=>name!=="Runtime.evaluate"&&name!=="Media.getResponseBody"),
    "passive observations cannot control native Yandex playback");
});

test("W92 avoids prefetched and paused volume false positives and sleep stalls",async()=>{
  let now=Date.now();
  class SampleClock extends Date { static now(){return now;} }
  const grant=w52Grant("139","123");
  const {debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    debuggerDriver:debug,grantOverride:grant,clock:SampleClock,
    queue:[{requestId:"1",trackId:"123"}],
    currentTrack:{id:"999",title:"Other",artist:"Artist",durationMs:190000},
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"foreign",properties:[{name:"kUrl",value:grant.audioUrl},
      {name:"kIsPlaying",value:"true"},{name:"kVolume",value:"1"}]
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"foreign",properties:[{name:"kVolume",value:"0.1"}]
  });
  assert.ok(!r.diagnostics.some(x=>x.includes("PLAYER_CURRENT_NATIVE_VOLUME_DROP")));
  now+=6000;
  r.pulse();
  assert.ok(r.diagnostics.some(x=>x.includes("NATIVE_ELECTRON_EVENT_LOOP_STALL")));
  const before=r.diagnostics.filter(x=>x.includes("NATIVE_ELECTRON_EVENT_LOOP_STALL")).length;
  now+=7200000; // PC sleep should not look like an event-loop stall
  r.pulse();
  assert.equal(r.diagnostics.filter(x=>x.includes("NATIVE_ELECTRON_EVENT_LOOP_STALL")).length,before);
});

test("W84 prefetched player for a different Yandex track is NOT counted as current", async () => {
  const grant = w52Grant("139","123");
  const {debug} = w52Debugger();
  const r = await runHost("musicapplication://desktop/",{
    debuggerDriver:debug,grantOverride:grant,
    queue:[{requestId:"1",trackId:"123"}],
    currentTrack:{id:"999",title:"Other",artist:"Other",durationMs:120000},
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"player-b",properties:[
      {name:"kUrl",value:grant.audioUrl},
      {name:"kIsPlaying",value:"true"}]
  });
  assert.ok(!r.diagnostics.some(x => x.includes("PLAYER_DECODER_CELIKOM_SOURCE_MATCHED")),
    "prefetched next track must never be shown as current source");
  debug.emit("message",{},"Media.playerErrorsRaised",{
    playerId:"player-b",errors:[{message:"unrelated stream error"}]
  });
  assert.ok(!r.diagnostics.some(x => x.includes("PLAYER_DECODER_CELIKOM_PIPELINE_ERROR")),
    "unrelated original or prefetched track failures must not blame CELIKOM");
});


test("W89 missing current CELIKOM Media GET causes one bounded native refresh, never a retry storm",async()=>{
  let instant=Date.now();
  class TestClock extends Date { static now(){return instant;} }
  const grant=w52Grant("139","123");
  const {debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    debuggerDriver:debug,grantOverride:grant,clock:TestClock,
    queue:[{requestId:"1",trackId:"123"}],
    currentTrack:{id:"123",title:"Current",artist:"Artist",durationMs:140000},
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  assert.ok(r.diagnostics.includes("PLAYER_NET_READY"));
  const count=()=>r.evaluated.filter(s=>s.includes("__celikomBridgeNativeRefreshUnfetched?.")).length;
  assert.equal(count(),0,"do not refresh while native source is still initially loading");
  instant+=5000;
  r.pulse(); await new Promise(resolve=>setTimeout(resolve,45));
  assert.equal(count(),1,"current song mapped but never fetched must get one bounded recovery");
  assert.ok(r.diagnostics.some(x=>x.endsWith("|PLAYER_CURRENT_SOURCE_UNFETCHED_RECOVERY|track=123")));
  instant+=5000;
  r.pulse(); await new Promise(resolve=>setTimeout(resolve,45));
  assert.equal(count(),1,"no unbounded reload loop for a current song");
  assert.ok(!r.evaluated.some(js=>js.includes("window.play(")||js.includes("window.pause(")),
    "host must not control Yandex play/pause/queue");
});

test("W89 signed Media GET 206 suppresses fallback refresh but does NOT verify sound",async()=>{
  let instant=Date.now();
  class TestClock extends Date { static now(){return instant;} }
  const grant=w52Grant("139","123");
  const {debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    debuggerDriver:debug,grantOverride:grant,clock:TestClock,
    queue:[{requestId:"1",trackId:"123"}],
    currentTrack:{id:"123",title:"Current",artist:"Artist",durationMs:140000},
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  debug.emit("message",{},"Network.requestWillBeSent",{
    requestId:"media-a",request:{url:grant.audioUrl,method:"GET"},type:"Media"
  });
  debug.emit("message",{},"Network.responseReceived",{
    requestId:"media-a",response:{status:206}
  });
  instant+=5000;
  r.pulse(); await new Promise(resolve=>setTimeout(resolve,45));
  assert.ok(!r.evaluated.some(js=>js.includes("__celikomBridgeNativeRefreshUnfetched?.")),
    "media already fetched, avoid unnecessary player reload and audio pops");
  const beat=r.network.filter(x=>x.path==="/v1/heartbeat").at(-1);
  assert.equal(JSON.parse(beat.body).status,"NATIVE_MAPPING_ACCEPTED",
    "a prefetch HTTP 206 must not produce green verified status");

  // A matching current decoder URL plus kIsPlaying is stronger than 206.
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"player-current",properties:[
      {name:"kUrl",value:grant.audioUrl},
      {name:"kIsPlaying",value:"true"}]
  });
  instant+=3000;
  r.pulse(); await new Promise(resolve=>setTimeout(resolve,45));
  assert.equal(JSON.parse(r.network.filter(x=>x.path==="/v1/heartbeat").at(-1).body).status,
    "NATIVE_SOURCE_VERIFIED","green allowed only after actual current decoder source evidence");
});

test("W141 only the audible webContents may report the current track",async()=>{
  const r=await runHost("musicapplication://desktop/",{
    currentTrack:{
      id:"123",title:"Зима",artist:"CENTR",
      durationMs:180000,playbackState:"PLAYING"
    },
    secondaryTrack:{
      id:"456",title:"Ты",artist:"13 карат",
      durationMs:190000,playbackState:"PLAYING"
    }
  });
  const beats=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}"));
  assert.ok(beats.length>0,"the audible player must publish a heartbeat");
  assert.ok(beats.every(x=>x.trackId==="456" && x.title==="Ты"),
    "the stale hidden Yandex player must never overwrite the audible one");
  assert.ok(beats.every(x=>x.source==="UNKNOWN"),
    "current metadata without a decoder witness cannot claim replacement");
});

test("W141 unchanged current song refreshes its heartbeat before UI lease expiry",async()=>{
  let now=Date.now();
  class ControlledDate extends Date {static now(){return now;}}
  const r=await runHost("musicapplication://desktop/",{
    clock:ControlledDate,
    currentTrack:{
      id:"456",title:"Вечно молодой",artist:"Смысловые Галлюцинации",
      durationMs:210000,playbackState:"PAUSED"
    }
  });
  const before=r.network.filter(x=>x.path==="/v1/heartbeat");
  assert.equal(before.length,1);
  now+=4800;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,50));
  const after=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}"));
  assert.ok(after.length>before.length);
  assert.ok(after.every(x=>x.playbackState==="PAUSED" &&
    x.source==="UNKNOWN" && x.instanceId && x.sequence>0));
  assert.ok(after[1].sequence>after[0].sequence,
    "renewal is ordered without changing Yandex state or playback");
});


test("W144 native audible property confirms currently PLAYING Yandex even before event", async()=>{
  const r=await runHost("musicapplication://desktop/",{
    currentTrack:{id:"456",title:"Вечно молодой",artist:"Смысловые Галлюцинации",
      durationMs:210000,playbackState:"PLAYING"},
    rendererStatus:"NATIVE_CONNECTED",
    primaryAudible:true
  });
  const beat=r.network.filter(x=>x.path==="/v1/heartbeat").at(-1);
  assert.ok(beat,"current player publishes a heartbeat");
  const state=JSON.parse(beat.body);
  assert.equal(state.trackId,"456");
  assert.equal(state.playbackState,"PLAYING",
    "Electron native audible property is sufficient even before audio-state-changed");
  assert.equal(state.source,"UNKNOWN",
    "audible native player alone does not falsely prove CELIKOM replacement");
});


test("W147 current native silence overrides a stale audio-state-changed true event", async()=>{
  let now=Date.now();
  class Clock extends Date { static now(){return now;} }
  const r=await runHost("musicapplication://desktop/",{
    currentTrack:{id:"456",title:"Вечно молодой",artist:"Смысловые Галлюцинации",
      playbackState:"PLAYING",durationMs:210000},
    rendererStatus:"NATIVE_CONNECTED",primaryAudible:false,clock:Clock
  });
  // Emulate a delayed event from the previous playing state. The synchronous
  // native WebContents property already reports silence, so do not revive
  // PLAYING and do not ever claim CELIKOM as the current audio source.
  r.emitView("audio-state-changed",true);
  // Trigger the next current-song heartbeat sample with no player commands.
  now+=4800;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,35));
  const beats=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body));
  assert.ok(beats.length>=2,
    "the stale event is checked again on a fresh periodic heartbeat");
  assert.ok(beats.every(x=>x.playbackState!=="PLAYING"),
    "native silence cannot be overridden by a stale audio event");
  assert.ok(beats.every(x=>x.source==="UNKNOWN"),
    "silence or media event never proves a CELIKOM decoder");
});

test("W151 current queue change in the same audible renderer publishes only the new track", async()=>{
  let now=Date.now();
  class Clock extends Date { static now(){return now;} }
  const currentTrack={
    id:"123",title:"Зима",artist:"CENTR",durationMs:180000,
    playbackState:"PLAYING"
  };
  const r=await runHost("musicapplication://desktop/",{
    currentTrack,primaryAudible:true,clock:Clock,rendererStatus:"NATIVE_CONNECTED"
  });
  const before=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}"));
  assert.ok(before.length>=1);
  assert.equal(before.at(-1).trackId,"123");
  currentTrack.id="456";
  currentTrack.title="Вечно молодой";
  currentTrack.artist="Смысловые Галлюцинации";
  currentTrack.durationMs=210000;
  now+=2400;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,50));
  const after=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}"));
  assert.ok(after.length>before.length);
  assert.equal(after.at(-1).trackId,"456");
  assert.equal(after.at(-1).title,"Вечно молодой");
  assert.equal(after.at(-1).artist,"Смысловые Галлюцинации");
  assert.equal(after.at(-1).source,"UNKNOWN",
    "previous track's source proof must not transfer to the new queue entity");
  assert.equal(after.at(-1).playbackState,"PLAYING");
  assert.ok(after.at(-1).sequence>before.at(-1).sequence);
});

test("W151 a republished companion capability immediately rebinds an already-playing Yandex player", async()=>{
  let now=Date.now();
  class Clock extends Date { static now(){return now;} }
  const tokenFileStats={mtimeMs:1,ctimeMs:1,size:64};
  const currentTrack={
    id:"789",title:"Триагрутрика",artist:"Триагрутрика",
    durationMs:210000,playbackState:"PLAYING"
  };
  const r=await runHost("musicapplication://desktop/",{
    currentTrack,primaryAudible:true,clock:Clock,tokenFileStats,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  const before=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}"));
  assert.ok(before.length>=1);
  assert.equal(before.at(-1).trackId,"789");
  tokenFileStats.mtimeMs+=1;
  tokenFileStats.ctimeMs+=1;
  now+=1200;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,50));
  const after=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}"));
  assert.ok(after.length>before.length,
    "a new capability-file generation forces a current-player heartbeat");
  assert.equal(after.at(-1).trackId,"789");
  assert.equal(after.at(-1).playbackState,"PLAYING");
  assert.ok(after.at(-1).sequence>before.at(-1).sequence);
});

test("W151 re-enabling the bridge immediately reconciles an already-playing current player", async()=>{
  let now=Date.now();
  class Clock extends Date { static now(){return now;} }
  const state={enabled:false,signedIn:true,apiOrigin:"https://api.celikom.example"};
  const currentTrack={
    id:"456",title:"Вечно молодой",artist:"Смысловые Галлюцинации",
    durationMs:210000,playbackState:"PLAYING"
  };
  const r=await runHost("musicapplication://desktop/",{
    currentTrack,primaryAudible:true,clock:Clock,stateOverride:state
  });
  const before=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}"));
  state.enabled=true;
  now+=350;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,50));
  const after=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}"));
  assert.ok(after.length>before.length,
    "an OFF-to-ON state transition bypasses the normal heartbeat delay");
  assert.equal(after.at(-1).trackId,"456");
  assert.equal(after.at(-1).playbackState,"PLAYING");
});

test("W152 host preserves a source only while the exact current decoder is still playing",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const grant=w52Grant("139","123");
  const {debug}=w52Debugger();
  const state={enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example",
    networkRecoveryPending:true};
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}],debuggerDriver:debug,
    grantOverride:grant,rendererStatus:"NATIVE_MAPPING_ACCEPTED",
    currentTrack:{id:"123",title:"Ты",artist:"13 карат",durationMs:190000,
      playbackState:"PLAYING"},
    stateOverride:state,clock:FakeDate
  });
  debug.emit("message",{}, "Media.playerPropertiesChanged",{
    playerId:"w152-current-decoder",
    properties:[{name:"kUrl",value:grant.audioUrl},{name:"kIsPlaying",value:"true"}]
  });
  clockNow+=2600;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,60));
  const stateDelivery=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(stateDelivery.includes('"preserveCurrentSource":true'),
    "only CDP current signed URL + playing proof may preserve the current source");
  assert.ok(stateDelivery.includes('"preserveCurrentTrackId":"123"'));
  state.networkRecoveryPending=false;
  clockNow+=350; // let the native state poll leave its 300ms coalescing window
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,60));
  const settledDelivery=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(settledDelivery.includes('"networkRecoveryPending":false'));
  assert.ok(!settledDelivery.includes('"preserveCurrentSource":true'));
});

test("W157 same-origin VPN recovery holds an already-mapped current track when Yandex hides kUrl",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const state={enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example",
    networkRecoveryPending:false};
  const r=await runHost("musicapplication://desktop/",{
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",
    currentTrack:{id:"123",title:"Ты",artist:"13 карат",durationMs:190000,
      playbackState:"PLAYING"},
    stateOverride:state,clock:FakeDate
  });
  await new Promise(resolve=>setTimeout(resolve,40));

  state.enabled=false;
  state.networkRecoveryPending=true;
  clockNow+=350;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,45));

  state.enabled=true;
  clockNow+=350;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,45));
  const resumed=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(resumed.includes('"networkRecoveryPending":true'));
  assert.ok(resumed.includes('"preserveCurrentSource":true'),
    "the previously mapped same track is held even when this Yandex build hides kUrl");
  assert.ok(resumed.includes('"preserveCurrentTrackId":"123"'));
  assert.ok(!r.diagnostics.includes("PLAYER_CDP_URL_PROPERTY_SEEN"),
    "no exact CDP kUrl property was supplied in this test");
  const heartbeats=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}"));
  assert.ok(heartbeats.length>0);
  assert.ok(heartbeats.every(x=>x.source==="UNKNOWN"),
    "a mapped-track continuity hint must never become verified replacement source");
});

test("W158 same-track 144530503 retains no-kUrl source despite lagging host status and acknowledges only delivered VPN epoch",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const state={enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example",
    networkRecoveryPending:false,recoveryEpoch:0};
  const track={id:"144530503",title:"Ау",artist:"10AGE",durationMs:190000,
    playbackState:"PLAYING"};
  const r=await runHost("musicapplication://desktop/",{
    rendererStatus:"NATIVE_CONNECTED",mappedCurrentTrackId:"144530503",
    currentTrack:track,stateOverride:state,clock:FakeDate
  });
  // The status pulse may still say connected after a real mapped current track.
  state.enabled=false;state.networkRecoveryPending=true;state.recoveryEpoch=9;
  clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
  state.enabled=true;clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
  const resumed=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(resumed.includes('"preserveCurrentSource":true'),
    "current renderer mapping witness must retain the same track despite lagging host status");
  assert.ok(resumed.includes('"preserveCurrentTrackId":"144530503"'));
  const beats=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}"));
  assert.ok(beats.some(x=>x.recoveryEpoch===9 && x.trackId==="144530503"),
    "only a post-renderer enabled heartbeat echoes the correct route acknowledgement");
  assert.ok(beats.every(x=>x.source==="UNKNOWN"),
    "no-kUrl mapping witness must never be promoted to decoder proof");
  state.networkRecoveryPending=false;clockNow+=350;r.pulse();
  await new Promise(resolve=>setTimeout(resolve,45));
  const ended=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(ended.includes('"networkRecoveryPending":false'));
});

test("W157 no-kUrl VPN hold rejects Next to a different current track",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const state={enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example",
    networkRecoveryPending:false};
  const currentTrack={id:"123",title:"Ты",artist:"13 карат",durationMs:190000,
    playbackState:"PLAYING"};
  const r=await runHost("musicapplication://desktop/",{
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",currentTrack,stateOverride:state,
    primaryAudible:true,clock:FakeDate
  });
  state.enabled=false;state.networkRecoveryPending=true;
  clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
  currentTrack.id="456";
  clockNow+=350;state.enabled=true;r.pulse();
  await new Promise(resolve=>setTimeout(resolve,45));
  const resumed=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(resumed.includes('"preserveCurrentSource":false'),
    "the old mapped track ID must not hold a newly selected Next track");
  assert.ok(resumed.includes('"preserveCurrentTrackId":""'));
});

test("W198 native host forwards an approval revalidation ticket only to the selected playback view",async()=>{
  const state={enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example",
    networkRecoveryPending:false,currentTrackRevalidationId:"123",
    currentTrackRevalidationEpoch:7};
  const currentTrack={id:"123",title:"Трек",artist:"Тест",durationMs:190000,
    playbackState:"PLAYING"};
  const r=await runHost("musicapplication://desktop/",{
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",currentTrack,stateOverride:state,
    primaryAudible:true
  });
  await new Promise(resolve=>setTimeout(resolve,40));
  r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
  r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
  const delivered=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState("));
  assert.ok(delivered.some(x=>x.includes('"currentTrackRevalidationId":"123"') &&
    x.includes('"currentTrackRevalidationEpoch":7')),
    "the selected playback renderer receives the validated exact-track ticket");
});

test("W198 VPN Next recaptures the new current track only with its own mapping witness",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const state={enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example",
    networkRecoveryPending:false};
  const currentTrack={id:"123",title:"Старая",artist:"Тест",durationMs:190000,
    playbackState:"PLAYING"};
  const r=await runHost("musicapplication://desktop/",{
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",mappedCurrentTrackId:"456",
    currentTrack,stateOverride:state,primaryAudible:true,clock:FakeDate
  });
  await new Promise(resolve=>setTimeout(resolve,40));

  state.enabled=false;state.networkRecoveryPending=true;
  clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
  currentTrack.id="456";
  state.enabled=true;
  clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));

  const resumed=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(resumed.includes('"preserveCurrentSource":true'));
  assert.ok(resumed.includes('"preserveCurrentTrackId":"456"'),
    "the newly selected track is held only against its own current mapping witness");
  assert.ok(r.diagnostics.includes("NATIVE_ROUTE_HOLD_TRACK_CHANGED_RECAPTURED"));
});

test("W157 no-kUrl VPN hold is cleared by Manual Stop",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const state={enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example",
    networkRecoveryPending:false};
  const currentTrack={id:"123",title:"Ты",artist:"13 карат",durationMs:190000,
    playbackState:"PLAYING"};
  const r=await runHost("musicapplication://desktop/",{
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",currentTrack,stateOverride:state,
    primaryAudible:true,clock:FakeDate
  });
  state.enabled=false;state.networkRecoveryPending=true;
  clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
  currentTrack.playbackState="STOPPED";
  clockNow+=350;state.enabled=true;r.pulse();
  await new Promise(resolve=>setTimeout(resolve,45));
  const resumed=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(resumed.includes('"preserveCurrentSource":false'),
    "STOPPED is not a current source that may be held across route recovery");
});

test("W157 no-kUrl VPN hold is invalidated when the current media player is destroyed",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const state={enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example",
    networkRecoveryPending:false};
  const currentTrack={id:"123",title:"Ты",artist:"13 карат",durationMs:190000,
    playbackState:"PLAYING"};
  const {debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",currentTrack,stateOverride:state,
    debuggerDriver:debug,primaryAudible:true,clock:FakeDate
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"w157-no-kurl-current",properties:[{name:"kIsPlaying",value:"true"}]
  });
  state.enabled=false;state.networkRecoveryPending=true;
  clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
  debug.emit("message",{},"Media.playerDestroyed",{playerId:"w157-no-kurl-current"});
  clockNow+=350;state.enabled=true;r.pulse();
  await new Promise(resolve=>setTimeout(resolve,45));
  const resumed=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(resumed.includes('"preserveCurrentSource":false'),
    "a destroyed decoder cannot be re-admitted from its stale mapped-track ID");
});

test("W157 no-kUrl VPN hold fails closed on logout, entitlement denial, origin change and invalid/unavailable state",async()=>{
  const scenarios=[
    ["logout", state=>{state.enabled=false;state.signedIn=false;state.networkRecoveryPending=false;}],
    ["entitlement denial", state=>{state.enabled=false;state.signedIn=true;state.networkRecoveryPending=false;}],
    ["API origin change", state=>{state.enabled=true;state.signedIn=true;
      state.apiOrigin="https://api.other.example";state.networkRecoveryPending=true;}],
    ["invalid API origin", state=>{state.enabled=true;state.signedIn=true;
      state.apiOrigin="http://invalid.example";state.networkRecoveryPending=true;}],
    ["unavailable state", (_state,set)=>{set(null);}]
  ];
  for(const [label,mutate] of scenarios){
    let clockNow=Date.now();
    class FakeDate extends Date {
      constructor(...args){super(...(args.length?args:[clockNow]));}
      static now(){return clockNow;}
    }
    const state={enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example",
      networkRecoveryPending:false};
    let stateResponse=state;
    const currentTrack={id:"123",title:"Ты",artist:"13 карат",durationMs:190000,
      playbackState:"PLAYING"};
    const r=await runHost("musicapplication://desktop/",{
      rendererStatus:"NATIVE_MAPPING_ACCEPTED",currentTrack,
      stateOverride:()=>stateResponse,primaryAudible:true,clock:FakeDate
    });
    state.enabled=false;state.networkRecoveryPending=true;
    clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
    state.enabled=true;
    clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
    const held=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
    assert.ok(held.includes('"preserveCurrentSource":true'),label+": setup must capture hold");
    mutate(state,(value)=>{stateResponse=value;});
    clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
    stateResponse={enabled:true,signedIn:true,
      apiOrigin:label==="API origin change"?"https://api.other.example":"https://api.celikom.example",
      networkRecoveryPending:true};
    clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
    const resumed=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
    assert.ok(resumed.includes('"preserveCurrentSource":false'),
      label+": fail-closed state must not restore the old hold");
  }
});

test("W157 no-kUrl VPN hold expires after the bounded recovery window",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const state={enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example",
    networkRecoveryPending:false};
  const currentTrack={id:"123",title:"Ты",artist:"13 карат",durationMs:190000,
    playbackState:"PLAYING"};
  const r=await runHost("musicapplication://desktop/",{
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",currentTrack,stateOverride:state,
    primaryAudible:true,clock:FakeDate
  });
  state.enabled=false;state.networkRecoveryPending=true;
  clockNow+=350;r.pulse();await new Promise(resolve=>setTimeout(resolve,45));
  clockNow+=600001;state.enabled=true;r.pulse();
  await new Promise(resolve=>setTimeout(resolve,45));
  const resumed=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(resumed.includes('"preserveCurrentSource":false'),
    "an expired continuity hint must never be renewed by the same recovery attempt");
});

test("W157 destruction of the selected Yandex renderer immediately clears the current-player heartbeat",async()=>{
  const r=await runHost("musicapplication://desktop/",{
    currentTrack:{id:"123",title:"Старая песня",artist:"Исполнитель",
      durationMs:180000,playbackState:"PLAYING"},
    primaryAudible:true,rendererStatus:"NATIVE_CONNECTED",
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  const before=r.network.filter(x=>x.path==="/v1/heartbeat").map(x=>JSON.parse(x.body||"{}"));
  assert.ok(before.length>=1);
  assert.equal(before.at(-1).trackId,"123");
  r.emitView("destroyed");
  await new Promise(resolve=>setTimeout(resolve,40));
  const after=r.network.filter(x=>x.path==="/v1/heartbeat").map(x=>JSON.parse(x.body||"{}"));
  assert.ok(after.length>before.length);
  const unavailable=after.at(-1);
  assert.equal(unavailable.status,"UNAVAILABLE");
  assert.equal(unavailable.trackId,null);
  assert.equal(unavailable.title,"");
  assert.equal(unavailable.artist,"");
  assert.equal(unavailable.source,"UNKNOWN");
  assert.equal(unavailable.playbackState,"UNKNOWN");
  assert.ok(unavailable.sequence>before.at(-1).sequence);
});


test("W157 same-origin VPN suspension retains exact signed decoder evidence across a kUrl refresh",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {
    constructor(...args){super(...(args.length?args:[clockNow]));}
    static now(){return clockNow;}
  }
  const grant=w52Grant("139","123");
  const {debug}=w52Debugger();
  const state={enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example",
    networkRecoveryPending:false};
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}],debuggerDriver:debug,
    grantOverride:grant,rendererStatus:"NATIVE_MAPPING_ACCEPTED",
    currentTrack:{id:"123",title:"Ты",artist:"13 карат",durationMs:190000,
      playbackState:"PLAYING"},
    stateOverride:state,clock:FakeDate
  });
  debug.emit("message",{}, "Media.playerPropertiesChanged",{
    playerId:"w157-route-decoder",
    properties:[{name:"kUrl",value:grant.audioUrl},{name:"kIsPlaying",value:"true"}]
  });
  clockNow+=2600;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,60));

  state.enabled=false;
  state.networkRecoveryPending=true;
  clockNow+=350;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,60));
  const suspended=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(suspended.includes('"enabled":false'));
  assert.ok(suspended.includes('"networkRecoveryPending":true'));

  // Yandex may publish a refreshed kUrl while the bridge is suspended. The
  // signed expectation must survive so this remains the same CELIKOM source.
  debug.emit("message",{}, "Media.playerPropertiesChanged",{
    playerId:"w157-route-decoder",
    properties:[{name:"kUrl",value:grant.audioUrl},{name:"kIsPlaying",value:"true"}]
  });
  state.enabled=true;
  clockNow+=350;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,60));
  const resumed=r.evaluated.filter(x=>x.includes("__celikomBridgeNativeSetState(")).at(-1)||"";
  assert.ok(resumed.includes('"preserveCurrentSource":true'),
    "same-origin re-enable preserves a decoder that is still playing the exact signed CELIKOM source");
  assert.ok(resumed.includes('"preserveCurrentTrackId":"123"'));
});


test("slow grant request cannot block current-track heartbeat or newer free relay slots", async () => {
  let release;
  const resolveGate = new Promise(resolve => { release = resolve; });
  let now = Date.now();
  class ControlledDate extends Date { static now(){return now;} }
  const currentTrack={id:"123",title:"Old",artist:"Artist",durationMs:140000,playbackState:"PLAYING"};
  const r=await runHost("musicapplication://desktop/",{
    clock:ControlledDate,currentTrack,primaryAudible:true,resolveGate,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"},
    queue:[{requestId:"1",trackId:"123",recovery:true}]
  });
  const heartbeatTracks=()=>r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body).trackId);
  assert.ok(heartbeatTracks().includes("123"),"metadata must not await the pending resolver");
  currentTrack.id="456";
  currentTrack.title="New";
  now+=600;
  r.pushQueue([{requestId:"2",trackId:"456"}]);
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,45));
  assert.ok(heartbeatTracks().includes("456"));
  assert.ok(r.network.some(x=>x.path==="/v1/resolve?track_id=456"));
  release();
  await new Promise(resolve=>setTimeout(resolve,30));
});

test("W202 expired native 403 records failed renderer dispatch instead of claiming recovery",async()=>{
  const grant=w52Grant("139","123",30),{debug}=w52Debugger();
  let fakeNow=Date.now();
  class FakeDate extends Date {static now(){return fakeNow;}}
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"123"}],debuggerDriver:debug,grantOverride:grant,
    clock:FakeDate,expiredRecoveryResult:false,
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  fakeNow=grant.expiresAt+1;
  debug.emit("message",{},"Network.requestWillBeSent",{
    requestId:"rejected-expired",request:{url:grant.audioUrl,method:"GET"},type:"Media"
  });
  debug.emit("message",{},"Network.responseReceived",{
    requestId:"rejected-expired",response:{status:403,headers:{
      "Content-Type":"application/json","Content-Length":"31"
    }}
  });
  await new Promise(resolve=>setTimeout(resolve,8));
  assert.ok(r.diagnostics.some(x=>x.endsWith("|SOURCE_EXPIRED_RECOVERY_DISPATCH_FAILED|track=123")));
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
});

test("W202 a prefetched signed URL cannot verify a different current decoder",async()=>{
  let clockNow=Date.now();
  class FakeDate extends Date {static now(){return clockNow;}}
  const grant=w52Grant("139","42884423");
  const {debug}=w52Debugger();
  const r=await runHost("musicapplication://desktop/",{
    queue:[{requestId:"1",trackId:"42884423"}],debuggerDriver:debug,
    grantOverride:grant,clock:FakeDate,primaryAudible:true,
    rendererStatus:"NATIVE_MAPPING_ACCEPTED",
    currentTrack:{id:"27323613",title:"Current",artist:"Artist",durationMs:180000},
    stateOverride:{enabled:true,signedIn:true,apiOrigin:"https://api.celikom.example"}
  });
  debug.emit("message",{},"Media.playerPropertiesChanged",{
    playerId:"prefetched-decoder",
    properties:[{name:"kUrl",value:grant.audioUrl},{name:"kIsPlaying",value:"true"}]
  });
  clockNow+=2600;
  r.pulse();
  await new Promise(resolve=>setTimeout(resolve,50));
  const heartbeats=r.network.filter(x=>x.path==="/v1/heartbeat")
    .map(x=>JSON.parse(x.body||"{}"));
  assert.ok(heartbeats.length>0);
  assert.ok(heartbeats.every(x=>x.status!=="NATIVE_SOURCE_VERIFIED"));
  assert.ok(heartbeats.every(x=>x.source!=="CELIKOM"));
  assert.ok(!r.diagnostics.some(x=>x.endsWith("|PLAYER_DECODER_CELIKOM_SOURCE_MATCHED|track=27323613")));
  assert.ok(!JSON.stringify(r.diagnostics).includes(grant.audioUrl));
});
