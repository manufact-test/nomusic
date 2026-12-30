# CELIKOM — динамический поиск Hitmos.fm

Дата: 2026-12-01  
Репозиторий: `manufact-test/nomusic`  
Ветка: `main`

## Короткий результат

Hitmos.fm — рабочий источник аудио, а не только поисковая ссылка. На контрольном проходе по девяти новым Yandex Track ID:

- Поисковых запросов: 9.
- Результатов Hitmos.fm: 154.
- Точных совпадений по исполнителю и названию: 12 MP3-кандидатов для 9 Yandex Track ID.
- Все 12 MP3 скачаны, декодер MP3 прошёл, длительность, битрейт, размер и SHA-256 сохранены.
- Качество: 192 или 320 kbps.
- Три трека имеют альтернативные варианты: «Анна Шой», «Bounce», «Soul (Remix)».
- 0 импортов и 0 изменений production DB.

**Важное исправление:** первый вариант сканера сравнивал исполнителя с объединённой строкой «исполнитель + название». Из-за этого точные совпадения получали заниженный score и не скачивались. Исправлено: название и исполнитель сравниваются независимо; все подходящие варианты Hitmos скачиваются (до пяти на одного провайдера/запрос). После исправления найдено 12 валидных файлов вместо двух.

## Найденные песни

| Yandex Track ID | Исполнитель | Название | Hitmos IDs | MP3 |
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

Полные прямые MP3 URL, размеры, длительности, битрейты и SHA-256 находятся в:

- `docs/music/CELIKOM-MUSIC-HITMOS-EXACT-MATCHES-NEW-9-20261201.csv`
- `docs/music/CELIKOM-MUSIC-CATALOG-READY-TO-UPLOAD-20261201.csv`

## Контрольные файлы и Actions

- Исправленный точечный проход (9 Yandex IDs): https://github.com/manufact-test/nomusic/actions/runs/46693266122
- Первый проход тех же девяти ID до исправления matcher: https://github.com/manufact-test/nomusic/actions/runs/46692179742
- Полный проход по 101 известной позиции: https://github.com/manufact-test/nomusic/actions/runs/46691597587
- Реализация парсера Hitmos в стороннем проекте: https://github.com/justman-1/HomeMusic-public/blob/master/hub/app/providers/hitmos_fm.py

В Actions artifact исправленного точечного прохода лежат:
- `downloadable_audio.csv` — 12 скачанных и проверенных MP3.
- `all_source_matches.csv` — все 154 результата поиска, включая слабые совпадения для ручного просмотра.
- `downloads/` — все 12 MP3.
- `summary.json` — итоговый счётчик и ошибки.

## Состояние других источников

- **Hitmos.fm:** работает; в контрольном проходе 154 результатов, 12 MP3-кандидатов скачаны и проверены.
- **HitMoz / hitmoz-parser:** в этом Actions окружении все зеркала завершились HTTP 403 (ошибка `hitmo.me`); считать источник пока недоступным, не утверждать, что в нём нет песен.
- **SoundCloud:** в первом проходе дал 28 результатов; они сохранены в артефакте первого прохода.
- **YouTube:** в первом проходе дал 35 результатов; они сохранены в артефакте первого прохода.

## Важные ограничения

1. 12 файлов — это AUDIO_READY, не автоматическое разрешение на импорт. Перед добавлением в CELIKOM отдельно выполнить read-only live duplicate/status check по Yandex ID, artist/title, requests, tombstones, истории и exceptions ledger.
2. Если у одного Yandex ID несколько Hitmos файлов, сохранять все варианты; выбирать один только после сравнения аудио/длительности и ручного прослушивания.
3. Не использовать внутренний Hitmos song ID как Yandex Track ID. В CSV эти два ID хранятся раздельно.
4. Никаких записей в production DB, approvals, импортов или изменений ledger в рамках поиска.

## Следующая работа

Основной поиск должен охватить все 101 именованных кандидатов из `CELIKOM-MUSIC-DYNAMIC-SOURCE-SEARCH-INPUT-20261201.json`, а затем расширяться на новые записи. Hitmos.fm проверять первым и не терять сырые результаты; после него использовать HitMoz, SoundCloud и YouTube как дополнительные каналы. Не считать Hitmos пустым из-за малого количества скачиваний: прежний фильтр сам отбрасывал точные совпадения.

## Corrected full scan completed — 1 December 2026

Run: https://github.com/manufact-test/nomusic/actions/runs/46694760770

- 101 queries completed.
- Hitmos.fm: 2450 raw results; 82 exact match rows across 76 queries; 82 MP3 files downloaded and validated.
- SoundCloud: 115 search results; 11 valid MP3 files.
- YouTube: 115 search results; no valid MP3 downloads.
- Total: 2479 raw source-match rows; 93 unique valid MP3 files; 87 queries with downloaded audio.
- 82 queries have one target Yandex ID candidate; 5 have ambiguous play_id mapping; 14 have no downloaded audio.
- All 93 MP3s passed ffprobe; CSV and manifest byte counts and SHA-256 values match.
- Raw results and downloaded-audio metadata are stored in CELIKOM-MUSIC-DYNAMIC-SOURCE-MATCHES-101-20261201.csv, CELIKOM-MUSIC-DYNAMIC-AUDIO-DOWNLOADS-101-20261201.csv, and CELIKOM-MUSIC-DYNAMIC-EXACT-SOURCE-MATCHES-101-20261201.csv.
- The original artifact was split into three audio artifacts and one metadata artifact in recovery run https://github.com/manufact-test/nomusic/actions/runs/46700680766. No source search was repeated.
- No production DB, imports, approvals, or exceptions ledger changes.

## Synthetic 230 follow-up

Run `46703879342` продолжил Hitmos.fm по 230 synthetic source IDs (229 artist/title запросов). Hitmos.fm вернул 6 656 результатов; скачано 219 валидных MP3, ещё 7 файлов получено с SoundCloud. Всего 226 MP3 для 212 запросов; все файлы прошли scanner MP3 validation и независимую проверку manifest SHA-256/size. Yandex public API вернул HTTP 451 по всем 229 запросам, поэтому новые Yandex Track ID не получены. Эти MP3 остаются кандидатами MANUAL_RECOVERY до восстановления реальных Yandex ID. Подробности: `docs/music/CELIKOM-MUSIC-SYNTHETIC-230-DYNAMIC-SCAN-20261201.md`.

