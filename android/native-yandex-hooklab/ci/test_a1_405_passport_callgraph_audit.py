from pathlib import Path
import tempfile
import unittest

from a1_405_passport_callgraph_audit import scan_source_tree


class A1405PassportCallgraphAuditTests(unittest.TestCase):
    def test_reports_account_manager_api_and_enclosing_method(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            source = root / "com" / "yandex" / "passport" / "TokenRepository.java"
            source.parent.mkdir(parents=True)
            source.write_text(
                "package com.yandex.passport;\n"
                "import android.accounts.AccountManager;\n"
                "class TokenRepository {\n"
                "  private void requestToken() {\n"
                "    manager.getAuthToken(account, \"oauth\", options, activity, callback, handler);\n"
                "    manager.getAuthTokenByFeatures(type, tokenType, null, activity, callback, handler, null);\n"
                "  }\n"
                "}\n",
                encoding="utf-8",
            )
            report = scan_source_tree(root)
        self.assertEqual(report["account_manager_api_callsite_count"], 2)
        self.assertEqual(report["api_callsite_counts"]["getAuthToken"], 1)
        self.assertEqual(report["api_callsite_counts"]["getAuthTokenByFeatures"], 1)
        self.assertEqual(report["call_sites"][0]["package"], "com.yandex.passport")
        self.assertEqual(report["call_sites"][0]["class"], "TokenRepository")
        self.assertEqual(report["call_sites"][0]["method"], "requestToken")

    def test_detects_system_grant_and_binder_references_without_source_output(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            source = root / "ru" / "yandex" / "music" / "GrantBridge.java"
            source.parent.mkdir(parents=True)
            source.write_text(
                "package ru.yandex.music;\n"
                "class GrantBridge {\n"
                "  String target = \"GrantCredentialsPermissionActivity\";\n"
                "  String binder = \"IAccountManager\";\n"
                "  String privateValue = \"SECRET_ACCOUNT_AND_TOKEN\";\n"
                "}\n",
                encoding="utf-8",
            )
            report = scan_source_tree(root)
        self.assertEqual(report["files_with_grant_activity_reference"], 1)
        self.assertEqual(report["files_with_iaccount_manager_reference"], 1)
        self.assertNotIn("SECRET_ACCOUNT_AND_TOKEN", str(report))
        self.assertTrue(report["source_code_emitted"] is False)
        self.assertTrue(report["credential_values_emitted"] is False)
        self.assertEqual(report["evidence_class"], "STATIC_DECOMPILED_CALLSITE_INVENTORY_ONLY")

    def test_callsite_samples_are_bounded(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            source = root / "com" / "yandex" / "passport" / "ManyCalls.java"
            source.parent.mkdir(parents=True)
            lines = [
                "package com.yandex.passport;",
                "import android.accounts.AccountManager;",
                "class ManyCalls {",
                "  void request() {",
            ]
            lines.extend(
                "    manager.getAuthToken(account, \"oauth\", null, null, null, null);"
                for _ in range(125)
            )
            lines.extend(["  }", "}"])
            source.write_text("\n".join(lines), encoding="utf-8")
            report = scan_source_tree(root)
        self.assertEqual(report["account_manager_api_callsite_count"], 125)
        self.assertEqual(len(report["call_sites"]), 100)
        self.assertTrue(report["call_sites_truncated"])

    def test_partial_decompilation_is_explicit_in_report(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            source = root / "com" / "yandex" / "passport" / "Empty.java"
            source.parent.mkdir(parents=True)
            source.write_text(
                "package com.yandex.passport;\\n"
                "import android.accounts.AccountManager;\\n"
                "class Empty {}\\n",
                encoding="utf-8",
            )
            report = scan_source_tree(
                root,
                decompilation_status="PARTIAL",
                decompilation_failed_split_count=1,
                decompilation_error_line_count=17,
            )
        self.assertEqual(report["decompilation_status"], "PARTIAL")
        self.assertEqual(report["decompilation_failed_split_count"], 1)
        self.assertEqual(report["decompilation_error_line_count"], 17)
        self.assertFalse(report["runtime_prompt_observed"])

    def test_empty_decompiler_output_is_inconclusive(self):
        with tempfile.TemporaryDirectory() as temp:
            with self.assertRaisesRegex(ValueError, "PASSPORT_CALLGRAPH_NO_JAVA_OUTPUT"):
                scan_source_tree(Path(temp))


if __name__ == "__main__":
    unittest.main()
