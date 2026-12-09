#!/usr/bin/env python3
import sys
import unittest
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent))
from a1_mainline_packaged_class_inventory import REQUIRED,ORPHANS,EXCLUDED,summarize


class PackagedClassInventoryTest(unittest.TestCase):
    def test_exact_required_and_orphan_candidates(self):
        classes=set(REQUIRED)
        classes.add(ORPHANS["NativePcmProbe"])
        result=summarize(classes)
        self.assertEqual(result["verdict"],"PACKAGED_ENTRYPOINTS_PRESENT")
        self.assertTrue(result["orphan_candidate_packaged"]["NativePcmProbe"])
        self.assertFalse(result["orphan_candidate_packaged"]["NativeSourceInstanceFence"])
        self.assertFalse(result["retire_proof"])
        self.assertFalse(result["runtime_entry_proven"])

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
