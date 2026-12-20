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
