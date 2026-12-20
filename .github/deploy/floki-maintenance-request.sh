#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import subprocess,stat,runpy,json
candidate=json.loads(r'''{"version":"0.4.113","source_commit":"6de86c8936beb04b46dd79d4c831534a393b4210","run_id":"50669702771","attempt":"1","name":"celikom-extension-0.4.113.zip","size":2519785,"sha256":"93f4d78911ad4de07cae74700072b8a255409a1c3e9870f92adb8c32e0a0caa2"}''')
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION113_MIRROR_NONZERO_APPROVED_MAIN_CONTENT_MUST_STILL_VERIFY')
mirror='/home/celikom-mirror/github-mirror.git'
subprocess.run(['/usr/bin/git','-c','safe.directory='+mirror,'--git-dir='+mirror,'merge-base','--is-ancestor','720f517a4e07bcae82e8d5e63168740c79c83f51','refs/heads/main'],check=True)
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
print('EXTENSION113_PRIVATE_OWNER_DELIVERY_PASS',candidate['version'],candidate['sha256'],candidate['size'])
PY
