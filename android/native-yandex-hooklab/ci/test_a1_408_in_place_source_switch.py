"""A1-408 source-contract checks. They do NOT substitute for HONOR 50 audio acceptance."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
EXIT = (APP / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
RENDER = (APP / "NativeRendererStreamEvidence.java").read_text(encoding="utf-8")
PANEL = (APP / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
FRESH = (APP / "NativePublisherFreshSourceReplay.java").read_text(encoding="utf-8")


class InPlaceOwnerSwitch(unittest.TestCase):
    def test_persisted_stop_cannot_strand_signed_reactivation_without_old_dto(self):
        # 24025573 owner report: Stop persists, next app process starts in
        # OWNER_DISABLED; Start signs+enables but cannot possibly recover an
        # in-memory DTO from the previous process. Arm ordinary FileInfo again.
        state = EXIT.split("private synchronized void autoStartOwnerIfSession(", 1)[1].split(
            "private void clearManualStartIfCurrent(", 1)[0]
        self.assertIn("if(ownerManualStopped)", state)
        self.assertIn("control.start(code->", state)
        self.assertIn('if("enabled".equals(code))', state)
        start = EXIT.split("private void requestManualCurrentTrackStart(", 1)[1].split(
            "private void showCelikomMenu(", 1)[0]
        assert_noprior = start.index('boolean noPriorDto=')
        self.assertIn('"NO_RETAINED_PATCHED_DTO".equals(reason)', start)
        self.assertIn('"NO_SNAPSHOT_FOR_CURRENT_SIGNED_TRACK".equals(reason)', start)
        self.assertIn("if(noPriorDto && signed!=null && !ownerManualStopped", start)
        self.assertIn("&&control.enabled()", start)
        self.assertIn("&&ownerControlIntentGeneration==intentGeneration", start)
        self.assertIn('ownerAutoStartStatus="ВКЛ";', start[assert_noprior:])
        self.assertIn("ownerVerifiedStartedSong=null;", start[assert_noprior:])
        self.assertIn("clearManualStartIfCurrent(manual,intentGeneration);",
                      start[assert_noprior:])
        self.assertIn("SIGNED_OWNER_ARMED_NEXT_FILEINFO_CURRENT_STREAM_UNCHANGED", start)
        self.assertIn("syncCustomerSongState();", start[assert_noprior:])
        # Missing current DTO cannot authorize a blind source reset / audio jump.
        self.assertIn("if(reapplied>0)", start)
        self.assertLess(start.index("if(reapplied>0)"),
                        start.index("launchOwnerFreshSourceReplay(activity,control,manual,"))
        self.assertLess(start.index("if(reapplied>0)"),assert_noprior)
        self.assertIn('ownerAutoStartStatus="ОШИБКА";',start[assert_noprior:])
        # The user intent is cleared by Start, unlike persisted Stop.
        click = EXIT.split("@Override public void start() {", 1)[1].split(
            "@Override public void stop()", 1)[0]
        self.assertIn("setMobileManualStop(activity,false);", click)
        mode = EXIT.split("@Override public String modeStatus()", 1)[1].split(
            "@Override public boolean userStopped()", 1)[0]
        self.assertIn('?"ENABLED":"ARMED"', mode)

    def test_revision_churn_does_not_orphan_pending_start(self):
        publish = EXIT.split("private void publishCurrentCustomerMediaSession(", 1)[1].split(
            "private static String customer", 1)[0] if "private static String customer" in EXIT.split(
            "private void publishCurrentCustomerMediaSession(", 1)[1] else EXIT.split(
            "private void publishCurrentCustomerMediaSession(", 1)[1][:9500]
        self.assertIn("sameCustomerSongIdentity(", publish)
        self.assertIn("session!=ownerPublisherStartAttempt.selectedSession", publish)
        self.assertIn("finishPublisherStartAttempt(null,cancelledPublisherStart,false,", publish)
        self.assertNotIn("ownerPublisherStartAttempt=null;", publish)
        self.assertIn("left.id.equals(right.id)", EXIT.split(
            "private static boolean sameCustomerSongIdentity(", 1)[1][:260])

    def test_same_song_revision_does_not_cancel_pending_grant_and_start(self):
        publish = EXIT.split("private void publishCurrentCustomerMediaSession(", 1)[1].split(
            "private static", 1)[0]
        request = EXIT.split("private void requestManualCurrentTrackStart(", 1)[1].split(
            "private void showCelikomMenu(", 1)[0]
        self.assertIn("!sameCustomerSongIdentity(after,ownerManualStartSong)", publish)
        self.assertIn("ownerManualStartMediaSession!=session", publish)
        self.assertNotIn("!sameCustomerSongSnapshot(after,ownerManualStartSong)", publish)
        # A1-415: the manual button no longer pins an active replay session.
        click = EXIT.split("@Override public void start() {", 1)[1].split(
            "@Override public void stop()", 1)[0]
        self.assertIn("ownerManualStartMediaSession=null;", click)
        self.assertNotIn("ownerManualStartMediaSession=selectedPublisherMediaSession();", click)
        self.assertIn("!sameCustomerSongIdentity(manual,livePin)", request)
        self.assertIn("!sameCustomerSongIdentity(manual,live)", request)
        self.assertNotIn("!sameCustomerSongSnapshot(manual,livePin)", request)
        self.assertNotIn("!sameCustomerSongSnapshot(manual,live)", request)
        self.assertIn("clearManualStartIfCurrent(manual,intentGeneration);", request)
        cancel = EXIT.split("private void clearManualStartIfCurrent(", 1)[1].split(
            "private void requestManualCurrentTrackStart(", 1)[0]
        self.assertIn("ownerControlIntentGeneration!=intentGeneration", cancel)
        self.assertIn("ownerManualStartMediaSession=null;", cancel)

    def test_second_start_in_flight_must_release_old_slot_and_restart_latest(self):
        activate = EXIT.split("private synchronized void autoStartOwnerIfSession(", 1)[1].split(
            "private void clearManualStartIfCurrent(", 1)[0]
        self.assertIn("ownerAutoStartInFlightIntent=intentGeneration;", activate)
        self.assertIn("ownerAutoStartInFlightIntent==intentGeneration", activate)
        self.assertIn("ownerAutoStartInFlight=false;", activate)
        self.assertIn("if(!ownerManualStopped)\n                    autoStartOwnerIfSession(activity);", activate)
        self.assertIn("clearManualStartIfCurrent(ownerManualStartSong", activate)
        stop = EXIT.split("@Override public void stop() {", 1)[1].split(
            "@Override public String modeStatus()", 1)[0]
        self.assertIn("ownerAutoStartInFlightIntent=-1L;", stop)

    def test_legacy_signed_fresh_selector_is_not_called_from_new_buttons(self):
        start = EXIT.split("private void requestManualCurrentTrackStart(", 1)[1].split(
            "private void showCelikomMenu(", 1)[0]
        stop = EXIT.split("@Override public void stop() {", 1)[1].split(
            "@Override public String modeStatus()", 1)[0]
        switch = EXIT.split("private void launchOwnerFreshSourceReplay(", 1)[1].split(
            "private void schedulePublisherStartVerification(", 1)[0]
        self.assertIn("whenCurrentTrackAudioReady(exactPublisherTrackId,", start)
        self.assertIn("launchOwnerFreshSourceReplay(activity,control,manual,", start)
        self.assertNotIn("reloadTicket.dispatchOnce();", start)
        self.assertIn("control.stop();", stop)
        # The source replay helper may remain for historical recovery, but
        # A1-415 Stop cannot invoke it.
        self.assertNotIn("launchOwnerFreshSourceReplay(", stop)
        click = EXIT.split("@Override public void start() {",1)[1].split(
            "@Override public void stop() {",1)[0]
        self.assertNotIn("launchOwnerFreshSourceReplay(", click)
        self.assertNotIn("requestManualCurrentTrackStart(", click)
        self.assertIn("ownerManualStartSong=null;", click)
        self.assertNotIn("NativePublisherTransport.stop(", stop)
        self.assertNotIn("dispatchExactOwnerPlayerStop(", stop)
        self.assertIn("dispatchOwnerFreshSignedPublisherSelection(", switch)
        self.assertIn("currentOwnerPlayerApplicationLooper()", switch)
        self.assertNotIn(".reprepareCurrentOriginalSource(", switch)
        self.assertIn("inspectExactCurrentPublisherSelection(", switch)
        self.assertIn('"A1_408_SWITCH_BLOCKER"', switch)
        self.assertIn('"FRESH_SOURCE_TICKET_MISSING"', switch)
        self.assertIn('"PLAYER_APPLICATION_LOOPER_MISSING"', switch)
        self.assertIn('"CURRENT_PUBLISHER_POSITION_UNAVAILABLE"', switch)
        self.assertIn('"SIGNED_SELECTOR_"+(deepestFailure==null', switch)
        # New Source must never depend on the obsolete *same* Source ticket.
        # This extra veto blocked owners before the actual source callsite.
        self.assertNotIn("armOwnerSameSourceReprepare(", switch)
        self.assertNotIn("OwnerReprepareTicket", switch)
        # The real ExoPlayer is attested by its signed setter+engine+Period,
        # not an unverified reflective v0 getter on the A14 wrapper.
        self.assertNotIn("currentExactPublisherSelectionPlayer(", switch)
        self.assertNotIn(".exactPublisherPlayer()", switch)
        self.assertIn("synchronized Object currentExactPublisherSelectionPlayer(", RENDER)
        self.assertIn("checked.ready()?checked.player:null", RENDER)
        self.assertNotIn('getDeclaredMethod("v0")', FRESH)
        self.assertIn("synchronized Dispatch enter(", FRESH)
        fence = EXIT.split("private boolean ownerSwitchStillCurrent(", 1)[1].split(
            "private String dispatchOwnerFreshSignedPublisherSelection(", 1)[0]
        self.assertIn("ownerControlIntentGeneration!=attempt.intentGeneration", fence)
        self.assertIn("attempt.ownerEpoch!=attempt.control.ownerEpoch()", fence)
        self.assertIn("selectedPublisherMediaSession()!=attempt.session", fence)
        self.assertIn("sameCustomerSongIdentity(", fence)

    def test_owner_selector_is_reason_coded_and_checked_once_per_phase(self):
        switch = EXIT.split("private void launchOwnerFreshSourceReplay(", 1)[1].split(
            "private void schedulePublisherStartVerification(", 1)[0]
        dispatch = EXIT.split(
            "private String dispatchOwnerFreshSignedPublisherSelection(", 1)[1].split(
            "private void launchOwnerFreshSourceReplay(", 1)[0]
        self.assertEqual(switch.count("inspectExactCurrentPublisherSelection("), 1)
        self.assertEqual(dispatch.count("inspectExactCurrentPublisherSelection("), 1)
        self.assertNotIn("exactCurrentPublisherSelectionTarget(", switch)
        self.assertNotIn("exactCurrentPublisherSelectionTarget(", dispatch)
        self.assertIn("checked.ready()", switch)
        self.assertIn("checked.ready()", dispatch)
        self.assertIn("deepestFailure.depth", switch)
        self.assertIn("ownerSwitchStillCurrent(attempt)", dispatch)
        self.assertIn("signedCandidates==0?", switch)
        inspect = RENDER.split(
            "synchronized PublisherSelectionCheck inspectExactCurrentPublisherSelection(", 1
        )[1].split("synchronized boolean exactCurrentPublisherSelectionTarget(", 1)[0]
        for reason in (
            "TICKET_TRACK_ID_MISMATCH",
            "SOURCE_EPOCH_UNSTABLE",
            "SELECTOR_TRACK_WRAPPER_DIFFERENT",
            "SETTER_GENERATION_DIFFERENT",
            "SETTER_SOURCE_DIFFERENT",
            "PLAYER_ENGINE_GENERATION_DIFFERENT",
            "ORIGINAL_PLAYER_ENGINE_DIFFERENT",
            "CURRENT_SLOT_B_MISSING",
            "SELECTED_PERIOD_UID_DIFFERENT",
            "SELECTED_PERIOD_SEQUENCE_DIFFERENT",
            "SELECTED_HOLDER_ORIGINAL_SOURCE_DIFFERENT",
            "SOURCE_LINEAGE_CHANGED_DURING_READ",
        ):
            self.assertIn(reason, RENDER)
        self.assertIn("ownerSelectedPeriodStatus(", inspect)
        self.assertIn("exactOriginalSetterLineage!=setter", inspect)
        self.assertIn("originalPlayerEngineLink!=owner", inspect)
        self.assertIn("return new PublisherSelectionCheck(player,\"READY\",17)", inspect)
        self.assertNotIn("original.invoke(", inspect)

    def test_owner_period_id_matches_publisher_signed_uid_semantics_only(self):
        # The verified 2025 engine e.break invokes Object.equals on exact
        # playback-versus-holder UID; Java object identity is too strict.
        # Keep the existing stricter check for normal playback untouched.
        original = RENDER.split(
            "private boolean originalPeriodIdStillCurrent(", 1
        )[1].split("private boolean ownerSignedPeriodIdStillCurrent(", 1)[0]
        self.assertIn("uid!=currentPeriodUidField.get(b)", original)
        owner = RENDER.split("private boolean ownerSignedPeriodIdStillCurrent(", 1)[1].split(
            "private boolean holderStillHasOriginalSource(", 1
        )[0]
        self.assertIn("playerUid.equals(holderUid)", owner)
        self.assertIn("first!=currentPeriodFirstIntField.getInt(selectedId)", owner)
        self.assertIn("second!=currentPeriodSecondIntField.getInt(selectedId)", owner)
        self.assertIn("liveQueueSlotMatches(engine,holder)==1", owner)
        admit = RENDER.split("synchronized String ownerSelectedPeriodStatus(", 1)[1].split(
            "synchronized void setOriginalPlayerEngineField(", 1
        )[0]
        self.assertIn("ownerSignedPeriodIdStillCurrent(engine,holder)", admit)
        self.assertIn("holderStillHasOriginalSource(holder,source)", admit)
        self.assertIn("liveQueueSlotMatches(engine,holder)", admit)

    def test_selected_new_period_and_actual_bytes_required(self):
        self.assertIn("armOwnerSameSourceReprepare(", RENDER)
        self.assertIn("verifyOwnerSameSourceReprepare(", RENDER)
        self.assertIn("selected==prior", RENDER)
        self.assertIn("ownerSelectedPeriodStatus(engine,selected,source)", RENDER)
        self.assertIn("NEW_ORIGINAL_PERIOD_SELECTED_WITH_ORIGINAL_READ", RENDER)
        self.assertIn("NEW_CELIKOM_PERIOD_SELECTED_WITH_ALTERNATE_READ", RENDER)
        self.assertIn("armOwnerFreshAudioTicket(exactPublisherTrackId)", EXIT)
        self.assertIn("verifyOwnerFreshAudioRead(", EXIT)
        self.assertIn("samePlayer.player.get()!=ticket.initialPlayer.get()", RENDER)
        self.assertIn("samePlayer.engine.get()!=ticket.initialEngine.get()", RENDER)
        self.assertIn("player.player.get()!=ticket.initialPlayer.get()", RENDER)
        self.assertIn("FRESH_SOURCE_DIFFERENT_PLAYER_OR_ENGINE", RENDER)
        self.assertIn("if(selected&&position&&provenance)", EXIT)
        self.assertIn("ticket.before.previousSource", RENDER)
        self.assertIn("earlySourceGeneration<=ticket.before.previousGeneration", RENDER)
        self.assertIn("verifyFreshPublisherSourceReload(", RENDER)
        self.assertIn("FRESH_ORIGINAL_SOURCE_AND_POSITIVE_ORIGINAL_READ", RENDER)
        self.assertIn("FRESH_CELIKOM_SOURCE_AND_POSITIVE_ALT_READ", RENDER)
        self.assertIn("ticket.selectedOriginalRead=true;", RENDER)
        self.assertIn("fresh.selectedAlternateRead=true;", RENDER)
        self.assertIn("attempt.originalFileInfoSourceGeneration", EXIT)
        self.assertIn("abandonOwnerFreshAudioTicket(", EXIT)
        self.assertIn("onOwnerPositiveOriginalRead(chain.getThisObject())", EXIT)
        self.assertIn("onB99PositiveAlternateRead(chain.getThisObject())", EXIT)
        self.assertIn("alternate==null && result instanceof Integer", EXIT)
        self.assertIn("ticket.originalReadOnNewSelectedPeriod=true;", RENDER)
        self.assertIn("ticket.alternateReadOnNewSelectedPeriod=true;", RENDER)
        self.assertIn("NativePublisherTransport.currentPositionMs(", EXIT)
        self.assertIn("NativeCurrentSong.positionMatches(actual,expected,2500L)", EXIT)
        self.assertNotIn("seekToOriginalPosition()", EXIT.split(
            "private void launchOwnerFreshSourceReplay(", 1)[1].split(
            "private void schedulePublisherStartVerification(", 1)[0])
        self.assertIn("attempt.replayPositionMs", EXIT)
        self.assertIn("attempt.dispatchedAtMs=System.currentTimeMillis()", EXIT)
        self.assertIn("attempt.originalFileInfoSeen", EXIT)

    def test_one_click_produces_fresh_signed_source_at_current_position(self):
        scope = EXIT.split("if (!nav29TrackPlayerScopeHooked) {", 1)[1].split(
            "if (!nav29NativeSourceSetterHooked) {", 1)[0]
        self.assertIn("ownerFreshSourceReplay.recordOriginalSelection(", scope)
        self.assertIn("Class.forName(\"A14\"", scope)
        self.assertIn('getDeclaredMethod(\n                    "e",source,long.class)', scope)
        self.assertIn("ownerFreshSourceReplay.currentOnCallingThread()", scope)
        self.assertIn("ownerFreshSourceReplay.shouldAdjust(", scope)
        self.assertIn("exactArgs[1]=Long.valueOf(active.positionMs);", scope)
        self.assertIn("chain.proceed(exactArgs)", scope)
        self.assertIn("return null; // No fallback to position zero.", scope)
        fresh_dispatch=EXIT.split(
            "private String dispatchOwnerFreshSignedPublisherSelection(",1)[1].split(
            "private void launchOwnerFreshSourceReplay(",1)[0]
        self.assertIn("inspectExactCurrentPublisherSelection(",fresh_dispatch)
        self.assertIn("ownerFreshSourceReplay.enter(",fresh_dispatch)
        self.assertIn("ownerFreshSourceReplay.candidatesNewestFirst()", EXIT)
        self.assertIn("recentSelections.addFirst(selection)", FRESH)
        self.assertIn("selected!=latest&&!recentSelections.contains(selected)", FRESH)
        self.assertIn("selection.original.invoke(null,selection.freshArguments());",fresh_dispatch)
        self.assertIn("ownerFreshSourceReplay.dispatchedExactlyOnce(dispatch)",fresh_dispatch)
        self.assertIn("ownerFreshSourceReplay.leave(dispatch)",fresh_dispatch)
        self.assertIn("new Selection(method,args.toArray(new Object[0]))", FRESH)
        self.assertIn("currentDispatch.set(dispatch)",FRESH)
        self.assertIn("dispatch.adjustedCalls++",FRESH)
        self.assertIn("dispatch.freshSource!=dispatch.previousSource",FRESH)

    def test_owner_stop_replays_24025545_audio_admission_failure_only_at_future_fileinfo(self):
        # The old 24025545 UI-status/MediaItem join was mistakenly made a
        # prerequisite for audio; do NOT restore that dependency globally.
        # Deny only future original FileInfo patch while explicit Stop is set.
        response = EXIT.split("private void processFckFileInfoResponse(", 1)[1].split(
            "private synchronized boolean markFckRawResponseProcessed(", 1)[0]
        self.assertIn("STAGE_B_AUDIO.onAcceptedOriginalFileInfoResponseForAudio(trackId)", response)
        self.assertIn("if (!eligible || body == null)", response)
        self.assertIn("owner.grantForFileInfoResponse(trackId)", response)
        self.assertIn("stoppedBeforePatch=ownerManualStopped;", response)
        self.assertIn("if(!stoppedBeforePatch)", response)
        self.assertIn("CelikoFileInfoResponsePatcher.patch(", response)
        self.assertIn("body,grant.audioUrl,trackId", response)
        self.assertLess(response.index("if(!stoppedBeforePatch)"),
                        response.index("CelikoFileInfoResponsePatcher.patch"))
        self.assertIn("EXPLICIT_STOP_ORIGINAL_UNMODIFIED", response)
        self.assertNotIn("if (!eligible || body == null || !joined)", response)
        stop_state = EXIT.split("private void setMobileManualStop(", 1)[1].split(
            "private NativeCurrentSong.Snapshot ownerManualStartSong;", 1)[0]
        self.assertIn("synchronized(ownerRestoreLock)", stop_state)
        self.assertIn("ownerManualStopped=stopped;", stop_state)
        start = EXIT.split("@Override public void start() {", 1)[1].split(
            "@Override public void stop()", 1)[0]
        stop = EXIT.split("@Override public void stop() {", 1)[1].split(
            "@Override public String modeStatus()", 1)[0]
        self.assertIn("setMobileManualStop(activity,false)", start)
        self.assertIn("setMobileManualStop(activity,true)", stop)
        self.assertNotIn("NativePublisherTransport.stop(", stop)
        self.assertNotIn("dispatchExactOwnerPlayerStop(", stop)
        # A1-415 replaces the failed 24025572/24025573 current-song
        # DTO replay with ordinary next-request FileInfo gating.
        self.assertNotIn("restoreOriginalForCurrentTrack(", stop)
        self.assertNotIn("reapplyAlternateForCurrentTrack(", stop)
        self.assertNotIn("launchOwnerFreshSourceReplay(", stop)
        self.assertIn("NEXT_FILEINFO_ONLY_CURRENT_STREAM_UNCHANGED", stop)
        self.assertIn("ownerManualStartSong=null;", start)
        self.assertNotIn("reapplyAlternateForCurrentTrack(", start)
        self.assertNotIn("launchOwnerFreshSourceReplay(", start)
        # The old specialized method remains outside the manual button path;
        # normal FileInfo grants are still used by the accepted patch.
        current_replay = EXIT.split("private void requestManualCurrentTrackStart(", 1)[1].split(
            "private void showCelikomMenu(", 1)[0]
        self.assertIn("reapplyAlternateForCurrentTrack(", current_replay)
        self.assertIn("control.grantForFileInfoResponse(exactPublisherTrackId)",
                      current_replay)

    def test_owner_fileinfo_url_bytes_are_proven_at_real_selected_source_read(self):
        # The accepted CELIKOM FileInfo URL is read through publisher
        # chain.proceed(), not the old separate owner alternate cursor.
        renderer = (APP / "NativeRendererStreamEvidence.java").read_text(
            encoding="utf-8")
        patcher = (APP / "CelikoFileInfoResponsePatcher.java").read_text(
            encoding="utf-8")
        self.assertIn("recordOwnerOpenedFileInfoDataSource(", EXIT)
        self.assertIn("recordOwnerOpenedFileInfoDataSource(", renderer)
        self.assertIn("currentOpenedFileInfoOrigin(dataSource)", renderer)
        self.assertIn("recordFreshOwnerPositiveFileInfoRead(dataSource,fileInfoAlt)", renderer)
        self.assertIn("if(alternate)ticket.selectedAlternateRead=true", renderer)
        self.assertIn("else ticket.selectedOriginalRead=true", renderer)
        self.assertIn('!"UC2".equals(spec.getClass().getName())', renderer)
        self.assertIn("uri.getRawUserInfo()!=null", renderer)
        self.assertIn("currentOriginalDtoRestored(", patcher)
        self.assertIn("CelikoFileInfoResponsePatcher.currentOriginalDtoRestored(", EXIT)
        self.assertIn("exactFreshOwnerSourceAtPositiveRead(ticket,engine,holder,source)", renderer)

    def test_committed_alt_cannot_turn_into_original_by_cancelling_read(self):
        # Code-level invariant: a committed ALT loader must never drop into
        # chain.proceed() without original open and codec/extractor rebinding.
        route = (APP / "NativeExoAlternateByteRoute.java").read_text(
            encoding="utf-8")
        self.assertIn("They can never fall back to publisher bytes", route)
        self.assertIn('throw new IOException("stale_alternate_source")', route)
        self.assertIn('throw new IOException("stale_alternate_read")', route)
        self.assertIn("if(everCommitted)retire(source)", route)

    def test_old_warning_not_resurrected(self):
        self.assertNotIn("data-stream-warning", PANEL)
        self.assertNotIn(".stream-warning", PANEL)
        self.assertIn("ownerSourceSwitchAttempt=null;", EXIT)


if __name__ == "__main__":
    unittest.main()
