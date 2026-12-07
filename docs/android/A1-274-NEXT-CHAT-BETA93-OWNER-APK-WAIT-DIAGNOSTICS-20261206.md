> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# A1-274 — Next-chat handoff: BETA93 private owner APK ready; wait for HONOR 50 diagnostics

Date: 2026-12-06

## 1. Exact checkpoint

Project: **CELIKOM Android A1**  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

APK build source / owner-export trigger commit: `c0f751990a742583dea04552d4e03577b6094ccc`.

BETA93 is built, CI-verified and exported as a **private owner-only draft**. The APK has not been installed on the owner's phone yet. The owner must test it on HONOR 50 and send the fresh complete diagnostic TXT.

## 2. Mandatory reading

1. [This handoff: №274](A1-274-NEXT-CHAT-BETA93-OWNER-APK-WAIT-DIAGNOSTICS-20261206.md).
2. [№273 — BETA92 diagnostic review and BETA93 pre-context event buffer](A1-273-BETA93-PRECONTEXT-DIAGNOSTIC-BUFFER-20261206.md).
3. [№272 — BETA92 wait-for-diagnostics handoff](A1-272-NEXT-CHAT-BETA92-WAIT-FRESH-HONOR50-DIAGNOSTICS-20261206.md).
4. [№271 — BETA92 private owner APK](A1-271-BETA92-PRIVATE-OWNER-APK-READY-HONOR50-WAIT-DIAGNOSTICS-20261206.md).
5. [№270 — exact Timeline period-index fallback](A1-270-BETA92-TIMELINE-PERIOD-UID-INDEX-FALLBACK-20261206.md).
6. [№204 — immutable ONE APK roadmap](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md).
7. `docs/android/NEXT-CHAT.md`.

Treat №273/№274 as the current BETA93 state. №272's wait instruction was followed; the BETA92 TXT arrived and was fully reviewed. Do not repeat BETA92 diagnosis or resume speculative source work.

## 3. BETA93 APK and verified receipt

- [Private draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-80aa47063eb0175c8a39).
- [Direct owner APK](https://github.com/manufact-test/nomusic/releases/download/untagged-80aa47063eb0175c8a39/CELIKOM-A1-BETA93-HOST0-Y2025-HONOR50-20261206.apk).
- Filename: `CELIKOM-A1-BETA93-HOST0-Y2025-HONOR50-20261206.apk`.
- Size: 71,794,668 bytes.
- SHA-256: `3c5f5567c6392b42e69003efe9044fbc855327703c700eae0baf9bdedfe1fdca`.
- Export workflow [#47699539202](https://github.com/manufact-test/nomusic/actions/runs/47699539202): **SUCCESS**.
- Draft release `draft=true`, `published_at=null`; no public release.
- Existing owner signer `PERSISTENT_OWNER_SIGNER`, verified certificate SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Install mode `UPDATE_EXISTING`; fresh-install authorization false.
- The workflow receipt reports `owner_phone_touched=false` and `acoustic_product_proven=false`.

The native CI verdict is `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. **BETA93 is a diagnostic-persistence build, not a proven audio fix.**

## 4. Owner instructions

- Архивное требование отдельного разрешения на тестовую APK отменено. Действуют только обязательные CI, постоянная подпись и приватный DRAFT.

1. Open **«Как в 2010-м»** and set it to 0:00.
2. Start playback from the beginning. Do not seek before the first sound.
3. Listen and note whether the original Yandex sound or CELIKOM alternate is audible.
4. Export the complete TXT regardless of the result and send it.
5. If the alternate is clearly audible, state that separately. No additional Next/Prev/Seek stress test is required yet.

## 5. Required next-chat behavior: WAIT

Until the fresh complete BETA93 HONOR 50 TXT arrives:

- Do not edit source/tests, create commits, trigger CI, build/export another APK or update releases.
- Do not touch #120, HOST0, architecture, existing signer or plan №204.
- Do not create/search for signatures.
- Do not guess what `CURRENT_PERIOD_UID_INDEX` will report.
- Do not ask the owner to repeat the BETA92 test or resend an old TXT.
- Do not send periodic progress reports.

When the TXT arrives, read the entire file first and verify:
- `DIAGNOSTIC_BETA_BUILD=A1_BETA93_2010_OWNER_TIMELINE_PERIOD_INDEX_DIAGNOSTIC_BUFFER_NATIVE_EXO_TRIAL_20261206` (actual event form is documented in №273);
- `DIAGNOSTIC_EXPORT_QUALITY` includes `CONTEXT_BUFFERED`, `CONTEXT_MISSING`, `CONTEXT_PENDING`;
- `CURRENT_PERIOD_UID_INDEX` is `REGISTERED` or `NO_HOOK`;
- same-Timeline UID indices, factory/current PlaybackInfo identity and exact selected Child → Descriptor → Factory → DataSource first-open lineage;
- `DATASOURCE_ARMED`, `AUDIO_OPEN`, positive `AUDIO_READ`, `ALT_OPEN_FAILURE`, `ALT_READ_FAILURE` and current-period read witness.

Do not combine events from different playback requests. Do not infer logical zero from a publisher NONZERO position. Keep `SOURCE_FIRST_BATCH_READ_ONLY=true`; no original/ALT byte mixing or relaxed fail-closed identity guards.

**Current action: owner installs BETA93 and sends the fresh full TXT; next chat reads the documents and waits.**
