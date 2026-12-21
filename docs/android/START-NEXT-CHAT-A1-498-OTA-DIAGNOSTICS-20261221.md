# CURRENT STATUS — 21.12.2026: OWNER AUTHORIZED MAIN OTA TEST, WAITING GITHUB DEPLOYMENT APPROVAL

- The owner clarified: because CELIKOM currently has one user, validate the actual main/stable OTA path now. Stop asking for separate public-vs-private authorization for this one-user test. Future multi-user process remains test APK manually installed by owner → owner acceptance → promote to main → owner signs/approves release.
- Candidate `24025629`, SHA-256 `59bfccff9fe05d91cf721e71e58c112919c2d2c409ec56b08fec1ffefe7e1228`; source run `50803471921`, source commit `931d9100356fda7ccea0119e665ad077b7a6057c`. Build, independent signature verification, and owner-only CI spool staging all passed.
- Owner-authorized promotion request commit `3aa15725554b431692add346d6c0b7080892cb0e`. Workflow [50811633469](https://github.com/manufact-test/nomusic/actions/runs/50811633469): preflight passed; publication job waits for owner approval in GitHub environment `android-stable-production`.
- Owner action: open run → **Review deployments** → approve `android-stable-production`. This is the required protected GitHub approval, not a request to reconsider the test plan. It records the exact SHA on main without rebuilding. Then wait for Floki root publisher + external HTTPS readback before touching HONOR 50.
- Public stable remains `24025626` until root publication is confirmed. Never claim the candidate is live early. After publication test the real in-app flow end-to-end. No manual APK install for this OTA validation.

---
# CELIKOM — A1-498: 24025629 собрана и проверена, ждём решения по публичному OTA

Сначала прочитай основной handoff:
`docs/android/CELIKOM-A1-498-OTA-DIAGNOSTICS-OLD-UPDATE-CENTER-COMPARISON-AND-HANDOFF-20261221.md`

## Фактическое состояние

- UI-polish внесён: статус обновлений растянут на всю ширину, уменьшены верхние отступы Update, Account/login, Support и Promo. Другие изменения не добавлять.
- Candidate `CELIKOM-A1-497-24025629-UPDATE-CENTER-OWNER-CANDIDATE.apk`, versionCode `24025629`, size `72,536,102`, SHA-256 `59bfccff9fe05d91cf721e71e58c112919c2d2c409ec56b08fec1ffefe7e1228`, owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Build run [50803471921](https://github.com/manufact-test/nomusic/actions/runs/50803471921) SUCCESS; exact signed candidate verification [50804567900](https://github.com/manufact-test/nomusic/actions/runs/50804567900) SUCCESS; private CI spool staging [50804812803](https://github.com/manufact-test/nomusic/actions/runs/50804812803) SUCCESS.
- Build source commit `931d9100356fda7ccea0119e665ad077b7a6057c`. Candidate is privately staged only. Public stable is still `24025626`; no APK or feed was published.
- HONOR 50 remains on R4 `24025628`. `24025629` is the correct next OTA version. PR #158 remains Draft/unmerged; MAIN/GOLD `24025620` unchanged.

## Critical next step

CELIKOM uses one stable OTA feed, not a private test feed. For the phone to see the candidate inside the app, `24025629` must be promoted to public stable. That will make it available to all compatible users, not just HONOR 50.

Do not create the promotion request or change the live manifest until the owner explicitly confirms that public promotion is intended. After confirmation: create the exact promotion request, pass preflight, obtain the owner's approval in GitHub environment `android-stable-production`, wait for Floki root publication, then test on HONOR 50 through the app. Do not manually install the candidate.

After OTA, test account/data retention, playback, Stop/Start, My Wave and background operation. No further UI changes until the owner performs a full app review.

---

# CELIKOM — продолжение A1-498: R4 проверена, готовим OTA candidate с UI polish

Привет. Продолжаем CELIKOM. Сначала прочитай главный handoff:
`docs/android/CELIKOM-A1-498-OTA-DIAGNOSTICS-OLD-UPDATE-CENTER-COMPARISON-AND-HANDOFF-20261221.md`

## Актуальное состояние

- R4 уже установлена на HONOR 50; диагностика `A1498_R4_20261221` разобрана. System signer `PASS / PIN_MATCH`, stable feed HTTP 200, manifest validation PASS, native result `LATEST / NOT_NEWER`, WebView callback completed. Два цикла проверки успешны. Это ещё не OTA download/install.
- Пользователь попросил включить небольшие правки интерфейса в следующую release candidate и использовать её для проверки настоящего скачивания/установки.
- UI polish внесён CSS-only в `NativeCelikomWebPanel.java`: текст статуса обновлений растянут на всю доступную ширину; уменьшены верхние отступы раскрытых панелей Updates, Account/login, Support и Promo. Benefits/Friends не менять.
- Regression test добавлен в `android/native-yandex-hooklab/ci/test_a1_498_ota_diagnostics.py`.
- UI CSS change commit `dac7b8c1b23f80015c5188134e07d0481974c3a2`; regression-test commit `57c3fea141c20a6be440791e83ba0d65af296351`; source-only CI [50798199752](https://github.com/manufact-test/nomusic/actions/runs/50798199752) SUCCESS; owner recovery validate [50798199709](https://github.com/manufact-test/nomusic/actions/runs/50798199709) SUCCESS. APK build jobs в последнем run были skipped.
- Public stable `24025626` не менялся. `24025629` ещё не собран/не опубликован. PR #158 остаётся Draft/unmerged. Новая верстка ещё не проверена на телефоне.

## Что делать дальше

1. Проверить release build pipeline и точные source/version gates для кандидата `24025629`, используя установленную R4 `24025628` как OTA source.
2. Подготовить candidate и необходимые проверки. Не менять public stable manifest и не публиковать APK без отдельного явного GO владельца.
3. После согласования publication провести настоящее обновление через кнопку CELIKOM на HONOR 50 — не устанавливать candidate вручную и не удалять текущую установку/данные.
4. После OTA проверить аккаунт/данные, воспроизведение, Stop/Start, «Мою волну» и фоновую работу.

## Ограничения

- Не трогать audio engine, Yandex hooks, Stop/Start, «Мою волну», Windows, оплату, расширение и другие продукты.
- Не менять stable `24025626`, не собирать и не публиковать `24025629` до release gate и отдельного GO.
- PR #158 не merge; MAIN/GOLD Android `24025620` не менять.
- Не просить владельца повторно присылать уже разобранную R4 диагностику и не предлагать переустановить R4.

---

Привет. Продолжаем CELIKOM — **A1-498: исправить Android Update Center и довести настоящее OTA на HONOR 50**. Не начинай с пересказа. Сначала проверь GitHub run/branch и прочитай главный handoff.

## Историческая контрольная точка — R3 (диагностика разобрана; повторно не устанавливать)

- R2 artifact `17428845813` установлен и протестирован владельцем. Файл `CELIKOM-A1-Diagnostics-1797848964309.txt` подтвердил marker `A1498_R2_20261221` и показал причину отказа: raw `sourceDir`/`publicSourceDir` от system IPackageManager имеют класс `DATA_APP`, а `getCanonicalFile()` превращает оба пути в `LSPATCH_ORIGIN`. R2 ошибочно отклоняла canonical path до `APK_FILE_STATE` и Apksig. Binder не возвращал origin path.
- R3 исправляет именно эту ошибку: raw absolute path сохраняется и используется как вход `ApkVerifier`; canonical path — только диагностическое наблюдение. Разрешены только raw-классы `DATA_APP`/`EXPAND_APP`. Проверка закреплённого CELIKOM signer обязательна и не ослаблена.
- Source CI `50781654824` — SUCCESS; full private recovery workflow `50781654834` — SUCCESS. APK source/build commit `2718d3b50b9f5480199adc23fb8bb40f164b5303`.
- R3 GitHub Actions artifact ID `17429872692`, name `celikom-a1-498-24025628-owner-private-recovery`. APK `CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025628`; versionName `2025.10.4 #120.1gpr`; size `72,536,102` bytes; SHA-256 `62db9eacfc04aac5fd1c58bc2f497dc48db9e1097d912b1defb6d97ae1c746c6`.
- ZIP SHA-256 `2ac6d7d3f780dd9fdf6a019799c4e981bf3593a131b38c8ea948038f2b2728b0`; размер `52,659,976` bytes. ZIP скачан и распакован локально; APK и все `SHA256SUMS.txt` entries сверены. В nested module DEX есть `A1498_R3_20261221` и OTA/Apksig markers.
- Постоянный owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; режим только `UPDATE_EXISTING`. Fresh install, uninstall и очистка данных запрещены.
- APK собрана как private diagnostic recovery, а не production release. `native_runtime_tested=false`, `ota_tested=false`; CI не трогал HONOR 50. Музыка, аккаунт, Stop/Start, «Моя волна» и background не тестировались.
- Пользователь пришлёт свежий диагностический TXT в следующем чате. Сначала открыть именно этот файл и проверить marker `A1498_R3_20261221`; не просить повторно устанавливать APK, если диагностика уже снята после R3.
- По TXT проверить по порядку: `OTA_BUILD_MARKER`; `APK_FILE_STATE`; `APKSIG`; `SIGNER_CHECK`; `FEED_HTTP`; `WEB_CALLBACK`/native callback. Разделить локальную проверку APK, HTTPS manifest и возврат UI. Если есть новая ошибка — установить точный первый failed stage и продолжить по фактическим данным, не угадывать.
- Если в TXT нет marker R3 — не анализировать его как R3: уточнить, с какой установленной сборки снята диагностика. Не просить пользователя присылать повторно уже предоставленные сведения.
- Public stable manifest `24025626` не менять. `24025629` не собирать и не публиковать. PR #158 Draft/unmerged; merge/release только по отдельному согласию владельца. A1-498 остаётся OPEN до настоящего OTA на HONOR 50 и проверки сохранности данных/аудио.
## Текущая контрольная точка — R4 private APK собрана и проверена; ждём диагностический TXT с HONOR 50

- R3 уже установлена и протестирована владельцем; не просить повторно устанавливать R3. Диагностика `CELIKOM-A1-Diagnostics-1797850966269.txt` подтверждает: LSPatch v1.2 level 2 native `openat` redirect заставляет Apksig читать publisher-origin APK, поэтому `APKSIG=PASS` сопровождался `CERT_MISMATCH`. Подробный root cause — в главном handoff, раздел 0.3.
- R4 source fix проверяет установленный пакет через системный `PackageManager.hasSigningCertificate(..., CERT_INPUT_SHA256)`; скачиваемый OTA APK по-прежнему проверяется `ApkVerifier` и точным CELIKOM signer в `verifyArchive()`. LSPatch level 2 не отключался.
- R4 APK УЖЕ СОБРАНА И ПОДПИСАНА: artifact ID `17434726035`, run `50792570662` (#63), SUCCESS. [GitHub Actions run](https://github.com/manufact-test/nomusic/actions/runs/50792570662).
- APK `CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY-R4.apk`; versionCode `24025628`; versionName `2025.10.4 #120.1gpr`; package `pro.celikom.yandex.nativeclonelab`; size `72,536,102` bytes.
- APK SHA-256: `47970d22d926e15bf3601a27acd21fc7985494ce01a58d764e68e54a6f610a10`. ZIP artifact size `52,657,766` bytes. Persistent signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Package/version/signer/DEX checks passed; ZIP and all `SHA256SUMS.txt` checks passed locally.
- Marker `A1498_R4_20261221`; install mode ONLY `UPDATE_EXISTING`. Install over existing CELIKOM; do not uninstall or clear data. CI did not touch HONOR 50.
- Native runtime, actual OTA, account/data retention, audio, Stop/Start, «Моя волна» and background are still untested. Public stable manifest `24025626` unchanged; `24025629` not built/published; PR #158 remains Draft/unmerged.
- **Сейчас пауза до диагностики:** в момент передачи новый R4 TXT ещё не получен. Не предполагать, что R4 уже установлена/проверена; дождаться файла, который владелец пришлёт в этот чат. Не просить повторно устанавливать R4 и не начинать изменения до просмотра TXT.

## Документы
1. `docs/android/CELIKOM-A1-498-OTA-DIAGNOSTICS-OLD-UPDATE-CENTER-COMPARISON-AND-HANDOFF-20261221.md` — главный технический handoff.
2. `docs/android/CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md`
3. `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md`
4. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`

## Репозиторий
- Repo: `manufact-test/nomusic`
- Branch: `fix/android-a1-498-ota-check-diagnostics-20261221`
- Frozen base / draft PR #158 base: `82757369121a7e31a4005580636275e23dce5ffa`
- R3 APK source/build commit: `2718d3b50b9f5480199adc23fb8bb40f164b5303` (история). R4 source commits: `265dd2e1e61e905ff426260b017ef7c704298fde` и `beaab61f40f83e6197b0eb9392d9b624b2900795`; build-only trigger commit `06b65171245dc671a485dd960567a9630005287c`. Current R4 artifact `17434726035`, workflow run `50792570662` SUCCESS. Проверь актуальный branch HEAD и статусы workflow перед продолжением.
- PR #158 остаётся Draft/unmerged. Не merge без отдельного согласия.
## Историческая проблема на HONOR 50 — первая попытка recovery 24025628
Пользователь прислал скриншот CELIKOM после установки предыдущей private recovery 24025628 (artifact ID `17422787224`, SHA `7b322eaadd71bb4d2abd487a90e88a2f9cff31e4fff31546c3e55636e3394898`). На экране:
- аккаунт подключён;
- кнопка «Проверить обновления» работает и показывает диагностический результат;
- ошибка **U01-APK-SOURCE**.

Точная причина найдена в исходниках LSPatch v1.2: `LSPApplication.java` намеренно переписывает process `ApplicationInfo.sourceDir/publicSourceDir` на кэш оригинального publisher APK в `cache/lspatch/origin`. Прежний код видел этот shadow/origin APK и корректно отказывался считать его внешним APK CELIKOM. Это не ошибка сайта, CDN или HTTPS.

## Историческая попытка direct Binder — runtime-эффект не подтвердился
- `NativeOwnerUpdateCenter.java` теперь запрашивает installed ApplicationInfo напрямую через system Binder: `ServiceManager.getService("package")` → `IPackageManager.Stub.asInterface` → `getApplicationInfo`, с `HiddenApiBypass 6.1`.
- Полученный системный outer APK проверяется через `com.android.apksig.ApkVerifier`; staging APK проверяется по bytes. LSPatch compatibility остаётся включённым, signer check не ослаблен.
- `HiddenApiBypass 6.2` не подошёл: его AAR требует compileSdk 37 при проектном SDK 35. Run [50769568690](https://github.com/manufact-test/nomusic/actions/runs/50769568690) остановился без APK. Версия 6.1 собирается на SDK 35.
- Source-only/regression CI [50770744051](https://github.com/manufact-test/nomusic/actions/runs/50770744051) — **SUCCESS**.
- Полная private recovery build [50770744045](https://github.com/manufact-test/nomusic/actions/runs/50770744045) — **SUCCESS**.
- Artifact ID: `17424582679`, name `celikom-a1-498-24025628-owner-private-recovery`.
- APK: `CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY.apk`.
- VersionCode `24025628`, versionName `2025.10.4 #120.1gpr`, size `72,536,102` bytes.
- SHA-256: `1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922`.
- Signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- CI confirms `UPDATE_EXISTING`, fresh install forbidden, module DEX includes `ApkVerifier`, `getSignerCertificates`, `HiddenApiBypass`; ZIP and all SHA256SUMS pass. Artifact downloaded and locally rechecked.
- **Этот artifact supersedes предыдущий 24025628** (ID 17422787224). VersionCode тот же, signer тот же; использовать только новый SHA.
- Build-only: owner phone не затрагивался CI; native runtime, OTA, account/data retention, audio, Stop/Start, «Моя волна» и background не тестировались. Public stable feed/release не менялись.

## Следующий шаг — получить и разобрать диагностику R4 с HONOR 50
1. Сейчас дождись от владельца диагностического TXT. Не проси его повторно устанавливать APK или запускать проверки, пока не изучен присланный файл.
2. Когда TXT появится, открой именно его. Сначала проверь `A1498_R4_20261221` и `versionCode=24025628`; если marker отсутствует, установи фактическую версию по содержимому и не выдавай файл за R4.
3. Для R4 разбирай по порядку: `SYSTEM_SIGNER_CHECK` (ожидается `PASS / PIN_MATCH`), `FEED_HTTP`, manifest parsing, native report и `WEB_CALLBACK`. Найди самый ранний failed stage и объясни причину по фактическим строкам диагностики.
4. Если R4 ещё не установлена и это явно следует из файла/сообщения владельца, только тогда дай короткую инструкцию по установке поверх существующей CELIKOM: без uninstall, fresh install и очистки данных. Если уже установлена — не повторять установку.
5. Stable manifest `24025626` ниже установленной `24025628`; «обновлений нет» ожидаемо и доказывает только check/manifest path, не настоящий OTA.
6. До разбора TXT не менять исходники, не запускать workflow, не собирать новую APK и не трогать public manifest. Не собирать/публиковать `24025629` и не merge PR #158 без отдельного согласия.
7. Настоящее OTA потребует versionCode выше `24025628` и отдельного согласования публикации. После реального OTA отдельно проверить account/data, playback, Stop/Start, «Мою волну» и background.
## Жёсткие ограничения
- Stable manifest 24025626 immutable; не менять и не перепубликовывать.
- Не запускать старый A1-497 workflow, привязанный к 24025626.
- Не отключать LSPatch compatibility, не ослаблять проверку подписи.
- Не трогать audio engine, Stop/Start, «Мою волну», Windows, оплату, расширение и другие продукты.
- Не merge PR #158 без согласия владельца.
- Не объявлять OTA готовым без реального HONOR 50 OTA и проверки данных/аудио.
