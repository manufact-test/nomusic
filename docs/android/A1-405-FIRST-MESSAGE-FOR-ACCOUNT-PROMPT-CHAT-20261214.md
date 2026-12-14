Продолжаем разработку CELIKOM Android A1. Это отдельная P0-задача: расследовать и устранить повторяющееся системное Android Account / Passport access окно. Не занимайся кнопками, song status или current-song UI — ими занимается другой чат A1-404.

**GitHub:** https://github.com/manufact-test/nomusic  
**Изолированная ветка этой задачи:** experiment/android-a1-account-prompt-p0-20261214  
**Base при создании ветки:** 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363  
**Основная ветка A1:** experiment/android-a1-metrica-init-state-observer-arm13-20261112  
**Frozen audio baseline:** 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.

## Сначала прочитай документы

1. docs/android/A1-405-ANDROID-ACCOUNT-PROMPT-P0-INVESTIGATION-AND-REPAIR-SPEC-20261214.md — главное полное ТЗ.
2. docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md — исходный отказ A1-397 и факты по prompt.
3. docs/android/A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md — предыдущая незавершённая P0-задача и read-only witness.
4. docs/android/A1-395-PACKAGE-AUTHORITY-FIX-HANDOFF-20261213.md — почему включили clone-owned Passport SyncProvider authority.
5. docs/android/A1-396-HONOR50-OWNER-MANUAL-TEST-RU.txt — старый безопасный сценарий проверки.

## Что известно

- После установки A1-395 владелец впервые сообщил о системных запросах доступа.
- A1-395 включила CELIKOM_A1_PASSPORT_SYNC_TRIAL=1, но CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL оставила 0. Менялся ровно clone-owned SyncProvider authority в outer resources.arsc; встроенный publisher APK сохранялся.
- На одном тесте A1-396 prompt не наблюдался, но это не было доказанным исправлением.
- После A1-397 prompt вернулся. A1-397 не переписывала AccountManager/Passport bridge — он уже существовал в A1-396.
- A1-398 добавила read-only witness getAuthToken/getAuthTokenByFeatures. Регистрация есть, но реальный API caller всё ещё не пойман.
- 14.12.2026 prompt снова появился и по словам владельца идентичен старым скриншотам. Старых изображений у владельца больше нет. **Не проси его снова присылать скриншоты и не требуй второй телефон.**
- Исторически пользователь описывал окна с «Яндекс Музыка» / «Яндекс», запросы на номер телефона, затем email и ещё один доступ; в одном окне отображался чужой российский номер. Точная OCR-строка и действие владельца в последнем эпизоде неизвестны.

## Диагностики — используй до любых новых запросов к владельцу

A1-397:
CELIKOM-A1-Diagnostics-1797180581687.txt  
SHA-256 564eeb51ad5d58c1a08e4e575882aaa51dda03a8675e7aaffa7317de76047d82  
В A1-398 зафиксированы 48 QUERY redirects, 48 Account constructor redirects, 96 CLONE_OWN DENIED, 192 PUBLISHER_TYPE ZERO, 6 CLONE_OWN ZERO, 102 authenticator registry returns; master-token read/decrypt events — 0.

Последняя A1-404 диагностика:
CELIKOM-A1-Diagnostics-1797234297133.txt  
SHA-256 d856a42820d207e0b505268f507d5b8dc4ac7c5a93db1233b2ac726311bbdc5c  
3,290 строк. В самом файле: ACCOUNT_AUTH_TOKEN_HOOK зарегистрирован в CLONE_MAIN и CLONE_PASSPORT; ACCOUNT_AUTH_TOKEN_API — 0; ACCOUNT_GRANT/ACCOUNT_PICKER — 0; ACCOUNT_ADD DENIED — 68; ACCOUNT_QUERY — 154; ACCOUNT_OWNER OWN_ABSENT/PUBLISHER_PRESENT — 6; MASTER_TOKEN_READ/DECRYPT — 0.

Не трактуй ACCOUNT_ADD DENIED как доказанную причину системного окна. Не трактуй hook registration как фактический API call. Отсутствие событий в одном TXT не доказывает, что prompt не вызывался в другой момент.

## Что сделать

1. Получи live HEAD новой ветки и проверь, что она основана на указанном base. Сравни A1-394 → A1-395 → A1-396 → A1-397 → A1-398 → current.
2. Проведи точный diff APK/Manifest/resources: A1-395/A1-396/A1-397/current, authenticator.xml, sync-adapter XML, SyncProvider authority, account type, provider/service declarations. Не устанавливай старые APK на HONOR 50.
3. Проследи реальный Passport/Auth/AccountManager call graph внутри текущего clone и embedded Yandex APK. Найди точный API и caller, который запускает системное окно. Отдели отображаемую label «Яндекс Музыка» от реального requesting package/UID.
4. Проверь существующий A1-398 witness: почему он зарегистрирован, но не поймал ни одного getAuthToken event в последней диагностике. Проверь, что CI действительно запускает test_a1_398_account_auth_token_witness.py. Текущий workflow перепроверь заново; старые ошибки #49146178734 / #49146244425 — исторические, не объявляй их текущими без повторного запуска.
5. Если статического анализа достаточно — исправь доказанную причину. Если нет — добавь только узкую privacy-safe read-only диагностику на доказанном call site/system-activity boundary и собери один промежуточный private diagnostic APK для UPDATE_EXISTING на тот же HONOR 50. Не добавляй blanket hooks, polling, accessibility, notification listener или новые permissions.
6. Если владелец понадобится для диагностики, дай ему простой сценарий из нескольких шагов. Не проси скриншоты. При появлении окна — не разрешать неизвестный доступ; отказать/закрыть без grant, затем после стабилизации экспортировать существующий диагностический TXT.
7. Исправь только доказанную ошибку. Не отключай весь AccountManager bridge, не обходи Android ownership, не подменяй account/token/password/cookie, не удаляй аккаунты, не очищай данные, не делай logout/uninstall и не меняй package/signer/permissions наугад.
8. Пройди account-specific Java/Python/static tests, Redroid Android 13 gate и CI. Если clone не запустился/resumed, отсутствие prompt — NOT_TESTED, не PASS.
9. После доказанного исправления собери одну финальную подписанную A1-405 owner APK: package pro.celikom.yandex.nativeclonelab, owner signer SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf, UPDATE_EXISTING only, private unpublished Draft Release. Проверь SHA-256, package, signer, provenance и скачанный asset. Product release не публиковать.
10. Получи реальный owner PASS на HONOR 50. Только после этого закрывай P0.

## Жёсткие запреты

Не менять MAINLINE-1/frozen audio, Start/Stop/Restore, Yandex audio patch, song/current-song UI, кнопки и статусы A1-404, backend, Firebase/NAV17, payment, package identity или signer. Не откатывать A1-395 SyncProvider authority только по временному совпадению. Не трогать основную ветку A1-404 и не менять общий NEXT-CHAT.md. Все изменения — только в изолированной A1-405 ветке.

**Конечная цель:** доказать, кто и каким API вызывает Android account prompt, минимально исправить причину, пройти тесты и передать одну рабочую подписанную APK для проверки на HONOR 50. Не заканчивай очередной диагностикой без конкретного результата.