Продолжаем разработку **CELIKOM Android A1**. Это прямое продолжение отдельной P0-задачи A1-405: расследовать и устранить повторяющееся системное Android Account / Passport access окно.

**Не занимайся кнопками, song status, current-song UI и A1-404.** Этим занимается другой чат. Не начинай с нуля, но и не объявляй незавершённые проверки PASS.

## Репозиторий и изоляция

- GitHub: https://github.com/manufact-test/nomusic
- Рабочая ветка: `experiment/android-a1-account-prompt-p0-20261214`
- Base: `7a0c5fb3d7e204a899cc1d09a563fcafc02d7363`
- Исторический owner-build checkpoint: `55bf1d4771ad0ea2d4b9b2767303741196e01ffd`. Run `#49277369062` установил APK и подтвердил package path, но Android Monkey launch вернул RC255 до foreground/resume checks. Run `#49278280768` остановился на тестовом fixture; fixture исправлен.
- Live code/test HEAD перед текущим документационным refresh: `6dad66836a8e51afce7abc2531a05543f267ec84`. Получай новый live HEAD перед каждым изменением.
- Compare original A1-405 base `7a0c5fb3d7e204a899cc1d09a563fcafc02d7363` → pre-doc HEAD: ahead 70, behind 0, 19 changed files. Compare owner-build checkpoint `55bf1d4771ad0ea2d4b9b2767303741196e01ffd` → pre-doc HEAD: ahead 33, behind 0, 15 changed files.
- После owner-build checkpoint менялись только A1-405 CI/diagnostic scripts, workflows и docs; app runtime source, MAINLINE-1, A1-404, frozen audio и общий `docs/android/NEXT-CHAT.md` не менялись.
- Commit `45c0e761b21aad993b296ab849eb6da1376d6177` добавил stage-specific failure diagnostics. Run `#49277369062` показал `APP_LAUNCH_COMMAND_FAILED_RC_255` на Android Monkey после успешной APK install/package-path проверки.
- Commit `45d7703314e4d4bd76ab89abcaa4361f02a48ff2` заменил Monkey на explicit `am start -W -n` по launchable activity из APK metadata.
- Run `#49278280768` выявил ошибку synthetic test fixture; commit `6dad66836a8e51afce7abc2531a05543f267ec84` её исправил.
- Run `#49279111769`: build, все A1-405 static/account tests, source verification, APK package/signature и Redroid Android 13 boot — PASS. Helper остановился с `LAUNCHABLE_ACTIVITY_MISSING` при чтении APK metadata, до docker copy/pm install. Следующий шаг — PackageManager resolve-activity/query-activities, не угадывать class name.
- Основная ветка A1-404: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

Перед любыми изменениями получи live HEAD и повтори compare. Все изменения — только в A1-405. Не трогай MAINLINE-1, frozen audio, A1-404 и общий `docs/android/NEXT-CHAT.md`.

## Сначала прочитай

1. `docs/android/A1-405-ANDROID-ACCOUNT-PROMPT-P0-INVESTIGATION-AND-REPAIR-SPEC-20261214.md` — главное полное ТЗ.
2. `docs/android/A1-405-ACCOUNT-ACCESS-SYNCMANAGER-ROOT-CAUSE-ADDENDUM-20261214.md` — актуальное доказательство framework path, DEX inventory и следующий шаг.
3. Этот документ — передача текущего состояния.
4. `docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md`.
5. `docs/android/A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md`.
6. `docs/android/A1-395-PACKAGE-AUTHORITY-FIX-HANDOFF-20261213.md`.
7. `docs/android/A1-405-HONOR50-OWNER-MANUAL-TEST-RU.txt`.
8. `docs/android/A1-405-HONOR50-ACCOUNT-PROMPT-ACCEPTANCE-RU-20261214.txt`.

## Новое свидетельство: скриншот найден

Владелец уже прислал старый скриншот. Не проси его искать или присылать ещё раз.

На нём виден системный экран Android:
- «Запрос доступа»;
- «Одному или нескольким приложениям требуется разрешение на доступ к вашему аккаунту сейчас и в дальнейшем»;
- в списке «Яндекс Музыка» и «Яндекс»;
- рядом со вторым пунктом показаны телефоноподобная строка и внутренний ID (не копируй эти значения в логи/документы);
- «Разрешить доступ?»;
- кнопки «Отклонить» и «Разрешить».

Это подтверждает Android account-access grant UI. По виду окно согласуется с credential grant, но скриншот не устанавливает точный Activity class, requester package/UID, Java API и caller method. Не объявляй `GrantCredentialsPermissionActivity` доказанным без runtime/system-boundary evidence.

## Исторические факты и диагностики

- После A1-395 владелец впервые сообщил о системных запросах.
- A1-395 включила `CELIKOM_A1_PASSPORT_SYNC_TRIAL=1`, но оставила `CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL=0`. Clone SyncProvider authority стал clone-owned; publisher APK сохранялся.
- На одном тесте A1-396 prompt не наблюдался, но это не доказанное исправление.
- После A1-397 prompt вернулся. A1-397 не переписывала AccountManager/Passport bridge.
- A1-398 добавила read-only witness для `getAuthToken` / `getAuthTokenByFeatures`. Hook registration подтверждена, фактического API caller в последней owner diagnostic не поймали.

Уже имеющиеся TXT, повторно не запрашивать без необходимости:
- A1-397: `CELIKOM-A1-Diagnostics-1797180581687.txt`, SHA-256 `564eeb51ad5d58c1a08e4e575882aaa51dda03a8675e7aaffa7317de76047d82`.
- Последняя A1-404: `CELIKOM-A1-Diagnostics-1797234297133.txt`, SHA-256 `d856a42820d207e0b505268f507d5b8dc4ac7c5a93db1233b2ac726311bbdc5c`, 3,290 строк.

В последней диагностике:
- ACCOUNT_AUTH_TOKEN_HOOK зарегистрирован в CLONE_MAIN и CLONE_PASSPORT;
- ACCOUNT_AUTH_TOKEN_API = 0;
- ACCOUNT_GRANT / ACCOUNT_PICKER = 0;
- ACCOUNT_ADD DENIED = 68;
- ACCOUNT_QUERY = 154;
- ACCOUNT_OWNER OWN_ABSENT / PUBLISHER_PRESENT = 6;
- MASTER_TOKEN_READ / DECRYPT = 0.

Не трактуй DENIED как причину prompt. Не трактуй hook registration как фактический вызов. Не считай отсутствие событий в одном TXT доказательством отсутствия prompt в другой сессии.

## Что уже сделано в A1-405

### 1. Static Passport resource audit

Workflow run **#49257770333** завершился SUCCESS на commit `4a16ba1b53177a46068bf2f9fb067d183825c212`.

Реальный publisher XAPK проверен по SHA. Аудит сравнил baseline и candidate:

**При account-type trial OFF:**
- SyncProvider authority = CLONE_OWNED;
- SyncAdapter authority = CLONE_OWNED;
- Authenticator account type = STOCK_PUBLISHER;
- SyncAdapter account type = STOCK_PUBLISHER;
- crosses stock account boundary = true.

**При account-type trial ON:**
- SyncProvider authority = CLONE_OWNED;
- SyncAdapter authority = CLONE_OWNED;
- Authenticator account type = CLONE_OWNED;
- SyncAdapter account type = CLONE_OWNED;
- crosses stock account boundary = false.

Это реальное несоответствие конфигурации и сильная зацепка. Но это пока static/resource evidence, не доказательство, что именно оно вызвало окно. Не объявляй root cause установленным и не откатывай SyncProvider authority только по совпадению во времени.

### 2. Account-specific tests

В последнем owner workflow до Redroid gate успешно прошли:
- A1-398 witness: 5 tests;
- Passport sync exact: 7;
- A1-405 account audit: 5;
- A1-405 Redroid install helper tests: 4;
- owner build artifact: 19;
- owner diagnostic artifact: 19;
- persistent owner signer: 7;
- Python compile checks — PASS.

Все эти результаты подтверждены в job log. Они проверяют source/test contracts, а не поведение на HONOR 50.

### 3. Owner-signed APK собрана, но не доставлена

В run **#49261173253**, HEAD `55bf1d4771ad0ea2d4b9b2767303741196e01ffd`, build step завершился успешно.

Временный runner output:
- `CELIKOM-A1-405-ACCOUNT-PROMPT-P0-HONOR50-20261214.apk`;
- 71,978,988 bytes;
- SHA-256 `94cb575595d6a8da6fcc769a9f5840336d48d3b100b8d6f4184523fcbd6c4bc8`;
- package `pro.celikom.yandex.nativeclonelab`;
- owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`;
- UPDATE_EXISTING.

**Это не скачиваемая APK для владельца.** Файл существовал только в runner temp. Workflow не дошёл до provenance bundle, encryption, upload и private Draft Release. Не пытайся дать владельцу этот SHA как ссылку или считать сборку принятой.

### 4. Последний Redroid gate — FAILURE / NOT TESTED

Run **#49261173253** завершился FAILURE на шаге запуска native ARM64+ARMv7 Android 13 guest.

- binderfs был подготовлен;
- три попытки контейнера завершились до Android boot;
- причина: `GUEST_EXITED_BEFORE_BOOT`;
- exit code 129;
- OOM = false;
- docker state error = false;
- guest log tail пустой;
- APK в Redroid не устанавливалась;
- process/resumed не проверялись;
- account prompt не тестировался.

Следовательно, Redroid = **NOT TESTED**, не PASS. Это пока сбой test environment, не доказанная ошибка APK.

В build-only report `native_clone_main_75s=false`, `publisher_app_and_clone_can_be_concurrently_installed=false`, `stage_a=NO_GO` — значения, выставленные build-only path без runtime test. Не трактуй их как результат side-by-side installation: она не выполнялась.

## Твоё полноценное ТЗ — что делать дальше

### Этап 1. Проверить текущую точку

1. Получи live HEAD A1-405.
2. Повтори compare с base `7a0c5fb3d7e204a899cc1d09a563fcafc02d7363`.
3. Убедись, что работа осталась в A1-405 и нет чужих изменений.
4. Проверь актуальный статус workflows и не путай текущие запуски с ранними неудачными экспериментами.

### Этап 2. Разобраться с Redroid, не обходя gate

1. Изучи `android/native-yandex-hooklab/ci/native_arm_redroid_boot_only.sh`, image/runtime и host prerequisites.
2. Найди причину exit code 129. Три одинаковых запуска без изменения причины повторять бессмысленно.
3. Проверь минимальный boot path отдельно от APK, сохрани полезные exit metadata и host/container diagnostics без приватных данных.
4. Исправь только test harness/environment, если причина инфраструктурная. Не отключай native gate, не подменяй результат ручным PASS.
5. Добейся реального Android 13 ARM64 boot.
6. Установи точную owner-signed A1-405 APK в чистый Redroid, проверь package/signer, process и resumed foreground activity.
7. Если guest не boot/resume — NOT_TESTED. Если запустился — это только startup/install PASS: чистый Redroid не содержит аккаунт владельца, поэтому Account prompt там всё равно NOT_TESTED.

### Этап 3. Доказать или опровергнуть root cause

1. Продолжи точный diff A1-395/A1-396/A1-397/A1-398/current: APK, outer Manifest, resources.arsc, authenticator.xml, sync-adapter XML, SyncProvider authority, account type, provider/service declarations.
2. Проверь сохранность embedded publisher APK byte-for-byte.
3. Проследи реальный Passport/Auth/AccountManager call graph в clone и embedded Yandex APK.
4. Разбери, почему A1-398 witness зарегистрирован, но owner TXT не содержит `ACCOUNT_AUTH_TOKEN_API`.
5. Отдели отображаемую label «Яндекс Музыка» от фактического requester package/UID.
6. Установи точный API, caller class/method/process и системную Activity на границе grant.
7. Проверь, является ли clone-owned account type resource candidate правильным минимальным исправлением. Не считать его root-cause fix без runtime/call-graph доказательства.
8. Если статического анализа недостаточно — добавь только узкую privacy-safe read-only диагностику на доказанном call site или system-activity boundary. Никаких blanket hooks, polling, accessibility, notification listener, новых permissions и сырых stack traces.

### Этап 4. Исправить только доказанную причину

- Не отключай весь AccountManager bridge.
- Не обходи Android ownership/authenticator checks.
- Не подменяй account, token, password, cookie или auth result.
- Не удаляй аккаунты, не очищай данные/cache, не делай logout/uninstall.
- Не меняй package, signer, target SDK и permissions без доказанного основания.
- Не откатывай A1-395 authority только по временному совпадению.
- Не трогай аудио, MAINLINE-1, A1-404, backend, Firebase/NAV17 и payment.

### Этап 5. CI и одна APK

1. Повторно пройди все account-specific tests.
2. Проверь актуальный account security workflow и запуск `test_a1_398_account_auth_token_witness.py`.
3. Пройди Android 13 Redroid install/resume без suppression/manual exception.
4. Проверь manifest/resources parity и отсутствие побочных изменений.
5. После доказанного исправления собери одну A1-405 owner APK.
6. Package строго `pro.celikom.yandex.nativeclonelab`.
7. Owner signer строго `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
8. Только UPDATE_EXISTING.
9. Проверь source commit, package, signer, version, provenance и SHA-256.
10. Создай private unpublished Draft Release, скачай asset обратно и повторно проверь SHA. Product release не публиковать.

### Этап 6. Один безопасный тест на HONOR 50

Не отправляй владельца проверять APK, пока не готова реальная ссылка на проверенный private Draft Release asset.

У владельца один HONOR 50, и предыдущие повторы prompt уже перегружали телефон. Поэтому:
- один контролируемый тест, без серии повторных запусков;
- оригинальную Яндекс Музыку оставить установленной;
- CELIKOM только UPDATE_EXISTING;
- не очищать данные, не выходить из аккаунта, не удалять Android accounts;
- открыть CELIKOM один раз и наблюдать;
- если prompt появляется — не нажимать «Разрешить», выбрать «Отклонить»; если окна продолжают сыпаться — сразу Force stop CELIKOM, не продолжать тест;
- после стабилизации экспортировать существующий диагностический TXT;
- если prompt не появился — один раз свернуть и вернуть CELIKOM, убедиться, что приложение resumed, экспортировать TXT;
- скриншоты не просить, второй телефон не просить.

### Этап 7. Итог и критерий закрытия

Передай владельцу:
- одну проверенную подписанную A1-405 APK;
- SHA-256 и private Draft Release URL;
- короткую UPDATE_EXISTING инструкцию;
- результат CI/Redroid;
- диагностический TXT и root-cause report.

P0 закрывается только после:
1. доказанного initiator/API/caller/system Activity;
2. минимального причинно обоснованного исправления;
3. account-specific tests + CI PASS;
4. package/signer/provenance/SHA и скачанного asset verification;
5. реального HONOR 50 OWNER PASS;
6. сохранения CELIKOM-сессии и работы оригинальной Яндекс Музыки.

Если приложение не стартовало/resumed или владелец не проверил APK — NOT_TESTED, не PASS. Не заканчивай очередной диагностикой без конкретного результата, но и не называй неподтверждённое исправление готовым.

## Жёсткие запреты

Не менять MAINLINE-1/frozen audio, Start/Stop/Restore, Yandex audio patch, song/current-song UI, кнопки и статусы A1-404, backend, Firebase/NAV17, payment, package identity или signer. Не трогать основную ветку A1-404 и общий NEXT-CHAT.md. Не публиковать product release.

**Конечная цель:** доказать, кто и каким API вызывает Android account prompt, исправить причину, пройти тесты, передать одну рабочую APK и получить реальный PASS на HONOR 50.


## Актуальный checkpoint 14.12.2026 — перед запуском owner build

- Android 13 AOSP path установлен: duplicate authenticator account type → SyncManager `SYNCABLE_NO_ACCOUNT_ACCESS` → `requestAccountAccess()` → системный consent prompt.
- Source XAPK: 1 DEX-bearing APK part, 6 DEX entries. JADX создал 50 335 Java-файлов; один split завершился внутренней ошибкой. Callsite inventory остаётся PARTIAL.
- Найдено 9 прямых AccountManager callsites в `com.yandex.passport.internal.core.accounts`: `addAccountExplicitly` 1, `setPassword` 1, `getPassword` 2, `getAccountsByType` 2, `getAuthenticatorTypes` 2, `removeAccount` 1. Прямых `getAuthToken`, `IAccountManager`, `GrantCredentialsPermissionActivity` и `android.accounts.action.*` references в decompiled inventory не найдено.
- AOSP `getPassword()` не запускает consent prompt: он проверяет владение authenticator и при нарушении выдаёт `SecurityException`.
- Redroid clean Android 13 native ARM64/ARMv7 boot прошёл в runs `49269836694` и `49269915124`. APK не устанавливалась; Account prompt там не тестировался.
- Owner build workflow stale receipt assertion исправлен; следующий commit с marker `[build-only-a1-405]` должен запустить build-only pipeline. Он может создать только private unpublished Draft Release, не публичный релиз.
- После получения проверенного APK владелец тестирует на HONOR 50 по обновлённому manual. Если prompt появляется — только «Отклонить», затем экспорт diagnostics. Не выдавать P0 PASS до проверки владельца.


---

# LATEST HANDOFF CHECKPOINT — 14.12.2026

Это актуальный раздел. Он supersedes более ранние статусы owner build / Redroid в исторических разделах выше.

## Live repository state

- Repository: `manufact-test/nomusic`.
- Branch: `experiment/android-a1-account-prompt-p0-20261214`.
- Base: `7a0c5fb3d7e204a899cc1d09a563fcafc02d7363`.
- Code/test checkpoint before this documentation refresh: `45c0e761b21aad993b296ab849eb6da1376d6177`.
- Compare base → checkpoint: ahead 66 / behind 0 / 19 changed files.
- Compare last owner-build checkpoint `55bf1d4771ad0ea2d4b9b2767303741196e01ffd` → checkpoint: ahead 29 / behind 0 / 15 changed files.
- The compared files are A1-405 workflows, CI/diagnostic scripts and A1-405 docs only. No app runtime source changes. Do not touch A1-404, MAINLINE-1, frozen audio baseline or shared `docs/android/NEXT-CHAT.md`.
- Always fetch live branch HEAD and repeat compare before any new edit.

## Root-cause evidence already obtained

1. Android 13 AOSP `SyncManager` has an account-access consent path: `SYNCABLE_NO_ACCOUNT_ACCESS` can lead to `AccountManagerInternal.requestAccountAccess()` for a SyncAdapter after the app has run.
2. `RegisteredServicesCache` maintains one Authenticator service mapping per account type. A publisher account type collision between original Yandex Music and clone UID is a plausible explanation for the access request.
3. Source XAPK Authenticator and SyncAdapter used publisher account type `com.yandex.passport`. The candidate aligns both to clone-owned type `com.yandex.passport.pro.celikom.yandex.nativeclonelab` and uses clone-owned authority `com.yandex.passport.sync.pro.celikom.yandex.nativeclonelab`.
4. This is a strong framework/root-cause path, but owner runtime proof is still missing. Do not say that the exact HONOR 50 prompt initiator has been proven.
5. Static XAPK inventory is PARTIAL: 1 DEX-bearing APK part, 6 DEX entries, 50,335 Java files, one JADX internal decompile error. Nine AccountManager callsites were found in `com.yandex.passport.internal.core.accounts`; direct `getAuthToken` calls were not found. `getPassword()` itself does not create the user consent prompt.

## Latest owner build attempt — run #49274146950

- Build and account-specific/static gates: PASS.
- Publisher XAPK verification: PASS.
- One owner-signed APK was packaged: package `pro.celikom.yandex.nativeclonelab`, size 71,978,988 bytes, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Runner-only APK SHA-256: `b10285f10b48919277bd1c1f5fc07b6f642a858377faf157b4886ff4baaf17bc`. This is not a downloadable asset. Do not give this SHA as an install link and do not install a runner artifact on HONOR 50.
- Redroid host prerequisites: PASS; clean Android 13 API 33 native ARM64+ARMv7 guest boot: PASS.
- The next install/launch gate returned `HOST_COMMAND_FAILED`. At that time the helper suppressed command stage and exit code. This does **not** prove that APK install itself failed; exact failing command is unknown.
- Cleanup passed. Owner phone was not touched. Provenance/encryption/upload/private Draft Release steps were skipped. No APK was delivered.
- Run: https://github.com/manufact-test/nomusic/actions/runs/49274146950

## Diagnostic improvement and active rerun

Commit `45c0e761b21aad993b296ab849eb6da1376d6177` adds:
- fixed stage labels for APK badging, signature verification, guest API/ABI queries, APK copy, install, package-path check, publisher-absence check, launch, Activity and process checks;
- safe failure reasons with stage and exit code only;
- no raw command stdout/stderr, sensitive command arguments or account data in logs;
- unit tests proving stage-specific error reporting and no stderr leakage.

Owner build rerun: https://github.com/manufact-test/nomusic/actions/runs/49277369062

At the time this handoff checkpoint was written, run #49277369062 was still in progress. Its build and account-specific/static test steps had passed; publisher source verification and host package preparation had passed; the package step was in progress. **The next chat must re-fetch this run and inspect the final job log before claiming any further PASS.**

## Exact next tasks

1. Fetch live branch HEAD and compare again. Do not assume checkpoint SHA is still HEAD.
2. Inspect run #49277369062 to completion. Record build/static test, package/signature, Redroid host boot, and install/resume statuses separately.
3. If Redroid install helper fails, read the new stage-specific reason. Fix only the actual failing host/guest command or gate. Do not disable checks, force PASS or change the Android app to make CI green without evidence.
4. If the install gate passes, verify the report states API 33, native ARM64, package installed, clone process present, foreground/resumed after settle, and no known grant Activity. This is **only clean-guest install/startup PASS**.
5. Clean Redroid has no owner's Yandex account and no original publisher app; therefore account-access prompt is **NOT_TESTED** there even if the install gate passes.
6. Only after all provenance gates pass, let workflow create a private unpublished Draft Release. Verify downloaded asset package, signer, size and SHA-256 again. Public release/publishing is forbidden.
7. Only then give owner the real private asset URL + SHA and request one bounded UPDATE_EXISTING test on HONOR 50. Keep original Yandex Music installed; do not clear CELIKOM data/cache, logout or change Android accounts. If prompt appears, press only «Отклонить», then Force stop CELIKOM and export diagnostic TXT. Do not grant access.
8. Close P0 only after owner confirms no prompt across the bounded test, CELIKOM session is intact, original Yandex Music still works, and diagnostic TXT is reviewed.

## Current acceptance status

- Framework SyncManager account-access path: IDENTIFIED.
- Exact owner-device prompt initiator/caller: NOT YET PROVEN.
- Clone-owned account type/authority candidate: BUILT; owner runtime effect NOT YET PROVEN.
- Build/package/signer: PASS in run #49274146950.
- Redroid Android 13 boot: PASS in run #49274146950.
- Redroid install/resume: FAILED with unclassified `HOST_COMMAND_FAILED` in run #49274146950; diagnostic rerun #49277369062 pending at checkpoint.
- Private Draft Release / verified download: NOT CREATED.
- HONOR 50 runtime: NOT TESTED.
- P0: **OPEN**.


## LATEST UPDATE AFTER REDROID MONKEY FAILURE — 14.12.2026

This section supersedes the earlier checkpoint that described run #49277369062 as still running.

### Run #49277369062 result

- Gradle build: PASS.
- A1-405 account-specific/static tests: PASS.
- Publisher source XAPK verification: PASS.
- Owner APK packaging and signer verification: PASS.
- Clean Redroid Android 13 API 33 native ARM64+ARMv7 boot: PASS.
- APK copy/install (pm install -r) and package path verification succeeded.
- Exact safe reason: APP_LAUNCH_COMMAND_FAILED_RC_255 from /system/bin/monkey -p pro.celikom.yandex.nativeclonelab 1.
- Because the helper aborts on this nonzero command, process and resumed-activity checks did not run. Do not claim app startup/resume PASS.
- Cleanup PASS; owner phone untouched; provenance/encryption/upload/private Draft Release steps skipped.
- Run URL: https://github.com/manufact-test/nomusic/actions/runs/49277369062

### Change after that failure

Commit 45d7703314e4d4bd76ab89abcaa4361f02a48ff2 changes only A1-405 Redroid CI helper/tests:
- read launchable activity from the exact APK's aapt dump badging output;
- fail closed if no launchable activity is found;
- launch explicitly with am start -W -n package/activity rather than Monkey;
- require Status: ok before continuing to foreground/process settle checks;
- add tests for launchable-activity extraction.

New run #49278280768: https://github.com/manufact-test/nomusic/actions/runs/49278280768

At this documentation checkpoint the run is in progress at the CELIKOM Gradle build step. Re-fetch its final status and job logs. If it passes, verify install, package path, am start, process present and resumed activity after settle. A Redroid pass is still only install/startup validation; account prompt remains NOT_TESTED there.

### Current state

- Framework SyncManager account-access path: identified.
- Exact owner-device requester/caller: not yet proven.
- Clone-owned account type/authority candidate: built; effect on real owner account not proven.
- Build/package/signer: PASS in completed runs.
- Clean Redroid Android 13 boot: PASS in completed runs.
- Redroid install/package path: PASS in run #49277369062.
- Foreground/resume: NOT TESTED after Monkey returned RC 255; direct launch rerun pending.
- Private Draft Release: NOT CREATED.
- HONOR 50 runtime: NOT TESTED.
- P0: OPEN.


## LATEST UPDATE AFTER FIXTURE CORRECTION — 14.12.2026

### Run #49278280768 result

- Gradle build: PASS.
- Account-specific/static gate: FAIL due one new unit-test fixture. The test string contained two backslashes before n in the Python source, so it produced a literal backslash-n instead of a line break. The launchable activity parser therefore returned None.
- This is a test-fixture defect only. The Redroid and APK package/install steps were skipped; no runtime result was produced.
- Run URL: https://github.com/manufact-test/nomusic/actions/runs/49278280768

### Fix and active rerun

Commit 6dad66836a8e51afce7abc2531a05543f267ec84 changes only the A1-405 test fixture so the Python test input contains an actual newline escape.

New owner build run #49279111769: https://github.com/manufact-test/nomusic/actions/runs/49279111769

At this checkpoint:
- Gradle build: PASS.
- A1-405 account-specific/static tests: PASS.
- Publisher source XAPK verification: PASS.
- Host APK signing/package tools: preparation in progress.
- APK package, Redroid boot/install/launch and private Draft Release: not yet completed.

The next chat must inspect #49279111769 to completion. If it reaches Redroid, require package install, package path, explicit am start -W result, clone process present, resumed activity after settle, and cleanup. A Redroid pass remains only install/startup validation; account prompt remains NOT_TESTED there.

### Current acceptance status

- Framework SyncManager account-access path: identified.
- Exact owner-device requester/caller: not yet proven.
- Clone-owned account type/authority candidate: built; real owner-account effect not proven.
- APK build/package/signer: PASS in completed earlier runs.
- Redroid Android 13 boot: PASS in completed earlier runs.
- Redroid APK install/package path: PASS in run #49277369062.
- Foreground/resume: NOT TESTED.
- Direct am start rerun: #49279111769 in progress.
- Private Draft Release: NOT CREATED.
- HONOR 50 runtime: NOT TESTED.
- P0: OPEN.


## LATEST UPDATE — RUN #49279111769 / PACKAGE MANAGER ACTIVITY RESOLUTION

Run #49279111769: https://github.com/manufact-test/nomusic/actions/runs/49279111769

PASS:
- Gradle build.
- A1-405 account-specific/static tests, including all 8 Redroid helper tests.
- Publisher source XAPK verification.
- Owner APK packaging and persistent owner signer verification.
- Clean Android 13 API 33 native ARM64+ARMv7 Redroid boot.

FAIL / NOT TESTED:
- Helper stopped with LAUNCHABLE_ACTIVITY_MISSING while parsing aapt dump badging output.
- This occurred inside _verify_apk before APK copy or pm install. APK was NOT installed in this run.
- Foreground launch/resume NOT TESTED.
- Cleanup PASS; provenance/encryption/upload/private Draft Release skipped.

Next exact implementation task:
1. Do not guess or hardcode the activity class.
2. Remove reliance on aapt launchable-activity metadata.
3. After pm install and package path check, ask Android 13 PackageManager to resolve MAIN + LAUNCHER for exactly pro.celikom.yandex.nativeclonelab using cmd package resolve-activity (or query-activities) with brief/components output.
4. Parse only a returned component whose package prefix is exactly pro.celikom.yandex.nativeclonelab. If none resolves, fail closed with a distinct safe status.
5. Launch the resolved component with am start -W -n; require Status: ok; then verify clone process and resumed activity after settle.
6. Re-run all A1-405 tests, build, source verification, signer/package, Redroid boot/install/launch and cleanup.
7. Do not create Draft Release unless all gates pass.

Current P0 state:
- Framework SyncManager account-access path identified; exact owner-device requester/caller not proven.
- Clone-owned account type/authority candidate built; owner runtime effect not proven.
- Prior Redroid install/package path pass in #49277369062.
- Latest #49279111769 did not install APK because launch activity metadata was absent.
- Private Draft Release: NOT CREATED.
- HONOR 50: NOT TESTED.
- P0: OPEN.

---

## Current continuation point — 2026-12-14

Do not restart the investigation. The PackageManager helper fix is implemented and has passed on Android 13 Redroid. Actual resolved component:
\`pro.celikom.yandex.nativeclonelab/ru.yandex.music.main.MainScreenActivity\`.

Latest code/workflow commit: \`3431a19067b25d1a194f9221d2139397252a14eb\`.

The owner build-only run #49285578454 attempt 2 passed Gradle, A1-405 tests, publisher XAPK verification, owner APK packaging/signature, Redroid boot/install/start/resume, no Grant Activity, cleanup, provenance and encrypted artifact upload. The final Draft Release step failed with HTTP 403 because GITHUB_TOKEN had Contents: write but lacked Workflows: write for the release operation on a branch with workflow-file changes.

Next action from owner: add repository Actions secret \`CELIKOM_A1_RELEASE_TOKEN\` containing a fine-grained token scoped only to \`manufact-test/nomusic\` with Contents: read/write and Workflows: read/write. Do not send the token value in chat. Then change the release step to use that secret and run a fresh full owner workflow. The workflow must create an unpublished Draft Release, download the APK asset back, and verify SHA-256, package and signer.

Encrypted artifact \`celikom-a1-405-owner-test-encrypted\` (ID \`16750793472\`) exists, but is not the verified installable APK asset. No Draft Release exists. Owner phone remains untouched. Account prompt is NOT_TESTED. P0 OPEN.

