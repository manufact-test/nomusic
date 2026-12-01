# CELIKOM — первое сообщение для следующего чата

Продолжаем пополнение музыкальной библиотеки **CELIKOM**. Это передача непосредственно от предыдущего чата. Не начинай поиск с нуля и не повторяй уже завершённые проходы.

**Репозиторий:** `manufact-test/nomusic`  
**Рабочая ветка:** `main`  
**Перед началом:** проверь фактический HEAD `main` и не делай никаких изменений кода — сейчас задача только в каталоге музыки, поиске и документации.

## 1. Сначала прочитай документы

1. `docs/music/CELIKOM-MUSIC-SOURCE-QUEUE-20261201.md` — главный регламент и единственная очередь источников.
2. `docs/handoff/CELIKOM-MUSIC-LIBRARY-NEXT-CHAT-20261201.md` — полная история и контрольная точка.
3. `docs/music/CELIKOM-MUSIC-SOURCE-INVENTORY-20261201.json` — канонический инвентарь и актуальные числа.
4. `docs/music/CELIKOM-MUSIC-EXTERNAL-SOURCE-SCAN-20261201.json` — внешние источники и результаты.
5. `docs/music/CELIKOM-MUSIC-FKCENSORDATA-README-MAPPING-SYNTHETIC-230-20261201.csv` — сопоставления README с 230 synthetic records.
6. `docs/music/CELIKOM-MUSIC-SYNTHETIC-230-DYNAMIC-SCAN-20261201.md` и `docs/music/CELIKOM-MUSIC-SYNTHETIC-230-AUDIO-CANDIDATES-20261201.csv` — завершённый synthetic scan и все найденные аудиокандидаты.
7. `docs/music/CELIKOM-MUSIC-YMLIBERTY-VALIDATION-SUMMARY-20261201.json` — уже завершённый проход YM Liberty / Hugging Face.

## 2. Главная договорённость владельца — строго один источник за раз

Нужно обходить **источники**, а не прыгать между песнями и провайдерами.

- Сначала полностью исследуешь один источник.
- Сохраняешь все результаты, все доступные аудио, все альтернативы, все слабые/спорные совпадения.
- Всё доступное добавляешь в центральные CSV.
- Всё недоступное или проблемное записываешь в отдельный failure CSV с URL, ID, HTTP/status/error и причиной.
- Публикуешь source-specific raw data, manifest, summary и отчёт.
- Проверяешь, что весь релевантный набор источника обработан.
- Только после этого отмечаешь источник CLOSED и переходишь к следующему.

Не запускай следующий источник параллельно. Не возвращайся к закрытому источнику без нового commit, нового URL или конкретного нового метода. Не повторяй идентичные запросы, которые уже дали 403/451. Не ограничивай поиск произвольными партиями по 100/200 песен.

## 3. Текущий следующий шаг — только источник №1

**Источник:** `fcensor-data/FkCensorData`, README snapshot `552238465cbd51f39e95c6b8745cf1719c51c230`.

В README сопоставлены 230 synthetic source IDs с 81 candidate row по 70 запросам:
- 64 точных совпадения artist + title;
- 1 совпадение с пересечением artist tokens;
- 16 совпадений только по title;
- из 64 точных совпадений 63 содержат Yandex album ID и одно — прямой Yandex track ID.

Твоя задача — закрыть этот источник целиком:

1. Получить tracklist **каждого из 63 album IDs**.
2. Сопоставить композиции по точному artist/title и извлечь реальные Yandex Track ID.
3. Проверить direct track-ID candidate.
4. Отдельно разобрать token-overlap candidate и все 16 title-only matches.
5. Для каждого album ID сохранить полный tracklist либо точную причину ошибки/недоступности.
6. Добавить найденные реальные Track ID, метаданные и аудиоссылки в MANUAL_RECOVERY. Альбомный ID никогда не записывать как Track ID.

Ожидаемые файлы:
- raw JSON/CSV всех 63 album tracklists;
- CSV mapping synthetic source ID → album ID → real Yandex Track ID / artist / title;
- failure CSV по всем недоступным альбомам;
- отчёт с точными счётчиками;
- обновлённый центральный MANUAL_RECOVERY и статус источника в source queue.

**Пока источник №1 не закрыт, не запускай Hitmos.fm, HitMoz, SoundCloud или YouTube.**

## 4. Что уже завершено — не повторять

### Synthetic 230 dynamic scan
Run: https://github.com/manufact-test/nomusic/actions/runs/46703879342

- 230 source IDs / 229 artist-title queries.
- 6 686 raw source-match rows; 241 exact rows.
- 226 валидных MP3 для 212 запросов: 219 Hitmos.fm + 7 SoundCloud.
- 18 synthetic records не получили скачанного MP3.
- Все 226 файлов совпали с manifest по размеру и SHA-256.
- Все 9 raw metadata files сохранены в репозитории; 230 строк MANUAL_RECOVERY обогащены.
- MP3 binaries (~1.507 GB) находятся в восьми Actions artifacts этого run; в Git они не закоммичены. URLs, размеры, SHA-256 и artifact paths сохранены.

**Не повторять 229 synthetic запросов и не скачивать эти artifacts повторно без необходимости.** Yandex API вернул HTTP 451 на всех 229 запросах; HitMoz — HTTP 403.

### Hitmos / SoundCloud / YouTube — проход по 101 позиции
Run: https://github.com/manufact-test/nomusic/actions/runs/46694760770

- 93 валидных MP3: 82 Hitmos.fm + 11 SoundCloud.
- 82 single-target queries; 5 ambiguous mappings; 14 запросов без скачанного аудио.
- Все файлы прошли проверку и SHA-256/size.
- Не повторять те же 101 запрос.

### YM Liberty DB и Hugging Face
Run: https://github.com/manufact-test/nomusic/actions/runs/46718727589

- 1 508 list entries; 632 HF entries; 876 raw GitHub entries.
- 15 HF audio files и 8 canonical audio files прошли full decode.
- README: 15 tracks, 8 новых CELIKOM candidates.
- HF dataset закреплён на commit `98e599c9fc7735b374557c275cc478c925f2ccc8`.
- Snapshot полностью сохранён и закрыт. Не повторять тот же commit.

## 5. Текущее состояние каталога

- Canonical archive: 2 457 audio files / 2 456 storage-manifest IDs; 230 synthetic IDs; один файл `108484223` без storage metadata.
- `AUDIO_READY`: 115 файлов / 106 реальных Yandex Track ID.
- `POTENTIAL`: 90 audio-backed candidates.
- `CANDIDATES`: 48 записей с artist/title.
- `MANUAL_RECOVERY`: 346 записей: 230 synthetic, 22 другие с artist/title, 94 без artist/title.
- `IMPORTABLE`: 0.

После закрытия источника №1 очередь предписывает:
1. пройти оставшиеся 22 именованные MANUAL_RECOVERY записи **только через Hitmos.fm** и закрыть этот источник;
2. затем отдельным полным проходом HitMoz;
3. затем отдельным полным проходом SoundCloud;
4. затем отдельным полным проходом YouTube;
5. отдельно восстановить artist/title для 94 строк без метаданных и добавлять новые найденные источники в конец очереди.

Смотри точные статусы и границы в source queue. Если находишь новый репозиторий/dataset/provider — добавь его отдельным пунктом в конец, не бросай текущий источник.

## 6. Ограничения

Никаких imports, production DB writes, approvals, requests, tombstones или изменений exceptions ledger. Никаких изменений боевого каталога без отдельной команды владельца. Сейчас только поиск, скачивание, проверка, дедупликация, каталогизация и документация.

Главное: **не делай очередной широкий обзор и не прыгай между источниками. Начни с 63 album tracklists FkCensorData README и закрой этот источник полностью.**
