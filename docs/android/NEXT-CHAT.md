# CELIKOM Android A1 — NEXT CHAT / CURRENT HANDOFF

**Актуально: 9 декабря 2026. Текущая тестовая сборка — BETA114. APK пока НЕ подтверждена к выдаче.**

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
BETA114 source commit currently in CI: `5ceb6cf1c4b820b2e8e0c52a2aaa33abf05333fc`  
Full current state: [A1-317-BETA114-CURRENT-STATE-20261209.md](A1-317-BETA114-CURRENT-STATE-20261209.md)

## 1. Что делать первым

Сначала проверить текущий GitHub Actions run:

**BETA114 delivery run:**  
https://github.com/manufact-test/nomusic/actions/runs/48300664989

Последняя проверенная картина:
- `jvm-issuer-proxy-contract` — SUCCESS.
- `actual-2025-own-lspatch2-disposable-native-arm13` — IN PROGRESS.
- Шаги 1–23 завершены.
- Android 13 ARM64 + ARMv7 guest успешно загружен (шаги 22–23).
- Шаг 24 `No-suppression native ARM13 publisher-first side-by-side 75s test` — IN PROGRESS; шаги 25–31 ещё pending.
- Run metadata всё ещё возвращает `updated_at=2026-12-09T12:21:40Z`, хотя job steps продвинулись. Ориентироваться на свежий список steps, а не только на run timestamp. Пока job активен, скачивание логов возвращало `BlobNotFound`.

**Не считать run зависшим или продолжающимся наугад — сначала запросить актуальный статус и steps.** Не запускать повторную сборку, пока не выяснено состояние этого run.

Если run завершился:
1. Проверить оба job и все steps.
2. При ошибке открыть logs и найти первую фактическую причину.
3. При полном SUCCESS проверить, что именно этот run создал GitHub Draft Release.
4. Проверить наличие APK, README, provenance и SHA-256; сверить имя, размер и checksum.
5. Только после проверки фактического asset дать ссылку на скачивание.

**Сейчас BETA114 APK-ссылка не подтверждена и выдавать её нельзя.** Не подставлять ожидаемое имя файла в выдуманную ссылку.

## 2. Что изменено в BETA114

BETA112 phone TXT показал: Retrofit Response constructor hook зарегистрировался, но реальный FileInfo response не наблюдался. BETA113 добавил дополнительные response boundaries. В BETA114 исправлена привязка к реальному runtime Call и уточнён ABI response.

Ключевые изменения:
- После реального FileInfo API proxy call оригинальный handler выполняется ровно один раз; его фактический возвращённый Call instance используется для установки parse-response witness с origin `RETROFIT_CALL_INSTANCE`.
- Больше нет предположения, что класс обязательно можно найти по имени `retrofit2.OkHttpCall`, и нет зависимости от необфусцированного имени метода `parseResponse`.
- Retrofit Response constructor выбирается по точному трёхаргументному ABI: raw `okhttp3.Response`, parsed body, `okhttp3.ResponseBody`. DTO читается только из второго аргумента.
- Добавлен `FckResponseBodyContract.java`: находит zero-argument non-static `body()`, включая inherited typed getter.
- Raw response не помечается обработанным до проверки FileInfo URL/TrackId, eligibility и наличия signed CELIKOM grant.
- В диагностику добавлены HTTP status и bounded BODY_CLASS token.
- Обновлены JVM/parser regressions, включая обфусцированное имя Call-метода и PID-scoped evidence.

Цепочка BETA114: реальный FileInfo request TrackId → signed CELIKOM MP3 grant для того же TrackId → correlated successful FileInfo Response → DTO URL/codec/key/bitrate rewrite → marker-key-only Cipher pass-through.

Старый Child → Factory → DataSource replacement route в этом эксперименте отключён.

## 3. Последние CI-ошибки — не повторять

- Run [48299971937](https://github.com/manufact-test/nomusic/actions/runs/48299971937): JVM test ожидал старый BETA113 marker. Ожидание обновлено под BETA114.
- Run [48300148353](https://github.com/manufact-test/nomusic/actions/runs/48300148353): JVM job прошёл, native job упал в PID-scoped parser test. HTTP_STATUS/BODY_CLASS fixture был PID 432, тогда как связанный FileInfo event — PID 431. Parser правильно отбросил чужой PID. В текущем source commit `5ceb6cf1c4b820b2e8e0c52a2aaa33abf05333fc` fixture исправлен на PID 431; текущий BETA114 JVM job прошёл.
- Отдельный run [48300665058](https://github.com/manufact-test/nomusic/actions/runs/48300665058), `clone-alone differential ARM13 not product acceptance`, завершился FAILURE: три попытки Android guest boot закончились `GUEST_EXITED_BEFORE_BOOT`, exit code 129; issuer/vendor APK не устанавливались, телефон владельца не затрагивался. Это отдельный workflow, не BETA114 delivery run. Не скрывать этот FAIL и проверить, проходит ли собственный guest-boot этап основного run 48300664989.

Подробности: [A1-317](A1-317-BETA114-CURRENT-STATE-20261209.md).

## 4. Единственная тестовая установка

HONOR 50, Android 13. Используется **одна существующая тестовая установка CELIKOM / Yandex Music**, уже авторизованная основным аккаунтом.

- Будущую BETA114 ставить только обновлением поверх этой установки (`UPDATE_EXISTING`).
- Не создавать и не устанавливать вторую копию Яндекс Музыки.
- Не удалять приложение, не очищать данные, не выходить из аккаунта и не переавторизовываться.
- GitHub Draft Release — только черновик доставки APK, не отдельное приложение.

## 5. После получения проверенной BETA114 APK

1. Обновить ту же единственную установку на HONOR 50.
2. Запустить контрольный трек `Как в 2010-м` с начала и послушать 20–30 секунд.
3. Сообщить, что реально звучит: исходный трек или альтернативный звук CELIKOM.
4. Если альтернативный звук не появился — экспортировать один TXT диагностики из этой же установки и отправить прямо в чат. TXT владельца не загружать в GitHub.

Только слышимая альтернативная песня на HONOR 50 доказывает акустическую подмену. CI, регистрация hooks, response observations, DTO PATCHED и сам факт сборки APK не доказывают звук.

## 6. Обязательные правила работы

- Продолжать с текущей ветки и BETA114, не начинать разработку с нуля и не менять архитектуру по собственной инициативе.
- Уже согласованный эксперимент повторно не согласовывать и не задавать владельцу вопрос о разрешении.
- Не выпускать диагностические APK вместо доведения owner trial build до конца.
- Не спамить промежуточными отчётами; работать до результата, сообщать только проверенный итог или конкретный блокер.
- Не объявлять APK готовой до проверки самого GitHub asset и SHA-256.
- Не объявлять аудиоподмену работающей до реального прослушивания на HONOR 50.

## 7. Что прочитать

1. Этот файл: `docs/android/NEXT-CHAT.md`.
2. [A1-317 — BETA114 current state](A1-317-BETA114-CURRENT-STATE-20261209.md).
3. [A1-316 — BETA113 response-boundary history](A1-316-BETA113-DIAGNOSTIC-RESPONSE-BOUNDARY-FIX-20261209.md).
4. [A1-315 — BETA112 request-scoped grant baseline](A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md).
5. [A1-299 — competitor-led defect closure protocol](A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md).
6. `android/native-yandex-hooklab/device-host0-trial/README-RU.txt` — BETA114 phone instructions.

A1-317 и этот NEXT-CHAT являются текущей точкой передачи. Старые документы BETA112/BETA113 — история, не текущий статус APK.
