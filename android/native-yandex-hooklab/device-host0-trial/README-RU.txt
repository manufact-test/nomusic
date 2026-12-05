# CELIKOM A1 BETA84 HOST-0 — nested DataSource read-only observer, HONOR 50

Диагностическая сборка на той же #120/HOST0 базе и постоянной подписи. **Устанавливать поверх BETA83**, без удаления приложения и данных.

## Что показала BETA83 на HONOR 50

- Один target-сеанс «Как в 2010-м»: S01–S06 = SAME_SELECTION.
- S02 descriptor, S07 DataSource open и S08 renderer для точного target-сеанса не подтвердились.
- Сервер выдал approved signed MPEG, проверка разрешения и диапазона прошла; но GRANT_ADMITTED, DATASOURCE_ARMED, AUDIO_OPEN и AUDIO_READ остались NONE.
- `BUFFER_EOS_ACCESS=REGISTERED`, но direct Lo96 target-stream read не наблюдался. В renderer-сводке не было type=1/state=2 чтения; преобладали state-not-2.
- Это не подтверждённая подмена. `SOURCE_FIRST_BATCH_READ_ONLY=true` сохранён.

## Что изменяет BETA84

- Подписанный DEX подтвердил, что `RetryingBalancingDataSource$b` — Factory-обёртка с ровно одним declared instance field точного типа `CC2$a`. Теперь проверяется именно identity исходной Child Factory с этим полем, а не ошибочное равенство двух разных объектов.
- После точного связывания nested factory с исходным outer factory BETA84 устанавливает read-only наблюдение open/read/close на точном DataSource-объекте, возвращённом nested factory, если его контракт `CC2` разрешается однозначно.
- Хуки вызывают исходные open/read/close по одному разу, не читают содержимое аудиобуфера, не меняют аргументы и не используют ALT route.
- `SOURCE_FIRST_BATCH_READ_ONLY=true` остаётся обязательным. Новая логика не разрешает и не включает подмену.

## Проверка на HONOR 50

1. Установить APK поверх BETA83, не удалять приложение и данные.
2. Включить «Как в 2010-м» и дать треку реально воспроизводиться 20–30 секунд.
3. Экспортировать полный TXT, пока воспроизведение ещё активно (не ставить на паузу перед экспортом).
4. Проверить `AUDIO_EXO_NESTED_SOURCE_READONLY_HOOK`, `MODE0_FACTORY_SOURCE_LINK`, S01–S08, `DIRECT_LO96_TARGET_STREAM_*`, PeriodID/SLOT_B и `WARM_AT_PREPARE`.

**Реальная альтернативная песня пока не подтверждена.** Успешный CI и счётчики open/read не доказывают, что звучит CELIKOM-файл. Подтверждение — только реальное прослушивание на HONOR 50 через исходный декодер.

## Выдача APK владельцу

APK BETA84 формируется только после полного успешного native ARM13 gate и проверки прежней постоянной подписи. Владелец получает прямую ссылку из private owner-only GitHub draft вместе с `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`; не распространять этот диагностический draft публично.
