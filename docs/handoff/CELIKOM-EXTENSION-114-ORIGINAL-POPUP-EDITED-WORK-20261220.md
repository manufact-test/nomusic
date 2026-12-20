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
