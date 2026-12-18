"""A1-433: restore v67-exact runtime plus bounded owner-confirmed v67 source restoration; signed UPDATE_EXISTING v24025584."""
from __future__ import annotations
import hashlib
import os
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from owner_phone_diagnostic_artifact import export_after_build_only, OUTPUT_NAME_407

REPO = Path(__file__).resolve().parents[3]
WF = (REPO / ".github/workflows/android-a1-407-owner-build-only.yml").read_text(
    encoding="utf-8")
BUILDER = (Path(__file__).parent / "owner_2025_lspatch2_namespaced_clone_arm13.py"
    ).read_text(encoding="utf-8")
BRANCH = "recovery/android-a1-433-last-owner-positive-v67-20261218"
APK = "CELIKOM-A1-433-24025584-RESTORE-OWNER-POSITIVE-V67-20261218.apk"
CERT = "048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"


class OwnerBuild407(unittest.TestCase):
    def test_explicit_private_branch_only_and_no_unrequested_build(self):
        self.assertIn("      - "+BRANCH, WF)
        self.assertIn("CELIKOM_A1_BUILD_BRANCH: '"+BRANCH+"'", WF)
        self.assertIn("github.ref_name == '"+BRANCH+"'", WF)
        self.assertIn("contains(github.event.head_commit.message, '[build-only-a1-433]')", WF)
        self.assertIn("CELIKOM_A1_BUILD_ONLY: '1'", WF)
        self.assertIn("CELIKOM_A1_ALLOW_FRESH_INSTALL: '0'", WF)
        self.assertIn("BRANCH=os.getenv(\"CELIKOM_A1_BUILD_BRANCH\"", BUILDER)
        self.assertNotIn("experiment/android-a1-406-start-stop-owner-20261217", WF)

    def test_version_signer_package_and_one_artifact(self):
        self.assertIn("CELIKOM_A1_SOURCE_VERSION_CODE: '24025584'", WF)
        self.assertIn("CELIKOM_A1_BUILD_OUTPUT_VERSION: '407'", WF)
        self.assertIn("CELIKOM_A1_BUILD_FLAVOR: 'combined'", WF)
        self.assertIn("assert int(version_code) == 24025584 and int(version_code) > 24025583", WF)
        self.assertIn(APK, WF)
        self.assertIn("assert apks == [\""+APK+"\"]", WF)
        self.assertIn("assert signer == expected_signer and signer == installed", WF)
        self.assertIn(CERT, WF)
        self.assertIn('OUTPUT_NAME_407 = "'+APK+'"',
            (Path(__file__).parent / "owner_phone_diagnostic_artifact.py"
                ).read_text(encoding="utf-8"))
        self.assertIn("apksigner verify --verbose", WF)

    def test_exporter_is_private_only_and_fails_for_untrusted_signer(self):
        report=dict(
            verdict="OWNER_PACKAGE_ONLY_BUILD_READY_NOT_RUNTIME_TESTED",
            build_only=True,native_runtime_tested=False,
            verified_publisher_source_splits=16,LSPatch_level=2,
            LSPatch_direct_input_publisher_verified=True,
            single_apk_achieved=True,own_readonly_witness_module_embedded=True,
            owner_apk_signer_provenance="PERSISTENT_OWNER_SIGNER",
            owner_apk_signer_verified=True,owner_apk_install_mode="UPDATE_EXISTING",
            owner_apk_fresh_install_authorized=False,
            owner_apk_signer_sha256=CERT,owner_apk_installed_cert_sha256=CERT,
            audio_or_account_tested=False,owner_phone_touched=False,
            binary_published=False,diagnostic_only_not_product_or_releasable=True,
            passport_sync_config_trial_only=True,
            independent_clone_owned_account_type_trial_only=True)
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp)
            source=root/"signed-owner-source.apk"
            source.write_bytes(b"A1-407-SIGNED-FIXTURE"*80000)
            with patch.dict(os.environ,{"CELIKOM_A1_BUILD_OUTPUT_VERSION":"407",
                "CELIKOM_A1_BUILD_FLAVOR":"combined"}):
                result=export_after_build_only(source,report,root)
                self.assertEqual(result["name"],OUTPUT_NAME_407)
                self.assertEqual(result["install_mode"],"UPDATE_EXISTING")
                self.assertEqual(result["sha256"],
                    hashlib.sha256(source.read_bytes()).hexdigest())
                self.assertEqual(sorted(p.name for p in (root/"celikom-a1-owner-phone-test"
                    ).glob("*.apk")),[APK])
            report["owner_apk_installed_cert_sha256"]="f"*64
            with patch.dict(os.environ,{"CELIKOM_A1_BUILD_OUTPUT_VERSION":"407",
                "CELIKOM_A1_BUILD_FLAVOR":"combined"}):
                with self.assertRaises(ValueError):
                    export_after_build_only(source,report,root)

    def test_no_publication_or_destructive_device_commands(self):
        for dangerous in ("gh release create","gh release upload","gh release edit",
            "adb uninstall","pm clear","am force-stop"):
            self.assertNotIn(dangerous,WF)
        self.assertIn("actions/upload-artifact@v4",WF)
        self.assertIn("UPDATE_EXISTING",WF)
        self.assertTrue((REPO/"docs/android/A1-407-HONOR50-OWNER-TEST-20261217.txt").is_file())


if __name__=="__main__":
    unittest.main()
