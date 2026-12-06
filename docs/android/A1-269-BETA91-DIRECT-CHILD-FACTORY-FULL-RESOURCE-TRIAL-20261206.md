# CELIKOM Android A1 №269 — BETA90 real failure; BETA91 direct Child→Factory proof and full owner resource trial

**Дата:** 06.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Исходный HEAD до BETA91:** `ecf43de229d91bacdbff5142907d8c49a75245a4`  
**Предыдущая owner APK:** BETA90, приватный draft; на HONOR 50 ALT-звук не появился.

## 1. Реальная диагностика BETA90

BETA90 не дала звук ALT. Это не предположение:

- `GRANT_ADMITTED=ONE`, `DECISION_ALTERNATE=ONE`, подписанный owner audio был доступен.
- Первый UC2: `uriOffset=0`, `position=0`, `length=33706`; `AUDIO_EXO_FIRST_OPEN_SPEC_GATE=WHOLE_START`.
- `AUDIO_EXO_FIRST_OPEN_CURRENT_SOURCE_GATE=CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED`.
- `AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK=MODE0_CHILD_FACTORY_DIFFERS_FROM_ACTIVE_EXO_NESTED_FACTORY`.
- `AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN=MODE0_FIRST_OPEN_NO_EXACT_PREPREPARE_DATASOURCE`.
- `AUDIO_CHROMA120_MODE0_FIRST_OPEN_PREPARE_POSITION=POSITION_PERIOD_UNAVAILABLE` at that first-open correlation; the independent original prepare evidence recorded `positionUs=100000`.
- `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ=NONE`; `DEFERRED_ARM_ENTER=NONE`. The deferred arm was never entered, so this is not an ALT network-open failure.
- The same source-batch probe reports S01–S08 `SAME_SELECTION`. It also reports one exact Child callback, one Factory entry and return in Child-entry/Factory-return order, the same Descriptor reference at Child and Factory entry/return, the same Album setter bridge, one exact nested Factory/DataSource birth and open, and a matching prepared Period epoch.
- The only missing direct-chain observation was the separate Descriptor Builder-return callback: `BUILDER_NOT_ATTESTED`.

Therefore BETA90's actual first-open position was already zero. The previous BETA89 NONZERO issue is not the current BETA90 blocker.

## 2. BETA91 source-chain correction

`NativeSourceBatchTrace.classifyMode0PreOpenChildFactorySourceChain(...)` now supports a second narrowly scoped proof route:

- Primary route remains an exact Descriptor Builder-return ledger.
- If that separate callback is absent, the fallback requires the same object reference at the original selected Child, the unique `c.for` Factory entry and its unique return.
- The existing strict gates still apply: one Child, one Factory entry/return, Child-entry/Factory-return chronology, exact successful setter Album bridge, exact Track/Album/Source generation, constructed Descriptor, exact nested Factory/DataSource birth, and matching Period epoch.
- A different Descriptor, ambiguous callback, conflicting Album, stale setter generation, missing nested source or nonmatching Period still fails closed.

This does not use IDs or logical equality to bridge object identity. A JVM regression proves the missing-builder direct-reference case passes and a different Factory Descriptor still fails.

## 3. BETA91 owner-only full-resource route

The actual first UC2 requested only 33,706 publisher bytes. The old BoundedCursor required the entire CELIKOM MP3 to fit inside that publisher length, so it would reject a normal larger ALT file even after the source chain passed.

For the exact one-owner 2010 Track/Album/edition grant only:

- First open must still be `uriOffset=0` and `position=0`.
- At byte zero, the route requests the complete signed ALT resource and returns its actual length; it does not truncate ALT to the unrelated publisher file length.
- After the full ALT source is committed, later ranges on that same DataSource are served only from ALT and bounded by their own DataSpec range.
- No original bytes can re-enter after ALT commit. A failed ALT range throws; it never falls back to publisher bytes.
- Other tracks and generic routes preserve their prior bounded behavior. `SOURCE_FIRST_BATCH_READ_ONLY=true` remains.

The reason for allowing later nonzero offsets is that, after the extractor has read the complete ALT resource, its seek map/range requests are for the ALT byte stream. This remains a one-owner trial and must be verified on HONOR 50; it is not a claim that every seek path is already stable.

## 4. Validation and delivery

The code changes add:
- Direct Child/Factory Descriptor identity regression with negative mismatch case.
- Owner-route regression proving a tiny publisher length still opens the complete ALT resource.
- Owner-route regression proving subsequent range opens return ALT bytes only.
- Static marker and packaging tests for BETA91.

The push is gated by the existing JVM, native ARM13 publisher-first 75-second, and persistent owner signer workflow. The private draft export must complete before an APK link is provided. CI's `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO` remains a launch/signing verdict, not acoustic proof.

## 5. HONOR 50 test

Install BETA91 over BETA90 without uninstalling or clearing data. Ensure CELIKOM authorization is active. Start `Как в 2010-м` from 0:00, do not seek before audio begins, and listen for the CELIKOM version. Export the complete TXT whether it works or not.

The decisive evidence is `DATASOURCE_ARMED`, `AUDIO_OPEN`, positive `AUDIO_READ`, and the actual audible alternative. If those are absent, do not claim success.

## 6. Unchanged constraints

- Main roadmap №204 is unchanged.
- #120/HOST0 and the single-APK architecture are unchanged.
- Existing persistent owner signer only; no new signing keys.
- No public release; owner-only private draft.
- No DRM/signature bypass, no global PCM/source rewrite.
- All non-target tracks remain ORIGINAL.
- No original/ALT byte mixing within one DataSource.
