# CELIKOM — HitMoz v2: named backlog recovery

**Дата:** 1 декабря 2026  
**Источник:** HitMoz v2 REST API — https://bakha.me/hitmoz/search  
**Парсер-reference:** Shukurov777/hitmoz-parser  
**Статус:** **BLOCKED — текущий проход по 22 именованным строкам закрыт**

## 1. Границы прохода

Обработан весь текущий именованный backlog из MANUAL_RECOVERY: **22 source rows / 17 уникальных artist-title запросов**. 94 строки без artist/title не включались в слепой поиск — для них сначала требуется восстановить метаданные.

Провайдеры SoundCloud и YouTube в этом проходе не запускались. Production DB, AUDIO_READY, IMPORTABLE, approvals и ledgers не менялись.

## 2. Поиск и metadata

Основной API pass:
- 17 поисковых запросов;
- 495 возвращённых результатов;
- 58 точных metadata-кандидатов с 58 уникальными HitMoz Track ID;
- 62 возможных кандидата всего;
- 10 запросов вернули результаты, 7 базовых запросов — HTTP 404 / Nothing found.

Затем выполнен targeted variant pass:
- 22 альтернативные поисковые формулировки;
- 346 строк результатов;
- 17 variant-запросов вернули HTTP 404;
- 0 прочих ошибок поиска;
- найден **1 дополнительный точный metadata-кандидат**: q032, Иван Дорн — «Синими, жёлтыми, красными (Apolo Monkeys Version)», HitMoz ID 65721670.

Итого сохранено **59 уникальных точных metadata-кандидатов** (58 из основного прохода + 1 новый из variant pass). Совпадение по metadata не означает, что MP3 скачан или проверен.

## 3. Скачивание и доступ

- 58 прямых MP3 GET попыток: **58 HTTP 403**, 0 валидных файлов.
- 9 уникальных preview/stream URL из /get/cuts/: **9 HTTP 403**, 0 валидных файлов.
- Предварительное открытие song page через HTTP/2 также возвращало HTTP 403.
- Ответ сервера — HTML-страница Hitmo, а не аудиофайл.
- Секрет HITMOZ_PROXY в Actions не был настроен (proxy_configured=false).

Новый q032 кандидат 65721670 найден в variant pass; его прямой MP3 URL сохранён, но отдельно не скачивался и не валидировался. Для q032 уже существует отдельный проверенный Hitmos.fm аудиокандидат; HitMoz результат не добавлялся в AUDIO_READY.

## 4. Что осталось без точного metadata match

Запросы: **q005, q006, q080, q091, q092, q097, q098**.

В частности, q006 и q080/q092 возвращали отдельные результаты поиска, но ни один не прошёл точную проверку artist/title. Для остальных отсутствие результатов зафиксировано как HTTP 404. Это не доказательство отсутствия песни в каталоге HitMoz.

## 5. Сохранённые данные

Основные файлы в docs/music/:
- CELIKOM-MUSIC-HITMOZ-V2-ALL-RESULTS-20261201.csv — все 495 строк основного поиска.
- CELIKOM-MUSIC-HITMOZ-V2-CANDIDATES-20261201.csv — 62 possible candidates, включая exact matches.
- CELIKOM-MUSIC-HITMOZ-V2-DOWNLOADS-20261201.csv — журнал валидных загрузок (пустой: 0 файлов).
- CELIKOM-MUSIC-HITMOZ-V2-FAILURES-20261201.csv — 66 причин отказа/недоступности.
- CELIKOM-MUSIC-HITMOZ-V2-SUMMARY-20261201.json и CELIKOM-MUSIC-HITMOZ-V2-QUERY-SUMMARY-20261201.json — основные счётчики и разбивка по запросам.
- CELIKOM-MUSIC-HITMOZ-V2-VARIANT-RESULTS-20261201.csv — 346 строк targeted variant pass.
- CELIKOM-MUSIC-HITMOZ-V2-STREAM-PROBE-20261201.csv и CELIKOM-MUSIC-HITMOZ-V2-PASS2-SUMMARY-20261201.json — 9 preview URL и их HTTP-статусы.
- CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv — добавлены HitMoz v2 статусы, candidate IDs, причины и ссылки на evidence для всех 22 именованных строк.

## 6. GitHub Actions evidence

| Назначение | Run | Artifact |
|---|---:|---:|
| Public API access probe | [46735492928](https://github.com/manufact-test/nomusic/actions/runs/46735492928) | 15534158031 |
| HTTP/2 song-page session probe | [46735915020](https://github.com/manufact-test/nomusic/actions/runs/46735915020) | 15534018485 |
| 17-query named backlog recovery | [46736860375](https://github.com/manufact-test/nomusic/actions/runs/46736860375) | 15536317335 |
| Repeat HTTP/2 session probe | [46737300682](https://github.com/manufact-test/nomusic/actions/runs/46737300682) | 15536302847 |
| 22 targeted variants + 9 stream probes | [46737816581](https://github.com/manufact-test/nomusic/actions/runs/46737816581) | 15536632460 |

Все перечисленные runs завершились успешно как технические задания; это означает, что поиск и сохранение evidence отработали, **не** что MP3 были скачаны.

## 7. Решение по очереди

HitMoz #5 закрыт как **BLOCKED для текущего набора 22 именованных строк и проверенных маршрутов**. Все доступные metadata, URL и ошибки сохранены. Повторять те же API-запросы, HTTP/2 headers, song-page session и preview URLs не нужно.

Переходим к следующему единственному источнику очереди: **#6 SoundCloud**. YouTube и новые источники не запускать, пока SoundCloud не будет полностью обработан. Повторно открывать HitMoz только при появлении действительно нового маршрута доступа (например, нового рабочего proxy/host или другого подтверждённого способа).
