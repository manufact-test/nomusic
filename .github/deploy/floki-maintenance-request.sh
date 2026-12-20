#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import subprocess,stat,runpy,json
candidate=json.loads(r'''{"version":"0.4.115","source_commit":"14a9b7157d93a64b1852f715ef6fa4244b329780","run_id":"50672874815","attempt":"1","name":"celikom-extension-0.4.115.zip","size":2523219,"sha256":"2481c3f7c42d73ecaec90ac5ff10a76efad9c8d50d7d3bbc7d8977ade403c968"}''')
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION115_MIRROR_NONZERO_APPROVED_MAIN_CONTENT_MUST_STILL_VERIFY')
mirror='/home/celikom-mirror/github-mirror.git'
subprocess.run(['/usr/bin/git','-c','safe.directory='+mirror,'--git-dir='+mirror,'merge-base','--is-ancestor','5a2be3c0944b1aff38b4490419fef0018b719081','refs/heads/main'],check=True)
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
print('EXTENSION115_PRIVATE_OWNER_DELIVERY_PASS',candidate['version'],candidate['sha256'],candidate['size'])
PY
