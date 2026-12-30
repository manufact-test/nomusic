> **АКТУАЛИЗАЦИЯ 24.12.2026 / A1-529:** владелец сообщил, что успешно установил **CELIKOM 100.18 на HONOR 50**. Это подтверждено его сообщением, **нового диагностического TXT ещё нет**; техническое подтверждение `24025646` и ID-B по runtime не заявлять. Текущая обязательная передача — [A1-529](CELIKOM-A1-529-10018-HONOR50-INSTALLED-WAIT-IDB-DIAGNOSTIC-STRICT-HANDOFF-20261224.md). Исходный заголовок и строки ниже про «OTA pending» сохраняются как историческое состояние до сообщения владельца. Следующий чат ничего не правит/собирает до получения диагностики и отдельного решения владельца.

# CELIKOM A1-528 — 100.18 / 24025646 PUBLIC STABLE; HONOR 50 OTA+ID-B acceptance pending

**24.12.2026 — защищённый выпуск завершён.** Public Stable **100.18 / 24025646**. GitHub protected owner approval + root-owned Floki import and private receipts + public HTTPS exact SHA/size checks + timer restore + safe no-op cleanup **SUCCESS**. **HONOR 50 всё ещё только подтверждённая 100.17 из последнего TXT**; никто не объявляет 100.18 установленной или ID-B завершённой до нового TXT.

## Что в версии

A1-525: **только read-only** диагностика точного `Child Factory ↔ RetryingBalancingDataSource$b Nested Factory` для ID-B. После 100.17 ParentSource/Child родство зарегистрировано (`CHILD_BIRTH_STORED_DISTINCT_SOURCE_PARENT_EXACT_CONTEXT`), но полный ID-B отсутствует, блокер `ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY`. 100.18 добавляет `A1_525_IDB_FACTORY_FIELD_PROBE` с точной **необрезанной суффиксной** категорией отказа: pinned owner/contract `CC2$a`, classloader, количество интерфейс-типизированных instance fields, null или неправильный `==` reference. Сам `uniquelyReferencesOriginalChildFactory` прежний, fail-closed; никакой эвристики по времени, имени или соседнему prefetch.

Продуктовые ID-A, UI-кнопки/основные статусы, `publisherTrackIdForState/publisherForAction/windowVersionStatus/canSuggestWindow/canUploadWindow`, audio MAIN/GOLD 24025620, воспроизведение и подмена, FileInfo strict join, Windows, сервер/API/админка, Update Center и A1-514 first-install **не менялись**.

## Exact artifact

- Owner-signed source `34eb4008fff9ac29374d060dc1309e03f660e3b7`, build [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859) attempt 1, two jobs SUCCESS.
- APK `CELIKOM-A1-497-24025646-UPDATE-CENTER-OWNER-CANDIDATE.apk`, `pro.celikom.yandex.nativeclonelab`; versionName **100.18**; versionCode **24025646**; install mode `UPDATE_EXISTING`.
- APK SHA256 `08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`, **72 568 870 bytes**; persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Build artifact ID `17761234298`, name `celikom-a1-497-24025646-update-center-owner-test-private`, ZIP size `52,691,714`, digest `2afc9d7d4091510435b2dc67f9550339707942aad3de8d47d7eb9cdbb67c7a68`.
- Independent verify [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157), source `47d83c5e7695e72644f3737f25250820216cb1b8`, SUCCESS; verify artifact ID `17762439103`, name `celikom-a1-497-24025646-exact-unpublished-ota-metadata`, ZIP size `464`, digest `147a79bd3f130d8ceae4551647a9343a8a825d0004787a59161d843f18f43c82`. Verified manifest independently states 100.18, versionCode 24025646, SHA, **sizeBytes 72568870**, signer, exact immutable URL.
- Isolated Floki CI stage [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362), source `d12ba2c3d6d65a37d32b0fc2a8d411c48e62d1c5`, SUCCESS with `A1_497_PRIVATE_SPOOL_READY`; not mistaken for root.
- Never promote early source/build `3f2b4383b2a2988e4d9ad6ccf6d005c188037462`/[51571202721](https://github.com/manufact-test/nomusic/actions/runs/51571202721) because it truncated reason; corrected final source only.

## Protected approval + Floki root release

- Protected owner request sha `ca24e8ac0ac802c6fbe9f91d11c28a95d0370ca1` on `feature/android-main-update-center-20261220`, [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874) both jobs SUCCESS, owner clicked **Approve and deploy**, reviewer `manufact-test`, environment `android-stable-production`. Exact marker `main:.github/release/android-a1-customer-stable.json` `approved.version_code=24025646`, sha `08009250...`, source run `51571808859`, approval run `51573464874`, accepted true.
- One-time root payload commit `3d065aeaaa15c6e1cc762dc5a85fb88ccc4a9203`, [51576155501](https://github.com/manufact-test/nomusic/actions/runs/51576155501) SUCCESS. Same proven root procedure verified main mirror / installed consumer SHA, exact GitHub artifacts digest and bytes, root-side spool, owner-only HTTPS receipt, independent real GitHub approval, immutable/generic APK SHA+size via HTTPS, stable manifest and active `celikom-android-a1-497.timer`. Markers `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_527_10018_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_527_10018_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`.
- **Mandatory cleanup completed:** commit `a9533e86f1887d23fe0cc95fa6c5b8628b218a49`, [51576828664](https://github.com/manufact-test/nomusic/actions/runs/51576828664) SUCCESS, `A1_527_10018_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION` and `FLOKI_MAINTENANCE_OPERATION_OK`. Only safe no-op remains. Do not repeat root publication or approval.

## Public HTTPS

- `https://celikom.com/updates/android/a1-stable.json`
- `https://celikom.com/releases/android/a1/24025646-08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b.apk`
- `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`

## Next — owner HONOR 50 only

User installs **from existing CELIKOM → Обновления → Проверить обновления → Скачать и установить**, no manual APK/uninstall/data reset. After confirming actual device `24025646`, run «Моя волна» on **10–15 different tracks**, 15–20 sec for some, export full TXT. Inspect `A1_525_IDB_FACTORY_FIELD_PROBE.reason`, `A1_513_IDB_CHILD_BIRTH`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, public ID/title/artist/album for exactly selected current period/source/mediaitem. Source runtime metadata and ID-B not accepted until genuine same-track correspondence; do not touch ID-A/UI/audio, do not integrate admin before separate owner's instruction. Reference [A1-497 standard release procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md).
