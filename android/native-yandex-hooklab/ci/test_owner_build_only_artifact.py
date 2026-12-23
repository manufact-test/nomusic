from __future__ import annotations

import hashlib
import os
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from owner_phone_diagnostic_artifact import (
    export_after_build_only, OUTPUT_NAME_388, OUTPUT_NAME_389, OUTPUT_NAME_390, OUTPUT_NAME_391, OUTPUT_NAME_392, OUTPUT_NAME_393, OUTPUT_NAME_394, OUTPUT_NAME_395, OUTPUT_NAME_396, OUTPUT_NAME_397, OUTPUT_NAME_402, OUTPUT_NAME_404, OUTPUT_NAME_405)


class OwnerBuildOnlyArtifactTests(unittest.TestCase):
    def test_a1_404_delivery_validates_the_same_receipt_path_it_writes(self):
        workflow = (Path(__file__).resolve().parents[3] / ".github" / "workflows"
                    / "android-a1-388-owner-build-only.yml").read_text(encoding="utf-8")
        self.assertIn('gh release view "$tag" --repo "$GITHUB_REPOSITORY" --json isDraft,tagName,targetCommitish,assets,url > "$RUNNER_TEMP/a1-404-release-receipt.json"', workflow)
        self.assertIn('python3 - "$RUNNER_TEMP/a1-404-release-receipt.json" "$tag" "$bundle"', workflow)
        self.assertIn('gh release download "$tag" --repo "$GITHUB_REPOSITORY" --dir "$download_dir"', workflow)
        self.assertIn("CELIKOM_A1_404_RELEASE_ASSET_SHA256_VERIFIED", workflow)
        self.assertIn(OUTPUT_NAME_404, workflow)
        self.assertNotIn(OUTPUT_NAME_402, workflow)
        self.assertNotIn(OUTPUT_NAME_397, workflow)
        self.assertIn("CELIKOM_A1_BUILD_OUTPUT_VERSION: '404'", workflow)
        self.assertIn("[build-only-a1-404]", workflow)
        self.assertIn("celikom-a1-404-owner-test-", workflow)
        self.assertIn("A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt", workflow)
        self.assertIn("node android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs", workflow)
        self.assertIn('gh release delete "$previous_tag"', workflow)
        self.assertNotIn('gh release delete "$previous_tag" --repo "$GITHUB_REPOSITORY" --yes --cleanup-tag', workflow)
        self.assertIn('provenance["package_name"] == "pro.celikom.yandex.nativeclonelab"', workflow)
        self.assertIn('provenance["source_version_code"] == "24025542"', workflow)
        self.assertIn('provenance["owner_signer_sha256"] == "048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"', workflow)
        self.assertIn('provenance["source_commit"] == os.environ["GITHUB_SHA"]', workflow)
        self.assertIn("CELIKOM_A1_PASSPORT_SYNC_TRIAL: '1'", workflow)
        self.assertIn("CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL: '0'", workflow)
        self.assertNotIn("CELIKOM_A1_PASSPORT_SYNC_TRIAL: '0'", workflow)
        self.assertNotIn("CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL: '1'", workflow)
        self.assertNotIn('python3 - "$RUNNER_TEMP/a1-393-release-receipt.json"', workflow)

    def test_a1_405_delivery_is_one_combined_actions_artifact_not_a_release(self):
        workflow = (Path(__file__).resolve().parents[3] / ".github" / "workflows"
                    / "android-a1-405-owner-build-only.yml").read_text(encoding="utf-8")
        self.assertIn("CELIKOM_A1_BUILD_OUTPUT_VERSION: '405'", workflow)
        self.assertIn("CELIKOM_A1_BUILD_FLAVOR: 'combined'", workflow)
        self.assertIn("[build-only-a1-405]", workflow)
        self.assertIn("actions/upload-artifact@v4", workflow)
        self.assertIn("celikom-a1-405-honor50-apk", workflow)
        self.assertIn(OUTPUT_NAME_405, workflow)
        self.assertIn("A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt", workflow)
        self.assertIn("cp docs/android/A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt", workflow)
        self.assertIn("test_a1_405_account_prompt_audit.py", workflow)
        self.assertIn("test_a1_405_redroid_install_existing_apk.py", workflow)
        self.assertIn("test_a1_405_status_trace_contract.py", workflow)
        self.assertNotIn("gh release create", workflow)
        self.assertNotIn("Encrypt the owner APK", workflow)

    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.source = self.root / "source.apk"
        self.source.write_bytes(b"CELIKOM-A1-389-BUILD-ONLY" * 100_000)
        self.runner = self.root / "runner-temp"
        self.runner.mkdir()

    def accepted_report(self):
        return {
            "verdict": "OWNER_PACKAGE_ONLY_BUILD_READY_NOT_RUNTIME_TESTED",
            "build_only": True,
            "native_runtime_tested": False,
            "verified_publisher_source_splits": 16,
            "LSPatch_level": 2,
            "LSPatch_direct_input_publisher_verified": True,
            "single_apk_achieved": True,
            "own_readonly_witness_module_embedded": True,
            "owner_apk_signer_provenance": "PERSISTENT_OWNER_SIGNER",
            "owner_apk_signer_verified": True,
            "owner_apk_install_mode": "UPDATE_EXISTING",
            "owner_apk_fresh_install_authorized": False,
            "owner_apk_signer_sha256": "a" * 64,
            "owner_apk_installed_cert_sha256": "a" * 64,
            "audio_or_account_tested": False,
            "owner_phone_touched": False,
            "binary_published": False,
            "diagnostic_only_not_product_or_releasable": True,
        }

    def test_exports_a1_389_signed_update_apk_without_runtime_report(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "389"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_389
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_389)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["owner_build_only_test_only"])
        self.assertFalse(result["native_runtime_tested"])
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse((target.parent / "A1-362-CI-RUNTIME-GATE.json").exists())

    def test_exports_a1_390_signed_update_apk_without_runtime_report(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "390"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_390
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_390)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["owner_build_only_test_only"])
        self.assertFalse(result["native_runtime_tested"])
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse((target.parent / "A1-362-CI-RUNTIME-GATE.json").exists())

    def test_exports_a1_391_signed_update_apk_without_runtime_report(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "391"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_391
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_391)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["owner_build_only_test_only"])
        self.assertFalse(result["native_runtime_tested"])
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse((target.parent / "A1-362-CI-RUNTIME-GATE.json").exists())

    def test_exports_a1_392_signed_update_apk_without_runtime_report(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "392"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_392
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_392)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["owner_build_only_test_only"])
        self.assertFalse(result["native_runtime_tested"])
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse((target.parent / "A1-362-CI-RUNTIME-GATE.json").exists())

    def test_exports_a1_393_signed_update_apk_without_runtime_report(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "393"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_393
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_393)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["owner_build_only_test_only"])
        self.assertFalse(result["native_runtime_tested"])
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse((target.parent / "A1-362-CI-RUNTIME-GATE.json").exists())

    def test_exports_a1_394_signed_update_apk_without_runtime_report(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "394"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_394
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_394)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["owner_build_only_test_only"])
        self.assertFalse(result["native_runtime_tested"])
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse((target.parent / "A1-362-CI-RUNTIME-GATE.json").exists())

    def test_exports_a1_395_signed_update_apk_without_runtime_report(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "395"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_395
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_395)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["owner_build_only_test_only"])
        self.assertFalse(result["native_runtime_tested"])
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse((target.parent / "A1-362-CI-RUNTIME-GATE.json").exists())

    def test_exports_a1_396_signed_update_apk_without_runtime_report(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "396"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_396
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_396)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["owner_build_only_test_only"])
        self.assertFalse(result["native_runtime_tested"])
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse((target.parent / "A1-362-CI-RUNTIME-GATE.json").exists())

    def test_exports_a1_397_signed_update_apk_without_runtime_report(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "397"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_397
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_397)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["owner_build_only_test_only"])
        self.assertFalse(result["native_runtime_tested"])
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse((target.parent / "A1-362-CI-RUNTIME-GATE.json").exists())

    def test_exports_a1_402_signed_update_apk_without_runtime_report(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "402"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_402
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_402)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["owner_build_only_test_only"])
        self.assertFalse(result["native_runtime_tested"])
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse((target.parent / "A1-362-CI-RUNTIME-GATE.json").exists())

    def test_exports_a1_404_signed_update_apk_without_runtime_report(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "404"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_404
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_404)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["size_bytes"], target.stat().st_size)
        self.assertTrue(result["owner_build_only_test_only"])
        self.assertFalse(result["native_runtime_tested"])
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse((target.parent / "A1-362-CI-RUNTIME-GATE.json").exists())


    def test_exports_a1_405_combined_signed_update_apk(self):
        report = self.accepted_report()
        report["passport_sync_config_trial_only"] = True
        report["independent_clone_owned_account_type_trial_only"] = True
        with patch.dict(os.environ, {
            "CELIKOM_A1_BUILD_OUTPUT_VERSION": "405",
            "CELIKOM_A1_BUILD_FLAVOR": "combined",
        }):
            result = export_after_build_only(self.source, report, self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_405
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_405)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["install_mode"], "UPDATE_EXISTING")
        self.assertFalse(result["native_runtime_tested"])

    def test_exports_a1_405_first_install_only_with_explicit_fresh_install_authorization(self):
        report = self.accepted_report()
        report["passport_sync_config_trial_only"] = True
        report["independent_clone_owned_account_type_trial_only"] = True
        report["owner_apk_install_mode"] = "FRESH_INSTALL_AUTHORIZED"
        report["owner_apk_fresh_install_authorized"] = True
        report["owner_apk_installed_cert_sha256"] = None
        with patch.dict(os.environ, {
            "CELIKOM_A1_BUILD_OUTPUT_VERSION": "405",
            "CELIKOM_A1_BUILD_FLAVOR": "combined",
        }):
            result = export_after_build_only(self.source, report, self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_405
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_405)
        self.assertEqual(result["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        self.assertEqual(result["install_mode"], "FRESH_INSTALL_AUTHORIZED")
        self.assertFalse(result["native_runtime_tested"])

    def test_rejects_fresh_install_when_installed_signer_is_still_assumed(self):
        report = self.accepted_report()
        report["passport_sync_config_trial_only"] = True
        report["independent_clone_owned_account_type_trial_only"] = True
        report["owner_apk_install_mode"] = "FRESH_INSTALL_AUTHORIZED"
        report["owner_apk_fresh_install_authorized"] = True
        with patch.dict(os.environ, {
            "CELIKOM_A1_BUILD_OUTPUT_VERSION": "405",
            "CELIKOM_A1_BUILD_FLAVOR": "combined",
        }):
            with self.assertRaisesRegex(ValueError, "OWNER_BUILD_ONLY_EXPORT_NOT_ACCEPTED"):
                export_after_build_only(self.source, report, self.runner)
        self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())

    def test_rejects_fresh_install_mode_without_fresh_install_authorization(self):
        report = self.accepted_report()
        report["passport_sync_config_trial_only"] = True
        report["independent_clone_owned_account_type_trial_only"] = True
        report["owner_apk_install_mode"] = "FRESH_INSTALL_AUTHORIZED"
        report["owner_apk_fresh_install_authorized"] = False
        report["owner_apk_installed_cert_sha256"] = None
        with patch.dict(os.environ, {
            "CELIKOM_A1_BUILD_OUTPUT_VERSION": "405",
            "CELIKOM_A1_BUILD_FLAVOR": "combined",
        }):
            with self.assertRaisesRegex(ValueError, "OWNER_BUILD_ONLY_EXPORT_NOT_ACCEPTED"):
                export_after_build_only(self.source, report, self.runner)
        self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())

    def test_a1_405_export_requires_clone_owned_passport_account_type(self):
        with patch.dict(os.environ, {
            "CELIKOM_A1_BUILD_OUTPUT_VERSION": "405",
            "CELIKOM_A1_BUILD_FLAVOR": "combined",
        }):
            with self.assertRaisesRegex(ValueError, "A1_405_ACCOUNT_TYPE_ISOLATION_REQUIRED"):
                export_after_build_only(self.source, self.accepted_report(), self.runner)
        self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())

    def test_default_export_remains_a1_388_for_the_historical_workflow(self):
        with patch.dict(os.environ, {"CELIKOM_A1_BUILD_OUTPUT_VERSION": "388"}):
            result = export_after_build_only(self.source, self.accepted_report(), self.runner)
        target = self.runner / "celikom-a1-owner-phone-test" / OUTPUT_NAME_388
        self.assertTrue(target.is_file())
        self.assertEqual(result["name"], OUTPUT_NAME_388)

    def test_rejects_runtime_or_signer_or_install_mismatch(self):
        mutations = (
            ("native_runtime_tested", True),
            ("owner_apk_signer_verified", False),
            ("owner_apk_install_mode", "BLOCKED"),
            ("owner_apk_fresh_install_authorized", True),
            ("own_readonly_witness_module_embedded", False),
            ("verified_publisher_source_splits", 15),
        )
        for key, value in mutations:
            report = self.accepted_report()
            report[key] = value
            with self.subTest(key=key), self.assertRaisesRegex(
                    ValueError, "OWNER_BUILD_ONLY_EXPORT_NOT_ACCEPTED"):
                export_after_build_only(self.source, report, self.runner)
            self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())

        report = self.accepted_report()
        report["owner_apk_installed_cert_sha256"] = "b" * 64
        with self.assertRaisesRegex(ValueError, "OWNER_BUILD_ONLY_EXPORT_NOT_ACCEPTED"):
            export_after_build_only(self.source, report, self.runner)
        self.assertFalse((self.runner / "celikom-a1-owner-phone-test").exists())

    def test_rejects_symlink_source(self):
        link = self.root / "source-link.apk"
        link.symlink_to(self.source)
        with self.assertRaisesRegex(ValueError, "OWNER_BUILD_ONLY_SOURCE_INVALID"):
            export_after_build_only(link, self.accepted_report(), self.runner)

    def test_refuses_existing_destination(self):
        (self.runner / "celikom-a1-owner-phone-test").mkdir()
        with self.assertRaisesRegex(ValueError, "OWNER_BUILD_ONLY_DESTINATION_EXISTS"):
            export_after_build_only(self.source, self.accepted_report(), self.runner)

    def test_output_names_are_versioned_separately(self):
        self.assertEqual(
            OUTPUT_NAME_388,
            "CELIKOM-A1-388-TRACK-VERSION-STATUS-HONOR50-20261212.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_389,
            "CELIKOM-A1-389-PUBLISHER-TRACK-ID-HONOR50-20261212.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_390,
            "CELIKOM-A1-390-CURRENT-SONG-VERSION-STATUS-HONOR50-20261213.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_391,
            "CELIKOM-A1-391-CURRENT-SONG-VERSION-STATUS-HONOR50-20261213.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_392,
            "CELIKOM-A1-392-FILEINFO-PUBLISHER-ID-STATUS-BUTTONS-HONOR50-20261213.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_393,
            "CELIKOM-A1-393-STATUS-UI-STABILITY-HONOR50-20261213.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_394,
            "CELIKOM-A1-394-FILEINFO-STATUS-RESTORE-HONOR50-20261213.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_395,
            "CELIKOM-A1-395-PACKAGE-AUTHORITY-FIX-HONOR50-20261213.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_396,
            "CELIKOM-A1-396-UPPER-LEVEL-SONG-STATE-RESTORE-HONOR50-20261213.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_397,
            "CELIKOM-A1-397-SONG-IDENTITY-CORRELATION-REPAIR-HONOR50-20261213.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_402,
            "CELIKOM-A1-402-CURRENT-SONG-HONOR50-20261214.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_404,
            "CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk",
        )
        self.assertEqual(
            OUTPUT_NAME_405,
            "CELIKOM-A1-405-HONOR50-20261214.apk",
        )


if __name__ == "__main__":
    unittest.main()
