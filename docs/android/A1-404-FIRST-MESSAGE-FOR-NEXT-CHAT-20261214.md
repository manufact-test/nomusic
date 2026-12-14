Продолжаем разработку CELIKOM Android A1. Это прямое продолжение существующей работы. Не начинай с нуля, не меняй архитектуру MAINLINE-1 и не ограничивайся новой диагностикой. Нужно исправить оставшуюся проблему current-song UI, пройти реальные регрессии и в конце выдать мне одну рабочую подписанную APK для проверки на HONOR 50.

GitHub: https://github.com/manufact-test/nomusic  
Ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112  
Последний подтверждённый Android runtime code: 43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae  
Source commit уже выданной A1-402 APK: 6d7b68a121d858a32e0c8ddf81127d3d643f8c1e  
Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.

## Сначала прочитай

1. docs/android/A1-404-CURRENT-SONG-UI-DIAGNOSTIC-AND-REPAIR-SPEC-20261214.md
2. docs/android/A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt
3. docs/android/A1-403-SIGNED-APK-AND-PENDING-HONOR50-ACCEPTANCE-20261214.md
4. docs/android/A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md
5. docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md
6. docs/android/NEXT-CHAT.md

Обязательно используй уже приложенный приватный owner diagnostic:
CELIKOM-A1-Diagnostics-1797234297133.txt  
SHA-256: d856a42820d207e0b505268f507d5b8dc4ac7c5a93db1233b2ac726311bbdc5c.

Если исходное вложение не перенеслось в новый чат, попроси владельца приложить именно его. Не проси повторно присылать его, если оно доступно.

## Что сейчас открыто

- Android account-access prompt **повторился 14.12.2026** и, по словам владельца, идентичен ранее присланным скриншотам. Старые скриншоты уже были переданы в предыдущих чатах; новых копий у владельца нет. Не проси его пересылать или заново искать их. Исторически описывались запросы к номеру телефона, затем email и ещё одному доступу; в одном окне отображался российский номер, не принадлежащий владельцу/проекту. В прежнем скриншоте были обозначены «Яндекс Музыка» и «Яндекс». Последнее действие владельца (принял/отклонил) не зафиксировано. Account prompt — отдельная открытая P0-задача; точный API/caller ещё не установлен.
- Название и исполнитель обычно определяются правильно.
- Нижний статус наличия версии CELIKOM становится неверным/устаревшим после переключений и навигации. Текст и кнопки «Загрузить» / «Предложить» иногда противоречат друг другу.
- A1-402 не принята по current-song UI. Не проси владельца снова тестировать A1-402.
- Цель — исправление, регрессии и одна финальная A1-404 APK.



## ОТДЕЛЬНАЯ P0-ЗАДАЧА: повторный Android account-access prompt

Не смешивай её с current-song UI и не считай закрытой.

Исторические свидетельства из предыдущих чатов:
- Android показывал системный запрос доступа одному или нескольким приложениям.
- Владелец сообщал о последовательных запросах на номер телефона, затем email, затем ещё один доступ.
- В одном окне был показан российский номер, который не принадлежит владельцу и не является номером проекта.
- В ранее просмотренном скриншоте отображались «Яндекс Музыка» и «Яндекс», а также идентификатор аккаунта с российским номером.
- Владелец подтвердил 14.12.2026, что prompt снова появился и выглядит/содержит то же самое. Старые скриншоты уже отправлялись в прошлых чатах, но теперь у владельца их нет. **Не проси повторно прислать скриншот.**
- В последнем эпизоде владелец был вынужден закрыть системное окно одним из предложенных действий из-за нагрузки на телефон; принял он или отклонил запрос — неизвестно.

A1-398 diagnostic counters (не смешивать с отдельными A1-395 logs):
- ACCOUNT_BRIDGE QUERY STOCK_TO_OWN: 48;
- ACCOUNT_BRIDGE CONSTRUCTOR STOCK_TO_OWN: 48;
- ACCOUNT_ADD CLONE_OWN DENIED: 96;
- ACCOUNT_QUERY PUBLISHER_TYPE ZERO: 192;
- ACCOUNT_QUERY CLONE_OWN ZERO: 6;
- ACCOUNT_REGISTRY ANDROID RETURN: 102;
- MASTER_TOKEN_READ / MASTER_TOKEN_DECRYPT: 0 в этом конкретном TXT.

Эти события доказывают активность bridge, но не доказывают, что addAccountExplicitly DENIED непосредственно вызвал окно. Точный requesting package/UID, API и system component ещё не найдены.

Что сделать:
1. Статически проследить account/authenticator/Passport call paths в точном runtime source и встроенном Yandex APK.
2. Установить точный API/caller и requesting package/UID/system component, которые инициируют grant prompt.
3. Если исходников недостаточно — добавить один минимальный privacy-safe event на конкретном call site; не логировать номера, email, account name, raw UID/PII, tokens, passwords, Bundle или полный stack trace.
4. Исправлять только доказанную причину. Не подавлять окно, не автоподтверждать grant, не обходить Android ownership и не перенаправлять запросы на чужой аккаунт.
5. Не удалять/пересоздавать системные аккаунты, не очищать данные, не делать logout/uninstall и не менять signer/package/account type/permissions наугад.
6. Owner retest на HONOR 50 обязателен. Если нужен промежуточный diagnostic APK — обоснуй необходимость и дай короткую точную последовательность; не проси старые скриншоты.

Повторный prompt = отдельный FAIL до установленной причины, исправления и owner PASS.

## Подтверждённый source bug

В NativeCurrentSong.State уже есть единое immutable состояние с song, Publisher Track ID, revision, ownerEpoch, stateSequence и CTA.

beginVersionStatus() сохраняет старый NONE/PENDING/APPROVED, но выставляет versionStatusRefreshing=true. canSuggest()/canUpload() учитывают refreshing и блокируют кнопки. State.versionLabel() refreshing не учитывает. NativeCelikomWebPanel.publishSongState() не передаёт refreshing в JS. Поэтому нижний label и CTA противоречат друг другу; duplicate panels также могут показывать устаревший pending/approved.

Также найдены два ownerEpoch gap:
1. setOwnerEpoch() не очищает все обычные presence statuses и refreshing.
2. Presence setters/beginVersionStatus не проверяют expected ownerEpoch атомарно внутри synchronized mutation.

Диагностика: 3 290 строк; 233 current-song events (222 exact, 10 unknown, 1 observer ready); 24 presence events (15 approved, 9 none); 21 FileInfo request captured, 16 bound to current revision, 5 unbound. В логе нет достаточной связи status event → song/revision/ownerEpoch/stateSequence/UI payload. Не утверждай, что конкретный ответ доказанно попал на чужую песню. Unbound requests не привязывать эвристиками; prefetch не угадывать.

## ВАЖНО: сначала реши, нужна ли дополнительная диагностика

Приложенной диагностики достаточно для исправления подтверждённого refreshing/label/CTA bug. Но для доказательства каждого неправильного статуса при быстрых переключениях не хватает event-level correlation.

1. Изучи существующий diagnostic exporter и схему.
2. Определи, даст ли расширение диагностики реальные полезные доказательства для оставшегося вопроса.
3. Если да и это можно безопасно сделать read-only, добавь минимальную корреляцию: pseudonymous song identity, Publisher Track ID digest, revision, ownerEpoch, stateSequence, presence request sequence/phase/result, refreshing, effective UI status и CTA flags. Не писать raw account IDs, tokens, credentials, email, полный title/artist или audio.
4. Не добавляй polling, network requests, observers, permissions и не меняй поведение приложения ради диагностики.
5. Если для экспорта нужен отдельный билд, собери один промежуточный PRIVATE DIAGNOSTIC APK с теми же package/signature/UPDATE_EXISTING. Передай владельцу APK и точную инструкцию: установить поверх, повторить только нужную последовательность переключений, экспортировать TXT и прислать его обратно. После получения TXT продолжи исправление и финальную сборку. Промежуточный diagnostic APK не считать финальным.
6. Если диагностика не нужна, невозможна или не даст новых доказательств — кратко объясни почему и сразу продолжай реализацию. Не превращай диагностику в обязательную задержку и не проси владельца запускать её заранее.

## Что выполнить

### 1. Контрольная точка
- Получить live HEAD ветки и сравнить с 6d7b68a / runtime 43b6bd2.
- Убедиться, что frozen audio не изменён.
- Проверить diagnostic exporter и принять решение по пункту выше.

### 2. Тесты сначала
- Изменить Java tests: во время refreshing label должен быть checking, а не старый NONE/PENDING/APPROVED.
- Добавить ownerEpoch reset tests после NONE/PENDING/APPROVED.
- Добавить atomic stale old-owner callback tests для begin/status/failure.
- Расширить Node tests actual embedded renderCurrentSong: refreshing, label, duplicate panels и обе CTA.
- Сохранить/усилить A→B→A, Wave, 12+ transitions, late callback, reopen и restart tests.

### 3. Минимальный runtime fix
- NativeCurrentSong.State.versionLabel() показывает checking при refreshing.
- publishSongState() передаёт versionStatusRefreshing.
- JS использует effective status checking во время refresh и скрывает duplicate result.
- setOwnerEpoch() очищает старые Publisher ID, presence status/failure и refreshing.
- beginVersionStatus/setVersionStatusFromPresence/setVersionFailureFromPresence атомарно отвергают старую ownerEpoch.
- Сохранить native CTA authority, exact identity и все текущие revision/ownerEpoch/stateSequence guards.
- Не менять API, endpoint, FileInfo correlation, source current song или audio pipeline.

### 4. Регрессии и CI
- Java NativeCurrentSong suite.
- Node actual embedded WebPanel JS suite.
- Python A1-392/A1-393/A1-397 и остальные обязательные tests.
- x64 full private module compile.
- paired original-first ARM13 25/25.
- clone-alone differential 25/25 отдельно.
- package/signer/UPDATE_EXISTING contract.
- После последних изменений повторить тесты на финальном source SHA. CI PASS не равен owner phone PASS.

### 5. Финальная APK
Только после технического PASS:
- Использовать существующий .github/workflows/android-a1-388-owner-build-only.yml.
- Ровно одна финальная A1-404 owner APK.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner certificate SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- UPDATE_EXISTING, не fresh install.
- Скачать APK обратно и проверить source provenance, ABI, package, signer и SHA-256.
- Только private unpublished Draft Release. Не публиковать продукт.

### 6. Owner acceptance
- Передать APK и A1-404 checklist.
- Установить поверх CELIKOM без uninstall/clear data/logout.
- Не закрывать задачу до фактического PASS на HONOR 50.

Запреты: MAINLINE-1/frozen audio, Cipher/decoder/AudioTrack, Start/Stop/Restore, Passport/AccountManager/security prompts, Firebase/NAV17, package/signing identity, backend/payment и unrelated UI не трогать. Не публиковать release.

**Итоговая цель:** устранить рассинхронизацию песни/статуса/кнопок, доказать поведение тестами, пройти CI и выдать одну рабочую подписанную A1-404 APK.