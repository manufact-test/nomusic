#!/usr/bin/env python3
import sys
import unittest
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent))
from a1_mainline_packaged_class_inventory import REQUIRED,RETIRED_CANDIDATES,EXCLUDED,summarize


class PackagedClassInventoryTest(unittest.TestCase):
    def test_required_classes_present_and_staged_candidates_absent(self):
        result=summarize(set(REQUIRED))
        self.assertEqual(result["verdict"],
            "PACKAGED_REQUIRED_CLASSES_PRESENT_RETIREMENT_CANDIDATES_EXCLUDED")
        self.assertEqual(result["staged_retirement_candidate_packaged"],
            {name:False for name in RETIRED_CANDIDATES})
        self.assertEqual(result["staged_retirement_candidate_count"],3)
        self.assertTrue(result["retirement_source_and_tests_preserved"])
        self.assertFalse(result["retire_proof"])
        self.assertFalse(result["runtime_entry_proven"])

    def test_any_staged_candidate_still_packaged_fails(self):
        classes=set(REQUIRED)
        classes.add(RETIRED_CANDIDATES["NativePcmProbe"])
        result=summarize(classes)
        self.assertEqual(result["verdict"],"STAGED_RETIREMENT_CANDIDATE_STILL_PACKAGED")
        self.assertTrue(result["staged_retirement_candidate_packaged"]["NativePcmProbe"])
        self.assertFalse(result["retire_proof"])

    def test_required_class_absence_does_not_pass(self):
        classes=set(REQUIRED)
        classes.remove(next(iter(REQUIRED)))
        self.assertEqual(summarize(classes)["verdict"],"PACKAGED_REQUIRED_CLASSES_MISSING")

    def test_explicit_170_exclusion_is_checked(self):
        result=summarize(set(REQUIRED)|EXCLUDED)
        self.assertEqual(result["verdict"],"EXCLUDED_170_CLASSES_PACKAGED")
        self.assertEqual(result["excluded_170_packaged"],2)


if __name__=="__main__":
    unittest.main()
