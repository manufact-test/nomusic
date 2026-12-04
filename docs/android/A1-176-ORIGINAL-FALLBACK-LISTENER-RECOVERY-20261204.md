# CELIKOM Android A1 — #176 original publisher fallback listener recovery
**Date:** 2026-12-04  
**Working branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Starting HEAD:** `2e8a10c0ced40c24ba385548f705da09cd4c988c`  
**Code commit:** `1b036330f95e3e8b0e7e0cf7f46649fc7c0506bc`  
**Test correction commit:** `15f8a6133ab4a03a379c0c5283202cddf958b933`  
**Release:** **NO-GO**. No functional one-APK native Yandex host or audible «Как в 2010-м» source replacement.

## Repaired production defect

The previous #174 fix handled deferred wrapper listener registration, but another equivalent failure remained one layer lower: `NativeProxyDataSourceFactory.DataSourceHandler.openOriginal()` created a publisher DataSource, pinned it and attempted listener replay. When its `p(listener)` failed, the next `open()` took the `originalDataSource != null` shortcut and opened the publisher without replaying missing listeners. Similarly, a failed post-open `p(listener)` was remembered in the dedupe list despite never being accepted.

The patch keeps identity-based `registeredOriginalListeners` and `registeringOriginalListeners`, commits only acknowledged registrations, retries only missing pre-open listener registrations before the next original `open`, rolls back a newly failed post-open listener registration for explicit retry, preserves already accepted registrations, and never re-creates or re-selects the publisher Factory. Exact original interface reflection now allows non-public DataSource methods. All work remains dormant: no owner hook, source mutation or publisher package edits.

## Checked results

- [Two-level Proxy JVM #47316214020](https://github.com/manufact-test/nomusic/actions/runs/47316214020) **SUCCESS**, 134 Proxy assertions including two new fallback listener fixtures.
- [Source-first JVM #47316214049](https://github.com/manufact-test/nomusic/actions/runs/47316214049) **SUCCESS**, 134 Proxy + 12 DataSpec range + 230 selected-identity assertions (plus signed asset tests).
- [Read-only observer Android module #47316139911](https://github.com/manufact-test/nomusic/actions/runs/47316139911) **SUCCESS**; [#170 isolated module compile #47316139833](https://github.com/manufact-test/nomusic/actions/runs/47316139833) **SUCCESS**. These both tested code commit `1b036330`; final `15f8a613` changed Java test fixtures only.
- Earlier first JVM runs [#47316139969](https://github.com/manufact-test/nomusic/actions/runs/47316139969) and [#47316139915](https://github.com/manufact-test/nomusic/actions/runs/47316139915) failed to compile because an anonymous Factory lambda had been passed where `Object` was expected; corrected by explicitly typed `SyntheticFactory` fixtures, confirmed by both final green runs. This was **test syntax**, not a runtime failure.

## Remaining critical blockers / next engineering constraint

There is still **no approved native host** that both starts the unchanged single-app publisher UI and permits CELIKOM's selected local source in its stock decoder. The independently signed five-split #170 client self-exits `EXIT_SELF`; publisher-signed original remains alive, but the vendor exit cause is unproven. Do not patch publisher integrity, spoof signatures, circumvent auth/DRM or disable Play Protect.

Real selected original queue/Track/Album/edition+signed grant → selected Factory→Kg8 DataSource→Ledj/Tuq SampleStream→active renderer/decoder→PCM/audio is **NOT** observed. Source-first production Proxy remains dormant and `ALLOW_SOURCE_MUTATION=false`; all 19 release gates still NO-GO. Do not produce an owner APK from a compiled read-only module. Any further live integration requires a genuinely permitted compatible host and runtime evidence; do not repeat disproven ZIP/package/direct-sign/grant A/B tests.

Only experiment branch source/tests/docs changed; main, backend, Windows, stable/OTA, publisher-signed original, archived BETA48/NAV68/BETA74/BETA75 untouched.
