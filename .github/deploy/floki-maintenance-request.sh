#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
# Publish only the verified extension122 owner ZIP; no app/DB/auth/other-client changes.
python3 - <<'PY'
import json,pathlib,runpy,stat,subprocess
candidate=json.loads('{"attempt":"1","name":"celikom-extension-0.4.122.zip","run_id":"52825068316","sha256":"b85a2547ff9b3e0052192d57d876f45bc9fdce23e2b1ee5533153f98b8fb2f0f","size":2530921,"source_commit":"6a9f85e859973a05078d5924ea6f3fa3ecf57e03","version":"0.4.122"}')
subprocess.run(["systemctl","start","celikom-mirror-sync.service"],capture_output=True,timeout=120)
p=pathlib.Path("/usr/local/lib/celikom-extension-release/consumer.py")
s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
m=runpy.run_path(str(p))
assert m["trusted_approvals"]().get("0.4.122")==candidate
assert len(m["verify_spool"](candidate))==candidate["size"]
subprocess.run(["systemctl","start","celikom-extension-owner.service"],check=True,timeout=240)
receipt=json.loads(m["read_file"](pathlib.Path("/srv/celikom-releases/private/extension/current-owner.json"),4096,0))
for key in ["version","sha256","size","source_commit","run_id","attempt"]: assert receipt[key]==candidate[key],key
assert receipt["filename"]==candidate["name"] and receipt["channel"]=="owner-only" and receipt["https_verified"] is True
m["verify_https"](candidate)
print("EXTENSION122_PRIVATE_OWNER_DELIVERY_PASS "+json.dumps(candidate,sort_keys=True))
PY
