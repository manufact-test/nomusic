import test from 'node:test';
import assert from 'node:assert/strict';
import {createSessionDraft} from '../dist/unpacked/popup/session-draft.js';
test('session draft survives new controller, expires, and clears without local/sync access',async()=>{
 const values={};let now=100;const storage={get:async k=>({[k]:values[k]}),set:async v=>Object.assign(values,v),remove:async k=>{delete values[k]}};
 const first=createSessionDraft(storage,'work',()=>now);await first.write({value:'unfinished'});
 assert.deepEqual(await createSessionDraft(storage,'work',()=>now).read(),{value:'unfinished'});
 now+=12*60*60*1000;assert.equal(await first.read(),null);assert.equal(values.work,undefined);
 await first.write({value:'again'});await first.clear();assert.equal(await first.read(),null);
});
test('unavailable session draft never blocks the original popup',async()=>{
 const draft=createSessionDraft({get:()=>{throw Error('offline')},set:()=>{throw Error('offline')},remove:()=>{throw Error('offline')}},'work');
 await draft.write({value:'x'});assert.equal(await draft.read(),null);await draft.clear();
});

test('original toolbar popup is restored without sidebar or detached-window behavior',async()=>{
 const {readFile}=await import('node:fs/promises');
 const manifest=JSON.parse(await readFile(new URL('../dist/unpacked/manifest.json',import.meta.url),'utf8'));
 assert.equal(manifest.action.default_popup,'popup/popup.html');assert.equal(manifest.side_panel,undefined);
 assert.deepEqual([...manifest.permissions].sort(),['offscreen','scripting','storage']);
 const worker=await readFile(new URL('../src/background/service-worker.ts',import.meta.url),'utf8');
 assert.doesNotMatch(worker,/createPopupWorkspace|sidePanel|windows\.create/);
});
