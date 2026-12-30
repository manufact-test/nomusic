import test from 'node:test';
import assert from 'node:assert/strict';
import {guardMediaSource} from './source-ownership-guard.mjs';
const entity = id => ({data:{meta:{id}}});
const source = id => ({data:{trackId:id,urls:['https://example.invalid/'+id]}});
const guard = (original,settings={}) => guardMediaSource(original,{active:()=>true,identify:d=>d?.trackId||'',...settings});
test('W216 an unchanged prefetched B remains valid while another song is current',async()=>{
 const e=entity('456'),s=source('456');let calls=0;
 const fn=guard(async params=>{calls++;assert.equal(params.entity,e);return s;});
 assert.equal(await fn({entity:e}),s);assert.equal(calls,1);
});
test('W216 cached A cannot be returned as B: genuine provider retry bypasses cache',async()=>{
 const e=entity('456'),a=source('123'),b=source('456');let calls=0;const events=[];
 const fn=guard(async params=>{calls++;if(calls===1){assert.equal(params.disableCache,undefined);return a;}assert.equal(params.disableCache,true);return b;},
  {onEvent:(c,id)=>events.push([c,id])});
 assert.equal(await fn({entity:e}),b);assert.equal(calls,2);
 assert.ok(events.some(x=>x[0]==='SOURCE_HANDOFF_IDENTITY_MISMATCH'&&x[1]==='456'));
 assert.ok(events.some(x=>x[0]==='SOURCE_HANDOFF_OBSERVED_TRACK'&&x[1]==='123'));
});
test('W216 late entity identity change re-fetches its actual ID and never hands off old A',async()=>{
 const e=entity('123');let calls=0,release,started;
 const entered=new Promise(r=>started=r);
 const fn=guard(async params=>{if(++calls===1){started();await new Promise(r=>release=r);return source('123');}return source(params.entity.data.meta.id);});
 const pending=fn({entity:e});await entered;e.data.meta.id='456';release();
 assert.equal((await pending).data.trackId,'456');assert.equal(calls,2);
});
test('W216 persistent source mismatch is bounded and removes only its own wrong cached source',async()=>{
 const e=entity('456'),a=source('123');let calls=0;
 const fn=guard(async()=>{calls++;e.mediaSourceData=a;return a;});
 await assert.rejects(fn({entity:e}),/CELIKOM_SOURCE_IDENTITY_MISMATCH/);
 assert.equal(calls,2);assert.equal(e.mediaSourceData,null);
});
test('W216 hard Stop does not initiate a late retry or mutate vendor controls',async()=>{
 const e=entity('456'),a=source('123');let active=true,calls=0,release;
 const fn=guard(async()=>{calls++;await new Promise(r=>release=r);return a;},{active:()=>active});
 const pending=fn({entity:e});active=false;release();assert.equal(await pending,a);assert.equal(calls,1);
});
test('W216 genuine vendor rejection is propagated unchanged, without source retries',async()=>{
 const error=Error('native network error');let calls=0;
 const fn=guard(async()=>{calls++;throw error;});
 await assert.rejects(fn({entity:entity('123')}),e=>e===error);assert.equal(calls,1);
});
test('W216 unknown original source shape remains transparent; no invented identity',async()=>{
 const s={src:'native-original'},fn=guard(async()=>s);
 assert.equal(await fn({entity:entity('123')}),s);
});

test('W216 an unmodified native alias is not treated as a foreign CELIKOM source',async()=>{
 const s=source('456');let calls=0;
 const fn=guard(async()=>{calls++;return s;},{identify:()=>''});
 assert.equal(await fn({entity:entity('123')}),s);assert.equal(calls,1);
});
