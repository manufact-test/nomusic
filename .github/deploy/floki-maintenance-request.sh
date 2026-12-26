#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,runpy,json,subprocess
candidate=json.loads(r'''{"attempt":"1","name":"celikom-extension-0.4.118.zip","run_id":"51937568759","sha256":"9fd693da1da89207e2abccc09ede1e0ab65879e2472f7292ae6f6af4927ed0a4","size":2529989,"source_commit":"dcd261cc79066b064b5275b8943f967ced598677","version":"0.4.118"}''')
receipt=Path('/root/celikom-support118-dcd261cc/deployed.json')
s=receipt.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
assert json.loads(receipt.read_text())['source']==candidate['source_commit']
consumer=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=consumer.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION118_MIRROR_NONZERO_VERIFY_TRUSTED_HISTORY')
trusted=runpy.run_path(str(consumer))
assert trusted['trusted_approvals']().get(candidate['version'])==candidate
assert len(trusted['verify_spool'](candidate))==candidate['size']
subprocess.run(['systemctl','start','celikom-extension-owner.service'],check=True,capture_output=True)
state=json.loads(trusted['read_file'](Path('/srv/celikom-releases/private/extension/current-owner.json'),4096,0))
for key in ['version','sha256','size','source_commit','run_id','attempt']:assert state[key]==candidate[key],key
assert state['filename']==candidate['name'] and state['channel']=='owner-only' and state['https_verified'] is True
trusted['verify_https'](candidate)
print('EXTENSION118_PRIVATE_OWNER_DELIVERY_PASS',candidate['version'],candidate['sha256'])
PY
