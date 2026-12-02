# CELIKOM — два итоговых списка

Дата: 2026-12-02  
Репозиторий: `manufact-test/nomusic`, ветка `main`

## 1. Готовые аудиофайлы с Yandex ID-кандидатами

**106 MP3-файлов для 106 Yandex Track ID-кандидатов.**

Сформировано из 115 AUDIO_READY MP3 после аудиодедупликации:
- 7 подтверждённых копий одной и той же записи исключены из основного списка;
- 1 отдельная аудиоверсия Smack That оставлена в hold;
- 1 короткий файл «Ебашь, Альбина» оставлен в hold, поскольку не совпадает с полной записью;
- исходные 115 файлов и все альтернативы сохранены, ничего не удалялось.

CSV: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-106-20261202.csv`.

Статусы в основном списке:
- **24** — MP3 и кандидат ID есть; ожидается финальный CELIKOM duplicate/status gate.
- **82** — дополнительно требуется независимая проверка соответствия Yandex Track ID, исполнителя и названия.

**Важно:** это AUDIO_READY, а не разрешение на production import. Строгий IMPORTABLE остаётся **0**, пока не пройдены live Yandex ID/artist/title verification и финальный CELIKOM gate.

## 2. Полный список ручного восстановления

**346 записей** — единый центральный реестр всех незакрытых случаев, включая:
- 177 synthetic MP3-кандидатов, которым нужен реальный Yandex Track ID;
- 50 записей, где нужен ручной поиск аудио;
- 7 записей, где аудио уже есть, но нужно определить исполнителя/название;
- 35 точных SHA-дубликатов к AUDIO_READY-кандидатам, которые нельзя добавлять второй раз;
- остальные случаи: восстановленные метаданные с ожидающей проверкой, source-audio без валидированного MP3 и mapping/storage review.

CSV: `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv`.

## Сопутствующие файлы

- 9 исключённых из основного ready-листа файлов (7 дублей + 2 hold): `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-9-20261202.csv`.
- Полная попарная аудиосверка 35 сравнений: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-PAIRWISE-35-20261202.csv`.
- Подробный отчёт: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-AUDIT-20261202.md`.
- Технический пустой список production-importable: `docs/music/CELIKOM-MUSIC-FINAL-IMPORTABLE-0-20261202.csv`.

Старый 72-строчный action queue был лишь частичной выборкой и **не является полным ручным списком**. Для ручной работы использовать 346-строчный центральный реестр.

Никаких production DB writes, imports, approvals, requests, tombstones или exceptions-ledger changes не выполнялось.
