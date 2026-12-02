# CELIKOM — offline Yandex ID cross-check for the 105 DB_CLEAR audio candidates

Дата: 2026-12-02  
Проверялись только уже сохранённые репозиторные файлы и pinned manifest. Новые provider searches, Yandex API requests и скачивания не выполнялись.

## 1. YMLiberty normalized inventory

- Inventory: 1,508 rows.
- Exact ID overlap with current 105 ready candidates: **0**.
- Дополнительных YMLiberty metadata mappings для этих 105 записей не найдено.

## 2. Pinned ymc-replacements manifest

- Manifest: 130 rows at commit `8935fe6e53a184371c51d7c148dd3ee262c6a061`.
- Exact ID overlap with current ready list: **1**.
- Match: **146081953 — Досвидошь — «Нркт»**. Manifest `id`, artist and title match the ready candidate exactly; README defines `id` as Yandex Music Track ID.

This is strong pinned-source corroboration, but not live Yandex verification. The current candidate still has `yandex_live_check_status=HTTP_451_API_BLOCKED`; it remains non-importable. The row is annotated in `CELIKOM-MUSIC-FINAL-READY-AUDIO-105-DB-CLEAR-20261202.csv`.

The three other manifest ID candidates (155659048, 42498657, 71139099) remain in the manual recovery registry; they are not part of the 105 ready list.

## 3. Canonical audio inventory

The two split canonical inventory files contain 2,457 rows.

- Exact `track_id` overlap with current ready list: **0**.
- Exact artist/title matches: **34**.
- All 34 canonical matches use synthetic IDs in the `600000001...` range, have blank `other_id`, and their `yandex_url` points to the synthetic ID. Their preflight reason is `unlisted_audio_file_in_source_tree`, not a confirmed real Yandex mapping.
- All 34 have corresponding exact-SHA audio crosswalks to ready candidates.

Conclusion: the 34 matches corroborate audio/artist/title identity only. They do **not** confirm the target Yandex Track IDs. Preserve the existing `STRONG_AUDIO_IDENTITY_ONLY_TARGET_ID_UNVERIFIED` status.

## 4. Similar filenames are historical snapshots, not interchangeable lists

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
- Exact pinned-manifest ready-list match: 1.
- YMLiberty exact ID overlap: 0.
- Canonical exact ID overlap: 0.
- Canonical artist/title-only synthetic matches: 34.
- Live Yandex ID/metadata verified: 0/105.
- IMPORTABLE: **0**.
