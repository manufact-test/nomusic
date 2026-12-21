Привет. Продолжаем CELIKOM — **A1-498: починить реальный Android Update Center и довести OTA на HONOR 50**. Предыдущий чат сохранил состояние, изучил старый updater из прежней Android-сборки и подготовил безопасную диагностику. Не начинай с пересказа — подключись к GitHub и продолжай работу.

## Сначала прочитай документы

1. `docs/android/CELIKOM-A1-498-OTA-DIAGNOSTICS-OLD-UPDATE-CENTER-COMPARISON-AND-HANDOFF-20261221.md` — главный handoff, в нём точные факты, ветка, тесты, сравнение старого и нового updater и план.
2. `docs/android/CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md`
3. `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md`
4. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`

## Репозиторий и рабочая точка

- Repo: `manufact-test/nomusic`
- Текущая рабочая ветка: `fix/android-a1-498-ota-check-diagnostics-20261221`
- База ветки: head draft PR #158 `82757369121a7e31a4005580636275e23dce5ffa`
- Последний code/workflow commit: `6bfbbdce691f356ed63a00ec49d6f44b7553ad17`; последующие коммиты — docs-only. Перед новой работой обязательно перепроверить фактический branch HEAD.
- Диагностический source/test commit A1-498: `51f34e943f3274c3e336aa46b6ad300a1c87daa3`.
- Direct signer verification fix: `6a4663b46b0779198f45fcf50c30343b6b3aa3e7`.
- Pinned SDK apksigner runtime dependency: `6fad215d228a2cd8d5a253a978e03bb5555a7a51`.
- Private recovery build pipeline commit: `d2564de5a605ce4a8fabc6f152683fae125676b6`.
- Source/test CI: [50748722338](https://github.com/manufact-test/nomusic/actions/runs/50748722338), scope/docs CI [50749173125](https://github.com/manufact-test/nomusic/actions/runs/50749173125), enhanced diagnostic CI [50750721643](https://github.com/manufact-test/nomusic/actions/runs/50750721643) — SUCCESS.
- Direct Apksig source-only CI: [50760657129](https://github.com/manufact-test/nomusic/actions/runs/50760657129) SUCCESS (15 regression tests, scope/audio freeze, Java compile); owner validation [50760703397](https://github.com/manufact-test/nomusic/actions/runs/50760703397) SUCCESS. DEX packaging/runtime still pending.
- Owner-private recovery build: [50754473174](https://github.com/manufact-test/nomusic/actions/runs/50754473174) SUCCESS. Artifact ID `17417838807`; APK SHA-256 `2c39803f05e844971663722ed10dfa43c4baa8247ec389d92423332d5305f6fb`; versionCode 24025627; signer тот же постоянный CELIKOM. Screenshot shows U01-CERT; exact installed versionCode must still be confirmed in Android App info.
- PR #158 остаётся Draft/unmerged. Не merge без согласия владельца.

## Что происходит

До recovery на HONOR 50 была 24025625. Публичный stable manifest по-прежнему содержит 24025626. Пользователь открыл manifest на том же телефоне в Chrome: JSON загрузился по HTTPS, `enabled=true`, `channel=stable`, `versionCode=24025626`, package `pro.celikom.yandex.nativeclonelab`, signer/SHA/size совпадают с опубликованными.

После установки A1-498 diagnostic recovery пользователь прислал скриншот CELIKOM с точным сообщением **U01-CERT**: «Сертификат установленного CELIKOM не совпадает с ожидаемым». Это доказывает, что кнопка, native-проверка и callback до UI работают. Ошибка возникает до HTTP manifest. На экране также «Аккаунт · подключён»; это позитивный признак, но не полная проверка сохранности данных. VersionCode на скриншоте не виден — подтвердить в Android App info, что установлена 24025627 и что она поставлена поверх предыдущей версии без удаления/очистки данных. Реального OTA пока нет.

## Что уже подготовлено

В A1-498 первоначально были добавлены U01/U11–U17 diagnostics, watchdog 28 секунд и безопасные WebView Bridge breadcrumbs. Source/test CI 50748722338, scope/docs CI 50749173125 и усиленный diagnostic CI 50750721643 — SUCCESS.

**Root cause U01-CERT установлен точно.** В CELIKOM build wrapper использует LSPatch compatibility level 2 (`-l 2`, config `sigBypassLevel=2`). Pinned upstream LSPatch `SigBypass.java` перехватывает `ApplicationPackageManager.getPackageInfo()` и `PackageManager.getPackageArchiveInfo()`, затем заменяет signer-поля на `originalSignature` вложенного publisher APK. Старый `ensureSigner()` сравнивал этот подменённый сертификат с внешним signer CELIKOM `048d76e1…`; поэтому U01-CERT был ложным отказом нашего способа чтения подписи. Аналогичная ошибка была бы в проверке загруженного APK через `getPackageArchiveInfo()`.

**Исправление внесено в source:** `NativeOwnerUpdateCenter.java` проверяет APK через `com.android.apksig.ApkVerifier` из pinned Android SDK Build Tools 35.0.0 `lib/apksigner.jar`. Gradle module использует локальную runtime dependency `implementation(files(apksignerJar))`, без дополнительного Maven artifact. Установленный внешний APK берётся через `PackageManager.getApplicationInfo(PACKAGE,0).sourceDir`, скачанный — из staging-файла. PackageManager остаётся только источником package/version metadata. LSPatch signature compatibility не отключается; криптографическая проверка не ослабляется. Source-only CI [50760657129](https://github.com/manufact-test/nomusic/actions/runs/50760657129) и owner validation [50760703397](https://github.com/manufact-test/nomusic/actions/runs/50760703397) — SUCCESS. DEX packaging/runtime ещё pending.

Recovery APK 24025627 была собрана в [run 50754473174](https://github.com/manufact-test/nomusic/actions/runs/50754473174), private artifact ID `17417838807`, APK SHA `2c39803f05e844971663722ed10dfa43c4baa8247ec389d92423332d5305f6fb`. Скриншот U01-CERT подтверждает выполнение diagnostic UI; точный versionCode нужно подтвердить в Android App info.

**Не закрыто:** подтверждение DEX packaging/runtime Apksig в следующей private recovery, исправленная recovery APK, реальный запрос manifest внутри приложения, настоящая OTA-установка, сохранность данных и регрессии аудио/Stop/Start/«Моя волна»/фона.

## Старый updater — обязательно изучи как образец

Ветка `backup/android-update-center-0356-signed-20261030`, файл:
`android/native-companion/addon/src/pro/celikom/nativeprobe/identitydiag/UpdateCenter.java` (blob `64c5642255a26e1724787d5aec9c96c75e9f882c`).

Там кнопка была прямым native Android listener `check(true)`, а не WebView bridge. Проверка шла в ExecutorService, результат — через main Handler. Ручная проверка обходила шестичасовой cooldown; фоновая — JobScheduler. Network connect проверял HTTPS host, redirect=false, timeouts, Accept-Encoding; manifest и APK проверялись по package/version/signer/SHA/size, установка через PackageInstaller.Session. Сопутствующие `UpdateCheckJob.java` и `UpdateInstallReceiver.java` тоже изучи.

Сравни две реализации и найди, где ломается нынешний путь. Старые host `lemonchiffon-narwhal-791953.hostingersite.com`, package `pro.celikom.nativeprobe` и signer `67fe...` НЕ переносить: сейчас `celikom.com`, package `pro.celikom.yandex.nativeclonelab`, signer `048d76e1...`.

## Твоя работа — продолжать самостоятельно

1. Проверь актуальный HEAD и CI; прочитай главный A1-498 handoff, оба A1-497 документа и version ledger.
2. Убедись, что direct Apksig implementation полностью обходит именно LSPatch-shadowed signer fields, но не отключает LSPatch signature compatibility и не ослабляет проверку APK. Проверяй installed outer APK через `getApplicationInfo(PACKAGE,0).sourceDir`, staging APK — по его bytes через Apksig.
3. Source-only CI уже подтвердил Java compile и regression tests. В следующей согласованной private recovery build проверь DEX assertion: `com/android/apksig/ApkVerifier` + `getSignerCertificates` должны реально находиться в module DEX. Проверь frozen audio core/scope.
4. Подтверди на HONOR 50 точный установленный versionCode и что recovery была установлена поверх прежнего приложения без uninstall/clear data. Не проси владельца запускать SSH-команды.
5. До новой APK согласуй version chain. Ранее были одобрены 24025627 recovery → 24025628 stable. Если 24025627 уже установлена, предлагаемая следующая последовательность: **24025628 private recovery → 24025629 stable**. Не меняй builder allowlist и не запускай сборку до отдельного подтверждения владельца. 24025626 immutable, live manifest не менять.
6. После согласования собери private recovery с новым versionCode, тем же package и постоянным signer, UPDATE_EXISTING only. Не использовать старый A1-497 workflow, привязанный к 24025626.
7. После установки исправленной recovery проверь, что локальная подпись проходит и Java HTTPS path реально получает manifest. Затем подготовь следующий stable candidate и проведи настоящий OTA через кнопку CELIKOM, не вручную через APK installer.
8. После OTA проверь аккаунт/данные, воспроизведение, Stop/Start, «Мою волну» и фоновую работу.
9. Не трогай музыку, Stop/Start, «Мою волну», Windows, оплату, расширение и остальное приложение. Не merge PR #158 и не закрывай задачу до реального OTA.

Работай большими законченными блоками через подключённые GitHub и Floki. Не присылай владельцу команды для SSH по одной. Никаких заявлений «готово», пока на HONOR не прошёл реальный OTA.
