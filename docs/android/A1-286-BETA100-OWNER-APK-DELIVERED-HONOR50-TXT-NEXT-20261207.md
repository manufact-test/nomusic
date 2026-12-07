# A1-286 — CELIKOM Android A1 BETA100: signed owner DRAFT delivered; await HONOR 50 listening and TXT

Date: 2026-12-07. Repo `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.

## State proven
- The exact APK source is `6c7ceb050c2af31b3f48900b4c742a31e658e7c7` (`[export-beta-audio]` consent-trigger commit; its previous audio-code base includes BETA100 `c52899c650c30879dc29c810fccd42b66907c886` and build marker update `1f529f97ec57a8af9459459f70d63c7060713c9e`).
- Workflow [#47813957896](https://github.com/manufact-test/nomusic/actions/runs/47813957896), attempt 1, `jvm-issuer-proxy-contract` SUCCESS, `actual-2025-own-lspatch2-disposable-native-arm13` SUCCESS, including real Android 13 native ARM64 and ARMv7, publisher-first no-suppression 75-sec gate and owner signed private DRAFT delivery.
- Binder environment CI fix: `89522c2b` adds bounded clean boot retry and categories; `05ca1d20` actually checks and creates binder/hwbinder/vndbinder through binderfs `BINDER_CTL_ADD` when absent; the workflow logged `NATIVE_ARM64_BINDERFS_DEVICES_READY` and `NATIVE_ARM_ANDROID_13_CONTAINER_BOOTED`. Earlier export #47809645827 attempts 1–3 failed before Android boot with exit 129; no APK was exported on those attempts.
- PERSISTENT_OWNER_SIGNER confirmed, `owner_apk_signer_verified=true`, owner and installed SHA-256 cert `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `owner_apk_install_mode=UPDATE_EXISTING`, `owner_apk_fresh_install_authorized=false`. Never uninstall / clear data.
- DRAFT release ID `472236015`, `draft=true`, `published_at=null`, [private release](https://github.com/manufact-test/nomusic/releases/tag/untagged-bac99376c6a8aadfde04). The four verified assets: `CELIKOM-A1-BETA100-HOST0-Y2025-HONOR50-20261207.apk`, `README-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`.
- Signed APK exactly 71,806,956 bytes, SHA-256 `9d32e952686d1e2e1748c7406a939a4b0e38a09999daafe1e47a50adf7fbc72b`. [Direct verified GitHub release asset](https://github.com/manufact-test/nomusic/releases/download/untagged-bac99376c6a8aadfde04/CELIKOM-A1-BETA100-HOST0-Y2025-HONOR50-20261207.apk). Private DRAFT links require authorized GitHub access. Do NOT publicly publish.

## Actual aim and evidence limits
HONOR 50 BETA99: 29,379 positive ALT reads and one ALT open/close, but no audible ALT; 15 B99 ALT-read probes all `NO_CURRENT_SLOT`; S08 `MISSING`, SOURCE_FIRST `NOT_CONNECTED`. BETA100 adds read-only `B100_NO_SLOT_*` diagnostics directly against source-owned original Player engine/current queue SLOT_B at the same 15 positive reads. Nothing changes in actual audio delivery, admission, renderer, or PCM; **BETA100 is NOT an audible-success claim**. The Linux native CI proves build/startup, not real song substitution on HONOR 50.

## Next action
Owner installs BETA100 **over BETA99**, no uninstall or app data wipe; starts target «Как в 2010-м» from 0:00 without seek, listens ~20–30 seconds and exports full fresh TXT plus notes whether ALT or original is audible. Analyze `B100_NO_SLOT_*`, `B99_ALT_READ_*`, `S08_RENDERER`, `SOURCE_FIRST`, `AUDIO_OPEN/READ`, actual current renderer/selected PeriodID in one source generation, avoiding false-positive attribution. Keep owner private TXT out of GitHub. Do not start a redesign or create a next beta before inspecting this owner test.

## Standing owner workflow policy
The user explicitly revoked the recurring private-APK export approval ritual. Source of truth `A1-285-CONTINUOUS-PRIVATE-APK-EXPORT-NO-REPEATED-PERMISSION-20261207.md`: no asking owner for per-build consent. CI, signer, `UPDATE_EXISTING`, native Android and private DRAFT verifications remain mandatory. No public release, no Chrome review or changing repo access without separate instruction. Keep #120/HOST0 and `SOURCE_FIRST_BATCH_READ_ONLY=true`; no Windows changes.
