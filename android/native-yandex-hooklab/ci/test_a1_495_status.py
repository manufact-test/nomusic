#!/usr/bin/env python3
"""A1-495: background status does not own player, audio, or lifecycle services."""
import subprocess, unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
J="android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/"
GOLDEN="912db04859785b414d94b40e32ced8d468d28e3a"
OWNER="07544c3df993e0ed7f02bf7a690a422f62880fd7"
SIGNED_A1494="0593c5d8b1b8ccf75b15eed3e4de7087db2c07de"
def git(*args):
    return subprocess.check_output(["git",*args],cwd=ROOT,text=True).strip()
def source(path): return (ROOT/path).read_text(encoding="utf-8")
def old(path,rev=SIGNED_A1494):
    return subprocess.check_output(["git","show",f"{rev}:{path}"],cwd=ROOT).decode()
class A1495(unittest.TestCase):
    def test_scoped_java_and_golden_audio(self):
        changed=set(git("diff","--name-only",GOLDEN,"HEAD").splitlines())
        java={p for p in changed if p.startswith(J)}
        expected={J+n+".java" for n in (
            "NativeCelikomWebPanel","ExitCallsiteWitness",
            "NativeYandexTrackLink","NativeCelikomNotification",
            "NativeOwnerUpdateCenter")}
        self.assertEqual(java,expected)
        # These three are restored byte-for-byte to the owner-accepted 100.2 behavior.
        for name in ("NativeCurrentSong","NativeWindowSongPresence",
                     "NativeOwnerControlPlane"):
            self.assertEqual(source(J+name+".java"),
                             old(J+name+".java","8b5f42e511df79c76ae6a33ea94d54d17fd93b5b"))
        self.assertEqual(git("merge-base",GOLDEN,"HEAD"),GOLDEN)
        self.assertEqual(git("merge-base",OWNER,"HEAD"),OWNER)
        for filename in ("StageBAudioEvidence","NativeModeAudioCacheKeyScope"):
            self.assertEqual(source(J+filename+".java"),old(J+filename+".java"))
        song=source(J+"NativeCurrentSong.java")
        for marker in ("static long expectedPositionMs(","static boolean positionMatches(",
                       "static long preferredStopAction(","static long grantRevisionForCurrentSong("):
            self.assertIn(marker,song)
        before=old(J+"ExitCallsiteWitness.java")
        replacement="""                    autoStartOwnerIfSession(activity);
                    // Application-scoped STATUS-only observer survives closed C dialogs,
                    // audio pause and Activity stop/screen lock without a new service.
                    NativeCelikomBackgroundPresence.ensure(
                        activity.getApplicationContext(),ownerControl(activity),
                        CURRENT_CUSTOMER_SONG);
                    syncCustomerSongState();"""
        expected=before.replace("                    autoStartOwnerIfSession(activity);\n"
                                    "                    syncCustomerSongState();",replacement)
        expected=expected.replace(
            "    private final java.util.concurrent.atomic.AtomicInteger fckFileInfoRequestEvents =\n"
            "        new java.util.concurrent.atomic.AtomicInteger();",
            "    private final java.util.concurrent.atomic.AtomicInteger fckFileInfoRequestEvents =\n"
            "        new java.util.concurrent.atomic.AtomicInteger();\n"
            "    private final java.util.concurrent.atomic.AtomicInteger customerMediaUriIdentityEvents =\n"
            "        new java.util.concurrent.atomic.AtomicInteger();")
        expected=expected.replace(
            "        long duration=metadata.getLong(android.media.MediaMetadata.METADATA_KEY_DURATION);\n"
            "        return NativeCurrentSong.Metadata.from(mediaId,mediaUri,duration,title,artist,album);",
            """        long duration=metadata.getLong(android.media.MediaMetadata.METADATA_KEY_DURATION);
        NativeCurrentSong.Metadata parsed=NativeCurrentSong.Metadata.from(
            mediaId,mediaUri,duration,title,artist,album);
        if(customerMediaUriIdentityEvents.getAndIncrement()<32) {
            String mediaIdTrack=NativeYandexTrackLink.trackId(mediaId);
            String mediaIdPublic=NativeYandexTrackLink.publicTrackIdFromUri(mediaId);
            String mediaUriPublic=NativeYandexTrackLink.publicTrackIdFromUri(mediaUri);
            String identity;
            if(mediaUriPublic!=null&&mediaIdPublic==null&&mediaIdTrack!=null)
                identity="NUMERIC_MEDIA_ID_WITH_PUBLIC_URI";
            else if(mediaUriPublic!=null&&mediaIdPublic!=null)
                identity=mediaUriPublic.equals(mediaIdPublic)
                    ?"PUBLIC_IDS_MATCH":"PUBLIC_IDS_CONFLICT";
            else if(mediaUriPublic!=null)identity="MEDIA_URI_PUBLIC_ID";
            else if(mediaIdPublic!=null)identity="MEDIA_ID_PUBLIC_ID";
            else if(mediaIdTrack!=null)identity="NUMERIC_MEDIA_ID_ONLY";
            else identity=mediaUri==null||mediaUri.isEmpty()
                ?"MEDIA_URI_ABSENT":"MEDIA_URI_NO_PUBLIC_ID";
            emit("CUSTOMER_CURRENT_SONG","MEDIA_URI_IDENTITY",identity);
        }
        return parsed;""")
        self.assertEqual(source(J+"ExitCallsiteWitness.java"),expected)
    def test_universal_copy_and_stable_window(self):
        panel=source(J+"NativeCelikomWebPanel.java")
        self.assertIn("Аккаунт подключён. Нажмите «Старт», чтобы включить CELIKOM.",panel)
        self.assertNotIn("и начать пробный период.",panel)
        self.assertIn("background.addListener(statusListener)",panel)
        self.assertIn("background.removeListener(statusListener)",panel)
        self.assertIn("windowPresence=background.presence()",panel)
        self.assertNotIn("windowPresence.close();",panel)
        for marker in ('"WINDOW_STATUS_PAYLOAD"','"canSuggest",canSuggest',
                       '"canUpload",canUpload','case "start":','case "stop":'):
            self.assertIn(marker,panel)
    def test_status_background_is_read_only(self):
        bg=source(J+"NativeCelikomBackgroundPresence.java")
        for marker in ("song.addObserver(next.observer)","main.post(()->{",
                       "windowPresence.observe(", "sessionScope(appContext,control)",
                       "NativeWindowSongPresence.resolveMetadata(", "BACKGROUND_STATUS_OBSERVER",
                       "current.ownerEpoch!=control.ownerEpoch()",
                       "windowPresence.close()","listeners.clear()"):
            self.assertIn(marker,bg)
        for bad in ("startForeground(", "startService(", "WakeLock",
                    "AudioTrack", "FileInfoResponsePatcher", "grantForFileInfoResponse",
                    "setPlaybackStatus(", "setOwnerEpoch("):
            self.assertNotIn(bad,bg)
        pres=source(J+"NativeWindowSongPresence.java")
        self.assertIn("VERIFIED_STATUS_TTL_MS=600_000L",pres)
        self.assertNotIn('+":"+revision+keyPart(title)',pres)
        self.assertIn("currentTrackFallbackId",pres)
        self.assertIn("currentTrackFallback=NativeYandexTrackLink.trackId(songId)",pres)
        self.assertIn("if(currentTrackFallback!=null)query(request,currentTrackFallback);",pres)
        self.assertIn('"not_indexed".equalsIgnoreCase(error)',pres)
        self.assertIn('view=new View("checking",true,"")',pres)
    def test_version(self):
        s=source("android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py")
        self.assertIn('(A1_495_BRANCH, 24025620),',s)
if __name__=="__main__":unittest.main()
