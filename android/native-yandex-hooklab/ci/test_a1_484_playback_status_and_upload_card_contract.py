#!/usr/bin/env python3
"""A1-484: freeze A1-483 accepted audio and helper; narrow UI-only status regression."""
import json,re,subprocess,unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
BASE="1a13046846ac17565fcec9ba0bcad87d50a1de76"
AUDIO="4b1a06825256d4b7e2e295021b95e5e1d175d768"
GOLDEN="8bd2a7cc278f32ded8a262bb14a4026bf42847b7"
REL="android/native-yandex-hooklab/exit-callsite-witness-module/"
JAVA=ROOT/REL/"app/src/main/java/pro/celikom/a1exitwitness"
PROTECTED=(
    "CelikoFileInfoResponsePatcher.java","CelikoCipherPassthrough.java",
    "FileInfoGrantCache.java","NativeFileInfoReplacementPolicy.java",
    "FckResponseConstructorContract.java","FckResponseBodyContract.java",
    "FileInfoPlaybackCorrelation.java","NativeRendererStreamEvidence.java",
    "NativePublisherTransport.java","NativeModeAudioCacheKeyScope.java",
    "NativeFileInfoUrlCapture.java","CelikomModeBootstrapLease.java",
    "CelikomOwnedRestartRequest.java","ModeTransitionSourceReadWitness.java",
    "NativeOwnerControlPlane.java","NativeCustomerUpload.java",
    "NativeCurrentSong.java","CelikomRestartTrampolineActivity.java",
)
def source(file,rev):
    return subprocess.check_output(["git","show",str(rev)+":"+str(file.relative_to(ROOT))],cwd=ROOT)
def between(source,start,end):
    return source[source.index(start):source.index(end,source.index(start))]
class A1484Contract(unittest.TestCase):
    def test_audio_host_and_actual_restart_byte_for_byte(self):
        for name in PROTECTED:
            with self.subTest(name=name):
                f=JAVA/name
                self.assertEqual(f.read_bytes(),source(f,AUDIO))
                self.assertEqual(f.read_bytes(),source(f,BASE))
        for name in PROTECTED[:9]:
            with self.subTest(golden=name):
                f=JAVA/name
                self.assertEqual(f.read_bytes(),source(f,GOLDEN))
        restart=JAVA/"ExitCallsiteWitness.java"
        self.assertEqual(restart.read_bytes(),source(restart,BASE),
            "No change even to the actual restart-cover/main audio host class")
        manifest=ROOT/"android/native-yandex-hooklab/ci/a1_463_host_trampoline_manifest.py"
        self.assertEqual(manifest.read_bytes(),source(manifest,BASE))
    def test_only_exact_ui_tests_build_docs_changed(self):
        changed=set(subprocess.check_output(
            ["git","diff","--name-only",BASE,"HEAD"],cwd=ROOT,text=True).splitlines())
        allow={
            REL+"app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java",
            REL+"tests/webpanel-current-song.test.mjs",
            "android/native-yandex-hooklab/ci/test_a1_484_playback_status_and_upload_card_contract.py",
            "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
            ".github/workflows/android-a1-484-playback-status-upload-card-private.yml",
            "docs/android/A1-484-PLAYBACK-STATUS-AND-UPLOAD-CARD-OWNER-TEST-20261220.md",
            "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
        }
        self.assertFalse(changed-allow,repr(changed-allow))
    def test_source_mode_status_and_no_moderation_bleed(self):
        f=JAVA/"NativeCelikomWebPanel.java"
        prior=source(f,BASE).decode()
        now=f.read_text()
        pat=r'private static final String NATIVE_JS\s*=\s*("(?:\\.|[^"\\])*")\s*;'
        p0=re.search(pat,prior,re.S);p1=re.search(pat,now,re.S)
        self.assertTrue(p0 and p1)
        js=json.loads(p1.group(1))
        self.assertNotEqual(p0.group(1),p1.group(1))
        self.assertNotIn("catalogueLabel=",js)
        self.assertNotIn("Источник звука уточняется",js)
        self.assertIn('text("[data-version-status]",hasTrack?sourceLabel:"");',js)
        self.assertIn('"Играет оригинал Яндекса"',js)
        self.assertIn('"Режим CELIKOM включён · воспроизведение идёт"',js)
        self.assertIn("acceptedUploadIdentity=uploadingIdentity",js)
        self.assertIn('uploadingIdentity=suggestionIdentity()',js)
        self.assertIn('if(data.status==="pending"&&uploadingIdentity!==""',js)
        self.assertIn("acceptedUploadIdentity===suggestionIdentity()",js)
        self.assertIn("submit.hidden=!canSuggest||suggestDuplicate",js)
        self.assertIn("show(\"[data-upload-form]\",!duplicate&&(canUpload||uploading))",js)
        self.assertIn("!duplicate&&(canUpload||uploading)",js)
        self.assertIn('suggestButton.disabled=!canOpenSuggest',js)
        self.assertIn('uploadButton.disabled=!canOpenUpload',js)
        self.assertIn('"versionLabel",state.connectionLabel()',now)
        # Native suggestion/upload grants and per-song owner checks stay byte-identical.
        self.assertEqual(between(prior,
            "private boolean canSuggestWindow(NativeCurrentSong.State",
            "private String catalogueStatusSessionScope("),
            between(now,"private boolean canSuggestWindow(NativeCurrentSong.State",
            "private String catalogueStatusSessionScope("))
        )
        self.assertIn("windowPresence.matchesPublisher(song.id,publisherTrackId",now)
    def test_owner_signer_and_update_guard(self):
        f=ROOT/"android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py"
        now=f.read_text()
        prev=source(f,BASE).decode()
        self.assertEqual(prev.replace('A1_483_BRANCH="work/android-a1-483-status-runtime-cover-20261220"',
            'A1_483_BRANCH="work/android-a1-483-status-runtime-cover-20261220"\nA1_484_BRANCH="work/android-a1-484-restore-playback-status-and-upload-card-20261220"').replace(
            '                (A1_483_BRANCH, 24025609),',
            '                (A1_483_BRANCH, 24025609),\n                (A1_484_BRANCH, 24025610),'),now)
        self.assertIn('os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL")!="0"',now)
        self.assertIn("UPDATE_EXISTING",now)
if __name__=="__main__":
    unittest.main()
