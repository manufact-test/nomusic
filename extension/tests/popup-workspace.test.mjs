import assert from 'node:assert/strict';
import test from 'node:test';
import {createPopupWorkspace} from '../dist/unpacked/background/popup-workspace.js';
function fixture(){
 const windows=[],creates=[],updates=[];let next=1;
 const api={runtime:{getURL:p=>'chrome-extension://fixture/'+p},windows:{
  async getAll(options){assert.deepEqual(options,{populate:true,windowTypes:['popup']});return windows.slice()},
  async create(options){creates.push(options);const w={id:next++,state:'normal',tabs:[{url:options.url}]};windows.push(w);return w},
  async update(id,options){updates.push({id,...options});const w=windows.find(w=>w.id===id);if(!w)throw Error('closed');Object.assign(w,options);return w}
 }};
 return {api,windows,creates,updates};
}
test('toolbar workspace is one real popup window, without adding permissions or a new message channel',async()=>{
 const f=fixture(),w=createPopupWorkspace(f.api);const id=await w.open();assert.equal(id,1);
 assert.deepEqual(f.creates,[{url:'chrome-extension://fixture/popup/popup.html',type:'popup',width:340,height:680,focused:true}]);
 assert.equal(await w.open(),id);assert.equal(f.creates.length,1);assert.equal(f.updates.at(-1).focused,true);
});
test('rapid toolbar clicks share one pending creation',async()=>{
 const f=fixture(),w=createPopupWorkspace(f.api);assert.deepEqual(await Promise.all([w.open(),w.open(),w.open()]),[1,1,1]);assert.equal(f.creates.length,1);
});
test('worker restart rediscovers the same owned window and restores a minimized one without reload',async()=>{
 const f=fixture();await createPopupWorkspace(f.api).open();f.windows[0].state='minimized';
 assert.equal(await createPopupWorkspace(f.api).open(),1);assert.equal(f.creates.length,1);assert.deepEqual(f.updates.at(-1),{id:1,focused:true,state:'normal'});
});
test('closed workspace can be reopened and unrelated or spoofed windows are never reused',async()=>{
 const f=fixture(),w=createPopupWorkspace(f.api);await w.open();f.windows.splice(0);f.windows.push({id:99,tabs:[{url:'https://example.invalid/'}]},{id:98,tabs:[{url:'chrome-extension://fixture/popup/popup.html?spoof=1'}]});
 assert.equal(await w.open(),2);assert.equal(f.creates.length,2);assert.equal(f.updates.length,0);
});
test('creation failure clears the in-flight lock for a later toolbar retry',async()=>{
 const f=fixture(),create=f.api.windows.create;let fail=true;f.api.windows.create=async p=>{if(fail)throw Error('failed');return create(p)};
 const w=createPopupWorkspace(f.api);await assert.rejects(w.open(),/failed/);fail=false;assert.equal(await w.open(),1);
});

test('an owned page still navigating is reused rather than duplicated',async()=>{
 const f=fixture();f.windows.push({id:9,tabs:[{url:'about:blank',pendingUrl:'chrome-extension://fixture/popup/popup.html'}]});
 assert.equal(await createPopupWorkspace(f.api).open(),9);assert.equal(f.creates.length,0);
});
