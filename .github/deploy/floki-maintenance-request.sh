#!/bin/bash
set -Eeuo pipefail
# Existing trusted consumer: exact owner package, full HTTPS hashes, own temp cleanup.
python3 <<'PY'
from pathlib import Path
import subprocess,json,runpy,stat,hashlib
a=json.loads("{\"version\":\"0.4.100\",\"source_commit\":\"d4c6f4d4143d3dda8498cde6987daeabb2d99071\",\"run_id\":\"46259532259\",\"attempt\":\"1\",\"name\":\"celikom-extension-0.4.100.zip\",\"size\":2508874,\"sha256\":\"0d80df04ee874ca8c593a44c6b6185d4497f9d93a5095075b2d973f6dfbe3e30\"}")
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
backend=Path("/srv/celikom/app/staging-20261122")
for name,digest in {"src/Application/TrackUploadStatusService.php":"cfab299c784d87d676cb6456a795f1beea6cb14fb6a2443009cdfc914144f3bb","src/Application/TrackRequestService.php":"7e45a9e3b8f2f4f371621b6aee85a01703dd422bc529466ec9bdad87c1baf7b8","src/Admin/AdminPanel.php":"52b18e29f3fa60cbecd34d244485d532ce456d280ecd02e8e655f0e0e9d3518f","src/Admin/ModerationService.php":"6ac8947fbbf11401dcb01eedab8bea9d84b87402ba85fdd2556359690e08d458"}.items():
 assert hashlib.sha256((backend/name).read_bytes()).hexdigest()==digest
print("EXTENSION_100_LIVE_RESET_AND_REVIEW_HASHES_VERIFIED")
r=subprocess.run(["systemctl","start","celikom-mirror-sync.service"],capture_output=True,timeout=120)
print("EXTENSION_100_MIRROR_SYNC_EXIT",r.returncode)
assert trusted["trusted_approvals"]().get(a["version"])==a
subprocess.run(["systemctl","start","celikom-extension-owner.service"],check=True,capture_output=True,timeout=180)
state=json.loads(trusted["read_file"](Path("/srv/celikom-releases/private/extension/current-owner.json"),4096,0))
expected={"version":a["version"],"sha256":a["sha256"],"size":a["size"],"filename":a["name"],"source_commit":a["source_commit"],"run_id":a["run_id"],"attempt":a["attempt"],"channel":"owner-only","https_verified":True}
assert state==expected
trusted["verify_https"](a)
print("EXTENSION_100_OWNER_RECEIPT_VERIFIED",json.dumps(state,sort_keys=True))
location=json.loads("{\"directory\":\"/home/runner/celikom-build-spool/.work-extension100-owner.VHc7eLG0\",\"node\":\"/home/runner/_work/_tool/node/24.22.3/x64/bin/node\",\"source\":\"d4c6f4d4143d3dda8498cde6987daeabb2d99071\"}")
assert location["directory"].startswith("/home/runner/celikom-build-spool/.work-extension100-owner.") and location["directory"].count("/")==4
uid=str(Path("/srv/celikom/ci-runner/runner/celikom-build-spool").stat().st_uid);assert uid!="0"
subprocess.run(["docker","exec","--user",uid,"celikom-floki-ci01","rm","-rf","--",location["directory"]],check=True,capture_output=True,timeout=30)
print("EXTENSION_100_OWN_ISOLATED_BUILD_DIRECTORY_CLEANED")
PY
