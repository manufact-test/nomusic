# CELIKOM — аудит аудио в 38 metadata-recovery записях

Дата: 2026-12-02  
Область: только уже собранные файлы, pinned GitHub blobs, сохранённый YMLiberty inventory и ранее созданные аудио-отчёты. Новые музыкальные источники не искались.

## Фактическое распределение

| Категория | Количество | Решение |
|---|---:|---|
| Pinned GitHub audio blobs, прошли full decode | 19 | Сохранить |
| Из них исходные MP3 | 16 | MP3 подтверждены |
| Из них исходные Opus | 3 | Созданы MP3-производные, Opus сохранены |
| Hugging Face MP3, уже отмеченные potential_existing | 2 | Не добавлять повторно |
| HTML redirect вместо аудио | 3 | Не считать аудио |
| Pinned raw source отсутствует, есть только metadata/list.json | 14 | Оставить в ручном восстановлении |
| **Всего** | **38** | |

### 19 pinned GitHub аудиофайлов

Validation workflow: [46878229596](https://github.com/manufact-test/nomusic/actions/runs/46878229596), artifact `15601342145`.

Для всех 19:
- совпали ожидаемый размер и Git blob SHA-1 pinned source;
- рассчитан SHA-256;
- FFprobe определил аудиопоток;
- полный FFmpeg decode завершился успешно.

Результат: **16 исходных MP3 + 3 исходных Opus**. Четыре MP3 из предыдущего ID3 recovery также прошли полный decode в этом запуске.

### Три Opus преобразованы в MP3

Conversion workflow: [46877052849](https://github.com/manufact-test/nomusic/actions/runs/46877052849), artifact `15601281056`.

Использован MP3 CBR 192 kbps. Оригинальные Opus-файлы не изменялись и не удалялись.

| ID | Трек | MP3 duration | MP3 bitrate | MP3 SHA-256 |
|---:|---|---:|---:|---|
| 144998587 | NEXTIME — СВЕТЛАНА! | 96.084 s | 192 kbps | `9cb0ccb2e7548cc2f84ac320e7025283d0ab685f98c79c0e11b30a6c0eddabdf` |
| 145242788 | паранойя — ALASKA PUFFER 2 | 108.906 s | 192 kbps | `1b4f64aaaac30d74416385bfea2a58e91093326be88f4c5f8805b23d3a6e1299` |
| 146150936 | NEXTIME — АНТИСВЕТЛАНА | 98.065 s | 192 kbps | `d2889abf7497166542bfb6f6caf4ab9aadf2f8be4fd4728fa201cbf453f14811` |

Все три производных MP3 повторно декодированы, их ID3 artist/title проверены. Отклонение длительности от оригинального Opus составило 15–17 ms.

### Два YMLiberty HF MP3

- 27317249
- 113714170

Оба файла прошли сохранённую HF audio validation, но каталог помечает их как `potential_existing` в группе уже присутствующих в CELIKOM треков. Не добавлять как новые записи без отдельного подтверждения, что существующая запись отсутствует.

### 17 записей без аудиобайтов

**HTML redirect only (3):** 77381045, 107972749, 149311878. Pinned GitHub paths содержат HTML-страницы, а не аудио.

**Metadata/list.json only, raw audio отсутствует (14):** 81537226, 109708192, 112996869, 112996870, 112996871, 112996873, 112996874, 112996876, 112996880, 112996884, 131210884, 134223797, 134265216, 134997166.

Эти 17 строк исправлены в центральном manual recovery CSV: `audio_source_exists=NO`, требуется ручное восстановление аудио. HTML и metadata не считаются MP3.

## Связь с DB gate

Из 19 pinned GitHub кандидатов 7 прошли текущий DB-only gate, 12 заблокированы: 11 SHA уже есть в CELIKOM, один конфликтует с exceptions ledger. Подробности: `CELIKOM-MUSIC-DB-ONLY-READONLY-EXTRA19-RESULT-20261202.md`.

Production DB не изменялась. Импортов и approvals не было.
