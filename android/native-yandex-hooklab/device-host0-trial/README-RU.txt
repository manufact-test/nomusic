# CELIKOM A1 BETA80 HOST-0 — точная связь Child Factory → DataSource, HONOR 50

Это диагностическое обновление **BETA79** на той же базе #120: прежний HOST-0, прежняя постоянная подпись и та же одна APK. Удалять приложение или очищать данные не нужно.

## Что уже доказано на BETA79

- Host-linked ClassLoader работает.
- Track→Album доказан как `EXACT_CHILD_FLOW_BIRTH`.
- Source batch S01–S07 дошёл до точного первого открытия DataSource.

**Подмена альтернативной песни пока НЕ подтверждена.** В диагностике BETA79 отсутствуют `GRANT_ADMITTED`, `DECISION_ALTERNATE`, `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ` и готовый PCM/decoder buffer. Успешный запуск DataSource сам по себе не означает, что альтернативные байты дошли до оригинального декодера.

## Что добавляет BETA80

На точном первом открытии DataSource появляется read-only событие:

`AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK`

Оно сравнивает по Java object identity:
1. Factory, сохранённый у оригинального #120 Child;
2. nested Factory, который создал именно открываемый экземпляр DataSource;
3. тот же descriptor, Track/source tuple и актуальное поколение setter.

Проверка ничего не подменяет, не меняет host и не ослабляет admission/identity guards. `SOURCE_FIRST_BATCH_READ_ONLY=true` остаётся включённым.

## Проверка на HONOR 50

1. Установить BETA80 **поверх BETA79**, не удаляя приложение и данные.
2. Убедиться, что обычная музыка по-прежнему играет.
3. Проверить тот же контрольный трек: **Рамиль — «Ау»**, Album ID `38902809`, Track ID `144530503`.
4. Оставить трек играть 20–30 секунд; проверить фактический звук, а не только UI-статус.
5. Пока трек играет, экспортировать свежую диагностику TXT и передать её целиком.

В первую очередь нужен результат `AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK`, затем S08 и renderer state/read. Варианты:
- `MODE0_CHILD_FACTORY_IS_ACTIVE_EXO_NESTED_FACTORY` — Factory совпали; дальше проверять selected PeriodID/current queue/generation и renderer.
- `MODE0_CHILD_FACTORY_DIFFERS_FROM_ACTIVE_EXO_NESTED_FACTORY` — Factory различаются; нужно проследить фактическую factory path.
- `MODE0_FACTORY_SOURCE_CHILD_SETTER_EPOCH_REVOKED` или `MODE0_FACTORY_SOURCE_CHILD_BIRTH_NOT_FOUND` — точная текущая связь Child/descriptor потеряна; старые birth-записи не переиспользовать.

Это приватная диагностическая сборка, не stable. Native ARM13 CI подтверждает безопасный запуск/совместное существование оригинала, **но не** акустическую подмену. Не считать BETA80 рабочей подменой до проверки на телефоне.
