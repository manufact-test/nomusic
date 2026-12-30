// Publish informational progress on a separate branch, never on customer stable.
import fs from 'node:fs';
const [state,version,reason='']=process.argv.slice(2);
if (!['discovered','downloading','checking','publishing','ready','failed'].includes(state) ||
 !/^5\.\d{1,4}\.\d{1,3}$/.test(version) || !/^[A-Z0-9_]{0,80}$/.test(reason)) throw Error('STATUS_INVALID');
const repo=process.env.GITHUB_REPOSITORY,token=process.env.GH_TOKEN;
async function api(path,method='GET',body) {
 const r=await fetch(`https://api.github.com/repos/${repo}/${path}`,{method,
  headers:{Authorization:`Bearer ${token}`,Accept:'application/vnd.github+json','X-GitHub-Api-Version':'2022-11-28'},
  body:body ? JSON.stringify(body):undefined});
 if (!r.ok) {const err=new Error(`STATUS_API_${r.status}`);err.status=r.status;throw err;}
 return r.status===204?null:r.json();
}
const branch='windows-yandex-status';
try { await api(`git/ref/heads/${branch}`); }
catch(e) {
 if(e.status!==404)throw e;
 const head=await api('git/ref/heads/main');
 try { await api('git/refs','POST',{ref:`refs/heads/${branch}`,sha:head.object.sha}); }
 catch(e) { if(e.status!==422)throw e; }
}
let old=null;
try {old=await api(`contents/status.json?ref=${branch}`);}catch(e){if(e.status!==404)throw e;}
if (old) {
 const previous=JSON.parse(Buffer.from(old.content,'base64'));
 if (previous.vendorVersion===version && state==='discovered' &&
     ['downloading','checking','publishing'].includes(previous.state) &&
     Date.now()-Date.parse(previous.updatedAt)<45*60000) {
   console.log('W213_VERIFICATION_ALREADY_RUNNING'); process.exit(0);
 }
 if (previous.vendorVersion===version && previous.state==='ready' && state==='failed') {
   console.log('W213_VERIFIED_RESULT_RETAINED'); process.exit(0);
 }
}
const now=new Date(), started=process.env.WATCH_STARTED_AT || now.toISOString();
const doc={schema:1,vendorVersion:version,state,updatedAt:now.toISOString(),startedAt:started,
 retryAt:new Date(now.getTime()+5*60000).toISOString(),reasonCode:reason};
await api('contents/status.json','PUT',{branch,message:`Yandex ${version}: ${state}`,
 ...(old?{sha:old.sha}:{}),content:Buffer.from(JSON.stringify(doc,null,2)+'\n').toString('base64')});
console.log(`W213_STATUS_PUBLISHED ${version} ${state}`);
