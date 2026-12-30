## Private owner0.4.114 delivered — 20 December2026

ZIP: https://celikom.com/downloads/extension/celikom-extension-0.4.114.zip
Final sourceebc5e9b8eccb398b17c86509db99ce800b80e950.
Build50671704725 attempt1;2522696bytes.
SHA256ee38634a2bee1319e8832025aa20490fb4c57e66a70cd0a7e72de567e8b8fa48.
Independent trusted spool verification50671798499 / job156357302773 PASS.
Pinned owner approval7820921fba4d23df70e9549aa40a81645da9547c.
Delivery50671996820 / job156357918929 PASS: exact trusted receipt, authorized
versioned/latest HTTPS200 exact size/hash; independent Work anonymous request401.
Private owner only; public_stable unchanged; no Store/customer release.
BOTH0.4.112 standalone window and0.4.113 side panel are REJECTED. Use original
toolbar dropdown. Rollback reference0.4.111 has original popup but no draft recovery.

588 tests PASS, including recreated-auth-controller draft recovery, no implicit
registration, empty section no draft, session expiry/unavailable storage, original
manifest. Build/manifest/security/lint PASS. Full final CI50671704822 /
job156357005732 SUCCESS: actual Chrome popup scrolling, no ResizeObserver errors,
decoded audio/gain/transitions, upload recovery/Stop/Original and PHP/MySQL checks.
Earlier same-product CI50671516898 / job156356425746 also SUCCESS.

Installed extension driver from112/113 was replaced with a disposable real-DOM
lifecycle regression plus synthetic session adapter. Native lifecycle check in
50671704725 FAILED BEFORE exercising forms: CDP Runtime.evaluate timeout at first
login-screen read. Earlier50671422977/50671516965 likewise driver timeouts. Do NOT
claim native lifecycle/File recovery acceptance, or all build checks passed.
No more virtual Chrome repair. Owner Brave acceptance remains: ordinary dropdown,
type registration/password/referral or promo, leave to copy, reopen same step/data;
repeat with selected upload File and support text. Empty opens need not return.
Normal native DOM/media regressions above passed; lifecycle driver remains a gap.

Server auth/mail untouched, Proton case5624374 parked. Android/Windows untouched.
Universal signed-in Start message retained. New UI data in storage.session stays
extension-private/in-memory, not local/sync/reports; auth completion/logout clears
secrets, browser restart/12h expires. Unsubmitted File is a separate one-slot
IndexedDB draft referenced by session ID; same-track checks and duration rerun.
Submitted offscreen upload remains unchanged and owns its request. Track change,
new upload reset and successful handoff discard stale file selection; completed
promo/support snapshots are updated to avoid resurrecting already sent text.

# Extension0.4.114 — original popup, edited work recovery

Owner rejected BOTH detached OS window0.4.112 and browser side panel0.4.113.
Restore action.default_popup=popup/popup.html, remove sidePanel permission/config
and all action window-opening helper code. Original dropdown under toolbar C.
Never bring either rejected presentation back as a way to retain form state.

Owner clarified empty opened sections need NOT return. Preserve deliberately
edited data/work, not every empty disclosure. Popup blur still closes the native
browser popup; reopening reconstructs the edited workflow in the same original UI.

Auth draft stores screen/email/password/referral/code/pending resend context in
chrome.storage.session (memory-only, default trusted extension contexts), never
local/sync/diagnostics/server. Explicit login/verification success clears secrets;
logout clears drafts, reset-password success clears transient credentials. Draft
expires12h or on browser/extension restart. Reopen never resubmits registration,
verification, recovery, promo, suggestion or upload. Live edits outrank delayed
startup responses. Existing generic pending-email recovery remains fallback.

Promo/support typed fields, relevant disclosures and scroll return after document
recreation. Selected unsubmitted File is bounded30MiB and stored separately in
private IndexedDB with session ID reference,30min expiry, one replaceable slot.
Browser-session restart has no matching session reference and next popup clears
it. It never shares/mutates offscreen submitted-upload spool. Restore only for the
same current track, rerun duration checks; preserve explicit rights for same file,
never grant them implicitly. Actual submit still rechecks track/presence/session.
Empty opens alone create no draft. Successful handoff discards unsent selection.
File/schema APIs failing cannot prevent normal original popup operation.

Universal signed-in message and neutral Start wording from0.4.113 retained;
typography/invitation-label fixes from0.4.112 retained. Audio code unchanged except
VERSION; no server mail/auth, Android, Windows or customer/Store changes.

Native regression uses the real built DOM, destroys/recreates its document and
models chrome.storage.session with a disposable synthetic session adapter. Checks
registration/password/referral/code, promo/support and File rehydration, zero
implicit submissions, and no empty-section restoration. This is DOM lifecycle
coverage, not a claim that the headless driver clicked an installed action popup.
Final validation/delivery receipts follow after execution.
