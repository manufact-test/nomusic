#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
# Extension122 private CI ZIP inspection only. No DB/app/auth or publication changes.
python3 - <<'PY'
import json, os, pathlib, runpy, stat, subprocess, time
source="6a9f85e859973a05078d5924ea6f3fa3ecf57e03"
run="52825068316"
subprocess.run(["systemctl","start","celikom-mirror-sync.service"],capture_output=True,timeout=120)
git=["git","-c","safe.directory=/home/celikom-mirror/github-mirror.git","--git-dir=/home/celikom-mirror/github-mirror.git"]
subprocess.run(git+["merge-base","--is-ancestor",source,"refs/heads/main"],check=True,timeout=30)
p=pathlib.Path("/usr/local/lib/celikom-extension-release/consumer.py")
s=p.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode & 0o022
m=runpy.run_path(str(p))
spool=m["SPOOL"]
receipt=spool/(source+"-"+run+"-1")/"receipt.json"
deadline=time.monotonic()+180
while not receipt.exists() and time.monotonic()<deadline: time.sleep(3)
entry=json.loads(m["read_file"](receipt,16384,spool.lstat().st_uid))
assert entry["schema"]==1 and entry["state"]=="private-unreleased-ci" and entry["sha"]==source and entry["runId"]==run and entry["attempt"]=="1"
assert len(entry["files"])==1
f=entry["files"][0]
assert f["kind"]=="extension" and f["name"]=="celikom-extension-0.4.122.zip"
candidate={"version":"0.4.122","source_commit":source,"run_id":run,"attempt":"1","name":f["name"],"size":f["bytes"],"sha256":f["sha256"]}
assert len(m["verify_spool"](candidate))==candidate["size"]
print("EXTENSION122_INDEPENDENT_SPOOL_PASS "+json.dumps(candidate,sort_keys=True))
PY
