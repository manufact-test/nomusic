#!/usr/bin/env python3
"""A1-487 owner-private: notification status-only gating and customer wording.
Accepted A1-486 24025612 remains exact source+signer rollback checkpoint.
"""
import json
import re
import subprocess
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
GOLDEN = "544df47796842040001b95eec92c65f5df743568"
BASE = "android/native-yandex-hooklab/exit-callsite-witness-module/"
JAVA = BASE + "app/src/main/java/pro/celikom/a1exitwitness/"
NOTIFY = JAVA + "NativeCelikomNotification.java"
WEB = JAVA + "NativeCelikomWebPanel.java"
EXIT = JAVA + "ExitCallsiteWitness.java"
BUILDER = "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py"
WORKFLOW = ".github/workflows/android-a1-487-notification-benefits-private.yml"

def golden(path):
    return subprocess.check_output(["git","show",f"{GOLDEN}:{path}"],cwd=ROOT)

def now(path):
    return (ROOT/path).read_bytes()

def src(path):
    return now(path).decode("utf-8")

class A1487(unittest.TestCase):
    def test_exact_golden_audio_and_yandex_source(self):
        files=subprocess.check_output(
            ["git","ls-tree","-r","--name-only",GOLDEN,JAVA],cwd=ROOT,text=True
        ).splitlines()
        protected=[p for p in files if p not in {WEB,EXIT,NOTIFY}]
        self.assertGreater(len(protected),60)
        for file in protected:
            with self.subTest(file=file.rsplit("/",1)[-1]):
                self.assertEqual(now(file),golden(file))
        for path in [
            "server/src/Entitlement/TrialService.php",
            "server/src/Application/TrackUploadStatusService.php",
            "server/src/Application/UploadService.php",
            "android/native-yandex-hooklab/ci/a1_463_host_trampoline_manifest.py",
        ]:
            self.assertEqual(now(path),golden(path))

    def test_exactly_one_exit_boundary_constructor_wiring(self):
        expected=golden(EXIT).decode("utf-8").replace(
            "customerNotification=new NativeCelikomNotification(context,CURRENT_CUSTOMER_SONG);",
            "customerNotification=new NativeCelikomNotification(context,CURRENT_CUSTOMER_SONG,()->nativeOwnerControl);"
        )
        self.assertNotEqual(expected,golden(EXIT).decode("utf-8"))
        self.assertEqual(src(EXIT),expected)

    def test_notification_status_only_and_fail_closed(self):
        n=src(NOTIFY)
        self.assertIn("new NativeWindowSongPresence(",n)
        self.assertIn("NativeWindowSongPresence.resolveMetadata(",n)
        self.assertIn('"tracks/version-status?service=yandex&track_id="+id',n)
        self.assertIn("NativeWindowSongPresence.allowsSuggest(",n)
        self.assertIn('if(actions&&state.song.canUpload())',n)
        self.assertIn("if(actions) {",n)
        self.assertIn('boolean positiveEvidence="approved".equals(state.versionStatus)',n)
        self.assertIn('"pending".equals(state.versionStatus)',n)
        self.assertIn("songState.hasSignedGrantApproval(state.song,state.ownerEpoch)",n)
        self.assertIn("owner.hasVerifiedCurrentTrackReplacement(exact)",n)
        self.assertIn("catalogue.matchesPublisher(",n)
        self.assertIn("session&&owner.ownerEpoch()==state.ownerEpoch",n)
        self.assertIn('main.post(()->update(songState==null?null:songState.state()))',n)
        self.assertIn("catalogue.close();",n)
        self.assertNotIn("Show actions for a signed-in selected song",n)
        self.assertNotIn("new MediaSession",n)
        self.assertNotIn("setPublisherTrackId(",n)
        self.assertNotIn("commands.start",n)
        self.assertNotIn("commands.stop",n)

    def test_same_catalogue_rules_as_popup_and_real_new_song(self):
        presence=src(JAVA+"NativeWindowSongPresence.java")
        panel=src(WEB)
        n=src(NOTIFY)
        for token in ("resolveMetadata(", "exactCatalogueStatus(", "allowsSuggest("):
            self.assertIn(token,presence)
            self.assertIn(token,panel)
            self.assertIn(token,n)
        self.assertIn('"none".equals(status)',presence)
        self.assertIn('&&verifiedPublisher&&!conflictingGrant&&!refreshing',presence)
        self.assertIn('"approved".equals(status)',presence)
        # Exact NOT_INDEXED fallback remains old A1-486 code in this isolated UI patch.
        self.assertEqual(now(JAVA+"NativeWindowSongPresence.java"),
                         golden(JAVA+"NativeWindowSongPresence.java"))

    def test_customer_text_only_not_development_state(self):
        golden_web=golden(WEB).decode("utf-8")
        revised=src(WEB)
        pat=r'private static final String NATIVE_JS = ("(?:\\.|[^"\\])*?");'
        gm=re.search(pat,golden_web)
        rm=re.search(pat,revised)
        self.assertTrue(gm and rm,"embedded JS source")
        before=json.loads(gm.group(1))
        after=json.loads(rm.group(1))
        self.assertEqual(revised.replace(rm.group(0),gm.group(0)),golden_web,
                         "only embedded user-facing text can change")
        for phrase in ("Оплата пока недоступна",
                       "Бонусы за друзей при оплате пока недоступны",
                       "Начисление бонусов за песни пока не включено",
                       "Приглашения пока недоступны. Начислений за друзей ещё нет"):
            self.assertNotIn(phrase,after)
        for phrase in ("Срок скидки начнётся после оплаты.",
                       "Начислений за песни пока нет.",
                       "Приглашено друзей: ",
                       "Не удалось загрузить информацию о приглашениях."):
            self.assertIn(phrase,after)

    def test_only_reviewed_diff_and_signer_gate(self):
        changed=set(subprocess.check_output(
            ["git","diff","--name-only",GOLDEN,"HEAD"],cwd=ROOT,text=True
        ).splitlines())
        allowed={
            NOTIFY,WEB,EXIT,BUILDER,WORKFLOW,
            "android/native-yandex-hooklab/ci/test_a1_487_notification_benefits_contract.py",
            "docs/android/A1-487-NOTIFICATION-BENEFITS-OWNER-TEST-20261220.md",
            "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
        }
        self.assertFalse(changed-allowed,repr(changed-allowed))
        builder=src(BUILDER)
        wf=src(WORKFLOW)
        self.assertIn('A1_487_BRANCH="work/android-a1-487-notification-benefits-copy-20261220"',builder)
        self.assertIn("(A1_487_BRANCH, 24025613)",builder)
        self.assertIn("CELIKOM_A1_ALLOW_FRESH_INSTALL: '0'",wf)
        self.assertIn("CELIKOM_A1_SOURCE_VERSION_CODE: '24025613'",wf)
        self.assertIn("[build-only-a1-487]",wf)
        self.assertIn("UPDATE_EXISTING",wf)
        self.assertIn("test_a1_487_notification_benefits_contract.py",wf)
        self.assertIn("CELIKOM-A1-487-24025613-NOTIFICATION-BENEFITS.apk",wf)

if __name__=="__main__":
    unittest.main()
