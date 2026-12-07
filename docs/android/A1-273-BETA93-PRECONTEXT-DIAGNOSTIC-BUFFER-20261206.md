> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# A1-273 — BETA92 diagnostic review and BETA93 pre-context event buffer

Date: 2026-12-06

Status: **BETA93 source fix committed, JVM/native acceptance passed, private owner-only APK exported and verified. Owner handset test is still pending.** This is a diagnostic-persistence correction, not an audio replacement fix.

## 1. BETA92 owner diagnostic

Input: `CELIKOM-A1-Diagnostics-1796587499268.txt`, exported from HONOR 50 on BETA92 (2,033 lines).

The decisive diagnostic gap:
- `DIAGNOSTIC_EXPORT_QUALITY` reported `CONTEXT_MISSING_111`.
- The expected `AUDIO_NATIVE_RENDERER_HOOK / CURRENT_PERIOD_UID_INDEX` event was absent from the exported TXT.
- The source emitted that marker while installing the exact 2025 renderer observer from the `Application.attach` hook. At that time, the process-local diagnostic context had not yet been set.
- `diagnosticContext` was set later in `prepareOwnerDiagnostics` / `preparePassportDiagnostics`, reached from `Instrumentation.callApplicationOnCreate`.
- `emit()` still wrote the event to logcat, but `appendLocalDiagnosticEvent()` discarded it when context was null and incremented the missing counter.

Therefore the BETA92 TXT could not distinguish a missing Timeline method from a real same-Timeline index mismatch. The missing marker was a diagnostics ordering defect, not proof that the Timeline fallback itself had or had not resolved.

Other BETA92 evidence remains negative for actual replacement:
- `MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT` was observed.
- First-open rejection events included `MODE0_FIRST_OPEN_NO_EXACT_PREPREPARE_DATASOURCE` and `MODE0_FIRST_OPEN_CURRENT_CHILD_OR_EPOCH_NOT_ATTESTED` in separate observations. Do not merge these into one presumed request.
- A later observation recorded `MODE0_CHILD_FACTORY_EXACT_DESCRIPTOR_NESTED_SOURCE_CHAIN`, but that alone did not attest the current selected child/period at first open.
- The recorded publisher position was `100000 µs`, not logical zero. No offset inference is allowed.
- `DATASOURCE_ARMED`, `AUDIO_OPEN` and positive `AUDIO_READ` were absent; `LIVE_PERIOD_NO_READ_WITNESS` remained frequent.
- No actual ALT open/read or owner acoustic confirmation was established.

## 2. BETA93 narrow correction

Added `NativePendingDiagnosticEvents`, a process-local bounded queue with capacity 256:
- Finite diagnostic event lines emitted before Application context are buffered.
- When the main or Passport process context becomes available, buffered lines are flushed in their original order.
- Subsequent lines are written directly to the existing diagnostic file.
- The export quality record now reports `CONTEXT_BUFFERED`, `CONTEXT_MISSING` (buffer overflow/drop count) and `CONTEXT_PENDING`.

The buffer is synchronized, bounded, and does not change event content. The Timeline capability remains a read-only reflection marker, not a callback hook.

**No audio or source-selection logic was changed.** `SOURCE_FIRST_BATCH_READ_ONLY=true` remains in force. The BETA92 Timeline period-index classifier, owner/Track/Album/edition/Child/Factory/source guards, byte-zero first-open requirement, #120 and HOST0 are unchanged.

## 3. Regression coverage

- JVM unit test: early events flush in order; post-activation events write directly; repeated activation does not duplicate; capacity is bounded and overflow is counted.
- Static integration test: both main and Passport contexts activate the same buffer; export reports all three counters; `CURRENT_PERIOD_UID_INDEX` remains diagnostic-only; source-first read-only guard remains true.
- New test is part of the BETA93 JVM CI gate.

## 4. Source and CI checkpoints

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

- BETA93 code checkpoint: `3edc0a6f609daa968be2ac68692dcd3d6a6d15fc`.
- Owner-export trigger / actual APK provenance commit: `c0f751990a742583dea04552d4e03577b6094ccc` (README-only trigger after the source checkpoint).
- Full BETA93 source/native validation [run #47698214766](https://github.com/manufact-test/nomusic/actions/runs/47698214766): **SUCCESS**.
- Native renderer observer JVM regression [run #47698214562](https://github.com/manufact-test/nomusic/actions/runs/47698214562): **SUCCESS**.
- Independent #170 module compile [run #47698214784](https://github.com/manufact-test/nomusic/actions/runs/47698214784): **SUCCESS**.
- Clone-alone differential [run #47698076775](https://github.com/manufact-test/nomusic/actions/runs/47698076775): **SUCCESS**.
- Private owner export [run #47699539202](https://github.com/manufact-test/nomusic/actions/runs/47699539202): **SUCCESS**.

The native gate verdict is `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. The CI confirms native launch/registration and packaging, **not** audio replacement. The workflow receipt explicitly reports `audio_or_account_tested=false`, `owner_phone_touched=false), and `acoustic_product_proven=false`.

## 5. BETA93 private owner APK receipt

**Owner-only draft; not published.**

- Draft release: [CELIKOM A1 BETA93 private owner trial](https://github.com/manufact-test/nomusic/releases/tag/untagged-80aa47063eb0175c8a39)
- Direct APK: [CELIKOM-A1-BETA93-HOST0-Y2025-HONOR50-20261206.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-80aa47063eb0175c8a39/CELIKOM-A1-BETA93-HOST0-Y2025-HONOR50-20261206.apk)
- Size: 71,794,668 bytes.
- SHA-256: `3c5f5567c6392b42e69003efe9044fbc855327703c700eae0baf9bdedfe1fdca`.
- Draft tag: `celikom-a1-owner-47699539202-1`; `draft=true`, `published_at=null`.
- Existing signer: `PERSISTENT_OWNER_SIGNER`; verified SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Install mode: `UPDATE_EXISTING`; `owner_apk_fresh_install_authorized=false`.
- Included assets: APK, `README-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`.
- No public release; no new signer or signature was created.

## 6. Next owner test

- Архивное требование отдельного разрешения на тестовую APK отменено. Действуют только обязательные CI, постоянная подпись и приватный DRAFT.

Expected diagnostic marker:
`event=DIAGNOSTIC_BETA_BUILD;origin=A1_BETA93_2010_OWNER_TIMELINE_PERIOD_INDEX_DIAGNOSTIC_BUFFER_NATIVE_EXO_TRIAL_20261206;error=ACTIVE`

Expected capability event:
`event=AUDIO_NATIVE_RENDERER_HOOK;origin=CURRENT_PERIOD_UID_INDEX;error=REGISTERED` or `NO_HOOK`.

The capability marker alone proves only that the read-only Timeline method was resolved. It does not prove that the two UIDs map to the same period index or that ALT bytes reached the active player.

After the TXT arrives:
1. Read the entire file and verify the BETA93 marker and export quality counters.
2. Check `CURRENT_PERIOD_UID_INDEX` and the real same-Timeline index results.
3. Correlate factory PeriodID, current PlaybackInfo, Timeline, selected child, exact descriptor/factory/source identity and first-open to the same current request.
4. Require `DATASOURCE_ARMED`, `AUDIO_OPEN`, positive `AUDIO_READ`, and the current-period read witness before considering the source connected.
5. Keep acoustic confirmation separate: only the owner hearing the CELIKOM alternate establishes audible replacement.

Do not infer logical zero from publisher NONZERO position, fit an MP3 offset, mix ORIGINAL/ALT bytes, relax fail-closed guards, or restart competitor research. Plan №204 remains immutable.
