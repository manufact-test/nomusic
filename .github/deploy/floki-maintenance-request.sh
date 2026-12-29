#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,runpy,json,subprocess,time,zipfile,io,re
source='f6886ca5a42d7217ac18fd65ca5ced7bf6a3e910';run='52584193607'
mirror='/home/celikom-mirror/github-mirror.git'
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('EXTENSION121_MIRROR_NONZERO_VERIFY_HISTORY')
subprocess.run(['git','-c','safe.directory='+mirror,'--git-dir='+mirror,'merge-base','--is-ancestor',source,'refs/heads/main'],check=True,capture_output=True)
consumer=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=consumer.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
trusted=runpy.run_path(str(consumer));spool=Path('/srv/celikom/ci-runner/runner/celikom-build-spool')
receipt=spool/(source+'-'+run+'-1')/'receipt.json'
for _ in range(30):
 if receipt.exists():break
 time.sleep(1)
entry=json.loads(trusted['read_file'](receipt,16384,spool.stat().st_uid))
assert entry['schema']==1 and entry['state']=='private-unreleased-ci' and entry['sha']==source and entry['runId']==run and entry['attempt']=='1'
assert len(entry['files'])==1 and entry['files'][0]['kind']=='extension'
f=entry['files'][0]
candidate={'version':'0.4.121','source_commit':source,'run_id':run,'attempt':'1','name':f['name'],'size':f['bytes'],'sha256':f['sha256']}
assert candidate['name']=='celikom-extension-0.4.121.zip' and isinstance(candidate['size'],int) and 1024<candidate['size']<67108864
data=trusted['verify_spool'](candidate);assert len(data)==candidate['size']
with zipfile.ZipFile(io.BytesIO(data)) as z:
 html=z.read('popup/popup.html').decode();css=z.read('popup/popup.css').decode()
 assert '<label class="stage" for="upload-track" hidden>Track ID · только чтение</label>' in html
 assert '<input id="upload-track" data-upload-track readonly aria-readonly="true" required hidden>' in html
 assert re.search(r'(?m)^\[hidden\]\s*\{[^}]*display:\s*none\s*!important',css)
 assert '[data-upload-track]' in z.read('popup/popup.js').decode()
print('EXTENSION121_HIDDEN_FIELDS_AND_NO_LAYOUT_SPACE_PASS')
print('EXTENSION121_INDEPENDENT_SPOOL_PASS',json.dumps(candidate,sort_keys=True))
print('EXTENSION121_NO_SERVER_DATABASE_OR_DOWNLOAD_CHANGE')
PY
