"""Safe A1-496 permission injection leaves all existing app components unchanged."""
import unittest
from xml.etree import ElementTree as ET
from a1_496_update_install_manifest import (
    add_update_install_permission,UnsafeUpdateManifest,PERMISSION,ANDROID
)
BASE=b'''<manifest xmlns:android="http://schemas.android.com/apk/res/android"
package="pro.celikom.yandex.nativeclonelab"><uses-permission android:name="android.permission.INTERNET"/>
<application android:name="vendor.Application"><activity android:name="vendor.Main" android:exported="true"/>
<service android:name="vendor.Service"/></application></manifest>'''

class A1496ManifestTests(unittest.TestCase):
    def test_only_permission_added(self):
        old=ET.fromstring(BASE)
        new=ET.fromstring(add_update_install_permission(BASE,base_split=True))
        self.assertEqual(old.attrib,new.attrib)
        self.assertEqual(len(old.findall("application")),1)
        self.assertEqual(ET.tostring(old.find("application")),ET.tostring(new.find("application")))
        self.assertEqual(len(new.findall("uses-permission")),2)
        self.assertEqual(new.findall("uses-permission")[-1].get(ANDROID+"name"),PERMISSION)
    def test_reject_original_publisher(self):
        with self.assertRaises(UnsafeUpdateManifest):
            add_update_install_permission(BASE.replace(b"pro.celikom.yandex.nativeclonelab",b"ru.yandex.music"),base_split=True)
    def test_reject_not_base(self):
        with self.assertRaises(UnsafeUpdateManifest):
            add_update_install_permission(BASE,base_split=False)
    def test_reject_repeat(self):
        altered=add_update_install_permission(BASE,base_split=True)
        with self.assertRaises(UnsafeUpdateManifest):
            add_update_install_permission(altered,base_split=True)
    def test_reject_corrupt(self):
        with self.assertRaises(UnsafeUpdateManifest):
            add_update_install_permission(b"broken",base_split=True)
if __name__=="__main__":unittest.main()
