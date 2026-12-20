#!/usr/bin/env python3
"""A1-496 fail-closed scoped prebuild gate against OWNER GO 24025620 source."""
from pathlib import Path
import os,subprocess
ROOT=Path(__file__).resolve().parents[3]
BASE="912db04859785b414d94b40e32ced8d468d28e3a"
BRANCH="feature/android-main-update-center-20261220"
J="android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/"
ALLOWED={
    J+"NativeOwnerUpdateCenter.java",
    J+"NativeCelikomWebPanel.java",
    "android/native-yandex-hooklab/ci/a1_496_update_install_manifest.py",
    "android/native-yandex-hooklab/ci/test_a1_496_update_install_manifest.py",
    "android/native-yandex-hooklab/ci/a1_496_prebuild_gate.py",
    "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
}
def git(*args):
    return subprocess.check_output(["git",*args],cwd=ROOT,text=True).strip()
def main():
    if os.getenv("GITHUB_REF_NAME","")!=BRANCH:
        raise SystemExit("A1_496_UNEXPECTED_BUILD_BRANCH")
    if os.getenv("CELIKOM_A1_SOURCE_VERSION_CODE","")!="24025621":
        raise SystemExit("A1_496_WRONG_CANDIDATE_VERSION")
    if os.getenv("CELIKOM_A1_UPDATE_CENTER_ENABLED","")!="1":
        raise SystemExit("A1_496_INSTALL_PERMISSION_DISABLED")
    if git("merge-base",BASE,"HEAD")!=BASE:
        raise SystemExit("A1_496_ACCEPTED_SOURCE_NOT_IN_HISTORY")
    touched=set(git("diff","--name-only",BASE,"HEAD","--",
        "android/native-yandex-hooklab").splitlines())
    if not touched<=ALLOWED:
        raise SystemExit("A1_496_UNAUTHORIZED_ANDROID_CHANGES: "+repr(sorted(touched-ALLOWED)))
    if not {J+"NativeOwnerUpdateCenter.java",J+"NativeCelikomWebPanel.java"}<=touched:
        raise SystemExit("A1_496_UPDATE_CLIENT_MISSING")
    for name in ("NativeOwnerControlPlane.java","NativeModeAudioCacheKeyScope.java",
                 "CelikoFileInfoResponsePatcher.java","ExitCallsiteWitness.java",
                 "NativeWindowSongPresence.java","NativeCelikomBackgroundPresence.java"):
        path=J+name
        if git("rev-parse","HEAD:"+path)!=git("rev-parse",BASE+":"+path):
            raise SystemExit("A1_496_AUDIO_OR_STATUS_BASE_DRIFT: "+path)
    builder=(ROOT/"android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text()
    assert '(A1_496_BRANCH, 24025621),' in builder
    assert 'add_update_install_permission(changed,base_split=True)' in builder
    updater=(ROOT/J/"NativeOwnerUpdateCenter.java").read_text()
    assert '048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf' in updater
    print("A1_496_ACCEPTED_24025620_AUDIO_STATUS_UNCHANGED")
    print("A1_496_OWNER_UPDATE_CANDIDATE_SAFE_SCOPE_PASS")
if __name__=="__main__":main()
