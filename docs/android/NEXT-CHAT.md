# CELIKOM Android A1 — NEXT CHAT (29.11.2026)

Репо `manufact-test/nomusic`; только ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Windows/main/stable/OTA не менять. Успех звука подтверждает владелец на Honor 50, не CI.

## Неприкосновенный BETA48 NAV68 — положительный акустический контроль

- Source `33393707d7272c3c0065be87a17e3240716010a1`; архив `archive/android-a1-beta48-nav68-acoustic-positive-20261129` **не изменять**.
- 700 мс, 1000 Гц на «Ау» слышны, на других треках — нет. Это подтверждает лишь доступность PCM16-синка, не замену целой песни.
- [Подписанный BETA48 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-f588313bacf09c2eca76/CELIKOM-A1-RAMIL-AU-BETA48-HONOR50-20261129.apk); SHA256 `168d2fe767b45d0c3d68b0f9d84c827d8b972a3b2d9161e1bcfc616d7b25a642`.

## BETA49–51 — акустически неудачны

- BETA49: треск и оригинал. BETA50: оригинал. BETA51: оригинал, краткий лаг при перемотке, несмотря на `PCM_DONE` и принятые байты. BETA51 source `7a07e29998fd306683c4ba3317533a8c84ad6b8b`. TXT владельца `CELIKOM-A1-Diagnostics-1795979529822.txt` (не коммитить).
- Факт: BETA48 перезаписывала перед `AudioTrack.write` PCM16 без restore; BETA49–51 добавили MP3 decode/mixer, restore и отбор sink. Причина потери слышимости ещё не доказана.

## BETA52 NAV72 — подписана, ожидает акустического теста

- Source **`a955f2a72ea7b2aac5d5deac336bc7f637e2dc8d`**; единственное изменение механизма — убрать дополнительную BETA51 привязку к S1/head. Подписанный grant, generation, точные identity/authorization, MediaCodec, mixer, fade 90 мс, partial/zero write, restore остались. Прямо модифицируется разрешённый PCM16 AudioTrack write после готовности подписанного MP3, максимум ~4 с; точная позиция UNKNOWN. Это проба, не полная замена.
- [Скачать **BETA52 APK**](https://github.com/manufact-test/nomusic/releases/download/untagged-fa9cc9393a56c8866efe/CELIKOM-A1-RAMIL-AU-BETA52-HONOR50-20261129.apk); SHA256 `ca8ef6659a7477bcc225942772ee11135370ffebcf3e30a99d66006c715cf44c`; 71634924 bytes. Подписана постоянным owner cert, update-existing. Draft release `462619187` не публиковать.
- [ARM13 + JVM и подписанный export CI #46301865459](https://github.com/manufact-test/nomusic/actions/runs/46301865459) SUCCESS; [renderer JVM #46301865458](https://github.com/manufact-test/nomusic/actions/runs/46301865458) SUCCESS; [own Android MediaCodec/AudioTrack #46301865473](https://github.com/manufact-test/nomusic/actions/runs/46301865473) SUCCESS (синтетический 1000 Гц PCM, не проверка фактического звука на Honor).

## Дальше

Установить BETA52 поверх BETA51; включить CELIKOM, «Ау» с начала, контрольный обычный трек; если FAIL — экспорт TXT. Если звук появился, развивать подтверждённую прямую PCM-ветку по одному изменению, позицию/seek после подтверждения. Не возвращаться к Media3 и не добавлять новые sink heuristics без доказательств. При FAIL проверить затем **одну** оставшуюся разницу с BETA48 — restore-after-write — только на собственном/разрешённом тесте. BETA48 не трогать.
