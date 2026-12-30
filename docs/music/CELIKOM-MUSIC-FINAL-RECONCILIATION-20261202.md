# CELIKOM — итоговая сверка уже собранной музыкальной библиотеки

Дата: 2026-12-02
Репозиторий: manufact-test/nomusic
Ветка: main

## Актуализация после extra-19 DB gate

**Текущий owner-facing ready output: 101 MP3 / 101 Yandex Track ID-кандидат** — `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-101-20261202.csv`.

- К предыдущему 98-row ready output добавлены три MP3-производные из pinned Opus-источников: NEXTIME — «СВЕТЛАНА!» (144998587), паранойя — «ALASKA PUFFER 2» (145242788), NEXTIME — «АНТИСВЕТЛАНА» (146150936). Все три прошли full decode и отдельный DB_CLEAR gate.
- Отдельный read-only gate проверил 19 записей из MANUAL_RECOVERY: 7 DB_CLEAR, 12 BLOCKED; 11 из 12 blocked имеют SHA-256, совпадающий с существующими audio assets; Элджей — «Нелегал» (108484223) заблокирован из-за exceptions/mapping review.
- Из 7 DB_CLEAR три уже включены в 101-row ready output. Четыре оставшихся (105628871, 113903143, 116665949, 72676433) остаются в MANUAL_RECOVERY: ID3/каталожные метаданные восстановлены, но full-decode подтверждение в доступных artifacts не найдено. Повторно скачивать их нельзя.
- Все 19 уже входят в 346-row MANUAL_RECOVERY; это не дополнительные 19 записей. Три MP3-ready строки получили disposition `AUDIO_READY_DB_CLEAR_LIVE_YANDEX_VERIFY_PENDING`.
- Полный отчёт DB gate: `docs/music/CELIKOM-MUSIC-DB-ONLY-READONLY-EXTRA19-REPORT-20261202.json`; workflow [46877692759](https://github.com/manufact-test/nomusic/actions/runs/46877692759). Три MP3-производные и full-decode evidence: workflow [46877052849](https://github.com/manufact-test/nomusic/actions/runs/46877052849).
- Live Yandex ID/artist/title verification не выполнена. **IMPORTABLE = 0**. Никаких production DB writes, ledger writes, imports или approvals.

Следовательно, ниже сохранена исходная reconciliation-сверка; для текущего owner-facing ready списка использовать 101-row CSV, а не старый 98-row snapshot.

## Главный вывод

**Сейчас можно импортировать: 0 записей.** Это не означает, что нет аудио. Файлы уже собраны и проверены, но для кандидатов не хватает подтверждённого Yandex Track ID, независимой проверки метаданных или финальной проверки дубликатов.

Важная коррекция предыдущего отчёта: список из 15 строк нельзя называть готовым к загрузке. Все 15 записей в validation run 46677203560 имеют статус MANUAL_RECOVERY: live Yandex ID не подтверждён, artist/title независимо не подтверждены. Старый файл FINAL-UPLOAD-CANDIDATES сохранён, но помечен как устаревший. Использовать вместо него FINAL-AUDIO-VALIDATED-15-CANDIDATES.

## 1. Исходный AUDIO_READY pool — 115 файлов / 106 Yandex ID (baseline до extra-19)

| Группа | Файлов | Что означает |
|---|---:|---|
| Лучшие аудиокандидаты | 15 | MP3 и локальная проверка ID/name/SHA чистые, но live Yandex ID и метаданные не подтверждены |
| Ожидают финальной CELIKOM duplicate check | 12 | Аудио есть, но нельзя пропускать через импорт до проверки дубликатов |
| Ожидают независимого подтверждения Yandex ID | 88 | Целевой ID пока кандидат; не считать подтверждённым |
| **Всего** | **115** | **Ни один файл не является importable сейчас** |

Список 15 лучших аудиокандидатов: docs/music/CELIKOM-MUSIC-FINAL-AUDIO-VALIDATED-15-CANDIDATES-20261202.csv.
Полный список с 115 файлами остаётся в docs/music/CELIKOM-MUSIC-CATALOG-READY-TO-UPLOAD-20261201.csv.

## 2. Synthetic archive — 226 MP3 сведены без повторного скачивания

- 230 synthetic source IDs; 226 валидированных MP3 для 212 source queries.
- 18 source records не получили отдельного dynamic MP3-кандидата, но исходные аудиофайлы и pinned source URLs сохранены в репозитории.
- Найдено **38 точных SHA-256 совпадений** между synthetic MP3 и файлами из AUDIO_READY candidate pool. Это 35 уникальных synthetic source IDs и 35 Yandex ID candidates. Важно: все эти Yandex IDs всё ещё имеют статус SINGLE_TARGET_ID_CANDIDATE_PENDING_INDEPENDENT_VERIFICATION. Это дедупликация между двумя наборами кандидатов, а не доказательство, что записи уже импортированы в production.
- После удаления повторных копий между наборами остаётся 188 synthetic MP3 для 177 source IDs.
- Из этих 188 файлов выделено: 177 первичных кандидатов, 4 лишних encode той же записи и 7 альтернативных/ошибочных вариантов, которые нужно держать отдельно.

Файлы сверки:
- docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-RECONCILED-226-20261202.csv — все 226 файлов и решение по каждому.
- docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-PRIMARY-177-20261202.csv — один лучший MP3 на каждый из 177 ещё не сопоставленных source IDs.
- docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-ALTERNATE-REVIEW-11-20261202.csv — 4 дублирующих encode и 7 альтернатив/несовпадений.
- docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-SHA-CROSSWALK-38-20261202.csv — 38 file-level точных совпадений.
- docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-UNVERIFIED-ID-MAPPINGS-35-20261202.csv — 35 уникальных crosswalk mappings; целевые ID не подтверждены.

## 3. Что удалось восстановить из уже сохранённых README mapping

- 35 synthetic IDs получили Yandex ID candidates через точное совпадение MP3 SHA с AUDIO_READY candidate pool. Ни один из этих ID пока не прошёл live verification.
- Из 18 сохранённых README track-ID candidate rows по 8 source queries есть 1 сильный кандидат с точным artist/title: Scally Milano — «Гнида», Yandex ID candidate 97277430. Его поддерживают README direct track link, совпадающие artist/title и близкая длительность исходного файла (164400 ms), файла-кандидата Hitmos (164441 ms) и source file с ID 97277430 (164446 ms). Но verification status остаётся UNVERIFIED_HTTP_451 — импорт запрещён.
- Ещё один средний кандидат: Автостопом по фазе сна — «Сонный паралич», ID 149446018; совпадает название и есть artist-token overlap, но live verification отсутствует.
- Остальные 16 title-only кандидатов имеют несовпадающих исполнителей; не использовать их для mapping.
- 63 README album mappings сохранены, но все 63 album tracklists заблокированы HTTP 451. Album ID нельзя подставлять вместо Track ID.

Список восьми source queries и 18 track-ID candidates: docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-README-TRACK-ID-CANDIDATES-8-20261202.csv.

## 4. SoundCloud — 15 файлов, но новых песен не добавилось

- 5 файлов оказались теми же записями, что уже есть в synthetic archive. Это подтверждено сравнением аудиоспектрального отпечатка и длительности; similarity 0.9329–0.9583, разница длительности 48–64 ms. В эту пятёрку входит «Ты Не Такая» — предыдущая сверка её пропустила.
- 4 других файла Валентина Стрыкало — альтернативные/укороченные версии; не добавлять как отдельные песни.
- 3 результата 9mice: два имеют сходство 0.8913 и остаются одной группой на review; третий заметно отличается.
- 3 результата CUPSIZE — три разные версии/фрагмента, попарное сходство ниже 0.17; оставить на review.
- У SoundCloud-кандидатов нет подтверждённого Yandex Track ID. Новых importable записей: 0.

Файл: docs/music/CELIKOM-MUSIC-FINAL-SOUNDCLOUD-RECONCILED-15-20261202.csv.

## 5. YM Liberty — 15 проверенных аудиофайлов, 0 новых importable tracks

- 5 записей уже представлены в AUDIO_READY candidate pool.
- 2 имеют статус potential_existing; оставить на review.
- Из 8 строк со статусом new_candidate семь имеют preflight reason track_exists — ID уже присутствует в canonical preflight.
- Одна строка, CUPSIZE — «семнадцать ножевых» (ID 155807913), имеет file_too_large_or_invalid_size; в preflight заголовок указан как «17». Это конфликт метаданных/источника, не готовая запись для импорта.

Файл: docs/music/CELIKOM-MUSIC-FINAL-YMLIBERTY-RECONCILED-15-20261202.csv.

## 6. Дубликаты внутри AUDIO_READY

Восемь Yandex IDs имеют 17 MP3-кандидатов, то есть 9 дополнительных файлов сверх одного на ID.
- Для 57956215 («Сега - Винтовар») fingerprint подтвердил одну запись; оставлять один файл.
- Для 153910904 («Подворотня - мой дом») fingerprint подтвердил одну запись; оставлять один файл.
- Для 18079494 («Ебашь, Альбина») один файл — полный трек 168.44 s, второй — 62.302 s snippet. Snippet не считать полноценной версией.
- Ещё пять групп пока требуют fingerprint review; не удалять и не выбирать файл автоматически.

Файл: docs/music/CELIKOM-MUSIC-FINAL-READY-DUPLICATE-REVIEW-17-20261202.csv.

## 7. Ручная часть

- MANUAL_RECOVERY: 346 строк.
- Из 94 первоначально неопознанных записей восстановлены метаданные для 38 (37 HIGH + 1 MEDIUM).
- 56 остаются без artist/title: 49 community-report IDs без audio link и 7 audio-backed IDs, где нужно вручную установить метаданные.
- Отдельный список реального ручного поиска аудио содержит 50 строк: 49 community-report IDs плюс Серега Пират — TEAM SPIRIT.
- Отдельный список идентификации метаданных содержит 7 строк; повторно скачивать эти файлы не нужно.
- Orphan 108484223 — Элджей, «Нелегал»: artist/title есть, но storage metadata отсутствует; оставить в mapping review.

Файлы:
- docs/music/CELIKOM-MUSIC-FINAL-MANUAL-AUDIO-SEARCH-20261202.csv
- docs/music/CELIKOM-MUSIC-FINAL-MANUAL-METADATA-IDENTIFICATION-7-20261202.csv
- docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv

## 8. Что делать дальше

Работаем только с уже сохранёнными файлами и evidence. Новые provider/API/source searches и повторные скачивания запрещены.
1. Не запускать импорт: IMPORTABLE остаётся 0.
2. Использовать 35 SHA crosswalk mappings и сильный README candidate 97277430 только как кандидаты; не ставить VERIFIED без независимого подтверждения.
3. Держать 177 primary synthetic MP3 в отдельном списке до разрешения mapping реальных Yandex Track IDs.
4. Не смешивать 4 redundant encodes и 7 alternate/mismatch файлов с primary candidates.
5. Сохранить 50 ручных аудиопоисков и 7 задач идентификации метаданных отдельными списками.
6. Production DB, imports, approvals, requests, tombstones и exceptions ledger не менять.

Итог: аудиофайлы собраны и дедуплицированы на уровне имеющихся артефактов. Блокер теперь не поиск аудио, а подтверждение реальных Yandex Track IDs и финальный CELIKOM gate.

## 9. Дополнительная сверка 177 synthetic-кандидатов с каноническим архивом (read-only)

Сопоставлены 177 основных synthetic MP3-кандидатов с 2 227 несинтетическими строками canonical audio inventory. Нормализация метаданных: Unicode NFKC, регистр, `ё/е`, пунктуация и пробелы. Это проверка метаданных, не аудиоотпечатков и не подтверждение Yandex ID.

Результат:
- 165 записей — точного совпадения по метаданным в несинтетической части архива нет.
- 1 точное совпадение artist + title: Scally Milano — «Гнида», кандидат Yandex ID 97277430. Каноническая строка имеет статус `rejected / mp3_inspector_rejected_previous_preflight`; ID остаётся непроверенным.
- 1 точное совпадение названия с artist-token overlap: Автостопом по фазе сна — «Сонный паралич», кандидат ID 149446018. Каноническая строка имеет статус `rejected / mp3_inspector_rejected`; ID остаётся непроверенным.
- 10 совпадений только по названию с другими исполнителями — не считать дубликатами и не использовать для mapping.
- **0 точных artist/title совпадений** среди строк с причиной `track_exists` (1 999) и среди 63 строк `selected_and_admin_approved`.

Вывод: по этой metadata-сверке нет оснований исключать какой-либо из 177 primary MP3 как уже имеющийся approved/track_exists трек. Два ID-кандидата остаются только evidence для ручной проверки; ничего не промотировано и не удалено. `IMPORTABLE = 0`.

Полная построчная ведомость: `docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-CANONICAL-METADATA-CROSSCHECK-177-20261202.csv`.


## 10. Audio fingerprint reconciliation of saved MP3 artifacts (2026-12-02)

Completed read-only audio comparison using Chromaprint v1 and normalized mono 8 kHz waveform correlation. This compares saved audio binaries only; it does not verify Yandex Track IDs or the CELIKOM production catalogue.

- AUDIO_READY 17-row review: 4 groups now have confirmed same-recording pairs (Smack That partial group, Blue Eyes, Сега — Винтовар, Подворотня — мой дом); 3 groups remain unverified because their binaries are not in the retrieved artifact set (Анна Шой, Bounce, Soul (Remix)); «Ебашь, Альбина» has a 62.3-second file that does not match the full recording and is held as a nonmatching short-audio candidate.
- Synthetic alternate review: 4 redundant encodes confirmed across 3 source groups (Уле=Еле: two redundant 192 kbps encodes; Отравлен тобой: one; Скучно: one). The remaining 7 alternate/mismatch files stay in review; «Утиль» remains ambiguous.
- SoundCloud: all 5 same-recording links to synthetic are confirmed by both Chromaprint and waveform correlation. The 4 shortened Valentin Strykalo alternatives are not matching excerpts of the full synthetic recordings. The 9mice and CUPSIZE groups contain distinct audio candidates and are not auto-merged.
- No audio was deleted. Redundant copies remain archived but are excluded from duplicate ingestion. All alternate/mismatch candidates remain preserved.
- The large 101-pass artifact (15514322382; 692,693,470 bytes) exceeds the connector download limit (536,870,912 bytes), so the three corresponding AUDIO_READY duplicate groups cannot yet be fingerprinted from locally retrieved binaries.

Detailed audit: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-AUDIT-20261202.md`. Updated row-level registers: `CELIKOM-MUSIC-FINAL-READY-DUPLICATE-REVIEW-17-20261202.csv`, `CELIKOM-MUSIC-FINAL-SYNTHETIC-ALTERNATE-REVIEW-11-20261202.csv`, and `CELIKOM-MUSIC-FINAL-SOUNDCLOUD-RECONCILED-15-20261202.csv`.

`IMPORTABLE = 0`; no production DB writes, imports, approvals, requests, tombstones or exceptions-ledger changes.


## 11. Two final owner-facing outputs

The requested split is now explicit:
1. **Importable: 0 rows** — `docs/music/CELIKOM-MUSIC-FINAL-IMPORTABLE-0-20261202.csv`. No candidate currently passes live Yandex Track ID verification, independent artist/title verification and final CELIKOM duplicate gate.
2. **Manual action queue: 72 rows** — `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-ACTION-QUEUE-72-20261202.csv`.

The 72 manual actions consist of:
- 15 validated MP3 candidates awaiting live Yandex ID and artist/title verification;
- 50 records needing manual audio search/obtaining audio (49 community-report rows plus «Серега Пират — TEAM SPIRIT»);
- 7 existing audio files needing artist/title identification.

The 15 MP3s are validated audio, not importable records. All remain `MANUAL_RECOVERY`. The 50-row and 7-row detailed lists and full 346-row register remain available unchanged.


The central 346-row `CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv` now also carries the audio-fingerprint status, audit reference, summary and duplicate action for all 15 affected synthetic/SoundCloud source rows. Other rows remain unchanged.


## 12. Corrected owner-facing two-output package and completed duplicate review

The final output split is:
1. **106 preferred AUDIO_READY MP3 files / 106 Yandex Track ID candidates** — `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-106-20261202.csv`. Built from the original 115 audio rows after excluding 7 confirmed redundant encodes and holding 2 non-primary variants.
2. **346 manual-recovery records** — `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv`. This is the complete central register and includes the 177 synthetic audio/ID-mapping cases; the former 72-row action queue was only a subset.

The 17-file variant review is complete: 6 full same-recording duplicate pairs, 1 partial group (Smack That), and 1 full-track/nonmatching-short-audio group. All six MP3s previously thought unavailable for Anna Shoy, Bounce and Soul (Remix) were retrieved from artifact 15511502100. No pending audio retrieval remains in this review.

Seven redundant encodes and two hold variants are listed separately in `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-9-20261202.csv`; none were deleted. Full pairwise evidence: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-PAIRWISE-35-20261202.csv`.

The production-importable list remains 0 because the 106 AUDIO_READY candidates still require the appropriate live Yandex ID/artist/title and final CELIKOM gate. No production writes or imports were performed.


## 13. Saved-evidence ID mapping cross-check

A read-only cross-check was run against the 2,457-row canonical audio inventory. Thirty-five synthetic source IDs have exact artist/title and exact-SHA links to AUDIO_READY candidates. Their candidate Yandex IDs are now populated in the 346-row manual register with status `UNVERIFIED_EXACT_SHA_CROSSWALK`; these are useful leads, not live-verified IDs.

One collision was detected:
- AUDIO_READY candidate `108484183`: Валентин Стрыкало — Самый Лучший Друг.
- Canonical inventory entry for `108484183`: Элджей — Хорошо, 136803 ms; preflight result `rejected`, reason `track_exists`.
- Synthetic source ID `600000001000018` is an exact-SHA audio match to the AUDIO_READY file, but that does not make the candidate Yandex ID valid.

The `108484183` row has been removed from the primary ready list and held for manual ID mapping. Updated outputs: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-105-20261202.csv` (105 rows), `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-10-20261202.csv` (10 rows), `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv` (346 rows), collision register `docs/music/CELIKOM-MUSIC-FINAL-ID-MAPPING-COLLISIONS-1-20261202.csv`.

No production DB writes or imports were performed.


## 14. Saved CELIKOM read-only gate applied to AUDIO_READY

The existing 73-candidate validation snapshot from run `46677203560` was cross-referenced against the current ready list. No workflow was rerun and no new provider/source/API requests were made.

Seven candidates are excluded because the saved read-only checks found:
- 5 rows already in `tracks` with matching normalized artist/title and audio SHA;
- 1 row already in `tracks` and `track_requests` with matching artist/title;
- 1 row whose track ID and audio SHA already exist, although the artist/title conflict flag differs (held conservatively).

Two rows in the older validation snapshot were marked `no_source_audio_passed_validation`; the later 2026-12-02 dynamic scan now has decoded MP3s and SHA-256 for both. They remain in the ready list, but their CELIKOM audio-SHA check is still pending.

Of 24 ready candidates covered by the old validation snapshot:
- 15 have `CLEAR_ID_NAME_SHA256` and no CELIKOM conflicts; Yandex live ID/metadata remains unverified (HTTP 451).
- 7 are excluded as existing tracks/requests/audio.
- 2 have no ID/name conflict in the old snapshot, but the audio SHA check was not possible then and remains pending now.

The other 74 candidates were not in that saved 73-candidate read-only scan; after removing the seven blocked rows and one prior ID collision, 72 remain in the single-candidate/unverified state and 9 remain pending CELIKOM gate.

Current owner-facing outputs: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-98-20261202.csv` (98 rows), `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv` (346 rows), `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-17-20261202.csv` (17 rows). `IMPORTABLE = 0`; no production writes or imports.


## 15. Current CELIKOM DB-only read-only gate — 2026-12-02

An isolated DB-only workflow was added and run: `46869268396`. It did not repeat any Yandex, Hitmos, SoundCloud or other provider/source scans. The PHP scanner used only the pinned 98-candidate manifest, current database and read-only ledger snapshots; its source contains no provider/network requests.

Result:
- 98 candidates checked; 98 DB_CLEAR; 0 blocked.
- 0 candidate audio SHA matches in existing `audio_assets`.
- 0 duplicate SHA groups within the 98 candidate set.
- 0 ID/name conflicts in `tracks`, `track_requests`, tombstones, exceptions, batch history or remaining ledger.
- Current snapshot: 2,194 tracks, 56 requests, 8 tombstones, 2,197 audio assets, 2,165 exception entries, 536 batch IDs; remaining ledger IDs indexed: 0.
- No database writes, ledger writes, imports or approvals. External provider requests: 0.

Report JSON: `docs/music/CELIKOM-MUSIC-DB-ONLY-READONLY-REPORT-20261202.json`; short result: `docs/music/CELIKOM-MUSIC-DB-ONLY-READONLY-RESULT-20261202.md`; workflow run: [46869268396](https://github.com/manufact-test/nomusic/actions/runs/46869268396).

This is a CELIKOM duplicate/status clearance only. It does not validate live Yandex ID/artist/title. The strict production IMPORTABLE count remains 0.


## 11. Offline Yandex ID evidence audit — 2026-12-02

The saved verification artifact `46677203560` was reopened. Its 73 Yandex API attempts all returned HTTP 451; fallback HTTP 200 handlers/pages exposed only a generic Yandex Music page title and no artist/title metadata. The current 98-row ready list therefore remains 0/98 live ID verified and 0/98 live metadata verified (17 HTTP_451_API_BLOCKED; 81 NOT_VERIFIED).

A saved-evidence comparison of the 35 synthetic SHA crosswalks against the 98 ready candidates found 34 target IDs with matching artist/title and exact audio SHA. The remaining ID, `108484183`, is a canonical conflict: the canonical inventory maps it to «Элджей — Хорошо», not «Валентин Стрыкало — Самый Лучший Друг». The conflict is now explicitly marked in the crosswalk CSV; keep the audio evidence, reject the candidate ID.

Of the 15 best audio candidates, 13 have saved HitMoz artist/title corroboration with duration deltas of 35–463 ms; two have no usable HitMoz corroboration. This supports audio/metadata identity only and does not verify the Yandex IDs.

Full details: `docs/music/CELIKOM-MUSIC-YANDEX-ID-EVIDENCE-AUDIT-20261202.md`. `IMPORTABLE = 0`; no new source/provider requests or production writes were made.


## 12. Дополнительные 19 pinned audio candidates — 2026-12-02

Проверены 19 ранее собранных аудиокандидатов: 16 исходных MP3 и 3 Opus. Все 19 исходников прошли pinned Git blob SHA-1, размер и полный FFmpeg decode. Три Opus преобразованы в MP3 CBR 192 kbps; оригиналы сохранены, производные MP3 повторно декодированы и проверены по длительности и ID3.

Новый DB-only read-only workflow `46877692759` дал:
- 7 DB_CLEAR;
- 12 BLOCKED;
- 11 кандидатов имеют exact audio SHA, уже присутствующий в CELIKOM;
- 1 кандидат конфликтует с exceptions ledger;
- 0 дублей SHA внутри партии.

Семь DB_CLEAR добавлены в актуальный список `CELIKOM-MUSIC-FINAL-READY-AUDIO-105-DB-CLEAR-20261202.csv`. Вместе с прежними 98 получено 105 уникальных DB_CLEAR аудиокандидатов.

## 13. Сверка 38 metadata-recovery записей и ID mapping roles

В 38 metadata-recovery строках установлено:
- 19 pinned GitHub audio blobs прошли полный decode (16 MP3 + 3 Opus; три Opus получили MP3-производные);
- 2 HF MP3 валидны, но уже отмечены как potential_existing;
- 3 pinned GitHub файла являются HTML redirect, а не аудио;
- у 14 строк есть metadata/list.json, но аудиобайтов по pinned raw source нет.

В central manual recovery CSV исправлено `audio_source_exists` и добавлены аудио-validation поля.

Дополнительно размечены 53 Yandex ID-кандидата:
- 35 exact-SHA crosswalk candidates (34 совпадают с AUDIO_READY-98 по artist/title/SHA, один canonical conflict);
- 13 play_id stand-ins (11 подтверждены manifest, 2 не найдены в pinned manifest);
- 3 прямых manifest ID candidates;
- 2 README candidates, всё ещё заблокированных HTTP 451.

Live Yandex ID/metadata verification для текущих 105 кандидатов остаётся 0/105. **IMPORTABLE = 0.**


## 14. Offline ID cross-check of the current 105 ready candidates

Compared the 105 current IDs against already saved inventories:
- YMLiberty normalized inventory (1,508 rows): 0 exact ID overlaps.
- Pinned ymc-replacements manifest (130 rows): 1 exact ID + artist/title match — 146081953, Досвидошь — «Нркт». The ready CSV now records this pinned-source corroboration; live Yandex remains HTTP 451.
- Canonical audio inventory (2,457 rows): 0 exact ID overlaps; 34 artist/title matches. All 34 canonical rows use synthetic `600000001...` IDs, have blank `other_id`, and their Yandex URLs point to synthetic IDs. These corroborate audio/metadata identity only, not target Yandex Track IDs.

The 34 synthetic matches correspond to the existing exact-SHA crosswalk and remain `TARGET_ID_UNVERIFIED`. Current live verification remains 0/105; IMPORTABLE remains 0.

Details: `docs/music/CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md`.


## 15. 23 source-backed exact ID mappings in the current ready list

A pinned `Hazzz895/FckCensorData` README at commit `10187b7af56f311fe141a3c9b75483798bf0f589` contains 1,523 direct Yandex track URL rows. **22 of 105** ready candidates match the URL ID, artist and title exactly.

The pinned `ymc-replacements` manifest at `8935fe6e53a184371c51d7c148dd3ee262c6a061` adds one more exact ID/artist/title match: 146081953 — Досвидошь — «Нркт».

These 23 mappings are source-backed, but live Yandex verification remains 0/105. Do not mark the candidates live-verified or importable based on README/manifest alone.

YMLiberty normalized inventory had 0 ID overlaps. Canonical inventory had 0 exact ID overlaps and 34 artist/title matches to synthetic IDs only; those 34 do not confirm Yandex IDs.

Full list: `docs/music/CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md`.


## 16. Три дополнительных pinned Kotzillac README mappings

Pinned `kotzillac/FckCensorData` README at commit `7789d954c802727e98ae72f1c4929dec590e0d01` contains 20 direct Yandex track URLs. Three current ready candidates match ID, artist and title exactly:
- 144998587 — NEXTIME — «СВЕТЛАНА!»
- 145242788 — паранойя — ALASKA PUFFER 2
- 146150936 — NEXTIME — «АНТИСВЕТЛАНА»

Together with 22 exact mappings from the pinned Hazzz README and one from the ymc-replacements manifest, this brings source-backed exact ID mappings to **26/105**. Live Yandex verification remains 0/105; IMPORTABLE remains 0.

Pinned D134 README (343 links) had 0 exact ID overlap with the ready list.
Full details: `docs/music/CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md`.
