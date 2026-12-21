Привет. Продолжаем CELIKOM — **A1-498: исправить Android Update Center и довести настоящее OTA на HONOR 50**. Не начинай с пересказа. Сначала проверь GitHub run/branch и прочитай главный handoff.

## Историческая контрольная точка — R3 собрана; диагностика разобрана в актуальном разделе выше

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
## Текущая контрольная точка — R3 diagnostic analyzed; R4 source fix CI passed, APK not built

- Владелец уже установил R3 (versionCode `24025628`) и прислал `CELIKOM-A1-Diagnostics-1797850966269.txt`. Не просить повторно устанавливать R3.
- R3 marker `A1498_R3_20261221` ACTIVE. Raw system-PM path = `DATA_APP`; canonical/process path = `LSPATCH_ORIGIN`; `APK_FILE_STATE=READABLE_VALID`; `APKSIG=PASS/ONE_SIGNER`; `SIGNER_CHECK=FAIL/CERT_MISMATCH`; `FEED_HTTP` не запускался.
- Причина: LSPatch v1.2 `sigBypassLevel=2` включает native `openat` redirection и фактически отдаёт Apksig cached publisher-origin APK. Поэтому Apksig PASS не означает, что проверена подпись внешней CELIKOM оболочки.
- R4 source fix: installed package identity теперь проверяется системным `PackageManager.hasSigningCertificate(..., CERT_INPUT_SHA256)`; Apksig с точным pinned CELIKOM signer остаётся обязательным для скачанного OTA APK в `verifyArchive()`. LSPatch compatibility не отключается.
- R4 marker `A1498_R4_20261221`; versionCode остаётся `24025628`; persistent signer тот же; только `UPDATE_EXISTING`.
- Source commit `265dd2e1e61e905ff426260b017ef7c704298fde`; correction commit `beaab61f40f83e6197b0eb9392d9b624b2900795`. Source-only CI `50788931217` — SUCCESS; owner recovery validation `50788931248` — SUCCESS. Java verifier compile and regression/scope gates PASS.
- R4 APK не собиралась: build-only stage пропущен, артефактов нет. Private build-only R4 на versionCode 24025628 требует отдельного решения владельца. Не запускать 24025629.

## Документы
1. `docs/android/CELIKOM-A1-498-OTA-DIAGNOSTICS-OLD-UPDATE-CENTER-COMPARISON-AND-HANDOFF-20261221.md` — главный технический handoff.
2. `docs/android/CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md`
3. `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md`
4. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`

## Репозиторий
- Repo: `manufact-test/nomusic`
- Branch: `fix/android-a1-498-ota-check-diagnostics-20261221`
- Frozen base / draft PR #158 base: `82757369121a7e31a4005580636275e23dce5ffa`
- R3 APK source/build commit: `2718d3b50b9f5480199adc23fb8bb40f164b5303` (история). R4 source commits: `265dd2e1e61e905ff426260b017ef7c704298fde` и `beaab61f40f83e6197b0eb9392d9b624b2900795`. Проверь актуальный branch HEAD и статусы workflow перед продолжением.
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

## Следующий шаг — R4 private recovery approval and HONOR 50 validation
1. Сначала получить отдельное подтверждение владельца на private build-only R4 с versionCode `24025628`. Не запускать build-only до подтверждения.
2. После сборки проверить SHA-256, постоянный signer, package/version, DEX marker `A1498_R4_20261221` и `UPDATE_EXISTING`; не менять public manifest.
3. Владелец устанавливает R4 поверх текущей версии без uninstall/clear data и снимает свежую диагностику. Проверить `SYSTEM_SIGNER_CHECK`, `FEED_HTTP`, manifest parsing и `WEB_CALLBACK`.
4. Stable manifest остаётся `24025626`, ниже установленной `24025628`; ответ «обновлений нет» ожидаем и подтверждает только check/manifest path, не настоящий OTA.
5. Настоящее OTA требует versionCode выше `24025628` и отдельного согласования следующего build/release. Не собирать и не публиковать `24025629` без отдельного подтверждения.
6. После настоящего OTA отдельно проверить account/data, playback, Stop/Start, «Мою волну» и background.
## Жёсткие ограничения
- Stable manifest 24025626 immutable; не менять и не перепубликовывать.
- Не запускать старый A1-497 workflow, привязанный к 24025626.
- Не отключать LSPatch compatibility, не ослаблять проверку подписи.
- Не трогать audio engine, Stop/Start, «Мою волну», Windows, оплату, расширение и другие продукты.
- Не merge PR #158 без согласия владельца.
- Не объявлять OTA готовым без реального HONOR 50 OTA и проверки данных/аудио.
