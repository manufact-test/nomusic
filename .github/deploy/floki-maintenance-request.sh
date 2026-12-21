#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import subprocess,stat,runpy,json
candidate=json.loads(r'''{"version":"0.4.116","source_commit":"0141b2926e673873ce6e62b137008c88274029be","run_id":"50683626875","attempt":"1","name":"celikom-extension-0.4.116.zip","size":2526298,"sha256":"a050e201398a4899e21778c4959261a2c4ffc67b845bbc6c4f509c20ef1769bb"}''')
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION116_MIRROR_NONZERO_APPROVED_MAIN_CONTENT_MUST_STILL_VERIFY')
mirror='/home/celikom-mirror/github-mirror.git'
subprocess.run(['/usr/bin/git','-c','safe.directory='+mirror,'--git-dir='+mirror,'merge-base','--is-ancestor','d6f072b092672d6dc9242925c47af38c2a45228a','refs/heads/main'],check=True)
p=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=p.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
trusted=runpy.run_path(str(p))
assert trusted['trusted_approvals']().get(candidate['version'])==candidate
assert len(trusted['verify_spool'](candidate))==candidate['size']
subprocess.run(['systemctl','start','celikom-extension-owner.service'],check=True)
state=json.loads(Path('/srv/celikom-releases/private/extension/current-owner.json').read_bytes())
expected={**{k:candidate[k] for k in ['version','sha256','size','source_commit','run_id','attempt']},'filename':candidate['name'],'channel':'owner-only','https_verified':True}
assert state==expected,'owner_delivery_receipt_mismatch'
trusted['verify_https'](candidate)
print('EXTENSION116_PRIVATE_OWNER_DELIVERY_PASS',candidate['version'],candidate['sha256'],candidate['size'])
PY
