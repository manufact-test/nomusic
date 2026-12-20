from __future__ import annotations

import unittest
from pathlib import Path

BASE = Path(__file__).resolve().parents[1]
APP = BASE / "exit-callsite-witness-module" / "app" / "src" / "main" / "java" / "pro" / "celikom" / "a1exitwitness"
EXIT = (APP / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
PANEL = (APP / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
SONG = (APP / "NativeCurrentSong.java").read_text(encoding="utf-8")
PACKER = (BASE / "ci" / "owner_2025_lspatch2_namespaced_clone_arm13.py").read_text(encoding="utf-8")
SYNC_HELPER = (BASE / "ci" / "a1_passport_sync_exact.py").read_text(encoding="utf-8")
OWNER_WORKFLOW = (BASE.parents[1] / ".github" / "workflows" / "android-a1-388-owner-build-only.yml").read_text(encoding="utf-8")
OWNER = (APP / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
STANDARD_WORKFLOW = (BASE.parents[1] / ".github" / "workflows" / "android-a1-metrica-init-state-observer-arm13.yml").read_text(encoding="utf-8")


class A1396UpperLevelSongIdentityPromoPassportTests(unittest.TestCase):
    @staticmethod
    def between(source: str, start: str, end: str) -> str:
        return source.split(start, 1)[1].split(end, 1)[0]

    def test_publisher_id_continuity_disambiguates_current_and_next_song(self):
        current_claim = self.between(SONG, "synchronized Request claimForCurrentMetadata",
                                     "synchronized Request claimForNextMetadata")
        next_claim = self.between(SONG, "synchronized Request claimForNextMetadata",
                                  "synchronized boolean markBound")
        binding = self.between(
            EXIT,
            "private boolean bindPendingFileInfoRequestTrackId(\n            NativeCurrentSong.Snapshot current,Object session,String previousPublisherTrackId,\n            long triggeringRequestSequence",
            "private void discardPendingFileInfoRequestsForMediaSession(",
        )
        publish = self.between(EXIT, "private void publishCurrentCustomerMediaSession(",
                               "private void selectLatestActiveCustomerMediaSession(")
        self.assertIn("currentPublisherTrackId.equals(request.publisherTrackId)", current_claim)
        self.assertIn("request.publisherTrackId.equals(previousPublisherTrackId)", next_claim)
        self.assertIn("currentPublisherTrackId!=null", next_claim)
        self.assertIn("request.metadataSequence+1L!=metadataSequence", next_claim)
        self.assertIn("request.callbackSequence<=request.metadataCallbackSequence", next_claim)
        self.assertIn("request.callbackSequence>=currentCallbackSequence", next_claim)
        self.assertIn("request.metadataCallbackSequence>=currentMetadataCallbackSequence", next_claim)
        self.assertIn("request.pending=false;request.boundRevision=-1L;continue;", current_claim)
        self.assertIn("request.ownerEpoch!=ownerEpoch", SONG)
        self.assertIn("REQUEST_TTL_MS", SONG)
        self.assertIn("candidates.size()!=1", SONG)
        self.assertIn("claimForCurrentMetadata(", binding)
        self.assertNotIn("claimForNextMetadata(", binding)
        self.assertIn("joinPublisherFileInfoRequest", binding)
        self.assertLess(binding.index("joinPublisherFileInfoRequest"),
                        binding.index("setPublisherTrackId"))
        self.assertGreater(binding.rindex("joinPublisherFileInfoRequest"),
                           binding.index("setPublisherTrackId"))
        self.assertIn("restorePending", binding)
        self.assertIn("clearPublisherTrackIdIfExact", binding)
        self.assertIn("publisherTrackIdForRevision(", binding)
        self.assertIn("CURRENT_CUSTOMER_SONG.snapshot()==current", binding)
        self.assertIn("markBound(", binding)
        self.assertIn("previousPublisherTrackId=previousSession==session", publish)
        self.assertIn("bindPendingFileInfoRequestTrackId(after,session,previousPublisherTrackId)", publish)
        self.assertNotIn("publisherTrackId.equals(current.id)", binding)
        self.assertNotIn("publisherTrackId.equals(selectedMetadata.id)", binding)

        # The real FileInfo grant prefetch is independent from revision binding:
        # it still warms the exact publisher ID and keeps the response path intact.
        self.assertIn("prefetchOwner.warmFileInfoGrantFromPublisherTrackId(", EXIT)
        self.assertNotIn("recentFileInfoRequests.hasRecent(digest,", EXIT)
        self.assertIn("fileInfoRequestForResponse(response)", EXIT)
        prefetch = self.between(OWNER, "void warmFileInfoGrantFromPublisherTrackId(",
                                "NativeGrantContract.Grant grantForFileInfoResponse(")
        self.assertIn("fileInfoGrantCache.acquire(", prefetch)
        self.assertIn("fileInfoNetwork.execute(", prefetch)
        self.assertIn("acceptedRequestRevision", prefetch)

    def test_set_active_refreshes_baseline_but_playback_state_only_changes_priority(self):
        active_hook = self.between(EXIT, "if(!customerActiveHookReady)", "customerActiveHookReady=true;")
        playback_hook = self.between(EXIT, "if(!customerPlaybackStateHookReady)", "customerPlaybackStateHookReady=true;")
        self.assertIn("boolean wasActive=customerActiveMediaSessions.containsKey(session)", active_hook)
        self.assertIn("customerSessionMetadata.containsKey(session)", active_hook)
        self.assertIn("customerSessionMetadataCallbackSequences.put(session,activeSequence)", active_hook)
        self.assertIn("customerActiveMediaSessions.put(", playback_hook)
        self.assertIn("Playback-state callbacks update selection priority only", playback_hook)
        self.assertNotIn("customerSessionMetadataCallbackSequences.put", playback_hook)

    def test_access_caption_cache_is_display_only_and_applied_before_refresh(self):
        for field in ("private static final Object ACCESS_CACHE_LOCK",
                      "private static String cachedAccessJson",
                      "private static long cachedAccessOwnerEpoch"):
            self.assertIn(field, PANEL)
        cache_methods = self.between(PANEL, "private static void clearCachedAccess()",
                                     "private void snapshot(Runnable afterInitial)")
        for field in ("cachedAccessOwnerEpoch", "control.ownerEpoch()", "sendCachedAccess",
                      "rememberAccess", "allowed", "source", "valid_until", "reason"):
            self.assertIn(field, cache_methods)
        self.assertNotIn("password", cache_methods.lower())
        self.assertNotIn("token", cache_methods.lower())
        snapshot = self.between(PANEL, "private void snapshot(Runnable afterInitial)",
                                "\n    private void ")
        self.assertLess(snapshot.index("sendCachedAccess("), snapshot.index('customerGet("auth/me"'))
        self.assertEqual(snapshot.count('customerGet("auth/me"'), 1)
        self.assertEqual(snapshot.count('customerGet("entitlement"'), 1)
        self.assertIn("rememberAccess(data,ownerEpoch)", snapshot)
        self.assertIn("clearCachedAccess()", snapshot)
        self.assertIn("control.diagnosticAccessAllowedForAccount(data)", snapshot)
        self.assertIn("data-access-status", PANEL)
        self.assertIn("&#160;", PANEL)
        self.assertIn("Сохранить диагностику", PANEL)
        mobile_css = PANEL.split("private static final String MOBILE_CSS =", 1)[1].split(
            "private static final String NATIVE_JS =", 1
        )[0]
        self.assertIn(".access-status{height:31px", mobile_css)
        self.assertIn(".diagnostics-slot{height:24px", mobile_css)

    def test_passport_packaging_keeps_sync_authority_separate_from_account_type(self):
        sync_rewrite = self.between(SYNC_HELPER, "def rewrite_exact_sync_authority",
                                    "def rewrite_exact_owned_account_type")
        account_rewrite = self.between(SYNC_HELPER, "def rewrite_exact_owned_account_type",
                                       "def _rewrite_exact_string")
        self.assertIn("com.yandex.passport.sync.", sync_rewrite)
        self.assertIn("com.yandex.passport", account_rewrite)
        self.assertIn('name.endswith(".core.sync.SyncProvider")', PACKER)
        sync_manifest_branch = PACKER.split('name.endswith(".core.sync.SyncProvider")', 1)[1].split("continue", 1)[0]
        self.assertIn('if not auth.startswith("@")', sync_manifest_branch)
        self.assertIn("passport_sync_provider_resource_reference_required", sync_manifest_branch.lower())
        self.assertIn("CELIKOM_A1_PASSPORT_SYNC_TRIAL: '1'", OWNER_WORKFLOW)
        self.assertIn("CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL: '0'", OWNER_WORKFLOW)
        self.assertIn("CELIKOM_A1_RESOURCE_NAMESPACE_TRIAL: '1'", OWNER_WORKFLOW)
        self.assertNotIn("CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL: '1'", OWNER_WORKFLOW)

    def test_owner_and_standard_ci_include_a1_404_without_audio_runtime_gate(self):
        self.assertIn("test_a1_396_upper_level_song_identity_promo_passport.py", OWNER_WORKFLOW)
        self.assertIn("test_a1_397_song_identity_correlation.py", OWNER_WORKFLOW)
        self.assertIn("NativeCurrentSongTest.java", OWNER_WORKFLOW)
        self.assertIn("test_a1_397_song_identity_correlation.py", STANDARD_WORKFLOW)
        self.assertIn("NativeCurrentSongTest.java", STANDARD_WORKFLOW)
        self.assertIn("test_a1_393_presence_state_ui_stability.py", STANDARD_WORKFLOW)
        self.assertIn("build-only-a1-388", STANDARD_WORKFLOW)
        self.assertIn("CELIKOM_A1_BUILD_OUTPUT_VERSION: '404'", OWNER_WORKFLOW)
        self.assertIn("24025542", OWNER_WORKFLOW)
        self.assertIn("048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf", OWNER_WORKFLOW)
        self.assertIn("pro.celikom.yandex.nativeclonelab", OWNER_WORKFLOW)
        self.assertIn("UPDATE_EXISTING", OWNER_WORKFLOW)
        self.assertIn("--draft", OWNER_WORKFLOW)
        self.assertIn("[build-only-a1-404]", OWNER_WORKFLOW)
        self.assertIn("CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk", OWNER_WORKFLOW)
        self.assertIn("A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt", OWNER_WORKFLOW)
        self.assertNotIn("CELIKOM_A1_BUILD_OUTPUT_VERSION: '395'", OWNER_WORKFLOW)


if __name__ == "__main__":
    unittest.main()
