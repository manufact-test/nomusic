> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# A1-272 — Next-chat handoff: BETA92 owner trial; WAIT for fresh HONOR 50 diagnostics

Date: 2026-12-06

## 1. Exact checkpoint

Project: **CELIKOM Android A1**  
Repository: `manufact-test/nomusic`  
Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

Branch HEAD when this handoff was written: `9bd554165ed9e32cf1fafbd67fa13b286398770c`.

Important distinction:
- **APK source/provenance commit:** `c7fb1b66d5e6a4a830eba2acf3cf78b247e44fad`.
- **Current branch HEAD:** `9bd55416...`, which includes the documentation handoff updates after the APK was built. Do not imply the APK was built from the later docs-only HEAD.

BETA92 is built, CI-verified, and available as a private owner-only draft. The owner is expected to perform/complete the HONOR 50 check and send a fresh complete diagnostic TXT. **The next chat must now familiarize itself with the documents and WAIT.** Do not continue coding or launch experiments before the new TXT arrives.

## 2. Verified BETA92 build receipt

- Full source/native acceptance run [#47687269084](https://github.com/manufact-test/nomusic/actions/runs/47687269084): **SUCCESS**.
- Private owner export run [#47691089009](https://github.com/manufact-test/nomusic/actions/runs/47691089009): **SUCCESS**.
- JVM and native Android 13 ARM64/ARMv7 publisher-first checks passed.
- Existing signer provenance: `PERSISTENT_OWNER_SIGNER`; `owner_apk_signer_verified=true`.
- Install mode: `UPDATE_EXISTING`; fresh-install authorization remained false.
- Owner certificate SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- APK: `CELIKOM-A1-BETA92-HOST0-Y2025-HONOR50-20261206.apk`, 71,794,668 bytes.
- APK SHA-256: `3c7fe7c57afcd1945a103ed40dc0c6c857e9668de583fd2c0e73e27189fd0bf6`.
- [Private draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-3a02a9d515b0b9625b34).
- [Direct owner APK download](https://github.com/manufact-test/nomusic/releases/download/untagged-3a02a9d515b0b9625b34/CELIKOM-A1-BETA92-HOST0-Y2025-20261206.apk).
- Draft only: `draft=true`, `published_at=null`. No public release.
- The CI native gate is explicitly `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; the native trial reports `audio_or_account_tested=false`. **None of this proves audible ALT replacement.**

Full provenance, release assets, technical rationale and original owner-phone instructions are recorded in [№271](A1-271-BETA92-PRIVATE-OWNER-APK-READY-HONOR50-WAIT-DIAGNOSTICS-20261206.md).

## 3. Mandatory reading before doing anything

Read these documents from the current working branch, not from assumptions or stale chat summaries:

1. This handoff: [№272](A1-272-NEXT-CHAT-BETA92-WAIT-FRESH-HONOR50-DIAGNOSTICS-20261206.md).
2. [№271 — BETA92 private owner APK and HONOR 50 diagnostic handoff](A1-271-BETA92-PRIVATE-OWNER-APK-READY-HONOR50-WAIT-DIAGNOSTICS-20261206.md).
3. [№270 — BETA92 exact Timeline period-index fallback](A1-270-BETA92-TIMELINE-PERIOD-UID-INDEX-FALLBACK-20261206.md).
4. [№267 — BETA90 continuation handoff](A1-267-NEXT-CHAT-BETA90-CONTINUE-20261206.md).
5. [№266 — BETA90 exact Child/Factory/source chain](A1-266-BETA90-EXACT-CHILD-FACTORY-SOURCE-CHAIN-20261206.md).
6. [№265 — BETA89 real HONOR 50 failure and first-open evidence](A1-265-BETA89-HONOR50-REAL-FAIL-CURRENT-SOURCE-FIRSTOPEN-20261206.md).
7. [№204 — immutable ONE APK roadmap](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md).
8. [№255 — pre-ALT owner trial checklist](A1-255-PRE-ALT-OWNER-TRIAL-CHECKLIST-EXISTING-SOURCE-20261206.md).
9. [№248 — completed bounded competitor identity-bridge checkpoint](A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md).
10. `docs/android/NEXT-CHAT.md` — current accumulated project history and handoffs.

Treat №271/№270/№272 as the latest BETA92 state. Older documents are evidence/history and must not override later verified state. №248 is closed; do not restart competitor research.

## 4. Required behavior now: WAIT

Until the owner sends the new BETA92 HONOR 50 diagnostic TXT:

- Do not edit source code or tests.
- Do not create commits, trigger CI, build/export another APK, or create/update releases.
- Do not touch the existing signer, #120, HOST0, architecture or the approved plan.
- Do not invent a next fix, launch a speculative experiment, or start a new diagnostic campaign.
- Do not ask the owner to repeat already completed setup or send an older diagnostic.
- Do not send periodic progress reports. The owner explicitly asked the next chat to get acquainted with the state and wait.

The expected input is the **complete fresh** `CELIKOM-A1-Diagnostics-*.txt` exported from the BETA92 test on HONOR 50, whether the alternate sound worked or failed. When it arrives, read the entire file first; do not act on a partial excerpt or filename alone.

## 5. What to do only AFTER the new TXT arrives

1. Read the complete diagnostic and identify its exact build marker/session. Expected BETA92 trial marker: `A1_BETA92_2010_OWNER_TIMELINE_PERIOD_INDEX_STRUCTURAL_NATIVE_EXO_TRIAL_20261206`. Verify the marker actually present; do not assume.
2. Correlate all relevant events to the **same current first-open** and current selected track/period. Do not combine rolling-log events from another request/session.
3. Inspect at minimum:
   - `CURRENT_PERIOD_UID_INDEX` and the real same-Timeline index evidence;
   - `AUDIO_CHROMA120_MODE0_FACTORY_PLAYER_CURRENT`;
   - `AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN`;
   - exact Child → Descriptor → Factory → DataSource identity and current first-open correlation;
   - `DATASOURCE_ARMED`, `AUDIO_OPEN`, positive `AUDIO_READ`;
   - `ALT_OPEN_FAILURE`, `ALT_READ_FAILURE`;
   - current-period renderer/read witness and any fail-closed rejection reason.
4. Distinguish hook registration, publisher/native launch, generic decoder tests and a real ALT open/read in the active Yandex renderer. Only the last, together with the owner's hearing the CELIKOM alternate, can establish replacement.
5. If the diagnostic still shows failure, isolate the exact failed gate from that evidence and then decide the next bounded action. If evidence is insufficient, say exactly what is missing; do not guess.
6. Do not accept NONZERO original position as logical media-time zero unless real publisher source/period metadata proves that relationship. Never fit/guess an offset for the alternate MP3.
7. Do not mix ORIGINAL and ALT bytes in one DataSource. Do not disable `SOURCE_FIRST_BATCH_READ_ONLY` or weaken Child/Descriptor/Factory/Period/owner/track/Album/edition/source identity guards to make an experiment pass.

## 6. Frozen project constraints

- Plan №204 is immutable.
- #120 and HOST0 remain unchanged.
- Existing owner signer only; do not search for or create new signatures.
- Keep `SOURCE_FIRST_BATCH_READ_ONLY=true`.
- No architecture rewrite, second player, global PCM rewrite or original/ALT source mixing.
- Do not claim audio replacement without actual ALT open/read in the active player and owner acoustic confirmation.
- Competitor work №248 is already complete; do not redo it.

**Current action: read the documents, acknowledge the checkpoint, then wait silently for the owner's fresh BETA92 HONOR 50 TXT.**
