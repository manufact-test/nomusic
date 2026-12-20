#!/usr/bin/env python3
"""Synthetic non-publisher DEX instruction tests for the static Cipher audit."""
import sys
import unittest
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parent))
from a1_signed_120_cipher_callsite_audit import classify_code, finite_graph_counts


class CipherCallsiteAuditTest(unittest.TestCase):
    def test_exact_crypto_and_fileinfo_field_categories(self):
        # iget-object field@4, invoke-direct method@2, invoke-virtual method@3, return-void.
        instructions = bytes([
            0x54, 0x10, 0x04, 0x00,
            0x70, 0x10, 0x02, 0x00, 0x00, 0x00,
            0x6e, 0x10, 0x03, 0x00, 0x00, 0x00,
            0x0e, 0x00,
        ])
        methods = {
            2: ("Ljavax/crypto/spec/SecretKeySpec;", "<init>"),
            3: ("Ljavax/crypto/Cipher;", "init"),
        }
        roles, edges = classify_code(
            instructions, methods.__getitem__,
            lambda index: (
                "Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoDto;"
                if index == 4 else "Lunrelated/Other;"
            ))
        self.assertEqual(roles, {"FILEINFO_FIELD", "SECRET_KEY_CTOR", "CIPHER_INIT"})
        self.assertEqual(edges, {2, 3})

    def test_bounded_intradex_graph_is_candidate_not_proof(self):
        graph = {
            1: ({"FILEINFO_FIELD"}, {2}),
            2: ({"SECRET_KEY_CTOR"}, {3}),
            3: ({"CIPHER_INIT"}, set()),
        }
        got = finite_graph_counts(graph)
        self.assertEqual(got["FILEINFO_TO_KEY_WITHIN_1_INTRADEX_HOPS"], 1)
        self.assertEqual(got["FILEINFO_TO_CIPHER_WITHIN_1_INTRADEX_HOPS"], 0)
        self.assertEqual(got["FILEINFO_TO_CIPHER_WITHIN_2_INTRADEX_HOPS"], 1)
        self.assertEqual(got["FILEINFO_AND_CIPHER_SAME_BODY"], 0)

    def test_random_crypto_not_misclassified_as_fileinfo(self):
        instructions = bytes([
            0x54, 0x10, 0x01, 0x00,
            0x6e, 0x10, 0x03, 0x00, 0x00, 0x00,
            0x0e, 0x00,
        ])
        roles, edges = classify_code(
            instructions,
            lambda index: ("Ljavax/crypto/Cipher;", "init"),
            lambda index: "Lother/Unrelated;",
        )
        self.assertEqual(roles, {"CIPHER_INIT"})
        self.assertEqual(edges, {3})


if __name__ == "__main__":
    unittest.main()
