"""Synthetic ZIP fixtures only — no original publisher binary or owner cert."""
import unittest
import hashlib
import tempfile
from pathlib import Path
from zipfile import ZipFile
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
