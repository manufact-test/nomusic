# CELIKOM — два итоговых списка

Дата: 2026-12-02  
Репозиторий: `manufact-test/nomusic`, ветка `main`

## 1. Готово к импорту

**0 записей.** Не найдено ни одной строки, одновременно прошедшей подтверждение live Yandex Track ID, независимую проверку artist/title и финальный CELIKOM duplicate gate.

CSV с заголовками и без записей: `docs/music/CELIKOM-MUSIC-FINAL-IMPORTABLE-0-20261202.csv`.

## 2. Требует ручного действия

**72 записи**, сведённые в один CSV с типом задачи и всей сохранённой доказательной базой:

- 15 MP3 уже прошли проверку формата, декодирования, длительности, размера и SHA-256; требуется подтвердить Yandex ID и artist/title, затем выполнить финальный CELIKOM duplicate check.
- 50 записей требуют ручного поиска/получения аудио. Включают 49 community-report записей без аудиоссылок и одну «Серега Пират — TEAM SPIRIT», по которой сохранённые автоматические проходы не дали валидного MP3.
- 7 записей имеют исходное аудио, но не имеют установленных artist/title; требуется идентификация по существующим файлам, повторное скачивание не нужно.

CSV: `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-ACTION-QUEUE-72-20261202.csv`.

## Ограничения

- Не считать 15 валидированных MP3 импортируемыми: у всех 15 `live_yandex_id_verified=NO`, `live_yandex_artist_title_verified=NO`, `importable_now=NO`.
- Не повторять завершённые source scans.
- Не удалять альтернативные MP3.
- Production DB, imports, approvals, requests, tombstones и exceptions ledger не менять.

Подробные рабочие реестры сохранены отдельно: 15 audio candidates, 50 manual audio search, 7 manual metadata identification и полный 346-строчный MANUAL_RECOVERY.
