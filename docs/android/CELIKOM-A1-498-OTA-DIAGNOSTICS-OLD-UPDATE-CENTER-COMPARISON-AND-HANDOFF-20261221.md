## OWNER AUTHORIZATION RECEIVED — MAIN/STABLE OTA TEST, 21.12.2026

- Owner clarified the operating model: while CELIKOM has one user, test the real main/stable OTA path directly. Do not keep asking for public-vs-private release authorization for this one-user validation. Future multi-user workflow: build a separate test APK, owner installs manually and tests, then after explicit acceptance promote the checked build to main and owner signs/approves the release.
- Owner authorized proceeding with the current `24025629` candidate through the main/stable OTA test path. Exact candidate remains SHA-256 `59bfccff9fe05d91cf721e71e58c112919c2d2c409ec56b08fec1ffefe7e1228`, versionCode `24025629`, source run `50803471921`, source commit `931d9100356fda7ccea0119e665ad077b7a6057c`.
- Promotion request updated at commit `3aa15725554b431692add346d6c0b7080892cb0e`. Protected workflow run [50811633469](https://github.com/manufact-test/nomusic/actions/runs/50811633469): preflight job PASSED; publication job is WAITING at required GitHub Environment `android-stable-production` owner approval.
- Next action is not another product decision: owner must click **Review deployments → Approve and deploy** for environment `android-stable-production` in that run. This records the exact preverified SHA on `main`; no rebuild occurs. Floki root publisher then independently checks the exact APK and root-owned receipt before changing the public stable feed.
- Current public stable is still `24025626`; no new public manifest or APK has been published yet. Do not say OTA is live until Floki root publication and external HTTPS readback are verified. Then test HONOR 50 from the app: detect → download → SHA/signature → installer → launch/data/audio.

---
## SUPERSEDING CURRENT STATE — 21.12.2026: 24025629 BUILT + EXACT SIGNED VERIFICATION + PRIVATE SPOOL STAGE

- UI-only polish from A1-498 is included in the release candidate: full-width updater status text and reduced top spacing in Update, Account/login, Support and Promo panels. No audio/player/account backend changes.
- Candidate APK: `CELIKOM-A1-497-24025629-UPDATE-CENTER-OWNER-CANDIDATE.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025629`; size `72,536,102` bytes; SHA-256 `59bfccff9fe05d91cf721e71e58c112919c2d2c409ec56b08fec1ffefe7e1228`; persistent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Exact source commit: `931d9100356fda7ccea0119e665ad077b7a6057c` on `feature/android-main-update-center-20261220`. Build run [50803471921](https://github.com/manufact-test/nomusic/actions/runs/50803471921) — SUCCESS; private artifact ID `17438544384`.
- Independent APK/manifest/certificate verification run [50804567900](https://github.com/manufact-test/nomusic/actions/runs/50804567900) — SUCCESS; unpublished metadata artifact ID `17438154293`.
- Owner-only CI spool staging run [50804812803](https://github.com/manufact-test/nomusic/actions/runs/50804812803) — SUCCESS. This is CI-runner staging only, **not Floki root publication and not public release**.
- Build provenance deliberately states `native_runtime_tested=false`, `audio_or_account_tested=false`, `owner_phone_touched=false`, `binary_published=false`, `product_release=false`. This is expected: the next physical acceptance must be performed on HONOR 50 via in-app OTA.
- HONOR 50 remains on R4 `24025628`. Candidate `24025629` is the next monotonic version. Public stable manifest remains `24025626`; no public APK/feed/site change has occurred. PR #158 remains Draft/unmerged; MAIN/GOLD `24025620` unchanged.
- **Important channel rule:** the app has one user-facing stable OTA endpoint, `/updates/android/a1-stable.json`; no private OTA feed exists. To make HONOR 50 see the candidate in-app, `24025629` must be promoted to the public stable channel. That means the update becomes available to all compatible users, not only HONOR 50. No promotion request has been created and no publication is authorized yet.

## Next action — owner decision

Ask the owner to explicitly confirm public stable promotion of exact candidate `24025629` / SHA `59bfccff...`. After confirmation, create `.github/release/android-a1-497-promotion-request.json` with `baseline_24025625_ui_checked=true` and `ota_test_after_promotion=true`; run protected preflight; the owner must approve the `android-stable-production` GitHub environment. Only after that does the Floki root publisher publish the exact preverified bytes and manifest. Then perform the actual HONOR 50 in-app check → download → SHA/signature verification → Android installer. Never install this candidate manually.

---
# CURRENT STATE — 21.12.2026: R4 DIAGNOSTICS PASS + ANDROID PANEL UI POLISH

**This section supersedes earlier waiting-for-R4 instructions below.**

- HONOR 50 R4 (`A1498_R4_20261221`, versionCode `24025628`) is installed and its diagnostic TXT has been received and analyzed. The system signer check passed (`PIN_MATCH`), stable feed returned HTTP 200, manifest validation completed, the result was `LATEST / NOT_NEWER` because immutable public stable is `24025626`, and the native result reached the WebView callback. Two manual check cycles completed successfully. This proves the check path, not an actual OTA download/install.
- The owner requested small UI corrections to include in the next release candidate and use the real OTA flow to test download/install. Scope is presentation-only: no audio, account backend, updater protocol, or release feed changes.
- `NativeCelikomWebPanel.java` received a CSS-only addition at the end of `MOBILE_CSS`: updater status paragraph stretches to the full available row (`width:100%`, no max-width, normal word wrapping; no font-size change); expanded Update, Account/login, Support, and Promo panels use a 4px summary/content gap; Update/Support content top padding is 6px instead of 12px; Account content top padding is 2px instead of 4px; Promo form/note and Promo card top spacing are reduced. Benefits/Friends spacing is intentionally untouched.
- Regression coverage was added to `android/native-yandex-hooklab/ci/test_a1_498_ota_diagnostics.py` for the targeted selectors, compact spacing and full-width update status.
- UI CSS change commit: `dac7b8c1b23f80015c5188134e07d0481974c3a2`; regression-test commit: `57c3fea141c20a6be440791e83ba0d65af296351`. Documentation-only follow-up commits were added afterward. Source-only CI run [50798199752](https://github.com/manufact-test/nomusic/actions/runs/50798199752) — SUCCESS. Owner recovery validation run [50798199709](https://github.com/manufact-test/nomusic/actions/runs/50798199709) — SUCCESS; its source-fetch and APK-build jobs were SKIPPED, so no APK was built by these runs.
- Device visual verification of the new CSS is still pending. No new release APK has been built. Public stable manifest `24025626` remains immutable; `24025629` has not been built or published. No live feed, APK hosting or production release configuration was changed. PR #158 remains Draft/unmerged.

## Next work

1. Prepare the release-candidate source using the UI polish above and the proven R4 OTA check path. Confirm the exact build source, version chain (`24025628` installed → candidate `24025629`), signer, package, manifest and rollback constraints before building.
2. Keep the candidate private until the release gate is explicitly approved. The owner's request authorizes preparing the candidate and testing the intended OTA flow, but **does not authorize changing the public stable manifest or publishing the APK** without a separate explicit GO.
3. Once the release gate is approved, test the actual in-app flow on HONOR 50: offer appears → download → SHA/signature verification → Android system installer → update over the existing installation. Never uninstall or clear app data.
4. After installation, verify account/data retention, playback, Stop/Start, «Мою волну» and background operation. Only then consider A1-497/A1-498 closure or PR #158 merge.

---
# CELIKOM A1-498 — диагностика Android Update Center, старый updater и передача следующему чату
Дата: 21.12.2026

## 0.3. HONOR 50 R3 diagnostic — root cause confirmed (HISTORICAL; R4 build result in 0.4)

### R3 device result

- Диагностический файл владельца: `CELIKOM-A1-Diagnostics-1797850966269.txt`. На скриншоте UI отображает `U01-CERT`.
- Build marker: `A1498_R3_20261221` — ACTIVE. R3 действительно установлена.
- System Package Manager raw/absolute path: `DATA_APP`; canonical path: `LSPATCH_ORIGIN`. Дополнительные process `sourceDir/publicSourceDir` также классифицируются как `LSPATCH_ORIGIN`.
- `APK_FILE_STATE=READABLE_VALID`; `APK_FILE_CHECK=PASS`; `APKSIG=PASS / ONE_SIGNER`; затем `SIGNER_CHECK=FAIL / CERT_MISMATCH`.
- `FEED_HTTP` отсутствует: HTTPS manifest не запрашивался, отказ произошёл раньше.
- Native report: `ERROR / UI_QUEUE`; WebView callback: `QUEUED` → `EVALUATE_STARTED` → `EVALUATE_COMPLETED` с причиной `ERROR`. Bridge, dispatch и callback исправны; UI правильно показывает полученную ошибку.

### Confirmed root cause

- В сборке закреплён LSPatch v1.2, `sigBypassLevel=2`. Конфигурация сборщика подтверждает level 2. Исходный `SigBypass` включает нативный `openat` hook и перенаправляет чтение patched APK на cached publisher-origin APK.
- R3 сохранила корректный raw путь `/data/app`, но `ApkVerifier.Builder(File)` открывает файл через native file I/O. LSPatch перенаправляет фактическое чтение на оригинальный APK издателя.
- Поэтому `APKSIG=PASS` означает, что криптографически валиден прочитанный publisher APK; это не подтверждает CELIKOM outer signer. Следующее сравнение с постоянным CELIKOM signer закономерно даёт `CERT_MISMATCH`.
- Это не ошибка постоянного signer, не повреждённый R3 APK, не HTTPS/CDN и не WebView callback. R3 исправила Java-level canonical-path rejection, но не native openat redirection.

### R4 source fix

- Установленная оболочка теперь проверяется через `PackageManager.hasSigningCertificate(PACKAGE, signerDigestBytes(), PackageManager.CERT_INPUT_SHA256)`. Это boolean-ответ системного PackageManager, без чтения APK path и без доверия к подменяемым `PackageInfo.signatures/signingInfo`.
- Android API проверяет, что закреплённый сертификат входит в системно подтверждённую signing history. Постоянный owner signer остаётся неизменным; key rotation не разрешён без отдельного согласования.
- `ApkVerifier` и точное сравнение с CELIKOM signer остаются обязательными для фактического скачанного OTA APK в `verifyArchive()`. Скачиваемый архив не получает послаблений.
- LSPatch level 2, native compatibility, музыка, аккаунт, Stop/Start, «Моя волна», Windows и stable manifest не менялись.

### R4 private build result (LATEST; WAITING FOR HONOR 50 DIAGNOSTICS)

- Новый marker: `A1498_R4_20261221`. VersionCode `24025628`; package `pro.celikom.yandex.nativeclonelab`; versionName `2025.10.4 #120.1gpr`; постоянный owner signer прежний; режим только `UPDATE_EXISTING`.
- Build/source commit: `06b65171245dc671a485dd960567a9630005287c`. R4 source fix commit: `265dd2e1e61e905ff426260b017ef7c704298fde`; assertion-format correction: `beaab61f40f83e6197b0eb9392d9b624b2900795`.
- Private build-only GitHub Actions run `50792570662` (#63) — SUCCESS: [GitHub Actions run](https://github.com/manufact-test/nomusic/actions/runs/50792570662). Scope/version gates, regression tests, XAPK provenance/checksum, native module compile, DEX marker verification, signing and final artifact integrity all passed.
- Private artifact ID `17434726035`, name `celikom-a1-498-24025628-r4-owner-private-recovery`, ZIP size `52,657,766` bytes. APK: `CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY-R4.apk`, size `72,536,102` bytes, SHA-256 `47970d22d926e15bf3601a27acd21fc7985494ce01a58d764e68e54a6f610a10`.
- Persistent CELIKOM signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Workflow verified exactly one signer, matched owner and installed-cert pins, package/version, `UPDATE_EXISTING`, and required diagnostic DEX tokens. Local ZIP extraction and all four `SHA256SUMS.txt` entries also PASS.
- APK and private artifact only; no public release, no public feed change, no owner phone touched by CI. Native runtime, OTA, account/data retention, audio, Stop/Start, «Моя волна» and background are NOT tested.
- Stable manifest `24025626` remains unchanged. VersionCode `24025629` was not built or published. PR #158 remains Draft/unmerged.

### Release and next action

- R4 is ready for manual owner-device validation. Install it **over the existing CELIKOM** using normal Android update/install flow. Do not uninstall CELIKOM, clear app data or attempt a fresh install.
- After installation, confirm marker `A1498_R4_20261221`, open «Обновления», tap «Проверить обновления» once, then export «Сохранить диагностику».
- Inspect `SYSTEM_SIGNER_CHECK` first, then `FEED_HTTP`, manifest parsing, native report and `WEB_CALLBACK`. Expected signer result is `PASS / PIN_MATCH`. With current stable manifest `24025626`, which is lower than installed `24025628`, «обновлений нет» is expected; it can validate signer + manifest check path, but it is NOT a successful OTA.
- After this device check, review the exported TXT before any next build. Do not alter the stable manifest or release `24025629` without separate approval. A true OTA needs a version higher than `24025628` and an explicitly approved feed/release step.

### Current handoff checkpoint — wait for owner diagnostic

- At the moment of this handoff, the owner has not yet supplied the new R4 diagnostic TXT in this chat. Do not assume R4 has already been installed or tested on HONOR 50; the device result is unknown until the file is received.
- The next chat must read this handoff and `START-NEXT-CHAT-A1-498-OTA-DIAGNOSTICS-20261221.md`, verify current branch/workflow state, then WAIT for the owner to attach the diagnostic TXT. Do not ask the owner to repeat already completed work or reinstall R4 without first checking the supplied file.
- When the TXT arrives, inspect that exact file and verify `A1498_R4_20261221` and `versionCode=24025628` before interpreting it as R4. If the marker is absent, determine the actual build from the file; do not label it R4 by assumption.
- No source edits, new build, workflow trigger, version increment, public manifest/feed change, release, or PR merge while waiting. First identify the earliest failed stage in the actual R4 device trace, then decide the smallest justified next action.

## 0.2. Исторический план R3 до проверки на HONOR 50 (выводы пересмотрены в разделе 0.3)

- Новый файл владельца `CELIKOM-A1-Diagnostics-1797848964309.txt` подтверждает `OTA_BUILD_MARKER=ACTIVE`, reason `A1498_R2_20261221`, versionCode `24025628`. R2 действительно установлена; экспорт OTA-событий работает.
- WebView Bridge: `RECEIVED` → `DISPATCHED`; native dispatch `ACCEPTED`; worker начал signature check; WebView callbacks `EVALUATE_COMPLETED`. Кнопка, bridge, dispatch и возврат UI не являются причиной отказа.
- System Package Manager: `SERVICE_PRESENT`, `INTERFACE_READY`, `PACKAGE_MATCH` — все PASS. Ключевое различие: `OTA_PATH_SOURCE_DIR_RAW=DATA_APP` и `OTA_PATH_PUBLIC_SOURCE_DIR_RAW=DATA_APP`, но после `getCanonicalFile()` оба результата становятся `LSPATCH_ORIGIN`.
- Следовательно, прежний вывод «Binder вернул LSPatch origin path» неверен. Binder вернул путь `/data/app`; именно наша последующая canonicalization проходит через LSPatch path-redirection и классифицируется как origin. Наш код затем сам отклоняет canonical file до `APK_FILE_STATE` и `ApkVerifier`. Поэтому R2 не проверила ни доступность raw APK bytes, ни реальный signer. HTTP/manifest не запускались.
- План R3 исходил из того, что передача raw absolute path гарантирует чтение внешнего APK. Диагностика HONOR 50 опровергла это предположение: нативный `openat` hook LSPatch перенаправляет фактическое чтение APK на publisher origin. Поэтому `ApkVerifier PASS` на этом пути не доказывает подпись внешней CELIKOM-оболочки; точный разбор и исправление находятся в разделе 0.3.
- Новый marker: `A1498_R3_20261221`. VersionCode остаётся `24025628`, signer и `UPDATE_EXISTING` не меняются. Музыкальное ядро, аккаунт, stable manifest и публичный выпуск не затрагиваются.
- R3 source CI run `50781654824` — SUCCESS; full private recovery workflow `50781654834` — SUCCESS. APK source commit `2718d3b50b9f5480199adc23fb8bb40f164b5303`. Private artifact ID `17429872692`, ZIP SHA-256 `2ac6d7d3f780dd9fdf6a019799c4e981bf3593a131b38c8ea948038f2b2728b0`, ZIP size `52,659,976` bytes. APK SHA-256 `62db9eacfc04aac5fd1c58bc2f497dc48db9e1097d912b1defb6d97ae1c746c6`, size `72,536,102` bytes. Downloaded ZIP checksum and all `SHA256SUMS.txt` entries verified locally; nested module DEX contains `A1498_R3_20261221` and required OTA/Apksig markers.
- R3 — диагностическая recovery: versionCode `24025628`, versionName `2025.10.4 #120.1gpr`, persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, только `UPDATE_EXISTING`. R3 уже установлена и протестирована владельцем; её результат разобран в разделе 0.3. Повторно устанавливать R3 не нужно.

## 0.1. Критическая поправка после повторного теста на HONOR 50

- Владелец установил recovery artifact 17424582679 (versionCode 24025628, SHA-256 1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922). На HONOR 50 ошибка U01-APK-SOURCE осталась. Предыдущий вывод «исправлено» был преждевременным: сборка и DEX proof не равны runtime proof.
- LSPatch v1.2 действительно переписывает process ApplicationInfo.sourceDir/publicSourceDir на origin cache — это подтверждено исходниками. Но direct Binder IPackageManager + HiddenApiBypass 6.1 не изменил наблюдаемый результат. Поэтому это подтверждённый механизм подмены, но не доказанная полная причина сохраняющейся U01.
- Последний файл владельца CELIKOM-A1-Diagnostics-1797847095405.txt содержит versionCode 24025628, но не содержит CELIKOM_OTA, A1_498 или U01-APK-SOURCE. Причина найдена в нашей диагностике: updater писал события только в Android Logcat, а «Сохранить диагностику» экспортировало MAINLINE_DIAGNOSTIC_SESSION.
- В рабочую ветку добавлен диагностический контур A1498_R2_20261221: уникальный build marker, экспортируемые OTA-события, раздельные классы raw/canonical sourceDir и publicSourceDir, состояния файла, Binder, Apksig, HTTP, Bridge и native callback. Сырые пути, URL, signer fingerprint, аккаунты и содержимое ответа не записываются. Алгоритм получения APK и проверка подписи пока не менялись.
- Source-only/regression run 50778188619 — SUCCESS; owner recovery validate job and full private recovery build run 50778188374 — SUCCESS. The artifact was downloaded from GitHub and all entries in SHA256SUMS.txt passed. Code commit: 028b42b48eeed98c04b6a831a0835e57caf7e52c.
- Новая диагностическая recovery остаётся на versionCode 24025628 и том же signer. Artifact ID 17428845813; APK 72,536,102 bytes; SHA-256 0b1970f59311db72a840d8567c34197397cdef9e1bba5b983b0da118c86422b. Nested owner module DEX проверен: присутствуют A1498_R2_20261221, BUILD_MARKER, PATH_RESULT, LSPPATCH_ORIGIN, APK_FILE_STATE и FEED_HTTP. Это повторная приватная диагностика в согласованной цепочке 24025628 private recovery → 24025629 stable, не новая ступень версий. Старый artifact 17424582679 больше не использовать.
- Тест R2 artifact 17428845813 выполнен; результат и точное объяснение false rejection записаны в разделе 0.2. Не переустанавливать R2.
- Публичный stable manifest 24025626 не менялся. Следующий stable остаётся 24025629, но его не собирать/не публиковать до отдельного согласования. PR #158 остаётся Draft/unmerged. Настоящего OTA по-прежнему нет.

## 0. Историческая контрольная точка — Binder fix собран, но runtime не подтвердился

- Предыдущая private recovery 24025628: [run 50764766621](https://github.com/manufact-test/nomusic/actions/runs/50764766621), artifact ID `17422787224`, APK SHA-256 `7b322eaadd71bb4d2abd487a90e88a2f9cff31e4fff31546c3e55636e3394898`. Именно на ней пользователь получил текущий скриншот **U01-APK-SOURCE**; на экране аккаунт подключён, кнопка проверки и UI работают.
- **Подтверждён только механизм LSPatch:** v1.2 в LSPApplication.java переписывает process ApplicationInfo.sourceDir и publicSourceDir на origin cache. Но после перехода на прямой system Binder результат на HONOR 50 остался U01-APK-SOURCE. Поэтому считать этот механизм полной runtime-причиной пока нельзя. Ошибка по-прежнему возникает на локальном этапе получения внешнего APK, до HTTP manifest.
- **Попытка исправления была собрана:** NativeOwnerUpdateCenter.java запрашивает installed ApplicationInfo через system IPackageManager Binder и проверяет APK через com.android.apksig.ApkVerifier. Этот код присутствовал в artifact 17424582679, но повторный тест на HONOR 50 снова показал U01-APK-SOURCE. Runtime-эффект не подтверждён; проверку подписи не ослаблять.
- Первая попытка добавить `HiddenApiBypass 6.2` остановилась на AAR metadata: она требует compileSdk 37, а CELIKOM фиксирован на SDK 35. Run [50769568690](https://github.com/manufact-test/nomusic/actions/runs/50769568690) не создал APK. Зависимость закреплена на `6.1`, собранную для SDK 35; повышать весь Android SDK не пришлось.
- Source-only/regression CI [50770744051](https://github.com/manufact-test/nomusic/actions/runs/50770744051) — **SUCCESS**. Полная private recovery build [50770744045](https://github.com/manufact-test/nomusic/actions/runs/50770744045) — **SUCCESS**.
- **Последняя исправленная recovery 24025628:** artifact ID `17424582679`, имя `celikom-a1-498-24025628-owner-private-recovery`; APK `CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025628`; versionName `2025.10.4 #120.1gpr`; размер `72,536,102` bytes; SHA-256 `1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922`.
- Независимая CI-проверка подтвердила постоянный owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`, fresh install forbidden. Module DEX assertions подтверждают наличие `ApkVerifier`, `getSignerCertificates` и `org/lsposed/hiddenapibypass/HiddenApiBypass`. ZIP и все четыре SHA256SUMS проверены после скачивания; локальная SHA APK совпала с provenance.
- CI не трогал HONOR 50: native runtime, OTA, сохранность account/data, audio, Stop/Start, «Моя волна» и background **не тестировались**. Public feed/release не менялись; stable manifest 24025626 immutable.
- Artifact 17424582679 был следующим бинарным вариантом после 17422787224, но владелец протестировал его и получил тот же U01-APK-SOURCE. Не считать его рабочим исправлением и не повторять установку этого artifact.
- Этот шаг был выполнен для artifact 17424582679, но результат остался U01-APK-SOURCE. Следующий тест проводится только на новом artifact с build marker A1498_R2_20261221, после завершения CI и передачи владельцу.
- Только после успешной проверки local signer + Java HTTPS manifest path готовить stable 24025629 через отдельный protected release gate. Никакой публикации без отдельного подтверждения владельца.

A1-498 остаётся открытой до настоящего OTA на HONOR 50 и проверки сохранности данных/аккаунта/аудио. Не менять public stable manifest 24025626.


## 1. Текущий факт на HONOR 50

Последний скриншот CELIKOM от владельца после установки artifact 17424582679 (versionCode 24025628) снова показывает U01-APK-SOURCE; аккаунт отображается как подключённый. Более ранняя U01-CERT относилась к recovery 24025627.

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

Исторически на recovery 24025627 пользователь видел U01-CERT. На последнем artifact 24025628 отображается U01-APK-SOURCE. Сохранённый диагностический файл не содержит OTA-трасс, поэтому пока нельзя подтвердить, какой именно путь вернул Binder и где он стал origin path.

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
- APK source/workflow commit для последней исправленной recovery: `f9ea9df1635d41d3c69d4185c0fc353e94841bc5`; signed APK provenance binds exactly to this source commit. Subsequent commits may be docs-only; recheck actual branch HEAD before code changes.
- Диагностический source/test commit: `51f34e943f3274c3e336aa46b6ad300a1c87daa3`.
- Direct signer verification fix: `6a4663b46b0779198f45fcf50c30343b6b3aa3e7`.
- Pinned SDK apksigner runtime dependency: `6fad215d228a2cd8d5a253a978e03bb5555a7a51`.
- Private recovery build pipeline commit: `d2564de5a605ce4a8fabc6f152683fae125676b6`; этот commit собран в run 50754473174. Последующие docs/CI commits не меняли audio core; перед следующей работой сверить branch HEAD.

Изменения разделены на product diagnostics и owner-private build support:
1. `NativeOwnerUpdateCenter.java` — signer проверки установленного и загруженного APK переведены с PackageManager signingInfo на прямую криптографическую проверку APK через `ApkVerifier`. Для установленного пакета используется `systemApplicationInfo(PACKAGE)`: прямой Binder запрос к системному `IPackageManager` с `HiddenApiBypass 6.1`, чтобы получить outer `base.apk`, а не LSPatch `cache/lspatch/origin`. Package/version metadata, HTTPS manifest, SHA-256 и системный PackageInstaller остаются проверяемыми.
2. `app/build.gradle.kts` — runtime dependencies: локальный pinned SDK `build-tools/35.0.0/lib/apksigner.jar` с `com.android.apksig.ApkVerifier` и `org.lsposed.hiddenapibypass:hiddenapibypass:6.1` (совместим с compileSdk 35). Source-only javac gate использует reflection helper, а полная Gradle-сборка включает HiddenApiBypass в module DEX.
3. `test_a1_497_private_owner_update.py`, `test_a1_498_ota_diagnostics.py`, `test_a1_498_prebuild_gate.py` — regression tests запрещают PackageManager signer spoof path и фиксируют direct Apksig verifier.
4. `NativeCelikomWebPanel.java` — кнопка сразу реагирует, watchdog 28 секунд не снимается промежуточным `checking`; безопасные breadcrumbs Bridge receive/dispatch, native callback и `evaluateJavascript`. U01-CERT screenshot confirms callback reaches UI.
5. Owner-private build support: `owner_2025_lspatch2_namespaced_clone_arm13.py` (разрешён только branch/version 24025628), `owner_phone_diagnostic_artifact.py` (artifact label 428), `test_owner_build_only_artifact.py`, `a1_498_prebuild_gate.py`, `test_a1_498_prebuild_gate.py` и `.github/workflows/android-a1-498-owner-recovery.yml`.
6. Private build workflow сначала получает и проверяет pinned XAPK в отдельном scoped source-fetch job; ARM64 build job имеет только `contents:read`. Итог загружается только как private Actions Artifact. Stable manifest/release не меняются.
7. Scope gate проверяет точный allowlist путей и неизменность frozen audio core. Музыкальная система и аудиоядро не менялись.
8. Latest source-only/regression CI [50770744051](https://github.com/manufact-test/nomusic/actions/runs/50770744051) SUCCESS. Full private recovery build [50770744045](https://github.com/manufact-test/nomusic/actions/runs/50770744045) confirms DEX packaging of `ApkVerifier`, `getSignerCertificates` and `HiddenApiBypass`. Device runtime and OTA remain pending.

Коды диагностики:
- **U01-PKG / U01-NOT-FOUND / U01-LOOKUP / U01-INFO** — package identity или путь к установленному приложению;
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
5. На HONOR 50 протестирован artifact 17424582679 (versionCode 24025628, SHA 1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922); результат — тот же U01-APK-SOURCE. Не считать этот artifact исправлением. Не спрашивать владельца повторно, какую версию он установил: скриншот относится к последнему выданному APK.
6. Version chain: **24025628 private recovery → 24025629 stable**. Два private artifacts с одинаковым versionCode существуют; использовать только последний artifact ID 17424582679 / SHA 1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922. 24025626 immutable, live manifest не менять.
7. Новая диагностическая recovery 24025628 с marker A1498_R2_20261221 находится в сборке run 50778188374; source-only CI и owner validate уже PASS. После полной сборки установить только этот новый artifact same-version поверх текущего. В экспортируемой диагностике проверить build marker и path categories до любых изменений алгоритма.
8. Только после этого подготовить stable candidate, получить отдельный GO на публикацию и провести настоящий OTA через кнопку CELIKOM — не вручную через APK installer. После OTA проверить аккаунт/данные, воспроизведение, Stop/Start, «Мою волну» и фоновую работу.

Публичный stable manifest не менять и production promotion не запускать без отдельного подтверждения владельца. PR #158 не merge; A1-497/A1-498 не закрывать до настоящего OTA и полного device QA.

## 7. Запреты и статус

- Не трогать audio engine, Stop/Start, «Мою волну», Yandex hooks, auth, Windows, сайт/CMS вне необходимости для диагностики, оплату, расширение и другие продукты.
- Не создавать дополнительные пользовательские update channels, пароли или переключатели.
- Не merge в main без согласия владельца.
- PR #158 остаётся Draft/unmerged. Новая ветка A1-498 — отдельная рабочая ветка.
- **U01-CERT** был воспроизведён на recovery 24025627. **U01-APK-SOURCE** сохраняется на HONOR 50 даже после artifact 17424582679 с direct Binder + HiddenApiBypass 6.1. LSPatch process-path rewrite подтверждён в исходниках, но фактическая причина сохраняющейся U01 ещё не доказана. Новая диагностическая recovery с marker A1498_R2_20261221 должна дать экспортируемые path/Bridge/Apksig/HTTP-события. Реального OTA нет. A1-497/A1-498 не закрывать.
