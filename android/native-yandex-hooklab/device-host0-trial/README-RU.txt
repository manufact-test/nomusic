# CELIKOM Android A1 BETA86 — точный issuer trackId текущего Source, HONOR 50

Устанавливать **поверх BETA85** без удаления приложения и данных.

## Цель именно этого теста

BETA85 на HONOR 50: штатный звук идёт; оригинальный target Source прошёл S01–S08 со связью current Creator / Period и не-EOS renderer. Принятый issuer API ticket найден, но глобальная отметка `ISSUER_ASYNC_CREATOR_BOUND=ONE` сама по себе **не доказывает**, что ticket относится к выбранному Source: `SESSION_1_ID_PROVENANCE=ORIGINAL_CREATOR_KEY` и `WARM_AT_PREPARE=PENDING`. Другой numeric trackId может быть запросом соседнего предзагруженного трека.

BETA86 строго сопоставляет подписанный издательский `@Query(trackId)` с **тем же** source setter generation, wrapper, original Track, original Album Java object, creator key и оригинальным Player Source. Поздняя отметка `ISSUER_ASYNC` возможна лишь при совпадении *именно текущего* source и ID, сохранённого в этом поколении; чужой, просроченный, повторный Next или другой Source не зачтутся. Поддержка чтения буфера и акустика не менялись.

## Как проверить

1. Установить BETA86 поверх BETA85.
2. Включить «Как в 2010-м» и реально слушать 20–30 секунд.
3. Экспортировать полный TXT, пока трек играет, отправить в чат.
4. Главная проверка: `DIAGNOSTIC_BETA_BUILD=A1_BETA86...`, `ISSUER_ASYNC_ID_OBSERVED`, `ISSUER_ASYNC_CREATOR_BOUND`, `SESSION_1_ID_PROVENANCE`, `CURRENT_CREATOR_SOURCE_JOIN`, S01–S08, `WARM_AT_PREPARE`. Никаких новых общих поисков.

## Ограничения

Это source-identity проверка, **не подмена звука**. `SOURCE_FIRST_BATCH_READ_ONLY=true`; оригинальный decoder и музыка не менялись. При неполном AlbumId/editionId запрещено считать ALT готовой или вызывать Source First без точного независимого допуска.

APK поставляется только в приватном GitHub draft после JVM и ARM13 gate с постоянной подписью владельца. Не публиковать.
