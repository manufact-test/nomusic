# CELIKOM Android A1 — NEXT CHAT (29.11.2026)

Репо `manufact-test/nomusic`; только ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. **Windows, main, stable, OTA, архив BETA48 не трогать.** Акустический успех — только отзыв с Honor 50, не CI/счётчики.

## Сохранённый положительный контроль

- **BETA48 NAV68**, source `33393707d7272c3c0065be87a17e3240716010a1`; архив `archive/android-a1-beta48-nav68-acoustic-positive-20261129` не менять.
- На «Ау» владелец слышал 700 мс тестового 1000 Гц. [Архивный APK BETA48](https://github.com/manufact-test/nomusic/releases/download/untagged-f588313bacf09c2eca76/CELIKOM-A1-RAMIL-AU-BETA48-HONOR50-20261129.apk).
- BETA49 — треск/оригинал; BETA50 — оригинал; BETA51 — оригинал и краткий лаг; BETA52 — альтернативного звука не слышно. Подмену целого трека ни одна версия не подтвердила.

## Последняя проверка пользователя: BETA52 NAV72 — FAIL

- TXT от 29.11: `CELIKOM-A1-Diagnostics-1795982247383.txt` (не коммитить).
- **BETA52 точно установлена**: `NAV_V52_OWNER_PCM_DIRECT_BETA48_STYLE`, `A1_TRACKID_BETA52_NAV72_DIRECT_PCM_TRIAL_20261129`.
- Подписанный аудиофайл/грант прошли; `SIGNED_MPEG_READY=ONE`, `GRANT_ADMITTED=FEW`; `PCM_DIRECT_DONE`, `ACCEPTED_BYTES=705728`, `WRITE_ATTEMPTS=614`, `ZERO_WRITES=350`, `PARTIAL_WRITES=92`, `FORMAT=44100HZ_2CH_TO_44100HZ_2CH`, `FADED_TO_ORIGINAL`. Это НЕ доказывает слышимый звук.
- `LIVE_PERIOD_EXACT=NONE`, `ARM_ADMISSION_PERIOD_EXACT_CURRENT=NONE`, `CELIKOM_REPLACEMENT=NOT_CONNECTED`. Убрали отбор S1 в BETA52, но звук не появился. **Ключевое оставшееся отличие BETA48: восстановление исходного caller PCM после write**.

## BETA53 NAV73 — подписана, требуется тест на телефоне

- Source `71644e3f481e7e85ba16601a4f35defd398780aa`. Изменён **только runtime-контракт сохранения PCM** в `NativePcmAlternateMixer.finish`: уже принятые `AudioTrack.write` альтернативные PCM-байты остаются в caller buffer (как в BETA48); не принятые bytes, zero/error и stale generation восстанавливаются. Добавлены только тесты, версия и сборочная маркировка. Подписанный grant/тройная идентичность/поколение, decode, mix, fade, прямой route от BETA52 не менялись.
- [Скачать подписанный BETA53 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-2b99a84c6b20de23bd09/CELIKOM-A1-RAMIL-AU-BETA53-HONOR50-20261129.apk); SHA256 `b7d37de4fc79d6fdfd7ae444303ab95f5bf83e380663b0a7bac86c1edcccb28d`, 71634924 bytes. Persistent owner signer, update existing. Draft release 462633586 не публиковать.
- [ARM13 owner APK CI #46303968089](https://github.com/manufact-test/nomusic/actions/runs/46303968089), [renderer JVM #46303968186](https://github.com/manufact-test/nomusic/actions/runs/46303968186), [own Android MediaCodec/AudioTrack #46303968137](https://github.com/manufact-test/nomusic/actions/runs/46303968137). На owned test успешно получено исходное 1000 Гц и проверено сохранение принятых PCM; это **не** акустическое подтверждение на Honor.

## Дальше

Установить BETA53 поверх BETA52; включить CELIKOM, «Ау» с начала, контрольный обычный трек. Если не слышно — TXT. На следующем шаге не менять много компонентов сразу и не ослаблять авторизацию. При FAIL диагностировать фактическую амплитуду декодированного подписанного PCM на своём/разрешённом проигрывателе, без утечки аудио, либо проверять реальное поведение AudioTrack/caller buffer. Не возвращаться в Media3/sink heuristics без причины.
