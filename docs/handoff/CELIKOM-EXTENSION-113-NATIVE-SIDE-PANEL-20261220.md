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
