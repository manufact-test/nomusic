# A1-277 — BETA94 private owner APK export: running CI, next-chat takeover
Date: 2026-12-07

## Status at handoff

The owner explicitly approved **one** BETA94 owner-only export ("делай") after A1-276. This approval has **already been exercised**; do not request it again and do not trigger duplicate exports.

- Repo: `manufact-test/nomusic`
- Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Tested BETA94 source checkpoint: `9f60bf8ac45072d11f3dc2df8bcebe535d88d25f`
- Export-trigger commit: `2b878ce2668c86b004a1c2b055cc7064f1e2251f`
- Commit message: `A1 BETA94: owner-approved private DRAFT diagnostic APK export [export-beta-audio]`
- Current run: [Actions #47769448019](https://github.com/manufact-test/nomusic/actions/runs/47769448019)
- Export mode: push opt-in via `[export-beta-audio]` on the existing branch, not `workflow_dispatch` and **not** fresh install.
- Expected output: `CELIKOM-A1-BETA94-HOST0-Y2025-HONOR50-20261207.apk`
- Required release format: unpublished **DRAFT**, owner-only; no public publishing, no new signer.

**Last verified Actions state at this handoff:** `in_progress`; `jvm-issuer-proxy-contract` **completed/success**; `actual-2025-own-lspatch2-disposable-native-arm13` **in_progress**. At the last checked instant its running step was `Generate exact owned 2025 MediaDataSource read-only targets; private CI only`. The two final steps, `Package Russian owner-phone test instructions` and `Deliver accepted owner-phone APK as unpublished owner-only draft release`, were **pending**. No BETA94 draft release or downloadable BETA94 APK had been verified then.

This is a time-specific snapshot. The workflow can finish between chats. **FIRST ACTION in the next chat: refresh the same run and release state.** Do not presume it remained pending.

## Immediate next-chat instructions

1. Query [Actions #47769448019](https://github.com/manufact-test/nomusic/actions/runs/47769448019), its two jobs, and final export steps. Check its `conclusion`, not only `status`.
2. If the run is **success**, inspect the repository's most recent GitHub **draft** releases and find the BETA94 release with run `47769448019`. Verify `draft=true`, `published_at=null`, the BETA94 APK and exactly the expected accompanying files `README-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`. Verify signer/provenance checks from the Actions log and metadata, not assumptions. Link the actual release; do not invent URLs. Then hand the owner the installation/diagnostic procedure below.
3. If the run is **in_progress/queued**, continue monitoring this exact run. Do **not** push another `[export-beta-audio]` commit or start duplicate CI/export.
4. If the run **fails or is cancelled**, read the exact failing job and log step, fix the narrow failure if needed, re-run the appropriate gated workflow or failed jobs according to actual state, without changing architecture, disabling gates or bypassing signature checks. Do not claim APK is ready until a new full PASS and a verified DRAFT exist.
5. After a successful release, owner installs **UPDATE_EXISTING over BETA93 on HONOR 50**, without uninstalling or clearing data, opens CELIKOM, starts the target song `Как в 2010-м` exactly from 0:00 with no seek, listens for the first 20–30 seconds, and exports a new TXT. Await this new **BETA94** TXT for any further source-chain decision. No need to ask for BETA92/BETA93 diagnostic again.

## Expected BETA94 markers

- `DIAGNOSTIC_BETA_BUILD=A1_BETA94_2010_OWNER_TIMELINE_PERIOD_INDEX_FIRST_OPEN_ATTEMPT_CORRELATED_NATIVE_EXO_TRIAL_20261207`
- `DIAGNOSTIC_BUILD=NAV_V94_Y2025_ONE_OWNER_2010_TIMELINE_PERIOD_INDEX_FIRST_OPEN_ATTEMPT_CORRELATED`
- `AUDIO_CHROMA120_MODE0_FIRST_OPEN_SOURCE_BATCH_LINK`
- `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_*` (including DataSource/Descriptor/outer+nested Factory refs, setter epoch, current frame, exact gate reasons, original open outcome)
- `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ` and failures as actually present.

**Never merge events across separate playback requests or label global aggregates as target SESSION_1 proof.**

## Engineering constraints

A1-276 documents the BETA93 diagnostic and BETA94 read-only patch. BETA94 captures the exact first-open attempt; it does **not** claim acoustic replacement. At the source/native checkpoint [Actions #47709023633](https://github.com/manufact-test/nomusic/actions/runs/47709023633), the verdict was `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. The phone has not yet proved ALT audio.

Preserve #120/HOST0, roadmap A1-204, same existing signer, `SOURCE_FIRST_BATCH_READ_ONLY=true`, exact Track/Album/edition/Child/Descriptor/Factory/Period/Source identity, publisher-first original playback, zero-offset first open, no original/ALT-byte mixing, no fallback after ALT commit, and fail-closed behavior. Do not create a new APK, release, code experiment, or public publication unless the actual current run fails and a narrowly justified repair is needed. Never ship via public release or Chrome Web Store without separate permission.

## Required reading

1. This A1-277.
2. `docs/android/A1-276-BETA93-DIAGNOSTIC-REVIEW-BETA94-FIRST-OPEN-CORRELATION-20261207.md`
3. `docs/android/A1-275-NEXT-CHAT-BETA93-WAIT-FRESH-HONOR50-DIAGNOSTICS-20261207.md` (historical)
4. `docs/android/A1-273-BETA93-PRECONTEXT-DIAGNOSTIC-BUFFER-20261206.md`
5. `docs/android/A1-270-BETA92-TIMELINE-PERIOD-UID-INDEX-FALLBACK-20261206.md`
6. `docs/android/A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`
7. `docs/android/NEXT-CHAT.md`
8. `android/native-yandex-hooklab/device-host0-trial/README-RU.txt`.
