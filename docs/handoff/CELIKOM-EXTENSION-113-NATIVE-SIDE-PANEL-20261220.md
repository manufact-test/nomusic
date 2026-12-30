## Private owner delivery completed — 20 December 2026

https://celikom.com/downloads/extension/celikom-extension-0.4.113.zip
Source6de86c8936beb04b46dd79d4c831534a393b4210, build50669702771 attempt1.
2519785 bytes; SHA25693f4d78911ad4de07cae74700072b8a255409a1c3e9870f92adb8c32e0a0caa2.
Independent trusted spool verification50669814614 / job156351117617 PASS.
Owner approval51df46857840ae053aca39890c7cd0d843e917fc.
Delivery50670102170 / job156351968615 PASS: exact receipt, authorized versioned
and latest HTTPS200 with full size/hash; independent Work anonymous request401.
Private owner channel only; public_stable unchanged, no Store/customer release.
0.4.112 detached-window approach was REJECTED by owner; do not restore it.
Fallback private rollback0.4.111 uses the older toolbar popup, without persistent
focus retention; rollback must be explicitly reviewed rather than silently reverting.

588 extension tests/build/manifest/security/lint PASS. Full CI50669702806 /
job156350734663 PASS including actual Chrome layout/no ResizeObserver loop,
decoded media/gain/transitions, upload recovery/Stop/Original and PHP/MySQL checks.
Native installed fixture50669702771 logged browser side panel opened, then
Runtime.evaluate timed out reading the login screen. Fixture DID NOT PASS;
remaining live Brave acceptance: C opens browser sidebar, not detached OS window;
fill form/select file, switch away to copy, return with same live form/data/file.
No further virtual browser repair in this task. Do not claim all native checks passed.

Only added API permission is sidePanel; same host scopes and exact trusted UI URL.
Toolbar opens global panel for clicked browser window synchronously on user gesture.
No windows.create/tabs.create in application helper. Browser controls sidebar placement.
Close an existing0.4.112 detached window once after updating. Manual panel close or
browser restart may dispose passwords/codes/unsent File; no secret persistence.
Green signed-in note and trial-not-started label now use neutral Start wording,
without a promise about trial eligibility. Real server access/trial rules unchanged.
No server auth/mail, Android or Windows edits. Proton case5624374 still parked.

# Extension 0.4.113 — native browser side panel

Owner rejected detached OS window in0.4.112. Replace it with browser-owned side
panel. The toolbar calls sidePanel.open synchronously in its user gesture and
passes the clicked tab windowId. No OS windows/tabs are created or focused.
Manifest adds sidePanel permission and side_panel.default_path=popup/popup.html;
minimum Chrome120 retained. Exact trusted privileged UI URL and host scopes stay
unchanged. No permission for broad tabs. Open global panel remains live across
focus/tab changes; manual close/browser restart can dispose transient secrets/File.
Do not promise manual-close recovery of passwords, codes or unsent files.

Signed-in green message is now universal: Аккаунт подключён. Нажмите «Старт»,
чтобы начать пользоваться CELIKOM. No trial promise. The not-started access label
also uses neutral Start wording; server entitlements/trial activation unchanged.
Typography/referral label correction from0.4.112 preserved. Playback unchanged
except version. Server mail/auth, Android, Windows, Store/customer release untouched.

Local tests, manifest, security/lint/build and installed browser fixture will be
recorded below after execution. Owner delivery uses existing immutable private
celikom.com release path. Do not approve a different-source artifact implicitly.
