#!/usr/bin/env python3
"""A1-414: read-only signed manifest export/intent parser contract."""
import sys
import unittest
from pathlib import Path
sys.path.insert(0,str(Path(__file__).parent))
import a1_414_signed_exported_intents_audit as p

XML = """E: manifest (line=1)
  E: application (line=2)
    E: activity (line=3)
      A: android:name(0x01010003)="ru.yandex.music.PlayerEntry" (Raw: "ru.yandex.music.PlayerEntry")
      A: android:exported(0x01010010)=(type 0x12)0xffffffff
      E: intent-filter (line=4)
        E: action (line=5)
          A: android:name(0x01010003)="music.controls.PLAYBACK" (Raw: "music.controls.PLAYBACK")
    E: receiver (line=6)
      A: android:name(0x01010003)="ru.yandex.music.PrivateReceiver" (Raw: "ru.yandex.music.PrivateReceiver")
      A: android:exported(0x01010010)=(type 0x12)0x00000000
      E: intent-filter (line=7)
        E: action (line=8)
          A: android:name(0x01010003)="music.controls.REFRESH" (Raw: "music.controls.REFRESH")
    E: service (line=9)
      A: android:name(0x01010003)=".BackgroundMusic" (Raw: ".BackgroundMusic")
      E: intent-filter (line=10)
        E: action (line=11)
          A: android:name(0x01010003)="music.controls.RESUME" (Raw: "music.controls.RESUME")
"""

class IntentAuditTest(unittest.TestCase):
    def test_exact_export_and_filter_parentage(self):
        components=p.parse_manifest_aapt(XML)
        self.assertEqual(len(components),3)
        self.assertTrue(components[0]["exported_explicit"])
        self.assertEqual(components[0]["class"],"Lru/yandex/music/PlayerEntry;")
        self.assertIn("PLAYBACK_CONTROL",components[0]["action_roles"])
        self.assertFalse(components[1]["exported_explicit"])
        self.assertIn("REFRESH_CURRENT",components[1]["action_roles"])
        self.assertIsNone(components[2]["exported_explicit"])
        self.assertEqual(components[2]["class"],"Lru/yandex/music/BackgroundMusic;")

    def test_class_names_strict_and_no_identifiers(self):
        self.assertIsNone(p.class_descriptor("bad class"))
        self.assertIsNone(p.class_descriptor("../../../x"))
        self.assertEqual(p.class_descriptor("PlayerEntry"),"Lru/yandex/music/PlayerEntry;")

    def test_action_role_not_authorization(self):
        self.assertIn("PLAYBACK_CONTROL",p.action_roles("music.action.PLAY"))
        self.assertEqual(p.action_roles("android.intent.action.VIEW"),[])

if __name__=="__main__":
    unittest.main()
