import test from 'node:test';
import assert from 'node:assert/strict';
import {vendorPlayerModuleId} from './vendor-player-module.mjs';
test('W218 only exact unique approved player factories can be selected',()=>{
 for(const id of [7123,27277]){const r=()=>{throw Error('must not execute while discovering')};r.m={[id](){},999(){}};assert.equal(vendorPlayerModuleId(r),id)}
 const r=()=>{};r.m={7123(){},27277(){}};assert.equal(vendorPlayerModuleId(r),null);
 r.m={999(){}};assert.equal(vendorPlayerModuleId(r),null);assert.equal(vendorPlayerModuleId(null),null);
});
