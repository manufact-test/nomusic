# CELIKOM — два итоговых списка

Дата: 2026-12-02  
Репозиторий: `manufact-test/nomusic`, ветка `main`

## 1. Готовые аудиокандидаты

**105 уникальных MP3-кандидатов прошли текущий CELIKOM DB-only read-only gate.**

Текущая ведомость: [CELIKOM-MUSIC-FINAL-READY-AUDIO-105-DB-CLEAR-20261202.csv](CELIKOM-MUSIC-FINAL-READY-AUDIO-105-DB-CLEAR-20261202.csv).

- 98 кандидатов из предыдущей сверки.
- Ещё 7 прошли аудиопроверку и новый DB-only gate: четыре ID3 MP3 и три MP3-производные из Opus.
- Все 105 имеют уникальные track ID и audio SHA-256 внутри списка.
- Все 105 имеют статус DB_CLEAR.
- В дополнительной партии из 19 кандидатов: 7 DB_CLEAR, 12 BLOCKED (11 с SHA, уже существующим в CELIKOM; 1 конфликт exceptions ledger).
- Live Yandex ID/artist/title verification: **0/105**.
- Строгий production IMPORTABLE: **0**.

Новые 7 DB_CLEAR:
- noLuvv.47 — «РАССВЕТ» (105628871)
- NEEL feat. Logmarin & Nebezao — «Заплаканный Лондон» (113903143)
- 2kizz — «Напиться» (116665949)
- курящих нет — «Hellboy» (72676433)
- NEXTIME — «СВЕТЛАНА!» (144998587)
- паранойя — «ALASKA PUFFER 2» (145242788)
- NEXTIME — «АНТИСВЕТЛАНА» (146150936)

**Важно:** DB_CLEAR означает отсутствие конфликта в текущей CELIKOM-базе, но не подтверждает live Yandex ID. До подтверждения ID импорт запрещён.

Исторические файлы:
- `CELIKOM-MUSIC-FINAL-READY-AUDIO-98-20261202.csv` — предыдущий 98-row snapshot.
- `CELIKOM-MUSIC-FINAL-READY-AUDIO-101-20261202.csv` — 98 + 3 Opus-to-MP3 derivatives; all DB_CLEAR, but does not include four subsequently full-decoded ID3 MP3s.
- `CELIKOM-MUSIC-FINAL-READY-AUDIO-105-20261202.csv` — earlier dynamic-scan snapshot; 7 rows are not in the current DB_CLEAR list.
- `CELIKOM-MUSIC-FINAL-READY-AUDIO-106-20261202.csv` — earlier pending snapshot; 8 additional rows are not in the current DB_CLEAR list, including conflict ID `108484183`.
- The current canonical file is `CELIKOM-MUSIC-FINAL-READY-AUDIO-105-DB-CLEAR-20261202.csv`.

## 2. Полный реестр ручного восстановления

**346 записей**: [CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv](CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv).

Это полный recovery registry, а не число активных задач на скачивание. В нём сохранены:
- 177 synthetic MP3-кандидатов, которым нужен подтверждённый Yandex Track ID;
- 50 записей, где требуется ручное восстановление аудио;
- 7 записей с аудио, но требующими восстановления исполнителя/названия;
- 35 exact-SHA crosswalk mappings, из них один canonical ID conflict;
- 13 play_id stand-ins, которые нельзя путать с target Track ID;
- 3 source-manifest ID candidates и 2 FkCensorData README candidates;
- новые аудио-validation и DB-gate статусы для 38 metadata-recovery записей.

## Дополнительная проверка ID

По двум pinned source catalogs найдено **23/105 source-backed exact ID/artist/title mappings**: 22 в FkCensorData README с прямыми Yandex track URLs и 1 в ymc-replacements manifest. Это не live API verification; IMPORTABLE остаётся 0. Полный список и ограничения: [offline ID cross-check](CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md).

## Сопутствующие проверки

- [DB-only gate для 19 кандидатов: 7 DB_CLEAR, 12 BLOCKED](CELIKOM-MUSIC-DB-ONLY-READONLY-EXTRA19-RESULT-20261202.md).
- [Аудит аудио в 38 metadata-recovery записях](CELIKOM-MUSIC-METADATA-RECOVERY-AUDIO-SOURCE-AUDIT-20261202.md).
- [Аудит ролей 53 Yandex ID-кандидатов](CELIKOM-MUSIC-YANDEX-ID-MAPPING-ROLES-AUDIT-20261202.md).
- [Аудит доказательств Yandex ID](CELIKOM-MUSIC-YANDEX-ID-EVIDENCE-AUDIT-20261202.md).
- [Offline cross-check 105 IDs against saved YMLiberty, ymc manifest and canonical inventory](CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md).
- [Полная итоговая сверка](CELIKOM-MUSIC-FINAL-RECONCILIATION-20261202.md).

## Ограничения

Никаких новых музыкальных источников, повторных поисков или скачиваний с провайдеров не выполнялось. Production DB, ledgers, requests, tombstones и exceptions не изменялись. Импортов и approvals не было.

Следующий этап — достоверная привязка Yandex Track ID для 105 DB_CLEAR кандидатов. До этого IMPORTABLE остаётся 0.
