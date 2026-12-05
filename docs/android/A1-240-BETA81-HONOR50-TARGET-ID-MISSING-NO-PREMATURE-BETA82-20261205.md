# CELIKOM Android A1 — №240: BETA81 HONOR 50, current target ID not attested — 05.12.2026

> **АКТУАЛЬНО ПОСЛЕ ПОВТОРНОГО BETA81 TXT:** Новый `CELIKOM-A1-Diagnostics-1796476822183.txt` подтвердил `TARGET_2010=ONE_SESSION`, весь S01–S08=`SAME_SELECTION`, `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=PASS` и `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`. Историческое `NO_EXACT_TARGET_ID` ниже относится **только к предыдущему TXT**, не к актуальной проверке. Текущий статус и следующий инженерный барьер — **[№241](A1-241-BETA81-HONOR50-TARGET-S08-PASS-NEXT-SAMPLESTREAM-20261205.md)**. `SOURCE_FIRST_BATCH_READ_ONLY=true`; реальное ALT audio ещё не подтверждено.


## Факт получения и граница доказательств

Получен полный экспорт владельца `CELIKOM-A1-Diagnostics-1796475561106.txt` (2155 строк). Это приватный локальный TXT: **не коммитить** в репозиторий. Прочитаны все строки и обе секции процессов. В MAIN подтверждены `NAV_V81_Y2025_HOST_LINKED_TRACK_ALBUM_PERIODID_CURRENT_SOURCE_BATCH_CREATOR_JOIN` и `A1_BETA81_HOST_LINKED_TRACK_ALBUM_PERIODID_CURRENT_SOURCE_BATCH_CREATOR_JOIN_20261205`. Другие процессы PASSPORT и старые/вращающиеся локальные события не повышать до доказательства current selected playback. Локальный MAIN event buffer ротировался (`LOG_TRIMMED`), поэтому отсутствие события в сырых строках само по себе не доказывает, что действие никогда не происходило. Ниже опираемся на экспортные сводки MAIN.

Версия source BETA81: `e2535119d6136d9058e1ea0b354ecc2d3eec6306`; документационная исходная контрольная точка перед этой записью: `b386f36e486b82376e2fc7281381f2523382ecc5`. Ветка только `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.

## Что действительно видно в BETA81

- `A1_SOURCE_BATCH TARGET_2010=NO_EXACT_TARGET_ID`: **ни одного подтверждённого source-batch с ожидаемым идентификатором 132465315**.
- `CURRENT_CREATOR_SOURCE_JOIN=SETTER_EPOCH_NOT_TARGET`, `CURRENT_CREATOR_SOURCE_JOIN_REJECTIONS=MANY`. Это fail-closed в `NativeSourceBatchTrace.exactCurrentTargetTrackAlbumForSource`: последняя successful setter generation не получила утверждённую target identity. Такой отказ происходит **до** проверки downstream Renderer/current Source в этой функции. Нельзя объявлять неисправным дальнейший exact source join по этой попытке.
- Только **UNVERIFIED_SESSION_1**: `S01_FILEINFO=MISSING`; `S02_DESCRIPTOR`–`S08_RENDERER=SAME_SELECTION`, `CURRENT_CREATOR=CURRENT_SETTER_FLOW_SAME`. Это совпадения анонимной сессии, **НЕ S08 успешного target**. `FIRST_OPEN_REOPEN_CONTRACT=PASS` именно у этой unverified session: repeated open, `SAME_INSTANCE`, `SAME` positive lengths. `UNVERIFIED_SESSION_2` не имеет original open/read и S08.
- `ISSUER_VALUE_OTHER_NUMERIC=FEW`, `ISSUER_VALUE_SCOPE_ABSENT=FEW`, `ISSUER_VALUE_TARGET_ALLOWLISTED=NONE`, `ISSUER_TRACKID=NONE`; `ORIGINAL_CREATOR_KEY_CONFIRMED=ONE`. Это не позволяет восстановить идентификатор песни или доказать, какой трек физически включал владелец.
- Есть original Exo `EXO_OPEN_OK=MANY`, `EXO_READ_POSITIVE=MANY`; Renderer `LIVE_QUEUE_SLOT_B_TYPE1_STATE2_READ_MINUS4=MANY`, `ENGINE_AUDIO_TYPE1_STATE2_RETURN_MINUS4=MANY`. Но `PERIOD_ADAPTER_RENDERER_STREAM_UNAVAILABLE=MANY`, `BUFFER_EOS_ACCESS=NO_HOOK`, `ENGINE_AUDIO_TYPE1_STATE2_BUFFER_UNAVAILABLE=MANY`; нет точной цепи target → selected SampleStream → original decoder.
- `OWNER_RESOLVE_APPROVED=ONE`, `SIGNED_AUDIO_READY=ONE`, `OWNER_SIGNED_GRANT_VALID=ONE` есть в сводке, **но не аттестованы для того же target setter/source**. `GRANT_ADMITTED=NONE`, `DECISION_ALTERNATE=NONE`, `DATASOURCE_ARMED=NONE`, `AUDIO_OPEN=NONE`, `AUDIO_READ=NONE`, `SOURCE_FIRST=NOT_CONNECTED`. Подмена не подтверждена.
- `SOURCE_FIRST_BATCH_READ_ONLY=true`; не менять.

## Сопоставление с BETA80 / №238

У BETA80 в №238 была **одна** коррелированная target selection для диагностического `132465315` (S01–S07) и разрыв S08. В нынешнем **отдельном** BETA81 запуске такого target ID вообще не было; поэтому отсутствие target S08 здесь **не доказательство регрессии BETA81-кода и не подтверждение его исправления**. PASS reopen на unverified session не переносить на target.

**Не путать тестовые треки:** №238 просил проверять именно «Как в 2010-м» (кандидат ID `132465315`). №239 дополнительно упоминает контроль «Рамиль — Ау» (реальный album `38902809`, track `144530503`), из-за чего инструкции оказались неоднозначными. `132465315` — кандидат, не подтверждённый как фактический Yandex publisher ID; нельзя переписывать ID, делать match по названию или приписывать unrelated source.

## Непосредственное продолжение (без бессмысленной новой APK)

1. Использовать **ту же BETA81**: без переустановки/удаления данных открыть в CELIKOM именно «Как в 2010-м» (Татем / Ямыч Восточный Округ), дать проигрываться 20–30 секунд и экспортировать новый полный TXT, пока трек играет. Не заменять проверку треком «Рамиль — Ау».
2. В новом экспорте сначала проверить `TARGET_2010`, `ISSUER_VALUE_TARGET_ALLOWLISTED`, `CURRENT_CREATOR_SOURCE_JOIN`, затем только target `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN` и Renderer. Если target ID снова отсутствует **при заведомо правильном треке**, установить точную publisher identity отдельным доказательством; не подменять кандидатным ID и не ослаблять guarded source selection.
3. Только при подтверждённой технической неисправности в коде переходить к BETA82 согласно №204. Сейчас патч без целевой сессии был бы гаданием. Нельзя делать априори вывод, что пользователь включил другой трек, — TXT не содержит проверяемого названия.
4. Сохранять #120, HOST0, единую APK, persistent owner signer, `SOURCE_FIRST_BATCH_READ_ONLY=true` и все текущие проверки. Не трогать main/Windows/backend/OTA/stable; не искать подписи, не перезапускать #170.

**Статус:** BETA81 CI пройден; фактическая альтернативная музыка не подтверждена; source-first NO-GO. Новая сборка **не запускалась**, аудиокод не изменён.
