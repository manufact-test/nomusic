# A1-405 — отдельное расследование и исправление Android Account / Passport prompt

Дата: 14.12.2026  
Статус на 14.12.2026 (после пяти owner-build/Redroid попыток): **OPEN / ANDROID 13 SYNCMANAGER CONSENT PATH IDENTIFIED, OWNER ROOT CAUSE NOT YET PROVEN / CLONE-OWNED ACCOUNT-TYPE + SYNC-AUTHORITY CANDIDATE BUILT / OWNER APK BUILD+SIGNER PASS IN PRIOR RUNS / REDROID ANDROID 13 ARM64+ARMv7 BOOT PASS / APK INSTALL+PACKAGE PATH PASS IN RUN #49277369062 / DIRECT AM START NOT TESTED: RUN #49279111769 FAILED CLOSED AT LAUNCHABLE_ACTIVITY_MISSING BEFORE APK INSTALL / NEXT FIX: RESOLVE ACTIVITY VIA ANDROID PACKAGE MANAGER / PRIVATE DRAFT NOT CREATED / HONOR 50 NOT TESTED**.

## 0. Назначение и границы

Это отдельная P0-задача CELIKOM Android A1. Она не является частью A1-404 current-song UI.

Цель: установить, какой именно компонент и вызов вызывает повторяющееся системное окно Android, связанное с доступом к аккаунту Яндекса, номеру телефона, email или другому аккаунтному ресурсу; устранить только доказанную ошибочную инициацию запроса, сохранив законное владение аккаунтами Android, существующую CELIKOM-сессию и оригинальную Яндекс Музыку.

Владелец использует один HONOR 50 / Android 13. Другого телефона нет. Старые окна уже закрыты, новые скриншоты недоступны. **Не просить владельца искать или повторно присылать старые скриншоты. Не требовать второй телефон.** Сначала выполнить статический аудит и анализ уже имеющихся диагностик. Только если без runtime evidence нельзя доказать инициатора, подготовить одну целевую diagnostic APK с простым сценарием для того же HONOR 50.

Не считать задачу закрытой только потому, что окно не появилось в одной короткой сессии. Не считать регистрацию hook доказательством того, что вызов был перехвачен.

## 1. Репозиторий и изоляция параллельной работы

Основной репозиторий: manufact-test/nomusic.

Основная ветка A1: experiment/android-a1-metrica-init-state-observer-arm13-20261112.

Отдельная ветка этой задачи: experiment/android-a1-account-prompt-p0-20261214.

Ветка A1-405 создана от актуального на момент передачи HEAD основной ветки:
7a0c5fb3d7e204a899cc1d09a563fcafc02d7363
Коммит был только handoff/build-only для A1-404; runtime source в нём не менялся.

Перед началом работы обязательно получить live HEAD A1-405 и проверить diff от base commit. Не считать приведённый SHA текущим HEAD после начала работы.

**Почему отдельная ветка обязательна:** A1-404 и A1-405 могут затронуть общий файл ExitCallsiteWitness.java. Не работать одновременно в одной ветке и не перезаписывать изменения другого чата. Не переносить изменения A1-405 в основную ветку автоматически. После завершения обеих задач провести отдельный 3-way review общего файла и только затем интегрировать.

## 2. Историческая последовательность — только подтверждённые факты

### A1-395 — первое зафиксированное появление проблемы

Документ: docs/android/A1-395-PACKAGE-AUTHORITY-FIX-HANDOFF-20261213.md.

Build commit:
a1a746a0a8e5f5e328df589c53921c7a1a8db6bf

В A1-395 workflow впервые включил:
- CELIKOM_A1_PASSPORT_SYNC_TRIAL = 1;
- CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL = 0.

Функция _repair_only_owned_passport_sync() меняет ровно одну clone-owned строку в outer resources.arsc:
- было: com.yandex.passport.sync.ru.yandex.music;
- стало: com.yandex.passport.sync.pro.celikom.yandex.nativeclonelab.

При этом account-type resource trial оставался выключен. Встроенный publisher APK assets/lspatch/origin.apk сохранялся byte-for-byte. Это изменение authority собственного Sync Provider клона, а не изменение токенов, аккаунтов или account type.

**Владелец сообщил, что после установки A1-395 появились системные запросы доступа.** Это важная временная связь, но пока не доказательство причинности.

A1-395 отклонена владельцем. Её APK повторно не устанавливать и не просить владельца использовать её для теста.

### A1-396 — временное отсутствие prompt не является доказанным исправлением

Владелец сообщал, что на одном тесте A1-396 запросов к телефону/аккаунту не увидел и предположил, что проблема исправлена. Он закрыл вопрос только до возможного повторения. Это не полноценный regression PASS и не доказывает, что причина устранена.

Инструкция того теста: docs/android/A1-396-HONOR50-OWNER-MANUAL-TEST-RU.txt.

### A1-397 — prompt вернулся

Документ: docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md.

После A1-397 владелец снова увидел системное окно доступа к аккаунту Яндекса. Владелец не подтверждал, что хочет предоставлять неизвестный доступ.

По source comparison, функциональные изменения A1-397 затрагивали NativeCurrentSong.java и верхнеуровневую song/FileInfo correlation в ExitCallsiteWitness.java. AccountManager/Passport bridge не был функционально переписан A1-397 и уже существовал в A1-396 runtime baseline. Поэтому нельзя автоматически объявлять A1-397 причиной повторного окна.

### A1-398 — добавлен read-only witness, но инициатор не пойман

Документ: docs/android/A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md.

Runtime commit:
3a3c1f33e590392cda2b3343ee3a6efca072f4b7

Добавлен read-only witness для AccountManager.getAuthToken(...) и getAuthTokenByFeatures(...). Реальный вызов проходит через chain.proceed() без подмены результата. Witness ограничен 32 событиями и фиксирует API overload, process, категорию account type, requester package constant и первый Yandex caller class/method из ограниченного stack scan.

Но A1-399 прямо фиксирует:
- реальных runtime-событий нового witness на момент handoff не было;
- ARM13 Redroid clone startup/resumed gate был NO_GO, поэтому отсутствие события в таком прогоне не доказывает отсутствие вызова;
- точный API/caller, который запускает системное окно, не установлен.

### Повторение 14.12.2026

Владелец сообщил, что системный prompt снова появился и ничем не отличался от ранее присланных окон. Историческое описание владельца:
- системное окно Android, в котором фигурировали «Яндекс Музыка» и «Яндекс»;
- последовательные запросы, описанные как доступ к номеру телефона, затем email и затем ещё один доступ;
- в одном из прежних окон отображался российский номер, который владелец прямо назвал не своим и не номером CELIKOM.

Точная дословная строка каждого окна и точный класс Activity не сохранены. Не придумывать их. В последнем эпизоде владелец был вынужден закрыть окно одним из предложенных действий из-за сильной нагрузки на телефон; принял он или отклонил конкретный запрос — не зафиксировано. Не делать предположений о том, какое согласие уже выдано.

Важно: пользовательское описание «запрос на телефон/email» само по себе не доказывает, что это Android runtime permission READ_PHONE_STATE/READ_CONTACTS. Это может быть account credential grant, account picker, sync/authenticator flow или другой системный экран. Точный класс и API надо установить.

## 3. Уже имеющиеся диагностики

### 3.1 A1-397 owner diagnostic

Файл: CELIKOM-A1-Diagnostics-1797180581687.txt  
Размер: 244,637 bytes; 2,706 строк.  
SHA-256:
564eeb51ad5d58c1a08e4e575882aaa51dda03a8675e7aaffa7317de76047d82

Счётчики, приведённые в A1-398:
- ACCOUNT_BRIDGE / QUERY / STOCK_TO_OWN: 48;
- ACCOUNT_BRIDGE / CONSTRUCTOR / STOCK_TO_OWN: 48;
- ACCOUNT_ADD / CLONE_OWN / DENIED: 96;
- ACCOUNT_QUERY / PUBLISHER_TYPE / ZERO: 192;
- ACCOUNT_QUERY / CLONE_OWN / ZERO: 6;
- ACCOUNT_REGISTRY / ANDROID / RETURN: 102;
- ACCOUNT_OWNER: 6 событий OWN_ABSENT / PUBLISHER_PRESENT;
- MASTER_TOKEN_HOOK и MASTER_TOKEN_DECRYPT_HOOK были зарегистрированы;
- фактических MASTER_TOKEN_READ и MASTER_TOKEN_DECRYPT в этом TXT: 0.

### 3.2 Последний доступный A1-404 owner diagnostic

Файл: CELIKOM-A1-Diagnostics-1797234297133.txt  
Размер: 321,145 bytes; 3,290 строк.  
SHA-256:
d856a42820d207e0b505268f507d5b8dc4ac7c5a93db1233b2ac726311bbdc5c

Файл уже был предоставлен владельцем и находится в текущей истории/передаче. Не просить владельца повторно собирать этот же TXT, если он доступен.

Проверка самого файла показала:
- ACCOUNT_AUTH_TOKEN_HOOK зарегистрирован в CLONE_MAIN и CLONE_PASSPORT;
- ACCOUNT_AUTH_TOKEN_API: 0 событий;
- ACCOUNT_GRANT: 0 событий;
- ACCOUNT_PICKER: 0 событий;
- ACCOUNT_ADD: 68 событий CLONE_OWN / DENIED;
- ACCOUNT_QUERY: 154 события;
- ACCOUNT_OWNER: 6 событий OWN_ABSENT / PUBLISHER_PRESENT;
- MASTER_TOKEN_READ: 0;
- MASTER_TOKEN_DECRYPT: 0;
- MASTER_TOKEN_HOOK / MASTER_TOKEN_DECRYPT_HOOK регистрации присутствуют.

**Интерпретация:** witness registration подтверждён, но в этой конкретной диагностической сессии не зафиксировано ни одного вызова getAuthToken/getAuthTokenByFeatures и ни одного события grant/picker. Это не доказывает, что prompt не вызывался в другой момент или что witness покрывает фактический call path. 68 DENIED и 154 QUERY подтверждают активность account bridge, но не доказывают, что именно addAccountExplicitly вызвал системное окно. Не объявлять DENIED непосредственной причиной.

Оба диагностических TXT содержат приватные runtime сведения. Не добавлять сырые файлы в публичный GitHub. В GitHub хранить только безопасные агрегаты, enum и результаты тестов.

## 4. Текущее состояние исходного кода

Основной файл:
android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java

Подтверждённые константы:
- PACKAGE = pro.celikom.yandex.nativeclonelab;
- STOCK_ACCOUNT_TYPE = com.yandex.passport;
- OWN_ACCOUNT_TYPE = com.yandex.passport.pro.celikom.yandex.nativeclonelab;
- Passport process = PACKAGE + ":passport".

В существующем installCloneAccountTypeBridge():
- hook Account(String,String) remaps только STOCK_ACCOUNT_TYPE → OWN_ACCOUNT_TYPE;
- AccountManager.getAccountsByType(STOCK_ACCOUNT_TYPE) направляется на OWN_ACCOUNT_TYPE;
- addAccountExplicitly(...) вызывает настоящий API через chain.proceed(), наблюдает только результат/категорию и не подменяет его;
- getAuthenticatorTypes() наблюдается;
- getPassword(account) наблюдается только для clone-owned account;
- устанавливается read-only installAccountAuthTokenRequestWitness().

В getAuthToken witness:
- перехватываются getAuthToken и getAuthTokenByFeatures;
- реальный вызов проходит через chain.proceed();
- не используется chain.setResult;
- не подменяются account, token, password, permissions или return value;
- записывается ограниченный набор безопасных категорий и caller class/method.

В A1-398 добавлен также CI gate helper:
android/native-yandex-hooklab/clone_native_arm13_redroid_gate.py
Он пытается классифицировать resumed Activity:
- GrantCredentialsPermissionActivity → ACCOUNT_GRANT;
- ChooseTypeAndAccountActivity / ChooseAccountActivity → ACCOUNT_PICKER.

Но это наблюдение делается в disposable CI/Redroid snapshot и не даёт само по себе связи конкретного AccountManager API с конкретным системным окном на HONOR 50.

Текущая проверка исходников показала:
- файл android/native-yandex-hooklab/ci/test_a1_398_account_auth_token_witness.py существует;
- текущий .github/workflows/android-a1-account-ui-security-contract.yml содержит inline source assertions по witness;
- отдельный test_a1_398_account_auth_token_witness.py в текущем workflow явно не вызывается. Следующий чат должен перепроверить live HEAD и исправить интеграцию теста, если gap сохранился.

Исторические запуски account UI contract:
- #49146178734 — IndexError;
- #49146244425 — IndentationError, line 297.
Это исторические результаты. Текущий workflow-файл в передаваемом source выглядит с исправленной структурой/отступами; не утверждать, что старые ошибки продолжают существовать. Повторно запустить актуальный workflow и зафиксировать фактический результат.

## 5. Главная неизвестность

Нужно доказать всю цепочку:

1. Кто инициирует запрос: CELIKOM main process, CELIKOM :passport process, оригинальный Yandex package, authenticator/SyncAdapter, Android system service или иной компонент.
2. Какой точный API/call site запускает системное окно.
3. Какой Android system Activity/component отображается: credential grant, account picker, runtime permission или иной экран.
4. Какой account type / authenticator / SyncProvider authority задействован — только в безопасной категории, без записи account name/телефона/email.
5. Почему окно появляется в одной версии/сценарии, пропадает в другом и затем возвращается.
6. Является ли причиной неправильная конфигурация clone-owned SyncProvider authority, существующий AccountManager bridge, вызов Passport SDK, оригинальный Yandex caller, старое системное состояние HONOR 50 или комбинация факторов.

Не путать:
- отображаемую Android подпись «Яндекс Музыка» с фактическим package/UID инициатора;
- регистрацию hook с фактическим вызовом;
- AccountManager.addAccountExplicitly DENIED с вызовом, открывшим grant UI;
- регистрацию master-token hooks с фактическим чтением/дешифрованием токена;
- отсутствие события в неуспешном CI startup с доказательством отсутствия вызова.

## 6. Обязательный порядок расследования

### Этап A — контрольная точка и исторический diff

1. Получить live HEAD ветки A1-405 и убедиться, что он основан на 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363.
2. Сравнить функциональные изменения A1-394 → A1-395 → A1-396 → A1-397 → A1-398 → текущий runtime.
3. Отдельно вывести таблицу: commit/version, changed files, account/manifest/resource changes, owner prompt observation, доказанность.
4. Не считать только совпадение по времени доказательством причины.

### Этап B — APK / Manifest / resources audit

Используя уже существующие CI artifacts/releases и pinned original Yandex inputs, если они доступны:
1. Сравнить A1-395, A1-396, A1-397 и актуальный clone APK без установки старых APK на HONOR 50.
2. Проверить outer AndroidManifest.xml, resources.arsc, authenticator.xml, sync-adapter XML, SyncProvider component/authority, authenticator service, declared permissions и package ownership.
3. Сравнить embedded assets/lspatch/origin.apk с исходным publisher APK и подтвердить byte-for-byte сохранность.
4. Проверить точные значения STOCK_ACCOUNT_TYPE / OWN_ACCOUNT_TYPE и фактическую конфигурацию clone authenticator. Не выводить состояние только из environment variable.
5. Установить, какие именно ресурсы и компоненты менялись между A1-394 и A1-395, и сохранялись ли они в A1-396/A1-397/A1-404.
6. Не публиковать APK или приватные artifacts. Не переустанавливать A1-395/A1-396/A1-397 на HONOR 50.

### Этап C — статический call graph

1. Проследить все существующие Passport/Auth/AccountManager/SyncAdapter entry points в точной версии встроенного Yandex APK и clone process.
2. Проследить вызовы AccountManager, которые могут инициировать credential grant, account picker, authenticator setup или sync:
   - getAuthToken / getAuthTokenByFeatures;
   - addAccount / confirmCredentials / updateCredentials;
   - getAccountsByType / getAccountsByTypeAndFeatures;
   - getPassword / peekAuthToken / invalidateAuthToken;
   - authenticator / SyncAdapter / ContentResolver paths;
   - любые реально найденные дополнительные методы.
3. Не добавлять hook на все методы подряд. Сначала доказать конкретный путь по DEX/call graph/manifest/resource.
4. Определить фактический package/class/method и процесс, а не только отображаемую label.
5. Проверить, кто владеет соответствующим authenticator и SyncProvider authority. Android ownership не обходить.
6. Разделить три разных класса системных окон: credential grant, account picker и runtime permission. Не подменять одно другим в отчёте.

### Этап D — минимальная read-only диагностика, только если она действительно нужна

Если статический аудит не даёт точного initiator:
1. Проверить, может ли существующий A1-398 witness поймать реальный API call.
2. Проверить, почему в последнем owner TXT есть hook registration, но нет ни одного ACCOUNT_AUTH_TOKEN_API.
3. Проверить, почему CI resumed-Activity witness не даёт корреляции к API call и был ли clone process реально запущен в том тесте.
4. Добавить только минимальный event на доказанном call site либо на доказанном system-activity boundary. Не добавлять blanket AccountManager hooks, polling, accessibility, notification listener, новые permissions или фоновые observers.
5. Логировать только:
   - API/method enum;
   - CLONE_MAIN / CLONE_PASSPORT / PUBLISHER / SYSTEM category;
   - безопасную package/class/method category;
   - account type category (CLONE_OWN / PUBLISHER_TYPE / OTHER_TYPE);
   - event sequence / phase / result category;
   - resumed Activity class category, если она достоверно доступна.
6. Не логировать account name, phone, email, raw UID, authToken, password, cookie, Bundle contents, extras, полный stack trace или любые пользовательские секреты.
7. Сохранить исходное поведение: только pass-through chain.proceed(); никакой подмены результата, исключения, account, token, permission или ownership.
8. Если нужна owner diagnostic APK, собрать один промежуточный PRIVATE DIAGNOSTIC APK с тем же package, постоянной подписью и UPDATE_EXISTING. Владелец использует только свой HONOR 50. Дать ему 3–4 коротких шага; не просить скриншоты и не просить намеренно вызывать grant. При повторном prompt — не разрешать доступ, выбрать отказ/закрытие без выдачи grant, после стабилизации экспортировать существующую диагностику и отправить TXT.
9. Если diagnostic APK не нужна, не создавать её «для галочки». Переходить к минимальному исправлению, опираясь на доказанный source/binary path.

## 7. Исправление — только после доказательства причины

Разрешено:
- исправить конкретный неверный вызов или конфигурацию clone-owned компонента;
- исправить только доказанное несоответствие собственного SyncProvider/Authenticator resource;
- удалить конкретную ошибочную инициацию credential grant, если доказано, что она не нужна для CELIKOM и вызывает нежелательное окно;
- добавить узкий тест, который гарантирует, что исправленный call path не запускает этот запрос;
- сохранить необходимую CELIKOM account/session functionality и корректный Android ownership.

Запрещено:
- отключать весь AccountManager bridge наугад;
- обходить Android account ownership / authenticator signature checks;
- подменять account type, publisher account, password, master token, authToken, cookie или успешный auth result;
- автоматически нажимать Allow/Confirm/Continue;
- подавлять системное окно, не исправив инициатора;
- удалять/пересоздавать Android accounts;
- очищать app data/cache, делать logout/uninstall или менять аккаунты владельца;
- менять package identity, signer, target SDK, permissions или manifest без доказанного основания;
- переписывать весь Passport SDK или оригинальный Yandex APK;
- менять backend, платежи, Firebase/NAV17 или unrelated UI.

Не откатывать A1-395 SyncProvider authority fix только потому, что prompt впервые наблюдался после A1-395. Сначала доказать, что конкретно этот authority/SyncAdapter path инициирует окно и что безопасная альтернативная конфигурация сохраняет работу.

## 8. Обязательные тесты и CI

1. Выполнить test_a1_398_account_auth_token_witness.py и включить его в актуальный account security workflow.
2. Проверить static/pass-through контракт: оригинальный API вызывается ровно один раз; нет setResult/credential substitution/ownership bypass.
3. Добавить behavioral tests для найденного call path: ожидаемый вызов/неожиданный вызов, процесс, тип аккаунта, результат, grant activity correlation.
4. Проверить manifest/resources parity для original publisher и clone. Оригинальные APK/splits не меняются.
5. Запустить актуальный android-a1-account-ui-security-contract workflow; старые IndexError/IndentationError не считать текущим результатом.
6. Проверить Android 13 disposable Redroid/ARM13 только как технический тест. Если clone не стартовал или не resumed, отсутствие prompt — NOT_TESTED, не PASS.
7. Сохранить отдельные результаты для source tests, CI workflow и реального HONOR 50. Не смешивать их.
8. Не запускать unrelated A1-404 song/UI tests как условие этой отдельной задачи, кроме проверок отсутствия побочных изменений в общем файле.

## 9. Финальная APK и проверка владельцем

После доказанного root cause, минимального исправления и обязательных CI gates:
1. Собрать одну финальную A1-405 owner-test APK через существующий owner build-only path.
2. Package: pro.celikom.yandex.nativeclonelab.
3. Owner signer SHA-256 должен оставаться:
   048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf
4. Только UPDATE_EXISTING. Не fresh install.
5. Проверить source commit, package, signer, ABI, asset provenance и SHA-256. Скачать APK обратно из private Draft Release и повторно сверить SHA-256.
6. Product release не публиковать.
7. Передать владельцу APK и короткий HONOR 50 checklist из отдельного файла.

На HONOR 50:
- оригинальная Яндекс Музыка остаётся установленной;
- CELIKOM устанавливается поверх текущей версии;
- данные CELIKOM, сессия и системные аккаунты не удаляются;
- обычное открытие CELIKOM и штатное использование не должны вызывать нежелательный account/phone/email grant prompt;
- CELIKOM и оригинальная Яндекс Музыка должны продолжать работать в рамках существующей архитектуры.

Если prompt повторится:
- не выдавать неизвестный доступ;
- если доступен безопасный «Отклонить» — выбрать его; иначе закрыть окно без подтверждения;
- после стабилизации телефона экспортировать существующий диагностический TXT;
- не требовать скриншот, если его нет;
- задача остаётся FAIL, пока причина не найдена и исправление не подтверждено.

## 10. Условия завершения

A1-405 можно закрыть только когда одновременно:
- конкретный инициатор/API/system component установлен и документирован;
- объяснено, почему prompt возвращался после временного отсутствия на A1-396;
- исправление минимально и не обходит Android ownership;
- тесты доказывают, что нежелательный grant path не запускается;
- account-specific CI проходит без suppression/manual exception;
- финальная APK проверена по package/signature/provenance/SHA;
- владелец выполнил UPDATE_EXISTING на HONOR 50 и подтвердил отсутствие prompt при обычном сценарии;
- существующая CELIKOM-сессия и оригинальная Яндекс Музыка сохранили работоспособность.

CI PASS без реального owner retest не закрывает задачу. Если точная причина пока не доказана, честный статус — OPEN; не объявлять проблему решённой.

## 11. Что передать в конце

- Root-cause report: точный инициатор, API, process, package/class, system Activity, account/authenticator/SyncProvider resource path.
- Таблица A1-395/A1-396/A1-397/A1-398/current с доказанными изменениями.
- Минимальный fix commit и полный diff.
- Результаты всех account-specific tests и CI.
- Если требовалось — diagnostic APK, её SHA и owner TXT; иначе объяснить, почему дополнительная диагностика не понадобилась.
- Одна финальная подписанная A1-405 APK, SHA-256, private Draft Release URL и короткая инструкция UPDATE_EXISTING.
- Обновлённые A1-405 specification, owner checklist и handoff.
- Никаких изменений общего NEXT-CHAT.md до согласованной интеграции с A1-404.


## 12. Checkpoint A1-405 — 14.12.2026, после source audit и owner build attempt

Этот раздел обновляет исходный handoff status. Он не отменяет требования к доказательству root cause и реальному HONOR 50 OWNER PASS.

### 12.1 Новое визуальное свидетельство от владельца

14.12.2026 владелец нашёл и приложил старый скриншот окна. Повторно просить его присылать скриншот не нужно — он уже есть в текущем разговоре.

На изображении видны:
- заголовок Android UI: «Запрос доступа»;
- текст: «Одному или нескольким приложениям требуется разрешение на доступ к вашему аккаунту сейчас и в дальнейшем»;
- элементы списка: «Яндекс Музыка» и «Яндекс»;
- у второго элемента показаны телефоноподобная строка и внутренний идентификатор; значения в документации намеренно не воспроизводятся;
- вопрос «Разрешить доступ?» и системные действия «Отклонить» / «Разрешить».

Это подтверждает, что наблюдаемое окно относится к системному предоставлению доступа к Android account, а не просто к обычному экрану входа внутри CELIKOM. По внешнему виду оно согласуется с credential grant UI. Однако сам скриншот **не доказывает точный Activity class, вызывающий Java API, requester package/UID или caller method**. Не объявлять GrantCredentialsPermissionActivity доказанным без runtime/system-boundary evidence.

### 12.2 Подтверждение изоляции ветки

Репозиторий: `manufact-test/nomusic`  
Ветка: `experiment/android-a1-account-prompt-p0-20261214`  
Base: `7a0c5fb3d7e204a899cc1d09a563fcafc02d7363`  
Последний подтверждённый workflow HEAD: `55bf1d4771ad0ea2d4b9b2767303741196e01ffd`.

GitHub compare base...HEAD:
- status: ahead;
- ahead_by: 37;
- behind_by: 0;
- changed files: 12.

В diff нет изменения `ExitCallsiteWitness.java` и нет изменения runtime Java AccountManager bridge. На этом checkpoint добавлены source-audit/build/test/workflow/documentation изменения; account-type candidate реализуется build-time resource trial. Перед продолжением всё равно получить live HEAD и повторить compare — не полагаться на этот SHA, если ветка уже продвинулась.

### 12.3 Что именно доказал source audit

Workflow: `CELIKOM A1-405 Passport account-prompt source audit`, run **#49257770333**, head `4a16ba1b53177a46068bf2f9fb067d183825c212`, conclusion SUCCESS.

Аудит проверил реальные resource references publisher XAPK и две конфигурации candidate:

**Baseline при CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL=0:**
- SyncProvider authority: CLONE_OWNED;
- SyncAdapter authority: CLONE_OWNED;
- Authenticator account type: STOCK_PUBLISHER;
- SyncAdapter account type: STOCK_PUBLISHER;
- expected_final_crosses_stock_account_boundary: true.

**Candidate при CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL=1:**
- SyncProvider authority: CLONE_OWNED;
- SyncAdapter authority: CLONE_OWNED;
- Authenticator account type: CLONE_OWNED;
- SyncAdapter account type: CLONE_OWNED;
- expected_final_crosses_stock_account_boundary: false.

Аудит также подтвердил наличие Authenticator/SyncProvider/SyncAdapter components и использование resource references, а не произвольных literal strings. Оба режима используют один и тот же publisher XAPK с проверенным SHA-256.

**Вывод:** обнаружено реальное несоответствие baseline-конфигурации: clone-owned authority сочетался со stock publisher account type. Candidate выравнивает ownership-конфигурацию. Это сильная и конкретная техническая зацепка, но пока только static/resource proof. Она **не доказывает**, что именно это несоответствие вызвало показанного на скриншоте окна. Runtime caller/API и причинность ещё не установлены.

Не откатывать SyncProvider authority и не объявлять root cause закрытым только на основании этого результата.

### 12.4 Какие тесты реально прошли

В owner build workflow run **#49261173253**, HEAD `55bf1d4771ad0ea2d4b9b2767303741196e01ffd`, до падения Redroid boot успешно завершились build и account-specific static gates:

| Suite | Результат |
|---|---:|
| `test_a1_398_account_auth_token_witness.py` | 5 PASS |
| `test_a1_passport_sync_exact.py` | 7 PASS |
| `test_a1_405_account_prompt_audit.py` | 5 PASS |
| `test_a1_405_redroid_install_existing_apk.py` | 4 PASS |
| `test_owner_build_only_artifact.py` | 19 PASS |
| `test_owner_phone_diagnostic_artifact.py` | 19 PASS |
| `test_a1_persistent_owner_signer.py` | 7 PASS |

Python compile checks также завершились успешно. Source audit workflow отдельно выполнил те же основные A1-398 / Passport / A1-405 audit suites и завершился SUCCESS.

Эти результаты подтверждают тестовые контракты и сборку. Они не подтверждают runtime поведение AccountManager на HONOR 50.

### 12.5 Что получилось при сборке APK и почему её нельзя передавать владельцу

В run #49261173253 package/build step завершился успешно. В runner log зафиксирован build-only output:
- имя: `CELIKOM-A1-405-ACCOUNT-PROMPT-P0-HONOR50-20261214.apk`;
- размер: 71,978,988 bytes;
- SHA-256: `94cb575595d6a8da6fcc769a9f5840336d48d3b100b8d6f4184523fcbd6c4bc8`;
- package: `pro.celikom.yandex.nativeclonelab`;
- owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`;
- install mode: UPDATE_EXISTING.

Это временный файл runner build output. После сборки workflow должен был проверить exact APK на Redroid, создать provenance bundle, зашифровать bundle, загрузить asset и создать private Draft Release. Из-за падения Redroid до этих шагов ничего из этого не выполнено. Runner file нельзя скачать по этому SHA, и он **не является переданной владельцу APK**.

### 12.6 Точный результат последнего Redroid gate

Workflow run **#49261173253** завершился FAILURE на шаге «Boot fresh native ARM64+ARMv7 Android 13 guest».

Подтверждённые факты из job log:
- ARM host profile и binderfs devices были подготовлены;
- Redroid guest трижды завершился до Android boot;
- каждый запуск: `GUEST_EXITED_BEFORE_BOOT`, guest exit code 129;
- `oom_killed=false`;
- docker state error отсутствовал;
- guest log tail пустой / unclassified;
- Android guest не загрузился;
- exact A1-405 APK не устанавливалась в Redroid;
- шаг `a1_405_redroid_install_existing_apk.py` был SKIPPED;
- clone process/resumed не проверены;
- Account prompt не проверялся.

Статус Redroid: **FAILED / NOT TESTED**. Это пока ошибка запуска test environment, а не доказанная ошибка APK и не результат Account prompt test. Не записывать Redroid PASS и не считать отсутствие окна PASS.

В этом build-only report поля `native_clone_main_75s=false`, `publisher_app_and_clone_can_be_concurrently_installed=false`, `stage_a=NO_GO` выставлены build-only веткой как значения без runtime проверки. Не интерпретировать их как результат side-by-side install test: этот тест не запускался.

### 12.7 Что не выполнено

- Не установлен точный requester package/UID, API, caller class/method и system Activity.
- Не доказана причинность resource mismatch → Android grant prompt.
- Не проведён полный APK/Manifest/resources historical diff A1-395/A1-396/A1-397/A1-398/current.
- Не завершён полный Passport/Auth/AccountManager call graph по embedded Yandex APK и clone processes.
- Не объяснено, почему A1-398 witness зарегистрирован, но не дал реального `ACCOUNT_AUTH_TOKEN_API` в owner TXT.
- Не пройден native Redroid install/resume gate.
- Не создан private Draft Release, APK не скачана обратно и asset SHA не проверен.
- Владелец не устанавливал A1-405 и не выполнял HONOR 50 acceptance.
- P0 остаётся OPEN. Никакой OWNER PASS не получен.

### 12.8 Обязательная точка продолжения

Следующий чат должен:
1. Получить live HEAD, повторить compare с base и проверить, что изменения остаются в A1-405.
2. Разобрать точную причину Redroid container exit 129 по `native_arm_redroid_boot_only.sh`, image/runtime и host prerequisites. Не запускать без изменений тот же gate по кругу и не обходить проверку.
3. Добиться загрузки чистого Android 13 ARM64 guest, затем установить именно собранную owner-signed A1-405 APK, проверить process + resumed activity. Чистый Redroid не содержит owner Yandex account, поэтому его PASS будет только startup/install PASS, а Account prompt status останется NOT_TESTED.
4. Продолжить static APK/Manifest/resources historical diff и call graph. Проверить, достаточно ли evidence, чтобы признать clone-owned account-type resource trial корректным минимальным исправлением.
5. Если root cause всё ещё не доказан, добавить только узкую privacy-safe read-only диагностику на доказанном call site/system-activity boundary. Не добавлять blanket hooks, polling, accessibility, notification listener или permissions.
6. Повторно выполнить все account-specific suites и актуальный owner build workflow.
7. Только после успешного Redroid install/resume gate создать private unpublished Draft Release, проверить package/signer/provenance/SHA и скачать asset обратно.
8. Только после получения реального APK asset дать владельцу один контролируемый UPDATE_EXISTING test на HONOR 50. Не просить скриншоты и второй телефон. Если prompt повторяется серией — отклонить без grant и сразу остановить CELIKOM через Force stop, чтобы телефон не заваливало окнами.
9. Получить diagnostic TXT и явное подтверждение владельца. Закрывать P0 только после доказанного root cause, исправления, CI, APK verification и HONOR 50 OWNER PASS.



### 12.9 Документационный HEAD после сохранения handoff

После workflow run #49261173253 документация A1-405 была обновлена четырьмя отдельными commits. Последний подтверждённый documentation HEAD: `507c4e3e7d6e7b539500e439acb8d1ffb3fc66e2`.

Compare:
- build workflow HEAD `55bf1d4771ad0ea2d4b9b2767303741196e01ffd` → documentation HEAD `507c4e3e7d6e7b539500e439acb8d1ffb3fc66e2`: 4 commits ahead, 0 behind;
- changed files in that interval: только 4 документа A1-405 (spec, first-message handoff, owner manual, acceptance);
- runtime source, build workflow и тестовый код после run #49261173253 не менялись.

Compare original base → documentation HEAD at that checkpoint: 41 commits ahead, 0 behind, 12 changed files. После этого checkpoint были дополнительные documentation-only refreshes spec и first-message handoff; runtime source, build workflow и тестовый код не менялись. Точный актуальный branch HEAD следующий чат обязан получить live перед началом работы.


## Checkpoint 14.12.2026 — Android SyncManager root-cause path identified

Подробное доказательство и следующие действия вынесены в `docs/android/A1-405-ACCOUNT-ACCESS-SYNCMANAGER-ROOT-CAUSE-ADDENDUM-20261214.md`. Этот checkpoint supersedes прежние формулировки «root cause not proven / Redroid gate failed»: framework path теперь установлен по Android 13 AOSP; Redroid clean guest startup прошёл дважды, но APK ещё не устанавливалась.

Ключевой вывод: исходный XAPK регистрирует Authenticator и SyncAdapter под publisher account type `com.yandex.passport`. При установленной оригинальной Яндекс Музыке Android `RegisteredServicesCache` сохраняет одного Authenticator на account type; при конфликте UID новый service может быть проигнорирован. Android 13 `SyncManager` помечает SyncAdapter без account access как `SYNCABLE_NO_ACCOUNT_ACCESS` и вызывает `AccountManagerInternal.requestAccountAccess()` после запуска приложения. Это системный consent prompt, а не обязательно прямой `AccountManager.getAuthToken()` вызов из CELIKOM.

Candidate build должен регистрировать отдельные значения:
- account type: `com.yandex.passport.pro.celikom.yandex.nativeclonelab`;
- sync authority: `com.yandex.passport.sync.pro.celikom.yandex.nativeclonelab`.

Не закрывать P0 до owner runtime проверки на HONOR 50. Не нажимать «Разрешить», если окно появляется в тесте.


## LATEST CHECKPOINT 14.12.2026 — owner build and Redroid install gate

См. также актуальную передачу `docs/android/A1-405-FIRST-MESSAGE-FOR-ACCOUNT-PROMPT-CHAT-20261214.md` и addendum `docs/android/A1-405-ACCOUNT-ACCESS-SYNCMANAGER-ROOT-CAUSE-ADDENDUM-20261214.md`.

- Live HEAD перед этим документационным refresh: `45c0e761b21aad993b296ab849eb6da1376d6177`.
- Compare base `7a0c5fb3d7e204a899cc1d09a563fcafc02d7363` → HEAD: ahead 66 / behind 0 / 19 changed files.
- Compare прежнего owner-build checkpoint `55bf1d4771ad0ea2d4b9b2767303741196e01ffd` → HEAD: ahead 29 / behind 0 / 15 changed files.
- Изменённые файлы в этих compare — только A1-405 workflows, CI/diagnostic scripts и пять A1-405 документов. App runtime source не менялся; A1-404, MAINLINE-1, frozen audio и общий `docs/android/NEXT-CHAT.md` не затрагивались.

Owner build workflow #49274146950 на code HEAD `3058c58c5a21df25ea9d780ee5cc3933ee3fd388`:
- Gradle build и account-specific/static gates: PASS.
- Publisher source XAPK verification: PASS.
- Single owner-signed APK package: PASS; package `pro.celikom.yandex.nativeclonelab`; size 71,978,988 bytes; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- APK SHA-256 в runner report: `b10285f10b48919277bd1c1f5fc07b6f642a858377faf157b4886ff4baaf17bc`. Это только fingerprint временного runner artifact, НЕ ссылка на доступный asset; не передавать владельцу для установки.
- Redroid host prerequisites: PASS; чистый Android 13 native ARM64+ARMv7 guest boot: PASS.
- Следующий gate завершился `HOST_COMMAND_FAILED`. Предыдущая версия helper скрывала конкретную команду/exit code, поэтому нельзя утверждать, что именно установка APK или запуск приложения провалились. Результат: **Redroid install/startup gate NOT TESTED / FAILED, причина пока не классифицирована**.
- Cleanup Redroid guest: PASS. Owner phone untouched. Provenance/encryption/upload/private Draft Release steps skipped; APK не передана.

В commit `45c0e761b21aad993b296ab849eb6da1376d6177` добавлены безопасные stage-specific diagnostics для Redroid helper и unit tests. Новый run `#49277369062` запущен с этого commit. На момент checkpoint он ещё выполняется; итог обязательно перепроверить через GitHub Actions перед дальнейшими изменениями.

**Не закрывать A1-405 и не передавать APK владельцу.** Сначала получить точный stage failure нового Redroid run, устранить причину, повторить install/resume gate и только после полного PASS разрешить создание private unpublished Draft Release. Account prompt остаётся NOT_TESTED в Redroid без owner account и требует отдельного HONOR 50 acceptance.


## LATEST CHECKPOINT 14.12.2026 — direct launch gate rerun

This checkpoint supersedes earlier Redroid statuses above.

- Live code/test HEAD before this documentation refresh: 45d7703314e4d4bd76ab89abcaa4361f02a48ff2.
- Compare original A1-405 base to HEAD: ahead 68 / behind 0 / 19 changed files.
- Compare previous owner-build checkpoint 55bf1d4771ad0ea2d4b9b2767303741196e01ffd to HEAD: ahead 31 / behind 0 / 15 changed files.
- Changed files remain limited to A1-405 workflows, CI/diagnostic scripts and A1-405 docs. No app runtime source, A1-404, MAINLINE-1, frozen audio or shared NEXT-CHAT file changes.

Run #49277369062:
- Build, account-specific/static gates, source verification, package/signature, Redroid host and Android 13 native ARM64+ARMv7 boot: PASS.
- APK installation via pm install -r and package path check succeeded.
- Launch via Android Monkey failed with APP_LAUNCH_COMMAND_FAILED_RC_255. Process/resumed-activity checks did not execute, so startup/resume remains NOT TESTED.
- Cleanup passed. Provenance/encryption/private Draft Release steps skipped.

Commit 45d7703314e4d4bd76ab89abcaa4361f02a48ff2 replaces Monkey launch with explicit am start -W -n using the launchable activity extracted from the verified APK's aapt badging. It adds tests for activity extraction. This is a CI harness change only, not an app runtime change.

Run #49278280768 is the new owner build rerun on this commit. At this checkpoint it is still running at the CELIKOM Gradle build step. Re-fetch the run before further action.

No owner APK has been delivered. P0 remains OPEN. A clean Redroid guest still cannot test the owner's account-access prompt; only HONOR 50 owner acceptance can do that.


## LATEST CHECKPOINT 14.12.2026 — direct launch rerun after fixture correction

- Live code/test HEAD before this documentation refresh: 6dad66836a8e51afce7abc2531a05543f267ec84.
- Compare original A1-405 base to HEAD: ahead 70 / behind 0 / 19 changed files.
- Compare previous owner-build checkpoint 55bf1d4771ad0ea2d4b9b2767303741196e01ffd to HEAD: ahead 33 / behind 0 / 15 changed files.
- Changed files remain limited to A1-405 workflows, CI/diagnostic scripts and A1-405 docs. No app runtime source, A1-404, MAINLINE-1, frozen audio or shared NEXT-CHAT file changes.

Run #49278280768:
- Gradle build: PASS.
- Account-specific/static gate: FAIL due one synthetic unit-test fixture. Test used a literal backslash-n sequence rather than a newline, so launchable-activity parser test returned None. This is a test-fixture error, not an APK or app-runtime result.
- APK packaging, Redroid boot and install gate were skipped; no runtime conclusion can be drawn from this run.
- Run URL: https://github.com/manufact-test/nomusic/actions/runs/49278280768

Commit 6dad66836a8e51afce7abc2531a05543f267ec84 fixes the Python test fixture to include a newline escape. It changes only A1-405 CI test code.

Run #49279111769 is the new rerun on this commit. At this checkpoint build and account-specific/static tests passed; source XAPK verification passed; host package tools were being prepared and APK packaging was in progress. Re-fetch the run and its final logs before claiming any later PASS.

No private Draft Release or owner-downloadable APK exists. P0 remains OPEN. HONOR 50 account prompt remains NOT TESTED.


## LATEST CHECKPOINT 14.12.2026 — PackageManager activity resolution required

Run #49279111769 completed with:
- Gradle build: PASS.
- All A1-405 account-specific/static tests: PASS (including the corrected launch activity parser fixture).
- Publisher source XAPK verification: PASS.
- Owner APK packaging/signature: PASS.
- Clean Android 13 native ARM64+ARMv7 Redroid boot: PASS.
- Redroid install helper stopped with LAUNCHABLE_ACTIVITY_MISSING during APK metadata verification. This happened before docker cp / pm install; therefore this run did NOT install the APK in Redroid and did NOT test launch/resume.
- Cleanup passed. Provenance/encryption/private Draft Release steps skipped.

The APK's aapt dump badging output did not contain the expected launchable-activity record. Do not invent an activity class or loosen the gate. Next attempt should resolve the launcher component from Android 13 PackageManager after install using cmd package resolve-activity / query-activities with MAIN + LAUNCHER + clone package filter, parse only the exact clone package component, then call am start -W -n. If no component resolves, fail closed with a distinct safe reason.

Run: https://github.com/manufact-test/nomusic/actions/runs/49279111769

P0 remains OPEN. No owner APK asset exists; HONOR 50 prompt acceptance is NOT TESTED.

---

## 14. Latest implementation and CI checkpoint — 2026-12-14

### PackageManager launcher resolution

Implemented in commit \`c63ef6c375f4d98fce5b797c96ae11eab860d00f\`:

- Removed reliance on \`aapt dump badging\` for launcher Activity discovery.
- After APK installation and package-path verification, the Redroid helper runs Android 13 \`cmd package query-activities\` and \`cmd package resolve-activity\`.
- Both queries are constrained by the exact clone package \`pro.celikom.yandex.nativeclonelab\`, MAIN action and LAUNCHER category.
- The resolved component must be a real PackageManager result and must also occur in the query result set. Foreign packages are ignored; malformed/inconsistent output fails closed.
- The component is launched only through \`am start -W -n\`; the helper requires \`Status: ok\`, clone process presence and resumed foreground activity after settle.
- Missing launcher result and malformed PackageManager output have separate safe statuses.
- New unit tests cover successful resolution, foreign-package filtering, absence, malformed/inconsistent responses, strict package scoping and exact \`am start\` invocation.

Actual Android 13 Redroid component observed:
\`pro.celikom.yandex.nativeclonelab/ru.yandex.music.main.MainScreenActivity\`.

### Provenance parser repair

Commit \`3431a19067b25d1a194f9221d2139397252a14eb\` adds strict parsing of the helper's prefixed JSON report and handles a missing report explicitly. Three unit tests cover the prefix, invalid JSON and missing prefix.

### Owner build-only runs

- Run [#49284484970](https://github.com/manufact-test/nomusic/actions/runs/49284484970): Gradle, A1-405 tests, source XAPK, packaging and Redroid install/startup passed. Provenance parsing failed because the workflow treated the prefixed helper report as raw JSON. This was fixed in \`3431a190\`.
- Run [#49285578454](https://github.com/manufact-test/nomusic/actions/runs/49285578454), attempt 1: build/tests/source/package passed; Redroid guest exited before boot with \`GUEST_EXITED_BEFORE_BOOT\` / \`ANDROID_BOOT_GUEST_APEX_FAILURE\` (exit 129). No APK install was attempted in that attempt.
- Same run, attempt 2: Gradle, all A1-405 tests, source XAPK verification, owner package/signature, Android 13 Redroid boot, install, PackageManager resolution, foreground launch, process/resume, no Grant Activity, cleanup, provenance generation and encrypted artifact upload all passed.

Redroid report:
- Package: \`pro.celikom.yandex.nativeclonelab\`
- Version: \`2025.10.4 #120.1gpr\`, version code \`24025542\`
- Owner signer SHA-256: \`048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf\`
- APK size: \`71978988\` bytes
- Resolved launcher: \`pro.celikom.yandex.nativeclonelab/ru.yandex.music.main.MainScreenActivity\`
- \`Status: ok\`; process present; resumed after settle; Grant Activity absent.
- Account prompt status remains \`NOT_TESTED_NO_OWNER_ACCOUNT_ON_CLEAN_REDROID\`.

### Remaining delivery blocker — GitHub release permission

The final Draft Release creation failed with HTTP 403 \`Resource not accessible by integration\` at \`POST /repos/manufact-test/nomusic/releases\`. The run's \`GITHUB_TOKEN Permissions\` block explicitly showed \`Contents: write\` and \`Metadata: read\`, so this is not a missing Contents permission. The A1-405 branch includes workflow-file changes relative to the repository default branch; GitHub's fine-grained permission matrix lists release creation as requiring additional permission(s), including Workflows write in this case.

No Draft Release was created. Therefore the release asset download-back and final release SHA-256 verification have NOT run. Do not treat the encrypted artifact as the verified owner APK asset.

Encrypted Actions artifact successfully uploaded:
- Run: \`49285578454\`
- Artifact: \`celikom-a1-405-owner-test-encrypted\`
- Artifact ID: \`16750793472\`
- Size: \`72006613\` bytes
- It is encrypted; it is not the direct installable APK.

### Exact next action

Owner must create a fine-grained PAT (or GitHub App token) limited to \`manufact-test/nomusic\` with:
- Repository Contents: Read and write
- Repository Workflows: Read and write
- Metadata: read (mandatory/default)

Store it in GitHub repository Settings → Secrets and variables → Actions as \`CELIKOM_A1_RELEASE_TOKEN\`. Never paste the token into chat or commit it to the repository.

Then update only the release step's \`GH_TOKEN\` to use \`secrets.CELIKOM_A1_RELEASE_TOKEN\`, run a fresh full owner build-only workflow, create the unpublished Draft Release, download its APK asset back, and verify exact SHA-256, package and persistent owner signer before handing it to the owner.

### Current P0 status

P0 remains OPEN. Redroid install/startup is PASS, but the Account/Passport prompt is NOT_TESTED on Redroid and NOT_TESTED on HONOR 50. Owner phone has not been touched; no owner installation, logout, data clearing or account changes have occurred. Do not install anything until the private Draft Release asset has passed download-back verification.

