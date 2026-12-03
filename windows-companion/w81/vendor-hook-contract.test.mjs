import {test} from 'node:test';
import assert from 'node:assert/strict';
import {inspectVendorHookContract,smokeVendorHook} from './vendor-hook-contract.mjs';
function sources({binding='helper',importId=42,field='entity',getter='return this.playbackState',extra=''}={}) {
 return {'chunks.js':`(self.webpackChunk_N_E=self.webpackChunk_N_E||[]).push([[1],{7123:(e,t,r)=>{
 const ${binding}=r(${importId});r.d(t,{VE:()=>Player});
 class Player {constructor(){this.playbackState={};this.mediaController={};}
 get state(){${getter}} reloadEntity(e){return this.mediaController.reload(e)}}
 class Provider {getFileInfo(e){return ${binding}.fetch(e.${field})}
 getMediaSource(e){return this.getFileInfo(e)}
 getFileInfoBatchRequest(e){return ${binding}.fetch(e.trackIds)}} ${extra}
 }}]);`};
}
test('minifier binding changes preserve exact hook operations and module dependency witnesses',()=>{
 assert.equal(inspectVendorHookContract(sources()).digest,
  inspectVendorHookContract(sources({binding:'renamed'})).digest);
});
test('unrelated UI or extra methods cannot create a compatibility rejection',()=>{
 assert.equal(inspectVendorHookContract(sources()).digest,
  inspectVendorHookContract(sources({extra:'class Sidebar {open(){return 2}}'})).digest);
});
test('changed entity shape, helper import or state getter invalidates contract',()=>{
 const baseline=inspectVendorHookContract(sources()).digest;
 for(const change of [{importId:43},{field:'wrongEntity'},{getter:'return this.otherState'}])
  assert.notEqual(baseline,inspectVendorHookContract(sources(change)).digest);
});
test('unchanged product hook uses actual vendor getter and method descriptors for single and batch routing',async()=>{
 assert.equal(await smokeVendorHook(inspectVendorHookContract(sources())),true);
});
test('missing or ambiguous player/provider never becomes compatible',()=>{
 assert.throws(()=>inspectVendorHookContract({'none.js':'console.log(1)'}));
 const value=sources();value['chunks.js']=value['chunks.js'].replace('}}]);','class Duplicate {getFileInfo(e){}getMediaSource(e){}getFileInfoBatchRequest(e){}} }}]);');
 assert.throws(()=>inspectVendorHookContract(value));
});
test('vendor getter that fails or loops cannot pass the smoke test',async()=>{
 await assert.rejects(smokeVendorHook(inspectVendorHookContract(sources({getter:'throw Error("bad")'}))));
 await assert.rejects(smokeVendorHook(inspectVendorHookContract(sources({getter:'while(true){}'}))));
});
