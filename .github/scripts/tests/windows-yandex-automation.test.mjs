import {test} from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {spawnSync} from 'node:child_process';
import {pathToFileURL} from 'node:url';
const source='a'.repeat(40),exe='b'.repeat(64),asar='c'.repeat(64);
function publish({mismatch=false,conflict=false,advanced=false,ownership=true}={}) {
 const dir=fs.mkdtempSync(path.join(os.tmpdir(),'w213-publish-test-'));
 try {
  const report={exeVersion:'5.130.1.r22300000',vendorVersion:'5.130.1',exeSha256:exe,asarSha256:asar,
   checks:['vendor-installer-signature','inner-executable-signature-and-version','native-image-builder-staged','native-install-and-byte-exact-restore-sandbox']};
  const contract={schema:1,compatible:!mismatch,candidateArchiveSha256:asar,sourceOwnershipSmokePassed:ownership,
   hookContractEqual:!mismatch,hookSmokePassed:true,hookBaselineSha256:exe,hookCandidateSha256:exe,
   baseline:{digest:'same',modules:2,roots:1},candidate:{digest:'same',modules:2,roots:1}};
  fs.writeFileSync(path.join(dir,'report.json'),JSON.stringify(report));
  fs.writeFileSync(path.join(dir,'contract.json'),JSON.stringify(contract));
  const catalog={schema:1,purpose:'celikom-windows-yandex-official-baselines',builds:conflict ?
   [{version:report.exeVersion,exeSha256:'0'.repeat(64),asarSha256:asar}]:[]};
  const mock=`import fs from 'node:fs';
const calls=[];process.on('exit',()=>fs.writeFileSync(${JSON.stringify(path.join(dir,'calls.json'))},JSON.stringify(calls)));
globalThis.fetch=async (url,options={})=>{
 const pathname=new URL(url).pathname.replace('/repos/test/repo/','');
 const method=options.method||'GET',body=options.body?JSON.parse(options.body):null;
 calls.push({path:pathname,method,body});
 let value;
 if(pathname==='git/ref/heads/main')value={object:{sha:${JSON.stringify(advanced?'d'.repeat(40):source)}}};
 else if(pathname.startsWith('contents/'))value={sha:'old',content:Buffer.from(${JSON.stringify(JSON.stringify(catalog))}).toString('base64')};
 else if(pathname==='git/commits/${source}')value={tree:{sha:'oldtree'}};
 else if(pathname==='git/trees')value={sha:'newtree'};
 else if(pathname==='git/commits')value={sha:'newcommit'};
 else if(pathname==='git/refs/heads/main')value={object:{sha:'newcommit'}};
 else throw Error('UNEXPECTED_API');
 return {ok:true,status:200,json:async()=>value};
};`;
  fs.writeFileSync(path.join(dir,'mock.mjs'),mock);
  const result=spawnSync(process.execPath,['--import',pathToFileURL(path.join(dir,'mock.mjs')).href,
   '.github/scripts/windows-yandex-publish-catalog.mjs',path.join(dir,'report.json'),path.join(dir,'contract.json')],{
   env:{...process.env,GITHUB_REPOSITORY:'test/repo',GH_TOKEN:'synthetic-test',CHECKED_SOURCE_COMMIT:source,GITHUB_RUN_ID:'123'},encoding:'utf8'});
  return {status:result.status,stderr:result.stderr,calls:JSON.parse(fs.readFileSync(path.join(dir,'calls.json')))};
 } finally { fs.rmSync(dir,{recursive:true,force:true}); }
}
test('passing automatic checks append only catalog with exact tested parent and non-forced main update',()=>{
 const result=publish();assert.equal(result.status,0,result.stderr);
 const tree=result.calls.find(x=>x.path==='git/trees');
 assert.equal(tree.body.tree.length,1);
 assert.equal(tree.body.tree[0].path,'windows-companion/w24/compatibility/official-yandex-builds-v3.json');
 const catalog=JSON.parse(tree.body.tree[0].content);
 assert.equal(catalog.builds[0].exeSha256,exe);
 const commit=result.calls.find(x=>x.path==='git/commits');assert.deepEqual(commit.body.parents,[source]);
 const update=result.calls.find(x=>x.path==='git/refs/heads/main');assert.equal(update.body.force,false);
});
test('failed compatibility makes no publication requests',()=>{
 for(const options of [{mismatch:true},{ownership:false}]) {
  const result=publish(options);assert.notEqual(result.status,0);assert.equal(result.calls.length,0);
 }
});
test('concurrent source changes and immutable pin conflicts never write',()=>{
 for(const options of [{advanced:true},{conflict:true}]) {
  const result=publish(options);assert.notEqual(result.status,0);
  assert.ok(result.calls.every(x=>x.method==='GET'));
 }
});
