# CELIKOM Android A1 — NEXT CHAT

**Только** `manufact-test/nomusic`, ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Дата: 2026-11-29. **Windows/main/stable/OTA не менять.**

## BETA49 NAV69 — отрицательный звуковой тест Honor 50

На «Ау» через ~3 с треск, далее оригинал; seek не спас. TXT владельца: `CELIKOM-A1-Diagnostics-1795975065373.txt` (не публиковать). `PCM_DONE` BETA49 учитывал байты, изменённые **до** `AudioTrack.write`, а не принятые системой. Был принудительный обрыв на 3000 мс, без плавного перехода к оригиналу. Старый Exo `AUDIO_READ` не доказывает слышимый звук.

## BETA50 NAV70 — собрана, тест телефона ещё впереди

**Прямой подписанный APK (не ZIP, поверх BETA49):**

https://github.com/manufact-test/nomusic/releases/download/untagged-717712b6186b211829fb/CELIKOM-A1-RAMIL-AU-BETA50-HONOR50-20261129.apk

- Исходный commit: `1203263120fa119c5e991904b703c89b3c0ae382`; [JVM + native ARM13 CI #46294065191](https://github.com/manufact-test/nomusic/actions/runs/46294065191): **SUCCESS**, включая persistent owner signer и подписанный private APK. Размер **71 630 828 байт**, SHA256 `acea63d7bbe2c8d2f0152a7e81bda06c06997e67f52c5cc70f43fe06f6f2511b`.
- Отдельная renderer JVM CI #46293718766 **SUCCESS**. Контракты `NativePcmAlternateMixerTest` PASS: 0/partial/нечётные байты, 44.1/48 кГц, mono/stereo, границы, ошибка write, Stop/Next в ходе write.
- Вывод альтернативного PCM — на **существующем AudioTrack**, без второй сессии. 90-мс crossfade оригинал→альтернатива→оригинал; устранён 3-секундный жёсткий обрыв. Пока это **короткий (~4 с) тест альтернативной музыки**, а не подмена всей песни.
- Курсор продвигается только по **возвращённому количеству принятых байтов `AudioTrack.write`**, исходные буферы восстанавливаются, включая остаток частичной записи; генерации изолированы. На исключении PCM render — original fail-open.
- Только **подписанный разрешённый грант Рамиль «Ау»** и актуальный source generation; один pinned AudioTrack. При Stop/Next/flush/release подмена отменяется; прочие песни не затрагиваются. Авторизованный prefetch готовит MP3/PCM до начала; **если первый подходящий output write застал PCM неготовым, поздняя подмена запрещена**.
- Диагностический маркер `A1_TRACKID_BETA50_NAV70_PCM_COMMITTED_CROSSFADE_20261129`. В `AUDIO_OWNER_PCM_TRIAL`: `STAGE`, `ACCEPTED_BYTES`, `WRITE_ATTEMPTS`, `PARTIAL_WRITES`, `ZERO_WRITES`, `FAILED_WRITES`, `TRANSITION`, `FORMAT`, `START_POSITION=UNKNOWN`.

## Теперь тестирует владелец

1. Установить APK **поверх BETA49** (не удалять данные); включить CELIKOM.
2. Запустить **«Ау» с начала**. Слышен ли альтернативный фрагмент, есть ли треск/пауза на переходе, как продолжается оригинал? Затем проверить обычную песню — она должна остаться оригинальной.
3. Сразу экспортировать TXT и передать его вместе с реальным результатом прослушивания. **CI SUCCESS / PCM_DONE ≠ доказательство слышимой подмены.**
4. Если не работает, сопоставить `NOT_READY_AT_FIRST_WRITE` / `OUTPUT_SHAPE_UNSUPPORTED_AT_START`, `ACCEPTED_BYTES`, `PARTIAL_WRITES`, `TRANSITION` с фактическим звуком. Независимая точная позиция штатного плеера ещё не установлена (`START_POSITION=UNKNOWN`); возможный следующий этап — привязка PCM к позиции/seek. **Не возвращаться к Media3-стендам и не увеличивать лимит до целой песни до удачного короткого звукового теста.**

Контроль: BETA48 NAV68 дал слышимый 700-мс писк на «Ау» — доступность AudioTrack доказана, полнотрековая замена нет. BETA49 source `0694c9e9` ARM13 PASS, телефон FAIL. Не менять Windows/main/stable/OTA.
