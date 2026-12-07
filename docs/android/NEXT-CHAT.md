# CELIKOM Android A1 — current next-chat handoff

## IMMEDIATE STATUS

**The user has ALREADY authorized the owner-only BETA94 APK export, and it has ALREADY been triggered. Do not ask again and do not trigger a duplicate.**

- Repo: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- BETA94 tested source commit: `9f60bf8ac45072d11f3dc2df8bcebe535d88d25f`
- BETA94 export trigger commit: `2b878ce2668c86b004a1c2b055cc7064f1e2251f`
- Active GitHub Actions run at handoff: [#47769448019](https://github.com/manufact-test/nomusic/actions/runs/47769448019)
- Snapshot: JVM PASS; native ARM13 in progress; packaging/draft delivery not yet verified.
- Current branch HEAD is a documentation-only descendant of the export trigger. Fetch HEAD live before making further changes.
- Expected private asset: `CELIKOM-A1-BETA94-HOST0-Y2025-HONOR50-20261207.apk`
- **First next action: check the CURRENT state of run #47769448019 and of the private DRAFT release.** It may already be finished.

## Mandatory reading

1. `docs/android/A1-277-BETA94-OWNER-EXPORT-RUN-HANDOFF-20261207.md` **(latest, operational handoff)**
2. `docs/android/A1-276-BETA93-DIAGNOSTIC-REVIEW-BETA94-FIRST-OPEN-CORRELATION-20261207.md`
3. `docs/android/A1-275-NEXT-CHAT-BETA93-WAIT-FRESH-HONOR50-DIAGNOSTICS-20261207.md` (history only)
4. `docs/android/A1-273-BETA93-PRECONTEXT-DIAGNOSTIC-BUFFER-20261206.md`
5. `docs/android/A1-270-BETA92-TIMELINE-PERIOD-UID-INDEX-FALLBACK-20261206.md`
6. `docs/android/A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`
7. `docs/android/A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md`
8. `android/native-yandex-hooklab/device-host0-trial/README-RU.txt`

## What to do next

- **SUCCESS:** Verify the actual BETA94 release is `draft=true`, unpublished, and has exactly APK + README + provenance + checksums. Confirm existing owner signer and no fresh install. Provide the *real* draft-release link and simple test instructions to the owner. Then **wait for NEW BETA94 HONOR 50 diagnostic TXT**.
- **RUNNING:** Continue with this same run; do not retrigger.
- **FAILED:** Inspect exact logs and fix the blocker narrowly; rerun gates only as justified. Never bypass owner signing, native ARM13, publisher-first 75s, or draft-only restrictions.

## BETA93 evidence / BETA94 purpose

BETA93 target SESSION_1 had S01 and S03–S06 same selection, but S02, S07, S08 MISSING. Descriptor constructor Track/Album unresolved, constructor wrapper DIFFERENT_REF, exact nested Factory birth observed but no nested open confirmed. BETA94 adds read-only correlation of the FIRST DataSource open attempt to that exact target source-batch, with identity joins and precise veto reasons. It does NOT prove audible ALT.

Do not mix global counters and separate playback requests with target-session facts. Inspect `AUDIO_CHROMA120_MODE0_FIRST_OPEN_SOURCE_BATCH_LINK` and `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_*` in the fresh BETA94 TXT. Original/ALT read events must be verified for the target session.

## Unchanged constraints

Preserve approved #120/HOST0 architecture, A1-204 roadmap, current owner signer, `SOURCE_FIRST_BATCH_READ_ONLY=true`, publisher-first and fail-closed source identity, logical zero, no original/ALT mixing, no bypass of checks, no public release. CI passing ≠ real audio substitution.

After private APK delivery, owner updates over BETA93 on HONOR 50 (NO uninstall/data clear), plays `Как в 2010-м` from 0:00 without seeking, listens 20–30 seconds and exports TXT. Do not ask to resend BETA92/BETA93 logs.
