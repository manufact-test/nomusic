#!/usr/bin/env python3
"""A1-563 guards exact ID-B status binding and unchanged ID-A action gates."""

from pathlib import Path
import json
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[3]
WEB = "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java"
EXIT = "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java"
IDENTITY = "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeIdBCurrentSongIdentity.java"
PRESENCE = "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeTrackContributionPresence.java"
BACKGROUND = "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomBackgroundPresence.java"
CONTROL = "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java"
SUBMISSION_WAIT = "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeIdBSubmissionWait.java"
NOTIFICATION = "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomNotification.java"
RECEIPT_SCOPE = "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeSuggestionReceiptScope.java"


def read(path):
    return (ROOT / path).read_text(encoding="utf-8")


def show(revision, path):
    return subprocess.check_output(
        ["git", "show", f"{revision}:{path}"], cwd=ROOT, text=True
    )


def between(source, start, end):
    first = source.index(start)
    last = source.index(end, first + len(start))
    return source[first:last]


def embedded_java_string(source, name):
    match = re.search(
        rf'private static final String {name} = ("(?:\\.|[^"\\])*");',
        source,
        re.S,
    )
    assert match, f"{name} Java string literal not found"
    return json.loads(match.group(1))


def main():
    if len(sys.argv) != 2:
        raise SystemExit("usage: test_a1_563_idb_contribution_status.py <protected-baseline-commit>")
    baseline = sys.argv[1]
    current_web = read(WEB)
    baseline_web = show(baseline, WEB)

    # Existing Java ID-A identity/action-gate methods remain byte-identical.
    for start, end in [
        ("private String publisherForAction(NativeCurrentSong.Snapshot pinned) {",
         "private boolean matchesPublisherForAction("),
        ("private boolean matchesPublisherForAction(NativeCurrentSong.Snapshot pinned,",
         "private void publishSongState("),
        ("private boolean canSuggestWindow(NativeCurrentSong.State state,String status,",
         "private boolean canSuggestWindow(NativeCurrentSong.Snapshot pinned)"),
        ("private boolean canSuggestWindow(NativeCurrentSong.Snapshot pinned)",
         "private boolean canUploadWindow("),
        ("private boolean canUploadWindow(NativeCurrentSong.Snapshot pinned)",
         "private void snapshot()"),
    ]:
        assert between(current_web, start, end) == between(baseline_web, start, end), (
            f"ID-A Java gate changed: {start}"
        )

    current_js = embedded_java_string(current_web, "NATIVE_JS")
    assert "suggestionRequestState" not in current_js
    assert "suggestionRequestToken" in current_js
    assert 'applySuggestionResult(data.status||"",data.requestToken||"",data.requestIdentity||"")' in current_js
    assert "data.requestToken!==suggestionRequestToken" in current_js
    assert "clientSuggestionIdentity.equals(expectedSuggestionIdentity)" in current_web
    assert 'send("suggest-presence",{requestIdentity:suggestionIdentity(),' in current_js
    assert "verifiedSerial:suggestionServerStateAllowsSubmit(currentSongState)?serial:0" in current_js
    assert 'if(event==="suggest-presence-reused"){' in current_js
    assert "data.requestIdentity===suggestionIdentity()" in current_js
    assert "Number(currentSongState.contribution?.verifiedSerial)===serial" in current_js
    suggestion_check = between(
        current_js, "function checkSuggestionRequest(){", "let pendingModeIntent"
    )
    assert "suggestionSubmitting=false" not in suggestion_check
    assert 'suggestionReadIdentity=suggestionReadKey();' in suggestion_check
    assert 'suggestionReadBaseline=Number(currentSongState.contribution?.verifiedSerial)||0;' in suggestion_check
    assert "currentSongState=Object.assign" not in suggestion_check
    assert "refreshing:true" not in suggestion_check
    assert "renderCurrentSong(currentSongState)" in suggestion_check
    assert "const previousSuggestionIdentity=suggestionIdentity();" in current_js
    assert "previousSuggestionReadKey!==suggestionReadKey()" in current_js
    assert 'const canSuggest=!refreshing&&effectiveStatus==="none"&&!!currentSongState.canSuggest&&allowedSigned;' in current_js
    assert 'const canUpload=!refreshing&&effectiveStatus==="none"&&!!currentSongState.canUpload&&allowedSigned;' in current_js
    assert 'const approved=effectiveStatus==="approved";' in current_js
    gate_block = between(
        current_js,
        'const canSuggest=!refreshing&&effectiveStatus==="none"',
        'const track=q("[data-track]")'
    )
    assert "contribution" not in gate_block, "ID-B must not influence CTA availability"
    assert 'submit.disabled=!canSuggest||!freshSuggestAllowed||suggestionSubmitting||duplicate||suggestionSubmitted;' in current_js
    assert "Number(state.contribution?.verifiedSerial)>suggestionReadBaseline" in current_js
    assert 'currentSongState.versionStatus!=="none"||!currentSongState.canSuggest||!serverStateAllowsSuggest' in current_js

    # The old WebPanel request-status GET used publisherTrackId/ID-A. It is
    # replaced by a refresh of the shared exact-ID-B source.
    assert 'tracks/version-status?service=yandex&track_id="+publisherId' not in current_web
    suggestion_read = between(current_web, 'case "suggest-presence": {', 'case "suggest": {')
    assert 'traceSuggestion("SUGGEST_PRESENCE_FORM","OPENED","REQUEST_STATUS_READ");' in suggestion_read
    assert 'background.resolveVerifiedContributionForSuggest(' in suggestion_read
    assert 'requestedSerial<=0L||!requestedIdentity.equals(expectedReadIdentity)' in suggestion_read
    assert 'background.refreshContributionStatusForRead();' in suggestion_read
    assert 'songState.same(pinnedRead,false)' in suggestion_read
    assert 'matchesPublisherForAction(pinnedRead,publisherReadId)' in suggestion_read
    assert 'send("suggest-presence-reused",json(' in suggestion_read
    assert 'control.requestTrack(' not in suggestion_read
    assert "initialActionBridge=initialActionDispatchAllowed" in current_web
    assert '"upload-config".equals(action)||"suggest-presence".equals(action)' in current_web
    assert "IDB_PRESENCE_WEBVIEW_PAYLOAD" in current_web
    assert 'if(!p.hidden){checkSuggestionRequest();renderCurrentSong(currentSongState);}' in current_js
    assert 'case "upload-config":\n                background.refreshContributionStatusForRead();' in current_web
    assert '"contribution",contributionPayload' in current_web
    assert 'contributionPayload.put("refreshing",contribution.refreshing);' in current_web
    assert 'contributionPayload.put("verifiedSerial",contribution.verifiedSerial);' in current_web
    assert 'contributionPayload.put("accountKey",contribution.accountScope==null?' in current_web
    assert "background.contributionViewFor(state)" in current_web

    # Exact current ID-B pending status may suppress duplicate submit inside
    # the Suggest panel; it never changes the main CTA or Upload action gates.
    render = between(
        current_js,
        "function renderCurrentSong(data) {",
        "\nfunction accountView(screen) {"
    )
    badge_block = between(
        render,
        "const contribution=currentSongState.contribution||{};",
        'if(data&&typeof data.modeEnabled==="boolean"){'
    ) if 'if(data&&typeof data.modeEnabled==="boolean"){' in render else ""
    assert "contribution.available===true" in render
    assert "contribution.revision" in render and "contribution.ownerEpoch" in render
    assert 'text("[data-contribution-suggest]"' in render
    assert 'text("[data-contribution-upload]"' not in render
    assert 'text("[data-contribution-suggest-button]"' not in render
    assert "suggestionButtonBadge" not in render
    assert 'text("[data-contribution-upload-button]"' not in render
    assert 'const serverRequestPending=contributionCurrent&&contribution.requestStatus==="pending";' in render
    assert "serverRequestPending" in render
    assert "contribution.refreshing" in render
    assert "suggestionServerStateAllowsSubmit(currentSongState)" in render
    assert "submit.hidden=!showSubmitSlot;" in render
    assert 'submit.style.visibility="";' in render
    # A1-590: status-only presentation survives a temporary ID-B read gap,
    # but the visible submit NEVER grants POST access by itself.
    assert 'const showSubmitSlot=hasTrack&&allowedSigned&&!approved' in render
    assert 'submit.disabled=!canSuggest||!freshSuggestAllowed||suggestionSubmitting||duplicate||suggestionSubmitted;' in render
    assert 'const serverStateAllowsSuggest=suggestionServerStateAllowsSubmit(currentSongState);' in render
    assert 'const freshSuggestAllowed=suggestionFreshForSubmit(currentSongState);' in render
    assert 'verifiedSerial)>suggestionReadBaseline' in current_js
    assert 'contribution.available===true' in current_js
    assert 'contribution.requestStatus==="none"' in current_js
    assert 'contribution.audioStatus==="none"' in current_js
    assert 'lastVerifiedContributionSong==song' in current_web
    assert 'lastVerifiedContributionRevision==revision' in current_web
    assert 'lastVerifiedContributionOwnerEpoch==ownerEpoch' in current_web
    assert 'lastVerifiedContributionAccountScope,live.accountScope' in current_web
    assert 'revision,ownerEpoch,live.accountScope,0L' in current_web
    assert 'lastVerifiedContributionDisplay=null;' in current_web
    assert 'VERIFIED_CONTRIBUTION_DISPLAY.resolve(' in current_web
    assert 'state.song,state.revision,state.ownerEpoch,live' in current_web
    assert 'if(activePanel!=this)return live;' in current_web
    assert 'background.resolveVerifiedContributionForSuggest(' in current_web
    assert 'control.requestTrack(verified.trackIdB,' in current_web
    assert 'if(suggestionSubmitting||showSubmitSlot||duplicate||suggestionSubmitted)' in render
    assert "submit.hidden=!canSuggest" not in render
    assert "contribution.canSuggest" not in render
    assert "contribution.canUpload" not in render
    assert "can_suggest" not in render and "can_upload" not in render

    html = embedded_java_string(current_web, "ORIGINAL_HTML")
    for marker in [
        "data-contribution-suggest",
    ]:
        assert marker in html, f"missing WebPanel badge slot: {marker}"

    assert "data-contribution-upload" not in html
    assert "data-contribution-suggest-button" not in html
    assert 'data-suggest-action-slot' in html
    css = embedded_java_string(current_web, "MOBILE_CSS")
    assert '[data-suggest-action-slot] [hidden]{display:none!important}' in css
    assert '[data-suggest-panel] [data-suggest-note][hidden]{display:block!important' not in css
    assert 'suggestionReceiptStatusFor(\n            publisherTrackId,song,exactPublisherTrackId!=null)' in current_web
    assert "rememberSuggestionReceipt(suggested,suggestionPublisherId,status," in current_web
    assert "verified.verifiedSerial);" in current_web
    assert '"suggestionReceiptStatus",suggestionReceiptStatus,' in current_web
    assert '"suggestionReceiptVerifiedSerial",suggestionReceiptVerifiedSerial),after,state);' in current_web
    assert 'contributionPayload.put("suggestionReceiptVerifiedSerial"' not in current_web
    assert "static long verifiedSerial(" in read(RECEIPT_SCOPE)
    assert "VERIFIED_SERIAL_SUFFIX" in read(RECEIPT_SCOPE)
    receipt_scope = read(RECEIPT_SCOPE)
    assert "songFingerprint" in receipt_scope and "receipt_v2_" in receipt_scope
    assert "allowLegacyIdOnly" in receipt_scope
    assert '"track_audio_pending"' in current_js
    assert '"track_reviewed"' in current_js
    assert '"track_already_approved"' not in between(
        receipt_scope, "static boolean isAcceptedStatus(", "static String songFingerprint("
    )

    # The current ID-B is the intersection of A1-512 signed same-read
    # Source/DataSource evidence and the exact A1-513 selected MediaItem.
    exit_source = read(EXIT)
    capture = between(
        exit_source,
        "static NativeIdBCurrentSongIdentity.Proof captureCurrentIdBContributionProof(",
        "static boolean isCurrentIdBContributionProof("
    )
    capture_code = re.sub(r"/\*.*?\*/|//[^\n]*", "", capture, flags=re.S)
    assert "findA1562SignedReadJoin(owner, identity, dataSource)" in capture_code
    assert "currentExactSourceMediaItemWitness()" in capture_code
    assert "classifyA1513IdBCurrentPeriodItem" in capture_code
    assert "isExactA1513IdBResolutionForCurrentPeriod" in capture_code
    assert "resolution.dataSource!=dataSource" in capture_code
    assert "readJoin.idbId.equals(resolution.setterId)" in capture_code
    assert "captureCurrentIdBContributionProofAtRendererRead(" in capture_code
    assert "rememberCurrentIdBSubmissionProof(" in exit_source
    # A1-562 is keyed by the owner-selected SLOT_B holder, not renderer Period.
    # A1-513 remains keyed by renderer Period; exact source tuple joins both.
    assert "owner[7]==null" in capture_code
    assert "readJoin.periodOrHolder!=owner[7]" in capture_code
    assert "ownerAfter[7]!=owner[7]" in capture_code
    assert "owner[7]!=period" not in capture_code
    assert "periodOrHolder" in exit_source
    assert "join.periodOrHolder==owner[7]" in exit_source
    assert "join.periodOrHolder==period" in exit_source
    assert "publisherTrackId" not in capture_code

    current_proof_validation = between(
        exit_source,
        "static boolean isCurrentIdBContributionProof(",
        "private static String recordA1562SignedReadJoin("
    )
    assert "currentExactSourceMediaItemWitness()" not in current_proof_validation
    assert "findA1562SignedReadJoin(owner,identity,liveDataSource)" in current_proof_validation
    assert "inspectA1561OwnerCurrentSourceAtRead()" in current_proof_validation
    assert "linkedSourceInstanceForCreatorOrBeta(" in current_proof_validation
    assert "proof.setterEpoch" in current_proof_validation
    assert "owner[7]==null" in current_proof_validation
    assert "readJoin.periodOrHolder!=owner[7]" in current_proof_validation
    assert "ownerAfter[7]==owner[7]" in current_proof_validation
    assert "readJoin.periodOrHolder!=period" not in current_proof_validation
    assert "state.song.id" not in capture_code
    assert "state.song.title" not in capture_code
    assert "state.song.artist" not in capture_code
    assert "setterEpoch != state.ownerEpoch" not in capture_code

    identity_source = read(IDENTITY)
    identity_code = re.sub(r"/\*.*?\*/|//[^\n]*", "", identity_source, flags=re.S)
    assert "publisherTrackId" not in identity_code
    assert "state.song.id" not in identity_code
    assert "resolver.capture(state)" in identity_source
    assert "resolver.captureForSubmission(state)" in identity_source
    assert "beginSubmission(" in identity_source
    assert "currentIdForSubmission(" in identity_source
    assert "isCurrentSubmission(" in identity_source
    assert "finishSubmission(" in identity_source
    assert "activeSubmissions" in identity_source
    assert "mediaItem.get() != null" not in identity_code
    assert "resolver.isCurrent" in identity_source

    presence_source = read(PRESENCE)
    view_block = between(presence_source, "static final class View {",
                          "private static final long FRESH_MS")
    assert "canSuggest" not in view_block and "canUpload" not in view_block
    assert 'data.get("can_suggest")' not in presence_source
    assert 'data.get("can_upload")' not in presence_source
    for label in ["Песня уже предложена", "Предложение рассмотрено",
                  "Версия на проверке", "Версия доступна"]:
        assert label in view_block
    assert "invalidatePending()" in presence_source
    assert "requestSequence++" in presence_source

    background_source = read(BACKGROUND)
    current_control = read(CONTROL)
    baseline_background = show(baseline, BACKGROUND)
    def through(value, start, end):
        first = value.index(start)
        last = value.index(end, first + len(start)) + len(end)
        return value[first:last]
    current_ida_observer = through(
        background_source,
        "String exact=current.publisherTrackIdOwnerEpoch==current.ownerEpoch",
        'windowPresence.view().refreshing?"PREFETCH_REQUESTED":"CACHED_STATUS");'
    )
    baseline_ida_observer = through(
        baseline_background,
        "String exact=current.publisherTrackIdOwnerEpoch==current.ownerEpoch",
        'windowPresence.view().refreshing?"PREFETCH_REQUESTED":"CACHED_STATUS");'
    )
    assert current_ida_observer == baseline_ida_observer, "existing ID-A background observer changed"
    assert "idbIdentity.currentId(" in background_source
    assert '"tracks/version-status?service=yandex&track_id="+id' in background_source
    assert "NativeTrackContributionPresence contributionPresence" in background_source
    assert "contributionPresence.invalidatePending()" in background_source
    assert "refreshContributionStatusForRead()" in background_source
    assert "currentA1513IdBForStatusRead(" in background_source
    assert "A1513_STATUS_ONLY_IDB" in background_source
    assert "currentA1513IdBForStatusRead(" in read(EXIT)
    assert "rememberA1513StatusReadIdentity(" in read(EXIT)
    assert "SUGGEST_FORM_READ_PRESERVE_VERIFIED" in background_source
    assert "IDB_PRESENCE_ID_RESOLVE" in background_source
    assert "IDB_PRESENCE_GET" in background_source
    assert "NO_EXACT_IDB_PROOF" in background_source
    # A1-584: the A1-583 latch was never joined on device because the
    # protected publisherTrackId stayed null even with exact A1-513 proof.
    # The read-only status path must join live source against revision order,
    # never title/artist, and must tell the WebView when GET is skipped.
    exit_source = read(EXIT)
    assert "CURRENT_IDB_STATUS_READ.captureForStatus(" in exit_source
    assert "CURRENT_IDB_STATUS_READ.resolveCurrentStatusId(" in exit_source
    # A1-591: read-only GET joins the real current Original Source creator with
    # already-selected ID-A session; no issuer/MediaItem requirement or POST.
    assert "currentA1591SelectedSourceCreatorForStatus(state,owner)" in exit_source
    assert "resolveActiveOriginalSourceStatusIdB(" in exit_source
    active_read = between(exit_source,
        "    private static String currentA1591SelectedSourceCreatorForStatus(",
        "    /**\n     * Previously resolved live source, for retaining")
    for marker in ("inspectA1561OwnerCurrentSourceAtRead()",
                   "inspectCurrentPeriodSourceTrackId(source)",
                   "control.ownerEpoch()!=state.ownerEpoch",
                   "latest.song!=state.song",
                   "latest.revision!=state.revision",
                   "resolveActiveOriginalSourceStatusIdB("):
        assert marker in active_read, "A1-591 active-source ID-B read missing: "+marker
    for forbidden in ("requestTrack(", "customerUpload(", "startPlayback(", "stopPlayback("):
        assert forbidden not in active_read, "A1-591 must be read-only: "+forbidden
    assert "resolveContributionIdForSubmit(" in background_source
    assert "state.publisherTrackId==null)return null" not in exit_source
    assert "sessionSnapshot" in read(
        "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeIdBStatusReadLatch.java")
    no_idb_branch=background_source.split("if(idb==null) {",1)[1].split(
        "\n                unresolvedRetries=0;\n                main.removeCallbacks(contributionRetry);",1)[0]
    assert "notifyListeners();" in no_idb_branch
    assert "contributionPresence.observe(" in no_idb_branch
    assert "sourceId==null" in no_idb_branch
    assert "contributionPresence.viewFor(pinned.revision,pinned.ownerEpoch,scope)" in no_idb_branch
    assert "prior.available&&prior.verifiedSerial>0L" in no_idb_branch
    assert "if(!retained)contributionPresence.observe(" in no_idb_branch
    assert "SOURCE_READY_SESSION_NOT_JOINED" in background_source
    assert "STATUS_RETAINED_TEMPORARY_GAP" in background_source
    assert "retainTemporaryProofGap(" in background_source
    suggest_resolver = between(background_source,
        "void resolveVerifiedContributionForSuggest(",
        "boolean currentSuggestSourceMatches(")
    assert "verifiedNoneForSubmit(" in suggest_resolver
    assert "currentA1513IdBForStatusRead(" not in suggest_resolver
    action_fence = between(background_source,
        "boolean currentSuggestSourceMatches(","    /**\n     * Upload-only handoff.")
    for marker in ("if(active!=null)return accepted.trackIdB.equals(active)",
                   "anchor.matches(current,accepted.accountScope,accepted.trackIdB)",
                   "ExitCallsiteWitness.currentContributionSelectionMatches(current,accepted.trackIdB,anchor.selection)",
                   "isCurrentContributionSubmission(current,pinned,accepted.accountScope)"):
        assert marker in action_fence, marker
    for forbidden in ("postDelayed", "customerGet(", "customerPost(", "requestTrack(",
                      "resolveContributionIdForSubmit", "NativeIdBSubmissionWait"):
        assert forbidden not in action_fence, forbidden
    assert "if(exactRead!=null)captureContributionActionAnchor(responseState,scope,exactRead);" in background_source
    assert "if(idb!=null)captureContributionActionAnchor(pinned,scope,idb);" in background_source
    assert "boolean active=currentSuggestSourceMatches(pinned,accepted);" in background_source
    assert "reassociateVerifiedSameSource(" in background_source
    assert "IDB_PRESENCE_PROVIDER" in background_source
    assert "IDB_PRESENCE_RESPONSE" in background_source
    assert "IDB_PRESENCE_IDENTITY_CHECK" in background_source
    assert "IDB_PRESENCE_STORE" in background_source
    assert "this.control.customerGet(" in background_source
    assert "},trace);" in background_source
    assert "error.isEmpty()" in presence_source
    assert "main.postDelayed(this,15_000L)" in background_source
    assert "if(idb==null)" in background_source
    assert "unresolvedRetries<4" in background_source
    assert "long delay=1_000L<<unresolvedRetries++" in background_source
    assert "main.postDelayed(contributionRetry,delay)" in background_source
    assert "windowPresence.observe(" in background_source
    assert "String strictCurrentId=idbIdentity.currentId(" in background_source
    assert "String exactRead=strictCurrentId==null" in background_source
    assert "final String currentId=exactRead!=null?exactRead:" in background_source
    assert "continuousA1513StatusSourceForRetention(" in background_source
    assert "!Objects.equals(scope,latestScope)" in background_source
    assert "!id.equals(currentId)" in background_source

    notification_source = read(NOTIFICATION)
    baseline_notification = show(
        baseline,
        "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomNotification.java"
    )
    assert between(
        notification_source,
        "static boolean showActions(",
        "private void update("
    ) == between(
        baseline_notification,
        "static boolean showActions(",
        "private void update("
    ), "notification ID-A action gate changed"
    assert "NativeCelikomBackgroundPresence.ensure(targetContext,owner,songState)" in notification_source
    assert "background.contributionViewFor(state)" in notification_source
    assert "contributionView.notificationLabel()" in notification_source
    assert ".setContentInfo(contributionLabel.isEmpty()?null:contributionLabel)" in notification_source
    action_block = between(
        notification_source, "boolean actions=showActions(", "String content=state.song==null"
    )
    assert "contribution" not in action_block, "ID-B must not influence notification actions"

    # A1-611 is only a positive playback-proven status override. The actual
    # GET/POST identity and legacy new-action permission gates above are pinned.
    positive_ui = between(current_web,"private String windowVersionStatus(",
        "private boolean canSuggestWindow(NativeCurrentSong.State state,String status,")
    assert "selected&&ExitCallsiteWitness.confirmedUiPlaybackPublisherFor(" in positive_ui
    assert "return NativeWindowSongPresence.selectedVersionStatus(" in positive_ui
    assert "contribution" not in positive_ui
    assert "boolean confirmedPlayback=ExitCallsiteWitness.confirmedUiPlaybackPublisherFor(" in notification_source
    assert "||confirmedPlayback" in notification_source
    assert "confirmedPlayback||songState.hasSignedGrantApproval(state.song,state.ownerEpoch)" in notification_source
    proof = between(exit_source,"static String confirmedUiPlaybackPublisherFor(",
        "    // A1-604: track the actual audio moderation transition")
    for marker in ("live.song!=state.song", "live.revision!=state.revision", "live.ownerEpoch!=state.ownerEpoch",
                   "!scope.equals(NativeCelikomBackgroundPresence.sessionScope(",
                   "witness.selectedPublisherMediaSession()", "APPROVED_UI_PLAYBACK.confirmedPublisherFor(",
                   "live.hasPublisherIdentity()?live.publisherTrackId:null", "after.song==state.song",
                   "after.ownerEpoch==state.ownerEpoch", "session==witness.selectedPublisherMediaSession()"):
        assert marker in proof, "A1-611 proof boundary missing: "+marker
    for forbidden in ("customerGet(","customerPost(","requestTrack(","resolveContributionIdForSubmit(",
                      "currentA1513IdBForStatusRead(",".play(",".stop(","postDelayed("):
        assert forbidden not in proof, "A1-611 must not mutate/query: "+forbidden

    # A1-571: both admin POSTs use one submission-scoped exact public ID-B proof.
    submit_identity = between(
        background_source, "void resolveContributionIdForSubmit(",
        "NativeTrackContributionPresence.View contributionViewFor("
    )
    assert "NativeIdBSubmissionWait.start(" in submit_identity
    assert "idbIdentity.beginSubmission(" in submit_identity
    assert "idbIdentity.currentIdForSubmission(" in submit_identity
    assert "idbIdentity.isCurrentSubmission(" in submit_identity
    assert "idbIdentity.finishSubmission(" in submit_identity
    assert "sameIdentitySnapshot(before,latest)" in submit_identity
    assert "before.song!=pinned" in submit_identity
    assert "before.ownerEpoch!=control.ownerEpoch()" in submit_identity
    assert "Objects.equals(scope,latestScope)" in submit_identity
    assert "ADMIN_IDB_RESOLUTION" in submit_identity
    wait_source = read(SUBMISSION_WAIT)
    assert "DEFAULT_TIMEOUT_MS=45_000L" in wait_source
    assert "DEFAULT_RETRY_INTERVAL_MS=250L" in wait_source
    assert "PROOF_TIMEOUT" in wait_source
    assert "STALE_IDENTITY" in wait_source
    assert "INVALID_IDB" in wait_source
    assert "QUEUE_UNAVAILABLE" in wait_source
    suggest = between(current_web, 'case "suggest":', 'case "support":')
    upload = between(current_web, 'case "upload-submit":', 'case "diagnostics":')
    assert "background.resolveVerifiedContributionForSuggest(" in suggest
    assert 'suggested,requiredVerifiedSerial,(verified,reason)->' in suggest
    assert 'background.refreshContributionStatusForRead();' in suggest
    assert 'background.resolveContributionIdForSubmit(' not in suggest
    assert 'NativeIdBSubmissionWait' not in suggest
    assert 'lastVerifiedContributionDisplay=null;' not in suggest
    assert '"idb_unavailable"' in suggest
    assert "control.requestTrack(verified.trackIdB,suggested.artist,suggested.title," in suggest
    assert "control.requestTrack(suggestionPublisherId," not in suggest
    assert "matchesPublisherForAction(suggested,suggestionPublisherId)" in suggest
    assert "canSuggestWindow(suggested)" in suggest
    assert '"idb_unavailable"' in suggest
    assert "background.resolveVerifiedContributionForUpload(pinnedUpload,(verified,reason)->" in upload
    assert "background.resolveContributionIdForSubmit(" not in upload
    assert "background.refreshContributionStatus();" not in upload.split("control.customerUpload(",1)[0]
    assert "currentSuggestSourceMatches(pinnedUpload,verified)" in upload
    assert "verifiedUploadForSubmit(" in background_source
    assert 'stale?"track_changed":exists?"track_pending":"idb_unavailable"' in upload
    assert '"idb_unavailable"' in upload
    assert "final String uploadPublisherId=chosenMetadata.trackId;" in upload
    assert "matchesPublisherForAction(pinnedUpload,uploadPublisherId)" in upload
    assert "canUploadWindow(pinnedUpload)" in upload
    assert "trackIdB,metadata.artist,metadata.title,metadata.album" in upload
    assert "control.customerUpload(activity,chosen,contributionMetadata," in upload
    assert "control.customerUpload(activity,chosen,metadata," not in upload
    assert '"idb_unavailable"' in upload
    assert 'data.status==="idb_unavailable"' in current_js
    assert "Публичный ID песни" in current_js  # Upload-only progress copy remains separate.
    suggest_render = between(
        current_js,
        'const suggestPanel=q("[data-suggest-panel]");',
        'const uploadPanel=q("[data-upload-panel]");'
    )
    assert 'suggestionSubmittedIdentity===suggestionIdentity()' in suggest_render
    assert "||serverRequestPending||serverRequestReviewed;" in suggest_render
    assert 'suggestionSubmittedIdentity=requestIdentity' in current_js
    assert 'submit.textContent=suggestionSubmitting?(suggestionStage==="post"?"Отправляем…":"Проверяем песню…"):"Отправить предложение"' in suggest_render
    assert 'Проверяем публичный ID песни' not in suggest_render
    assert 'suggestionSubmitting&&!duplicate' not in current_js
    assert 'stage==="idb_wait"' in current_js
    assert 'sendSuggestionStage("post"' in current_web
    assert 'd.optLong("verifiedSerial",0L)' in current_web
    assert 'currentSuggestSourceMatches(suggested,verified)' in current_web
    assert suggest.count("currentSuggestSourceMatches(suggested,verified)")==1
    request_track = between(current_control,
        "void requestTrack(String input,String artist,String title,\n            java.util.function.BooleanSupplier stillCurrent",
        "private static boolean safeLabel(")
    assert request_track.count("stillCurrent.getAsBoolean()")==1
    assert request_track.index("String token=access(generation)") < request_track.index("stillCurrent.getAsBoolean()") < request_track.index("submitTrackMultipart(")

# Release guard stays strict for approved product sources and advances only the outer version to 100.74 / 24025702 UPDATE_EXISTING over 100.73; A1-615 bounded source-origin evidence is the only functional change, protected ID-A/ID-B identity and audio core remain unchanged.
    prebuild = read("android/native-yandex-hooklab/ci/a1_497_prebuild_gate.py")
    assert 'idb_approved="cc13cd0c11faef85feb043f03eacc9f226fda477"' in prebuild
    assert "A1_567_PROTECTED_IDB_SOURCE_DRIFT" in prebuild
    golden_status = read("android/native-yandex-hooklab/ci/test_a1_495_status.py")
    assert '"cc13cd0c11faef85feb043f03eacc9f226fda477"' in golden_status
    assert "without_a1_571_submission_proof_latch" in golden_status
    assert "A1_571_IDB_SUBMISSION_PROOF_LATCHED" in golden_status
    assert '!="24025702"' in prebuild
    owner_workflow = read(".github/workflows/android-a1-497-owner-private.yml")
    assert "CELIKOM_A1_SOURCE_VERSION_CODE: '24025702'" in owner_workflow
    assert "CELIKOM_A1_ALLOW_FRESH_INSTALL: '0'" in owner_workflow
    assert "CELIKOM_A1_DELIVERY_MODE: 'UPDATE_EXISTING'" in owner_workflow
    assert "A1-571 100.40" in owner_workflow
    assert "A1-584 private 100.50" in owner_workflow
    assert "A1-585 100.51" in owner_workflow  # previous candidate history
    assert "A1-588 100.54" in owner_workflow
    assert "A1-589 100.55" in owner_workflow
    # A1-587: only an accepted A1-562 signed first Source can trigger the
    # already strict selected original A1-513 proof on later real events.
    # A1-588: a proof-capture event while another lookup is running is
    # coalesced, not lost; it never creates an ID and never mutates audio.
    background = read(BACKGROUND)
    assert 'identityWakePending.set(true);' in background
    assert 'final boolean replayWake=identityWakePending.getAndSet(false);' in background
    assert 'if(replayWake&&!closed)' in background
    assert 'scheduleContributionWarm(songState.state());' in background
    assert '"COALESCED_CURRENT_SONG_EVENT"' in background
    assert '"IDENTITY_WORK_ALREADY_QUEUED"' not in background
    assert "A1587_FIRST_POSITIVE_READ" in exit_source
    assert "A1587_FIRST_PENDING_READ" in exit_source
    first_late = between(exit_source,
        "static void wakeA1587FirstLateStatus(String event) {",
        "    private static final Object A1_585_STATUS_ARCHIVE_LOCK")
    assert "A1562_PENDING_READ_HANDLER.post(" in first_late
    assert "postDelayed(" not in first_late
    assert "selectedA1586OriginalStatusCandidate(source,setterEpoch)" in first_late
    assert "inspectA1562SignedPendingSourceRead(" in first_late
    assert '"EXACT_SIGNED_CURRENT_SOURCE_READ".equals(signed.status)' in first_late
    assert "completeA1586LateExactStatusProof(" in first_late
    assert "requestTrack(" not in first_late and "customerUpload(" not in first_late
    assert "startPlayback" not in first_late and "stopPlayback" not in first_late
    assert 'wakeA1587FirstLateStatus("CURRENT_SONG_STATE")' in current_web
    assert "A1586_LATE_SIGNED_TO_STATUS" in exit_source
    assert "stageA1587FirstLateStatus(source,holder,dataSource,setterEpoch," in exit_source
    assert "if(accepted&&((Long)epoch).longValue()==1L)" in exit_source

    # A1-589: status replay is still bound to the REAL signed positive
    # read and the exact still-current renderer-selected A1-513 graph.
    replay = between(exit_source,
        "    private static String attemptA1589CurrentExactStatusRead(",
        "    static boolean isCurrentIdBContributionProof(")
    for required in ("currentExactSourceMediaItemWitness()",
                     "selectedA1586OriginalStatusCandidate(",
                     "exactCurrentOriginalMediaItemForPeriod(",
                     "findA1562SignedReadJoin(",
                     "classifyA1513IdBCurrentPeriodItem(",
                     "rememberA1513StatusReadIdentity("):
        assert required in replay, f"A1-589 missing exact proof gate: {required}"
    for forbidden in ("recordA1562SignedReadJoin(",
                      "recordA1562PendingSignedReadJoin(",
                      "requestTrack(", "customerUpload(", "startPlayback("):
        assert forbidden not in replay, f"A1-589 changed read-only replay: {forbidden}"
    assert 'wakeA1587FirstLateStatus("STATUS_IDENTITY_READ")' in exit_source

    changed = subprocess.check_output(
        ["git", "diff", "--name-only", "HEAD^", "HEAD"], cwd=ROOT, text=True
    ).splitlines()
    allowed = {
        WEB, EXIT, IDENTITY, PRESENCE, BACKGROUND, SUBMISSION_WAIT, NOTIFICATION,
        "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeRendererStreamEvidence.java",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeRendererStreamEvidenceTest.java",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/ModeTransitionSourceReadWitnessTest.java",
        "android/native-yandex-hooklab/ci/a1_497_prebuild_gate.py",
        "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeIdBStatusReadLatch.java",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeIdBStatusReadLatchTest.java",
        ".github/workflows/android-a1-497-owner-update-check.yml",
        "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java",
        "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerSession.java",
        "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeSuggestionReceiptScope.java",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeSuggestionReceiptScopeTest.java",
        "android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeIdBCurrentSongIdentityTest.java",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeIdBSubmissionWaitTest.java",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeTrackContributionPresenceTest.java",
        "android/native-yandex-hooklab/ci/test_a1_563_idb_contribution_status.py",
        ".github/workflows/android-a1-511-current-period-track-id-jvm.yml",
        "docs/android/NEXT-CHAT.md",
        "docs/android/CELIKOM-A1-582-10048-SUGGEST-IDB-READ-HONOR50-HANDOFF-20261228.md",
        "docs/android/CELIKOM-A1-583-10048-RUNTIME-FORENSICS-AND-IDB-STABILITY-TZ-20261228.md",
        "docs/android/CELIKOM-A1-583-10049-SOURCE-FIRST-IDB-HONOR50-HANDOFF-20261228.md",
        "docs/android/CELIKOM-A1-584-10050-EXACT-IDB-SUGGEST-STATUS-HONOR50-HANDOFF-20261228.md",
        "docs/android/CELIKOM-A1-563-DECODER-NO-GO-AND-IDB-CONTRIBUTION-STATUS-20261226.md",
        # A1-564 additive offline-only forensic probe. Fixed allowlist, not audio source.
        ".github/workflows/android-a1-564-decoder-gap-probe.yml",
        "android/native-yandex-hooklab/ci/a1_564_decoder_gap_probe.py",
        "android/native-yandex-hooklab/ci/test_a1_564_decoder_gap_probe.py",
        "docs/android/CELIKOM-A1-564-DECODER-BOUNDARY-TXT-PROBE-20261226.md",
        # A1-565 docs-only handoff/release hold; existing API contract is unchanged.
        "docs/android/CELIKOM-A1-565-IDB-UI-FORENSIC-READY-ADMIN-BRIEFING-WAIT-20261226.md",
        "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
        "docs/api/TRACK-CONTRIBUTION-STATE.md",
        "docs/android/CELIKOM-A1-566-ANDROID-ADMIN-EXACT-IDB-SUBMISSION-SOURCE-ONLY-20261226.md",
        "docs/android/CELIKOM-A1-569-BOUNDED-IDB-ADMIN-SUBMISSION-WAIT-20261227.md",
        "docs/android/CELIKOM-A1-573-SUGGEST-RECEIPT-UI-PERSISTENCE-20261227.md",
        "docs/android/CELIKOM-A1-574-SUGGEST-POST-RESPONSE-AND-SONG-SCOPED-GATE-20261227.md",
        "docs/android/CELIKOM-A1-575-SUGGEST-RECEIPT-ACCOUNT-SCOPE-AND-POST-STAGE-20261227.md",
        "docs/android/CELIKOM-A1-577-SUGGEST-RECEIPT-SONG-IDENTITY-AND-CTA-CLEANUP-20261227.md",
        "docs/android/CELIKOM-A1-578-SUGGEST-CORRELATION-AND-ADMIN-STATE-20261227.md",
        # A1-598: only one exact newly approved current song can reprepare;
        # protected ID-A and ID-B classes remain byte-pinned by separate gates.
        "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeApprovedSongSourceRefreshGate.java",
        "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ModeTransitionSourceReadWitness.java",
        "android/native-yandex-hooklab/exit-callsite-witness-module/tests/A1598SourceRefreshHarness.java",
        # A1-598 investigation and scoped source implementation record.
        "docs/android/CELIKOM-A1-598-P0-ROUTE-AND-P1-DRAFT-20261229.md",
        # A1-599 notification-shade status restoration and private update-existing APK handoff.
        "docs/android/CELIKOM-A1-599-10061-NOTIFICATION-SUGGEST-REOPEN-TZ-20261229.md",
        "docs/android/CELIKOM-A1-599-START-NEXT-CHAT-20261229.md",
        # A1-600: preserve fresh verified Suggest GET across a same-song Source join gap.
        "docs/android/CELIKOM-A1-600-10062-SUGGEST-VERIFIED-GET-SOURCE-GAP-FIX-20261229.md",
        "docs/android/CELIKOM-A1-600-START-NEXT-CHAT-20261229.md",
        "docs/android/CELIKOM-A1-601-10062-NORMAL-SUGGEST-AND-STALE-RECEIPT-20261229.md",
        "docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md",
        # A1-570 owner-approved packaging preparation only. Protected ID-A,
        # audio, exact ID-B source and signing remain checked separately.
        ".github/workflows/android-a1-497-owner-private.yml",
        ".github/workflows/android-a1-497-owner-update-check.yml",
        "android/native-yandex-hooklab/ci/a1_497_prebuild_gate.py",
        "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
        "android/native-yandex-hooklab/ci/test_a1_497_private_owner_update.py",
        "android/native-yandex-hooklab/ci/test_a1_498_ota_diagnostics.py",
        "android/native-yandex-hooklab/ci/test_a1_495_status.py",
        # A1-588: paired strict one-slot UI regression assertion; no audio edits.
        "android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py",
        # A1-603: the A1-602 proof test is removed; its historical deletion and CI cleanup remain scope-audited.
        "android/native-yandex-hooklab/ci/test_a1_602_approved_playback_gate.py",
        ".github/workflows/android-a1-506-restore-1002-check.yml",
        # A1-603 handoff/history is documentation-only; protected source checks remain strict.
        "docs/android/CELIKOM-A1-598-10060-ANDROID-AUDIO-FIRST-PLAY-AND-NOTIFICATION-TZ-20261229.md",
        "docs/android/CELIKOM-A1-602-10064-APPROVED-AUDIO-ACTUAL-PLAYBACK-GATE-HANDOFF-20261229.md",
        "docs/android/CELIKOM-A1-603-OWNER-CORRECTED-UI-PLAYBACK-HANDOFF-20261230.md",
        # Existing main-only owner release runbook (2a8c61a35); documentation, no functional scope change.
        "docs/android/APK-RELEASE-PLAYBOOK.md",
        "docs/android/NEXT-CHAT.md",
        # A1-614: diagnostic snapshot only, no ID-A/ID-B or audio changes.
        "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/DiagnosticSessionBuffer.java",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/DiagnosticSessionBufferTest.java",
        # A1-614 diagnostic export release candidate alignment; release infrastructure only.
        ".github/scripts/android-a1-497-release-contract.py",
        ".github/scripts/floki-a1-497-root-promote.sh",
        ".github/scripts/tests/android-a1-497-delivery.test.py",
        ".github/scripts/tests/android-a1-497-release-contract.test.py",
        ".github/workflows/android-a1-497-owner-stage.yml",
        ".github/workflows/android-a1-497-root-promotion.yml"
    }
    # A1-616 explicit support report only; ID-A/B and playback assertions above remain.
    allowed.update({
        "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeSupportEvidence.java",
        "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeSupportEvidenceTest.java",
        "server/src/Support/AndroidSupportDiagnostics.php","server/src/Support/SongReport.php",
        "server/src/Support/SupportService.php","server/tests/android-support-evidence.php",
        "server/tests/support.php",".github/workflows/android-a1-616-support-evidence.yml",
        "docs/api/ANDROID-SUPPORT-EVIDENCE.md"
    })
    unexpected = sorted(set(changed) - allowed)
    assert not unexpected, f"unexpected files changed in A1-563: {unexpected}"
    print("A1_563_EXACT_IDB_BINDING_AND_UNCHANGED_IDA_GATES_PASS")


if __name__ == "__main__":
    main()
