# CELIKOM — два итоговых списка

Дата: 2026-12-02  
Репозиторий: `manufact-test/nomusic`, ветка `main`

## 1. Готовые аудиофайлы с Yandex ID-кандидатами

**98 MP3-файлов для 98 Yandex Track ID-кандидатов.**

Исходно было 115 AUDIO_READY MP3. Из основного списка исключены:
- 7 подтверждённых копий одной и той же записи;
- 2 отдельные/несовпадающие аудиоверсии на hold;
- 1 конфликтующий Yandex ID `108484183` (в каноническом реестре он соответствует «Элджей — Хорошо», а не «Валентин Стрыкало — Самый Лучший Друг»);
- 7 записей, которые уже присутствуют в CELIKOM `tracks`/`track_requests` либо имеют уже существующий audio SHA.

CSV: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-98-20261202.csv`.

Статусы оставшихся 98:
- **15** — CELIKOM read-only check пройден по ID/name/SHA; live Yandex ID/artist/title verification всё ещё не подтверждён (HTTP 451).
- **9** — ожидается финальный CELIKOM duplicate/status check.
- **72** — требуется независимая проверка Yandex Track ID/artist/title и CELIKOM gate.
- **2** — более ранний scan не имел валидного аудио для SHA-проверки, но более поздние MP3 из dynamic scan уже декодированы и SHA-256 подтверждены; CELIKOM SHA-check ещё нужен.

**Важно:** AUDIO_READY не означает разрешение на production import. Строгий IMPORTABLE остаётся **0**, поскольку live Yandex ID/artist/title verification не завершена и для части строк CELIKOM gate ещё ожидает проверки.

## 2. Полный список ручного восстановления

**346 записей** — единый центральный реестр всех незакрытых случаев, включая:
- 177 synthetic MP3-кандидатов, которым нужен реальный Yandex Track ID;
- 50 записей, где нужен ручной поиск аудио;
- 7 записей, где аудио уже есть, но нужно определить исполнителя/название;
- 35 точных SHA-256 crosswalks к AUDIO_READY-кандидатам. Для них добавлены предполагаемые Yandex ID, но они не считаются подтверждёнными;
- остальные случаи: восстановленные метаданные с ожидающей проверкой, source-audio без валидированного MP3 и mapping/storage review.

CSV: `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv`.

## Сопутствующие файлы

- 17 исключённых/удержанных файлов (7 аудиодублей, 2 альтернативы/коротких файла, 1 ID-конфликт, 7 уже существующих CELIKOM track/request/audio): `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-17-20261202.csv`.
- Отдельная карточка конфликта `108484183`: `docs/music/CELIKOM-MUSIC-FINAL-ID-MAPPING-COLLISIONS-1-20261202.csv`.
- Полная попарная аудиосверка 35 сравнений: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-PAIRWISE-35-20261202.csv`.
- Read-only CELIKOM validation snapshot: `docs/music/CELIKOM-MUSIC-CATALOG-VALIDATION-20261201.json`.
- Подробный отчёт: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-AUDIT-20261202.md`.
- Технический пустой список production-importable: `docs/music/CELIKOM-MUSIC-FINAL-IMPORTABLE-0-20261202.csv`.

Старый 72-строчный action queue был лишь частичной выборкой и **не является полным ручным списком**. Для ручной работы использовать 346-строчный центральный реестр.

Никаких production DB writes, imports, approvals, requests, tombstones или exceptions-ledger changes не выполнялось.
