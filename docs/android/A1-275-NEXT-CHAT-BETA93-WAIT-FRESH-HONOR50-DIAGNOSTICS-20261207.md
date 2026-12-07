> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# A1-275 — Next-chat handoff: BETA93 checkpoint; wait for fresh HONOR 50 diagnostics

Date: 2026-12-07

## 1. Exact project checkpoint

Project: **CELIKOM Android A1**  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

This is a direct continuation. Do not restart the project, change architecture, reopen settled decisions, or begin speculative implementation.

- BETA93 source checkpoint: `3edc0a6f609daa968be2ac68692dcd3d6a6d15fc`.
- Owner-export trigger commit: `c0f751990a742583dea04552d4e03577b6094ccc`.
- Documentation branch HEAD immediately before this handoff: `a1eb166d1635776b74a5f2696bf1d3b2a6490dfc`.
- No new source-code change is part of this handoff. This update changes documentation only.

**Current state: BETA93 has been built, CI-verified and exported as a private owner-only draft. The next required input is the owner's fresh complete BETA93 diagnostic TXT from HONOR 50. No fresh BETA93 TXT is attached to this handoff.**

## 2. Mandatory reading

Read these documents before doing anything else:

1. [A1-275 — this handoff: wait for fresh BETA93 diagnostics](A1-275-NEXT-CHAT-BETA93-WAIT-FRESH-HONOR50-DIAGNOSTICS-20261207.md)
2. [A1-274 — BETA93 private APK and owner test instructions](A1-274-NEXT-CHAT-BETA93-OWNER-APK-WAIT-DIAGNOSTICS-20261206.md)
3. [A1-273 — BETA92 diagnostic review and BETA93 pre-context event buffer](A1-273-BETA93-PRECONTEXT-DIAGNOSTIC-BUFFER-20261206.md)
4. [A1-272 — BETA92 wait-for-diagnostics handoff](A1-272-NEXT-CHAT-BETA92-WAIT-FRESH-HONOR50-DIAGNOSTICS-20261206.md)
5. [A1-271 — BETA92 private owner APK handoff](A1-271-BETA92-PRIVATE-OWNER-APK-READY-HONOR50-WAIT-DIAGNOSTICS-20261206.md)
6. [A1-270 — exact Timeline period-index fallback](A1-270-BETA92-TIMELINE-PERIOD-UID-INDEX-FALLBACK-20261206.md)
7. [A1-266 — exact Child/Factory/source chain](A1-266-BETA90-EXACT-CHILD-FACTORY-SOURCE-CHAIN-20261206.md)
8. [A1-265 — BETA89 real HONOR 50 failure and first-open evidence](A1-265-BETA89-HONOR50-REAL-FAIL-CURRENT-SOURCE-FIRSTOPEN-20261206.md)
9. [A1-204 — immutable ONE APK roadmap](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md)
10. [A1-255 — pre-ALT owner trial checklist](A1-255-PRE-ALT-OWNER-TRIAL-CHECKLIST-20261206.md)
11. [A1-248 — bounded competitor identity-bridge checkpoint](A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md)

Treat №275, №274 and №273 as the current handoff chain. The BETA92 diagnostic was already received and analyzed in №273. Do not repeat that analysis as if it were the new BETA93 result.

## 3. BETA93 private APK — verified facts

- [Private draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-80aa47063eb0175c8a39).
- [Direct owner APK](https://github.com/manufact-test/nomusic/releases/download/untagged-80aa47063eb0175c8a39/CELIKOM-A1-BETA93-HOST0-Y2025-HONOR50-20261206.apk).
- Filename: `CELIKOM-A1-BETA93-HOST0-Y2025-HONOR50-20261206.apk`.
- Size: 71,794,668 bytes.
- SHA-256: `3c5f5567c6392b42e69003efe9044fbc855327703c700eae0baf9bdedfe1fdca`.
- Owner export workflow [#47699539202](https://github.com/manufact-test/nomusic/actions/runs/47699539202): **SUCCESS**.
- Draft release remains `draft=true`, `published_at=null`; it is not public.
- Existing signer: `PERSISTENT_OWNER_SIGNER`; certificate SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Install mode: `UPDATE_EXISTING`; fresh-install authorization is false.
- Export receipt: `owner_phone_touched=false`, `acoustic_product_proven=false`.

The CI verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO` confirms the relevant build/native gates, **not** audible song replacement. BETA93 fixes diagnostic event persistence before Application diagnostic context initialization; it does not claim to fix the audio substitution itself.

## 4. Immediate instruction to the next chat: READ AND WAIT

After reading the mandatory documents:

- Briefly acknowledge the exact checkpoint.
- Then wait for the owner to send the fresh complete BETA93 HONOR 50 diagnostic TXT.
- Do not ask for a new installation or repeated test if the owner is already preparing/sending the diagnostic.
- Do not ask for the old BETA92 TXT again.
- Do not send periodic status reports or start unrelated work.

Until the fresh BETA93 TXT arrives, do **not**:
- edit source or tests;
- create commits;
- trigger CI;
- build or export another APK;
- update or publish a release;
- alter #120, HOST0, architecture, owner signer, or plan №204;
- invent expected Timeline results or infer success from CI.

## 5. When the fresh BETA93 diagnostic arrives

Read the **entire** TXT first. Do not rely on a filename, excerpt, prior summary, or a few matching lines.

Verify the BETA93 build marker documented in №273:
`A1_BETA93_2010_OWNER_TIMELINE_PERIOD_INDEX_DIAGNOSTIC_BUFFER_NATIVE_EXO_TRIAL_20261206`.

Inspect diagnostic export quality:
- `CONTEXT_BUFFERED`
- `CONTEXT_MISSING`
- `CONTEXT_PENDING`

Then inspect and correlate, within the same current playback request:
- `AUDIO_NATIVE_RENDERER_HOOK / CURRENT_PERIOD_UID_INDEX` and whether it is `REGISTERED` or `NO_HOOK`;
- same-Timeline current-period and publisher UID/index evidence;
- factory PeriodID and current PlaybackInfo identity;
- exact selected Child → Descriptor → Factory → DataSource lineage at first open;
- `DATASOURCE_ARMED`, `AUDIO_OPEN`, positive `AUDIO_READ`;
- `ALT_OPEN_FAILURE`, `ALT_READ_FAILURE` and current-period read witness.

Never merge events from different playback requests. A read-only Timeline method being registered does not by itself prove a matching period index, selected child identity, source connection, or audio replacement.

## 6. Frozen technical constraints

- Plan №204 remains immutable.
- #120 and HOST0 remain unchanged.
- Keep `SOURCE_FIRST_BATCH_READ_ONLY=true`.
- Use the existing persistent owner signer only; do not create or search for a new signature.
- Do not infer logical zero from a publisher NONZERO position without actual publisher metadata.
- No guessed offsets, ORIGINAL/ALT byte mixing, second player, global PCM rewrite, or relaxed fail-closed identity guards.
- Do not claim successful replacement until real ALT open/read is proven in the active Yandex renderer **and** the owner separately confirms hearing the CELIKOM alternate.

**Current action: the next chat reads the documents and waits for the owner's fresh BETA93 diagnostic TXT. No source work before that evidence is received and analyzed.**
