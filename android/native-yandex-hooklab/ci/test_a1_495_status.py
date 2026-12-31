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

def without_a1_616_support_only_delta(name,text):
    # Independently pin the support-only additions before historical playback audits.
    import difflib,hashlib
    before=old(J+name,"c95c837f77e85bc8c6e986b6babe1acc89894023")
    expected={
        "ExitCallsiteWitness.java":"ee5906bfb6bde13e441ee5dc0422d75c2ffa1b4cb4fa17b97fc6272b50dcca86",
        "ModeTransitionSourceReadWitness.java":"58a58226b46f5f6b70f59ab53d661cc59c79744114ee5cef388e6e3fe4632170",
        "NativeOwnerControlPlane.java":"280f6614c9b24d2857f3286793bdae591eceb6f325de3a528880ffbc5bc1e9b2",
    }
    diff="".join(difflib.unified_diff(before.splitlines(keepends=True),text.splitlines(keepends=True),n=0))
    assert hashlib.sha256(diff.encode()).hexdigest()==expected[name], "A1-616 support-only delta changed"
    return before

def without_a1_603_ui_only_delta(name, text):
    """Pin the exact passive UI observer addition before the older audio audit.
    This does NOT waive the existing comparison: any byte change in either
    observer outside this reviewed delta fails, and all old assertions run on
    the exact restored checkpoint.
    """
    import difflib, hashlib
    text=without_a1_616_support_only_delta(name,text)
    # A1-615 adds bounded diagnostic route/key evidence ONLY to the legacy
    # durable export. Returned OPEN/READ strings and UI/audio proof stay intact.
    a1614=old(J+name,"4077aa1765f373f24d456d14b55533ad5f9ba2b7")
    provenance_delta="".join(difflib.unified_diff(a1614.splitlines(keepends=True),
                                        text.splitlines(keepends=True),n=0))
    provenance_expected={
        "ModeTransitionSourceReadWitness.java":"83c06b587c93e7e8f72e5a4e12c89f7cbb7a3993dbd80ebb9199d9c3a529f36a",
        "ExitCallsiteWitness.java":"ec886abc09d07c55992d7b05f53597e414d1cf3c015740807300beb5707c056f",
    }
    assert hashlib.sha256(provenance_delta.encode()).hexdigest()==provenance_expected[name], "A1-615 exact diagnostic-only delta changed"
    text=a1614
    # A1-613 isolates only the new UI playback observation in explicit STOP.
    # Pin this entire reviewed delta, then run all historical audio audits unchanged.
    a1611=old(J+name,"01b924b82c64060a381fc532ee7fcb378867bc47")
    stop_delta="".join(difflib.unified_diff(a1611.splitlines(keepends=True),
                                         text.splitlines(keepends=True),n=0))
    stop_expected={
        "ModeTransitionSourceReadWitness.java":"ff1ed980e0b32618dc9ee837373d1a3ed8a025bcb0719c97619a0e7e2c92657e",
        "ExitCallsiteWitness.java":"7eff53c9c8e22ffcbd0285aef137cc3e54955965d2d813d74037081e8673e3ce",
    }
    assert hashlib.sha256(stop_delta.encode()).hexdigest()==stop_expected[name], "A1-613 exact STOP UI isolation delta changed"
    text=a1611
    # A1-611 consumes the existing selected-playback latch only for status.
    # Pin the complete reviewed delta before all A1-610/609 and older checks.
    a1610=old(J+name,"af6e20949841047a9f87c8911c4866eaa1801ca1")
    display_delta="".join(difflib.unified_diff(a1610.splitlines(keepends=True),
                                             text.splitlines(keepends=True),n=0))
    display_expected={
        "ModeTransitionSourceReadWitness.java":"2abc355cdaabd9bd64025ff9b5f40d1091bcad002c69c6d2d415875fff32de52",
        "ExitCallsiteWitness.java":"cccee704dc5769a93f420a32771d70df7b853b33b78ea0bebe9c5c0dab68f45a",
    }
    assert hashlib.sha256(display_delta.encode()).hexdigest()==display_expected[name], "A1-611 exact presentation-only delta changed"
    text=a1610
    # A1-609/610 add exact selected-source action and UI-only audio provenance.
    # Pin this specific reviewed delta, then run all older checkpoints unchanged.
    a1608=old(J+name,"4aded77e4a852e55d8541a88f8f616e263caba9d")
    current_delta="".join(difflib.unified_diff(a1608.splitlines(keepends=True),
                                             text.splitlines(keepends=True),n=0))
    current_expected={
        "ModeTransitionSourceReadWitness.java":"3a1f3e0f0011c387ca519683e5f62777c1cb096ed35951d053d7688b6f86419a",
        "ExitCallsiteWitness.java":"f61678556b6dd967a75dafa2603a07aa6212a7010a70a63a1f87329ed601aeb4",
    }
    assert hashlib.sha256(current_delta.encode()).hexdigest()==current_expected[name], "A1-609/610 exact delta changed"
    text=a1608
    # A1-607 adds only passive presentation attribution and wake-ups.
    # Keep the older A1-606 / A1-604 / A1-603 exact source checks intact.
    a1606=old(J+name,"9e4a2769e02437a0d1a7bcec596d91e0d2e7ce7d")
    read_delta="".join(difflib.unified_diff(a1606.splitlines(keepends=True),
                                         text.splitlines(keepends=True),n=0))
    read_expected={
        "ModeTransitionSourceReadWitness.java":"20ad0ac46869945e83f50a69c860ba8c7dc8dcfaccdc348b15643a1d5a77e3f7",
        "ExitCallsiteWitness.java":"4823bc0f9372b44f68d238f607e428326636d4bdb8fd9d0eba17e446f429f723",
    }
    assert hashlib.sha256(read_delta.encode()).hexdigest()==read_expected[name], "A1-607 UI-only delta changed"
    text=a1606
    # A1-606 retains unresolved exact-ID moderation across selection changes.
    # Pin only this reviewed UI delta; A1-604 and all older assertions still run.
    a1604=old(J+name,"fdc83d35fb8afd21bc1c75cb31b5734745e56a70")
    reselection_delta="".join(difflib.unified_diff(a1604.splitlines(keepends=True),
                                         text.splitlines(keepends=True),n=0))
    reselection_expected={
        "ModeTransitionSourceReadWitness.java":"2575ff7c3b87f12c47957dff09094c4a674699576e2869ae158b89c52cc3e347",
        "ExitCallsiteWitness.java":"f42318c23e5e9f39995fa0eb040b91b61327a370bc71da6e2710d41bf475c28a",
    }
    assert hashlib.sha256(reselection_delta.encode()).hexdigest()==reselection_expected[name], "A1-606 UI-only delta changed"
    text=a1604
    # A1-604 adds only an observed-moderation UI transition guard. Pin its
    # delta independently and run the unchanged A1-603 and older audits.
    a1603=old(J+name,"56dd3152b7f59de90384724dcf29ab73bcc0878f")
    approval_delta="".join(difflib.unified_diff(a1603.splitlines(keepends=True),
                                         text.splitlines(keepends=True),n=0))
    approval_expected={
        "ModeTransitionSourceReadWitness.java":"084b33ddbd8646de47e29def96d4c80b4a36c49ef3efab7aab5f028251033e1d",
        "ExitCallsiteWitness.java":"f2af982fe770153f1c83d8fdf97338c93725183e770c80a26ec4bf7220e77c92",
    }
    assert hashlib.sha256(approval_delta.encode()).hexdigest()==approval_expected[name], "A1-604 UI-only delta changed"
    text=a1603
    baseline=old(J+name,"f68f83e4d2077cabb331c23fc6e4a96ead030e85")
    expected={
        "ModeTransitionSourceReadWitness.java":"c32afc0577688a31034d3925db30b11a797569b3a4aa796b41e6a869c066abc6",
        "ExitCallsiteWitness.java":"14be29a2f169b3e110d41ca96b7a6d61883d8b1320ae3683fd95cb365af991da",
    }
    delta="".join(difflib.unified_diff(baseline.splitlines(keepends=True),
                                         text.splitlines(keepends=True),n=0))
    assert hashlib.sha256(delta.encode()).hexdigest()==expected[name],         "A1-603 passive presentation delta changed"
    if name=="ExitCallsiteWitness.java":
        added=text.split("    // A1-603: UI-only wakeups",1)[1].split(
            "    private boolean isApprovedSourceSessionPlaying(",1)[0]
        for marker in ("inspectA1561OwnerCurrentSourceAtRead(",
                       "hasExactUiRead(", "isApprovedSourceSessionPlaying(session,false)",
                       "refreshApprovedPlaybackPresentation()"):
            assert marker in added, marker
        for forbidden in ("dispatchOnce(", "prepareRestore(", ".stop(", ".play(",
                          ".seekTo(", "postDelayed(", "customerGet(", "customerPost("):
            assert forbidden not in added, forbidden
    return baseline


def without_a1_609_renderer_delta(text):
    import difflib, hashlib
    baseline=old(J+"NativeRendererStreamEvidence.java","4aded77e4a852e55d8541a88f8f616e263caba9d")
    delta="".join(difflib.unified_diff(baseline.splitlines(keepends=True),
                                      text.splitlines(keepends=True),n=0))
    assert hashlib.sha256(delta.encode()).hexdigest()=="dac7e142bedffdb76de7d71c5675c266cd00e5366a4cb60dbf5899ad5ef1a6a0", "A1-609 exact renderer read-only delta changed"
    return baseline


def without_a1_598_approved_source_refresh(text):
    """Strip the isolated A1-598 same-song publication handler ONLY for historical
    A1-495 golden comparison; the complete new handler is checked separately.
    Original FileInfo, Cipher, Start/Stop and decoder calls must remain exact.
    """
    # This marker is a literal Java source line, not a regular expression.
    begin="    // A1-598: only the exact already-selected song whose audio has JUST\n"
    end="    private final Object ownerRestoreLock=new Object();"
    assert text.count(begin)==1 and text.count(end)==1
    start=text.index(begin)
    stop=text.index(end,start)
    added=text[start:stop]
    for marker in (
        "NativeApprovedSongSourceRefreshGate",
        "onApprovedSourceStatusChanged()",
        "whenCurrentTrackAudioReady(exact",
        "prepareRestore(attempt.session,attempt.song)",
        "armFreshPublisherSourceReload(attempt.exactIdB)",
        "hasSelectedCelikomPositiveRead(",
        "isOriginalPositionRestored(",
        "CANCELLED_CHANGED_SOURCE_OR_OWNER",
    ):
        assert marker in added, marker
    for forbidden in (
        "CelikomOwnedRestartRequest", ".stop();", "clearCache(",
        "restoreAtStop(", "ownerManualStopped=false",
        "OWNER_ALT_PCM", "CelikoFileInfoResponsePatcher",
    ):
        assert forbidden not in added, forbidden
    text=text[:start]+text[stop:]
    before=(
        "                    NativeCelikomBackgroundPresence approvedBackground=\n"
        "                        NativeCelikomBackgroundPresence.ensure(\n"
        "                            activity.getApplicationContext(),ownerControl(activity),\n"
        "                            CURRENT_CUSTOMER_SONG);\n"
        "                    approvedRefreshBackground=approvedBackground;\n"
        "                    approvedRefreshContext=activity.getApplicationContext();\n"
        "                    approvedBackground.addListener(approvedRefreshListener);\n"
        "                    syncCustomerSongState();"
    )
    after=(
        "                    NativeCelikomBackgroundPresence.ensure(\n"
        "                        activity.getApplicationContext(),ownerControl(activity),\n"
        "                        CURRENT_CUSTOMER_SONG);\n"
        "                    syncCustomerSongState();"
    )
    assert text.count(before)==1
    return text.replace(before,after,1)


def without_a1_571_submission_proof_latch(text):
    """Remove only the additive ID-B proof cache/capture before the historical audio golden comparison."""
    cache = (
        "    private static final Object CURRENT_IDB_SUBMISSION_PROOF_LOCK = new Object();\n"
        "    private static NativeIdBCurrentSongIdentity.Proof currentIdBSubmissionProof;\n"
        "    private static long currentIdBSubmissionProofAtMs;\n"
    )
    if text.count(cache) != 1:
        raise AssertionError("A1-571 ID-B proof cache block changed unexpectedly")
    text = text.replace(cache, "", 1)
    # A1-582 status-only proof is additive and cannot touch audio or POST.
    status_cache = (
        "    private static final NativeIdBStatusReadLatch CURRENT_IDB_STATUS_READ =\n"
        "        new NativeIdBStatusReadLatch();\n"
    )
    if text.count(status_cache) != 1:
        raise AssertionError("A1-582 status-only latch missing or modified")
    text = text.replace(status_cache, "", 1)

    start = text.index(
        "    static NativeIdBCurrentSongIdentity.Proof captureCurrentIdBContributionProof("
    )
    end = text.index("    private static String recordA1562SignedReadJoin(", start)
    text = text[:start] + text[end:]

    callback_marker = text.index(
        "            emitA1513IdBCurrentPeriodWitness(period,source,identity,selectedMediaItem);"
    )
    callback_start = text.index("        if(selectedMediaItem!=null) {", callback_marker)
    callback_end = text.index(
        "        String idbBindStatus=tryBindA1512LateIdBForCurrentSource(",
        callback_start
    )
    text = text[:callback_start] + text[callback_end:]
    return text


def without_a1_509_and_a1_511_diagnostic_additions(text):
    """Remove only exact read-only A1-509/A1-511/A1-562 additions before the A1-495 golden comparison."""
    def replace_once(value,before,after="",label="A1-509 block"):
        count=value.count(before)
        if count!=1:
            raise AssertionError(f"{label}: expected one exact block, found {count}")
        return value.replace(before,after,1)

    text=replace_once(text,
"""    // A1-562: one bounded main-loop scheduler rechecks only weak pending ID-B tuples.
    // It never observes or changes audio, and stops when the bounded pending set is empty.
    private static final android.os.Handler A1562_PENDING_READ_HANDLER =
        new android.os.Handler(android.os.Looper.getMainLooper());
    private static final A1562PendingSourceReadWakeup A1562_PENDING_READ_WAKEUP =
        new A1562PendingSourceReadWakeup(
            (task,delayMs)->A1562_PENDING_READ_HANDLER.postDelayed(task,delayMs),
            ()->android.os.SystemClock.elapsedRealtime(),
            now->{
                A1513IdBReadOnlyWitness.PendingSourceRead[] pending=
                    STAGE_B_AUDIO.snapshotA1562PendingSourceReads(now);
                emitA1562PendingReadLedgerDiagnostics();
                return pending;
            },
            (pending,now)->recheckA1562PendingSourceRead(
                pending,now,"BOUNDED_HANDLER_RECHECK"));
""",label="A1-562 bounded pending read scheduler")
    # A1-530 is diagnostics only. Remove its exact additive hook calls
    # before the historical A1-495 byte-for-byte Golden behavior audit.
    # This preserves the Golden assertion rather than weakening it.
    # A1-548 adds read-only session/Child context only. Strip only these exact
    # additive calls and helper bodies before the unchanged A1-495 golden compare.
    text=replace_once(text,
"""                                    A1530IdBSessionAudit.observeChildLifecycleContext(
                                        source,setter!=null&&setter.length>4
                                            &&setter[4] instanceof Long
                                                ?((Long)setter[4]).longValue():-1L,
                                        idbChildCreatorWrapper,originalChild,chain.getArg(2),derivedChildOf6,
                                        chain.getArg(1),idbOriginalFactory,
                                        "POST_RETURN",idbPreProofStatus,idbPreProofReason,
                                        idbPostProofStatus,idbPostProofReason,
                                        idbChildBirthStatus,idbSignedChildCallProof!=null);
""",label="A1-548 Child lifecycle context")
    text=replace_once(text,
"""                        Object idbChildCreatorWrapper=null;
""",label="A1-548 creator wrapper local")
    text=replace_once(text,
"""                            if(creator!=null && creator.length>0)idbChildCreatorWrapper=creator[0];
""",label="A1-548 creator wrapper capture")
    text=replace_once(text,
"""                                                +";child_token="+currentPeriodObjectToken(derivedChildOf6)
                                                +";creator_wrapper_token="+currentPeriodObjectToken(idbChildCreatorWrapper));
""",
"""                                                +";child_token="+currentPeriodObjectToken(derivedChildOf6));
""",label="A1-548 creator wrapper event field")
    text=replace_once(text,
"""                        recordA1548SessionPlaybackContext(session,active,selected,candidate,
                            "SET_PLAYBACK_STATE_CALLBACK");
""",label="A1-548 playback callback snapshot")
    text=replace_once(text,
"""        recordA1548SessionPlaybackContext(session,session!=null,session!=null,null,
            "CURRENT_SESSION_SELECTED");
""",label="A1-548 selected session snapshot")
    start=text.index("    /** Read-only snapshot: captures an existing MediaSession position")
    end=text.index("    private void publishCurrentCustomerMediaSession(Object session,",start)
    text=text[:start]+text[end:]

    text=replace_once(text,
"""                    A1530IdBSessionAudit.observeSelectedDataSource(
                        period,source,identity==null?-1L:identity.setterEpoch,
                        idbRead[1],(String)idbRead[0]);
""",label="A1-530 selected DataSource observer")
    text=replace_once(text,
"""                                    A1530IdBSessionAudit.observeChild(
                                        source,setter!=null&&setter.length>4
                                            &&setter[4] instanceof Long
                                                ?((Long)setter[4]).longValue():-1L,
                                        originalChild,chain.getArg(2),derivedChildOf6,
                                        chain.getArg(1),idbOriginalFactory,
                                        idbChildBirthStatus,idbSignedChildCallProof!=null);
""",label="A1-530 child-birth observer")
    text=replace_once(text,
"""                // A1-530 has its own bounded retained section; unaffected by
                // the main session tail or priority log eviction.
                A1530IdBSessionAudit.writeTo(output);
""",label="A1-530 diagnostic-only export")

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

    # A1-512 read-only ID-B diagnostics are normalized out separately; all
    # product/core contracts remain compared byte-for-byte after this removal.
    start=text.index("    // A1-512 critical owner-only archive")
    end=text.index("    // Media3 Timeline's signed contract",start)
    text=text[:start]+"\n"+text[end:]

    text=replace_once(text,
"""                                            recordA1512IssuerCandidate(issuerTrackId);
                                            reconcileA1512LateIdBForLiveCurrentSource();
""",label="A1-512 FileInfo issuer capture")
    text=replace_once(text,
"""                output.write((currentPeriodSourceIdCoverageLine()+"\\n")
                    .getBytes(StandardCharsets.UTF_8));
""",label="A1-512 coverage summary export")
    text=replace_once(text,
"""                writeA1512CriticalArchive(output);
""",label="A1-512 critical archive export")

    text=replace_once(text,
"""import java.util.ArrayList;
""",label="A1-512 collection import")

    # A1-511 additions are deliberately normalized out only for the historical
    # A1-495 golden comparison; their exact files are checked separately below.
    text=replace_once(text,
"""    // A1-511: exact current Period -> Source -> creator Track -> public ID.
    // Read-only, bounded and separate from ID-A/status/CTA state.
    private static final String CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_BUILD =
        "A1_511_CURRENT_PERIOD_SOURCE_CREATOR_ID_20261223";
    private static final Object CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_LOCK = new Object();
    private static final Set<String> CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_KEYS =
        new HashSet<>();
    private static int currentPeriodSourceIdDiagnosticEvents;
    private static final int MAX_CURRENT_PERIOD_SOURCE_ID_DIAGNOSTIC_EVENTS = 192;
""",label="A1-511 bounded diagnostics constants")

    # A1-562 late retry is read-only ID-B evidence; normalize it out of
    # the historical golden-audio comparison after its exact-source checks.
    text=replace_once(text,
"""                Object[] idbRead=null;
""",label="A1-562 pending-read callback scratch")
    text=replace_once(text,
"""                    idbRead=STAGE_B_AUDIO
                        .recordA1513IdBSelectedCurrentPeriodRead(period,source,identity);
""",
"""                    Object[] idbRead=STAGE_B_AUDIO
                        .recordA1513IdBSelectedCurrentPeriodRead(period,source,identity);
""",label="A1-562 callback local read scope")
    text=replace_once(text,
"""                // A1-562 retry is woken by this exact live renderer read. Its proof
                // must match the earlier positive DataSource.read by object identity;
                // selectedMediaItem is deliberately not passed into the proof.
                Object lateReadDataSource=idbRead!=null?idbRead[1]
                    :(identity==null?null:
                        STAGE_B_AUDIO.linkedSourceInstanceForCreatorOrBeta(
                            identity.wrapper,source));
                retryA1562PendingReadForCurrentRendererSource(
                    period,source,identity,lateReadDataSource);
                // Publish the current-period join after any exact late A1-562
                // proof so the same renderer read can consume the new ID-B join.
""",label="A1-562 late pending-read retry and report order")

    text=replace_once(text,
"""            NATIVE_RENDERER_EVIDENCE.setCurrentPeriodSourceProbe((period,source,selectedMediaItem) -> {
                String relation=STAGE_B_AUDIO.classifyMode1CurrentPeriodSource(source);
                emitMode0Once("AUDIO_CHROMA120_MODE1_CURRENT_SOURCE",
                    "ACTIVE_PERIOD",relation);
                StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
                    STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source);
                // A1-516's prepared-period witness is recorded only when an
                // actually selected MediaItem from this exact renderer read exists.
                if(selectedMediaItem!=null) {
                    Object[] idbRead=STAGE_B_AUDIO
                        .recordA1513IdBSelectedCurrentPeriodRead(period,source,identity);
                    emitA1513IdBDiagnostic("A1_516_IDB_SELECTED_READ_DATASOURCE",
                        "status="+safeDiagnosticToken((String)idbRead[0])
                        +";period_token="+currentPeriodObjectToken(period)
                        +";source_token="+currentPeriodObjectToken(source)
                        +";selected_media_item_token="+currentPeriodObjectToken(selectedMediaItem)
                        +";data_source_token="+currentPeriodObjectToken(idbRead[1])
                        +";setter_epoch="+(identity==null?-1L:identity.setterEpoch));
                }
                emitCurrentPeriodSourceTrackIdJoin(
                    period,source,identity,relation,selectedMediaItem,lateReadDataSource);
            });""",
"""            NATIVE_RENDERER_EVIDENCE.setCurrentPeriodSourceProbe(source -> {
                String relation=STAGE_B_AUDIO.classifyMode1CurrentPeriodSource(source);
                emitMode0Once("AUDIO_CHROMA120_MODE1_CURRENT_SOURCE",
                    "ACTIVE_PERIOD",relation);
            });""",label="A1-511 current Period read-only callback")

    # A1-586 captures ONLY passive period/child object references at the
    # already-existing original A1-513 callbacks. Require exact snippets
    # before removing them for the old frozen A1-495 byte-level comparison.
    # This never permits changes to renderer, PCM, Source, grants or POST.
    text=replace_once(text,
"""                        rememberA1586Reference(A1_586_PERIOD_REFS,
                            source,period,generation);
""",label="A1-586 status-only period candidate")
    text=replace_once(text,
"""                                    if(idbSignedChildCallProof!=null
                                            &&idbChildBirthStatus!=null
                                            &&idbChildBirthStatus.startsWith("CHILD_BIRTH_STORED")
                                            &&setter!=null&&setter.length>4
                                            &&setter[4] instanceof Long)
                                        rememberA1586Reference(A1_586_CHILD_REFS,
                                            source,derivedChildOf6,
                                            ((Long)setter[4]).longValue());
""",label="A1-586 status-only derived child candidate")

    # Strip A1-513-only read-only callback wiring from the historical A1-495 comparison.
    text=replace_once(text,
"""                        String idbPreparedStatus=STAGE_B_AUDIO.recordA1513IdBPreparedPeriod(
                            period,source,track,album,originalDataSourceCandidate,generation);
                        emitA1513IdBDiagnostic("A1_513_IDB_PREPARED_PERIOD",
                            "status="+safeDiagnosticToken(idbPreparedStatus)
                            +";period_token="+currentPeriodObjectToken(period)
                            +";source_token="+currentPeriodObjectToken(source)
                            +";track_token="+currentPeriodObjectToken(track)
                            +";album_token="+currentPeriodObjectToken(album)
                            +";data_source_token="+currentPeriodObjectToken(originalDataSourceCandidate)
                            +";setter_epoch="+generation);
""",label="A1-513 prepared period observer")
    text=replace_once(text,
"""                        StageBAudioEvidence.OriginalChildCallProof idbSignedChildCallProof=null;
""",label="A1-513 child proof declaration")
    text=replace_once(text,
"""                        String idbPreProofStatus="NOT_ATTEMPTED";
                        String idbPreProofReason="NOT_ATTEMPTED";
                        String idbPostProofStatus="NOT_ATTEMPTED";
                        String idbPostProofReason="NOT_ATTEMPTED";
""",label="A1-547 child proof phase diagnostics")
    text=replace_once(text,
"""                                        String[] idbProofReason=new String[]{"EXACT_LEGACY_CHILD_PROOF"};
""",label="A1-516 ID-B-only child proof diagnostic scratch")
    text=replace_once(text,
"""                                        idbPreProofStatus=idbSignedChildCallProof==null?"UNAVAILABLE":"EXACT";
                                        idbPreProofReason=idbProofReason[0];
""",label="A1-547 pre-call proof phase status")
    text=replace_once(text,
"""                                        if("EXACT_SUCCESSFUL_SETTER_ALBUM".equals(albumBridge)) {
                                            signedChildCallProof=STAGE_B_AUDIO
                                                .pinExactOriginalChildCallProof(
                                                    albumBridge,item,descriptor,
                                                    NATIVE_RENDERER_EVIDENCE
                                                        .exactOriginalSetterGenerationAtMode0(
                                                            captured));
                                            idbSignedChildCallProof=signedChildCallProof;
                                        }
                                        // Reuse the already exact legacy proof when
                                        // available; run the independent ID-B bridge
                                        // only when the legacy publisher-ID gate cannot
                                        // provide a proof for this successful setter.
                                        if(idbSignedChildCallProof==null) {
                                            Object[] idbSetter=NATIVE_RENDERER_EVIDENCE
                                                .exactOriginalSetterGenerationAtMode0(captured);
                                            idbSignedChildCallProof=STAGE_B_AUDIO
                                                .pinA1513IdBOriginalChildCallProof(
                                                    item,descriptor,idbSetter,idbProofReason);
                                        }
                                        emitA1513IdBDiagnostic("A1_513_IDB_CHILD_CALL_PROOF",
                                            "status="+(idbSignedChildCallProof!=null?"EXACT":"UNAVAILABLE")
                                            +";reason="+safeDiagnosticToken(idbProofReason[0])
                                            +";parent_item_token="+currentPeriodObjectToken(item)
                                            +";descriptor_token="+currentPeriodObjectToken(descriptor)
                                            +";setter_epoch="+(idbSignedChildCallProof!=null
                                                ?idbSignedChildCallProof.generation:-1L));
""",
"""                                        if("EXACT_SUCCESSFUL_SETTER_ALBUM".equals(albumBridge))
                                            signedChildCallProof=STAGE_B_AUDIO
                                                .pinExactOriginalChildCallProof(
                                                    albumBridge,item,descriptor,
                                                    NATIVE_RENDERER_EVIDENCE
                                                        .exactOriginalSetterGenerationAtMode0(
                                                            captured));
""",label="A1-513 child proof capture")
    post_start=text.index("""                                // ID-B-only post-return retry.""")
    post_end=text.index("""                                if(!sameEpoch)""",post_start)
    text=text[:post_start]+text[post_end:]
    text=replace_once(text,
"""                                // ID-B records the historical child proof even if a
                                // newer prefetch has already advanced the live epoch.
                                // Its own setter/frame references are checked exactly;
                                // the existing A1-512 birth path above remains unchanged.
                                if(derivedChildOf6!=null) {
                                    Object idbOriginalFactory=Native120Mode0Ir8ChildBridge
                                        .originalFactoryOfExactChild(
                                            loader,originalChild,derivedChildOf6);
                                    String idbChildBirthStatus=STAGE_B_AUDIO.recordA1513IdBChildBirth(
                                        originalChild,chain.getArg(2),derivedChildOf6,
                                        chain.getArg(1),idbOriginalFactory,setter,
                                        idbSignedChildCallProof,chain.getArg(0),chain.getArg(3));
                                    emitA1513IdBDiagnostic("A1_513_IDB_CHILD_BIRTH",
                                        "status="+safeDiagnosticToken(idbChildBirthStatus)
                                        +";child_token="+currentPeriodObjectToken(originalChild)
                                        +";parent_item_token="+currentPeriodObjectToken(chain.getArg(2))
                                        +";derived_item_token="+currentPeriodObjectToken(derivedChildOf6)
                                        +";descriptor_token="+currentPeriodObjectToken(chain.getArg(1))
                                        +";factory_token="+currentPeriodObjectToken(idbOriginalFactory)
                                        +";source_token="+currentPeriodObjectToken(source)
                                        +";track_token="+currentPeriodObjectToken(
                                            setter!=null&&setter.length>1?setter[1]:null)
                                        +";wrapper_token="+currentPeriodObjectToken(
                                            setter!=null&&setter.length>0?setter[0]:null)
                                        +";setter_epoch="+(setter!=null&&setter.length>4
                                            &&setter[4] instanceof Long
                                                ?((Long)setter[4]).longValue():-1L)
                                        +";idb_call_proof="+(idbSignedChildCallProof!=null?"EXACT":"UNAVAILABLE")
                                        +";proof_epoch_matches_setter="+(
                                            idbSignedChildCallProof!=null&&setter!=null
                                            &&setter.length>4&&setter[4] instanceof Long
                                            &&((Long)setter[4]).longValue()
                                                ==idbSignedChildCallProof.generation?"YES":"NO"));
                                }
""",label="A1-513 child birth observer")
    text=replace_once(text,
"""                                            String idbIssuerStatus=
                                                STAGE_B_AUDIO.recordA1513IdBIssuerEvidence(issuerTrackId);
                                            emitA1513IdBDiagnostic("A1_513_IDB_ISSUER_EVIDENCE",
                                                "status="+safeDiagnosticToken(idbIssuerStatus)
                                                +";id="+(issuerTrackId instanceof String
                                                    ?publicTrackIdDiagnosticText((String)issuerTrackId):"NONE"));
""",label="A1-513 issuer evidence observer")

    # A1-556's premature read-only Track-field probe was removed when the
    # current-period join began reusing the already selected MediaItem.
    # Strip the old block only when comparing a historical source snapshot.
    marker="                                            Object[] currentSourceWitness=\n"
    if marker in text:
        start=text.index(marker)
        end=text.index("                                            fileInfoCall = true;\n",start)
        text=text[:start]+text[end:]
    text=replace_once(text,
"""        String idbProducerStatus=STAGE_B_AUDIO.recordA1513IdBProducerFrame(
            frame.mediaItem,frame.ownerEpoch,frame.callSequence);
        emitA1513IdBDiagnostic("A1_513_IDB_PRODUCER_FRAME",
            "status="+safeDiagnosticToken(idbProducerStatus)
            +";media_item_token="+currentPeriodObjectToken(frame.mediaItem)
            +";owner_epoch="+frame.ownerEpoch
            +";call_sequence="+frame.callSequence);
""",label="A1-513 producer frame observer")
    text=replace_once(text,
"""                output.write((a1513IdbReadOnlyCoverageLine()+"\\n")
                    .getBytes(StandardCharsets.UTF_8));
""",label="A1-513 coverage export")
    return text

def without_a1_574_suggest_post_response_changes(current, baseline):
    """Allow only the additive Suggest POST response parser; keep every other owner method byte-identical."""
    def block(text, start_marker, end_marker):
        start=text.index(start_marker)
        end=text.index(end_marker,start)
        return start,end,text[start:end]

    c_start,c_end,_=block(current,"    void requestTrack(","    private static boolean safeLabel(")
    _,b_end,b_block=block(baseline,"    void requestTrack(","    private static boolean safeLabel(")
    current=current[:c_start]+b_block+current[c_end:]

    c_start,c_end,_=block(current,"    private String submitTrackMultipart(","    /** Customer data APIs")
    _,b_end,b_block=block(baseline,"    private void submitTrackMultipart(","    /** Customer data APIs")
    current=current[:c_start]+b_block+current[c_end:]

    marker="    static final class TrackRequestResponse {"
    start=current.index(marker)
    end=current.index("    private static final class HttpRejected extends IOException {",start)
    current=current[:start]+current[end:]
    return current


class A1495(unittest.TestCase):
    def test_scoped_java_and_golden_audio(self):
        changed=set(git("diff","--name-only",GOLDEN,"HEAD").splitlines())
        java={p for p in changed if p.startswith(J)}
        expected={J+n+".java" for n in (
            "NativeCelikomWebPanel","ExitCallsiteWitness",
            "NativeYandexTrackLink","NativeCelikomNotification",
            "NativeOwnerUpdateCenter","NativeOwnerControlPlane","NativeRendererStreamEvidence",
            "NativeSourceBatchTrace","StageBAudioEvidence",
            "A1513IdBReadOnlyWitness","NativeExoFactoryProductWitness",
            "A1530IdBSessionAudit","NativeCelikomBackgroundPresence",
            "NativeIdBCurrentSongIdentity","NativeIdBSubmissionWait",
            "NativeTrackContributionPresence","NativeOwnerSession",
            "NativeSuggestionReceiptScope","NativeIdBStatusReadLatch",
            "NativeApprovedSongSourceRefreshGate","ModeTransitionSourceReadWitness",
            "DiagnosticSessionBuffer","NativeSupportEvidence")}
        self.assertEqual(java,expected)
        self.assertEqual(git("rev-parse","HEAD:"+J+"NativeSupportEvidence.java"),
                         "45e6b43c23cf6c846ff35881b5a99fdf78c5cf96")
        # A1-614: exact reviewed export-only change. All prior playback,
        # ID-A/ID-B, UI and owner-control comparisons below remain unchanged.
        self.assertEqual(git("rev-parse","0c539f121aa769682496dc6bee1d5e891af97eb0:"+J+"DiagnosticSessionBuffer.java"),
                         "99f6ac0d15215b4c1859c375b620fbe63d319f3d")
        self.assertEqual(git("rev-parse","HEAD:"+J+"DiagnosticSessionBuffer.java"),
                         "c42a3d046547792fa2356f159e8687071968c242")
        # A1-571 approves the exact account-scoped transient-proof submission integration.
        # The contribution store and bounded wait remain pinned to their prior approved sources.
        self.assertEqual(git("rev-parse","c801434390f22ffb376da7a36671d6557e4c1060:"+J+"NativeCelikomBackgroundPresence.java"),
                         "bec5463f67627d6571bc234eb745d25abf85bc8a")
        # A1-593 reviewed exact Upload GET reuse blob: never waive Golden pin.
        self.assertEqual(git("rev-parse","HEAD:"+J+"NativeCelikomBackgroundPresence.java"),
                         "aa59f61e8c0a00cc501742224cf3e959560186e6")
        self.assertEqual(source(J+"NativeIdBCurrentSongIdentity.java"),
                         old(J+"NativeIdBCurrentSongIdentity.java",
                             "cc13cd0c11faef85feb043f03eacc9f226fda477"))
        self.assertEqual(git("rev-parse","7020d6d:"+J+"NativeTrackContributionPresence.java"),
                         "2e1854a074fa461bef9c0a3a595e3c879fd9233b")
        # A1-593 adds only the verified audio-NONE upload accessor; pin the
        # entire reviewed replacement blob, not a permissive source pattern.
        self.assertEqual(git("rev-parse","HEAD:"+J+"NativeTrackContributionPresence.java"),
                         "3e8b4bb6d58fe04b774b422120619fa6f925a1c5")
        self.assertEqual(source(J+"NativeIdBSubmissionWait.java"),
                         old(J+"NativeIdBSubmissionWait.java",
                             "70e042c18dcef86d198ffd53e748c01e2a2bfc0c"))
        # These three are restored byte-for-byte to the owner-accepted 100.2 behavior.
        for name in ("NativeCurrentSong","NativeWindowSongPresence"):
            self.assertEqual(source(J+name+".java"),
                             old(J+name+".java","8b5f42e511df79c76ae6a33ea94d54d17fd93b5b"))
        owner_source=source(J+"NativeOwnerControlPlane.java")
        owner_baseline=old(J+"NativeOwnerControlPlane.java","8b5f42e511df79c76ae6a33ea94d54d17fd93b5b")
        self.assertEqual(without_a1_574_suggest_post_response_changes(
            without_a1_616_support_only_delta("NativeOwnerControlPlane.java",owner_source),
            owner_baseline),owner_baseline)
        self.assertIn("TrackRequestResponse.resolve(status,",owner_source)
        self.assertIn("connection.getErrorStream()",owner_source)
        self.assertIn('response.optBoolean("duplicate",false)',owner_source)
        self.assertEqual(git("merge-base",GOLDEN,"HEAD"),GOLDEN)
        self.assertEqual(git("merge-base",OWNER,"HEAD"),OWNER)
        self.assertEqual(source(J+"NativeModeAudioCacheKeyScope.java"),
                         old(J+"NativeModeAudioCacheKeyScope.java"))
        witness=without_a1_603_ui_only_delta("ModeTransitionSourceReadWitness.java",
            source(J+"ModeTransitionSourceReadWitness.java"))
        begin=witness.index("    /**\n     * Strictly passive confirmation:")
        end=witness.index("    /** Called only for a positive actual byte read;",begin)
        addition=witness[begin:end]
        for marker in ("hasSelectedCelikomPositiveRead(", "source.readObserved",
                       '"CELIKOM".equals(source.kind)',
                       "source.selectionGeneration==selectedGeneration",
                       "source.patchEpoch==expectedOwnerEpoch"):
            self.assertIn(marker,addition)
        for forbidden in (".play(", ".stop(", "chain.proceed(",
                          "reload.dispatchOnce(", ".seekTo("):
            self.assertNotIn(forbidden,addition)
        self.assertEqual(witness[:begin]+witness[end:],
                         old(J+"ModeTransitionSourceReadWitness.java",
                             "a9cb16b346c0d1a3b5522aae96317df505429979"))


        stage=source(J+"StageBAudioEvidence.java")
        stage=stage.replace(
            "    private final A1513IdBReadOnlyWitness a1513IdbReadOnlyWitness = new A1513IdBReadOnlyWitness();\n","")
        a1513_class_start=stage.index("    static final class A1513IdBMediaItemIdentity {")
        a1513_class_end=stage.index("    synchronized CurrentPeriodSourceTrackId inspectCurrentPeriodSourceTrackId(",a1513_class_start)
        stage=stage[:a1513_class_start]+stage[a1513_class_end:]
        a1513_methods_start=stage.index("    synchronized String recordA1513IdBIssuerEvidence(")
        a1513_methods_end=stage.index("    private OriginalMediaSourceItemLink uniqueOriginalMediaSourceItemLink(",a1513_methods_start)
        stage=stage[:a1513_methods_start]+stage[a1513_methods_end:]
        a1513_child_start=stage.index("    synchronized OriginalChildCallProof pinA1513IdBOriginalChildCallProof(")
        a1513_child_end=stage.index("    synchronized String rememberOriginalMode0ChildForLaterCurrentRead(",a1513_child_start)
        stage=stage[:a1513_child_start]+stage[a1513_child_end:]
        stage=stage.replace(
            "\n\n\n    synchronized String rememberOriginalMode0ChildForLaterCurrentRead(",
            "\n\n    synchronized String rememberOriginalMode0ChildForLaterCurrentRead(",1)
        stage_start=stage.index("    /**\n     * A1-511 read-only ID-B inspection")
        stage_end=stage.index("    private OriginalMediaSourceItemLink uniqueOriginalMediaSourceItemLink(",stage_start)
        inspection=stage.split("synchronized CurrentPeriodSourceTrackId inspectCurrentPeriodSourceTrackId(",1)[1].split(
            "    private OriginalMediaSourceItemLink uniqueOriginalMediaSourceItemLink(",1)[0]
        self.assertIn("A1-511 read-only ID-B inspection",stage)
        for forbidden in ("frames.add(","candidate.invalid=","candidate.successful=",
                          "markSuccessful(","NativeReplacementLifecycle",
                          "NativeTrackIdentityGate","onTrackChanged("):
            self.assertNotIn(forbidden,inspection)
        stage=stage[:stage_start]+stage[stage_end:]
        self.assertEqual(stage,old(J+"StageBAudioEvidence.java"))

        trace=source(J+"NativeSourceBatchTrace.java")
        # A1-556 moves the provisional Child-binding ledger into the dedicated
        # A1513 witness. Strip only the A1-518/A1-513 ID-B diagnostic methods
        # before comparing the unchanged A1-495 source and audio baseline.
        a1518_trace_start=trace.index("    /**\n     * A1-518 ID-B ONLY.")
        a1513_bridge_start=trace.index("    synchronized String sourceSetterAlbumBridgeForA1513IdB(",a1518_trace_start)
        trace=trace[:a1518_trace_start]+trace[a1513_bridge_start:]
        a1513_bridge_start=trace.index("    synchronized String sourceSetterAlbumBridgeForA1513IdB(")
        a1513_classifier_start=trace.index("    /**\n     * A1-513 ID-B read-only variant.",a1513_bridge_start)
        trace=trace[:a1513_bridge_start]+trace[a1513_classifier_start:]
        a1513_trace_start=trace.index("    /**\n     * A1-513 ID-B read-only variant.")
        a1513_trace_end=trace.index("    private String descriptorConstructorTrackRelation(",a1513_trace_start)
        trace=trace[:a1513_trace_start]+trace[a1513_trace_end:]
        trace=trace.replace(
            "\n\n\n    private String descriptorConstructorTrackRelation(",
            "\n\n    private String descriptorConstructorTrackRelation(",1)
        trace=trace.replace("import pro.celikom.yandex.nativehooklab.NativeGrantContract;\n","")
        trace_start=trace.index("    static final class SourceSetterIdentity {")
        trace_end=trace.index("    private final ArrayList<Frame> frames=new ArrayList<>();",trace_start)
        trace=trace[:trace_start]+trace[trace_end:]
        trace_start=trace.index("    /**\n     * A1-511 read-only lookup of a successful historical original setter")
        trace_end=trace.index("    /**\n     * Source/Track/Album matches across sessions",trace_start)
        trace=trace[:trace_start]+trace[trace_end:]
        self.assertEqual(trace,old(J+"NativeSourceBatchTrace.java"))

        renderer=without_a1_609_renderer_delta(source(J+"NativeRendererStreamEvidence.java"))
        renderer=renderer.replace(
            "interface CurrentPeriodSourceProbe { void observe(Object period,Object source,Object selectedMediaItem); }",
            "interface CurrentPeriodSourceProbe { void observe(Object period,Object source); }")
        renderer=renderer.replace(
            "interface CurrentPeriodSourceProbe { void observe(Object period,Object source); }",
            "interface CurrentPeriodSourceProbe { void observe(Object source); }")
        renderer=renderer.replace(
            "private Object observeSelectedMediaItemSameRead(Object engine,Object holder,Object source) {",
            "private void observeSelectedMediaItemSameRead(Object engine,Object holder,Object source) {")
        renderer=renderer.replace("        Object exactSelectedMediaItem=null;\n","")
        renderer=renderer.replace(
            "if(probe==null || engine==null)return null;",
            "if(probe==null || engine==null)return;")
        renderer=renderer.replace(
            "                selectedItemSlotChanged=inc(selectedItemSlotChanged);\n"
            "                return null;\n"
            "            }\n"
            "            // A stable SLOT_B pointer",
            "                selectedItemSlotChanged=inc(selectedItemSlotChanged);\n"
            "                return;\n"
            "            }\n"
            "            // A stable SLOT_B pointer")
        renderer=renderer.replace(
            "                selectedItemSlotChanged=inc(selectedItemSlotChanged);\n"
            "                return null;\n"
            "            }\n"
            "            probe.finalResult=true;",
            "                selectedItemSlotChanged=inc(selectedItemSlotChanged);\n"
            "                return;\n"
            "            }\n"
            "            probe.finalResult=true;")
        renderer=renderer.replace("            exactSelectedMediaItem=selected;\n","")
        renderer=renderer.replace("        return exactSelectedMediaItem;\n","")
        renderer=renderer.replace(
            "                Object selectedMediaItemSameRead=null;\n"
            "                if(activePeriodRead!=null\n"
            "                        && activePeriodRead.readonlyCurrentSource!=null\n"
            "                        && livePeriodSourceMatched>beforeSourceSame)\n"
            "                    selectedMediaItemSameRead=observeSelectedMediaItemSameRead(\n"
            "                        live.engine.get(),live.holder.get(),\n"
            "                        activePeriodRead.readonlyCurrentSource);",
            "                if(activePeriodRead!=null\n"
            "                        && activePeriodRead.readonlyCurrentSource!=null\n"
            "                        && livePeriodSourceMatched>beforeSourceSame)\n"
            "                    observeSelectedMediaItemSameRead(\n"
            "                        live.engine.get(),live.holder.get(),\n"
            "                        activePeriodRead.readonlyCurrentSource);")
        renderer=renderer.replace(
            "                            currentPeriodSourceProbe.observe(\n"
            "                                activePeriodRead.readonlyCurrentPeriod,\n"
            "                                activePeriodRead.readonlyCurrentSource,\n"
            "                                selectedMediaItemSameRead);",
            "                            currentPeriodSourceProbe.observe(\n"
            "                                activePeriodRead.readonlyCurrentPeriod,\n"
            "                                activePeriodRead.readonlyCurrentSource);")
        renderer=renderer.replace(
            "        // Current period's directly observed source and period for read-only\n"
            "        // identity diagnostics. Never passed to admission, identity or audio routing.\n"
            "        final Object readonlyCurrentSource,readonlyCurrentPeriod;",
            "        // Current period's directly observed source for read-only Timeline\n"
            "        // comparison. Never passed to admission, identity or audio routing.\n"
            "        final Object readonlyCurrentSource;")
        renderer=renderer.replace(
            "        ActivePeriodSourceRead(boolean selectedWh6Same,\n"
            "                ExactOriginalSourceRead exactLateSource,Object readonlyCurrentSource,\n"
            "                Object readonlyCurrentPeriod,int scopedAlbumReason) {",
            "        ActivePeriodSourceRead(boolean selectedWh6Same,\n"
            "                ExactOriginalSourceRead exactLateSource,Object readonlyCurrentSource,\n"
            "                int scopedAlbumReason) {")
        renderer=renderer.replace(
            "            this.readonlyCurrentSource=readonlyCurrentSource;\n"
            "            this.readonlyCurrentPeriod=readonlyCurrentPeriod;",
            "            this.readonlyCurrentSource=readonlyCurrentSource;")
        renderer=renderer.replace(
            "            selectedWh6SameAtRead,lateSource,readonlySource,\n"
            "            readonlySource==null?null:admissionObservedPeriod,scopedAlbumReason);",
            "            selectedWh6SameAtRead,lateSource,readonlySource,scopedAlbumReason);")
        renderer=renderer.replace(
            "                            currentPeriodSourceProbe.observe(\n"
            "                                activePeriodRead.readonlyCurrentPeriod,\n"
            "                                activePeriodRead.readonlyCurrentSource);",
            "                            currentPeriodSourceProbe.observe(\n"
            "                                activePeriodRead.readonlyCurrentSource);")

        # A1-561 adds only a read-only diagnostic method. Strip that exact
        # addition before the frozen A1-495 renderer comparison; all existing
        # renderer behavior remains byte-for-byte protected by the old test.
        probe_start=renderer.index(
            "    /**\n     * A1-561 diagnostic only: evaluate the SAME signed original Player/Source")
        probe_end=renderer.index(
            "    synchronized String ownerSelectedPeriodStatus(",probe_start)
        a1561_probe=renderer[probe_start:probe_end]
        for marker in ("inspectA1561OwnerCurrentSourceAtRead(",
                       "ownerSelectedPeriodStatus(engine,holder,source)",
                       "originalPlayerEngineField.get(player)!=engine"):
            self.assertIn(marker,a1561_probe)
        for forbidden in (".invoke(", "ownerOriginalSourceSetter.invoke(",
                          "ownerExactPlayerStop.invoke(", "armApproved(",
                          "selectedItemSourceHook="):
            self.assertNotIn(forbidden,a1561_probe)
        renderer=renderer[:probe_start]+renderer[probe_end:]
        self.assertEqual(renderer,old(J+"NativeRendererStreamEvidence.java"))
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
        actual=without_a1_603_ui_only_delta("ExitCallsiteWitness.java",
            source(J+"ExitCallsiteWitness.java"))
        actual=without_a1_598_approved_source_refresh(actual)
        actual=without_a1_571_submission_proof_latch(actual)
        # Strip only the exact additive first-read logging route before
        # comparing the original audio/owner callsite contract.
        audit_start=actual.index(
            "    /**\n     * A1-561 diagnostic at the existing FIRST POSITIVE Exo DataSource read.")
        audit_end=actual.index(
            "    private static void emitA1513IdBDiagnostic(",audit_start)
        audit=actual[audit_start:audit_end]
        self.assertIn("A1_561_FIRST_POSITIVE_READ_OWNER_JOIN",audit)
        self.assertIn("linkedSourceInstanceForCreatorOrBeta(wrapper,source)",audit)
        self.assertNotIn("recordA1512IdBJoin(",audit)
        self.assertNotIn("invoke(",audit)
        actual=actual[:audit_start]+actual[audit_end:]
        old_read=('                                    if(a1476Read!=null)\n'
                  '                                        emit("A1_476_FIRST_POSITIVE_READ","EXO_DATASOURCE",a1476Read);')
        new_read=('                                    if(a1476Read!=null) {\n'
                  '                                        emit("A1_476_FIRST_POSITIVE_READ","EXO_DATASOURCE",a1476Read);\n'
                  '                                        // A1-561: one read-only owner/Source correlation for\n'
                  '                                        // the same bounded first positive read. No audio edits.\n'
                  '                                        try {\n'
                  '                                            emitA1561FirstPositiveSourceJoin(\n'
                  '                                                chain.getThisObject(),a1476Read);\n'
                  '                                        } catch(Throwable ignored) { }\n'
                  '                                    }')
        self.assertIn(new_read,actual)
        actual=actual.replace(new_read,old_read,1)
        self.assertIn('PUBLIC_TRACK_ID_DIAGNOSTIC_BUILD',actual)
        self.assertIn('event=A1_PUBLIC_TRACK_ID_CANDIDATE',actual)
        self.assertEqual(without_a1_509_and_a1_511_diagnostic_additions(actual),expected)
    def test_a1_513_idb_witness_is_wired_to_existing_read_only_callbacks(self):
        exit_source=source(J+"ExitCallsiteWitness.java")
        stage=source(J+"StageBAudioEvidence.java")
        renderer=without_a1_609_renderer_delta(source(J+"NativeRendererStreamEvidence.java"))
        self.assertIn("A1_571_IDB_SUBMISSION_PROOF_LATCHED",exit_source)
        self.assertIn("captureCurrentIdBContributionProofAtRendererRead(",exit_source)
        self.assertIn("media_item_revalidation=NOT_REQUIRED",exit_source)
        self.assertIn(
            "setCurrentPeriodSourceProbe((period,source,selectedMediaItem) ->",
            exit_source)
        self.assertIn(
            "classifyA1513IdBCurrentPeriodItem(",
            stage)
        for marker in (
            "recordA1513IdBChildBirth(",
            "recordA1513IdBPreparedPeriod(",
            "recordA1513IdBIssuerEvidence(",
            "recordA1513IdBProducerFrame(",
            "emitA1513IdBCurrentPeriodWitness(",
            "a1513IdbReadOnlyCoverageLine()"):
            self.assertIn(marker,exit_source)
        self.assertIn(
            "interface CurrentPeriodSourceProbe { void observe(Object period,Object source,Object selectedMediaItem); }",
            renderer)
        self.assertIn(
            "selectedMediaItemSameRead=observeSelectedMediaItemSameRead(",
            renderer)
        self.assertIn(
            "r.child.derivedItem!=selectedMediaItem",
            stage)
        self.assertIn(
            "pinA1513IdBOriginalChildCallProof(",
            exit_source)
        self.assertIn(
            "sourceSetterAlbumBridgeForA1513IdB(",
            stage)
        trace=source(J+"NativeSourceBatchTrace.java")
        self.assertIn(
            "synchronized String sourceSetterAlbumBridgeForA1513IdB(",
            trace)
        self.assertIn(
            '!"CONSTRUCTED".equals(candidate.childDescriptorCtor)',
            trace)
        idb_chain=trace.split(
            "synchronized String classifyA1513IdBSourceFactoryChain(",1)[1].split(
            "private String descriptorConstructorTrackRelation(",1)[0]
        self.assertNotIn("sourceChildSetterAlbumBridge",idb_chain)
        pin_block=stage.split(
            "synchronized OriginalChildCallProof pinA1513IdBOriginalChildCallProof(",1)[1].split(
            "synchronized String recordA1513IdBChildBirth(",1)[0]
        record_block=stage.split(
            "synchronized String recordA1513IdBChildBirth(",1)[1].split(
            "synchronized String rememberOriginalMode0ChildForLaterCurrentRead(",1)[0]
        self.assertNotIn("NATIVE_EARLY_ADMISSION.generation()",pin_block)
        self.assertNotIn("NATIVE_EARLY_ADMISSION.generation()",record_block)
        self.assertIn("proof.generation",record_block)
        idb_birth_block=exit_source.split(
            "// ID-B records the historical child proof",1)[1].split(
            "String mode1Link=",1)[0]
        self.assertNotIn("sameEpoch",idb_birth_block)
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
