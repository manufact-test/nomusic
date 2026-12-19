"""A1-463 six synthetic negative/positive tests, NO original Yandex input."""
import unittest
from xml.etree import ElementTree as ET
from a1_463_host_trampoline_manifest import (
    append_restart_activity, UnsafeManifest, ANDROID, PKG, ACTIVITY, PROCESS
)

TEMPLATE = '''<manifest xmlns:android="http://schemas.android.com/apk/res/android"
 package="pro.celikom.yandex.nativeclonelab" android:versionCode="24025590">
 <uses-permission android:name="android.permission.INTERNET" />
 <application android:label="PreexistingLabel" android:name="any.OriginalApplication">
  <activity android:name="any.OriginalMain" android:exported="true"/>
  <service android:name="any.OriginalMusicService" android:process=":music" />
  <provider android:name="any.OriginalProvider" android:authorities="original.provider" />
 </application></manifest>'''.encode()


class HostManifestPatchTests(unittest.TestCase):
    def test_only_one_own_component_added_everything_else_preserved(self):
        before = ET.fromstring(TEMPLATE)
        after = ET.fromstring(append_restart_activity(TEMPLATE, base_split=True))
        self.assertEqual(before.attrib, after.attrib)
        self.assertEqual(len(before), len(after))
        self.assertEqual(before[0].attrib, after[0].attrib)
        a, b = before.find("application"), after.find("application")
        self.assertEqual(a.attrib, b.attrib)
        self.assertEqual(len(b), len(a) + 1)
        for old_component, new_component in zip(a, list(b)[:-1]):
            self.assertEqual(old_component.tag, new_component.tag)
            self.assertEqual(old_component.attrib, new_component.attrib)
            self.assertEqual(len(old_component), len(new_component))
        self.assertEqual(b[-1].get(ANDROID + "name"), ACTIVITY)
        self.assertEqual(b[-1].get(ANDROID + "process"), PROCESS)
        self.assertEqual(b[-1].get(ANDROID + "exported"), "false")
        self.assertEqual(b[-1].get(ANDROID + "theme"),
                         "@android:style/Theme.Material.NoActionBar")

    def test_not_own_clone_rejected(self):
        with self.assertRaises(UnsafeManifest):
            append_restart_activity(
                TEMPLATE.replace(PKG.encode(), b"ru.yandex.music"), base_split=True)

    def test_not_base_rejected(self):
        with self.assertRaises(UnsafeManifest):
            append_restart_activity(TEMPLATE, base_split=False)

    def test_duplicate_rejected(self):
        updated = append_restart_activity(TEMPLATE, base_split=True)
        with self.assertRaises(UnsafeManifest):
            append_restart_activity(updated, base_split=True)

    def test_aux_process_collision_rejected(self):
        with self.assertRaises(UnsafeManifest):
            append_restart_activity(TEMPLATE.replace(b":music", PROCESS.encode()),
                                    base_split=True)

    def test_malformed_rejected(self):
        with self.assertRaises(UnsafeManifest):
            append_restart_activity(b"not xml", base_split=True)


if __name__ == "__main__":
    unittest.main()
