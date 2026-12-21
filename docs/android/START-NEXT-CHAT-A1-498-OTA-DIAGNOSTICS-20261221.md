Привет. Продолжаем CELIKOM — **A1-498: исправить Android Update Center и довести настоящее OTA на HONOR 50**. Не начинай с пересказа. Сначала проверь GitHub run/branch и прочитай главный handoff.

## Текущая контрольная точка — после повторного теста HONOR 50

- Последний выданный artifact 17424582679 (24025628, SHA 1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922) установлен владельцем; на HONOR 50 снова U01-APK-SOURCE. Не считать direct Binder fix runtime-исправлением.
- LSPatch v1.2 действительно переписывает process ApplicationInfo.sourceDir/publicSourceDir на origin cache, но эта гипотеза не объясняет, почему после прямого system IPackageManager Binder ошибка осталась. Истинная runtime-причина пока не доказана.
- Файл CELIKOM-A1-Diagnostics-1797847095405.txt содержит versionCode 24025628, но не содержит CELIKOM_OTA/A1_498/U01-APK-SOURCE. Ранее updater писал только в Logcat, а экспорт диагностики брал MAINLINE_DIAGNOSTIC_SESSION. Поэтому старый файл не показывает внутренний путь обновлятора.
- В рабочую ветку добавлен экспорт OTA-событий и уникальный marker A1498_R2_20261221. Диагностика разделяет process и system Binder path, raw/canonical sourceDir/publicSourceDir, file state, Apksig, HTTP, Bridge и native callback. Сырые пути/URL/сертификаты/аккаунты не экспортируются. Алгоритм проверки подписи и выбора APK пока не менялся.
- Source-only/regression run 50778188619 — SUCCESS; owner recovery validate and full build run 50778188374 — SUCCESS. Artifact 17428845813 downloaded and SHA256SUMS.txt verified. Code commit: 028b42b48eeed98c04b6a831a0835e57caf7e52c.
- Recovery 24025628 R2 готова: artifact ID 17428845813, APK SHA-256 0b1970f59311db72a840d8567c34197397cdef9e1bba5b983b0da118c86422b, размер 72,536,102 bytes. Nested owner module DEX содержит A1498_R2_20261221 и все path/Apksig/HTTP diagnostic markers. Тот же signer и UPDATE_EXISTING; fresh install запрещён. Это не новый versionCode.
- Теперь установить только новый artifact 17428845813 поверх текущего CELIKOM, без удаления и очистки данных. Открыть панель → «Проверить обновления» → «Сохранить диагностику». В файле проверить stage=OTA_BUILD_MARKER и reason=A1498_R2_20261221, затем path/Apksig/HTTP/Bridge events. Если marker отсутствует, новый бинарник не подтверждён.
- Stable manifest 24025626 не менять; PR #158 остаётся Draft/unmerged. Публичный релиз и настоящий OTA пока не готовы.

## Документы
1. `docs/android/CELIKOM-A1-498-OTA-DIAGNOSTICS-OLD-UPDATE-CENTER-COMPARISON-AND-HANDOFF-20261221.md` — главный технический handoff.
2. `docs/android/CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md`
3. `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md`
4. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`

## Репозиторий
- Repo: `manufact-test/nomusic`
- Branch: `fix/android-a1-498-ota-check-diagnostics-20261221`
- Frozen base / draft PR #158 base: `82757369121a7e31a4005580636275e23dce5ffa`
- Точный APK source/workflow commit последней сборки: `f9ea9df1635d41d3c69d4185c0fc353e94841bc5`. APK provenance привязан к нему; перед code changes проверь фактический HEAD.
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

## Что делать дальше
1. Передать владельцу только новый APK 24025628 из artifact ID `17424582679` (или ZIP с README/provenance/SHA256SUMS).
2. Установить **поверх предыдущей 24025628**, не удаляя приложение и не очищая данные. Это same-version replacement, тот же package и постоянный signer. Если Android не принимает установку поверх той же версии — остановиться и прислать точную ошибку; не предлагать uninstall.
3. После установки открыть CELIKOM → «Обновления» → «Проверить обновления». Stable manifest пока 24025626, ниже recovery 24025628. Если local signer check и HTTPS manifest path работают, ожидаемый ответ — «последняя версия».
4. Если ошибка другая — сохранить диагностику и зафиксировать новый код. Не менять stable manifest и не ослаблять signer verification.
5. Только после успешной локальной подписи + Java HTTPS manifest check готовить stable candidate 24025629. Публикация требует отдельного owner approval; никаких публичных изменений сейчас.
6. После настоящего OTA проверить account/data, музыку, Stop/Start, «Мою волну» и background. До этого A1-497/A1-498 не закрывать.

## Жёсткие ограничения
- Stable manifest 24025626 immutable; не менять и не перепубликовывать.
- Не запускать старый A1-497 workflow, привязанный к 24025626.
- Не отключать LSPatch compatibility, не ослаблять проверку подписи.
- Не трогать audio engine, Stop/Start, «Мою волну», Windows, оплату, расширение и другие продукты.
- Не merge PR #158 без согласия владельца.
- Не объявлять OTA готовым без реального HONOR 50 OTA и проверки данных/аудио.
