#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,runpy,json,subprocess
candidate=json.loads(r'''{"attempt":"1","name":"celikom-extension-0.4.119.zip","run_id":"52105596476","sha256":"0ad8366f6a90ed0cbfbced0534c82175d6b9f3532817f9722c50e6427726a992","size":2529907,"source_commit":"280a1c91367b550d44654f89967695c69a47fa10","version":"0.4.119"}''')
consumer=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=consumer.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION119_MIRROR_NONZERO_VERIFY_TRUSTED_HISTORY')
trusted=runpy.run_path(str(consumer))
assert trusted['trusted_approvals']().get(candidate['version'])==candidate
assert len(trusted['verify_spool'](candidate))==candidate['size']
subprocess.run(['systemctl','start','celikom-extension-owner.service'],check=True,capture_output=True)
state=json.loads(trusted['read_file'](Path('/srv/celikom-releases/private/extension/current-owner.json'),4096,0))
for key in ['version','sha256','size','source_commit','run_id','attempt']:assert state[key]==candidate[key],key
assert state['filename']==candidate['name'] and state['channel']=='owner-only' and state['https_verified'] is True
trusted['verify_https'](candidate)
print('EXTENSION119_PRIVATE_OWNER_DELIVERY_PASS',candidate['version'],candidate['sha256'])
PY
