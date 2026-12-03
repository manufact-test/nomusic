import fs from 'node:fs';
const [reportPath,contractPath]=process.argv.slice(2);
const report=JSON.parse(fs.readFileSync(reportPath,'utf8').replace(/^\uFEFF/,''));
const contract=JSON.parse(fs.readFileSync(contractPath));
const required=['vendor-installer-signature','inner-executable-signature-and-version','native-image-builder-staged','native-install-and-byte-exact-restore-sandbox'];
if (!contract.compatible || contract.baseline.digest!==contract.candidate.digest ||
 !required.every(x=>report.checks.includes(x)) || !/^5\.\d{1,4}\.\d{1,3}\.(?:r\d{5,12}|[0-9a-f]{20,64})$/.test(report.exeVersion) ||
 ![report.exeSha256,report.asarSha256].every(x=>/^[a-f0-9]{64}$/.test(x))) throw Error('AUTO_COMPATIBILITY_NOT_PROVEN');
const path='windows-companion/w24/compatibility/official-yandex-builds-v2.json';
const repo=process.env.GITHUB_REPOSITORY;
async function api(method,body) {
 const response=await fetch(`https://api.github.com/repos/${repo}/contents/${path}${method==='GET'?'?ref=main':''}`,{
 method,headers:{Authorization:`Bearer ${process.env.GH_TOKEN}`,Accept:'application/vnd.github+json'},body:body?JSON.stringify(body):undefined});
 if (!response.ok) throw Error(`CATALOG_PUBLISH_${response.status}`);
 return response.json();
}
const headResponse=await fetch(`https://api.github.com/repos/${repo}/git/ref/heads/main`,{
 headers:{Authorization:`Bearer ${process.env.GH_TOKEN}`,Accept:'application/vnd.github+json'}});
if (!headResponse.ok || (await headResponse.json()).object.sha!==process.env.CHECKED_SOURCE_COMMIT)
 throw Error('SOURCE_CHANGED_DURING_COMPATIBILITY_CHECK');
const old=await api('GET'),catalog=JSON.parse(Buffer.from(old.content,'base64'));
if(catalog.schema!==1 || catalog.purpose!=='celikom-windows-yandex-official-baselines' || catalog.builds.length>=128)throw Error('CATALOG_SCHEMA_INVALID');
const existing=catalog.builds.find(x=>x.version===report.exeVersion);
if (existing) {
 if(existing.exeSha256!==report.exeSha256 || existing.asarSha256!==report.asarSha256)throw Error('IMMUTABLE_PIN_CONFLICT');
} else {
 catalog.builds.push({version:report.exeVersion,exeSha256:report.exeSha256,asarSha256:report.asarSha256,status:'verified',
 proof:`https://github.com/${repo}/actions/runs/${process.env.GITHUB_RUN_ID}`});
 await api('PUT',{branch:'main',sha:old.sha,message:`Windows: automatically verify Yandex ${report.vendorVersion}`,
 content:Buffer.from(JSON.stringify(catalog,null,2)+'\n').toString('base64')});
}
console.log('W213_AUTOMATIC_COMPATIBILITY_PUBLISHED',report.exeVersion);
