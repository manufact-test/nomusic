# A1-405 — Android 13 SyncManager Account Access root-cause addendum

Дата: 14.12.2026  
Ветка: `experiment/android-a1-account-prompt-p0-20261214`  
Base: `7a0c5fb3d7e204a899cc1d09a563fcafc02d7363`  
Pre-documentation HEAD: `7c53cb309f905f3d652927811afbb5e5602e562e`  
Latest code/test checkpoint before documentation refresh: `45c0e761b21aad993b296ab849eb6da1376d6177` (ahead 66 / behind 0 / 19 changed files from A1-405 base; ahead 29 / behind 0 / 15 changed files from prior owner-build checkpoint).  
Статус: **FRAMEWORK SYNCMANAGER CONSENT PATH IDENTIFIED / OWNER APK PACKAGE+SIGNER PASS / REDROID ANDROID 13 BOOT PASS / RUN #49277369062 INSTALL+PACKAGE PATH PASS, MONKEY RC255 / RUN #49279111769 TESTS+PACKAGE+BOOT PASS, LAUNCHABLE_ACTIVITY_MISSING BEFORE INSTALL / NEXT: PACKAGE MANAGER RESOLVE-ACTIVITY / HONOR 50 RUNTIME ACCEPTANCE OPEN**.

## 1. Вывод

Повторяющееся Android Account / Passport access окно объясняется системным SyncManager consent flow, когда установленный SyncAdapter не имеет account access к аккаунту, с которым он пытается синхронизироваться.

Исходный XAPK CELIKOM clone регистрирует Authenticator и SyncAdapter с publisher account type `com.yandex.passport`, хотя приложение установлено под clone package `pro.celikom.yandex.nativeclonelab` и подписано не исходным publisher signer.

Android 13 регистрирует Authenticator services по account type. `RegisteredServicesCache` сохраняет один service для одного типа; если тип уже занят service с другим UID, новый конкурирующий service может быть проигнорирован, пока прежняя регистрация остаётся действующей. Если оригинальная Яндекс Музыка уже установлена, её UID может остаться зарегистрированным владельцем `com.yandex.passport`.

Далее clone SyncAdapter с другим UID не получает account access. Android 13 SyncManager помечает такую связку как `SYNCABLE_NO_ACCOUNT_ACCESS` и после того, как приложение уже запускалось, вызывает `AccountManagerInternal.requestAccountAccess()`. Это системный consent prompt, который и может повторяться при следующем sync attempt.

Это framework-level root-cause path, подтверждённый исходниками Android 13 и совпадающий с наблюдаемым статическим resource mismatch. Окончательный P0 PASS всё равно требует owner runtime test на HONOR 50.

## 2. Проверенные Android 13 AOSP механизмы

Исходники Android 13 tag `android-13.0.0_r1`:

- [SyncManager.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/services/core/java/com/android/server/content/SyncManager.java) — при `SYNCABLE_NO_ACCOUNT_ACCESS` использует `AccountManagerInternal.requestAccountAccess()` для SyncAdapter package, если приложение уже запускалось.
- [AccountManagerService.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/services/core/java/com/android/server/accounts/AccountManagerService.java) — `hasAccountAccess()` проверяет `permissionIsGranted()` либо account visibility; `permissionIsGranted()` считает authenticator UID владельцем соответствующего account type.
- [AccountAuthenticatorCache.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/services/core/java/com/android/server/accounts/AccountAuthenticatorCache.java) — использует RegisteredServicesCache для Authenticator descriptions.
- [RegisteredServicesCache.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/core/java/android/content/pm/RegisteredServicesCache.java) — один service mapping на service type; уже сохранённый UID может сохранить приоритет над новым service с тем же типом и другим UID.

Дополнительная проверка: Android 13 `AccountManagerService.getPassword()` не запускает user grant prompt. Он проверяет, управляет ли caller соответствующим account type, и при нарушении выбрасывает `SecurityException`. Поэтому найденные два Passport `getPassword()` callsites не следует ошибочно объявлять прямым источником consent окна.

## 3. Source XAPK и DEX inventory

Источник: private draft release asset `yandex-music-2025-10-4-120-1gpr.xapk`.

- Size: `45961661`.
- SHA-256: `8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053`.
- 1 DEX-bearing APK part, 6 DEX entries.
- JADX 1.5.7 создал 50 335 Java files.
- Один DEX split завершился внутренней ошибкой JADX; inventory помечен **PARTIAL**, не FULL.
- В workflow опубликован только privacy-safe summary JSON. Raw XAPK и decompiled source удалены с runner; vendor source не публиковался.

Workflow: [A1-405 Passport callsite inventory #49272206583](https://github.com/manufact-test/nomusic/actions/runs/49272206583).

Найдено 9 прямых AccountManager API callsites в `com.yandex.passport.internal.core.accounts`:

| API | Calls |
|---|---:|
| `addAccountExplicitly` | 1 |
| `setPassword` | 1 |
| `getPassword` | 2 |
| `getAccountsByType` | 2 |
| `getAuthenticatorTypes` | 2 |
| `removeAccount` | 1 |

Прямые callsites `getAuthToken` не найдены. Также не найдены `IAccountManager`, `GrantCredentialsPermissionActivity` и `android.accounts.action.*` references. Это не опровергает системный SyncManager flow: он выполняется в system_server, вне vendor APK DEX.

## 4. Source resource mismatch и candidate fix

Original package: `ru.yandex.music`.  
Clone package: `pro.celikom.yandex.nativeclonelab`.

В source XAPK Authenticator и SyncAdapter используют publisher account type `com.yandex.passport`. Source SyncAdapter authority — `com.yandex.passport.sync.ru.yandex.music`.

Candidate build должен задавать согласованную clone-owned регистрацию:

- Authenticator account type: `com.yandex.passport.pro.celikom.yandex.nativeclonelab`.
- SyncAdapter account type: тот же `com.yandex.passport.pro.celikom.yandex.nativeclonelab`.
- SyncAdapter authority: `com.yandex.passport.sync.pro.celikom.yandex.nativeclonelab`.

Эти значения уже закреплены в `a1_405_account_prompt_audit.py` и `a1_passport_sync_exact.py`. Не менять их вручную и не обходить проверку resource refs. Цель: зарегистрировать Authenticator под уникальным типом, которым управляет clone UID, чтобы SyncManager не запрашивал у пользователя доступ к publisher account type.

Runtime event `ACCOUNT_ADD;origin=CLONE_OWN;error=DENIED` из предыдущей диагностики согласуется с отсутствием зарегистрированного clone-owned authenticator type до применения candidate. Это supporting evidence, не самостоятельное доказательство отсутствия prompt после исправления.

## 5. CI и Redroid

- Redroid clean guest workflow #49268801844: FAIL, Android exited 129 after PTY was enabled; broad host dmesg markers did not prove a specific cause.
- Redroid clean guest workflow #49269836694: PASS, Android API 33, native ARM64 and ARMv7, binderfs/kernel prerequisites passed.
- Redroid clean guest workflow #49269915124: PASS, повторный clean boot.
- Ни в одном из этих boot-only runs APK не устанавливалась; account prompt не тестировался.
- Host script теперь делает одну clean boot attempt и проверяет host kernel prerequisites, не повторяя три одинаковых неудачных старта без изменения причины.
- Owner build workflow содержит исправление stale receipt assertion: ожидается `REDROID_ANDROID13_STARTUP_PASS_ACCOUNT_PROMPT_NOT_TESTED`, а не `NOT_RUN_BUILD_ONLY`. После исправления owner build workflow ещё не запускался.

## 6. Следующие обязательные шаги

1. Запустить owner build-only workflow commit message marker `[build-only-a1-405]`.
2. Проверить owner signer, package id, финальные Authenticator/SyncAdapter account type и sync authority, SHA-256.
3. Установить APK только в clean disposable Redroid guest, подтвердить package install/launch и отсутствие APK build/install errors. Не считать это Account prompt acceptance.
4. Создать private unpublished Draft Release и передать owner только проверенный asset + SHA-256.
5. На HONOR 50 выполнить owner manual test поверх существующей CELIKOM. Оригинальную Яндекс Музыку и существующие аккаунты не удалять.
6. При появлении системного окна нажать только «Отклонить», сделать скриншот окна, остановить CELIKOM и экспортировать diagnostic TXT. Не выдавать разрешение.
7. Если prompt не появляется, провести три контролируемых запуска с ожиданием штатного sync lifecycle и экспортировать diagnostics.
8. P0 можно закрыть только после owner confirmation, что prompt не повторяется, CELIKOM session сохранена, оригинальная Яндекс Музыка работает и account state не повреждён.

## 7. Запреты и границы

- Не трогать A1-404 song status/current-song UI/buttons.
- Не менять MAINLINE-1 и frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.
- Не менять основную A1-404 branch и общий `docs/android/NEXT-CHAT.md`.
- Не устанавливать candidate на owner HONOR 50 до проверки signer/package/SHA и передачи private draft asset.
- Не нажимать «Разрешить» в prompt во время acceptance.
- Не объявлять P0 PASS до owner runtime acceptance.


## 8. Latest owner build / Redroid checkpoint — 14.12.2026

Workflow #49274146950: https://github.com/manufact-test/nomusic/actions/runs/49274146950

- Gradle build and account-specific/static gates: PASS.
- Publisher XAPK verification: PASS.
- Owner APK packaging/signature: PASS. Package `pro.celikom.yandex.nativeclonelab`, size 71,978,988 bytes, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Runner-only artifact SHA-256: `b10285f10b48919277bd1c1f5fc07b6f642a858377faf157b4886ff4baaf17bc`. This is not a downloadable asset and must not be used as an owner install link.
- Redroid host profile and clean Android 13 API 33 native ARM64+ARMv7 boot: PASS.
- Redroid install/startup gate: FAILED / NOT TESTED, reason `HOST_COMMAND_FAILED`. The previous helper discarded command stage and exit code; the exact failing command is unknown. Do not call this a proven APK installation failure.
- Redroid cleanup: PASS. Owner phone untouched. Private Draft Release steps were skipped. No owner APK was delivered.

## 9. Safe stage-specific diagnostics and rerun

Commit `45c0e761b21aad993b296ab849eb6da1376d6177` changes only A1-405 CI/test code:
- every host/guest command now has a fixed stage label;
- nonzero command exit is reported as stage + exit code;
- timeout is reported as stage + timeout;
- raw stdout/stderr and command arguments are not emitted;
- unit tests verify stage reporting and that private stderr is not leaked.

Rerun #49277369062: https://github.com/manufact-test/nomusic/actions/runs/49277369062

At documentation time it was still running. Build and account-specific/static gates passed; source XAPK verification and host package preparation passed; packaging was in progress. Re-fetch the run and its final job logs before proceeding.

## 10. Exact next step and acceptance boundary

1. Inspect run #49277369062 through completion. If it fails, use the new stage label to fix the specific command/gate. Do not disable the gate or manufacture PASS.
2. If clean Redroid install/resume passes, record it as Android 13 install/startup PASS only. Redroid has no owner's Yandex account, so Account prompt status remains NOT_TESTED.
3. Only after all gates pass, create private unpublished Draft Release; verify downloaded asset package, signer, size and SHA-256. Do not publish a product release.
4. Owner then performs bounded UPDATE_EXISTING test on HONOR 50, preserving original Yandex Music and CELIKOM data. If prompt appears, press only «Отклонить», Force stop CELIKOM and export diagnostics. Never grant access.
5. P0 remains OPEN until owner confirms no prompt, CELIKOM session preserved, original Yandex Music functional and diagnostic TXT reviewed.

The framework path is identified, but exact owner-device requester/caller and successful runtime correction are not yet proven.


## 11. Latest Redroid result and direct launch rerun — 14.12.2026

### Run #49277369062

The safe stage diagnostics isolated the failure: APP_LAUNCH_COMMAND_FAILED_RC_255.

Before that failure:
- owner APK package/signature checks passed;
- clean Android 13 API 33 native ARM64+ARMv7 Redroid guest boot passed;
- APK was copied to guest;
- pm install -r succeeded (otherwise the helper would have stopped at APK_INSTALL);
- pm path confirmed the clone package;
- publisher absence check passed.

The failure occurred on /system/bin/monkey -p pro.celikom.yandex.nativeclonelab 1. The helper stopped before process/resumed-activity checks. Thus APK install is verified on clean Redroid, but app launch/foreground resume is NOT TESTED. Do not infer the app itself crashed; Monkey's command returned 255 and its captured output is intentionally not logged.

### Direct launch candidate

Commit 45d7703314e4d4bd76ab89abcaa4361f02a48ff2 changes only the disposable A1-405 CI helper/tests:
- parse launchable-activity from the exact APK's aapt dump badging output;
- require a real launchable activity; do not guess class names;
- invoke /system/bin/am start -W -n package/activity;
- require Status: ok before process/resumed checks;
- add tests for activity extraction and missing-activity handling.

Rerun #49278280768: https://github.com/manufact-test/nomusic/actions/runs/49278280768

At the time of this documentation refresh it was in progress at the CELIKOM Gradle build step. Fetch its final status. If it passes, verify process present and resumed activity after settle. If it fails, use the stage-specific reason. No suppression or fake PASS.

Account prompt remains NOT_TESTED in clean Redroid. No private Draft Release has been created; owner phone untouched.


## 12. Test-fixture failure and corrected direct-launch rerun — 14.12.2026

Run #49278280768 built the app module successfully but stopped at the A1-405 account-specific/static gate. Seven Redroid helper tests passed; one new test, launchable-activity parser fixture, failed because the Python test string contained a literal backslash-n rather than a newline. The Redroid/package/install steps were skipped. This is a test-fixture issue, not an APK or app-runtime result.

Commit 6dad66836a8e51afce7abc2531a05543f267ec84 corrected the test string. It changes only A1-405 test code.

Run #49279111769: https://github.com/manufact-test/nomusic/actions/runs/49279111769

At this documentation checkpoint:
- Gradle build: PASS.
- A1-405 account-specific/static tests: PASS.
- Publisher source XAPK verification: PASS.
- Host signing/package tools: preparation in progress.
- APK packaging, Redroid boot/install/direct launch: not yet completed.

Next chat must inspect this run to completion. If it passes the clean Redroid gate, verify package install, package path, explicit am start -W status, clone process present, resumed activity after settle and cleanup. This still does not test the owner's Account/Passport prompt.

No private Draft Release has been created. Owner phone untouched. P0 remains OPEN.


## 13. Latest Redroid result — run #49279111769

Run #49279111769: https://github.com/manufact-test/nomusic/actions/runs/49279111769

PASS:
- Gradle build.
- A1-405 account-specific/static tests (including the corrected parser test fixture).
- Publisher source XAPK verification.
- Owner APK packaging and persistent owner signer verification.
- Clean Android 13 API 33 native ARM64+ARMv7 Redroid boot.

The Redroid helper then returned LAUNCHABLE_ACTIVITY_MISSING. The failure occurs in _verify_apk while parsing aapt dump badging, before docker cp and pm install. Therefore this run did not install the APK into Redroid; process/resumed and prompt checks were not run.

Next implementation:
- Do not guess or hardcode an activity class.
- After APK installation and package path verification, resolve MAIN + LAUNCHER through Android 13 PackageManager using cmd package resolve-activity (or query-activities) with the exact clone package filter.
- Parse only a component whose package prefix is pro.celikom.yandex.nativeclonelab; if none is returned, fail closed with a safe reason.
- Launch the resolved component via am start -W -n, require Status: ok, then verify process present and resumed activity after settle.
- Run all tests and the complete owner build/Redroid gate again.

No private Draft Release has been created. Owner phone untouched. Account prompt on clean Redroid remains NOT_TESTED. P0 remains OPEN.

---

## 2026-12-14 runtime corroboration update

The Android 13 Redroid gate now resolves the launcher through PackageManager rather than \`aapt\`. It returned the actual clone-owned component \`pro.celikom.yandex.nativeclonelab/ru.yandex.music.main.MainScreenActivity\`, which was launched with \`am start -W -n\`; the gate confirmed \`Status: ok\`, process presence, resumed foreground after settle, and no Grant Activity.

This strengthens the install/startup evidence only. Redroid has no owner's Yandex account, so it does not prove that the original Account/Passport prompt is gone on HONOR 50. The exact HONOR 50 requester/caller remains unproven until the owner test and diagnostic export.

The APK passed the Redroid gate in run #49285578454 attempt 2. Final Draft Release creation was blocked by the GitHub Actions token's missing Workflows write permission (the token had Contents write). The encrypted artifact exists, but no verified release APK asset was downloaded back. P0 remains OPEN.

