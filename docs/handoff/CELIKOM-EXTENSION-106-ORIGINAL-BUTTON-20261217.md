# Extension 0.4.106 — Original button only for an active replacement

17 December 2026. Owner authorized this small UI/control correction after the
positive 0.4.105 listening checkpoint. The accepted 0.4.105 audio behavior is
preserved. No Android/Windows/server/auth/customer/Store changes.

## Problem and correction

When no replacement existed, the popup still sent Restore Original. The content
controller unconditionally set manualBypass and emitted manual_original. Popup
then changed Start to Retry even though original was already playing.

- Restore button starts disabled in HTML, and is enabled only for enabled,
  unsuspended REPLACEMENT_ACTIVE without existing manual bypass. This includes
  an intentionally paused active replacement; ordinary original, preparation,
  Stop/error/restoring states do not expose this action.
- Popup click rechecks current displayed eligibility, serializes duplicate clicks
  and refreshes actual status instead of always announcing original restored.
- The content command handler independently checks the live active operation.
  A stale/inapplicable command responds restored=false, without changing bypass,
  playback, lastEvent or analytics. An actual restore keeps the existing behavior.
- No replacement-controller, replacement-player, sync-engine, MAIN bridge,
  buffering, timing, seek or authorization code changes. Core version is bumped
  only to match the package/manifest version. Existing worker intent-generation
  ordering remains, so a delayed Start cannot override a later user action.

## Validation / delivery

570 extension tests pass; build, manifest and security pass locally. Both
packaged control regressions fail on 0.4.105 and pass here: unavailable original
is a no-op, active replacement restores once and a stale duplicate is ignored.
UI eligibility matrix also passes; existing paused-active restore is preserved.
Private release checks and exact source/HTTPS receipt follow below. Owner real
button verification remains pending; no new audio listening claim is implied.

## Verified private owner delivery

- Exact source `e3e05c8105a637d2df0e0bb03544b4ec49ce19da`.
- Floki build `50048286493`, job `154287859259`: SUCCESS; 570 tests,
  build/manifest/security, checksum/origin/private spool and actual Chromium
  decoded-media regression passed. No Chrome/runner repair was made.
- Both packaged regressions fail on 0.4.105 and pass here.
- Independent trusted private-spool verification `50048548858`, job
  `154288751555`: SUCCESS before owner approval.
- Owner-channel approval `80db13a1208d98f8d4cc5db7edc93e7819457388`.
- Trusted delivery `50048818530`, job `154289650452`: SUCCESS.
  Receipt `owner-only / https_verified=true`; versioned/latest anonymous 401
  and authorized 200 downloads verified with full bytes/SHA256. Independent
  Work request also observed versioned anonymous 401.
- Receipt time: 17 December 2026 12:06:24 UTC / 15:06:24 Moscow.
- ZIP 2,517,011 bytes; SHA256
  `74d0c589abdea1317a527f35f05c76bb8321bde5cfbe6ce0046112a37d6c7bba`.
- Owner download:
  https://celikom.com/downloads/extension/celikom-extension-0.4.106.zip
- Private owner candidate only; `public_stable` remains null. No customer/Store
  submission. Actual owner button verification remains pending.
- Replace files in the existing unpacked-extension folder, reload extension
  and Yandex tab once; preserve the installation/local session.
