"""Synthetic ZIP fixtures only — no original publisher binary or owner cert."""
import unittest
import hashlib
import io
import tempfile
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
from a1_463_own_dex_additive import append_owned_dex, UnsafeOwnedDex

OWN_DEX = b"dex\n035\0" + b"\0" * 120
OWN_HASH = hashlib.sha256(OWN_DEX).hexdigest()


class OwnDexAdditiveTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        self.source = self.root / "before.apk"
        self.out = self.root / "after.apk"
        with ZipFile(self.source, "w") as archive:
            archive.writestr("classes.dex", b"dex\n035\0" + b"EXISTING")
            archive.writestr("assets/lspatch/origin.apk", b"publisher signed nested")
            archive.writestr("assets/lspatch/modules/owner.apk", b"owner module")
            archive.writestr("AndroidManifest.xml", b"binary existing XML")

    def test_only_own_dex_added_all_existing_members_preserved(self):
        added = append_owned_dex(self.source, OWN_DEX, self.out,
                                expected_sha256=OWN_HASH)
        self.assertEqual(added, "classes2.dex")
        with ZipFile(self.out) as new, ZipFile(self.source) as old:
            self.assertEqual(new.read(added), OWN_DEX)
            for name in old.namelist():
                self.assertEqual(new.read(name), old.read(name))

    def test_signed_style_data_descriptor_zip_preserves_all_source_headers(self):
        # A non-seekable ZIP writer uses bit-3 DATA DESCRIPTORS, like real
        # publisher-derived signed APKs. Reusing the source ZipInfo object
        # when copying into the new ZIP mutates its header offsets and causes
        # a reproducible BadZipFile on postwrite parity read.
        class NonSeekable(io.BytesIO):
            def seek(self, *args):
                raise OSError("non_seekable_fixture")

        memory = NonSeekable()
        with ZipFile(memory, "w", compression=ZIP_DEFLATED) as archive:
            for index in range(30):
                archive.writestr(
                    f"assets/publisher_payload_{index:04d}.bin",
                    (b"signed-vendor-byte-parity-" + bytes([index])) * 50,
                )
            archive.writestr("classes.dex", OWN_DEX)
            archive.writestr("assets/lspatch/origin.apk", b"ORIGINAL_SOURCE_UNTOUCHED")
        self.source.write_bytes(memory.getvalue())
        with ZipFile(self.source) as original:
            self.assertTrue(any(info.flag_bits & 0x08
                                for info in original.infolist()))
        added = append_owned_dex(self.source, OWN_DEX, self.out,
                                expected_sha256=OWN_HASH)
        self.assertEqual(added, "classes2.dex")
        with ZipFile(self.source) as original, ZipFile(self.out) as new:
            self.assertIsNone(new.testzip())
            self.assertEqual(len(new.namelist()), len(original.namelist()) + 1)
            for name in original.namelist():
                self.assertEqual(original.read(name), new.read(name))

    def test_invalid_hash_fails(self):
        with self.assertRaises(UnsafeOwnedDex):
            append_owned_dex(self.source, OWN_DEX, self.out, expected_sha256="0" * 64)

    def test_source_must_be_immutable(self):
        with self.assertRaises(UnsafeOwnedDex):
            append_owned_dex(self.source, OWN_DEX, self.source,
                             expected_sha256=OWN_HASH)

    def test_invalid_dex_fails(self):
        bad = b"no!\n035\0" + b"\0" * 120
        with self.assertRaises(UnsafeOwnedDex):
            append_owned_dex(self.source, bad, self.out,
                             expected_sha256=hashlib.sha256(bad).hexdigest())

    def test_duplicate_entries_fail(self):
        with ZipFile(self.source, "a") as archive:
            archive.writestr("classes.dex", b"duplicate")
        with self.assertRaises(UnsafeOwnedDex):
            append_owned_dex(self.source, OWN_DEX, self.out,
                             expected_sha256=OWN_HASH)


if __name__ == "__main__":
    unittest.main()
