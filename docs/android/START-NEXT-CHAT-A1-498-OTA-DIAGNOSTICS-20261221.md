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
- APK source/workflow commit: `c3a4a03207fab595380f39fcca65347a9179843f`; signed APK provenance binds exactly to this commit.
- Latest docs-only branch HEAD: `ad357542c1c4437da7453f4ea2b0e123f0cd3058`; before further code changes, recheck actual branch HEAD.
- Диагностический source/test commit A1-498: `51f34e943f3274c3e336aa46b6ad300a1c87daa3`.
- Direct signer verification fix: `6a4663b46b0779198f45fcf50c30343b6b3aa3e7`.
- Pinned SDK apksigner runtime dependency: `6fad215d228a2cd8d5a253a978e03bb5555a7a51`.
- Private recovery build pipeline commit: `d2564de5a605ce4a8fabc6f152683fae125676b6`.
- Source/test CI: [50748722338](https://github.com/manufact-test/nomusic/actions/runs/50748722338), scope/docs CI [50749173125](https://github.com/manufact-test/nomusic/actions/runs/50749173125), enhanced diagnostic CI [50750721643](https://github.com/manufact-test/nomusic/actions/runs/50750721643) — SUCCESS.
- Direct Apksig source-only CI: [50760657129](https://github.com/manufact-test/nomusic/actions/runs/50760657129) SUCCESS (15 regression tests, scope/audio freeze, Java compile); owner validation [50760703397](https://github.com/manufact-test/nomusic/actions/runs/50760703397) SUCCESS.
- First 24025628 attempt [50763301732](https://github.com/manufact-test/nomusic/actions/runs/50763301732) safely stopped before APK export due a mistyped configured certificate fingerprint; source, module and DEX checks passed. Workflow now uses the owner certificate variable as the single source for both expected fingerprints.
- **Successful corrected recovery build:** [50764766621](https://github.com/manufact-test/nomusic/actions/runs/50764766621) SUCCESS. Artifact ID `17422787224`; APK `CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY.apk`; versionCode `24025628`; size `72,527,910`; SHA-256 `7b322eaadd71bb4d2abd487a90e88a2f9cff31e4fff31546c3e55636e3394898`; signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. CI confirms `UPDATE_EXISTING`, fresh install forbidden, and Apksig classes packaged in DEX. No device runtime or OTA tested yet.
- Owner-private recovery [50754473174](https://github.com/manufact-test/nomusic/actions/runs/50754473174) SUCCESS: artifact ID `17417838807`, versionCode 24025627, SHA-256 `2c39803f05e844971663722ed10dfa43c4baa8247ec389d92423332d5305f6fb`, постоянный CELIKOM signer. Пользователь установил именно эту последнюю переданную APK и прислал U01-CERT screenshot; не переспрашивать, что установлено.
- PR #158 остаётся Draft/unmerged. Не merge без согласия владельца.

## Что происходит

До recovery на HONOR 50 была 24025625. Публичный stable manifest по-прежнему содержит 24025626. Пользователь открыл manifest на том же телефоне в Chrome: JSON загрузился по HTTPS, `enabled=true`, `channel=stable`, `versionCode=24025626`, package `pro.celikom.yandex.nativeclonelab`, signer/SHA/size совпадают с опубликованными.

После установки recovery 24025627 пользователь прислал скриншот CELIKOM с точным сообщением **U01-CERT**. Это доказывает, что кнопка, native-проверка и callback до UI работают; ошибка возникает до HTTP manifest. На экране также «Аккаунт · подключён». Пользователь подтвердил, что поставил последнюю переданную recovery APK; повторно выяснять установленную версию не нужно. Реального OTA пока нет.

## Что уже подготовлено

В A1-498 первоначально были добавлены U01/U11–U17 diagnostics, watchdog 28 секунд и безопасные WebView Bridge breadcrumbs. Source/test CI 50748722338, scope/docs CI 50749173125 и усиленный diagnostic CI 50750721643 — SUCCESS.

**Root cause U01-CERT установлен точно.** В CELIKOM build wrapper использует LSPatch compatibility level 2 (`-l 2`, config `sigBypassLevel=2`). Pinned upstream LSPatch `SigBypass.java` перехватывает `ApplicationPackageManager.getPackageInfo()` и `PackageManager.getPackageArchiveInfo()`, затем заменяет signer-поля на `originalSignature` вложенного publisher APK. Старый `ensureSigner()` сравнивал этот подменённый сертификат с внешним signer CELIKOM `048d76e1…`; поэтому U01-CERT был ложным отказом нашего способа чтения подписи. Аналогичная ошибка была бы в проверке загруженного APK через `getPackageArchiveInfo()`.

**Исправление внесено в source:** `NativeOwnerUpdateCenter.java` проверяет APK через `com.android.apksig.ApkVerifier` из pinned Android SDK Build Tools 35.0.0 `lib/apksigner.jar`. Gradle module использует локальную runtime dependency `implementation(files(apksignerJar))`, без дополнительного Maven artifact. Установленный внешний APK берётся через `PackageManager.getApplicationInfo(PACKAGE,0).sourceDir`, скачанный — из staging-файла. PackageManager остаётся только источником package/version metadata. LSPatch signature compatibility не отключается; криптографическая проверка не ослабляется. Source-only CI [50760657129](https://github.com/manufact-test/nomusic/actions/runs/50760657129) и owner validation [50760703397](https://github.com/manufact-test/nomusic/actions/runs/50760703397) — SUCCESS. DEX packaging/runtime ещё pending.

Recovery APK 24025627 была собрана в [run 50754473174](https://github.com/manufact-test/nomusic/actions/runs/50754473174), private artifact ID `17417838807`, APK SHA `2c39803f05e844971663722ed10dfa43c4baa8247ec389d92423332d5305f6fb`. Скриншот U01-CERT подтверждает выполнение diagnostic UI; точный versionCode нужно подтвердить в Android App info.

**Не закрыто:** private recovery 24025628 и DEX packaging/runtime Apksig, успешный Java HTTPS manifest check внутри приложения, настоящая OTA-установка на stable 24025629, сохранность данных и регрессии аудио/Stop/Start/«Моя волна»/фона.

## Старый updater — обязательно изучи как образец

Ветка `backup/android-update-center-0356-signed-20261030`, файл:
`android/native-companion/addon/src/pro/celikom/nativeprobe/identitydiag/UpdateCenter.java` (blob `64c5642255a26e1724787d5aec9c96c75e9f882c`).

Там кнопка была прямым native Android listener `check(true)`, а не WebView bridge. Проверка шла в ExecutorService, результат — через main Handler. Ручная проверка обходила шестичасовой cooldown; фоновая — JobScheduler. Network connect проверял HTTPS host, redirect=false, timeouts, Accept-Encoding; manifest и APK проверялись по package/version/signer/SHA/size, установка через PackageInstaller.Session. Сопутствующие `UpdateCheckJob.java` и `UpdateInstallReceiver.java` тоже изучи.

Сравни две реализации и найди, где ломается нынешний путь. Старые host `lemonchiffon-narwhal-791953.hostingersite.com`, package `pro.celikom.nativeprobe` и signer `67fe...` НЕ переносить: сейчас `celikom.com`, package `pro.celikom.yandex.nativeclonelab`, signer `048d76e1...`.

## Твоя работа — продолжать самостоятельно

1. Проверь актуальный HEAD и CI; прочитай главный A1-498 handoff, оба A1-497 документа и version ledger.
2. Убедись, что direct Apksig implementation полностью обходит именно LSPatch-shadowed signer fields, но не отключает LSPatch signature compatibility и не ослабляет проверку APK. Проверяй installed outer APK через `getApplicationInfo(PACKAGE,0).sourceDir`, staging APK — по его bytes через Apksig.
3. DEX assertion уже PASS в recovery run 50764766621: `com/android/apksig/ApkVerifier` + `getSignerCertificates` находятся в module DEX. Scope/audio freeze PASS. Теперь требуется runtime-проверка на HONOR 50.
4. Предыдущая private recovery 24025627 уже установлена пользователем; не задавай этот вопрос повторно. Следующая 24025628 должна быть UPDATE_EXISTING, same package/signer, no uninstall/clear data.
5. Version chain согласована: **24025628 private recovery → 24025629 stable**. Recovery 24025628 уже собрана и подписана; артефакт ID 17422787224, SHA 7b322eaadd71bb4d2abd487a90e88a2f9cff31e4fff31546c3e55636e3394898. 24025626 immutable, live manifest не менять.
6. Передай пользователю готовую private recovery 24025628 для in-place установки поверх 24025627. Не использовать старый A1-497 workflow, привязанный к 24025626.
7. После установки исправленной recovery проверь, что локальная подпись проходит и Java HTTPS path реально получает manifest. Затем подготовь следующий stable candidate и проведи настоящий OTA через кнопку CELIKOM, не вручную через APK installer.
8. После OTA проверь аккаунт/данные, воспроизведение, Stop/Start, «Мою волну» и фоновую работу.
9. Не трогай музыку, Stop/Start, «Мою волну», Windows, оплату, расширение и остальное приложение. Не merge PR #158 и не закрывай задачу до реального OTA.

Работай большими законченными блоками через подключённые GitHub и Floki. Не присылай владельцу команды для SSH по одной. Никаких заявлений «готово», пока на HONOR не прошёл реальный OTA.
