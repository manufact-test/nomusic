from __future__ import annotations

import shutil
import subprocess
import unittest
from pathlib import Path

BASE = Path(__file__).resolve().parents[1]
APP = BASE / "exit-callsite-witness-module" / "app" / "src" / "main" / "java" / "pro" / "celikom" / "a1exitwitness"
EXIT = (APP / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
OWNER = (APP / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
SONG = (APP / "NativeCurrentSong.java").read_text(encoding="utf-8")
JAVA_TEST = (BASE / "tests" / "src" / "pro" / "celikom" / "a1exitwitness" / "NativeCurrentSongTest.java").read_text(encoding="utf-8")
PANEL = (APP / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
NOTIFICATION = (APP / "NativeCelikomNotification.java").read_text(encoding="utf-8")


class A1397SongIdentityCorrelationTests(unittest.TestCase):
    @staticmethod
    def between(source: str, start: str, end: str) -> str:
        return source.split(start, 1)[1].split(end, 1)[0]

    def test_publisher_id_continuity_prevents_cross_song_rebinding(self):
        correlation = self.between(
            SONG,
            "static final class PublisherFileInfoRevisionCorrelation",
            "static final class Snapshot",
        )
        current_claim = self.between(
            correlation,
            "synchronized Request claimForCurrentMetadata",
            "synchronized Request claimForNextMetadata",
        )
        next_claim = self.between(
            correlation,
            "synchronized Request claimForNextMetadata",
            "synchronized boolean markBound",
        )
        binding = self.between(
            EXIT,
            "private boolean bindPendingFileInfoRequestTrackId(\n            NativeCurrentSong.Snapshot current,Object session,String previousPublisherTrackId,\n            long triggeringRequestSequence",
            "private void discardPendingFileInfoRequestsForMediaSession(",
        )
        publish = self.between(
            EXIT,
            "private void publishCurrentCustomerMediaSession(",
            "private void selectLatestActiveCustomerMediaSession(",
        )
        self.assertIn("currentPublisherTrackId.equals(request.publisherTrackId)", current_claim)
        self.assertIn("request.publisherTrackId.equals(previousPublisherTrackId)", next_claim)
        self.assertIn("if(!request.prefetchProven)continue;", next_claim)
        self.assertIn("if(request.prefetchProven)continue;", current_claim)
        self.assertIn("currentPublisherTrackId!=null", next_claim)
        self.assertIn("request.metadataSequence+1L!=metadataSequence", next_claim)
        self.assertIn("request.callbackSequence<=request.metadataCallbackSequence", next_claim)
        self.assertIn("request.callbackSequence>=currentCallbackSequence", next_claim)
        self.assertIn("request.metadataCallbackSequence>=currentMetadataCallbackSequence", next_claim)
        self.assertIn("request.metadataCallbackSequence==currentMetadataCallbackSequence", current_claim)
        self.assertNotIn("request.callbackSequence==request.metadataCallbackSequence", current_claim)
        self.assertIn("request.pending=false;request.boundRevision=-1L;continue;", current_claim)
        self.assertIn("claimForCurrentMetadata(", binding)
        self.assertNotIn("claimForNextMetadata(", binding)
        self.assertIn("joinPublisherFileInfoRequest", binding)
        self.assertLess(binding.index("joinPublisherFileInfoRequest"),
                        binding.index("setPublisherTrackId"))
        self.assertGreater(binding.rindex("joinPublisherFileInfoRequest"),
                           binding.index("setPublisherTrackId"))
        self.assertIn("publisherTrackIdForRevision(", binding)
        self.assertIn("restorePending", binding)
        self.assertIn("clearPublisherTrackIdIfExact", binding)
        self.assertIn("markBound(", binding)
        self.assertIn("CURRENT_CUSTOMER_SONG.snapshot()==current", binding)
        self.assertIn("previousPublisherTrackId=previousSession==session", publish)
        self.assertIn("bindPendingFileInfoRequestTrackId(after,session,previousPublisherTrackId)", publish)
        self.assertNotIn("publisherTrackId.equals(current.id)", binding)
        self.assertNotIn("publisherTrackId.equals(selectedMetadata.id)", binding)

    def test_file_info_prefetch_and_response_recognition_remain_independent(self):
        self.assertRegex(EXIT, r"recentFileInfoRequests\.record(?:AndGet)?\(")
        self.assertIn("requestMetadataSequence", EXIT)
        self.assertIn("requestCallbackSequence", EXIT)
        self.assertIn("requestMetadataCallbackSequence", EXIT)
        production_request = self.between(
            EXIT,
            "rememberFileInfoRequestTrackId(Object value)",
            "private PublisherFileInfoRevisionJoin.Context",
        )
        record_call = "recentFileInfoRequests.recordAndGet("
        self.assertIn(record_call, production_request)
        record_arguments = production_request.split(record_call, 1)[1].split(");", 1)[0]
        self.assertIn("requestMetadataCallbackSequence", record_arguments)
        self.assertIn("false", record_arguments)
        self.assertNotIn("true", record_arguments)
        self.assertIn("prefetchOwner.warmFileInfoGrantFromPublisherTrackId(", EXIT)
        self.assertNotIn("recentFileInfoRequests.hasRecent(digest,", EXIT)
        self.assertNotIn("hasRecentFileInfoRequestTrackId(trackId)", EXIT)
        self.assertIn("hasRecentPlaybackFileInfoRequestTrackId(trackId)", EXIT)
        self.assertIn("playbackFileInfoRequestTrackIds.put(digest,", EXIT)
        self.assertIn("if (!eligible || body == null)", EXIT)
        self.assertNotIn("if (!eligible || body == null || !joined)", EXIT)
        self.assertIn("fileInfoRequestForResponse(response)", EXIT)
        self.assertIn("trackId.equals(exactRequest.publisherTrackId)", EXIT)

        prefetch = self.between(
            OWNER,
            "void warmFileInfoGrantFromPublisherTrackId(",
            "NativeGrantContract.Grant grantForFileInfoResponse(",
        )
        self.assertIn("fileInfoGrantCache.acquire(", prefetch)
        self.assertIn("fileInfoNetwork.execute(", prefetch)
        self.assertIn("acceptedRequestRevision", prefetch)
        self.assertIn("if(acceptedRevision>=0L)", prefetch)
        self.assertIn("fileInfoGrantRevisions.put(originalTrackId,acceptedRevision)", prefetch)

    def test_ui_consumes_durable_publisher_identity_from_one_immutable_state(self):
        owner_lookup = self.between(
            OWNER,
            "String currentPublisherTrackIdForRevision(",
            "boolean hasFreshFileInfoGrant(",
        )
        self.assertIn("customerPublisherTrackIdForRevision(", owner_lookup)
        self.assertIn("ownerEpoch!=epoch.get()", owner_lookup)
        self.assertNotIn("fileInfoRequestRevision.forPublisherTrackId", owner_lookup)

        state_gate = self.between(
            SONG,
            "static final class State",
            "private final CopyOnWriteArrayList<Observer> observers",
        )
        self.assertIn("publisherTrackId!=null", state_gate)
        self.assertIn("revision==song.revision", state_gate)
        self.assertIn("publisherTrackIdOwnerEpoch==ownerEpoch", state_gate)
        self.assertIn("return hasPublisherIdentity()&&song.canSuggest()", state_gate)

        publish = self.between(
            PANEL,
            "private void publishSongState(NativeCurrentSong.State state,Runnable after)",
            "private void snapshot()",
        )
        self.assertIn("publisherTrackIdForState(state)", publish)
        self.assertNotIn("control.currentPublisherTrackIdForRevision", publish)
        self.assertIn("latest.stateSequence!=state.stateSequence", publish)
        for field in [
            "publisherTrackIdForState(state)",
            "state.publisherTrackIdOwnerEpoch",
            "state.revision",
            "state.ownerEpoch",
            "state.stateSequence",
            "windowPresence.observe",
            "displayedStatus",
            "presence.refreshing",
            "canSuggestWindow",
            "canUpload=canSuggest",
            "song=state.song",
            "song.title",
            "song.artist",
        ]:
            self.assertIn(field, publish)
        self.assertIn("state.publicTrackId()", PANEL)
        self.assertIn("String uiActionPublicTrackId() { return publicTrackId(); }", SONG)
        self.assertIn("publisherTrackIdOwnerEpoch==ownerEpoch", SONG)
        self.assertIn("songState.addObserver(songObserver)", PANEL)
        self.assertIn("songState.removeObserver(songObserver)", PANEL)
        self.assertIn('"versionStatusRefreshing",refreshing', publish)
        self.assertIn("matchesCurrentSnapshotAndOwnerEpochLocked(pinned,ownerEpoch)", SONG)
        self.assertIn("publishSongState(songState.state()", PANEL)
        self.assertIn("incomingOwnerEpoch<currentOwnerEpoch", PANEL)
        self.assertIn("incomingSequence<currentSequence", PANEL)
        self.assertIn("suggestButton.hidden=false", PANEL)
        self.assertIn("uploadButton.hidden=false", PANEL)
        self.assertIn("suggestButton.disabled=!canOpenSuggest", PANEL)
        self.assertIn("uploadButton.disabled=!canOpenUpload", PANEL)
        self.assertIn("const displayedTrackId=hasTrack?", PANEL)
        self.assertNotIn("&&hasPublisherIdentity", PANEL)
        self.assertIn("ambiguous-b-unproven", JAVA_TEST)
        self.assertIn("bound-request-expiry", JAVA_TEST)
        self.assertIn("reopened WebPanel immediately receives current B", JAVA_TEST)
        self.assertIn("My Wave -> our song invalidates", JAVA_TEST)
        self.assertIn("our song -> My Wave invalidates", JAVA_TEST)
        self.assertIn("fresh process starts without cached Publisher Track ID", JAVA_TEST)

    def test_regression_covers_current_a_after_playback_true_prefetch_b_and_long_switch_series(self):
        self.assertIn("postPlaybackCurrent", JAVA_TEST)
        self.assertIn("digest-current-a-after-playback", JAVA_TEST)
        self.assertIn("digest-prefetch-b", JAVA_TEST)
        self.assertIn("current-a-after-playback", JAVA_TEST)
        self.assertIn("A's bound Publisher Track ID cannot be rebound to B", JAVA_TEST)
        self.assertIn("true-prefetch-b-after-playback", JAVA_TEST)
        self.assertIn("explicitly proven B prefetch binds only to B", JAVA_TEST)
        self.assertIn("request.prefetchProven", SONG)
        self.assertIn("unknownPreviousId", JAVA_TEST)
        self.assertIn("hasRecent(", JAVA_TEST)
        self.assertIn("A-B-A transitions", JAVA_TEST)
        self.assertIn("claimForNextMetadata", JAVA_TEST)
        self.assertIn("i<12", JAVA_TEST)
        self.assertIn("currentPublisherTrackId.equals(request.publisherTrackId)", SONG)
        self.assertIn("request.publisherTrackId.equals(previousPublisherTrackId)", SONG)



    def test_android13_lifecycle_never_auto_requests_notification_permission(self):
        resume = self.between(
            EXIT,
            "@Override public void onActivityResumed(Activity activity)",
            "@Override public void onActivityPaused(Activity activity)",
        )
        self.assertIn("customerNotification.refreshIfPermissionGranted();", resume)
        self.assertIn("customerNotification.refresh();", resume)
        self.assertNotIn("requestPermissions(", resume)
        self.assertNotIn("ensurePermission(", resume)
        self.assertIn("void refreshIfPermissionGranted()", NOTIFICATION)
        self.assertNotIn("requestPermissions(", NOTIFICATION)
        self.assertNotIn("permissionPromptRequested", NOTIFICATION)

    def test_android13_notification_fails_closed_without_a_granted_permission(self):
        entry = self.between(
            NOTIFICATION,
            "void refreshIfPermissionGranted()",
            "void refresh()",
        )
        gate = self.between(
            NOTIFICATION,
            "private boolean permissionGranted()",
            "@Override public void onChanged",
        )
        self.assertIn("Build.VERSION.SDK_INT>=33", entry)
        self.assertIn("checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)", entry)
        self.assertIn("!=PackageManager.PERMISSION_GRANTED)return;", entry)
        self.assertIn("checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)", gate)
        self.assertIn("==PackageManager.PERMISSION_GRANTED", gate)
        self.assertIn("manager.areNotificationsEnabled()", gate)
        self.assertIn("Notification.CATEGORY_STATUS", NOTIFICATION)
        self.assertIn(".setOngoing(false)", NOTIFICATION)
        self.assertNotIn("new MediaSession(", NOTIFICATION)

    def test_embedded_webpanel_native_js_keeps_current_song_and_ctas_atomic(self):
        node = shutil.which("node")
        self.assertIsNotNone(node, "Node.js is required for the embedded WebPanel behavior test")
        script = BASE / "exit-callsite-witness-module" / "tests" / "webpanel-current-song.test.mjs"
        self.assertTrue(script.is_file(), f"missing WebPanel behavior test: {script}")
        result = subprocess.run(
            [node, str(script)],
            cwd=BASE,
            capture_output=True,
            text=True,
            timeout=30,
            check=False,
        )
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)

if __name__ == "__main__":
    unittest.main()
