# CELIKOM A1 BETA81 HOST-0 — current target source-batch → renderer join, HONOR 50

Это диагностическое обновление **BETA80** на той же базе #120: прежний HOST-0, прежняя постоянная подпись и та же одна APK. Удалять приложение или очищать данные не нужно.

## Что уже доказано на BETA80

- Track → Album → Child lineage: `EXACT_CHILD_FLOW_BIRTH`.
- Для одной target selection S01–S07 дошли до точного первого открытия DataSource.
- Child/descriptor/Factory/DataSource и nested Factory birth/open связаны точными Java object references.
- `S02_CONSTRUCTOR_TRACK_ALBUM_LINEAGE=PASS`.
- `PERIOD_EXPLICIT_EPOCH_SOURCE_MATCH=ONE`.
- Первый положительный read получен до повторных открытий.
- Повторные `open()` были на том же DataSource instance, с одинаковыми положительными длинами; менялись только позиции.

Подмена альтернативной песни пока **НЕ подтверждена**. В BETA80 отсутствовали `CURRENT_CREATOR_EXACT_TUPLE` и S08; текущий Renderer callback не получал late Flow/Album pair в той же выборке, хотя source batch уже содержал точный Track+Album+Source.

## Что добавляет BETA81

На существующем guarded renderer read добавлен read-only join:
1. Берётся только Source из текущего original PeriodID + SLOT_B.
2. Source сверяется с единственной успешной target selection текущего setter generation.
3. Track+Album возвращаются только если S02 lineage, Child/Factory/first-open identity, positive read, Period epoch и nested Factory birth/open уже подтверждены.
4. Повторные открытия принимаются только после положительного первого read, на том же DataSource instance и с одинаковыми положительными длинами. Другой instance, другой размер, старый generation, слабые ссылки или неполная цепочка отклоняются.

Новых hooks, дополнительных renderer reads, выбора «последнего» Track/Album или изменения источника нет. `SOURCE_FIRST_BATCH_READ_ONLY=true` остаётся включённым. Это не admission и не разрешение альтернативных байтов.

## Проверка на HONOR 50

1. Установить BETA81 **поверх BETA80**, не удаляя приложение и данные.
2. Убедиться, что обычная музыка Яндекса работает.
3. Проверить целевой трек **«Как в 2010-м»**, Track ID `132465315`; дать ему играть 20–30 секунд.
4. Ориентироваться на фактическое воспроизведение, не на UI-индикатор.
5. Пока трек играет, экспортировать свежую полную диагностику TXT и передать её целиком.

В первую очередь проверить:
- `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`
- `CURRENT_CREATOR_EXACT_TUPLE=SAME_TRACK_ALBUM_SOURCE`
- `FIRST_OPEN_REOPEN_CONTRACT=PASS`
- `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=PASS`
- `S08_RENDERER=SAME_SELECTION`

Если S08 проходит, это закрывает только current Track/Album/Source correlation. Следующий обязательный рубеж — точный активный SampleStream/renderer и доставка альтернативных samples в оригинальный decoder. Сам по себе S08 не подтверждает подмену.

## Guardrails

- Сохранять #120, HOST0, одну APK, постоянную подпись и все admission/identity guards.
- Не менять `main`, Windows, backend, OTA или stable.
- Не отключать `SOURCE_FIRST_BATCH_READ_ONLY`.
- Не считать зелёный CI, S08, DataSource open/read, AudioTrack call или UI-статус доказательством слышимой альтернативы.
- Подмена считается подтверждённой только после получения approved alternate тем же оригинальным декодером и проверки владельцем на HONOR 50.