# CELIKOM — результат synthetic 230 dynamic scan

Дата: 2026-12-01  
Репозиторий: `manufact-test/nomusic`  
Run: https://github.com/manufact-test/nomusic/actions/runs/46703879342

## Результат

- Обработано 230 synthetic source IDs, объединённых в 229 уникальных artist/title запросов.
- Hitmos.fm: 6 656 результатов; SoundCloud: 105; YouTube: 110.
- HitMoz: все 229 запросов получили HTTP 403 на настроенных зеркалах.
- Сохранено 6 686 source-match rows; 241 exact-match row по 218 запросам.
- Скачано **226 валидных MP3 для 212 запросов**: 219 файлов Hitmos.fm и 7 SoundCloud.
- 13 запросов имеют альтернативные версии; 17 запросов не получили скачанного MP3.
- Все 226 файлов были отмечены сканером как `downloaded_mp3_valid`. Независимая сверка с repack manifest подтвердила 226/226 файлов: размер и SHA-256 совпали, пропусков и расхождений нет. Общий объём — 1,507,152,652 байта.
- Публичный Yandex API заблокировал все 229 запросов ответом HTTP 451 на обоих API-хостах. Результатов и новых реальных Yandex Track ID через этот API проход не получено.

## Важное решение по каталогам

Новые 226 MP3 нельзя переносить в AUDIO_READY: у них пока нет подтверждённых реальных Yandex Track ID. Они относятся к 230 synthetic audio records и должны быть добавлены как дополнительные аудиокандидаты в MANUAL_RECOVERY с сохранением provider ID, artist/title, URL, duration, bitrate, bytes, SHA-256 и artifact path.

Текущее состояние не меняется до такого сопоставления:
- AUDIO_READY: 115 файлов / 106 Yandex Track ID.
- MANUAL_RECOVERY: 346 записей, включая 230 synthetic audio records.
- IMPORTABLE: 0.

## Артефакты

В Actions run опубликованы 9 artifacts, retention 14 дней:
- один metadata artifact;
- восемь audio batches, суммарно 226 MP3.

В metadata artifact находятся:
- `all_source_matches.csv` — 6 686 сырых match/possible-match строк;
- `exact_source_matches.csv` — 241 точная/сильная строка;
- `downloadable_audio.csv` — 226 MP3 с provider ID, URL, duration, bitrate, size и SHA-256;
- `yandex-search-status.csv` — все 229 HTTP 451;
- `yandex-search-summary.json`, `yandex-enriched-input.json`;
- `summary.json`, `repack-manifest.json`.

Следующему чату нужно сначала скачать metadata и все восемь audio artifacts, сохранить raw CSV/JSON в репозитории и обогатить 230 synthetic строк MANUAL_RECOVERY. Не запускать повторно те же 229 запросов без отдельной причины.

## Источники и ограничения

- FkCensorData README cross-reference остаётся полезным: 81 candidate row по 70 запросам; 64 exact title+artist, 1 artist-token overlap, 16 title-only. Среди 64 exact совпадений 63 ссылки на альбомы и одна прямая ссылка на трек. Album ID не является Track ID.
- Следующий способ восстановления Yandex ID: разобрать tracklists 63 найденных альбомов, проверить direct track candidate и продолжить поиск в других публичных каталогах/README. Не считать внутренний Hitmos ID Yandex ID.
- Production DB, imports, approvals и exceptions ledger не затрагивались.


## Artifact recovery and MANUAL_RECOVERY enrichment — completed

- Downloaded metadata artifact 15519127770 and all eight audio artifacts from run 46703879342.
- Preserved all nine raw metadata files under docs/music/CELIKOM-MUSIC-SYNTHETIC-230-RAW-*.
- Independently checked every extracted MP3 against the repack manifest: **226/226 files passed size and SHA-256**, total 1,507,152,652 bytes; no missing files or mismatches.
- Preserved 6,686 raw source-match rows, 241 exact-match rows, 226 downloadable-audio rows and all 229 HTTP 451 Yandex responses.
- Enriched all **230 synthetic MANUAL_RECOVERY rows**: 212 rows have one or more validated external audio candidates; 18 rows have no downloaded MP3 in this pass.
- Added CELIKOM-MUSIC-SYNTHETIC-230-AUDIO-CANDIDATES-20261201.csv with provider IDs, titles, direct/page URLs, duration, bitrate, bytes, SHA-256 and artifact paths.
- No synthetic record was moved to AUDIO_READY; AUDIO_READY remains 115 files / 106 real Yandex IDs. IMPORTABLE remains 0.
- MP3 binaries are not committed to git because the batch is approximately 1.5 GB; direct provider URLs and verification metadata are preserved. Original Actions artifacts retain their 14-day expiry.
- No production DB, approvals, requests, tombstones or exceptions ledger were changed.
