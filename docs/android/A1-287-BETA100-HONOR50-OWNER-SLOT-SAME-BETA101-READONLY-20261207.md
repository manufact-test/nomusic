# A1-287 — BETA100 HONOR 50 не подменила звук; BETA101 точечная read-only диагностика

07.12.2026. Repo `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Исходная контрольная точка BETA100: `c8b5b56377fd4aab6dcd193d40da9d37429a4eac`. Приватный владелец TXT: `CELIKOM-A1-Diagnostics-1796645649200.txt`; **не загружать TXT, IDs, PCM или содержимое файла в Git**.

## Проверенное BETA100
Владелец услышал **оригинальную песню**, альтернативная не звучала. Сессия 1: S01–S07 SAME_SELECTION, S08 MISSING, SOURCE_FIRST NOT_CONNECTED. ALT OPEN один, положительных ALT_READ 29379, ALT CLOSE один, ошибок ALT нет. B99 15/15 NO_CURRENT_SLOT — renderer attach к текущему SLOT_B не виделся. B100 15/15 OWNER_ALT_DATASOURCE_SAME: текущий source-owned original Player engine SLOT_B имел exact current PeriodID + source и тот же ALT DataSource **на момент этих чтений**, без S08 и без доказанного маршрута decoder. Структурный `SOURCE_FIRST` остаётся NOT_CONNECTED. Далее ALT закрывается и original setter вызывает новый source для того же Track/Album (SESSION_2 source ref other, S02–S04/S07 missing), но последовательность не доказывает причинность.

## Точечная BETA101
Без новых hooks, без изменения admission, byte routing, UI, PCM, SOURCE_FIRST_BATCH_READ_ONLY:
1. При тех же 15 положительных ALT-read проверках B99/B100, **только когда B100 same**, read-only проверять уже подписанное поле массива SampleStream у точного current SLOT_B. Экспорт `B101_ALT_OWNER_STREAMS_PRESENT/EMPTY/UNAVAILABLE/CHANGED` — это не renderer attach.
2. До инвалидирования успешного оригинального setter generation на следующем setter читать старый exact source-owned engine/PeriodID/SLOT_B. После верификации нового Track/Album source-frame сравнивать старый и новый source, Track и Album ссылками. Различать ATTEMPT и COMMITTED/REJECTED; `B101_NEXT_SETTER_*` не является selected renderer proof.
3. При Next/replay/source generation mismatch старые наблюдения не дают права на positive audio. Синтетическая JVM регрессия для exact ALT owner SLOT_B и последующего same-Track/Album different-source, stream-present/empty, stale-generation; ожидать native ARM13 и owner listening.

## Статус и дальнейшая проверка
На момент подготовки документа новая исходная ревизия BETA101 и CI ещё требуют верификации. Не утверждать PASS или готовую APK до receipt. Использовать автономный приватный DRAFT-экспорт по №285; прежний сертификат/UPDATE_EXISTING, Android13 ARM64/ARMv7, JVM, Android #170 compile по применимости. Никаких изменений Windows, main, public release.
