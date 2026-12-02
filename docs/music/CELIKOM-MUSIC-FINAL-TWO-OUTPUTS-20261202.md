# CELIKOM — два итоговых списка

Дата: 2026-12-02  
Репозиторий: `manufact-test/nomusic`, ветка `main`

## 1. Готовые аудиофайлы с Yandex ID-кандидатами

**98 MP3-файлов для 98 Yandex Track ID-кандидатов.**

Сформировано из 115 AUDIO_READY MP3 после аудиодедупликации и CELIKOM-проверок:
- 7 подтверждённых копий одной и той же записи исключены;
- 2 отдельные/несовпадающие аудиоверсии оставлены в hold;
- 1 конфликтующий Yandex ID `108484183` исключён: канонический реестр связывает его с «Элджей — Хорошо», а не с «Валентин Стрыкало — Самый Лучший Друг»;
- 7 кандидатов уже присутствуют в CELIKOM `tracks`/`track_requests` либо имеют существующий audio SHA;
- исходные 115 файлов и все альтернативы сохранены, ничего не удалялось.

CSV: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-98-20261202.csv`.

<badge color="success">98/98 DB_CLEAR</badge>

Все 98 кандидатов прошли отдельную DB-only read-only проверку текущей CELIKOM-базы:
- конфликтов по ID, artist/title, requests, tombstones, exceptions и batch history — **0**;
- совпадений SHA-256 с существующими audio assets — **0**;
- дублей SHA-256 между самими 98 кандидатами — **0**.

Отчёт проверки: `docs/music/CELIKOM-MUSIC-DB-ONLY-READONLY-REPORT-20261202.json`. Workflow: [46869268396](https://github.com/manufact-test/nomusic/actions/runs/46869268396).

**Важно:** live Yandex ID/artist/title verification не выполнена — Yandex API ранее возвращал HTTP 451. Поэтому AUDIO_READY не означает разрешение на production import. Строгий IMPORTABLE остаётся **0**.


### Дополнительная сверка 19 восстановленных аудиокандидатов

Отдельный read-only DB gate проверил 19 записей, которые уже присутствуют в центральном реестре MANUAL_RECOVERY. Это **не ещё 19 новых строк** и не изменение списка из 98 готовых файлов.

- **7 DB_CLEAR**, **12 BLOCKED**.
- У 11 из 12 заблокированных SHA-256 совпадает с уже существующими аудиофайлами CELIKOM.
- Оставшийся заблокированный случай — «Элджей — Нелегал» (108484223): конфликт с exceptions ledger / mapping review.
- Все 7 DB_CLEAR: NEXTIME — «СВЕТЛАНА!» (144998587), паранойя — «ALASKA PUFFER 2» (145242788), NEXTIME — «АНТИСВЕТЛАНА» (146150936), noLuvv.47 — «РАССВЕТ» (105628871), NEEL, Logmarin, Nebezao — «Заплаканный Лондон» (113903143), 2kizz — «Напиться» (116665949), курящих нет — «Hellboy» (72676433).
- Три NEXTIME/паранойя файла были Opus; MP3-производные созданы и полностью декодированы в run 46877052849 (https://github.com/manufact-test/nomusic/actions/runs/46877052849).
- Четыре последних кандидата имеют восстановленные ID3/каталожные метаданные, но их отдельный full-decode результат ещё не подтверждён в доступных артефактах. До подтверждения не переносить их в AUDIO_READY.
- Live Yandex ID verification не выполнялась. DB_CLEAR означает только отсутствие конфликта в текущей базе, а не разрешение на импорт.

Полный read-only отчёт: docs/music/CELIKOM-MUSIC-DB-ONLY-READONLY-EXTRA19-REPORT-20261202.json. Workflow: https://github.com/manufact-test/nomusic/actions/runs/46877692759. В этом проходе: 0 внешних provider-запросов, 0 записей в БД/ledger, 0 импортов и approvals.


## 2. Полный список ручного восстановления

**346 записей** — единый центральный реестр всех незакрытых случаев, включая:
- 177 synthetic MP3-кандидатов, которым нужен реальный Yandex Track ID;
- 50 записей, где нужен ручной поиск аудио;
- 7 записей, где аудио уже есть, но нужно определить исполнителя/название;
- 35 точных SHA-256 crosswalks к AUDIO_READY-кандидатам: 34 target ID совпадают с текущими ready-записями по artist/title и SHA-256, один ID `108484183` помечен как конфликт с canonical inventory. Ни один crosswalk не считается live-подтверждением Yandex ID;
- остальные случаи: восстановленные метаданные с ожидающей проверкой, source-audio без валидированного MP3 и mapping/storage review.

CSV: `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv`.

## Сопутствующие файлы

- 17 исключённых/удержанных файлов: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-17-20261202.csv`.
- Конфликт ID `108484183`: `docs/music/CELIKOM-MUSIC-FINAL-ID-MAPPING-COLLISIONS-1-20261202.csv`.
- Полная попарная аудиосверка 35 сравнений: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-PAIRWISE-35-20261202.csv`.
- Подробный отчёт по аудиодубликатам: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-AUDIT-20261202.md`.
- Результат DB-only проверки: `docs/music/CELIKOM-MUSIC-DB-ONLY-READONLY-RESULT-20261202.md`.
- Аудит сохранённых доказательств Yandex ID: `docs/music/CELIKOM-MUSIC-YANDEX-ID-EVIDENCE-AUDIT-20261202.md`.
- Технический пустой список production-importable: `docs/music/CELIKOM-MUSIC-FINAL-IMPORTABLE-0-20261202.csv`.

Старый 72-строчный action queue был лишь частичной выборкой и **не является полным ручным списком**. Для ручной работы использовать 346-строчный центральный реестр.

Никаких production DB writes, imports, approvals, requests, tombstones или exceptions-ledger changes не выполнялось.
