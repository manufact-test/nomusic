# CELIKOM A1 BETA65 NAV85 — verified owner phone diagnostic APK, 30 Nov 2026

## Exact code, CI and draft delivery
- **Exact Android build/source SHA:** `ccbfd024f07ac59c27ca65d7b0e34bf39240abfd`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Initial read-only probe code commit `52312b087399e9048a25998b43dbf587c9ac170d`.
- **Full owner workflow:** [#46419231774](https://github.com/manufact-test/nomusic/actions/runs/46419231774) completed **SUCCESS**, JVM `141849774427` SUCCESS, native publisher-first ARM13 `141849971747` SUCCESS; isolated NAV17 [#46419231999](https://github.com/manufact-test/nomusic/actions/runs/46419231999) SUCCESS.
- **Owner signing:** `PERSISTENT_OWNER_SIGNER`, `owner_apk_signer_verified=true`, `owner_apk_install_mode=UPDATE_EXISTING`. Signing fingerprint `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` exactly equals pinned installed certificate. Native test verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`.
- **Owner private unpublished draft:** release ID `463357909`, tag `celikom-a1-owner-46419231774-1`, `draft=true`, target `main` for *distribution metadata ONLY*. Four assets uploaded with GitHub digest verification.
- **APK:** `CELIKOM-A1-2010-BETA65-EPOCH-CAPTURE-HONOR50-20261130.apk`, **71,655,404 bytes**, SHA256 `11f1dbea975a2044afc431fa1ae1e4d0886946fc52b167a2a7681c45562e53e4` (native job local SHA256 and GitHub asset digest exactly match).
- [Exact owner APK](https://github.com/manufact-test/nomusic/releases/download/untagged-dedd8de1b7c73d2e3d29/CELIKOM-A1-2010-BETA65-EPOCH-CAPTURE-HONOR50-20261130.apk); [unpublished draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-dedd8de1b7c73d2e3d29).

## Next action for owner
Install in-place over BETA64 on Honor 50 without clearing data. Enable CELIKOM, play «Как в 2010», seek forward/back, Next and return once. Export ONE private TXT. **Expect original Yandex AAC**, no CELIKOM alternate sound and no alternate seek claim: source-first replacement and renderer attribution remain NOT_CONNECTED/NOT_VERIFIED.

BETA65 adds 12 per-epoch setter/export and 8 independent original-child callback-time categorical measurements through existing read-only observer. Existing S01–S08 fail-closed stage logic is unchanged. The new `UNATTRIBUTED_SCOPED_CHILD` reference comparisons are evidence only, not current epoch, album/edition or publisher proof.

## Safeguards
No new player/decoder, PCM, late switch, byte substitution, AudioTrack hook, seek override, account bypass, backend change or production changes. Do not upload raw owner TXT. Preserve BETA56–64 drafts and APKs, main/stable/Windows/OTA/backend/archives. No BETA65 acoustic success claim until real controlled owner phone test.
