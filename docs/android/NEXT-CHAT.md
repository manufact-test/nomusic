# CELIKOM Android A1 — NEXT CHAT

**Только** `manufact-test/nomusic`, ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. **Windows/main/stable/OTA не менять.**

## BETA50 NAV70 — Honor 50: FAIL

Владелец слышит оригинал с начала, без прежнего треска; альтернативы не слышно. TXT: `CELIKOM-A1-Diagnostics-1795977530418.txt` (не коммитить).

- Активный BETA50 marker подтверждён; BETA49 в сохранённой истории не означает откат.
- Подписанный грант получен, прежний Exo read не доказывает выбранный renderer: `GRANT_ADMITTED=FEW`, `AUDIO_READ=MANY`, `LIVE_PERIOD_EXACT=NONE`, `ARM_ADMISSION_PERIOD_EXACT_CURRENT=NONE`, `CELIKOM_REPLACEMENT=NOT_CONNECTED`.
- PCM: `STAGE=OTHER_SINK_BLOCKED`, `ACCEPTED_BYTES=197696`, `WRITE_ATTEMPTS=141`, `PARTIAL_WRITES=21`, `ZERO_WRITES=72`, `FAILED_WRITES=0`, `FORMAT=44100HZ_2CH_TO_44100HZ_2CH`, `TRANSITION=REVOKED`, `COMPLETED=TRUE`, `START_POSITION=UNKNOWN`. 197696 bytes / 4 = 49424 stereo frames (~1.12 s accepted, NOT necessarily audible or wholly alternate). `COMPLETED=TRUE` also follows revoke, not successful clip.
- Source review: `NativePcmAlternateDecoder.prepare` pins FIRST eligible sink, not independently proven active output. `sinkInvalidated` on flush/stop/release revokes mixer, clears selectedSink and sets missedOpening, but leaves started and decoderGeneration; subsequent eligible write can overwrite stage with OTHER_SINK_BLOCKED. This is consistent with the final snapshot; exact triggering lifecycle method and whether accepted frames were played or discarded are **not proved**. Full owner revoke and async race must also be considered; export not atomic. Do not equate first sink or grant generation with actual selected audible output.

## BETA51 NAV71 — реализация и CI

- Первый предзаполненный AudioTrack больше не выбирается автоматически. `SinkGate` требует наблюдаемый `play()` в текущем одобренном поколении, реальное продвижение playback head и непротиворечивое количество принятых исходных кадров. Неоднозначные/неподтверждённые или поздние (>2 с исходных принятых кадров) открытия пропускаются. Не следует считать этот clock доказательством точной позиции песни.
- Сохранены BETA50 partial/zero/negative writes, восстановление исходного буфера, fade 90 мс, подписанный Au-only grant. Offset фрагмента берётся из наблюдаемого начального счётчика выбранного sink; `START_POSITION=UNKNOWN` остаётся честным ограничением. После выбора сброс/конкурирующий play/положительная оригинальная запись без смешивания прекращают эксперимент; перенос на другой sink без доказанной позиции запрещён. До выбора сброс предзаполненного sink не блокирует свежий наблюдаемый sink.
- Сохранены отдельно `SINK_TERMINAL`, `SINK_LAST`, `SINK_LIFECYCLE`, `SINK_SELECTED`, `SINK_COUNT`, `SINK_START_FRAME`, `SINK_HEAD_ADVANCE`, `CLIP_WINDOW_HEAD_FRAMES`, `CLIP_FINISHED`; локальные порядковые IDs без аудио/URL/токенов. Дублированное одобрение того же гранта не сбрасывает курсор. JVM тестирует discarded prebuffer, конкурирующие sinks, head/accepted, flush/Next, sticky terminal, offset crossfade, положительный unmixed gap.
- Финальный исходный коммит `7a07e29998fd306683c4ba3317533a8c84ad6b8b`. [Full CI/export #46297633660](https://github.com/manufact-test/nomusic/actions/runs/46297633660). Предыдущий BETA51 export #46297405719 superseded: использовать только артефакт финального gap-safe коммита, не старый с тем же именем. Renderer JVM #46297629028. Финальный ARM13 + JVM и отдельный Renderer JVM — SUCCESS. Подписанный [APK BETA51](https://github.com/manufact-test/nomusic/releases/download/untagged-99c24aeeb64dfde448a1/CELIKOM-A1-RAMIL-AU-BETA51-HONOR50-20261129.apk), SHA256 `d2212047433319a7f3cf30f6d43aed5ef0a3226ca81c45ac5f79e31f579193aa`, 71634924 bytes. Draft release 462589838, asset 809515158. Phone test pending.
- После получения финального подписанного APK — установка поверх BETA50, «Ау» с начала, контрольный обычный трек, TXT. Это всё ещё короткая акустическая проба, не полноценная замена песни. Не объявлять звук рабочим по CI. При FAIL анализировать terminal/head/offset и не ослаблять проверку source identity вслепую.

## BETA51 — Honor 50: FAIL (acoustic)

Owner: no audible replacement; one brief glitch after seek. TXT `CELIKOM-A1-Diagnostics-1795979529822.txt` (do not commit).
- Exact BETA51 marker; grant admitted, signed MPEG ready, but `LIVE_PERIOD_EXACT=NONE`, `CELIKOM_REPLACEMENT=NOT_CONNECTED`.
- PCM snapshot: `PCM_DONE`, `FADED_TO_ORIGINAL`, `CLIP_FINISHED=TRUE`, accepted 649152 bytes (~3.68 s at 44.1 kHz stereo), head window 158728 frames (~3.60 s), offset 14144 frames, three sinks, selected S1, last lifecycle S2_STOP. This is the last generation snapshot, not ordered evidence of audibility, selected song identity or seek timing. Phone FAIL overrides software success.
- Reviewed actual BETA48 source `33393707d7272c3c0065be87a17e3240716010a1`: owner heard 700 ms 1000 Hz only on Au. Probe directly overwrote the caller's PCM16 before write and did not restore it after return. BETA49 replaced the probe with signed MP3 decode/mixer; BETA50/51 added restore-after-write, accepted-byte accounting, fades and additional sink gates. Same method names do not prove same audible behavior. No evidence yet that restoration itself caused failure, or that BETA51 decoded the intended audible material.
- Next: use BETA48 as the immutable positive acoustic control. Compare actual implementations and validate PCM content/signal, buffer ownership and output behavior on own/authorized player; isolate one variable at a time, preserve authorization. Do not iterate more sink heuristics based only on counters. Do not infer seek timing from snapshot. No new APK produced on this analysis.

## Control builds

- BETA50 source `1203263120fa119c5e991904b703c89b3c0ae382`, [full CI #46294065191](https://github.com/manufact-test/nomusic/actions/runs/46294065191) SUCCESS, [renderer JVM #46293718766](https://github.com/manufact-test/nomusic/actions/runs/46293718766) SUCCESS; phone FAIL. [APK](https://github.com/manufact-test/nomusic/releases/download/untagged-717712b6186b211829fb/CELIKOM-A1-RAMIL-AU-BETA50-HONOR50-20261129.apk), SHA256 `acea63d7bbe2c8d2f0152a7e81bda06c06997e67f52c5cc70f43fe06f6f2511b`.
- BETA49 NAV69 phone FAIL: ~3 s crackle then original. PCM accounting was pre-write, fixed in BETA50. BETA48 NAV68: audible 700 ms tone on Au only, no full song replacement proof.
- BETA50 is a bounded ~4 s acoustic experiment, not full-track substitution. Full-track/seek requires verified playback position and continuous output after short test succeeds.
