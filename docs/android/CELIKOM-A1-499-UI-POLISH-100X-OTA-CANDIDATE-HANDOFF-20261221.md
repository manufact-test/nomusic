# CELIKOM A1-499 — UI polish, friendly versions and stable OTA publication
Date: 21.12.2026

## LATEST HANDOFF — 21.12.2026: owner reports CELIKOM 100.2 working after OTA

**Читать первым:** `docs/android/CELIKOM-POST-1002-HONOR50-OTA-CONFIRMED-AND-NEXT-UI-BATCH-HANDOFF-20261221.md`.

- Current public stable: CELIKOM `100.2` / Android `24025630`; GitHub owner approval [50837603541](https://github.com/manufact-test/nomusic/actions/runs/50837603541) SUCCESS and Floki root publication [50839844626](https://github.com/manufact-test/nomusic/actions/runs/50839844626) SUCCESS. Exact APK SHA-256: `cfb34a7dbece92e046f07e763a4a623721f173342c6d9b2d397ae42e6d063d62`.
- Владелец после проверки сообщил: «Да, всё восстановилось. Всё появилось». По его оценке, новая версия работает. Свежего TXT пока нет: нельзя считать отдельно доказанным устранение повторной загрузки «Моей волны» или аудиодиагностических замечаний.
- PR #158 merged в `main`. MAIN/GOLD `24025620` не трогать. Следующий релиз проводить снова через `main`, owner approval в `android-stable-production`, Floki root publication, затем **обязательно OTA кнопкой на HONOR 50** — без отдельной ручной установки APK.
- Есть будущие мелкие визуальные правки; пользователь отправит всё пакетом. **Сейчас ничего не менять, не собирать и не публиковать.** Прочитать документы и ждать правок.

---

## Historical release details below (were written before device confirmation)

## CURRENT VERIFIED STATE — 21.12.2026: CELIKOM 100.2 published to stable; HONOR 50 OTA test pending

- PR #158 is merged into main (merge commit 8b5f42e511df79c76ae6a33ea94d54d17fd93b5b). MAIN/GOLD 24025620 is unchanged.
- Published stable: Android 24025630 = CELIKOM 100.2. The installed HONOR 50 baseline is 24025629 = CELIKOM 100.1; the required next test is the in-app OTA from 100.1 to 100.2.
- Build 50829337605 and independent manifest verification 50835176887 both passed. Exact signed APK SHA-256: cfb34a7dbece92e046f07e763a4a623721f173342c6d9b2d397ae42e6d063d62; size 72,536,102 bytes.
- Owner deployment approval 50837603541 completed successfully. Floki root promotion 50839844626 completed successfully.
- Root independently reverified the private HTTPS receipt, GitHub owner deployment approval, public stable publication, public feed and exact APK bytes. Final log: A1_499_STABLE_PROMOTION_100_2_PASS.
- Stable feed now points to 24025630 / 100.2 and the exact SHA above. Do not install or send an APK manually. Test only through CELIKOM → Обновления → Проверить обновления → Скачать и установить.
- First-OTA UI caveat: the installed 24025629 still has the old updater screen, so this first download uses the old blue/narrow progress bar. The new full-width green progress, compact spacing and installed-version footer appear after 24025630 is installed.

## Goal

Bundle the owner's four UI corrections into the next owner-signed Android candidate, introduce memorable CELIKOM version labels, and prepare the next real in-app OTA test on HONOR 50. The candidate has now been published to the stable channel; the remaining acceptance gate is the real in-app OTA on HONOR 50.

## Accepted baseline

- Stable Android 24025629 is installed on HONOR 50 after the first confirmed real OTA from 24025628.
- User-facing label for 24025629 is 100.1.
- Next candidate: 24025630 = CELIKOM 100.2.
- Android versionCode remains the monotonic installation/security value. The short 100.x label is derived from it; the upstream publisher versionName remains untouched.

## Owner-requested UI changes included

1. Reduce the gap between the connected Account heading and Promo by approximately half.
2. Apply one compact vertical rhythm across Account, Promo, Benefits, Support and Update panels rather than fixing only one panel.
3. Make the update status text and download progress use the full available card width. Style progress as a rounded CELIKOM mint bar (#66e0bf to #8fffd2) with a dark track.
4. Add an installed-version footer at the bottom of the panel: Версия CELIKOM 100.2. Update copy becomes Доступна новая версия 100.2; the redundant · Обновление CELIKOM suffix is removed.

## Version contract

- 24025629 → 100.1
- 24025630 → 100.2
- 24025631 → 100.3

The new release contract emits friendly manifest versionName and empty notesRu. Root/spool and website readers accept both legacy numeric manifests and new friendly labels, while presenting the short CELIKOM label. The current published 24025629 manifest remains valid and is not rewritten.

## Build receipt

- Workflow: https://github.com/manufact-test/nomusic/actions/runs/50829337605 — SUCCESS.
- Source branch: feature/android-main-update-center-20261220.
- Source commit: 69d877728cf6ca7616eb77580de96094e41ad222.
- Artifact ID: 17451495043; artifact name: celikom-a1-497-24025630-update-center-owner-test-private.
- APK: CELIKOM-A1-497-24025630-UPDATE-CENTER-OWNER-CANDIDATE.apk.
- Size: 72,536,102 bytes.
- APK SHA-256: cfb34a7dbece92e046f07e763a4a623721f173342c6d9b2d397ae42e6d063d62.
- Package: pro.celikom.yandex.nativeclonelab.
- Android versionCode: 24025630; CELIKOM display version: 100.2.
- Package publisher versionName: 2025.10.4 #120.1gpr (preserved).
- Persistent owner signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- UPDATE_EXISTING; owner signer verified. product_release=false, native_runtime_tested=false, audio_tested=false.

## Important first-OTA limitation

The currently installed 24025629 contains the previous updater UI. Its first download of 24025630 will still show the old blue/narrow progress bar. The new full-width green progress, installed-version footer and new app copy appear after 24025630 is installed and will apply to later updates. The old updater can still receive the friendly manifest label 100.2 with no redundant notes suffix.

## Release boundaries

- Candidate is private and owner-signed; no public stable promotion has occurred.
- Current stable feed remains 24025629.
- MAIN/GOLD 24025620 remains untouched.
- PR #158 is the integration vehicle for the Android Update Center/A1-499 code; merge to main does not itself publish the new APK.
- Public 24025630 publication requires the separate protected owner approval gate.
- No audio-core, Stop/Start, My Wave, account backend or publisher audio behavior was changed. GOLDEN audio-core integrity gate passed.

## Main integration and repository-wide CI note

- PR #158 is merged into main: merge commit 8b5f42e511df79c76ae6a33ea94d54d17fd93b5b.
- A1-499 owner-private build 50829337605 and the Linux extension/server package build passed.
- Other repository-wide PR checks exposed unrelated existing baseline issues outside the A1-497/A1-499 file diff: the website V10 renderer rejects its current template/schema hash; Playwright 1.56.1 does not support Chromium on ubuntu26.04; a separate Windows runner-guard verification test rejects chmod in the existing main-branch maintenance workflow. These were not changed as part of this Android OTA task.
- No public stable promotion was performed. The next OTA still requires the separate protected owner approval.

## Next device test

After protected publication of the exact candidate, open CELIKOM → Обновления on HONOR 50 and update the existing 24025629 installation. Do not uninstall, clear data or manually install the APK. Confirm Android's per-app unknown-app install permission if prompted. After the system installer completes, verify app opens, account/data retention, playback, Stop/Start and the My Wave pause → screen lock → reopen sequence. Export a new diagnostic. Compare the loading symptom; do not assume the OTA caused or fixed it without the device evidence.
