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

- Android account/system prompts в последнем owner test не появлялись. Владелец пока закрыл эту тему по наблюдению; reopen только если prompt повторится. Не менять Passport/AccountManager/permissions.
- Название и исполнитель обычно определяются правильно.
- Нижний статус наличия версии CELIKOM становится неверным/устаревшим после переключений и навигации. Текст и кнопки «Загрузить» / «Предложить» иногда противоречат друг другу.
- A1-402 не принята по current-song UI. Не проси владельца снова тестировать A1-402.
- Цель — исправление, регрессии и одна финальная A1-404 APK.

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