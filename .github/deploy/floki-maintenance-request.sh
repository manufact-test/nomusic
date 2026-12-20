#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import subprocess,stat,runpy,json
candidate=json.loads(r'''{"version":"0.4.112","source_commit":"2e554ae203ab990b49ae94f3a362ba255459d546","run_id":"50649894794","attempt":"1","name":"celikom-extension-0.4.112.zip","size":2520007,"sha256":"6958bd5887709205b40a446576ce631247cee0af4bbd1f6134d308aacd155f1c"}''')
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION112_MIRROR_NONZERO_REQUIRED_MAIN_HISTORY_MUST_STILL_VERIFY')
mirror='/home/celikom-mirror/github-mirror.git'
subprocess.run(['/usr/bin/git','-c','safe.directory='+mirror,'--git-dir='+mirror,'merge-base','--is-ancestor',candidate['source_commit'],'refs/heads/main'],check=True)
p=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=p.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
trusted=runpy.run_path(str(p))
assert len(trusted['verify_spool'](candidate))==candidate['size']
print('EXTENSION112_INDEPENDENT_SPOOL_PASS',candidate['version'],candidate['sha256'],candidate['size'])
PY
