import test from 'node:test';
import assert from 'node:assert/strict';
import {createAuthBroker} from '../dist/unpacked/auth/auth-broker.js';
import {createApiBroker} from '../dist/unpacked/api/api-broker.js';
const json=(value,status=200)=>new Response(JSON.stringify(value),{status,headers:{'content-type':'application/json'}});
const grant={allowed:true,source:'promo',reason:'promo_active',valid_until:null};
function fixture(mode='resolve') {
 let secret={user:{id:4,email:'test@example.org'},access_token:'a'.repeat(64),refresh_token:'b'.repeat(64)};
 const calls=[],local={};let expired=false,refreshes=0,writes=0;
 const api={runtime:{id:'test',getManifest:()=>({version:'0.4.101'})},storage:{local:{get:async k=>({[k]:local[k]}),set:async v=>Object.assign(local,v)}}};
 const fetch=async(url,opts)=>{
  const path=new URL(url).pathname,token=opts.headers.Authorization;calls.push({path,token});
  if(path.endsWith('/auth/refresh')){refreshes++;if(mode==='revoked')return json({error:'invalid_session'},401);return json({...secret,access_token:'c'.repeat(64),refresh_token:'d'.repeat(64)});}
  if(path.endsWith('/auth/me'))return json({user:secret.user});
  if(path.endsWith('/entitlement')){
   if(mode==='entitlement'&&!expired){expired=true;return json({error:'invalid_session'},401);}
   return json(mode==='denied'?{...grant,allowed:false,source:'none',reason:'trial_expired'}:grant);
  }
  if(path.endsWith('/config'))return json({api_version:1,maintenance:false,features:{replacements:true,auth:true},minimum_extension_version:'0.4.0'});
  if(path.endsWith('/resolve')){
   if(mode==='forbidden')return json({error:'access_denied'},403);
   if(mode==='always401'||token==='Bearer '+'a'.repeat(64))return json({error:'invalid_session'},401);
   return json({found:false,retry_after_seconds:15});
  }
  if(path.endsWith('/support')){writes++;return json({error:'invalid_session'},401);}
  throw Error(path);
 };
 const store={get:async()=>secret,set:async v=>{secret=v},clear:async()=>{secret=null}};
 const auth=createAuthBroker(api,{store,fetch,readConfig:async()=>({baseUrl:'https://test.example'})});
 const broker=createApiBroker(api,{fetch,readConfig:async()=>({baseUrl:'https://test.example'}),withAccess:auth.withEntitledAccess,withReadAccess:auth.withEntitledReadAccess});
 const resolve=()=>broker({service:'yandex',trackId:'123'}, {id:'test',url:'https://music.yandex.ru/'});
 return {auth,resolve,calls,store,get refreshes(){return refreshes},get writes(){return writes}};
}
test('resolve read recovers once when token expires after successful account and entitlement checks',async()=>{
 const f=fixture();assert.equal((await f.resolve()).ok,true);assert.equal(f.refreshes,1);
 assert.equal(f.calls.filter(c=>c.path.endsWith('/resolve')).length,2);
});
test('entitlement read recovers a token that expires after auth/me without disabling playback',async()=>{
 const f=fixture('entitlement');assert.deepEqual(await f.auth.entitlement(),grant);assert.equal(f.refreshes,1);
});
test('real entitlement rejection is preserved without refresh or resolve',async()=>{
 const f=fixture('forbidden');const result=await f.resolve();assert.equal(result.error,'api_forbidden');assert.equal(f.refreshes,0);
});
test('support POST is never replayed or used to refresh after a rejected token',async()=>{
 const f=fixture();const result=await f.auth.perform('support-send',{kind:'general',message:'test',request_key:crypto.randomUUID()});
 assert.equal(result.error,'invalid_session');assert.equal(f.writes,1);assert.equal(f.refreshes,0);
});
test('an actual entitlement denial never requests a replacement or refreshes',async()=>{
 const f=fixture('denied');assert.equal((await f.resolve()).error,'api_forbidden');assert.equal(f.refreshes,0);
 assert.equal(f.calls.some(c=>c.path.endsWith('/resolve')),false);
});
test('revoked refresh ends recovery without looping or receiving an asset',async()=>{
 const f=fixture('revoked');assert.equal((await f.resolve()).error,'api_access_missing');assert.equal(f.refreshes,1);
 assert.equal(f.calls.filter(c=>c.path.endsWith('/resolve')).length,1);
});
test('a second resolve rejection is final and never creates an infinite refresh loop',async()=>{
 const f=fixture('always401');assert.equal((await f.resolve()).error,'api_access_denied');assert.equal(f.refreshes,1);
 assert.equal(f.calls.filter(c=>c.path.endsWith('/resolve')).length,2);
});
test('concurrent expired reads share one refresh and both recover',async()=>{
 const f=fixture();const results=await Promise.all([f.resolve(),f.resolve()]);
 assert.ok(results.every(r=>r.ok));assert.equal(f.refreshes,1);
});
test('refresh and recovery reasons survive a new broker without credentials in the journal',async()=>{
 const f=fixture();await f.resolve();const rows=await f.auth.accessDiagnostics();
 assert.ok(rows.some(r=>r.state==='read_retry'));assert.ok(rows.some(r=>r.state==='refresh_ok'));
 assert.ok(rows.every(r=>Object.keys(r).sort().join(',')==='at,reason,state'));
});
