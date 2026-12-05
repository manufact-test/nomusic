#!/usr/bin/env python3
import unittest
from buffer_eos_signed_shape import literal_four

class SignedEosShapeFixtures(unittest.TestCase):
    def test_exact_four_variants(self):
        self.assertTrue(literal_four(0x12,[0x4012]))
        self.assertTrue(literal_four(0x13,[0x0013,4]))
        self.assertTrue(literal_four(0xd5,[0x00d5,4]))
        self.assertTrue(literal_four(0xdd,[0x00dd,0x0400]))
    def test_unrelated_flags_are_not_four(self):
        self.assertFalse(literal_four(0xdd,[0x00dd,0x0200]))
        self.assertFalse(literal_four(0x12,[0x1012]))
        self.assertFalse(literal_four(0x01,[0x4012]))
        self.assertFalse(literal_four(0xd5,[0x00d5,0]))
if __name__=="__main__":
    unittest.main()
