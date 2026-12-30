"""Synthetic-only tests for A1-405 account/resource classification."""
import unittest

from a1_405_account_prompt_audit import (
    CLONE_ACCOUNT_TYPE,
    CLONE_SYNC_AUTHORITY,
    STOCK_ACCOUNT_TYPE,
    STOCK_SYNC_AUTHORITY,
    classify_account_type,
    classify_authority,
    resolve_resource_ref,
)


class AccountPromptAuditTests(unittest.TestCase):
    def test_stock_and_clone_account_types_are_distinct(self):
        self.assertEqual(classify_account_type(STOCK_ACCOUNT_TYPE), "STOCK_PUBLISHER")
        self.assertEqual(classify_account_type(CLONE_ACCOUNT_TYPE), "CLONE_OWNED")
        self.assertNotEqual(STOCK_ACCOUNT_TYPE, CLONE_ACCOUNT_TYPE)

    def test_stock_and_clone_sync_authorities_are_distinct(self):
        self.assertEqual(classify_authority(STOCK_SYNC_AUTHORITY), "STOCK_PUBLISHER")
        self.assertEqual(classify_authority(CLONE_SYNC_AUTHORITY), "CLONE_OWNED")
        self.assertNotEqual(STOCK_SYNC_AUTHORITY, CLONE_SYNC_AUTHORITY)

    def test_resource_reference_resolves_exactly_once(self):
        strings = {"passport_type": [STOCK_ACCOUNT_TYPE]}
        self.assertEqual(resolve_resource_ref("@string/passport_type", strings), STOCK_ACCOUNT_TYPE)

    def test_duplicate_or_missing_resource_reference_fails_closed(self):
        self.assertIsNone(resolve_resource_ref("@string/passport_type", {
            "passport_type": [STOCK_ACCOUNT_TYPE, CLONE_ACCOUNT_TYPE]
        }))
        self.assertIsNone(resolve_resource_ref("@string/missing", {}))

    def test_literal_is_not_treated_as_resource_reference(self):
        self.assertEqual(resolve_resource_ref(STOCK_ACCOUNT_TYPE, {}), STOCK_ACCOUNT_TYPE)


if __name__ == "__main__":
    unittest.main()
