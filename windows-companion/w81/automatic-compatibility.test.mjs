import {test} from 'node:test';
import assert from 'node:assert/strict';
import {fingerprintSources,asarSources} from './automatic-compatibility.mjs';
const source=(dep='return 1', body='return r(2).url')=>({
  'chunk.js':`(self.webpack=self.webpack||[]).push([[1],{1:(e,t,r)=>{e.getFileInfo=()=>{${body}}},2:(e)=>{e.url=(()=>{${dep}})()},3:(e)=>{e.unrelated=1}}]);`
});
test('irrelevant UI changes do not block an unchanged playback dependency closure',()=>{
 const a=source(),b=source();b['chunk.js']=b['chunk.js'].replace('unrelated=1','unrelated=2');
 assert.equal(fingerprintSources(a).digest,fingerprintSources(b).digest);
});
test('changed dependency or playback method cannot auto-publish',()=>{
 const a=fingerprintSources(source());
 assert.notEqual(a.digest,fingerprintSources(source('return 2')).digest);
 assert.notEqual(a.digest,fingerprintSources(source('return 1','return "different"')).digest);
});
test('comments and formatting do not change the contract',()=>{
 const a=source(),b=source(); b['chunk.js']='/*new build*/\n'+b['chunk.js'];
 assert.equal(fingerprintSources(a).digest,fingerprintSources(b).digest);
});
test('unknown archives and missing playback roots fail closed',()=>{


 assert.throws(()=>fingerprintSources({'empty.js':'console.log(1)'}));
 assert.throws(()=>asarSources(Buffer.alloc(20)));
});

test('dynamic dependency expands comparison to all JavaScript instead of trusting an incomplete graph',()=>{
 const a=source('return 1','return r(e.id)'), b=source('return 2','return r(e.id)');
 assert.equal(fingerprintSources(a).mode,'all-javascript');
 assert.notEqual(fingerprintSources(a).digest,fingerprintSources(b).digest);
});

test('unresolved runtime module requires complete JavaScript equality',()=>{
 const a=source('return 1','return r(99)'), b=source('return 2','return r(99)');
 assert.equal(fingerprintSources(a).mode,'all-javascript');
 assert.notEqual(fingerprintSources(a).digest,fingerprintSources(b).digest);
});
