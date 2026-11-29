# CELIKOM Android A1 — BETA57 NAV77, итог TXT с Honor 50 (30.11.2026)

**Источник:** один приватный TXT, экспорт `CELIKOM-A1-Diagnostics-1795990394058.txt` только у владельца, **не коммитить файл/аудио/URL/идентификаторы**. Размер 160504 байт, 2090 строк. `DIAGNOSTIC_BETA_BUILD=A1_BETA57_NAV77_2010_EIGHT_STAGE_SOURCE_READONLY_20261130`. Есть начальные журналы старого процесса BETA56: воспринимать лишь как ротированные следы, не как одновременную активную подмену. Активный main snapshot — BETA57. `LOG_TRIMMED=KEEP_LAST_32KB` по процессам; полноту прежней хронологии не заявлять.

## Матрица восьми наблюдений

| S | Stage | Телефонный BETA57 результат | Доказано / граница |
| - | - | - | - |
| S01 | FILEINFO | SAME_SELECTION | NativeSourceBatchTrace связал **конструкторный оригинальный numeric key** с chosen original Track/source setter. **ВНИМАНИЕ** issuer Retrofit `ISSUER_VALUE_TARGET_ALLOWLISTED=NONE`, `ISSUER_TRACKID=NONE`, `ISSUER_VALUE_OTHER_NUMERIC=FEW`; значит точный FileInfo API `trackId=132465315` **на телефоне НЕ подтверждён**. `ORIGINAL_CREATOR_KEY_CONFIRMED=ONE` — fallback, не issuer proof |
| S02 | DESCRIPTOR | MISSING | Дескриптор построен (`EXO_DESCRIPTOR_BUILT=FEW`), связь wrapper/descriptor видна, но **сам S02 observe не связался** с этой session. Проверить порядок onNativeExoDescriptorBuiltForCurrentWrapper / link binding / callback scope; не промотировать автоматически из S03 |
| S03 | FACTORY | SAME_SELECTION | Связь того же оригинального Track+source с Exo factory наблюдалась; не означает подходящий alternate codec |
| S04 | CHILD_SOURCE | SAME_SELECTION | original child source c source identity подтверждён для этой session; не decoder source alternate |
| S05 | PLAYER_SETTER | SAME_SELECTION | успешный original setter той же Java source/Track; были также другие/rejected setter attempts в общем process |
| S06 | PERIOD_PREPARE | SAME_SELECTION | original source/period в existing early observer. **Не** full active/current non-EOS renderer proof |
| S07 | DATASOURCE_OPEN | SAME_SELECTION | с исходным source связана успешная точка open; `EXO_OPEN_OK=MANY`, `TRACK_SOURCE_OPEN_LINK=FEW`, positive reads; **ни alternate byte offsets, ни seek не подтверждены** |
| S08 | RENDERER | MISSING | strict current-period + sample read witness не сработал: `LIVE_PERIOD_NO_READ_WITNESS=FEW`, `ARM_ADMISSION_PERIOD_NO_READ_WITNESS=MANY`, `LIVE_RENDERER_ALT_SOURCE_NO_ROUTE_CURRENT_PERIOD=FEW` (ожидаемо в read-only). Не заменять на слабую «похожесть» источников |

Прочие полезные сигналы: `CODEC_CONFIG_AAC=FEW`, `CODEC_CONFIG_MPEG=NONE`, `CODEC_AUDIO_START=FEW`, `PLATFORM_AUDIOTRACK_PLAY=FEW`. `SOURCE_BATCH_READ_ONLY=ONE`, `PCM_ONLY_ORIGINAL_EXO=NONE`, `DEFERRED_ARM_ACCEPTED=NONE`, `DATASOURCE_ARMED=NONE`, `AUDIO_OPEN=NONE`, `AUDIO_READ=NONE`, `SOURCE_FIRST=NOT_CONNECTED`, `SEEK=NOT_VERIFIED`.

В рамках всей APK `OWNER_SIGNED_GRANT_VALID=ONE`, `SIGNED_AUDIO_READY=ONE`, `OWNER_AUDIO_RANGE_VALID=ONE`, но **эти counters не доказывают pre-prepare approval или реальную подмену** (`GRANT_ADMITTED=NONE`). Диагностический экспорт `MAIN_PROCESS_LOCAL WRITE_FAILURES_0_CONTEXT_MISSING_103_FILTERED_0`; это не полная хронология.

## Пакет независимых выводов

- H05/H07/H08/H09/H10/H15: ранее подтверждённые **только статические** факты исходного signed DEX, дополнительный CI `46316619049` SUCCESS; original signed DEX + один полный read-only batch.
- H06/H11–H14/H16: реальная семантика шести QAa полей, producer→consumer, codec, duration, Map→seek/Range остаются `UNKNOWN`.
- H17 exact issuer + Track/Album/edition+epoch: `UNKNOWN` из-за constructor fallback и отсутствующего `ISSUER_VALUE_TARGET_ALLOWLISTED`; нельзя считать результат S01 финальной аттестацией.
- H18 active selected period без prefetch: `UNKNOWN`; original S06 `SAME_SELECTION` говорит о проведённой prepare-связи, не об активном декодировании именно этой epoch.
- H19 renderer current source: `UNKNOWN`, S08 MISSING.
- H20 штатная подмена + seek/Next: `UNKNOWN`; BETA57 не изменяет источник.
- H01 late PCM, H02 запрос только MP3 codec, H03 старый `UC2.else` — `REJECT` без новой независимой улики. H04 полный source-first — `NO_GO` до доказанного MediaSource descriptor/format/Range/seek.

## Совместная интерпретация с подписанным CI #46316619049

Результат 16 статических гипотез: H05/H07/H08/H09/H10/H15 PASS_STATIC, H06 FAIL_STATIC (непосредственный builder не пишет поля QAa; все 6 заполняет constructor), H11–H14 и H16–H20 UNKNOWN. Из 6 `QAa` полей factory читает #2/#5, child #2/#3/#6, общий exact field-ref — #2. В `Of6` объявлено 14 полей; их назначение, а также codec/duration/Range/seek source-first ещё не установлено. CI SUCCESS доказывает прохождение анализа, не исправленный плеер.

## Отдельная UI-регрессия, не смешивать с audio

В логе есть `BETA_OWNER_AUTO_START;CELIKOM_SESSION;START_REQUESTED`, за ним `ENABLED`, затем `ALREADY_ENABLED`. Код `ExitCallsiteWitness.autoStartOwnerIfSession` при `hasSession()` сам вызывает `control.start()` на lifecycle. Это согласуется с жалобой владельца, что «Старт» включается без нажатия. **Записать в отдельный список багов; по просьбе владельца сейчас не исправлять**, не связывать с S08/codec по одному времени.

## Конкретное продолжение без новых APK

1. Получить итог `46316619049` о поле/роль/Of6/UC2 (один CI вместо 16 APK). При ошибке исправлять только read-only анализатор и запускать один CI; никакой звуковой подмены.
2. Проверить existing S02 writer/callback scope и отсутствие S08 strict current-period read без ослабления правил доказательства. Не приписывать S02 по факту S03 и не приписывать S08 по состоянию AudioTrack.
3. Только после статического контракта всех шести QAa полей, codec/duration/Range и подтверждения live current period проектировать **один** source-first candidate для единственного штатного Yandex Player. Пока `NO_GO_SOURCE_FIRST_RUNTIME`.

**Не менять** BETA57 APK, архивы BETA48/BETA56, backend, Windows/main/stable/OTA/production и приватные данные.
