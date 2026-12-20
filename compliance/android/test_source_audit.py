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

    def test_company_identity_blocked_even_split(self):
        with tempfile.TemporaryDirectory() as d:
            (Path(d) / "README.md").write_text("manufact-test / company", encoding="utf-8")
            self.assertTrue(any("COMPANY_IDENTITY" in s for s in audit.check_export(Path(d))))

    def test_secrets_and_repository_metadata_blocked(self):
        with tempfile.TemporaryDirectory() as d:
            (Path(d) / "secret.txt").write_text(
                "-----BEGIN RSA PRIVATE KEY-----\n", encoding="utf-8")
            (Path(d) / ".git").mkdir()
            (Path(d) / ".git" / "config").write_text("private", encoding="utf-8")
            self.assertGreaterEqual(len(audit.check_export(Path(d))), 2)


if __name__ == "__main__":
    unittest.main()
