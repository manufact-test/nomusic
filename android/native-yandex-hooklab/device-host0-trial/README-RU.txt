# CELIKOM Android A1 BETA94 — приватная owner-only диагностика первого DataSource open на HONOR 50

Установить **поверх BETA93** без удаления приложения и его данных. Это тот же #120/HOST0 и прежняя постоянная подпись владельца; другая подпись запрещена.

## Что изменилось в BETA94

В полном TXT BETA92 было `CONTEXT_MISSING_111`, а события, созданные до появления Application context, терялись. Среди них отсутствовал результат `CURRENT_PERIOD_UID_INDEX`, поэтому нельзя было отличить недоступность Timeline-метода от несовпадения реальных индексов.

BETA93 добавила ограниченный буфер максимум на 256 ранних диагностических событий. Когда контекст процесса становится доступен, события записываются в исходном порядке; последующие события сразу пишутся в файл. В экспорте появятся счётчики `CONTEXT_BUFFERED`, `CONTEXT_MISSING` (переполнение буфера) и `CONTEXT_PENDING`.

BETA94 добавляет read-only снимок **самой попытки первого `DataSource.open()`**, привязанный к точному target source-batch. В одной сессии будут видны ссылки DataSource/Descriptor/outer Factory/nested Factory, актуальность setter generation, точная причина factory/current-period/spec/arm gate и результат исходного `open()` (`PENDING`, `ORIGINAL_OPEN_RETURNED` или `ORIGINAL_OPEN_THROWN`). Отдельный глобальный first-open теперь нельзя ошибочно приписать выбранному треку.

**Это исправление только диагностики.** Оно не меняет Timeline-классификатор, Child/Factory/Period/Album/Track/Source identity, открытие DataSource, аудиобайты или условия допуска. Попытка не повышает S02/S07 и не включает ALT. `SOURCE_FIRST_BATCH_READ_ONLY=true` сохранён. BETA94 сама по себе не означает, что подмена заработала.

## Проверка на HONOR 50

1. Установить APK поверх BETA93, не удаляя приложение и не очищая данные. Открыть CELIKOM и убедиться, что авторизация действует.
2. Выставить трек **«Как в 2010-м»** на 0:00 и запустить с самого начала. До появления звука не перематывать.
3. Послушать первые 20–30 секунд и отметить, слышен ли альтернативный звук CELIKOM или оригинал Яндекса.
4. Независимо от результата экспортировать полный TXT и отправить его для разбора. Не нужно многократно переключать треки или добивать приложение.
5. Если действительно слышен ALT, отдельно сообщить об этом; дополнительные проверки паузы/перемотки/Next/Prev пока не нужны.

## Что должно быть в диагностике

- `event=DIAGNOSTIC_BETA_BUILD;origin=A1_BETA94_2010_OWNER_TIMELINE_PERIOD_INDEX_FIRST_OPEN_ATTEMPT_CORRELATED_NATIVE_EXO_TRIAL_20261207;error=ACTIVE`
- `event=DIAGNOSTIC_BUILD;origin=NAV_V94_Y2025_ONE_OWNER_2010_TIMELINE_PERIOD_INDEX_FIRST_OPEN_ATTEMPT_CORRELATED;error=ACTIVE`
- `AUDIO_NATIVE_RENDERER_HOOK;origin=CURRENT_PERIOD_UID_INDEX;error=REGISTERED` либо `NO_HOOK`
- `DIAGNOSTIC_EXPORT_QUALITY` с `CONTEXT_BUFFERED`, `CONTEXT_MISSING` и `CONTEXT_PENDING`
- `AUDIO_CHROMA120_MODE0_FACTORY_PLAYER_CURRENT`
- `AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN`
- `AUDIO_CHROMA120_MODE0_FIRST_OPEN_SOURCE_BATCH_LINK`
- `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_*` — attempt count, DataSource/Descriptor/Factory reference joins, setter generation, current frame, exact gate reasons and original open outcome
- `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ`, `ALT_OPEN_FAILURE`, `ALT_READ_FAILURE`

`CURRENT_PERIOD_UID_INDEX=REGISTERED` подтверждает только нахождение read-only метода Timeline. Это не callback-hook, не совпадение UID-индексов и не доказательство ALT-звука.

## Неизменные ограничения

- Только owner-approved трек «Как в 2010-м» и точные Track/Album/edition grant.
- Первый open допускается только с `uriOffset=0` и `position=0`; NONZERO publisher offset нельзя переносить на ALT.
- Нет смешивания ORIGINAL/ALT байтов, fallback после commit, второго плеера или PCM-подмены.
- Остальные треки остаются ORIGINAL.
- #120/HOST0, архитектура, DRM/подписи и постоянный owner signer не меняются. Новые подписи не создаются. Публичный релиз запрещён.

**BETA94 не считается работающей подменой до реального ALT `AUDIO_OPEN/AUDIO_READ` в активном штатном плеере и подтверждения звука на HONOR 50.**


## Проверка исходников перед приватным экспортом

- BETA94 должна пройти полный JVM + native ARM64/ARMv7 + publisher-first no-suppression 75s + persistent owner signer gate на одном и том же commit.
- Точный source commit, workflow run, owner signer, APK SHA-256 и результат native gate фиксируются в `BUILD-PROVENANCE.json` и `SHA256SUMS.txt` при отдельном приватном экспорте.
- 2026-12-07 владелец отдельно разрешил однократный owner-only экспорт BETA94 после повторной успешной проверки CI. Только unpublished DRAFT; fresh install не разрешён; публичная публикация не выполняется.
