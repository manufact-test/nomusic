#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import subprocess,stat,runpy,json
candidate=json.loads(r'''{"version":"0.4.110","source_commit":"2c684f97a5e0353e31d16ddae735ee7afcf69553","run_id":"50610264169","attempt":"2","name":"celikom-extension-0.4.110.zip","size":2519059,"sha256":"aa2de3e42273cc0171c3dd4f36d16d8f0d2b19dbee4cab7c171b4e61709494a9"}''')
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION110_MIRROR_NONZERO_APPROVED_MAIN_CONTENT_MUST_STILL_VERIFY',flush=True)
mirror='/home/celikom-mirror/github-mirror.git'
subprocess.run(['/usr/bin/git','-c','safe.directory='+mirror,'--git-dir='+mirror,'merge-base','--is-ancestor','c1c9c7664f17ff7303ff2c2464c279d22bc417de','refs/heads/main'],check=True)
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
print('EXTENSION110_PRIVATE_OWNER_DELIVERY_PASS',candidate['version'],candidate['sha256'],candidate['size'])
PY
