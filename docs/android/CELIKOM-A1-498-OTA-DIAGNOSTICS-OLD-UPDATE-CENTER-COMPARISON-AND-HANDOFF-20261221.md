# CELIKOM A1-498 — диагностика Android Update Center, старый updater и передача следующему чату
Дата: 21.12.2026

## 0. Новая контрольная точка — U01-APK-SOURCE исправлен в новой private recovery 24025628

- Предыдущая private recovery 24025628: [run 50764766621](https://github.com/manufact-test/nomusic/actions/runs/50764766621), artifact ID `17422787224`, APK SHA-256 `7b322eaadd71bb4d2abd487a90e88a2f9cff31e4fff31546c3e55636e3394898`. Именно на ней пользователь получил текущий скриншот **U01-APK-SOURCE**; на экране аккаунт подключён, кнопка проверки и UI работают.
- **Точная причина U01-APK-SOURCE найдена:** LSPatch v1.2 в `LSPApplication.java` намеренно переписывает process `ApplicationInfo.sourceDir` и `publicSourceDir` на кэш оригинального publisher APK под `cache/lspatch/origin`. Старый путь через `PackageManager.getApplicationInfo()` в процессе CELIKOM возвращал этот shadow/origin APK. Наш guard правильно отказался проверять его как внешний CELIKOM APK. Это не ошибка HTTPS, CDN или скачивания APK с сайта.
- **Исправление внесено:** `NativeOwnerUpdateCenter.java` теперь запрашивает installed `ApplicationInfo` напрямую у системного `IPackageManager` через Binder (`ServiceManager.getService("package")` + `IPackageManager.Stub.asInterface`), используя `HiddenApiBypass 6.1`. Полученный системный outer APK затем проверяется независимым `com.android.apksig.ApkVerifier`; staging APK по-прежнему проверяется по своим bytes. LSPatch compatibility не отключается, signer pin и криптографическая проверка не ослабляются.
- Первая попытка добавить `HiddenApiBypass 6.2` остановилась на AAR metadata: она требует compileSdk 37, а CELIKOM фиксирован на SDK 35. Run [50769568690](https://github.com/manufact-test/nomusic/actions/runs/50769568690) не создал APK. Зависимость закреплена на `6.1`, собранную для SDK 35; повышать весь Android SDK не пришлось.
- Source-only/regression CI [50770744051](https://github.com/manufact-test/nomusic/actions/runs/50770744051) — **SUCCESS**. Полная private recovery build [50770744045](https://github.com/manufact-test/nomusic/actions/runs/50770744045) — **SUCCESS**.
- **Последняя исправленная recovery 24025628:** artifact ID `17424582679`, имя `celikom-a1-498-24025628-owner-private-recovery`; APK `CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025628`; versionName `2025.10.4 #120.1gpr`; размер `72,536,102` bytes; SHA-256 `1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922`.
- Независимая CI-проверка подтвердила постоянный owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`, fresh install forbidden. Module DEX assertions подтверждают наличие `ApkVerifier`, `getSignerCertificates` и `org/lsposed/hiddenapibypass/HiddenApiBypass`. ZIP и все четыре SHA256SUMS проверены после скачивания; локальная SHA APK совпала с provenance.
- CI не трогал HONOR 50: native runtime, OTA, сохранность account/data, audio, Stop/Start, «Моя волна» и background **не тестировались**. Public feed/release не менялись; stable manifest 24025626 immutable.
- Новый artifact `17424582679` **заменяет предыдущий artifact `17422787224`** при том же versionCode 24025628. Для установки использовать только новый SHA выше.
- Следующий шаг: установить новую recovery 24025628 поверх предыдущей 24025628 (same versionCode, same package, same persistent signer). Не удалять приложение и не очищать данные. Если Android не принимает установку поверх той же версии — остановиться и прислать ошибку; не делать uninstall. После установки проверить Update Center. Если local signer check проходит и HTTPS manifest доступен, ожидаемый ответ — «последняя версия», поскольку public stable manifest 24025626 ниже установленной 24025628.
- Только после успешной проверки local signer + Java HTTPS manifest path готовить stable 24025629 через отдельный protected release gate. Никакой публикации без отдельного подтверждения владельца.

A1-498 остаётся открытой до настоящего OTA на HONOR 50 и проверки сохранности данных/аккаунта/аудио. Не менять public stable manifest 24025626.


## 1. Текущий факт на HONOR 50

Последний скриншот CELIKOM от владельца показывает `U01-APK-SOURCE` после установки предыдущей recovery 24025628; аккаунт отображается как подключённый. Ошибка возникает до HTTP manifest: приложение не смогло получить системный outer APK path. Это отличается от более раннего U01-CERT на 24025627 и теперь исправлено через direct system Binder lookup в новом artifact 17424582679.

Пользователь также открыл на том же HONOR 50 в Chrome:

`https://celikom.com/updates/android/a1-stable.json`

Скриншот от 21.12.2026 10:03 показывает, что телефон **получил JSON по HTTPS**. В теле видны:
- `enabled: true`, `channel: "stable"`, `schemaVersion: 1`;
- `versionCode: 24025626`, `versionName: "24025626"`;
- package `pro.celikom.yandex.nativeclonelab`;
- signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`;
- size `72097830`, APK SHA-256 `7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78`;
- immutable APK URL `https://celikom.com/releases/android/a1/24025626-7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78.apk`.

Это доказывает доступность manifest через мобильный Chrome. Это **не** доказывает, что Java `HttpsURLConnection` внутри приложения получает тот же ответ, и не доказывает успешный запрос из приложения.

После установки диагностической recovery на HONOR 50 пользователь видит точное сообщение «Сертификат установленного CELIKOM не совпадает с ожидаемым (U01-CERT)». Это подтверждает, что кнопка, native-проверка и callback до UI работают. Сетевой запрос ещё не запускался, поскольку локальный signer check завершался раньше. На скриншоте также отображается «Аккаунт · подключён», но это не заменяет полную проверку сохранности данных. Реального OTA пока не было. **Задача открыта.**

Ранее Floki access-log aggregate [50689432465](https://github.com/manufact-test/nomusic/actions/runs/50689432465) был снят **до** того, как пользователь открыл manifest в Chrome. Его вывод «нет запроса с телефона» не противоречит новому скриншоту: это более ранний временной срез. Не использовать старый aggregate как доказательство, что HONOR не обращался к серверу после 10:03.

## 2. Production и неизменяемые границы

- Публичный stable feed уже содержит 24025626 и остаётся опубликованным: `https://celikom.com/updates/android/a1-stable.json`.
- Публичная generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- Внешний HTTPS audit [50689284290](https://github.com/manufact-test/nomusic/actions/runs/50689284290) подтвердил HTTP 200/TLS/no redirect, поля manifest, APK HEAD 200 и Windows download HEAD 200.
- До recovery на HONOR 50 была 24025625. Скриншот U01-CERT показывает выполнение A1-498 diagnostic code; точный versionCode после ручной установки recovery на самом скриншоте не виден и должен быть подтверждён в Android App info. 24025626 не устанавливать вручную и не пересобирать.
- MAIN/GOLD Android остаётся 24025620. PR #158 остаётся Draft и не слит. Ничего не менять в Windows, музыке, Stop/Start, «Моей волне», авторизации, оплате, расширении и других продуктах.
- Не менять live manifest и не запускать новую production promotion без отдельного полного release gate и согласия владельца.

## 3. Что установлено в текущем коде

Исходники 24025625 (ref `7247e8676ff50e56be699b326f5c5cc898ec4220`) и signed 24025626 (source commit `06369db6f999e1c9eec37309dd74d5b6e779b06f`) содержат один и тот же blob `NativeOwnerUpdateCenter.java`: `b1e9f9e4ddb6feaf3cb693daec834ee832faf2e2`. Следовательно, публикация 24025626 не могла исправить сам механизм проверки.

В исходном `check()` порядок такой:
1. `ensureSigner(app)` — локально проверяется package и signer установленного приложения.
2. Только затем `readOffer(app)` — HTTPS запрос к manifest.
3. Любое исключение поглощается единым текстом «Не удалось проверить обновления. Попробуйте позже», без указания этапа и типа ошибки.

U01-CERT подтвердил отказ именно до сетевого запроса, а сравнение исходников установило его точную причину: текущий LSPatch wrapper задаёт compatibility level 2; в pinned upstream `SigBypass.java` этот режим перехватывает `ApplicationPackageManager.getPackageInfo()` и `PackageManager.getPackageArchiveInfo()`, затем подменяет `PackageInfo.signatures/signingInfo` на `originalSignature` из metadata LSPatch. Старый updater считывал signer именно через эти методы. Следовательно, он видел подпись вложенного publisher APK, а сравнивал с внешним CELIKOM signer. U01-CERT — ложный отказ из-за несовместимости способа чтения подписи с LSPatch, а не установленный факт повреждённого сертификата APK.

UI работает через мост:
- `UPDATE_JS` вызывает `window.Celikom.post("update-check", ...)`;
- `NativeCelikomWebPanel.dispatch()` обрабатывает `case "update-check"` и вызывает `updateCenter.check()`;
- native callback отправляет `update-state` через `window.celikomNativeResult(...)`.
- Скриншот U01-CERT на HONOR 50 подтвердил, что именно этот путь сейчас проходит: кнопка → `window.Celikom` → dispatch → native signer check → callback → UI. Следовательно, Bridge/callback не является причиной текущего U01-CERT; не переписывать его без новой device evidence.

## 4. Что уже сделано в A1-498

Отдельная ветка создана от head draft PR #158:
- Branch: `fix/android-a1-498-ota-check-diagnostics-20261221`
- Frozen base: `82757369121a7e31a4005580636275e23dce5ffa`
- APK source/workflow commit для последней исправленной recovery: `f9ea9df1635d41d3c69d4185c0fc353e94841bc5`; signed APK provenance binds exactly to this source commit. Subsequent commits may be docs-only; recheck actual branch HEAD before code changes. Subsequent commits may be docs-only; recheck current branch HEAD before more changes.
- Диагностический source/test commit: `51f34e943f3274c3e336aa46b6ad300a1c87daa3`.
- Direct signer verification fix: `6a4663b46b0779198f45fcf50c30343b6b3aa3e7`.
- Pinned SDK apksigner runtime dependency: `6fad215d228a2cd8d5a253a978e03bb5555a7a51`.
- Private recovery build pipeline commit: `d2564de5a605ce4a8fabc6f152683fae125676b6`; этот commit собран в run 50754473174. Последующие docs/CI commits не меняли audio core; перед следующей работой сверить branch HEAD.

Изменения разделены на product diagnostics и owner-private build support:
1. `NativeOwnerUpdateCenter.java` — signer проверки установленного и загруженного APK переведены с PackageManager signingInfo на прямую криптографическую проверку APK через `ApkVerifier`. Для установленного пакета используется `systemApplicationInfo(PACKAGE)`: прямой Binder запрос к системному `IPackageManager` с `HiddenApiBypass 6.1`, чтобы получить outer `base.apk`, а не LSPatch `cache/lspatch/origin`. Package/version metadata, HTTPS manifest, SHA-256 и системный PackageInstaller остаются проверяемыми.
2. `app/build.gradle.kts` — добавлен локальный runtime dependency на pinned SDK `build-tools/35.0.0/lib/apksigner.jar`; в нём находится `com.android.apksig.ApkVerifier`. Source CI компилирует updater против этого jar; фактическое попадание классов в DEX проверит только следующая private recovery build.
3. `test_a1_497_private_owner_update.py`, `test_a1_498_ota_diagnostics.py`, `test_a1_498_prebuild_gate.py` — regression tests запрещают PackageManager signer spoof path и фиксируют direct Apksig verifier.
4. `NativeCelikomWebPanel.java` — кнопка сразу реагирует, watchdog 28 секунд не снимается промежуточным `checking`; безопасные breadcrumbs Bridge receive/dispatch, native callback и `evaluateJavascript`. U01-CERT screenshot confirms callback reaches UI.
5. Owner-private build support: `owner_2025_lspatch2_namespaced_clone_arm13.py` (разрешён только branch/version 24025628), `owner_phone_diagnostic_artifact.py` (artifact label 428), `test_owner_build_only_artifact.py`, `a1_498_prebuild_gate.py`, `test_a1_498_prebuild_gate.py` и `.github/workflows/android-a1-498-owner-recovery.yml`.
6. Private build workflow сначала получает и проверяет pinned XAPK в отдельном scoped source-fetch job; ARM64 build job имеет только `contents:read`. Итог загружается только как private Actions Artifact. Stable manifest/release не меняются.
7. Scope gate проверяет точный allowlist путей и неизменность frozen audio core. Музыкальная система и аудиоядро не менялись.
8. Source-only CI [50760657129](https://github.com/manufact-test/nomusic/actions/runs/50760657129) SUCCESS: 15 regression tests, scope/audio freeze и Java compile against pinned SDK apksigner.jar. Owner validation [50760703397](https://github.com/manufact-test/nomusic/actions/runs/50760703397) SUCCESS. Full module DEX packaging/runtime pending; следующий owner build должен подтвердить наличие Apksig в DEX.

Коды диагностики:
- **U01-PKG / U01-NOT-FOUND / U01-LOOKUP / U01-INFO** — package identity или путь к установленному приложению;
- **U01-SYSTEM / U01-SYSTEM-LOOKUP** — системный PackageManager Binder service недоступен или не удалось получить системные ApplicationInfo;
- **U01-SYSTEM / U01-SYSTEM-LOOKUP** — системный PackageManager Binder service недоступен или не удалось получить системные ApplicationInfo;
- **U01-APK-PATH / U01-APK-SOURCE / U01-APK-FILE / U01-APK-SIGNATURE** — нельзя прочитать внешний установленный APK или криптографически проверить его подпись;
- **U01-SIGNER-COUNT / U01-DIGEST / U01-CERT / U01-OTHER** — неверное число signer-сертификатов, ошибка digest или реальное несовпадение signer после прямой проверки APK;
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

Owner-private recovery 24025627 [50754473174](https://github.com/manufact-test/nomusic/actions/runs/50754473174) дала исторический U01-CERT (LSPatch level-2 signer spoof). Recovery 24025628 [50764766621](https://github.com/manufact-test/nomusic/actions/runs/50764766621) затем показала U01-APK-SOURCE из-за LSPatch origin path rewrite. Исправление прямого system IPackageManager Binder lookup + HiddenApiBypass 6.1 прошло source CI [50770744051](https://github.com/manufact-test/nomusic/actions/runs/50770744051) и полную private recovery build [50770744045](https://github.com/manufact-test/nomusic/actions/runs/50770744045). Последний artifact ID 17424582679, SHA 1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922. Device runtime and OTA remain pending.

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
2. Root cause U01-CERT уже найден: LSPatch level 2 подменяет signer-поля в PackageManager. Не возвращать старый `getPackageInfo(..., signingFlag())` / `getPackageArchiveInfo(..., signingFlag())`.
3. Direct Apksig + system Binder source fix and source-only CI PASS ([50770744051](https://github.com/manufact-test/nomusic/actions/runs/50770744051)); actual module DEX packaging PASS in signed recovery run [50770744045](https://github.com/manufact-test/nomusic/actions/runs/50770744045): `com/android/apksig/ApkVerifier`, `getSignerCertificates` and `org/lsposed/hiddenapibypass/HiddenApiBypass` are packaged. Runtime on HONOR 50 remains untested.
4. Bridge path на HONOR 50 уже доказал прохождение кнопки → native check → callback → UI: на устройстве показан U01-CERT. Не переписывать WebView Bridge без новой device evidence; сохранить regression tests и watchdog.
5. На телефоне установлена предыдущая recovery 24025628 (artifact 17422787224, SHA 7b322eaadd71bb4d2abd487a90e88a2f9cff31e4fff31546c3e55636e3394898), на ней получен U01-APK-SOURCE. Новая recovery 24025628 (artifact 17424582679, SHA 1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922) имеет тот же versionCode и signer; установить поверх, без uninstall/clear data. Если Android отклоняет same-version replacement — остановиться, не удалять приложение.
6. Version chain: **24025628 private recovery → 24025629 stable**. Два private artifacts с одинаковым versionCode существуют; использовать только последний artifact ID 17424582679 / SHA 1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922. 24025626 immutable, live manifest не менять.
7. Новая private recovery 24025628 уже собрана. Следующий шаг — same-version UPDATE_EXISTING install на HONOR 50 и проверка локальной подписи + Java HTTPS manifest path. При stable 24025626 ожидается «последняя версия», если запрос успешен.
8. Только после этого подготовить stable candidate, получить отдельный GO на публикацию и провести настоящий OTA через кнопку CELIKOM — не вручную через APK installer. После OTA проверить аккаунт/данные, воспроизведение, Stop/Start, «Мою волну» и фоновую работу.

Публичный stable manifest не менять и production promotion не запускать без отдельного подтверждения владельца. PR #158 не merge; A1-497/A1-498 не закрывать до настоящего OTA и полного device QA.

## 7. Запреты и статус

- Не трогать audio engine, Stop/Start, «Мою волну», Yandex hooks, auth, Windows, сайт/CMS вне необходимости для диагностики, оплату, расширение и другие продукты.
- Не создавать дополнительные пользовательские update channels, пароли или переключатели.
- Не merge в main без согласия владельца.
- PR #158 остаётся Draft/unmerged. Новая ветка A1-498 — отдельная рабочая ветка.
- **U01-CERT** был исторически воспроизведён на recovery 24025627; **U01-APK-SOURCE** — на следующей recovery 24025628. Причина второго кода доказана: LSPatch переписывает in-process ApplicationInfo sourceDir на origin cache. Direct system IPackageManager Binder fix + HiddenApiBypass 6.1 собраны в private recovery 24025628 (artifact 17424582679), source CI и DEX assertions PASS. HONOR 50 runtime check и настоящий OTA ещё не проведены. A1-497/A1-498 не закрыты.
