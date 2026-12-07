# CELIKOM Android A1 BETA100 — диагностика SLOT_B во время ALT_READ

## BETA100 SOURCE-ONLY — no new APK authorized (2026-12-07)
HONOR 50 BETA99 owner test: audible ALT FAILED. ALT OPEN once, ALT READ 29,379, ALT CLOSE once, zero ALT errors. All 15 geometric B99 positive-read probes returned NO_CURRENT_SLOT, while SAME_CURRENT_DATASOURCE and DIFFERENT_CURRENT_DATASOURCE stayed NONE; S08=MISSING and SOURCE_FIRST=NOT_CONNECTED. This does NOT prove another audio stream: B99 looked only in live renderer-attach history. BETA100 adds readonly B100_NO_SLOT_* counters to distinguish no attach history, stale/different history, absent source-owned Player engine/current slot, owner PeriodID/source identity and original DataSource equality without ever declaring an attached current decoder. Audio routing/guards unchanged.
Expected prospective filename if separately approved after exact CI: CELIKOM-A1-BETA100-HOST0-Y2025-HONOR50-20261207.apk. **NO owner export authorized for BETA100; no build/download link exists.** BETA99's one-time approval already consumed by run #47804249200. Persistent owner signer, UPDATE_EXISTING, unpublished private owner-only DRAFT required for any later approved export. Never FRESH_INSTALL/clear data/public publish.

Установить **поверх BETA96** без удаления приложения и его данных. Это тот же #120/HOST0 и прежняя постоянная подпись владельца; другая подпись запрещена.

## Что изменилось в BETA96

В полном TXT BETA92 было `CONTEXT_MISSING_111`, а события, созданные до появления Application context, терялись. Среди них отсутствовал результат `CURRENT_PERIOD_UID_INDEX`, поэтому нельзя было отличить недоступность Timeline-метода от несовпадения реальных индексов.

BETA93 добавила ограниченный буфер максимум на 256 ранних диагностических событий. Когда контекст процесса становится доступен, события записываются в исходном порядке; последующие события сразу пишутся в файл. В экспорте появятся счётчики `CONTEXT_BUFFERED`, `CONTEXT_MISSING` (переполнение буфера) и `CONTEXT_PENDING`.

BETA94 добавила read-only снимок **самой попытки первого `DataSource.open()`**, привязанный к точному target source-batch. В одной сессии будут видны ссылки DataSource/Descriptor/outer Factory/nested Factory, актуальность setter generation, точная причина factory/current-period/spec/arm gate и результат исходного `open()` (`PENDING`, `ORIGINAL_OPEN_RETURNED` или `ORIGINAL_OPEN_THROWN`). Отдельный глобальный first-open теперь нельзя ошибочно приписать выбранному треку.

BETA95 сохраняет точные причины current-Period/current-item отказа в том же SESSION_1. В BETA94 `ORIGINAL_OPEN_THROWN` ошибочно фиксировался ещё до исходного `open()`: теперь будет `PENDING` до настоящего `RETURNED` или `THROWN`.

**Это исправление только диагностики.** Оно не меняет Timeline-классификатор, Child/Factory/Period/Album/Track/Source identity, открытие DataSource, аудиобайты или условия допуска. Попытка не повышает S02/S07 и не включает ALT. `SOURCE_FIRST_BATCH_READ_ONLY=true` сохранён. BETA94 сама по себе не означает, что подмена заработала.

## Проверка на HONOR 50

1. Установить APK поверх BETA96, не удаляя приложение и не очищая данные. Открыть CELIKOM и убедиться, что авторизация действует.
2. Выставить трек **«Как в 2010-м»** на 0:00 и запустить с самого начала. До появления звука не перематывать.
3. Послушать первые 20–30 секунд и отметить, слышен ли альтернативный звук CELIKOM или оригинал Яндекса.
4. Независимо от результата экспортировать полный TXT и отправить его для разбора. Не нужно многократно переключать треки или добивать приложение.
5. Если действительно слышен ALT, отдельно сообщить об этом; дополнительные проверки паузы/перемотки/Next/Prev пока не нужны.

## Что должно быть в диагностике

- `event=DIAGNOSTIC_BETA_BUILD;origin=A1_BETA97_2010_OWNER_EXACT_PARENT_PAIR_UID_FIRST_OPEN_NATIVE_EXO_TRIAL_20261207;error=ACTIVE`
- `event=DIAGNOSTIC_BUILD;origin=NAV_V97_Y2025_ONE_OWNER_2010_EXACT_PARENT_PAIR_UID_FIRST_OPEN_TRIAL;error=ACTIVE`
- `AUDIO_NATIVE_RENDERER_HOOK;origin=CURRENT_PERIOD_UID_INDEX;error=REGISTERED` либо `NO_HOOK`
- `DIAGNOSTIC_EXPORT_QUALITY` с `CONTEXT_BUFFERED`, `CONTEXT_MISSING` и `CONTEXT_PENDING`
- `AUDIO_CHROMA120_MODE0_FACTORY_PLAYER_CURRENT`
- `AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN`
- `AUDIO_CHROMA120_MODE0_FIRST_OPEN_SOURCE_BATCH_LINK`
- `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_PUBLISHER_PERIOD_GATE` и `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_PUBLISHER_ITEM_GATE` — точные read-only причины отказа текущей PlaybackInfo/Timeline.
- `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_*` — attempt count, DataSource/Descriptor/Factory reference joins, setter generation, current frame, exact gate reasons and original open outcome
- `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ`, `ALT_OPEN_FAILURE`, `ALT_READ_FAILURE`

`CURRENT_PERIOD_UID_INDEX=REGISTERED` подтверждает только нахождение read-only метода Timeline. Это не callback-hook, не совпадение UID-индексов и не доказательство ALT-звука.

## Неизменные ограничения

- Только owner-approved трек «Как в 2010-м» и точные Track/Album/edition grant.
- Первый open допускается только с `uriOffset=0` и `position=0`; NONZERO publisher offset нельзя переносить на ALT.
- Нет смешивания ORIGINAL/ALT байтов, fallback после commit, второго плеера или PCM-подмены.
- Остальные треки остаются ORIGINAL.
- #120/HOST0, архитектура, DRM/подписи и постоянный owner signer не меняются. Новые подписи не создаются. Публичный релиз запрещён.

**BETA97 не считается работающей подменой до реального ALT `AUDIO_OPEN/AUDIO_READ` в активном штатном плеере и подтверждения звука на HONOR 50.**


## Проверка исходников перед приватным экспортом

- BETA97 должна пройти полный JVM + native ARM64/ARMv7 + publisher-first no-suppression 75s + persistent owner signer gate на одном и том же commit.
- Точный source commit, workflow run, owner signer, APK SHA-256 и результат native gate фиксируются в `BUILD-PROVENANCE.json` и `SHA256SUMS.txt` при отдельном приватном экспорте.
- Разрешение на приватный экспорт BETA95 уже использовано. BETA96 без отдельного нового разрешения владельца **не экспортировать**. После полного CI PASS допускается только отдельно согласованный DRAFT, прежняя owner-подпись, UPDATE_EXISTING. Публичный выпуск запрещён.

## Приватный экспорт BETA95 (разрешён 2026-12-07)

Владелец ответил «ок» на запрос отдельного разрешения на приватную сборку BETA95 после успешных исходных JVM и Native ARM13 проверок. Разрешён **однократный** owner-only APK-экспорт с прежней постоянной подписью и `UPDATE_EXISTING` без сброса данных. Только GitHub Release DRAFT, не публиковать, не отправлять в магазины, не включать `FRESH_INSTALL_AUTHORIZED`. Проверка звука и новой диагностики на HONOR 50 всё ещё необходима.

## Что даст BETA96

BETA95 доказала, что исходный `open()` возвращается успешно, но factory PeriodUID и PlaybackInfo CURRENT UID различаются. Прежняя отметка `MODE0_EARLY_ITEM_NO_CURRENT_FACTORY_PLAYER_PERIOD` — это пропуск проверки MediaItem из-за PeriodUID, а не доказательство другого текущего трека. Поэтому BETA96 добавляет в SESSION_1 поле `SOURCE_FIRST_OPEN_ATTEMPT_UID_CHILD_RELATION`. Оно проверяет наличие factory/current UID в точном publisher Timeline и **независимо** сравнивает выбранный Timeline Window MediaItem с точной ссылкой из original Child. Никаких изменений допуска подмены или аудиобайтов нет: совпадение MediaItem не разрешает ALT при несовпавшем PeriodID.

**BETA96: однократный приватный экспорт одобрен владельцем 2026-12-07.** Разрешение только на один owner-only DRAFT после успешного полного CI; прежняя подпись обязательна, установка UPDATE_EXISTING поверх BETA96, без удаления данных. Это не подтверждение реальной подмены.

## Разрешение владельца на один приватный экспорт BETA96 (2026-12-07)

Владелец ответил «да» на прямой запрос однократного приватного экспорта BETA96. До этого полный BETA96 исходный CI #47777873973, JVM observer #47777874073, Android #170 compile #47777874083, Track/Album audit #47777874076 прошли PASS на исходниках `be2d9f1383d29c8dbf297952e7dbb7922b1a6fcf`. Разрешается **один** owner-only DRAFT GitHub Release, только при повторном PASS JVM + Native ARM13 no-suppression publisher-first 75s и проверке прежней постоянной подписи. Никаких новых подписей, FRESH_INSTALL, публичного выпуска и отправки в магазин. Разрешение расходуется запуском этого экспорта. После APK нужна новая диагностика HONOR 50; ALT SOUND не подтверждён.

## BETA97: точное исправление без послабления UID-guard

BETA96 TXT от HONOR 50: `UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_SAME_CHILD_REF`: вложенный original Child — тот же Java MediaItem текущего Timeline, совпали два поля PeriodID, но заводской локальный UID отсутствует в родительском Timeline. Исходный open возвращается успешно, ALT Open/Read — NONE. Следовательно, нельзя подменять через простое равенство локального UID и глобального UID, но **одного MediaItem тоже недостаточно**.

BETA97 разрешает только уникальную **точную** структурную связь: runtime `android.util.Pair` текущего parent PlaybackInfo UID должен содержать на цепочке `second` по ссылке `==` исходный factory-local UID, при отсутствии локального UID и присутствии родительского UID в текущем Timeline. В тот же момент обязательно: одинаковые два поля PeriodID, original source, setter generation, текущий Child MediaItem `SAME_REF`, оригинальный MediaPeriod/Factory/DataSource первого open и нулевой UC2 без смешивания. Если Pair не имеет такой формы, изменений звука не будет: fail-closed. Диагностическое поле `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_PARENT_PAIR` фиксирует точный результат без раскрытия UID.

**BETA97: разрешён ровно один приватный owner-only DRAFT APK-экспорт владельцем 2026-12-07.** Владелец ответил «да» на прямой запрос однократного экспорта BETA97 после проверки исходников `8af0255b63c4cc0fffb67de9e4f5cbc9d5f47ba8` и PASS CI #47783861027 (attempt 2), #47783861044, #47783860971, #47783861006, #47783861051. Разрешение только для одной сборки с прежней постоянной owner-подписью, UPDATE_EXISTING поверх BETA96, без FRESH_INSTALL, без изменения исходников BETA97, без публикации и без Chrome review. Только неопубликованный GitHub Release DRAFT. Однократное разрешение расходуется запуском workflow. Реальное звучание ALT ещё не подтверждено и требует проверки HONOR 50 и нового TXT с `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_PARENT_PAIR`. Предыдущее одобрение BETA96 использовано.

## BETA98 — реальный результат BETA97 и узкая дополнительная диагностика (2026-12-07)

На HONOR 50 BETA97 не подменила слышимую музыку. При этом впервые подтверждены `UID_PARENT_PAIR=MODE0_UID_PAIR_CURRENT_SECOND_EXACT_FACTORY_CHILD_READONLY`, `DATASOURCE_ARMED=ONE`, `AUDIO_OPEN=ONE`, 29 379 операций `AUDIO_READ` и отсутствие ошибок ALT. Но `S08_RENDERER=MISSING` и `SOURCE_FIRST=NOT_CONNECTED`. У текущего renderer видны другие источники и в основном возврат `-3` (RESULT_NOTHING_READ). Кодек AAC в общей статистике ещё НЕ доказывает несовместимость MP3 с текущим декодером.

BETA98 добавляет только **read-only** данные `B98_PRESTART_MINUS3_ALT_*` о том, является ли точный исходный Source активного renderer тем же DataSource, который вернул ALT байты, или другим/недоступным. Требуются тот же live SLOT_B, выбранный `wh6`, текущий PeriodID и оригинальная Java-ссылка на source, перепроверенные после callback. Состояние -3 не является воспроизведённым сэмплом; подмену не разрешаем и флагов `S08`/активного декодера не поднимаем. Сохраняем SOURCE_FIRST_BATCH_READ_ONLY=true, #120/HOST0, старую owner-подпись, все защиты и старую цепочку.

**BETA98: владелец явно разрешил ровно один приватный owner-only DRAFT APK-экспорт ответом «делай» 2026-12-07.** Проверенный BETA98 source HEAD до экспортного коммита: `38c031da14729a3d3708ffd5ab22c2fe40933921`; документационный HEAD до экспортного коммита: `a97cce302144290cb398fd3b018e4ba7fbf94bba`. Source CI: full #47793527413 PASS, observer JVM #47793527393 PASS, Android #170 #47793527458 PASS, ARM13 differential #47793527390 PASS. Разрешение только на один owner-only неопубликованный DRAFT с существующей постоянной owner-подписью, строго UPDATE_EXISTING поверх BETA97, без FRESH_INSTALL, без изменения BETA98 runtime, без публичной публикации и без отправки в магазин. Разрешение расходуется запуском workflow. ALT SOUND BETA98 НЕ подтверждён: нужен новый HONOR 50 TXT с `B98_PRESTART_MINUS3_ALT_*`. Предыдущее одобрение BETA97 израсходовано. Установка только UPDATE_EXISTING поверх BETA97 без удаления данных. Никаких публикаций.

 
## BETA99 — owner-approved ONE private unpublished DRAFT (2026-12-07)
HONOR 50 BETA98 did not replace audible music. ALT DataSource read 29,379 positive times but was closed before B98 current-renderer observation. New BETA99 `B99_ALT_READ_*` diagnostics snapshot exact current SLOT_B/PeriodID/wh6/source/DataSource references at 15 geometrically spaced positive ALT reads. Read-only; no admission/decoder/PCM changes and no audio claim.

Owner gave NEW explicit permission for exactly ONE BETA99 owner-only unpublished DRAFT APK export AFTER source CI. The earlier BETA98 export permission is CONSUMED. Do not duplicate or publicly publish. Preserve persistent owner signer and UPDATE_EXISTING only. Install over BETA98 without data wipe, play «Как в 2010-м» from 0:00 for 20-30 sec and send BETA99 TXT.


## Однократный экспорт BETA99 — разрешение владельца использовано (2026-12-07)

Владелец отдельно сообщил: «Делай как считаешь нужным. ... И разрешение даю на следующую, можешь сразу делать». Это разрешение относится ровно к **одному** BETA99 private owner-only unpublished DRAFT APK export. Source BETA99 `8dd81eb77560ddd1b529487e989545954276a88f` имеет FULL JVM + native ARM13 + независимые JVM/#170/native PASS: #47802089638, #47802089652, #47802089733, #47802089996. HEAD `fee753ae99db14e7a6ea066139ac23e4830a9624` изменил только заголовок приватного релиза и инструкцию владельца.

ЭТОТ отдельный согласованный export-коммит потребляет данное разрешение единственным триггером `[export-beta-audio]`. Проверить persistent owner signer, `UPDATE_EXISTING`, draft-only, `published_at=null`, APK SHA-256 и CI. До подтверждения на телефоне audible ALT НЕ работает. Никаких повторных export-коммитов/новых релизов/публикаций без нового разрешения владельца; при инфраструктурном падении повторять только FAILED JOBS того же workflow.
