import test from 'node:test';
import assert from 'node:assert/strict';
import {trackState,trackStateLabel} from '../dist/unpacked/upload/track-state.js';
for(const status of ['none','pending','approved'])for(const request_status of ['none','pending','reviewed','rejected']){
 test(`track state separates audio ${status} and proposal ${request_status}`,()=>{
  const value=trackState({status,request_status});
  assert.equal(value.can_upload,status==='none');
  assert.equal(value.can_suggest,status==='none'&&request_status==='none');
  assert.equal(value.state,status==='none'?(request_status==='pending'?'requested':request_status):status);
  assert.ok(trackStateLabel(value));
  assert.deepEqual(trackState(value),value);
 });
}
test('unknown or contradictory server state never enables a contribution',()=>{
 for(const value of [null,{}, {status:'error'},{status:'none',request_status:'approved'},
  {status:'pending',can_upload:true},{status:'none',request_status:'pending',can_suggest:true},
  {status:'approved',state:'requested'},{status:'none',can_suggest:'true'}])assert.throws(()=>trackState(value));
 assert.equal(trackState({status:'none'}).state,'none','legacy response remains readable');
});
