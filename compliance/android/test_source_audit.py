#!/usr/bin/env python3
import tempfile
import unittest
from pathlib import Path
import source_audit as audit


class SourceAuditTests(unittest.TestCase):
    def test_scoped_sources(self):
        self.assertTrue(audit.tracked(
            "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/Main.java"))
        self.assertTrue(audit.tracked(".github/workflows/android-a1-496-owner-private.yml"))
        self.assertFalse(audit.tracked("server/src/Application.php"))
        self.assertFalse(audit.tracked("website/app/src/WindowsReleaseInfo.php"))

    def test_clean_public_file(self):
        with tempfile.TemporaryDirectory() as d:
            (Path(d) / "README.md").write_text("CELIKOM Android Open Source\n", encoding="utf-8")
            self.assertEqual(audit.check_export(Path(d)), [])

    def test_no_local_user_or_old_commit(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            (root / "trace.txt").write_text(
                "Home path /home/runner/work; old source "
                + "912db04859785b414d94b40e32ced8d468d28e3a", encoding="utf-8"
            )
            failures = audit.check_export(root)
            self.assertTrue(any("LOCAL_HOME_PATH_IN_EXPORT" in s for s in failures))
            self.assertTrue(any("OLD_DEVELOPMENT_SOURCE_COMMIT_IN_EXPORT" in s for s in failures))

    def test_private_module_not_in_public_patch_candidate(self):
        root = audit.ROOT / "public-source-export"
        self.assertFalse((root / "src").exists())
        self.assertFalse((root / "build").exists())
        self.assertFalse(list(root.rglob("*.java")))
        self.assertFalse(list(root.rglob("*.py")))
        self.assertEqual(audit.check_export(root), [])

    def test_official_contact_allowed_in_readme(self):
        with tempfile.TemporaryDirectory() as d:
            (Path(d) / "README.md").write_text(
                "Compliance: celikom.music@proton.me\n", encoding="utf-8")
            self.assertEqual(audit.check_export(Path(d)), [])

    def test_unapproved_email_rejected(self):
        with tempfile.TemporaryDirectory() as d:
            (Path(d) / "README.md").write_text(
                "Email: dev.personal@example.org\n", encoding="utf-8")
            self.assertIn("UNAPPROVED_EMAIL_IN_EXPORT:README.md",
                          audit.check_export(Path(d)))

    def test_internal_paths_rejected(self):
        with tempfile.TemporaryDirectory() as d:
            (Path(d) / "README.md").write_text(
                "See compliance/android for details\n", encoding="utf-8")
            self.assertIn("INTERNAL_PROJECT_PATH_IN_EXPORT:README.md",
                          audit.check_export(Path(d)))

    def test_no_internal_manifest_in_public_folder(self):
        root = audit.ROOT / "public-source-export"
        self.assertFalse((root / "SOURCE_MANIFEST.json").exists())
        self.assertTrue((audit.ROOT / "compliance/android/SOURCE_RELEASE_REVIEW.json").exists())
        self.assertEqual(len([p for p in root.rglob("*") if p.is_file()]), 7)
    def test_company_identity_blocked_even_split(self):
        with tempfile.TemporaryDirectory() as d:
            (Path(d) / "README.md").write_text("manufact-test / company", encoding="utf-8")
            self.assertTrue(any("COMPANY_IDENTITY" in s for s in audit.check_export(Path(d))))

    def test_normal_legal_language_not_blocked(self):
        with tempfile.TemporaryDirectory() as d:
            (Path(d) / "GPL.txt").write_text(
                "You may manufacture and distribute programs.", encoding="utf-8")
            self.assertEqual(audit.check_export(Path(d)), [])

    def test_export_candidate_is_not_a_release(self):
        candidate = audit.ROOT / "public-source-export"
        failures = audit.check_export(candidate)
        for failure in failures:
            print("PUBLIC_EXPORT_HYGIENE_BLOCKER:" + failure)
        self.assertEqual(failures, [])
        self.assertIn("RELEASE_NOT_APPROVED", audit.release_gate(candidate))
        self.assertIn("CORRESPONDING_SOURCE_NOT_VERIFIED", audit.release_gate(candidate))

    def test_module_xposed_resources_are_text(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            (root / "java_init.list").write_text("pro.celikom.a1exitwitness.ExitCallsiteWitness", encoding="utf-8")
            (root / "module.prop").write_text("minApiVersion=102", encoding="utf-8")
            self.assertEqual(audit.check_export(root), [])

    def test_secrets_and_repository_metadata_blocked(self):
        with tempfile.TemporaryDirectory() as d:
            (Path(d) / "secret.txt").write_text(
                "-----BEGIN " + "RSA PRIVATE KEY-----\n", encoding="utf-8")
            (Path(d) / ".git").mkdir()
            (Path(d) / ".git" / "config").write_text("private", encoding="utf-8")
            self.assertGreaterEqual(len(audit.check_export(Path(d))), 2)


if __name__ == "__main__":
    unittest.main()
