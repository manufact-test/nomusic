from __future__ import annotations

import hashlib
import tempfile
import unittest
from pathlib import Path

from owner_phone_diagnostic_artifact import (
    export_after_native_acceptance, export_after_owner_approved_manual_test,
    OUTPUT_NAME, RUNTIME_REPORT_NAME,
    export_after_170gpr_readonly_acceptance, OUTPUT_NAME_170GPR,
)


class OwnerPhoneDiagnosticArtifactTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.source = self.root / "clone.apk"
        self.source.write_bytes(b"CELIKOM-DIAGNOSTIC-APK" * 100_000)
        self.runner = self.root / "runner-temp"
        self.runner.mkdir()

    def accepted_report(self):
        return {
            "verdict": "METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO",
            "native_clone_main_75s": True,
            "publisher_stable_75s_before_clone": True,
            "publisher_still_installed_after_clone_start": True,
            "publisher_app_and_clone_can_be_concurrently_installed": True,
            "single_clone_installed_after_original": True,
            "original_splits_installed_before_clone": 16,
            "host0_registration_gate": "PASS",
            "fck_response_hook_status": "REGISTERED",
            "fck_response_boundary_gate": "PASS",
            "host0_original_yandex_and_celikom_same_main_registration": True,
            "host0_task_1_completed": False,
            "owner_apk_signer_provenance": "PERSISTENT_OWNER_SIGNER",
            "owner_apk_signer_verified": True,
            "owner_apk_install_mode": "UPDATE_EXISTING",
            "clone_lifecycle": {
                "stable": True, "observed_samples": 25, "resumed_observations": 25,
                "crash": {"fatal_category": "NOT_OBSERVED"},
                "exit": {"exact_main_exit_record_seen": False},
            },
        }

    def test_exports_only_after_full_original_first_acceptance(self):
        result = export_after_native_acceptance(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME
        self.assertTrue(target.is_file())
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["exported"])
        self.assertEqual(result["runtime_report_name"], RUNTIME_REPORT_NAME)
        runtime = __import__("json").loads((target.parent / RUNTIME_REPORT_NAME).read_text())
        self.assertEqual(runtime["native_launch_gate"], "PASS_NOT_AUDIO")
        self.assertFalse(runtime["owner_manual_test_override"])

    def test_host0_export_rejects_missing_single_apk_runtime_components(self):
        for key,value in (
            ("host0_registration_gate","NO_GO"),
            ("host0_original_yandex_and_celikom_same_main_registration",False),
            ("host0_task_1_completed",True),
            ("fck_response_hook_status","NO_HOOK"),
            ("fck_response_boundary_gate","NO_GO"),
        ):
            report=self.accepted_report()
            report[key]=value
            with self.subTest(key=key),self.assertRaisesRegex(
                    ValueError,"NATIVE_ACCEPTANCE_REQUIRED"):
                export_after_native_acceptance(self.source,report,self.runner)
            self.assertFalse((self.runner/"celikom-a1-owner-phone-test").exists())

    def test_rejects_failed_or_partial_native_run(self):
        report = self.accepted_report()
        report["native_clone_main_75s"] = False
        with self.assertRaisesRegex(ValueError, "NATIVE_ACCEPTANCE_REQUIRED"):
            export_after_native_acceptance(self.source, report, self.runner)
        self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())

    def test_rejects_missing_original_first_coexistence(self):
        report = self.accepted_report()
        report["publisher_still_installed_after_clone_start"] = False
        with self.assertRaisesRegex(ValueError, "NATIVE_ACCEPTANCE_REQUIRED"):
            export_after_native_acceptance(self.source, report, self.runner)

    def test_rejects_disposable_ci_signer_even_after_native_success(self):
        report = self.accepted_report()
        report["owner_apk_signer_provenance"] = "DISPOSABLE_PER_CI_RUN"
        with self.assertRaisesRegex(ValueError, "STABLE_SIGNER_REQUIRED"):
            export_after_native_acceptance(self.source, report, self.runner)
        self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())

    def test_rejects_unverified_release_signer(self):
        report = self.accepted_report()
        report["owner_apk_signer_verified"] = False
        with self.assertRaisesRegex(ValueError, "STABLE_SIGNER_REQUIRED"):
            export_after_native_acceptance(self.source, report, self.runner)

    def test_rejects_fresh_install_for_owner_test(self):
        report = self.accepted_report()
        report["owner_apk_install_mode"] = "FRESH_INSTALL_AUTHORIZED"
        with self.assertRaisesRegex(ValueError, "INSTALL_MODE_NOT_AUTHORIZED"):
            export_after_native_acceptance(self.source, report, self.runner)
        self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())

    def test_rejects_unapproved_signer_transition(self):
        report = self.accepted_report()
        report["owner_apk_install_mode"] = "BLOCKED"
        with self.assertRaisesRegex(ValueError, "INSTALL_MODE_NOT_AUTHORIZED"):
            export_after_native_acceptance(self.source, report, self.runner)
        self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())

    def test_refuses_existing_destination(self):
        (self.runner / "celikom-a1-owner-phone-test").mkdir()
        with self.assertRaisesRegex(ValueError, "DESTINATION_EXISTS"):
            export_after_native_acceptance(self.source, self.accepted_report(), self.runner)

    def test_refuses_symlink_source(self):
        link = self.root / "clone-link.apk"
        link.symlink_to(self.source)
        with self.assertRaisesRegex(ValueError, "SOURCE_INVALID"):
            export_after_native_acceptance(link, self.accepted_report(), self.runner)


    def test_output_name_is_explicitly_owner_consented_trial(self):
        self.assertEqual(OUTPUT_NAME, "CELIKOM-A1-362-NOW-PLAYING-SHADE-OWNER-TEST-HONOR50-20261211.apk")
        self.assertIn("HONOR50", OUTPUT_NAME)


    def manual_no_go_report(self):
        report = {
            "verdict": "METRICA_READONLY_NATIVE_MAIN_NO_GO",
            "stage_a": "NO_GO",
            "native_clone_main_75s": False,
            "clone_lifecycle": {
                "stable": False, "observed_samples": 25, "resumed_observations": 0,
                "crash": {"fatal_category": "NOT_OBSERVED"},
                "exit": {
                    "exact_main_exit_record_seen": False,
                    "latest_main_exit_reason": "NOT_OBSERVED",
                },
            },
            "publisher_install": "INSTALLED",
            "publisher_launch_status": "NATIVE_MAIN_ACTIVITY_ACCEPTED",
            "publisher_stable_75s_before_clone": True,
            "clone_install": "INSTALLED",
            "original_splits_installed_before_clone": 16,
            "single_clone_installed_after_original": True,
            "publisher_app_and_clone_can_be_concurrently_installed": True,
            "publisher_still_installed_after_clone_start": True,
            "postlogin_entry_hook_smoke": {
                "launch_accepted": True, "entry_activity_visible": True,
                "entry_created": True, "registration_pass": True,
                "flow_hook_status": "REGISTERED", "pipeline_hook_status": "REGISTERED",
            },
            "master_key_init_runtime_status": "ORIGINAL_KEY_PERSISTED",
            "onboarding_writer_hook_status": "REGISTERED",
            "activity_result_delivery_hook_status": "REGISTERED",
            "master_token_read_hook_status": "REGISTERED",
            "master_token_decrypt_hook_status": "REGISTERED",
            "fck_response_hook_status": "NOT_SEEN",
            "fck_response_boundary_gate": "NO_GO",
            "fck_response_hook_failure_reasons": [],
            "host0_registration_gate": "NO_GO",
            "owner_apk_signer_provenance": "PERSISTENT_OWNER_SIGNER",
            "owner_apk_signer_verified": True,
            "owner_apk_install_mode": "UPDATE_EXISTING",
            "owner_apk_fresh_install_authorized": False,
            "owner_apk_signer_sha256": "a" * 64,
            "owner_apk_installed_cert_sha256": "a" * 64,
            "own_readonly_witness_module_embedded": True,
            "readonly_no_metrica_fatal_suppression": True,
            "diagnostic_only_not_product_or_releasable": True,
            "audio_or_account_tested": False,
            "owner_phone_touched": False,
            "binary_published": False,
        }
        return report

    def test_owner_approved_manual_export_records_no_go_without_relabeling_it_pass(self):
        report = self.manual_no_go_report()
        with self.assertRaisesRegex(ValueError, "OWNER_APPROVAL_REQUIRED"):
            export_after_owner_approved_manual_test(
                self.source, report, self.runner, owner_approved=False)
        result = export_after_owner_approved_manual_test(
            self.source, report, self.runner, owner_approved=True)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME
        runtime_path = self.runner / "celikom-a1-owner-phone-test" / RUNTIME_REPORT_NAME
        self.assertTrue(target.is_file())
        self.assertTrue(runtime_path.is_file())
        runtime = __import__("json").loads(runtime_path.read_text())
        self.assertEqual(runtime["native_launch_gate"], "NO_GO_MANUAL_OWNER_TEST")
        self.assertTrue(runtime["owner_manual_test_override"])
        self.assertFalse(runtime["product_release"])
        self.assertEqual(result["native_launch_gate"], "NO_GO_MANUAL_OWNER_TEST")
        self.assertTrue(result["owner_manual_test_only"])
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())

    def test_manual_export_rejects_other_no_go_causes_and_fatal_or_exit(self):
        mutations = (
            ("publisher_stable_75s_before_clone", False),
            ("clone_install", "NOT_INSTALLED"),
            ("owner_apk_install_mode", "BLOCKED"),
            ("owner_apk_signer_verified", False),
            ("postlogin_entry_hook_smoke", {"registration_pass": False}),
        )
        for key, value in mutations:
            report = self.manual_no_go_report()
            report[key] = value
            with self.subTest(key=key), self.assertRaisesRegex(
                    ValueError, "OWNER_MANUAL_TEST_EXCEPTION_SHAPE_NOT_ACCEPTED"):
                export_after_owner_approved_manual_test(
                    self.source, report, self.runner, owner_approved=True)
            self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())

        report = self.manual_no_go_report()
        report["clone_lifecycle"]["crash"]["fatal_category"] = "FATAL_OBSERVED"
        with self.assertRaisesRegex(ValueError, "OWNER_MANUAL_TEST_EXCEPTION_SHAPE_NOT_ACCEPTED"):
            export_after_owner_approved_manual_test(
                self.source, report, self.runner, owner_approved=True)

        report = self.manual_no_go_report()
        report["clone_lifecycle"]["exit"]["exact_main_exit_record_seen"] = True
        with self.assertRaisesRegex(ValueError, "OWNER_MANUAL_TEST_EXCEPTION_SHAPE_NOT_ACCEPTED"):
            export_after_owner_approved_manual_test(
                self.source, report, self.runner, owner_approved=True)

    def test_manual_export_rejects_nonzero_resume_count_and_fck_hook_failure(self):
        for mutation in ("resume", "fck"):
            report = self.manual_no_go_report()
            if mutation == "resume":
                report["clone_lifecycle"]["resumed_observations"] = 1
            else:
                report["fck_response_hook_failure_reasons"] = ["HOOK_FAILURE"]
            with self.subTest(mutation=mutation), self.assertRaisesRegex(
                    ValueError, "OWNER_MANUAL_TEST_EXCEPTION_SHAPE_NOT_ACCEPTED"):
                export_after_owner_approved_manual_test(
                    self.source, report, self.runner, owner_approved=True)

    def accepted_170gpr_report(self):
        return {
            "verdict": "A1_170GPR_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO",
            "native_clone_main_75s": True,
            "native_original_main_alive_after_clone": True,
            "clone_and_original_coexist": True,
            "observer_module_loaded": True,
            "diagnostic_panel_attached": True,
            "read_only_module_embedded": True,
            "sigBypassLevel": 0,
            "owner_apk_signer_provenance": "PERSISTENT_OWNER_SIGNER",
            "owner_apk_signer_verified": True,
            "owner_apk_install_mode": "UPDATE_EXISTING",
            "audio_or_decoder_tested": False,
            "vendor_original_bytes_modified": False,
            "original_publisher_signed_five_splits": True,
        }

    def test_exports_170gpr_full_clone_only_after_readonly_native_acceptance(self):
        report = self.accepted_170gpr_report()
        result = export_after_170gpr_readonly_acceptance(self.source, report, self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_170GPR
        self.assertTrue(target.is_file())
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertEqual(result["sig_bypass_level"], 0)
        self.assertTrue(result["exported"])

    def test_170gpr_export_rejects_missing_observer_or_nonzero_bypass(self):
        for key, value in (("observer_module_loaded", False), ("sigBypassLevel", 2),
                           ("diagnostic_panel_attached", False), ("audio_or_decoder_tested", True)):
            report = self.accepted_170gpr_report()
            report[key] = value
            with self.subTest(key=key), self.assertRaisesRegex(ValueError, "170GPR_OWNER_EXPORT_NATIVE_READONLY_ACCEPTANCE_REQUIRED"):
                export_after_170gpr_readonly_acceptance(self.source, report, self.runner)
            self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())


    def test_170gpr_export_rejects_missing_bypass_level(self):
        report = self.accepted_170gpr_report()
        report.pop("sigBypassLevel")
        with self.assertRaisesRegex(ValueError, "170GPR_OWNER_EXPORT_NATIVE_READONLY_ACCEPTANCE_REQUIRED"):
            export_after_170gpr_readonly_acceptance(self.source, report, self.runner)
        self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())

    def test_170gpr_output_name_is_full_clone_update(self):
        self.assertEqual(OUTPUT_NAME_170GPR, "CELIKOM-A1-2010-BETA75-NAV95-HONOR50-20261203.apk")
    def test_delivery_keeps_runtime_no_go_visible_and_owner_draft_private(self):
        workflow = Path(__file__).resolve().parents[3] / ".github/workflows/android-a1-metrica-init-state-observer-arm13.yml"
        raw = workflow.read_text()
        start = raw.index("      - name: Deliver A1-393 UI/status owner-test APK as an unpublished GitHub draft for HONOR 50")
        # Bound assertions to the private delivery step, not subsequent static-only jobs.
        end = raw.index("\n  signed-player-control-static-only:", start)
        block = raw[start:end]
        self.assertNotIn("  signed-player-control-static-only:", block)
        self.assertIn("if: success() &&", block)
        self.assertIn("inputs.export_diagnostic_apk", block)
        self.assertIn("Verify NAV61 binds exact Player Source at descriptor birth and requires the same object at first open; NAV60/NAV58/NAV57/NAV56/NAV55/NAV54/NAV53 gates remain fail-closed", raw)
        self.assertIn("CELIKOM-A1-362-NOW-PLAYING-SHADE-OWNER-TEST-HONOR50-20261211.apk", raw[:start])
        # Native signed export keeps its stable internal output name, but only
        # the new A1-393 correctly-labelled UI/status owner binary can be distributed.
        self.assertIn("CELIKOM-A1-393-STATUS-UI-STABILITY-HONOR50-20261213.apk", block)
        self.assertIn('README-A1-393-RU.txt', block)
        self.assertIn('mv -- "$apk"', raw[:start])
        self.assertIn("[owner-approved-a1-393-test]", raw)
        self.assertIn("NO_GO_MANUAL_OWNER_TEST", raw)
        self.assertIn("A1-362-CI-RUNTIME-GATE.json", block)
        self.assertIn("NOT A PRODUCT RELEASE", block)
        self.assertIn("[export-a1-393-owner-test]", block)
        self.assertNotIn("[export-beta-audio]", block)
        self.assertIn("NOT A PRODUCT RELEASE", block)
        self.assertIn("owner_device_scope", block)
        self.assertIn("owner_device_audio_tested", block)
        self.assertIn("Do not test or change audio, Start, Stop or Restore", block)
        self.assertIn("UPDATE_EXISTING only", block)
        self.assertNotIn("0/25 resumed observations", block)
        self.assertNotIn("CELIKOM-A1-BETA105-HOST0-Y2025-HONOR50-20261207.apk", raw)
        self.assertNotIn("CELIKOM-A1-RAMIL-AU-BETA36-HONOR50-20261128.apk", raw)
        self.assertIn("NativeRendererStreamEvidenceTest.java", raw)
        self.assertIn("pro.celikom.a1exitwitness.NativeRendererStreamEvidenceTest", raw)
        self.assertIn("NativeRamilTrackOnlyLineageTest", raw)
        self.assertIn("contains(github.event.head_commit.message, '[export-a1-393-owner-test]')", block)
        self.assertIn('--target main --draft', block)
        self.assertIn('source_commit": os.environ["GITHUB_SHA"]', block)
        self.assertIn('receipt["targetCommitish"] == "main"', block)
        self.assertIn('distribution_only": True', block)
        self.assertIn('BUILD-PROVENANCE.json', block)
        self.assertIn('= PUBLIC', block)
        self.assertIn('receipt["isDraft"] is True', block)
        self.assertNotIn("actions/upload-artifact", block)
        self.assertNotIn("gh release edit", block)
        self.assertNotIn("--clobber", block)
        self.assertIn('celikom-a1-393-owner-test-$GITHUB_RUN_ID-$GITHUB_RUN_ATTEMPT', block)
        self.assertIn("No-suppression native ARM13 publisher-first 75s gate", raw[:start])


if __name__ == "__main__":
    unittest.main()

# 2026-11-25: repeat full native gate before migrated owner-only APK delivery.
