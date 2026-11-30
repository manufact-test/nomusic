# CELIKOM A1 BETA66 NAV86 — owner diagnostic APK verified, 30 Nov 2026

## Exact code, CI, delivery
- **Exact Android build/source SHA:** `f402a2e4cf1a9940db8e79b7f89347ce411b8625`; branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Initial read-only Source-qualified code commit `b2223f507899573f088d62835d969f9f85c619fe`.
- **Full owner workflow:** [#46423152603](https://github.com/manufact-test/nomusic/actions/runs/46423152603) completed **SUCCESS**, JVM `141863216618` SUCCESS, native publisher-first ARM13 `141863411959` SUCCESS. Isolated renderer JVM [#46423152605](https://github.com/manufact-test/nomusic/actions/runs/46423152605) SUCCESS; isolated clone differential [#46423152797](https://github.com/manufact-test/nomusic/actions/runs/46423152797) SUCCESS but explicitly NOT product acceptance.
- **Owner signing:** `PERSISTENT_OWNER_SIGNER`, `owner_apk_signer_verified=true`, `owner_apk_install_mode=UPDATE_EXISTING`. Signing fingerprint `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` exactly equals pinned installed certificate. Native test verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`.
- **Private owner-only unpublished draft:** release ID `463385824`, tag `celikom-a1-owner-46423152603-1`, `draft=true`, `main` target for distribution metadata ONLY. Four assets uploaded and verified with GitHub digests.
- **APK:** `CELIKOM-A1-2010-BETA66-SOURCE-QUALIFIED-HONOR50-20261130.apk`, 71,655,404 bytes, SHA256 `1ea8ad490cc53549a2c126195f32b8ee42b4089981713372fb449faa4db0c590`. Exact local CI sha256 and GitHub asset digest agree.
- [Exact owner APK](https://github.com/manufact-test/nomusic/releases/download/untagged-dac4fb56c4fe847ff8ef/CELIKOM-A1-2010-BETA66-SOURCE-QUALIFIED-HONOR50-20261130.apk); [unpublished draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-dac4fb56c4fe847ff8ef).

## Next owner action
Install in-place OVER BETA65 on Honor 50 without clearing data. Enable CELIKOM, play «Как в 2010», seek forward/back, Next and return once. Export ONE private TXT. **Expect original Yandex AAC**, no CELIKOM alternate sound and no alternate seek claim.

BETA65 phone proved a repeated Track with distinct Source/Album, and exactly ONE setter Source matching original child. BETA66 adds source-qualified read-only callback evidence for original factory, child, prepare, Exo open, positive read, and a same-Source selected child album-vs-wrapper/argument reference comparison; original strict S01–S08 fail-closed stage logic is unchanged. SOURCE_FIRST replacement and renderer attribution remain NOT_CONNECTED / NOT_VERIFIED.

## Safeguards
No new player/decoder, PCM, late switch, byte substitution, AudioTrack hook, seek override, account bypass, backend change or production changes. Do not upload raw owner TXT to GitHub. Preserve all earlier owner drafts and APKs, main/stable/Windows/OTA/backend/archives. No BETA66 acoustic success until real phone experiment.
