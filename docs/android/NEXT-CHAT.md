# CELIKOM Android A1 — NEXT CHAT

**Только** `manufact-test/nomusic`, ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Дата: 2026-11-29. **Не трогать Windows/main/stable/OTA.**

## Исходный факт: BETA49 NAV69 на Honor 50 — FAIL

На «Ау» примерно через 3 с слышен треск и идёт оригинал; seek не помог. TXT: `CELIKOM-A1-Diagnostics-1795975065373.txt` (только владелец, не коммитить). `PCM_DONE` у BETA49 означал лишь изменение аргумента `AudioTrack.write` ДО реального native write. Был искусственный `MAX_CLIP_MS=3000` и fade в тишину, без crossfade к оригиналу. Старый Exo `AUDIO_READ` не является доказательством звучания.

## BETA50 NAV70 — что реально реализовано в экспериментальной ветке

- `NativePcmAlternateMixer`: PCM16 кроссфейд **исходный→альтернатива→исходный** по 90 мс, без трёхсекундного тайм-обрыва; альтернативный декодированный буфер ограничен около 4 с — это **не полная замена песни**. 44.1/48 кГц, mono/stereo; выходные границы согласованы в одном write.
- `AudioTrack.write` ByteBuffer и byte[]: `chain.proceed()` выполняется ровно один раз; `finish(nativeResult)` считает только принятые байты (partial/zero/negative), восстанавливает исходное содержимое буфера. Есть регрессия для **нечётных partial byte**; курсор отделён по grant generation, чтобы Stop/Next не засчитали поздний native write новому треку.
- `NativePcmAlternateDecoder`: только авторизованный подписанный грант для **Рамиль «Ау»** (`RAMIL_AU`), актуальный setter generation и один AudioTrack. Off-thread ранний декодер при авторизованном prefetch; поздняя готовность пропускает тест, **не запускает замену в середине песни**. `AudioTrack.flush/stop/release` инвалидируют pinned sink. Позиция штатного плеера независимо НЕ удостоверена: `START_POSITION=UNKNOWN`; seek без flush остаётся отдельной границей.
- Диагностика `AUDIO_OWNER_PCM_TRIAL`: `STAGE`, `ACCEPTED_BYTES`, `WRITE_ATTEMPTS`, `PARTIAL_WRITES`, `ZERO_WRITES`, `FAILED_WRITES`, `TRANSITION`, `FORMAT`, `START_POSITION`. Маркер `A1_TRACKID_BETA50_NAV70_PCM_COMMITTED_CROSSFADE_20261129`.
- JVM mixer тесты **PASS** (`NATIVE_PCM_BETA50_ACCEPTED_BYTE_CROSSFADE_PASS`) в раннем CI; основной JVM-контракт **PASS** в [run #46293636444](https://github.com/manufact-test/nomusic/actions/runs/46293636444). Android ARM13 на момент обновления документации ещё выполняется. Renderer JVM hardcoded marker обновлён отдельным коммитом `6807915a`.

## Что остаётся до звуковой проверки

1. Получить GREEN от BETA50 full ARM13 и renderer JVM (сборка модуля, private publisher-first 75s gate). При ошибке исправить в этой ветке, повторить оба теста.
2. **Только после GREEN** запустить тот же owner workflow с явным `[export-beta-audio]` в commit message на той же ветке. Он выпускает **один подписанный приватный BETA50 Honor 50 APK**, совместимый с прежней подписью; не выкладывает ZIP. Оригинальный Yandex APK не меняет. CI release — unpublished distribution envelope, а не commit в main. Проверить SHA256 и дать владельцу **реальный прямой URL .apk**.
3. Владелец устанавливает BETA50 поверх BETA49, слушает «Ау» с начала, отмечает наличие альтернативной музыки/треска/оригинала, присылает TXT. **Не объявлять подмену работающей по JVM/ARM CI или PCM_DONE.**
4. Если не звучит, сначала читать `NOT_READY_AT_FIRST_WRITE` и `ACCEPTED_BYTES`, `PARTIAL_WRITES`, `TRANSITION`, `FORMAT`, проверять точность фактической позиции штатного плеера и раннюю подготовку. **Не возвращаться к старым Media3-гипотезам, не увеличивать лимит на всю песню без доказательства короткого корректного вывода.**

## Контрольные версии

- BETA48 NAV68: 700 мс 1000 Гц слышно на «Ау»; доказан reachable штатный AudioTrack, не полноценная подмена.
- BETA49 NAV69 source `0694c9e9`, [ARM13 PASS #46289690873](https://github.com/manufact-test/nomusic/actions/runs/46289690873), телефон **FAIL**.
- BETA47 NAV67: Exo route читал альтернативу, но selected period/renderer не доказан.

Низкий приоритет: ускорение Android CI без ослабления приватности/подписей; расширенная диагностика. Сейчас важен реальный **AudioTrack native write outcome**.
