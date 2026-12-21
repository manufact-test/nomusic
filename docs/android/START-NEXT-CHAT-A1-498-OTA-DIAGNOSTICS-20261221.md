Привет. Продолжаем CELIKOM — **A1-498: исправить Android Update Center и довести настоящее OTA на HONOR 50**. Не начинай с пересказа. Сначала проверь GitHub run/branch и прочитай главный handoff.

## Текущая контрольная точка — R2 diagnostic разобрана, R3 исправление готовится

- Владелец установил R2 artifact 17428845813 (24025628, SHA 0b1970f59311db72a840d8567c34197397cdef9e1bba5b983b0da118c86422b); файл `CELIKOM-A1-Diagnostics-1797848964309.txt` содержит marker `A1498_R2_20261221`. Значит, именно R2 запущена.
- Bridge, dispatch, native worker и WebView callbacks работают: `RECEIVED` → `DISPATCHED` → `ACCEPTED`, callback `EVALUATE_COMPLETED`.
- System Package Manager проходит `SERVICE_PRESENT`, `INTERFACE_READY`, `PACKAGE_MATCH`. Важно: raw `sourceDir` и `publicSourceDir` имеют класс `DATA_APP`; только после `getCanonicalFile()` они классифицируются как `LSPATCH_ORIGIN`.
- Исправление R2 ошибочно отклоняло canonical path. Это наш false rejection, а не доказательство, что Binder вернул origin path. До `APK_FILE_STATE`, Apksig и HTTP код не дошёл; реальный signer ещё не проверен.
- R3 подготовлена: использовать raw absolute path от system IPackageManager, canonical path оставить только в диагностике, не использовать для выбора/отказа. Raw path принимается только если это `DATA_APP`/`EXPAND_APP`; `ApkVerifier` остаётся обязательной криптографической проверкой и signer pin не меняется.
- Marker R3: `A1498_R3_20261221`. VersionCode остаётся 24025628, тот же persistent signer, только `UPDATE_EXISTING`; no fresh install. Audio core, account, public manifest 24025626 и stable 24025629 не трогать.
- Код R3 внесён в ветку. Owner workflow `50781405215`: validate PASS, но build jobs SKIPPED, потому что trigger commit не содержал `[build-only-a1-498]`. R3 APK ещё НЕ собрана и владельцу не передавалась.
- Следующее: прогнать source CI на согласованном HEAD; затем отдельным commit с `[build-only-a1-498]` запустить полный private build. Перед передачей проверить artifact, SHA256SUMS, signer, versionCode, nested DEX marker. Только потом установить поверх на HONOR 50 и собрать новую диагностику. Никакого uninstall/clear data.
- Stable manifest 24025626 не менять; PR #158 Draft/unmerged. Реального OTA пока нет.

## Документы
1. `docs/android/CELIKOM-A1-498-OTA-DIAGNOSTICS-OLD-UPDATE-CENTER-COMPARISON-AND-HANDOFF-20261221.md` — главный технический handoff.
2. `docs/android/CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md`
3. `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md`
4. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`

## Репозиторий
- Repo: `manufact-test/nomusic`
- Branch: `fix/android-a1-498-ota-check-diagnostics-20261221`
- Frozen base / draft PR #158 base: `82757369121a7e31a4005580636275e23dce5ffa`
- Текущий source/build-trigger HEAD: `2718d3b50b9f5480199adc23fb8bb40f164b5303`. Source CI run `50781654824` — SUCCESS; private recovery workflow `50781654834` — в процессе полной сборки R3. APK artifact пока не создан; после завершения проверить artifact/provenance/SHA/DEX.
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
