# CELIKOM Android A1 — next chat handoff

## Current checkpoint

- Repository: `manufact-test/nomusic`
- Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- BETA94 code checkpoint with full source/native CI success: `9f60bf8ac45072d11f3dc2df8bcebe535d88d25f`
- Current branch HEAD is a docs-only descendant of the tested code checkpoint; fetch the branch head before starting. No source changes were made after `9f60bf8ac45072d11f3dc2df8bcebe535d88d25f`.
- BETA93 HONOR 50 diagnostic has been received and analyzed. Do not wait for another BETA93 diagnostic.
- BETA94 adds read-only correlation of the exact first DataSource open attempt to the target source-batch frame.
- Full BETA94 CI passed, but the verdict is `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. No actual same-runtime audio substitution has been proven.
- No BETA94 owner APK has been exported. The owner-only export gate was skipped; no public release was created.

## Mandatory reading

1. `docs/android/A1-276-BETA93-DIAGNOSTIC-REVIEW-BETA94-FIRST-OPEN-CORRELATION-20261207.md`
2. `docs/android/A1-275-NEXT-CHAT-BETA93-WAIT-FRESH-HONOR50-DIAGNOSTICS-20261207.md` — historical pre-diagnostic freeze; superseded by #276
3. `docs/android/A1-273-BETA93-PRECONTEXT-DIAGNOSTIC-BUFFER-20261206.md`
4. `docs/android/A1-270-BETA92-TIMELINE-PERIOD-UID-INDEX-FALLBACK-20261206.md`
5. `docs/android/A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`
6. `docs/android/A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md`
7. `android/native-yandex-hooklab/device-host0-trial/README-RU.txt`

## What BETA93 proved

In target session `SESSION_1`, S01 and S03–S06 were SAME_SELECTION; S02, S07, and S08 remained MISSING. The selected Child/Factory descriptor references agreed, but Descriptor constructor Track/Album proof was UNRESOLVED and its Wrapper reference was DIFFERENT_REF. Nested Factory birth was exact, but nested Factory open and first-open source evidence were missing.

Do not attribute global first-open counters or global live-period rejection counts to SESSION_1.

## What BETA94 changed

- Captures the first-open attempt only against an exact successful owner-target source frame.
- Records DataSource, Descriptor, outer/nested Factory reference relationships, setter generation, current-frame status, gate reasons, and original open outcome.
- Preserves the detailed `MODE0_PREOPEN_CHAIN_*` rejection reason.
- Does not promote S02/S07, change audio routing, enable ALT, alter readData/offsets, or weaken guards.
- Keeps `SOURCE_FIRST_BATCH_READ_ONLY=true`.

## Next action

The code and CI checkpoint are ready for the next owner diagnostic, but the private BETA94 APK has **not** been exported. Obtain explicit owner-only approval before triggering the `[export-beta-audio]` opt-in. Keep the release unpublished and owner-only.

After approval and export:
1. Install over existing BETA93 on HONOR 50 using UPDATE_EXISTING; never fresh-install.
2. Play the target track from 0:00 and do not seek.
3. Export the diagnostic and inspect `AUDIO_CHROMASYNC_MODE0_FIRST_OPEN_SOURCE_BATCH_LINK` and `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_*`.
4. Only then decide the next source-chain fix.

## Frozen constraints

- Direct continuation only; do not restart the project or redesign architecture.
- Preserve the approved #120 / HOST0 architecture and #204 roadmap.
- Keep publisher-first behavior and all fail-closed identity checks.
- Never infer target-session evidence from global aggregates.
- Do not enable alternate source routing or modify original DataSource/readData/byte offsets without exact source proof.
- CI success is not acoustic proof. Do not call CELIKOM replacement working until the actual owner-device playback and diagnostic prove it.
- Do not publish a public release or Chrome Web Store listing without separate approval.
