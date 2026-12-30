import test from "node:test";
import assert from "node:assert/strict";
import {generateKeyPairSync,sign,createHash} from "node:crypto";
import {mkdtemp,mkdir,writeFile,readFile,readlink,rm,symlink,readdir} from "node:fs/promises";
import {join} from "node:path";
import {tmpdir} from "node:os";
import {promoteLocalFeed} from "../windows-stable-publish-floki.mjs";
import {stageImmutable71} from "../windows-stable-immutable-71-backfill.mjs";

const sha=x=>createHash("sha256").update(x).digest("hex");
const origin="https://celikom.com";
test("W228 root 71 immutable-only stage never touches signed public 70 latest",async t=>{
  if(process.platform==="win32")return t.skip("POSIX root file modes required");
  const dir=await mkdtemp(join(tmpdir(),"windows-71-immutable-"));
  t.after(()=>rm(dir,{recursive:true,force:true}));
  const root=join(dir,"stable");await mkdir(root,{mode:0o755});
  const pair=generateKeyPairSync("ec",{namedCurve:"prime256v1"});
  const key=pair.publicKey.export({format:"der",type:"spki"});
  const pinnedPublicKeyDerBase64=key.toString("base64");
  const expectedPinSha256=sha(key);
  async function fixture(name,version,sequence){
    const source=join(dir,name);
    await mkdir(source,{mode:0o700});
    await mkdir(join(source,version),{mode:0o700});
    const app="CELIKOM-Windows-"+version+".exe";
    const bytes=Buffer.alloc(11000,sequence);
    const doc=Buffer.from(JSON.stringify({
      schema:2,channel:"stable",publisher:"CELIKOM",version,sequence,
      packageUrl:origin+"/CELIKOM/Windows/Updates/stable/"+version+"/"+app,
      packageSize:bytes.length,sha256:sha(bytes),
      publishedAt:new Date(Date.now()-60000).toISOString(),
      expiresAt:new Date(Date.now()+86400000).toISOString(),
      minimumVersion:null,mandatory:false,notes:"",rollback:null,
      applicationSha256:"1".repeat(64),nativeHostSha256:"2".repeat(64),
      rendererSha256:"3".repeat(64),supervisorSha256:"4".repeat(64)
    }));
    const signature=sign("sha256",doc,{key:pair.privateKey,dsaEncoding:"der"});
    for(const [name,value] of [
      ["latest.json",doc],["latest.json.sig",signature],
      ["manifest-public-key.der",key], [version+"/manifest.json",doc],
      [version+"/manifest.json.sig",signature],[version+"/"+app,bytes]
    ])await writeFile(join(source,name),value,{mode:0o600});
    return {source,root,version,sequence,pinnedPublicKeyDerBase64,
      expectedPinSha256,app,doc,bytes};
  }
  const old=await fixture("public-70","0.24.70",17);
  await promoteLocalFeed(old);
  const oldCurrent=await readlink(join(root,"current"));
  const oldManifest=await readFile(join(root,"current","manifest.json"));
  const currentLatest=await readFile(join(root,"current","manifest.json.sig"));
  const candidate=await fixture("owner-71","0.24.71",18);
  const staged=await stageImmutable71(candidate);
  assert.deepEqual({version:staged.version,sequence:staged.sequence,
    publicCurrent:staged.publicCurrent,publicSequence:staged.publicSequence,onlyImmutable:staged.onlyImmutable},
    {version:"0.24.71",sequence:18,publicCurrent:"0.24.70",
      publicSequence:17,onlyImmutable:true});
  assert.equal(await readlink(join(root,"current")),oldCurrent);
  assert.deepEqual(await readFile(join(root,"current","manifest.json")),oldManifest);
  assert.deepEqual(await readFile(join(root,"current","manifest.json.sig")),currentLatest);
  assert.deepEqual((await readdir(join(root,"versions","0.24.71"))).sort(),
    ["manifest.json","manifest.json.sig",candidate.app].sort());
  assert.deepEqual(await readFile(join(root,"versions","0.24.71",candidate.app)),candidate.bytes);
  const repeated=await stageImmutable71(candidate);
  assert.equal(repeated.onlyImmutable,true);
  const tampered=await fixture("tampered-71","0.24.71",18);
  await writeFile(join(tampered.source,tampered.version,tampered.app),Buffer.alloc(11000,0));
  await assert.rejects(()=>stageImmutable71(tampered),/MANIFEST_POLICY_INVALID/);
  const wrongKey=await fixture("wrong-key","0.24.71",18);
  await assert.rejects(()=>stageImmutable71({...wrongKey,expectedPinSha256:"0".repeat(64)}),
    /PUBLIC_PIN_MISMATCH/);
  const other=await fixture("other-71","0.24.71",18);
  await writeFile(join(other.source,other.version,"manifest.json"),"fake");
  await assert.rejects(()=>stageImmutable71(other));
  await rm(join(root,"versions","0.24.71",candidate.app));
  await symlink(join(candidate.source,candidate.version,candidate.app),
    join(root,"versions","0.24.71",candidate.app));
  await assert.rejects(()=>stageImmutable71(candidate),/UNSAFE_FILE/);
  assert.equal(await readlink(join(root,"current")),oldCurrent);
});
