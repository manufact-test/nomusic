## Private owner0.4.116 delivered —21 December2026

ZIP: https://celikom.com/downloads/extension/celikom-extension-0.4.116.zip
Source0141b2926e673873ce6e62b137008c88274029be, build50683626875 attempt1.
2526298bytes; SHA256a050e201398a4899e21778c4959261a2c4ffc67b845bbc6c4f509c20ef1769bb.
Independent trusted spool verification50683763053 / job156395037478 PASS.
Pinned owner approvala8ea599dabca8b1f8cb880e2dea70f6ac5742de3.
Delivery50757117733 / job156627294414 PASS: exact trusted receipt, authorized
versioned/latest HTTPS200 exact size/hash; independent Work anonymous request401.
Private owner channel only; public_stable unchanged; no Store/customer release.
Owner acceptance still pending. Previous owner115 had confirmed manual-collapse
reopening bug;112 separate window and113 sidebar remain REJECTED.

597 tests/build/manifest/security/lint PASS. Scoped extension Chrome regression
50756692387 / job156625918938 SUCCESS at validation commit
d6f072b092672d6dc9242925c47af38c2a45228a. Verified no changes in extension or
test-upload-recovery-browser.mjs from0141b2926 to that validation commit.
Native Chrome PASS: manual parent/promo close,45s expiry, completed activation,
no extra redemption/passive welcome; actual original audio play/pause/load events
exported through MAIN/ISOLATED without raw source URLs. Also actual decoded gain/
transition tests and scroll reflow/no ResizeObserver loop PASS.

General CI50683626846 stopped BEFORE extension validation on an unrelated existing
Android maintenance-workflow chmod-envelope assertion; no Android/workflow guard
was weakened or changed to bypass it. Separate artifact native step50683626875 was
cancelled after failing to complete. Initial scoped run50683914818 could not launch
the ambient browser (debug port unavailable). Scoped extension regression now
reuses repository's established browser-actions/setup-chrome@v2 with explicit path,
and passed completely. Do not equate any cancelled/failed whole-repository run
with a pass, and do not spend another task repairing virtual Chrome. Scoped gate
is extension QA only, not a replacement for unrelated server/client release gates.

Behavior: original action dropdown. Manual collapse wins even before asynchronous
toggle; generic restore cannot reopen auth/promo disclosures. Unfinished text can
remain in memory while navigation expires after45s absence. Success/logout retire
reopening state. Neutral welcome only on actual sign-in/verification retained.

New mediaCausality captures bounded64-row native original play/pause/load/event
history, sanitized script-family caller hints, buffers/error/ready/network flags
and command ages. Current document only. Caller hint can be unknown/obscured; it
is not an authorization decision or guaranteed attribution. No raw stack/URL/query,
password/OTP, source URL or extension ID. Original playback is not automatically
restarted or reloaded.115's old pause/reload root cause is STILL UNKNOWN;116 adds
evidence for the next incident, not a claim that the original pause bug is cured.
Owner's next diagnostic should contain this causal ring while same page is open.

No server auth/mail, actual trial/reward rules, Android/Windows changes. Proton
case5624374 remains parked. All collected authorized116 work delivered privately.

# Extension0.4.116 — causal original-audio diagnostics and promo close

Owner authorized ONE combined update: investigate future original-audio pause/load
incident with richer diagnostics, and correct unwanted account/promo reopening.
Original action popup retained; no sidebar/separate window. No Android/Windows,
server auth/mail, actual reward/entitlement rules, customer or Store publication.

## Diagnostic-only original-media change

Adapter records bounded64-row current-document mediaCausality. Method call/return
and synchronous throw around original play/pause/load, native play/playing/pause,
load/metadata/emptied/waiting/stalled/abort/suspend/canplay/error/seek/end events.
No timeupdate/volume/rate flood. Times, media ID, private-source revision/change
flag/kind, position, paused/seeking/ready/network/error code, max3 buffered ranges,
elapsed since observed method calls, hidden-page flag. Source strings are only
compared privately; never emitted. Caller hints from max3 sanitized stack frames
are script FAMILY/JS filename/line/column, not raw stack, URL, query, extension ID
or function argument. Unknown stays unknown; attribution is a hint, not proof of
human intent or a new security/authorization decision. No promises that every
external caller will be attributable (eval/native/other wrappers can obscure it).

MAIN decoration carries ring through existing snapshot; content getDiagnostics
exports it. Existing restricted support export gate unchanged; publicPlaybackState
still excludes causal diagnostics. Promise identity, native method result/throw,
play/pause/load behavior, audio buffering and admission timing are unchanged. Any
observer failure is swallowed before native execution; no new auto Play/reload.
Previous115 incident's initiator cannot be reconstructed retroactively. This build
adds evidence for the next event; it does NOT claim to fix its unproven root cause.

## Promo navigation correction

Capture both parent account and promo close, including summary click BEFORE
browser's asynchronous toggle. Explicit close blocks navigation recovery while
keeping unfinished code; neither own delayed draft read nor generic disclosure
restore can unfold account/promo. Generic work manager no longer restores their
navigation: auth/promo own that state. Successful redemption/logout retires draft,
queued disclosure/scroll callbacks cannot create new work until another edit/focus.
Unfinished input focus/typing allows short return. Navigation age <=45seconds,
best-effort pagehide refresh starts it when leaving; older data can remain in
session memory but must not auto-open either section. No secret persistence change.
Neutral welcome only after actual sign-in/verification from115 retained.

## Validation and release

Unit tests: parent/promo closing click before toggle, delayed read vs explicit close,
45s short/long absence, pagehide timing, completed operation, bounded diagnostic
ring/buffers, caller family/privacy, failure isolation and native promise identity.
Existing real-Chrome regression extended for actual DOM close/expiry/completion,
and real original audio play/pause/load through MAIN/ISOLATED export. Exact final
results, immutable private candidate and delivery receipts recorded after execution.
