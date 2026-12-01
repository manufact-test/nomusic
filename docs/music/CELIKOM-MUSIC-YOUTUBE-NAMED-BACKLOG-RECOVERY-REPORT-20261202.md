# CELIKOM — YouTube named MANUAL_RECOVERY backlog recovery report

Дата: 2 декабря 2026  
Репозиторий: manufact-test/nomusic  
Ветка: main  
Источник очереди: #7 — YouTube  
Статус: **BLOCKED — CLOSED FOR CURRENT 22-ROW SCOPE**

## 1. Scope и сохранение прежних результатов

Обработаны все **22 именованные строки MANUAL_RECOVERY**, сгруппированные в **17 уникальных artist/title запросов**.

- 94 строки без artist/title не отправлялись в поиск.
- 230 synthetic rows не затрагивались.
- Источники Hitmos.fm, HitMoz и SoundCloud в этом проходе не запускались.
- Полные 101-pass и Synthetic-230 scans не повторялись.

Предыдущие YouTube evidence:
- 101-pass: 385 результатов; в сохранённом CSV — 8 exact YouTube evidence rows. Для текущего backlog повторно использованы q092 (DJ NARODNII: COX6kiuRvFc, ZVJiFh3_2tc) и q100 (WOKAWÓNA: kANWZpWwi-Y). Ещё два video IDs q089 сохранены как исторические, но вне текущих 22 строк.
- Synthetic-230 pass: 110 результатов, пять exact кандидатов из synthetic набора, пересечения с текущими 22 named rows нет; валидных YouTube MP3 нет.

## 2. Новый YouTube-only поиск

Выполнено 34 поисковых вызова: два порядка слов на каждый из 17 запросов, до 10 результатов на вариант.

| Показатель | Результат |
|---|---:|
| Named MANUAL_RECOVERY rows | 22 |
| Уникальные artist/title queries | 17 |
| Search calls | 34 |
| Новые search result rows | 320 |
| Уникальные найденные Video ID | 193 |
| Candidate videos из yt-dlp поиска | 40 |
| Дополнительный YouTube-indexed candidate | 1 |
| Всего сохранённых candidate videos | 41 |
| Exact / strong / possible / compilation segment | 21 / 5 / 14 / 1 |

Все 320 новых строк сохранены. Повторяющиеся Video ID между вариантами поиска не удалялись из raw results; candidate download attempts дедуплицированы по Video ID.

## 3. Доступ к аудио и причины отказов

По 40 кандидатам выполнены попытки извлечения video metadata и аудио через стандартный yt-dlp без cookies и без обхода ограничений YouTube.

- **40/40 candidate download attempts неуспешны.**
- 39 получили блокировку: “Sign in to confirm you’re not a bot”.
- Один ролик дополнительно потребовал подтверждение возраста.
- Два варианта поиска q091 CUPSIZE не вернули результаты через yt-dlp.
- Ни один кандидат не отдал доступный audio format URL.
- **0 audio URLs, 0 MP3, 0 байт валидированного аудио.**

Поскольку файлов не получено, проверка MP3 codec, ffprobe, длительности, полного ffmpeg decode, размера и SHA-256 не могла быть выполнена. Ни один файл не добавлен в AUDIO_READY.

### Дополнительный маршрут для q091

После нулевого результата yt-dlp выполнен отдельный YouTube-domain indexed search. Найдено видео-компиляция wSBuQCpeQBg, в описании которой нужная запись CUPSIZE отмечена на **32:23**:

https://www.youtube.com/watch?v=wSBuQCpeQBg&t=1943s

Это возможный сегмент внутри компиляции, не отдельный standalone upload. Прямое открытие страницы было throttled; аудиопоток получить не удалось. Video ID, timestamp и причина сохранены в candidate/failure CSV и MANUAL_RECOVERY. Это не подтверждённый аудиофайл.

## 4. Сверка дубликатов

Сделана отдельная metadata/duration сверка 41 YouTube candidate с:
- 115 существующими AUDIO_READY rows;
- 15 валидированными SoundCloud candidates.

Результат:
- AUDIO_READY metadata matches: **0**.
- SoundCloud metadata match pairings: **49** по 24 YouTube Video ID.
- Из них 19 pairings имеют разницу длительности до 5 секунд и требуют ручного сравнения аудио при появлении доступных файлов.
- Ещё 30 pairings имеют совпадающие artist/title, но более заметную разницу длительности; сохранены как альтернативные версии для review.

**SHA-256 comparison невозможен:** YouTube MP3 не удалось получить. Ни один кандидат не удалялся и не признавался точным дубликатом. Все 49 пар сохранены в CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-DUPLICATE-REVIEW-20261202.csv.

## 5. Итоговые файлы

- Центральный каталог MANUAL_RECOVERY обновлён для всех 22 named rows; 94 unnamed rows оставлены без изменений.
- CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-ALL-RESULTS-20261202.csv — все результаты и Video IDs.
- CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-CANDIDATES-20261202.csv — 41 candidate video.
- CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-FAILURES-20261202.csv — 43 failure/status rows.
- CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-QUERY-SUMMARY-20261202.csv — все 17 запросов.
- CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-DUPLICATE-REVIEW-20261202.csv — metadata/duration review против AUDIO_READY и SoundCloud.
- CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-SUMMARY-20261202.json и CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-MANIFEST-20261202.json — счётчики и SHA-256 файлов artifact.
- Предыдущие YouTube evidence сохранены в CELIKOM-MUSIC-YOUTUBE-PRIOR-EVIDENCE-20261202.json и CELIKOM-MUSIC-YOUTUBE-PRIOR-RESULTS-20261202.csv.

## 6. Artifact receipt

GitHub Actions run: https://github.com/manufact-test/nomusic/actions/runs/46751284388  
Artifact ID: 15541664891  
Artifact name: celikom-youtube-named-backlog-46751284388  
ZIP size: 833,667 bytes  
SHA-256: 7beb76c38cc54ef7ec1b582737785386f5b2e956d990a751bac7355845c0e208  
Retention until: 15 December 2026, 21:42:49 UTC.

ZIP digest independently rechecked after download. Artifact содержит raw results, candidate/failure CSV, updated MANUAL_RECOVERY, manifest and metadata. MP3 binaries отсутствуют, поскольку ни один audio download не прошёл.

## 7. Закрытие источника

YouTube #7 закрыт как **BLOCKED** для текущего набора 22 named rows после нового YouTube-indexed search route. Не повторять те же yt-dlp запросы и не возвращаться к 101/230 scans без нового разрешённого способа доступа.

- AUDIO_READY остаётся 115 файлов / 106 Yandex IDs.
- IMPORTABLE = 0.
- Production DB, approvals, requests, tombstones и exceptions ledger не менялись.
- Следующий пункт очереди: **#8 Yandex public API**. Предыдущий API/album route уже дал HTTP 451; повторять его нельзя. Рассматривать только действительно новый, авторизованный маршрут доступа.
