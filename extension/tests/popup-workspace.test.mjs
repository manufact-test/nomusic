import assert from 'node:assert/strict';
import test from 'node:test';
import {createPopupWorkspace} from '../dist/unpacked/background/popup-workspace.js';
import {readFile} from 'node:fs/promises';
test('toolbar opens native side panel synchronously in the selected browser window',async()=>{
 const calls=[];const panel=createPopupWorkspace({sidePanel:{open:options=>{calls.push(options);return Promise.resolve()}}});
 const result=panel.open({windowId:7,id:10});assert.deepEqual(calls,[{windowId:7}]);await result;
 await panel.open({windowId:9});assert.deepEqual(calls,[{windowId:7},{windowId:9}]);
});
test('missing window never opens a detached application or another browser window',async()=>{
 let calls=0;const panel=createPopupWorkspace({sidePanel:{open:()=>{calls++;return Promise.resolve()}}});
 await assert.rejects(panel.open({}),/panel_window_unavailable/);assert.equal(calls,0);
});
test('a rejected side panel open can be retried on the next toolbar gesture',async()=>{
 let count=0;const panel=createPopupWorkspace({sidePanel:{open:()=>++count===1?Promise.reject(Error('unavailable')):Promise.resolve()}});
 await assert.rejects(panel.open({windowId:1}),/unavailable/);await panel.open({windowId:1});assert.equal(count,2);
});
test('manifest uses browser side panel with the original privileged URL and no standalone window creation',async()=>{
 const m=JSON.parse(await readFile(new URL('../dist/unpacked/manifest.json',import.meta.url),'utf8'));
 assert.equal(m.action.default_popup,undefined);assert.deepEqual(m.side_panel,{default_path:'popup/popup.html'});
 assert.deepEqual([...m.permissions].sort(),['offscreen','scripting','sidePanel','storage']);
 const source=await readFile(new URL('../src/background/popup-workspace.ts',import.meta.url),'utf8');
 assert.doesNotMatch(source,/windows\.(create|update)|tabs\.create/);
});
