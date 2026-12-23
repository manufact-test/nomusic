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

def without_a1_509_candidate_diagnostics(text):
    """Remove only the explicitly marked read-only A1-509 instrumentation before the A1-495 golden comparison."""
    def replace_once(value,before,after="",label="A1-509 block"):
        count=value.count(before)
        if count!=1:
            raise AssertionError(f"{label}: expected one exact block, found {count}")
        return value.replace(before,after,1)

    start=text.index("    // A1-509: bounded owner-only diagnostics")
    end_marker="    private static final int MAX_PUBLIC_TRACK_ID_DIAGNOSTIC_EVENTS = 384;\n"
    end=text.index(end_marker,start)+len(end_marker)
    text=text[:start]+text[end:]

    start=text.index("    /**\n     * A1-509 owner-only candidate journal.")
    end=text.index("    private NativeCurrentSong.Metadata currentSongMetadata(Object candidate) {",start)
    text=text[:start].rstrip(chr(10))+chr(10)*2+text[end:]

    text=replace_once(text,
"""        emitPublicTrackIdCandidate("MEDIASESSION_MEDIA_ID","METADATA_KEY_MEDIA_ID",
            mediaId,"MEDIASESSION_SET_METADATA",title,artist,album,null);
        emitPublicTrackIdCandidate("MEDIASESSION_MEDIA_URI","METADATA_KEY_MEDIA_URI",
            mediaUri,"MEDIASESSION_SET_METADATA",title,artist,album,null);
""",label="MediaSession candidate calls")

    text=replace_once(text,
"""        if(active!=null && captureCurrentSourceJoinForMediaItem(active)!=null) {
            emitCurrentMediaItemPublicTrackIdCandidates(active);
            return active;
        }""",
"""        if(active!=null && captureCurrentSourceJoinForMediaItem(active)!=null)
            return active;""",label="active MediaItem candidate call")
    text=replace_once(text,
"""        emitCurrentMediaItemPublicTrackIdCandidates(frame);
""",label="retained MediaItem candidate call")

    text=replace_once(text,
"""                            NativeCurrentSong.Snapshot fileInfoObservedSong=
                                CURRENT_CUSTOMER_SONG.snapshot();
""",label="FileInfo context capture")
    text=replace_once(text,
"""                                        Object issuerTrackId=values[known.trackArgumentIndex];
                                        emitPublicTrackIdCandidate("FILEINFO_API_ARGUMENT","trackId",
                                            issuerTrackId,known.originalFileInfoApi
                                                ?"ORIGINAL_FILEINFO_API":"OTHER_ISSUER_API",
                                            null,null,null,fileInfoObservedSong);
                                        STAGE_B_AUDIO.onPublisherAnnotatedTrackId(issuerTrackId);""",
"""                                        STAGE_B_AUDIO.onPublisherAnnotatedTrackId(
                                            values[known.trackArgumentIndex]);""",
label="FileInfo argument candidate call")
    text=replace_once(text,"Object signedTrackId=issuerTrackId;",
        "Object signedTrackId=values[known.trackArgumentIndex];",
        "FileInfo argument variable")

    text=replace_once(text,
"""        emitPublicTrackIdCandidate("FILEINFO_RESPONSE_URL","trackId",trackId,
            recent?"REQUEST_TRACK_MATCH":"REQUEST_TRACK_UNSEEN",
            null,null,null,CURRENT_CUSTOMER_SONG.snapshot());
""",label="FileInfo response candidate call")
    text=replace_once(text,
"""        emitPublicTrackIdCandidate("FILEINFO_STRICT_CURRENT_JOIN","trackId",
            request.publisherTrackId,"STRICT_JOIN_MATCH",null,null,null,current);
""",label="FileInfo strict join candidate call")

    text=replace_once(text,
"""            NATIVE_RENDERER_EVIDENCE.setExactPublisherTrackIdEvidence(
                (wrapper,track,albumOrBetaToken)->{
                    String candidate=STAGE_B_AUDIO.exactPublisherTrackIdForCreatorOrBeta(
                        wrapper,track,albumOrBetaToken);
                    emitPublicTrackIdCandidate("ORIGINAL_TRACK_SOURCE_CREATOR_ID","trackId",
                        candidate,candidate==null?"NO_EXACT_ID":"EXACT_CREATOR_ID",
                        null,null,null,null);
                    return candidate;
                });""",
"""            NATIVE_RENDERER_EVIDENCE.setExactPublisherTrackIdEvidence(
                STAGE_B_AUDIO::exactPublisherTrackIdForCreatorOrBeta);""",
label="original creator candidate wrapper")

    text=replace_once(text,
"""                        NativeCurrentSong.Snapshot constructorObservedSong=creatorScope
                            ?CURRENT_CUSTOMER_SONG.snapshot():null;
                        Object originalConstructorKey=chain.getArg(0);
                        try {
                            Object result=chain.proceed();
                            try { STAGE_B_AUDIO.onNativeTrackWrapperCreated(
                                chain.getThisObject(),originalConstructorKey); }
                            catch (Throwable ignored) { }
                            if(creatorScope)
                                emitPublicTrackIdCandidate("TCA_CREATOR_CONSTRUCTOR_KEY",
                                    "constructor.String",originalConstructorKey,
                                    "EXACT_TCA_CREATOR_SCOPE",null,null,null,
                                    constructorObservedSong);
                            return result;
                        } finally {""",
"""                        try {
                            Object result=chain.proceed();
                            try { STAGE_B_AUDIO.onNativeTrackWrapperCreated(
                                chain.getThisObject(),chain.getArg(0)); }
                            catch (Throwable ignored) { }
                            return result;
                        } finally {""",
label="TCA constructor candidate call")
    return text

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
        actual=source(J+"ExitCallsiteWitness.java")
        self.assertIn('PUBLIC_TRACK_ID_DIAGNOSTIC_BUILD',actual)
        self.assertIn('event=A1_PUBLIC_TRACK_ID_CANDIDATE',actual)
        self.assertEqual(without_a1_509_candidate_diagnostics(actual),expected)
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
