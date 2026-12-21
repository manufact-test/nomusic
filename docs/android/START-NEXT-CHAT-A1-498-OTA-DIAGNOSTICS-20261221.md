Привет. Продолжаем CELIKOM — **A1-498: исправить Android Update Center и довести настоящее OTA на HONOR 50**. Не начинай с пересказа. Сначала проверь GitHub run/branch и прочитай главный handoff.

## Текущая контрольная точка — R3 готова, нужен тест на HONOR 50

- R2 artifact 17428845813 протестирован владельцем; диагностика `CELIKOM-A1-Diagnostics-1797848964309.txt` содержит marker `A1498_R2_20261221`.
- Причина R2 U01-APK-SOURCE теперь точна: System IPackageManager вернул raw `sourceDir`/`publicSourceDir` класса `DATA_APP`; после `getCanonicalFile()` оба стали `LSPATCH_ORIGIN`. Наш код ошибочно отклонял canonical path до `APK_FILE_STATE` и Apksig. Binder не возвращал origin path.
- R3 использует raw absolute path от system IPackageManager; canonical path остаётся только диагностическим наблюдением. Raw path принимается только для `DATA_APP`/`EXPAND_APP`, после чего обязательный `ApkVerifier` проверяет закреплённый CELIKOM signer. Никакого отключения проверки подписи.
- Source CI `50781654824` — SUCCESS. Full private recovery workflow `50781654834` — SUCCESS. APK source commit `2718d3b50b9f5480199adc23fb8bb40f164b5303`.
- R3 artifact ID `17429872692`; ZIP SHA-256 `2ac6d7d3f780dd9fdf6a019799c4e981bf3593a131b38c8ea948038f2b2728b0`; APK SHA-256 `62db9eacfc04aac5fd1c58bc2f497dc48db9e1097d912b1defb6d97ae1c746c6`; size `72,536,102` bytes. Local ZIP extraction and all SHA256SUMS entries PASS; nested DEX includes marker `A1498_R3_20261221`.
- R3 package `pro.celikom.yandex.nativeclonelab`, versionCode `24025628`, versionName `2025.10.4 #120.1gpr`, persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; install mode UPDATE_EXISTING, fresh install prohibited.
- Установить R3 поверх текущей CELIKOM, без удаления/очистки данных. Открыть панель → «Проверить обновления» один раз → «Сохранить диагностику». В новом TXT проверить marker `A1498_R3_20261221`, затем `APK_FILE_STATE`, `APKSIG`, `SIGNER_CHECK`, `FEED_HTTP`, `WEB_CALLBACK`. Не считать OTA готовым, пока нет реального runtime результата.
- Stable manifest `24025626` не менять; `24025629` не собирать/не публиковать. PR #158 Draft/unmerged. Audio/account/Stop-Start/«Моя волна» не тестировались.

## Документы
1. `docs/android/CELIKOM-A1-498-OTA-DIAGNOSTICS-OLD-UPDATE-CENTER-COMPARISON-AND-HANDOFF-20261221.md` — главный технический handoff.
2. `docs/android/CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md`
3. `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md`
4. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`

## Репозиторий
- Repo: `manufact-test/nomusic`
- Branch: `fix/android-a1-498-ota-check-diagnostics-20261221`
- Frozen base / draft PR #158 base: `82757369121a7e31a4005580636275e23dce5ffa`
- Точный APK source/build commit: `2718d3b50b9f5480199adc23fb8bb40f164b5303`; текущий branch HEAD после документации: `a003264944a7da84b391a0ae0064a4694dfdd6aa`. Source CI `50781654824` и private recovery workflow `50781654834` — SUCCESS; artifact `17429872692` готов и проверен.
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
