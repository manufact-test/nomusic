import test from 'node:test';
import assert from 'node:assert/strict';
import {createAccessJournal} from '../dist/unpacked/auth/access-journal.js';
test('access journal persists bounded allowlisted decisions across worker restarts',async()=>{
 let data={};const storage={get:async k=>({[k]:data[k]}),set:async v=>Object.assign(data,v)};
 const first=createAccessJournal(storage);
 await Promise.all(Array.from({length:40},()=>first.record('unavailable','auth_timeout')));
 await first.record('disabled','server_denied');await first.record('private','test@example.org');
 const second=createAccessJournal(storage);const rows=await second.snapshot();
 assert.equal(rows.length,32);assert.equal(rows.at(-1).state,'disabled');
 data.celikom_access_journal_v1.unshift({at:0,state:'denied',reason:'invalid_session'});
 assert.equal((await second.snapshot()).length,32);
 assert.ok(rows.every(r=>Object.keys(r).sort().join(',')==='at,reason,state'));
});
test('unavailable diagnostic storage never blocks access handling',async()=>{
 const journal=createAccessJournal({get:async()=>{throw Error('offline')},set:async()=>{throw Error('offline')}});
 await journal.record('denied','invalid_session');assert.deepEqual(await journal.snapshot(),[]);
});
