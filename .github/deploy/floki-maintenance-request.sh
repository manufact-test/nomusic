#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import hashlib,json,os,shutil,stat,subprocess,tempfile,urllib.request
with urllib.request.urlopen('https://celikom.com/CELIKOM/Windows/Updates/stable/latest.json',timeout=20) as r:
    data=json.loads(r.read(16385))
assert data['version']=='0.24.95' and data['sequence']==42
assert data['sha256']=='a25ce4c0a63fcba2857923b9830f8da419cbd5c858419d209599edaf1e94f544'
p=Path('/srv/celikom-site/celikom-private/app/src/CmsV10OwnerMotion.php')
st=p.lstat();assert stat.S_ISREG(st.st_mode) and not p.is_symlink()
old=p.read_bytes();assert hashlib.sha256(old).hexdigest()=='8ac47997c4aa9dd123013439d09a262ef085ce78498abe5ee2eef970f42cec41'
assert old.count(b'0.24.94')==3
new=old.replace(b'0.24.94',b'0.24.95')
assert hashlib.sha256(new).hexdigest()=='ae864fa098e1f131f423e9095ecef51540db07f1b23419d2bfdbd7e68c33656b'
backup=Path(tempfile.mkdtemp(prefix='celikom-w223-site-095-',dir='/root'))
shutil.copy2(p,backup/p.name)
fd,name=tempfile.mkstemp(prefix='.w223-095-',suffix='.php',dir=p.parent)
try:
    with os.fdopen(fd,'wb') as f:f.write(new)
    os.chmod(name,stat.S_IMODE(st.st_mode));os.chown(name,st.st_uid,st.st_gid)
    subprocess.run(['php','-l',name],check=True,capture_output=True)
    assert hashlib.sha256(p.read_bytes()).digest()==hashlib.sha256(old).digest()
    os.replace(name,p)
    try:
        code="require '/srv/celikom-site/celikom-private/app/src/CmsV10OwnerMotion.php'; $t=file_get_contents('/srv/celikom-site/celikom-private/app/Templates/site-v10.html'); $h=\\Celikom\\Website\\CmsV10OwnerMotion::apply($t); if(substr_count($h,'0.24.95')!==3 || str_contains($h,'0.24.94') || !str_contains($h,'/downloads/windows/CELIKOM-Windows-stable.exe')) exit(1); echo 'W223_SITE_095_THREE_LABELS_AND_SAME_DOWNLOAD_PASS';"
        result=subprocess.run(['php','-r',code],check=True,capture_output=True,text=True)
        print(result.stdout)
    except BaseException:
        shutil.copy2(backup/p.name,p);os.chown(p,st.st_uid,st.st_gid)
        raise
finally:
    if Path(name).exists():Path(name).unlink()
print('W223_SITE_VERSION_095_DEPLOYED_ONLY_THREE_LABELS')
PY
