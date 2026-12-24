#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,runpy,json,subprocess
candidate=json.loads(r'''{"version":"0.4.117","source_commit":"c18b53ac8c0c1a60f4aad0e1d23edff42211bcf7","run_id":"51660153868","attempt":"1","name":"celikom-extension-0.4.117.zip","size":2526342,"sha256":"4ef60711d1ad14394778ab6224ef3d5f3dcb8a2de59a4aa23c5b5d0f8d5b4a15"}''')
receipt=Path('/root/celikom-support117-c18b53ac/deployed.json')
s=receipt.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
assert json.loads(receipt.read_text())['source']==candidate['source_commit']
consumer=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=consumer.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION117_MIRROR_NONZERO_VERIFY_TRUSTED_HISTORY')
trusted=runpy.run_path(str(consumer))
assert trusted['trusted_approvals']().get(candidate['version'])==candidate
assert len(trusted['verify_spool'](candidate))==candidate['size']
subprocess.run(['systemctl','start','celikom-extension-owner.service'],check=True,capture_output=True)
state=json.loads(trusted['read_file'](Path('/srv/celikom-releases/private/extension/current-owner.json'),4096,0))
for key in ['version','sha256','size','source_commit','run_id','attempt']:assert state[key]==candidate[key],key
assert state['filename']==candidate['name'] and state['channel']=='owner-only' and state['https_verified'] is True
trusted['verify_https'](candidate)
print('EXTENSION117_PRIVATE_OWNER_DELIVERY_PASS',candidate['version'],candidate['sha256'])
PY
