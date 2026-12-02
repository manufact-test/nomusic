# CELIKOM — аудит ролей Yandex ID-кандидатов

Дата: 2026-12-02  
Источник: только сохранённые crosswalk, manifest, README и текущий manual recovery CSV.

В центральном реестре размечено **53 значения-кандидата**. Они не равнозначны подтверждённым Yandex Track ID.

## 1. Exact SHA-256 audio crosswalk — 35

- 38 file-level SHA matches дают 35 уникальных source IDs и 35 candidate IDs.
- 34 candidate ID присутствуют в AUDIO_READY-98 с совпадающими artist/title и exact audio SHA.
- Один конфликт: `108484183`. Canonical inventory связывает его с «Элджей — Хорошо», а synthetic audio относится к «Валентин Стрыкало — Самый Лучший Друг». ID заблокирован; audio evidence сохранён.
- Остальные 34 остаются exact-SHA crosswalk candidates, но не live-verified Yandex IDs.

## 2. play_id stand-ins — 13

Pinned README репозитория `Sup4ik-cmd/ymc-replacements` определяет `play_id` как stand-in ID для треков, удалённых из каталога.

- 11 из 13 значений подтверждаются полем `play_id` в pinned manifest.
- 2 source IDs отсутствуют в manifest; их play_id остаются неподтверждёнными stand-ins.

**Ни одно из этих 13 значений нельзя автоматически использовать как оригинальный target Yandex Track ID.** Они сохранены как playback stand-ins, а не как доказательство целевого ID.

## 3. Прямые manifest ID — 3

- 155659048
- 42498657
- 71139099

Pinned README определяет поле `id` manifest как Yandex Music track ID. Manifest содержит ID и соответствующие artist/title. Это source-backed mapping, но live Yandex metadata всё ещё не проверена.

## 4. FkCensorData README candidates — 2

- 97277430 — Scally Milano — «Гнида»: точное совпадение исполнителя и названия в README.
- 149446018 — Автостопом по фазе сна — «Сонный паралич»: совпадает название и есть artist-token overlap.

Для обоих кандидатов Yandex API вернул HTTP 451; verified artist/title fields пустые. Первый остаётся сильным кандидатом, второй — средним. Ни один не подтверждён.

## Итог

| Роль | Количество |
|---|---:|
| Exact SHA crosswalk candidates | 35 |
| play_id stand-ins | 13 |
| Pinned manifest ID candidates | 3 |
| FkCensorData README candidates | 2 |
| **Всего размечено** | **53** |
| Live Yandex ID/metadata verified | **0** |

Роли и evidence внесены в `CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv`. Значения сохранены; stand-ins и конфликтующий ID не удалялись.


## Отдельно: 7 source-track ID mappings

Семь DB_CLEAR записей в ready list используют собственный `source_track_id` как source-backed ID mapping. Они отмечены в manual recovery отдельным полем `source_track_id_mapping_status` и **не входят** в число 53 незакрытых target-ID candidates выше. Live Yandex verification для них также остаётся pending.


## Дополнительный offline cross-check текущего ready list

Из 105 ready IDs:
- YMLiberty normalized inventory (1,508 rows): 0 ID overlaps.
- Pinned ymc-replacements manifest (130 rows): один точный ID/artist/title match — 146081953, Досвидошь — «Нркт». Эта запись помечена в ready CSV как pinned-manifest corroboration, live verification pending.
- Canonical inventory (2,457 rows): 0 exact ID overlaps, 34 artist/title matches. Все 34 canonical rows используют synthetic `600000001...` IDs, имеют пустой `other_id`, а их `yandex_url` ведёт на synthetic ID. Поэтому они подтверждают аудио/метаданные, но не Yandex Track ID.


## Source-backed ID mappings in the current 105-row ready list

This is separate from the 53 unresolved manual-recovery candidate roles above:
- 22 ready IDs match exact ID + artist + title in the pinned `Hazzz895/FckCensorData` README (1,523 direct Yandex track URL rows).
- One additional ready ID, 146081953 — Досвидошь — «Нркт», matches the pinned `ymc-replacements` manifest exactly.
- Total **23/105** source-backed mappings. They remain live-unverified; do not mark as API-verified or importable.

The full 22-row table and the other inventory cross-checks are in `CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md`.


## Additional source-backed mappings for the current ready list

The pinned Kotzillac README adds three exact ID/artist/title mappings for the Opus-derived ready tracks:
- 144998587 — NEXTIME — «СВЕТЛАНА!»
- 145242788 — паранойя — ALASKA PUFFER 2
- 146150936 — NEXTIME — «АНТИСВЕТЛАНА»

Combined with 22 exact mappings from the pinned Hazzz README and one from the ymc-replacements manifest, total source-backed exact mappings are **26/105**. These remain live-unverified.
