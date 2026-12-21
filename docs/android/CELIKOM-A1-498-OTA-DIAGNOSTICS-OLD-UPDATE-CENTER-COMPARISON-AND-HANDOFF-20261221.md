# CELIKOM A1-498 — диагностика Android Update Center, старый updater и передача следующему чату
Дата: 21.12.2026

## 0. Новая контрольная точка — private recovery APK собрана

- Владелец подтвердил version chain: **24025627 — приватная diagnostic recovery; 24025628 — следующий stable OTA target**.
- A1-498 owner-private build workflow: [run 50754473174](https://github.com/manufact-test/nomusic/actions/runs/50754473174) — **SUCCESS**.
- Private Actions Artifact ID: `17417838807`, name `celikom-a1-498-24025627-owner-private-recovery`.
- APK: `CELIKOM-A1-498-24025627-OTA-DIAGNOSTIC-RECOVERY.apk`, package `pro.celikom.yandex.nativeclonelab`, versionCode `24025627`, versionName `2025.10.4 #120.1gpr`, size `72,101,926` bytes.
- APK SHA-256: `2c39803f05e844971663722ed10dfa43c4baa8247ec389d92423332d5305f6fb`.
- Signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` — тот же постоянный сертификат CELIKOM.
- Artifact содержит APK, README, BUILD-PROVENANCE, scope proof и относительный SHA256SUMS. ZIP integrity и все четыре checksum-проверки PASS после скачивания.
- Install mode строго `UPDATE_EXISTING`; fresh install запрещён. APK не опубликована, stable manifest не менялся.
- **Важно:** recovery APK ещё НЕ установлена на HONOR 50. Native runtime, OTA, сохранность аккаунта/данных, audio, Stop/Start, «Моя волна» и background ещё не проверены. A1-498 не закрывать.

Следующий шаг — установить эту recovery APK поверх текущей 24025625 без удаления CELIKOM и без очистки данных, затем открыть «Обновления» и получить точный U01/U11–U17 результат. Не устанавливать 24025626 вручную и не менять stable feed. После диагностики следующий stable OTA target — 24025628, но manifest/publication требуют отдельного release gate.

## 1. Текущий факт на HONOR 50

Пользователь открыл на том же HONOR 50 в Chrome:

`https://celikom.com/updates/android/a1-stable.json`

Скриншот от 21.12.2026 10:03 показывает, что телефон **получил JSON по HTTPS**. В теле видны:
- `enabled: true`, `channel: "stable"`, `schemaVersion: 1`;
- `versionCode: 24025626`, `versionName: "24025626"`;
- package `pro.celikom.yandex.nativeclonelab`;
- signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`;
- size `72097830`, APK SHA-256 `7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78`;
- immutable APK URL `https://celikom.com/releases/android/a1/24025626-7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78.apk`.

Это доказывает доступность manifest через мобильный Chrome. Это **не** доказывает, что Java `HttpsURLConnection` внутри приложения получает тот же ответ, и не доказывает успешный запрос из приложения.

В Update Center установленной 24025625 пользователь по-прежнему видит «Не удалось проверить обновления. Попробуйте позже». Нажатие «Проверить обновления» не даёт заметной реакции. Реального OTA 24025625 → 24025626 не было. **Задача открыта.**

Ранее Floki access-log aggregate [50689432465](https://github.com/manufact-test/nomusic/actions/runs/50689432465) был снят **до** того, как пользователь открыл manifest в Chrome. Его вывод «нет запроса с телефона» не противоречит новому скриншоту: это более ранний временной срез. Не использовать старый aggregate как доказательство, что HONOR не обращался к серверу после 10:03.

## 2. Production и неизменяемые границы

- Публичный stable feed уже содержит 24025626 и остаётся опубликованным: `https://celikom.com/updates/android/a1-stable.json`.
- Публичная generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- Внешний HTTPS audit [50689284290](https://github.com/manufact-test/nomusic/actions/runs/50689284290) подтвердил HTTP 200/TLS/no redirect, поля manifest, APK HEAD 200 и Windows download HEAD 200.
- Установленная на HONOR 50 версия — 24025625. Целевой APK 24025626 не устанавливать вручную ради этой проверки: нужен штатный OTA, но текущий клиент пока не умеет его запустить.
- MAIN/GOLD Android остаётся 24025620. PR #158 остаётся Draft и не слит. Ничего не менять в Windows, музыке, Stop/Start, «Моей волне», авторизации, оплате, расширении и других продуктах.
- Не менять live manifest и не запускать новую production promotion без отдельного полного release gate и согласия владельца.

## 3. Что установлено в текущем коде

Исходники 24025625 (ref `7247e8676ff50e56be699b326f5c5cc898ec4220`) и signed 24025626 (source commit `06369db6f999e1c9eec37309dd74d5b6e779b06f`) содержат один и тот же blob `NativeOwnerUpdateCenter.java`: `b1e9f9e4ddb6feaf3cb693daec834ee832faf2e2`. Следовательно, публикация 24025626 не могла исправить сам механизм проверки.

В исходном `check()` порядок такой:
1. `ensureSigner(app)` — локально проверяется package и signer установленного приложения.
2. Только затем `readOffer(app)` — HTTPS запрос к manifest.
3. Любое исключение поглощается единым текстом «Не удалось проверить обновления. Попробуйте позже», без указания этапа и типа ошибки.

Таким образом, возможен сбой **до сетевого запроса** на локальной проверке signer. Но пока это гипотеза, не подтверждённая фактическим кодом ошибки. Другие варианты — TLS/HTTP/JSON, bridge или жизненный цикл WebView.

UI работает через мост:
- `UPDATE_JS` вызывает `window.Celikom.post("update-check", ...)`;
- `NativeCelikomWebPanel.dispatch()` обрабатывает `case "update-check"` и вызывает `updateCenter.check()`;
- native callback отправляет `update-state` через `window.celikomNativeResult(...)`.
- Native `send()` пропускает callback, если WebView/dialog не готовы или панель уже закрыта. Это нужно проверить как возможную причину отсутствия ответа, но не менять без доказательств.

## 4. Что уже сделано в A1-498

Отдельная ветка создана от head draft PR #158:
- Branch: `fix/android-a1-498-ota-check-diagnostics-20261221`
- Frozen base: `82757369121a7e31a4005580636275e23dce5ffa`
- Диагностический source/test commit: `51f34e943f3274c3e336aa46b6ad300a1c87daa3`.
- Private recovery build pipeline commit: `d2564de5a605ce4a8fabc6f152683fae125676b6`; этот commit собран в run 50754473174. После него docs обновляются отдельно; перед следующей работой сверить branch HEAD.

Изменения разделены на product diagnostics и owner-private build support:
1. `NativeOwnerUpdateCenter.java` — локальный signer check раскрывает безопасную конкретную причину: package mismatch/not found, PackageManager lookup, отсутствующий signingInfo, неверное число signers, ошибка digest или несовпадение сертификата. Feed диагностика разделяет HTTP status, JSON, manifest, TLS, DNS, timeout и I/O.
2. `NativeCelikomWebPanel.java` — кнопка сразу реагирует, watchdog 28 секунд не снимается промежуточным `checking`; безопасные breadcrumbs Bridge receive/dispatch, native callback и `evaluateJavascript`.
3. `test_a1_498_ota_diagnostics.py` и `.github/workflows/android-a1-498-ota-diagnostic-check.yml` — регрессионные тесты, scope gate, watchdog/bridge assertions и Java compile.
4. Owner-private build support: `owner_2025_lspatch2_namespaced_clone_arm13.py` (разрешён только branch/version 24025627), `owner_phone_diagnostic_artifact.py` (artifact label 427), `test_owner_build_only_artifact.py`, `a1_498_prebuild_gate.py`, `test_a1_498_prebuild_gate.py` и `.github/workflows/android-a1-498-owner-recovery.yml`.
5. Private build workflow сначала получает и проверяет pinned XAPK в отдельном scoped source-fetch job; ARM64 build job имеет только `contents:read`. Итог загружается только как private Actions Artifact. Stable manifest/release не меняются.
6. Scope gate проверяет точный allowlist путей и неизменность frozen audio core. Музыкальная система и аудиоядро не менялись.

Коды диагностики:
- **U01-PKG / U01-NOT-FOUND / U01-LOOKUP / U01-INFO** — package identity или PackageManager lookup;
- **U01-SIGNING-INFO / U01-SIGNING-ERROR / U01-SIGNER-COUNT / U01-DIGEST / U01-CERT / U01-OTHER** — конкретная проблема чтения/проверки установленной подписи;
- **U11** — TLS/SSL;
- **U12** — DNS / сервер не найден;
- **U13** — timeout;
- **U14-JSON / U14-MANIFEST** — JSON parse или проверка полей manifest;
- **U15-Hxxx / U15-IO / U15-OTHER** — HTTP status или другая ошибка feed;
- **U16** — native-ответ не пришёл за 28 секунд;
- **U17** — JS bridge недоступен/бросил ошибку.

Тег Logcat: `CELIKOM_OTA`. В нём фиксируются: получение `update-check` bridge, dispatch, начало/успех локального signer check, начало feed, HTTP status, постановка callback в очередь, запуск и завершение `evaluateJavascript`, а также точная безопасная причина отказа. Содержимое manifest, URL, сертификатные bytes/digest и пользовательские данные не выводятся.

Важная найденная ошибка в первой версии A1-498: JS watchdog очищался при любом `update-state`, включая начальное `checking`, поэтому timeout не срабатывал бы. Исправлено: watchdog очищается только при финальном состоянии; regression test специально проверяет, что промежуточный `checking` не отменяет timeout.

Source/test CI [50748722338](https://github.com/manufact-test/nomusic/actions/runs/50748722338) — **SUCCESS**: исходная диагностика, 5 прежних A1-497 тестов + 3 A1-498 теста и Java compile.

Усиленный diagnostic CI [50750721643](https://github.com/manufact-test/nomusic/actions/runs/50750721643) — **SUCCESS** на source commit `51f34e943f3274c3e336aa46b6ad300a1c87daa3`: scope gate, расширенные диагностические assertions, watchdog regression, bridge trace safety и Java compile PASS. Предыдущий scope/docs CI [50749173125](https://github.com/manufact-test/nomusic/actions/runs/50749173125) также SUCCESS.

Source-only CI подтверждает тесты/компиляцию; отдельный owner-private build run 50754473174 дополнительно собрал и подписал recovery APK 24025627. **APK готова, но пока не установлена на HONOR 50; диагностические коды ещё не получены с устройства.**

## 5. Предыдущий Update Center — образец из старой Android-сборки

Проверен старый код из ветки:
`backup/android-update-center-0356-signed-20261030`.

Главный файл:
`android/native-companion/addon/src/pro/celikom/nativeprobe/identitydiag/UpdateCenter.java`
(blob `64c5642255a26e1724787d5aec9c96c75e9f882c`).

Сопутствующие:
- `UpdateCheckJob.java` (blob `7fad88ec575339160c8d9e91ef1771ebaeec26bb`);
- `UpdateInstallReceiver.java` (blob `4f1edb73a9593c3d4b18b6af7d2e4261abc6e2e8`);
- `RecorderActivity.java` — создавал отдельную нативную панель и экземпляр `UpdateCenter`;
- `website/public/update-center.php` — прежний PHP resolver.

Что там было сделано:
- Нативная Android-кнопка `refresh` вызывала `check(true)` напрямую, без WebView/JS bridge. При открытии updater также вызывал `check(false)`.
- Автоматический check ограничивался шестичасовым интервалом в SharedPreferences; ручной `check(true)` этот интервал обходил.
- Сеть выполнялась в отдельном `ExecutorService`, UI обновлялся через main Handler.
- `connect()` сначала валидировал HTTPS host, запрещал redirects, выставлял connect timeout 10 секунд, read timeout 20 секунд и `Accept-Encoding: identity`, затем требовал HTTP 200.
- Manifest parser проверял schema, enabled, stable channel, package, signer, versionCode, minSdk, размер, SHA и точный immutable APK URL.
- Перед установкой проверялись размер/SHA-256, package, versionCode и сертификат; далее использовался Android `PackageInstaller.Session`.
- `UpdateCheckJob` запускал фоновую проверку через `JobScheduler` раз в 6 часов и уведомлял через обычный Android notification channel.
- Эта архитектура — полезный образец поведения кнопки и разделения network/UI. Особенно важно: в старом `check()` не было отдельного локального `ensureSigner(app)` перед fetch, а кнопка была прямым native listener.

**Не копировать старые параметры в текущий продукт.** Старый updater относился к другому приложению:
- host `lemonchiffon-narwhal-791953.hostingersite.com`;
- manifest `/updates/android/stable.json`;
- package `pro.celikom.nativeprobe`;
- signer `67fe81c56fac1c1d145344b69a0e3faf9005cf6607f4e26ca27d5926c3eefc4f`.
Текущий продукт — `celikom.com`, package `pro.celikom.yandex.nativeclonelab`, signer `048d76e1...`, manifest `/updates/android/a1-stable.json`. Старые endpoint/package/cert нельзя возвращать.

Старые документы `UPDATE-CENTER-RELEASE-QA-2026-10-30.md` и `UPDATE-CENTER-HANDOFF-2026-10-30.md` описывают план реального обновления 0.3.56 → 0.3.57. В проверенных материалах найден код updater и HTTP contract tests, но не найдено однозначного подтверждения, что реальное OTA на HONOR было принято владельцем. Не выдавать source implementation за доказанный физический OTA.

## 6. Задание следующему чату

1. Начать с этого документа и трёх A1-497 документов; сверить реальный HEAD ветки A1-498 и последний CI.
2. Изучить старый `UpdateCenter.java` и новый `NativeOwnerUpdateCenter.java` рядом. Не переписывать всю систему на старый UI автоматически: понять, где конкретно пропадает запрос/ответ.
3. Проверить WebView bridge end-to-end: момент инъекции `UPDATE_JS`, доступность `window.Celikom`, dispatch thread, видимость dialog, `send()` guard, JS callback. Добавить тесты/узкие трассировки без персональных данных.
4. Отдельно проверить `ensureSigner(app)`: package, signingInfo, число signers и фактический digest сертификата установленной 24025625. Не ослаблять проверку подписи и не обходить signer gate.
5. Если причина в сети — проверить Android `HttpsURLConnection` на том же устройстве, TLS/HTTP status/headers/JSON parsing. Не считать браузерный Chrome доказательством Java network path.
6. Установить уже собранную подписанную owner-private recovery APK 24025627 поверх 24025625 без uninstall/clear data. Открыть Update Center и получить точный U01–U17 результат. Снять только безопасные `CELIKOM_OTA` события через согласованный Floki diagnostic path; не присылать владельцу ручные SSH-команды.
7. **Версии согласованы владельцем 21.12.2026:** приватная диагностическая recovery APK — `24025627`; следующий stable OTA target — `24025628`. Recovery устанавливается вручную поверх 24025625 с сохранением данных и тем же сертификатом; это не публичный релиз. `24025628` пока только зарезервирован: не менять stable manifest и не публиковать его до проверки recovery-диагностики и отдельного release gate. Если понадобится ещё одна приватная fix-сборка между ними, остановиться и согласовать новую последовательность. 24025626 immutable, не пересобирать и не подменять.
8. Не запускать новую production promotion и не менять публичный manifest до root-cause, owner QA и отдельного подтверждения владельца. Тестовые APK выдавать отдельно, как на Windows.
9. После настоящего OTA проверить аккаунт/данные, воспроизведение, Stop/Start, «Мою волну» и фон. Только затем закрывать A1-497/A1-498.

## 7. Запреты и статус

- Не трогать audio engine, Stop/Start, «Мою волну», Yandex hooks, auth, Windows, сайт/CMS вне необходимости для диагностики, оплату, расширение и другие продукты.
- Не создавать дополнительные пользовательские update channels, пароли или переключатели.
- Не merge в main без согласия владельца.
- PR #158 остаётся Draft/unmerged. Новая ветка A1-498 — отдельная рабочая ветка.
- **Recovery APK 24025627 собрана и подписана, но не установлена. Настоящего OTA пока нет. A1-497/A1-498 не закрыты.**
