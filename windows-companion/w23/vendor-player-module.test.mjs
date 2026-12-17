import test from 'node:test';
import assert from 'node:assert/strict';
import {vendorPlayerModuleId,hasVendorPlayerModule} from './vendor-player-module.mjs';
const player=function(){/* signed player: reloadEntity playbackState mediaController */};
test('W218 exact player factory text rejects reused IDs without executing unrelated code',()=>{
 for(const id of [7123,27277]){const r=()=>{throw Error('must not execute while discovering')};r.m={[id]:player,999(){}};assert.equal(vendorPlayerModuleId(r),id)}
 const r=()=>{throw Error('must not execute')};r.m={7123(){throw Error('unrelated lazy chunk')},27277:player};assert.equal(vendorPlayerModuleId(r),27277);
 r.m={7123:player,27277:player};assert.equal(vendorPlayerModuleId(r),null);assert.equal(hasVendorPlayerModule(r),true);
 r.m={999:player};assert.equal(vendorPlayerModuleId(r),null);assert.equal(vendorPlayerModuleId(null),null);
});
