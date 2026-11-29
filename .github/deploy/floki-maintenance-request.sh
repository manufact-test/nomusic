#!/bin/bash
set -Eeuo pipefail
# Existing trusted consumer: exact owner package, full HTTPS hashes, own temp cleanup.
python3 <<'PY'
from pathlib import Path
import subprocess,json,runpy,stat,hashlib
a=json.loads("{\"version\":\"0.4.99\",\"source_commit\":\"9780132a28157a84695592b0d317b3da260219a9\",\"run_id\":\"46255575440\",\"attempt\":\"1\",\"name\":\"celikom-extension-0.4.99.zip\",\"size\":2508853,\"sha256\":\"5005c39fc13af65a91fdcacbf65e988d8ddddeab2d0db96bee57c1e433cc362c\"}")
p=Path("/usr/local/lib/celikom-extension-release/consumer.py");s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
trusted=runpy.run_path(str(p))
backend=Path("/srv/celikom/app/staging-20261122")
for name,digest in {"src/Application/TrackUploadStatusService.php":"55361620041a13d8982ecafec95e4a46011c3084edc53ba639c64de6ebac27cc","src/Application/TrackRequestService.php":"48384cb8825adb70b877a283acb7c879e724e5dc244ce353e239a61715debe10","src/Application/TrackRequestProgress.php":"2205abe29e72e42ed2376dce78753731209644e87b952328c982790a3f5e4f89","src/Admin/AdminPanel.php":"03566809a368d78bef192dde959e664e6294d25d70a80d21a0630bd94be2cbd1"}.items():
 assert hashlib.sha256((backend/name).read_bytes()).hexdigest()==digest
print("EXTENSION_099_LIVE_STATE_BACKEND_HASHES_VERIFIED")
r=subprocess.run(["systemctl","start","celikom-mirror-sync.service"],capture_output=True,timeout=120)
print("EXTENSION_099_MIRROR_SYNC_EXIT",r.returncode)
assert trusted["trusted_approvals"]().get(a["version"])==a
subprocess.run(["systemctl","start","celikom-extension-owner.service"],check=True,capture_output=True,timeout=180)
state=json.loads(trusted["read_file"](Path("/srv/celikom-releases/private/extension/current-owner.json"),4096,0))
expected={"version":a["version"],"sha256":a["sha256"],"size":a["size"],"filename":a["name"],"source_commit":a["source_commit"],"run_id":a["run_id"],"attempt":a["attempt"],"channel":"owner-only","https_verified":True}
assert state==expected
trusted["verify_https"](a)
print("EXTENSION_099_OWNER_RECEIPT_VERIFIED",json.dumps(state,sort_keys=True))
location=json.loads("{\"directory\":\"/home/runner/celikom-build-spool/.work-extension99-owner.lfVGgH38\",\"node\":\"/home/runner/_work/_tool/node/24.22.3/x64/bin/node\",\"source\":\"9780132a28157a84695592b0d317b3da260219a9\"}")
assert location["directory"].startswith("/home/runner/celikom-build-spool/.work-extension99-owner.") and location["directory"].count("/")==4
uid=str(Path("/srv/celikom/ci-runner/runner/celikom-build-spool").stat().st_uid);assert uid!="0"
subprocess.run(["docker","exec","--user",uid,"celikom-floki-ci01","rm","-rf","--",location["directory"]],check=True,capture_output=True,timeout=30)
print("EXTENSION_099_OWN_ISOLATED_BUILD_DIRECTORY_CLEANED")
PY
