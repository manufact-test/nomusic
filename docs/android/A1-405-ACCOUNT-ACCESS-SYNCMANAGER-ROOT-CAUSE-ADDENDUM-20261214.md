# A1-405 — Android 13 SyncManager Account Access root-cause addendum

Дата: 14.12.2026  
Ветка: `experiment/android-a1-account-prompt-p0-20261214`  
Base: `7a0c5fb3d7e204a899cc1d09a563fcafc02d7363`  
Pre-documentation HEAD: `7c53cb309f905f3d652927811afbb5e5602e562e`  
Current documentation handoff HEAD: `846f3b7ed5772c826bd393741ce6cfe03c7e3f4d` (ahead 64 / behind 0 / 19 changed files from A1-405 base).  
Статус: **FRAMEWORK ROOT-CAUSE PATH IDENTIFIED / CANDIDATE FIX READY FOR OWNER BUILD / HONOR 50 RUNTIME ACCEPTANCE OPEN**.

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
