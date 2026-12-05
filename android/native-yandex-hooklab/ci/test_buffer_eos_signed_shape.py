#!/usr/bin/env python3
import unittest
from buffer_eos_signed_shape import literal_four, verify_exact_signed_has_mask_predicate
from unittest.mock import patch
import buffer_eos_signed_shape as signed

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
    def test_exact_signed_has_mask_pinned_opcode_shape(self):
        class Fake:
            def u16(self,off):
                return 3 if off==100 else 2 if off==102 else 0
        insns=[
            (0,0x52,[0x1052,0]),(2,0xb5,[0x20b5]),
            (3,0x33,[0x2033,4]),(5,0x12,[0x1212]),
            (6,0x0f,[0x020f]),(7,0x12,[0x0212]),
            (8,0x0f,[0x020f])]
        with patch.object(signed.audit,"instructions",return_value=insns), \\
             patch.object(signed.audit,"field_id",return_value=("LhX0;","redacted","I")):
            self.assertTrue(verify_exact_signed_has_mask_predicate(
                Fake(),100)["signed_hX0_has_mask_equality_semantics_proven"])
            bad=list(insns)
            bad[2]=(3,0x32,[0x2032,4])
            with patch.object(signed.audit,"instructions",return_value=bad):
                with self.assertRaisesRegex(ValueError,"CODE_SHAPE_CHANGED"):
                    verify_exact_signed_has_mask_predicate(Fake(),100)

if __name__=="__main__":
    unittest.main()
