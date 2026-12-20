#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import subprocess,stat,runpy,json
candidate=json.loads(r'''{"version":"0.4.111","source_commit":"6d2788bcbcb933b2a8f4dc52b6483c6c9d52c479","run_id":"50636778473","attempt":"1","name":"celikom-extension-0.4.111.zip","size":2519059,"sha256":"fc72be50543ee9296d5f09e4502c181773717ffb9c1516fcd2f24036ac6040b9"}''')
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION111_MIRROR_NONZERO_REQUIRED_MAIN_HISTORY_MUST_STILL_VERIFY')
mirror='/home/celikom-mirror/github-mirror.git'
subprocess.run(['/usr/bin/git','-c','safe.directory='+mirror,'--git-dir='+mirror,'merge-base','--is-ancestor',candidate['source_commit'],'refs/heads/main'],check=True)
p=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=p.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
trusted=runpy.run_path(str(p))
assert len(trusted['verify_spool'](candidate))==candidate['size']
print('EXTENSION111_INDEPENDENT_SPOOL_PASS',candidate['version'],candidate['sha256'],candidate['size'])
PY
