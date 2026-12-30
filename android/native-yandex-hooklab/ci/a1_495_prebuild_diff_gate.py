#!/usr/bin/env python3
"""A1-493: fail-closed, full-index Git evidence + file-specific rollback before any APK build.

All artifacts are generated from the SAME checked-out source SHA. No remote writes,
no original source mutation, no private diagnostics/signing keys in this report.
"""
from __future__ import annotations
import datetime as dt
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile

BASE="f54cb32711ae50d95a9e7706f433f9d68b318bf5"
OWNER_BASE="07544c3df993e0ed7f02bf7a690a422f62880fd7"
BRANCH="fix/android-a1-495-background-status-lifecycle-20261220"
ROOT=Path(__file__).resolve().parents[3]
JAVA="android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/"
ALLOWED={
    ".github/workflows/android-a1-488-catalogue-readonly.yml",
    ".github/workflows/android-a1-488-status-validation.yml",
    ".github/workflows/android-a1-488-owner-private.yml",
    ".github/workflows/android-a1-489-catalogue-readonly.yml",
    ".github/workflows/android-a1-489-status-validation.yml",
    ".github/workflows/android-a1-489-owner-private.yml",
    "android/native-yandex-hooklab/ci/a1_489_prebuild_diff_gate.py",
    ".github/workflows/android-a1-491-catalogue-readonly.yml",
    ".github/workflows/android-a1-491-status-validation.yml",
    ".github/workflows/android-a1-491-owner-private.yml",
    ".github/workflows/android-a1-491-identity-validation.yml",
    "docs/android/A1-491-CANONICAL-FLOKI-STATUS-REPAIR-20261220.md",
    JAVA+"NativeCelikomWebPanel.java",
    JAVA+"NativeWindowSongPresence.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeWindowSongPresenceTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeWindowStatusHttpFixtureRunner.java",
    "android/native-yandex-hooklab/ci/test_a1_405_http_js_integration.py",
    "android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs",
    "android/native-yandex-hooklab/ci/test_a1_488_status.py",
    "android/native-yandex-hooklab/ci/test_a1_405_status_trace_contract.py",
    "android/native-yandex-hooklab/ci/a1_488_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/a1_491_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/a1_492_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_492_status.py",
    "android/native-yandex-hooklab/ci/test_a1_492_status_trace_contract.py",
    "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
    "docs/android/A1-488-EXACT-DIFF-AND-ROLLBACK-PROTOCOL-20261220.md",
    "docs/android/A1-488-ROOT-CAUSE-RESEARCH-20261220.md",
    "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
}
ALLOWED |= {
    ".github/workflows/android-a1-492-validation.yml",
    ".github/workflows/android-a1-492-owner-private.yml",
    "android/native-yandex-hooklab/ci/a1_492_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_492_status.py",
    "android/native-yandex-hooklab/ci/test_a1_492_status_trace_contract.py",
    "docs/android/A1-492-NEXT-CHAT-DIAGNOSTIC-CLEANUP-AND-KRYLYA-SPEED-HANDOFF-20261220.md",
    "docs/android/CELIKOM-ANDROID-AFTER-A1-491-TASK-QUEUE-20261220.md",
    JAVA+"DiagnosticSessionBuffer.java",
    JAVA+"NativeCurrentSongStatusTrace.java",
    JAVA+"NativeOwnerControlPlane.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/DiagnosticSessionBufferTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeCurrentSongStatusTraceTest.java",
}
ALLOWED |= {
    "server/src/Application.php",
    "server/src/Application/TrackUploadStatusService.php",
    "server/tests/status-metadata-batch.php",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeMetadataBatchStatusTest.java",
    "android/native-yandex-hooklab/ci/a1_493_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_493_status.py",
    "android/native-yandex-hooklab/ci/test_a1_493_status_trace_contract.py",
    ".github/workflows/android-a1-493-validation.yml",
    ".github/workflows/android-a1-493-owner-private.yml",
    "docs/android/A1-493-SOURCE-DELIVERY-HANDOFF-20261220.md",
}
REQUIRED={
    JAVA+"NativeCelikomWebPanel.java",
    JAVA+"NativeWindowSongPresence.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeWindowSongPresenceTest.java",
    "android/native-yandex-hooklab/ci/test_a1_488_status.py",
    ".github/workflows/android-a1-488-owner-private.yml",
    ".github/workflows/android-a1-491-owner-private.yml",
    "android/native-yandex-hooklab/ci/a1_491_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/a1_492_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_492_status.py",
    "android/native-yandex-hooklab/ci/test_a1_492_status_trace_contract.py",
}
REQUIRED |= {
    ".github/workflows/android-a1-492-validation.yml",
    ".github/workflows/android-a1-492-owner-private.yml",
    "android/native-yandex-hooklab/ci/a1_492_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_492_status.py",
    "android/native-yandex-hooklab/ci/test_a1_492_status_trace_contract.py",
    "docs/android/A1-492-NEXT-CHAT-DIAGNOSTIC-CLEANUP-AND-KRYLYA-SPEED-HANDOFF-20261220.md",
    "docs/android/CELIKOM-ANDROID-AFTER-A1-491-TASK-QUEUE-20261220.md",
    JAVA+"DiagnosticSessionBuffer.java",
    JAVA+"NativeCurrentSongStatusTrace.java",
    JAVA+"NativeOwnerControlPlane.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/DiagnosticSessionBufferTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeCurrentSongStatusTraceTest.java",
}
REQUIRED |= {
    "server/src/Application.php",
    "server/src/Application/TrackUploadStatusService.php",
    "server/tests/status-metadata-batch.php",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeMetadataBatchStatusTest.java",
    "android/native-yandex-hooklab/ci/a1_493_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_493_status.py",
    "android/native-yandex-hooklab/ci/test_a1_493_status_trace_contract.py",
    ".github/workflows/android-a1-493-validation.yml",
    ".github/workflows/android-a1-493-owner-private.yml",
}
ALLOWED |= {
    "docs/android/A1-494-24025618-NOGO-RESTORE-MY-WAVE-BEFORE-CATALOGUE-AND-BENEFITS-HANDOFF-20261220.md",
    ".github/workflows/android-a1-494-owner-private.yml",
    ".github/workflows/android-a1-494-validation.yml",
    "android/native-yandex-hooklab/ci/a1_494_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_494_status.py",
    "android/native-yandex-hooklab/ci/test_a1_494_status_trace_contract.py",
    "docs/android/A1-494-ONE-TASK-RESTORE-MY-WAVE-20261220.md",
    "docs/android/A1-494-SOURCE-DELIVERY-HANDOFF-20261220.md"
}
REQUIRED |= {
    ".github/workflows/android-a1-494-owner-private.yml",
    ".github/workflows/android-a1-494-validation.yml",
    "android/native-yandex-hooklab/ci/a1_494_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_494_status.py",
    "android/native-yandex-hooklab/ci/test_a1_494_status_trace_contract.py",
    "docs/android/A1-494-ONE-TASK-RESTORE-MY-WAVE-20261220.md",
    "docs/android/A1-494-SOURCE-DELIVERY-HANDOFF-20261220.md"
}
ALLOWED |= {
    ".github/workflows/android-a1-495-owner-private.yml",
    ".github/workflows/android-a1-495-validation.yml",
    "android/native-yandex-hooklab/ci/a1_495_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_495_status.py",
    "android/native-yandex-hooklab/ci/test_a1_495_status_trace_contract.py",
    "docs/android/A1-495-STATUS-AND-BACKGROUND-SCOPE-20261220.md",
    "docs/android/CELIKOM-ANDROID-AFTER-A1-491-TASK-QUEUE-20261220.md",
    "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomBackgroundPresence.java",
    "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java"
}
REQUIRED |= {
    ".github/workflows/android-a1-495-owner-private.yml",
    ".github/workflows/android-a1-495-validation.yml",
    "android/native-yandex-hooklab/ci/a1_495_prebuild_diff_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_495_status.py",
    "android/native-yandex-hooklab/ci/test_a1_495_status_trace_contract.py",
    "docs/android/A1-495-STATUS-AND-BACKGROUND-SCOPE-20261220.md",
    "docs/android/CELIKOM-ANDROID-AFTER-A1-491-TASK-QUEUE-20261220.md",
    "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomBackgroundPresence.java",
    "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java"
}
EXPECTED_VERSION="24025620"

def run(*a, cwd=ROOT,check=True):
    return subprocess.run(a,cwd=cwd,check=check,capture_output=True)
def get(*a):
    return run("git",*a).stdout.decode("utf-8").strip()
def file_bytes(rev,path):
    x=run("git","cat-file","blob",f"{rev}:{path}",check=False)
    if x.returncode:return None
    return x.stdout
def sha(x):
    return hashlib.sha256(x).hexdigest()
def fail(reason):
    raise SystemExit("A1_495_DIFF_EVIDENCE_NO_GO: "+reason)

def main(out):
    out.mkdir(parents=True,exist_ok=True)
    head=get("rev-parse","HEAD")
    if len(head)!=40 or get("merge-base",BASE,head)!=BASE:fail("golden ancestry")
    if get("merge-base",OWNER_BASE,head)!=OWNER_BASE:fail("owner-tested ancestry")
    branch=os.getenv("GITHUB_REF_NAME","")
    if branch and branch!=BRANCH:fail("unexpected branch "+branch)
    if os.getenv("CELIKOM_A1_SOURCE_VERSION_CODE",EXPECTED_VERSION)!=EXPECTED_VERSION:
        fail("wrong owner APK version")
    if os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL","0")!="0":fail("fresh install")

    # The protected remote ref must not move, even if a candidate builds.
    if os.getenv("GITHUB_ACTIONS"):
        remote="refs/remotes/origin/golden/android-a1-v24025613-a1-487-owner-accepted-20261220"
        ref=run("git","show-ref","--verify","--hash",remote,check=False)
        if ref.returncode or ref.stdout.decode().strip()!=BASE:
            fail("GOLDEN branch not preserved at exact source")

    tracked = get("diff","--name-only",BASE,head).splitlines()
    if not tracked or set(tracked)-ALLOWED or not REQUIRED.issubset(set(tracked)):
        fail("changed/required allowlist "+str(sorted(set(tracked)-ALLOWED))
            +" missing "+str(sorted(REQUIRED-set(tracked))))
    # Filename whitespace-safe file identities; A1-488 only has ASCII paths.
    raw=run("git","diff","--raw","--full-index",BASE,head).stdout
    names=run("git","diff","--name-status",BASE,head).stdout
    patch=run("git","diff","--binary","--full-index","--find-renames",BASE,head).stdout
    if not raw or not names or not patch or b"diff --git " not in patch:
        fail("empty/truncated patch")
    from tempfile import NamedTemporaryFile
    patch_path=out/"A1-495-FULL-EXACT-GOLDEN-TO-CANDIDATE.patch"
    patch_path.write_bytes(patch)
    (out/"A1-495-NAME-STATUS.txt").write_bytes(names)
    (out/"A1-495-GIT-RAW.txt").write_bytes(raw)
    if run("git","apply","--reverse","--check",str(patch_path),check=False).returncode:
        fail("full diff cannot reverse from candidate")

    owner_patch=run("git","diff","--binary","--full-index",OWNER_BASE,head).stdout
    owner_path=out/"A1-495-FULL-EXACT-V24025616-TO-CANDIDATE.patch"
    owner_path.write_bytes(owner_patch)
    if run("git","apply","--reverse","--check",str(owner_path),check=False).returncode:
        fail("owner-tested source diff cannot reverse")
    records=[]
    for path in tracked:
        old=file_bytes(BASE,path)
        new=file_bytes(head,path)
        if old is None and new is None:fail("invisible change "+path)
        oldblob=get("rev-parse",f"{BASE}:{path}") if old is not None else None
        newblob=get("rev-parse",f"{head}:{path}") if new is not None else None
        status=("ADDED" if old is None else "DELETED" if new is None
                else "MODIFIED")
        # Each Git ID must independently hash the raw complete old/new blob.
        for b,oid in ((old,oldblob),(new,newblob)):
            if b is None:continue
            hashed=subprocess.run(["git","hash-object","--stdin"],cwd=ROOT,
                input=b,stdout=subprocess.PIPE,check=True).stdout.decode().strip()
            if hashed!=oid:fail("blob corruption "+path)
        records.append({
            "path":path,"status":status,
            "old_git_blob":oldblob,"new_git_blob":newblob,
            "old_sha256":sha(old) if old is not None else None,
            "new_sha256":sha(new) if new is not None else None,
            "exact_old_source":f"git show {BASE}:{path}" if old is not None else None,
            "exact_new_source":f"git show {head}:{path}" if new is not None else None,
            "surgical_rollback":(
                f"git restore --source={BASE} -- {path}" if old is not None
                else f"git rm -- {path}"),
        })
    # Rollback each specific file on a fresh isolated worktree; never overwrite
    # a user's local working tree and never move the GOLDEN ref.
    with tempfile.TemporaryDirectory(prefix="a1-488-exact-rollback-") as tmp:
        clone=Path(tmp)/"candidate"
        run("git","worktree","add","--detach",str(clone),head)
        try:
            for r in records:
                path=r["path"]
                if r["old_git_blob"] is None:
                    run("git","rm","--",path,cwd=clone)
                    if (clone/path).exists():fail("added-file rollback "+path)
                else:
                    run("git","restore",f"--source={BASE}","--",path,cwd=clone)
                    if get("hash-object",str(clone/path))!=r["old_git_blob"]:
                        fail("surgical rollback sha "+path)
                # Revert ONLY current test-file, preserving unrelated files.
                if r["new_git_blob"] is None:
                    run("git","reset","--hard",head,cwd=clone)
                else:
                    run("git","restore",f"--source={head}","--",path,cwd=clone)
                # The recovery test checkout is a disposable worktree only.
        finally:
            run("git","worktree","remove","--force",str(clone))
    # Freeze all source files except the two status-only classes.
    changed_java={p for p in tracked if p.startswith(JAVA)}
    if changed_java!={JAVA+"NativeCelikomWebPanel.java",JAVA+"NativeWindowSongPresence.java",
                      JAVA+"DiagnosticSessionBuffer.java", JAVA+"NativeCurrentSongStatusTrace.java",
                      JAVA+"NativeOwnerControlPlane.java",JAVA+"ExitCallsiteWitness.java",
                      JAVA+"NativeCelikomBackgroundPresence.java"}:
        fail("frozen audio/runtime Java was modified")
    if any(p.startswith(("server/","android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/"))
           and p not in changed_java and p not in {"server/src/Application.php", "server/src/Application/TrackUploadStatusService.php", "server/tests/status-metadata-batch.php"} for p in tracked):
        fail("unexpected runtime path")
    report={
        "schema":"a1_495_exact_diff_v1",
        "verdict":"A1_495_DIFF_EVIDENCE_COMPLETE_PASS",
        "golden_task":"A1-487",
        "owner_accepted_base":"A1-491",
        "owner_accepted_version_code":24025616,
        "owner_accepted_commit":OWNER_BASE,
        "owner_exact_patch_file":owner_path.name,
        "owner_exact_patch_sha256":sha(owner_patch),
        "owner_exact_patch_bytes":len(owner_patch),
        "golden_version_code":24025613,
        "golden_branch":"golden/android-a1-v24025613-a1-487-owner-accepted-20261220",
        "golden_commit":BASE,
        "candidate_commit":head,
        "candidate_tree":get("rev-parse",f"{head}^{{tree}}"),
        "candidate_branch":BRANCH,
        "candidate_version_code":int(EXPECTED_VERSION),
        "change_count":len(records),
        "changed_files":records,
        "full_patch_file":patch_path.name,
        "full_patch_bytes":len(patch),
        "full_patch_sha256":sha(patch),
        "raw_diff_sha256":sha(raw),
        "name_status_sha256":sha(names),
        "frozen_java_changed":False,
        "allowed_changed_java_files":sorted(changed_java),
        "package":"pro.celikom.yandex.nativeclonelab",
        "owner_signer_cert_sha256":"048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf",
        "install_mode":"UPDATE_EXISTING",
        "native_runtime_tested":False,
        "audio_tested":False,
        "owner_accepted":False,
    }
    (out/"A1-495-EXACT-DIFF-MANIFEST.json").write_text(
        json.dumps(report,ensure_ascii=False,indent=2,sort_keys=True)+"\n",encoding="utf-8")
    print("A1_495_DIFF_EVIDENCE_COMPLETE_PASS")
    print("A1_495_CANDIDATE_SOURCE="+head)
    print("A1_495_PATCH_SHA256="+report["full_patch_sha256"])
    print("A1_495_PATH_COUNT="+str(len(records)))

if __name__=="__main__":
    try: main(Path(sys.argv[1]) if len(sys.argv)>1 else Path("/tmp/a1-491-diff"))
    except subprocess.CalledProcessError as e:fail(f"git command failed ({e.returncode})")
