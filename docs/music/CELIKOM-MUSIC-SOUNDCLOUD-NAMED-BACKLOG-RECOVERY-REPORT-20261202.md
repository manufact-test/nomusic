# CELIKOM — SoundCloud named MANUAL_RECOVERY backlog recovery

Дата: 2 декабря 2026  
Репозиторий: `manufact-test/nomusic`  
Ветка: `main`  
Источник очереди: №6 SoundCloud  
Статус: **CLOSED для текущего набора из 22 именованных MANUAL_RECOVERY строк**

## 1. Границы прохода

- Обработаны все 22 строки MANUAL_RECOVERY с artist/title, сгруппированные в 17 уникальных запросов.
- На каждый запрос выполнен SoundCloud-only поиск с лимитом до 50 результатов.
- 94 строки MANUAL_RECOVERY без artist/title не отправлялись в слепой поиск.
- 230 synthetic rows, YouTube, Hitmos.fm, HitMoz и другие провайдеры в этом проходе не запускались.
- Завершённые 101/230 scans не повторялись.
- После поиска выполнен отдельный direct SoundCloud API fallback только по ранее найденным track IDs; новых поисковых запросов в fallback не было.

## 2. Итоги поиска SoundCloud

| Метрика | Результат |
|---|---:|
| Именованные MANUAL_RECOVERY строки | 22 |
| Уникальные artist/title запросы | 17 |
| Результаты поиска | 635 |
| Точные/сильные metadata-кандидаты | 19 |
| Возможные кандидаты | 4 |
| Остальные результаты | 612 |
| HTTP 403 в основном проходе | 490 |
| DRM-защищённые результаты в основном проходе | 3 |
| Обычные несовпадения | 139 |
| Валидные MP3 основного прохода | 3 |

Все 635 результатов, страницы, IDs, audio stream URLs, альтернативы и причины отказов сохранены в Actions artifact. Не считать HTTP 403 доказательством отсутствия трека.

### Найденные кандидаты по запросам

- q005 — 9mice — imya2: три точных кандидата, все три MP3 скачаны и проверены.
- q091 — CUPSIZE — «ты уебалась головой»: один точный и три возможных кандидата. Сохранены четыре ID; один ID DRM-защищён, три альтернативы скачаны. У одного скачанного кандидата direct API вернул artist «БРООО», поэтому он остаётся только возможным совпадением.
- q027 — Валентин Стрыкало — «Ты Не Такая»: один точный кандидат, скачан.
- q028 — Иван Дорн — «Стыцамэн (SkyOffice Remix)»: один точный metadata-кандидат; direct API подтвердил DRM protection.
- q049 — Валентин Стрыкало — «Лишь однажды»: два точных кандидата, оба скачаны.
- q052 — Валентин Стрыкало — «Всё решено»: два точных кандидата, оба скачаны.
- q054 — Валентин Стрыкало — «Рустем»: два точных кандидата, оба скачаны.
- q055 — Валентин Стрыкало — «Песня для девочек»: два точных кандидата, оба скачаны.
- q092 — DJ NARODNII — «Ты моя...»: шесть кандидатов; пять track IDs DRM-защищены, один возможный кандидат принадлежит другому исполнителю и оставлен для review. Валидных MP3 нет.
- q098 — кис-кис — «Подруга»: точного совпадения нет; instrumental-version кандидат DRM-защищён.
- q006, q008, q026, q032, q080, q097, q100: точных SoundCloud metadata-кандидатов не найдено; результаты и ошибки сохранены в raw artifact.

## 3. Direct API fallback

После основного поиска проверены 22 ранее найденные записи по прямому публичному SoundCloud track-ID API. Новый поиск не запускался.

| Метрика | Результат |
|---|---:|
| Ранее найденные candidate rows | 22 |
| Записей, для которых планировалась загрузка | 18 |
| Успешно разрешённых API metadata rows | 14 |
| API/DRM failures | 8 |
| Валидных новых MP3 в fallback | 12 |
| DRM-protected track IDs | 8 |
| HTTP 403 в direct API fallback | 0 |

Восемь DRM-protected IDs: `2329413491`, `2427922389`, `2402895843`, `2436268389`, `2428460646`, `887688598`, `2333343767`, `1402112626`.

Две review-only строки не являются дополнительными скачиваниями: q005 — контрольный ID, уже скачанный в основном проходе; q092 / `912612646` — возможное совпадение по названию от другого исполнителя Dj Tom Rockford.

Никакие DRM/CTR/CBC ограничения не обходились.

## 4. Валидированные аудиофайлы

Всего получено **15 новых MP3-кандидатов**:

| Группа | Файлов |
|---|---:|
| 9mice — imya2 | 3 |
| CUPSIZE — «ты уебалась головой» и альтернативы | 3 |
| Валентин Стрыкало — пять песен, включая альтернативные версии | 9 |
| **Итого** | **15** |

Каждый файл независимо перепроверен после получения artifact:
- codec = MP3;
- ffprobe metadata и duration читаются;
- полный decode через ffmpeg проходит без ошибок;
- размер и SHA-256 пересчитаны;
- все 15 SHA-256 уникальны;
- общий размер файлов: 64,157,870 bytes.

SHA-256 не совпадает ни с одним из 115 текущих AUDIO_READY файлов и ни с одним из 230 synthetic AUDIO_READY файлов. Это исключает побайтовые дубликаты, но не исключает одинаковую запись в другом MP3 encode.

Полный список из 15 файлов с SoundCloud ID, URL, размером, длительностью, bitrate, SHA-256 и artifact path:
`docs/music/CELIKOM-MUSIC-SOUNDCLOUD-VALIDATED-AUDIO-CANDIDATES-20261202.csv`.

### Обязательная проверка возможных аудиодубликатов

Четыре версии Валентина Стрыкало имеют точное совпадение artist/title с synthetic archive entries и различие длительности менее 70 ms:

| Песня | SoundCloud ID / duration | Synthetic ID / duration | Δ |
|---|---:|---:|---:|
| «Лишь однажды» | 646847007 / 175821 ms | 600000001000009 / 175773 ms | 48 ms |
| «Всё решено» | 646847046 / 191472 ms | 600000001000006 / 191413 ms | 59 ms |
| «Рустем» | 646847061 / 216224 ms | 600000001000004 / 216160 ms | 64 ms |
| «Песня для девочек» | 646847070 / 259622 ms | 600000001000003 / 259573 ms | 49 ms |

Это сильные признаки одной и той же записи в разных MP3 encode, но не доказательство. Не удалять и не сливать автоматически: перед окончательным объединением сравнить audio fingerprint или прослушать. «Ты Не Такая» exact synthetic metadata match не имеет.

## 5. Центральный каталог и ограничения

- В центральном `CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv` обновлены все 22 именованные строки: добавлены 11 SoundCloud-specific полей с query results, candidate IDs/URLs, validated file metadata, failures и artifact refs.
- 94 unnamed rows без artist/title не изменялись.
- Создан отдельный список 15 валидированных SoundCloud audio candidates. Все записи имеют статус `MANUAL_RECOVERY_AUDIO_CANDIDATE`, а не AUDIO_READY.
- SoundCloud Track IDs не являются Yandex Track IDs.
- Для q027/q049/q052/q054/q055 сохраняются неоднозначные target Yandex ID mappings. Не назначать SoundCloud files к target IDs по одному лишь порядку строк.
- q005 и q091 не имеют target Yandex ID candidate.
- `AUDIO_READY` остаётся 115 files / 106 Yandex IDs.
- `IMPORTABLE = 0`.
- Production DB, imports, approvals, requests, tombstones и exceptions ledger не менялись.

## 6. Artifacts

Полные raw results, failures, manifests и MP3 binaries сохранены в GitHub Actions artifacts (retention 14 days). ZIP SHA-256 и подробные receipts: `docs/music/CELIKOM-MUSIC-SOUNDCLOUD-NAMED-BACKLOG-ARTIFACT-RECEIPT-20261202.json`.

1. Search run: [46742039732](https://github.com/manufact-test/nomusic/actions/runs/46742039732), artifact `15538408016`, 9,233,810 bytes, ZIP SHA-256 `81667b8f8b4da3f33c5171ac629f5529f71ff00c6ef405fafaae0d80df700aaf`. Содержит 635 raw results, query summary, failures, manifest и 3 MP3.
2. Direct API fallback run: [46745349099](https://github.com/manufact-test/nomusic/actions/runs/46745349099), artifact `15538534933`, 56,597,132 bytes, ZIP SHA-256 `77ab8f08a4a2546acf2b8ee103b8ffa1c7a15e92ee846380f0cd7f3f771fb858`. Содержит 22 candidate rows, API results/failures, manifest и 12 MP3.

Оба workflow завершились с conclusion `success`.

## 7. Закрытие источника и следующий шаг

SoundCloud (#6) **CLOSED для текущего 22-row named backlog**: поиск завершён, direct API fallback завершён, все результаты и ошибки сохранены, 15 MP3 валидированы, MANUAL_RECOVERY обновлён, отдельный audio-candidate catalogue и artifact receipt созданы.

Следующий источник очереди — **#7 YouTube**. Следующий чат должен:
1. Проверить фактический HEAD `main` и прочитать SOURCE-QUEUE, этот report, artifact receipt и handoff.
2. Не повторять SoundCloud, Hitmos.fm, HitMoz и завершённые 101/230 scans.
3. Выполнить отдельный YouTube-only проход по тем же 22 именованным MANUAL_RECOVERY строкам; сохранить все найденные страницы, IDs, альтернативы, аудиоссылки и причины недоступности.
4. 94 строки без artist/title оставить отдельной задачей metadata recovery; не отправлять их в слепой поиск.
5. Сначала проверить существующие AUDIO_READY и SoundCloud candidate evidence на дубликаты. Не промотировать SoundCloud candidates без реального Yandex target mapping и duplicate review.
6. Сохранить `IMPORTABLE = 0`; никаких production writes/imports/approvals/ledger changes без отдельной команды владельца.



## Reconciliation addendum — 2026-12-02

Пересверены сохранённые SoundCloud MP3 artifacts с 226 synthetic MP3. Исправление предыдущего подсчёта: точных по содержанию совпадений не четыре, а **пять**. Пропущенная пятая запись — «Ты Не Такая».

| SoundCloud track ID | Песня | Synthetic source ID | Fingerprint similarity | Разница длительности |
|---|---|---|---:|---:|
| 646851468 | Валентин Стрыкало — Ты Не Такая | 600000001000024 | 0.9329 | 59 ms |
| 646847007 | Валентин Стрыкало — Лишь однажды | 600000001000009 | 0.9541 | 48 ms |
| 646847046 | Валентин Стрыкало — Всё решено | 600000001000006 | 0.9505 | 58 ms |
| 646847061 | Валентин Стрыкало — Рустем | 600000001000004 | 0.9540 | 64 ms |
| 646847070 | Валентин Стрыкало — Песня для девочек | 600000001000003 | 0.9583 | 49 ms |

Все пять SoundCloud MP3 — повторные encodes уже имеющихся synthetic recordings. Не добавлять их как отдельные песни.

Остальные десять файлов: четыре alternative/shortened версии Валентина Стрыкало; три 9mice-кандидата (два похожи между собой, similarity 0.8913; третий отличается); три CUPSIZE-кандидата (попарная similarity ниже 0.17). У всех остаётся статус review-only, target Yandex ID не подтверждён.

Итог: SoundCloud дал 15 валидированных файлов, но **0 новых подтверждённых песен для импорта**. Полный построчный результат: docs/music/CELIKOM-MUSIC-FINAL-SOUNDCLOUD-RECONCILED-15-20261202.csv.
