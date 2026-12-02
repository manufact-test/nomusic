# CELIKOM — offline Yandex ID cross-check for the 105 DB_CLEAR audio candidates

Дата: 2026-12-02  
Проверялись только уже сохранённые репозиторные файлы и pinned manifests. Новые provider searches, Yandex API requests и скачивания не выполнялись.

## 1. YMLiberty normalized inventory

- Inventory: 1,508 rows.
- Exact ID overlap with current 105 ready candidates: **0**.
- Дополнительных YMLiberty metadata mappings для этих 105 записей не найдено.

## 2. Pinned FkCensorData README — 22 exact ID/artist/title matches

Source: `Hazzz895/FckCensorData@10187b7af56f311fe141a3c9b75483798bf0f589/README.md`.  
В README извлечено 1,523 строк с прямыми ссылками на Yandex track pages и artist pages.

**22 из 105** ready candidates совпали одновременно по:
- Yandex Track ID в прямой ссылке README;
- исполнителю;
- названию.

| Yandex ID | Исполнитель | Название |
|---:|---|---|
| 22436 | Akon, Eminem | Smack That |
| 139871647 | CUPSIZE, yasssenev | Я ещё жив |
| 142464338 | CUPSIZE | лиза, настя |
| 142977153 | тёмный принц | natura |
| 150770314 | тёмный принц, казу | покой |
| 150838963 | zavet | 3 минуты после |
| 150838965 | zavet | Бал |
| 150838966 | zavet | Бедная лошадь |
| 150838967 | zavet | Изящно |
| 150838969 | zavet | Коренные зубы |
| 150838970 | zavet | Не смотри в окно |
| 150838971 | zavet | Озон |
| 150838976 | zavet | Ямка |
| 151055383 | zavet | Bandit |
| 151055386 | zavet | В баре трибунал |
| 151055388 | zavet | Вечный кайф |
| 151055418 | zavet | Красная чешуя |
| 151055422 | zavet | Брат, криминал |
| 151055432 | zavet | НКВД |
| 151055438 | zavet | Return Me to the Pale Green Walls |
| 151055441 | zavet | Blue Eyes |
| 151055445 | zavet | Спокойно |

Эти 22 записи получили `EXACT_PINNED_FKCENSOR_README_ID_ARTIST_TITLE_MATCH_LIVE_UNVERIFIED` в ready CSV. Это сильное source-backed подтверждение mapping, но не live API verification. У всех сохранён исходный live status (HTTP 451 или NOT_VERIFIED); он не переписывался.

## 3. Pinned ymc-replacements manifest — ещё 1 exact match

- Manifest: 130 rows at commit `8935fe6e53a184371c51d7c148dd3ee262c6a061`.
- Exact ID overlap with current ready list: **1**.
- Match: **146081953 — Досвидошь — «Нркт»**. Manifest `id`, artist and title match the ready candidate exactly; README defines `id` as Yandex Music Track ID.

Эта запись отмечена в ready CSV как pinned-manifest corroboration. Live Yandex verification остаётся pending.

## 4. Canonical audio inventory

The two split canonical inventory files contain 2,457 rows.

- Exact `track_id` overlap with current ready list: **0**.
- Exact artist/title matches: **34**.
- All 34 canonical matches use synthetic IDs in the `600000001...` range, have blank `other_id`, and their `yandex_url` points to the synthetic ID. Their preflight reason is `unlisted_audio_file_in_source_tree`, not a confirmed real Yandex mapping.
- All 34 have corresponding exact-SHA audio crosswalks to ready candidates.

Conclusion: the 34 matches corroborate audio/artist/title identity only. They do **not** confirm the target Yandex Track IDs. Preserve the existing `STRONG_AUDIO_IDENTITY_ONLY_TARGET_ID_UNVERIFIED` status.

## 5. Similar filenames are historical snapshots, not interchangeable lists

| File | Meaning |
|---|---|
| `FINAL-READY-AUDIO-98` | Previous 98-row ready snapshot |
| `FINAL-READY-AUDIO-101` | 98 + 3 Opus-to-MP3 derivatives; all DB_CLEAR |
| `FINAL-READY-AUDIO-105` | Earlier dynamic-scan snapshot; 7 rows are not in the current DB_CLEAR list |
| `FINAL-READY-AUDIO-106` | Earlier pending snapshot; 8 additional rows not in the current DB_CLEAR list, including conflict ID 108484183 |
| `FINAL-READY-AUDIO-105-DB-CLEAR` | **Current canonical list:** 98 + 3 Opus derivatives + 4 fully decoded ID3 MP3s |

Do not substitute the historical 101/105/106 lists for the current 105-DB-CLEAR list.

## Итог

- Current ready list: 105 DB_CLEAR.
- Pinned FkCensorData README exact ID/artist/title matches: **22**.
- Pinned ymc-replacements manifest exact ID/artist/title matches: **1**.
- **23/105 source-backed exact ID mappings** across the two pinned sources.
- YMLiberty exact ID overlap: 0.
- Canonical exact ID overlap: 0.
- Canonical artist/title-only synthetic matches: 34 (not ID confirmation).
- Live Yandex ID/metadata verified: 0/105.
- IMPORTABLE: **0**.
