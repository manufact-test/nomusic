# CELIKOM A1-564 — безопасная поэтапная диагностика границы Decoder

Дата: 26.12.2026  
Ветка: только `main`  
Статус: **offline source-only probe готов; decoder/output остаются UNPROVEN**.  
Версия Android: не менялась. APK/OTA/Stable/Floki: **не запускались**.

## Зачем

A1-562 / 100.38 уже доказал первую песню и ID-B; повторять эту диагностику не нужно. A1-563 выяснил, что `NativeA1481ForensicJournal` заранее пишет UNPROVEN и не видит decoder/audio output. Вместо вмешательства в аудиотракт добавлен **повторяемый тест поверх уже существующих диагностических TXT**.

Это **не новый on-device decoder hook**. Тест ничего не меняет в приложении и не создаёт собственных аудиособытий: при каждом следующем экспорте TXT он анализирует уже собранные события A1-512/A1-513.

## Где лежит

- `android/native-yandex-hooklab/ci/a1_564_decoder_gap_probe.py` — анализатор TXT.
- `android/native-yandex-hooklab/ci/test_a1_564_decoder_gap_probe.py` — unit tests.
- `.github/workflows/android-a1-564-decoder-gap-probe.yml` — отдельная offline CI, **без сборки APK**, без исходников аудиоядра и без доступа к устройству.

## Что именно проверяется

1. Событие `A1_562_IDB_CURRENT_READ_A1512_JOIN` с `idb_complete=YES`: подтверждённая привязка текущего Source/DataSource к подписанному Track.
2. Событие `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM` с `idb_complete=YES`: точный выбранный MediaItem и тот же Source/Period.
3. **Восьмиполевая привязка**: Source, Period/holder, Track, Wrapper, Album, DataSource, setter epoch и ID-B должны совпасть. Дополнительно записи должны быть не дальше 30 минут друг от друга по monotonic elapsedRealtime.
4. Aggregates `A1_CURRENT_PERIOD_TRACK_ID_JOIN_COVERAGE` и `A1_513_IDB_READONLY_COVERAGE` показываются лишь как независимые счётчики. Они **не заменяют** точную пару событий.
5. `A1_481_FORENSIC_SUMMARY` учитывается отдельно и **не трактуется как реальный decoder-результат**.

### Интерпретация

| Результат | Что действительно означает |
| --- | --- |
| `PROVEN_AT_OBSERVATION` | В TXT есть хотя бы одна точная пара Source/Period/MediaItem/DataSource/Track для одной observation. |
| `JOIN_AND_MEDIAITEM_DIFFERENT_OR_UNPAIRED` | Оба вида доказательств присутствуют, но не относятся к одной подтверждённой цепочке. |
| `A1513_MEDIAITEM_PROOF_MISSING` | Есть точный A1-512 read join, но в сохранённом TXT нет полной пары A1-513. |
| `A1512_SAME_READ_JOIN_MISSING` | Есть точный A1-513 MediaItem, но не подтверждён тот же read join. |
| `NO_EXACT_EVENT_RECORDS_IN_THIS_EXPORT` | В этом TXT нет нужных событий (возможно, они не попали в bounded archive). |

**При любом результате:**

- `source_to_decoder=UNPROVEN_NO_EXACT_DECODER_OUTPUT_WITNESS`
- `decoder_to_audio_output=UNPROVEN_NO_OUTPUT_WITNESS`
- `audio_broken=NOT_DETERMINED`

Тест **не доказывает**, что текущая песня в момент экспорта звучит именно через этот Decoder. Он показывает только, где заканчивается уже зафиксированная цепочка.

## Как проверять в будущих циклах

1. Продолжать обычную работу Android и, когда потребуется, экспортировать **стандартный CELIKOM-A1-Diagnostics TXT** с устройства. Не нужен отдельный APK, режим или дополнительный диагностический экран.
2. Выполнить локально из корня репозитория:

   `python3 -B android/native-yandex-hooklab/ci/a1_564_decoder_gap_probe.py /path/to/CELIKOM-A1-Diagnostics.txt --json`

3. Сравнить **только итоговые безличные статусы и счётчики** между последующими экспортами. Сам TXT может содержать дополнительные данные и не должен публиковаться в открытом GitHub/CI.
4. Если за несколько циклов Source-цепочка стабильно подтверждается, а decoder/output остаются UNPROVEN — не объявлять это аудиосбоем. Приступать к дальнейшему исследованию только если появится конкретный безопасный read-only decoder/output observer, без hooks в аудиопоток.

## Проверки и охрана границ

- 6 unit-test методов, включая несовпадения Source/Period/DataSource/Track/Wrapper/Album/epoch/ID, чужую песню, слишком разнесённые во времени события, отсутствие доказательства, ложный positive из агрегатов и hardcoded UNPROVEN.
- Вывод никогда не содержит Track ID, имён песен, URL, токенов, секретов или содержимого аудио.
- Входной TXT читается локально, ограничение 8 MiB. Сеть и внешние запросы отсутствуют.
- Python-only CI; не выполняет Java/Gradle/Android сборки и не меняет файлы приложения.
- A1-563 ID-B UI/notification, ID-A, API, backend, админка, signing, audio routing, Media3/decoder/PCM/Cipher не изменены.

## Следующий этап

Задача про неправильный короткий Track ID и ссылку на Яндекс Музыку в админке **остаётся отдельной и не начиналась**. Вернуться к ней только после команды владельца.
