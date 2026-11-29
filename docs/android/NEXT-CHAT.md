# CELIKOM Android A1 — NEXT CHAT

Репозиторий: `manufact-test/nomusic`. Только ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Дата: 2026-11-29. **Windows/main/stable/OTA не трогать.**

## Главное: BETA49 NAV69 — отрицательный звуковой тест Honor 50

Владелец: на «Ау» приблизительно через 3 секунды слышен треск, затем играет оригинал; подтвердить, звучала ли альтернативная песня вначале, он не смог. Перемотка не устраняет проблему. **Полноценная подмена НЕ работает.** TXT владельца: `CELIKOM-A1-Diagnostics-1795975065373.txt` (в репозиторий не загружать).

- В TXT активный маркер `A1_TRACKID_BETA49_NAV69_OWNER_ALTERNATE_MP3_PCM_TRIAL_20261129` / `NAV_V49_OWNER_ALTERNATE_MP3_PCM_TRIAL`. Старый BETA48 marker встречается лишь в ранее сохранённом/усечённом локальном журнале: это НЕ доказательство отката.
- `AUDIO_OWNER_PCM_TRIAL: STAGE=PCM_DONE, OUTPUT_WRITES=MANY, OUTPUT_FRAMES=MANY, COMPLETED=TRUE`. Значит, подписанный alternate MP3 был декодирован и PCM заменил байты в аргументах штатного `AudioTrack.write` в рамках лимита. **Это не подтверждает, сколько байтов принял платформенный write и какие сэмплы реально прозвучали**: текущие счётчики обновляются ДО `chain.proceed()`, return value не учитывается.
- Грант/Exo: `GRANT_ADMITTED`, `DECISION_ALTERNATE`, `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ=MANY`; одновременно `ARM_ADMISSION_PERIOD_EXACT_CURRENT=NONE`, `OTHER_SOURCE_OTHER=MANY`, `AUDIO_STAGE_B_STATUS=CELIKOM_REPLACEMENT/NOT_CONNECTED`. Старый source/renderer путь по-прежнему не доказан как слышимая подмена. `DROPPED_EVENTS=0` только у сохранённого ordered trace; лог `LOG_TRIMMED`.
- **Подтверждённые конструктивные проблемы BETA49:** `NativePcmAlternateMixer.MAX_CLIP_MS=3000` принудительно обрывает альтернативу и возвращает оригинал; 18-мс fade идёт к нулю альтернативы, **нет согласованного перехода к исходному PCM**, в одном write может остаться хвост оригинальных байтов — вероятный источник щелчка/треска, но точная причина пока не доказана. `emitted` считает кадры, *предложенные* платформе, без проверки реально принятых байтов/partial writes. `NativePcmAlternateDecoder.approved()` скачивает+декодирует асинхронно и начинает подмену лишь когда ready, а не с исходной позиции трека/seek. Поэтому первые ~3 секунды прослушивания не обязательно являются альтернативой.

## Следующая работа: исправлять PCM-вывод, а не транспорт и перемотку

1. **BETA50 — сначала код, потом APK.** В `NativePcmAlternateMixer.java`, `NativePcmAlternateDecoder.java`, hooks `ExitCallsiteWitness.java` устранить разрыв: безопасный переход исходный↔альтернатива (выравнивание кадров, crossfade на обеих границах; не оставлять несогласованный оригинальный хвост в одном буфере). Нельзя просто поднять `MAX_CLIP_MS` с 3000 до длительности всей песни.
2. Исправить write accounting: фактический результат `chain.proceed()` / partial writes / nonblocking / ошибки, непрерывная позиция источника, короткие записи и повторная отправка того же ByteBuffer. Не делать лишнего I/O/декодирования на realtime audio thread, не изменять поток других треков, проверять выбранный AudioTrack и grant generation, Stop/Next отменяют разрешение.
3. Управлять стартом: подготавливать PCM заранее; если ещё не готов или выбранный трек/позиция не подтверждены — оставлять исходный звук, не запускать альтернативу внезапно в середине песни. Для seek и полной длительности потребуется явная синхронизация с позицией штатного плеера, не догадки по времени скачивания.
4. Добавить **короткую, но однозначную** диагностику: READY/START/FINISH относительно grant generation, sample rate/channels, PCM copied frames, `AudioTrack.write` реально accepted bytes/partial/failure, transition reason, start position or UNKNOWN; без URL, токенов, аккаунтов или звуковых данных. При сравнении «нет музыки» не принимать PCM_DONE за подтверждение звучания.
5. JVM-регрессии на границы/partial write/0 write/44.1↔48k/stereo/Stop/Next/seek/not-ready; затем весь Android CI+подписанный приватный APK для Honor 50. Владелец проверяет **есть ли слышимый альтернативный фрагмент, треск, продолжается ли оригинал** и присылает TXT. Только после нормального короткого фрагмента переходить к непрерывному треку, без второй звуковой сессии.

## Проверенные версии и артефакты

- **BETA48 NAV68:** владелец услышал 700-мс 1000 Гц писк только на «Ау», не на «Моей волне» и другой песне. Это подтверждает доступ к *реальному* `AudioTrack` для ограниченного теста, но не полноценную подмену.
- **BETA49 NAV69:** подписанный APK [скачать напрямую](https://github.com/manufact-test/nomusic/releases/download/untagged-4ac7a3c7f34fc86f84c3/CELIKOM-A1-RAMIL-AU-BETA49-HONOR50-20261129.apk), SHA256 `68a826ec2a2db0cdcabcf54c70f085fd4271b968e57144e397015d34f6498b1b`, source `0694c9e9cd934884d96eab9c019208b1ab57711c`, [owner ARM13 CI #46289690873](https://github.com/manufact-test/nomusic/actions/runs/46289690873) SUCCESS; **телефон: FAIL (треск, оригинал)**. Не распространять как работающую подмену.
- **BETA47 NAV67:** аналогичный Exo route читал альтернативу 30 771 раз, но активный renderer не подтверждён (`LIVE_PERIOD_EXACT=NONE`). Диагностика `CELIKOM-A1-Diagnostics-1795967417570.txt`; [CI #46279222558](https://github.com/manufact-test/nomusic/actions/runs/46279222558). Не возвращаться к гипотезе «пустой MediaItem ID» и не повторять старые Media3-стенды; они уже доказывали, что queued read != selected PCM.
- Подробная история BETA40–49 и старый handoff доступны в Git истории этого файла (до текущего сжатия, blob `93e0d8dd0ff682f4e1a27237abb659ced2b92567`). Базовые тестовые источники: `android/media3-signal-lab`, `docs/android/tools/diagnostic_quality.py`, `docs/android/tools/OperationTrace.java`.

## Параллельные незакрытые задачи (низкий приоритет)

- **Android CI ускорение:** прежние измерения owner export ~12 мин; оптимизация повторов/Gradle cache без ослабления JVM/ARM/подписей/грантов и без хранения приватных APK/ключей. Windows PR #116/#117 уже merged — повторно туда не лезть.
- **Качество диагностики:** отдельные `diagnostic_quality.py` и `OperationTrace.java`/тесты готовы (host CI #46273085705, #46281439944), но core в runtime не интегрирован. Минимальный приоритет сейчас — точная схема **AudioTrack write outcome**, а не большой новый логгер.
