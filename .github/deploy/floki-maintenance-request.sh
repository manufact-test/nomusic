#!/bin/bash
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
# A1-556: import the exact approved 100.30 artifacts from GitHub and publish through Floki root.
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
[[ -n "${CELIKOM_A1_GH_READ_TOKEN:-}" ]]

MIRROR=/home/celikom-mirror/github-mirror.git
CONSUMER=/usr/local/lib/celikom-android-a1/consumer.py
TIMER=celikom-android-a1-497.timer
SERVICE=celikom-android-a1-497.service

EXPECTED_MAIN=$(/usr/bin/python3 - <<'PY'
import base64,json,os,re,urllib.request
repo='manufact-test/nomusic'
base='https://api.github.com/repos/'+repo
headers={'Authorization':'Bearer '+os.environ['CELIKOM_A1_GH_READ_TOKEN'],
 'Accept':'application/vnd.github+json','X-GitHub-Api-Version':'2022-11-28',
 'User-Agent':'CELIKOM-A1-497-Root-Publisher'}
def get(path):
 req=urllib.request.Request(base+path,headers=headers)
 with urllib.request.urlopen(req,timeout=35) as r:
  assert r.status==200
  raw=r.read(2_000_001)
 assert len(raw)<=2_000_000
 return json.loads(raw)
main=get('/git/ref/heads/main')['object']['sha']
assert re.fullmatch(r'[a-f0-9]{40}',main)
def run(i,branch,sha,path):
 x=get('/actions/runs/'+str(i))
 assert x.get('id')==i and x.get('status')=='completed' and x.get('conclusion')=='success'
 assert x.get('run_attempt')==1 and x.get('head_branch')==branch and x.get('head_sha')==sha
 assert x.get('head_repository',{}).get('full_name')==repo and x.get('path','').split('@')[0]==path
run(51801254311,'main','28301a0294aa3661562d6f3fddf52a1e604a5be3','.github/workflows/android-a1-497-owner-private.yml')
run(51806296281,'main','ad9fa6c704c5372c455b36a2b9c2029740843a00','.github/workflows/android-a1-497-owner-stage.yml')
run(51806904475,'feature/android-main-update-center-20261220','57d51d7f8bbd87f16cf8025140375cabfcc57f2c','.github/workflows/android-a1-497-protected-promotion.yml')
approvals=get('/actions/runs/51806904475/approvals')
assert isinstance(approvals,list) and any(
 x.get('state')=='approved' and (x.get('user') or {}).get('login')=='manufact-test'
 and any(e.get('name')=='android-stable-production' for e in x.get('environments',[]))
 for x in approvals)
marker=get('/contents/.github/release/android-a1-customer-stable.json?ref=main')
assert marker.get('encoding')=='base64'
record=json.loads(base64.b64decode(marker['content'],validate=False))
assert record=={'schema':1,'channel':'stable','approved':{
 'version_code':24025658,'sha256':'8057637fb2dfd353dd7f165fbe3b5d5f995857bebed42796af3a70df37bfdcc4',
 'source_run':51801254311,'approval_run':51806904475,'owner_accepted':True}}
print(main)
PY
)
[[ "$EXPECTED_MAIN" =~ ^[a-f0-9]{40}$ ]]
echo "A1_556_EXACT_BUILDER_VERIFIER_OWNER_APPROVAL_PASS $EXPECTED_MAIN"

/usr/bin/systemctl start celikom-mirror-sync.service
mirror_main=$(/usr/bin/git -c safe.directory="$MIRROR" --git-dir="$MIRROR" rev-parse refs/heads/main)
[[ "$mirror_main" == "$EXPECTED_MAIN" ]]
source_sha=$(/usr/bin/git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show refs/heads/main:.github/scripts/floki-a1-497-release-root.py | sha256sum | awk '{print $1}')
[[ -f "$CONSUMER" && ! -L "$CONSUMER" ]]
[[ "$(stat -c '%u:%a' "$CONSUMER")" == "0:644" ]]
installed_sha=$(sha256sum "$CONSUMER" | awk '{print $1}')
[[ "$installed_sha" == "$source_sha" ]]
echo "A1_556_TRUSTED_MIRROR_AND_INSTALLED_ROOT_CONSUMER_MATCH $mirror_main $installed_sha"

[[ "$(/usr/bin/systemctl is-active "$TIMER")" == active ]]
/usr/bin/systemctl stop "$TIMER"
restart_timer() {
 local result=$?
 trap - EXIT
 /usr/bin/systemctl start "$TIMER" || result=1
 [[ "$(/usr/bin/systemctl is-active "$TIMER" 2>/dev/null || true)" == active ]] || result=1
 exit "$result"
}
trap restart_timer EXIT
state=unknown
for attempt in $(seq 1 180); do
 state=$(/usr/bin/systemctl is-active "$SERVICE" 2>/dev/null || true)
 case "$state" in active|activating|deactivating|reloading) sleep 1 ;; *) break ;; esac
done
case "$state" in
 active|activating|deactivating|reloading)
  echo A1_556_ROOT_SERVICE_DID_NOT_QUIESCE >&2
  exit 75
  ;;
esac

/usr/bin/python3 - <<'PY'
import base64,hashlib,json,os,shutil,stat,tempfile,urllib.parse,urllib.request,zipfile
from pathlib import Path
REPO='manufact-test/nomusic'
API='https://api.github.com/repos/'+REPO
TOKEN=os.environ['CELIKOM_A1_GH_READ_TOKEN']
CODE=24025658
SHA='8057637fb2dfd353dd7f165fbe3b5d5f995857bebed42796af3a70df37bfdcc4'
SIZE=72593446
BUILD_RUN=51801254311
BUILD_SHA='28301a0294aa3661562d6f3fddf52a1e604a5be3'
VERIFY_RUN=51806296281
VERIFY_SHA='ad9fa6c704c5372c455b36a2b9c2029740843a00'
APPROVAL_RUN=51806904475
APPROVAL_SHA='57d51d7f8bbd87f16cf8025140375cabfcc57f2c'
APPROVAL_BRANCH='feature/android-main-update-center-20261220'
BUILD_ARTIFACT=17854433760
BUILD_NAME='celikom-a1-497-24025658-update-center-owner-test-private'
BUILD_SIZE=52715084
BUILD_DIGEST='e627f7af25660b619c7bb8e90fbfa39d97d157fec5d1b134f781bfbb1d2f74c7'
VERIFY_ARTIFACT=17856906753
VERIFY_NAME='celikom-a1-497-24025658-exact-unpublished-ota-metadata'
VERIFY_SIZE=466
VERIFY_DIGEST='c1a192fe6085d799cf842301c572a2e3e51d5f6733e03b092098ae515526e6b5'
APK_NAME='CELIKOM-A1-497-24025658-UPDATE-CENTER-OWNER-CANDIDATE.apk'
CERT='048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf'
SPOOL=Path('/srv/celikom/ci-runner/runner/celikom-a1-497-spool')
def require(ok,why):
 if not ok: raise RuntimeError('A1_556_ROOT_IMPORT_'+why)
class StripAuthRedirect(urllib.request.HTTPRedirectHandler):
 def redirect_request(self,req,fp,code,msg,headers,newurl):
  u=urllib.parse.urlsplit(newurl)
  require(u.scheme=='https' and not u.username and not u.password,'UNSAFE_ARTIFACT_REDIRECT')
  return urllib.request.Request(newurl,headers={'User-Agent':'CELIKOM-A1-497-Root-Artifact-Importer','Accept-Encoding':'identity'})
opener=urllib.request.build_opener(StripAuthRedirect())
def api(path):
 req=urllib.request.Request(API+path,headers={'Authorization':'Bearer '+TOKEN,
  'Accept':'application/vnd.github+json','X-GitHub-Api-Version':'2022-11-28',
  'User-Agent':'CELIKOM-A1-497-Root-Artifact-Importer'})
 with opener.open(req,timeout=40) as r:
  require(r.status==200,'GITHUB_API_STATUS')
  raw=r.read(2*1024*1024+1)
 require(len(raw)<=2*1024*1024,'GITHUB_API_OVERSIZE')
 return json.loads(raw)
def verify_run(i,branch,sha,path):
 x=api('/actions/runs/'+str(i))
 require(x.get('id')==i and x.get('run_attempt')==1 and x.get('status')=='completed'
  and x.get('conclusion')=='success' and x.get('head_repository',{}).get('full_name')==REPO
  and x.get('head_branch')==branch and x.get('head_sha')==sha
  and x.get('path','').split('@')[0]==path,'SOURCE_RUN_IDENTITY')
def verify_artifact(i,name,size,digest,run,sha):
 data=api('/actions/runs/'+str(run)+'/artifacts?per_page=100')
 matches=[x for x in data.get('artifacts',[]) if x.get('id')==i]
 require(len(matches)==1,'ARTIFACT_COUNT_'+str(i))
 x=matches[0]
 require(x.get('name')==name and x.get('size_in_bytes')==size
  and x.get('expired') is False,'ARTIFACT_IDENTITY_'+str(i))
 print('A1_556_ARTIFACT_METADATA_PINNED',i,x.get('name'),x.get('size_in_bytes'),x.get('digest'))
def download(i,path,size,digest):
 req=urllib.request.Request(API+'/actions/artifacts/'+str(i)+'/zip',headers={
  'Authorization':'Bearer '+TOKEN,'Accept':'application/vnd.github+json',
  'User-Agent':'CELIKOM-A1-497-Root-Artifact-Importer'})
 h=hashlib.sha256(); total=0
 with opener.open(req,timeout=180) as r:
  require(r.status==200,'ARTIFACT_DOWNLOAD_STATUS')
  with path.open('xb') as out:
   while True:
    part=r.read(1024*1024)
    if not part: break
    total+=len(part); require(total<=size,'ARTIFACT_DOWNLOAD_OVERSIZE')
    h.update(part); out.write(part)
   out.flush(); os.fsync(out.fileno())
 actual=h.hexdigest()
 print('A1_556_ARTIFACT_ARCHIVE_RESULT',i,total,actual,'EXPECTED',size,digest)
 require(total==size and actual==digest,'ARTIFACT_ARCHIVE_DIGEST_'+str(i))
def extract(archive,name,dest,limit):
 with zipfile.ZipFile(archive,'r') as z:
  matches=[x for x in z.infolist() if x.filename==name]
  require(len(matches)==1,'ARTIFACT_MEMBER_COUNT')
  info=matches[0]; mode=(info.external_attr>>16)&0xffff
  require(not info.is_dir() and not stat.S_ISLNK(mode) and 0<info.file_size<=limit,'ARTIFACT_MEMBER_TYPE_OR_SIZE')
  total=0
  with z.open(info,'r') as src,dest.open('xb') as out:
   while True:
    part=src.read(1024*1024)
    if not part: break
    total+=len(part); require(total<=limit,'ARTIFACT_MEMBER_OVERSIZE'); out.write(part)
   out.flush(); os.fsync(out.fileno())
  require(total==info.file_size,'ARTIFACT_MEMBER_TRUNCATED')
def digest_file(p):
 h=hashlib.sha256()
 with p.open('rb') as f:
  while part:=f.read(1024*1024): h.update(part)
 return p.stat().st_size,h.hexdigest()
def validate_spool_file(p,uid,size,digest):
 s=p.lstat()
 require(stat.S_ISREG(s.st_mode) and s.st_uid==uid and stat.S_IMODE(s.st_mode)==0o600
  and digest_file(p)==(size,digest),'ROOT_SPOOL_FILE_MISMATCH')
def stage_root(apk,manifest,proof):
 s=SPOOL.lstat()
 require(stat.S_ISDIR(s.st_mode) and s.st_uid!=0 and stat.S_IMODE(s.st_mode)==0o700,'ROOT_SPOOL_DIRECTORY')
 uid,gid=s.st_uid,s.st_gid
 folder=SPOOL/f'a1-{CODE}-{SHA}'
 files=[(apk,APK_NAME,SIZE,SHA),(manifest,'manifest.json',None,None),(proof,'BUILD-PROVENANCE.json',None,None)]
 if folder.exists() or folder.is_symlink():
  fs=folder.lstat()
  require(stat.S_ISDIR(fs.st_mode) and fs.st_uid==uid and stat.S_IMODE(fs.st_mode)==0o700,'EXISTING_ROOT_SPOOL_FOLDER')
  for src,name,size,sha in files:
   actual=digest_file(src)
   if size is not None: require(actual==(size,sha),'LOCAL_APK_MISMATCH')
   validate_spool_file(folder/name,uid,actual[0],actual[1])
 else:
  require(sum(1 for _ in SPOOL.iterdir())<16,'ROOT_SPOOL_CAPACITY')
  temp=Path(tempfile.mkdtemp(prefix='.incoming-a1-556-',dir=str(SPOOL)))
  try:
   for src,name,size,sha in files:
    actual=digest_file(src)
    if size is not None: require(actual==(size,sha),'LOCAL_APK_MISMATCH')
    target=temp/name
    with src.open('rb') as inp,target.open('xb') as out:
     shutil.copyfileobj(inp,out,1024*1024); out.flush(); os.fsync(out.fileno())
    os.chown(target,uid,gid); os.chmod(target,0o600)
    validate_spool_file(target,uid,actual[0],actual[1])
   os.chown(temp,uid,gid); os.chmod(temp,0o700); os.rename(temp,folder)
   fd=os.open(SPOOL,os.O_RDONLY|os.O_DIRECTORY)
   try: os.fsync(fd)
   finally: os.close(fd)
  finally:
   if temp.exists(): shutil.rmtree(temp)
 print('A1_556_ROOT_SPOOL_EXACT_10030_ARTIFACT_STAGED',CODE,SHA)

verify_run(BUILD_RUN,'main',BUILD_SHA,'.github/workflows/android-a1-497-owner-private.yml')
verify_run(VERIFY_RUN,'main',VERIFY_SHA,'.github/workflows/android-a1-497-owner-stage.yml')
verify_run(APPROVAL_RUN,APPROVAL_BRANCH,APPROVAL_SHA,'.github/workflows/android-a1-497-protected-promotion.yml')
approvals=api('/actions/runs/'+str(APPROVAL_RUN)+'/approvals')
require(isinstance(approvals,list) and any(x.get('state')=='approved'
 and (x.get('user') or {}).get('login')=='manufact-test'
 and any(e.get('name')=='android-stable-production' for e in x.get('environments',[]))
 for x in approvals),'OWNER_DEPLOYMENT_APPROVAL')
marker=api('/contents/.github/release/android-a1-customer-stable.json?ref=main')
record=json.loads(base64.b64decode(marker.get('content',''),validate=False))
require(record=={'schema':1,'channel':'stable','approved':{'version_code':CODE,'sha256':SHA,
 'source_run':BUILD_RUN,'approval_run':APPROVAL_RUN,'owner_accepted':True}},'MAIN_APPROVAL_MARKER')
verify_artifact(BUILD_ARTIFACT,BUILD_NAME,BUILD_SIZE,BUILD_DIGEST,BUILD_RUN,BUILD_SHA)
verify_artifact(VERIFY_ARTIFACT,VERIFY_NAME,VERIFY_SIZE,VERIFY_DIGEST,VERIFY_RUN,VERIFY_SHA)
with tempfile.TemporaryDirectory(prefix='celikom-a1-556-root-import-') as d:
 t=Path(d); bz=t/'build.zip'; vz=t/'verify.zip'; apk=t/APK_NAME
 proof=t/'BUILD-PROVENANCE.json'; manifest=t/'a1-stable-UNPUBLISHED.json'
 download(BUILD_ARTIFACT,bz,BUILD_SIZE,BUILD_DIGEST)
 download(VERIFY_ARTIFACT,vz,VERIFY_SIZE,VERIFY_DIGEST)
 extract(bz,APK_NAME,apk,SIZE)
 extract(bz,'BUILD-PROVENANCE.json',proof,16384)
 extract(vz,'a1-stable-UNPUBLISHED.json',manifest,16384)
 m=json.loads(manifest.read_text()); p=json.loads(proof.read_text())
 require(type(m) is dict and m.get('versionCode')==CODE and m.get('versionName')=='100.30'
  and m.get('sizeBytes')==SIZE and m.get('apkSha256')==SHA
  and m.get('packageName')=='pro.celikom.yandex.nativeclonelab' and m.get('signerSha256')==CERT
  and m.get('channel')=='stable' and m.get('enabled') is True
  and m.get('apkUrl')==f'https://celikom.com/releases/android/a1/{CODE}-{SHA}.apk',
  'UNPUBLISHED_MANIFEST_IDENTITY')
 require(type(p) is dict and p.get('schema')==1 and p.get('distribution_only') is True
  and p.get('source_repository')==REPO and p.get('source_branch')=='main'
  and p.get('source_commit')==BUILD_SHA and p.get('workflow_run_id')==BUILD_RUN
  and p.get('source_version_code')==str(CODE) and p.get('apk')==APK_NAME
  and p.get('apk_sha256')==SHA and p.get('apk_size')==SIZE
  and p.get('owner_signer_verified') is True and p.get('owner_signer_sha256')==CERT
  and p.get('install_mode')=='UPDATE_EXISTING' and p.get('product_release') is False,
  'BUILD_PROVENANCE_IDENTITY')
 require(digest_file(apk)==(SIZE,SHA),'OWNER_APK_EXACT_SHA')
 stage_root(apk,manifest,proof)
print('A1_556_GITHUB_ARTIFACTS_VERIFIED_ROOT_SPOOL_READY',CODE,SHA)
PY

A1_497_ROOT_PROMOTION_AUTHORIZED=1 /usr/bin/python3 "$CONSUMER"

/usr/bin/python3 - <<'PY'
import hashlib,json,stat,urllib.request
from pathlib import Path
CODE=24025658
SHA='8057637fb2dfd353dd7f165fbe3b5d5f995857bebed42796af3a70df37bfdcc4'
SOURCE_RUN=51801254311
SOURCE_COMMIT='28301a0294aa3661562d6f3fddf52a1e604a5be3'
PRIVATE=Path('/srv/celikom-releases/private/android-a1')
PUBLIC=Path('/srv/celikom-releases/public/android-a1-stable')
SPOOL=Path('/srv/celikom/ci-runner/runner/celikom-a1-497-spool')
def require(ok,why):
 if not ok: raise RuntimeError('A1_556_POST_PUBLICATION_'+why)
def digest(p):
 s=p.lstat()
 require(stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022,'UNSAFE_ROOT_FILE')
 h=hashlib.sha256()
 with p.open('rb') as f:
  while part:=f.read(1024*1024): h.update(part)
 return s.st_size,h.hexdigest()
accepted=json.loads((PUBLIC/'accepted.json').read_text())
require(accepted.get('schema')==1 and accepted.get('channel')=='stable' and accepted.get('https_verified') is True
 and accepted.get('versionCode')==CODE and accepted.get('versionName')=='100.30'
 and accepted.get('sha256')==SHA and accepted.get('sourceRun')==SOURCE_RUN,'ACCEPTED_RECEIPT_IDENTITY')
mp=PRIVATE/f'manifest-{CODE}-{SHA}.json'; mb=mp.read_bytes(); m=json.loads(mb)
require(m.get('versionCode')==CODE and m.get('versionName')=='100.30'
 and m.get('apkSha256')==SHA and m.get('sizeBytes')==72593446,'PRIVATE_MANIFEST_IDENTITY')
origin=json.loads((PRIVATE/f'source-{CODE}-{SHA}.json').read_text())
require(origin.get('source_run')==SOURCE_RUN and origin.get('source_commit')==SOURCE_COMMIT
 and origin.get('sha256')==SHA and origin.get('version_code')==CODE,'SOURCE_IDENTITY')
receipt=json.loads((SPOOL/'receipts'/f'a1-{CODE}-{SHA}.json').read_text())
require(receipt.get('channel')=='owner-only' and receipt.get('https_verified') is True
 and receipt.get('version_code')==CODE and receipt.get('sha256')==SHA
 and receipt.get('size')==m['sizeBytes'] and receipt.get('source_run')==SOURCE_RUN
 and receipt.get('source_commit')==SOURCE_COMMIT,'ROOT_OWNER_RECEIPT_IDENTITY')
require((PUBLIC/'a1-stable.json').read_bytes()==mb,'PUBLIC_FEED_BYTES')
for p in [PRIVATE/'versions'/f'{CODE}-{SHA}.apk',PUBLIC/'versions'/f'{CODE}-{SHA}.apk',PUBLIC/'CELIKOM-Android-stable.apk']:
 require(digest(p)==(m['sizeBytes'],SHA),'APK_SHA_OR_SIZE')
class NoRedirect(urllib.request.HTTPRedirectHandler):
 def redirect_request(self,*args): return None
opener=urllib.request.build_opener(NoRedirect())
def fetch(url,limit,expected=None):
 req=urllib.request.Request(url,headers={'Accept-Encoding':'identity','User-Agent':'CELIKOM-A1-556-PostPublish-Verify'})
 with opener.open(req,timeout=180) as r:
  require(r.status==200 and r.geturl()==url,'HTTPS_STATUS_OR_REDIRECT')
  h=hashlib.sha256(); total=0; chunks=[]
  while True:
   part=r.read(1024*1024)
   if not part: break
   total+=len(part); require(total<=limit,'HTTPS_OVERSIZE'); h.update(part)
   if expected is None: chunks.append(part)
  if expected is not None:
   require(total==m['sizeBytes'] and h.hexdigest()==expected,'HTTPS_APK_SHA')
   return total,h.hexdigest()
  return b''.join(chunks)
feed=fetch('https://celikom.com/updates/android/a1-stable.json',16384)
require(feed==mb,'PUBLIC_HTTPS_FEED')
for url in [m['apkUrl'],'https://celikom.com/downloads/android/CELIKOM-Android-stable.apk']:
 require(fetch(url,m['sizeBytes'],SHA)==(m['sizeBytes'],SHA),'PUBLIC_HTTPS_APK')
print('A1_556_10030_ROOT_RECEIPT_LOCAL_FILES_PUBLIC_FEED_BOTH_HTTPS_APK_ROUTES_VERIFIED')
PY

/usr/bin/systemctl start "$TIMER"
[[ "$(/usr/bin/systemctl is-active "$TIMER")" == active ]]
trap - EXIT
echo A1_556_10030_STABLE_PUBLICATION_COMPLETE_TIMER_ACTIVE
