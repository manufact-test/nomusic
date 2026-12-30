// Analysis-only reproducer of KNOWN BAD .88 behavior. Passing means defects
// reproduced, not repaired. Convert into expected-correct product regressions
// before implementing W215. No app/runtime source is modified by this script.
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {fileURLToPath,pathToFileURL} from 'node:url';
import {spawnSync} from 'node:child_process';
const root=fileURLToPath(new URL('../../../',import.meta.url));
const w23=path.join(root,'windows-companion/w23');
function run(args,cwd=root) {
  const r=spawnSync(process.execPath,args,{cwd,stdio:'inherit'});
  if(r.status!==0)throw Error('W215_REPRO_FAILED');
}
run(['build.mjs'],w23);
const source=fs.readFileSync(path.join(w23,'renderer-relay.test.mjs'),'utf8');
const prefix=source.slice(0,source.indexOf('test("real bundled')).replace(
  'new URL("./dist/renderer.js", import.meta.url)',JSON.stringify(path.join(w23,'dist/renderer.js')));
let body=source.slice(source.indexOf('test("W210 natural'));
body=body.slice(0,body.indexOf('\n});')+4);
if(!prefix||!body.includes('natural current mapping'))throw Error('W215_FIXTURE_CHANGED');
const oldAssertion='  assert.ok(!r.window.__celikomBridgeNativeDrainDiagnostics().some(x=>x[0]==="SOURCE_DEFERRED_PROMOTED"&&x[1]==="456"));';
const newAssertion=oldAssertion.replace('assert.ok(!','assert.ok(');
const finalAssertion='  await new Promise(resolve=>setTimeout(resolve,1100));\n  assert.equal(player.reloadReasons.length,1);\n  console.log("W215_KNOWN_BAD_REDUNDANT_RELOAD",JSON.stringify(player.reloadReasons));';
const loading=body.replace('W210 natural current mapping consumes waiting VPN deferred candidate','W215 known bad: natural mapping while Loading leaves deferred work')
  .replace('  const natural=new r.Resource()','  player.snapshot.playerState.status.value="loading";\n  const natural=new r.Resource()')
  .replace('  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),"456");',
    '  player.snapshot.playerState.status.value="playing";\n  assert.equal(r.window.__celikomBridgeNativeMappedCurrentTrackId(),"456");')
  .replace(oldAssertion,newAssertion).replace('  assert.deepEqual(player.reloadReasons,[]);',finalAssertion);
const promoted=body.replace('W210 natural current mapping consumes waiting VPN deferred candidate','W215 known bad: already scheduled recovery survives natural mapping')
  .replace('  const natural=new r.Resource()',
    '  r.window.__celikomBridgeNativeSetState({enabled:true,signedIn:true,apiOrigin:origin,networkRecoveryPending:false});\n  r.window.__celikomBridgeNativeCheckDeferred();\n  const natural=new r.Resource()')
  .replace(oldAssertion,newAssertion).replace('  assert.deepEqual(player.reloadReasons,[]);',finalAssertion);
const adapterUrl=pathToFileURL(path.join(root,'windows-companion/w22/native-resource-adapter.mjs')).href;
const prefetch=`import assert from 'node:assert/strict';
import {createNativeResourceAdapter} from ${JSON.stringify(adapterUrl)};
const origin='https://api.celikom.example', replies=new Map(),signals=new Map();
const expiry=Math.floor((Date.now()+120000)/1000);
const grant=id=>({trackId:id,approved:true,entitled:true,mimeType:'audio/mpeg',expiresAt:expiry*1000,audioUrl:origin+'/api/v1/audio/'+id+'?token='+'a'.repeat(64)+'&expires='+expiry});
const adapter=createNativeResourceAdapter({allowedOrigin:origin,resolve:(id,signal)=>new Promise(resolve=>{replies.set(id,resolve);signals.set(id,signal);})});
class Resource{async getFileInfo({trackId}){return{downloadInfo:{trackId,url:'https://official.yandex.example/'+trackId,urls:['https://official.yandex.example/'+trackId],codec:'aac'}};}}
adapter.attach(Resource.prototype);adapter.enable();
const resource=new Resource();const a=resource.getFileInfo({trackId:'123'});await new Promise(r=>setImmediate(r));
const b=resource.getFileInfo({trackId:'456'});await new Promise(r=>setImmediate(r));
assert.equal(signals.get('123').aborted,true);
replies.get('123')(grant('123'));replies.get('456')(grant('456'));
const [ar,br]=await Promise.all([a,b]);
assert.equal(ar.downloadInfo.url,'https://official.yandex.example/123');
assert.ok(br.downloadInfo.url.startsWith(origin));
console.log('W215_KNOWN_BAD_PREFETCH_CANCELS_A',{aAborted:true,aReturnedOriginal:true,bMapped:true});adapter.dispose();
`;
const temporary=fs.mkdtempSync(path.join(os.tmpdir(),'celikom-w215-repro-'));
try {
  for(const [name,content] of [['loading',prefix+loading],['promoted',prefix+promoted],['prefetch',prefetch]]) {
    const file=path.join(temporary,name+'.mjs');fs.writeFileSync(file,content+'\n');
    run(name==='prefetch'?[file]:['--test',file]);
  }
  console.log('W215_ALL_THREE_KNOWN_DEFECTS_REPRODUCED');
} finally {fs.rmSync(temporary,{recursive:true,force:true});}
