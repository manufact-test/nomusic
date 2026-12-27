#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,runpy,json,subprocess
candidate=json.loads(r'''{"attempt":"1","name":"celikom-extension-0.4.120.zip","run_id":"52108676218","sha256":"771f96977de1c2bc23a867f4d05def6e888d496c6e94dc51caab5dfe743b7dc4","size":2529813,"source_commit":"87db474e55f630dcdc796fd4a707bbfbcfb99823","version":"0.4.120"}''')
consumer=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=consumer.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION120_MIRROR_NONZERO_VERIFY_TRUSTED_HISTORY')
trusted=runpy.run_path(str(consumer))
assert trusted['trusted_approvals']().get(candidate['version'])==candidate
assert len(trusted['verify_spool'](candidate))==candidate['size']
subprocess.run(['systemctl','start','celikom-extension-owner.service'],check=True,capture_output=True)
state=json.loads(trusted['read_file'](Path('/srv/celikom-releases/private/extension/current-owner.json'),4096,0))
for key in ['version','sha256','size','source_commit','run_id','attempt']:assert state[key]==candidate[key],key
assert state['filename']==candidate['name'] and state['channel']=='owner-only' and state['https_verified'] is True
trusted['verify_https'](candidate)
print('EXTENSION120_PRIVATE_OWNER_DELIVERY_PASS',candidate['version'],candidate['sha256'])
PY
