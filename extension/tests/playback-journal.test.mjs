import test from 'node:test';
import assert from 'node:assert/strict';
import {createPlaybackJournal,playbackJournalEntry} from '../dist/unpacked/background/playback-journal.js';
import {publicPlaybackState} from '../dist/unpacked/auth/diagnostic-access.js';
const storage=()=>{const values={};return {values,get:async key=>({[key]:values[key]}),set:async data=>Object.assign(values,structuredClone(data))};};
test('crash journal survives a replacement worker and missing page without retaining credentials or metadata',async()=>{
 const s=storage(),journal=createPlaybackJournal(s),documentId='12345678-1234-1234-1234-123456789abc';
 await journal.record({event:'activated',documentId,trackId:'132465315',phase:'REPLACEMENT_ACTIVE',enabled:true,
   url:'https://private.invalid/?token=SECRET',title:'PRIVATE TITLE',authorization:'Bearer SECRET',
   stream:{phase:'body',offset:65536,partialBytes:1234,lastProgressAt:Date.now(),url:'SECRET'},
   replacement:{timeMs:1500,readyState:2}},7);
 await journal.record({event:'restore:remote-stream-timeout',documentId,trackId:'132465315'},7);
 const next=createPlaybackJournal(s),data=await next.snapshot();
 assert.equal(data.recent[0].documentId,documentId);assert.equal(data.recent[0].stream.partialBytes,1234);
 assert.equal(data.recent[0].stream.lastProgressAt>1e12,true);assert.equal(data.incidents[0].reason,'remote-stream-timeout');
 assert.doesNotMatch(JSON.stringify(s.values),/SECRET|PRIVATE|private.invalid|authorization/);
 assert.equal('playbackJournal' in publicPlaybackState({playbackJournal:data}),false);
});
test('stable pulses cannot evict every retained interruption; storage and hostile records are bounded',async t=>{
 t.mock.timers.enable({apis:['Date'],now:1797450000000});
 const s=storage(),j=createPlaybackJournal(s);
 await j.record({event:'restore:remote-stream-network'},4);
 for(let i=0;i<200;i++){t.mock.timers.tick(10001);await j.record({event:'sample'},4);}
 let data=await j.snapshot();assert.equal(data.recent.length,96);assert.equal(data.incidents.length,1);
 for(let i=0;i<200;i++)await j.record({event:'restore:https://secret.invalid',reason:'SECRET'},4);
 data=await j.snapshot();assert.equal(data.incidents.length,24);assert.equal(data.incidents.at(-1).reason,'other');
 assert.equal(playbackJournalEntry({event:'SECRET'}),null);
 t.mock.timers.tick(7*86400000+1);data=await createPlaybackJournal(s).snapshot();assert.equal(data.recent.length,0);assert.equal(data.incidents.length,0);
});
test('diagnostic storage failure cannot reject playback callbacks',async()=>{
 const j=createPlaybackJournal({get:async()=>{throw Error('offline')},set:async()=>{throw Error('quota')}});
 await j.record({event:'prepare'},2);assert.deepEqual(await j.snapshot(),{recent:[],incidents:[]});
});


test('safe connection causes and tab lifecycle survive noisy transfer samples without storing page URLs',async()=>{
 const s=storage(),j=createPlaybackJournal(s);
 for(const [event,reason] of [['tab-lifecycle','tab-navigated'],['controller-missing','no-music-tab'],['buffer-resume-wait',null]])
  await j.record({event,reason,url:'https://private.invalid/SECRET'},7);
 for(let i=0;i<120;i++)await j.record({event:'sample',stream:{phase:'body',partialBytes:i}},7);
 const data=await j.snapshot();assert.equal(data.incidents.length,3);
 assert.equal(data.incidents[0].reason,'tab-navigated');assert.equal(data.incidents[1].reason,'no-music-tab');
 assert.doesNotMatch(JSON.stringify(data),/SECRET|private.invalid/);
});
