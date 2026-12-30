#!/usr/bin/env python3
"""Surgical Android-only website layer activation after actual owner QA.

Root-only, from a commit already in main. Protect published CMS revision and
existing Windows renderer. No database or Windows release mutation.
"""
import argparse
import hashlib
import os
from pathlib import Path
import re
import shutil
import stat
import subprocess
import tempfile

MIRROR="/home/celikom-mirror/github-mirror.git"
BASE="63bbdad596a6255f78f6632d1e3930e0f85583af"
ROOT=Path("/srv/celikom-site")
PRIVATE=ROOT/"celikom-private/app/src"
ADMIN=ROOT/"public_html/admin/index.php"
BASELINE_RENDERER_SHA="16f0a4d851b1de0b3f62bf7b4e851727fffa5210225e2f342f2c6714a6505ed8"
FILES={
    "website/app/src/AndroidReleaseInfo.php":PRIVATE/"AndroidReleaseInfo.php",
    "website/app/src/AndroidOwnerReleaseInfo.php":PRIVATE/"AndroidOwnerReleaseInfo.php",
    "website/app/src/CmsV10OwnerMotion.php":PRIVATE/"CmsV10OwnerMotion.php",
    "website/public/admin/index.php":ADMIN,
}

def require(ok,why):
    if not ok:raise RuntimeError("A1_497_SITE_"+why)

def git(*args):
    return subprocess.run(["/usr/bin/git","-c","safe.directory="+MIRROR,
        "--git-dir="+MIRROR,*args],capture_output=True,check=True,timeout=35).stdout

def sha(data):return hashlib.sha256(data).hexdigest()

def verified_file(path):
    s=path.lstat()
    require(stat.S_ISREG(s.st_mode) and s.st_uid>=0 and not s.st_mode&0o022
            and s.st_size>100 and s.st_size<1024*1024,"UNSAFE_SITE_FILE")
    return s,path.read_bytes()

def real_cms_check(allow_android):
    code=r"""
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
if(!str_contains($out,'Скачать для Windows'))exit(23);
"""
    if allow_android:
        code+=r"""
if(!str_contains($out,'CELIKOM для Android'))exit(24);
if(!str_contains($out,'Скачать для Android'))exit(25);
if(!class_exists(\Celikom\Website\AndroidReleaseInfo::class))exit(26);
if(!class_exists(\Celikom\Website\AndroidOwnerReleaseInfo::class))exit(27);
if((new \Celikom\Website\AndroidOwnerReleaseInfo())->version()===null)exit(28);
if((new \Celikom\Website\AndroidReleaseInfo())->version()!==null)exit(29);
"""
    result=subprocess.run(["/usr/sbin/runuser","-u","celikom-site","--",
        "/usr/bin/php","-r",code],capture_output=True,text=True,timeout=90)
    require(result.returncode==0,
            "REAL_PUBLISHED_CMS_RENDER_"+("ANDROID" if allow_android else "BEFORE"))
    print("A1_497_SITE_REAL_PUBLISHED_CMS_RENDER_PASS",allow_android)

def apply(source):
    require(os.geteuid()==0,"ROOT_ONLY")
    require(re.fullmatch(r"[a-f0-9]{40}",source) is not None,"SOURCE_COMMIT")
    # Pre-approval website preparation may use the audited A1 feature branch:
    # its Android link remains disabled until root-accepted stable metadata exists.
    # After approval the same surgically reviewed files can be merged to main.
    # The reviewed live CMS baseline is a separate website history; validate its exact bytes below.
    git("cat-file","-e",BASE+"^{commit}")
    trusted=False
    for branch in ("refs/heads/main",
                   "refs/heads/feature/android-main-update-center-20261220"):
        verdict=subprocess.run(["/usr/bin/git","-c","safe.directory="+MIRROR,
            "--git-dir="+MIRROR,"merge-base","--is-ancestor",source,branch],
            stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,timeout=30)
        if verdict.returncode==0:trusted=True
    require(trusted,"SOURCE_NOT_AUDITED_MAIN_OR_ANDROID_FEATURE")
    prepared={}
    for repo_path,live in FILES.items():
        data=git("show",source+":"+repo_path)
        require(100<len(data)<1024*1024,"SOURCE_SIZE")
        prepared[live]=data
    old_renderer=PRIVATE/"CmsV10OwnerMotion.php"
    old_admin_bytes=git("show",BASE+":website/public/admin/index.php")
    real_cms_check(False)
    before={}
    for live in FILES.values():
        if live.exists() or live.is_symlink():
            stat0,data=verified_file(live)
            if live==old_renderer:
                require(sha(data)==BASELINE_RENDERER_SHA,"UNEXPECTED_WINDOWS_RENDERER_CHANGE")
            if live==ADMIN:
                require(sha(data)==sha(old_admin_bytes),"UNEXPECTED_ADMIN_TEMPLATE_CHANGE")
            if live.name in ("AndroidReleaseInfo.php","AndroidOwnerReleaseInfo.php"):
                require(data==prepared[live],"ANDROID_HELPER_PREEXISTS_DIFFERENT")
            before[live]=(stat0,data)
        else:
            require(live.name in ("AndroidReleaseInfo.php","AndroidOwnerReleaseInfo.php"),
                    "MISSING_EXPECTED_SITE_FILE")
            before[live]=None
    # Stage all source bytes in the target directory under the same uid/mode.
    staged={}
    for live,data in prepared.items():
        parent=live.parent
        require(parent.is_dir() and not parent.is_symlink(),"SITE_PARENT")
        owner=before[live][0] if before[live] is not None else old_renderer.lstat()
        fd,name=tempfile.mkstemp(prefix=".a1-497-site-",suffix=".php",dir=parent)
        with os.fdopen(fd,"wb") as stream:
            stream.write(data)
            stream.flush();os.fsync(stream.fileno())
        os.chown(name,owner.st_uid,owner.st_gid)
        os.chmod(name,stat.S_IMODE(owner.st_mode))
        lint=subprocess.run(["/usr/bin/php","-l",name],capture_output=True,timeout=20)
        require(lint.returncode==0,"PHP_SOURCE_SYNTAX")
        staged[live]=Path(name)
    changed=[]
    try:
        # Dependencies first, then renderer and authenticated CMS admin.
        for live in (PRIVATE/"AndroidReleaseInfo.php",PRIVATE/"AndroidOwnerReleaseInfo.php",
                     old_renderer,ADMIN):
            os.replace(staged.pop(live),live)
            changed.append(live)
        real_cms_check(True)
        print("A1_497_SITE_ANDROID_ONLY_RENDER_DEPLOYED_NO_RELEASE_APK")
    except BaseException:
        for live in reversed(changed):
            original=before[live]
            if original is None:
                live.unlink(missing_ok=True)
            else:
                st,data=original
                fd,name=tempfile.mkstemp(prefix=".a1-497-rollback-",suffix=".php",dir=live.parent)
                with os.fdopen(fd,"wb") as stream:
                    stream.write(data);stream.flush();os.fsync(stream.fileno())
                os.chown(name,st.st_uid,st.st_gid)
                os.chmod(name,stat.S_IMODE(st.st_mode))
                os.replace(name,live)
        real_cms_check(False)
        raise
    finally:
        for temp in staged.values():
            if temp.exists():temp.unlink()

if __name__=="__main__":
    p=argparse.ArgumentParser()
    p.add_argument("--source",required=True)
    apply(p.parse_args().source)
