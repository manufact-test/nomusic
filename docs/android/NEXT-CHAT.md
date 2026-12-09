# CELIKOM Android A1 — NEXT CHAT / CURRENT HANDOFF

**Актуально: 9 декабря 2026. Текущая тестовая сборка — BETA115. APK собрана, подписана и проверена; ожидаем результат HONOR 50 и диагностический TXT при отсутствии подмены.**

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
BETA115 source commit: `9816d011a96d50e5e4c74033c79a0b2e78080f9f`  
Workflow: [48310207363, attempt 2 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48310207363)

Полный текущий статус: [A1-318-BETA115-FCK-FILEINFO-CIPHER-OWNER-TRIAL-20261209.md](A1-318-BETA115-FCK-FILEINFO-CIPHER-OWNER-TRIAL-20261209.md)

## 1. Что сейчас делать

**Ничего не разрабатывать и не собирать. Ждать результат теста BETA115 на HONOR 50 и диагностический TXT, если подмена не слышна.**

Владелец получил ссылку на BETA115. Пока нет подтверждения, что APK установлена и что реально звучит при воспроизведении. Следующий чат должен:

1. Прочитать документы из раздела 7.
2. Подтвердить, что понял текущее состояние.
3. Остановиться и ждать, пока владелец пришлёт результат/диагностику.

Не запускать новый workflow, не начинать новый аудит, не менять код, не выпускать следующую APK до изучения диагностики.

## 2. Проверенная BETA115 APK

- APK: `CELIKOM-A1-BETA115-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk`
- Размер: `71,843,820` байт.
- SHA-256: `274e2f41681f1a84919057cb8e9a32591dc49d6f271d01280d10c69bad678bcc`
- [Скачать BETA115 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-16947d25533a812c3ce9/CELIKOM-A1-BETA115-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk)
- [Открыть GitHub Draft Release](https://github.com/manufact-test/nomusic/releases/tag/untagged-16947d25533a812c3ce9) — черновик, не публиковать.

Draft Release ID `475243043`, tag `celikom-a1-owner-48310207363-2`. Внимание: **заголовок Draft Release ошибочно содержит BETA114**, но сам APK, README, provenance и checksum относятся к BETA115. Ориентироваться на имя APK и SHA-256 выше.

В Draft лежат APK, `README-RU.txt`, `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`. Сохранена прежняя owner-подпись.

## 3. Что доказал CI — и чего не доказал

Run [48310207363](https://github.com/manufact-test/nomusic/actions/runs/48310207363), attempt 2 — SUCCESS:

- JVM issuer/proxy contract — SUCCESS.
- Native ARM13 job — SUCCESS.
- `fck_response_hook_status=REGISTERED`.
- `fck_response_boundary_gate=PASS`.
- `host0_registration_gate=PASS`.
- `native_clone_main_75s=true`.
- Persistent owner signer verified; `UPDATE_EXISTING`.

Но `audio_or_account_tested=false`, `owner_phone_touched=false`. CI не проверял реальный FileInfo playback response, Cipher pass-through на живом треке и слышимую подмену. **Акустический результат пока НЕ подтверждён.**

## 4. Что делает BETA115

Эксперимент по согласованному F_ckCensor-подходу:

**реальный FileInfo request с точным TrackId → свежий signed CELIKOM MP3 grant для того же TrackId → correlated successful Retrofit Response → DTO URL/codec/key/bitrate rewrite → marker-key-only Cipher MP3 pass-through.**

В BETA115 дополнены runtime-границы Retrofit Response/Call/parse-response/body getter; выбор делается по фактическим аргументам и структурным признакам, а не по одному предполагаемому ABI. Если подходящей замены/grant нет, исходный ответ сохраняется. Ожидание параллельного grant — до 3 секунд в фоновом потоке, UI не блокируется.

Старый Child → Factory → native Exo/DataSource маршрут в этом эксперименте отключён.

## 5. Тест на телефоне — только одна существующая установка

HONOR 50, Android 13. Используется единственная существующая тестовая CELIKOM / Yandex Music, уже авторизованная основным аккаунтом.

- Только обновление поверх текущей установки (`UPDATE_EXISTING`).
- Не удалять приложение, не очищать данные, не выходить из аккаунта и не переавторизовываться.
- Не устанавливать вторую копию Яндекс Музыки.

Контрольный трек: `Как в 2010-м` (Восточный округ — Тотемы и Ямыч). Запустить с начала и послушать 20–30 секунд.

Если альтернативный звук не появился — экспортировать один TXT диагностики из этой же установки и отправить напрямую в чат. **Не загружать TXT в GitHub.**

## 6. Действия после получения диагностики

Только после получения TXT:

1. Разобрать фактические события и найти первый отказавший участок.
2. Проверить PID/process, порядок событий, обрезку логов и точную корреляцию request/response.
3. Сверить именно эту границу с F_ckCensor и текущим CELIKOM кодом.
4. Исправить только доказанную причину, добавить регрессию и затем собрать/проверить следующую APK.

Не делать вывод «не работает» или «работает» по одному факту регистрации hook/зелёному CI. Не возвращать старую архитектуру и не делать широкий аудит без причины, установленной по TXT.

## 7. Что прочитать

1. Этот файл: `docs/android/NEXT-CHAT.md`.
2. [A1-318 — BETA115 current owner trial](A1-318-BETA115-FCK-FILEINFO-CIPHER-OWNER-TRIAL-20261209.md).
3. [A1-299 — competitor-led execution contract](A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md).
4. [A1-312 — F_ckCensor response-boundary research](A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md).
5. `android/native-yandex-hooklab/device-host0-trial/README-RU.txt` — BETA115 phone instructions.
6. `A1-317-BETA114-CURRENT-STATE-20261209.md` — только история предыдущего BETA114 этапа, superseded.
7. A1-315/A1-316 — только история BETA112/BETA113, не текущие инструкции.

## 8. Обязательные правила

- Не начинать с нуля, не менять архитектуру и не откатывать существующие изменения.
- Не спрашивать повторное разрешение на уже согласованный FileInfo Response + marker-key Cipher эксперимент.
- Не просить второй аккаунт и не создавать вторую установку Яндекс Музыки.
- Не менять код и не собирать APK до получения и анализа TXT.
- Не публиковать Draft Release.
- Не спамить промежуточными отчётами. Сейчас задача следующего чата — ознакомиться и ждать диагностику.
