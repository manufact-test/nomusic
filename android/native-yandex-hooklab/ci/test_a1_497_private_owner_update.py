#!/usr/bin/env python3
"""A1-502: stable update channel, safe public track IDs and touch UI."""
import json
from pathlib import Path
import re
import subprocess
import unittest

ROOT=Path(__file__).resolve().parents[1]
SRC=ROOT/"exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
UPDATER=(SRC/"NativeOwnerUpdateCenter.java").read_text(encoding="utf-8")
WEB=(SRC/"NativeCelikomWebPanel.java").read_text(encoding="utf-8")
SONG=(SRC/"NativeCurrentSong.java").read_text(encoding="utf-8")
TRACK_LINK=(SRC/"NativeYandexTrackLink.java").read_text(encoding="utf-8")
STAGE_B_AUDIO=(SRC/"StageBAudioEvidence.java").read_text(encoding="utf-8")
EXIT=(SRC/"ExitCallsiteWitness.java").read_text(encoding="utf-8")
PRESENCE=(SRC/"NativeWindowSongPresence.java").read_text(encoding="utf-8")
NOTIFICATION=(SRC/"NativeCelikomNotification.java").read_text(encoding="utf-8")
OWNER_CONTROL=(SRC/"NativeOwnerControlPlane.java").read_text(encoding="utf-8")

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
        for needle in ('verifyArchive(app,staging,target);','ensureSigner(app);',
                       'getPackageArchiveInfo','hasSigningCertificate',
                       'new ApkVerifier.Builder(apk).build().verify()',
                       'verifyApkSigner(file)','SIGNER.equals(actual)',
                       'bytes!=target.size','target.sha.equals(hex(hash.digest()))',
                       'ACTION_VIEW','FLAG_GRANT_READ_URI_PERMISSION'):
            self.assertIn(needle,UPDATER,needle)
        self.assertNotIn('getApkContentsSigners',UPDATER)
        self.assertNotIn('PackageManager.GET_SIGNING_CERTIFICATES',UPDATER)
        self.assertNotIn('PackageManager.GET_SIGNATURES',UPDATER)

    def test_resumable_download_and_plain_install_language(self):
        for needle in ('savedDownloadId(app,target)', 'rememberDownload(app,target,id)',
                       'downloadStatus(dm,id)', 'openDownloadedFile(id)',
                       'verifyArchive(app,staging,target);',
                       'removeObsoleteDownload(app,next)', 'report("ready"',
                       'report("installing"'):
            self.assertIn(needle,UPDATER,needle)
        self.assertIn('Обновление готово. Подтвердите установку в\\u00A0окне\\u00A0Android.',UPDATER)
        self.assertNotIn('APK проверена. Подтвердите установку',UPDATER)

    def test_progress_hidden_until_download_and_ready_install_button(self):
        self.assertIn('[data-update-panel] > .support-content > [data-update-progress][hidden]{display:none!important}',WEB)
        self.assertIn('progress.hidden=state!==',WEB)
        self.assertIn('Установить обновление',WEB)

    def test_javascript_syntax(self):
        match=re.search(r'(?m)^    private static final String UPDATE_JS = ("(?:\\.|[^"\\])*");$',WEB)
        self.assertIsNotNone(match)
        js=json.loads(match.group(1))
        result=subprocess.run(["node","--check","-"],input=js,text=True,capture_output=True,timeout=20)
        self.assertEqual(result.returncode,0,result.stderr)

    def test_global_android_tap_highlight_is_disabled(self):
        self.assertIn('*, *::before, *::after', WEB)
        self.assertIn('-webkit-tap-highlight-color: transparent !important;', WEB)

    def test_short_media_session_id_never_becomes_public_yandex_track_id(self):
        self.assertIn('private static boolean isPublicYandexTrackId(String value)', WEB)
        self.assertIn('value!=null&&value.matches("[1-9][0-9]{4,23}")', TRACK_LINK)
        self.assertIn('static String publicTrackIdFromUri(String raw)', TRACK_LINK)
        self.assertIn('publicTrackIdFromUri(mediaId)', SONG)
        self.assertIn('publicTrackIdFromUri(mediaUri)', SONG)
        self.assertIsNone(re.fullmatch(r'[1-9][0-9]{4,23}', '93'))
        self.assertIsNotNone(re.fullmatch(r'[1-9][0-9]{4,23}', '12345'))
        self.assertIn('state.publicTrackId()', WEB)
        self.assertNotIn('ExitCallsiteWitness.currentPublicTrackIdForSnapshot', WEB)
        self.assertIn('NativeCurrentSong.publicTrackIdForUi(state.publicTrackId())', NOTIFICATION)
        self.assertIn('String actionTrackId=exact;', NOTIFICATION)
        self.assertNotIn('catalogue.publisherForStatus(', NOTIFICATION.split('private void update(',1)[1])
        self.assertNotIn('state.publicTrackId(),catalogueId', NOTIFICATION)
        self.assertNotIn('currentPublicTrackIdForSnapshot', EXIT)
        self.assertIn('state.publicTrackId()', WEB)
        self.assertNotIn('return isPublicYandexTrackId(state.publisherTrackId)', WEB)
        self.assertNotIn('currentTrackFallbackId', PRESENCE)
        self.assertNotIn('NativeYandexTrackLink.trackId(song.id)', PRESENCE)
        self.assertNotIn('NativeYandexTrackLink.trackId(song.id)', WEB)
        self.assertIn('publicTrackIdForUi(String candidate)', SONG)
        self.assertIn('String uiActionPublicTrackId()', SONG)
        self.assertNotIn('uiActionPublicTrackIdForRevision', SONG)
        self.assertNotIn('recordUiActionCandidate(request)', SONG)
        self.assertNotIn('publicTrackIdForUi(State state', SONG)
        self.assertIn('String trackId=NativeYandexTrackLink.publicTrackId(input);', OWNER_CONTROL)
        self.assertIn('String trackId=NativeYandexTrackLink.publicTrackId(suppliedTrack);', OWNER_CONTROL)
        self.assertIn('NativeYandexTrackLink.publicTrackId(songState.publicTrackId())', OWNER_CONTROL)
        self.assertNotIn('NativeYandexTrackLink.trackId(song.id)', OWNER_CONTROL)
        self.assertNotIn('NativeYandexTrackLink.trackId(input)', OWNER_CONTROL)
        self.assertIn('if(!isPublicYandexTrackId(publisherTrackId))publisherTrackId=null;', WEB)
        self.assertIn('boolean exactSourceIdentity=isPublicYandexTrackId(sourcePublicId);', WEB)
        self.assertIn('statusForCurrentIdentity(presence,false)', WEB)
        action = WEB.split('private String publisherForAction',1)[1].split(
            'private boolean matchesPublisherForAction',1)[0]
        self.assertNotIn('windowPresence.publisherForStatus', action)
        self.assertIn('return isPublicYandexTrackId(exact)?exact:null;', WEB)

    def test_audio_boundary_is_untouched(self):
        for marker in ('NativeModeAudioCacheKeyScope','CelikoFileInfoResponsePatcher',
                       'NativeOwnerControlPlane','onTrackChanged','song_status'):
            self.assertNotIn(marker,UPDATER)

if __name__=="__main__":unittest.main()
