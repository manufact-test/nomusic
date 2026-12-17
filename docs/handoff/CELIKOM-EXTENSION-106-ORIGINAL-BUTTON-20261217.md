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
