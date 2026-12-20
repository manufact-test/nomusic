#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import hashlib,os,shutil,stat,subprocess,tempfile
source='d330c2cbb3ba77a53375450b537723e3b68f1a48'
mirror='/home/celikom-mirror/github-mirror.git'
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('W224_MIRROR_NONZERO_REQUIRED_HISTORY_MUST_STILL_VERIFY')
git=['git','-c','safe.directory='+mirror,'--git-dir='+mirror]
subprocess.run(git+['merge-base','--is-ancestor',source,'refs/heads/main'],check=True,capture_output=True)
root=Path('/srv/celikom-site/celikom-private')
renderer=root/'app/src/CmsV10OwnerMotion.php'
info=root/'app/src/WindowsReleaseInfo.php'
assert not info.exists() and not info.is_symlink(),'W224_HELPER_ALREADY_EXISTS_INSPECT_FIRST'
st=renderer.lstat();assert stat.S_ISREG(st.st_mode)
old=renderer.read_bytes();assert hashlib.sha256(old).hexdigest()=='ae864fa098e1f131f423e9095ecef51540db07f1b23419d2bfdbd7e68c33656b'
# Read the actual approved CMS revision through the same existing PHP path.
prefix=r'''
require '/srv/celikom-site/celikom-private/app/bootstrap.php';
$r='/srv/celikom-site/celikom-private';
$p=\Celikom\Website\Database::connect(\Celikom\Website\CmsConfig::databaseSettings());
if(\Celikom\Website\CmsRevisions::publishedId($p)===null)exit(21);
$t=file_get_contents($r.'/app/Templates/site-v10.html');
$m=file_get_contents($r.'/app/Config/content-fields-v10.json');
$f=file_get_contents($r.'/database/seeds/faq-v10.json');
$h=\Celikom\Website\CmsRevisions::publishedPage($p,$t,$m,$f);
$out=\Celikom\Website\CmsV10OwnerMotion::apply($h);
if(!str_contains($out,'/downloads/windows/CELIKOM-Windows-stable.exe'))exit(22);
'''
def site_check(code,label):
    p=subprocess.run(['runuser','-u','celikom-site','--','php','-r',code],capture_output=True,text=True)
    if p.returncode:raise RuntimeError(label+'_FAILED_BEFORE_ANY_FURTHER_CHANGE')
    print(label+'_PASS')
site_check(prefix,'W224_EXISTING_LIVE_APPROVED_CMS_PREFLIGHT')
files={
 'WindowsReleaseInfo.php':('website/app/src/WindowsReleaseInfo.php','04f12090a307c3faf9641f550c73fb56fb0c28524fe65a91bcab07cdab83bd15'),
 'CmsV10OwnerMotion.php':('website/app/src/CmsV10OwnerMotion.php','16f0a4d851b1de0b3f62bf7b4e851727fffa5210225e2f342f2c6714a6505ed8')}
backup=Path(tempfile.mkdtemp(prefix='celikom-w224-auto-site-',dir='/root'))
shutil.copy2(renderer,backup/renderer.name)
staged={}
try:
    for name,(path,sha) in files.items():
        data=subprocess.check_output(git+['show',source+':'+path])
        assert hashlib.sha256(data).hexdigest()==sha
        fd,tmp=tempfile.mkstemp(prefix='.w224-',suffix='.php',dir=renderer.parent)
        with os.fdopen(fd,'wb') as f:f.write(data)
        os.chmod(tmp,stat.S_IMODE(st.st_mode));os.chown(tmp,st.st_uid,st.st_gid)
        subprocess.run(['php','-l',tmp],check=True,capture_output=True)
        staged[name]=Path(tmp)
    assert renderer.read_bytes()==old
    os.replace(staged.pop('WindowsReleaseInfo.php'),info)
    os.replace(staged.pop('CmsV10OwnerMotion.php'),renderer)
    try:
        extra=r'''
$v=(new \Celikom\Website\WindowsReleaseInfo())->version();
$a=json_decode(file_get_contents(\Celikom\Website\WindowsReleaseInfo::DIRECTORY.'/accepted.json'),true,8,JSON_THROW_ON_ERROR);
if($v===null||$v!==$a['version']||substr_count($out,$v)!==3)exit(23);
echo 'AUTOMATIC_SITE_VERSION='.$v.PHP_EOL;
'''
        site_check(prefix+extra,'W224_SERVICE_USER_REAL_CMS_AUTOMATIC_VERSION')
        print('W224_AUTOMATIC_SITE_VERSION_DEPLOYED_NO_RELEASE_OR_ACCOUNT_MUTATION')
    except BaseException:
        shutil.copy2(backup/renderer.name,renderer);os.chown(renderer,st.st_uid,st.st_gid)
        info.unlink()
        site_check(prefix,'W224_ROLLBACK_OLD_LIVE_CMS')
        raise
finally:
    for tmp in staged.values():
        if tmp.exists():tmp.unlink()
PY
