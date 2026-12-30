# CELIKOM — сверка аудиодубликатов по сохранённым MP3

Дата: 2026-12-02  
Репозиторий: `manufact-test/nomusic`, ветка `main`

## Область и метод

Проверялись только MP3 из уже сохранённых GitHub Actions artifacts. Новые музыкальные источники, повторные provider/API scans и скачивания с музыкальных сайтов не запускались.

Для сравнения использованы:
- Chromaprint v1: Hamming similarity с поиском сдвига до ±15 секунд и минимум 60 секунд перекрытия;
- нормированная корреляция декодированного моно PCM на 8 kHz с поиском лучшего положения короткого файла внутри длинного.

Это доказывает/опровергает сходство аудиозаписей, но **не подтверждает Yandex Track ID и не заменяет финальную проверку CELIKOM**.

## AUDIO_READY: 17 файлов / 8 Yandex ID

| Группа | Результат | Решение |
|---|---|---|
| Smack That (22436) | 15145352 ↔ 7404559: Chromaprint 0.95067, waveform 0.97261. 11795650 с ними не совпадает по waveform | Оставить 15145352; 7404559 — redundant encode; 11795650 — отдельный alternate hold |
| Blue Eyes (151055441) | 0.99736 / 0.99989 | Оставить 11876484 (320 kbps); 11286348 — redundant |
| Сега — Винтовар (57956215) | 0.99821 / 0.99985 | Оставить 10674195; 12653023 — redundant |
| Подворотня — мой дом (153910904) | 0.97085 / 0.97012 | Оставить 10674185; 12653092 — redundant |
| Ебашь, Альбина (18079494) | Полная запись и 62-секундный файл: 0.54532 / -0.02207 | Короткий файл не является совпадающим фрагментом полной записи; оставить только полный трек как full-track candidate |
| Анна Шой (106555086) | Нет локально доступных бинарников | Не проверено; оба файла удерживаются |
| Bounce (34110860) | Нет локально доступных бинарников | Не проверено; оба файла удерживаются |
| Soul (Remix) (53839015) | Нет локально доступных бинарников | Не проверено; оба файла удерживаются |

По трём непроверенным группам исходный Actions artifact 15514322382 имеет размер 692,693,470 bytes, выше лимита загрузки коннектора 536,870,912 bytes. Это ограничение получения архива; сам artifact ранее числился действующим. Ни один файл не удалялся.

Итого: 4 группы имеют подтверждённые same-recording пары (Smack That — частично; Blue Eyes; Сега; Подворотня), 3 группы ждут бинарники, 1 группа содержит короткий не совпадающий аудиофайл.

## Synthetic alternate review: 11 файлов

Подтверждены 4 redundant encodes:
- Уле=Еле: оба 192 kbps encode совпадают друг с другом (Chromaprint 1.000 / waveform 1.000) и с выбранным 320 kbps master (0.97032 / 0.98412).
- Отравлен тобой: два файла совпадают (1.000 / 1.000).
- Скучно: 192 kbps encode совпадает с 320 kbps master (0.99544 / 0.99925).

Остальные альтернативы оставлены в review:
- Час пик, Диссоциальное расстройство, Панацея, Порно, Собачий вальс и «Я впадаю в кому 2» — аудио отличается от выбранного кандидата.
- Утиль — возможная родственная версия, но совпадение не доказано (Chromaprint 0.78592; waveform 0.52471).

Никакие alternate файлы не удалялись.

## SoundCloud: все 15 сохранённых MP3

Пять SoundCloud-файлов подтверждены как те же записи, что и synthetic:
- Ты Не Такая — 0.94122 / 0.95144
- Лишь однажды — 0.94311 / 0.92773
- Всё решено — 0.94098 / 0.92121
- Рустем — 0.94647 / 0.92450
- Песня для девочек — 0.94907 / 0.90371

Эти пять SoundCloud MP3 не добавлять второй раз.

Четыре короткие/альтернативные версии Валентина Стрыкало имеют waveform correlation около нуля с соответствующими полными synthetic-файлами: это не совпадающие фрагменты исходной записи. Оставить отдельными alternate/mismatch holds.

Три 9mice-кандидата и три CUPSIZE-кандидата также не являются одной и той же аудиозаписью: pairwise waveform correlation близка к нулю. Сохранять отдельными review candidates, не объединять автоматически.

## Сводный результат

- Synthetic redundant encodes: 4 подтверждены, оставлены как redundant (не удалены).
- SoundCloud: 5 повторов synthetic подтверждены; 10 остальных файлов сохранены для review.
- AUDIO_READY duplicate review: 4 группы с подтверждёнными same-recording парами; 3 группы без доступных локальных бинарников; 1 группа с не совпадающим коротким аудио.
- **IMPORTABLE = 0.** Все реальные Yandex ID mapping и финальный CELIKOM gate остаются неподтверждёнными.
- Production DB, imports, approvals, requests, tombstones и exceptions ledger не затрагивались.

## Использованные сохранённые artifacts

- Synthetic audio: 15518942867, 15519846033, 15518658268, 15520195760, 15518848165, 15518538432, 15520435561, 15520020981.
- AUDIO_READY audio: 15516987080, 15517306800, 15516101349.
- SoundCloud: 15538408016, 15538534933.
- Hitmos FkCensor pass 1/2: 15532927867, 15531723662.

Полная строковая ведомость сравнений сохранена локально как `CELIKOM-MUSIC-AUDIO-FINGERPRINT-AUDIT-20261202.csv`; ключевые результаты внесены в существующие CSV выше.


## 2026-12-02 — all AUDIO_READY variant groups now resolved

The six MP3s for «Анна Шой», «Bounce» and «Soul (Remix)» were recovered from the corrected nine-target Hitmos run artifact `15511502100` (69,940,352 bytes), not from the oversized 101-pass artifact. The earlier note that these six binaries were unavailable was superseded.

- «Анна Шой» (106555086): 12034566 and 12039669 are the same recording (Chromaprint 1.00000; waveform 1.00000). Keep 12039669 as a same-bitrate/same-duration file-size tie-break only.
- «Bounce» (34110860): 9966022 and 9881987 are the same recording (0.95363; waveform 0.96819). Keep 9881987 (320 kbps) over 9966022 (192 kbps).
- «Soul (Remix)» (53839015): 11608713 and 11121383 are the same recording (1.00000; waveform 1.00000). Keep 11608713 as a same-bitrate/same-duration file-size tie-break only.

All 17 files in the AUDIO_READY duplicate review are now locally retrieved and fingerprinted. Final group state:
- 6 fully confirmed same-recording pairs: Anna Shoy, Bounce, Soul (Remix), Blue Eyes, Сега — Винтовар, Подворотня — мой дом.
- 1 partial group: Smack That has one redundant copy and one distinct alternate.
- 1 full-track/short-audio group: «Ебашь, Альбина» full track is retained; the 62.33-second file is a nonmatching hold.
- 7 redundant same-recording files excluded from the primary ready list; 2 distinct/nonmatching variants held.
- No pending audio retrieval remains in this 17-file review.

The corrected pairwise register contains 35 comparisons: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-PAIRWISE-35-20261202.csv`.
The 115-row AUDIO_READY catalogue now marks each reviewed row; the preferred primary list has 106 rows: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-106-20261202.csv`. The nine redundant/held files are preserved separately: `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-9-20261202.csv`.

This resolves the prior three-group retrieval blocker. It does not verify live Yandex IDs or the production CELIKOM gate.
