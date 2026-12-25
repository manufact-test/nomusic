#!/bin/bash
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
# A1-556: publish only the exact owner-approved 100.30 APK; no rebuild or audio-core changes.
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
[[ -n "${CELIKOM_A1_GH_READ_TOKEN:-}" ]]

MIRROR=/home/celikom-mirror/github-mirror.git
CONSUMER=/usr/local/lib/celikom-android-a1/consumer.py
TIMER=celikom-android-a1-497.timer
SERVICE=celikom-android-a1-497.service
CODE=24025658
APK_SHA=8057637fb2dfd353dd7f165fbe3b5d5f995857bebed42796af3a70df37bfdcc4
SOURCE_RUN=51801254311
SOURCE_COMMIT=28301a0294aa3661562d6f3fddf52a1e604a5be3
APPROVAL_RUN=51806904475
APPROVAL_COMMIT=57d51d7f8bbd87f16cf8025140375cabfcc57f2c

EXPECTED_MAIN=$(/usr/bin/python3 - <<'PY'
import json, os, re, urllib.request, base64
repo='manufact-test/nomusic'
token=os.environ['CELIKOM_A1_GH_READ_TOKEN']
base='https://api.github.com/repos/'+repo
headers={'Authorization':'Bearer '+token,'Accept':'application/vnd.github+json',
         'X-GitHub-Api-Version':'2022-11-28','User-Agent':'CELIKOM-A1-497-Root-Publisher'}
def get(path):
    req=urllib.request.Request(base+path,headers=headers)
    with urllib.request.urlopen(req,timeout=35) as response:
        assert response.status==200
        raw=response.read(2_000_001)
    assert len(raw)<=2_000_000
    return json.loads(raw)
main=get('/git/ref/heads/main')['object']['sha']
assert re.fullmatch(r'[a-f0-9]{40}',main)
source=get('/actions/runs/51801254311')
assert source.get('id')==51801254311 and source.get('status')=='completed' and source.get('conclusion')=='success'
assert source.get('run_attempt')==1 and source.get('head_branch')=='main'
assert source.get('head_sha')=='28301a0294aa3661562d6f3fddf52a1e604a5be3'
assert source.get('head_repository',{}).get('full_name')==repo
assert source.get('path','').split('@')[0]=='.github/workflows/android-a1-497-owner-private.yml'
approval=get('/actions/runs/51806904475')
assert approval.get('id')==51806904475 and approval.get('status')=='completed' and approval.get('conclusion')=='success'
assert approval.get('run_attempt')==1 and approval.get('head_branch')=='feature/android-main-update-center-20261220'
assert approval.get('head_sha')=='57d51d7f8bbd87f16cf8025140375cabfcc57f2c'
assert approval.get('head_repository',{}).get('full_name')==repo
assert approval.get('path','').split('@')[0]=='.github/workflows/android-a1-497-protected-promotion.yml'
approvals=get('/actions/runs/51806904475/approvals')
assert isinstance(approvals,list) and any(
    item.get('state')=='approved' and (item.get('user') or {}).get('login')=='manufact-test'
    and any(env.get('name')=='android-stable-production' for env in item.get('environments',[]))
    for item in approvals)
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
echo "A1_497_EXACT_OWNER_APPROVAL_AND_MAIN_VERIFIED $EXPECTED_MAIN"

/usr/bin/systemctl start celikom-mirror-sync.service
mirror_main=$(/usr/bin/git -c safe.directory="$MIRROR" --git-dir="$MIRROR" rev-parse refs/heads/main)
[[ "$mirror_main" == "$EXPECTED_MAIN" ]]
source_sha=$(/usr/bin/git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show refs/heads/main:.github/scripts/floki-a1-497-release-root.py | sha256sum | awk '{print $1}')
[[ -f "$CONSUMER" && ! -L "$CONSUMER" ]]
[[ "$(stat -c '%u:%a' "$CONSUMER")" == "0:644" ]]
installed_sha=$(sha256sum "$CONSUMER" | awk '{print $1}')
[[ "$installed_sha" == "$source_sha" ]]
echo "A1_497_TRUSTED_MIRROR_AND_INSTALLED_ROOT_CONSUMER_MATCH $mirror_main $installed_sha"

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
    echo A1_497_ROOT_SERVICE_DID_NOT_QUIESCE >&2
    exit 75
    ;;
esac

A1_497_ROOT_PROMOTION_AUTHORIZED=1 /usr/bin/python3 "$CONSUMER"

/usr/bin/python3 - <<'PY'
import hashlib, json, stat, urllib.request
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
def digest(path):
    s=path.lstat()
    require(stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022,'UNSAFE_ROOT_FILE')
    h=hashlib.sha256()
    with path.open('rb') as stream:
        while part:=stream.read(1024*1024): h.update(part)
    return s.st_size,h.hexdigest()
accepted=json.loads((PUBLIC/'accepted.json').read_text())
require(accepted.get('schema')==1 and accepted.get('channel')=='stable'
        and accepted.get('https_verified') is True and accepted.get('versionCode')==CODE
        and accepted.get('versionName')=='100.30' and accepted.get('sha256')==SHA
        and accepted.get('sourceRun')==SOURCE_RUN,'ACCEPTED_RECEIPT_IDENTITY')
manifest_path=PRIVATE/f'manifest-{CODE}-{SHA}.json'
manifest_bytes=manifest_path.read_bytes()
manifest=json.loads(manifest_bytes)
require(manifest.get('versionCode')==CODE and manifest.get('versionName')=='100.30'
        and manifest.get('apkSha256')==SHA and manifest.get('sizeBytes')==72593446,
        'PRIVATE_MANIFEST_IDENTITY')
origin=json.loads((PRIVATE/f'source-{CODE}-{SHA}.json').read_text())
require(origin.get('source_run')==SOURCE_RUN and origin.get('source_commit')==SOURCE_COMMIT
        and origin.get('sha256')==SHA and origin.get('version_code')==CODE,'SOURCE_IDENTITY')
receipt=json.loads((SPOOL/'receipts'/f'a1-{CODE}-{SHA}.json').read_text())
require(receipt.get('channel')=='owner-only' and receipt.get('https_verified') is True
        and receipt.get('version_code')==CODE and receipt.get('sha256')==SHA
        and receipt.get('size')==manifest['sizeBytes'] and receipt.get('source_run')==SOURCE_RUN
        and receipt.get('source_commit')==SOURCE_COMMIT,'ROOT_OWNER_RECEIPT_IDENTITY')
require((PUBLIC/'a1-stable.json').read_bytes()==manifest_bytes,'PUBLIC_FEED_BYTES')
for path in [PRIVATE/'versions'/f'{CODE}-{SHA}.apk',PUBLIC/'versions'/f'{CODE}-{SHA}.apk',PUBLIC/'CELIKOM-Android-stable.apk']:
    require(digest(path)==(manifest['sizeBytes'],SHA),'APK_SHA_OR_SIZE')
class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*args): return None
opener=urllib.request.build_opener(NoRedirect())
def fetch(url,limit,expected_sha=None):
    req=urllib.request.Request(url,headers={'Accept-Encoding':'identity','User-Agent':'CELIKOM-A1-556-PostPublish-Verify'})
    with opener.open(req,timeout=180) as response:
        require(response.status==200 and response.geturl()==url,'HTTPS_STATUS_OR_REDIRECT')
        h=hashlib.sha256(); total=0; chunks=[]
        while True:
            part=response.read(1024*1024)
            if not part: break
            total+=len(part); require(total<=limit,'HTTPS_OVERSIZE'); h.update(part)
            if expected_sha is None: chunks.append(part)
        require(total<=limit,'HTTPS_SIZE')
        if expected_sha is not None:
            require(total==manifest['sizeBytes'] and h.hexdigest()==expected_sha,'HTTPS_APK_SHA')
            return total,h.hexdigest()
        return b''.join(chunks)
feed=fetch('https://celikom.com/updates/android/a1-stable.json',16384)
require(feed==manifest_bytes,'PUBLIC_HTTPS_FEED')
for url in [manifest['apkUrl'],'https://celikom.com/downloads/android/CELIKOM-Android-stable.apk']:
    require(fetch(url,manifest['sizeBytes'],SHA)==(manifest['sizeBytes'],SHA),'PUBLIC_HTTPS_APK')
print('A1_556_10030_ROOT_RECEIPT_LOCAL_FILES_PUBLIC_FEED_AND_BOTH_HTTPS_APK_ROUTES_VERIFIED')
PY

/usr/bin/systemctl start "$TIMER"
[[ "$(/usr/bin/systemctl is-active "$TIMER")" == active ]]
trap - EXIT
echo A1_556_10030_STABLE_PUBLICATION_COMPLETE_TIMER_ACTIVE
