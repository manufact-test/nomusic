# A1-386 / A1-387 — текущая песня, наличие версии и связь с аудиоподменой
Дата обновления: 12.12.2026

## Статус
Кодовый fix A1-387 внесён. Автоматические JVM/UI проверки прошли. Новая приватная ARM13 UPDATE_EXISTING APK ещё не получена: сборочный workflow проходит owner-only Android 13 gate.

## Рабочая точка
- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android code HEAD: `01c60f704372498c61dcaeb79e15bde657d32144`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN
- MAINLINE-1 не менять.

## Что было не так
Последняя предыдущая APK проверена владельцем на HONOR 50 и не принята: при слышимой CELIKOM-подмене интерфейс всё ещё показывал «Версия песни CELIKOM ещё не загружена», а Suggest/Upload оставались доступны.

В существующем коде уже было:
- точное определение песни через MediaSession и единый `CURRENT_CUSTOMER_SONG`;
- успешная цепочка Resolve → signed grant → FileInfo grant cache → DTO patch → Cipher → Codec;
- обновление статуса через `refreshCustomerSongStatus`;
- передача состояния через `NativeCelikomWebPanel.publishSongState`.

Кодовый разрыв: положительное подтверждение после signed grant/DTO patch не имело устойчивого приоритета. Поздний ответ `version-status = none` мог перезаписать `approved`, если временная запись grant cache (TTL 30 секунд) уже не проходила проверку. В результате один и тот же текущий трек мог быть успешно подменён, но UI снова показывал отсутствие версии.

## Что исправлено в A1-387
Изменены только:
- `NativeCurrentSong.java`
- `NativeOwnerControlPlane.java`
- `ExitCallsiteWitness.java`
- `NativeCelikomWebPanel.java`
- `NativeCurrentSongTest.java`

Решение:
1. После проверки существующего signed grant фиксируется положительное подтверждение версии.
2. Подтверждение привязано к точному текущему Track ID, metadata revision и owner epoch.
3. Ответ presence `none` и временная ошибка не могут стереть proof в том же snapshot/epoch.
4. `pending` от сервера сбрасывает старый proof и остаётся pending.
5. Смена Track ID/revision или owner epoch инвалидирует proof.
6. WebPanel и обработчики Suggest/Upload учитывают подтверждённое состояние и не предлагают повторную отправку.

Не менялись: MAINLINE-1, frozen audio baseline, backend, signer, package identity, оригинальный Яндекс, FileInfo/Cipher audio implementation, Player и Start/Stop/Original.

## Проверки
- `NativeCurrentSongTest`: 88 cases PASS, включая:
  - signed proof сохраняется после истечения краткоживущего аудиокеша;
  - NONE не понижает подтверждённую версию;
  - network failure не стирает proof;
  - pending supersedes старый proof;
  - другой owner epoch и другая metadata revision инвалидируют proof.
- Account/UI security contract: PASS.
- Native renderer observer JVM regressions: PASS.
- A1 #170 read-only module compile: PASS.
- X64 full module compile: в работе.
- Первый owner ARM13 run `48991968074` завершился инфраструктурной ошибкой: тестовая Android guest-среда завершилась до boot после трёх попыток. Vendor APK не устанавливался, устройство владельца не затрагивалось.
- Второй owner ARM13 run `48992445640` запущен с тегами `[export-a1-386-owner-test]` и `[owner-approved-a1-386-test]`; это нужный приватный owner-test export. Проверить его результат до передачи APK.

## Приватная ручная проверка
Файл инструкции обновлён: `docs/android/A1-386-HONOR50-OWNER-MANUAL-TEST-RU.txt`.
Только проверка статуса версии: подтверждённая песня, >30 секунд, повторное открытие панели, песня без версии, pending. Start/Stop/Original не трогать; повторную загрузку не делать; приложение и пользовательские данные не удалять. Диагностический TXT не создавать.

## Следующий шаг
Дождаться run `48992445640`. Если только guest boot упадёт — повторить failed ARM13 job, не пересоздавать кодовую диагностику. При успехе проверить draft release, APK SHA-256, подпись, package identity и UPDATE_EXISTING. Передать владельцу только новую APK и дождаться проверки на HONOR 50.

## Последняя старая APK — отрицательная, повторно не выдавать
- Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-5df0484d808ed85ca7fa
- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-5df0484d808ed85ca7fa/CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk
- SHA-256: `1f555eb04505a1d718efeae5d8c12ac148cb588b37cfd7dfefbc48b01b2dec36`
- Ручная проверка на HONOR 50: FAIL.
