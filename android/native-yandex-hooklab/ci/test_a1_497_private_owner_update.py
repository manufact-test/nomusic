#!/usr/bin/env python3
"""A1-497 Android owner mode safety contracts, no native audio modifications."""
import json
from pathlib import Path
import re
import subprocess
import unittest

ROOT=Path(__file__).resolve().parents[2]
SRC=ROOT/"exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
UPDATER=(SRC/"NativeOwnerUpdateCenter.java").read_text(encoding="utf-8")
WEB=(SRC/"NativeCelikomWebPanel.java").read_text(encoding="utf-8")

class OwnerUpdateSafety(unittest.TestCase):
    def test_pinned_public_and_private_feeds(self):
        for needle in ('/updates/android/a1-stable.json','/updates/android/a1-owner.json',
            'privateTest?"owner":"stable"',
            'privateTest?"/downloads/android/a1-owner/":"/releases/android/a1/"',
            'HttpsURLConnection','http.setInstanceFollowRedirects(false)',
            'SIGNER="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"'):
            self.assertIn(needle,UPDATER,needle)
    def test_test_credentials_are_manual_and_ephemeral(self):
        self.assertIn('void ownerCheck(String username,String password)',UPDATER)
        self.assertIn('void stableCheck()',UPDATER)
        self.assertIn('ownerAuthorization=null;',UPDATER)
        self.assertIn('Base64.NO_WRAP',UPDATER)
        self.assertIn('if(target.ownerOnly)request.addRequestHeader("Authorization",target.authorization);',UPDATER)
        self.assertNotIn('private static final String OWNER_PASSWORD=',UPDATER)
    def test_same_apk_validation_as_public(self):
        for needle in ('verifyArchive(app,staging,target);','ensureSigner(app);',
                       'getPackageArchiveInfo','getApkContentsSigners',
                       'bytes!=target.size','target.sha.equals(hex(hash.digest()))'):
            self.assertIn(needle,UPDATER)
        self.assertNotIn('DELETE FROM',UPDATER)
    def test_update_panel_actions_separate(self):
        for needle in ('data-update-owner-user','data-update-owner-password',
                       'data-update-owner-check','data-update-stable',
                       'case "update-owner-check":','case "update-stable-check":',
                       'updateCenter.ownerCheck(', 'updateCenter.stableCheck();'):
            self.assertIn(needle,WEB,needle)
        self.assertIn('\"update-check\",\"update-download\"',WEB)
        self.assertIn('if(password)password.value=',WEB)
    def test_javascript_syntax(self):
        match=re.search(r'(?m)^    private static final String UPDATE_JS = ("(?:\\.|[^"\\])*");$',WEB)
        self.assertIsNotNone(match)
        js=json.loads(match.group(1))
        result=subprocess.run(["node","--check","-"],input=js,text=True,capture_output=True,timeout=20)
        self.assertEqual(result.returncode,0,result.stderr)
    def test_no_signing_key_or_music_mutation_in_updater(self):
        for marker in ('NativeModeAudioCacheKeyScope','CelikoFileInfoResponsePatcher',
                       'NativeOwnerControlPlane','onTrackChanged','song_status'):
            self.assertNotIn(marker,UPDATER)

if __name__=="__main__":unittest.main()
