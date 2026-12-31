import assert from "node:assert/strict";
import { Script } from "node:vm";
import { execFileSync } from "node:child_process";
import { mkdtempSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { tmpdir } from "node:os";
import { fileURLToPath } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const javaPath = resolve(
  here,
  "../app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java"
);
const javaSource = readFileSync(javaPath, "utf8");
const ownerPath = resolve(
  here,
  "../app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java"
);
const ownerSource = readFileSync(ownerPath, "utf8");
const shadeSource = readFileSync(resolve(
  here, "../app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomNotification.java"
), "utf8");
const backgroundSource = readFileSync(resolve(
  here, "../app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomBackgroundPresence.java"
), "utf8");
assert.match(shadeSource,/background==null\?this\.catalogue:background\.presence\(\)/,
  "shade actions read the same verified background catalogue as the menu");
assert.match(shadeSource,/if\(background==null\)\s+catalogue\.observe\(/,
  "shade does not issue a second metadata/HTTP check when background is ready");
assert.doesNotMatch(backgroundSource,/hasFreshVerifiedNoneForSuggest\(/,
  "the A1-580 byte-pinned background must stay unchanged");
assert.match(javaSource,/private static final VerifiedContributionDisplayCache VERIFIED_CONTRIBUTION_DISPLAY/,
  "a recreated WebPanel must reuse the process-scoped verified contribution display cache");
assert.match(javaSource,/VERIFIED_CONTRIBUTION_DISPLAY\.resolve\(/,
  "the new panel must restore the prior verified status through the shared display cache");
assert.match(javaSource,/synchronized\(PANEL_LOCK\)\s*\{\s*if\(activePanel!=this\)return live;/,
  "late callbacks from a dismissed WebPanel must not overwrite the active panel cache");
assert.match(javaSource,/case "suggest-presence":[\s\S]*?resolveVerifiedContributionForSuggest\(/,
  "form open reuses the already authorized native 60s/account/source proof");
assert.match(javaSource,/if\(verified!=null&&songState\.same\(pinnedRead,false\)/,
  "a late response cannot authorize a different song");
assert.match(javaSource,/background\.resolveVerifiedContributionForSuggest\(/,
  "submit still uses the original exact source/account gate");
assert.match(javaSource,/final boolean primeOnly=d\.optBoolean\("prime",false\);/,
  "background preflight is explicitly read-only; without proof no HTTP fetch");
assert.match(javaSource,/boolean initialSuggestPrime=initialHydrationInProgress[\s\S]*?d\.optBoolean\("prime",false\)/,
  "offscreen startup must prime already verified GET before first visible form paint");
assert.match(javaSource,/!initialActionBridge&&!initialSuggestPrime/,
  "only read-only prime gains this narrow initial-hydration exception");
assert.match(javaSource,/if\(!primeOnly\)background\.refreshContributionStatusForRead\(\)/,
  "background preflight cannot start an extra network request");
assert.match(javaSource,/"freshForMs",freshForMs/,
  "native returns bounded remaining GET life; UI must expire its readiness");
assert.match(javaSource,/initialActionBridge=initialActionDispatchAllowed[\s\S]*?"upload-config"\.equals\(action\)\|\|"suggest-presence"\.equals\(action\)/,
  "notification Suggest GET must be admitted during hidden first-frame hydration");
assert.match(javaSource,/initialActionDispatchAllowed=true;[\s\S]*?send\("notification-action"/,
  "the same bounded notification-first-frame flag covers the action before reveal");
assert.match(javaSource,/initialActionDispatchAllowed=false;[\s\S]*?dialog\.show\(\)/,
  "hidden bridge access stops at reveal; no permanent privilege");


const ownerSessionPath = resolve(
  here,
  "../app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerSession.java"
);
const ownerSessionSource = readFileSync(ownerSessionPath, "utf8");
const contributionPath = resolve(
  here,
  "../app/src/main/java/pro/celikom/a1exitwitness/NativeTrackContributionPresence.java"
);
const contributionSource = readFileSync(contributionPath, "utf8");
const receiptScopePath = resolve(
  here,
  "../app/src/main/java/pro/celikom/a1exitwitness/NativeSuggestionReceiptScope.java"
);
const receiptScopeSource = readFileSync(receiptScopePath, "utf8");
const literalMatch = javaSource.match(
  /private static final String NATIVE_JS = ("(?:\\.|[^"\\])*");/s
);
assert.ok(literalMatch, "Could not extract the actual embedded NATIVE_JS Java string");

const script = JSON.parse(literalMatch[1]);
assert.match(script,/suggestionReuseValidUntil>Date\.now\(\)[\s\S]*?suggestionFreshForSubmit\(currentSongState\)/,
  "only an unexpired native-verified form may avoid repeat GET on open");
assert.match(script,/function primeSuggestionRead\(\)/,
  "known same-song status must prepare the action before form opening");

new Script(script, { filename: "native-celikom-panel.js" });
assert.match(javaSource,/else if\(!suggestionReceiptStatus\.isEmpty\(\)\s*&&contribution\.available&&!presentationHeld\s*&&contribution\.verifiedSerial>suggestionReceiptVerifiedSerial\s*&&"none"\.equals\(contribution\.requestStatus\)\s*&&"none"\.equals\(contribution\.audioStatus\)\)/,
  "only a verified NONE/NONE GET newer than the accepted POST receipt may clear it");
const htmlMatch = javaSource.match(
  /private static final String ORIGINAL_HTML = ("(?:\\.|[^"\\])*");/s
);
assert.ok(htmlMatch, "Could not extract the actual ORIGINAL_HTML Java string");
const originalHtml = JSON.parse(htmlMatch[1]);
const primaryActionsIndex = originalHtml.indexOf('<div class="primary-actions"');
const uploadActionIndex = originalHtml.indexOf('data-action="add"');
const suggestActionIndex = originalHtml.indexOf('data-action="suggest"');
assert.ok(primaryActionsIndex >= 0 && uploadActionIndex > primaryActionsIndex
  && suggestActionIndex > uploadActionIndex,
  "100.2 order: primary controls, Upload, then Suggest");
assert.match(originalHtml,/data-contribution-suggest/,
  "suggest form exposes the independent ID-B proposal mark");
assert.doesNotMatch(originalHtml,/data-contribution-upload/,
  "Upload panel must not duplicate the status already displayed in its green card");
assert.doesNotMatch(originalHtml,/data-contribution-suggest-button/,
  "the primary Suggest CTA must not contain a duplicate status badge");
assert.doesNotMatch(originalHtml,/data-contribution-upload-button/,
  "main Upload button has no secondary status badge");
assert.match(javaSource,/SUGGESTION_CSS = "\[data-contribution-suggest\]\{display:none!important\}"/,
  "the duplicate panel status remains hidden without adding a badge to the primary Suggest button");
assert.doesNotMatch(javaSource,/data-contribution-suggest-button|suggestionButtonBadge/,
  "the primary Suggest button has no secondary status label");
assert.match(javaSource,/private final SuggestionRequestGate suggestionRequests/,
  "native Suggest requests are scoped to a song identity");
assert.match(javaSource,/static final class SuggestionRequestGate/,
  "song-scoped request gate stays inside the authorized WebPanel source");
assert.match(ownerSource,/TrackRequestResponse\.resolve\(/,
  "native Suggest outcome must be parsed from the server response body");
assert.match(ownerSource,/connection\.getErrorStream\(\)/,
  "HTTP 409 duplicate/approval responses must be read");
assert.match(javaSource,/expectedSuggestionIdentity/);
assert.match(javaSource,/clientSuggestionIdentity\.equals\(expectedSuggestionIdentity\)/);
assert.match(script,/applySuggestionResult\(data\.status\|\|"",data\.requestToken\|\|"",data\.requestIdentity\|\|""\)/);
assert.doesNotMatch(javaSource,/if\(!control\.hasSession\(\)\|\|suggestionBusy\)return;/,
  "native Suggest must never silently drop a click while another song is resolving");
assert.match(javaSource,/background\.resolveVerifiedContributionForSuggest\(/,
  "Suggest reuses the already server-verified exact ID-B GET");
assert.match(javaSource,/control\.requestTrack\(verified\.trackIdB/,
  "Suggest uses the existing authenticated server POST path");
const suggestNativeStart=javaSource.indexOf('case "suggest": {');
const suggestNativeEnd=javaSource.indexOf('case "support":',suggestNativeStart);
assert.ok(suggestNativeStart>0&&suggestNativeEnd>suggestNativeStart);
const suggestNative=javaSource.slice(suggestNativeStart,suggestNativeEnd);
assert.doesNotMatch(suggestNative,/resolveContributionIdForSubmit|NativeIdBSubmissionWait|lastVerifiedContributionDisplay=null/,
  "no strict ID-B wait or destructive GET reset before Suggest POST");
assert.match(suggestNative,/requiredVerifiedSerial=d\.optLong\("verifiedSerial",0L\)/);
assert.match(suggestNative,/currentSuggestSourceMatches\(suggested,verified\)/);
assert.equal((suggestNative.match(/currentSuggestSourceMatches\(suggested,verified\)/g)||[]).length,1,
  "Suggest performs one live ID-B check at the final POST boundary");
const noIdbGapStart=backgroundSource.indexOf("if(idb==null) {");
const noIdbGapEnd=backgroundSource.indexOf("unresolvedRetries=0;",noIdbGapStart);
assert.ok(noIdbGapStart>=0&&noIdbGapEnd>noIdbGapStart,"background proof-gap branch exists");
const noIdbGap=backgroundSource.slice(noIdbGapStart,noIdbGapEnd);
assert.match(noIdbGap,/sourceId==null[\s\S]*?prior\.available&&prior\.verifiedSerial>0L/,
  "same-song/account/revision keeps the last successful exact-ID-B GET through a missing Source join");
assert.match(noIdbGap,/if\(!retained\)contributionPresence\.observe\(/,
  "a real identity change still invalidates the old contribution state");
const suggestResolverStart=backgroundSource.indexOf("void resolveVerifiedContributionForSuggest(");
const suggestResolverEnd=backgroundSource.indexOf("boolean currentSuggestSourceMatches(",suggestResolverStart);
assert.ok(suggestResolverStart>=0&&suggestResolverEnd>suggestResolverStart);
const suggestResolver=backgroundSource.slice(suggestResolverStart,suggestResolverEnd);
assert.match(suggestResolver,/verifiedNoneForSubmit\(/);
assert.doesNotMatch(suggestResolver,/currentA1513IdBForStatusRead/,
  "do not re-resolve the same Source before the final POST guard");
const requestTrackStart=ownerSource.indexOf("void requestTrack(String input,String artist,String title,\n            java.util.function.BooleanSupplier stillCurrent");
const requestTrackEnd=ownerSource.indexOf("private static boolean safeLabel(",requestTrackStart);
assert.ok(requestTrackStart>=0&&requestTrackEnd>requestTrackStart);
const requestTrack=ownerSource.slice(requestTrackStart,requestTrackEnd);
assert.equal((requestTrack.match(/stillCurrent\.getAsBoolean\(\)/g)||[]).length,1,
  "the expensive current-track/ID-B predicate runs once");
assert.ok(requestTrack.indexOf("String token=access(generation)")<requestTrack.indexOf("stillCurrent.getAsBoolean()")
  &&requestTrack.indexOf("stillCurrent.getAsBoolean()")<requestTrack.indexOf("submitTrackMultipart("),
  "the single live ID-B check runs after token acquisition and immediately before POST");
assert.match(suggestNative,/SUGGEST_POST/);
const uploadNativeStart=javaSource.indexOf('case "upload-submit":');
const uploadNativeEnd=javaSource.indexOf('case "diagnostics":',uploadNativeStart);
assert.ok(uploadNativeStart>0&&uploadNativeEnd>uploadNativeStart);
const uploadNative=javaSource.slice(uploadNativeStart,uploadNativeEnd);
assert.match(javaSource,/background\.resolveVerifiedContributionForUpload\(/,
  "Upload shares the successful exact ID-B status GET, not a second issuer proof");
assert.match(uploadNative,/resolveVerifiedContributionForUpload\(pinnedUpload,/);
assert.match(uploadNative,/currentSuggestSourceMatches\(pinnedUpload,verified\)/);
assert.doesNotMatch(uploadNative,/resolveContributionIdForSubmit|NativeIdBSubmissionWait/,
  "Upload must not use the 45-second strict ID-B wait");
assert.doesNotMatch(uploadNative.split("control.customerUpload(")[0],
  /background\.refreshContributionStatus\(\)/,
  "Upload must not clear its exact server GET before the POST");
assert.match(javaSource,/case "upload-config":\s+background\.refreshContributionStatusForRead\(\)/,
  "opening Upload is a non-destructive status read");
assert.match(script,/verifiedSerial:Number\(currentSongState\.contribution\?\.verifiedSerial\)\|\|0/,
  "explicit submit carries latest verified GET serial");
assert.match(script,/failSuggestionWithoutCallback\(requestToken,requestIdentity\),20_000/,
  "lost native callback has a finite UI failure");
assert.match(script,/if\(suggestionFailure&&!suggestionSubmitting\)/,
  "Suggest error message visible and retry slot retained");
assert.doesNotMatch(javaSource,/SuggestionPreflight/,
  "informational requestStatus is not promoted into a new native action gate");
const suggestClickStart = script.indexOf('q("[data-suggest-submit]")?.addEventListener("click",()=>{');
const suggestClickEnd = script.indexOf("\n});", suggestClickStart) + 4;
assert.ok(suggestClickStart >= 0 && suggestClickEnd > suggestClickStart,
  "Suggest click handler exists");
const suggestClickSource = script.slice(suggestClickStart, suggestClickEnd);
assert.ok(suggestClickSource.indexOf("!serverStateAllowsSuggest")
  < suggestClickSource.indexOf('send("suggest"'),
  "no Suggest POST can start until the current server state is NONE/NONE");
function extractNestedClass(source, marker) {
  const start = source.indexOf(marker);
  assert.ok(start >= 0, "missing nested Java contract: " + marker);
  const open = source.indexOf("{", start);
  let depth = 0;
  for (let i = open; i < source.length; i++) {
    if (source[i] === "{") depth++;
    else if (source[i] === "}") {
      depth--;
      if (depth === 0) return source.slice(start, i + 1);
    }
  }
  throw new Error("unbalanced nested Java contract: " + marker);
}
const responseClass = extractNestedClass(ownerSource, "static final class TrackRequestResponse {");
const gateClass = extractNestedClass(javaSource, "static final class SuggestionRequestGate {");
const contributionViewClass = extractNestedClass(
  contributionSource, "static final class View {"
);
const displayCacheClass = extractNestedClass(
  javaSource, "static final class VerifiedContributionDisplayCache {"
);
const contractHarness = `package pro.celikom.a1exitwitness;
final class NativeSuggestContractHarness {
${responseClass}
${gateClass}
  static final class NativeTrackContributionPresence {
${contributionViewClass}
  }
${displayCacheClass}
  public static void main(String[] args) {
    equal("track_request_submitted", TrackRequestResponse.resolve(202,false,"pending",91L,"none","pending",""), "new record");
    equal("track_pending", TrackRequestResponse.resolve(202,true,"pending",91L,"none","pending",""), "duplicate pending");
    equal("track_reviewed", TrackRequestResponse.resolve(202,true,"reviewed",91L,"none","reviewed",""), "reviewed duplicate is closed");
    equal("track_already_approved", TrackRequestResponse.resolve(202,true,"pending",91L,"approved","none",""), "approved audio");
    equal("track_audio_pending", TrackRequestResponse.resolve(202,true,"pending",91L,"pending","none",""), "pending audio duplicate");
    equal("track_audio_pending", TrackRequestResponse.resolve(409,false,"",0L,"","","track_pending"), "pending audio conflict");
    equal("track_already_approved", TrackRequestResponse.resolve(409,false,"",0L,"","","track_already_approved"), "approved conflict");
    equal("login_required", TrackRequestResponse.resolve(401,false,"",0L,"","",""), "401");
    equal("track_request_failed", TrackRequestResponse.resolve(429,false,"",0L,"","",""), "429");
    equal("track_request_failed", TrackRequestResponse.resolve(202,false,"pending",0L,"none","pending",""), "missing request ID");
    equal("track_request_failed", TrackRequestResponse.resolve(202,false,"pending",91L,"none","none",""), "inconsistent state");
    equal("track_request_failed", TrackRequestResponse.resolve(500,false,"pending",91L,"none","pending",""), "server failure");
    SuggestionRequestGate gate = new SuggestionRequestGate();
    SuggestionRequestGate.Ticket first = gate.begin("account|song-A|revision-1");
    if (first == null || !gate.isCurrent(first)) throw new AssertionError("first request starts");
    if (gate.begin("account|song-A|revision-1") != null) throw new AssertionError("same-song double submit blocked");
    SuggestionRequestGate.Ticket second = gate.begin("account|song-B|revision-2");
    if (second == null || !gate.isCurrent(second) || gate.isCurrent(first)) throw new AssertionError("new song supersedes old request");
    gate.finish(first);
    if (!gate.isCurrent(second)) throw new AssertionError("late old callback cannot clear new request");
    gate.finish(second);
    if (gate.isCurrent(second)) throw new AssertionError("finished ticket inactive");
    if (gate.begin("account|song-B|revision-2") == null) throw new AssertionError("retry allowed after finish");
    VerifiedContributionDisplayCache displayCache = new VerifiedContributionDisplayCache();
    Object songA = new Object();
    NativeTrackContributionPresence.View pending = new NativeTrackContributionPresence.View(
        true,false,"pending","none",1L,5L,"account-A",41L);
    displayCache.resolve(songA,1L,5L,pending);
    for (int i=0;i<20;i++) {
      NativeTrackContributionPresence.View restored = displayCache.resolve(
          songA,1L,5L,NativeTrackContributionPresence.View.unknown(1L,5L,"account-A"));
      assertDisplay(restored,"pending","none",0L,"reopened pending "+i);
    }
    NativeTrackContributionPresence.View reviewed = new NativeTrackContributionPresence.View(
        true,false,"reviewed","none",1L,5L,"account-A",42L);
    displayCache.resolve(songA,1L,5L,reviewed);
    assertDisplay(displayCache.resolve(songA,1L,5L,
        NativeTrackContributionPresence.View.unknown(1L,5L,"account-A")),
        "reviewed","none",0L,"reopened reviewed");
    NativeTrackContributionPresence.View none = new NativeTrackContributionPresence.View(
        true,false,"none","none",1L,5L,"account-A",43L);
    displayCache.resolve(songA,1L,5L,none);
    assertDisplay(displayCache.resolve(songA,1L,5L,
        NativeTrackContributionPresence.View.unknown(1L,5L,"account-A")),
        "none","none",0L,"reopened NONE remains read-only");
    NativeTrackContributionPresence.View approved = new NativeTrackContributionPresence.View(
        true,false,"none","approved",1L,5L,"account-A",44L);
    displayCache.resolve(songA,1L,5L,approved);
    assertDisplay(displayCache.resolve(songA,1L,5L,
        NativeTrackContributionPresence.View.unknown(1L,5L,"account-A")),
        "none","approved",0L,"reopened APPROVED remains read-only");
    displayCache.resolve(songA,1L,5L,pending);
    Object songB = new Object();
    assertUnknown(displayCache.resolve(songB,1L,5L,
        NativeTrackContributionPresence.View.unknown(1L,5L,"account-A")),"A to B clears cache");
    assertUnknown(displayCache.resolve(songA,1L,5L,
        NativeTrackContributionPresence.View.unknown(1L,5L,"account-A")),"B to A cannot restore stale A");
    displayCache.resolve(songA,1L,5L,pending);
    assertUnknown(displayCache.resolve(songA,1L,5L,
        NativeTrackContributionPresence.View.unknown(1L,5L,"account-B")),"account change clears cache");
    displayCache.resolve(songA,1L,5L,pending);
    assertUnknown(displayCache.resolve(songA,2L,5L,
        NativeTrackContributionPresence.View.unknown(2L,5L,"account-A")),"revision change clears cache");
    displayCache.resolve(songA,1L,5L,pending);
    assertUnknown(displayCache.resolve(songA,1L,6L,
        NativeTrackContributionPresence.View.unknown(1L,6L,"account-A")),"owner epoch change clears cache");
    System.out.println("NATIVE_SUGGEST_CONTRACTS_PASS");
  }
  private static void assertDisplay(NativeTrackContributionPresence.View view,
      String request,String audio,long serial,String label) {
    if(!view.available || !request.equals(view.requestStatus)
        || !audio.equals(view.audioStatus) || view.verifiedSerial!=serial) {
      throw new AssertionError(label+" expected="+request+"/"+audio+"/"+serial
          +" actual="+view.available+"/"+view.requestStatus+"/"+view.audioStatus+"/"+view.verifiedSerial);
    }
  }
  private static void assertUnknown(NativeTrackContributionPresence.View view,String label) {
    if(view.available || !"unknown".equals(view.requestStatus)
        || !"unknown".equals(view.audioStatus)) {
      throw new AssertionError(label+" must fail closed, got="+view.available+"/"+view.requestStatus+"/"+view.audioStatus);
    }
  }
  private static void equal(String expected, String actual, String label) {
    if (!expected.equals(actual)) throw new AssertionError(label + " expected=" + expected + " actual=" + actual);
  }
}`;
const contractDir = mkdtempSync(join(tmpdir(), "celikom-suggest-contract-"));
try {
  const contractFile = join(contractDir, "NativeSuggestContractHarness.java");
  writeFileSync(contractFile, contractHarness);
  execFileSync("javac", ["--release", "17", "-d", contractDir, contractFile], { stdio: "pipe" });
  const contractOutput = execFileSync("java", ["-cp", contractDir, "pro.celikom.a1exitwitness.NativeSuggestContractHarness"], { encoding: "utf8" });
  assert.match(contractOutput, /NATIVE_SUGGEST_CONTRACTS_PASS/);
} finally {
  rmSync(contractDir, { recursive: true, force: true });
}
assert.equal(script.includes("suggestionRequestState"),false,
  "the old separate suggest-presence result must not control action availability");
assert.match(script,/const previousSuggestionIdentity=suggestionIdentity\(\);/,
  "the proposal guard is reset only when the current song identity changes");
assert.doesNotMatch(originalHtml, /data-action="restore"|Вернуть оригинал/,
  "the removed Restore Original button must not be visible");
assert.doesNotMatch(script, /if\(a==="restore"\)/,
  "the removed Restore Original click handler must not remain in WebView JS");
const startup = script.slice(script.lastIndexOf('accountView("login");'));
assert.equal(startup.includes('send("refresh-song")'), false,
  "WebPanel startup must hydrate the current snapshot without a presence request");
assert.equal(script.includes('send("refresh-song-force")'), false,
  "opening Suggest/Upload panels must not force a repeat presence request");
const start = script.indexOf("function renderCurrentSong(data) {");
const end = script.indexOf("\nfunction accountView(screen) {", start);
assert.ok(start >= 0 && end > start, "Could not isolate the embedded renderCurrentSong function");
const rendererSource = script.slice(start, end);
const serverGateStart = script.indexOf("function suggestionServerStateAllowsSubmit(state){");
const serverGateEnd = script.indexOf("\nfunction checkSuggestionRequest()", serverGateStart);
assert.ok(serverGateStart >= 0 && serverGateEnd > serverGateStart,
  "the Suggest form requires a current server-known no-request state");
const serverGateSource = script.slice(serverGateStart, serverGateEnd);
const suggestionCheckStart = script.indexOf("function checkSuggestionRequest(){");
const suggestionCheckEnd = script.indexOf("\n}", suggestionCheckStart) + 2;
assert.ok(suggestionCheckStart >= 0 && suggestionCheckEnd > suggestionCheckStart,
  "opening Suggest starts the shared exact-ID-B status refresh");
const suggestionCheckSource = script.slice(suggestionCheckStart, suggestionCheckEnd);
const reuseResultStart = script.indexOf('if(event==="suggest-presence-reused"){');
const reuseResultEnd = script.indexOf('if(event==="notification-action")',reuseResultStart);
assert.ok(reuseResultStart>0&&reuseResultEnd>reuseResultStart);
const reuseResultSource=script.slice(reuseResultStart,reuseResultEnd);
assert.equal(suggestionCheckSource.includes("suggestionSubmitting=false"),false,
  "opening Suggest must not clear an in-flight proposal submission guard");
const modeStart = script.indexOf("function settleModeResult() {");
const modeEnd = script.indexOf("\nfunction maybeOpenNotificationUpload()", modeStart);
assert.ok(modeStart >= 0 && modeEnd > modeStart,
  "Must load the real native next-track mode renderer");
const modeRendererSource = script.slice(modeStart, modeEnd);

const buildRenderer = new Function([
  "const elements = new Map();",
  "function q(selector) {",
  "  if (!elements.has(selector)) elements.set(selector, {",
  "    hidden: false, disabled: false, textContent: \"\", dataset: {}, style: {}, attributes: {},",
  "    setAttribute(name, value) { this.attributes[name] = String(value); }",
  "  });",
  "  return elements.get(selector);",
  "}",
  "function text(selector, value) { q(selector).textContent = value == null ? \"\" : String(value); }",
  "function show(selector, visible) { q(selector).hidden = !visible; }",
  "function note(selector, value, kind = \"info\") {",
  "  const el = q(selector); el.textContent = value == null ? \"\" : String(value); el.hidden = !value; el.dataset.kind = kind;",
  "}",
  "const sent = [];",
  "function send(name, data = {}) { sent.push({ name, data }); }",
  "function maybeOpenNotificationUpload() {}",
  "function maybeOpenNotificationSuggest() {}",
  "let currentSongState = {",
  "  hasTrack: false, title: \"\", artist: \"\", duration: \"\", trackId: \"\",",
  "  publisherTrackIdOwnerEpoch: -1, revision: 0, ownerEpoch: 0, stateSequence: 0,",
  "  signed: false, versionStatus: \"unknown\", connectionStatus: \"original\",",
  "  playbackStatus: \"unknown\", connectionLabel: \"Отключено\", versionLabel: \"\", suggestionReceiptStatus: \"\",",
  "  canSuggest: false, canUpload: false",
  "};",
  "let signed = true, enabled = false, uploading = false, chosen = false, checkingFile = false;",
  "let acceptedUploadIdentity=\"\", uploadingIdentity=\"\";",
  "let pendingModeIntent = null, modeFeedback = \"\", modeFeedbackKind = \"info\";",
  "let suggestionSubmitting = false, suggestionStage = \"\", suggestionFailure = \"\";",
  "let suggestionRequestIdentity = \"\", suggestionRequestToken = \"\", suggestionSubmittedIdentity = \"\", suggestionResultStatus = \"\";",
  "let suggestionTestRequestSerial = 0;",
  "let suggestionReadIdentity=\"\", suggestionReadBaseline=0;",
  "function clearSuggestionWatchdog() {}",
  "const suggestionIdentity=()=>[currentSongState.id,currentSongState.trackId,currentSongState.revision,currentSongState.ownerEpoch].join(\"|\");",
  "const suggestionReadKey=()=>suggestionIdentity()+\"|\"+(currentSongState.contribution?.accountKey||\"\");",
  "const suggestionFreshForSubmit=state=>suggestionReadIdentity===suggestionReadKey() &&Number(state.contribution?.verifiedSerial)>suggestionReadBaseline &&suggestionServerStateAllowsSubmit(state);",
  serverGateSource,
  suggestionCheckSource,
  modeRendererSource,
  "function receiveNativeResult(event,data){",
  reuseResultSource,
  "}",
  rendererSource,
  "return { renderCurrentSong, q, failManualStart, checkSuggestionRequest, receiveNativeResult, suggestionServerStateAllowsSubmit, get sent() { return sent; }, setModeIntent(x) { pendingModeIntent=x; modeFeedback=\"\"; },",
  "setAcceptedUploadIdentity(value) { acceptedUploadIdentity=value; },",
  "setSuggestionSubmitting(value) { suggestionSubmitting=value; suggestionStage=value?\"idb_wait\":\"\"; if(value) { suggestionRequestIdentity=suggestionIdentity(); suggestionRequestToken=\"test-\"+(++suggestionTestRequestSerial); } else { suggestionRequestIdentity=\"\"; suggestionRequestToken=\"\"; } },",
  "setSuggestionStage(stage) { suggestionStage=stage; },",
  "get suggestionRequestToken() { return suggestionRequestToken; },",
  "get suggestionRequestIdentity() { return suggestionRequestIdentity; },",
  "get suggestionSubmitting() { return suggestionSubmitting; },",
  "setSuggestionStage(stage) { suggestionStage=stage; },",
  "applySuggestionResult,",
  "get state() { return currentSongState; } };"
].join("\n"));

const ui = buildRenderer();
ui.q("[data-suggest-panel]").hidden = true;
ui.q("[data-upload-panel]").hidden = true;

const payload = (overrides = {}) => {
  const data = Object.assign({
    hasTrack: true,
    id: "media-session-A",
    title: "Песня A",
    artist: "Артист A",
    duration: "03:02",
    trackId: "111111111",
    publisherTrackIdOwnerEpoch: 5,
    revision: 1,
    ownerEpoch: 5,
    stateSequence: 1,
    signed: true,
    versionStatus: "none",
    versionStatusRefreshing: false,
    versionLabel: "Версии нет",
    suggestionReceiptStatus: "",
    suggestionReceiptVerifiedSerial: 0,
    connectionStatus: "working",
    playbackStatus: "playing",
    connectionLabel: "Работает",
    canSuggest: true,
    canUpload: true
  }, overrides);
  if (!Object.prototype.hasOwnProperty.call(overrides, "contribution")) {
    data.contribution = {
      available: true, refreshing: false, requestStatus: "none",
      audioStatus: "none", revision: data.revision, ownerEpoch: data.ownerEpoch,
      verifiedSerial: 1, accountKey:"account-A"
    };
  }
  return data;
};

const assertButtons = (suggestDisabled, uploadDisabled, version, target = ui) => {
  const suggest = target.q("[data-action=suggest]");
  const upload = target.q("[data-action=add]");
  assert.equal(suggest.hidden, false, "suggest CTA must remain visible");
  assert.equal(upload.hidden, false, "upload CTA must remain visible");
  // A1-485: approved is NEVER openable; only pending audio is a
  // verified, read-only status card. Proposals leave the upload form usable.
  const state=target.state;
  const verified=!!state.hasTrack&&state.signed===true
    &&state.statusIdentityVerified===true
    &&state.versionStatus==="pending"&&!state.versionStatusRefreshing;
  const approved=state.versionStatus==="approved";
  assert.equal(suggest.disabled,approved||!(!state.versionStatusRefreshing&&state.versionStatus==="none"
    &&state.canSuggest&&state.signed||verified),
    "top-level Suggest requires a verified catalogue status, while inner button keeps its slot");
  assert.equal(upload.disabled,approved||!(!state.versionStatusRefreshing&&state.versionStatus==="none"
    &&state.canUpload&&state.signed||verified),
    "upload must be disabled when approved, or otherwise require verified action");
  assert.equal(suggest.dataset.version, version);
  assert.equal(upload.dataset.version, version);
};

ui.renderCurrentSong(payload());
assert.equal(ui.q("[data-track]").textContent, "Песня A — Артист A");

const suggestionWaitUi=buildRenderer();
suggestionWaitUi.q("[data-suggest-panel]").hidden=false;
suggestionWaitUi.renderCurrentSong(payload());
suggestionWaitUi.setSuggestionSubmitting(true);
suggestionWaitUi.renderCurrentSong(payload({stateSequence:2}));
assert.equal(suggestionWaitUi.q("[data-suggest-note]").hidden,true,
  "Suggest must not expose the internal public-ID resolver as a separate status panel");
assert.equal(suggestionWaitUi.q("[data-suggest-note]").textContent,"");
assert.equal(suggestionWaitUi.q("[data-suggest-submit]").disabled,true,
  "repeat Suggest taps remain blocked during submission");
assert.equal(suggestionWaitUi.q("[data-suggest-submit]").textContent,"Проверяем песню…",
  "the button must not claim POST has started while exact ID-B proof is resolving");
suggestionWaitUi.setSuggestionStage("post");
suggestionWaitUi.renderCurrentSong(payload({stateSequence:2}));
assert.equal(suggestionWaitUi.q("[data-suggest-submit]").textContent,"Отправляем…",
  "POST feedback starts only after exact ID-B proof is ready");
assert.equal(suggestionWaitUi.q("[data-suggest-submit]").attributes["aria-busy"],"true");
suggestionWaitUi.setSuggestionSubmitting(false);
suggestionWaitUi.renderCurrentSong(payload({stateSequence:3}));
assert.equal(suggestionWaitUi.q("[data-suggest-note]").hidden,true,
  "terminal Suggest result leaves the status slot empty");
assert.equal(suggestionWaitUi.q("[data-suggest-submit]").disabled,true,
  "an out-of-band completion cannot authorize another POST without a fresh read");
assert.equal(suggestionWaitUi.q("[data-suggest-submit]").textContent,"Отправить предложение");

const suggestionResultUi=buildRenderer();
suggestionResultUi.q("[data-suggest-panel]").hidden=false;
suggestionResultUi.renderCurrentSong(payload());
suggestionResultUi.setSuggestionSubmitting(true);
suggestionResultUi.applySuggestionResult("track_request_submitted",suggestionResultUi.suggestionRequestToken,suggestionResultUi.suggestionRequestIdentity);
suggestionResultUi.renderCurrentSong(payload({stateSequence:2}));
assert.equal(suggestionResultUi.q("[data-suggest-result]").hidden,false,
  "a confirmed server submission must open the existing result card");
assert.equal(suggestionResultUi.q("[data-suggest-result-title]").textContent,"Предложение отправлено");
assert.equal(suggestionResultUi.q("[data-suggest-result-note]").textContent,
  "Песня передана администраторам на\u00a0рассмотрение.");
assert.equal(suggestionResultUi.q("[data-suggest-submit]").hidden,true,
  "a submitted song cannot be sent twice from the same identity");
suggestionResultUi.renderCurrentSong(payload({
  id:"media-session-B",trackId:"222222222",revision:2,stateSequence:3
}));
assert.equal(suggestionResultUi.q("[data-suggest-result]").hidden,true,
  "a result from the previous song must not leak into a new song identity");
assert.equal(suggestionResultUi.q("[data-suggest-submit]").hidden,false);

// A late result from song A must not clear or mark a newer request for song B.
const staleSuggestionUi=buildRenderer();
staleSuggestionUi.q("[data-suggest-panel]").hidden=false;
staleSuggestionUi.renderCurrentSong(payload({id:"stale-A",trackId:"111111111",revision:1}));
staleSuggestionUi.setSuggestionSubmitting(true);
const oldToken=staleSuggestionUi.suggestionRequestToken;
const oldIdentity=staleSuggestionUi.suggestionRequestIdentity;
staleSuggestionUi.renderCurrentSong(payload({id:"current-B",trackId:"222222222",revision:2,stateSequence:2}));
staleSuggestionUi.setSuggestionSubmitting(true);
const newToken=staleSuggestionUi.suggestionRequestToken;
const newIdentity=staleSuggestionUi.suggestionRequestIdentity;
staleSuggestionUi.applySuggestionResult("track_request_submitted",oldToken,oldIdentity);
assert.equal(staleSuggestionUi.suggestionSubmitting,true,
  "late A result must not clear B submission state");
assert.equal(staleSuggestionUi.suggestionRequestToken,newToken,
  "late A result must not consume B request token");
assert.equal(staleSuggestionUi.q("[data-suggest-result]").hidden,true,
  "late A result must not mark B as submitted");
staleSuggestionUi.applySuggestionResult("track_request_submitted",newToken,newIdentity);
assert.equal(staleSuggestionUi.suggestionSubmitting,false);
assert.equal(staleSuggestionUi.q("[data-suggest-result-title]").textContent,"Предложение отправлено");

// Audio moderation is not a submitted proposal and must not create a receipt.
const audioPendingUi=buildRenderer();
audioPendingUi.q("[data-suggest-panel]").hidden=false;
audioPendingUi.renderCurrentSong(payload());
audioPendingUi.setSuggestionSubmitting(true);
audioPendingUi.applySuggestionResult("track_audio_pending",
  audioPendingUi.suggestionRequestToken,audioPendingUi.suggestionRequestIdentity);
assert.equal(audioPendingUi.q("[data-suggest-result]").hidden,true);
assert.equal(audioPendingUi.q("[data-suggest-submit]").hidden,false,
  "server audio-pending error keeps action slot visible for a later explicit retry");
assert.equal(audioPendingUi.q("[data-suggest-submit]").disabled,true,
  "failed send must not immediately repeat POST until another exact GET");
assert.equal(audioPendingUi.q("[data-suggest-note]").textContent,
  "Версия этой песни уже находится на\u00a0проверке. Предложение не отправлено.");

// A reviewed proposal is terminal and blocks a second submission.
const authoritativePendingUi=buildRenderer();
authoritativePendingUi.q("[data-suggest-panel]").hidden=false;
authoritativePendingUi.renderCurrentSong(payload({suggestionReceiptStatus:"",contribution:{
  available:true,refreshing:false,requestStatus:"pending",audioStatus:"none",revision:1,ownerEpoch:5,can_suggest:false
}}));
assert.equal(authoritativePendingUi.q("[data-suggest-result]").hidden,false,
  "a server pending request must show without any local receipt");
assert.equal(authoritativePendingUi.q("[data-suggest-result-title]").textContent,"Предложение уже на\u00a0проверке");
assert.equal(authoritativePendingUi.q("[data-suggest-submit]").hidden,true);
assert.equal(authoritativePendingUi.q("[data-suggest-submit]").disabled,true);
assert.equal(authoritativePendingUi.suggestionServerStateAllowsSubmit(authoritativePendingUi.state),false,
  "server pending plus can_suggest=false cannot submit or POST");

const reviewedUi=buildRenderer();
reviewedUi.q("[data-suggest-panel]").hidden=false;
reviewedUi.renderCurrentSong(payload({suggestionReceiptStatus:"",contribution:{
  available:true,refreshing:false,requestStatus:"reviewed",audioStatus:"none",revision:1,ownerEpoch:5
}}));
assert.equal(reviewedUi.q("[data-suggest-result]").hidden,false,
  "a reviewed server request must show its terminal result without a local receipt");
assert.equal(reviewedUi.q("[data-suggest-result-title]").textContent,"Предложение рассмотрено");
assert.equal(reviewedUi.q("[data-suggest-result-note]").textContent,"Администраторы уже рассмотрели это предложение.");
assert.equal(reviewedUi.q("[data-suggest-submit]").hidden,true);
assert.equal(reviewedUi.q("[data-suggest-submit]").disabled,true);
assert.equal(reviewedUi.q("[data-contribution-suggest]").textContent,"Предложение рассмотрено");
assert.equal(reviewedUi.suggestionServerStateAllowsSubmit(reviewedUi.state),false,
  "reviewed proposal cannot submit or POST");

const reopenedPendingUi=buildRenderer();
reopenedPendingUi.q("[data-suggest-panel]").hidden=false;
reopenedPendingUi.renderCurrentSong(payload({suggestionReceiptStatus:"",contribution:{
  available:true,refreshing:false,requestStatus:"pending",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:0,accountKey:"account-A",can_suggest:false
}}));
assert.equal(reopenedPendingUi.q("[data-suggest-result]").hidden,false,
  "a recreated WebPanel must show the previously verified PENDING without a local receipt");
assert.equal(reopenedPendingUi.q("[data-suggest-result-title]").textContent,"Предложение уже на\u00a0проверке");
assert.equal(reopenedPendingUi.q("[data-suggest-result-note]").textContent,
  "Эта песня уже находится у\u00a0администраторов на\u00a0рассмотрении.");
assert.equal(reopenedPendingUi.q("[data-suggest-submit]").hidden,true);
assert.equal(reopenedPendingUi.q("[data-suggest-submit]").disabled,true);
assert.equal(reopenedPendingUi.suggestionServerStateAllowsSubmit(reopenedPendingUi.state),false,
  "restored PENDING with verifiedSerial=0 is display-only and cannot authorize POST");
reopenedPendingUi.checkSuggestionRequest();
assert.ok(reopenedPendingUi.sent.length>=1,
  "reopening the panel must keep the native Suggest presence read path available");
assert.ok(reopenedPendingUi.sent.every(x=>x.name==="suggest-presence"),
  "a restored PENDING may read presence but must never POST a second proposal");
assert.ok(reopenedPendingUi.sent.every(x=>x.data.verifiedSerial===0),
  "a restored display state carries no fresh GET proof");

const duplicateSuggestionUi=buildRenderer();
duplicateSuggestionUi.q("[data-suggest-panel]").hidden=false;
duplicateSuggestionUi.renderCurrentSong(payload({versionStatus:"pending",statusIdentityVerified:true}));
assert.equal(duplicateSuggestionUi.q("[data-suggest-result-title]").textContent,"Версия уже на\u00a0проверке");

const uploadDuplicateUi=buildRenderer();
uploadDuplicateUi.q("[data-upload-panel]").hidden=false;
uploadDuplicateUi.renderCurrentSong(payload({versionStatus:"pending",statusIdentityVerified:true}));
assert.equal(uploadDuplicateUi.q("[data-upload-result]").hidden,false);
assert.equal(uploadDuplicateUi.q("[data-upload-result-title]").textContent,"Версия уже на\u00a0проверке");
assert.equal(uploadDuplicateUi.q("[data-upload-result-note]").textContent,
  "Версия этой песни уже у\u00a0администраторов на\u00a0проверке. Повторная загрузка не нужна.");

assert.ok(script.includes("Эта песня уже находится у\\u00a0администраторов на\\u00a0рассмотрении."));
assert.ok(script.includes("Версия этой песни уже у\\u00a0администраторов на\\u00a0проверке. Повторно предлагать её не нужно."));
assert.ok(script.includes("Версия этой песни уже находится на\\u00a0проверке. Предложение не отправлено."));

// Opening the form without a fresh native-validated receipt still requests
// the same exact-ID-B GET and cannot POST based on a retained UI label.
const openedBeforeIdB=buildRenderer();
openedBeforeIdB.q("[data-suggest-panel]").hidden=false;
openedBeforeIdB.renderCurrentSong(payload());
assert.equal(openedBeforeIdB.q("[data-suggest-submit]").hidden,false);
openedBeforeIdB.checkSuggestionRequest();
assert.deepEqual(openedBeforeIdB.sent.map(x=>x.name),["suggest-presence"],
  "opening Suggest requests status only; it does not POST");
assert.equal(openedBeforeIdB.state.contribution.available,true,
  "read-only reopen keeps the last verified NONE state but blocks POST");
assert.equal(openedBeforeIdB.state.contribution.refreshing,false,
  "opening must not change previously verified server status");
assert.equal(openedBeforeIdB.q("[data-suggest-submit]").hidden,false,
  "reopening NONE preserves the button slot through async GET");
assert.equal(openedBeforeIdB.q("[data-suggest-submit]").disabled,true);
assert.equal(openedBeforeIdB.q("[data-suggest-note]").textContent,
  "");
openedBeforeIdB.renderCurrentSong(payload({contribution:{
  available:true,refreshing:false,requestStatus:"pending",audioStatus:"none",
  revision:1,ownerEpoch:5,can_suggest:false
}}));
assert.equal(openedBeforeIdB.q("[data-suggest-result]").hidden,false,
  "late exact-ID-B pending state reaches an already-open form");
assert.equal(openedBeforeIdB.q("[data-suggest-result-title]").textContent,"Предложение уже на\u00a0проверке");
assert.equal(openedBeforeIdB.q("[data-suggest-submit]").hidden,true);
assert.deepEqual(openedBeforeIdB.sent.map(x=>x.name),["suggest-presence"],
  "pending discovery produces zero Suggest POSTs");

// A local receipt remains visible for display-only cached status, but a newer
// verified server NONE/NONE after admin deletion removes the stale result.
const displayOnlyReceiptUi=buildRenderer();
displayOnlyReceiptUi.q("[data-suggest-panel]").hidden=false;
displayOnlyReceiptUi.renderCurrentSong(payload({
  suggestionReceiptStatus:"track_request_submitted",
  contribution:{available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
    revision:1,ownerEpoch:5,verifiedSerial:0,accountKey:"account-A"}
}));
assert.equal(displayOnlyReceiptUi.q("[data-suggest-result]").hidden,false,
  "a display-only cached NONE cannot erase a local receipt before a fresh GET");

const deletedReceiptUi=buildRenderer();
deletedReceiptUi.q("[data-suggest-panel]").hidden=false;
deletedReceiptUi.renderCurrentSong(payload());
deletedReceiptUi.checkSuggestionRequest();
deletedReceiptUi.receiveNativeResult("suggest-presence-reused",{
  requestIdentity:"media-session-A|111111111|1|5",verifiedSerial:1,freshForMs:45000
});
deletedReceiptUi.setSuggestionSubmitting(true);
deletedReceiptUi.applySuggestionResult("track_request_submitted",
  deletedReceiptUi.suggestionRequestToken,deletedReceiptUi.suggestionRequestIdentity);
assert.equal(deletedReceiptUi.q("[data-suggest-result]").hidden,false,
  "a confirmed POST creates the local submitted result");
deletedReceiptUi.renderCurrentSong(payload({
  stateSequence:2,
  suggestionReceiptStatus:"track_request_submitted",
  suggestionReceiptVerifiedSerial:1,
  contribution:{available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
    revision:1,ownerEpoch:5,verifiedSerial:2,accountKey:"account-A"}
}));
assert.equal(deletedReceiptUi.q("[data-suggest-result]").hidden,true,
  "a newer verified NONE/NONE clears the in-memory submitted result after admin deletion");
assert.equal(deletedReceiptUi.q("[data-suggest-submit]").hidden,false,
  "the submit slot returns after the server confirms the request no longer exists");
assert.equal(deletedReceiptUi.q("[data-suggest-submit]").disabled,false,
  "the button is ready only because the newer exact GET proves NONE/NONE");

// Menu and shade reuse the SAME exact server GET. A fresh NONE/NONE response
// survives a temporary Source join gap only for the same song/revision/owner/account;
// the one live ID-B check remains at the final POST boundary.
// P2: while the form is CLOSED, current-song hydration prevalidates the
// existing signed GET. The first visible frame is ready (no disabled flash).
const primedBeforeOpen=buildRenderer();
primedBeforeOpen.q("[data-suggest-panel]").hidden=true;
primedBeforeOpen.renderCurrentSong(payload({contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:7,accountKey:"account-A"
}}));
assert.deepEqual(primedBeforeOpen.sent,[{name:"suggest-presence",data:{
  prime:true,requestIdentity:"media-session-A|111111111|1|5",verifiedSerial:7
}}],"closed-form proactive status check uses existing native proof and NEVER POSTs");
primedBeforeOpen.receiveNativeResult("suggest-presence-reused",{
  requestIdentity:"media-session-A|111111111|1|5",verifiedSerial:7,freshForMs:45000});
assert.equal(primedBeforeOpen.q("[data-suggest-panel]").hidden,true);
primedBeforeOpen.q("[data-suggest-panel]").hidden=false;
primedBeforeOpen.checkSuggestionRequest();
assert.equal(primedBeforeOpen.q("[data-suggest-submit]").disabled,false,
  "first visible frame is ready; opening does NOT dim/re-enable the button");
assert.equal(primedBeforeOpen.sent.length,1,
  "reopening the preverified same song does not make an extra HTTP status read");
primedBeforeOpen.renderCurrentSong(payload({stateSequence:2,contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:7,accountKey:"account-A"
}}));
assert.equal(primedBeforeOpen.q("[data-suggest-submit]").disabled,false);
primedBeforeOpen.renderCurrentSong(payload({stateSequence:3,contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:7,accountKey:"account-B"
}}));
assert.equal(primedBeforeOpen.q("[data-suggest-submit]").disabled,true,
  "account scope change invalidates even a preverified same-song ready button");
primedBeforeOpen.receiveNativeResult("suggest-presence-reused",{
  requestIdentity:"media-session-A|111111111|1|5",verifiedSerial:7,freshForMs:0});
assert.equal(primedBeforeOpen.q("[data-suggest-submit]").disabled,true,
  "expired native receipt may never re-enable a POST");

// A1-600: this is the UI state produced by the retained successful GET while
// a transient Source/MediaSession join gap is being retried in the background.
const freshShadeSuggest=buildRenderer();
freshShadeSuggest.q("[data-suggest-panel]").hidden=false;
freshShadeSuggest.renderCurrentSong(payload({contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:7,accountKey:"account-A"
}}));
freshShadeSuggest.checkSuggestionRequest();
assert.equal(freshShadeSuggest.q("[data-suggest-submit]").disabled,true,
  "retained labels cannot authorize POST before native validation");
assert.deepEqual(freshShadeSuggest.sent,[{name:"suggest-presence",data:{
  requestIdentity:"media-session-A|111111111|1|5",verifiedSerial:7}}],
  "fresh candidate goes through the original exact-source native read");
freshShadeSuggest.receiveNativeResult("suggest-presence-reused",{
  requestIdentity:"media-session-A|111111111|1|5",verifiedSerial:7,freshForMs:45000});
assert.equal(freshShadeSuggest.q("[data-suggest-submit]").disabled,false,
  "shade Suggest uses a native-verified GET without another ~10s HTTP read");
assert.equal(freshShadeSuggest.sent.length,1,"a native reuse does not send POST or repeat GET");
freshShadeSuggest.renderCurrentSong(payload({stateSequence:2,contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:7,accountKey:"account-A"
}}));
assert.equal(freshShadeSuggest.q("[data-suggest-submit]").disabled,false,
  "same-song notification hydration preserves already verified readiness");
freshShadeSuggest.renderCurrentSong(payload({id:"media-session-B",
  trackId:"222222222",title:"Песня B",revision:2,stateSequence:3,
  contribution:{available:false,refreshing:false,requestStatus:"unknown",
    audioStatus:"unknown",revision:2,ownerEpoch:5,verifiedSerial:0,accountKey:"account-A"}}));
freshShadeSuggest.receiveNativeResult("suggest-presence-reused",{
  requestIdentity:"media-session-A|111111111|1|5",verifiedSerial:7,freshForMs:45000});
assert.equal(freshShadeSuggest.q("[data-suggest-submit]").disabled,true,
  "a late previous-track native reply never unlocks the new song");

const expiredShadeSuggest=buildRenderer();
expiredShadeSuggest.q("[data-suggest-panel]").hidden=false;
expiredShadeSuggest.renderCurrentSong(payload({contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:7,accountKey:"account-A"
}}));
expiredShadeSuggest.checkSuggestionRequest();
assert.equal(expiredShadeSuggest.q("[data-suggest-submit]").disabled,true,
  "expired native GET must demand a fresh status (no positive native reply)");
assert.deepEqual(expiredShadeSuggest.sent.map(x=>x.name),["suggest-presence"]);
expiredShadeSuggest.receiveNativeResult("suggest-presence-reused",{
  requestIdentity:"media-session-A|111111111|1|5",verifiedSerial:6,freshForMs:45000});
assert.equal(expiredShadeSuggest.q("[data-suggest-submit]").disabled,true,
  "wrong serial cannot authorize the reusable receipt");

const pendingShadeSuggest=buildRenderer();
pendingShadeSuggest.q("[data-suggest-panel]").hidden=false;
pendingShadeSuggest.renderCurrentSong(payload({contribution:{
  available:true,refreshing:false,requestStatus:"pending",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:7,accountKey:"account-A"
}}));
pendingShadeSuggest.checkSuggestionRequest();
assert.equal(pendingShadeSuggest.q("[data-suggest-submit]").hidden,true);
assert.equal(pendingShadeSuggest.sent[0].data.verifiedSerial,0,
  "pending proposals cannot request a reusable NONE receipt");
pendingShadeSuggest.receiveNativeResult("suggest-presence-reused",{
  requestIdentity:"media-session-A|111111111|1|5",verifiedSerial:7,freshForMs:45000});
assert.equal(pendingShadeSuggest.q("[data-suggest-submit]").hidden,true);
assert.equal(pendingShadeSuggest.q("[data-suggest-submit]").disabled,true);

const knownPendingReopenUi=buildRenderer();
knownPendingReopenUi.q("[data-suggest-panel]").hidden=false;
knownPendingReopenUi.renderCurrentSong(payload({suggestionReceiptStatus:"",contribution:{
  available:true,refreshing:false,requestStatus:"pending",audioStatus:"none",
  revision:1,ownerEpoch:5
}}));
knownPendingReopenUi.checkSuggestionRequest();
assert.equal(knownPendingReopenUi.state.contribution.available,true);
assert.equal(knownPendingReopenUi.state.contribution.refreshing,false,
  "verified pending must not flicker to refreshing on form open");
assert.equal(knownPendingReopenUi.q("[data-suggest-result-title]").textContent,
  "Предложение уже на\u00a0проверке",
  "reopening the same verified request must not flash a red error");
assert.equal(knownPendingReopenUi.q("[data-suggest-submit]").hidden,true);
assert.deepEqual(knownPendingReopenUi.sent.map(x=>x.name),["suggest-presence"]);
knownPendingReopenUi.renderCurrentSong(payload({stateSequence:2,contribution:{
  available:true,refreshing:true,requestStatus:"pending",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:1,accountKey:"account-A"
}}));
assert.equal(knownPendingReopenUi.q("[data-suggest-result]").hidden,false,
  "pending card remains visible during background GET");
assert.equal(knownPendingReopenUi.q("[data-suggest-result-title]").textContent,
  "Предложение уже на\u00a0проверке");
assert.equal(knownPendingReopenUi.q("[data-suggest-submit]").hidden,true);

const failedPresenceUi=buildRenderer();
failedPresenceUi.q("[data-suggest-panel]").hidden=false;
failedPresenceUi.renderCurrentSong(payload({contribution:{
  available:false,refreshing:false,requestStatus:"unknown",audioStatus:"unknown",
  revision:1,ownerEpoch:5
}}));
assert.equal(failedPresenceUi.q("[data-suggest-submit]").hidden,false,
  "unknown read keeps the Suggest button present");
assert.equal(failedPresenceUi.q("[data-suggest-submit]").disabled,true,
  "unknown read can NEVER submit");
assert.equal(failedPresenceUi.q("[data-suggest-note]").hidden,true,
  "one-slot UI must not replace the disabled button with a false error");
assert.equal(failedPresenceUi.suggestionServerStateAllowsSubmit(failedPresenceUi.state),false);


const failedAfterFormOpen=buildRenderer();
failedAfterFormOpen.q("[data-suggest-panel]").hidden=false;
failedAfterFormOpen.renderCurrentSong(payload());
failedAfterFormOpen.checkSuggestionRequest();
assert.equal(failedAfterFormOpen.q("[data-suggest-note]").textContent,
  "");
failedAfterFormOpen.renderCurrentSong(payload({contribution:{
  available:false,refreshing:false,requestStatus:"unknown",audioStatus:"unknown",
  revision:1,ownerEpoch:5
}}));
assert.equal(failedAfterFormOpen.q("[data-suggest-submit]").hidden,false,
  "a seek or transient no-proof read does not remove the Suggest control");
assert.equal(failedAfterFormOpen.q("[data-suggest-note]").hidden,true);
assert.equal(failedAfterFormOpen.q("[data-suggest-submit]").disabled,true,
  "fresh NONE/NONE read is still mandatory after an unknown result");
assert.deepEqual(failedAfterFormOpen.sent.map(x=>x.name),["suggest-presence"],
  "no-proof read does not generate Suggest POST");

// A1-590: presentation-only retained NONE has serial zero and cannot POST.
const seekHeldUi=buildRenderer();
seekHeldUi.q("[data-suggest-panel]").hidden=false;
seekHeldUi.renderCurrentSong(payload({contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:0,accountKey:"account-A"
}}));
seekHeldUi.checkSuggestionRequest();
assert.equal(seekHeldUi.q("[data-suggest-submit]").hidden,false);
assert.equal(seekHeldUi.q("[data-suggest-submit]").disabled,true);
assert.equal(seekHeldUi.sent.filter(x=>x.name==="suggest").length,0,
  "display-only retained NONE never emits a POST");
assert.match(javaSource,/SAME_SONG_VERIFIED_PRESENTATION_NO_POST/);
assert.match(javaSource,/live\.accountScope,0L\)/,
  "the retained view carries ZERO fresh POST serial");

const knownNoneUi=buildRenderer();
knownNoneUi.q("[data-suggest-panel]").hidden=false;
knownNoneUi.renderCurrentSong(payload({contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,can_suggest:true,
  verifiedSerial:1,accountKey:"account-A"
}}));
assert.equal(knownNoneUi.q("[data-suggest-submit]").hidden,false,
  "only a confirmed NONE/NONE server response restores normal submission");
assert.equal(knownNoneUi.q("[data-suggest-submit]").disabled,true,
  "cached NONE alone must never permit a new POST");
assert.equal(knownNoneUi.q("[data-suggest-note]").hidden,true);
assert.match(originalHtml,/data-suggest-action-slot[\s\S]*data-suggest-submit[\s\S]*data-suggest-note/,
  "submit and status note live in one action area");
const actionCss=JSON.parse(javaSource.match(/private static final String MOBILE_CSS = ("(?:\\.|[^"\\])*");/s)[1]);
assert.match(actionCss,/\[data-suggest-action-slot\] \[hidden\]\{display:none!important\}/);
assert.doesNotMatch(actionCss,/\[data-suggest-panel\] \[data-suggest-note\]\[hidden\]\{display:block!important/,
  "a hidden message must never reserve a fake blank spacer");
knownNoneUi.checkSuggestionRequest();
const noneBefore=knownNoneUi.q("[data-suggest-submit]");
assert.equal(noneBefore.hidden,false);
assert.equal(noneBefore.style.visibility,"",
  "the confirmed NONE button does not depend on CSS visibility trickery");
assert.equal(knownNoneUi.q("[data-suggest-note]").hidden,true,
  "the confirmed button cannot coexist with an extra status caption");
knownNoneUi.renderCurrentSong(payload({stateSequence:2,contribution:{
  available:true,refreshing:true,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:1,accountKey:"account-A"
}}));
assert.equal(noneBefore.hidden,false,"GET start cannot move the button");
assert.equal(knownNoneUi.q("[data-suggest-note]").hidden,true,
  "successful cached NONE never flashes extra text during a background GET");
assert.equal(noneBefore.disabled,true,"in-flight GET does not authorize POST");
knownNoneUi.renderCurrentSong(payload({stateSequence:3,contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:2,accountKey:"account-A"
}}));
assert.equal(noneBefore.hidden,false,"fresh successful GET keeps button geometry");
assert.equal(noneBefore.disabled,false,"only fresh NONE/NONE authorizes POST");
assert.equal(knownNoneUi.q("[data-suggest-note]").hidden,true,
  "fresh GET cannot produce a second layer under the button");
knownNoneUi.checkSuggestionRequest();
knownNoneUi.checkSuggestionRequest();
assert.equal(noneBefore.disabled,true,
  "rapid form reopen invalidates old freshness even though verified NONE is visible");
assert.equal(noneBefore.hidden,false,"rapid reopen never moves the submit slot");
knownNoneUi.renderCurrentSong(payload({stateSequence:4,contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:2,accountKey:"account-A"
}}));
assert.equal(noneBefore.disabled,true,"repeat clicks cannot reuse the same GET");
knownNoneUi.renderCurrentSong(payload({stateSequence:5,contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:3,accountKey:"account-A"
}}));
assert.equal(noneBefore.disabled,false,"a subsequent verified GET can unlock");
knownNoneUi.renderCurrentSong(payload({stateSequence:6,contribution:{
  available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
  revision:1,ownerEpoch:5,verifiedSerial:3,accountKey:"account-B"
}}));
assert.equal(noneBefore.disabled,true,
  "account change blocks previously verified freshness even if owner epoch is the same");
assert.equal(noneBefore.hidden,false,"account change reserves the same layout");
assert.equal(knownNoneUi.suggestionServerStateAllowsSubmit(knownNoneUi.state),true);

const switchedPresenceUi=buildRenderer();
switchedPresenceUi.q("[data-suggest-panel]").hidden=false;
switchedPresenceUi.renderCurrentSong(payload());
switchedPresenceUi.checkSuggestionRequest();
switchedPresenceUi.renderCurrentSong(payload({
  id:"media-session-B",title:"Песня B",artist:"Артист B",trackId:"222222222",
  revision:2,stateSequence:2,contribution:{
    available:false,refreshing:true,requestStatus:"unknown",audioStatus:"unknown",
    revision:2,ownerEpoch:5
  }
}));
switchedPresenceUi.renderCurrentSong(payload({
  stateSequence:1,revision:1,contribution:{
    available:true,refreshing:false,requestStatus:"pending",audioStatus:"none",
    revision:1,ownerEpoch:5
  }
}));
assert.equal(switchedPresenceUi.state.id,"media-session-B");
assert.equal(switchedPresenceUi.q("[data-suggest-result]").hidden,true,
  "late song A status cannot mark song B");
assert.equal(switchedPresenceUi.q("[data-suggest-submit]").hidden,false,
  "new song has its own persistent Suggest control, never A's result");
assert.equal(switchedPresenceUi.q("[data-suggest-note]").hidden,true);
assert.equal(switchedPresenceUi.q("[data-suggest-submit]").disabled,true,
  "new song without verified ID-B status must not POST");
switchedPresenceUi.renderCurrentSong(payload({
  id:"media-session-B",title:"Песня B",artist:"Артист B",trackId:"222222222",
  revision:2,stateSequence:3,contribution:{
    available:true,refreshing:false,requestStatus:"none",audioStatus:"none",
    revision:2,ownerEpoch:5
  }
}));
assert.equal(switchedPresenceUi.q("[data-suggest-submit]").hidden,false,
  "song B becomes submit-capable only after its own NONE/NONE response");

const firstSongPendingUi=buildRenderer();
firstSongPendingUi.q("[data-suggest-panel]").hidden=false;
firstSongPendingUi.renderCurrentSong(payload({
  id:"first-song-session",title:"Нахуй",artist:"Зануда",trackId:"1944608"
}));
firstSongPendingUi.setSuggestionSubmitting(true);
firstSongPendingUi.applySuggestionResult("track_pending",firstSongPendingUi.suggestionRequestToken,firstSongPendingUi.suggestionRequestIdentity);
assert.equal(firstSongPendingUi.q("[data-suggest-result]").hidden,false,
  "the first song's TRACK_PENDING response must be shown as an existing request");
assert.equal(firstSongPendingUi.q("[data-suggest-result-title]").textContent,
  "Предложение уже на\u00a0проверке");
assert.equal(firstSongPendingUi.q("[data-suggest-submit]").hidden,true,
  "TRACK_PENDING must block a second submission");
firstSongPendingUi.renderCurrentSong(payload({
  id:"first-song-after-screen-lock",title:"Нахуй",artist:"Зануда",
  trackId:"1944608",revision:9,stateSequence:10,
  suggestionReceiptStatus:"track_pending",suggestionReceiptVerifiedSerial:1
}));
assert.equal(firstSongPendingUi.q("[data-suggest-result-title]").textContent,
  "Предложение уже на\u00a0проверке");
assert.equal(firstSongPendingUi.q("[data-suggest-submit]").hidden,true,
  "the first song's pending receipt must survive session recreation");

// A1-608: definite local pre-POST rejection with unchanged verified NONE/NONE.
const sourceGapUi=buildRenderer();
sourceGapUi.q("[data-suggest-panel]").hidden=false;
sourceGapUi.renderCurrentSong(payload());
sourceGapUi.checkSuggestionRequest();
sourceGapUi.receiveNativeResult("suggest-presence-reused",{
  requestIdentity:"media-session-A|111111111|1|5",verifiedSerial:1,freshForMs:45000});
assert.equal(sourceGapUi.q("[data-suggest-submit]").disabled,false);
sourceGapUi.setSuggestionSubmitting(true);
sourceGapUi.setSuggestionStage("post");
const gapToken=sourceGapUi.suggestionRequestToken, gapIdentity=sourceGapUi.suggestionRequestIdentity;
const beforeGap=sourceGapUi.sent.length;
sourceGapUi.applySuggestionResult("idb_source_gap",gapToken,gapIdentity);
assert.equal(sourceGapUi.suggestionSubmitting,false);
assert.equal(sourceGapUi.q("[data-suggest-result]").hidden,true,"no false green receipt");
assert.equal(sourceGapUi.q("[data-suggest-submit]").disabled,false,"same fresh verified GET permits explicit retry without leaving song");
assert.equal(sourceGapUi.sent.length,beforeGap,"no extra status read or automatic POST");
assert.equal(sourceGapUi.q("[data-suggest-note]").textContent,"Не удалось проверить песню. Попробуйте ещё раз.");
sourceGapUi.setSuggestionSubmitting(true);
sourceGapUi.applySuggestionResult("track_request_submitted",sourceGapUi.suggestionRequestToken,sourceGapUi.suggestionRequestIdentity);
assert.equal(sourceGapUi.q("[data-suggest-result]").hidden,false);
assert.equal(sourceGapUi.q("[data-suggest-submit]").hidden,true,"confirmed result still prevents duplicate POST");
const staleGapUi=buildRenderer();
staleGapUi.q("[data-suggest-panel]").hidden=false;
staleGapUi.renderCurrentSong(payload());
staleGapUi.setSuggestionSubmitting(true);
staleGapUi.applySuggestionResult("idb_source_gap",staleGapUi.suggestionRequestToken,staleGapUi.suggestionRequestIdentity);
assert.equal(staleGapUi.q("[data-suggest-submit]").disabled,true,"unverified display state cannot reopen submit");
assert.ok(staleGapUi.sent.some(x=>x.name==="suggest-presence"),"invalid lease follows existing read refresh");
console.log("A1_608_DEFINITE_PREPOST_GAP_RETRY_WITHOUT_NAVIGATION_PASS");

const failedSuggestionUi=buildRenderer();
failedSuggestionUi.q("[data-suggest-panel]").hidden=false;
failedSuggestionUi.renderCurrentSong(payload());
failedSuggestionUi.setSuggestionSubmitting(true);
failedSuggestionUi.applySuggestionResult("track_changed",failedSuggestionUi.suggestionRequestToken,failedSuggestionUi.suggestionRequestIdentity);
assert.equal(failedSuggestionUi.q("[data-suggest-result]").hidden,true,
  "TRACK_CHANGED must never render as a successful submission");
assert.equal(failedSuggestionUi.q("[data-suggest-submit]").hidden,false,
  "a rejected stale request must leave the visible submit slot for retry");
assert.equal(failedSuggestionUi.q("[data-suggest-submit]").disabled,true,
  "retry waits for a new confirmed NONE/NONE status");
assert.equal(failedSuggestionUi.q("[data-suggest-note]").textContent,
  "Текущая песня изменилась. Откройте форму заново.");

 // A1-576: server-confirmed receipt survives WebView destruction/recreation
 // and revision changes; exact current ID-B pending status also blocks resubmission.
 const persistedReceiptUi=buildRenderer();
 persistedReceiptUi.q("[data-suggest-panel]").hidden=false;
 persistedReceiptUi.renderCurrentSong(payload({
  suggestionReceiptStatus:"track_request_submitted",suggestionReceiptVerifiedSerial:1
}));
 assert.equal(persistedReceiptUi.q("[data-suggest-result]").hidden,false,
   "persisted server-confirmed receipt restores the Suggest result card");
 assert.equal(persistedReceiptUi.q("[data-suggest-result-title]").textContent,"Предложение отправлено");
 assert.equal(persistedReceiptUi.q("[data-suggest-result-note]").textContent,
   "Песня передана администраторам на\u00a0рассмотрение.");
 assert.equal(persistedReceiptUi.q("[data-suggest-submit]").hidden,true);
 persistedReceiptUi.renderCurrentSong(payload({
   id:"new-media-session-for-same-track",revision:9,stateSequence:10,
   suggestionReceiptStatus:"track_request_submitted",suggestionReceiptVerifiedSerial:1
 }));
 assert.equal(persistedReceiptUi.q("[data-suggest-result]").hidden,false,
   "receipt survives a new WebView and revision for the same ID-A");
 assert.equal(persistedReceiptUi.q("[data-suggest-submit]").hidden,true);
 persistedReceiptUi.renderCurrentSong(payload({
   id:"new-media-session-for-another-track",trackId:"222222222",revision:10,stateSequence:11,
   suggestionReceiptStatus:""
 }));
 assert.equal(persistedReceiptUi.q("[data-suggest-result]").hidden,true);
 assert.equal(persistedReceiptUi.q("[data-suggest-submit]").hidden,false);
 persistedReceiptUi.renderCurrentSong(payload({
   id:"new-media-session-for-same-track",trackId:"111111111",revision:12,stateSequence:13,
   suggestionReceiptStatus:"track_pending",suggestionReceiptVerifiedSerial:1
 }));
 assert.equal(persistedReceiptUi.q("[data-suggest-result-title]").textContent,"Предложение уже на\u00a0проверке");
 assert.equal(persistedReceiptUi.q("[data-suggest-result-note]").textContent,
   "Эта песня уже находится у\u00a0администраторов на\u00a0рассмотрении.");

 // A song change during the ID-B wait safely cancels the pinned request and
 // shows why it was cancelled instead of silently dropping the callback.
 const cancelledSuggestionUi=buildRenderer();
 cancelledSuggestionUi.q("[data-suggest-panel]").hidden=false;
 cancelledSuggestionUi.renderCurrentSong(payload());
 cancelledSuggestionUi.setSuggestionSubmitting(true);
 cancelledSuggestionUi.renderCurrentSong(payload({
   id:"media-session-B",title:"Песня B",trackId:"222222222",revision:2,stateSequence:2
 }));
 assert.equal(cancelledSuggestionUi.q("[data-suggest-submit]").textContent,"Отправить предложение");
 assert.equal(cancelledSuggestionUi.q("[data-suggest-submit]").disabled,true,
  "a cancelled request cannot unlock a new POST from cached status");
 assert.equal(cancelledSuggestionUi.q("[data-suggest-note]").hidden,false);
 assert.equal(cancelledSuggestionUi.q("[data-suggest-note]").textContent,
   "Текущая песня изменилась во время проверки. Предложение не отправлено.");

 // Native receipt storage is separate from ID-B status and persists even before
 // asynchronous auth/me hydration; tests exercise actual write/read/migration logic.
 assert.ok(javaSource.includes("rememberSuggestionReceipt(suggested,suggestionPublisherId,status,"));
assert.ok(javaSource.includes("verified.verifiedSerial);"),
  "accepted receipt stores the exact verified GET serial used by its POST");
 assert.ok(javaSource.includes("suggestionReceiptStatusFor(\n            publisherTrackId,song,exactPublisherTrackId!=null)"));
 assert.ok(javaSource.includes("NativeSuggestionReceiptScope.remember("),
   "receipt must be committed synchronously under stable or provisional session scope");
 assert.ok(javaSource.includes("NativeSuggestionReceiptScope.read("),
   "receipt restoration must read stable and legacy session keys");
 assert.ok(javaSource.includes("NativeSuggestionReceiptScope.clear("));
 assert.ok(javaSource.includes("NativeOwnerSession.suggestionReceiptLegacyScopes(activity)"));
 assert.ok(javaSource.includes("NativeOwnerSession.rememberSuggestionReceiptAccount(activity,data)"));
 assert.doesNotMatch(javaSource,/clearSuggestionReceiptAccountScope\(activity\)/,
   "login must not clear the account scope saved with the authenticated session");
 assert.ok(javaSource.includes('send("suggest-stage"'));
 assert.match(script,/if\(event==="suggest-stage"\)/);
 assert.ok(javaSource.includes('"suggestionReceiptStatus",suggestionReceiptStatus'));
 assert.ok(javaSource.includes('getSharedPreferences(SUGGESTION_RECEIPTS_PREFS,0)'));
 assert.ok(receiptScopeSource.includes("static boolean remember("));
 assert.ok(receiptScopeSource.includes("static String read("));
 assert.ok(receiptScopeSource.includes("static long verifiedSerial("));
 assert.ok(receiptScopeSource.includes("VERIFIED_SERIAL_SUFFIX"));
 assert.match(javaSource,/"suggestionReceiptStatus",suggestionReceiptStatus,\s*"suggestionReceiptVerifiedSerial",suggestionReceiptVerifiedSerial\),after,state\)/,
  "the POST receipt baseline serial must be on the top-level window-status payload read by the renderer");
 assert.ok(!javaSource.includes('contributionPayload.put("suggestionReceiptVerifiedSerial"'),
  "the receipt baseline serial must not be hidden inside the contribution-only object");
 assert.match(receiptScopeSource,/preferenceKeyForScope\(\s*currentSessionScope,publisherId,songFingerprint\)/);
assert.ok(receiptScopeSource.includes("songFingerprint"));
assert.ok(receiptScopeSource.includes("receipt_v2_"));
assert.ok(javaSource.includes("exactPublisherTrackId!=null"));
 assert.ok(ownerSessionSource.includes("NativeSuggestionReceiptScope.fromUserId(nextUserId)"));
 assert.ok(ownerSessionSource.includes("rememberLegacyScope(p,previousScope,previousEncrypted)"));
 assert.ok(ownerSessionSource.includes('putString("suggestion_receipt_account_scope",nextScope)'));
 assert.ok(javaSource.includes("if(data!=null&&adminSerial==adminRequestSerial"));
 assert.ok(javaSource.includes("NativeOwnerSession.rememberSuggestionReceiptAccount(activity,data)"));
 assert.ok(javaSource.includes('contribution.available&&"reviewed".equals(contribution.requestStatus)'));
 assert.ok(javaSource.includes("private static boolean isAcceptedSuggestionStatus(String status)"));


assert.match(script,/if\(suggestionSubmitting\|\|suggestionSubmittedIdentity===suggestionIdentity\(\)\)return;/,
  "repeated Suggest clicks must be ignored while the first request is active");
assert.match(script,/stage==="idb_wait"\?"Проверяем публичный ID песни…"/,
  "Upload must expose the same exact-ID-B waiting state");
assert.equal(ui.q("[data-track]").dataset.trackId, "media-session-A");
assertButtons(false, false, "none");

const songB = payload({
  id: "media-session-B",
  title: "Песня B",
  artist: "Артист B",
  trackId: "222222222",
  revision: 2,
  stateSequence: 2,
  versionStatus: "pending",
  versionLabel: "На проверке",
  canSuggest: false,
  canUpload: false
});
ui.renderCurrentSong(songB);
assert.equal(ui.q("[data-track]").textContent, "Песня B — Артист B");
assert.equal(ui.q("[data-track]").dataset.trackId, "media-session-B");
assertButtons(true, true, "pending");

// A late A callback must not roll B's title, ID or CTA state backwards.
ui.renderCurrentSong(payload({ title: "Поздняя песня A", stateSequence: 1, revision: 1 }));
assert.equal(ui.state.title, "Песня B");
assert.equal(ui.q("[data-track]").textContent, "Песня B — Артист B");
assert.equal(ui.q("[data-track]").dataset.trackId, "media-session-B");
assertButtons(true, true, "pending");

// A Publisher ID from another owner epoch cannot change the displayed song ID or a valid API status.
ui.renderCurrentSong(payload({
  id: "media-session-B",
  title: "Песня B",
  artist: "Артист B",
  trackId: "999999999",
  publisherTrackIdOwnerEpoch: 4,
  revision: 2,
  stateSequence: 3,
  versionStatus: "none",
  canSuggest: true,
  canUpload: true
}));
assert.equal(ui.q("[data-track]").dataset.trackId, "media-session-B");
assertButtons(false, false, "none");

// Version status NONE drives Suggest; upload separately preserves duration rules.
ui.renderCurrentSong(payload({
  id: "media-session-B",
  title: "Песня B",
  artist: "Артист B",
  trackId: "222222222",
  publisherTrackIdOwnerEpoch: 5,
  revision: 2,
  stateSequence: 4,
  duration: "",
  versionStatus: "none",
  canSuggest: true,
  canUpload: false
}));
assertButtons(false, true, "none");


const refreshingUi = buildRenderer();
refreshingUi.q("[data-suggest-panel]").hidden = false;
refreshingUi.q("[data-upload-panel]").hidden = false;
let refreshSequence = 1;
for (const status of ["none", "pending", "approved"]) {
  refreshingUi.renderCurrentSong(payload({
    id: "media-session-refresh-" + status,
    title: "Refresh " + status,
    trackId: "666666666",
    revision: 10,
    stateSequence: refreshSequence++,
    versionStatus: status,
    versionStatusRefreshing: true,
    versionLabel: "СТАРЫЙ СТАТУС " + status,
    canSuggest: true,
    canUpload: true
  }));
  assert.equal(
    refreshingUi.q("[data-version-status]").textContent,
    "Проверяем наличие версии CELIKOM…",
    "GOLDEN checking status must replace stale catalogue answer"
  );
  assertButtons(true, true, "checking", refreshingUi);
  assert.equal(refreshingUi.q("[data-suggest-result]").hidden, true,
    "refreshing hides stale duplicate suggestion result");
  assert.equal(refreshingUi.q("[data-upload-result]").hidden, true,
    "refreshing hides stale duplicate upload result");
  assert.equal(refreshingUi.q("[data-upload-form]").hidden, true,
    "refreshing keeps the upload form hidden");
}
refreshingUi.renderCurrentSong(payload({
  id: "media-session-refresh-complete",
  title: "Refresh complete",
  trackId: "666666666",
  revision: 10,
  stateSequence: refreshSequence++,
  versionStatus: "pending",
  versionStatusRefreshing: false,
  versionLabel: "На проверке",
  canSuggest: true,
  canUpload: true
}));
assert.equal(refreshingUi.q("[data-version-status]").textContent, "На проверке");
assertButtons(true, true, "pending", refreshingUi);
assert.equal(refreshingUi.q("[data-suggest-result]").hidden, false,
  "fresh PENDING restores the duplicate suggestion result");
assert.equal(refreshingUi.q("[data-upload-result]").hidden, false,
  "fresh PENDING restores the duplicate upload result");

let sequence = 5;
for (const status of ["approved", "pending", "checking", "unknown", "error"]) {
  ui.renderCurrentSong(payload({
    id: "media-session-B",
    title: "Песня B",
    artist: "Артист B",
    trackId: "222222222",
    publisherTrackIdOwnerEpoch: 5,
    revision: 2,
    stateSequence: sequence++,
    duration: "03:02",
    versionStatus: status,
    canSuggest: false,
    canUpload: false
  }));
  assertButtons(true, true, status);
}

// No current track is still a visible, disabled state, not a hidden pair of buttons.
ui.renderCurrentSong(payload({
  hasTrack: false,
  title: "",
  artist: "",
  trackId: "",
  publisherTrackIdOwnerEpoch: -1,
  revision: 0,
  stateSequence: sequence++,
  versionStatus: "unknown",
  canSuggest: false,
  canUpload: false
}));
assert.equal(ui.q("[data-track]").dataset.trackId, "");
assertButtons(true, true, "unknown");

// A new owner epoch invalidates the old Publisher ID; late old-owner payloads are ignored.
const newOwner = payload({
  id: "media-session-owner-2",
  title: "Песня нового владельца",
  artist: "Артист",
  trackId: "222222222",
  publisherTrackIdOwnerEpoch: 5,
  revision: 3,
  ownerEpoch: 6,
  stateSequence: 1,
  signed: false,
  versionStatus: "none",
  canSuggest: true,
  canUpload: true
});
ui.renderCurrentSong(newOwner);
assert.equal(ui.q("[data-track]").dataset.trackId, "media-session-owner-2");
assertButtons(true, true, "none");
ui.renderCurrentSong(payload({
  title: "Старая песня старого владельца",
  ownerEpoch: 5,
  stateSequence: 999,
  revision: 99
}));
assert.equal(ui.state.ownerEpoch, 6);
assert.equal(ui.state.title, "Песня нового владельца");
assertButtons(true, true, "none");

// On new owner epoch, only this displayed song's status can unlock actions.
ui.renderCurrentSong(payload({
  id: "media-session-owner-2",
  title: "Песня нового владельца",
  artist: "Артист",
  trackId: "333333333",
  publisherTrackIdOwnerEpoch: 6,
  revision: 3,
  ownerEpoch: 6,
  stateSequence: 2,
  signed: true,
  versionStatus: "none",
  canSuggest: true,
  canUpload: true
}));
assert.equal(ui.q("[data-track]").dataset.trackId, "media-session-owner-2");
assertButtons(false, false, "none");

// Same-owner stale sequence and stale revision payloads cannot replace the accepted state.
ui.renderCurrentSong(payload({
  title: "Поздняя последовательность",
  ownerEpoch: 6,
  stateSequence: 1,
  revision: 99
}));
ui.renderCurrentSong(payload({
  title: "Поздняя ревизия",
  ownerEpoch: 6,
  stateSequence: 2,
  revision: 2
}));
assert.equal(ui.state.title, "Песня нового владельца");
assert.equal(ui.state.revision, 3);
assert.equal(ui.q("[data-track]").dataset.trackId, "media-session-owner-2");
assertButtons(false, false, "none");


// Regression 1: A -> B -> A and My Wave must not inherit another track's status.
// Use 12 real renderer updates (not static string assertions), with an old callback after each.
const mixed = buildRenderer();
mixed.q("[data-suggest-panel]").hidden = true;
mixed.q("[data-upload-panel]").hidden = true;
let expectedTitle = "";
let expectedTrackId = "";
for (let index = 0; index < 12; index++) {
  const phase = index % 4;
  const title = phase === 0 ? "Наша A" : phase === 1 ? "Моя волна B"
    : phase === 2 ? "Наша C" : "Наша A";
  const trackId = phase === 0 || phase === 3 ? "101010101"
    : phase === 1 ? "202020202" : "303030303";
  const versionStatus = phase === 0 || phase === 3 ? "approved"
    : phase === 1 ? "none" : "pending";
  const actionable = versionStatus === "none";
  const revision = index + 10;
  mixed.renderCurrentSong(payload({
    id: "media-session-" + index,
    title,
    artist: "Артист " + phase,
    trackId,
    revision,
    ownerEpoch: 7,
    publisherTrackIdOwnerEpoch: 7,
    stateSequence: index + 1,
    versionStatus,
    canSuggest: actionable,
    canUpload: actionable
  }));
  assert.equal(mixed.state.title, title, "12 switches: title mismatch " + index);
  assert.equal(mixed.q("[data-track]").dataset.trackId, "media-session-" + index,
    "12 switches: Publisher ID mismatch " + index);
  assertButtons(!actionable, !actionable, versionStatus, mixed);
  if (index > 0) {
    mixed.renderCurrentSong(payload({
      title: "ЗАПОЗДАВШИЙ СТАРЫЙ ТРЕК",
      trackId: "999999999",
      revision: revision - 1,
      ownerEpoch: 7,
      publisherTrackIdOwnerEpoch: 7,
      stateSequence: index,
      versionStatus: "approved",
      canSuggest: false,
      canUpload: false
    }));
    assert.equal(mixed.state.title, title, "stale song overwrote active title " + index);
    assert.equal(mixed.q("[data-track]").dataset.trackId, "media-session-" + index,
      "stale Publisher ID overwrote active " + index);
    assertButtons(!actionable, !actionable, versionStatus, mixed);
  }
  expectedTitle = title;
  expectedTrackId = "media-session-" + index;
}
assert.equal(expectedTitle, "Наша A");
assert.equal(expectedTrackId, "media-session-11");

// Regression 2: closing/reopening WebPanel is a NEW renderer, not cached old UI.
// Initial empty state is disabled, then the live B snapshot hydrates it atomically.
const reopened = buildRenderer();
reopened.q("[data-suggest-panel]").hidden = true;
reopened.q("[data-upload-panel]").hidden = true;
reopened.renderCurrentSong(null);
assert.equal(reopened.q("[data-track]").dataset.trackId, "");
assertButtons(true, true, "unknown", reopened);
reopened.renderCurrentSong(payload({
  id: "media-session-reopened-B",
  title: "Возобновлённая B",
  artist: "Артист B",
  trackId: "404040404",
  ownerEpoch: 7,
  publisherTrackIdOwnerEpoch: 7,
  revision: 99,
  stateSequence: 13,
  versionStatus: "pending",
  canSuggest: false,
  canUpload: false
}));
assert.equal(reopened.q("[data-track]").textContent, "Возобновлённая B — Артист B");
assert.equal(reopened.q("[data-track]").dataset.trackId, "media-session-reopened-B");
assertButtons(true, true, "pending", reopened);

// Regression 3: restart never restores old status; after fresh API NONE, no Publisher ID is needed.
// The displayed MediaSession ID alone is valid for the independent status consumer.
const restarted = buildRenderer();
restarted.q("[data-suggest-panel]").hidden = true;
restarted.q("[data-upload-panel]").hidden = true;
restarted.renderCurrentSong(payload({
  id: "media-session-restarted",
  title: "После рестарта",
  trackId: "",
  publisherTrackIdOwnerEpoch: -1,
  ownerEpoch: 8,
  revision: 1,
  stateSequence: 1,
  versionStatus: "unknown",
  canSuggest: false,
  canUpload: false
}));
assert.equal(restarted.q("[data-track]").dataset.trackId, "media-session-restarted");
assertButtons(true, true, "unknown", restarted);
restarted.renderCurrentSong(payload({
  id: "media-session-restarted",
  title: "После рестарта",
  trackId: "",
  publisherTrackIdOwnerEpoch: -1,
  ownerEpoch: 8,
  revision: 1,
  stateSequence: 2,
  versionStatus: "none",
  canSuggest: true,
  canUpload: true
}));
assert.equal(restarted.q("[data-track]").dataset.trackId, "media-session-restarted");
assertButtons(false, false, "none", restarted);
restarted.renderCurrentSong(payload({
  id: "media-session-restarted",
  title: "После рестарта",
  trackId: "505050505",
  publisherTrackIdOwnerEpoch: 8,
  ownerEpoch: 8,
  revision: 1,
  stateSequence: 3,
  versionStatus: "none",
  canSuggest: true,
  canUpload: true
}));
assert.equal(restarted.q("[data-track]").dataset.trackId, "media-session-restarted");
assertButtons(false, false, "none", restarted);

const identityPending = buildRenderer();
identityPending.q("[data-suggest-panel]").hidden = true;
identityPending.q("[data-upload-panel]").hidden = true;
identityPending.renderCurrentSong(payload({
  id: "media-session-identity-pending",
  title: "Ожидающая песня",
  trackId: "",
  publisherTrackIdOwnerEpoch: -1,
  revision: 50,
  stateSequence: 1,
  versionStatus: "unknown",
  versionStatusRefreshing: false,
  versionLabel: "Определяем песню для проверки версии CELIKOM…",
  canSuggest: false,
  canUpload: false
}));
assert.equal(
  identityPending.q("[data-version-status]").textContent,
  "Определяем песню для проверки версии CELIKOM…",
  "GOLDEN: identity pending is not an invented playback label"
);
assert.equal(identityPending.q("[data-track]").dataset.trackId, "media-session-identity-pending");
assertButtons(true, true, "unknown", identityPending);

const notIndexed = buildRenderer();
notIndexed.q("[data-suggest-panel]").hidden = true;
notIndexed.q("[data-upload-panel]").hidden = true;
notIndexed.renderCurrentSong(payload({
  id: "media-session-not-indexed",
  versionStatus: "unknown",
  versionStatusRefreshing: false,
  versionLabel: "Не удалось проверить версию песни CELIKOM",
  canSuggest: false,
  canUpload: false,
  stateSequence: 2
}));
assert.equal(
  notIndexed.q("[data-version-status]").textContent,
  "Не удалось проверить версию песни CELIKOM",
  "GOLDEN: status failure is not an invented playback label"
);
assertButtons(true, true, "unknown", notIndexed);

const checking = buildRenderer();
checking.q("[data-suggest-panel]").hidden = true;
checking.q("[data-upload-panel]").hidden = true;
checking.renderCurrentSong(payload({
  versionStatus: "unknown",
  versionStatusRefreshing: true,
  canSuggest: false,
  canUpload: false,
  stateSequence: 4
}));
assertButtons(true, true, "checking", checking);
checking.renderCurrentSong(payload({
  versionStatus: "none",
  versionStatusRefreshing: true,
  canSuggest: false,
  canUpload: false,
  stateSequence: 5
}));
assertButtons(true, true, "checking", checking);
checking.renderCurrentSong(payload({
  versionStatus: "unknown",
  versionStatusRefreshing: false,
  canSuggest: false,
  canUpload: false,
  stateSequence: 6
}));
assertButtons(true, true, "unknown", checking);

// When invoked by the local HTTP fixture, these rows are produced by actual
// Java NativeWindowSongPresence after real HTTP, never hand-authored JS payloads.
if (process.env.A1_405_HTTP_JVM_PAYLOADS) {
  const cases = JSON.parse(readFileSync(process.env.A1_405_HTTP_JVM_PAYLOADS, "utf8"));
  assert.equal(cases.length, 28, "HTTP fixture must exercise the complete UI status set");
  const actualHttpUI = buildRenderer();
  actualHttpUI.q("[data-suggest-panel]").hidden = true;
  actualHttpUI.q("[data-upload-panel]").hidden = true;
  const seen = new Set();
  for (const data of cases) {
    actualHttpUI.renderCurrentSong(data);
    seen.add(actualHttpUI.state.versionStatus);
    assert.equal(actualHttpUI.q("[data-track]").dataset.trackId, data.id,
      "HTTP-derived visible song must never be replaced with Publisher ID");
    assert.equal(actualHttpUI.q("[data-track]").textContent,
      data.title + (data.artist ? " — " + data.artist : ""),
      "HTTP-derived metadata must reach the embedded JS renderer");
    assertButtons(!data.canSuggest, !data.canUpload, data.versionStatus, actualHttpUI);
    assert.equal(actualHttpUI.q("[data-version-status]").textContent,
      data.versionStatusRefreshing===true?"Проверяем наличие версии CELIKOM…":(data.versionLabel||""),
      "GOLDEN under-song status must come ONLY from authoritative current song label");
  }
  assert.deepEqual(seen, new Set(["approved", "pending", "none", "unknown"]));
  assert.equal(actualHttpUI.state.trackId, "9902",
    "Exact Publisher ID after metadata cases must be the current one");
  console.log("HTTP_INTEGRATION_RENDERER_PASS");
}

console.log("PASS: embedded WebPanel current-song A-B-A/Wave(12), reopen, restart, checking and fail-closed CTA scenarios");


// A1-437: use the actual shipped mode renderer, never infer audible sound
// from entitlement or the playback-status catalogue label.
const nextTrackUi = buildRenderer();
nextTrackUi.q("[data-suggest-panel]").hidden = true;
nextTrackUi.q("[data-upload-panel]").hidden = true;
nextTrackUi.renderCurrentSong(payload({modeEnabled: false, stateSequence: 11,
  connectionStatus: "original", connectionLabel: "Пауза · оригинал"}));
assert.equal(nextTrackUi.q("[data-status]").textContent, "Режим выключен");
assert.equal(nextTrackUi.q("[data-mode-note]").hidden,true,
  "Initial disabled window must show no explanatory paragraph");
assert.equal(nextTrackUi.q("[data-action=start]").disabled, false);
assert.equal(nextTrackUi.q("[data-action=stop]").disabled, true);
nextTrackUi.renderCurrentSong(payload({modeEnabled: true, stateSequence: 12,
  connectionStatus: "working", connectionLabel: "Работает"}));
assert.equal(nextTrackUi.q("[data-status]").textContent, "Режим включён",
  "A grant-enabled mode must not say that the currently heard source is CELIKOM");
assert.equal(nextTrackUi.q("[data-mode-note]").hidden,true,
  "Initial enabled window must show no explanatory paragraph");
assert.equal(nextTrackUi.q("[data-action=start]").disabled, true);
assert.equal(nextTrackUi.q("[data-action=stop]").disabled, false);
nextTrackUi.setModeIntent("stop");
nextTrackUi.renderCurrentSong(payload({modeEnabled: false, stateSequence: 13,
  connectionStatus: "original", connectionLabel: "Играет оригинал"}));
assert.equal(nextTrackUi.q("[data-mode-note]").textContent,
  "Оригинал заиграет со следующего трека.");
assert.equal(nextTrackUi.q("[data-mode-note]").hidden,false);
nextTrackUi.setModeIntent("start");
nextTrackUi.renderCurrentSong(payload({modeEnabled: true, stateSequence: 14,
  connectionStatus: "working", connectionLabel: "Активирован"}));
assert.equal(nextTrackUi.q("[data-mode-note]").textContent,
  "CELIKOM заработает со следующего трека.");
nextTrackUi.setModeIntent("start");
nextTrackUi.renderCurrentSong(payload({modeEnabled: false, stateSequence: 15,
  connectionStatus: "error", connectionLabel: "Не удалось активировать"}));
// A stale current-song error alone is not proof that the NEW Start failed.
assert.equal(nextTrackUi.q("[data-mode-note]").hidden,true);
nextTrackUi.failManualStart("Не удалось подтвердить включение CELIKOM.");
assert.equal(nextTrackUi.q("[data-mode-note]").textContent,
  "Не удалось подтвердить включение CELIKOM.");
assert.equal(nextTrackUi.q("[data-mode-note]").dataset.kind,"error");
assert.equal(nextTrackUi.q("[data-status]").textContent, "Режим выключен");
assert.equal(nextTrackUi.q("[data-action=start]").disabled, false);
assert.equal(nextTrackUi.q("[data-action=stop]").disabled, true);


// A1-577: an exact current ID-B pending request is shown inside the Suggest
// form and suppresses duplicate submission. It adds no badge to the main CTA
// and cannot change the independent Upload action gate.
const requestUi = buildRenderer();
requestUi.q("[data-suggest-panel]").hidden=false;
requestUi.q("[data-upload-panel]").hidden=true;
requestUi.renderCurrentSong(payload({modeEnabled:false,connectionStatus:"original",
  connectionLabel:"Играет оригинал",versionLabel:"Версия ещё не загружена",
  contribution:{available:true,requestStatus:"pending",audioStatus:"none",
    revision:1,ownerEpoch:5}}));
assert.equal(requestUi.q("[data-version-status]").textContent,"Версия ещё не загружена");
assert.equal(requestUi.q("[data-action=add]").disabled,false,
  "ID-B request status must not disable the existing ID-A upload action");
assert.equal(requestUi.q("[data-suggest-result]").hidden,false,
  "a verified pending ID-B request must show the existing result card");
assert.equal(requestUi.q("[data-suggest-result-title]").textContent,
  "Предложение уже на\u00a0проверке");
assert.equal(requestUi.q("[data-suggest-submit]").hidden,true,
  "a verified pending ID-B request must prevent a duplicate submission");
assert.equal(requestUi.q("[data-suggest-submit]").disabled,true);
assert.equal(requestUi.q("[data-contribution-suggest]").textContent,
  "Песня уже предложена");


// A1-443: the actual embedded mobile UI must never show duplicate transient
// suggestion-success/checking captions; the result card is the only success UI.
const typographicCSS = JSON.parse(javaSource.match(
  /private static final String MOBILE_CSS = ("(?:\\.|[^"\\])*");/s
)[1]);
assert.match(typographicCSS, /-webkit-hyphens:auto/);
assert.match(typographicCSS, /overflow-wrap:break-word/);
assert.match(typographicCSS, /\.upload-panel \[data-file-name\]\{[^}]*overflow-wrap:anywhere!important/,
  "only filename allows splitting underscore chains");
assert.match(typographicCSS, /\.upload-panel label\.upload-rights\{gap:7px!important\}/);
assert.equal(script.includes("Проверяем, не предложена ли песня ранее"), false);
assert.equal(script.includes("Спасибо! Предложение отправлено."), false);
const silentUi = buildRenderer();
silentUi.q("[data-suggest-panel]").hidden = false;
silentUi.q("[data-upload-panel]").hidden = true;
silentUi.renderCurrentSong(payload({modeEnabled: true, connectionStatus: "original",
  contribution:{available:true,requestStatus:"reviewed",audioStatus:"none",
    revision:1,ownerEpoch:5}}));
assert.equal(silentUi.q("[data-suggest-note]").hidden,true);
assert.equal(silentUi.q("[data-suggest-result]").hidden,false,
  "reviewed server state must be visible inside the open Suggest form");
assert.equal(silentUi.q("[data-suggest-result-title]").textContent,"Предложение рассмотрено");
assert.equal(silentUi.q("[data-suggest-note]").hidden,true,
  "the reviewed result card remains the only in-form confirmation");
assert.equal(silentUi.q("[data-suggest-submit]").hidden,true);
assert.equal(silentUi.q("[data-suggest-submit]").disabled,true);
assert.equal(silentUi.q("[data-contribution-suggest]").textContent,
  "Предложение рассмотрено");
assert.match(script,/function clearSupportDraft\(\)/);
assert.match(script,/\[data-support-description\]/);
assert.match(script,/\[data-support-category\]/);
assert.match(script,/addEventListener\("change",clearSupportDraft\)/);
console.log("A1_443_MOBILE_TYPOGRAPHY_AND_SINGLE_CONFIRMATION_PASS");


// Execute the exact support-selector change handler with a minimal DOM,
// proving both selection types discard the old text and stale status.
const supportBegin=script.indexOf('const kind=q("[data-support-kind]");');
const supportEnd=script.indexOf('q("[data-support-send]")?.addEventListener',supportBegin);
assert.ok(supportBegin>0&&supportEnd>supportBegin);
const supportFragment=script.slice(supportBegin,supportEnd);
const supportHarness=new Function([
  "const elements=new Map();",
  "function q(selector){if(!elements.has(selector))elements.set(selector,{",
  "  value:'',hidden:true,textContent:'',dataset:{},listeners:{},",
  "  addEventListener(event,callback){this.listeners[event]=callback;}",
  "});return elements.get(selector);}",
  "function show(selector,yes){q(selector).hidden=!yes;}",
  "function note(selector,value){const el=q(selector);el.textContent=value;el.hidden=!value;}",
  supportFragment,
  "return {q,fire(selector){q(selector).listeners.change();}};"
].join("\n"))();
supportHarness.q("[data-support-kind]").value="song";
supportHarness.q("[data-support-description]").value="Старое обращение";
supportHarness.q("[data-support-note]").textContent="Старый ответ";
supportHarness.q("[data-support-note]").hidden=false;
supportHarness.fire("[data-support-kind]");
assert.equal(supportHarness.q("[data-support-description]").value,"");
assert.equal(supportHarness.q("[data-support-note]").hidden,true);
assert.equal(supportHarness.q("[data-support-song-fields]").hidden,false);
supportHarness.q("[data-support-description]").value="Другая категория";
supportHarness.fire("[data-support-category]");
assert.equal(supportHarness.q("[data-support-description]").value,"");
console.log("A1_443_SUPPORT_DRAFT_CHANGE_AND_ERROR_FEEDBACK_PASS");


// A1-480: file selection must precede rights acceptance, not be blocked by it.
assert.equal(script.includes('if(!payload.rights)'),false,
  "file picker must never require the rights checkbox");
assert.match(script,/send\("upload-submit",\{rights:true\}\)/,
  "rights are asserted only on final explicit submit");
assert.ok(script.includes('if(event==="file-progress")'),
  "first progress bar must show local preflight");
assert.ok(script.includes('if(event==="upload-progress")'),
  "second progress bar must show actual transfer");
assert.ok(script.includes('if(data.status==="pending"&&uploadingIdentity!==""'),
  "success must be acknowledged by server response only");


// Mobile-only text must not inherit obsolete desktop guidance or auto-hyphens.
const htmlLiteral=javaSource.match(/private static final String ORIGINAL_HTML = ("(?:\\.|[^"\\])*");/s);
const cssLiteral=javaSource.match(/private static final String MOBILE_CSS = ("(?:\\.|[^"\\])*");/s);
assert.ok(htmlLiteral&&cssLiteral);
const nativeHtml=JSON.parse(htmlLiteral[1]), mobileCss=JSON.parse(cssLiteral[1]);
assert.ok(!nativeHtml.includes("Новые версии публикуются после ручной проверки"));
assert.match(mobileCss,/hyphens:none!important/);
assert.match(nativeHtml,/data-upload-duration/);
assert.match(nativeHtml,/data-upload-progress/);

// A1-485: only pending audio may be opened as an informational card.
// Approved audio disables BOTH actions and closes any old panels.
const duplicateUi=buildRenderer();
duplicateUi.q("[data-suggest-panel]").hidden=false;
duplicateUi.q("[data-upload-panel]").hidden=false;
duplicateUi.renderCurrentSong(payload({stateSequence:1,versionStatus:"pending",
 versionLabel:"Версия песни CELIKOM на проверке",statusIdentityVerified:true,
 canSuggest:false,canUpload:false}));
assert.equal(duplicateUi.q("[data-action=suggest]").disabled,false);
assert.equal(duplicateUi.q("[data-action=add]").disabled,false);
assert.equal(duplicateUi.q("[data-suggest-result]").hidden,false);
assert.equal(duplicateUi.q("[data-upload-result]").hidden,false);
assert.equal(duplicateUi.q("[data-suggest-submit]").hidden,true);
assert.equal(duplicateUi.q("[data-upload-form]").hidden,true);
assert.equal(duplicateUi.q("[data-version-status]").textContent,"Версия песни CELIKOM на проверке");
assert.equal(duplicateUi.q("[data-upload-result-title]").textContent,"Версия уже на\u00a0проверке");
assert.match(duplicateUi.q("[data-upload-result-note]").textContent,/администраторов на\u00a0проверке/);
duplicateUi.renderCurrentSong(payload({stateSequence:2,versionStatus:"approved",
 versionLabel:"Версия песни CELIKOM доступна для подмены",statusIdentityVerified:true,
 canSuggest:false,canUpload:false}));
assert.equal(duplicateUi.q("[data-action=suggest]").disabled,true);
assert.equal(duplicateUi.q("[data-action=add]").disabled,true);
assert.equal(duplicateUi.q("[data-suggest-panel]").hidden,true);
assert.equal(duplicateUi.q("[data-upload-panel]").hidden,true);
assert.equal(duplicateUi.q("[data-version-status]").textContent,"Версия песни CELIKOM доступна для подмены");
console.log("A1_485_APPROVED_DISABLED_PENDING_READONLY_GOLDEN_COPY_PASS");
const htmlRights=JSON.parse(htmlLiteral[1]);
assert.match(htmlRights,/Подтверждаю права на этот аудиофайл\./);
assert.ok(!htmlRights.includes("Подтверждаю, что имею необходимые права"));
console.log("A1_481_DUPLICATE_STATUS_FILENAME_RIGHTS_PLAYBACK_PASS");

// A1-481: admin visibility is a verified server-role state, not an auth shortcut.
const adminSnippet=script.slice(script.indexOf("let adminRoleVerified=false;"),
  script.indexOf("\nfunction setUploadProgress",script.indexOf("let adminRoleVerified=false;")));
assert.match(adminSnippet,/signed&&adminRoleVerified/);
const adminHarness=new Function([
  "let signed=false;",
  "let adminRoleVerified=false;",
  "const button={hidden:true};const events=[];",
  "const q=()=>button;const show=(_,visible)=>{button.hidden=!visible;};",
  "const send=(name,data)=>events.push({name,data});",
  adminSnippet.replace('let adminRoleVerified=false;', ''),
  "return {button,events,setSigned:v=>signed=v,setRole:v=>adminRoleVerified=v,renderAdminRole};"
].join("\n"))();
adminHarness.renderAdminRole("FIRST_OPEN");
assert.equal(adminHarness.button.hidden,true);
adminHarness.setSigned(true);
adminHarness.renderAdminRole("AUTH_ONLY");
assert.equal(adminHarness.button.hidden,true,"signed in alone cannot grant admin UI");
adminHarness.setRole(true);
adminHarness.renderAdminRole("SERVER_VERIFIED");
assert.equal(adminHarness.button.hidden,false);
adminHarness.renderAdminRole("REOPEN_ALREADY_VERIFIED");
assert.equal(adminHarness.events.length,1,"duplicate verified state must not flicker");
adminHarness.setSigned(false);
adminHarness.renderAdminRole("SIGNED_OUT");
assert.equal(adminHarness.button.hidden,true);
assert.equal(adminHarness.events.length,2);
assert.match(javaSource,/currentAdminRequest\(adminSerial,ownerEpoch,accountScope\)/);
assert.equal(javaSource.includes('age<60_000L'),false);
console.log("A1_481_ADMIN_SERVER_VERIFIED_VISIBILITY_PASS");

// A1-482: title-only must not unlock an unverified status.
const unverified=buildRenderer();
unverified.renderCurrentSong(payload({hasTrack:true,canSuggest:false,canUpload:false,
 versionStatus:"approved",statusIdentityVerified:false}));
assert.equal(unverified.q("[data-action=suggest]").disabled,true);
assert.equal(unverified.q("[data-action=add]").disabled,true);
unverified.renderCurrentSong(payload({hasTrack:true,canSuggest:false,canUpload:false,
 versionStatus:"approved",statusIdentityVerified:true,stateSequence:2}));
assert.equal(unverified.q("[data-action=suggest]").disabled,true);
assert.equal(unverified.q("[data-action=add]").disabled,true);
assert.equal(script.includes("Источник звука уточняется"),false);
assert.ok(script.includes("canOpenSuggest=!approved&&(canSuggest||canViewPending)"));
assert.ok(script.includes("canOpenUpload=!approved&&(canUpload||canViewPending)"));
assert.ok(!script.includes("canOpenStatusPanel=hasTrack&&allowedSigned"));
assert.match(javaSource,/windowPresence\.matchesPublisher\(song\.id,publisherTrackId/);
console.log("A1_482_CATALOGUE_STATUS_PER_SONG_AND_VERIFIED_CTA_PASS");

// A1-485: exact GOLDEN status survives mode switches and is never invented.
const modeUi=buildRenderer();
modeUi.q("[data-upload-panel]").hidden=true;
modeUi.q("[data-suggest-panel]").hidden=true;
modeUi.renderCurrentSong(payload({modeEnabled:true,versionStatus:"none",
 versionLabel:"Версия песни CELIKOM ещё не загружена",stateSequence:1}));
assert.equal(modeUi.q("[data-version-status]").textContent,"Версия песни CELIKOM ещё не загружена");
modeUi.renderCurrentSong(payload({modeEnabled:true,versionStatus:"approved",
 versionLabel:"Версия песни CELIKOM доступна для подмены",stateSequence:2}));
assert.equal(modeUi.q("[data-version-status]").textContent,"Версия песни CELIKOM доступна для подмены");
modeUi.renderCurrentSong(payload({modeEnabled:false,versionStatus:"pending",
 versionLabel:"Версия песни CELIKOM на проверке",stateSequence:3}));
assert.equal(modeUi.q("[data-version-status]").textContent,"Версия песни CELIKOM на проверке");
const accepted=buildRenderer();
accepted.q("[data-upload-panel]").hidden=false;
accepted.q("[data-suggest-panel]").hidden=false;
const submitted=payload({versionStatus:"pending",statusIdentityVerified:false,canSuggest:false,canUpload:false,stateSequence:1});
accepted.renderCurrentSong(submitted);
assert.equal(accepted.q("[data-action=add]").disabled,true);
const uploadKey=[submitted.id,submitted.trackId,submitted.revision,submitted.ownerEpoch].join("|");
accepted.setAcceptedUploadIdentity(uploadKey);
accepted.renderCurrentSong(submitted);
assert.equal(accepted.q("[data-action=add]").disabled,false);
assert.equal(accepted.q("[data-upload-result]").hidden,false);
assert.equal(accepted.q("[data-upload-form]").hidden,true);
assert.equal(accepted.q("[data-suggest-submit]").hidden,true);
accepted.renderCurrentSong({...submitted,id:"different-media-session",stateSequence:2});
assert.equal(accepted.q("[data-action=add]").disabled,true);
assert.equal(accepted.q("[data-action=suggest]").disabled,true);
assert.ok(script.includes("uploadingIdentity=suggestionIdentity()"));
assert.ok(script.includes("acceptedUploadIdentity=uploadingIdentity"));
assert.ok(script.includes("approved=effectiveStatus===\"approved\""));
assert.ok(script.includes("currentSongState.versionStatus===\"pending\""));
assert.ok(script.includes("у\\u00a0администраторов")||script.includes("у администраторов"),"NBSP keeps short preposition with the following word");
console.log("A1_485_GOLDEN_STATUS_WINDOWS_CONTRIBUTION_AND_ACCEPTED_UPLOAD_CARD_PASS");


// A1-563: ID-B contribution badges are independent of ID-A action gates.
const contributionUi=buildRenderer();
contributionUi.renderCurrentSong(payload({
  id:"media-session-contribution",
  revision:22,
  ownerEpoch:5,
  stateSequence:22,
  versionStatus:"none",
  canSuggest:true,
  canUpload:true,
  contribution:{
    available:true,
    requestStatus:"pending",
    audioStatus:"pending",
    revision:22,
    can_suggest:false,
    can_upload:false,
    ownerEpoch:5
  }
}));
assert.equal(contributionUi.q("[data-contribution-suggest]").textContent,
  "Песня уже предложена");
assert.equal(contributionUi.q("[data-contribution-suggest-button]").textContent,"",
  "ID-B pending state must not add a duplicate badge to the primary Suggest CTA");
assert.equal(contributionUi.q("[data-contribution-suggest]").hidden,false);
// ID-B says both operations have state; the original ID-A gates still allow
// the buttons exactly as before because the current ID-A status is NONE.
assertButtons(false,false,"none",contributionUi);

contributionUi.renderCurrentSong(payload({
  id:"media-session-contribution",
  revision:23,
  ownerEpoch:5,
  stateSequence:23,
  versionStatus:"none",
  canSuggest:true,
  canUpload:true,
  contribution:{
    available:true,
    requestStatus:"reviewed",
    audioStatus:"approved",
    revision:23,
    can_suggest:false,
    can_upload:false,
    ownerEpoch:5
  }
}));
assert.equal(contributionUi.q("[data-contribution-suggest]").textContent,
  "Предложение рассмотрено");
assertButtons(false,false,"none",contributionUi);

contributionUi.renderCurrentSong(payload({
  id:"media-session-contribution",
  revision:24,
  ownerEpoch:5,
  stateSequence:24,
  versionStatus:"none",
  canSuggest:true,
  canUpload:true,
  contribution:{
    available:false,
    requestStatus:"pending",
    audioStatus:"approved",
    revision:24,
    ownerEpoch:5
  }
}));
assert.equal(contributionUi.q("[data-contribution-suggest]").hidden,true,
  "unproven ID-B must not show a proposal mark");
assertButtons(false,false,"none",contributionUi);

contributionUi.renderCurrentSong(payload({
  id:"media-session-contribution",
  revision:25,
  ownerEpoch:5,
  stateSequence:25,
  versionStatus:"none",
  canSuggest:true,
  canUpload:true,
  contribution:{
    available:true,
    requestStatus:"pending",
    audioStatus:"approved",
    revision:24,
    ownerEpoch:5
  }
}));
assert.equal(contributionUi.q("[data-contribution-suggest]").hidden,true,
  "late prior-revision contribution state must be ignored");
assertButtons(false,false,"none",contributionUi);
console.log("A1_576_IDB_PENDING_BADGE_AND_DUPLICATE_SUBMIT_GUARD_PASS");


// A1-598: one exact newly-approved CURRENT song may request a single
// signed-grant-gated publisher reprepare. No automatic global mode mutation.
const a1598Root = resolve(here, "../app/src/main/java/pro/celikom/a1exitwitness");
const a1598Exit = readFileSync(resolve(a1598Root,"ExitCallsiteWitness.java"),"utf8");
const a1598Begin = a1598Exit.indexOf("    // A1-598: only the exact already-selected song");
const a1598End = a1598Exit.indexOf("    private final Object ownerRestoreLock=new Object();",a1598Begin);
assert.ok(a1598Begin>=0&&a1598End>a1598Begin,"A1-598 handler must be isolated");
const a1598Handler=a1598Exit.slice(a1598Begin,a1598End);
for(const marker of [
 "approvedSourceRefreshGate.observe(",
 "whenCurrentTrackAudioReady(exact,",
 "NativePublisherTransport.prepareRestore(attempt.session,attempt.song)",
 "armFreshPublisherSourceReload(attempt.exactIdB)",
 "hasPublisherCallbackForSession(",
 "hasSelectedCelikomPositiveRead(",
 "isOriginalPositionRestored(",
 "approvedRefreshCurrent(attempt,true)",
 "approvedRefreshCurrent(attempt,false)",
 "sessionScope(",
 "isApprovedSourceSessionPlaying(session,false)"
])assert.ok(a1598Handler.includes(marker), "A1-598 safety path missing "+marker);
assert.doesNotMatch(a1598Handler,
  /CelikomOwnedRestartRequest|ownerManualStopped=false|control\.stop\(|setNextTrackManualStop\(|forceContributionRefresh|windowPresence\.refresh\(/,
  "publication handler must never change global mode, queue or service");
assert.match(a1598Exit,/approvedBackground\.addListener\(approvedRefreshListener\)/,
  "new approval listens even while WebPanel is closed");
const a1598Tmp=mkdtempSync(join(tmpdir(),"celikom-a1598-jvm-"));
try {
  const sources=[
    "NativeApprovedSongSourceRefreshGate.java",
    "ModeTransitionSourceReadWitness.java"
  ].map(n=>resolve(a1598Root,n));
  execFileSync("javac",[
    "--release","17","-d",a1598Tmp,
    ...sources,resolve(here,"A1598SourceRefreshHarness.java")
  ],{encoding:"utf8"});
  const result=execFileSync("java",[
    "-cp",a1598Tmp,"pro.celikom.a1exitwitness.A1598SourceRefreshHarness"
  ],{encoding:"utf8"});
  assert.match(result,/A1_598_ONE_SONG_APPROVAL_AND_REAL_SELECTED_BYTES_PASS/);
  console.log(result.trim());
}finally {
  rmSync(a1598Tmp,{recursive:true,force:true});
}


// A1-603: keep the actual server status APPROVED for both submit gates;
// presentation alone retains the existing pending green cards until playback.
const a1603Ui=buildRenderer();
a1603Ui.q("[data-suggest-panel]").hidden=false;
a1603Ui.q("[data-upload-panel]").hidden=false;
const a1603Base={id:"approved-queue",revision:90,ownerEpoch:5,
  statusIdentityVerified:true,canSuggest:false,canUpload:false};
a1603Ui.renderCurrentSong(payload({...a1603Base,stateSequence:90,
 versionStatus:"pending",versionLabel:"Версия песни CELIKOM на проверке"}));
const a1603Status=()=>a1603Ui.q("[data-version-status]").textContent;
assert.equal(a1603Ui.q("[data-suggest-result]").hidden,false);
assert.equal(a1603Ui.q("[data-upload-result]").hidden,false);
a1603Ui.renderCurrentSong(payload({...a1603Base,stateSequence:91,
 versionStatus:"approved",approvalPendingPlayback:true,
 versionLabel:"Версия песни CELIKOM на проверке"}));
assert.equal(a1603Ui.q("[data-action=suggest]").disabled,false);
assert.equal(a1603Ui.q("[data-action=add]").disabled,false);
assert.equal(a1603Ui.q("[data-suggest-result]").hidden,false);
assert.equal(a1603Ui.q("[data-upload-result]").hidden,false);
assert.equal(a1603Ui.q("[data-suggest-submit]").disabled,true);
assert.equal(a1603Ui.q("[data-upload-submit]").disabled,true);
assert.equal(a1603Status(),"Версия песни CELIKOM на проверке");
a1603Ui.renderCurrentSong(payload({...a1603Base,stateSequence:92,
 versionStatus:"approved",approvalPendingPlayback:false,
 versionLabel:"Версия песни CELIKOM доступна для подмены"}));
assert.equal(a1603Ui.q("[data-action=suggest]").hidden,false);
assert.equal(a1603Ui.q("[data-action=add]").hidden,false);
assert.equal(a1603Ui.q("[data-action=suggest]").disabled,true);
assert.equal(a1603Ui.q("[data-action=add]").disabled,true);
assert.equal(a1603Ui.q("[data-suggest-panel]").hidden,true);
assert.equal(a1603Ui.q("[data-upload-panel]").hidden,true);
assert.equal(a1603Status(),"Версия песни CELIKOM доступна для подмены");
console.log("A1_603_ATOMIC_EXISTING_PENDING_TO_ACTIVE_UI_PASS");

// Execute the real production witness, not a duplicated JavaScript model.
const a1603Jvm=mkdtempSync(join(tmpdir(),"celikom-a1603-"));
try {
  const harness=join(a1603Jvm,"A1603UiPlaybackHarness.java");
  writeFileSync(harness,"package pro.celikom.a1exitwitness;\npublic final class A1603UiPlaybackHarness {\n    private static void yes(boolean condition,String message) {\n        if(!condition)throw new AssertionError(message);\n    }\n    public static void main(String[] args) {\n        String grant=\"https://example.invalid/audio?ticket=synthetic-fixture\";\n        // A1-603: read proof belongs to precisely the selected instance and\n        // exact patched publisher ID, even when its read precedes selection.\n        ModeTransitionSourceReadWitness ui=new ModeTransitionSourceReadWitness();\n        Object prefetched=new Object(),original=new Object(),other=new Object();\n        ui.successfulDtoPatch(grant,8L,\"2010\");\n        ui.opened(prefetched,grant,false,8L,true);\n        yes(!ui.hasExactUiRead(prefetched,\"2010\",8L),\"open alone not proof\");\n        ui.firstPositiveRead(prefetched,16,false,8L,true);\n        yes(ui.hasExactUiRead(prefetched,\"2010\",8L),\"exact read retained\");\n        yes(!ui.hasExactUiRead(original,\"2010\",8L),\"other selected object rejected\");\n        yes(!ui.hasExactUiRead(prefetched,\"2011\",8L),\"other publisher rejected\");\n        yes(!ui.hasExactUiRead(prefetched,\"2010\",9L),\"other owner rejected\");\n        yes(ui.takeUiReadWake(prefetched,8L)&&!ui.takeUiReadWake(prefetched,8L),\n            \"one wake per open\");\n        ui.opened(other,grant,false,8L,true);\n        ui.firstPositiveRead(other,16,false,9L,true);\n        yes(!ui.hasExactUiRead(other,\"2010\",8L),\"wrong read epoch rejected\");\n        ui.opened(prefetched,\"https://music.example/download/x\",false,8L,true);\n        ui.firstPositiveRead(prefetched,16,false,8L,true);\n        yes(!ui.hasExactUiRead(prefetched,\"2010\",8L),\"reopen original invalidates\");\n        // Positive evidence/wake must keep working after diagnostic budget\n        // exhaustion; no log line is the authority for presentation.\n        for(int i=0;i<200;i++){\n            Object x=new Object();ui.opened(x,null,false,8L,true);\n            ui.firstPositiveRead(x,1,false,8L,true);\n        }\n        Object selectedAfterQueue=new Object();\n        ui.opened(selectedAfterQueue,grant,false,8L,true);\n        ui.firstPositiveRead(selectedAfterQueue,16,false,8L,true);\n        yes(ui.takeUiReadWake(selectedAfterQueue,8L),\"wake after log budget\");\n        ModeTransitionSourceReadWitness.UiPlaybackLatch latch=\n            new ModeTransitionSourceReadWitness.UiPlaybackLatch();\n        Object songA=new Object(),songB=new Object(),session=new Object();\n        yes(!latch.confirm(songA,1,8,\"2010\",\"accountA\",session,false,true),\n            \"paused or buffering never first playback\");\n        yes(!latch.confirm(songA,1,8,\"2010\",\"accountA\",session,true,false),\n            \"playing original never first playback\");\n        yes(latch.confirm(songA,1,8,\"2010\",\"accountA\",session,true,true),\n            \"exact current proof on PLAYING\");\n        yes(latch.matches(songA,1,8,\"2010\",\"accountA\"),\"same identity stays active on pause\");\n        yes(!latch.matches(songA,1,8,\"2011\",\"accountA\"),\"different publisher\");\n        yes(!latch.matches(songA,1,8,\"2010\",\"accountB\"),\"different account\");\n        yes(!latch.matches(songA,1,9,\"2010\",\"accountA\"),\"other owner\");\n        yes(!latch.matches(songA,2,8,\"2010\",\"accountA\"),\"new revision\");\n        latch.invalidateUnless(songB,2,8,\"accountA\",session);\n        yes(!latch.matches(songA,1,8,\"2010\",\"accountA\"),\"A-B-A no reuse\");\n        yes(latch.confirm(songA,3,8,\"2010\",\"accountA\",session,true,true),\"fresh A proof\");\n        yes(!latch.confirmedFor(songA,3,8,\"2011\",\"accountA\"),\"publisher changed\");\n        yes(!latch.matches(songA,3,8,\"2010\",\"accountA\"),\"old publisher must not revive\");\n        yes(latch.confirm(songA,3,8,\"2010\",\"accountA\",session,true,true),\"fresh exact proof\");\n        latch.invalidateUnless(songA,3,8,\"accountA\",new Object());\n        yes(!latch.matches(songA,3,8,\"2010\",\"accountA\"),\"new MediaSession\");\n        System.out.println(\"A1_603_EXACT_SELECTED_PLAYBACK_PRESENTATION_PASS\");\n    }\n}\n");
  execFileSync("javac",["--release","17","-d",a1603Jvm,resolve(a1598Root,"ModeTransitionSourceReadWitness.java"),harness],{stdio:"inherit"});
  execFileSync("java",["-cp",a1603Jvm,"pro.celikom.a1exitwitness.A1603UiPlaybackHarness"],{stdio:"inherit"});
} finally {rmSync(a1603Jvm,{recursive:true,force:true});}
assert.match(javaSource,/ExitCallsiteWitness\.approvalUiWaitingForPlayback\(/);
assert.match(shadeSource,/ExitCallsiteWitness\.approvalUiWaitingForPlayback\(/);
assert.match(shadeSource,/contributionView\.requestStatus,"pending"/);


// A1-604: HONOR 50 regression: first real audio status is APPROVED, even
// with an old PENDING *proposal*. The missing playback witness is not pending.
const a1604Jvm=mkdtempSync(join(tmpdir(),"celikom-a1604-"));
try {
  const harness=join(a1604Jvm,"A1604ApprovalUiHarness.java");
  writeFileSync(harness,`package pro.celikom.a1exitwitness;
public final class A1604ApprovalUiHarness {
  static void check(boolean actual,boolean expected,String name) {
    if(actual!=expected)throw new AssertionError(name+": "+actual);
  }
  public static void main(String[] args) {
    Object old=new Object(), next=new Object();
    ModeTransitionSourceReadWitness.UiApprovalTransition g=
      new ModeTransitionSourceReadWitness.UiApprovalTransition();
    check(g.shouldHold(old,9,1,"101","a","unknown",false),false,"unknown");
    boolean oldApproved=g.shouldHold(old,9,1,"101","a","approved",false);
    check(oldApproved,false,"initial APPROVED without selected read");
    check(g.shouldHold(old,9,1,"101","a","pending",false),false,"late pending cannot reopen old");
    check(g.shouldHold(old,9,1,"101","a","approved",false),false,"repeat approved");
    check(g.shouldHold(next,10,1,"102","a","pending",false),true,"actual audio pending");
    check(g.shouldHold(next,10,1,null,"a","unknown",false),false,"unmatched ID");
    boolean newApproved=g.shouldHold(next,10,1,"102","a","approved",false);
    check(newApproved,true,"same pending song newly approved");
    check(g.shouldHold(next,10,1,"102","a","approved",false),true,"both consumers hold");
    boolean confirmed=g.shouldHold(next,10,1,"102","a","approved",true);
    check(confirmed,false,"exact confirmed selected read + PLAYING releases");
    check(g.shouldHold(next,10,1,"102","a","approved",false),false,"pause or missing later proof cannot reopen");
    check(g.shouldHold(old,11,1,"101","a","approved",false),false,"A-B-A old approval");
    check(g.shouldHold(next,12,1,"102","a","none",false),false,"no audio version");
    check(g.shouldHold(next,12,1,"102","a","approved",false),false,"no fabricated pending");
    check(g.shouldHold(next,13,1,"102","a","pending",false),true,"new revision");
    check(g.shouldHold(next,13,1,"103","a","approved",false),false,"different publisher ID");
    check(g.shouldHold(next,14,1,"102","a","pending",false),true,"new pending");
    check(g.shouldHold(next,14,1,"102","b","approved",false),false,"account change");
    check(g.shouldHold(next,15,1,"102","a","pending",false),true,"new pending");
    check(g.shouldHold(next,15,2,"102","a","approved",false),true,"Stop/Start is not playback confirmation");
    check(g.shouldHold(next,16,2,"104","a","pending",false),true,"pending before rejection");
    check(g.shouldHold(next,16,2,"104","a","none",false),false,"removed/moderation rejected");
    check(g.shouldHold(next,16,2,"104","a","approved",false),false,"no stale green card");
    // A1-606: recorded HONOR trace PENDING on rev17/21/23; navigate away
    // (including no selected snapshot), then rev27 APPROVED with no exact read.
    ModeTransitionSourceReadWitness.UiApprovalTransition revisit=
      new ModeTransitionSourceReadWitness.UiApprovalTransition();
    Object first=new Object(),other=new Object(),returned=new Object();
    check(revisit.shouldHold(first,17,1,"501","a","pending",false),true,"first pending");
    check(revisit.shouldHold(other,18,1,"502","a","none",false),false,"other song is not pending");
    check(revisit.shouldHold(new Object(),21,1,"501","a","pending",false),true,"revisit pending");
    check(revisit.shouldHold(null,-1,1,null,"a","unknown",false),false,"no visible song");
    check(revisit.shouldHold(new Object(),23,1,"501","a","pending",false),true,"new session pending");
    check(revisit.shouldHold(other,26,1,"503","a","approved",false),false,"old approved unaffected");
    check(revisit.shouldHold(returned,27,1,null,"a","unknown",false),false,"unmatched ID never presented");
    boolean returnHold=revisit.shouldHold(returned,27,1,"501","a","approved",false);
    check(returnHold,true,"return to newly approved track still waiting");
    check(revisit.shouldHold(other,28,1,"504","a","pending",false),true,"second pending independent");
    check(revisit.shouldHold(new Object(),29,1,"501","a","approved",false),true,"approved wait survives another switch");
    boolean releaseAfterReturn=revisit.shouldHold(new Object(),30,1,"501","a","approved",true);
    check(releaseAfterReturn,false,"actual selected playback releases remembered wait");
    check(revisit.shouldHold(other,31,1,"504","a","approved",false),true,"unrelated wait preserved");
    check(revisit.shouldHold(new Object(),32,1,"501","a","approved",false),false,"completed track remains approved");
    // Stop increments the owner epoch; the pending UI memory may survive,
    // but no actual playback proof from a prior epoch is accepted.
    check(revisit.shouldHold(null,-1,2,null,"a","unknown",false),false,"stopped/selection unavailable");
    check(revisit.shouldHold(other,33,2,"504","a","approved",false),true,"same account restart without playback proof");
    check(revisit.shouldHold(other,34,2,"504","b","approved",false),false,"new account cannot inherit wait");
    check(revisit.shouldHold(other,35,3,"504","a","approved",false),false,"old account wait discarded");
    check(revisit.shouldHold(other,36,3,"505","a","pending",false),true,"pending before logout");
    check(revisit.shouldHold(null,-1,-1,null,null,null,false),false,"actual session invalidation");
    check(revisit.shouldHold(other,37,4,"505","a","approved",false),false,"logout cannot preserve wait");
    System.out.println(oldApproved+","+newApproved+","+confirmed+","+returnHold+","+releaseAfterReturn);
  }
}
`);
  execFileSync("javac",["--release","17","-d",a1604Jvm,
    resolve(a1598Root,"ModeTransitionSourceReadWitness.java"),harness],{stdio:"inherit"});
  const [oldHold,newHold,released,returnHold,releaseAfterReturn]=execFileSync("java",["-cp",a1604Jvm,
    "pro.celikom.a1exitwitness.A1604ApprovalUiHarness"],{encoding:"utf8"}).trim().split(",").map(x=>x==="true");
  assert.deepEqual([oldHold,newHold,released,returnHold,releaseAfterReturn],[false,true,false,true,false]);
  const ui=buildRenderer();
  const oldTrack={id:"old-approved",revision:9,ownerEpoch:1,stateSequence:99,
    statusIdentityVerified:true,versionStatus:"approved",approvalPendingPlayback:oldHold,
    versionLabel:"Версия песни CELIKOM доступна для подмены",canSuggest:false,canUpload:false,
    contribution:{available:true,refreshing:false,requestStatus:"pending",audioStatus:"approved",
      revision:9,ownerEpoch:1,verifiedSerial:5}};
  ui.q("[data-suggest-panel]").hidden=false;
  ui.q("[data-upload-panel]").hidden=false;
  ui.renderCurrentSong(payload(oldTrack));
  for(const action of ["suggest","add"]) {
    assert.equal(ui.q("[data-action="+action+"]").disabled,true);
    assert.equal(ui.q("[data-action="+action+"]").hidden,false);
  }
  for(const panel of ["suggest","upload"]) {
    assert.equal(ui.q("[data-"+panel+"-panel]").hidden,true);
  }
  assert.equal(ui.q("[data-version-status]").textContent,oldTrack.versionLabel);
  // Render the actual JVM result of the reselection, through the real UI.
  const revisited={...oldTrack,id:"new-approved",revision:27,stateSequence:100,
    approvalPendingPlayback:returnHold,versionLabel:"Версия песни CELIKOM на проверке",
    contribution:{...oldTrack.contribution,revision:27,requestStatus:"none"}};
  ui.renderCurrentSong(payload(revisited));
  for(const action of ["suggest","add"])
    assert.equal(ui.q("[data-action="+action+"]").disabled,false);
  assert.equal(ui.q("[data-version-status]").textContent,revisited.versionLabel);
  ui.renderCurrentSong(payload({...revisited,stateSequence:101,
    approvalPendingPlayback:releaseAfterReturn,versionLabel:oldTrack.versionLabel}));
  for(const action of ["suggest","add"])
    assert.equal(ui.q("[data-action="+action+"]").disabled,true);
  assert.equal(ui.q("[data-version-status]").textContent,oldTrack.versionLabel);
  const witnessSource=readFileSync(resolve(a1598Root,"ExitCallsiteWitness.java"),"utf8");
  assert.match(witnessSource,/onApprovedSourceStatusChanged\(\)\s*\{\s*queueApprovedUiPlaybackCheck\(\);\s*try \{observeApprovedUiCatalogueStatus\(\);\}/);
  assert.match(javaSource,/approvalUiWaitingForPlayback\(\s*state,identityVerified\?publisherTrackId:null/);
  assert.match(shadeSource,/approvalUiWaitingForPlayback\(\s*state,matched\?catalogueId:null/);
  console.log("A1_604_ALREADY_APPROVED_AND_PENDING_TRANSITION_REAL_GATE_PASS");
  console.log("A1_606_PENDING_AUDIO_ACROSS_RESELECTION_PASS");
} finally {rmSync(a1604Jvm,{recursive:true,force:true});}

// A1-607: runtime signed-read attribution through the exact synchronous
// outer DataSource call, with all legacy mode evidence unchanged.
const a1607Jvm=mkdtempSync(join(tmpdir(),"celikom-a1607-"));
try {
  const harness=join(a1607Jvm,"A1607UiReadHarness.java");
  writeFileSync(harness,`package pro.celikom.a1exitwitness;
public final class A1607UiReadHarness {
  static void check(boolean value,boolean expected,String what) {
    if(value!=expected)throw new AssertionError(what+": "+value);
  }
  static ModeTransitionSourceReadWitness.UiReadCall begin(ModeTransitionSourceReadWitness w,
      Object source,byte[] buf,int off,long epoch) {
    return w.beginUiRead(source,buf,off,16,epoch);
  }
  public static void main(String[] args) {
    check(ModeTransitionSourceReadWitness.exactUiPublisher("501",null,"501",null),true,
        "missing setter only with independent exact current ID");
    check(ModeTransitionSourceReadWitness.exactUiPublisher("501",null,null,null),false,
        "no independent ID cannot release wait");
    check(ModeTransitionSourceReadWitness.exactUiPublisher("501","502","501",null),false,
        "setter conflict");
    check(ModeTransitionSourceReadWitness.exactUiPublisher("501",null,"501","502"),false,
        "bound UI identity conflict");
    ModeTransitionSourceReadWitness w=new ModeTransitionSourceReadWitness();
    byte[] buffer=new byte[32],otherBuffer=new byte[32];
    Object outer=new Object(),inner=new Object(),other=new Object(),prefetch=new Object();
    String grant="https://example.invalid/audio?ticket=synthetic-fixture";
    String nextGrant="https://example.invalid/audio?ticket=other-fixture";
    w.successfulDtoPatch(grant,1,"501");
    w.successfulDtoPatch(nextGrant,1,"502");
    w.opened(outer,null,false,1,true);
    w.observeUiOnlyOpen(inner,grant,1,true);
    w.observeUiOnlyOpen(other,nextGrant,1,true);
    w.observeUiOnlyOpen(prefetch,grant,1,true);

    // Independent inner/prefetch read cannot make the selected outer approved.
    w.completeUiRead(begin(w,prefetch,buffer,0,1),16,1,true);
    check(w.hasExactUiRead(outer,"501",1),false,"independent prefetch not proof");
    // Same exact positive bytes returned through nested publisher call.
    ModeTransitionSourceReadWitness.UiReadCall parent=begin(w,outer,buffer,0,1);
    w.completeUiRead(begin(w,inner,buffer,0,1),16,1,true);
    check(w.hasExactUiRead(outer,"501",1),false,"inner alone before parent returns");
    w.firstPositiveRead(outer,16,false,1,true);
    w.completeUiRead(parent,16,1,true);
    check(w.hasExactUiRead(outer,"501",1),true,"exact returned nested bytes");
    check(w.hasExactUiRead(outer,"502",1),false,"another publisher rejected");
    check(w.hasExactUiRead(outer,"501",2),false,"owner boundary");
    check(w.takeUiReadWake(outer,1),true,"forwarded proof wakes UI");
    check(w.takeUiReadWake(outer,1),false,"one wake per open");
    check(w.hasSelectedCelikomPositiveRead(1,1),false,"legacy mode gate not widened");

    // Reopen invalidates old forwarding. A different buffer, byte count or
    // sibling positive read must never transfer unrelated audio identity.
    w.opened(outer,null,false,1,true);
    check(w.hasExactUiRead(outer,"501",1),false,"reopen clears");
    parent=begin(w,outer,buffer,0,1);
    w.completeUiRead(begin(w,inner,otherBuffer,0,1),16,1,true);
    w.completeUiRead(parent,16,1,true);
    check(w.hasExactUiRead(outer,"501",1),false,"other buffer");
    parent=begin(w,outer,buffer,0,1);
    w.completeUiRead(begin(w,inner,buffer,1,1),16,1,true);
    w.completeUiRead(parent,16,1,true);
    check(w.hasExactUiRead(outer,"501",1),false,"other offset");
    parent=begin(w,outer,buffer,0,1);
    w.completeUiRead(begin(w,inner,buffer,0,1),8,1,true);
    w.completeUiRead(parent,16,1,true);
    check(w.hasExactUiRead(outer,"501",1),false,"different count");
    parent=begin(w,outer,buffer,0,1);
    w.completeUiRead(begin(w,inner,buffer,0,1),16,1,true);
    w.completeUiRead(begin(w,other,buffer,0,1),16,1,true);
    w.completeUiRead(parent,16,1,true);
    check(w.hasExactUiRead(outer,"501",1),false,"ambiguous siblings");
    check(w.hasExactUiRead(outer,"502",1),false,"no sibling substitution");
    parent=begin(w,outer,buffer,0,1);
    w.completeUiRead(begin(w,inner,buffer,0,1),16,1,true);
    w.completeUiRead(parent,0,1,true);
    check(w.hasExactUiRead(outer,"501",1),false,"outer returned zero");
    parent=begin(w,outer,buffer,0,1);
    w.completeUiRead(begin(w,inner,buffer,0,1),16,1,true);
    w.abandonUiRead(parent);
    check(w.hasExactUiRead(outer,"501",1),false,"failed outer never contributes");
    parent=begin(w,outer,buffer,0,1);
    w.completeUiRead(begin(w,inner,buffer,0,1),16,1,true);
    w.completeUiRead(parent,16,2,true);
    check(w.hasExactUiRead(outer,"501",2),false,"owner changed in call");
    // A real source can return proof again after a harmless transient gap.
    parent=begin(w,outer,buffer,0,1);
    w.completeUiRead(begin(w,inner,buffer,0,1),16,1,true);
    w.completeUiRead(parent,16,1,true);
    check(w.hasExactUiRead(outer,"501",1),true,"subsequent exact return");
    parent=begin(w,outer,buffer,0,1);
    w.completeUiRead(begin(w,other,buffer,0,1),16,1,true);
    w.completeUiRead(parent,16,1,true);
    check(w.hasExactUiRead(outer,"501",1),false,"contradictory signed path quarantined");
    check(w.hasExactUiRead(outer,"502",1),false,"cannot borrow another ID");
    Object legacy=new Object(),legacySource=new Object();
    w.exactSelectedSource(legacy,legacySource,42);
    w.opened(legacy,grant,false,1,true);
    w.firstPositiveRead(legacy,16,false,1,true);
    check(w.hasSelectedCelikomPositiveRead(42,1),true,"legacy witness intact");
    Object[] hold=new Object[120];
    for(int i=0;i<hold.length;i++) {
      hold[i]=new Object(); w.observeUiOnlyOpen(hold[i],grant,1,true);
    }
    check(w.hasSelectedCelikomPositiveRead(42,1),true,"UI-only registry cannot evict legacy evidence");
    System.out.println("A1_607_EXACT_NESTED_RETURN_UI_PROOF_PASS");
  }
}
`);
  execFileSync("javac",["--release","17","-d",a1607Jvm,
    resolve(a1598Root,"ModeTransitionSourceReadWitness.java"),harness],{stdio:"inherit"});
  execFileSync("java",["-cp",a1607Jvm,"pro.celikom.a1exitwitness.A1607UiReadHarness"],{stdio:"inherit"});
} finally {rmSync(a1607Jvm,{recursive:true,force:true});}

// A1-611: HONOR 50 reproduction: catalogue ambiguous/false NONE while the
// exact selected replacement was already confirmed by A1-610. The proof may
// only upgrade presentation to APPROVED (no new ID-A or action entitlement).
const a1611Dir=mkdtempSync(join(tmpdir(),"celikom-a1611-"));
try {
  const harness=join(a1611Dir,"A1611ProvenPlaybackUiHarness.java");
  writeFileSync(harness,`package pro.celikom.a1exitwitness;
public final class A1611ProvenPlaybackUiHarness {
  static void check(boolean value,String name){if(!value)throw new AssertionError(name);}
  static String status(String catalogue, String proof){
    return NativeWindowSongPresence.selectedVersionStatus(catalogue,"unknown",false,proof!=null);
  }
  public static void main(String[] args) {
    ModeTransitionSourceReadWitness.UiPlaybackLatch latch=new ModeTransitionSourceReadWitness.UiPlaybackLatch();
    Object song=new Object(), next=new Object(), session=new Object(), otherSession=new Object();
    check(latch.confirmedPublisherFor(song,12,1,"account",session,null)==null,"no proof");
    check(status("unknown",null).equals("unknown"),"ambiguous catalogue stays unknown before actual playback");
    check(status("none",null).equals("none"),"real NONE remains usable");
    check(!latch.confirm(song,12,1,"148716140","account",session,true,false),"mere playback not selected signed read");
    check(!latch.confirm(song,12,1,"148716140","account",session,false,true),"mere signed read not playback");
    check(latch.confirm(song,12,1,"148716140","account",session,true,true),"exact selected CELIKOM read and PLAYING");
    String proved=latch.confirmedPublisherFor(song,12,1,"account",session,null);
    check("148716140".equals(proved),"missing metadata catalogue ID is irrelevant");
    check(status("unknown",proved).equals("approved"),"Odin doma / ambiguous");
    check(status("none",proved).equals("approved"),"Brigada / false NONE");
    check(!NativeWindowSongPresence.allowsSuggest(status("none",proved),false,true,true,false,true,true,false),"known replacement closes both contribution actions");
    check(!NativeWindowSongPresence.allowsSuggest("none",false,true,true,false,true,true,proved!=null),"notification false NONE is blocked by positive evidence");
    check(latch.confirmedPublisherFor(song,12,1,"account",session,"678901") == null,"contradictory independent exact publisher fails closed");
    check(latch.confirmedPublisherFor(song,12,1,"different",session,null)==null,"account isolation");
    check(latch.confirmedPublisherFor(song,12,2,"account",session,null)==null,"epoch isolation");
    check(latch.confirmedPublisherFor(next,12,1,"account",session,null)==null,"snapshot isolation");
    check(latch.confirmedPublisherFor(song,13,1,"account",session,null)==null,"revision isolation");
    check(latch.confirmedPublisherFor(song,12,1,"account",otherSession,null)==null,"session isolation");
    check("148716140".equals(latch.confirmedPublisherFor(song,12,1,"account",session,null)),"display-only mismatch cannot erase live playback proof");
    check(!latch.confirm(song,12,1,"148716140","account",session,true,true),"no repeat confirmation for the same selected proof");
    ModeTransitionSourceReadWitness.UiApprovalTransition wait=new ModeTransitionSourceReadWitness.UiApprovalTransition();
    check(wait.shouldHold(song,12,1,"148716140","account","pending",false),"keep actual pending");
    check(wait.shouldHold(song,12,1,"148716140","account","approved",false),"approval alone does not release");
    check(!wait.shouldHold(song,12,1,proved,"account","approved",true),"only actual proof releases pending");
    latch.invalidateUnless(next,13,1,"account",session);
    check(latch.confirmedPublisherFor(song,12,1,"account",session,null)==null,"old proof cannot reappear");
    System.out.println("A1_611_PROVEN_PLAYBACK_OVERRIDES_FALSE_NONE_AND_UNKNOWN_PASS");
  }
}`);
  execFileSync("javac",["--release","17","-d",a1611Dir,...["ModeTransitionSourceReadWitness.java","NativeWindowSongPresence.java","NativeYandexTrackLink.java"].map(n=>resolve(a1598Root,n)),harness],{stdio:"inherit"});
  execFileSync("java",["-cp",a1611Dir,"pro.celikom.a1exitwitness.A1611ProvenPlaybackUiHarness"],{stdio:"inherit"});
  const ui=buildRenderer();
  const missing={id:"platinum-A",trackId:"",revision:12,ownerEpoch:1,stateSequence:210,
    statusIdentityVerified:false,versionStatus:"unknown",versionLabel:"Не удалось проверить версию песни CELIKOM",
    canSuggest:false,canUpload:false};
  ui.renderCurrentSong(payload(missing));
  for(const action of ["suggest","add"]) assert.equal(ui.q("[data-action="+action+"]").disabled,true);
  const exactUi={...missing,stateSequence:211,versionStatus:"approved",versionLabel:"Версия песни CELIKOM доступна для подмены"};
  ui.renderCurrentSong(payload(exactUi));
  assert.equal(ui.q("[data-version-status]").textContent,exactUi.versionLabel);
  for(const action of ["suggest","add"]) assert.equal(ui.q("[data-action="+action+"]").disabled,true);
  // Recreate false NONE with old catalogue permission and even open panels.
  const falseNone={...missing,trackId:"9999",revision:15,stateSequence:212,
    statusIdentityVerified:true,versionStatus:"none",versionLabel:"Версии нет",canSuggest:true,canUpload:true};
  ui.renderCurrentSong(payload(falseNone));
  for(const action of ["suggest","add"]) assert.equal(ui.q("[data-action="+action+"]").disabled,false);
  ui.q("[data-suggest-panel]").hidden=false;ui.q("[data-upload-panel]").hidden=false;
  ui.renderCurrentSong(payload({...falseNone,stateSequence:213,versionStatus:"approved",canSuggest:false,canUpload:false,versionLabel:exactUi.versionLabel}));
  for(const action of ["suggest","add"]) assert.equal(ui.q("[data-action="+action+"]").disabled,true);
  for(const panel of ["suggest","upload"]) assert.equal(ui.q("[data-"+panel+"-panel]").hidden,true);
  // A genuinely absent different song must still permit its original actions.
  ui.renderCurrentSong(payload({...falseNone,id:"real-absent",revision:16,stateSequence:214,trackId:"88888"}));
  for(const action of ["suggest","add"]) assert.equal(ui.q("[data-action="+action+"]").disabled,false);
  assert.match(javaSource,/selected&&ExitCallsiteWitness\.confirmedUiPlaybackPublisherFor\(/);
  assert.match(shadeSource,/boolean positiveEvidence="approved"\.equals\(state\.versionStatus\)\s*\|\|confirmedPlayback/);
  assert.match(a1598Exit,/confirmed!=null\?confirmed:publisherId,scope,\s*confirmed!=null\?"approved":audioStatus,confirmed!=null/);
  console.log("A1_611_RENDERER_POSITIVE_ONLY_ALREADY_PLAYING_CTA_PASS");
} finally {rmSync(a1611Dir,{recursive:true,force:true});}

// A1-613: explicit STOP does not enqueue/render new playback proof or process
// cache-key/child UI evidence. Legacy mode diagnostics and the START proof stay.
const a1613Dir=mkdtempSync(join(tmpdir(),"celikom-a1613-"));
try {
  const harness=join(a1613Dir,"A1613StopUiIsolationHarness.java");
  writeFileSync(harness,`package pro.celikom.a1exitwitness;
public final class A1613StopUiIsolationHarness {
  static void check(boolean value,String name){if(!value)throw new AssertionError(name);}
  static int uiOnlyCount(ModeTransitionSourceReadWitness w) throws Exception {
    java.lang.reflect.Field f=ModeTransitionSourceReadWitness.class.getDeclaredField("uiOnlySources");
    f.setAccessible(true);
    return ((java.util.List<?>)f.get(w)).size();
  }
  public static void main(String[] args) throws Exception {
    String uri="https://api.celikom.com/api/v1/audio/123?ticket=synthetic-fixture";
    String id="48591944";
    ModeTransitionSourceReadWitness w=new ModeTransitionSourceReadWitness();
    Object start=new Object(), nested=new Object(), stop=new Object(), untouched=new Object();
    w.successfulDtoPatch(uri,1,id);
    w.opened(start,uri,false,1,true);
    w.firstPositiveRead(start,32,false,1,true);
    check(w.hasExactUiRead(start,id,1),"START exact proof works");
    check(w.takeUiReadWake(start,1),"START wake works");
    w.observeUiOnlyOpen(nested,uri,1,true);
    check(uiOnlyCount(w)==1,"START nested record");
    // STOP still performs legacy diagnostic read/open (even if URL matches a
    // prior exact patch); it cannot allocate or expose new UI proof.
    String o=w.opened(stop,uri,false,2,false);
    String r=w.firstPositiveRead(stop,32,false,2,false);
    check(o!=null&&o.contains("OPEN_STOP")&&r!=null&&r.contains("READ_STOP"),"legacy STOP evidence retained");
    check(!w.hasExactUiRead(stop,id,2)&&!w.takeUiReadWake(stop,2),"STOP no positive UI proof or wake");
    w.observeUiOnlyOpen(untouched,uri,2,false);
    check(uiOnlyCount(w)==1,"STOP no nested allocation");
    w.opened(start,uri,false,2,false);
    w.firstPositiveRead(start,32,false,2,false);
    w.observeUiOnlyOpen(nested,uri,2,false);
    check(!w.hasExactUiRead(start,id,1)&&!w.takeUiReadWake(start,2),"STOP revokes reused source UI proof");
    check(!w.hasUnobservedUiOpen(nested,2),"STOP nested no pending UI observation");
    // A START open in flight when the user explicitly stops: legacy captured
    // mode is unchanged, additional UI observation is separately disabled.
    Object race=new Object();
    w.opened(race,uri,null,false,1,true,false);
    w.firstPositiveRead(race,32,false,1,true);
    check(!w.hasExactUiRead(race,id,1)&&!w.takeUiReadWake(race,1),"STOP fence blocks stale START UI frame");
    w.successfulDtoPatch(uri,3,id);
    w.opened(start,uri,false,3,true);
    w.firstPositiveRead(start,32,false,3,true);
    check(w.hasExactUiRead(start,id,3)&&w.takeUiReadWake(start,3),"fresh START proof restored");
    System.out.println("A1_613_STOP_LEGACY_MODE_AND_FRESH_START_UI_PROOF_PASS");
  }
}`);
  execFileSync("javac",["--release","17","-d",a1613Dir,
    resolve(a1598Root,"ModeTransitionSourceReadWitness.java"),harness],{stdio:"inherit"});
  execFileSync("java",["-cp",a1613Dir,"pro.celikom.a1exitwitness.A1613StopUiIsolationHarness"],{stdio:"inherit"});
  for(const name of ["observeApprovedUiCatalogueStatus","queueApprovedUiPlaybackCheck","checkApprovedUiPlayback"])
    assert.ok(a1598Exit.includes("private void "+name+"() {\n        if(ownerManualStopped)return;")
      ||name==="queueApprovedUiPlaybackCheck"&&/private void queueApprovedUiPlaybackCheck\(\) \{\s*\/\/[^\n]*\n\s*if\(ownerManualStopped\)return;/.test(a1598Exit),name+" fenced before work");
  assert.match(a1598Exit,/if\(enabled&&!ownerManualStopped\)return MODE_TRANSITION_READ_WITNESS\.beginUiOpen/);
  assert.match(a1598Exit,/if\(!ownerManualStopped&&control!=null&&control\.enabled\(\)&&\(APPROVED_UI_TRANSITION\.hasWaiting/);
  assert.match(a1598Exit,/a1476EnabledAtOpen&&!ownerManualStopped\?a1610ExactUc2Key/);
  assert.match(a1598Exit,/if\(a1607OpenEnabled&&!ownerManualStopped\)\s*MODE_TRANSITION_READ_WITNESS\.observeUiOnlyOpen/);
  assert.match(a1598Exit,/if\(enabled&&!ownerManualStopped\)try \{MODE_TRANSITION_READ_WITNESS\.rememberUiCacheKey/);
  assert.match(a1598Exit,/if\(!ownerManualStopped&&a1476Control!=null&&a1476Control\.enabled\(\)\s*&&MODE_TRANSITION_READ_WITNESS\.takeUiReadWake/);
  assert.match(a1598Exit,/witness==null\|\|witness\.ownerManualStopped/);
  console.log("A1_613_STOP_UI_OBSERVERS_FENCED_AT_ENTRY_PASS");
} finally {rmSync(a1613Dir,{recursive:true,force:true});}
