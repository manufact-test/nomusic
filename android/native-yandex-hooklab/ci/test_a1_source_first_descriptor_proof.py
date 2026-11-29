#!/usr/bin/env python3
"""Small fail-closed regression for real signed source-first descriptor audit.

Fixture assertions are only parser safety, not proof of Yandex audio.
The workflow separately inspects the publisher-signed original XAPK.
"""
import unittest

from a1_source_first_descriptor_proof import (
    type_group, scan_signed, field_info,
)


class SourceFirstDescriptorProofTests(unittest.TestCase):
    def test_exact_known_descriptor_and_stream_types(self):
        self.assertEqual(type_group("LQAa;"), "NATIVE_DESCRIPTOR")
        self.assertEqual(type_group("Landroid/net/Uri;"), "URI")
        self.assertEqual(type_group("Ljava/lang/String;"), "STRING")
        self.assertEqual(type_group("J"), "PRIMITIVE")
        self.assertEqual(type_group("LQBa;"), "NATIVE_BUILDER_INPUT")
        self.assertEqual(type_group("Lcom/yandex/music/shared/player/download2/o;"),
                         "PUBLISHER_PLAYER_OBJECT")
        self.assertEqual(type_group("Lother;"), "OTHER")

    def test_no_signed_binary_is_never_an_approval(self):
        with self.assertRaisesRegex(ValueError, "A1_EXPECTED_SIX_DEX"):
            scan_signed([])

    def test_field_decoder_rejects_bad_indices(self):
        class EmptyDex:
            def table(self, offset, width):
                self.table_called = (offset, width)
                return 0, 0
        dex = EmptyDex()
        with self.assertRaisesRegex(ValueError, "A1_FIELD_INDEX_INVALID"):
            field_info(dex, 0)
        self.assertEqual(dex.table_called, (80, 8))


if __name__ == "__main__":
    unittest.main()
