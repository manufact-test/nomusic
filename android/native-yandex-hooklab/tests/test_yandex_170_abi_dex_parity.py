import sys
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "ci"))
from audit_yandex_170_abi_dex_parity import compare_dex_maps


class Yandex170AbiDexParityTests(unittest.TestCase):
    def test_identical_dex_sets_are_transferable(self):
        left = {"classes.dex": "a", "classes2.dex": "b"}
        right = {"classes.dex": "a", "classes2.dex": "b"}
        result = compare_dex_maps(left, right)
        self.assertTrue(result["all_dex_bytes_identical"])
        self.assertEqual(result["identical_dex_hash_count"], 2)

    def test_same_names_but_changed_dex_is_not_transferable(self):
        left = {"classes.dex": "a", "classes2.dex": "b"}
        right = {"classes.dex": "a", "classes2.dex": "different"}
        result = compare_dex_maps(left, right)
        self.assertFalse(result["all_dex_bytes_identical"])
        self.assertEqual(result["identical_dex_hash_count"], 1)

    def test_missing_dex_entry_is_not_transferable(self):
        left = {"classes.dex": "a", "classes2.dex": "b"}
        right = {"classes.dex": "a"}
        result = compare_dex_maps(left, right)
        self.assertFalse(result["dex_entry_names_identical"])
        self.assertFalse(result["all_dex_bytes_identical"])


if __name__ == "__main__":
    unittest.main()
