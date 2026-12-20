#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import subprocess,stat,runpy,json
candidate=json.loads(r'''{"version":"0.4.112","source_commit":"e4acc1a88ba25d06c6fbf59b620a9b88b6f209e7","run_id":"50650749113","attempt":"1","name":"celikom-extension-0.4.112.zip","size":2520007,"sha256":"6958bd5887709205b40a446576ce631247cee0af4bbd1f6134d308aacd155f1c"}''')
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION112_MIRROR_NONZERO_APPROVED_MAIN_CONTENT_MUST_STILL_VERIFY')
mirror='/home/celikom-mirror/github-mirror.git'
subprocess.run(['/usr/bin/git','-c','safe.directory='+mirror,'--git-dir='+mirror,'merge-base','--is-ancestor','63bbdad596a6255f78f6632d1e3930e0f85583af','refs/heads/main'],check=True)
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
print('EXTENSION112_PRIVATE_OWNER_DELIVERY_PASS',candidate['version'],candidate['sha256'],candidate['size'])
PY
