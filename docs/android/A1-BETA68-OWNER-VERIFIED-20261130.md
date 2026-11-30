# CELIKOM A1 BETA68 NAV88 — verified owner diagnostic APK (30 Nov 2026)

## Exact accepted source and CI

- **Android APK built from exact source commit:** `7ffef5f0d6bbdf06c8d60a3008fa1ecccd8d9d1b` in ONLY experimental branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- **Owner CI:** [GitHub Actions #46438360187](https://github.com/manufact-test/nomusic/actions/runs/46438360187) **completed SUCCESS**, JVM job `141916358210` SUCCESS and native Android 13 ARM64/ARMv7 publisher-first 75s job `141916575769` SUCCESS. [Independent NAV17 #46438540609](https://github.com/manufact-test/nomusic/actions/runs/46438540609) **completed SUCCESS** on later workflow-only HEAD `3b21f1ab9038208e16eb0002aacb9db731ec2090`.
- **Owner signature and install:** `PERSISTENT_OWNER_SIGNER`, `owner_apk_signer_verified=true`, `owner_apk_install_mode=UPDATE_EXISTING`. Signing SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` exactly equals installed owner certificate. No data clearing or fresh install authorized. Original publisher installs and runs independently; 16 publisher splits and 16 own-signed clone splits confirmed.
- **Unpublished private owner-only draft:** release ID `463494363`, tag `celikom-a1-owner-46438360187-1`, `draft=true`, [draft receipt](https://github.com/manufact-test/nomusic/releases/tag/untagged-264a4ff1b03886841c4d). `target_commitish=main` is *distribution metadata only*; no commit to main.
- **Exact owner APK:** [CELIKOM A1 BETA68 Honor 50](https://github.com/manufact-test/nomusic/releases/download/untagged-264a4ff1b03886841c4d/CELIKOM-A1-2010-BETA68-READ-PROOF-DESCRIPTOR-BIRTH-HONOR50-20261130.apk), filename `CELIKOM-A1-2010-BETA68-READ-PROOF-DESCRIPTOR-BIRTH-HONOR50-20261130.apk`, 71,655,404 bytes, SHA256 `19ce580901695e8d0031463ec8ba7ed79de78b4703f5639b632b0fcfbff4ddfa`. CI checksum **matches** GitHub asset digest. Four verified draft assets: this APK, `README-RU.txt`, `BUILD-PROVENANCE.json` and `SHA256SUMS.txt`.

## What this build does (and does not do)

BETA68 adds **read-only, bounded, weak-referenced** first original positive DataSource READ after successful vendor OPEN, independent of the legacy global read budget; invalidates on open attempt, failure or close. It also captures source-qualified Descriptor constructor, builder and wrapper states at selected child callback and separately observes later current creator Album. Existing strict S01–S08 predicates, sound, codec handling, source route, renderer current proof and original seek are not changed.

Previous phone BETA67 proof recovered source-qualified S03/S04/S06/S07 also for second session despite expired prior Source refs; the second positive READ and selected Descriptor/Album/S08 still require investigation. BETA68 **does not claim acoustic substitution**, `SOURCE_FIRST=NOT_CONNECTED`, `SEEK=NOT_VERIFIED`, no PCM/AudioTrack or independent player. Native startup success is **not** audio evidence.

## Next owner action

Install this APK **in-place over BETA67** on Honor 50; **do not clear app data**. Enable CELIKOM, play «Как в 2010», seek forward/back, press Next and return to it once, export **ONE private TXT**. Expect original AAC. Analyze new per-session `SOURCE_EXO_POSITIVE_READ_CALLBACKS`, global `FIRST_READ_PROOF_*`, `SOURCE_CHILD_DESCRIPTOR_*`, `SOURCE_CHILD_LATE_CREATOR_ALBUM`, strict S01–S08 and no source-first/seek promotion.

Do not upload raw owner diagnostics to GitHub. All earlier owner APK/draft releases, main/stable, Windows, OTA/backend/production and archives remain unchanged. See [previous Honor 50 and H109–H123 packet](A1-BETA67-PHONE-RESULT-BETA68-READ-PROOF-20261130.md).
