#!/usr/bin/env python3
"""Mode0 ABI classifier regression tests; never use proprietary APK fixtures."""
import unittest

from a1_private_push_dex_method import DexError
from a1_120_chromasync_mode0_constructor_abi import (
    EXPECTED_CHILD, EXPECTED_FACTORY, EXPECTED_PLAYER, EXPECTED_SOURCE_ARG,
    classify_mode0,
)

COMPLETE = {EXPECTED_CHILD, EXPECTED_FACTORY, EXPECTED_PLAYER, EXPECTED_SOURCE_ARG}
CONSTRUCTOR = (("LdA9;", "LOf6;", "LCC2$a;", "LgA9;"), True)


class TestMode0SignedShape(unittest.TestCase):
    def test_exact_three_chains_and_child_factory(self):
        result = classify_mode0(set(COMPLETE), [CONSTRUCTOR])
        self.assertEqual(result["signed_120_chromasync_mode0_child"], "EXACT_METHOD_FOUND")
        self.assertEqual(result["ir8_of6_arg_index"], 1)
        self.assertEqual(result["ir8_factory_arg_index"], 2)
        self.assertEqual(result["signed_120_chromasync_mode2_player_gate"], "EXACT_METHOD_FOUND")
        self.assertEqual(result["signed_120_chromasync_mode1_source_arg"], "EXACT_METHOD_FOUND")
        self.assertFalse(result["runtime_child_replacement_executed"])
        self.assertFalse(result["publisher_apk_modified"])

    def test_nonpublic_constructor_is_not_implicit_permission(self):
        result = classify_mode0(set(COMPLETE), [(CONSTRUCTOR[0], False)])
        self.assertEqual(result["ir8_constructor_access"], "NONPUBLIC_REFLECTION_REQUIRED")
        self.assertFalse(result["real_selected_song_or_decoder_tested"])

    def test_fail_missing_each_mode(self):
        for missing in COMPLETE:
            with self.subTest(missing=missing):
                with self.assertRaises(DexError):
                    classify_mode0(set(COMPLETE) - {missing}, [CONSTRUCTOR])

    def test_ambiguous_ctor_rejected(self):
        with self.assertRaisesRegex(DexError, "AMBIGUOUS"):
            classify_mode0(set(COMPLETE), [
                CONSTRUCTOR, (("LOf6;", "LCC2$a;"), True),
            ])

    def test_no_factory_ctor_rejected(self):
        with self.assertRaisesRegex(DexError, "NOT_FOUND"):
            classify_mode0(set(COMPLETE), [(("LOf6;", "LdA9;"), True)])

    def test_duplicate_factory_parameter_rejected(self):
        with self.assertRaisesRegex(DexError, "NOT_FOUND"):
            classify_mode0(set(COMPLETE), [(("LOf6;", "LCC2$a;", "LCC2$a;"), True)])

    def test_duplicate_media_item_parameter_rejected(self):
        with self.assertRaisesRegex(DexError, "NOT_FOUND"):
            classify_mode0(set(COMPLETE), [(("LOf6;", "LOf6;", "LCC2$a;"), True)])

    def test_wrong_version_names_are_not_substitutes(self):
        wrong = set(COMPLETE)
        wrong.remove(EXPECTED_CHILD)
        wrong.add(("LlLb;", "for", EXPECTED_CHILD[2], "LIr8;"))
        with self.assertRaisesRegex(DexError, "MODE0_EXACT_CHILD"):
            classify_mode0(wrong, [CONSTRUCTOR])


if __name__ == "__main__":
    unittest.main()
