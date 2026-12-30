import fs from 'node:fs';
const [reportPath,contractPath]=process.argv.slice(2);
const report=JSON.parse(fs.readFileSync(reportPath,'utf8').replace(/^\uFEFF/,''));
const contract=JSON.parse(fs.readFileSync(contractPath));
const required=['vendor-installer-signature','inner-executable-signature-and-version','native-image-builder-staged','native-install-and-byte-exact-restore-sandbox'];
if (contract.schema!==1 || !contract.compatible || !contract.hookContractEqual || !contract.hookSmokePassed || !contract.sourceOwnershipSmokePassed ||
 contract.hookBaselineSha256!==contract.hookCandidateSha256 ||
 !/^[a-f0-9]{64}$/.test(contract.hookCandidateSha256 || '') ||
 contract.candidateArchiveSha256!==report.asarSha256 ||
 ![contract.baseline.modules,contract.candidate.modules,contract.baseline.roots,contract.candidate.roots].every(x=>Number.isSafeInteger(x)&&x>0) ||
 !required.every(x=>report.checks.includes(x)) || !/^5\.\d{1,4}\.\d{1,3}\.(?:r\d{5,12}|[0-9a-f]{20,64})$/.test(report.exeVersion) ||
 ![report.exeSha256,report.asarSha256].every(x=>/^[a-f0-9]{64}$/.test(x))) throw Error('AUTO_COMPATIBILITY_NOT_PROVEN');
const path='windows-companion/w24/compatibility/official-yandex-builds-v3.json';
const repo=process.env.GITHUB_REPOSITORY;
async function api(endpoint,method='GET',body) {
 const response=await fetch(`https://api.github.com/repos/${repo}/${endpoint}`,{
 method,headers:{Authorization:`Bearer ${process.env.GH_TOKEN}`,Accept:'application/vnd.github+json'},body:body?JSON.stringify(body):undefined});
 if (!response.ok) throw Error(`CATALOG_PUBLISH_${response.status}`);
 return response.json();
}
const source=process.env.CHECKED_SOURCE_COMMIT;
if (!/^[a-f0-9]{40}$/.test(source || '') || (await api('git/ref/heads/main')).object.sha!==source)
 throw Error('SOURCE_CHANGED_DURING_COMPATIBILITY_CHECK');
const old=await api(`contents/${path}?ref=${source}`),catalog=JSON.parse(Buffer.from(old.content,'base64'));
if(catalog.schema!==1 || catalog.purpose!=='celikom-windows-yandex-official-baselines' || catalog.builds.length>=128)throw Error('CATALOG_SCHEMA_INVALID');
const existing=catalog.builds.find(x=>x.version===report.exeVersion);
if (existing) {
 if(existing.exeSha256!==report.exeSha256 || existing.asarSha256!==report.asarSha256)throw Error('IMMUTABLE_PIN_CONFLICT');
} else {
 catalog.builds.push({version:report.exeVersion,exeSha256:report.exeSha256,asarSha256:report.asarSha256,status:'verified',
 proof:`https://github.com/${repo}/actions/runs/${process.env.GITHUB_RUN_ID}`});
 const parent=await api(`git/commits/${source}`);
 const tree=await api('git/trees','POST',{base_tree:parent.tree.sha,
  tree:[{path,mode:'100644',type:'blob',content:JSON.stringify(catalog,null,2)+'\n'}]});
 const commit=await api('git/commits','POST',{message:`Windows: automatically verify Yandex ${report.vendorVersion}`,
  tree:tree.sha,parents:[source]});
 // The new commit is a child of the exact tested source. A concurrent main
 // update makes this non-fast-forward, so GitHub rejects it without overwrites.
 await api('git/refs/heads/main','PATCH',{sha:commit.sha,force:false});
}
console.log('W213_AUTOMATIC_COMPATIBILITY_PUBLISHED',report.exeVersion);
