# CELIKOM — DB-only read-only gate: 19 recovered MP3 candidates

Дата: 2026-12-02  
Репозиторий: `manufact-test/nomusic`, ветка `main`

## Результат

Workflow: [46877692759](https://github.com/manufact-test/nomusic/actions/runs/46877692759)  
Artifact: `15600964869` (`celikom-music-db-only-readonly-extra19-46877692759.zip`).

| Проверка | Результат |
|---|---:|
| Кандидатов | 19 |
| DB_CLEAR | **7** |
| BLOCKED | **12** |
| SHA совпадает с существующими audio assets CELIKOM | 11 |
| Конфликт exceptions ledger | 1 |
| Дубликаты SHA внутри самой партии | 0 |

## 7 новых DB_CLEAR

Все семь MP3 прошли аудиопроверку, а DB-only gate не нашёл конфликтов с `tracks`, `track_requests`, tombstones, exceptions, batch history или существующими audio SHA.

| Yandex ID-кандидат | Исполнитель | Название | Источник MP3 |
|---:|---|---|---|
| 105628871 | noLuvv.47 | РАССВЕТ | pinned MP3 + восстановленные ID3 |
| 113903143 | NEEL feat. Logmarin & Nebezao | Заплаканный Лондон | pinned MP3 + ID3 |
| 116665949 | 2kizz | Напиться | pinned MP3 + ID3 |
| 72676433 | курящих нет | Hellboy | pinned MP3 + ID3 |
| 144998587 | NEXTIME | СВЕТЛАНА! | Opus → MP3 192 kbps |
| 145242788 | паранойя | ALASKA PUFFER 2 | Opus → MP3 192 kbps |
| 146150936 | NEXTIME | АНТИСВЕТЛАНА | Opus → MP3 192 kbps |

Эти семь добавлены в текущую ведомость `CELIKOM-MUSIC-FINAL-READY-AUDIO-105-DB-CLEAR-20261202.csv`.

## 12 заблокированных

**11 кандидатов уже представлены в CELIKOM по точному SHA-256 аудио** (у части также совпадают track ID и/или artist/title); повторно добавлять нельзя:

- 40498611 — GONE.Fludd — «СКВАД»
- 57340475 — гнилаялирика — «Кодеиновый рай»
- 103080185 — CUPREOUS — «Nicotine» (ID отсутствует, но artist/title и SHA уже есть)
- 106844308 — Роки — «Чтобы девочки плакали»
- 107482028 — Джизус — «Твои глаза»
- 107827233 — курящих нет — «Очнись»
- 111888125 — f0lk — «крутятся»
- 112873872 — LUFNAEL — «Выродок трапа»
- 126054904 — SLIMUS — «Эмбраер»
- 131240179 — нэнси холод — «Тату»
- 132521805 — паранойя — «домокун <3»

**1 отдельный конфликт exceptions ledger:**

- 108484223 — Элджей — «Нелегал». Аудио валидно, но ID и artist/title присутствуют в exceptions ledger. Не обходить и не добавлять.

## Важные ограничения

- Gate проверяет только текущую CELIKOM-базу и локальные ledger-файлы.
- Live Yandex ID/artist/title verification не выполнялась.
- DB_CLEAR не означает разрешение на production import.
- Для всей текущей ведомости 105 live ID verification остаётся 0/105; IMPORTABLE остаётся 0.
- Не было provider searches, Yandex API calls, DB writes, ledger writes, imports или approvals.
