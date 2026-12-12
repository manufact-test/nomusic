# A1-386 / A1-387 — текущая песня, наличие версии и связь с аудиоподменой
Дата обновления: 12.12.2026

## Статус
Кодовый fix A1-387 внесён. JVM/UI проверки прошли. Новая приватная UPDATE_EXISTING APK собрана и размещена в unpublished draft release. Она предназначена только для ручной проверки статуса на HONOR 50.

## Рабочая точка
- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android code HEAD: `01c60f704372498c61dcaeb79e15bde657d32144`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN
- MAINLINE-1 не менять.

## Причина и исправление
Предыдущая APK была проверена владельцем на HONOR 50 и не принята: при слышимой CELIKOM-подмене интерфейс всё ещё показывал «Версия песни CELIKOM ещё не загружена», а Suggest/Upload оставались доступны.

В существующем коде уже были MediaSession/Track ID, единый `CURRENT_CUSTOMER_SONG`, успешная цепочка Resolve → signed grant → FileInfo grant cache → DTO patch → Cipher → Codec и `refreshCustomerSongStatus`.

Кодовый разрыв: положительное подтверждение после signed grant/DTO patch не имело устойчивого приоритета. Поздний ответ `version-status = none` мог перезаписать `approved`, когда временная запись grant cache (TTL 30 секунд) уже не проходила проверку.

В A1-387:
1. После проверки существующего signed grant фиксируется положительное подтверждение версии.
2. Подтверждение привязано к точному текущему Track ID, metadata revision и owner epoch.
3. Presence `none` и временная ошибка не стирают proof в том же snapshot/epoch.
4. Серверный `pending` сбрасывает старый proof и остаётся pending.
5. Смена Track ID/revision или owner epoch инвалидирует proof.
6. WebPanel и Suggest/Upload guards учитывают подтверждённое состояние.

Изменены только `NativeCurrentSong.java`, `NativeOwnerControlPlane.java`, `ExitCallsiteWitness.java`, `NativeCelikomWebPanel.java`, `NativeCurrentSongTest.java`.

Не менялись: MAINLINE-1, frozen audio baseline, backend, signer, package identity, оригинальный Яндекс, FileInfo/Cipher audio implementation, Player и Start/Stop/Original.

## Проверки
- `NativeCurrentSongTest`: 88 cases PASS.
- Account/UI security contract: PASS.
- Native renderer observer JVM regressions: PASS.
- A1 #170 read-only module compile: PASS.
- Android module compile в owner workflow: PASS.
- Owner ARM13 workflow `48992445640`: SUCCESS; owner-approved manual-test APK exported.
- Первая попытка `48991968074`: инфраструктурный guest-boot failure до установки vendor APK. Повторный запуск boot прошёл.

## Новая приватная APK
- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-3bf6ce393c152a54b017
- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-3bf6ce393c152a54b017/CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk
- SHA-256: `f1392a9c84f3dc8afba78503cd6d8a0af8a56dea85c9d8e5731bb248ed0ff196`
- Размер: 71,970,796 bytes.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; signer verified, совпадает с установленным сертификатом.
- `UPDATE_EXISTING`; fresh install не разрешён.
- Draft only; не опубликована.

Runtime verdict: `NO_GO_MANUAL_OWNER_TEST`, не runtime PASS и не акустическое подтверждение. Owner-approved manual-test exception разрешила экспорт при выполненных signer/install checks. `owner_phone_touched=false`; HONOR 50 не затрагивался. Не считать эту сборку продуктовым релизом или доказательством работы аудиотракта.

## Ручная проверка
Инструкция включена в APK как `README-A1-386-RU.txt` и хранится в `docs/android/A1-386-HONOR50-OWNER-MANUAL-TEST-RU.txt`.

Проверять только:
- известную песню с уже подтверждённой CELIKOM-подменой: наличие версии отображается, Suggest/Upload скрыты;
- после 30 секунд и повторного открытия панели approved сохраняется;
- песня без версии: после `none` Suggest/Upload доступны;
- pending: повторные действия недоступны.

Start/Stop/Original не трогать. Не загружать MP3 повторно. Не удалять приложение, не очищать данные и не выходить из аккаунта. Диагностический TXT не создавать.

## Предыдущая APK — отрицательная, повторно не выдавать
- Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-5df0484d808ed85ca7fa
- SHA-256: `1f555eb04505a1d718efeae5d8c12ac148cb588b37cfd7dfefbc48b01b2dec36`
- Ручная проверка на HONOR 50: FAIL.
