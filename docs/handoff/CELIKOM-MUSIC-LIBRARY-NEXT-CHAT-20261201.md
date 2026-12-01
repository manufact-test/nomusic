# CELIKOM — музыкальная библиотека: актуальная передача следующему чату

Дата обновления: 2026-12-01  
Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: `main`

## 1. Главное поручение владельца — не менять смысл задачи

Нужно продолжать **массовый поиск песен и аудиофайлов**, а не разрабатывать новые сложные способы оценки каждого кандидата.

Для каждой найденной песни:
- Если есть реальный Yandex Track ID (или хотя бы ID/название/исполнитель) и аудиофайл удалось скачать и проверить — заносить в отдельный список AUDIO_READY.
- Если аудиофайл не найден, ID синтетический, сопоставление не удалось или источник недоступен — сохранять в MANUAL_RECOVERY с ID, названием/исполнителем, всеми ссылками и короткой причиной.
- Сырые результаты поиска не терять, даже если совпадение не идеальное.
- Не тратить часы на доказательство того, почему файл не подходит: сохранить результат и перейти к следующему источнику/треку.
- Не ограничиваться партиями по 200 и не останавливаться на старых источниках. Искать дальше, пока есть новые каналы.

**Никаких импортов и изменений production DB без отдельной команды владельца.** AUDIO_READY — это подготовленные аудиофайлы, а не разрешение на импорт. IMPORTABLE пока 0.

## 2. Самая важная новая находка — Hitmos.fm

Hitmos.fm действительно содержит нужные аудиозаписи и работает как динамический поисковый источник.

- Поиск: https://rus.hitmos.fm/search?q={artist+title}
- Прямые MP3: host `dwc1.hitmos.fm`
- Реализация парсера в другом проекте: https://github.com/justman-1/HomeMusic-public/blob/master/hub/app/providers/hitmos_fm.py
- В Next.js RSC-данных страницы находятся track ID Hitmos, исполнитель, название, длительность и прямой MP3 URL.
- Внутренний Hitmos song ID **не является** Yandex Track ID. Хранить их раздельно.

### Контрольный проход по девяти новым Yandex ID

Результат исправленного прохода:
- 9 поисковых запросов.
- 154 результата Hitmos.fm.
- 12 точных аудио-кандидатов, скачанных и прошедших MP3 decoder.
- 9 разных Yandex Track ID найдены.
- Все 12 файлов имеют duration, bitrate, size и SHA-256.
- Битрейт 192 или 320 kbps.
- Три песни имеют альтернативные версии: «Анна Шой», «Bounce», «Soul (Remix)».

### Полный проход по 101 именованному кандидату

Первый run завершился успешно, но работал со старым matcher:
- Hitmos.fm вернул 2 450 результатов.
- Повторная независимая проверка сырых строк нашла **86 точных artist/title совпадений по 80 запросам/позициям; в источнике 85 target ID-кандидатов, поскольку у пяти записей неоднозначный play_id mapping**.
- SoundCloud вернул 358 результатов; YouTube — 385.
- Старый matcher скачал только 21 Hitmos MP3 и 3 SoundCloud MP3 (всего 24 валидных файла), хотя точных Hitmos совпадений было намного больше.
- Artifact содержит все 2 456 строк поиска и 24 проверенных MP3.

Run старого matcher: https://github.com/manufact-test/nomusic/actions/runs/46691597587

Повторный полный run с исправленным matcher завершился успешно:
https://github.com/manufact-test/nomusic/actions/runs/46694760770

В corrected run получено 2 450 результатов Hitmos.fm, 82 строки со статусом match по 76 запросам; все 82 Hitmos MP3 скачаны и проверены. Дополнительно скачано 11 MP3 с SoundCloud. Всего 93 валидных файла. Первоначальные 86 exact rows относились к независимому аудиту сырых результатов старого прохода; это не количество скачанных файлов.

| Yandex ID | Исполнитель | Название | Hitmos IDs | Файлов |
|---|---|---|---|---:|
| 106555086 | M()eSTRo, ChipaChip | Анна Шой | 12034566, 12039669 | 2 |
| 24629098 | Anacondaz | Поколение | 9987001 | 1 |
| 58978662 | МУККА | Мама, я пьян | 11010879 | 1 |
| 118789629 | Маленький ярче | BESTIE | 12363575 | 1 |
| 80585505 | УННВ | Активация | 12680916 | 1 |
| 34110860 | Элджей | Bounce | 9966022, 9881987 | 2 |
| 63607808 | 4К | Делаем дела | 11157354 | 1 |
| 47548139 | Пика | Ультрафиолет | 12751112 | 1 |
| 53839015 | YUNG TRAPPA, i61, Thomas Mraz | Soul (Remix) | 11608713, 11121383 | 2 |

Подробные данные:
- `docs/music/CELIKOM-MUSIC-HITMOS-EXACT-MATCHES-NEW-9-20261201.csv` — 12 MP3, прямые ссылки, Hitmos IDs, Yandex IDs, duration, bitrate, SHA-256.
- `docs/music/CELIKOM-MUSIC-HITMOS-DYNAMIC-SCAN-20261201.md` — отчёт по источнику и исправлению.
- `docs/music/CELIKOM-MUSIC-CATALOG-READY-TO-UPLOAD-20261201.csv` — общий список 27 проверенных аудиофайлов для 24 Yandex IDs.
- `docs/music/CELIKOM-MUSIC-CATALOG-POTENTIAL-20261201.csv` — 82 аудио-backed кандидата.
- `docs/music/CELIKOM-MUSIC-CATALOG-CANDIDATES-20261201.json` — 40 кандидатов с artist/title.

Actions run исправленного прохода:  
https://github.com/manufact-test/nomusic/actions/runs/46693266122

В artifact этого run лежат:
- `downloadable_audio.csv` — все 12 скачанных MP3.
- `all_source_matches.csv` — все 154 результата поиска, включая слабые совпадения.
- `downloads/` — 12 MP3.
- `summary.json` — счётчики и ошибки.

Первый проход по тем же 9 ID: https://github.com/manufact-test/nomusic/actions/runs/46692179742. Он скачал только 2 файла из-за ошибки matcher, но сохранил ещё 28 результатов SoundCloud и 35 YouTube.

### Исправленная ошибка matcher

Старый код сравнивал wanted artist с объединённой строкой `found_artist + found_title`. Поэтому даже точные совпадения вроде «Anacondaz — Поколение», «МУККА — Мама, я пьян», «УННВ — Активация» ошибочно считались сомнительными.

Исправление уже в main:
- исполнитель и название сравниваются независимо;
- точное название + совпадение не менее половины токенов исполнителя считается кандидатом;
- сканер скачивает до пяти вариантов одного провайдера на один запрос, а не только первый вариант.

Код: `.github/deploy/celikom-music-dynamic-provider-scan.py`  
Коммит исправления matcher: `56c4aba3cb249f7defc8c1bbb0c2ccfa126bc7fb`  
Последний коммит сканера: `ccac1c7ca1df2be7e7128796bfc05b129591e54f` — добавлен отдельный `exact_source_matches.csv` в будущие artifacts. Текущий run `46694760770` стартовал до этого последнего изменения, поэтому в нём может быть только `all_source_matches.csv`; exact rows можно отфильтровать по `status=match`.

## 3. Состояние поиска по другим динамическим источникам

- **HitMoz / hitmoz-parser:** поиск ранее находил 119 прямых ссылок по 23 кандидатам, но текущие попытки скачать через все проверенные зеркала заканчиваются HTTP 403 (последняя ошибка от `hitmo.me`). Не считать источник пустым; оставить как fallback и продолжать только если появится рабочее зеркало/маршрут.
- **SoundCloud:** 28 результатов в первом тестовом проходе по девяти ID. Сохранять найденные страницы и ссылки.
- **YouTube:** 35 результатов в первом тестовом проходе по девяти ID. Сохранять найденные страницы и ссылки.
- **Hitmos.fm:** основной приоритет для массового прохода, потому что прямые MP3 уже реально скачиваются и проходят проверку.

## 4. Текущие каталоги — актуальное состояние

| Файл | Текущее содержимое |
|---|---|
| `CELIKOM-MUSIC-CATALOG-READY-TO-UPLOAD-20261201.csv` | **115 проверенных MP3 / 106 разных Yandex Track ID** |
| `CELIKOM-MUSIC-CATALOG-IMPORTABLE-20261201.csv` | **0** — импорт не разрешён |
| `CELIKOM-MUSIC-CATALOG-POTENTIAL-20261201.csv` | 82 audio-backed кандидата, ещё не считать готовыми к импорту |
| `CELIKOM-MUSIC-CATALOG-CANDIDATES-20261201.json` | 40 позиций с artist/title и source metadata |
| `CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv` | **346 записей**: 252 с artist/title, 94 пока без полных метаданных |
| `CELIKOM-MUSIC-CATALOG-SYNTHETIC-AUDIO-READY-20261201.csv` | **230 аудиофайлов с synthetic ID**, сгруппированы в 229 уникальных artist/title запросов; требуется восстановить реальные Yandex ID |
| `CELIKOM-MUSIC-HITMOS-EXACT-MATCHES-NEW-9-20261201.csv` | 12 точных Hitmos MP3 для 9 Yandex ID |
| `CELIKOM-MUSIC-PLAYID-MAPPING-AMBIGUOUS-20261201.csv` | 5 неоднозначных случаев, 6 вариантов Hitmos URL |

В 346 строках MANUAL_RECOVERY находятся 230 synthetic audio records, 22 другие записи с artist/title и 94 записи, которым ещё нужно восстановить artist/title. Не складывать 230 synthetic records с 346 повторно: они уже входят в MANUAL_RECOVERY.

115 AUDIO_READY — это подготовленные и проверенные MP3, не разрешение на импорт. Перед импортом нужен отдельный read-only live CELIKOM duplicate/status check.

## 5. Канонический источник и обновление, которое нельзя пропустить

Основной репозиторий источника: https://github.com/fcensor-data/FkCensorData

Ранее зафиксированный root commit: `1c5608202d490da1db90520e174d8d89d6117bde`.

После этого source обновился ещё на 9 коммитов; текущий HEAD на момент сканирования:
`cd2e40068ca9db60498dfde1128b6efe660aee02`.

В новом обновлении обнаружены девять новых Yandex ID:
- 106555086 — M()eSTRo, ChipaChip — Анна Шой
- 24629098 — Anacondaz — Поколение
- 58978662 — МУККА — Мама, я пьян
- 118789629 — Маленький ярче — BESTIE
- 80585505 — УННВ — Активация
- 34110860 — Элджей — Bounce
- 63607808 — 4К — Делаем дела
- 47548139 — Пика — Ультрафиолет
- 53839015 — YUNG TRAPPA, i61, Thomas Mraz — Soul (Remix)

В последнем canonical commit для этих ID не было `tracks/{ID}` аудиофайлов; альтернативные MP3 найдены на Hitmos.fm. Не считать внутренние Hitmos ID Yandex ID.

Инвентаризация canonical source:
- 2 457 уникальных аудиофайлов.
- 2 456 ID в storage manifest.
- 230 synthetic IDs требуют сопоставления.
- 1 файл `108484223` без storage metadata.

## 6. Активные Actions — проверить первыми

1. **Полный проход по 101 именованному кандидату со старым matcher** завершён успешно:  
   https://github.com/manufact-test/nomusic/actions/runs/46691597587  
   Результат: 2 450 Hitmos rows, 86 exact rows / 80 track queries / 85 target ID candidates (5 ambiguous mappings), 358 SoundCloud, 385 YouTube; 24 MP3 скачаны и проверены (21 Hitmos + 3 SoundCloud). В сыром артефакте все 2 456 результатов.

2. **Повторный полный проход по 101 кандидату с исправленным matcher** завершён успешно:  
   https://github.com/manufact-test/nomusic/actions/runs/46694760770  
   Результат: 93 валидных MP3, включая 82 Hitmos.fm и 11 SoundCloud; все файлы прошли ffprobe и SHA-256/size verification.

3. **Исправленный контрольный проход по девяти новым Yandex ID** завершён успешно:  
   https://github.com/manufact-test/nomusic/actions/runs/46693266122

Не повторять те же 101 поисковых запроса: corrected run завершён, результаты скачаны и каталогизированы. Исходный artifact разделён на три аудио-части и metadata-часть в recovery run https://github.com/manufact-test/nomusic/actions/runs/46700680766. Следующий поиск вести только по оставшимся, ещё не просканированным позициям.

## 7. Что делать следующему чату

1. Сначала проверить Actions run `46703879342`: Yandex ID discovery step уже завершился; provider scan по 229 запросам был в работе при последней проверке. Забрать metadata/audio artifacts сразу после завершения.
2. Не повторять завершённый 101-query scan `46694760770`. Его 93 валидных MP3 уже обработаны и учтены в AUDIO_READY.
3. Взять результаты Yandex discovery из artifact run `46703879342`: сохранить все найденные track IDs, ссылки и raw results; не считать title-only совпадения подтверждёнными.
4. После provider scan разобрать все новые MP3, проверить MP3 decoder, duration, SHA-256 и размер; новые проверенные варианты добавить в AUDIO_READY, все остальные raw results и причины — в MANUAL_RECOVERY.
5. Продолжить восстановление 230 synthetic IDs: 229 уникальных песен. README FkCensorData уже дал 81 строку совпадений по 70 запросам; 64 точных artist/title, 1 token-overlap и 16 title-only. Среди точных совпадений 63 ссылки на альбомы и одна прямая ссылка на трек. Album ID никогда не записывать как track ID.
6. После обработки synthetic batch перейти к оставшимся 22 именованным несинтетическим строкам MANUAL_RECOVERY, затем восстанавливать метаданные для 94 строк без artist/title.
7. Продолжать искать новые каталоги, зеркала и репозитории. HitMoz HTTP 403 считать блокировкой маршрута, не отсутствием каталога.
8. IMPORTABLE остаётся 0. Не импортировать, не менять production DB, approvals, requests, tombstones или exceptions ledger без отдельной команды владельца.

## Актуальное состояние после corrected 101-position scan — 1 декабря 2026

Full corrected run по 101 позиции завершён успешно: https://github.com/manufact-test/nomusic/actions/runs/46694760770

- Hitmos.fm: 2450 результатов; 82 строк exact match по 76 запросам; 82 MP3 скачаны.
- SoundCloud: 115 результатов; 11 MP3 скачаны.
- YouTube: 115 результатов; скачиваний нет.
- Всего: 2479 сырых строк поиска; 93 уникальных MP3; 87 запросов с аудио.
- 82 запросов имеют один target Yandex ID candidate; 5 запросов имеют неоднозначный mapping и остаются в MANUAL_RECOVERY; 14 запросов не получили валидный MP3.
- Все 93 файлов независимо прошли ffprobe; SHA-256 и размер совпали с CSV и repack manifest.
- AUDIO_READY: 115 файлов / 106 разных Yandex ID. Из нового прохода добавлено 88 файлов для 82 target ID candidates.
- MANUAL_RECOVERY: 346 записей; 80 восстановленных записей сняты с ручного поиска, 3 отсутствовавших no-audio кандидата добавлены.
- IMPORTABLE остаётся 0 до отдельной проверки Yandex ID и read-only duplicate/status check в CELIKOM.

Большой исходный artifact был разделён без изменения MP3 на три аудио-artifact и один metadata-artifact. Recovery run: https://github.com/manufact-test/nomusic/actions/runs/46700680766. Имена: celikom-dynamic-scan-46694760770-audio-01, -audio-02, -audio-03, -metadata.

Следующий этап: не повторять эти 101 запроса; расширить Hitmos.fm на оставшиеся записи MANUAL_RECOVERY с artist/title, сохранить новые raw results и MP3, отдельно разбирать пять неоднозначных play_id mapping. Production DB, approvals и exceptions ledger не менялись.

## Следующий проход: 230 synthetic audio IDs — запущен

Подготовлен отдельный input: `docs/music/CELIKOM-MUSIC-DYNAMIC-SOURCE-SEARCH-INPUT-SYNTHETIC-230-20261201.json`. В нём 230 synthetic source IDs сгруппированы в 229 уникальных artist/title запросов. Все 101 позиции предыдущего scan исключены.

Workflow: https://github.com/manufact-test/nomusic/actions/runs/46703879342

Порядок: read-only поиск кандидатов настоящих Yandex track ID через публичный каталог Яндекс Музыки; затем поиск HitMoz, Hitmos.fm, SoundCloud и YouTube. Сохранять все найденные Yandex ID, artist/title, ссылки, сырые результаты и MP3. Несколько Yandex ID не считать подтверждённым mapping. Production DB, approvals и exceptions ledger не менять.

## Дополнительный каталог для сопоставления 230 synthetic IDs

Найден и обработан родительский каталог fcensor-data/FkCensorData: https://github.com/fcensor-data/FkCensorData/blob/552238465cbd51f39e95c6b8745cf1719c51c230/README.md

В README 2 288 строк каталога. Для 229 уникальных synthetic artist/title запросов найдено 81 совпадение по 70 запросам: 64 точных совпадения title+artist, 1 совпадение с пересечением artist tokens и 16 только по title. Из 64 точных совпадений 1 содержит прямой Yandex track ID, 63 содержат только Yandex album ID. Album ID нельзя записывать как track ID; для 63 альбомов нужно получить tracklist и найти нужную композицию. CSV: `docs/music/CELIKOM-MUSIC-FKCENSORDATA-README-MAPPING-SYNTHETIC-230-20261201.csv`; summary: `docs/music/CELIKOM-MUSIC-FKCENSORDATA-README-MAPPING-SUMMARY-20261201.json`.

## FkCensorData candidates copied into MANUAL_RECOVERY

The row-level README cross-reference has been copied into MANUAL_RECOVERY for 65 synthetic source records. Two rows now carry candidate Yandex track IDs; 64 rows carry Yandex album ID candidates. The new columns are yandex_album_id_candidates, yandex_readme_mapping_status, and yandex_readme_source_url. Album IDs are explicitly not treated as track IDs and none of these records has been promoted to AUDIO_READY or IMPORTABLE solely on this evidence.

## Run-control note for synthetic batch

Initial unbounded Yandex lookup run 46702429237 was cancelled during the Yandex step before the HitMoz/Hitmos/SoundCloud/YouTube source scan. The bounded run 46703879342 is the active run; it uses short timeouts and a circuit breaker, then continues the source scan.

## Итоговая контрольная точка перед передачей — 1 декабря 2026

- Canonical source: 2,457 audio files; 2,456 storage-manifest IDs; 230 synthetic IDs plus one audio file without storage metadata.
- Completed named-track pass: 101 queries; Hitmos.fm returned 2,450 rows, with 82 exact match rows across 76 queries; 93 valid MP3s were downloaded (82 Hitmos.fm + 11 SoundCloud), covering 87 queries. Five mappings remain ambiguous; 14 queries had no valid audio.
- Current AUDIO_READY: 115 files / 106 Yandex Track IDs. POTENTIAL: 82 audio-backed candidates. CANDIDATES: 40 metadata-enriched entries. MANUAL_RECOVERY: 346 rows (230 synthetic, 22 other named, 94 missing artist/title). IMPORTABLE: 0.
- FkCensorData README cross-reference: 2,288 catalog rows; 81 candidate rows across 70 queries; 64 exact title+artist, 1 artist-token overlap, 16 title-only. Of the 64 exact matches, 63 point to albums and one to a track. 65 MANUAL_RECOVERY rows were enriched; two received a track-ID candidate (one exact, one token-overlap), and 64 received album-ID candidates.
- Active synthetic batch: run 46703879342, 230 source IDs / 229 unique artist-title queries. Yandex discovery step completed; provider scan step was still running at the last check. No artifacts had been published yet. Do not start a duplicate run unless this run fails or times out.
- No production DB writes, imports, approvals, or exceptions-ledger changes were made.

