import test from 'node:test';
import assert from 'node:assert/strict';
await import('../dist/unpacked/player/core.js');
await import('../dist/unpacked/player/sync-engine.js');
await import('../dist/unpacked/player/replacement-player.js');
const {ReplacementPlayer}=globalThis.__CELIKOM_REPLACEMENT_PLAYER_V1__;
const flush=async()=>{for(let i=0;i<30;i++)await Promise.resolve()};
function fixture(t) {
 t.mock.timers.enable({apis:['Date','setTimeout'],now:1000000});
 const audio=new EventTarget();Object.assign(audio,{dataset:{},currentTime:0,duration:200,readyState:4,muted:true,pause(){},load(){},remove(){},removeAttribute(){}});
 let end=1.59;audio.buffered={length:1,start:()=>0,end:()=>end};
 const p=new ReplacementPlayer({document:{createElement:()=>audio},setTimeout,clearTimeout,AbortController},()=>{});
 p.mediaSource={};p.streamState.phase='body';
 const snapshot=()=>({observedAt:Date.now(),player:{currentTime:0,duration:200,paused:true,readyState:4}});
 return {p,audio,snapshot,setEnd:value=>end=value};
}
test('decoder-ready first 64KiB is insufficient; activation waits for a measured forward reserve',async t=>{
 const f=fixture(t);let ready=false;
 const pending=f.p.waitForPlaybackBuffer(f.snapshot(),async()=>f.snapshot()).then(()=>ready=true);await flush();
 assert.equal(ready,false);assert.equal(f.audio.muted,true);assert.equal(f.p.streamState.bufferAheadMs,1590);
 f.setEnd(15);t.mock.timers.tick(100);await pending;assert.equal(ready,true);f.p.destroy();
});
test('insufficient reserve expires and Stop cancels it immediately',async t=>{
 const f=fixture(t),pending=f.p.waitForPlaybackBuffer(f.snapshot(),async()=>f.snapshot());
 const check=assert.rejects(pending,/replacement-buffer-timeout/);await flush();t.mock.timers.tick(10001);await check;
 const next=f.p.waitForPlaybackBuffer(f.snapshot(),async()=>f.snapshot());const stopped=assert.rejects(next,/cancelled/);
 await flush();f.p.destroy();await stopped;
});
test('remaining song tail is accepted without requiring four nonexistent seconds',async t=>{
 const f=fixture(t);f.setEnd(200);const snapshot=()=>({observedAt:Date.now(),player:{currentTime:198.5,duration:200,paused:true,readyState:4}});
 await f.p.waitForPlaybackBuffer(snapshot(),async()=>snapshot());f.p.destroy();
});

test('partial stalled range retries in the same decoder without appending partial or duplicate bytes',async t=>{
 t.mock.timers.enable({apis:['Date','setTimeout'],now:1000000});
 const requests=[],appends=[];let source;
 const audio=new EventTarget();Object.assign(audio,{dataset:{},currentTime:0,duration:200,readyState:4,muted:true,pause(){},load(){},remove(){},removeAttribute(){}});
 class Buffer extends EventTarget{constructor(){super();this.buffered={length:0};}appendBuffer(bytes){appends.push(new Uint8Array(bytes));queueMicrotask(()=>this.dispatchEvent(new Event('updateend')));}}
 source={readyState:'open',addSourceBuffer:()=>new Buffer(),endOfStream(){this.readyState='ended'}};
 const environment={document:{createElement:()=>audio},setTimeout,clearTimeout,AbortController,
  fetch:async(_url,options)=>{
   const [,startText,endText]=/bytes=(\d+)-(\d+)/.exec(options.headers.Range),start=Number(startText),end=Math.min(99999,Number(endText));
   requests.push({start,end,signal:options.signal});
   const stalled=requests.length===2;
   const body=new ReadableStream({start(controller){
    controller.enqueue(new Uint8Array(stalled?1000:end-start+1).fill(start?34:17));
    if(stalled)options.signal.addEventListener('abort',()=>controller.error(new DOMException('Aborted','AbortError')),{once:true});
    else controller.close();
   }});
   return new Response(body,{status:206,headers:{'content-type':'audio/mpeg','content-range':`bytes ${start}-${end}/100000`}});
  }};
 const p=new ReplacementPlayer(environment,()=>{});p.mediaSource=source;p.fetchAbort=new AbortController();
 const task=p.pumpRemote({url:'https://fixture.invalid/audio',durationMs:200000});await flush();
 assert.equal(requests.length,2);assert.equal(p.streamState.partialBytes,1000);assert.equal(p.streamState.receivedBytes,65536);
 t.mock.timers.tick(4000);await flush();assert.equal(requests[1].signal.aborted,true);
 assert.equal(p.fetchAbort.signal.aborted,false,'only the stalled request is cancelled');
 t.mock.timers.tick(500);await flush();await task;
 assert.equal(requests.length,3);assert.equal(requests[1].start,requests[2].start);
 assert.deepEqual(appends.map(bytes=>bytes.length),[65536,34464]);
 assert(appends[1].every(value=>value===34));assert.equal(p.streamState.phase,'complete');p.destroy();
});

test('native seek during forward reserve yields without discarding the decoder or inventing a buffer timeout',async t=>{
 const f=fixture(t);let current=f.snapshot();
 const pending=f.p.waitForPlaybackBuffer(current,async()=>current);await flush();
 current={...current,player:{...current.player,currentTime:15,seeking:true,readyState:1}};
 t.mock.timers.tick(100);assert.equal(await pending,false);assert.equal(f.p.destroyed,false);
 f.setEnd(30);current={observedAt:Date.now(),player:{currentTime:15,paused:true,readyState:4,seeking:false,duration:200}};
 assert.equal(await f.p.waitForPlaybackBuffer(current,async()=>current),true);f.p.destroy();
});


test('slow transfer commits small validated ranges and continues beyond two minutes of buffered audio',async t=>{
 t.mock.timers.enable({apis:['Date','setTimeout'],now:1000000});
 const requests=[],appends=[];const total=400000;
 const audio=new EventTarget();Object.assign(audio,{dataset:{},currentTime:0,duration:200,readyState:4,pause(){},load(){},remove(){},removeAttribute(){}});
 class Buffer extends EventTarget{
  constructor(){super();this.buffered={length:1,start:()=>0,end:()=>180};}
  appendBuffer(bytes){appends.push(new Uint8Array(bytes));queueMicrotask(()=>this.dispatchEvent(new Event('updateend')));}
 }
 const source={readyState:'open',addSourceBuffer:()=>new Buffer(),endOfStream(){this.readyState='ended'}};
 const environment={document:{createElement:()=>audio},setTimeout,clearTimeout,AbortController,
  fetch:async(_url,options)=>{
   const [,a,b]=/bytes=(\d+)-(\d+)/.exec(options.headers.Range),start=Number(a),end=Math.min(total-1,Number(b));
   requests.push({start,end});
   await new Promise(resolve=>setTimeout(resolve,1500));
   return new Response(new Uint8Array(end-start+1).fill(start%251),{status:206,headers:{'content-type':'audio/mpeg','content-range':`bytes ${start}-${end}/${total}`,'etag':'stable'}});
  }};
 const p=new ReplacementPlayer(environment,()=>{});p.mediaSource=source;p.fetchAbort=new AbortController();
 const task=p.pumpRemote({url:'https://fixture.invalid/audio',durationMs:200000});await flush();
 for(let i=0;i<12&&p.streamState.phase!=='complete';i++){t.mock.timers.tick(1500);await flush();}
 await task;
 assert.equal(p.streamState.phase,'complete');assert.equal(p.streamState.receivedBytes,total);
 assert(requests.length>2,'slow routes must not wait for one large remaining response');
 let offset=0;
 for(let i=0;i<requests.length;i++){
  const request=requests[i];assert.equal(request.start,offset);assert(request.end-request.start+1<=65536);
  assert.equal(appends[i].length,request.end-request.start+1);assert(appends[i].every(v=>v===offset%251));offset=request.end+1;
 }
 assert.equal(offset,total);p.destroy();
});
