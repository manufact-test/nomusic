// One-time, root-approved 71 prerequisite for a real 71 -> 72 OTA.
// Never changes stable/current, public latest, owner downloads or a signed byte.
import {createHash} from "node:crypto";
import {constants,createReadStream} from "node:fs";
import {lstat,readFile,readlink,readdir,mkdir,mkdtemp,chmod,copyFile,rename,rm,rmdir} from "node:fs/promises";
import {join,resolve} from "node:path";
import {pathToFileURL} from "node:url";
import {verifyPreparedStableRelease} from "./windows-stable-release-verify.mjs";
import {verifyExistingStableLatest} from "./windows-stable-existing-latest.mjs";

const VERSION="0.24.71", SEQUENCE=18;
const FLOOR_VERSION="0.24.70", FLOOR_SEQUENCE=17;
const EXPECTED_PIN_HASH="46b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95";
const fail=code=>{throw Error("WINDOWS_IMMUTABLE_71_"+code);};
const hash=x=>createHash("sha256").update(x).digest("hex");
async function fileHash(path){const h=createHash("sha256");for await(const chunk of createReadStream(path))h.update(chunk);return h.digest("hex");}
async function info(path){return lstat(path).catch(e=>{if(e.code==="ENOENT")return null;throw e;});}
async function directory(path,uid,privateOnly=false){
  const s=await info(path);
  if(!s||!s.isDirectory()||s.uid!==uid||
     (s.mode & (privateOnly?0o077:0o022))) fail("UNSAFE_DIRECTORY");
}
async function file(path,uid,max){
  const s=await info(path);
  if(!s||!s.isFile()||s.uid!==uid||s.nlink!==1||
     (s.mode & 0o022)||s.size<1||s.size>max)fail("UNSAFE_FILE");
}
async function assertCurrent70(root,uid,pin){
  const current=await info(join(root,"current"));
  if(!current?.isSymbolicLink()||current.uid!==uid||
     await readlink(join(root,"current"))!=="versions/"+FLOOR_VERSION)
    fail("PUBLIC_CURRENT_NOT_70");
  const old=join(root,"versions",FLOOR_VERSION);
  await directory(old,uid);
  await file(join(old,"manifest.json"),uid,16384);
  await file(join(old,"manifest.json.sig"),uid,80);
  const bytes=await readFile(join(old,"manifest.json"));
  const sig=await readFile(join(old,"manifest.json.sig"));
  const proof=verifyExistingStableLatest(bytes,sig,{
    origin:"https://celikom.com",pinnedPublicKeyDerBase64:pin
  });
  const doc=JSON.parse(bytes.toString("utf8"));
  if(doc.version!==FLOOR_VERSION||proof.sequence!==FLOOR_SEQUENCE)
    fail("PUBLIC_FLOOR_UNEXPECTED");
  return hash(bytes);
}
export async function stageImmutable71({source,root,pinnedPublicKeyDerBase64,
  expectedPinSha256=EXPECTED_PIN_HASH,uid=process.getuid()}){
  source=resolve(source);root=resolve(root);
  if(source===root||source.startsWith(root+"/")||root.startsWith(source+"/"))
    fail("OVERLAPPING_ROOTS");
  await directory(source,uid,true);
  await directory(join(source,VERSION),uid,true);
  await directory(root,uid);
  await directory(join(root,"versions"),uid);
  const pin=Buffer.from(pinnedPublicKeyDerBase64||"","base64");
  if(hash(pin)!==expectedPinSha256)fail("PUBLIC_PIN_MISMATCH");
  // Even a test pin has to verify a genuine P-256 signature.
  const verified=await verifyPreparedStableRelease(source,{
    origin:"https://celikom.com",version:VERSION,sequence:SEQUENCE,
    pinnedPublicKeyDerBase64
  });
  const lock=join(root,".publish-lock");
  await mkdir(lock,{mode:0o700}); // same lock as normal promotion
  let stage;
  try{
    const originalFloorSha=await assertCurrent70(root,uid,pinnedPublicKeyDerBase64);
    const target=join(root,"versions",VERSION);
    const exe="CELIKOM-Windows-"+VERSION+".exe";
    const files=[["manifest.json",16384],["manifest.json.sig",80],[exe,125000000]];
    const existing=await info(target);
    if(existing){
      await directory(target,uid);
      const names=(await readdir(target)).sort();
      if(JSON.stringify(names)!==JSON.stringify(files.map(x=>x[0]).sort()))
        fail("IMMUTABLE_EXISTS_CONFLICT");
      for(const [name,max] of files){
        await file(join(target,name),uid,max);
        if(await fileHash(join(source,VERSION,name))!==await fileHash(join(target,name)))
          fail("IMMUTABLE_EXISTS_CONFLICT");
      }
    }else{
      stage=await mkdtemp(join(root,".immutable-71-incoming-"));
      await chmod(stage,0o700);
      for(const [name,max] of files){
        const src=join(source,VERSION,name);
        await file(src,uid,max);
        await copyFile(src,join(stage,name),constants.COPYFILE_EXCL);
        if(await fileHash(src)!==await fileHash(join(stage,name)))
          fail("COPY_MISMATCH");
        await chmod(join(stage,name),0o644);
      }
      await chmod(stage,0o755);
      await rename(stage,target);stage=null;
    }
    const finalFloorSha=await assertCurrent70(root,uid,pinnedPublicKeyDerBase64);
    if(finalFloorSha!==originalFloorSha)fail("PUBLIC_FLOOR_CHANGED");
    return {version:VERSION,sequence:SEQUENCE,sha256:verified.packageSha256,
      publicCurrent:FLOOR_VERSION,publicSequence:FLOOR_SEQUENCE,onlyImmutable:true};
  }finally{
    if(stage)await rm(stage,{recursive:true,force:true});
    await rmdir(lock);
  }
}

if(process.argv[1]&&import.meta.url===pathToFileURL(resolve(process.argv[1])).href){
  const root="/srv/celikom-releases/windows/stable";
  const source="/root/celikom-release-import/windows-0.24.71";
  const pinPath="/root/celikom-secrets/windows-stable-public.der";
  if(process.getuid()!==0||process.argv.length!==2)fail("ROOT_ONLY_NO_ARGS");
  for(const p of ["/root","/root/celikom-release-import",
    "/root/celikom-secrets","/srv","/srv/celikom-releases",
    "/srv/celikom-releases/windows"])await directory(p,0);
  await file(pinPath,0,256);
  const key=await readFile(pinPath);
  if(hash(key)!==EXPECTED_PIN_HASH)fail("PUBLIC_PIN_MISMATCH");
  const proof=await stageImmutable71({
    source,root,pinnedPublicKeyDerBase64:key.toString("base64"),uid:0
  });
  console.log("WINDOWS_IMMUTABLE_71_BACKFILL_READY",JSON.stringify(proof));
}
