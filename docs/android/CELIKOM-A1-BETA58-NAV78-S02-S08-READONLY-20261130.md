# CELIKOM A1 — BETA58 NAV78, source-first differential S02/S08, 30.11.2026

**ФАКТ: настоящая owner APK собрана.** Подписанный [CI run #46318474877](https://github.com/manufact-test/nomusic/actions/runs/46318474877) полностью **SUCCESS**: JVM issuer-contract и настоящий native ARM13 publisher-first 75s gate с постоянным владельческим signer, `UPDATE_EXISTING`. Источник APK: commit `392da05bef35a31bbcfed3b12604b0ca98fbee12` из единственной экспериментальной ветки. Draft verified: [owner-only draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-d5342d130a9e908b7d59), `draft=true`, **не публиковать**.

**Прямая owner download:**
https://github.com/manufact-test/nomusic/releases/download/untagged-d5342d130a9e908b7d59/CELIKOM-A1-2010-BETA58-SOURCE-PROBES-HONOR50-20261130.apk

Размер `71643116` bytes; **SHA256** `4ec8eacc98ce73327491cb2820642963973801febb56c705be828527f5df78fc`. Четыре assets draft verified. Старые BETA48/BETA56/BETA57 не удалены и не заменены. `main` затронут **только metadata draft release target**, не source branch, Windows или OTA.

## Что реально изменено, и что не изменено

Только **read-only** дифференциальная телеметрия внутри уже имеющихся native hooks, без дополнительных player / decoder / PCM / AudioTrack routes и без модификации original Yandex sound/seek. `SOURCE_FIRST_BATCH_READ_ONLY = true`, `SOURCE_FIRST=NOT_CONNECTED`, `SEEK=NOT_VERIFIED` — это честные ожидаемые исходы. Build marker `NAV_V58_2010_CURRENT_SOURCE_PROBES_READONLY`, `A1_BETA58_NAV78_2010_SOURCE_FIRST_PROBES_READONLY_20261130`.

- **S02:** original `download2/o.while` после `chain.proceed()` фиксирует process-wide `A1_SOURCE_PROBE;origin=BUILDER_*` с bounded `NONE/FEW/MANY`. Отдельные категории `NO_WRAPPER_SCOPE`, `NULL_DESCRIPTOR`, `NO_WRAPPER_LINK`, `SOURCE_SCOPE_MISSING`, `EXACT_REOBSERVED`, `NEW_DESCRIPTOR`, `CHILD_DESCRIPTOR_EXACT_BOUND`, `SOURCE_IDENTITY_CONFLICT`. **Если actual builder возвращает уже привязанный тот же QAa, S02 больше не теряется из-за раннего idempotent return:** exact callback фиксирует S02, но при source=null будет только SEEN, а конфликт не повышается. Счётчики всего процесса — не выбранный трек.
- **S08:** отдельный `SESSION_N_CURRENT_CREATOR` / `UNVERIFIED_SESSION_N_CURRENT_CREATOR` показывает, совпадает ли **только** original latest setter Track+Album+source с подписанным current PeriodID+live SLOT_B same-callback `STATE2/-4/EOS_UNKNOWN`, и категорию late Flow/Album (`FLOW_SAME`, `ALBUM_UNSET`, `FLOW_MISSING`, `ALBUM_DIFFERENT`, `REFERENCE_LOST`, `FLOW_UNRESOLVED`). Используется existing original current-period/source resolver; не делает новый audio hook. Этот независимый кандидат **никогда не превращается в строгий S08_RENDERER** и не разрешает alternate. Конфликт epoch => `AMBIGUOUS_EPOCH`; неправильные album/source => `DIFFERENT_SOURCE_OR_ALBUM`; разные события => `MIXED_READS`. `CURRENT_READ_NO_EXACT_SETTER` только process-wide.
- Regression `NativeSourceBatchTraceTest` расширен на отсутствие S08 promotion при точном early setter и при wrong album/duplicate epoch; `test_a1_stage_b_audio_evidence.py` и другие hardcoded build markers синхронизированы. CI `46318336404` отдельного native renderer JVM тоже SUCCESS (после marker correction).
- Ошибка `BETA_OWNER_AUTO_START` **записана, не исправлена**: отдельный owner UI bug; не связывать с source-first. BETA58 не пытается открыть музыку вместо пользователя.

## Единственный Honor 50 тест

Обновить существующий CELIKOM поверх установленной версии **без удаления приложения и данных**. Открыть CELIKOM; включить вручную, если необходимо. Запустить исходную «Как в 2010» (Татем / Ямыч Восточный Округ) в обычной Яндекс Музыке, прослушать начало ~15–30 секунд. Желательно один раз Next и возврат для новой эпохи (не обязательно). **Экспортировать один стандартный TXT диагностики.** Больше 10 установок и серий экспериментальных песен не нужно.

По TXT сравнить original `S01..S08`, builder callback причины и per-session current creator, не заявлять `S01 issuer` если `ISSUER_TRACKID=NONE`, даже при target по original `tCa` constructor key. BETA58 НЕ акустическая подмена; H11–H14/H16–H20 остаются UNKNOWN без phone/semantic codec+duration+Range+seek.

**Архитектурный запрет:** только штатный Yandex ExoPlayer; никакой второй Player, поздний PCM, ручной seek, MP3 байты под AAC DataSpec. Следующее действие после одного TXT — проверить причинную связь active source, composer/Of6/codec/seek и выбрать один корректный source до prepare. Preserve BETA48/BETA56/BETA57, current draft, source CI and raw phone TXT only locally.
