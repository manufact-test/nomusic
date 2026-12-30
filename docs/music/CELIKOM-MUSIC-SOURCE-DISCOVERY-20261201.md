# CELIKOM — внешний поиск источников и новые кандидаты

Дата: 2026-12-01  
Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: `main`  
Исходная контрольная точка: `037db88777b47c5109e30e3aa3c5cc230ab71230`

## Результат нового прохода

- Предварительный аудиокаталог расширен с 67 до **73 кандидатов**.
- Shortlist с установленными исполнителем и названием вырос с 13 до **31 позиции**.
- 12 ранее известных кандидатов получили недостающие artist/title из README-таблиц источников.
- 6 новых ID найдены в дополнительном форке `S4YN3X/FkCensorData`.
- **Ни один из 73 пока не объявлен IMPORTABLE:** live CELIKOM check и индивидуальная проверка скачанного аудио ещё не выполнены.
- Журнал ручного восстановления остаётся 201 уникальный ID / 323 исходные записи. Счётчик исключений боевого ledger не менялся.

## Новый источник: S4YN3X/FkCensorData

- Репозиторий: https://github.com/S4YN3X/FkCensorData
- Закреплённый commit: [01ddf60b879d61fcac1498bff3073fb203e25da3](https://github.com/S4YN3X/FkCensorData/commit/01ddf60b879d61fcac1498bff3073fb203e25da3)
- Аудиофайлов в `tracks/`: 86.
- Уникальных ID в storage metadata: 86.
- Track metadata entries в `list_v2.json`: 57.
- Ссылок на Yandex Track в README: 45.
- 79 ID пересекаются с каноническим инвентарём.
- 7 ID отсутствуют в каноническом инвентаре; один (`38559822`) уже находился в предварительном каталоге и ручном списке. Шесть ID добавлены впервые.

### Шесть новых аудиокандидатов

| Yandex Track ID | Исполнитель | Название | Размер, байт | Git blob SHA-1 |
|---|---|---|---:|---|
| 41152828 | RASA, kavabanga Depo kolibri | Витамин | 4 961 563 | `20c041430817895131f318dd083f5615b594d728` |
| 50534118 | УННВ | С особым настроением | 9 068 713 | `e13b3b72895c6c60fdf56cba5c7fa1116dc89c36` |
| 67304889 | Natan, Ганвест | Ананасовый сироп | 2 948 185 | `87b6b88378920210321e91527e96fed4808502d9` |
| 111001123 | две тысячи ярдов | Невменоз | 5 390 045 | `98d4e26bb26f017276a4a5f1f764e07f60685225` |
| 113268472 | две тысячи ярдов | стимуляторы | 4 637 048 | `d318031c9dd846862f95cc5a7907b04541d27328` |
| 145467517 | KURT GUETTO, TRAKOV | Uno dos tres | 5 678 020 | `2476ab07944554d064ddd752c00220186d5ded97` |

Все шесть файлов находятся по шаблону:

`https://raw.githubusercontent.com/S4YN3X/FkCensorData/01ddf60b879d61fcac1498bff3073fb203e25da3/tracks/{ID}`

Отдельно существующий кандидат `38559822` теперь имеет третий источник и метаданные из того же README:

- GONE.Fludd, Lottery Billz — Wacky-Backy.
- Blob: `0fc0a599c19fc8cc82f29f90108045a35d13f2b8`.
- Размер: 10 620 342 байта.

## Восстановленные метаданные существующих кандидатов

Из README `artikl95-source/FckCensorData` извлечены:

| ID | Исполнитель | Название |
|---|---|---|
| 107367770 | Lida, Слава КПСС | Смокиш |
| 111948550 | Экспайн | Кики |
| 118851341 | лучнадежды | Толер (До предела) |
| 121004904 | BOOKER | Новогодняя |
| 25785332 | Loc-Dog | Дисконнект |
| 25785337 | Loc-Dog | Присел и пиздец |
| 25785339 | Loc-Dog | Подгрузило |
| 51039987 | 1.Kla$ | Я сошёл с ума |
| 51040068 | 1.Kla$, CZAR | Я хочу |
| 72521790 | Loc-Dog х Koala х the First Station | Любит небо |
| 94960284 | Loc-Dog, GUF | Есть че вспомнить |

README `Hazzz895/FckCensorData` и `artikl95-source/FckCensorData` также подтверждают метаданные двух уже обогащённых кандидатов:

- 50941920 — кис-кис, Подруга.
- 151855585 — CUPSIZE, ты уебалась головой.

Метаданные — это подтверждение связи названия и Yandex ID в источнике, а не доказательство отсутствия песни в CELIKOM или пригодности аудиофайла.

## Повторная проверка форков

Семь ранее исследованных форков дополнительно проверены по текущим HEAD и деревьям `tracks/`. Все найденные у них неканонические ID уже присутствовали в существующем списке 67 кандидатов.

| Репозиторий | Текущий main commit | Файлов tracks | Новых ID сверх каталога |
|---|---|---:|---:|
| Palgogo/FckCensorData | `bc4611fd6548d43ff89b48de1f56669d7f512c9a` | 1000 | 0 |
| Soto4ka-37/FckCensorData | `776bcd3afc49266bba716080ce13d79a9a08b918` | 1000 | 0 |
| supremum76/FckCensorData | `c8c269b54324c731fdd13cfd986074f822134c2e` | 1000 | 0 |
| ink-fun/FckCensorData | `3929c425b2e9b288fb5856aeb4be3c89d5ac759e` | 1000 | 0 |
| neohdx/FckCensorData | `25445507eeb198e3016b2ca029f5e1ab46ad1c98` | 362 | 0 |
| aeviww/FckCensorData | `8c58ebcc3cc5e6e3f9fc527050ddd1695132f76c` | 1000 | 0 |
| ezerskijkosta33-ops/FckCensorData | `c99d2cce5ab806cd9b62bd0f4fea3f95eb9286ed` | 1000 | 0 |

Закреплённые HEAD восьми основных внешних источников также повторно проверены и не изменились. Все 17 канонических репозиториев `FkCensorData` и дочерних репозиториев остались на закреплённых commit SHA.

## Дополнительные поисковые результаты: не аудиоисточники

Следующие репозитории проверены как возможные источники, но не дают независимого каталога оригинальных аудиофайлов:

- [vvediteima/ym-local-override](https://github.com/vvediteima/ym-local-override) — утилита локальных замен; в дереве есть тестовый аудиофайл, пользовательские загрузки не являются общедоступным каталогом.
- [mrvokintos/YandexMusicMod](https://github.com/mrvokintos/YandexMusicMod) и [gagayhhad-tech/ym-liberty-android](https://github.com/gagayhhad-tech/ym-liberty-android) — клиенты экосистемы YM Liberty, использующие уже учтённую базу.
- [KROU4/yamusic-classic](https://github.com/KROU4/yamusic-classic) — клиент с возможностью локальной подмены файла, не архив аудиокандидатов.
- [S4YN3X/F_ckCensor](https://github.com/S4YN3X/F_ckCensor), [aeviww/yandex-music-client](https://github.com/aeviww/yandex-music-client), [Web-Next-Music/DDetector](https://github.com/Web-Next-Music/DDetector), [qprots/station-max](https://github.com/qprots/station-max), [KorenskoyR/YandexMusicLite](https://github.com/KorenskoyR/YandexMusicLite), [pixiemays/WinYandex](https://github.com/pixiemays/WinYandex) — клиенты/потребители существующих источников; DDetector публикует данные в Hazzz895/FckCensorData.
- [Georgy-Benelli/yajarvis-full-music](https://github.com/Georgy-Benelli/yajarvis-full-music) — не обнаружен как каталог оригинальных треков.

Поиск Hugging Face не выявил другого релевантного аудиодатасета помимо [naloz/YMliberty](https://huggingface.co/datasets/naloz/YMliberty). Его commit SHA для аудиодатасета нужно разрешить отдельно перед проверкой; ссылки `resolve/main` пока считаются неприкреплёнными к версии.

## Следующий этап

1. Запустить отдельный read-only scanner для всех 73 кандидатов.
2. Для каждого ID сверить live CELIKOM: каталог, очередь заявок, tombstones, историю импортов и exceptions ledger.
3. Скачать все доступные альтернативные источники, проверить формат, декодирование, размер, длительность, Git blob SHA-1 (где есть) и SHA-256.
4. Подтвердить реальный Yandex Track ID и artist/title.
5. Перенести полностью проверенные позиции в IMPORTABLE; остальные оставить в MANUAL_RECOVERY с точной причиной и всеми ссылками.

**Импорт, одобрение, изменения БД и изменения журнала исключений запрещены на этом этапе.**


## Live validation and dynamic providers — 1 December 2026

### Первый read-only проход по 73 кандидатам

- 73 кандидата проверены против боевой БД, очереди, tombstones, журнала исключений и истории batch-import.
- 47 закреплённых MP3 прошли скачивание, MIME `audio/mpeg`, MP3 decoder, длительность и SHA-256.
- 26 файлов не прошли аудиопроверку.
- После исключения ID, уже присутствующих в CELIKOM, и SHA-256-дубликатов остаётся 26 уникальных аудиокандидатов; у 15 уже есть исполнитель и название.
- IMPORTABLE остаётся 0: Yandex Track ID пока не прошёл независимую проверку. Старый `api.music.yandex.net` вернул HTTP 451, а `handlers/track.jsx` на .ru/.com/.kz вернул HTML вместо JSON.
- Боевая БД, 2165 записей exceptions ledger, очередь и approvals не изменялись.

Полный результат с каждым ID, источниками, HTTP-ответами, Git blob SHA-1, SHA-256 и причинами сохранён в `docs/music/CELIKOM-MUSIC-CATALOG-VALIDATION-20261201.json`.

### HitMoz

- API поиска: https://bakha.me/hitmoz/search
- MIT parser / mirror discovery: https://github.com/Shukurov777/hitmoz-parser
- Совпадения по точному исполнителю и названию: 23 кандидата, 119 аудиоссылок.
- Первые прямые скачивания с `ru.hitmox.com` вернули HTTP 403. В следующем проходе включены браузерные заголовки и зеркала `eu.hitmoz.com`, `ru.hitmox.com`, `hitmoz.com`, `hitmo.me`.
- Для выбора ссылки используется совпадение длительности с ранее проверенным MP3 или длительностью из Yandex API; все остальные найденные ссылки остаются в отчёте.

### Hitmos.fm

Найден независимый динамический поиск: https://rus.hitmos.fm/search?q={artist+title}. Страница содержит RSC-данные треков с прямыми MP3 URL на `dwc1.hitmos.fm`. Техническая ссылка на реализацию провайдера: https://github.com/justman-1/HomeMusic-public/blob/master/hub/app/providers/hitmos_fm.py. Добавлен в следующий read-only проход.

### SoundCloud

SoundCloud имеет динамический поиск и progressive MP3 stream resolution; пример реализации: https://github.com/qprots/station-max/blob/main/quasar-bridge-patches/internal/bridge/soundcloud.go. Это поисковый канал, а не статический архив, поэтому пока сохраняется как ручной recovery-источник.

### Современная проверка Yandex Track ID

Обнаружена актуальная схема веб-клиента: `POST https://api.music.yandex.ru/tracks` с multipart-полем `trackIds`, а также поиск `GET /search?text=...&type=track&page=0`. Технические заметки: https://github.com/fgsfds1/yt-dlp-yandex-music-plugin/blob/master/research/api-notes.md. Новый маршрут включён в текущий read-only проход.

### Точка продолжения

1. Дождаться завершения современного Yandex API-прохода.
2. Выполнить повторный скан с HitMoz mirror fallback и Hitmos.fm.
3. Проверить результаты по каждому ID; только полностью подтверждённые позиции переводить в IMPORTABLE.
4. Остальные оставить в MANUAL_RECOVERY со всеми найденными ссылками и точной причиной.

Импорт и одобрение по-прежнему запрещены.


## Обновление от 1 декабря 2026 — Hitmos.fm подтверждён как рабочий источник

Этот раздел supersedes старые предварительные цифры выше. В контрольном поиске по девяти новым Yandex Track ID Hitmos.fm вернул 154 результата; после исправления matcher скачано 12 точных MP3-кандидатов для девяти песен. Все 12 прошли MP3 decoder; сохранены duration, bitrate, size и SHA-256. Три песни имеют альтернативные варианты. Подробности и список Yandex/Hitmos ID: `docs/music/CELIKOM-MUSIC-HITMOS-DYNAMIC-SCAN-20261201.md` и `docs/music/CELIKOM-MUSIC-HITMOS-EXACT-MATCHES-NEW-9-20261201.csv`.

Скрипт ранее ошибочно сравнивал artist вместе с title; исправление в commit `56c4aba3cb249f7defc8c1bbb0c2ccfa126bc7fb`. Общий AUDIO_READY теперь содержит 27 файлов для 24 Yandex ID; MANUAL_RECOVERY — 423 записи; POTENTIAL — 82 кандидата; CANDIDATES — 40 с метаданными. IMPORTABLE остаётся 0 до финальной read-only проверки CELIKOM.

Полный поиск по 101 кандидату: run `46691597587` (старый matcher, на момент передачи in progress) и run `46694760770` (исправленный matcher, queued). Исправленный точечный поиск 9 новых ID завершён: run `46693266122`. Все действия read-only; production DB не менялась.


## Полный динамический поиск по 101 кандидату — 1 декабря 2026

Завершён read-only проход по 101 именованной позиции:
- Hitmos.fm: 2 450 результатов поиска.
- Из сырых результатов независимо выявлено 86 точных совпадений по исполнителю и названию для 80 track queries; 85 target Yandex ID-кандидатов из-за пяти неоднозначных play_id mapping.
- SoundCloud: 358 результатов.
- YouTube: 385 результатов.
- Первый запуск со старым matcher скачал 21 Hitmos MP3 и 3 SoundCloud MP3; все 24 прошли MP3 decoder, duration/size/SHA-256 сохранены.
- Artifact первого прохода: https://github.com/manufact-test/nomusic/actions/runs/46691597587 — содержит `all_source_matches.csv` (2 456 строк), `downloadable_audio.csv` и 24 MP3.

Старый matcher недоскачал большинство точных Hitmos совпадений из-за ошибки сравнения artist+title. Исправление matcher уже в main. Повторный полный run с исправленным matcher: https://github.com/manufact-test/nomusic/actions/runs/46694760770 (на момент обновления handoff — `in_progress`). Он должен скачать и проверить все точные совпадения, включая несколько вариантов на один Yandex ID.

Не добавлять 86 сырых совпадений в IMPORTABLE автоматически. После завершения corrected run разделить результаты на:
1. реальные Yandex ID совпадают с source ID — audio-ready, затем final CELIKOM duplicate/status check;
2. synthetic source ID `990...` с `play_id` mapping — audio найдено, но target mapping требует отдельной проверки;
3. неоднозначные/несколько target ID — оставить в MANUAL_RECOVERY с прямыми MP3 URL и всеми данными.

Вся работа read-only; production DB и exceptions ledger не менялись.


В сканер добавлен отдельный компактный файл `exact_source_matches.csv` (commit `ccac1c7ca1df2be7e7128796bfc05b129591e54f`): он собирает строки `match` / `match_link_only` и реально скачанные варианты. Текущий run `46694760770` стартовал до этого коммита, поэтому его exact matches при необходимости фильтровать из `all_source_matches.csv` по `status=match`.

## Corrected 101-position dynamic source scan — 1 December 2026

The corrected full scan is complete: https://github.com/manufact-test/nomusic/actions/runs/46694760770

- 101 candidate queries; 2479 raw source-match rows.
- Hitmos.fm returned 2450 results; 82 exact match rows; 82 validated MP3 downloads.
- SoundCloud returned 115 results and produced 11 validated MP3 downloads.
- YouTube returned 115 results; no MP3 was downloaded.
- 93 unique MP3 files passed ffprobe and SHA-256/size verification. 82 single-target queries produced 88 AUDIO_READY files; five ambiguous play_id mappings remain in MANUAL_RECOVERY; 14 queries had no valid download.
- AUDIO_READY now contains 115 files for 106 Yandex ID candidates. MANUAL_RECOVERY contains 346 records. IMPORTABLE remains 0.
- The raw source results, download ledger, exact matches, and split audio artifacts are preserved. No production writes or approvals were made.

## Следующий проход: 230 synthetic audio IDs — запущен

## Следующий проход: 230 synthetic audio IDs — запущен

Подготовлено 229 уникальных artist/title запросов для 230 synthetic source IDs. Все source IDs из завершённого 101-position scan исключены.

Workflow: https://github.com/manufact-test/nomusic/actions/runs/46703879342

Сначала идёт read-only поиск Yandex track ID candidates, затем dynamic source scan через HitMoz, Hitmos.fm, SoundCloud и YouTube. Результаты будут сохранены отдельно; ambiguous IDs останутся кандидатами до проверки.

## FkCensorData README cross-reference for 230 synthetic audio IDs

Source: https://github.com/fcensor-data/FkCensorData/blob/552238465cbd51f39e95c6b8745cf1719c51c230/README.md

The README track table contains 2,288 catalog rows. Cross-referencing the 229 unique artist/title queries from the 230 synthetic audio IDs produced 81 rows for 70 queries:
- 64 exact title + artist matches.
- 1 exact title with artist-token overlap.
- 16 exact-title-only matches.
- Among the 64 exact title + artist matches, 1 row links directly to a Yandex track ID and 63 rows link to Yandex album IDs.

Album IDs are preserved separately and are not treated as track IDs. The 63 album candidates still need their tracklists resolved; the 16 title-only matches remain weak candidates. Full row-level results are in CELIKOM-MUSIC-FKCENSORDATA-README-MAPPING-SYNTHETIC-230-20261201.csv. No production DB changes or approvals.

## Run-control note for synthetic batch

Initial unbounded Yandex lookup run 46702429237 was cancelled during the Yandex step before the HitMoz/Hitmos/SoundCloud/YouTube source scan. The bounded run 46703879342 is the active run; it uses short timeouts and a circuit breaker, then continues the source scan.

## CELIKOM current search checkpoint — 1 December 2026

The corrected 101-query dynamic scan is complete (run 46694760770): 2,450 Hitmos.fm search rows, 82 exact Hitmos rows across 76 queries, and 93 valid MP3 files (82 Hitmos.fm + 11 SoundCloud) across 87 queries. Five target mappings remain ambiguous and 14 queries had no valid audio.

Current catalogues: AUDIO_READY 115 files / 106 Yandex Track IDs; POTENTIAL 82 audio-backed candidates; CANDIDATES 40 metadata-enriched entries; MANUAL_RECOVERY 346 rows (230 synthetic audio records, 22 other named records, 94 records without artist/title); IMPORTABLE 0.

A separate run is active for 230 synthetic source IDs grouped into 229 unique artist/title queries: https://github.com/manufact-test/nomusic/actions/runs/46703879342. Yandex discovery completed; the HitMoz/Hitmos.fm/SoundCloud/YouTube scan was still running at the last check. Do not repeat the completed 101-query scan or duplicate the active synthetic batch.

FkCensorData README cross-reference (2,288 catalogue rows): 81 candidate rows across 70 queries — 64 exact title+artist, 1 artist-token overlap, 16 title-only. The exact matches include 63 album IDs and one direct track ID. Album IDs are not track IDs. Row-level mapping: `CELIKOM-MUSIC-FKCENSORDATA-README-MAPPING-SYNTHETIC-230-20261201.csv`.

No production DB writes, imports, approvals, or exceptions-ledger changes.

## Synthetic 230 dynamic scan — completed

- Обработано 230 synthetic source IDs, объединённых в 229 уникальных artist/title запросов.
- Hitmos.fm: 6 656 результатов; SoundCloud: 105; YouTube: 110.
- HitMoz: все 229 запросов получили HTTP 403 на настроенных зеркалах.
- Сохранено 6 686 source-match rows; 241 exact-match row по 218 запросам.
- Скачано **226 валидных MP3 для 212 запросов**: 219 файлов Hitmos.fm и 7 SoundCloud.
- 13 запросов имеют альтернативные версии; 17 запросов не получили скачанного MP3.
- Все 226 файлов были отмечены сканером как `downloaded_mp3_valid`. Независимая сверка с repack manifest подтвердила 226/226 файлов: размер и SHA-256 совпали, пропусков и расхождений нет. Общий объём — 1,507,152,652 байта.
- Публичный Yandex API заблокировал все 229 запросов ответом HTTP 451 на обоих API-хостах. Результатов и новых реальных Yandex Track ID через этот API проход не получено.



## YM Liberty DB / Hugging Face mirror — validated 1 December 2026

Pinned sources:
- gagayhhad-tech/ym-liberty-db commit d4d206511a858dfa814cef188da7686fa633a842
- naloz/YMliberty dataset commit 98e599c9fc7735b374557c275cc478c925f2ccc8
- Hazzz895/FckCensorData commit 10187b7af56f311fe141a3c9b75483798bf0f589

The database list contains 1,508 Yandex Track IDs: 632 Hugging Face audio URLs and 876 raw GitHub URLs. This is a mirror index, not 1,508 new CELIKOM tracks. Of the 15 README Hugging Face URLs checked, 15 downloaded and decoded successfully and 0 returned HTTP 404/410 at the pinned dataset commit. Cross-check against the pinned Hazzz tree and all 17 official FkCensorData child repositories found:
- 14 HF IDs absent from Hazzz; 7 are present in official child repositories and 7 are already represented in CELIKOM but absent from those 17 child repositories.
- 19 raw GitHub URLs absent from Hazzz; 5 IDs are present in official child repositories, 14 were not found in Hazzz or the 17 child repositories at their pinned heads.
- The YM Liberty README provides metadata for 15 tracks. Seven were already in CELIKOM; eight were new to CELIKOM and are now added to POTENTIAL and CANDIDATES.

Validated all available Hugging Face MP3s among the 15 README links and eight canonical FkCensorData audio files. Every downloaded HF file passed ffprobe MP3 codec validation; canonical audio files passed ffprobe audio-stream validation and full ffmpeg decode. Canonical files also matched their pinned Git blob SHA-1 and expected byte size. SHA-256, durations, bitrates, ID3 tags, HTTP status and pinned URLs are saved in CELIKOM-MUSIC-YMLIBERTY-VALIDATED-AUDIO-20261201.csv. The eight new candidates are:
- Cupsize — Клей (Yandex Track ID 120305632)
- Rocket — Инкассатор (Yandex Track ID 153116884)
- Rocket — Monday (Yandex Track ID 152973936)
- Гуф/ MARK — Kalpak (feat. Mark) (Yandex Track ID 27323572)
- Скриптонит/ Райда — Baby mama (Yandex Track ID 68070362)
- CUPSIZE — семнадцать ножевых (Yandex Track ID 155807913)
- урал гайсин, снялцепи — ты в моих мыслях навсегда (Yandex Track ID 146122668)
- 9 грамм — Плановая (Yandex Track ID 33790386)

Catalogue result: POTENTIAL is now 90; CANDIDATES is now 48. AUDIO_READY remains 115 files / 106 Yandex IDs. MANUAL_RECOVERY remains 346 rows; two existing candidate-ID rows (27317249 and 113714170) received the README/audio evidence but remain manual. No exact artist/title match was found between the 15 README tracks and the 229 synthetic queries. IMPORTABLE remains 0; no production DB or approval writes.

---

## Актуальный регламент обхода источников — 1 декабря 2026

Владелец подтвердил, что работа должна идти **строго по одному источнику за раз**. Не переключаться между провайдерами и репозиториями до полного закрытия текущего источника.

Единственная очередь и актуальный порядок:
`docs/music/CELIKOM-MUSIC-SOURCE-QUEUE-20261201.md`

Исторические «следующие шаги» выше описывают состояние на момент их составления и больше не задают порядок текущей работы. Использовать source queue.

Текущая точка: artifacts run `46703879342` восстановлены; 226 MP3 независимо проверены; все 230 synthetic MANUAL_RECOVERY rows обогащены. Следующий активный источник — FkCensorData README mapping: получить tracklists всех 63 album IDs, проверить direct track-ID candidate и разобрать 16 title-only matches. До закрытия этой работы динамические провайдеры не запускать.

Правило закрытия: полный охват источника, raw results, все доступные аудио, failure CSV по всем проблемам, merge в центральные каталоги, source report и точные счётчики. Новый источник добавлять в конец очереди.

