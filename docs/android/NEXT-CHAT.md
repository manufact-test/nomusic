# CELIKOM Android A1 — NEXT CHAT / CURRENT HANDOFF

**Актуально: 9 декабря 2026. Текущая тестовая сборка — BETA116. APK собрана, подписана, проверена и доставлена в unpublished GitHub Draft Release. Ожидаем акустический результат HONOR 50.**

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
BETA116 source commit: `c82148b0535837c0aef452717698fa52d1486f6d`  
Workflow: [48319714271 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48319714271)

## 1. Текущий результат

**BETA116 APK готова.** Это следующая owner-test сборка после BETA115.

- APK: `CELIKOM-A1-BETA116-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk`
- Размер: `71,843,820` байт.
- SHA-256: `d0f3b7c49564a408a1f4aae5c0be26fc160aeb5557aab94a8005ded12c3e297c`
- [Скачать BETA116 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-131eaa6d2ddfaf8d8af6/CELIKOM-A1-BETA116-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk)
- [Открыть unpublished Draft Release](https://github.com/manufact-test/nomusic/releases/tag/untagged-131eaa6d2ddfaf8d8af6) — не публиковать.
- Draft Release ID: `475303727`, tag `celikom-a1-owner-48319714271-1`.

## 2. Что исправлено после BETA115

Диагностика BETA115 показала, что Retrofit Response hook срабатывал, FileInfo-структура находилась, TrackId совпадал с реальным запросом, но HTTP status определялся как `HTTP_UNKNOWN`. Из-за этого ответ отклонялся как `RESPONSE_NOT_ELIGIBLE`.

По примеру конкурента F_ckCensor добавлен fallback: если reflective `code()` недоступен, HTTP-код читается из стандартной строки raw OkHttp Response (`code=200`). Проверка 2xx, корреляция TrackId и signed CELIKOM grant сохранены.

Полный разбор: [A1-319 — BETA116 HTTP-status fallback](A1-319-BETA116-HTTP-STATUS-FALLBACK-OWNER-TRIAL-20261209.md).

## 3. Что доказал CI

Run [48319714271](https://github.com/manufact-test/nomusic/actions/runs/48319714271) — SUCCESS:

- JVM Retrofit/response contracts — SUCCESS.
- Новый тест HTTP status fallback (200/206/403/unknown/null) — SUCCESS.
- Owner APK delivery contract — SUCCESS.
- Native ARM13 publisher-first 75s test — SUCCESS.
- Существующая owner-подпись проверена; режим установки — `UPDATE_EXISTING`.
- Один APK; draft release проверен.

**Акустическая подмена не доказана.** CI не тестировал аккаунт владельца и не касался его телефона.

## 4. Следующее действие — только тест владельца

HONOR 50, Android 13. Используется единственная существующая авторизованная CELIKOM / Yandex Music установка.

1. Установить BETA116 поверх текущей установки (`UPDATE_EXISTING`).
2. Не удалять приложение, не очищать данные, не выходить из аккаунта и не переавторизовываться.
3. Не создавать и не устанавливать вторую копию Яндекс Музыки.
4. Запустить `Как в 2010-м` (Восточный округ — Тотемы и Ямыч) с начала и послушать 20–30 секунд.
5. Сообщить, звучит оригинал или альтернативный звук CELIKOM.

Если подмены нет — экспортировать один TXT диагностики из этой же установки и отправить напрямую в чат. **Не загружать TXT в GitHub.**

## 5. После результата

- Если альтернативный звук слышен — зафиксировать акустическое подтверждение.
- Если звучит оригинал — разобрать только первый фактический отказ по TXT, сверить конкретный участок с конкурентом и исправить минимально.
- Не начинать широкие аудиты и не менять архитектуру без причины из диагностики.
- Не выпускать следующую APK до анализа результата BETA116.

## 6. Обязательные документы

1. Этот файл: `docs/android/NEXT-CHAT.md`.
2. [A1-319 — BETA116 current owner trial](A1-319-BETA116-HTTP-STATUS-FALLBACK-OWNER-TRIAL-20261209.md).
3. [A1-299 — competitor-led defect closure protocol](A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md).
4. [A1-312 — F_ckCensor response-boundary handoff](A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md).
5. `android/native-yandex-hooklab/device-host0-trial/README-RU.txt` — BETA116 owner instructions.
6. `A1-318-BETA115-FCK-FILEINFO-CIPHER-OWNER-TRIAL-20261209.md` — только история BETA115, superseded.

## 7. Рабочие правила

- Продолжать с текущей ветки и HEAD; не начинать проект с нуля и не откатывать существующие изменения.
- Эксперимент FileInfo Response + marker-key Cipher уже согласован; повторное разрешение не спрашивать.
- Не просить второй аккаунт и не создавать вторую установку Яндекс Музыки.
- Не публиковать Draft Release.
- Не считать hook registration, DTO mutation, CI или APK delivery доказательством слышимой подмены.
- Не спамить промежуточными отчётами; сообщать проверенный результат или конкретную причину отказа.
