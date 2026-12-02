# CELIKOM — актуальная передача по музыкальной библиотеке

Дата обновления: 2026-12-02
Репозиторий: manufact-test/nomusic
Ветка: main
HEAD перед финальным обновлением handoff: 08f9e04f08c2ded9cfc9001bcd302308b743c1fe. В продолжении сохранены DB-only report, 101-row ready list и обновлённые summary/register; следующий чат обязан проверить фактический main HEAD.

## Решение владельца

Никаких новых source/provider/API searches, повторных сканирований, ID3 probes или повторных скачиваний. Работаем только с уже сохранёнными MP3, CSV, manifests, отчётами и GitHub Actions artifacts.

## Реальное состояние

- **IMPORTABLE = 0.** 15 лучших аудиокандидатов не являются готовыми к импорту: validation run 46677203560 пометил все 15 как MANUAL_RECOVERY из-за неподтверждённого live Yandex ID и artist/title.
- AUDIO_READY: актуальный owner-facing список — **101 MP3 / 101 Yandex Track ID-кандидат** (`docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-101-20261202.csv`). Это прежние 98 DB_CLEAR файлов плюс 3 полностью декодированные MP3-производные из Opus; все 101 DB_CLEAR. Ещё 4 DB_CLEAR-кандидата из extra-19 остаются в MANUAL_RECOVERY до full-decode подтверждения. Live Yandex ID/artist/title verification по-прежнему не выполнена; IMPORTABLE = 0.
- Synthetic archive: 226 MP3 для 212 из 230 source IDs. Найдено 38 точных SHA совпадений с AUDIO_READY candidate pool (35 source IDs; target IDs не подтверждены). После дедупликации между пулами остаётся 188 MP3 для 177 source IDs: 177 primary, 4 redundant encodes, 7 alternate/mismatch review.
- Сохранённые README mapping дают 18 track-ID candidate rows по 8 source queries: 1 exact artist/title candidate (Scally Milano — Гнида / 97277430), 1 artist-token overlap candidate и 16 title-only candidates. Все unverified; 63 album tracklists заблокированы HTTP 451.
- SoundCloud: 5/15 — те же записи, что synthetic; 4 альтернативные версии Валентина Стрыкало; 3 9mice review; 3 CUPSIZE review. Новых ID/песен для импорта нет.
- YM Liberty: 5 уже AUDIO_READY, 2 potential-existing, 7 track_exists в preflight, 1 file-size/title conflict. Новых importable tracks нет.
- В AUDIO_READY 8 ID имеют 17 файлов с вариантами: 6 full same-recording pairs confirmed, 1 partial Smack That group, 1 full-track/nonmatching-short group; all 17 files fingerprinted, 0 pending audio retrieval.
- MANUAL_RECOVERY: 346 строк; 38 из 94 неизвестных метаданных восстановлены; 56 без artist/title. Ручной поиск аудио — 50 записей; ручная идентификация метаданных — 7 записей.

## Дополнительный read-only gate для 19 восстановленных аудиокандидатов

- Workflow [46877692759](https://github.com/manufact-test/nomusic/actions/runs/46877692759) завершился успешно.
- 19 записей уже входят в центральный MANUAL_RECOVERY; это не дополнительные 19 строк.
- DB-only результат: **7 DB_CLEAR**, **12 BLOCKED**, **11** из заблокированных совпадают по SHA-256 с существующими audio assets; оставшийся конфликт — Элджей — «Нелегал» (108484223), исключения / mapping review.
- 7 DB_CLEAR: NEXTIME — «СВЕТЛАНА!» (144998587), паранойя — «ALASKA PUFFER 2» (145242788), NEXTIME — «АНТИСВЕТЛАНА» (146150936), noLuvv.47 — «РАССВЕТ» (105628871), NEEL, Logmarin, Nebezao — «Заплаканный Лондон» (113903143), 2kizz — «Напиться» (116665949), курящих нет — «Hellboy» (72676433).
- Три Opus-файла преобразованы в MP3 и полностью декодированы в run 46877052849. Четыре последних MP3 имеют восстановленные ID3/каталожные метаданные, но отдельное full-decode подтверждение в доступных артефактах не найдено.
- В 19-кандидатном скане: 0 внешних provider-запросов, 0 Yandex API calls, 0 DB/ledger writes, 0 imports, 0 approvals. Live Yandex verification не выполнялась.
- Отчёт сохранён: `docs/music/CELIKOM-MUSIC-DB-ONLY-READONLY-EXTRA19-REPORT-20261202.json`.
- Не переносить 7 DB_CLEAR в AUDIO_READY: отсутствие конфликта в БД не подтверждает live Yandex ID. Все 19 остаются внутри 346-row MANUAL_RECOVERY до завершения обязательных проверок.

## Рабочие файлы

1. Актуальный ready output: 101 MP3 / 101 Yandex ID-кандидат — docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-101-20261202.csv.
2. 15 лучших аудиокандидатов (НЕ импортировать без live Yandex verification): docs/music/CELIKOM-MUSIC-FINAL-AUDIO-VALIDATED-15-CANDIDATES-20261202.csv
2. 177 primary synthetic MP3, ждут real Yandex ID: docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-PRIMARY-177-20261202.csv
3. Все 226 synthetic MP3 с dedup status: docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-RECONCILED-226-20261202.csv
4. 38 exact SHA matches: docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-SHA-CROSSWALK-38-20261202.csv
5. 35 unique, но unverified ID mappings: docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-UNVERIFIED-ID-MAPPINGS-35-20261202.csv
6. 8 README source queries / 18 track-ID candidates: docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-README-TRACK-ID-CANDIDATES-8-20261202.csv
7. 4 duplicate encodes + 7 alternate/mismatch: docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-ALTERNATE-REVIEW-11-20261202.csv
8. 17 files / 8 AUDIO_READY IDs with variants: docs/music/CELIKOM-MUSIC-FINAL-READY-DUPLICATE-REVIEW-17-20261202.csv
9. SoundCloud: docs/music/CELIKOM-MUSIC-FINAL-SOUNDCLOUD-RECONCILED-15-20261202.csv
10. YM Liberty: docs/music/CELIKOM-MUSIC-FINAL-YMLIBERTY-RECONCILED-15-20261202.csv
11. 50 manual audio searches: docs/music/CELIKOM-MUSIC-FINAL-MANUAL-AUDIO-SEARCH-20261202.csv
12. 7 manual metadata identifications: docs/music/CELIKOM-MUSIC-FINAL-MANUAL-METADATA-IDENTIFICATION-7-20261202.csv
13. Full 346-row register: docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv
14. Summary: docs/music/CELIKOM-MUSIC-FINAL-RECONCILIATION-20261202.md

## Следующее действие

1. Не запускать новые provider/source searches, Yandex API, повторные скачивания или повторные ID3 probes. Работать только с уже сохранёнными файлами и artifacts.
2. 98-row FINAL-READY-AUDIO и 346-row MANUAL-RECOVERY остаются двумя основными output lists. Не добавлять к ним новые counts без сверки.
3. Семь DB_CLEAR из extra-19 остаются в MANUAL_RECOVERY. Три MP3-производные Opus уже полностью проверены; четыре новых MP3 (105628871, 113903143, 116665949, 72676433) остаются pending full-decode confirmation. Если подходящего уже сохранённого artifact нет — не скачивать повторно, оставить pending.
4. 35 SHA mappings и Scally Milano — Гнида / 97277430 остаются candidate-only. Не ставить VERIFIED без независимого подтверждения live Yandex ID/artist/title.
5. IMPORTABLE остаётся 0. Не менять production DB, approvals, requests, tombstones или exceptions ledger.

---

## Историческая передача и выполненные проходы

Ниже сохранена история предыдущих этапов. Она справочная и не отменяет директиву владельца выше.

## 1. Главное поручение владельца — не менять смысл задачи
 — не менять смысл задачи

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

- New pass: 34 search calls and 320 page-search result rows were retained for traceability. Audio extraction was blocked; no audio URLs or MP3 were obtained.
- q091 received one extra YouTube-indexed compilation candidate at 32:23 (wSBuQCpeQBg); no direct audio access.
- All 40 candidate extraction attempts were blocked by YouTube sign-in/bot verification (one age gate). 0 audio URLs, 0 MP3, 43 failures.
- Metadata duplicate review: 0 AUDIO_READY metadata matches; 49 SoundCloud pairings across 24 YouTube Video IDs (19 within 5 seconds, 30 with different durations). No SHA comparison possible; retain all, delete nothing.
- All 22 named MANUAL_RECOVERY rows updated. The 94 unnamed rows and 230 synthetic rows remain outside scope.
- Artifact run 46751284388, artifact 15541664891, 833,667 bytes, SHA-256 7beb76c38cc54ef7ec1b582737785386f5b2e956d990a751bac7355845c0e208, expires 2026-12-15 21:42:49 UTC.
- Report: docs/music/CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-RECOVERY-REPORT-20261202.md.
- Receipt: docs/music/CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-ARTIFACT-RECEIPT-20261202.json.
- The next active queue item is #8 Yandex public API. The previously tested HTTP 451 routes must not be repeated; use only a materially new authorized access route.



## Update 2026-12-02 — canonical metadata cross-check for 177 primary synthetic MP3s

Owner stop directive remains in force: no new source/provider/API searches, repeated scans, ID3 probes or repeated audio downloads. This was a read-only comparison of saved Git CSVs only.

- Compared 177 primary synthetic candidate rows against 2,227 non-synthetic canonical inventory rows.
- 165 had no exact metadata match.
- 1 exact artist/title candidate: Scally Milano — «Гнида», Yandex ID candidate 97277430; canonical row rejected by prior MP3 inspector.
- 1 exact title + artist-token overlap: Автостопом по фазе сна — «Сонный паралич», ID candidate 149446018; canonical row rejected by MP3 inspector.
- 10 title-only hits have different artists; do not map as duplicates.
- 0 exact artist/title matches against 1,999 `track_exists` rows or 63 `selected_and_admin_approved` rows.
- Full row-level cross-check: `docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-CANONICAL-METADATA-CROSSCHECK-177-20261202.csv`.
- This is metadata-only, not audio fingerprinting or Yandex ID verification. No AUDIO_READY promotion, no deletions, no production DB/import/approval/ledger changes. IMPORTABLE remains 0.

Next work remains limited to reconciling already saved audio and preparing the two owner-facing lists. The 50 audio-search rows and 7 metadata-identification rows remain separate; do not resume automated searches for the 56 unresolved metadata rows.


## Update 2026-12-02 — saved-audio fingerprint reconciliation

Owner directive still applies: no new music-source/provider/API searches, repeated scans, ID3 probes or downloads from music sites. The following work used only existing GitHub Actions artifacts.

- Read-only Chromaprint v1 + normalized mono 8 kHz waveform comparison completed.
- AUDIO_READY 17-row duplicate review: 4 groups have confirmed same-recording pairs; 3 groups remain unverified because their audio is in the large artifact 15514322382 (692,693,470 bytes), above the connector's 536,870,912-byte download cap; one 62.3 s «Ебашь, Альбина» file does not match the full track.
- Smack That: provider IDs 15145352 and 7404559 are the same recording (waveform 0.97261); keep 15145352. Provider ID 11795650 is a distinct audio variant and stays on hold.
- Blue Eyes: same recording (waveform 0.99989); keep 11876484 (320 kbps).
- Сега — Винтовар: same recording (0.99985); keep 10674195.
- Подворотня — мой дом: same recording (0.97012); keep 10674185.
- Synthetic alternate review: four redundant encodes confirmed across Уле=Еле (two 192 kbps copies), Отравлен тобой, and Скучно. Seven alternate/mismatch files remain preserved; Утиль remains ambiguous.
- SoundCloud: 5 of 15 MP3s are the same recordings as synthetic candidates; four shortened Valentin Strykalo alternatives are not matching excerpts. 9mice and CUPSIZE candidates are distinct recordings; retain separately.
- Updated CSVs: `CELIKOM-MUSIC-FINAL-READY-DUPLICATE-REVIEW-17-20261202.csv`, `CELIKOM-MUSIC-FINAL-SYNTHETIC-ALTERNATE-REVIEW-11-20261202.csv`, `CELIKOM-MUSIC-FINAL-SOUNDCLOUD-RECONCILED-15-20261202.csv`.
- Full audit: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-AUDIT-20261202.md`.
- No audio files were deleted. No production DB writes/imports/approvals/requests/tombstones/exceptions-ledger changes. `IMPORTABLE = 0`.

Next action: continue only with existing evidence. The three unretrieved duplicate groups remain blocked by the oversized historical artifact; do not repeat source searches or download their URLs from music sites. Afterwards reconcile the final candidate and manual-search lists. Confirm current `main` HEAD before resuming.


### Small documentation correction — SoundCloud similarity columns

The pre-existing `fingerprint_similarity` and `fingerprint_method` values retain their original spectral-chroma method and values. The new `chromaprint_similarity_vs_synthetic_or_group_max` column stores the separate Chromaprint measurements from this audit. Do not compare the two numeric columns as if they were the same algorithm.


## Update — final two output files (2026-12-02)

- Importable CSV: `docs/music/CELIKOM-MUSIC-FINAL-IMPORTABLE-0-20261202.csv` — 0 records. This is intentional: no track has passed live Yandex ID + artist/title verification and the final CELIKOM duplicate gate.
- Manual action queue: `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-ACTION-QUEUE-72-20261202.csv` — 72 records: 15 validated MP3s awaiting target-ID/metadata verification, 50 audio-search tasks, 7 metadata-identification tasks.
- Short explanation: `docs/music/CELIKOM-MUSIC-FINAL-TWO-OUTPUTS-20261202.md`.
- Existing detailed lists (15, 50, 7) and the 346-row MANUAL_RECOVERY remain unchanged.
- The 15 MP3s have valid audio bytes, duration and SHA-256, but are **not importable**. Do not relabel them as ready to upload.
- New audio fingerprint audit and duplicate decisions are in `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-AUDIT-20261202.md`.
- No new source searches, no repeat scans, no deletions, no production DB/import/approval/ledger changes.

For next work, use the 72-row manual queue as the owner-facing task list; continue only from existing evidence. Confirm current `main` HEAD before resuming.


### Central register update

The 346-row `CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv` now has four audio-fingerprint columns. Fifteen source rows were updated with confirmed duplicate/alternate decisions and a reference to the saved-audio audit. The other 331 rows were left unchanged.


## Update 2026-12-02 — recovered six files and corrected final outputs

- Retrieved corrected nine-target Hitmos artifact `15511502100` (69,940,352 bytes). It contains all six previously missing MP3s for Anna Shoy, Bounce and Soul (Remix). The oversized 101-pass artifact was not needed for these six files.
- Fingerprint results: Anna Shoy 12034566 ↔ 12039669 = Chromaprint 1.00000 / waveform 1.00000; Bounce 9966022 ↔ 9881987 = 0.95363 / 0.96819; Soul (Remix) 11608713 ↔ 11121383 = 1.00000 / 1.00000.
- All 17 files in the AUDIO_READY duplicate review are now retrieved and checked. Final disposition: 6 full same-recording duplicate pairs, 1 partial Smack That group, 1 full-track/nonmatching-short group; 0 pending audio retrieval.
- Seven redundant same-recording files, two alternate/mismatch holds and one candidate-ID conflict are excluded from the primary ready list but preserved. No files deleted.
- **Correct final two outputs:** 105 preferred AUDIO_READY files / 105 Yandex ID candidates at `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-106-20261202.csv`; complete manual recovery at `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv` (346 rows, including 177 synthetic ID-mapping cases). The old 72-row queue was only a subset and must not be used as the full manual list.
- Excluded variants: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-9-20261202.csv`. Full 35-pair audit CSV: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-PAIRWISE-35-20261202.csv`.
- The 106 ready rows are validated audio candidates, not production-import approvals. `IMPORTABLE = 0` until live Yandex ID/artist/title and final CELIKOM duplicate/status checks pass.
- No production DB writes, imports, approvals, requests, tombstones or exceptions-ledger changes.

Next action: continue read-only verification of the 106 Yandex ID candidates and CELIKOM duplicate/status gates from saved evidence; do not repeat source/provider scans.


## Update 2026-12-02 — candidate Yandex ID cross-check

- Read-only cross-check against the 2,457-row canonical audio inventory found 35 exact-SHA crosswalks from synthetic source IDs to AUDIO_READY Yandex ID candidates. These candidate IDs are now populated in the manual register, explicitly marked `UNVERIFIED_EXACT_SHA_CROSSWALK`.
- One candidate ID conflict: `108484183` is proposed for «Валентин Стрыкало — Самый Лучший Друг» by the AUDIO_READY scan, but the canonical inventory already maps `108484183` to «Элджей — Хорошо» and marks preflight `rejected / track_exists`.
- The audio itself is valid and SHA-matches synthetic source ID `600000001000018`; the target Yandex ID is not. The candidate is held, not imported.
- Corrected ready output: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-105-20261202.csv` — 105 rows. Manual register: `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv` — 346 rows. Excluded/held files: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-10-20261202.csv` — 10 rows. Collision evidence: `docs/music/CELIKOM-MUSIC-FINAL-ID-MAPPING-COLLISIONS-1-20261202.csv`.
- Strict production IMPORTABLE remains 0. No production writes or imports.

Next action: continue read-only ID verification from saved evidence, prioritizing the 35 exact-SHA crosswalks and resolving the `108484183` collision. Do not repeat source/provider scans.


### Register integrity note

The 346-row manual recovery CSV now explicitly persists all 35 exact-SHA candidate ID crosswalks in dedicated columns: candidate ID, evidence, verification status, source register and canonical collision check. One crosswalk (`108484183`) is marked `CONFLICT_WITH_CANONICAL_INVENTORY`; the other 34 remain unverified candidates.


## Update 2026-12-02 — saved CELIKOM read-only validation applied

- Cross-referenced the existing 73-candidate read-only validation run `46677203560` with the current AUDIO_READY candidates. No workflow was rerun; no new source/provider/API scans.
- Seven candidates are excluded: five already in `tracks` with matching artist/title and audio SHA; one already in both `tracks` and `track_requests`; one with existing track ID and audio SHA but differing artist/title flag.
- Two rows previously marked `no_source_audio_passed_validation` in the old snapshot now have valid later 2026-12-02 dynamic-scan MP3s and SHA-256. They remain in ready list with CELIKOM audio-SHA check pending.
- Of 24 rows in the old read-only scan: 15 have `CLEAR_ID_NAME_SHA256` and no CELIKOM conflicts (Yandex live verification still HTTP 451); 7 excluded as already present; 2 need the newer audio SHA checked against CELIKOM.
- The other 74 ready rows were not in that saved 73-candidate scan. After the 7 database exclusions and the one ID collision hold, 72 remain pending both Yandex and CELIKOM checks; 9 remain pending CELIKOM check.
- Current outputs: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-98-20261202.csv` (98 ready), `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv` (346 manual recovery), `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-17-20261202.csv` (17 excluded/held). Strict production IMPORTABLE remains 0.
- No production DB writes/imports/approvals/requests/tombstones/ledger changes.

Next action: continue only from saved read-only evidence. The 15 clear candidates and 2 pending-SHA candidates are the highest-value next checks; do not rerun source scans.


## Update 2026-12-02 — current DB-only read-only gate passed

- Added isolated scanner `.github/deploy/celikom-music-db-only-readonly-scan.php`, pinned 98-candidate manifest, request script and workflow. The scanner performs only SELECTs in `START TRANSACTION READ ONLY`; it makes no Yandex/provider/source requests and writes nothing to DB or ledgers.
- Workflow run: `46869268396`, success. Report: `docs/music/CELIKOM-MUSIC-DB-ONLY-READONLY-REPORT-20261202.json`.
- All 98 ready candidates passed: DB_CLEAR=98, blocked=0, existing audio SHA matches=0, duplicate SHA groups within candidates=0, ID/name conflicts across tracks/requests/tombstones/exceptions/batches/remaining=0.
- Current DB snapshot: tracks=2194, requests=56, tombstones=8, audio_assets=2197, exceptions=2165, batch IDs=536, remaining IDs=0.
- Ready list `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-98-20261202.csv` now marks all 98 as `AUDIO_READY_CELIKOM_DB_CLEAR_YANDEX_LIVE_VERIFY_PENDING`.
- Manual recovery remains 346 rows; 17 files remain excluded/held; production IMPORTABLE remains 0 because live Yandex ID/artist/title verification is not complete (HTTP 451).
- No production DB writes, ledger writes, imports, approvals, requests or tombstone changes.

Next action: use the 98 DB-clear candidate rows for Yandex ID/artist/title verification when a reliable non-blocked source becomes available. Do not repeat provider/source scans.


## 2026-12-02 — offline Yandex ID evidence audit

- Added `docs/music/CELIKOM-MUSIC-YANDEX-ID-EVIDENCE-AUDIT-20261202.md`.
- Re-opened saved artifact from run `46677203560` / artifact `15504516855`: all 73 Yandex API attempts returned HTTP 451; fallback handlers/pages returned HTTP 200 but only the generic Yandex Music title, with no artist/title metadata. Do not repeat this route.
- Current 98 AUDIO_READY candidates remain 98/98 DB_CLEAR, but live Yandex ID and metadata verification remain 0/98; 17 rows record HTTP 451 and 81 remain NOT_VERIFIED.
- Offline comparison of the 35 SHA crosswalk mappings against the 98-row ready list: 34 target IDs match artist/title and exact audio SHA; one ID (`108484183`) is a canonical conflict and is now explicitly marked `CONFLICT_WITH_CANONICAL_INVENTORY` in the 35-row crosswalk CSV. Keep its audio evidence, never use that ID for the Valentin Strykalo track.
- In the saved 73-candidate artifact, 13/15 best candidates have HitMoz artist/title corroboration and duration deltas of 35–463 ms; two have no usable HitMoz corroboration. This supports metadata/audio identity only, not Yandex ID verification.
- No new source/provider/API searches, no repeat scans/downloads, no production DB writes, imports, approvals, requests, tombstones or exceptions-ledger changes. `IMPORTABLE = 0`.


## 2026-12-02 — контрольная точка после аудио и DB-only проверки 19 кандидатов

### Текущий результат
- Актуальный ready list: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-105-DB-CLEAR-20261202.csv`.
- **105/105 DB_CLEAR**, 105 уникальных IDs и SHA-256.
- **0/105** live Yandex ID/artist/title verified; `IMPORTABLE = 0`.
- Manual recovery registry: 346 строк; в неё добавлены роли ID-кандидатов и фактические audio-source statuses.

### Что сделано
- 19 pinned GitHub audio blobs прошли source size/Git blob SHA-1 и полный FFmpeg decode: 16 MP3 + 3 Opus.
- 3 Opus преобразованы в MP3 CBR 192 kbps; оригиналы сохранены, derivative MP3 проверены.
- DB-only run `46877692759`: 7 DB_CLEAR, 12 BLOCKED. Из 12 — 11 имеют audio SHA, уже присутствующий в CELIKOM; 1 конфликтует с exceptions ledger.
- 7 DB_CLEAR добавлены к прежним 98.
- Из 38 metadata-recovery записей: 19 pinned GitHub audio, 2 HF MP3 potential_existing, 3 HTML redirects, 14 metadata-only/missing raw audio.
- 53 candidate ID roles размечены; дополнительно 7 source-track ID mappings отмечены отдельно. 13 play_id значений — stand-ins, не target track IDs.

### Документы
- `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-105-DB-CLEAR-20261202.csv`
- `docs/music/CELIKOM-MUSIC-DB-ONLY-READONLY-EXTRA19-RESULT-20261202.md`
- `docs/music/CELIKOM-MUSIC-METADATA-RECOVERY-AUDIO-SOURCE-AUDIT-20261202.md`
- `docs/music/CELIKOM-MUSIC-YANDEX-ID-MAPPING-ROLES-AUDIT-20261202.md`
- `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv`

### Следующий шаг
Не запускать новые музыкальные источники, повторные scans или скачивания. Работать с подтверждением ID у 105 DB_CLEAR кандидатов. Не использовать play_id stand-ins как target IDs. Не добавлять 12 DB-blocked записей. Не менять production DB/ledgers; импортов и approvals не было.


## Mainline merge checkpoint

The 105-candidate audio/DB audit was merged to `main` in commit `64e8f96e6502c625696c287ad9dba7ab4ececd23`. The current canonical ready list is `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-105-DB-CLEAR-20261202.csv`; do not revert to the historical 98-row or earlier dynamic-scan 105-row lists.


## 2026-12-02 — offline cross-check of 105 ready IDs

- YMLiberty normalized inventory (1,508 rows): 0 exact ID overlaps.
- Pinned ymc-replacements manifest (130 rows): one exact ID/artist/title match — 146081953, Досвидошь — «Нркт». Added source evidence to the ready CSV; live Yandex remains HTTP 451.
- Canonical inventory (2,457 rows): 0 exact ID overlaps, 34 artist/title matches to synthetic `600000001...` IDs with blank `other_id`; these are audio identity evidence only, not target Yandex ID confirmation.
- Current ready list remains 105 DB_CLEAR, 0 live verified, IMPORTABLE=0.
- Details: `docs/music/CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md`.


## 2026-12-02 — 23 source-backed exact ID mappings found

- Pinned `Hazzz895/FckCensorData` README commit `10187b7af56f311fe141a3c9b75483798bf0f589` contains 1,523 direct Yandex track URL rows; 22 current ready candidates match exact ID, artist and title.
- Pinned `ymc-replacements` manifest adds one exact match: 146081953 — Досвидошь — «Нркт».
- Total: **23/105 source-backed exact ID mappings**, not live-verified. Keep `yandex_live_id_verified=NO`, `yandex_live_metadata_verified=NO`; IMPORTABLE remains 0.
- The canonical inventory's 34 artist/title matches are synthetic ID entries with blank `other_id`; they do not confirm target IDs.
- Full evidence: `docs/music/CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md`.


## 2026-12-02 — ещё 3 pinned README ID mappings

Pinned `kotzillac/FckCensorData` README (20 direct Yandex track URLs) точно подтверждает ID + artist + title для трёх Opus-derived ready tracks: 144998587, 145242788, 146150936. Вместе с 22 Hazzz README mappings и одним ymc-replacements manifest match получено **26/105 source-backed exact ID mappings**. Это не live API verification; IMPORTABLE остаётся 0.
