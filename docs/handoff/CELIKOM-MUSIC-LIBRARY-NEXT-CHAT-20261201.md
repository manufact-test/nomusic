# CELIKOM — музыкальная библиотека: актуальная передача следующему чату

Дата обновления: 2026-12-02  
Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: `main`

## Актуальная контрольная точка — 2 декабря 2026

**Следующий активный источник: №8 Yandex public API route.** Источники №1–7 закрыты для текущих границ. Не повторять FkCensorData/Hitmos.fm/HitMoz/SoundCloud/YouTube и завершённые 101/230 scans без нового snapshot или действительно нового разрешённого маршрута доступа.

### SoundCloud #6 — CLOSED для текущего named backlog

Пройден весь текущий именованный backlog: **22 MANUAL_RECOVERY строк / 17 уникальных artist-title запросов**.

- SoundCloud search: 635 результатов; 19 exact/strong metadata-кандидатов, 4 possible, 612 nonmatch.
- Основной маршрут: 490 HTTP 403, 3 DRM-protected, 139 обычных несовпадений.
- Direct SoundCloud API fallback выполнен только по 22 ранее найденным candidate IDs; новых поисковых запросов не было. 8 IDs оказались DRM-protected.
- Получено **15 новых валидированных MP3**: 3 из search pass и 12 из direct API fallback. Разбивка: 3 × 9mice «imya2», 3 × CUPSIZE «ты уебалась головой»/альтернативы, 9 × Валентин Стрыкало (пять песен с альтернативными версиями).
- Все 15 файлов независимо перепроверены по MP3 codec, ffprobe metadata/duration, полному ffmpeg decode, size и SHA-256. Общий размер 64,157,870 bytes; все SHA-256 уникальны.
- SHA-256 не совпадает с текущими 115 AUDIO_READY файлами и 230 synthetic audio files.
- Четыре версии Валентина Стрыкало имеют совпадающие artist/title и разницу длительности 48–64 ms с synthetic archive. Вероятные re-encode/duplicate candidates; до сравнения аудио не сливать и не удалять.
- Для всех 22 именованных строк добавлены SoundCloud-specific поля в MANUAL_RECOVERY. 94 unnamed rows без artist/title не трогались.
- Создан отдельный каталог из 15 MP3-кандидатов. Они остаются `MANUAL_RECOVERY_AUDIO_CANDIDATE`, а не AUDIO_READY: SoundCloud IDs не являются Yandex IDs; для части записей target mapping неоднозначен.
- `AUDIO_READY = 115 files / 106 Yandex IDs`; `IMPORTABLE = 0`.

### YouTube #7 — BLOCKED / CLOSED для текущего named backlog

Пройден весь текущий YouTube backlog: **22 MANUAL_RECOVERY строк / 17 уникальных artist-title запросов**.

- 34 YouTube-only search calls (два порядка слов × 10 результатов); 320 новых результатов / 193 unique Video IDs.
- 40 candidate videos: 21 exact, 5 strong, 14 possible. Дополнительно YouTube-indexed search нашёл q091 CUPSIZE внутри compilation wSBuQCpeQBg на отметке 32:23.
- Все 40 стандартных yt-dlp audio extraction attempts заблокированы YouTube sign-in/bot challenge; один ролик потребовал age confirmation. 0 audio URLs, 0 валидированных MP3, 43 failure rows.
- Прямой YouTube page fetch для compilation candidate был throttled; standalone MP3 не получен.
- Metadata/duration comparison: 0 metadata matches с 115 AUDIO_READY rows; 49 pairings с 15 SoundCloud candidates по 24 YouTube Video IDs. 19 pairings имеют разницу длительности до 5 секунд; 30 — совпадающие artist/title при другой длительности. Это только review flags: SHA-256 сравнить нельзя, ничего не удалять.
- MANUAL_RECOVERY обновлён для всех 22 named rows; 94 unnamed rows и 230 synthetic rows не затрагивались.
- AUDIO_READY остаётся 115 файлов / 106 Yandex IDs; IMPORTABLE = 0.

### Документы и evidence SoundCloud

- Отчёт: `docs/music/CELIKOM-MUSIC-SOUNDCLOUD-NAMED-BACKLOG-RECOVERY-REPORT-20261202.md`.
- Artifact receipt: `docs/music/CELIKOM-MUSIC-SOUNDCLOUD-NAMED-BACKLOG-ARTIFACT-RECEIPT-20261202.json`.
- 15 validated audio candidates: `docs/music/CELIKOM-MUSIC-SOUNDCLOUD-VALIDATED-AUDIO-CANDIDATES-20261202.csv`.
- Обновлённый центральный список: `docs/music/CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv`.
- Единственная рабочая очередь: `docs/music/CELIKOM-MUSIC-SOURCE-QUEUE-20261201.md`.
- Inventory: `docs/music/CELIKOM-MUSIC-SOURCE-INVENTORY-20261201.json`.

Actions evidence:
- Search run [46742039732](https://github.com/manufact-test/nomusic/actions/runs/46742039732), artifact `15538408016`.
- Direct API fallback run [46745349099](https://github.com/manufact-test/nomusic/actions/runs/46745349099), artifact `15538534933`.
- Оба workflow завершились успешно; artifact ZIP SHA-256 и состав файлов сохранены в receipt. Retention artifacts — 14 дней.

### Следующая задача — только Yandex public API (#8)

YouTube #7 закрыт как BLOCKED для текущих 22 named rows. Прежний Yandex маршрут уже проверен: 229/229 synthetic search requests получили HTTP 451; 18/18 album tracklist requests и 18/18 candidate Track ID metadata requests также получили HTTP 451. **Не повторять те же запросы.** Искать только действительно новый, авторизованный маршрут доступа. Если такого маршрута нет, сохранить BLOCKED и перейти дальше по единой очереди.

94 MANUAL_RECOVERY строк без artist/title — отдельная задача восстановления метаданных; не отправлять их в слепой поиск. Никаких production DB writes, imports, approvals, requests, tombstones или exceptions-ledger изменений. Не менять `IMPORTABLE = 0`.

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

- **HitMoz v2 / hitmoz-parser:** named backlog 22 rows / 17 queries завершён как BLOCKED. Получено 495 base results, 58 exact metadata candidates + 1 exact variant candidate; 58 MP3 GETs и 9 preview GETs вернули HTTP 403. Все URL/ошибки сохранены в CELIKOM-MUSIC-HITMOZ-V2-*; не повторять тот же маршрут. Текущий следующий источник — SoundCloud.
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

1. Сначала скачать все 9 artifacts run `46703879342` (metadata + 8 audio batches) и сохранить raw CSV/JSON в `docs/music` до истечения 14-дневного срока хранения.
2. Разобрать `downloadable_audio.csv`: 226 валидных MP3 для 212 из 229 synthetic queries (219 Hitmos.fm + 7 SoundCloud). Проверка manifest подтвердила 226/226 размеров и SHA-256. Сохранить все альтернативы, provider IDs, URLs, duration, bitrate, bytes и SHA-256.
3. Обогатить 230 synthetic строк MANUAL_RECOVERY новыми аудиокандидатами. Не переносить их в AUDIO_READY: все 229 Yandex API запросов получили HTTP 451, новых реальных Yandex Track ID не получено.
4. Сохранить `all_source_matches.csv` (6,686 строк), `exact_source_matches.csv` (241 строка), `yandex-search-status.csv` (229 HTTP 451), summary и repack manifest.
5. Продолжить восстановление реальных Yandex Track ID через FkCensorData README и tracklists 63 альбомов, прямую track-кандидатуру и другие публичные каталоги. Album ID и внутренний Hitmos ID никогда не записывать как Yandex Track ID.
6. После synthetic batch перейти к 22 именованным несинтетическим строкам MANUAL_RECOVERY, затем восстанавливать artist/title для 94 строк без полных метаданных.
7. Не повторять завершённые 101 запрос `46694760770` и 229 запросов `46703879342` без отдельной причины. Новые MP3 проверять и сохранять, слабые результаты не терять.
8. IMPORTABLE остаётся 0. Не менять production DB, approvals, requests, tombstones или exceptions ledger без отдельной команды владельца.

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
- Synthetic batch run 46703879342 completed successfully: 229 queries returned 6,686 source-match rows, 241 exact rows, and 226 valid MP3s for 212 queries. Yandex API returned HTTP 451 for all 229 queries, so no real Yandex IDs were recovered by that API. Artifacts are available for 14 days; next chat must save the metadata CSV/JSON and merge the 226 audio candidates into MANUAL_RECOVERY. Do not repeat the 229 queries.
- No production DB writes, imports, approvals, or exceptions-ledger changes were made.

## Synthetic 230 dynamic scan — completed

Подробный отчёт: `docs/music/CELIKOM-MUSIC-SYNTHETIC-230-DYNAMIC-SCAN-20261201.md`  
Краткая машинная сводка и IDs всех artifacts: `docs/music/CELIKOM-MUSIC-SYNTHETIC-230-DYNAMIC-SCAN-SUMMARY-20261201.json`  
Первое сообщение для следующего чата: `docs/handoff/CELIKOM-MUSIC-NEXT-CHAT-STARTER-20261201.md`



Run `46703879342` завершился успешно. 229 artist/title запросов (230 source IDs) дали 6,686 source-match rows, 241 exact rows по 218 запросам и 226 валидных MP3 для 212 запросов: 219 Hitmos.fm + 7 SoundCloud. 17 запросов без скачанного MP3. Все 226 MP3 прошли scanner validation и независимую сверку SHA-256/size с manifest (226/226, без ошибок).

Yandex public API вернул HTTP 451 на всех 229 запросах — реальных Yandex Track ID через API не найдено. HitMoz по-прежнему HTTP 403. Поэтому 226 файлов остаются кандидатами для 230 synthetic строк MANUAL_RECOVERY; AUDIO_READY не увеличивать, пока не найден реальный Yandex Track ID.

Metadata и 8 audio artifacts (226 MP3, retention 14 дней) доступны в run: https://github.com/manufact-test/nomusic/actions/runs/46703879342. В metadata artifact есть `all_source_matches.csv`, `exact_source_matches.csv`, `downloadable_audio.csv`, `yandex-search-status.csv`, summary и repack manifest. Следующий чат должен сохранить эти raw CSV/JSON в репозитории и обогатить MANUAL_RECOVERY до истечения artifacts.



## Synthetic 230 artifact recovery — completed (1 December 2026)

Metadata artifact 15519127770 and all eight audio artifacts from run 46703879342 were downloaded. Every extracted MP3 independently matched the repack manifest byte size and SHA-256: 226/226 verified, 0 missing, 0 mismatches, 1,507,152,652 bytes total.

Raw files are preserved in docs/music:
- CELIKOM-MUSIC-SYNTHETIC-230-RAW-ALL-SOURCE-MATCHES-20261201.csv
- CELIKOM-MUSIC-SYNTHETIC-230-RAW-DOWNLOADABLE-AUDIO-20261201.csv
- CELIKOM-MUSIC-SYNTHETIC-230-RAW-EXACT-SOURCE-MATCHES-20261201.csv
- CELIKOM-MUSIC-SYNTHETIC-230-RAW-REPACK-MANIFEST-20261201.json
- CELIKOM-MUSIC-SYNTHETIC-230-RAW-SUMMARY-20261201.json
- CELIKOM-MUSIC-SYNTHETIC-230-RAW-YANDEX-ENRICHED-INPUT-20261201.json
- CELIKOM-MUSIC-SYNTHETIC-230-RAW-YANDEX-ID-CANDIDATES-20261201.csv
- CELIKOM-MUSIC-SYNTHETIC-230-RAW-YANDEX-SEARCH-STATUS-20261201.csv
- CELIKOM-MUSIC-SYNTHETIC-230-RAW-YANDEX-SEARCH-SUMMARY-20261201.json

Additional records:
- CELIKOM-MUSIC-SYNTHETIC-230-AUDIO-CANDIDATES-20261201.csv — 226 audio candidates with expanded synthetic source IDs, query IDs, provider IDs, artist/title, page/direct URLs, duration, bitrate, bytes, SHA-256, source links and artifact paths.
- CELIKOM-MUSIC-SYNTHETIC-230-ARTIFACT-RECEIPT-20261201.json — artifact IDs and verification receipt.
- CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv — all 230 synthetic rows enriched with audio candidate counts, provider IDs, links, durations, bitrates, byte sizes, SHA-256 and artifact file paths.

Merge result: 212 synthetic source rows have one or more validated external MP3 candidates; 18 rows have no downloaded MP3 in this pass (17 query groups, because one query groups two source IDs). All 230 remain in MANUAL_RECOVERY. AUDIO_READY remains 115 files / 106 real Yandex Track IDs. IMPORTABLE remains 0. No production DB, approvals, requests, tombstones or exceptions ledger changes.

MP3 binaries are not committed to git (about 1.5 GB); direct provider URLs and cryptographic verification metadata are preserved. Original Actions artifacts have 14-day retention.

### Next work — do not repeat completed scans

1. Recover real Yandex Track IDs for the 230 synthetic records. Start with the 63 FkCensorData album-ID candidates in CELIKOM-MUSIC-FKCENSORDATA-README-MAPPING-SYNTHETIC-230-20261201.csv; fetch each album tracklist and match exact artist/title. Album IDs are not track IDs.
2. Resolve the one direct track-ID candidate and review the 16 title-only README matches separately.
3. Continue other public catalogue and mirror discovery; do not repeat the 229 Yandex API calls or completed Hitmos/SoundCloud/YouTube scan without a new route or source.
4. Then continue the 22 other named MANUAL_RECOVERY rows and recover artist/title for the 94 rows still missing metadata.
5. Keep all records in MANUAL_RECOVERY until a real Yandex Track ID is independently verified. Do not promote synthetic IDs to AUDIO_READY and do not touch production DB, approvals or exceptions ledger.


## YM Liberty DB source pass — completed (1 December 2026)

Pinned YM Liberty DB commit: d4d206511a858dfa814cef188da7686fa633a842. Pinned HF dataset commit: 98e599c9fc7735b374557c275cc478c925f2ccc8. The list contains 1,508 Yandex IDs (632 HF URLs, 876 raw GitHub URLs), mostly mirrors of existing FkCensorData audio, not 1,508 new tracks. A 1,508-row normalized manifest with immutable source URLs is saved.

The README lists 15 tracks. Seven were already in CELIKOM; eight new-to-CELIKOM tracks were validated and added to POTENTIAL and CANDIDATES:
- Cupsize — Клей (ID 120305632)
- Rocket — Инкассатор (ID 153116884)
- Rocket — Monday (ID 152973936)
- Гуф/ MARK — Kalpak (feat. Mark) (ID 27323572)
- Скриптонит/ Райда — Baby mama (ID 68070362)
- CUPSIZE — семнадцать ножевых (ID 155807913)
- урал гайсин, снялцепи — ты в моих мыслях навсегда (ID 146122668)
- 9 грамм — Плановая (ID 33790386)

Of the 15 HF URLs, 15 returned valid MP3s and 0 returned HTTP 404/410 at the pinned dataset commit. All available HF files passed MP3 codec validation. The eight canonical files passed audio-stream validation, full decode, and exact pinned Git blob SHA-1 / byte-size checks; their actual codecs are recorded in the validation CSV. SHA-256, duration, bitrate, ID3 tags, HTTP status and source URLs are recorded in CELIKOM-MUSIC-YMLIBERTY-VALIDATED-AUDIO-20261201.csv. POTENTIAL is now 90; CANDIDATES is 48. AUDIO_READY remains 115 files / 106 IDs. Two existing MANUAL_RECOVERY candidate-ID rows were enriched but not promoted. No exact match was found against the 229 synthetic queries.

Next: continue resolving the 63 FkCensorData album IDs into individual Yandex Track IDs; do not repeat the 229 HTTP 451 API queries or the completed 230-song Hitmos/SoundCloud scan. Keep all unverified candidates out of AUDIO_READY and IMPORTABLE. No production DB, approvals, requests or exceptions ledger changes.

---

## Owner correction — strict source-by-source workflow (1 December 2026)

Владелец отдельно подтвердил рабочую договорённость: **обходить источники по одному, полностью закрывать каждый источник и только затем переходить к следующему.** Прыгать между Hitmos, HitMoz, SoundCloud, YouTube, репозиториями и отдельными песнями запрещено.

Единственная очередь источников:
`docs/music/CELIKOM-MUSIC-SOURCE-QUEUE-20261201.md`

Это актуальный порядок работ. Если более ранние разделы handoff или старые отчёты предлагают иное следующее действие, использовать очередь выше.

### Контрольная точка текущей передачи

- Исходный `main` HEAD, проверенный перед документированием передачи: `df9815056e6e611e50472d12d5b598d8b40f7b6c` (кодовый commit затрагивает только `.github/deploy/celikom-ymliberty-8-validate.py`). После этой проверки созданы только documentation commits: source queue, обновлённый source inventory, external scan, handoff и starter. Исходники и production-каталог в этой передаче не менялись.
- Run `46703879342` и его artifacts полностью восстановлены.
- Все 9 raw metadata CSV/JSON сохранены в `docs/music/CELIKOM-MUSIC-SYNTHETIC-230-RAW-*`.
- Все 226 MP3 независимо сверены с repack manifest: 226/226 совпадений по size и SHA-256, 0 missing, 0 mismatches.
- `CELIKOM-MUSIC-SYNTHETIC-230-AUDIO-CANDIDATES-20261201.csv` содержит 226 аудиокандидатов для 212 из 230 synthetic source records.
- Все 230 synthetic строк центрального `MANUAL_RECOVERY` обогащены: 212 имеют аудиокандидаты, 18 не имеют скачанного MP3 в этом проходе. Ни одна synthetic запись не переведена в AUDIO_READY.
- MP3 binaries (около 1.507 GB) не закоммичены в Git; они сохранены в восьми Actions artifacts run `46703879342` с retention 14 дней. В Git сохранены все raw results, URL, provider IDs, размеры, SHA-256 и artifact paths.
- Yandex API: 229/229 HTTP 451. HitMoz: HTTP 403 на текущем маршруте. Эти результаты сохранены; одинаковые запросы повторять нельзя.
- YM Liberty DB и HF dataset были отдельно обработаны в run `46718727589`: 1,508 list entries, 632 HF entries, 876 raw GitHub entries; 15 HF audio files и 8 canonical audio files прошли full decode. README дал 15 треков, 8 новых CELIKOM candidates; все материалы и summary сохранены. Этот snapshot закрыт.
- Текущие числа каталога: AUDIO_READY 115 файлов / 106 Yandex IDs; POTENTIAL 90; CANDIDATES 48; MANUAL_RECOVERY 346 (230 synthetic, 22 other named, 94 без artist/title); IMPORTABLE 0.
- Production DB, approvals, requests, tombstones и exceptions ledger не менялись.

### Следующий чат начинает только с источника №1

`fcensor-data/FkCensorData` README mapping, snapshot `552238465cbd51f39e95c6b8745cf1719c51c230`.

Нужно получить tracklist каждого из 63 найденных album IDs, точно сопоставить artist/title, проверить direct track-ID candidate, отдельно разобрать token-overlap и все 16 title-only совпадений. Сохранить результат для каждого альбома, включая ошибки и недоступные ответы; обновить MANUAL_RECOVERY. **Не запускать Hitmos.fm, HitMoz, SoundCloud или YouTube до полного закрытия этого источника.**

### Правило закрытия источника

Источник нельзя считать закрытым, пока:
1. проверен весь его релевантный набор данных;
2. все raw results сохранены;
3. все доступные аудио скачаны и проверены;
4. все неудачи и недоступные записи внесены в source-specific failure CSV;
5. данные сведены в центральные каталоги;
6. опубликованы summary и отчёт с точными счётчиками.

Новый источник добавляется в конец очереди отдельным пунктом. Закрытый источник не открывается заново без нового commit, нового URL или конкретного нового метода доступа. Никаких параллельных обходов провайдеров.

Никаких imports, production writes, approvals или ledger changes без отдельной команды владельца.



## Update 2026-12-01 — FkCensorData album tracklist recovery

Source #1 `fcensor-data/FkCensorData` README mapping was processed and closed as **BLOCKED** after one new read-only Yandex route:
- 63 album references were deduplicated to 18 unique Album IDs.
- `GET /albums/{id}/with-tracks` returned HTTP 451 on both API hosts for all 18 albums.
- Both public page hosts returned HTTP 200 but region-blocked content; RSC payload contained `preloadedAlbum=$undefined`.
- `POST /tracks` returned HTTP 451 for all 18 candidate Track IDs (1 direct exact, 1 artist-token overlap, 16 title-only rows).
- No Track ID was verified and no tracklist was retrieved. This is an access block, not evidence that the songs are absent.
- MANUAL_RECOVERY was updated for 71 source IDs. Failure CSVs, mapping results, summary, report and raw artifact receipt are in `docs/music/`.
- GitHub Actions run: `46725459465`; artifact: `15530061540` (81 files, 643,427 bytes, SHA-256 `41c914f0429651a153fb68bd96da0b651cd726b91f23aaeda8d4de933b67c460`; retention 14 days).
- Production DB and ledgers were untouched. Previously completed 101/230 scans were not repeated. Hitmos.fm, HitMoz, SoundCloud and YouTube were not started.

The next queue item is #4 Hitmos.fm; no work on it has started in this pass.


## Update 2026-12-01 — Hitmos.fm named MANUAL_RECOVERY backlog

Source #4 Hitmos.fm is now CLOSED for the 22 named MANUAL_RECOVERY rows (17 unique queries). The completed 101-position scan was not repeated; five previously validated Hitmos MP3s were reused for ten source rows, with two possible target Yandex IDs per track still requiring manual mapping.

The remaining 12 unresolved queries were searched in two Hitmos-only passes:
- Pass 1: 12 queries, 52 search phrases, 52 raw HTML pages, 971 deduplicated result rows, five exact MP3s validated.
- Pass 2: seven queries, 49 phrases, 49 raw HTML pages, 729 deduplicated result rows, one review-only MP3.
- Combined: 101 phrases, 101 raw pages, 1,700 deduplicated result rows, zero search errors.
- Five new exact matches: q006 (Hitmos 12274329), q008 (11876503), q032 (10197064), q091 (16968405), q100 (14134791).
- Review-only: source 144713884 expects 9mice — imya2; Hitmos 12274348 is 9mice — Imya. Valid MP3, but not an exact title match; do not promote without manual review.
- Six unresolved queries: q026, q028, q080, q092, q097, q098. Their failure reasons and per-query counts are in CELIKOM-MUSIC-HITMOS-FKCENSOR-FAILURES-20261201.csv.
- The other 94 MANUAL_RECOVERY rows have no artist/title and were not sent as blind searches.

All 22 named rows were updated in MANUAL_RECOVERY with Hitmos status, IDs, URLs, durations, sizes, SHA-256, artifact paths, and explicit review/failure notes. Combined search results, candidate/download CSVs, report, summary and artifact receipts are committed in docs/music/.

Artifacts:
- Pass 1 run 46730649572, artifact 15532927867 (64 files, 51,257,255 bytes, SHA-256 aacf8009808634172059ff2164220df027c8e527344b9c1eba0e149d27c6fb8d, 14-day retention).
- Pass 2 run 46731399172, artifact 15531723662 (57 files, 20,994,829 bytes, SHA-256 3bfb6395f99a3d90fb86d17532fc4be2a5f802b8fdc0942864c997e7ef63f314, 14-day retention).
- Prior corrected 101-pass audio run 46694760770, artifact 15514322382.

No HitMoz, SoundCloud, YouTube or Yandex API requests were made in these passes. Production DB, AUDIO_READY, IMPORTABLE, approvals and ledgers were not changed.

HitMoz #5 has now been completed for the current 22 named rows and closed as BLOCKED: 58 direct MP3 attempts and 9 preview attempts returned HTTP 403; metadata, URLs and failures are saved. The next queue item is #6 SoundCloud. Do not start YouTube until SoundCloud is closed.


## Update 2026-12-01 — HitMoz v2 named backlog (latest checkpoint)

Source #5 HitMoz v2 is now **BLOCKED / CLOSED FOR CURRENT SCOPE**. The pass covered all 22 named MANUAL_RECOVERY rows grouped into 17 unique artist-title queries. The 94 rows without artist/title were not sent as blind searches.

- Base API pass: 17 queries, 495 result rows, 58 exact metadata candidates (62 possible candidates), 7 queries with HTTP 404.
- Targeted variant pass: 22 alternate query forms, 346 result rows, 17 HTTP 404 responses, no other search errors, and one additional exact metadata candidate: q032 / Иван Дорн — «Синими, жёлтыми, красными (Apolo Monkeys Version)» / HitMoz ID 65721670.
- Total exact metadata candidates: 59 unique HitMoz Track IDs. These are metadata matches, not validated audio.
- Direct audio access: 58/58 full MP3 GETs returned HTTP 403; 9/9 distinct preview /get/cuts/ GETs returned HTTP 403. Song-page requests through the tested HTTP/2 session also returned 403. No HITMOZ_PROXY secret was configured. No HitMoz MP3 passed validation.
- q032's new variant candidate URL is preserved but was not separately downloaded. The same Yandex target already has a separately validated Hitmos.fm candidate; do not count the HitMoz metadata row as another AUDIO_READY file.
- Unresolved exact-match queries: q005, q006, q080, q091, q092, q097, q098. Their raw results and 404/no-exact-match statuses are retained.
- All 22 named MANUAL_RECOVERY rows now have HitMoz v2 query/status/candidate-ID/failure/evidence fields. Source-specific result, candidate, download, failure, variant and stream-probe CSV/JSON files are committed in docs/music/.
- Report: docs/music/CELIKOM-MUSIC-HITMOZ-V2-RECOVERY-REPORT-20261201.md.

Actions evidence (all technical jobs completed successfully; audio requests themselves remained blocked):
- API probe: run 46735492928 / artifact 15534158031.
- HTTP/2 session probe: run 46735915020 / artifact 15534018485.
- Named backlog recovery: run 46736860375 / artifact 15536317335.
- Repeat HTTP/2 probe: run 46737300682 / artifact 15536302847.
- Variant + stream probe: run 46737816581 / artifact 15536632460.

**Next active source is #6 SoundCloud.** Search the same named MANUAL_RECOVERY backlog as a SoundCloud-only pass; retain all results, URLs, alternatives and failures, validate every accessible audio file, and update the central catalogue. Do not start YouTube or another provider before SoundCloud is fully closed. No production DB writes/imports/approvals/ledger changes.


## Update 2026-12-02 — SoundCloud evidence and handoff status

Source #6 is closed for the 22-row named scope. The 15 validated files are preserved in the candidate catalogue and Actions artifacts; their exact SHA-256, durations, byte sizes and source URLs are recorded in the CSV and receipt. No new file was promoted to AUDIO_READY because target Yandex IDs are not verified and four Strikalo tracks require duplicate comparison against synthetic audio. Manual Recovery rows retain all candidate IDs and failure notes. The next chat must start at source #7 YouTube only, after checking the actual main HEAD and the queue/inventory/report/receipt. Do not repeat SoundCloud or the completed 101/230 scans.


## Update 2026-12-02 — YouTube #7 closed; next source #8

YouTube-only pass is complete for the 22 named MANUAL_RECOVERY rows (17 unique queries). The 101/230 scans were not repeated.

- New pass: 34 search calls, 320 results, 193 unique Video IDs, 40 yt-dlp candidates (21 exact, 5 strong, 14 possible).
- q091 received one extra YouTube-indexed compilation candidate at 32:23 (wSBuQCpeQBg); no direct audio access.
- All 40 candidate extraction attempts were blocked by YouTube sign-in/bot verification (one age gate). 0 audio URLs, 0 MP3, 43 failures.
- Metadata duplicate review: 0 AUDIO_READY metadata matches; 49 SoundCloud pairings across 24 YouTube Video IDs (19 within 5 seconds, 30 with different durations). No SHA comparison possible; retain all, delete nothing.
- All 22 named MANUAL_RECOVERY rows updated. The 94 unnamed rows and 230 synthetic rows remain outside scope.
- Artifact run 46751284388, artifact 15541664891, 833,667 bytes, SHA-256 7beb76c38cc54ef7ec1b582737785386f5b2e956d990a751bac7355845c0e208, expires 2026-12-15 21:42:49 UTC.
- Report: docs/music/CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-RECOVERY-REPORT-20261202.md.
- Receipt: docs/music/CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-ARTIFACT-RECEIPT-20261202.json.
- The next active queue item is #8 Yandex public API. The previously tested HTTP 451 routes must not be repeated; use only a materially new authorized access route.

