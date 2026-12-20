#!/bin/bash
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,json,re,sys,time,stat,subprocess,hashlib,urllib.request,urllib.error
from pathlib import Path
assert os.geteuid()==0,'A1497_ROOT_UID_REQUIRED'
token=os.environ.get('CELIKOM_A1_GH_READ_TOKEN','')
print('A1497_TOKEN_METADATA_ONLY',bool(token),len(token),bool(re.fullmatch(r'[a-zA-Z0-9_]{16,512}',token)),flush=True)
assert len(token)>=16,'A1497_AUTH_TOKEN_MISSING'
source=Path('/usr/local/lib/celikom-android-a1/consumer.py')
s=source.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022,'A1497_ROOT_SOURCE_UNSAFE'
blob=subprocess.check_output(['/usr/bin/git','hash-object',str(source)],text=True).strip()
assert blob=='02a9415ab2c1d7456a13f6f50191ef40133adf03','A1497_UNEXPECTED_ROOT_CONSUMER'
expected={'schema':1,'channel':'stable','approved':{
    'version_code':24025626,
    'sha256':'7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78',
    'source_run':50672518214,'approval_run':50684355573,
    'owner_accepted':True}}
mirror='/home/celikom-mirror/github-mirror.git'
def approved():
    p=subprocess.run(['/usr/bin/git','--git-dir='+mirror,'show',
        'refs/heads/main:.github/release/android-a1-customer-stable.json'],
        capture_output=True,text=True,timeout=35)
    return json.loads(p.stdout) if p.returncode==0 else None
marker=approved()
if marker!=expected:
    print('A1497_WAITING_FOR_GITHUB_MAIN_MIRROR_SYNC')
    subprocess.run(['/usr/bin/systemctl','start','celikom-mirror-sync.service'],
        timeout=240,check=True)
    for _ in range(3):
        marker=approved()
        if marker==expected:break
        time.sleep(4)
assert marker==expected,'A1497_APPROVAL_MARKER_NOT_YET_MIRRORED'
print('A1497_EXACT_APPROVAL_MARKER_ON_MIRROR_PASS')
base='https://celikom.com'
no_redirect=urllib.request.build_opener(type('NoRedirect',(urllib.request.HTTPRedirectHandler,),{
    'redirect_request':lambda self,*args:None})())
def response(path,method='GET'):
    req=urllib.request.Request(base+path,method=method,
        headers={'User-Agent':'CELIKOM-A1-497-Root-Publication-Gate'})
    try:
        with no_redirect.open(req,timeout=45) as r:
            return r.status,r.read() if method=='GET' else b''
    except urllib.error.HTTPError as e:
        return e.code,b''
status,_=response('/updates/android/a1-stable.json')
assert status==404,'A1497_STABLE_ALREADY_VISIBLE_PREPUBLICATION'
assert response('/downloads/android/a1-owner/CELIKOM-A1-owner-latest.apk','HEAD')[0]==401, 'A1497_OWNER_MANUAL_UNPROTECTED'
assert response('/updates/windows/stable.json','HEAD')[0] in (200,404), 'A1497_WINDOWS_FEED_UNEXPECTED'
print('A1497_PREPUBLICATION_HTTPS_FEED_404_OWNER_401_PASS')
subprocess.run([sys.executable,str(source)],check=True,timeout=600)
status,body=response('/updates/android/a1-stable.json')
assert status==200,'A1497_PUBLIC_FEED_NOT_HTTP_200'
feed=json.loads(body)
assert feed.get('versionCode')==24025626 and feed.get('apkSha256')==expected['approved']['sha256'] and feed.get('sizeBytes')==72097830,'A1497_PUBLIC_FEED_IDENTITY'
assert feed.get('packageName')=='pro.celikom.yandex.nativeclonelab','A1497_PUBLIC_PACKAGE_MISMATCH'
assert feed.get('channel')=='stable' and feed.get('enabled') is True,'A1497_PUBLIC_CHANNEL_DISABLED'
def https_sha(path):
    req=urllib.request.Request(base+path,headers={'User-Agent':'CELIKOM-A1-497-HTTPS-SHA-Audit'})
    with no_redirect.open(req,timeout=120) as r:
        assert r.status==200 and r.geturl()==base+path,'A1497_PUBLIC_APK_HTTP'
        h=hashlib.sha256();size=0
        while block:=r.read(1048576):
            size+=len(block);h.update(block)
    assert size==72097830 and h.hexdigest()==expected['approved']['sha256'],'A1497_PUBLIC_APK_BYTES_MISMATCH'
    return size,h.hexdigest()
immutable='/releases/android/a1/24025626-'+expected['approved']['sha256']+'.apk'
https_sha(immutable)
https_sha('/downloads/android/CELIKOM-Android-stable.apk')
print('A1497_PUBLIC_IMMUTABLE_GENERIC_HTTPS_SHA256_MATCH',expected['approved']['sha256'],72097830)
print('A1497_24025626_OWNER_APPROVED_STABLE_PUBLICATION_COMPLETE_AWAIT_HONOR50_OTA')
PY
