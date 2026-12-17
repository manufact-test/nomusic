"""Fail-closed preflight for one A1-406 signed UPDATE_EXISTING owner APK."""
from __future__ import annotations

import hashlib
import os
import re
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from owner_phone_diagnostic_artifact import export_after_build_only, OUTPUT_NAME_406

REPO = Path(__file__).resolve().parents[3]
CI = Path(__file__).resolve().parent
WORKFLOW = (REPO / ".github/workflows/android-a1-406-owner-build-only.yml").read_text(
    encoding="utf-8")
BUILDER = (CI / "owner_2025_lspatch2_namespaced_clone_arm13.py").read_text(
    encoding="utf-8")
EXPORT = (CI / "owner_phone_diagnostic_artifact.py").read_text(
    encoding="utf-8")
README = REPO / "docs/android/A1-406-HONOR50-OWNER-TEST-20261217.txt"

BRANCH = "experiment/android-a1-406-start-stop-owner-20261217"
APK = "CELIKOM-A1-406-START-STOP-HONOR50-20261217.apk"
CERT = "048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"


class BuildGates406(unittest.TestCase):
    def test_exact_new_branch_and_one_explicit_build_marker(self):
        self.assertIn("      - "+BRANCH, WORKFLOW)
        self.assertIn("CELIKOM_A1_BUILD_BRANCH: '"+BRANCH+"'", WORKFLOW)
        self.assertIn("github.ref_name == '"+BRANCH+"'", WORKFLOW)
        self.assertIn("[build-only-a1-406]", WORKFLOW)
        self.assertIn("CELIKOM_A1_BUILD_ONLY: '1'", WORKFLOW)
        self.assertIn("CELIKOM_A1_ALLOW_FRESH_INSTALL: '0'", WORKFLOW)
        self.assertIn("BRANCH=os.getenv(\"CELIKOM_A1_BUILD_BRANCH\"", BUILDER)
        self.assertNotIn("experiment/android-a1-405-combined-owner-honor50-20261214", WORKFLOW)

    def test_monotonic_version_and_single_apk_provenance(self):
        self.assertIn("CELIKOM_A1_SOURCE_VERSION_CODE: '24025566'", WORKFLOW)
        self.assertIn("CELIKOM_A1_BUILD_OUTPUT_VERSION: '406'", WORKFLOW)
        self.assertIn("CELIKOM_A1_BUILD_FLAVOR: 'combined'", WORKFLOW)
        self.assertIn("assert int(version_code) == 24025566 and int(version_code) > 24025565", WORKFLOW)
        self.assertIn(APK, WORKFLOW)
        self.assertIn("OUTPUT_NAME_406 = \""+APK+"\"", EXPORT)
        self.assertIn('output_name = OUTPUT_NAME_406 if output_version == "406" else OUTPUT_NAME_405', EXPORT)
        self.assertIn('assert apks == ["'+APK+'"]', WORKFLOW)
        self.assertIn('assert signer == expected_signer and signer == installed', WORKFLOW)
        self.assertIn(CERT, WORKFLOW)
        self.assertIn("OWNER_BUILD_ONLY_OUTPUT_VERSION_UNSUPPORTED", EXPORT)

    def test_exporter_really_delivers_only_a1_406_update_apk(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            source = root / "signed-owner-source.apk"
            source.write_bytes(b"A1-406-SIGNED-FIXTURE" * 80000)
            report = dict(
                verdict="OWNER_PACKAGE_ONLY_BUILD_READY_NOT_RUNTIME_TESTED",
                build_only=True,
                native_runtime_tested=False,
                verified_publisher_source_splits=16,
                LSPatch_level=2,
                LSPatch_direct_input_publisher_verified=True,
                single_apk_achieved=True,
                own_readonly_witness_module_embedded=True,
                owner_apk_signer_provenance="PERSISTENT_OWNER_SIGNER",
                owner_apk_signer_verified=True,
                owner_apk_install_mode="UPDATE_EXISTING",
                owner_apk_fresh_install_authorized=False,
                owner_apk_signer_sha256=CERT,
                owner_apk_installed_cert_sha256=CERT,
                audio_or_account_tested=False,
                owner_phone_touched=False,
                binary_published=False,
                diagnostic_only_not_product_or_releasable=True,
                passport_sync_config_trial_only=True,
                independent_clone_owned_account_type_trial_only=True,
            )
            with patch.dict(os.environ, {
                "CELIKOM_A1_BUILD_OUTPUT_VERSION": "406",
                "CELIKOM_A1_BUILD_FLAVOR": "combined"
            }):
                artifact = export_after_build_only(source, report, root)
            output = root / "celikom-a1-owner-phone-test" / OUTPUT_NAME_406
            self.assertEqual(artifact["name"], OUTPUT_NAME_406)
            self.assertTrue(output.is_file())
            self.assertEqual(artifact["sha256"], hashlib.sha256(source.read_bytes()).hexdigest())
            self.assertEqual(artifact["install_mode"], "UPDATE_EXISTING")
            self.assertEqual(sorted(p.name for p in output.parent.glob("*.apk")), [APK])

    def test_no_publication_or_data_destructive_flow(self):
        for dangerous in ("gh release create", "gh release upload", "gh release edit",
                          "adb uninstall", "pm clear", "am force-stop"):
            self.assertNotIn(dangerous, WORKFLOW)
        self.assertIn("actions/upload-artifact@v4", WORKFLOW)
        self.assertIn("celikom-a1-406-start-stop-honor50-apk", WORKFLOW)
        self.assertIn("UPDATE_EXISTING", WORKFLOW)
        self.assertIn("apksigner verify --verbose", WORKFLOW)
        self.assertIn("PERSISTENT_OWNER_SIGNER", WORKFLOW)
        self.assertIn("owner_apk_fresh_install_authorized", WORKFLOW)
        self.assertTrue(README.is_file())
        self.assertIn("НЕ удалять", README.read_text(encoding="utf-8"))


if __name__ == "__main__":
    unittest.main()
