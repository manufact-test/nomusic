#!/usr/bin/env python3
"""A1-494 source guards: narrow metadata, diagnostics, benefit UI; frozen audio and finance."""
import re
import subprocess
import unittest
from pathlib import Path

ROOT=Path(__file__).resolve().parents[3]
GOLDEN="f54cb32711ae50d95a9e7706f433f9d68b318bf5"
OWNER="07544c3df993e0ed7f02bf7a690a422f62880fd7"
SRC="android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/"

def git(*args):
    return subprocess.check_output(["git",*args],cwd=ROOT,text=True).strip()
def old(path,rev=GOLDEN):
    return subprocess.check_output(["git","show",f"{rev}:{path}"],cwd=ROOT)
def current(path):
    return (ROOT/path).read_bytes()

class A1494(unittest.TestCase):
    def test_exact_frozen_java_and_rewards(self):
        self.assertEqual(git("merge-base",GOLDEN,"HEAD"),GOLDEN)
        self.assertEqual(git("merge-base",OWNER,"HEAD"),OWNER)
        allowed={SRC+name+".java" for name in
            ("NativeWindowSongPresence","NativeCelikomWebPanel",
             "NativeOwnerControlPlane","DiagnosticSessionBuffer","NativeCurrentSongStatusTrace")}
        paths=git("ls-tree","-r","--name-only",GOLDEN,SRC).splitlines()
        self.assertGreater(len(paths),50)
        for path in paths:
            if path not in allowed:
                with self.subTest(path=path):
                    self.assertEqual(old(path),current(path))
        for path in ("server/src/Reward/RewardService.php",
                     "server/src/Reward/RewardPolicyService.php",
                     "server/src/Referral/ReferralService.php",
                     "android/native-yandex-hooklab/ci/a1_463_host_trampoline_manifest.py"):
            self.assertEqual(old(path),current(path),path)

    def test_narrow_scope_and_benefits(self):
        changed=set(git("diff","--name-only",GOLDEN,"HEAD").splitlines())
        java={p for p in changed if p.startswith(SRC)}
        expected={SRC+name+".java" for name in
            ("NativeWindowSongPresence","NativeCelikomWebPanel",
             "NativeOwnerControlPlane","DiagnosticSessionBuffer","NativeCurrentSongStatusTrace")}
        self.assertEqual(java,expected)
        self.assertEqual({p for p in changed if p.startswith("server/")},
                         {"server/src/Application.php","server/src/Application/TrackUploadStatusService.php",
                          "server/tests/status-metadata-batch.php"})
        panel=current(SRC+"NativeCelikomWebPanel.java").decode()
        original=old(SRC+"NativeCelikomWebPanel.java").decode()
        for name in ("EXTENSION_CSS","MOBILE_CSS"):
            prefix="    private static final String "+name+" = "
            before=[l for l in original.splitlines() if l.startswith(prefix)]
            after=[l for l in panel.splitlines() if l.startswith(prefix)]
            self.assertEqual(before,after,name)
        for text in ("NativeWindowSongPresence.resolveMetadata(", "monthly_cap_percent",
                     "За одобренные песни:", "На этот месяц:",
                     "На следующие месяцы:", "friend_rewards",
                     "combined_available_discount_percent"):
            self.assertIn(text,panel)
        self.assertNotIn("Бонусы за оплату пока недоступны", panel)
        self.assertNotIn("Оплата пока недоступна", panel)
        self.assertNotIn("data-benefits-songs", panel)
        self.assertNotIn("data-benefits-friends", panel)
        self.assertNotIn("NativeWindowSongPresence.resolveMetadataBatched(", panel)
        self.assertIn("case \"start\":",panel)
        self.assertIn("case \"stop\":",panel)
        self.assertIn('statusOnly?metadataStatusNetwork:customerNetwork',
                      current(SRC+"NativeOwnerControlPlane.java").decode())

    def test_catalogue_proof_and_fallback(self):
        presence=current(SRC+"NativeWindowSongPresence.java").decode()
        backend=current("server/src/Application/TrackUploadStatusService.php").decode()
        router=current("server/src/Application.php").decode()
        self.assertIn("resolveMetadataBatched(",presence)
        self.assertIn('new MetadataFanout(transport,paths,reply).start()',presence)
        self.assertIn('"http_404".equals(error)',presence)
        self.assertIn("metadataBatchStatusPath",presence)
        self.assertIn("resolveMetadataBatch(",backend)
        self.assertIn("return ['status' => 'unknown', 'reason' => 'ambiguous']",backend)
        self.assertIn("resolveMetadataBatch(",router)
        self.assertIn("/api/v1/tracks/version-status-by-metadata-batch",router)
        self.assertIn("new BearerAuthenticator($pdo)",router)
        self.assertNotIn("A1_493_BRANCH",old(
            "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").decode())
        builder=current("android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").decode()
        self.assertIn('(A1_494_BRANCH, 24025619),',builder)

    def test_compaction_no_loss_of_errors(self):
        buffer=current(SRC+"DiagnosticSessionBuffer.java").decode()
        self.assertIn("METRICA_API;origin=API_REPORT_EVENT",buffer)
        self.assertIn("REPORTER_CALL;origin=REPORTER_EVENT",buffer)
        self.assertIn("MAINLINE_SWITCH_PRIORITY_SECTION",buffer)
        self.assertIn("MAINLINE_DIAGNOSTIC_COMPACT_SUMMARY",buffer)
        self.assertIn("MAINLINE_DIAGNOSTIC_SESSION_GAP",buffer)
        self.assertIn("priorityEvent(line)",buffer)

if __name__=="__main__":
    unittest.main()
