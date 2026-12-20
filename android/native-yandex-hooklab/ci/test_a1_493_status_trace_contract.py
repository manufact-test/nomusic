from __future__ import annotations

# A1-492 extends the existing status/trace baseline with intentional capacity and concurrency changes.
# 24025562 unified status checkpoint: preserve owner-accepted 24025560 audio; observe My Wave and Хлоп-Хлоп in one test; MediaSession IDs remain UI pins.
# Owner build-only trigger; this comment does not change runtime code.
import re
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[3]
JAVA = ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
EXIT = (JAVA / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
OWNER = (JAVA / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
PANEL = (JAVA / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
TRACE = (JAVA / "NativeCurrentSongStatusTrace.java").read_text(encoding="utf-8")
BUFFER = (JAVA / "DiagnosticSessionBuffer.java").read_text(encoding="utf-8")
CURRENT = (JAVA / "NativeCurrentSong.java").read_text(encoding="utf-8")
STAGEB = (JAVA / "StageBAudioEvidence.java").read_text(encoding="utf-8")
JOIN = (JAVA / "PublisherFileInfoRevisionJoin.java").read_text(encoding="utf-8")
PACKER = (ROOT / "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text(encoding="utf-8")
HELPER = (ROOT / "android/native-yandex-hooklab/ci/owner_phone_diagnostic_artifact.py").read_text(encoding="utf-8")
WORKFLOW = (ROOT / ".github/workflows/android-a1-405-owner-build-only.yml").read_text(encoding="utf-8")


class A1492StatusTraceContractTests(unittest.TestCase):
    def test_process_salted_digest_and_enum_only_trace_format(self):
        self.assertIn("new SecureRandom()", TRACE)
        self.assertIn('MessageDigest.getInstance("SHA-256")', TRACE)
        self.assertIn("session_digest=", TRACE)
        self.assertIn("media_digest=", TRACE)
        self.assertIn("publisher_digest=", TRACE)
        self.assertIn("MAX_EVENT_CHARS = 512", TRACE)
        formatter = TRACE[TRACE.index("String format("):TRACE.index("private static String safeCode")]
        for forbidden in ("title=", "artist=", "email=", "token=", "response_body=", "url="):
            self.assertNotIn(forbidden, formatter)
        self.assertIn("appendLocalDiagnosticEvent(line)", EXIT)
        self.assertIn("SystemClock.elapsedRealtime()", EXIT)

    def test_missing_publisher_identity_is_neutral_not_api_failure(self):
        self.assertIn("!hasPublisherIdentity()", CURRENT)
        self.assertIn("Определяем песню для проверки версии CELIKOM", CURRENT)
        self.assertIn("hasPublisherIdentity()&&song.canSuggest()", CURRENT)
        self.assertIn("return canSuggest()&&song.canUpload();", CURRENT)
        version_label = CURRENT[CURRENT.index("String versionLabel()"):CURRENT.index("\n        }\n    }", CURRENT.index("String versionLabel()"))]
        self.assertLess(version_label.index("if(!hasPublisherIdentity())"),
                        version_label.index("if(versionStatusRefreshing)"))

    def test_semantic_trace_dedup_is_bounded_and_revision_scoped(self):
        self.assertIn("MAX_DEDUPLICATED_EVENT_KEYS = 256", TRACE)
        self.assertIn("boolean shouldEmit(Context context", TRACE)
        self.assertIn("MEDIASESSION_SNAPSHOT", TRACE)
        self.assertIn("FILEINFO_BIND", TRACE)
        self.assertIn("NO_EXACT_PUBLISHER_TRACK_ID", TRACE)
        self.assertIn("shouldEmit(context, stage, outcome, reason)", EXIT)
        self.assertIn("SESSION_CAP_BYTES = 512 * 1024", BUFFER)

    def test_existing_exact_identity_and_prefetch_guards_remain(self):
        self.assertIn("if(!request.prefetchProven)continue;", CURRENT)
        self.assertIn("claimForNextMetadata", CURRENT)
        self.assertNotIn("claimForNextMetadata", EXIT)
        self.assertIn("claimForCurrentMetadata", EXIT)
        self.assertIn("recordAndGet", EXIT)
        self.assertIn("id,false,capturedAtMs", EXIT)
        self.assertIn("PREFETCH_UNPROVEN", EXIT)
        self.assertIn("restorePending", CURRENT)
        self.assertIn("clearPublisherTrackIdIfExact", CURRENT)
        self.assertNotIn("prefetchProven=true", EXIT)

    def test_fileinfo_request_is_the_same_object_from_proxy_to_response(self):
        proxy = EXIT[EXIT.index("private synchronized void hookConcretePublisherTrackIdProxy"):
                     EXIT.index("private synchronized void installFckFileInfoResponseWitnessFromApi")]
        remember = EXIT[EXIT.index("rememberFileInfoRequestTrackId(Object value)"):
                        EXIT.index("private PublisherFileInfoRevisionJoin.Context")]
        parse = EXIT[EXIT.index("private synchronized void installFckOkHttpCallParseResponseWitness"):
                     EXIT.index("private static boolean isFckRawResponseType")]
        response = EXIT[EXIT.index("private void processFckFileInfoResponse"):
                        EXIT.index("private synchronized boolean markFckRawResponseProcessed")]
        self.assertIn("fileInfoRequest=rememberFileInfoRequestTrackId", proxy)
        self.assertIn("rememberFileInfoCallRequest(callResult,fileInfoRequest)", proxy)
        self.assertIn("FckOkHttpCallContract.callDelegateInstances(call)", EXIT)
        self.assertIn("STAGE_B_AUDIO.onPublisherAnnotatedTrackId(recorded)", remember)
        self.assertIn("STAGE_B_AUDIO.onPublisherAnnotatedTrackId(", proxy)
        self.assertIn("values[known.trackArgumentIndex]);", proxy)
        self.assertIn("fileInfoRequestForCall(callObject)", parse)
        self.assertIn("rememberFileInfoResponseRequest(response,exactRequest)", parse)
        self.assertIn("fileInfoRequestForResponse(response)", EXIT)
        self.assertIn("MediaItemProducerWitnessRegistry", EXIT)
        self.assertIn("mediaItemProducerWitnessRegistry.remember", EXIT)
        self.assertIn("mediaItemProducerWitnessRegistry.findExact", EXIT)
        self.assertIn("currentExactSourceMediaItemWitness()", EXIT)
        self.assertIn("EXACT_PRODUCER_WITNESS_ATTACHED", EXIT)
        self.assertIn("if (!eligible || body == null)", response)
        self.assertLess(response.index("if (!eligible || body == null)"),
                        response.index("grantForFileInfoResponse"))
        self.assertNotIn("if (!eligible || body == null || !joined)", response)
        self.assertIn("hasRecentPlaybackFileInfoRequestTrackId(trackId)", response)
        self.assertIn("trackId, playbackRecent, responseCode, bodyCategory", response)
        self.assertIn("if(joined && now!=null", response)
        self.assertIn("trackId.equals(exactRequest.publisherTrackId)", response)
        self.assertNotIn("hasRecentFileInfoRequestTrackId(trackId)", response)
        audio_ledger = EXIT[EXIT.index("rememberPlaybackFileInfoRequestTrackId(Object value)"):
                            EXIT.index("rememberFileInfoRequestTrackId(Object value)")]
        self.assertIn("playbackFileInfoRequestTrackIds.put(digest,", audio_ledger)
        self.assertIn("playbackFileInfoRequestTrackIds.size()>64", audio_ledger)
        self.assertNotIn("CURRENT_CUSTOMER_SONG", audio_ledger)
        self.assertNotIn("currentMediaItemProducerCallFrame()", audio_ledger)
        self.assertIn("age>=0L && age<=120000L", EXIT)
        self.assertNotIn("classifyConfirmedOriginalFileInfoJoinReason(trackId)", response)
        fileinfo_start = proxy.index("if (known.originalFileInfoApi)")
        fileinfo_branch = proxy[fileinfo_start:proxy.index("} else {",fileinfo_start)]
        self.assertIn("rememberFileInfoRequestTrackId", fileinfo_branch)
        self.assertNotIn("onPublisherAnnotatedTrackId(", fileinfo_branch)

    def test_accepted_audio_warmup_precedes_failable_ui_correlation(self):
        proxy = EXIT[EXIT.index("private synchronized void hookConcretePublisherTrackIdProxy"):
                     EXIT.index("private synchronized void installFckFileInfoResponseWitnessFromApi")]
        audio = proxy.index("rememberPlaybackFileInfoRequestTrackId(signedTrackId)")
        grant = proxy.index("prefetchOwner.warmFileInfoGrantFromPublisherTrackId(")
        ui = proxy.index("fileInfoRequest=rememberFileInfoRequestTrackId(signedTrackId)")
        self.assertLess(audio, grant)
        self.assertLess(grant, ui)
        self.assertIn("catch(Throwable statusUnavailable)", proxy)
        self.assertIn("UI_WITNESS_UNAVAILABLE", proxy)
        self.assertIn("fileInfoRequestScopePushed", proxy)
        self.assertIn("chain.proceed(); // original Retrofit handler ONCE", proxy)
        self.assertNotIn("boolean trackIdRecorded=fileInfoRequest!=null", proxy)
        # Negative: a nonnumeric/unverified signed API argument cannot warm a grant.
        helper = EXIT[EXIT.index("private boolean rememberPlaybackFileInfoRequestTrackId("):
                      EXIT.index("rememberFileInfoRequestTrackId(Object value)")]
        self.assertIn("if(id==null)return false", helper)
        self.assertIn("if(digest==null)return false", helper)
        self.assertIn("if(trackIdRecorded)", proxy)

    def test_owner_accepted_audio_stays_independent_of_ui_revision(self):
        cache = OWNER[OWNER.index("void warmFileInfoGrantFromPublisherTrackId("):
                      OWNER.index("final FileInfoGrantCache.Pending pending=")]
        self.assertIn("if(validFileInfoTrialGrant(originalTrackId,slot.cachedGrant))", cache)
        self.assertIn("NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_CACHE_HIT", cache)
        self.assertIn('"GRANT_CACHE","HIT"', cache)
        self.assertNotIn("boolean sameRevision=", cache)
        self.assertNotIn("if(sameRevision)", cache)
        # Negative regression: invalid signed grants still invalidate the cache.
        self.assertIn("fileInfoGrantCache.invalidate(originalTrackId,owner,slot.cachedGrant)", cache)
        self.assertIn("FILEINFO_SIGNED_GRANT_REJECTED", cache)
        self.assertIn("cachedRevision.longValue()==customerRevision", cache)

        response = EXIT[EXIT.index("private void processFckFileInfoResponse("):
                        EXIT.index("private synchronized boolean markFckRawResponseProcessed")]
        self.assertIn("hasRecentPlaybackFileInfoRequestTrackId(trackId)", response)
        self.assertIn("STAGE_B_AUDIO.onAcceptedOriginalFileInfoResponseForAudio(trackId)", response)
        self.assertIn("STAGE_B_AUDIO.onConfirmedOriginalFileInfoResponse(", response)
        self.assertLess(response.index("onAcceptedOriginalFileInfoResponseForAudio(trackId)"),
                        response.index("onConfirmedOriginalFileInfoResponse("))
        self.assertLess(response.index("if (!eligible || body == null)"),
                        response.index("CelikoFileInfoResponsePatcher.patch(body, grant.audioUrl)"))
        self.assertNotIn("if (!eligible || body == null || !joined)", response)
        # Negative regression: exact UI status remains fail-closed.
        self.assertIn("if(joined && now!=null", response)
        self.assertIn("trackId.equals(exactRequest.publisherTrackId)", response)
        self.assertIn("owner.grantForFileInfoResponse(trackId)", response)

        audio = STAGEB[STAGEB.index("onAcceptedOriginalFileInfoResponseForAudio("):
                       STAGEB.index("synchronized String classifyConfirmedFileInfoCurrentSourceId")]
        self.assertIn("NativeGrantContract.isExactTrackId(issuerId)", audio)
        self.assertIn("reconcileLateIssuerForSelectedSource(issuerId)", audio)
        self.assertNotIn("lifecycle.offerValidated", audio)

    def test_stage_b_fileinfo_join_uses_exact_request_and_no_time_window(self):
        intake = STAGEB[STAGEB.index("synchronized void onPublisherAnnotatedTrackId("):
                        STAGEB.index("synchronized void onPublisherAnnotatedTrackId(Object raw)")]
        join = STAGEB[STAGEB.index("synchronized String joinPublisherFileInfoRequest"):
                      STAGEB.index("private boolean noteExactIssuerTicketAtSelectedSource")]
        response = STAGEB[STAGEB.index("synchronized boolean onConfirmedOriginalFileInfoResponse"):
                          STAGEB.index("private boolean noteExactIssuerTicketAtSelectedSource")]
        self.assertIn("Request request", intake)
        self.assertIn("new WeakReference<>(request)", intake)
        self.assertIn("hasExactPendingFileInfoRequest(request)", join)
        self.assertIn("PublisherFileInfoRevisionJoin.evaluate", join)
        self.assertIn("noteExactIssuerTicketAtSelectedSource", join)
        candidates = STAGEB[STAGEB.index("publisherFileInfoCandidates("):
                             STAGEB.index("synchronized String joinPublisherFileInfoRequest")]
        self.assertIn("PublisherFileInfoRevisionJoin.hasExactMediaItemWitness(request,mediaItem)", candidates)
        self.assertIn("creatorFileInfoSemanticProven=requestMediaItemExact", candidates)
        for required in ("creatorExact", "birth.creatorOwnerAtBirth", "!birth.conflicted",
                         "sourceLinkExact", "mediaItemLinkExact", "sameCurrentSource",
                         "context.sourceMediaItemProven", "context.sourcePeriodLive",
                         "context.track==track", "context.wrapper==wrapper",
                         "context.album==album", "context.source==source",
                         "context.mediaItem==mediaItem",
                         "context.sourceGeneration==generation", "context.periodId==period",
                         "request.ownerEpoch==context.ownerEpoch",
                         "request.metadataSequence==context.metadataSequence",
                         "request.songRevision==context.songRevision",
                         "request.callbackSequence==context.callbackSequence",
                         "request.metadataCallbackSequence==context.metadataCallbackSequence",
                         "request.publisherTrackId.equals(birth.originalConstructorKey)"):
            self.assertIn(required, candidates)
        self.assertIn("hasExactMediaItemWitness(request,selected.mediaItem)", JOIN)
        media_item_proof = JOIN[JOIN.index("static boolean hasExactMediaItemWitness"):
                                JOIN.index("static boolean sameSessionToken")]
        for required in ("request.mediaItem.get()==expectedMediaItem",
                         "!request.mediaItemConflicted",
                         "request.mediaItemOwnerEpoch==request.ownerEpoch",
                         "request.mediaItemCallSequence>0L"):
            self.assertIn(required, media_item_proof)
        self.assertNotIn("inIssuerWindow", join)
        self.assertNotIn("issuerTicketMatchesCreator", join)
        self.assertIn("Request request", response)
        self.assertNotIn("reconcileLateIssuerForSelectedSource", response)
        self.assertNotIn("classifyConfirmedOriginalFileInfoJoinReason(String", STAGEB)
        self.assertNotIn("onConfirmedOriginalFileInfoResponse(String", STAGEB)

    def test_publisher_binding_requires_source_proof_after_metadata_revision_receipt(self):
        context = EXIT[EXIT.index("private PublisherFileInfoRevisionJoin.Context"):
                       EXIT.index("private boolean bindPendingFileInfoRequestTrackId(",
                                  EXIT.index("private PublisherFileInfoRevisionJoin.Context"))]
        bind_start = EXIT.index("private boolean bindPendingFileInfoRequestTrackId(\n            NativeCurrentSong.Snapshot current")
        bind_end = EXIT.index("private void discardPendingFileInfoRequestsForMediaSession",bind_start)
        bind = EXIT[bind_start:bind_end]
        self.assertIn("currentMediaMetadataRevisionWitness", context)
        self.assertIn("controllerTokenAvailable,controllerTokenMatches", context)
        self.assertIn("metadataRevisionProven,sourceMediaItemProven,sourcePeriodLive", context)
        self.assertIn("revalidateCurrentSourceJoinCapture(", context)
        self.assertIn("sourceCapture.mediaItem.get()", context)
        self.assertIn("captureCurrentSourceJoinForMediaItem(producerFrame)", EXIT)
        self.assertIn("currentExactSourceMediaItemWitness(item)", EXIT)
        self.assertIn("exactCurrentSourceIdentity(source,item)", EXIT)
        self.assertIn("request.mediaItemOwnerEpoch!=ownerEpoch", EXIT)
        self.assertIn("request.mediaItemCallSequence!=capture.callSequence", EXIT)
        self.assertIn("request.mediaItem.get()!=capture.mediaItem.get()", EXIT)
        self.assertIn("request.mediaItemConflicted", EXIT)
        self.assertLess(bind.index("joinPublisherFileInfoRequest"),
                        bind.index("setPublisherTrackId"))
        self.assertGreater(bind.rindex("joinPublisherFileInfoRequest"),
                           bind.index("setPublisherTrackId"))
        self.assertIn("restorePending", bind)
        self.assertIn("clearPublisherTrackIdIfExact", bind)
        self.assertIn("POST_BIND_REVALIDATION_FAILED", bind)

    def test_media_controller_readback_is_bound_to_exact_selected_session_revision(self):
        install = EXIT[EXIT.index("private synchronized void installReadOnlyCurrentSongMetadata()"):
                       EXIT.index("private static String customerPlaybackStatus")]
        self.assertIn('MediaController.class.getDeclaredMethod("getMetadata")', install)
        self.assertIn("beginMediaControllerMetadataReadback", install)
        self.assertIn("finishMediaControllerMetadataReadback", install)
        self.assertIn("consumeMediaMetadataReadbackWitness(session,candidate)", install)
        self.assertIn("recordMediaMetadataRevisionWitness(", install)
        self.assertIn("sourceJoinCapture", install)
        self.assertIn("captureCurrentSourceJoinForMediaItem(producerFrame)", install)
        self.assertIn("sameSessionToken", EXIT)
        self.assertIn("sameLocalMetadataReference", EXIT)
        self.assertIn("metadataSequence==readback.metadataSequence+1L", EXIT)
        self.assertIn("currentMediaMetadataRevisionWitness", EXIT)
        self.assertIn("request.metadataSequence!=witness.metadataSequence", EXIT)
        self.assertIn("request.songRevision!=witness.snapshotRevision", EXIT)
        self.assertIn("request.metadataCallbackSequence!=witness.metadataCallbackSequence", EXIT)
        self.assertIn("CUSTOMER_METADATA_WITNESS_TTL_MS", EXIT)
        self.assertNotIn("System.identityHashCode", EXIT)
        self.assertNotIn("MediaMetadata.toString", EXIT)

    def test_strict_join_model_covers_revision_identity_binder_and_parcel_rules(self):
        for required in ("request.mediaSession.get()", "request.prefetchProven",
                         "request.ownerEpoch", "request.metadataSequence",
                         "request.songRevision", "request.callbackSequence",
                         "request.metadataCallbackSequence", "sourceGeneration",
                         "periodId", "selected.track!=context.track",
                         "selected.wrapper!=context.wrapper",
                         "selected.album!=context.album",
                         "selected.source!=context.source",
                         "selected.mediaItem!=context.mediaItem",
                         "controllerToken.equals(selectedSessionToken)",
                         "readback==setterCandidate",
                         "matchesMetadataReadback",
                         "matchesMetadataRevisionReceipt",
                         "!selected.creatorFileInfoSemanticProven"):
            self.assertIn(required, JOIN)
        self.assertNotIn("setPublisherTrackId", JOIN)


    def test_presence_inflight_dedup_handles_retained_catalogue_status(self):
        begin = EXIT.index("if(publisherTrackId.equals(customerVersionStatusRequestPublisherTrackId)")
        end = EXIT.index("if(!force&&publisherTrackId.equals", begin)
        dedup = EXIT[begin:end]
        self.assertIn("&&current.versionStatusRefreshing)", dedup)
        self.assertNotIn('"checking".equals(current.versionStatus)', dedup)
        self.assertIn("IN_FLIGHT_REQUEST", dedup)
        self.assertIn("customerVersionStatusWaiters.add(callback)", dedup)


    def test_owner_export_target_and_fileinfo_delay_are_privacy_safe(self):
        # The owner presses the existing export control while the problem song
        # plays. No new UI, track-title logging, source heuristics or timers.
        self.assertIn('"OWNER_EXPORT_SNAPSHOT"', EXIT)
        self.assertIn('"FILEINFO_IDENTITY_WAIT"', EXIT)
        self.assertIn('"NO_METADATA_ANCHOR"', EXIT)
        self.assertIn('"DELAY_3_10S"', EXIT)
        self.assertIn('customerIdentityTimingRevision==exportSong.song.revision', EXIT)
        self.assertIn('customerIdentityTimingRevision==current.revision', EXIT)
        self.assertIn('exportSong.hasPublisherIdentity()', EXIT)
        self.assertIn('emitCurrentSongStatusTrace(exportSong', EXIT)
        self.assertNotIn('prefetchProven=true', EXIT)
        self.assertIn('if(before==null&&after!=null || before!=null&&after==null', EXIT)

    def test_network_trace_measures_existing_two_thread_lane_only(self):
        self.assertIn("Executors.newFixedThreadPool(2)", OWNER)
        self.assertIn("customerNetwork.execute", OWNER)
        for stage in ("NETWORK_QUEUE", "NETWORK_WORKER", "AUTH_REFRESH", "HTTP",
                      "MAIN_CALLBACK_QUEUE", "MAIN_CALLBACK"):
            self.assertIn(stage, OWNER + EXIT)
        self.assertIn("request(path,null,token)", OWNER)
        self.assertIn("setConnectTimeout(3000)", OWNER)
        self.assertIn("setReadTimeout(3500)", OWNER)

    def test_webpanel_trace_uses_existing_observer_and_javascript_callback(self):
        self.assertIn("songObserver", PANEL)
        self.assertIn("WEB_OBSERVER_ENQUEUE", PANEL)
        self.assertIn("WEB_PAYLOAD", PANEL)
        self.assertIn("WEB_EVAL_CALLBACK", PANEL)
        self.assertIn("web.evaluateJavascript(code,ignored->{", PANEL)

    def test_diagnostic_buffer_capacity_and_targeted_volume_guard(self):
        self.assertIn("SESSION_CAP_BYTES = 512 * 1024", BUFFER)
        self.assertIn("PREFIX_CAP_BYTES = 32 * 1024", BUFFER)
        self.assertIn("TAIL_CAP_BYTES = SESSION_CAP_BYTES - PREFIX_CAP_BYTES", BUFFER)
        self.assertIn("MAX_LINE_BYTES = 4096", BUFFER)
        self.assertIn("MAX_EVENT_CHARS = 512", TRACE)

    def test_pinned_original_audio_hooks_remain_enabled_on_owner_clone_updates(self):
        # Two actual runtime gates: early FileInfo/Cipher and the renderer/
        # exact MediaItem producer. Signed-original provenance stays in CI.
        self.assertEqual(EXIT.count(
            "FckOkHttpCallContract.supportsPinned2025OwnerCloneVersion("), 2)
        self.assertNotIn("info.getLongVersionCode() == 24025542L", EXIT)
        self.assertNotIn("info.getLongVersionCode()!=24025542L", EXIT)
        self.assertIn("installFckFileInfoResponseWitnessFromApi(loader)", EXIT)
        self.assertIn("installExact2025NativeRendererReadWitness(caller,loader)", EXIT)
        self.assertIn("installMediaItemSessionProducerWitness(loader)", EXIT)

    def test_metadata_status_route_allowlist_accepts_only_encoded_status_lookup(self):
        # Regression 24025548: the new UI metadata resolver was rejected locally as
        # invalid_request, before authentication or an HTTP request could happen.
        from urllib.parse import quote

        start = OWNER.index("private static boolean customerGetAllowed(String path)")
        end = OWNER.index("private void customerReply(", start)
        allowlist = OWNER[start:end]
        route_start = allowlist.rindex('path.matches("tracks/version-status-by-metadata')
        route_end = allowlist.index(");", route_start)
        route = allowlist[route_start:route_end + 2]
        java_parts = re.findall(r'"([^"]*)"', route)
        pattern = "".join(java_parts).replace("\\\\", "\\")
        self.assertIn("tracks/version-status-by-metadata", pattern)
        self.assertIn("tracks/version-status", allowlist)
        safe = "_-!.~'()*"

        def lookup(title, artist, album, duration):
            return ("tracks/version-status-by-metadata?service=yandex"
                    + "&title=" + quote(title, safe=safe)
                    + "&artist=" + quote(artist, safe=safe)
                    + "&album=" + quote(album, safe=safe)
                    + "&duration_ms=" + str(duration))

        for path in (lookup("Из моей головы", "Гарик Погорелов", "", 187000),
                     lookup("A&B=track?", "Mr. O'Brian", "Deluxe (2026)", 86400000),
                     lookup("Song", "Artist", "Album", 1000)):
            self.assertIsNotNone(re.fullmatch(pattern, path), path)
        for path in (lookup("", "Artist", "Album", 120000),
                     lookup("Song", "", "Album", 120000),
                     lookup("Song", "Artist", "Album", 999),
                     lookup("Song", "Artist", "Album", 864000000),
                     "tracks/version-status-by-metadata?service=yandex"
                     "&title=Song&artist=Artist&album=A&B&duration_ms=120000",
                     "tracks/version-status-by-metadata?service=spotify"
                     "&title=Song&artist=Artist&album=Album&duration_ms=120000",
                     lookup("Song", "Artist", "Album", 120000) + "&admin=1"):
            self.assertIsNone(re.fullmatch(pattern, path), path)
        self.assertNotIn('path.startsWith("tracks/")', allowlist)
        self.assertIn('path.matches("tracks/version-status\\\\?service=yandex', allowlist)

    def test_successful_metadata_status_reply_uses_empty_error_as_success(self):
        # Regression 24025549: the customer API uses "" on success, never null.
        # The window must consume the returned track_id/status instead of
        # converting success into identity_pending (displayed as endless checking).
        callback = PANEL[PANEL.index('control.customerGet(path,(data,error)->{'):
                         PANEL.index('            },\n            ()->ui.post(', PANEL.index('control.customerGet(path,(data,error)->{'))]
        self.assertIn('if((error!=null&&!error.isEmpty())||data==null)', callback)
        self.assertNotIn('if(error!=null||data==null)', callback)
        self.assertIn('String status=data==null?null:NativeWindowSongPresence.exactCatalogueStatus(', callback)
        self.assertIn('data.optString("request_status","")', callback)
        self.assertIn('data.optString("state","")', callback)
        self.assertIn('String id=data==null?null:data.optString("track_id","")', callback)
        self.assertIn('reply.done(id,status,', callback)
        self.assertIn('String error="";', OWNER)
        self.assertIn('callback.done(safeData,safeError);', OWNER)

    def test_unknown_status_cannot_masquerade_as_permanent_checking(self):
        presence = (JAVA / "NativeWindowSongPresence.java").read_text(encoding="utf-8")
        label = presence[presence.index("String label(boolean signedIn)"):
                         presence.index("\n    }\n\n    private final Provider", presence.index("String label(boolean signedIn)"))]
        self.assertIn('if(refreshing||"checking".equals(status))', label)
        self.assertNotIn('||"identity_pending".equals(error)', label)
        self.assertNotIn('"not_indexed".equals(error)', label)
        self.assertIn('return "Не удалось проверить версию песни CELIKOM";', label)
        self.assertNotIn("Статус песни CELIKOM пока не определён", label)
        extension = (ROOT / "extension/src/popup/version-status.ts").read_text(encoding="utf-8")
        self.assertIn('none: "Версия песни CELIKOM ещё не загружена"', extension)
        self.assertIn('stableText(node, "Не удалось проверить версию песни CELIKOM")', extension)
        self.assertIn('return "Не удалось проверить версию песни CELIKOM";', label)
        self.assertNotIn("Статус песни CELIKOM пока не определён", label)
        # Unknown must remain fail-closed and distinct from NONE.
        self.assertIn('new View("unknown",false,"identity_pending")', presence)
        self.assertIn('&&"none".equals(status)', presence)

    def test_metadata_lookup_retries_only_canonical_forms_and_traces_real_reason(self):
        presence = (JAVA / "NativeWindowSongPresence.java").read_text(encoding="utf-8")
        runner = (ROOT / "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeWindowStatusHttpFixtureRunner.java").read_text(encoding="utf-8")
        self.assertIn("Normalizer.Form.NFC", presence)
        self.assertIn("Normalizer.Form.NFD", presence)
        self.assertIn("Character.isSpaceChar(codePoint)", presence)
        self.assertIn("metadataStatusPaths(title,artist,album,durationMs)", presence)
        # A1-489: bounded read-only fanout replaced the historical serial
        # recursion; all unique candidate statuses still must agree before
        # enabling a contribution CTA, and NOT_INDEXED still remains UNKNOWN.
        self.assertIn('boolean missing="not_indexed".equals(failure)', presence)
        self.assertIn('&&"unknown".equals(status)', presence)
        self.assertIn('!matchingId.equals(candidate)', presence)
        self.assertIn('||!matchingStatus.equals(status)', presence)
        self.assertIn('answerError="ambiguous";', presence)
        self.assertIn('METADATA_MAX_INFLIGHT=6', presence)
        self.assertIn("NativeWindowSongPresence.resolveMetadata(", runner)
        self.assertIn('new Case("canonical-nfc"', runner)
        self.assertIn('new Case("canonical-whitespace"', runner)
        self.assertIn('new Case("canonical-conflict"', runner)
        self.assertIn('"METADATA_RESOLUTION"', PANEL)
        self.assertIn('"CANONICAL_RETRY"', PANEL)
        self.assertIn('lookupError=data.optString("reason","identity_pending")', PANEL)
        self.assertIn("NativeWindowSongPresence.exactCatalogueStatus(", PANEL)
        self.assertIn('data.optString("request_status","")', PANEL)
        self.assertIn('data.optString("state","")', PANEL)
        self.assertIn("exactCatalogueStatus(", runner)
        self.assertIn('traceReason=error==null||error.isEmpty()?"STATUS_ONLY":error', PANEL)

    def test_owner_audio_reselect_uses_source_bound_publisher_id_not_media_session_id(self):
        self.assertIn("currentExactPublisherTrackIdForSource()", EXIT)
        self.assertIn("whenCurrentTrackAudioReady(exactPublisherTrackId", EXIT)
        self.assertIn("prefetchCurrentCreatorKey(exactPublisherTrackId)", EXIT)
        self.assertIn("stopExactCurrentPlayerOnApplicationLooper(exactPublisherTrackId)", EXIT)
        self.assertNotIn("whenCurrentTrackAudioReady(manual.id", EXIT)
        self.assertNotIn("prefetchCurrentCreatorKey(manual.id", EXIT)
        self.assertNotIn("prefetchCurrentCreatorKey(currentPin.id", EXIT)
        self.assertNotIn("armFreshPublisherSourceReload(manual.id", EXIT)
        self.assertNotIn("armFreshPublisherSourceReload(pinned.id", EXIT)
        self.assertRegex(EXIT, r"armFreshPublisherSourceReload\(\s*exactPublisherTrackId\s*\)")

    def test_build_version_is_monotonic_and_update_existing(self):
        self.assertIn('VERSION=os.getenv("CELIKOM_A1_SOURCE_VERSION_CODE","24025542")', PACKER)
        self.assertIn("int(VERSION)<24025542", PACKER)
        self.assertIn("OUTPUT_NAME_405", HELPER)
        self.assertIn("CELIKOM_A1_BUILD_OUTPUT_VERSION: '405'", WORKFLOW)
        self.assertIn("CELIKOM_A1_BUILD_FLAVOR: 'combined'", WORKFLOW)
        # Owner-tested APK 24025562 exposed the remaining NOT_INDEXED CTA gate;
        # next candidate must be a monotonic UPDATE_EXISTING 24025565.
        configured = re.search(
            r"(?m)^\s+CELIKOM_A1_SOURCE_VERSION_CODE: '([0-9]+)'$",
            WORKFLOW,
        )
        self.assertIsNotNone(configured)
        self.assertGreater(int(configured.group(1)), 24025542)
        self.assertGreater(int(configured.group(1)), 24025564)
        self.assertEqual(int(configured.group(1)), 24025565)
        self.assertIn("int(version_code) > 24025542", WORKFLOW)
        self.assertIn("int(version_code) > 24025564", WORKFLOW)
        self.assertIn("int(version_code) > 24025550", WORKFLOW)
        self.assertIn('"UPDATE_EXISTING"', WORKFLOW)
        self.assertIn('"source_version_code": os.environ["CELIKOM_A1_SOURCE_VERSION_CODE"]', WORKFLOW)

    def test_a1_405_combined_build_is_one_actions_artifact_not_a_release(self):
        self.assertIn("CELIKOM-A1-405-HONOR50-20261214.apk", WORKFLOW)
        self.assertIn("celikom-a1-405-honor50-apk", WORKFLOW)
        self.assertIn("actions/upload-artifact@v4", WORKFLOW)
        self.assertIn("CELIKOM_A1_PASSPORT_SYNC_TRIAL: '1'", WORKFLOW)
        self.assertIn("CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL: '1'", WORKFLOW)
        self.assertNotIn("gh release create", WORKFLOW)
        self.assertNotIn("--draft", WORKFLOW)
        self.assertNotIn("gh release delete", WORKFLOW)
        self.assertNotIn("celikom-a1-404-owner-test-", WORKFLOW)
        self.assertNotIn("celikom-a1-404-owner-test-encrypted", WORKFLOW)

    def test_lifecycle_hydration_preserves_same_identity_without_research(self):
        lifecycle = EXIT[EXIT.index("private synchronized void prepareOwnerDiagnostics"):
                        EXIT.index("private static String activityFamily")]
        button = EXIT[EXIT.index("private void updateDiagnosticButtonStatus"):
                     EXIT.index("/** The common CELIKOM popup")]
        page = PANEL[PANEL.index("@Override public void onPageFinished"):
                     PANEL.index("private void publishSongState")]
        selection = EXIT[EXIT.index("private void selectLatestActiveCustomerMediaSession"):
                        EXIT.index("private synchronized void ensureCustomerNotification")]
        self.assertNotIn("refreshCustomerSongStatus(false)", lifecycle)
        self.assertNotIn("refreshCustomerSongStatus(false)", button)
        self.assertNotIn("commands.refreshSongStatus()", page)
        self.assertIn("VERIFIED_SAME_IDENTITY_RETAINED", EXIT)
        self.assertNotIn("VERIFIED_15S_CACHE", EXIT)
        self.assertIn("customerVersionStatusRequestMediaSession", EXIT)
        self.assertIn("customerVersionStatusRequestMetadataSequence", EXIT)
        self.assertIn("observeNewSession(metadata)", EXIT)
        self.assertIn("setSessionSuspended(true)", EXIT)
        self.assertIn("setSessionSuspended(false)", EXIT)
        self.assertIn("previousSession=currentCustomerMediaSession", selection)
        self.assertIn("currentCustomerMediaSession=selected", selection)
        self.assertIn("publishCurrentCustomerMediaSession(selected,metadata,previousSession)", selection)
        active_hook_start = EXIT.index("customerActiveMediaSessions.remove(session);")
        active_hook = EXIT[active_hook_start:active_hook_start + 1200]
        self.assertLess(active_hook.index("if(wasCurrent&&!hasOtherActive)"),
                        active_hook.index("discardPendingFileInfoRequestsForMediaSession(session)"))


    def test_window_version_status_uses_bounded_publisher_or_metadata_catalogue_identity(self):
        presence = (JAVA / "NativeWindowSongPresence.java").read_text(encoding="utf-8")
        chrome = (ROOT / "extension/src/popup/version-status.ts").read_text(encoding="utf-8")
        self.assertIn("String exact=NativeYandexTrackLink.trackId(publisherId)", presence)
        self.assertIn("String id=displayedId==null?null:displayedId.trim()", presence)
        self.assertIn("if(id!=null&&id.isEmpty())id=null;", presence)
        self.assertIn("boolean observe(String displayedId", presence)
        self.assertIn("exactQuery=id!=null&&signedIn&&exact!=null", presence)
        self.assertIn("metadataQuery=id!=null&&signedIn&&exact==null&&canResolveMetadata()", presence)
        self.assertIn("provider.resolve(title,artist,album,duration,", presence)
        self.assertIn("else if(metadataQuery)resolve(request,nextTitle,nextArtist,nextAlbum,durationMs)", presence)
        self.assertIn("request!=generation", presence)
        self.assertIn("return exactTrackId!=null?exactTrackId:", presence)
        self.assertIn("return exactTrackId!=null?exactTrackId:metadataTrackId;", presence)
        self.assertIn("provider.query(publisherId,", presence)
        self.assertNotIn("provider.query(id,", presence)
        # A1-491: only proven source-bound or unique Floki catalogue IDs
        # may be queried or unlock upload. A MediaSession numeric ID is not a
        # Yandex publisher ID, so NOT_INDEXED must leave UNKNOWN.
        self.assertNotIn("currentTrackFallbackId", presence)
        self.assertNotIn("currentTrackFallback=NativeYandexTrackLink.trackId(songId)", presence)
        self.assertIn("safeUnqualifiedDisplayTitle(title)", presence)
        self.assertIn("return exactTrackId!=null?exactTrackId:metadataTrackId;", presence)
        self.assertNotIn("mediaSessionLookupId", presence)
        self.assertNotIn("mediaSessionDirectStatus", presence)
        self.assertNotIn("queryCurrentSong", presence)
        self.assertNotIn("applyMediaSessionId", presence)
        self.assertNotIn("NativeYandexTrackLink.trackId(id)", presence)
        self.assertNotIn("WINDOW_MEDIASESSION_ID_QUERY", PANEL)
        self.assertIn('new View("unknown",false,"identity_pending")', presence)
        self.assertIn('String publisherId=publisherForAction(state.song);', PANEL)
        self.assertIn("publisherForAction(suggested)", PANEL)
        # A concurrent native status check must not let an older window NONE
        # enable Suggest/Upload for a version that may already be approved.
        self.assertIn('return NativeWindowSongPresence.selectedVersionStatus(', PANEL)
        self.assertIn('selected&&state.hasPublisherIdentity()', PANEL)
        self.assertIn('selected&&songState.hasSignedGrantApproval(', PANEL)
        self.assertNotIn('return "approved"; // Existing exact-revision proof', PANEL)
        self.assertNotIn('songState.setVersionStatusFromPresence(suggested,"none"', PANEL)
        self.assertNotIn('songState.setVersionStatusFromPresence(pinned,"none"', PANEL)
        self.assertNotIn('songState.setVersionStatusFromPresence(pinnedUpload,"none"', PANEL)
        self.assertIn('boolean refreshing=presence.refreshing', PANEL)
        self.assertIn('&&!"approved".equals(displayedStatus)', PANEL)
        self.assertIn('if(!observed)windowPresence.refresh();', PANEL)
        self.assertIn('control.customerGet(path,(data,error)->{', PANEL)
        self.assertIn('},trace);', PANEL)
        self.assertIn('return NativeWindowSongPresence.allowsSuggest(status,refreshing,', PANEL)
        self.assertIn('&&"none".equals(status)', presence)
        self.assertIn('||songState.hasSignedGrantApproval(state.song,state.ownerEpoch)', PANEL)
        self.assertIn('NativeWindowSongPresence.resolveMetadataBatched(', PANEL)
        self.assertIn('metadataStatusPaths(title,artist,album,durationMs)', presence)
        self.assertIn('java.net.URLEncoder.encode(', presence)
        self.assertIn('"WINDOW_STATUS_PAYLOAD"', PANEL)
        self.assertIn('"METADATA_HTTP_RESULT"', PANEL)
        self.assertIn("control.requestTrack(suggestionPublisherId,", PANEL)
        self.assertIn("pickerPublisherId,pinned.artist,pinned.title,pinned.album", PANEL)
        self.assertIn("final String uploadPublisherId=chosenMetadata.trackId", PANEL)
        self.assertIn("matchesPublisherForAction(pinnedUpload,uploadPublisherId)", PANEL)
        self.assertNotIn("control.requestTrack(suggested.id,", PANEL)
        self.assertNotIn("pinned.id,pinned.artist,pinned.title,pinned.album", PANEL)
        for label in (
            "Версия песни CELIKOM ещё не загружена",
            "Версия песни CELIKOM на проверке",
            "Версия песни CELIKOM доступна для подмены",
        ):
            self.assertIn(label, chrome)
            self.assertIn(label, presence)
        self.assertNotIn('"Версия CELIKOM доступна"', PANEL)



if __name__ == "__main__":
    unittest.main()
