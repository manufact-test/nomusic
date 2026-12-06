# CELIKOM Android A1 BETA93 — приватная owner-only диагностика Timeline на HONOR 50

Установить **поверх BETA92** без удаления приложения и его данных. Это тот же #120/HOST0 и прежняя постоянная подпись владельца; другая подпись запрещена.

## Что изменилось в BETA93

В полном TXT BETA92 было `CONTEXT_MISSING_111`, а события, созданные до появления Application context, терялись. Среди них отсутствовал результат `CURRENT_PERIOD_UID_INDEX`, поэтому нельзя было отличить недоступность Timeline-метода от несовпадения реальных индексов.

BETA93 добавляет ограниченный буфер максимум на 256 ранних диагностических событий. Когда контекст процесса становится доступен, события записываются в исходном порядке; последующие события сразу пишутся в файл. В экспорте появятся счётчики `CONTEXT_BUFFERED`, `CONTEXT_MISSING` (переполнение буфера) и `CONTEXT_PENDING`.

**Это исправление только диагностики.** Оно не меняет Timeline-классификатор, Child/Factory/Period/Album/Track/Source identity, открытие DataSource, аудиобайты или условия допуска. `SOURCE_FIRST_BATCH_READ_ONLY=true` сохранён. BETA93 сама по себе не означает, что подмена заработала.

## Проверка на HONOR 50

1. Установить APK поверх BETA92, не удаляя приложение и не очищая данные. Открыть CELIKOM и убедиться, что авторизация действует.
2. Выставить трек **«Как в 2010-м»** на 0:00 и запустить с самого начала. До появления звука не перематывать.
3. Послушать первые 20–30 секунд и отметить, слышен ли альтернативный звук CELIKOM или оригинал Яндекса.
4. Независимо от результата экспортировать полный TXT и отправить его для разбора. Не нужно многократно переключать треки или добивать приложение.
5. Если действительно слышен ALT, отдельно сообщить об этом; дополнительные проверки паузы/перемотки/Next/Prev пока не нужны.

## Что должно быть в диагностике

- `event=DIAGNOSTIC_BETA_BUILD;origin=A1_BETA93_2010_OWNER_TIMELINE_PERIOD_INDEX_DIAGNOSTIC_BUFFER_NATIVE_EXO_TRIAL_20261206;error=ACTIVE`
- `AUDIO_NATIVE_RENDERER_HOOK;origin=CURRENT_PERIOD_UID_INDEX;error=REGISTERED` либо `NO_HOOK`
- `DIAGNOSTIC_EXPORT_QUALITY` с `CONTEXT_BUFFERED`, `CONTEXT_MISSING` и `CONTEXT_PENDING`
- `AUDIO_CHROMA120_MODE0_FACTORY_PLAYER_CURRENT`
- `AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN`
- `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ`, `ALT_OPEN_FAILURE`, `ALT_READ_FAILURE`

`CURRENT_PERIOD_UID_INDEX=REGISTERED` подтверждает только нахождение read-only метода Timeline. Это не callback-hook, не совпадение UID-индексов и не доказательство ALT-звука.

## Неизменные ограничения

- Только owner-approved трек «Как в 2010-м» и точные Track/Album/edition grant.
- Первый open допускается только с `uriOffset=0` и `position=0`; NONZERO publisher offset нельзя переносить на ALT.
- Нет смешивания ORIGINAL/ALT байтов, fallback после commit, второго плеера или PCM-подмены.
- Остальные треки остаются ORIGINAL.
- #120/HOST0, архитектура, DRM/подписи и постоянный owner signer не меняются. Новые подписи не создаются. Публичный релиз запрещён.

**BETA93 не считается работающей подменой до реального ALT `AUDIO_OPEN/AUDIO_READ` в активном штатном плеере и подтверждения звука на HONOR 50.**


## Проверка исходников перед приватным экспортом

- Кодовый checkpoint BETA93: `3edc0a6f609daa968be2ac68692dcd3d6a6d15fc`.
- Полная source/native проверка [GitHub Actions #47698214766](https://github.com/manufact-test/nomusic/actions/runs/47698214766): **SUCCESS** — JVM, сборка собственного модуля, Android 13 ARM64/ARMv7, publisher-first no-suppression 75s и существующий owner signer gate.
- Это подтверждает сборку и совместимость запуска, но **не** доказывает аудиоподмену. После этого README-only commit запускает повтор тех же gates и приватную owner-only выдачу BETA93. Fresh install не разрешён; публичная публикация не выполняется.
