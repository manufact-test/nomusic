"""A1-408 owner candidate: static blockers against stale-Source or unsafe release."""
from pathlib import Path
import re
import unittest

ROOT=Path(__file__).resolve().parents[2].parents[0]
# ROOT here resolves to android/.. -> repository root?
REPO=Path(__file__).resolve().parents[3]
CI=Path(__file__).resolve().parent
JAVA=CI.parent / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
W=REPO/".github/workflows/android-a1-408-owner-build-only.yml"
SOURCE=(JAVA/"ExitCallsiteWitness.java").read_text(encoding="utf-8")
FRESH=(JAVA/"NativePublisherFreshSourceReplay.java").read_text(encoding="utf-8")
RENDER=(JAVA/"NativeRendererStreamEvidence.java").read_text(encoding="utf-8")
WORKFLOW=W.read_text(encoding="utf-8")
EXPORT=(CI/"owner_phone_diagnostic_artifact.py").read_text(encoding="utf-8")


class BuildGate(unittest.TestCase):
    def test_strict_manual_private_update_existing(self):
        self.assertIn("experiment/android-a1-408-start-stop-audio-20261217",WORKFLOW)
        self.assertIn("[build-only-a1-408]",WORKFLOW)
        self.assertIn("github.event_name == 'workflow_dispatch'",WORKFLOW)
        self.assertIn("CELIKOM_A1_BUILD_OUTPUT_VERSION: '408'",WORKFLOW)
        self.assertIn("CELIKOM_A1_SOURCE_VERSION_CODE: '24025579'",WORKFLOW)
        self.assertIn("CELIKOM_A1_ALLOW_FRESH_INSTALL: '0'",WORKFLOW)
        self.assertIn("048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf",WORKFLOW)
        self.assertIn('test "$CELIKOM_A1_ALLOW_FRESH_INSTALL" = 0',WORKFLOW)
        self.assertIn("int(version_code) == 24025579 and int(version_code) > 24025578",WORKFLOW)
        self.assertIn("owner_apk_install_mode",WORKFLOW)
        self.assertIn('"UPDATE_EXISTING"',WORKFLOW)
        self.assertIn("audio_tested\": False",WORKFLOW)
        self.assertIn("binary_published\"] is False",WORKFLOW)
        self.assertNotIn("gh release create",WORKFLOW)
        self.assertNotIn("publish-stable",WORKFLOW)
        self.assertIn("OUTPUT_NAME_408",EXPORT)
        self.assertIn("CELIKOM-A1-424-24025579-EXACT-FILEINFO-CALLBACK-HONOR50-20261218.apk",EXPORT)
        self.assertIn('output_version in ("405","406","407","408")',EXPORT)

    def test_historical_fresh_source_is_disabled_for_original_audio(self):
        # A1-415 manual controls never call the failed same-track replay.
        # A1-416 removes its global source-setter interception entirely.
        self.assertNotIn('getDeclaredMethod(\n                    "e",source,long.class)',SOURCE)
        self.assertNotIn("chain.proceed(exactArgs)",SOURCE)
        self.assertNotIn("ownerFreshSourceReplay.recordOriginalSelection(",SOURCE)
        self.assertIn("private final boolean nav29FreshSourcePositionHooked=false;",SOURCE)
        self.assertIn("selected!=latest",FRESH)
        self.assertIn("source==ticket.before.previousSource",RENDER)
        self.assertIn("samePlayer.player.get()!=ticket.initialPlayer.get()",RENDER)
        self.assertIn("samePlayer.engine.get()!=ticket.initialEngine.get()",RENDER)
        self.assertIn("FRESH_ORIGINAL_SOURCE_AND_POSITIVE_ORIGINAL_READ",RENDER)
        self.assertIn("FRESH_CELIKOM_SOURCE_AND_POSITIVE_ALT_READ",RENDER)
        owner=SOURCE.split("private void launchOwnerFreshSourceReplay(",1)[1].split(
            "private void schedulePublisherStartVerification(",1)[0]
        self.assertIn("inspectExactCurrentPublisherSelection(",owner)
        self.assertEqual(owner.count("inspectExactCurrentPublisherSelection("),1)
        self.assertNotIn("exactCurrentPublisherSelectionTarget(",owner)
        self.assertIn("dispatchOwnerFreshSignedPublisherSelection(",owner)
        self.assertNotIn("reprepareCurrentOriginalSource(",owner)
        self.assertNotIn("NativePublisherTransport.stop(",owner)
        self.assertNotIn("seekToOriginalPosition()",owner)

    def test_signed_audit_and_real_negative_tests_are_required(self):
        self.assertIn("test_a1_408_in_place_source_switch.py",WORKFLOW)
        self.assertIn("test_a1_420_accepted_mainline_recovery.py",WORKFLOW)
        self.assertIn("NativePublisherFreshSourceReplayTest.java",WORKFLOW)
        self.assertIn("a1_408",WORKFLOW)
        audit=(CI/"a1_408_signed_new_source_selector_audit.py").read_text(
            encoding="utf-8")
        self.assertIn("PLAYER_WRAPPER_SETTER",audit)
        self.assertIn("MEDIA_SOURCE_HOLDER_CTOR",audit)
        self.assertIn("position_source_reg_matches_formal",audit)
        self.assertIn("direct_subclass_e_override_definitions",audit)


if __name__=="__main__":
    unittest.main()
