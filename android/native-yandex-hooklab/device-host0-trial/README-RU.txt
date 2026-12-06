# CELIKOM Android A1 BETA87 — поздний publisher trackId, HONOR 50

Установить **поверх BETA86** без удаления приложения и данных.

## Что изменено

На BETA86 штатный источник «Как в 2010-м» прошёл S01–S08, не-EOS renderer и настоящий оригинальный Exo open/read; локальный MPEG-файл уже готов к prepare. Но у выбранного source остался `SESSION_1_ID_PROVENANCE=ORIGINAL_CREATOR_KEY`, хотя отдельные async FileInfo IDs наблюдались.

BETA87 исправляет один конкретный пропуск: когда оригинальный асинхронный `FileInfoApi @Query(trackId)` приходит **после** текущего setter/первого Exo open, новая сверка запускается на самом этом callback. Также first-open больше не требует заранее созданного scoped ticket-link, если существует уже доказанный точный исходный issuer ID. Применяется только при совпадении настоящего оригинального Track, Album Java object, wrapper, последнего успешного Player Source setter epoch, аутентичного исходного ID и 30-секундного окна. Префетч другой песни, устаревшие данные и Next не засчитываются.

**Это только read-only проверка происхождения ID, не работающая подмена звука.** `SOURCE_FIRST_BATCH_READ_ONLY=true`; ALT DataSource, PCM и исходный декодер не изменялись. AlbumId/editionId по-прежнему требуют независимого доказательства.

## Проверка

1. Включить «Как в 2010-м», слушать 20–30 секунд.
2. Пока играет музыка, экспортировать полный TXT и прислать в чат.
3. Проверяем `DIAGNOSTIC_BETA_BUILD=A1_BETA87_ISSUER_LATE_CURRENT_SOURCE_READONLY_20261206`, `ISSUER_ASYNC_ID_OBSERVED`, `SESSION_1_ID_PROVENANCE`, S01–S08, `CURRENT_CREATOR_SOURCE_JOIN`, `WARM_AT_PREPARE`, статус grant и ALT open/read.

BETA87 собирается для одного владельца, постоянной подписью, в закрытый unpublished draft только после JVM + native Android 13 CI. Не публиковать.
