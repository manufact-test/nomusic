#!/usr/bin/env python3
"""A1-486: accepted A1-485 owner GOLDEN is immutable; only customer WebPanel and gated build may change."""
import json
import re
import subprocess
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
BASE = "d0aa52bb6c83cb83f820fa8b4172aa3b33eb4806"
REL = "android/native-yandex-hooklab/exit-callsite-witness-module/"
JAVA = ROOT / REL / "app/src/main/java/pro/celikom/a1exitwitness"
PROTECTED = (
    "CelikoFileInfoResponsePatcher.java", "CelikoCipherPassthrough.java",
    "FileInfoGrantCache.java", "NativeFileInfoReplacementPolicy.java",
    "FckResponseConstructorContract.java", "FckResponseBodyContract.java",
    "FileInfoPlaybackCorrelation.java", "NativeRendererStreamEvidence.java",
    "NativePublisherTransport.java", "NativeModeAudioCacheKeyScope.java",
    "NativeFileInfoUrlCapture.java", "CelikomModeBootstrapLease.java",
    "CelikomOwnedRestartRequest.java", "ModeTransitionSourceReadWitness.java",
    "NativeOwnerControlPlane.java", "NativeCustomerUpload.java",
    "NativeCurrentSong.java", "CelikomRestartTrampolineActivity.java",
    "ExitCallsiteWitness.java", "NativeWindowSongPresence.java",
)

def at_base(path):
    return subprocess.check_output(
        ["git", "show", BASE + ":" + path.relative_to(ROOT).as_posix()], cwd=ROOT
    )

def constant(name, source):
    pattern = r"private static final String " + name + r'\s*=\s*("(?:\\.|[^"\\])*")\s*;'
    match = re.search(pattern, source, re.S)
    if not match:
        raise AssertionError("MISSING_JAVA_STRING_" + name)
    return json.loads(match.group(1))


class A1486Contract(unittest.TestCase):
    def test_owner_gold_audio_and_restart_byte_identical(self):
        for name in PROTECTED:
            file = JAVA / name
            with self.subTest(file=name):
                self.assertEqual(file.read_bytes(), at_base(file))
        manifest = ROOT / "android/native-yandex-hooklab/ci/a1_463_host_trampoline_manifest.py"
        self.assertEqual(manifest.read_bytes(), at_base(manifest))
        self.assertEqual((ROOT/"server/src/Entitlement/TrialService.php").read_bytes(),
                         at_base(ROOT/"server/src/Entitlement/TrialService.php"))

    def test_only_explicit_reviewed_paths(self):
        changed = set(subprocess.check_output(
            ["git", "diff", "--name-only", BASE, "HEAD"], cwd=ROOT, text=True
        ).splitlines())
        allowed = {
            REL + "app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java",
            REL + "tests/webpanel-current-song.test.mjs",
            "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
            "android/native-yandex-hooklab/ci/test_a1_486_trial_benefits_rights_contract.py",
            ".github/workflows/android-a1-486-trial-benefits-rights-private.yml",
            "docs/android/A1-486-HANDOFF-A1-485-ACCEPTED-RIGHTS-CHECKBOX-ONLY-20261220.md",
            "docs/android/A1-485-GOLDEN-STATUS-WINDOWS-CONTRIBUTIONS-OWNER-TEST-20261220.md",
            "docs/android/A1-486-TRIAL-BENEFITS-RIGHTS-OWNER-TEST-20261220.md",
            "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
        }
        self.assertFalse(changed - allowed, "UNREVIEWED_PATHS: " + repr(changed - allowed))

    def test_rights_layout_and_required_state(self):
        source = (JAVA/"NativeCelikomWebPanel.java").read_text()
        html = constant("ORIGINAL_HTML", source)
        css = constant("MOBILE_CSS", source)
        js = constant("NATIVE_JS", source)
        self.assertIn('data-upload-rights type="checkbox" required', html)
        self.assertIn('<span class="upload-rights-copy">Подтверждаю права на этот аудиофайл.</span>', html)
        self.assertIn("grid-template-columns:20px minmax(0,1fr)", css)
        self.assertIn("grid-column:1/-1", css)
        self.assertIn(".upload-rights-copy", css)
        self.assertIn("text-wrap:wrap!important", css)
        self.assertNotIn("font-size:10px!important", css)
        self.assertIn('if(!q("[data-upload-rights]")?.checked)', js)
        self.assertIn('if(!d.optBoolean("rights",false))', source)

    def test_account_bonus_and_signup_start_without_rewriting_p0(self):
        source = (JAVA/"NativeCelikomWebPanel.java").read_text()
        html = constant("ORIGINAL_HTML", source)
        js = constant("NATIVE_JS", source)
        for label in ('<summary>Бонусы и друзья</summary>',
                      '<summary>За песни</summary>', '<summary>За друзей</summary>'):
            self.assertIn(label, html)
        self.assertIn('show("[data-benefits-panel]",screen==="signed");', js)
        self.assertIn('if(event==="benefits-rewards")', js)
        self.assertIn('if(event==="benefits")', js)
        self.assertIn('customerGet("rewards"', source)
        self.assertIn('customerGet("referrals"', source)
        self.assertIn('earned_discount_percent', source)
        self.assertIn('carried_discount_percent', source)
        self.assertIn('Бонусы за друзей при оплате пока недоступны', js)
        self.assertIn('Нажмите «Старт»', js)
        self.assertNotIn('commands.start();snapshot();', source)
        self.assertIn('commands.startFromOwnerTap();', source)
        self.assertIn('if(active){snapshot();return;}', source)
        for label in ('Версия песни CELIKOM доступна для подмены',
                      'Версия песни CELIKOM на проверке',
                      'Версия песни CELIKOM ещё не загружена'):
            self.assertIn(label, (JAVA/"NativeWindowSongPresence.java").read_text())
        self.assertIn('canOpenUpload=!approved&&(canUpload||canViewPending)', js)
        self.assertIn('const approved=effectiveStatus==="approved"||requestState==="approved"', js)

    def test_real_three_day_trial_and_no_fake_payment_or_friend_awards(self):
        trial = (ROOT/"server/src/Entitlement/TrialService.php").read_text()
        entitlement = (ROOT/"server/src/Entitlement/EntitlementService.php").read_text()
        referral = (ROOT/"server/src/Referral/ReferralService.php").read_text()
        reward = (ROOT/"server/src/Reward/RewardService.php").read_text()
        self.assertIn('INTERVAL 259200 SECOND', trial)
        self.assertIn("return self::result(false, $existing)", trial)
        self.assertIn("valid_until > UTC_TIMESTAMP(6)", entitlement)
        self.assertIn("if ($this->billingEnabled)", entitlement)
        self.assertIn("'qualified_count'=>0", referral)
        self.assertIn("'waiting_for_payment'=>true", reward)
        self.assertIn("'discount_active'=>false", reward)
        self.assertIn("'expiry_starts'=>'payment'", reward)

    def test_owner_only_monotonic_build_gate(self):
        source = (ROOT/"android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text()
        workflow = (ROOT/".github/workflows/android-a1-486-trial-benefits-rights-private.yml").read_text()
        self.assertIn('A1_486_BRANCH="work/android-a1-486-trial-benefits-rights-20261220"', source)
        self.assertIn('(A1_486_BRANCH, 24025612)', source)
        self.assertIn("UPDATE_EXISTING", source)
        self.assertIn("CELIKOM_A1_ALLOW_FRESH_INSTALL: '0'", workflow)
        self.assertIn("CELIKOM_A1_SOURCE_VERSION_CODE: '24025612'", workflow)
        self.assertIn('[build-only-a1-486]', workflow)


if __name__ == "__main__":
    unittest.main()
