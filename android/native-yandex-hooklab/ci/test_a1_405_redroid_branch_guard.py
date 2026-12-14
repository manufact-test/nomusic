"""A1-405 keeps the ARM13 guest gate explicitly branch-scoped."""
import unittest
from pathlib import Path


class A1405RedroidBranchGuardTests(unittest.TestCase):
    def test_owner_builder_allows_only_mainline_and_a1_405_for_guest_gate(self):
        source = (Path(__file__).resolve().parent /
                  "owner_2025_lspatch2_namespaced_clone_arm13.py").read_text(encoding="utf-8")
        self.assertIn("REDROID_BRANCHES", source)
        self.assertIn("experiment/android-a1-account-prompt-p0-20261214", source)
        self.assertIn('os.getenv("GITHUB_REF_NAME") not in REDROID_BRANCHES', source)

    def test_native_helper_allows_a1_405_without_broadening_other_branches(self):
        source = (Path(__file__).resolve().parent /
                  "owner_2025_gpr_lab_clone_no_bypass_arm13.py").read_text(encoding="utf-8")
        self.assertIn("NATIVE_CHECK_BRANCHES = frozenset({", source)
        self.assertIn("experiment/android-a1-account-prompt-p0-20261214", source)
        self.assertIn('os.getenv("GITHUB_REF_NAME") not in NATIVE_CHECK_BRANCHES', source)


if __name__ == "__main__":
    unittest.main()
