"""The cloned outer APK may get a new version, but the original cannot."""
from __future__ import annotations

import unittest
import xml.etree.ElementTree as ET

from a1_405_clone_manifest_version import (
    CloneVersionMismatch, bump_owned_clone_manifest_version,
)

ANDROID = "{http://schemas.android.com/apk/res/android}"
PKG = "pro.celikom.yandex.nativeclonelab"
SOURCE = "24025542"
TARGET = "24025543"


def manifest(package: str = PKG, source_version: str = SOURCE, split: str = "") -> bytes:
    attrs = {"package": package, ANDROID+"versionCode": source_version,
             ANDROID+"versionName": "2025.10.4"}
    if split:
        attrs["split"] = split
    root = ET.Element("manifest", attrs)
    ET.SubElement(root, "application", {ANDROID+"label": "CELIKOM"})
    return ET.tostring(root, encoding="utf-8", xml_declaration=True)


class CloneManifestVersionTests(unittest.TestCase):
    def test_exact_owned_base_manifest_only_changes_version(self):
        before = ET.fromstring(manifest())
        after = ET.fromstring(bump_owned_clone_manifest_version(
            manifest(), SOURCE, TARGET, PKG))
        self.assertEqual(after.get(ANDROID+"versionCode"), TARGET)
        before.attrib.pop(ANDROID+"versionCode")
        after.attrib.pop(ANDROID+"versionCode")
        self.assertEqual(before.attrib, after.attrib)
        self.assertEqual(ET.tostring(list(before)[0]), ET.tostring(list(after)[0]))

    def test_split_identity_survives_version_update(self):
        xml = manifest(split="config.arm64_v8a")
        result = ET.fromstring(bump_owned_clone_manifest_version(
            xml, SOURCE, TARGET, PKG))
        self.assertEqual(result.get("split"), "config.arm64_v8a")
        self.assertEqual(result.get("package"), PKG)
        self.assertEqual(result.get(ANDROID+"versionCode"), TARGET)

    def test_vendor_package_is_never_modified(self):
        with self.assertRaises(CloneVersionMismatch):
            bump_owned_clone_manifest_version(
                manifest(package="ru.yandex.music"), SOURCE, TARGET, PKG)

    def test_unexpected_or_already_bumped_source_fails_closed(self):
        for version in ("24025541", TARGET, "24026531", ""):
            with self.subTest(version=version), self.assertRaises(CloneVersionMismatch):
                bump_owned_clone_manifest_version(
                    manifest(source_version=version), SOURCE, TARGET, PKG)

    def test_downgrade_and_non_numeric_target_fail(self):
        for target in ("24025541", "abc", "+24025543", "24025543.0", "0"):
            with self.subTest(target=target), self.assertRaises(CloneVersionMismatch):
                bump_owned_clone_manifest_version(
                    manifest(), SOURCE, target, PKG)

    def test_hex_source_format_is_accepted_only_at_exact_numeric_value(self):
        xml = manifest(source_version=hex(int(SOURCE)))
        result = ET.fromstring(bump_owned_clone_manifest_version(
            xml, SOURCE, TARGET, PKG))
        self.assertEqual(result.get(ANDROID+"versionCode"), TARGET)

    def test_malformed_xml_missing_version_and_other_package_rejected(self):
        for xml in (b"<manifest>", b"<manifest package='pro.celikom.yandex.nativeclonelab'/>",
                    manifest(package="pro.another.clone")):
            with self.subTest(xml=xml[:24]), self.assertRaises(CloneVersionMismatch):
                bump_owned_clone_manifest_version(xml, SOURCE, TARGET, PKG)


if __name__ == "__main__":
    unittest.main()
