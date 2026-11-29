# CELIKOM Android A1 — NEXT CHAT (29.11.2026)

Репо `manufact-test/nomusic`; только ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. **Windows/main/stable/OTA и архив BETA48 не трогать.** Успех звука подтверждает только владелец на Honor 50, не CI/счётчики.

## Сохранённый акустический контроль

- **BETA48 NAV68**, source `33393707d7272c3c0065be87a17e3240716010a1`; архив `archive/android-a1-beta48-nav68-acoustic-positive-20261129` неизменен.
- На «Ау» владелец слышал 700 мс тестового сигнала 1000 Гц, не полную подмену. [BETA48 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-f588313bacf09c2eca76/CELIKOM-A1-RAMIL-AU-BETA48-HONOR50-20261129.apk).
- BETA49 треск/оригинал; BETA50 оригинал; BETA51 оригинал+лаг; BETA52 и **BETA53 — совсем нет слышимой подмены**.

## Последний FAIL — BETA53 NAV73

- Владелец прислал `CELIKOM-A1-Diagnostics-1795983453644.txt` (не коммитить); версия BETA53 подтверждена маркером `NAV_V53_OWNER_PCM_ACCEPTED_PERSIST`.
- Подписанный грант принят, MP3 готов; `PCM_DIRECT_DONE`, `ACCEPTED_BYTES=705728`, `WRITE_ATTEMPTS=620`, `PARTIAL_WRITES=93`, `ZERO_WRITES=355`, `FAILED_WRITES=0`, `FADED_TO_ORIGINAL`, формат 44100/2ch. При этом `CELIKOM_REPLACEMENT=NOT_CONNECTED`, `LIVE_PERIOD_EXACT=NONE`, `CLIP_WINDOW_HEAD_FRAMES=0`. Эти счётчики **не** доказывают слышимый PCM. BETA53 сохранение accepted PCM в caller buffer не помогло.
- Не придумывать новые sink heuristics без свидетельства. Нужен акустический контроль именно в текущем микшере + проверка силы декодированного подписанного аудио.

## BETA54 акустика → BETA55 (29.11.2026)

- От владельца BETA54: писк реально слышен (в первый раз спустя ~3 с после старта, при повторах с первой секунды), после — оригинальная музыка. Альтернативный трек слухом **не подтверждён**.
- Диагностика `CELIKOM-A1-Diagnostics-1795984630399.txt`: BETA54 marker `NAV_V54_OWNER_PCM_AUDIBLE_PROOF`, `SIGNED_PCM_ENERGY=MID`, `ACCEPTED_BYTES=705728` (=4 с PCM при 44100 Гц/2 канала), `WRITE_ATTEMPTS=618`, `PARTIAL_WRITES=92`, `ZERO_WRITES=354`, `FAILED_WRITES=0`, `TRANSITION=FADED_TO_ORIGINAL`, `CELIKOM_REPLACEMENT=NOT_CONNECTED`. После 4с BETA54 **намеренно** возвращала оригинал. Задержка до писка вероятно связана с асинхронной готовностью декодирования; пока не доказано. Не утверждать, что подмена песни работает.
- **BETA55 NAV75**, source `8ab0181ae8431ffca4da345098b0dc9ba1a802ec`, source-base `53b915640ee333db8dac312e504fa6737545e6fe`: те же первые 700мс 1000Hz; декодированный подписанный MP3 теперь до **12 секунд всего** (до ~11.3с после писка), затем оригинал; никакой полной подмены. Диагностика `ACCEPTED_PCM_CONTRAST` и `ACCEPTED_PCM_RELATIVE_LEVEL` теперь сравнивает фактически принятые после 0.8с изменённые байты с оригинальными (только категории, не семплы); это поможет отделить тихий или похожий PCM от отсутствия на слышимом выходе.
- [BETA55 подписанный APK](https://github.com/manufact-test/nomusic/releases/download/untagged-f9827c812370998d8674/CELIKOM-A1-RAMIL-AU-BETA55-HONOR50-20261129.apk) SHA256 `32ffa3e1966fc4ced441f9f40ed0f3d64d7ceaebb47e2144c0bcd96f6ef0e6f7` (71634924 B); owner-only draft `462658850`, не публиковать. [ARM13 CI #46307908557](https://github.com/manufact-test/nomusic/actions/runs/46307908557) **SUCCESS**, [JVM CI #46307908550](https://github.com/manufact-test/nomusic/actions/runs/46307908550) **SUCCESS**, [Android MediaCodec/AudioTrack CI #46307886200](https://github.com/manufact-test/nomusic/actions/runs/46307886200) **SUCCESS**.
- **Следующий шаг:** владелец ставит BETA55 поверх BETA54 и слушает «Ау»: время писка, отличима ли альтернативная музыка сразу после писка и до 12 с, время возврата оригинала. Если не слышно альтернативы — выгрузить TXT и смотреть `ACCEPTED_PCM_CONTRAST` + `ACCEPTED_PCM_RELATIVE_LEVEL` + `SIGNED_PCM_ENERGY`. Не добавлять следующий непроверенный путь. Если alt слышна — устранять поздний старт/делать полный трек и seek по одному этапу.

## BETA54 NAV74 — подписана, акустический тест на Honor ещё не проведён

- Исходный commit `0bb09641ac7a5d2b36e722b9ad6e7715427c78be`. Функциональное изменение к BETA53 — на первые **700 мс** в том же authenticated PCM16 mixer вставлен знакомый тестовый сигнал BETA48 (1000 Гц, амплитуда 5300), следующие до ~3,3 секунды — подписанный MP3. Переход 30 мс. Фазы считаются только по фактически принятым `AudioTrack.write` байтам (zero/partial корректны); BETA53 accepted-byte persistence, грант/поколение, decode и ограниченный 4с фрагмент сохранены. **Не полная замена**.
- Диагностика добавила `AUDIO_OWNER_PCM_TRIAL;origin=SIGNED_PCM_ENERGY`: только категория `NEAR_SILENT/LOW/MID/HIGH`, без содержимого аудио.
- [Подписанный BETA54 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-761db81581ea9fd32b22/CELIKOM-A1-RAMIL-AU-BETA54-HONOR50-20261129.apk). SHA256 `40133014c331b804ed9ef348da5fe7152a2fbe19c6cacc3c15767c8c11404e64`; size 71634924. Permanent owner signer, update existing. Draft release `462647027`, **не публиковать**.
- [ARM13 signed owner APK CI #46306074930](https://github.com/manufact-test/nomusic/actions/runs/46306074930) SUCCESS; [renderer JVM #46306074935](https://github.com/manufact-test/nomusic/actions/runs/46306074935) SUCCESS; [own Android MediaCodec/AudioTrack #46306074925](https://github.com/manufact-test/nomusic/actions/runs/46306074925) SUCCESS. Локально на двух независимых тестовых тонах подтверждено 1000Hz→440Hz в микшере (не на Honor).

## Дальше — только по акустике владельца

1. BETA54 поверх BETA53; «Ау» с начала, слушать не менее 20 сек. Два независимых ответа: **слышен ли 700мс писк?** и **слышна ли альтернативная музыка?** Если FAIL — экспорт TXT.
2. Если писк **не слышен**, значит нынешняя разрешённая PCM-ветка не доказана как реально слышимая: сравнить BETA48 и BETA54 eligibility/usage/момент записи/реальный AudioTrack. Не предлагать новый микшер.
3. Если писк **есть**, но музыка **нет**, смотреть `SIGNED_PCM_ENERGY` и тайминг mp3; проверить содержимое подписанного фрагмента на разрешённом источнике. Менять только доказанную причину.
4. Если слышны оба — развивать именно этот PCM путь, затем полный трек/seek, по одному изменению.
