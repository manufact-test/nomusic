#!/usr/bin/env python3
"""A1-497: single user-facing stable update channel; private APKs manually installed."""
import json
from pathlib import Path
import re
import subprocess
import unittest

ROOT=Path(__file__).resolve().parents[1]
SRC=ROOT/"exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
UPDATER=(SRC/"NativeOwnerUpdateCenter.java").read_text(encoding="utf-8")
WEB=(SRC/"NativeCelikomWebPanel.java").read_text(encoding="utf-8")

class SingleStableUpdateSafety(unittest.TestCase):
    def test_only_accepted_stable_feed_in_app(self):
        for needle in ('/updates/android/a1-stable.json','"stable".equals(j.getString("channel"))',
                       '"/releases/android/a1/"','HttpsURLConnection',
                       'http.setInstanceFollowRedirects(false)',
                       'SIGNER="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"'):
            self.assertIn(needle,UPDATER,needle)
        for forbidden in ('a1-owner.json','ownerAuthorization','ownerMode','ownerCheck',
                          'privateTest','Authorization','/downloads/android/a1-owner/'):
            self.assertNotIn(forbidden,UPDATER,forbidden)

    def test_one_user_facing_update_flow(self):
        for needle in ('data-update-panel','data-update-check','data-update-download',
                       'post(\\\"update-check\\\")','case "update-check":',
                       'updateCenter.check();','updateCenter.download();'):
            self.assertIn(needle,WEB,needle)
        for forbidden in ('Закрытые тестовые обновления','data-update-owner','data-update-stable',
                          'update-owner-check','update-stable-check','updateCenter.ownerCheck',
                          'updateCenter.stableCheck'):
            self.assertNotIn(forbidden,WEB,forbidden)
        self.assertEqual(WEB.count('case "update-check":'),1)
        self.assertEqual(WEB.count('case "update-download":'),1)

    def test_signing_hash_and_system_install(self):
        gradle=(ROOT/"exit-callsite-witness-module/app/build.gradle.kts").read_text(encoding="utf-8")
        for needle in ('verifyArchive(app,staging,target);','ensureSigner(app);',
                       'getPackageArchiveInfo',
                       'hasSigningCertificate(PACKAGE,signerDigestBytes(),PackageManager.CERT_INPUT_SHA256)',
                       'private static byte[] signerDigestBytes()',
                       'new ApkVerifier.Builder(apk).build().verify()',
                       'bytes!=target.size','target.sha.equals(hex(hash.digest()))',
                       'ACTION_VIEW','FLAG_GRANT_READ_URI_PERMISSION'):
            self.assertIn(needle,UPDATER,needle)
        self.assertIn('build-tools/35.0.0/lib/apksigner.jar', gradle)
        self.assertIn('implementation(files(apksignerJar))',gradle)
        self.assertNotIn('systemApplicationInfo(PACKAGE)',UPDATER)
        self.assertNotIn('hiddenApiInvoke',UPDATER)
        self.assertNotIn('installedApkFile(ctx)',UPDATER)
        self.assertNotIn('getApkContentsSigners',UPDATER)
        self.assertNotIn('PackageManager.GET_SIGNING_CERTIFICATES',UPDATER)
        self.assertNotIn('PackageManager.GET_SIGNATURES',UPDATER)

    def test_javascript_syntax(self):
        match=re.search(r'(?m)^    private static final String UPDATE_JS = ("(?:\\.|[^"\\])*");$',WEB)
        self.assertIsNotNone(match)
        js=json.loads(match.group(1))
        result=subprocess.run(["node","--check","-"],input=js,text=True,capture_output=True,timeout=20)
        self.assertEqual(result.returncode,0,result.stderr)

    def test_audio_boundary_is_untouched(self):
        for marker in ('NativeModeAudioCacheKeyScope','CelikoFileInfoResponsePatcher',
                       'NativeOwnerControlPlane','onTrackChanged','song_status'):
            self.assertNotIn(marker,UPDATER)

if __name__=="__main__":unittest.main()
