#!/usr/bin/env bash
# Verify the protected one-time 71 backfill workflow cannot silently publish latest.
set -Eeuo pipefail
python3 - <<'PY'
from pathlib import Path
import base64,subprocess
path=Path(".github/workflows/windows-71-immutable-backfill.yml")
yaml=path.read_text()
assert "environment: floki-deploy" in yaml
assert "workflow_dispatch:" in yaml
assert "windows-71-immutable-backfill.trigger" in yaml
assert "run-id: 46293142580" in yaml
assert "3ee4153698eb6581ec406131122c676987565f3ea68976e1a9b11ee8bc7d2593" in yaml
assert "df0863e1a4acd06737cb4659aaa8028ff23a633b" in yaml
assert yaml.count("60fb70a150f7a9d6c439f2d3f139a065d3d699ab7a5a4a4d272bf3863969dd56")==2
assert "d987892a93498c2a30554b60028642e0ea3f7154058afd04fa356830123dfc03" not in yaml
assert "GITHUB_ACTIONS_TOKEN" not in yaml
assert "GITHUB_FLOKI_DEPLOY_CONNECTION" not in yaml
assert ".github/scripts/floki-windows-signed-spool.py" not in yaml
assert "windows-stable-signed-release.yml" not in yaml
assert "publish_to_production" not in yaml
section=yaml.split("      - name: Protected root-only immutable 71 stage; NEVER touch latest or spool\n",1)[1]
script=section.split("        run: |\n",1)[1]
script="\n".join(line[10:] if line.startswith(" "*10) else line for line in script.splitlines())+"\n"
p=subprocess.run(["bash","-n"],input=script,text=True,capture_output=True)
assert p.returncode==0,p.stderr
head=script.split("cat <<'ROOT_HEAD'\n",1)[1].split("\nROOT_HEAD\n",1)[0]
mid=script.split("cat <<'ROOT_MID'\n",1)[1].split("\nROOT_MID\n",1)[0]
tail=script.split("cat <<'ROOT_TAIL'\n",1)[1].split("\nROOT_TAIL\n",1)[0]
payload=(head+"\n"+base64.b64encode(b"verified-code").decode()+"\n"+mid+"\n"+
         base64.b64encode(b"verified-transfer").decode()+"\n"+tail+"\n")
p=subprocess.run(["bash","-n"],input=payload,text=True,capture_output=True)
assert p.returncode==0,p.stderr
assert 'node "$script"' in tail
assert 'python3 "$importer" receive' in tail
assert '[[ "$(readlink "$root/current")" == versions/0.24.70 ]]' in head
assert '[[ "$(readlink "$root/current")" == versions/0.24.70 ]]' in tail
assert "WINDOWS_71_IMMUTABLE_HTTP_READY_PUBLIC_STILL_70" in tail
assert 'c.CUSTOMER/"versions"/"0.24.71"' in tail
assert 'fcntl.flock(fd,fcntl.LOCK_EX|fcntl.LOCK_NB)' in tail
assert 'c.verify_signed("0.24.71",a)' in tail
assert 'c.atomic_immutable_copy(src,stage/name,expected_sha,size)' in tail
assert 'WINDOWS_CUSTOMER_71_IMMUTABLE_HTTPS_FULL_HASH_VERIFIED_PUBLIC_STILL_70' in tail
assert 'pub["version"]=="0.24.70" and pub["sequence"]==17' in tail
assert 'c.publish(' not in tail
assert 'replace_file(' not in tail
assert 'atomically_point_accepted_installer(' not in tail
print("W229_PROTECTED_71_IMMUTABLE_ONLY_DEPLOY_WORKFLOW_PASS")
PY
