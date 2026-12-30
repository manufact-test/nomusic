import test from 'node:test';
import assert from 'node:assert/strict';
await import('../dist/unpacked/player/core.js');
await import('../dist/unpacked/player/sync-engine.js');
await import('../dist/unpacked/player/replacement-player.js');
const {ReplacementPlayer}=globalThis.__CELIKOM_REPLACEMENT_PLAYER_V1__;
const flush=async()=>{for(let i=0;i<80;i++)await Promise.resolve();};
function fixture(t,{slow=false,failure='network',permanent=false,retention=true}={}){
 t.mock.timers.enable({apis:['Date','setTimeout'],now:1000000});
 let source,committed=0;const calls=[],appends=[],fatals=[];
 const total=200000,etag='"'+'a'.repeat(64)+'-1"';
 class Audio extends EventTarget{
  constructor(){super();Object.assign(this,{dataset:{},currentTime:0,duration:200,readyState:0,paused:true,muted:true,volume:1});this.buffered={length:1,start:()=>0,end:()=>committed/40000};}
  load(){queueMicrotask(()=>{source.readyState='open';source.dispatchEvent(new Event('sourceopen'));});}
  pause(){this.paused=true;}remove(){}removeAttribute(){}
 }
 class Buffer extends EventTarget{
  constructor(){super();this.buffered={length:1,start:()=>0,end:()=>committed/40000};}
  appendBuffer(bytes){committed+=bytes.byteLength;appends.push(new Uint8Array(bytes));queueMicrotask(()=>{p.audio.readyState=4;p.audio.dispatchEvent(new Event('canplay'));this.dispatchEvent(new Event('updateend'));});}
 }
 class Source extends EventTarget{
  static isTypeSupported(){return true;}constructor(){super();source=this;this.readyState='closed';}
  addSourceBuffer(){return new Buffer();}endOfStream(){this.readyState='ended';}
 }
 const environment={document:{createElement:()=>new Audio(),documentElement:{append(){}}},setTimeout,clearTimeout,AbortController,MediaSource:Source,URL:{createObjectURL:()=> 'blob:test',revokeObjectURL(){}},
  fetch:async(_url,options)=>{
   const [,a,b]=/bytes=(\d+)-(\d+)/.exec(options.headers.Range),start=Number(a),end=Math.min(total-1,Number(b));
   calls.push({start,end,signal:options.signal});const n=calls.length;
   if(slow)await new Promise((resolve,reject)=>{
    const timer=setTimeout(resolve,6500);options.signal.addEventListener('abort',()=>{clearTimeout(timer);reject(new DOMException('Aborted','AbortError'));},{once:true});
   });
   if(!slow&&n>1&&(permanent||n<=4))throw new TypeError('network');
   if(!slow&&n===5&&failure==='denied')return new Response(null,{status:403});
   return new Response(new Uint8Array(end-start+1).fill(start%251),{status:206,headers:{'content-type':'audio/mpeg','content-range':`bytes ${start}-${end}/${total}`,'etag':!slow&&n===5&&failure==='identity'?'"'+'b'.repeat(64)+'-1"':etag}});
  }};
 const p=new ReplacementPlayer(environment,(reason,detail)=>fatals.push({reason,detail}));
 p.retainPreparation=()=>retention;
 const asset={url:'https://fixture.invalid/audio',mimeType:'audio/mpeg',replacementId:1,version:1,durationMs:200000,expiresAt:2000000};
 const ready=p.prepare(asset);t.after(()=>p.destroy());
 return {p,calls,appends,fatals,ready,asset,async advance(ms){t.mock.timers.tick(ms);await flush();},snapshot:()=>({observedAt:Date.now(),player:{currentTime:0,duration:200,paused:true,readyState:4,seeking:false}})};
}
test('slow validated progress keeps the initial decoder beyond ten seconds and activates reserve as soon as ready',async t=>{
 const f=fixture(t,{slow:true});await flush();await f.advance(6500);await f.ready;
 let ready=false;const reserve=f.p.waitForPlaybackBuffer(f.snapshot(),async()=>f.snapshot()).then(()=>ready=true);await flush();
 await f.advance(6500);await f.advance(100);assert.equal(ready,false);assert.equal(f.p.streamState.receivedBytes,131072);
 await f.advance(6500);await f.advance(100);await reserve;
 assert.equal(ready,true);assert.equal(f.p.destroyed,false);assert.deepEqual(f.fatals,[]);
 assert.equal(f.calls[0].start,0);assert.equal(f.calls[1].start,65536);assert.equal(f.calls[2].start,131072);
});
test('exhausted request retries preserve initial verified bytes and resume automatically at that offset',async t=>{
 const f=fixture(t);await flush();await f.ready;
 await f.advance(500);await f.advance(1000);
 assert.equal(f.p.streamState.phase,'retry-wait');assert.equal(f.p.streamState.receivedBytes,65536);assert.equal(f.p.fetchAbort.signal.aborted,false);assert.deepEqual(f.fatals,[]);
 const reserve=f.p.waitForPlaybackBuffer(f.snapshot(),async()=>f.snapshot());await flush();
 await f.advance(5000);await f.advance(100);await reserve;await f.p.streamTask;
 assert.equal(f.p.streamState.phase,'complete');assert.equal(f.p.streamState.receivedBytes,200000);
 assert.deepEqual(f.calls.map(x=>x.start),[0,65536,65536,65536,65536]);
 assert.deepEqual(f.appends.map(x=>x.length),[65536,134464]);assert.deepEqual(f.fatals,[]);
});
test('Stop cancels retained reconnect without another request or late readiness',async t=>{
 const f=fixture(t);await flush();await f.ready;await f.advance(500);await f.advance(1000);
 assert.equal(f.p.streamState.phase,'retry-wait');f.p.destroy();await f.advance(20000);await f.p.streamTask;
 assert.equal(f.calls.length,4);assert.deepEqual(f.fatals,[]);assert.equal(f.appends.length,1);
});
test('retained initial recovery cannot bypass revoked access or changed file identity',async t=>{
 for(const failure of ['denied','identity']){
  const f=fixture(t,{failure});await flush();await f.ready;await f.advance(500);await f.advance(1000);await f.advance(5000);await f.p.streamTask;
  assert.equal(f.fatals.length,1);assert.equal(f.fatals[0].reason,failure==='denied'?'remote-stream-http':'remote-stream-range');
  assert.equal(f.calls.length,5);assert.equal(f.appends.length,1);f.p.destroy();t.mock.timers.reset();
 }
});
test('permanent initial route failure has a finite reconnect budget and falls back normally',async t=>{
 const f=fixture(t,{permanent:true});await flush();await f.ready;
 for(let i=0;i<40&&!f.fatals.length;i++)await f.advance(1000);
 await f.p.streamTask;assert.equal(f.fatals.length,1);assert.equal(f.fatals[0].reason,'remote-stream-network');
 assert.equal(f.calls.length,10);assert.equal(f.appends.length,1);
});
test('signed expiry terminates a retained initial reconnect before another request',async t=>{
 const f=fixture(t);await flush();await f.ready;await f.advance(500);await f.advance(1000);
 f.asset.expiresAt=Date.now()+1000;await f.advance(5000);await f.p.streamTask;
 assert.equal(f.calls.length,4);assert.equal(f.fatals[0].reason,'audio-token-expired');assert.equal(f.appends.length,1);
});
