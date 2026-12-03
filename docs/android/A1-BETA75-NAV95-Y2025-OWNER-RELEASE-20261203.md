# CELIKOM A1 — BETA75 NAV95 pinned #120 owner diagnostic APK (2026-12-03)

## Definitive native acceptance

- Repository: `manufact-test/nomusic`.
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Source code SHA **`2317ddbe90917c05e18697d36817a758f55a6fd6`**.
- Native publisher-first arm13 workflow: [run #47161374786](https://github.com/manufact-test/nomusic/actions/runs/47161374786) — **SUCCESS** in both jobs.
- `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; clone 25/25 foreground observations stable, original original-first and remained alive, coexistence confirmed. No login or audio playback verification.
- Persistent CELIKOM owner signer verified with installed cert; `owner_apk_install_mode=UPDATE_EXISTING`.
- Legacy pinned #120 Yandex 2025.10.4 source, independent CELIKOM package `pro.celikom.yandex.nativeclonelab`; LSPatch level2. This does **not** solve #170gpr zero-bypass host launch.
- No production music catalog, DB or publisher original changed.
- User-facing diagnostic build marker: `NAV_V75_Y2025_PINNED_OWNER_DIAGNOSTICS`, build `A1_BETA75_NAV95_Y2025_PINNED_READONLY_20261203`. Includes top diagnostic export UI and privacy-safe event `DIAGNOSTIC_HOST;Y2025_PINNED;ARMED`.
- Full clone APK was exported only after native gate and checked as four-asset unpublished draft release. No standalone module/app replacement.

## APK delivery (private, owner account)

- [GitHub verified draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-9f15018b455650d92804)
- File: `CELIKOM-A1-2010-BETA75-NAV95-Y2025-HONOR50-20261203.apk`
- Exact size: **71,688,172 bytes** (68.36 MiB)
- SHA256: `b97a914e44631a7de0c41a35c18f8ea7c0aa8ea644d2e5560809cb345c82d6a1`
- Source: `gh release create --target main --draft`; the release is unpublished and account access is required. GitHub CI explicitly logged `CELIKOM_A1_PRIVATE_DRAFT_READY` and validated same four asset names/digests, draft receipt and provenance.
- Full build owner acceptance `audio_or_account_tested=false` — report launch success only, no acoustic validation.

## Owner test procedure

1. Download the file from the private draft release using the account with repository permissions.
2. Install **over existing CELIKOM A1**. Do not remove current installation, clear app data or modify official Yandex.
3. Start and play **«Как в 2010-м» — Тотемы и Ямыч, «Восточный округ»** normally.
4. Use the existing top `Скопировать диагностику` button and send the generated TXT. If playback fails, send diagnosis of observed failure, not a claimed replacement.
5. Check full Track/Album/edition linkage against CELIKOM local library record. IDs 78608850 and 48592121 are not verified for the test song.

## Caveats and lineage

- BETA48 NAV68 acoustic archive and existing installed BETA74 are still untouched by CI.
- #170gpr read-only observer testing remains NO-GO on its newer host and should not be conflated with this #120 owner update.
- The separate unarmed NativeProxyDataSourceFactory fallback repair at commit `1fa7a8ea18b6ac0585cf6752b9672746aaa71bec` passed isolated tests; it is **not** proof that a live audio replacement exists in this build. BETA75 remains diagnostic/fail-closed.
- No source-first Factory-to-decoder selected-stream proof and no album/edition/local-file binding for the test track yet.
