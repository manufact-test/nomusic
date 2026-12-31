#!/usr/bin/env python3
"""A1-496 fail-closed scoped prebuild gate against OWNER GO 24025620 source."""
# A1-616 private support-evidence diagnostic candidate 100.75 / 24025703 UPDATE_EXISTING over 100.74; no audio/ID-A/ID-B/playback changes.
from pathlib import Path
import os,subprocess,sys,json,datetime as dt,ast
ROOT=Path(__file__).resolve().parents[3]
BASE="912db04859785b414d94b40e32ced8d468d28e3a"
BRANCH="main"
J="android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/"
ALLOWED={
    # A1-616: explicit support payload and privacy regression only.
    J+"NativeSupportEvidence.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeSupportEvidenceTest.java",
    # A1-614: only a bounded diagnostic snapshot, no playback/ID/UI change.
    J+"DiagnosticSessionBuffer.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/DiagnosticSessionBufferTest.java",
    J+"NativeOwnerUpdateCenter.java",
    J+"NativeCelikomWebPanel.java",
    J+"NativeOwnerControlPlane.java",
    J+"ExitCallsiteWitness.java",
    # A1-598: only the exact newly approved current song. Strictly scoped
    # one-shot guard and passive signed-source read proof; no broader allowlist.
    J+"NativeApprovedSongSourceRefreshGate.java",
    J+"ModeTransitionSourceReadWitness.java",
    "android/native-yandex-hooklab/exit-callsite-witness-module/tests/A1598SourceRefreshHarness.java",
    J+"NativeRendererStreamEvidence.java",
    J+"NativeSourceBatchTrace.java",
    J+"StageBAudioEvidence.java",
    J+"A1513IdBReadOnlyWitness.java",
    # A1-530 read-only diagnostic ledger, never a playback or ID-A component.
    J+"A1530IdBSessionAudit.java",
    J+"NativeExoFactoryProductWitness.java",
    J+"NativeWindowSongPresence.java",
    J+"NativeCurrentSong.java",
    J+"NativeYandexTrackLink.java",
    J+"NativeCelikomNotification.java",
    # A1-571: audited account-scoped exact ID-B proof latch and one-shot admin binding;
    # never ID-A or audio.
    J+"NativeCelikomBackgroundPresence.java",
    J+"NativeIdBStatusReadLatch.java",
    J+"NativeIdBCurrentSongIdentity.java",
    J+"NativeIdBSubmissionWait.java",
    J+"NativeTrackContributionPresence.java",
    # A1-576: account-stable Suggest receipts and encrypted-session key migration;
    # no ID-A, ID-B proof, or audio source is modified by this receipt-only follow-up.
    J+"NativeOwnerSession.java",
    J+"NativeSuggestionReceiptScope.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeSuggestionReceiptScopeTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeCurrentSongTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeRamilTrackOnlyLineageTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeSourceBatchTraceTest.java",
    # Deterministic NAV48 fixture: retain all 16 weakly indexed wrapper links so
    # the intended eviction is exercised rather than depending on JVM GC timing.
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeRendererStreamEvidenceTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/ModeTransitionSourceReadWitnessTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/A1513IdBReadOnlyWitnessTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/A1530IdBSessionAuditTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeExoFactoryProductWitnessTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeWindowSongPresenceTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeWindowStatusHttpFixtureRunner.java",
    "android/native-yandex-hooklab/ci/test_a1_405_http_js_integration.py",
    "android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs",
    "android/native-yandex-hooklab/ci/test_a1_392_fileinfo_publisher_id_status_buttons.py",
    "android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py",
    "android/native-yandex-hooklab/ci/test_a1_397_song_identity_correlation.py",
    "android/native-yandex-hooklab/ci/test_a1_563_idb_contribution_status.py",
    "android/native-yandex-hooklab/ci/a1_564_decoder_gap_probe.py",
    "android/native-yandex-hooklab/ci/test_a1_564_decoder_gap_probe.py",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeIdBCurrentSongIdentityTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeIdBSubmissionWaitTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeTrackContributionPresenceTest.java",
    "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeIdBStatusReadLatchTest.java",
    "android/native-yandex-hooklab/ci/test_a1_495_status.py",
    "android/native-yandex-hooklab/exit-callsite-witness-module/app/build.gradle.kts",
    "android/native-yandex-hooklab/ci/a1_496_update_install_manifest.py",
    "android/native-yandex-hooklab/ci/test_a1_496_update_install_manifest.py",
    "android/native-yandex-hooklab/ci/a1_496_prebuild_gate.py",
    "android/native-yandex-hooklab/ci/a1_497_prebuild_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_497_private_owner_update.py",
    "android/native-yandex-hooklab/ci/test_a1_498_ota_diagnostics.py",
    "android/native-yandex-hooklab/ci/owner_phone_diagnostic_artifact.py",
    "android/native-yandex-hooklab/ci/test_owner_build_only_artifact.py",
    "android/native-yandex-hooklab/ci/test_owner_phone_diagnostic_artifact.py",
    "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
    "android/native-yandex-hooklab/ci/a1_private_track_id_api_provenance.py",
    "android/native-yandex-hooklab/ci/test_a1_private_track_id_api_provenance.py",
}
def git(*args):
    return subprocess.check_output(["git",*args],cwd=ROOT,text=True).strip()
def main():
    # A1-591: private 100.58 / 24025686 Upload GET reuse; Suggest 100.57 HONOR 50 runtime PASS; no Stable/OTA/Floki.
    if os.getenv("CELIKOM_A1_EXPECTED_BRANCH",os.getenv("GITHUB_REF_NAME",""))!=BRANCH:
        raise SystemExit("A1_496_UNEXPECTED_BUILD_BRANCH")
    if os.getenv("CELIKOM_A1_SOURCE_VERSION_CODE","")!="24025703":
        raise SystemExit("A1_497_WRONG_CANDIDATE_VERSION")
    if os.getenv("CELIKOM_A1_UPDATE_CENTER_ENABLED","")!="1":
        raise SystemExit("A1_496_INSTALL_PERMISSION_DISABLED")
    if git("merge-base",BASE,"HEAD")!=BASE:
        raise SystemExit("A1_496_ACCEPTED_SOURCE_NOT_IN_HISTORY")
    touched=set(git("diff","--name-only",BASE,"HEAD","--",
        "android/native-yandex-hooklab").splitlines())
    if not touched<=ALLOWED:
        raise SystemExit("A1_497_UNAUTHORIZED_ANDROID_CHANGES: "+repr(sorted(touched-ALLOWED)))
    required_a1_511={
        J+"NativeRendererStreamEvidence.java",
        J+"NativeSourceBatchTrace.java",
        J+"StageBAudioEvidence.java",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeRamilTrackOnlyLineageTest.java",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeSourceBatchTraceTest.java",
    }
    if not required_a1_511<=touched:
        raise SystemExit("A1_511_DIAGNOSTIC_SOURCE_OR_TEST_MISSING")
    required_a1_513={J+"A1513IdBReadOnlyWitness.java",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/A1513IdBReadOnlyWitnessTest.java"}
    if not required_a1_513<=touched:
        raise SystemExit("A1_513_IDB_READONLY_WITNESS_OR_JVM_TEST_MISSING")
    required_a1_556={
        "android/native-yandex-hooklab/ci/a1_private_track_id_api_provenance.py",
        "android/native-yandex-hooklab/ci/test_a1_private_track_id_api_provenance.py",
    }
    if not required_a1_556<=touched:
        raise SystemExit("A1_556_SIGNED_TRACK_FIELD_PROVENANCE_OR_TEST_MISSING")
    if not {J+"NativeOwnerUpdateCenter.java",J+"NativeCelikomWebPanel.java"}<=touched:
        raise SystemExit("A1_496_UPDATE_CLIENT_MISSING")
    for name in ("NativeModeAudioCacheKeyScope.java",
                 "CelikoFileInfoResponsePatcher.java"):
        path=J+name
        if git("rev-parse","HEAD:"+path)!=git("rev-parse",BASE+":"+path):
            raise SystemExit("A1_496_AUDIO_BASE_DRIFT: "+path)
    # A1-571 approved source-only transient ID-B proof latch baseline.
    # test_a1_495_status.py pins the reviewed ExitCallsiteWitness, background, and identity blobs.
    # Pin complete Java blobs; any later unreviewed change still fails closed.
    idb_approved="cc13cd0c11faef85feb043f03eacc9f226fda477"
    # A1-601 approves only same-song verified GET retention across a temporary Source join gap and one final ID-B check before Suggest POST; ID-B identity and audio remain pinned.
    # explicit resolution/GET/response/WebView trace plus empty-success normalization.
    # The ID-B proof resolver and one-shot submission wait remain pinned to A1-571.
    approved_status_blobs={
        "NativeCelikomBackgroundPresence.java":"aa59f61e8c0a00cc501742224cf3e959560186e6",
        "NativeTrackContributionPresence.java":"3e8b4bb6d58fe04b774b422120619fa6f925a1c5",
    }
    # The A1-587 status receipt is byte-pinned; original A1-563 version
    # remains immutable in commit 7020d6d for an auditable narrow diff.
    if git("rev-parse","7020d6d:"+J+"NativeTrackContributionPresence.java")!="2e1854a074fa461bef9c0a3a595e3c879fd9233b":
        raise SystemExit("A1_587_CONTRIBUTION_BASELINE_CHANGED")
    # A1-588: the old protected status implementation stays pinned in the
    # previous 100.53 commit; the new status-only replay is a reviewed blob.
    if git("rev-parse","c801434390f22ffb376da7a36671d6557e4c1060:"+J+"NativeCelikomBackgroundPresence.java")!="bec5463f67627d6571bc234eb745d25abf85bc8a":
        raise SystemExit("A1_588_STATUS_BASELINE_CHANGED")
    for name,blob in approved_status_blobs.items():
        path=J+name
        if git("rev-parse","HEAD:"+path)!=blob:
            raise SystemExit("A1_580_STATUS_READ_SOURCE_DRIFT: "+path)
    for name in ("NativeIdBCurrentSongIdentity.java","NativeIdBSubmissionWait.java"):
        path=J+name
        if git("rev-parse","HEAD:"+path)!=git("rev-parse",idb_approved+":"+path):
            raise SystemExit("A1_567_PROTECTED_IDB_SOURCE_DRIFT: "+path)
    builder_path=ROOT/"android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py"
    builder=builder_path.read_text()
    # Fail before the expensive build if the next private version guard is not valid Python.
    ast.parse(builder,filename=str(builder_path))
    assert '(A1_496_BRANCH, 24025621),' in builder
    assert '(A1_496_BRANCH, 24025622),' in builder
    assert '(A1_496_BRANCH, 24025623),' in builder
    assert '(A1_496_BRANCH, 24025624),' in builder
    assert '(A1_496_BRANCH, 24025626),' in builder
    assert '(A1_496_BRANCH, 24025630),' in builder
    assert '(A1_496_BRANCH, 24025631),' in builder
    assert '(A1_496_BRANCH, 24025632),' in builder
    assert '(A1_496_BRANCH, 24025633),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025641),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025642),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025643),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025644),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025645),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025646),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025647),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025648),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025649),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025650),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025651),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025652),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025653),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025655),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025656),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025658),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025659),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025666),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025668),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025670),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025671),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025673),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025674),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025675),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025676),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025677),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025678),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025679),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025680),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025681),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025682),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025683),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025684),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025685),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025686),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025687),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025688),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025689),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025690),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025691),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025692),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025693),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025694),' in builder  # previous A1-604 candidate
    assert '(A1_502_MAIN_BRANCH, 24025695),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025696),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025697),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025698),' in builder
    assert '(A1_502_MAIN_BRANCH, 24025699),' in builder  # previous A1-612 candidate
    assert '(A1_502_MAIN_BRANCH, 24025700),' in builder  # previous A1-613 candidate
    assert '(A1_502_MAIN_BRANCH, 24025701),' in builder  # previous A1-614 candidate
    assert '(A1_502_MAIN_BRANCH, 24025702),' in builder  # previous A1-615 candidate
    assert '(A1_502_MAIN_BRANCH, 24025703),' in builder  # current A1-616 candidate
    version_guard = next((line for line in builder.splitlines() if 'int(VERSION) in (' in line), '')
    assert '24025666' in version_guard
    assert '24025668' in version_guard
    assert '24025670' in version_guard
    assert '24025671' in version_guard
    assert '24025673' in version_guard
    assert '24025674' in version_guard
    assert '24025675' in version_guard
    assert '24025676' in version_guard
    assert '24025677' in version_guard
    assert '24025678' in version_guard
    assert '24025679' in version_guard
    assert '24025680' in version_guard
    assert '24025681' in version_guard
    assert '24025682' in version_guard
    assert '24025683' in version_guard
    assert '24025684' in version_guard
    assert '24025685' in version_guard
    assert '24025686' in version_guard
    assert '24025687' in version_guard
    assert '24025688' in version_guard
    assert '24025689' in version_guard
    assert '24025690' in version_guard
    assert '24025691' in version_guard
    assert '24025692' in version_guard
    assert '24025693' in version_guard
    assert '24025694' in version_guard
    assert '24025695' in version_guard
    assert '24025696' in version_guard
    assert '24025697' in version_guard
    assert '24025698' in version_guard
    assert '24025699' in version_guard
    assert '24025700' in version_guard
    assert '24025702' in version_guard
    assert '24025703' in version_guard
    assert 'add_update_install_permission(changed,base_split=True)' in builder
    app_gradle=(ROOT/"android/native-yandex-hooklab/exit-callsite-witness-module/app/build.gradle.kts").read_text()
    assert "implementation(files(apksignerJar))" in app_gradle
    assert "build-tools/35.0.0/lib/apksigner.jar" in app_gradle
    assert "org.lsposed.hiddenapibypass:hiddenapibypass:6.1" in app_gradle
    updater=(ROOT/J/"NativeOwnerUpdateCenter.java").read_text()
    assert 'A1502_PUBLIC_TRACK_ID_SEPARATION_UI_20261222' in updater
    assert 'готово к установке.' in updater
    assert '048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf' in updater
    panel=(ROOT/J/"NativeCelikomWebPanel.java").read_text()
    assert '-webkit-tap-highlight-color: transparent !important;' in panel
    assert 'windowPresence.publisherForStatus(' in panel
    if len(sys.argv)>1:
        folder=Path(sys.argv[1])
        folder.mkdir(parents=True,exist_ok=True)
        proof={"schema":1,"status":"PASS","source":git("rev-parse","HEAD"),
               "owner_accepted_source":BASE,
               "accepted_source_versionCode":24025620,
               "candidate_versionCode":24025703,
               "changed_android_paths":sorted(touched),
               "audit_utc":dt.datetime.now(dt.timezone.utc).isoformat()}
        (folder/"A1-497-EXACT-SCOPE-PROOF.json").write_text(
            json.dumps(proof,indent=2,ensure_ascii=False)+"\n")
    print("A1_497_ACCEPTED_24025620_AUDIO_STATUS_UNCHANGED")
    print("A1_558_OWNER_UPDATE_CANDIDATE_SAFE_SCOPE_PASS")
if __name__=="__main__":main()
