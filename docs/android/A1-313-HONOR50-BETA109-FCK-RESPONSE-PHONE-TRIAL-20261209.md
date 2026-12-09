# A1-313 — BETA109 HONOR 50 original FileInfo response owner trial

> **ARCHIVE ONLY — NOT A CURRENT BETA112 EXECUTION INSTRUCTION (2026-12-09):** The owner has already approved implementation and testing of the complete F_ckCensor-style FileInfo Response + marker-key Cipher behavior in CELIKOM. Earlier instructions in this file that prohibited FileInfo/DTO/URL replacement, Cipher pass-through, owner APK export, or required the old Child → Factory → DataSource / publisher-semantic receipt route are superseded for BETA112. Any old “stop”, “do not implement”, “no APK”, or “request another approval” instruction below describes a previous stage and is not a current blocker. This file is retained for historical evidence only. Current execution status and remaining work are defined by `docs/android/NEXT-CHAT.md`, `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`, and `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`. The agreed implementation is independent reproduction of behavior; GPL source, binaries, obfuscated identifiers and signing material are not copied.


Date: 2026-12-09. Repo `manufact-test/nomusic`.
Branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Source/CI commit: `c9913c9a823f5c2d9a333938d4ec96fc66b09acf`.
Handoff/docs HEAD before the handoff refresh: `2bc48e3e8a82075fed990db5ceb005c761686803`.

## Binding owner decision: stop asking for another account

The owner already tested a separate Yandex account and it **does not work** for this workflow. His only device for actual authorized playback tests is HONOR 50 (Android 13) with an already authenticated main account. Work there. Do not invent a CI login solution, ask for a new ID, reset or clear app data, uninstall, replace the publisher app, log out, change signer or fresh-install a test clone. The owner explicitly requested an APK for UPDATE_EXISTING on the currently installed CELIKOM app. The earlier "no owner APK before proof" was superseded for this one guarded owner trial. Do not treat that permission as a claim of acoustic success.

## Actual source change

Independently authored LibXposed API-102 Retrofit `Response` constructor hooks remain in the pinned #120 HOST0 process. New `FckResponseConstructorContract.eligibleForCurrentSourceRecheck` admits only:
- numeric positive Track ID from an original `FileInfoApi` invocation in the recent request ledger;
- genuine original OkHttp 2xx code read from `okhttp3.Response.code()`;
- actual `GetFileInfoDto` or `FileInfoDto` body.

For such a response, `StageBAudioEvidence.onConfirmedOriginalFileInfoResponse` rechecks an ALREADY witnessed issuer/creator key against the exact current original setter/source. It does NOT mint a new issuer receipt or authorize a different track. The existing original-renderer Child → class-backed Factory → sealed owner local MP3 DataSource trial is retained. The response hook does NOT modify Retrofit response/body/status/URL/codec/key/Cipher, DRM, cache or SQL. Failed/no-rights publisher responses remain ORIGINAL. New bounded privacy-safe `AUDIO_FCK_RESPONSE_JOIN` event (JOINED_CURRENT_SOURCE/NO_CURRENT_SOURCE/RESPONSE_NOT_ELIGIBLE) is parser-tested.

This is a minimal genuine-response-to-current-source binding attempt, NOT the competitor's entire response rewrite. No GPL source was copied.

## CI, signer and output — VERIFIED

- Source SHA: `c9913c9a823f5c2d9a333938d4ec96fc66b09acf`.
- Main HOST0 [#48178392306](https://github.com/manufact-test/nomusic/actions/runs/48178392306) SUCCESS, JVM job 147874448058 and real Android 13 ARM64/ARMv7 job 147874624969 both SUCCESS.
- Clone-alone differential [#48178392295](https://github.com/manufact-test/nomusic/actions/runs/48178392295) SUCCESS.
- Separate module compile [#48178392308](https://github.com/manufact-test/nomusic/actions/runs/48178392308) SUCCESS.
- HOST0 runtime `fck_response_hook_status=REGISTERED`; `fck_file_info_request_count=0`, `fck_file_info_response_count=0`, `fck_response_joined_current_source_count=0`. The CI guest has no login or playback, so these zero values do not prove the phone path.
- HOST0 gate PASS, `native_clone_main_75s=true`; persistent owner signer verified, `owner_apk_install_mode=UPDATE_EXISTING`.
- Private DRAFT release ID `474436700`, `draft=true`, `published_at=null`: https://github.com/manufact-test/nomusic/releases/tag/untagged-3905eec84660bcfa1140
- APK direct (requires repo owner's GitHub access to draft):
  https://github.com/manufact-test/nomusic/releases/download/untagged-3905eec84660bcfa1140/CELIKOM-A1-BETA109-FCK-RESPONSE-HONOR50-20261209.apk
- APK bytes `71827436`; SHA-256 `b722efad8dc3c85b12bfc058747a55a94dd26d958afb26a237ebb145180fca6e`.
- Private assets: APK, README-RU.txt, BUILD-PROVENANCE.json, SHA256SUMS.txt. Never publish publicly.

**Current result is STILL NOT AUDIO PROVEN.** CI verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. The next live test is on owner's HONOR 50 with already signed-in main account and control song «Как в 2010-м». Owner installs BETA109 over installed BETA108 using the same signer, never uninstall or wipe; listens 20–30 seconds and supplies one private TXT. Do not upload diagnostic TXT to GitHub. Analyze the exact first failed stage, compare that same boundary against the competitor and live CELIKOM code, then implement the smallest correction. Preserve source/renderer/grant/Next/seek guards.
