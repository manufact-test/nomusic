# CELIKOM Android A1 — BETA105 delivered privately; wait for HONOR 50 diagnostic (2026-12-07)

## Read first

1. `docs/android/A1-291-BETA104-FAILURE-BETA105-MODE1-CURRENT-SOURCE-20261207.md`
2. `docs/android/A1-290-BETA103-HONOR50-NOTSTARTED-BETA104-PRESTART-READ-GATE-20261207.md`
3. `docs/android/A1-289-BETA102-HONOR50-ATTACH-NEXT-BETA103-READ-GATE-20261207.md`
4. `docs/android/A1-288-BETA101-HONOR50-EMPTY-SLOT-BETA102-ACTIVE-RENDERER-SOURCE-20261207.md`
5. `docs/android/A1-287-BETA100-HONOR50-OWNER-SLOT-SAME-BETA101-READONLY-20261207.md`
6. `docs/android/A1-285-CONTINUOUS-PRIVATE-APK-EXPORT-NO-REPEATED-PERMISSION-20261207.md`
7. `docs/android/A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`

## Exact repository state

- Repository: `manufact-test/nomusic`
- Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Current HEAD: `afb42a425b23dd8efb4b65ad219b8fcb8c575717`
- BETA105 source-code commit: `c4984c9e27fcc8be9fe941fb0753dd0d6c83583f`
- Export-trigger commit: `afb42a425b23dd8efb4b65ad219b8fcb8c575717`

## BETA105 private owner APK

BETA105 is built and delivered as an unpublished owner-only DRAFT. GitHub Actions [#47847956784](https://github.com/manufact-test/nomusic/actions/runs/47847956784), attempt 1, COMPLETED SUCCESS.

- [Download BETA105 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-aeb6380c31087a2f89a2/CELIKOM-A1-BETA105-HOST0-Y2025-HONOR50-20261207.apk)
- [Open private DRAFT release](https://github.com/manufact-test/nomusic/releases/tag/untagged-aeb6380c31087a2f89a2) — release ID `472472583`, `draft=true`, unpublished.
- SHA-256: `068f14413617055daa4e01b69c466fa52c50e844d5ef9b8a84f3164ce73190ff`
- Size: 71,811,052 bytes.
- Installation: **UPDATE_EXISTING over BETA104**. Do not uninstall, clear app data, or change the persistent owner signer.

CI evidence: JVM descriptor-lifetime/fail-closed checks PASS; own diagnostic module Gradle build PASS; fresh native Android 13 ARM64/ARMv7 guest boot and publisher-first/clone-second 75s run PASS; persistent owner signer verified; one APK achieved; 16 publisher source splits verified. Exact native verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. Build provenance explicitly sets `acoustic_replacement_proven=false`. This is a diagnostic build, **not an audio fix**.

## Why BETA105 exists

BETA104 still did not produce audible replacement on HONOR 50. Its diagnostic showed 29,379 positive ALT reads, empty owner streams during those reads, a later NEXT_SOURCE attach, but only NOT_STARTED exact NEXT_SOURCE callbacks (state 1 / pre-start -3); no STARTED non-EOS proof. `S08_RENDERER=MISSING`; `SOURCE_FIRST=NOT_CONNECTED`.

BETA105 makes two bounded read-only changes:
- Keeps the exact first-open descriptor pinned for the pending/committed DataSource lifetime, releasing it only on that exact source's close/failure or descriptor rebind.
- Retains bounded weak identity history for original MODE1 return objects, including non-Of6, and compares the active current-period Source against those returns by object identity at the existing strict current PeriodID / SLOT_B renderer read. It emits only finite relation enums.

No new hooks, no source routing/admission changes, no codec changes, no PCM/AudioTrack path. Preserve Y2025 #120/HOST0, штатный Яндекс-плеер, existing guards and `SOURCE_FIRST_BATCH_READ_ONLY=true`.

## What to do now — WAIT

**Do not change anything until the owner sends the new BETA105 HONOR 50 diagnostic TXT.**

No code edits, no BETA106, no builds, no commits, no documentation changes, no architecture redesign. Do not ask for another formal permission for a private diagnostic APK. Do not publish the DRAFT or make any public release.

When the TXT arrives:
1. Read the complete file privately; never commit/upload it to GitHub.
2. Analyze `B105_*` together with `B104_*`, `B103_*`, `B102_*`, `B101_*`, `B100_*`, `B99_*`, `S08_RENDERER` and `SOURCE_FIRST`.
3. Inspect the MODE1 identity relation buckets and exact descriptor-lifetime evidence alongside the owner's listening result (original vs ALT).
4. Only then choose the next narrow step. Preserve the existing architecture and guards; do not infer audible replacement from CI/native counters.

No Windows, `main`, backend, or public-release work. Continue directly from this checkpoint; do not restart the project.


> **CURRENT STATUS — 2026-12-07 / BETA107:** BETA106 HONOR50 diagnostic was received and analyzed. It showed `EXACT_SUCCESSFUL_SETTER_ALBUM` before the original Child returned, then `CHILD_MEDIAITEM_IDENTITY_MISSING` at Mode0 birth; live Renderer still did not prove the alternate source. BETA107 is a narrow read-only fix: exact child identity lookup now searches all currently-active nested coroutine resume frames, while requiring a valid top frame, exact same source, and one unique tuple. Duplicate or cross-source identities remain rejected. New JVM regressions cover unique outer-frame lookup and duplicate active captures. BETA107 CI/private owner APK export is pending; do not treat source read or DataSource open as audible replacement proof. Keep #120/HOST0 and the approved roadmap unchanged.
