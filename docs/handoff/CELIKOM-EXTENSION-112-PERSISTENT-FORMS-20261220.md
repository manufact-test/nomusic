## Delivered privately — 20 December 2026

Owner ZIP: https://celikom.com/downloads/extension/celikom-extension-0.4.112.zip
Source: e4acc1a88ba25d06c6fbf59b620a9b88b6f209e7
Build/spool: 50650749113 attempt 1; 2520007 bytes.
SHA256: 6958bd5887709205b40a446576ce631247cee0af4bbd1f6134d308aacd155f1c
Independent spool verification: 50650905848 / job156292022124 PASS.
Pinned owner approval: 1c12f83fc9e61a18a9e992056254657101cdaf02.
Delivery: 50668450072 / job156346799900 PASS; exact owner receipt, authenticated
versioned/latest HTTPS200 size/hash verification. Independent Work anonymous
request returned401. public_stable remains unchanged; no Store/customer release.
Rollback owner package remains0.4.111.

Validation: 589 extension tests, build, manifest/security/lint and full CI
50650749194 / job156291509634 PASS, including actual Chrome popup scrolling,
disclosures, no ResizeObserver loop, upload recovery and decoded audio checks.
The new installed standalone-window fixture in50650749113 opened the real Chrome
window, then timed out reading the login screen via Runtime.evaluate. It DID NOT
PASS. Do not equate that driver failure with a confirmed product failure or claim
full native focus-retention acceptance. No further virtual-Chrome repair planned.
Owner Brave acceptance: enter a form/select a file, switch away to copy something,
click C; verify the same live form/data/file and only one compact window.

All live forms remain in the separate window on focus changes. Explicit manual
window close/browser restart still disposes transient passwords, codes and File
objects; no secret serialization was introduced. Existing recovery remains.
Playback unchanged except version; same permissions and trusted popup URL.
No server auth/mail, Android or Windows edits. Proton case5624374 remains pending;
new-mailbox warmup is an unproven hypothesis, not a diagnosed cause.

# Extension0.4.112 — persistent forms and auth labels

Owner resumed three queued UI corrections after reporting a further verification
mail arrived immediately. Mail cause is NOT established; Proton case5624374 still
awaits substantive answer. No server/mail/OTP/retry/billing changes in this task.

1. Verification note starts Для повторной отправки on a separate line; Russian
typography joins short words and prepositions; auth-feedback preserves newlines.
2. Invitation optional label has a dedicated grid gap and zero input margin,
removing the overlap from the generic negative top input margin.
3. Global focus-loss issue: browser action popup is dismissed by Chrome on blur.
Toolbar action now opens/refocuses ONE extension-owned compact popup WINDOW at
the original popup/popup.html URL. All form DOM, selected File, password, code,
current step and in-flight work stay in that live window while switching apps.
No password/OTP serialization, no new permissions/privileged message channel.
Worker restart rediscovers exact owned URL, including pending navigation, and
concurrent icon clicks coalesce. Explicit window close still disposes transient
password/file/code; existing pending-email and support-draft recovery are retained.
Do not claim browser restart/manual close keeps an unsent File/password.

Playback implementation unchanged except VERSION. Strict privileged UI sender
URL remains original popup/popup.html, no spoof/query/hash widening. No Android,
Windows, server, Store or customer publication changes. Old upload offscreen
worker still owns the submitted request; no special upload tab introduced.

Local extension tests/build/manifest/security run. Installed Chrome for Testing
regression added to existing extension artifact native step: private disposable
extension with fixture worker/network, real window/focus/restart, registration,
label geometry, code-note typography, promo/support/suggestion and selected File.
No production network or user account/payment sends from fixtures.
Candidate pending native/full CI, independent spool and private owner delivery.
Previous owner0.4.111 remains rollback ZIP. Record exact proofs before delivery.

Native installed fixture correction: source71dcc5d builds/tests/security and actual
media PASS, but the new installed-extension check evaluated its worker before the
ES module finished initializing (fixtureOpen undefined). Add Runtime enable/run
and explicit module-ready polling; production code unchanged. The native script
now triggers the existing extension workflow when edited. This is test readiness,
not a reason to change application timing or suppress errors. Preliminary spool
71dcc5d/build50649513746 is not owner-approved.

Second artifact run50649894794 stopped in the unchanged audio MSE fixture BEFORE
the new workspace test. Generic full CI on source71dcc5d already passed actual
audio, recovery and all589 tests. Run workspace first so its result is independent
of that media fixture. Its driver is now an owned extension page importing the
production helper, avoiding cold worker debug-context availability; fixture worker
only supplies isolated fake auth/network responses. No production code change.

Third artifact run50650261391 reached the installed fixture but timed out in a
Runtime.evaluate call. Generic full CI on that source passed including audio and
all589 tests. Add a precise fixture step to the timeout and disable background
renderer/timer throttling ONLY in the test driver (focus moves away from that
driver as part of the test). No runtime/UI code changes. If the installed native
fixture remains unavailable, do not claim PASS or repair Chrome indefinitely;
report the limitation and use owner Brave acceptance alongside passed generic
CI, native popup checks and window lifecycle unit coverage.
