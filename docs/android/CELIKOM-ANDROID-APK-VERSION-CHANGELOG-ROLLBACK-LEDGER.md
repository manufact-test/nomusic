## 31.12.2026 — A1-615 / 100.74 опубликована в Stable; ожидается clean-install тест

- Владелец поручил сначала выпустить полную 100.74, затем отдельным этапом проверить/выпустить обновление 100.75.
- **Stable:** A1-615 / CELIKOM **100.74 / 24025702**. Исходная сборка [52988068719](https://github.com/manufact-test/nomusic/actions/runs/52988068719), artifact ID `18339757442`, artifact `celikom-a1-615-10074-24025702-update-existing-private-encrypted`.
- **APK:** `CELIKOM-A1-497-24025702-UPDATE-CENTER-OWNER-CANDIDATE.apk`, **72,687,654 bytes**, SHA-256 `809df622468a3b82f76464be1611d00341cb2da3242e2190d921bce85c32d6c6`; package `pro.celikom.yandex.nativeclonelab`; permanent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Protected approval:** [53034300914](https://github.com/manufact-test/nomusic/actions/runs/53034300914) SUCCESS. **Root-only Floki publication:** [53034695086](https://github.com/manufact-test/nomusic/actions/runs/53034695086) SUCCESS. Initial root attempt [53034535395](https://github.com/manufact-test/nomusic/actions/runs/53034535395) stopped at a stale regression assertion; test was corrected to pin the historical A1-615 artifact in the root promotion workflow, then the full root workflow passed. No checks were bypassed.
- Root logs: `A1_497_EXACT_SIGNED_METADATA_PASS`, `A1_497_AUTHENTICATED_APK_INTAKE_RECEIPT_PASS`, `A1_497_ROOT_CANDIDATE_SIGNATURE_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_497_PUBLIC_FEED_AND_ROOT_ACCEPTANCE_RECEIPT_PASS`, `A1_497_PUBLIC_HTTPS_FEED_BYTES_PASS`.
- Immutable APK: `https://celikom.com/releases/android/a1/24025702-809df622468a3b82f76464be1611d00341cb2da3242e2190d921bce85c32d6c6.apk`; generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`; Stable feed: `https://celikom.com/updates/android/a1-stable.json`.
- One complete APK from 16 Yandex Music splits + CELIKOM module, **not** a delta patch. Build provenance remains `UPDATE_EXISTING` / `first_install_authorized=false`; no legacy A1-514 first-install mode was enabled. Real clean-install ability must still be confirmed on the owner's second device.
- **Next step:** clean install 100.74 on a separate phone without CELIKOM; verify first launch, Yandex ID login and basic playback. If successful, next stage is 100.75 / 24025703 over 100.74.
- A1-616 / 100.75 remains private candidate only: owner run [53024375281](https://github.com/manufact-test/nomusic/actions/runs/53024375281), artifact ID `18354793189`, SHA-256 `4585de88448d7488f84c60183ee4380e8da4e93f453c59c22467243d1b27fbbd`; not yet published.
- APK/feed HTTPS bytes were verified by the root publisher. Anonymous visibility of the site page `celikom.com/#install` is still unverified because website documentation describes the site as closed; do not claim the page is publicly accessible or remove site-wide access protection as part of this Android release.

---

---

## A1-616 — 31.12.2026: CELIKOM 100.75 / 24025703 private support-evidence APK

- **PR/source:** [PR #196](https://github.com/manufact-test/nomusic/pull/196), head `7c10f8fe6b160fe5e2830a8844d4d47c1042dab0`, merged commit `06c57225dc50fad0133e34f0974d49152cd9b660`. Release-prep commit `6faec8e0aa1e1a889f7db08f06a984bb1e473a9e`.
- **Release:** A1-616 / CELIKOM **100.75 / versionCode 24025703**, package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING` only over **100.74 / 24025702**. `first_install_authorized=false`, `product_release=false`, `native_runtime_tested=false`.
- **Owner workflow:** [53024375281](https://github.com/manufact-test/nomusic/actions/runs/53024375281) SUCCESS; `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`. A1-562 [53024375218](https://github.com/manufact-test/nomusic/actions/runs/53024375218) and A1-563 [53024375223](https://github.com/manufact-test/nomusic/actions/runs/53024375223) SUCCESS. First-install authorization step was skipped.
- **Ordinary APK delivered:** `CELIKOM-A1-497-24025703-UPDATE-CENTER-OWNER-CANDIDATE.apk`, **72,691,750 bytes**, SHA-256 `4585de88448d7488f84c60183ee4380e8da4e93f453c59c22467243d1b27fbbd`. The decrypted file matches the delivery manifest byte-for-byte.
- **Encrypted artifact:** GitHub artifact ID `18354793189`, ZIP size **72,722,386 bytes**, ZIP SHA-256 `448deb7036228318aebf41876ba8c3efcb55ccf8a3a7aff20f1897011228e758`; CMS file SHA-256 `01c90aff986e01f2356db83222bc1e83d6a51357164ea3b5eb31360a9694fb2b`. Recipient cert fingerprint `67:FE:81:C5:6F:AC:1C:1D:14:53:44:B6:9A:0E:3F:AF:90:05:CF:66:07:F4:E2:6C:A2:7D:59:26:C3:EE:FC:4F`; owner P12 fingerprint matched and dummy CMS encrypt/decrypt round-trip passed. Public artifact contains no plaintext APK.
- **APK signature:** `apksigner verify` SUCCESS using v3. Permanent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; signer unchanged. Upstream Android `versionName` remains `2025.10.4 #120.1gpr`; CELIKOM release is tracked separately as 100.75 / 24025703.
- **Server deployment:** Floki maintenance run `53022764862`, request commit `838bc3d8cf99f15ded69dfaefe3b43559d1e6571`, source merge commit `06c57225dc50fad0133e34f0974d49152cd9b660`. Exactly `server/src/Support/AndroidSupportDiagnostics.php`, `SongReport.php`, `SupportService.php` deployed together. All three PHP lint checks passed; PHP-FPM reload passed; API health/config HTTP 200; unauthenticated auth/resolve boundaries HTTP 401. No database migrations or ticket writes. Rollback backup: `/root/celikom-a1-616-backup-06c57225dc50fad0133e34f0974d49152cd9b660`.
- **Runtime/owner acceptance:** Redroid guest APEX infrastructure prevented automated native runtime test; physical HONOR 50 runtime remains NOT TESTED. Owner will install 100.75 over 100.74 and submit two real support reports. End-to-end is not accepted until both reports are visible to admins with matching Android client/report version and bounded diagnostics.
- **Publication:** No Stable/OTA/Store/site publication. Public Stable remains A1-614 / 100.73 / 24025701. Do not promote 100.75 without separate explicit owner approval.

---

## A1-615 — 31.12.2026: 100.74 / 24025702 — published Stable; clean-install test pending

- **Владелец поручил:** использовать последнюю A1-615 / CELIKOM 100.74 / versionCode 24025702 целиком; все диагностические изменения оставить. Цель — один самостоятельный APK для сайта, содержащий 16 проверенных Yandex Music splits и CELIKOM module.
- **Точный существующий APK:** owner run [52988068719](https://github.com/manufact-test/nomusic/actions/runs/52988068719) SUCCESS; encrypted artifact ID `18339757442`; artifact `celikom-a1-615-10074-24025702-update-existing-private-encrypted`; APK size 72 687 654 bytes; SHA-256 `809df622468a3b82f76464be1611d00341cb2da3242e2190d921bce85c32d6c6`; permanent owner signer unchanged.
- **Один APK, не patch:** build provenance `UPDATE_EXISTING` описывает сценарий проверки установленной подписи. Builder подтверждает один APK из 16 Yandex splits + CELIKOM module; этот же полный APK может быть установлен на чистое устройство. Повторно собирать 100.74 с тем же versionCode не нужно: используем точные уже проверенные байты.
- **Stable baseline:** A1-614 / 100.73 / 24025701, APK SHA `1e02258fd9c9fea9c6f013f786f13ac6acd8e8e3ae1b00b997cad4d8ae5f1e97`; Stable feed и generic APK опубликованы.
- **Исторический риск:** старая first-install попытка A1-514 на 100.13 падала после принятия условий Яндекса. Не использовать 100.13; обязательно проверить чистую установку и первый вход на точном APK 100.74 до публикации.
- **Release branch:** `feature/android-a1-615-first-install-stable-20261231`. В нём обновлены только owner-stage/root release pins на A1-615 artifact и versionCode 24025702; функциональный builder, A1-615 code, постоянный signer и install mode не меняются.
- **Ожидаемый encrypted artifact:** `celikom-a1-615-10074-24025702-update-existing-private-encrypted`. В релизном provenance сохраняется `UPDATE_EXISTING` over 100.73 и `first_install_authorized=false`; clean-install acceptance подтверждается реальной установкой, а не новым build flag.
- **Публичная публикация выполнена:** approval run `53034300914`, root promotion `53034695086`. Следующий шаг — clean-device acceptance 100.74. Owner-stage и root pins A1-615 сохранены для истории; для 100.75 их потребуется обновить под новый точный candidate.
- Подробная процедура: `docs/android/APK-RELEASE-PLAYBOOK.md`. Runtime/audio/STOP-Start не считать PASS без реального теста.

---
## A1-611 — 31.12.2026: PRIVATE 100.70 / 24025698 APK BUILT AND DECRYPTED; HONOR 50 TEST PENDING

- **Код:** PR [#188](https://github.com/manufact-test/nomusic/pull/188) объединён в `main` (merge commit `bf79ecbf87f2ffd770e4fd672393ced089a798ca`); PR head `ee57485ab0ce45d543c2b5c0820a2258da50577f`. Source commit сборки: `a7455cf31137797c74f90d47d618ecb46731fc1b`.
- **Поведение:** A1-611 использует только существующее точное selected-playback proof (selected signed read + PLAYING) для presentation статуса существующей версии при UNKNOWN/NONE/не той редакции каталога. Перед показом повторно сверяются тот же song object/revision/owner epoch/account/session scope/MediaSession/publisher identity. Не добавляет resolver, ID-A/ID-B lookup, GET/POST, action entitlement, audio/decoder/queue changes. Existing Suggest/Upload fences A1-609/610 сохранены.
- **Проверки:** все PR CI checks — SUCCESS; A1-562 [#52852156257](https://github.com/manufact-test/nomusic/actions/runs/52852156257) SUCCESS; A1-563 [#52852156396](https://github.com/manufact-test/nomusic/actions/runs/52852156396) SUCCESS. Финальный owner workflow [#52852156288](https://github.com/manufact-test/nomusic/actions/runs/52852156288): `validate-private-target-generators=SUCCESS` (20/20), `build-and-deliver=SUCCESS`; first-install gate SKIPPED. После восстановления стандартного transport certificate и обновления docs commit `2fa4a8625f712732ab71c6667f4704fa7b04406a` прошёл owner validation 20/20, `build-and-deliver=SKIPPED`; A1-562 [#52854406747](https://github.com/manufact-test/nomusic/actions/runs/52854406747) и A1-563 [#52854406849](https://github.com/manufact-test/nomusic/actions/runs/52854406849) — SUCCESS. Повторной APK-сборки не было.
- **APK:** CELIKOM `100.70 / 24025698`, package `pro.celikom.yandex.nativeclonelab`, только `UPDATE_EXISTING` поверх 100.69 / 24025697. `first_install_authorized=false`, `product_release=false`; прежняя постоянная owner-подпись, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Переданный файл:** `CELIKOM-10070-24025698.apk`, **72 683 558 байт**, SHA-256 `8088f08f0aee4242e462628917d09cf1fd8f567a430a405a1f3ca840eb332931`. Android manifest versionName `2025.10.4 #120.1gpr`; CELIKOM version — 100.70 / 24025698.
- **Транспорт:** GitHub artifact ID `18282543477`, `celikom-a1-611-10070-24025698-update-existing-private-encrypted.zip`, размер 72 713 559 байт, ZIP SHA-256 `b2e8cd0bd6d5f4df6e4fd32e5ca4e4fb034f1e2108415a05b30393dc6fa5c347`. CMS SHA-256 `dd129b1bfa519ca96348ffb7861965e39c6ffd63c88312d62bc2e2e5540c0d94`; CMS EnvelopedData AES-256-CBC / RSA-3072. В artifact только CMS и metadata, plaintext APK отсутствовал. Локальная расшифровка успешна; APK size/SHA совпали с PRIVATE-DELIVERY-MANIFEST и SHA256SUMS.
- **Подпись:** workflow `apksigner verify` SUCCESS; owner signer SHA совпал с persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Временный transport cert fingerprint `CC:79:28:14:BF:CC:DC:FB:58:4D:81:54:21:A6:38:9A:A7:65:99:E4:38:14:24:74:8E:FC:AA:16:49:3B:3F:7B`; после доставки стандартный сертификат восстановлен (fingerprint `95:84:32:7A:96:34:20:09:84:0F:17:2E:99:86:AF:5D:54:9A:4F:5B:FC:D0:95:37:9B:D8:68:0C:E3:0C:E6:E7`), временный закрытый ключ удалён. Постоянная подпись APK не менялась.
- **Runtime:** provenance содержит `native_runtime_tested=false`, `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`; фактическая проверка на HONOR 50 не выполнена. Не заявлять runtime PASS до подтверждения владельца.
- **Границы:** одна приватная APK; без first-install, удаления данных, Stable/OTA/Floki/Store или публичной публикации. Новую APK не собирать без отдельного поручения владельца.

**Текущий результат:** обычная подписанная APK собрана, расшифрована, сверена по SHA/размеру/manifest и проверена workflow signer gate. Ждём ручную проверку A1-611 на HONOR 50.

---

## A1-609/610 — 30.12.2026: PRIVATE 100.69 / 24025697 APK BUILT AND DECRYPTED; HONOR 50 TEST PENDING

- **Код:** PR [#187](https://github.com/manufact-test/nomusic/pull/187) объединён в `main` (merge commit `e56f4beba1aa7f1956c5fe9e9555ae3c6cc04a24`); PR head `4b25dabc758b7a5ff7ede3387089cd17a21f3871`. Source commit сборки: `94a0cf4535420280765d133e54bf0ee71ca1c0da`.
- **Поведение:** A1-609 привязывает Suggest/Upload к точному live selected-source action anchor, используя уже проверенный ID-B result; без дополнительного GET/POST, таймеров, fallback или автоматического повтора. A1-610 добавляет точную selected-source signed-read provenance к существующему UI playback gate; не меняет audio/decoder/queue и команды воспроизведения. Существующие owner/session/revision/identity/PLAYING fences сохранены.
- **Проверки:** все три PR CI — SUCCESS; A1-562 [#52841199789](https://github.com/manufact-test/nomusic/actions/runs/52841199789) SUCCESS; A1-563 [#52841199750](https://github.com/manufact-test/nomusic/actions/runs/52841199750) SUCCESS. Финальный owner workflow [#52841199869](https://github.com/manufact-test/nomusic/actions/runs/52841199869): `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`; first-install gate SKIPPED.
- **APK:** CELIKOM `100.69 / 24025697`, package `pro.celikom.yandex.nativeclonelab`, только `UPDATE_EXISTING` поверх 100.68 / 24025696. `first_install_authorized=false`, `product_release=false`; прежняя постоянная owner-подпись, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Переданный файл:** `CELIKOM-10069-24025697.apk`, **72 683 558 байт**, SHA-256 `0b6e5f84b59ad8522580c61981be373a1ab0cd5695ea9558999e17f5cfaf6b77`. Android manifest versionName `2025.10.4 #120.1gpr`; CELIKOM version — 100.69 / 24025697.
- **Транспорт:** GitHub artifact ID `18278566387`, `celikom-a1-610-10069-24025697-update-existing-private-encrypted.zip`, размер 72 713 491 байт, ZIP SHA-256 `5894921799ef50fe7934968214e5268d8922edd4e52a445fc9d4ea72e193fd11`. CMS SHA-256 `b568dc32572b48cdb0ffbe6eb9a50f098889a24d773475a8748267a3dd405bae`; CMS EnvelopedData AES-256-CBC / RSA-3072. В artifact только CMS и метаданные, plaintext APK отсутствовал. Локальная расшифровка успешна; размер/SHA APK совпали с PRIVATE-DELIVERY-MANIFEST, все файлы ZIP прошли SHA256SUMS.
- **Подпись:** workflow `apksigner verify` SUCCESS; owner signer SHA совпал с persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Временный transport cert fingerprint `D2:67:5E:4A:CD:76:39:0E:19:7F:D7:F6:94:9C:DB:EC:2F:FB:99:07:AB:7B:FE:78:B8:44:70:FE:CB:FD:95:77`; после доставки стандартный сертификат восстановлен (fingerprint `95:84:32:7A:96:34:20:09:84:0F:17:2E:99:86:AF:5D:54:9A:4F:5B:FC:D0:95:37:9B:D8:68:0C:E3:0C:E6:E7`), временный закрытый ключ удалён. Постоянная подпись APK не менялась.
- **Runtime:** provenance содержит `native_runtime_tested=false`, `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`; фактическая проверка на HONOR 50 не выполнена. Не заявлять runtime PASS до подтверждения владельца.
- **Границы:** одна приватная APK; без first-install, удаления данных, Stable/OTA/Floki/Store или публичной публикации. Новую APK не собирать без отдельного поручения владельца.

**Текущий результат:** обычная подписанная APK собрана, расшифрована, сверена по SHA/размеру/manifest и проверена workflow signer gate. Ждём ручную проверку A1-609/610 на HONOR 50.

---

## A1-607/608 — 30.12.2026: PRIVATE 100.68 / 24025696 APK BUILT AND DECRYPTED; HONOR 50 TEST PENDING

- **Код:** PR [#186](https://github.com/manufact-test/nomusic/pull/186) объединён в `main` (merge commit `bc37398493e04b4c04443f646bbe49cf0262cdfd`); PR head `0e2ae50ff5e012e653b3f3d76f3ccc4795de923c`. Source commit сборки: `3f70b0847f802e30c87bbf673bbbcbb0bde88bd8`.
- **Поведение:** A1-607 добавляет UI-only witness точного положительного signed child read, возвращённого через синхронный внешний DataSource read, без изменений аудио/декодера/очереди. A1-608 восстанавливает явный повтор Suggest только после definite pre-POST TRACK_CHANGED при том же треке и свежем verified NONE/NONE; без дополнительного запроса и автоматического POST. A1-606 ожидание и существующие строгие owner/session/source/identity/PLAYING fences сохранены.
- **Проверки:** PR #186 — все три CI SUCCESS; A1-562 [#52827701029](https://github.com/manufact-test/nomusic/actions/runs/52827701029) SUCCESS; A1-563 [#52827701049](https://github.com/manufact-test/nomusic/actions/runs/52827701049) SUCCESS; owner prebuild [#52824550799](https://github.com/manufact-test/nomusic/actions/runs/52824550799) SUCCESS. Финальный owner workflow [#52827701027](https://github.com/manufact-test/nomusic/actions/runs/52827701027): `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`; first-install gate SKIPPED.
- **APK:** CELIKOM `100.68 / 24025696`, package `pro.celikom.yandex.nativeclonelab`, только `UPDATE_EXISTING` поверх 100.67 / 24025695. `first_install_authorized=false`, `product_release=false`; прежняя постоянная owner-подпись, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Переданный файл:** `CELIKOM-10068-24025696.apk`, **72 675 366 байт**, SHA-256 `72835210d0b1f295e0d8bfa042ce1bd613fba56e46660bf67032270ae836cb0d`. Android manifest versionName `2025.10.4 #120.1gpr`; CELIKOM version — 100.68 / 24025696.
- **Транспорт:** GitHub artifact ID `18273705544`, `celikom-a1-608-10068-24025696-update-existing-private-encrypted.zip`, размер 72 705 149 байт, ZIP SHA-256 `33368bb2d9a405391ede010c884f58a9cbeddd708814c2910bcadc655333462e`. CMS SHA-256 `0b8ae0114498ca4a30251e0dd6c9139ac89c7dc02552807833b33b485b20f91f`; CMS EnvelopedData AES-256-CBC / RSA-3072. В artifact только CMS и метаданные, plaintext APK отсутствовал. Локальная расшифровка успешна; размер и SHA совпали с PRIVATE-DELIVERY-MANIFEST.
- **Подпись:** workflow `apksigner verify` SUCCESS; owner signer SHA совпал с persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Временный transport cert fingerprint `37:D0:E6:6B:12:A4:F2:AC:4E:DC:76:41:88:3D:85:79:A5:85:97:4B:DA:32:20:2C:B4:0D:E0:FD:83:CD:0F:7F`; после доставки стандартный сертификат восстановлен (fingerprint `95:84:32:7A:96:34:20:09:84:0F:17:2E:99:86:AF:5D:54:9A:4F:5B:FC:D0:95:37:9B:D8:68:0C:E3:0C:E6:E7`), временный закрытый ключ удалён. Постоянная подпись APK не менялась.
- **Runtime:** provenance содержит `native_runtime_tested=false`, `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`; фактическая проверка на HONOR 50 не выполнена. Не заявлять runtime PASS до подтверждения владельца.
- **Границы:** одна приватная APK; без first-install, удаления данных, Stable/OTA/Floki/Store или публичной публикации. Новую APK не собирать без отдельного поручения владельца.

**Текущий результат:** обычная подписанная APK собрана, расшифрована, сверена по SHA/размеру/manifest и проверена workflow signer gate. Ждём ручную проверку A1-607/608 на HONOR 50.

---

## A1-606 — 30.12.2026: PRIVATE 100.67 / 24025695 APK BUILT AND DELIVERED; HONOR 50 TEST PENDING

- **Код:** PR [#185](https://github.com/manufact-test/nomusic/pull/185) объединён в `main` (squash commit `50c70872644b3c9bdbd07c1afb8f921ec7779b9e`); исходный PR commit `d4a6a49be3776ea7be48efd2462f07cb69c9ea26`. Source commit сборки: `b9148f8c8066a037b3db5411ad7eb73cbe708b36`.
- **Поведение:** A1-606 сохраняет незавершённое ожидание audio PENDING точного Publisher ID при переключении песен и Stop/Start в рамках той же авторизованной сессии. Ожидание снимается только после точного подтверждения воспроизведения выбранного CELIKOM-источника; смена аккаунта/сессии очищает ожидание.
- **Проверки:** три PR CI — SUCCESS; A1-562 [#52813928594](https://github.com/manufact-test/nomusic/actions/runs/52813928594) PASS; A1-563 [#52813928504](https://github.com/manufact-test/nomusic/actions/runs/52813928504) PASS; owner prebuild [#52813257659](https://github.com/manufact-test/nomusic/actions/runs/52813257659) SUCCESS. Финальный owner workflow [#52814935225](https://github.com/manufact-test/nomusic/actions/runs/52814935225): `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`.
- **APK:** CELIKOM `100.67 / 24025695`, package `pro.celikom.yandex.nativeclonelab`, только `UPDATE_EXISTING` поверх 100.66 / 24025694. `first_install_authorized=false`, `product_release=false`; прежняя постоянная owner-подпись, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Переданный файл:** `CELIKOM-10067-24025695.apk`, **72 671 270 байт**, SHA-256 `1031f54d67bf7663cc7820a86f7d555e99792d18680df53b3e22f679d058e10f`. CMS artifact ID `18267808566`, имя `celikom-a1-606-10067-24025695-update-existing-private-encrypted`; ZIP SHA-256 `3f33fb03e0925fb9adbd4e8760339bc823d4fbbd6140a6bddfd35c9bc1e902e5`; зашифрованный CMS SHA-256 `0902c03970d1303afc5b7cb05b5733fa786362857b8bdafdc29061f2fba8f494`. В GitHub artifact находился только CMS и метаданные, не plaintext APK.
- **Проверка доставки:** локальная расшифровка прошла; размер и SHA-256 обычной APK совпали с PRIVATE-DELIVERY-MANIFEST и BUILD-PROVENANCE. В workflow `apksigner verify` и signer gate прошли; локально извлечённый signer certificate SHA-256 совпал с постоянным owner signer. Transport certificate fingerprint `68:A0:8E:09:63:28:F8:65:B9:AF:4C:5F:F9:5F:FF:18:E8:B1:4D:7E:7D:5A:5B:A3:84:0C:A0:F7:7F:63:07:7C`.
- **Runtime:** provenance содержит `native_runtime_tested=false`, `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`; фактическая проверка на HONOR 50 не выполнена. Не заявлять runtime PASS до подтверждения владельца.
- **Transport cleanup:** после доставки стандартный публичный сертификат owner workflow восстановлен; временный закрытый транспортный ключ удалён после расшифровки. Постоянная подпись APK и application source после build commit не менялись.
- **Промежуточные проверки:** prebuild остановил несколько ранних запусков из-за устаревших 100.66/24025694 guards в контрольных тестах; guards исправлены, A1-562/A1-563 и финальный owner prebuild повторно прошли. Ни один из ранних остановленных запусков не передал APK.
- **Границы:** одна приватная APK; без first-install, удаления данных, Stable/OTA/Floki/Store или публичной публикации.

**Текущий результат:** обычная подписанная APK собрана, локально расшифрована, проверена по SHA/размеру/подписи и передана владельцу. Ждём ручную проверку A1-606 на HONOR 50. Следующую APK не собирать без отдельного поручения владельца.

**Операционная инструкция для следующих приватных сборок:** см. [APK-RELEASE-PLAYBOOK.md](APK-RELEASE-PLAYBOOK.md). Актуальная передача и статус 100.67 находятся в начале [NEXT-CHAT.md](NEXT-CHAT.md).

---

## A1-604 — 30.12.2026: PRIVATE 100.66 / 24025694 APK BUILT AND DELIVERED; HONOR 50 TEST PENDING

- **Код:** PR [#184](https://github.com/manufact-test/nomusic/pull/184) объединён в `main` (merge commit `ffb6be955ce04b92155f58c14b87fc08a0ded9c9`). Source commit сборки: `8b66687643c6a8f5288c2106a96de6b70e99b294`. После сборки стандартный транспортный сертификат workflow восстановлен commit `aa24b2f53f62f09e1351735b26509323d9541db5`; app source и постоянная подпись не менялись.
- **Поведение:** A1-604 восстанавливает обычный approved UI для уже одобренных песен, включая старые PENDING proposal receipts. Реальный same-song audio PENDING → APPROVED сохраняет playback hold A1-603 до точного чтения CELIKOM-аудио выбранным источником при PLAYING.
- **Проверки:** A1-562 [#52790441145](https://github.com/manufact-test/nomusic/actions/runs/52790441145) PASS; A1-563 [#52790441198](https://github.com/manufact-test/nomusic/actions/runs/52790441198) PASS; owner workflow [#52791740508](https://github.com/manufact-test/nomusic/actions/runs/52791740508) — `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`. Повторная проверка восстановленного workflow [#52793673117](https://github.com/manufact-test/nomusic/actions/runs/52793673117) SUCCESS.
- **APK:** CELIKOM `100.66 / 24025694`, package `pro.celikom.yandex.nativeclonelab`, только `UPDATE_EXISTING` поверх 100.65 / 24025693. `first_install_authorized=false`; прежняя постоянная подпись, owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Переданный файл:** `CELIKOM-10066-24025694.apk`, 72 671 270 байт, SHA-256 `4728f9a8d563480893487e7517f97a82cc308125e2faddb2aaf0b0af59c59ed5`. CMS artifact ID `18259425812` содержал только зашифрованный файл; локальная расшифровка прошла, fingerprint временного transport certificate и SHA/размер совпали с manifest. Владелец получил непосредственно обычный `.apk`, не ZIP.
- **Промежуточные попытки:** run [#52788137826](https://github.com/manufact-test/nomusic/actions/runs/52788137826) остановлен prebuild gate из-за старого номера в workflow. Run [#52788445494](https://github.com/manufact-test/nomusic/actions/runs/52788445494) собрал APK и подтвердил постоянную подпись, но финальная проверка ожидала старое имя с `24025693`; artifact не был загружен и файл не передавался. Номер и filename guards исправлены до финального успешного run.
- **Runtime:** provenance содержит `native_runtime_tested=false`, `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`; фактическая проверка на HONOR 50 не выполнена. Не заявлять runtime PASS до подтверждения владельца.
- **Границы:** одна приватная APK; без first-install, удаления данных, Stable/OTA/Floki/Store или публичной публикации. Временный транспортный ключ не использовался для подписи APK, не загружался в GitHub и удалён после расшифровки.

**Текущий результат:** сборка и подпись подтверждены; ждём ручную проверку обеих задач на HONOR 50. Следующую APK не собирать без отдельного поручения владельца.

---

## A1-603 — 30.12.2026: PRIVATE 100.65 / 24025693 APK DELIVERED; HONOR 50 TEST PENDING

- **Код:** PR [#183](https://github.com/manufact-test/nomusic/pull/183) объединён в `main` (merge commit `073c2441833227f1cd7e32082f2b2a667db293a3`). В эту же версию включён откат ошибочной A1-602 (rollback commit `9ad77e81384a0294fb6bc91fdca1254af70b78d0`).
- **Проверки:** A1-562 [#52772441344](https://github.com/manufact-test/nomusic/actions/runs/52772441344) PASS; A1-563 [#52772441262](https://github.com/manufact-test/nomusic/actions/runs/52772441262) PASS. Финальная сборка [#52772441338](https://github.com/manufact-test/nomusic/actions/runs/52772441338): оба обязательных job SUCCESS.
- **APK:** CELIKOM `100.65 / 24025693`, package `pro.celikom.yandex.nativeclonelab`, только `UPDATE_EXISTING` поверх 100.64. Подпись прежняя, owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Fresh install и public release не разрешались.
- **Переданный файл:** `CELIKOM-10065-24025693.apk`, 72 671 270 байт, SHA-256 `227d4519e145188e1410b42cdbe2fa3ba631a466c8a31bf9c5bf4d7e4c27d6b0`. Передан владельцу именно обычный устанавливаемый `.apk`, не ZIP.
- **Текущий результат:** сборка и подпись подтверждены. Физическая установка и проверка поведения на HONOR 50 ещё не подтверждены; ждём отзыв владельца или диагностический TXT. Stable/OTA/Floki/Store не менялись.

---

## A1-602 — 30.12.2026: ОТКЛОНЕНА И ОТКАЧЕНА; ЕЁ ИСПРАВЛЕНИЕ ВОШЛО В A1-603

- A1-602 / CELIKOM `100.64 / 24025692` содержала неправильное поведение: UI переключался по серверному APPROVED раньше, чем CELIKOM-подмена реально начинала воспроизводиться. Это не было принято владельцем.
- Ошибочная реализация откатана commit `9ad77e81384a0294fb6bc91fdca1254af70b78d0`. Самостоятельную APK только с этим откатом не выпускали.
- Правильная задача реализована в PR #183: сохранять прежний UI до фактического чтения CELIKOM-аудио текущего выбранного источника в состоянии PLAYING; после подтверждения существующие элементы основного окна и шторки переключаются вместе.
- Итоговая APK 100.65 включает и откат A1-602, и исправление A1-603. Не возвращаться к старой реализации и не повторять откат отдельно.

---

## A1-601 — 29.12.2026: PRIVATE 100.63 / 24025691 BUILT AND DIRECT APK DELIVERED — HONOR50 RUNTIME PENDING

- **Status:** one private owner-signed CELIKOM 100.63 / versionCode `24025691` was built successfully and the owner received one ordinary `.apk` file directly in chat. HONOR 50 installation/runtime acceptance has not yet been confirmed.
- **Scope:** only task 2 — persist the verified exact-ID-B serial used by the accepted Suggest POST with its local receipt; a same/older `NONE/NONE` GET cannot erase a legitimate PENDING receipt after WebView recreation; only a newer exact-ID-B `NONE/NONE` GET clears the stale receipt after admin deletion.
- **PRs:** #180 merged as `55506ee49069cfe6bf66d6e56a306aa62c47080c`; #181 merged as `52b5e3c65f59bbfeffdd8b7686ee2b1e021b67fa`. PR #181 moves `suggestionReceiptVerifiedSerial` to the top-level `window-status` payload read by the renderer. The prior private build #605 is superseded and must not be installed.
- **Build:** [Actions #52562392767](https://github.com/manufact-test/nomusic/actions/runs/52562392767) — SUCCESS. Build source SHA `93127e96775b2bc37d71c6114db3d6dad3ba0516`. Private encrypted transport artifact ID `18161644767`, `celikom-a1-601-10063-24025691-update-existing-private-encrypted`.
- **Delivered APK:** `CELIKOM-10063-24025691.apk`; **72 667 174 bytes**; SHA-256 `582281edd93ba4bd261828925e7e03bf94d3bffe1755d5f120c05e9c31a2f5e1`. Package `pro.celikom.yandex.nativeclonelab`; versionCode `24025691`; owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Install mode `UPDATE_EXISTING` over 100.62 / 24025690; first install is not authorized.
- **Delivery cleanup:** a one-time recipient certificate was used only for the private handoff. The standard owner workflow was restored and that temporary public certificate was removed. Delivery-cleanup checkpoint is `02e339d495964026c0a9eaa25b4f8cc65ad258fa`; comparison with build SHA shows only the delivery workflow was restored and the temporary certificate removed. Application source did not change after the build. Subsequent main commits for this handoff are documentation-only.
- **Task 1 remains OPEN:** intermittent disabled/grey inner `[data-suggest-submit]` button in the ordinary Suggest form after leaving and returning to a song. It was not fixed in 100.63. The attempted automatic GET on song/account identity change was removed after it emitted a second `suggest-presence`. Do not reintroduce auto-read, polling, retries, timers, or per-payload GET.
- **New 100.62 diagnostic saved privately:** `/CELIKOM/Android/A1-601/Diagnostics/CELIKOM-A1-Diagnostics-1798552410686.txt`, 1 672 084 bytes / 5 802 lines, SHA-256 `d2144a2acc9bbfbf1c50ee247b53c34814aaa1533937a639159a382c2f744914`. It explicitly contains `WINDOW_BUILD_VERSION=V24025690`, so it is evidence from 100.62, not 100.63. Companion screenshot `Screenshot_20261229_165325.webp` is stored in the same private Library folder. Do not commit raw diagnostics to public GitHub.
- **Runtime status:** no HONOR 50 PASS has been claimed for 100.63. If the owner reports a new problem after installing it, request a fresh diagnostic with `WINDOW_BUILD_VERSION=V24025691`; do not treat the 100.62 file as a 100.63 trace.
- **Boundary:** private owner UPDATE_EXISTING only; no Stable/OTA/Floki/Store/public release. Do not touch ID-A/ID-B resolver/identity, audio core, lower audio-version status, API/server/admin/auth, Windows or Chrome extension. No uninstall/data clear. Current next chat is read-only only: inspect docs/PRs/diagnostics, report, then wait.

---

## A1-600 — 29.12.2026: PRIVATE 100.62 / 24025690 — HONOR50 TESTED; INTERMITTENT DISABLED SUGGEST BUTTON UNDER REVIEW

- **State:** implementation is on `feature/android-a1-600-suggest-proof-gap-20261229`; PR #179 merged as `ffb61e133c80bb6a99a98e4921fe5713cdcbc7a4`; all four source-only/prebuild workflows PASS. Private build #52511020861 succeeded; encrypted artifact 18140992420 is ready. Direct plaintext delivery awaits the matching CMS recipient private key. Candidate version CELIKOM 100.62 / `24025690`, `UPDATE_EXISTING` over 100.61 / `24025689`.
- **Root cause:** two exact-ID-B GETs returned `NONE/NONE` for «Зачем мне — ТРАВМА, safetypleace» ID-B `141248783` and «Вечно молодой — ГРАНЖ» ID-B `14705437`. A later temporary Source/MediaSession join gap caused `observe(null,...)` to erase the successful GET, leaving the reopened Suggest form with `UNKNOWN`. Repeated Source checks in the resolver, WebPanel and requestTrack compounded the transient failure.
- **Fix:** retain the fresh verified GET only for the same song object/revision/owner/account; real identity or ID-B changes still invalidate it. Remove duplicate pre-submit Source checks and leave one exact live ID-B guard after auth token acquisition immediately before POST. ID-A/ID-B resolver and audio core unchanged.
- **Tests:** all source-only/prebuild checks PASS:
- [A1-562 source-only + JVM](https://github.com/manufact-test/nomusic/actions/runs/52509998789) — PASS
- [A1-506 UI/current-song regressions](https://github.com/manufact-test/nomusic/actions/runs/52509998732) — PASS
- [A1-600 private prebuild validation](https://github.com/manufact-test/nomusic/actions/runs/52509998702) — validation PASS; build intentionally skipped
- [A1-563 protected ID-A/ID-B and Android Java compile](https://github.com/manufact-test/nomusic/actions/runs/52509998688) — PASS
  Build success and encrypted artifact details:
- [Private APK build #52511020861](https://github.com/manufact-test/nomusic/actions/runs/52511020861) — SUCCESS; encrypted artifact ID `18140992420`.
- Artifact: `celikom-a1-600-10062-24025690-update-existing-private-encrypted-v2.zip`.
- Plaintext APK declared by provenance: `CELIKOM-A1-497-24025690-UPDATE-CENTER-OWNER-CANDIDATE.apk`, **72,667,174 bytes**, SHA-256 `e5f85d1ecb6d0c307b6585a482e7d7137b1658f36b22db5e18c841ce9b9ec3aa`.
- Encrypted CMS SHA-256 `bddeea82261b1b035fb3aaffc32ff23de3a3fd4e16ccec92e7da12d01c7f5098`; archive ZIP SHA-256 `533c2922141417834caad5cbd44af974c1a491bcdc2d633585b27d7976173fc7`.
- Recipient certificate SHA-256 `AA:66:FE:E5:F9:B9:15:2B:62:96:82:3E:37:91:6D:FE:C8:72:ED:E6:AD:DD:E3:29:5F:B8:40:04:61:55:4E:24`. Matching private key is not available in the connected Library/Project/Conversation files, so the CMS has **not** been decrypted and no installable APK has been delivered. The only available Android signing P12 has a different certificate and was not used.
- A redundant private run `#52511116825` was triggered by a later path-matching commit; selected delivery candidate remains run `#52511020861`.
  Manifest/provenance contain the expected plaintext APK SHA and size, but they have not been independently rechecked after decryption. No HONOR 50 runtime PASS.
- **Delivery boundary:** private owner-signed UPDATE_EXISTING only; package `pro.celikom.yandex.nativeclonelab`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. No first-install, Stable, OTA, Floki, Store or public release.
- **Next:** obtain the matching recipient private key (certificate SHA above); decrypt the existing artifact without rebuilding; verify exact APK SHA/size/version/package/signer; upload plaintext APK to CELIKOM Library. Then owner installs over 100.61 and tests the two songs with 20+ shade open/close cycles, logo alternation, one POST per tap, A→B→A/account/owner changes, PENDING/REVIEWED protection, and Upload independence. A1-598 audio refresh remains a separate untested check.


### Runtime update — owner test on HONOR 50, 29.12.2026

- Владелец уже проверяет CELIKOM 100.62 / `24025690` на HONOR 50; текущий diagnostic TXT содержит `WINDOW_BUILD_VERSION=V24025690`.
- Общий результат: UI стабилен, самопроизвольных исчезновений/появлений не замечено. Примерно два раза после ухода с песни и возврата к той же песне внутренняя кнопка `Отправить предложение` в панели `Предложить песню` была визуально тусклой/disabled; при следующих открытиях снова активна. Полный runtime PASS не присваивать.
- Текущая диагностика: `CELIKOM-A1-Diagnostics-1798551108615.txt`, 1,488,013 bytes / 5,466 lines, SHA-256 `5beaa30ebd03dfdf95afd20b95a2e01ef8199f592904b09e8d1c9dd8634f39d2`. Она приложена в исходном разговоре. Сырой TXT не коммитить в публичный GitHub.
- Историческая запись выше о CMS decryption относится к артефакту build run #52511020861 на момент той проверки. Она не отменяет более поздний факт владельца: 100.62 запущена на HONOR 50 и диагностируется. Не повторять сборку, расшифровку или доставку APK как часть текущего задания; если потребуется точная сверка происхождения бинарника, поднять это отдельно, не блокируя read-only разбор кнопки.
- Новый редкий disabled-эпизод пока не объяснён. Не считать, что он автоматически вызван прежней A1-600 Source-gap причиной.
- **Следующий шаг только read-only:** изучить `CELIKOM-A1-600-10062-HONOR50-RUNTIME-FOLLOWUP-20261229.md`, `CELIKOM-A1-600-START-NEXT-CHAT-20261229.md` и текущий TXT; проверить код рендера `[data-suggest-submit]` и сопоставить реальные trace stages. После отчёта остановиться и ждать владельца.
- Никаких code/UI/instrumentation changes, APK 100.63, изменений ID-A/ID-B, audio core, нижнего статуса, API/server/admin, Windows/extension, CI или публичного релиза без отдельного GO.

---

## A1-599 — 29.12.2026: PRIVATE 100.61 / 24025689 BUILD COMPLETE — HONOR 50 RUNTIME PENDING

**Состояние:** исправление повторного открытия «Предложить песню» из Android-шторки включено в `main` через PR [#178](https://github.com/manufact-test/nomusic/pull/178), squash commit `55a8b447328199cf4e11e759a424b3dbe6c24709`. Delivery-only certificate rotation commit `eccb334555f9e450312f07ab456a7d3f7c811c1a`. Одна приватная подписанная APK CELIKOM **100.61 / 24025689** построена успешно: [Actions #52488119517](https://github.com/manufact-test/nomusic/actions/runs/52488119517) `SUCCESS`, artifact `18130557620` — **только зашифрованный CMS**, без публичной APK. Готовая APK `CELIKOM-A1-599-10061-24025689-UPDATE_EXISTING.apk` передана владельцу прямой ссылкой в чате, не опубликована в GitHub Releases/Stable/OTA/Floki/Store.

**Точная причина:** `lastVerifiedContributionDisplay` была памятью отдельного объекта `NativeCelikomWebPanel`. Notification reopen создавал новый WebView/WebPanel без прежнего подтверждённого `PENDING`, а временно отсутствующий source-join иногда блокировал свежий GET (`SOURCE_READY_SESSION_NOT_JOINED`), поэтому в новое окно уходил `UNKNOWN` вместо read-only pending-карточки. Решение — общий только для UI verified display cache, ограниченный точным song object/revision/ownerEpoch/account. Восстановленный статус `verifiedSerial=0`: **не является подтверждением для POST**. Поздние callback закрытой панели игнорируются. `requestStatus=PENDING/audioStatus=NONE` не смешиваются. `UNKNOWN` никогда не разрешает повторную отправку. Исправлен `у\\u00a0администраторов` и соседняя типографика без изменения оформления.

**Проверки:** красный regression на старом коде воспроизвёл дефект до правки; затем 20 циклов reopen плюс PENDING/REVIEWED/NONE/APPROVED, account/owner/revision/A→B→A/stale/offline и защита POST прошли. Android source-only [#52486142196](https://github.com/manufact-test/nomusic/actions/runs/52486142196) `SUCCESS`; общий CI [#52486142047](https://github.com/manufact-test/nomusic/actions/runs/52486142047) `SUCCESS`; Windows integration [#52486142105](https://github.com/manufact-test/nomusic/actions/runs/52486142105) `SUCCESS`. Owner APK workflow полностью `SUCCESS`, GOLDEN/ID-A/ID-B/DEX/signature/provenance gates пройдены, тесты не отключались. Физический HONOR 50 **НЕ проверен**, успешный runtime не заявлять.

**APK факты:** package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING` поверх 100.60 / 24025688, without uninstall/data wipe; `first_install_authorized=false`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; APK size **72 667 174 bytes**, SHA-256 `2ec9010082ff20703857ad3dbed78fd2122a4ee66c567fb54e8630c0c1134218`. Эти значения совпадают с `BUILD-PROVENANCE.json` и `PRIVATE-DELIVERY-MANIFEST.txt`; ZIP CRC и повторное CMS-decrypt/byte-compare APK локально прошли. Не путать `versionName` оригинального Yandex-пакета `2025.10.4 #120.1gpr` из manifest с внутренней версией CELIKOM 100.61.

**Дальше:** владелец установит APK поверх 100.60 и проверит «Мало мало — Цинк Уродов» ID-B `53151391`: минимум 20 последовательных notification reopen, чередование с логотипом, карточку `PENDING`, отсутствие новых POST и скачков. Затем отдельный первый реальный тест A1-598 нового `none/pending/rejected → approved` во время воспроизведения (пример старых контрольных `53151327` / `53151325`); аудио **ни PASS, ни FAIL**, A1-599 аудиоядро не менял. При проблеме — новый диагностический TXT, не лезть в ID-A/ID-B/audio без отдельного поручения. Rollback только через ещё больший подписанный versionCode; обычный downgrade без удаления данных не гарантирован.

---


## 29.12.2026 — A1-599 / HONOR 50 100.60 — REPEAT-NOTIFICATION SUGGEST REGRESSION; NEXT PRIVATE 100.61 PLAN (NO NEW APK YET)

**Фактически подтверждено на установленной 100.60 / 24025688:** пользователь прислал screenshots + `CELIKOM-A1-Diagnostics-1798530186685.txt` и воспроизвёл новую проблему: на «Мало мало — Цинк Уродов» (exact selected original ID-B `53151391`) сервер `requestStatus=PENDING`, `audioStatus=NONE`; открытие «Предложить песню» через логотип и первый вход из шторки показывает зелёную карточку «Предложение уже на проверке», **второй/последующий вход через Android-шторку после закрытия панели** иногда показывает вместо неё disabled «Отправить предложение». В логе verified `IDB_PRESENCE_RESPONSE=PENDING`, `IDENTITY_CHECK=ACCEPTED`, `STORE=APPLIED;PENDING`, но новая WebPanel получает `IDB_PRESENCE_WEBVIEW_PAYLOAD=UNKNOWN;NO_VERIFIED_IDB_STATUS` и `IDB_PRESENCE_GET=SKIPPED;SOURCE_READY_SESSION_NOT_JOINED`. **`WINDOW_STATUS_PAYLOAD=NONE` означает отсутствие аудиоверсии, а не отсутствие предложения.** Точная причина пока не доказана; проверять per-panel presentation cache / receipt / notification initial hydration.

**Вторая обязательная мелочь:** строка pending «Эта песня уже находится у администраторов на рассмотрении» оставляет короткое «у» в конце строки. В UI уже есть `на\u00a0рассмотрении`, дополнить `у\u00a0администраторов` либо кратко переформулировать без hanging preposition; не менять дизайн.

**Новая задача A1-599, чёткие ссылки:** [готовое первое сообщение для следующего чата](CELIKOM-A1-599-START-NEXT-CHAT-20261229.md), [ПОЛНОЕ ТЗ](CELIKOM-A1-599-10061-NOTIFICATION-SUGGEST-REOPEN-TZ-20261229.md), [forensic](CELIKOM-A1-599-10060-HONOR50-NOTIFICATION-SUGGEST-FORENSICS-20261229.md), [NEXT-CHAT](NEXT-CHAT.md). **Разрешено** следующему чату самому исправить узкий Android notification/WebPanel статус UI, прогнать регрессии и выдать **одну приватную подписанную UPDATE_EXISTING APK**, ориентир 100.61 / 24025689, signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`, только поверх 100.60 без удаления данных. **ЗАПРЕЩЕНО** трогать ID-A/ID-B/status-gates, audio P0, FileInfo/Cipher/renderer, Start/Stop, server/admin/API, Windows/extension, Stable/OTA/Floki/Store; никакого raw diagnostic TXT в GitHub, никаких ослабленных CI. **На момент данной записи** новая APK 100.61 **НЕ создана**, не подписана и не опубликована; дано ТЗ/разрешение на будущий отдельный цикл.

**A1-598 audio P0 в 100.60 ещё не проходил физическую приёмку:** пользователь прямо сказал, что тест нового approval во время воспроизведения не запускал; в логах нет `A1_598_APPROVED_SOURCE_REFRESH` — это не доказательство неисправности. Изменять audio P0 только в отдельном доказательном цикле после исправления UI. Не вводить тестовый статус `PASS` или `FAIL` без live evidence. Rollback с 24025689 требует higher-versionCode signed recovery, никогда не удалять приложение/данные.

---

## 29.12.2026 — A1-598 / CELIKOM 100.60 / 24025688 — PRIVATE SIGNED UPDATE_EXISTING APK READY; HONOR50 AUDIO PENDING

Владелец разрешил одну тестовую APK после P0 (автопереподготовка только той выбранной песни, у которой появился approval), P1 (шторка Suggest) и P2 (кнопка без визуального disabled-flash). PR [#177](https://github.com/manufact-test/nomusic/pull/177) squash-merged в `main`, source/package SHA **`4434ff592e588b0eb3c09453f5497c1ac099bdec`**. Старый FileInfo/Cipher/Start/Stop и frozen ID-A/ID-B сохранены; только точный one-shot same-song source action и read-only positive-byte verifier. Новых Stable/OTA/Floki/Store изменений нет.

**Реальная приватная сборка:** [owner Actions #52468618339](https://github.com/manufact-test/nomusic/actions/runs/52468618339), оба job `SUCCESS`. Artifact **18123900296** (`celikom-a1-497-24025688-update-center-owner-test-private`), в нём один `CELIKOM-A1-497-24025688-UPDATE-CENTER-OWNER-CANDIDATE.apk`, извлечён и передан владельцу как `CELIKOM-A1-598-10060-UPDATE_EXISTING.apk` (не ZIP). **72 667 174 байта**, проверенная на реальном файле SHA-256 **`957ba7a7066e5858598de09a21f6e164de8ce204c54c07308830874bf1fc91b2`**, совпала с `SHA256SUMS.txt` и `BUILD-PROVENANCE.json`, CRC ZIP PASS. Package `pro.celikom.yandex.nativeclonelab`; неизменный подтверждённый signer SHA-256 **`048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`**; `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`.

**Регрессии по исходникам:** Android [A1-562 #52468308026](https://github.com/manufact-test/nomusic/actions/runs/52468308026) SUCCESS; общий [CI #52468307893](https://github.com/manufact-test/nomusic/actions/runs/52468307893) SUCCESS; Windows [#52468307943](https://github.com/manufact-test/nomusic/actions/runs/52468307943) SUCCESS. Сборочный `BUILD-PROVENANCE.json`: `audio_tested=false`, `native_runtime_tested=false` — это **НЕ HONOR 50 PASS**. На устройстве пользователь должен подтвердить именно наблюдаемый переход none→approved, same-song replay, реальный звук альтернативной версии и прежнюю позицию, Stop/Start, pause, A→B→A, VPN и шторку. Песня, которая уже была approved до загрузки 100.60, не вызывает on-approval replay без новой смены статуса; не выдавать её тест за proof новой функции. Диагностика: `A1_598_APPROVED_SOURCE_REFRESH` и `A1_476_FIRST_POSITIVE_READ`.

**Rollback:** старую установленную 100.59 / `24025687` нельзя гарантированно установить поверх 100.60 / `24025688` без удаления данных; при необходимости выпускать отдельную recovery сборку **с ещё более высоким versionCode и прежней подписью**, не удалять приложение/данные. Публичный Stable не менялся. Следующую приватную сборку делать только после теста/поручения.

---

## 29.12.2026 — A1-598 HANDOFF / NEXT PRIVATE 100.60 CANDIDATE — ТЗ, БЕЗ ИСПРАВЛЕНИЯ И НОВОЙ APK

**Обязательное [полное ТЗ A1-598](CELIKOM-A1-598-10060-ANDROID-AUDIO-FIRST-PLAY-AND-NOTIFICATION-TZ-20261229.md)**, текущий [NEXT-CHAT](NEXT-CHAT.md). Владелец поручил следующему чату самостоятельно исправить P0 Android post-approval first-play join failure, P1 notification action delay и Suggest disabled ~10s при входе из шторки, P2 редкое моргание CTA только при воспроизводимости, затем собрать **одну приватную подписанную UPDATE_EXISTING APK** поверх 100.59 / 24025687. Возможный versionCode 24025688 / 100.60 при условии свободного номера. **Текущий этап — ТОЛЬКО документация/передача: никаких новых кодовых исправлений, APK, публикаций.** 100.59 физически показала рабочий UI/загрузку/статусы, но P0 и P1 подтверждены и остаются OPEN.

**Доказательства P0:** «БУГИ-ВУГИ» 53151327 / replacement 2344 и «БОНИ И КЛАЙД» 53151325 / 2338 опубликованы на FlokiNET правильно. Разрешение RESOLVE/GRANT/DTO приходит в Android немедленно; first Exo open CURRENT_SOURCE_NOT_ATTESTED / CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED, strict live Source join не готов. Владелец услышал подмену «БУГИ-ВУГИ» только спустя ~6 минут и 15–20 переключений; последующий диагностический файл CELIKOM-A1-Diagnostics-1798491966717.txt (не коммитить) показывает на setter_epoch=3 SAME_LIVE_SOURCE_READ_AND_ORIGINAL_ID / EXACT_TRACK_BOUND_MATCH. Это корреляция, не runtime byte-level доказательство. Контроль «Метамир» ID 42601865; живой READ-ONLY [аудит трёх песен #52384578262](https://github.com/manufact-test/nomusic/actions/runs/52384578262) подтвердил: active approved, MP3 intact, resolve found=true, signed grant valid, HTTP HEAD 200 для каждой. Сервер/Windows/extension/ID/админку НЕ ПЕРЕПИСЫВАТЬ.

**P1:** notify buttons появляются поздно; Suggest из notification disabled около 10 сек, из панели без задержки; Upload из notification работает. Нужен один verified GET/current song path, не ослаблять защиту POST. **P2:** редкое моргание CTA из старых тестов, только минимально и при воспроизводимости. Не трогать уже принятый дизайн 100.59 и действия/иконки.

**Источники:** последняя owner signed APK 100.59 — [run #52373230431](https://github.com/manufact-test/nomusic/actions/runs/52373230431), artifact 18083267310, SHA-256 9a94b6880182da6a55e08ae3bda4f70f9cb10550cddba61fd2cc09c2072f668e, owner signer 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf; package pro.celikom.yandex.nativeclonelab. SOURCE PASS не означает HONOR50 playback PASS. Никаких Stable, OTA, Floki, Store, публичных релизов. Rollback только новый higher-versionCode signed recovery, без удаления данных.

---

## 28.12.2026 — A1-594 / CELIKOM 100.59 / 24025687 — PRIVATE APK VERIFIED; HONOR50 RUNTIME PENDING

[Owner private run #52373230431](https://github.com/manufact-test/nomusic/actions/runs/52373230431) SUCCESS, source/build SHA `badd505884c9a5da33c1607578f67d578121d5f6`; A1-562 [#52373230468](https://github.com/manufact-test/nomusic/actions/runs/52373230468) SUCCESS; A1-563 [#52373230497](https://github.com/manufact-test/nomusic/actions/runs/52373230497) SUCCESS. Private artifact ID **18083267310**, extracted original APK `CELIKOM-A1-497-24025687-UPDATE-CENTER-OWNER-CANDIDATE.apk`, 72 663 078 bytes; verified SHA-256 **`9a94b6880182da6a55e08ae3bda4f70f9cb10550cddba61fd2cc09c2072f668e`** versus provenance + SHA256SUMS. Package `pro.celikom.yandex.nativeclonelab`, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` owner-verified and same as 100.58, `UPDATE_EXISTING` without app/data removal. APK linked directly to owner, not ZIP.

Only upload panel duplicate status, added top-button badge and notification duplicate C icons/MediaStyle changed. Protected Suggest, ID-A/ID-B, audio, server, auth and stable channels unchanged. **Real audio approval playback and cross-platform propagation problem from user's 100.58 diagnostics is still OPEN, not resolved in 100.59; physical 100.59 runtime is PENDING.** No Stable/OTA/Floki/Store or other public deployment. Read the new top section of NEXT-CHAT.md for the accurate P0 boundary and same-track trace plan.

---

## 28.12.2026 — A1-593 / CELIKOM 100.58 / 24025686 — PRIVATE OWNER SIGNED APK VERIFIED; HONOR50 UPLOAD RUNTIME PENDING

[Owner Actions #52345124164](https://github.com/manufact-test/nomusic/actions/runs/52345124164): validate **SUCCESS**, build-and-deliver **SUCCESS**; code/build SHA `ff48bdabf4e39d9196cf30ef4201e6a2e2f4870a`. Artifact ID **18071746972**, private single APK `CELIKOM-A1-497-24025686-UPDATE-CENTER-OWNER-CANDIDATE.apk` (72 663 078 bytes), SHA-256 `63b29c95817352603c5eb181bc24b38d297740dfdf32d2d1e81f8f9181be3a88` verified against provenance and SHA256SUMS. Package `pro.celikom.yandex.nativeclonelab`; `versionCode=24025686`, `install_mode=UPDATE_EXISTING`; owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, matches previous installed 100.57. Private direct APK shared with owner. No Stable/OTA/Floki/Store/public promotion.

Upload now reuses the already server-verified exact ID-B current Source GET, scoped to current ID-A revision/owner/account; requires `audioStatus=none` and allows existing suggestion `requestStatus=pending/reviewed`; no 45s legacy issuer wait or destructive pre-POST status reset. Same upload file/rights/duration and server `request_id`/SHA/pending dedup. Lower Suggest/ID-A/audio untouched. Source-only/JVM/DOM/owner CI PASS. **Physical HONOR50 Upload test pending**; 100.57 Suggest has physical runtime PASS (2 real submitted POST, real admin display). Do not claim 100.58 production or runtime PASS. Rollback 100.57 requires a higher-versionCode signed recovery; no uninstall/data wipe.

---

## 28.12.2026 — A1-593 / CELIKOM 100.58 / 24025686 — Upload exact-IDB GET route, PRIVATE BUILD AUTHORIZED

**100.57 / 24025685 HONOR 50 runtime подтверждён:** две реальные Suggest-заявки POST получены в админке, старого ожидания/дублей нет; зелёные статусы и переключения работали. Верхняя «Загрузить версию» в 100.57 оставалась на старом `NativeIdBSubmissionWait` и вызывала `invalidatePending` до отправки, поэтому runtime Upload ещё нельзя считать подтверждённым.

**A1-593:** Upload теперь использует уже выполненный текущий source-bound GET ID-B для того же owner/revision/account. Требуется `audioStatus=none`; `requestStatus=pending/reviewed` разрешает первую загрузку, а `audioStatus=pending/approved` не разрешает дубль. До отправки нет деструктивного refresh; прежние файл/длительность/права, `request_id`, серверный SHA/pending-дедуп и существующий API сохранены. Нижний Suggest, ID-A, AUDIO/Renderer/FileInfo/Cipher и публичные каналы не изменялись. JVM и UI/source contracts добавлены. Private source validation [#52344748177](https://github.com/manufact-test/nomusic/actions/runs/52344748177) SUCCESS. Отдельная A1-562 source-only проверка обновлена под 24025686; A1-563 прогоняется. Владелец разрешил приватную 100.58 UPDATE_EXISTING поверх установленной 100.57, без удаления данных. **SIGNED PRIVATE APK ГОТОВ, HONOR 50 Upload runtime ещё НЕ ПРОВЕРЕН.** Owner workflow https://github.com/manufact-test/nomusic/actions/runs/52345124164: validate SUCCESS, build-and-deliver SUCCESS, source/build SHA `ff48bdabf4e39d9196cf30ef4201e6a2e2f4870a`. Source/JVM https://github.com/manufact-test/nomusic/actions/runs/52344941689 SUCCESS; A1-562 https://github.com/manufact-test/nomusic/actions/runs/52345038667 SUCCESS. Artifact ID `18071746972`, `celikom-a1-497-24025686-update-center-owner-test-private`, single original signed APK `CELIKOM-A1-497-24025686-UPDATE-CENTER-OWNER-CANDIDATE.apk`, 72 663 078 байт, SHA-256 `63b29c95817352603c5eb181bc24b38d297740dfdf32d2d1e81f8f9181be3a88` (match BUILD-PROVENANCE.json and SHA256SUMS.txt), `pro.celikom.yandex.nativeclonelab`, versionCode `24025686`, `UPDATE_EXISTING`, signer verified `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. APK извлечён из приватного Actions артефакта и передан владельцу отдельной ссылкой (не ZIP). В отличие от Suggest в 100.57, Upload на телефоне пока требует ручной проверки MP3/M4A и статуса PENDING в админке. Нет публикации Stable/OTA/Floki/Store. Возврат на меньший versionCode без recovery-сборки может быть недоступен.

---

## 28.12.2026 — A1-592 / CELIKOM 100.57 / 24025685 — PRIVATE OWNER APK BUILT AND VERIFIED, HONOR 50 PENDING

[private owner signed 100.57 build / 52334343206](https://github.com/manufact-test/nomusic/actions/runs/52334343206) — **SUCCESS** (source/validate + build-and-deliver). Source/build `d7d7cf881fbffb6cd546a3fd7903270b2796d2e5`, single artifact `celikom-a1-497-24025685-update-center-owner-test-private (artifact ID 18066762158)`, APK `CELIKOM-A1-497-24025685-UPDATE-CENTER-OWNER-CANDIDATE.apk`, 72 658 982 байта. Digest SHA-256 `0a52f56daf36c0e8a381d703852ba4691fc06210c097a0e45f2909cbbd344b95` — совпал с `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`; package `pro.celikom.yandex.nativeclonelab`, versionCode `24025685`, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с текущей установленной 100.56, apksigner verified в owner CI. Режим **PRIVATE UPDATE_EXISTING** (нет первого запуска, Stable, OTA, Floki, Store или production release), прямой оригинальный .apk передан владельцу в чате. JVM/source [52333902628](https://github.com/manufact-test/nomusic/actions/runs/52333902628) SUCCESS, source-only [52333902469](https://github.com/manufact-test/nomusic/actions/runs/52333902469) SUCCESS. **HONOR50 POST runtime ещё не проверен**, не считать исправление доказанным на устройстве до подтверждённого POST и ответа сервера. Для отката при необходимости требуется отдельный recovery-сборка выше versionCode с прежней подписью; обычный Android downgrade на 24025684 может быть заблокирован, приложение/данные не удалять.

---

## 28.12.2026 — A1-592: private 100.57 / 24025685 — SOURCE FIX, OWNER BUILD REQUESTED (NOT YET VERIFIED)

Реализован только Suggest GET→POST handoff: уже подтверждённый сервером NONE/NONE текущего Source ID-B повторно используется для одного POST, без 45-секундного `NativeIdBSubmissionWait`; минимальные current song/account/owner/revision/source и duplicate POST gates сохранены. UI error/retry и callback watchdog 20 s, JVM/WebPanel тесты и минимальные приватные CI version/signer gates обновлены. Никаких изменений аудио, ID-A, Renderer, FileInfo, Cipher, Upload strict resolver, Stable/OTA/Floki/Store. На момент этой записи: owner validation [52333902569](https://github.com/manufact-test/nomusic/actions/runs/52333902569) SUCCESS, source-only [52333902469](https://github.com/manufact-test/nomusic/actions/runs/52333902469) SUCCESS, UI [52333813753](https://github.com/manufact-test/nomusic/actions/runs/52333813753) SUCCESS. Новый private owner build запускается отдельным `[build-only-a1-497]` main-коммитом; **APK, SHA, подпись, версия и runtime не объявляются проверенными без артефакта и build job SUCCESS**. Rollback — предыдущая подписанная приватная 100.56 / 24025684 без удаления приложения и данных.

---

## 28.12.2026 — A1-592 / 100.56 / 24025684: HONOR50 STATUS/UI PASS, SUGGEST POST FAIL; next private 100.57 / 24025685 planned

Владелец подтвердил: в 100.56 первая песня («Нахуй» — Зануда), зелёные серверные окна, кнопки и переключение «Моя волна» ↔ альбом стабильны. В форме «Предложить песню» кнопка «Отправить предложение» зависает на «Проверяем песню…». TXT `CELIKOM-A1-Diagnostics-1798473219793.txt`, SHA `7b8fb46afb5692b640c9fc5efd9cbc24ad809a8f834538b93c7a33f7368a5ffa`: status GET NONE+APPLIED, SUGGEST_IDB_WAIT STARTED, ADMIN_IDB_RESOLUTION STARTED, no visible SUGGEST_POST; one wait STALE_IDENTITY after 11.804s. Source confirms submit path still requires strict MediaItem/issuer ID-B proof and clears verified status before waiting, unlike now-working A1-591 source-based status read. **100.56 partial runtime PASS for statuses only; Suggest submission FAIL**. Implementation TZ: `docs/android/CELIKOM-A1-592-10057-SUGGEST-POST-EXACT-STATUS-IDB-IMPLEMENTATION-TZ-20261228.md`. **100.57 / 24025685 is PLANNED only; no APK built as part of A1-592 TZ handoff.** Keep main baseline, protected ID-A/audio/renderer/status GET, same signer and private UPDATE_EXISTING over 100.56. No public Stable/OTA/Floki release.

---

## A1-591 — 28.12.2026 — CELIKOM 100.56 / 24025684 — PRIVATE UPDATE_EXISTING CANDIDATE, RUNTIME NOT TESTED

100.55 / 24025683 on HONOR 50 failed first-song ID-B status, seek and album/My Wave transitions. New 100.56 is a PRIVATE test candidate only (same installed signer, update over 100.55, never public/OTA/Stable/Floki). A1-591 read-only status path joins selected original current Source creator ID-B to the currently displayed ID-A MediaSession revision; no selected MediaItem/issuer dependency for GET, while source generation and song/revision/owner/account fence stale statuses. Same-ID-B seeks preserve the selected song. Administrative POST/Upload proof, ID-A audio and Golden renderer unchanged. UI already retains verified server response for same selected song. Physical HONOR 50 test required before approval. Exact versionCode monotonic: 24025684 > 24025683. This entry is NOT proof that the owner APK has been built or device-tested.

---

## A1-589 / 28.12.2026 — PRIVATE CELIKOM 100.55 / 24025683, HONOR50 RUNTIME PENDING

- **UPDATE_EXISTING поверх 100.54:** direct APK `CELIKOM-A1-589-10055-UPDATE_EXISTING.apk`, 72 654 886 байт, SHA-256 `55f872c428ded995f0c36ce8a8b15cbe63bed6bd0328f44b297368b507b4cee4`; private Actions [#52311859968](https://github.com/manufact-test/nomusic/actions/runs/52311859968) SUCCESS/SUCCESS, commit `cf9a6339439c20ef87181be1fddc20bd5222d2b1`, artifact `18057238335`. Подлинные APK-байты сверены с BUILD-PROVENANCE и SHA256SUMS; ZIP CRC OK.
- **Package/version:** `pro.celikom.yandex.nativeclonelab`, `versionCode=24025683`, vendor `versionName=2025.10.4 #120.1gpr`. Signer APK v2/v3 независимо подтверждён: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` (равен 100.54). `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`, `native_runtime_tested=false`.
- **Source-only:** A1-589 exact original selected MediaItem + ранее подтверждённый signed positive DataSource read + проверенный Source/owner/setter + MediaSession revision; только для status-only GET. Нет fallback из метаданных или чужой песни. `NO_EXACT_ISSUER_EVIDENCE` остаётся fail-closed; подтверждение на HONOR50 ещё требуется. Не изменены ID-A, Golden renderer/audio, FileInfo/Cipher, POST/Upload, UI WebPanel, `identityWakePending`, backend, Stable и OTA.
- **Gates:** [A1-562 #52310859180](https://github.com/manufact-test/nomusic/actions/runs/52310859180) SUCCESS, [A1-563 #52310858961](https://github.com/manufact-test/nomusic/actions/runs/52310858961) SUCCESS, owner [#52311859968](https://github.com/manufact-test/nomusic/actions/runs/52311859968) SUCCESS, unchanged WebPanel retains previous [A1-506 #52295020337](https://github.com/manufact-test/nomusic/actions/runs/52295020337) SUCCESS.
- **Acceptance:** install 100.55 without uninstall/wipe; first-song, My Wave ↔ album switching, >20 tracks, Suggest statuses/button, VPN/no VPN; collect new full TXT including `A1589_STATUS_READ_REPLAY`, `A1589_ISSUER_GATE`, `A1587_FIRST_*`, `A1_585_STATUS_ARCHIVE`. **HONOR50 not yet tested, no runtime PASS or public release**. Rollback base 100.54 needs explicit higher-code rescue rather than normal downgrade.

Полный [A1-589 private handoff](CELIKOM-A1-589-10055-PRIVATE-STATUS-REJOIN-HONOR50-HANDOFF-20261228.md).

---

## ПЕРЕДАЧА A1-589 / 28.12.2026 — CELIKOM 100.54 HONOR 50 RUNTIME FAIL, ПОЛНОЕ ТЗ ДЛЯ 100.55

**ВНИМАНИЕ: CELIKOM 100.54 / 24025682 НЕ прошла HONOR 50 runtime.** Первый трек снова без ID-B status, при альбом ↔ «Моя волна» долгие UNKNOWN. Новая диагностика `CELIKOM-A1-Diagnostics-1798465128798.txt`, SHA-256 `75850a5a41e2ab5f484772c857859ba2cc3e3c115a27ddf98402488f9e0c359d`, **5055 строк; GAP 3563 events**. A1-588 coalesced replay работает (10 deferred/10 replayed), но source→selected MediaItem→session→ID-B proof иногда не замыкается; first Source s1 застревает `SELECTED_CHILD_NOT_READY`, позднее `WEAK_REFERENCE_OR_SESSION_CHANGED`; s17 `NO_EXACT_ISSUER_EVIDENCE`. Серверные exact GET успешны при полной proof. **НЕ лечить новыми таймерами.** Полное root-cause/разрешённые файлы/порядок исправлений/строгие запреты на ID-A, audio core, renderer, POST/Upload, server, Stable/OTA, тесты и приватный релиз → [A1-589 IMPLEMENTATION TZ](CELIKOM-A1-589-10054-RUNTIME-FAIL-ROOT-CAUSE-AND-10055-IMPLEMENTATION-TZ-20261228.md). **В этой передаче только документы; новая APK не строилась.** Следующий чат выпускает после безопасного фикса приватную `100.55/24025683 UPDATE_EXISTING` поверх 100.54, с прежней подписью, прямым APK и HONOR50 runtime-check. Статус: **OPEN / НЕ ПРОВЕРЕНО**.

---

## ПРИВАТНАЯ CELIKOM 100.54 ГОТОВА — A1-588 / 28.12.2026 — RUNTIME HONOR 50 PENDING

**CELIKOM 100.54 / 24025682 / UPDATE_EXISTING поверх установленной 100.53.** Только приватный APK `CELIKOM-A1-588-10054-UPDATE_EXISTING.apk` (не ZIP). Исходный [GitHub owner Actions #52296590502](https://github.com/manufact-test/nomusic/actions/runs/52296590502) завершился **SUCCESS/SUCCESS** (validate и build). Private artifact ID **18049584429**, source/build commit `5390bfea86845d9d1c5838746434ac477fd801f4`. Проверенный файл: **72 654 886 байт**, SHA-256 `c66ed282556b22da25dd355807a86af22d4fc38809019a5f43f1cafa31b5ee28` — совпал с `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`; manifest package `pro.celikom.yandex.nativeclonelab`, `versionCode=24025682`. Оба APK signer v2/v3 SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` (совпадает с 100.53). Build receipt: `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`, `native_runtime_tested=false`.

**Причины 100.53:** A1-587 CSS оставлял `[data-suggest-note][hidden]` с высотой 34px, скрывая содержимое, но не пустое место; JS держал кнопку одновременно с сообщением при UNKNOWN. В ID-B `IDENTITY_WORK_ALREADY_QUEUED` выбрасывал очередное событие, заметное при переключении альбом → «Моя волна»; TXT `CELIKOM-A1-Diagnostics-1798460476049.txt` содержал 2340 выпавших событий, поэтому полный порядок пропусков недоказуем. **A1-588:** ровно один UI слот для кнопки или текста (без ghost spacer), verified NONE кнопка видна с первого кадра, POST по-прежнему только после свежего успешного exact GET; event coalescing `identityWakePending` сохраняет одно событие при busy worker и повторно запускает **текущий** status-only ID-B без новых таймеров и ID fallback.

**Проверки:** A1-506 UI/DOM [#52295020337](https://github.com/manufact-test/nomusic/actions/runs/52295020337) SUCCESS, A1-562 [#52295546365](https://github.com/manufact-test/nomusic/actions/runs/52295546365) SUCCESS, A1-563 Android/JVM [#52295546235](https://github.com/manufact-test/nomusic/actions/runs/52295546235) SUCCESS, private Golden/owner [#52295267606](https://github.com/manufact-test/nomusic/actions/runs/52295267606) SUCCESS. GOLDEN audio-core, frozen renderer, ID-A, protected POST/Upload, server, Stable/OTA/Floki/first-install не менялись.

**Приёмка на HONOR 50:** обновить поверх 100.53 без удаления данных; минимум 5 холодных стартов, затем «Моя волна → альбом → альбомный трек → Моя волна», 20 смен треков, проверка NONE/PENDING/REVIEWED/UNKNOWN и формы сразу/через 20+ секунд. Обязательно новый TXT с `IDENTITY_EVENT_REPLAY_QUEUED`, `COALESCED_CURRENT_SONG_EVENT` и `A1_585_STATUS_ARCHIVE`. **До личной проверки runtime PASS не заявлять.** Откатная база 100.53 (обычный downgrade versionCode невозможен без отдельного сценария).

Полный [handoff A1-588 / 100.54](CELIKOM-A1-588-10054-SINGLE-SLOT-AND-STATUS-REPLAY-HONOR50-20261228.md).

---

## ПАКЕТ ГОТОВ — A1-587 / 28.12.2026 — CELIKOM 100.53 PRIVATE UPDATE_EXISTING, HONOR 50 RUNTIME PENDING

**CELIKOM 100.53 / 24025681**: [Owner Actions #52289553010](https://github.com/manufact-test/nomusic/actions/runs/52289553010) — `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`. Единственный приватный APK `CELIKOM-A1-587-10053-UPDATE_EXISTING.apk` извлечён из GitHub artifact ID `18048487109` (владельцу передан **APK, не ZIP**). Размер **72 654 886 байт**, SHA-256 `2e33e52ba34ee47cfdd5126774b90f61a3b70585aad0d5fdc329faa895b57fa0`; совпадает с `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`. Android-манифест: package `pro.celikom.yandex.nativeclonelab`, `versionCode=24025681`. Owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с установленной 100.52, сертификат проверен по самому APK. Build commit `1ab12fdcfb0a5d44422f0373c541d85ccac15cba`, ветка `main`.

**P0:** A1-587 статусный событийный мост для первой original Source epoch1 только после signed A1-562 и строгого selected original A1-513 proof; диагностические записи `A1587_FIRST_*`, без таймеров, доверия кандидатному ID, audio-core изменений и чужих GET. **P1:** verified Suggest UI отображается с первого кадра, кнопка сохраняет слот, отправка блокируется до нового успешного точного GET для того же track/revision/owner/account. Защищённые POST/Upload и ID-A не менялись.

**До сборки SUCCESS:** A1-562 [#52288556586](https://github.com/manufact-test/nomusic/actions/runs/52288556586), A1-563 [#52288556464](https://github.com/manufact-test/nomusic/actions/runs/52288556464), owner/Golden [#52288556707](https://github.com/manufact-test/nomusic/actions/runs/52288556707), A1-506 UI/DOM [#52288030703](https://github.com/manufact-test/nomusic/actions/runs/52288030703). Не изменены Golden audio-core, frozen NativeRendererStreamEvidence, backend, Stable/OTA/Floki, first-install. Релиз НЕ публичный; `native_runtime_tested=false`.

**HONOR 50:** устанавливать строго поверх 100.52 без удаления/сброса, затем минимум 5 холодных запусков с разными первыми треками, 20 переходов, Suggest сразу и после 20+ секунд, NONE/PENDING/REVIEWED, не должно быть ложных ID, скачков, дублирующих POST. Полный диагностический TXT с `A1587_FIRST_*`/`A1_585_STATUS_ARCHIVE` — следующий артефакт проверки. **Runtime PASS пока нет.** База отката 100.52 / 24025680, [owner #52279657577](https://github.com/manufact-test/nomusic/actions/runs/52279657577) (обычный downgrade versionCode не поддерживается).

Полная передача: [A1-587 / 100.53 — private handoff](CELIKOM-A1-587-10053-PRIVATE-UPDATE-EXISTING-HONOR50-HANDOFF-20261228.md).

---

## A1-587 / 28.12.2026 — HONOR 50 100.52 РЕАЛЬНЫЙ ЧАСТИЧНЫЙ PASS, ПЕРВЫЙ SOURCE И UI НЕ ПРИНЯТЫ

- Вложенная диагностика CELIKOM-A1-Diagnostics-1798456255419.txt (RAW не коммитить): первая песня rev1 «ТМЛБ (feat. Ямыч)» / initial setter epoch1 не имеет точного A1-513 status proof и её первый IDB GET пропущен NO_EXACT_IDB_PROOF / SOURCE_READY_SESSION_NOT_JOINED. Статусный A1-585 archive подтверждает exact epoch2–9, но не epoch1. В этом TXT нет A1586_LATE_SIGNED_TO_STATUS; main diagnostic GAP: 833 dropped events. Причина отсутствующего первого proof пока не доказана — не объявлять её найденной.
- Далее 11 IDB GET стартовали, 9 серверных NONE и 2 PENDING, все видимые успешные ответы применены. Это частичная верификация, не гарантия всех переходов.
- Открытие формы Suggest пять раз вызвало повторный GET на already verified status. Прямой UI корень: NATIVE_JS.checkSuggestionRequest принудительно переводит verified contribution.refreshing=true, renderCurrentSong скрывает/показывает submit. Требуется стабильный layout без ослабления freshness gate POST.
- Следующее полное [A1-587 ТЗ](CELIKOM-A1-587-10052-HONOR50-FIRST-TRACK-AND-SUGGEST-UI-TZ-20261228.md). Owner разрешает следующую **PRIVATE signed 100.53 / 24025681 UPDATE_EXISTING поверх 100.52**, только после A1-562/A1-563/Golden/prebuild PASS. Никаких Stable, OTA, Floki, first-install, server/API, ID-A, audio, frozen renderer, protected POST/Upload. 100.52 — rollback; full runtime PASS пока нет.

---

## A1-586 / 28.12.2026 — CELIKOM 100.52 / 24025680 **PRIVATE APK VERIFIED, HONOR 50 RUNTIME PENDING**

**CELIKOM 100.52 / 24025680 PRIVATE UPDATE_EXISTING** (поверх установленной 100.51 / 24025679, без удаления данных). [Owner Actions #52279657577](https://github.com/manufact-test/nomusic/actions/runs/52279657577) — **validate-private-target-generators SUCCESS** и **build-and-deliver SUCCESS**; source commit `0b134a09ae2894bbc70e81b022212ec202a0a9a1`, build-trigger commit `d627c0bad581d7eb95c33f579af7fc1b46ae199f`. GitHub private artifact ID `18044116881` (`celikom-a1-497-24025680-update-center-owner-test-private`), в архиве ровно один `CELIKOM-A1-497-24025680-UPDATE-CENTER-OWNER-CANDIDATE.apk`; напрямую для владельца извлечён `CELIKOM-A1-586-10052-UPDATE_EXISTING.apk` (не ZIP). APK **72 650 790 байт**, SHA-256 `6c6273de79be461371d3b2040fed4476c4d078b23e0842b4bf640aa69ec899cb`, совпадает с настоящими байтами, `SHA256SUMS.txt` и `BUILD-PROVENANCE.json` (ZIP CRC OK). Постоянный owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с 100.51; `owner_signer_verified=true`, установленный package `pro.celikom.yandex.nativeclonelab`, `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`. Отдельные [A1-562 #52278682478](https://github.com/manufact-test/nomusic/actions/runs/52278682478), [A1-563 #52278682563](https://github.com/manufact-test/nomusic/actions/runs/52278682563) и [prebuild #52278682495](https://github.com/manufact-test/nomusic/actions/runs/52278682495) — **SUCCESS**.

**Изменение только status-only:** новая реакция на поздний A1-562 signed current Source proof; исходные Period и child MediaItem кандидаты захвачены пассивно прежними original callbacks и допускаются только если старый строгий current Timeline/Source и полный A1-513 selected-item/issuer/DataSource proof совпал с live owner/session. Новый независимый ID-B detector не создан; «неизвестен» не становится серверным NONE; POST/Upload не расширены. Frozen `NativeRendererStreamEvidence.java` возвращён к исходному blob; protected `NativeCelikomBackgroundPresence.java`, ID-A, Golden audio и backend не изменялись. Провальные промежуточные CI (Golden normalization и локальное имя `selected`) исправлены до окончательного успешного исходника.

**Важно:** в 100.51 первая песня не получала GET, а спустя ~76 с появился signed read, который не доводился до точного статусного A1-513 proof. Теперь мост реализован и CI зелёный, **но время появления original signed TrackFlow на холодном старте этим изменением не гарантируется**, поэтому real HONOR 50 test по-прежнему обязателен. Приватный пакет выдан отдельно; Stable/OTA/Floki запрещены и не затронуты. 100.51 — последняя база отката.

---

## A1-586 / 28.12.2026 — PRIVATE 100.52 / 24025680 OWNER BUILD AUTHORIZED — **APK BUILD PENDING**

- **Explicit owner authorization:** «…сразу можешь делать и выкатывать APK». Only **ONE private UPDATE_EXISTING** APK over installed 100.51 / 24025679 with the unchanged persistent owner signer. No first install, Stable, OTA, Floki, website, backend, ID-A, audio or protected POST/Upload changes.
- **Root cause and code:** first live original Source s1 signed ID-B proof delayed ~76s in 100.51, and the later A1-562 signed exact read never performed the **separate** A1-513 original selected MediaItem status capture/wake. A1-586 captures passive original Period+child references in existing callbacks, verifies frozen current Timeline/Source/owner and unchanged A1-513 exact status proof; only then calls existing status-only notify. If missing, fail closed with A1-586 diagnostic; no synthetic status NONE and no action proof escalation.
- **Current source:** `0b134a09ae2894bbc70e81b022212ec202a0a9a1`; prior code commits `9805349d` (superseded unsafe frozen renderer insertion), `b1e32115` (restored renderer byte-for-byte, status-only candidate registry), `b219ae38` (exact Golden scope normalization for passive status callbacks), `fceeff96` (version guards 24025680), `0b134a09` (Java lambda name compile fix).
- **Required CI green:** [A1-562 #52278682478](https://github.com/manufact-test/nomusic/actions/runs/52278682478) SUCCESS; [A1-563 #52278682563](https://github.com/manufact-test/nomusic/actions/runs/52278682563) SUCCESS (Android Java source compiled); [owner prebuild #52278682495](https://github.com/manufact-test/nomusic/actions/runs/52278682495) SUCCESS, APK job skipped as intended. No weakening of protected Golden audio, original ID-B or action tests.
- This entry is the **private Actions build trigger**; do **not** claim installer, SHA-256, signer or runtime PASS until finished and independently verified. Even with successful first-song event bridge, ORIGINAL signed ID-B may still arrive late; 100.52 must be HONOR 50 runtime tested to establish actual latency and status correctness. 100.51 remains last installed private fallback.
- **Never** public Stable/OTA/Floki. Build artifact may be delivered privately as one direct APK after signature/hash validation only.

---

## A1-585 / 28.12.2026 — CELIKOM 100.51 / 24025679 PRIVATE UPDATE_EXISTING **СОБРАНА, runtime PENDING**

- **Owner build:** [GitHub Actions #52270697657](https://github.com/manufact-test/nomusic/actions/runs/52270697657) — оба job **SUCCESS**. Исходный commit `e9fbcd0cd80811d471544322062272eb4e2c13c0`. Artifact ID **18039994235**; `celikom-a1-497-24025679-update-center-owner-test-private`, один APK `CELIKOM-A1-497-24025679-UPDATE-CENTER-OWNER-CANDIDATE.apk`, извлечён и выдан владельцу отдельным `CELIKOM-A1-585-10051-UPDATE_EXISTING.apk` (НЕ ZIP). Доставки в публичные каналы не было.
- **Bytes/SHA:** APK **72 650 790 байт**, SHA-256 `ce45ed00cc6a095ec3130ee2f6f256dbe088f93ec1b620e2911dff94d7e9eb22`. Фактические bytes проверены против `SHA256SUMS.txt` и `BUILD-PROVENANCE.json`, CRC архива и APK — PASS. Owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с установленной 100.50 и проверен apksigner в workflow. Package `pro.celikom.yandex.nativeclonelab`, install mode **UPDATE_EXISTING**, `first_install_authorized=false`, `product_release=false`.
- **Source gates:** [A1-562 #52271091088](https://github.com/manufact-test/nomusic/actions/runs/52271091088) SUCCESS, [A1-563 #52271091098](https://github.com/manufact-test/nomusic/actions/runs/52271091098) SUCCESS. Prebuild+build source checks — SUCCESS. Golden audio, ID-A и защищённые POST/Upload не менялись.
- **Ограничение:** 100.51 содержит read-only защиту перехода от непроверенной первой Source к следующей и архив диагностики A1-585, но **не доказывает устранение причины неполучения s1 exact proof**: в 100.50 пропущено 499 событий. Нельзя объявлять runtime PASS до нового HONOR 50 теста. Проверить первую «Нахуй — Зануда», возврат, быстрые переходы, статус PENDING и сохранение правильной песни; прислать свежий TXT. 100.50 прежняя рабочая база для отката. Stable, OTA, Floki и сайт не затронуты.

---

## A1-585 — PRIVATE OWNER BUILD AUTHORIZED / 28.12.2026 / 100.51 (24025679)

- Owner requested **«выпускай»**: authorize **one private** `UPDATE_EXISTING` installer over 100.50, using the existing persistent owner signer. No first install, Stable, OTA, Floki, public feed, backend changes or app-store release.
- This is expressly a **diagnostic candidate**, not proven first-track runtime fix. A1-585 read-only unproved-first-Source fencing and bounded status archive are present; exact first-source missing proof is not yet diagnosed on HONOR 50. No runtime PASS.
- Existing code A1-562 [52269271756](https://github.com/manufact-test/nomusic/actions/runs/52269271756) and A1-563 [52269271668](https://github.com/manufact-test/nomusic/actions/runs/52269271668) previously passed. 100.51 private prebuild [52270467233](https://github.com/manufact-test/nomusic/actions/runs/52270467233) SUCCESS; the source-only version-specific A1-562 rehearsal was updated to 24025679 without weakening its gates and is being repeated.
- This entry is the explicit private Actions build trigger. It is **NOT** evidence that the APK exists. Record the run, artifact, signer and SHA-256 only after a fully successful build and verify actual APK bytes. If build fails, do not distribute.

---

## A1-585 P0/P1 / 28.12.2026 — READ-ONLY SOURCE ORDER FENCE И ДИАГНОСТИКА, **НЕ РЕЛИЗ**

- **main**: `bf005baf5df698475450479f8ba6bf502519cbb0` → `824540794ce27980936198fff48adc760a490cad` → `f5bc6d22389d227162970cd7073c27774ce79146` → `1def236aff41f1c97bebc6a176150878e37bb1be`. Файлы текущих code изменений: `ExitCallsiteWitness.java`, `NativeIdBStatusReadLatch.java`, `NativeIdBStatusReadLatchTest.java`. Изменение frozen `NativeCelikomBackgroundPresence.java` откатили, hash восстановлен `bec5463f67627d6571bc234eb745d25abf85bc8a`.
- **Подтверждённая новая code-проблема**: если Source A реально видели, но exact proof не сохранялся, и B оказался первым captured Source, старый алгоритм не ставил барьер MediaSession A→B. Добавлен read-only `observeSourceGeneration` с fail-closed барьером, не создающий право GET/POST без A1-513 exact. Это **не подтверждённая причина** отсутствия proof именно у s1 в HONOR 50.
- **Диагностика**: новый ограниченный A1-585 архив Source/selected/A1-513 outcome и точная причина gate отказа, сохраняющий начало. Исторический 499-event gap и недоказанная s1 остаются. Ограничения неизменяемой статусной части и причина отсутствия runtime PASS описаны в [A1-585 implementation status](CELIKOM-A1-585-P0-P1-FIRST-TRACK-STATUS-IMPLEMENTATION-AND-CI-20261228.md).
- **CI:** исходный Golden failure [52268254112](https://github.com/manufact-test/nomusic/actions/runs/52268254112) привёл к удалению вставки из защищённого emitter; отдельный gate drift привёл к полному откату Background. Текущий prebuild [52269271684](https://github.com/manufact-test/nomusic/actions/runs/52269271684) SUCCESS / APK build SKIPPED; source-only [A1-562 52269271756](https://github.com/manufact-test/nomusic/actions/runs/52269271756) и [A1-563 52269271668](https://github.com/manufact-test/nomusic/actions/runs/52269271668) запущены, финальный PASS в записи не заявлен.
- **Новая версия НЕ выпускалась:** 100.51 / `24025679` **RESERVED, NOT BUILT**. Нет подписанной APK, SHA-256, ссылки на установку или runtime PASS. Последняя реально созданная приватная — 100.50 / `24025678` из owner run 52262689695. Никаких Stable, OTA, Floki.

---

## A1-585 / 28.12.2026 — HONOR 50 100.50 НЕ ПРОШЛА ПОЛНЫЙ RUNTIME; НОВОЕ ТЗ, БЕЗ СБОРКИ

- Вход: `CELIKOM-A1-Diagnostics-1798449894661.txt` и `Screenshot_20261228_122413.webp`. Первая песня «Нахуй — Зануда»: `Статус заявки сейчас недоступен`; при возврате сервер подтвердил `PENDING` по exact `1944608`. A1-584 устранила 100.49 дефект missing publisher ID — в 100.50 12 GET STARTED, 12 accepted/stored ответы (10 NONE + 2 PENDING); **30 SKIPPED** = 15 `SOURCE_READY_SESSION_NOT_JOINED` + 15 штатных `STATUS_FRESH_OR_IN_FLIGHT`. 7 уникальных статусов `A1_583_SOURCE_PROOF_CAPTURED` для setter s2–s8, **ни одного для s1 в сохранённой критической диагностике**. Имеется `TAIL_DROPPED_BYTES_131028_EVENTS_499`, статистика неполная.
- Текущий предмет: **не повторять A1-583/584**, выяснить почему именно первый Source не проходит exact source→status proof, сделать полноту событийной read-only привязки и диагностику переходных интервалов (особенно first unproven source→next exact); без смешивания треков и POST. [Полное A1-585 ТЗ](./CELIKOM-A1-585-10050-FIRST-TRACK-TRANSITION-IDB-FORENSICS-AND-IMPLEMENTATION-TZ-20261228.md).
- **В этом docs-only этапе НЕТ изменений кода, НЕТ новой APK, НЕТ runtime PASS.** Исходная 100.50 / 24025678 [owner build 52262689695 PASS](https://github.com/manufact-test/nomusic/actions/runs/52262689695), artifact `18035069717` остаётся последней. Следующий кандидат, только после реализации и полного gate PASS: PRIVATE 100.51 / 24025679 UPDATE_EXISTING; Stable/OTA/Floki неизменны.

---

## A1-584 / 28.12.2026 — ПРИВАТНАЯ CELIKOM 100.50 / 24025678 СОБРАНА, HONOR 50 PENDING

- **Ошибка 100.49 подтверждена** новым `CELIKOM-A1-Diagnostics-1798447535393.txt`: 11 уникальных точных Source proof, 0 подтверждённых Source→Session status join, 53 GET SKIPPED; даже «Нахуй — Зануда» (exact ID-B 1944608) показывала «Проверяем статус…». Причина: status-only latch неправильно зависел от `publisherTrackId`, которого не было при защищённом FileInfo binding. JS спиннер не получал события о завершении no-proof проверки.
- A1-584 исправил exact live original Source status-only GET без mandatory FileInfo publisher, добавил snapshot/revision order fences A→B→A и быстрых A→B→C, нотификацию WebView после no-proof GET. **ID-A, Golden audio, строгие POST/Upload, backend/API не менялись**. Код `1bf9e499a47faf619903cdfe76702558e84cb09a`, приватный пакет собран из commit `557182820c2927584930c278f23444dfc8d95f53`.
- [A1-563 full source/JS/JVM/GOLDEN SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52261973500), [A1-562 independent PASS](https://github.com/manufact-test/nomusic/actions/runs/52260988162); [owner-only validation + APK build run 52262689695 — оба job SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52262689695). Artifact ID **18035069717** содержит один `CELIKOM-A1-497-24025678-UPDATE-CENTER-OWNER-CANDIDATE.apk`; владельцу передан прямой `CELIKOM-A1-584-10050-UPDATE_EXISTING.apk` (не ZIP).
- APK **72 646 694 байта**, SHA-256 `f07b1d81aff91a607b8d43baef1ed022229e6e8da0d49873d9f45e09035917aa` подтверждён из самих bytes и `SHA256SUMS.txt` / `BUILD-PROVENANCE.json`; package `pro.celikom.yandex.nativeclonelab`, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` независимо проверен по v2/v3, совпадает с 100.49. `UPDATE_EXISTING` поверх `100.49 / 24025677`, `first_install_authorized=false`, `product_release=false`; Stable 100.31 / 24025659, OTA и Floki не затронуты.
- **HONOR 50 runtime / VPN / звук НЕ ПРОВЕРЕНЫ.** Следующий шаг — установка 100.50 поверх 100.49, тест первой песни/«Нахуй»/A→B→A/A→B→C, no-VPN/VPN и полный TXT. [A1-584 handoff](CELIKOM-A1-584-10050-EXACT-IDB-SUGGEST-STATUS-HONOR50-HANDOFF-20261228.md).

---

## A1-584 / PRIVATE 100.50 — BUILD REQUEST AFTER CI PASS

- **28.12.2026:** runtime failure 100.49 confirmed on HONOR 50: exact A1-513 source ID-B proof captured (11 unique, 19 total incl. archives), **zero** source-to-publisher session joins, **53** status GET skipped, UI stuck on «Проверяем статус существующей заявки…». Known «Нахуй — Зануда» exact ID-B 1944608 never reached GET due mandatory `publisherTrackId` absent.
- Exact source-only fix: status GET now uses A1-513 current original Source ID with current Source owner/setter checks and MediaSession revision as order-only fence, no title/media ID fallback. Source-first races A→B→A and A→B→C fail closed. No-proof status read now notifies WebView to stop optimistic infinite checking; strict POST/Upload, frozen ID-A, audio, backend remain untouched.
- **APK source commit:** `1bf9e499a47faf619903cdfe76702558e84cb09a`. **A1-563 full source/JVM/JS/Golden/ID-A protected gate SUCCESS**: [run 52261973500](https://github.com/manufact-test/nomusic/actions/runs/52261973500). **A1-562 independent source/JVM SUCCESS**: [run 52260988162](https://github.com/manufact-test/nomusic/actions/runs/52260988162). [Private prebuild validation 52261973489 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52261973489).
- **Owner-only approved build request:** one signed private `100.50 / versionCode 24025678`, `UPDATE_EXISTING` over installed `100.49 / 24025677`, `CELIKOM_A1_ALLOW_FRESH_INSTALL=0`, no public Stable/OTA/Floki. This entry is the build trigger only; final build result, artifact SHA256, signing certificates and HONOR50 runtime status will be recorded after actual checks. **Runtime still NOT VERIFIED.**

---

## ИТОГ A1-583 / 28.12.2026 — ПРИВАТНАЯ 100.49 / 24025677 СОБРАНА, HONOR 50 PENDING

- Source APK `192d40521347fd55d9a5c38e8c907ca3fd6f8abd`; owner-only [Actions run 52256950465 — оба job SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52256950465), private artifact ID **18035200719**. Один APK `CELIKOM-A1-497-24025677-UPDATE-CENTER-OWNER-CANDIDATE.apk`; владельцу передан отдельный `CELIKOM-A1-583-10049-UPDATE_EXISTING.apk` (не ZIP). Размер **72 646 694 байта**, SHA-256 `ca098e95987b4516dfaabb812d7e7656ddb7bdbed84b325cc682ca475e0a4cf2`, подтверждён из реальных APK bytes по `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`.
- Package `pro.celikom.yandex.nativeclonelab`, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` — подтверждён независимо в APK v2/v3 и совпадает с 100.48. Только `UPDATE_EXISTING` поверх 100.48 / 24025676; `first_install_authorized=false`, `product_release=false`.
- A1-583 source-first exact ID-B status GET, delayed proof Session join, bounded 3 Source generations and 30-event ring, same-source verified state retention, no false NONE on VPN/offline, stale GET fencing, bounded retry. **A1-563 source/JVM/JS [52255957227 PASS](https://github.com/manufact-test/nomusic/actions/runs/52255957227)**; **A1-562 source/JVM/GOLDEN [52256669224 PASS](https://github.com/manufact-test/nomusic/actions/runs/52256669224)**. ID-A, защищённый POST/Upload и audio не тронуты.
- **HONOR 50 runtime и звук НЕ проверены**. Пройти no-VPN/VPN, первую песню, A→B→A, быстрые переходы, статусы Suggest и прислать TXT. [Итоговый handoff](CELIKOM-A1-583-10049-SOURCE-FIRST-IDB-HONOR50-HANDOFF-20261228.md). Public Stable **100.31 / 24025659**, OTA, backend, Floki, Chrome, Windows, сайт — без изменений.

---

## A1-583 / 28.12.2026 — ПРИВАТНАЯ СБОРКА 100.49 / 24025677 ЗАПРОШЕНА ПОСЛЕ ЗЕЛЁНЫХ CI

- **Source gates SUCCESS ДО APK:** A1-563 source-only/JVM/JS/Android [52255957227](https://github.com/manufact-test/nomusic/actions/runs/52255957227), A1-562 independent status/source Golden [52256669224](https://github.com/manufact-test/nomusic/actions/runs/52256669224). Проверенный Java source остаётся на `main` без изменений после этих CI.
- Исправления A1-583: source-first exact A1-513 proof с отложенным независимым join текущей MediaSession; 3 bounded Source generations; верифицированный server status переживает только доказанный тот же source и сетевые ошибки; stale GET/таймаут фехтуются; retry ограничен; 30 privacy-safe переходов status identity в диагностике. Строгий POST/Upload и ID-A/Golden audio НЕ менялись.
- **Однократный запрос** owner-signed `UPDATE_EXISTING` `100.49 / 24025677` поверх 100.48. `CELIKOM_A1_ALLOW_FRESH_INSTALL=0`, без public Stable, OTA, Floki и изменений backend. Подпись владельца должна совпасть с уже установленной. Эта запись запускает только приватную сборку; **runtime HONOR 50 ещё НЕ ПОДТВЕРЖДЁН**.
- Итоговые run/артефакт/SHA-256/signer будут вписаны сюда только после фактического SUCCESS и проверки извлечённого APK. Если build job красный, не выдавать кандидата за готовую APK.

---

## АКТУАЛЬНО — 28.12.2026 / A1-583: 100.48 RUNTIME FAIL, СЛЕДУЮЩАЯ APK ПО ПОЛНОМУ ТЗ

- Приватная 100.48 / 24025676, source `821c6f82883c7c4dff181d235f7c4bdf2ef8c947`, ранее успешно собрана; **не считать runtime accepted**. На HONOR 50 без VPN status/Suggest нестабилен. Диагностический TXT: `CELIKOM-A1-Diagnostics-1798444287129.txt` (4 446 строк); 84 `NO_EXACT_IDB_PROOF` и 84 `GET SKIPPED/CURRENT_IDB_NULL`, при этом некоторые GET возвращают `NONE/PENDING`.
- Доказанный renderer→MediaSession лаг на примере «Бикса»/«Силикон», «ВАТА»/«Бикса» и «Не мани меня небо»/«ВАТА»; A1-582 source-bound proof привязывается к устаревшей snapshot revision; `observe(null)` дополнительно может сбрасывать ранее подтверждённый статус. Лог потерял 719 промежуточных событий по bounded capture.
- **Полное ТЗ реализации и приёмки:** [A1-583](CELIKOM-A1-583-10048-RUNTIME-FORENSICS-AND-IDB-STABILITY-TZ-20261228.md). В этой передаче НЕ выпускалась новая APK и НЕ менялись Java/audio/ID-A. Следующее действие: реализовать source-first proof binding и корректный status lifecycle, обязательные source-only/GOLDEN/JVM/UI тесты, затем приватная owner-signed UPDATE_EXISTING APK, только после проверки версий и подписи.
- Публичная Stable 100.31 / 24025659, OTA, backend/API, Chrome, Windows, Floki и весь Golden audio остаются без изменений.

---

## АКТУАЛЬНО — 28.12.2026 / A1-582: ПРИВАТНАЯ 100.48 / 24025676 СОБРАНА (HONOR 50 runtime PENDING)

- **Source commit APK:** `821c6f82883c7c4dff181d235f7c4bdf2ef8c947`; [owner-only Actions 52247195456 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52247195456), оба job SUCCESS, artifact **18031271503**, приватный ZIP **52 762 866 байт**.
- APK `CELIKOM-A1-497-24025676-UPDATE-CENTER-OWNER-CANDIDATE.apk`, **72 642 598 байт**, SHA-256 **`681b2dfe52d15362eb3803150c052192298d54318ca3c3d64a7ad101dbe8f839`**; package `pro.celikom.yandex.nativeclonelab`; signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` unchanged; строго **UPDATE_EXISTING поверх 100.47**, first_install_authorized=false, product_release=false, native_runtime_tested=false.
- Исправлено разграничение ID-B: точный A1-513 selected MediaItem/issuer proof служит только статусному GET по той же песне, source, owner, setter; строгий A1-512/A1-513 остаётся обязательным для Suggest/Upload POST. Убрано бесконечное «Проверяем…» при отсутствии ID-B (теперь явное безопасное отсутствие статуса).
- Новая диагностика 100.47 перед правкой: 58 `NO_EXACT_IDB_PROOF`, 58 `GET SKIPPED`. На HONOR 50 **100.48 ещё НЕ проверена**. A1-562/A1-563/Golden/UI/source/build тесты PASS; нельзя утверждать полное исправление до новой диагностики.
- Public Stable **100.31 / 24025659**, OTA, Floki, сайт, сервер, аудиоядро — без изменений. Детали и дальнейшие тесты: [A1-582 handoff](CELIKOM-A1-582-10048-SUGGEST-IDB-READ-HONOR50-HANDOFF-20261228.md).

---

## АКТУАЛЬНО — 28.12.2026 / A1-581: ПРИВАТНАЯ CELIKOM 100.47 / 24025675 СОБРАНА (HONOR 50 runtime PENDING)

- **Source APK HEAD:** `c0bf7e13e9cb76592fee2ff77838eae9e09d1f12`. Owner-only [run 52183318568 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52183318568), оба job SUCCESS; artifact ID **18005566585**, private ZIP **52 762 154 байта**.
- **APK:** `CELIKOM-A1-497-24025675-UPDATE-CENTER-OWNER-CANDIDATE.apk`, package `pro.celikom.yandex.nativeclonelab`, **CELIKOM 100.47 / versionCode 24025675**, размер **72 638 502 байта**, SHA-256 **`8393386ef52714180b637f586bfb2594271b2d78f29b5e3d9aec26f6e892cbb8`** (перепроверен из фактических APK bytes и совпадает с `BUILD-PROVENANCE.json`). Owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` не изменён.
- Установка строго `UPDATE_EXISTING` поверх **100.46**, без удаления приложения и очистки данных. `first_install_authorized=false`, `product_release=false`, `audio_tested=false`, `native_runtime_tested=false`. **Public Stable остаётся 100.31 / 24025659**; OTA/Floki/site/public каталог не тронуты.
- A1-581 устраняет ненужную инвалидацию уже подтверждённого Suggest-server-state при открытии read-only формы и ложную красную ошибку при ещё недоступном ID-B; сохраняет строгую блокировку POST до verified `NONE/NONE`. При подтверждённом `pending/reviewed` остаётся соответствующая карточка. Реальный source proof и protected ID-B resolver **не менялись**; при его отсутствии ожидание может продолжиться.
- 100.46 диагностика: по смешанному TXT восемь успешных серверных GET (4 PENDING/4 NONE), но 56 неудачных попыток exact ID-B proof. 100.47 — только приватный кандидат до повторной диагностики HONOR 50.
- Детали изменений, тестов, rollback и утреннего контрольного сценария: [A1-581 handoff](CELIKOM-A1-581-10047-SUGGEST-READ-STABILITY-HONOR50-HANDOFF-20261228.md).

---

## АКТУАЛЬНО — 28.12.2026 / A1-580: ПРИВАТНАЯ CELIKOM 100.46 / 24025674 СОБРАНА, ЖДЁМ РЕАЛЬНУЮ ДИАГНОСТИКУ HONOR 50

- **Source APK HEAD:** `fcf0963ad7cf17fb9a8fe093c11eca23ad4ff11e`; owner-only [Actions run 52178613556 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52178613556), оба job `validate-private-target-generators` и `build-and-deliver` SUCCESS. Artifact ID **18004256040**; private ZIP **52 762 905 bytes**, ZIP upload SHA-256 `10a8d33368ed3da8e829f0f7e074fbf168d71304e5eb38172da9c66c57d01e51`.
- **APK:** `CELIKOM-A1-497-24025674-UPDATE-CENTER-OWNER-CANDIDATE.apk`, package `pro.celikom.yandex.nativeclonelab`, CELIKOM **100.46 / Android versionCode 24025674**, размер **72 638 502 bytes**, SHA-256 **`f08582f1990d921bd506fe7d2146183c5f4ce73f7fbe7b185c762d133fb968ca`**. Файл передан владельцу в предыдущем чате, проверен SHA-256 фактического APK.
- **Только `UPDATE_EXISTING` поверх 100.45**; не удалять CELIKOM, не очищать данные. Signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `first_install_authorized=false`, `product_release=false`.
- A1-579/580: открыть Suggest и автоматически прочитать существующую серверную заявку без локальной записи. Ранее в `CELIKOM-A1-Diagnostics-1798405008942.txt` для «Нахуй — Зануда» наблюдались `idb_id=1944608` (A1-513), затем `SELECTED_MEDIAITEM_UNAVAILABLE`, `DIFFERENT_DATASOURCE` и `SOURCE_SETTER_ID_UNAVAILABLE`. Старый TXT не связывает `GET version-status` именно с `1944608` и `request_status` — причина этого конкретного появления красного unknown ещё **не доказана**.
- Изменения: `NativeCelikomBackgroundPresence.java` (добавлены этапы trace по resolve/GET/response/stale/store), `NativeCelikomWebPanel.java` (открытие формы и payload), новая `NativeCustomerStatusError.java` (пустая строка error успешного GET нормализуется в null), tests/source guards. Защищённые ID-A/ID-B resolver/proof, GOLDEN audio и Upload не менялись. Первая версия тестов была исправлена перед сборкой; итоговый owner-only build SUCCESS.
- **HONOR 50 runtime пока NOT TESTED** (`native_runtime_tested=false`, `audio_tested=false`). Не считать ошибку из старой диагностики устранённой до проверки новой 100.46. Не заявлять, что GET для `1944608` был, пока trace этого не подтверждает. Ожидать новую полную диагностику + скриншоты от владельца. Зафиксировать первый реально потерянный переход.
- Контроль: server `pending` → «Предложение уже на проверке», `reviewed` → «Предложение рассмотрено», обе без повторного POST; при `none/none` с прежними gates обычная отправка доступна, пока без собственного POST; stale A→B не переносится; Upload без регрессий.
- **Public Stable:** по-прежнему **100.31 / 24025659**, никаких Stable/OTA/Floki/site/public-catalogue публикаций.
- Следующие **отдельные** задачи: (1) исчезновение собственной отметки после отправки и перехода в альбом; (2) последней — первая песня при запуске с «Проверяем…». Не менять код/собирать APK до отдельного ДЗ и разрешения владельца.
- Актуальная подробная передача: [A1-580 HONOR 50 handoff](CELIKOM-A1-580-10046-SUGGEST-SERVER-STATUS-HONOR50-HANDOFF-20261228.md).

---

## АКТУАЛЬНО — 27.12.2026 / A1-579: ПРИВАТНАЯ CELIKOM 100.45 / 24025673 СОБРАНА, ОЖИДАЕТ HONOR 50 RUNTIME

- A1-579 source fix commit: `788419ebc6dbbd3a82194e0dbfafd95a33a1274b`; version-gate/config commit: `a7b1d3dc865c19408da38adc1bc0322a9faa30b7`; final owner build/source HEAD: `6cc44963adb8da95af317ae3cac6a7e8baaca8ed`.
- A1-579 исправляет чтение серверного Suggest state при открытии формы по точному ID-B: серверные `pending/reviewed` показываются без локального receipt; unknown/error fail-closed; поздний ответ песни A не применяется к B; открытие формы не вызывает Suggest POST. Обычная отправка доступна только после подтверждённых `none/none` и прежних проверок.
- Изменения source fix: `NativeCelikomWebPanel.java`, `webpanel-current-song.test.mjs`, `NativeTrackContributionPresenceTest.java`, `test_a1_563_idb_contribution_status.py`. ID-A gates, ID-B resolver/proof, backend/API/DB/admin, Upload implementation и GOLDEN audio core не менялись.
- A1-562 same-read derived-child source-only [52168108195 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52168108195); A1-563 shared status/ID-B source-only [52168108201 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52168108201).
- Owner-private build [52168807598 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52168807598); оба job `validate-private-target-generators` и `build-and-deliver` SUCCESS. Artifact ID `17999692049`; ZIP size **52,761,043 bytes**; ZIP SHA-256 `c415f5e371c74a606caf3907601603615f38a0983ff9367ce81920e631264c54`.
- APK **100.45 / 24025673**: `CELIKOM-A1-497-24025673-UPDATE-CENTER-OWNER-CANDIDATE.apk`; package `pro.celikom.yandex.nativeclonelab`; upstream versionName `2025.10.4 #120.1gpr`; size **72,638,502 bytes**; SHA-256 `5a01b3f80e97441cc4a1d26329ed84c5e676cfa7f3b84bbeae612ed6693368e8`.
- Режим строго `UPDATE_EXISTING` поверх **100.44**; `first_install_authorized=false`; `product_release=false`. Owner signer verified: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; fingerprint **совпадает с 100.44**, поэтому update signature continuity подтверждена.
- Проверены: source-scope/prebuild, GOLDEN audio-core integrity, module build, current-song/status/identity regressions, isolated A1-405 Java/Python/static gates, Upload source contracts, signed helper+DEX+source provenance, single combined APK, owner signature and checksum manifest — PASS. Fresh-install authorization step SKIPPED.
- **Runtime ещё NOT TESTED:** `native_runtime_tested=false`, `audio_tested=false`; Redroid guest runtime не использовался/не подтверждён. Это private owner-test candidate, не продуктовый релиз.
- Публичная Stable остаётся **100.31 / 24025659**. Stable/OTA/Floki/site/public-catalogue публикаций не было.
- Следующий шаг: владелец устанавливает 100.45 поверх 100.44 на HONOR 50 и выполняет только A1-579 сценарии из [runtime handoff](CELIKOM-A1-579-10045-HONOR50-RUNTIME-VALIDATION-HANDOFF-20261227.md). После этого присылает полный diagnostic TXT. Не закрывать A1-579 до фактической runtime-диагностики.
- Следующие отдельные задачи: (1) исчезновение собственной отметки после Suggest POST и перехода в альбом; (2) последней — первая песня при запуске, зависающая на «Проверяем…».
- До отдельного разрешения владельца не менять код, не собирать новые APK и не выполнять Stable/OTA/Floki/public publication.

---

## ПЕРЕДАЧА / 27.12.2026 / A1-578: 100.44 ГОТОВА, ОЖИДАЕТСЯ HONOR 50 DIAGNOSTIC

- A1-577/A1-578 merged via PR #176. APK application source commit: `220af7c610578eae9b0b65e23e2aa6e69614155b`.
- Единственный последующий code/test commit: `787d2e25f39ae775c13747fd18beda0835abae44`; изменён только `test_a1_563_idb_contribution_status.py` (4 additions / 4 deletions). Последующие main commits — documentation-only. Android runtime source не менялся.
- A1-563 source-only regression: [52160245796 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52160245796); latest repeat [52161106976 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52161106976). Android diagnostic Java compile, ID-A/WebPanel/ID-B regression, pure-Java suites и protected-scope checks прошли.
- Owner workflow [52161107006 — validation SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52161107006); build-and-deliver SKIPPED, replacement APK не создавался.
- Старый run 52160108995 на предыдущем commit упал на устаревшем ожидании versionCode 24025671. Assertion исправлен; authoritative rerun 52160245796 PASS. Owner workflow 52160108882: validation SUCCESS, APK job SKIPPED; replacement APK не создавался.
- Фактический owner APK build: [52158702279 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52158702279), artifact `17995613039` ([скачать bundle](https://github.com/manufact-test/nomusic/actions/runs/52158702279/artifacts/17995613039)).
- APK **100.44 / 24025672**, `CELIKOM-A1-497-24025672-UPDATE-CENTER-OWNER-CANDIDATE.apk`, 72,638,502 bytes, SHA-256 `f6c23f76d35673af4e93f176c2c1e85629acfb1f662cdae14ecd3e07dd1bd385`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. ZIP SHA-256 `84554a0563a3f396fb09fafaab2f80230f88c7ec5f98ae9624f9d9ae1b2523ac`.
- Install strictly `UPDATE_EXISTING` over 100.43; no uninstall/data clear/fresh install. Public Stable remains 100.31 / 24025659. No Stable/OTA/Floki/site/public publication.
- **Runtime not accepted:** `native_runtime_tested=false`, `audio_tested=false`. New full HONOR 50 diagnostic has not yet been received.
- Next action: wait for full diagnostic TXT in next chat; analyse all events and screenshots, map each Suggest click to exact song identity, ID-B proof, POST and server response. Until then no code changes, PRs, APK builds, OTA or public releases.
- Protected scope: ID-A detection/binding/action gates; ID-B resolver/proof latch/Source-Period-Holder binding; GOLDEN audio/ExoPlayer/Media3/Source/Period/DataSource/FileInfo/Decoder/PCM/AudioTrack/queue; backend/API/DB/admin; Upload; Windows; Chrome Extension; website/FlokiNET; OTA/Update Center; signer/certificates/secrets.

---

## ГОТОВО — 27.12.2026 / A1-578: ПРИВАТНАЯ CELIKOM 100.44 / 24025672 СОБРАНА

- A1-577/A1-578 исправления Suggest объединены в `main` через PR #176. Source/build commit: `220af7c610578eae9b0b65e23e2aa6e69614155b`.
- A1-577: receipt scoped by authenticated account + Publisher ID + exact song fingerprint; legacy ID-only receipt migration requires exact source-bound ID-A; duplicate CTA label removed.
- A1-578: per-click request token + song identity carried through native dispatch, ID-B wait stage, POST stage and final result; stale callbacks ignored; server proposal `pending/reviewed` separated from audio `pending/approved`; only real proposal states are persisted as receipts. Exact ID-B proof remains mandatory.
- Owner-private build [52158702279 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52158702279); both `validate-private-target-generators` and `build-and-deliver` jobs SUCCESS. Artifact ID `17995613039`.
- APK: `CELIKOM-A1-497-24025672-UPDATE-CENTER-OWNER-CANDIDATE.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode **24025672** (internal label **100.44**); upstream versionName `2025.10.4 #120.1gpr`; size **72,638,502 bytes**; SHA-256 `f6c23f76d35673af4e93f176c2c1e85629acfb1f662cdae14ecd3e07dd1bd385`.
- Bundle: `celikom-a1-497-24025672-update-center-owner-test-private.zip`; size **52,760,063 bytes**; SHA-256 `84554a0563a3f396fb09fafaab2f80230f88c7ec5f98ae9624f9d9ae1b2523ac`. Contains one APK, README, BUILD-PROVENANCE, SHA256SUMS and exact-scope proof.
- Owner signer v3 verified; one persistent signer; fingerprint `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, matches the previously installed owner signer. Extracted APK hash independently matches the embedded provenance and checksum manifest.
- Install mode strictly `UPDATE_EXISTING` over **100.43**; `first_install_authorized=false`, `product_release=false`. Public Stable remains **100.31 / 24025659**. No Stable/OTA/Floki/site/public-catalogue publication.
- Validation: prebuild source-scope gate PASS; module build PASS; current-song/status/identity regressions PASS; account-specific Java/Python/static gates PASS; Upload source contract PASS; GOLDEN core integrity PASS; signed helper/DEX/source provenance PASS; one-APK package and owner signer verification PASS.
- **Runtime caveat:** `native_runtime_tested=false`, `audio_tested=false`; this is a private package-only candidate, not HONOR 50 runtime acceptance. Do not mark Suggest issues closed until a full fresh device diagnostic confirms first-song ID-B/POST, per-song request correlation, no false success, receipt persistence after navigation/lock/reopen, correct server statuses and CTA cleanup.
- Install 100.44 over 100.43 without uninstalling or clearing data. Owner sends full HONOR 50 diagnostic TXT after testing.

---

## ГОТОВО — 27.12.2026 / A1-576: ПРИВАТНАЯ CELIKOM 100.43 / 24025671 СОБРАНА

- Владелец сообщил, что 100.42 после блокировки/выхода теряет отметки Suggest, уже предложенные песни снова выглядят доступными для предложения. 100.42 не считать runtime-принятой.
- Причина: receipt scope зависел от шифротекста AES-GCM session; после refresh менялись ciphertext/ключ. Стабильный account scope не устанавливался надёжно из login/refresh response, а fallback запись ожидала async auth/me. В WebPanel CSS дополнительно скрывал badge внутри главной кнопки Suggest.
- A1-576: account scope теперь берётся из authenticated session response; прежние session-scope keys сохраняются для миграции; auth/me hydration не отбрасывается только из-за смены session fingerprint; receipt записывается синхронно в provisional scope сразу после подтверждённого POST и мигрирует в стабильный account scope. Stable read не выполняет повторные SharedPreferences commits.
- UI: primary Suggest button badge теперь видим; дублирующий panel-level badge скрыт. Если exact current ID-B сообщает `requestStatus=pending`, внутри панели показывается «Предложение уже на проверке», повторная отправка скрыта. Главная CTA, Upload и ID-A action gates не менялись.
- ID-A detection/binding/action gates, ID-B resolver/proof latch и GOLDEN audio core не изменялись. ID-B proof по-прежнему обязателен; POST без точного подтверждения запрещён.
- APK source commit: `3d96a55f7e0e7a21976a2c6327111eb1c0fcf4d8`. Позднейшие коммиты обновляют только тестовую проверку version guard и документы.
- Build [workflow 52134560467 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52134560467); artifact ID `17986536063`; [full owner-test bundle](https://github.com/manufact-test/nomusic/actions/runs/52134560467/artifacts/17986536063).
- Source-only validation [52135468763 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52135468763): A1-576 pending badge/duplicate-submit guard, stable receipt scope and exact ID-B/unchanged ID-A gates passed. Latest main validation [52136328937 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52136328937) ran target-generator validation only; `build-and-deliver` was SKIPPED (docs-only commit), so it did not create a replacement APK.
- Handoff: [A1-576 runtime/diagnostic plan](CELIKOM-A1-576-SUGGEST-RECEIPT-ACCOUNT-SCOPE-AND-POST-STAGE-20261227.md). Await full HONOR 50 diagnostic TXT; no new code/build until analysed.
- Packaging note: ZIP internal README filename remains `README-A1-405-RU.txt`, but its contents describe A1-576 / 100.43. Nested provenance retains an old A1-405 artifact-name label; top-level APK filename/versionCode/SHA-256 are the 100.43 candidate.
- APK: `CELIKOM-A1-497-24025671-UPDATE-CENTER-OWNER-CANDIDATE.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode **24025671** (internal label **100.43**); versionName `2025.10.4 #120.1gpr`; size **72,634,406 bytes**; SHA-256 `14a4812dbad6d6dd5b3cae157b30ae160240f7fca9e11dc9cf1c5af961ff127d`.
- Bundle: `celikom-a1-497-24025671-update-center-owner-test-private.zip`; size **52,759,196 bytes**; SHA-256 `e749f4dc7a38f607ecb7a5f49cf6c8dfa911d2c3b81671cda90e9d1449fad27b`. Bundle contains APK, README, BUILD-PROVENANCE and SHA256SUMS.
- Owner signer v3 verified; one signer; fingerprint `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, matches the installed owner signer. Embedded module APK was independently inspected: DEX contains `suggestion_receipt_account_scope`, `serverRequestPending`, `SUGGEST_RECEIPT`, `Уже предложена`, `track_pending` and `rememberSuggestionReceiptAccount`. Builder also verifies the embedded module bytes match the module APK compiled from this source commit.
- `first_install_authorized=false`, `product_release=false`, mode `UPDATE_EXISTING`. Install strictly over **100.42**; do not uninstall or clear app data. Public Stable remains **100.31 / 24025659**. Stable/OTA/Floki/site/public catalogue unchanged.
- **Runtime caveat:** `native_runtime_tested=false`, `audio_tested=false`; package-only build, no HONOR 50 runtime or playback test. Build/DEX/signature verification is not device acceptance.
- After installation verify: (1) submit one song, navigate away, screen-lock, reopen; primary Suggest button must still show «Уже отправлена»; (2) exact ID-B pending song must show «Уже предложена» and hide duplicate submit inside panel; (3) account isolation; (4) Upload unchanged. Test first-song ID-B proof/POST separately; A1-576 did not modify the resolver. Do not blindly resubmit «Зануда — Нахуй» if it still appears as unsubmitted; export diagnostics.
- Runtime PASS only after fresh HONOR 50 diagnostic TXT confirms these cases.

---

## ГОТОВО — 27.12.2026 / A1-575: ПРИВАТНАЯ CELIKOM 100.42 / 24025670 СОБРАНА И ВЫДАНА

- Владелец прямо разрешил завершить работу и выпустить новую приватную APK. Разрешение использовано только для owner-private `UPDATE_EXISTING`; **не** для Stable, OTA, Floki, first-install или публичной публикации.
- Предыдущая приватная **100.41 / 24025669** не прошла HONOR 50 runtime-проверку трёх Suggest-сценариев. A1-575 добавил стабильную привязку локального receipt к аккаунту, миграцию legacy session keys и честное разделение ID-B wait/POST.
- Новый пакет: **100.42 / Android versionCode 24025670**, package `pro.celikom.yandex.nativeclonelab`; Android `versionName` остаётся upstream `2025.10.4 #120.1gpr`. Установка строго поверх **100.41**.
- APK: `CELIKOM-A1-497-24025670-UPDATE-CENTER-OWNER-CANDIDATE.apk`; размер **72,634,406 bytes**; SHA-256 `97a6a046593d2ceb74666178d89f4609fe286892a8759d7f280ed14dcdc4850a`.
- Owner signer v3 verified, один signer; fingerprint совпадает с установленной подписью: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Build workflow [52127846739 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52127846739); source commit `0caa702e071c30e73a3be20bda2c8eb65ae9626f`; artifact ID `17983812858`; [скачать полный owner-test bundle](https://github.com/manufact-test/nomusic/actions/runs/52127846739/artifacts/17983812858). ZIP: **52,757,748 bytes**, SHA-256 `d4478cb25c5c9c96e655f7321b82443554ece18ef654aff92b29a270411760f8`.
- A1-575 source commit: `9db0902d65fcf43797822822565543f92886a50b`; version/prebuild candidate commit: `9b5c0e174182e467389364671d5c3a390e8c4a0e`; build trigger commit: `0caa702e071c30e73a3be20bda2c8eb65ae9626f`; later main commits update handoff documentation only; APK source remains `0caa702e071c30e73a3be20bda2c8eb65ae9626f`..
- Source-only validation: A1-563 [run 52127073934 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52127073934); A1-562 [run 52127073919 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52127073919). Owner-private prebuild [run 52127073780 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52127073780); final owner-private build [run 52127846739 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52127846739). A1-497 exact full-diff scope proof PASS.
- `first_install_authorized=false`, `product_release=false`, delivery mode `UPDATE_EXISTING`. Public Stable остаётся **100.31 / 24025659**. Stable/OTA/Floki/сайт/публичный каталог не менялись.
- **Runtime caveat:** пакет создан в режиме `PACKAGE_ONLY_NO_EMULATOR_RUNTIME_TEST`; `native_runtime_tested=false`, `audio_tested=false`. HONOR 50 runtime acceptance ещё не получена. GOLDEN audio-core/source integrity gate прошёл, но фактическое воспроизведение на телефоне этой сборкой не проверено.
- Первая песня: A1-575 разделяет «Проверяем песню…» и «Отправляем…», но не ослабляет exact ID-B proof; при отсутствии подтверждения заявка не отправляется. «Зануда — Нахуй» должна восстановить старый receipt, если его legacy key сохранился; если по-прежнему предлагает песню — не отправлять повторно вслепую, прислать диагностику. Upload проверить отдельно.
- Установить 100.42 поверх 100.41 без удаления приложения и без очистки данных. После проверки прислать полный diagnostic TXT. Runtime PASS фиксировать только после свежей HONOR 50 диагностики.

---


---

## ГОТОВО — 27.12.2026 / A1-574: ПРИВАТНАЯ CELIKOM 100.41 / 24025669 СОБРАНА И ВЫДАНА

- Владелец явно запросил сборку приватной APK после A1-574.
- Цель достигнута: CELIKOM **100.41 / Android versionCode 24025669**, package `pro.celikom.yandex.nativeclonelab`, install mode строго `UPDATE_EXISTING` поверх установленной 100.40.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; CI signer verification PASS. `first_install_authorized=false`; `product_release=false`.
- Public Stable остаётся **100.31 / 24025659**. Stable/OTA/Floki/сайт/публичный каталог не публиковались и не менялись.
- A1-574 source fix: `542b31cb06b73cbc1b4111e9dfaadfc83599511f`; private version-gate/config commit: `0a70ff1850f198c93a80a02bbfa9768778a211ef`; A1-563 version-contract correction: `2580afac3a690402c374bbe04500d620c8b21fd2`; built Android source HEAD: `b7e363ecb0dcb4633edbf7b39f6de389173071bc`.
- Validation: owner-private validation [run 52116918529 — SUCCESS]; A1-562 [run 52116918437 — SUCCESS]; A1-563 [run 52117493151 — SUCCESS]; full owner build [run 52117897719 — SUCCESS].
- GitHub Actions artifact: `celikom-a1-497-24025669-update-center-owner-test-private`, ID `17979168775`, ZIP size **52,754,676 bytes**, ZIP SHA-256 `0f656dc2debc311aab15b2856e936af481c6af52bf2bfb642e800826c385714e`.
- APK: `CELIKOM-A1-497-24025669-UPDATE-CENTER-OWNER-CANDIDATE.apk`; size **72,630,310 bytes**; SHA-256 `8e544d8fb099eb31c5c5f90c17896b1872214912935901ba94a4573bf04845c5`. All four SHA256SUMS entries match the extracted files.
- Exact-scope proof status `PASS`; GOLDEN audio-core integrity, current-song/ID-A/ID-B/UI regressions, final signed helper+DEX/source provenance, package and signature checks all PASS.
- Nested module `assets/lspatch/modules/pro.celikom.a1exitwitness.apk`, `classes4.dex` contains `SuggestionRequestGate`, `TrackRequestResponse`, `track_request_submitted`, `track_pending`, `track_already_approved`; A1-574 binary inclusion independently confirmed.
- Provenance caveat: `song_status_open_item` names A1-574, but `combined_changes` array in this artifact stops at A1-573. This is an omission in the descriptive array only; source commit and DEX markers confirm A1-574 code is in the APK. Workflow summary has been corrected for future builds; current APK was not repacked.
- **Runtime NOT TESTED:** `native_runtime_tested=false`, `audio_tested=false`, account prompt not tested. Следующий шаг — владелец устанавливает APK поверх 100.40, проверяет четыре Suggest сценария и присылает полный diagnostic TXT. Upload проверить отдельно.
- Не удалять приложение и не очищать данные. Никаких новых сборок, Stable/OTA/Floki/publication без анализа HONOR 50 диагностики и отдельного разрешения владельца.


## АКТУАЛЬНО — 27.12.2026 / A1-573: ПРИВАТНАЯ 100.40 / 24025668 СОБРАНА И ВЫДАНА

- A1-573 source fix: `ecbd23719a4909890422b22566a3af5cc391d638`; server-confirmed Suggest receipt persists across WebView recreation, scoped by account session + ID-A, and clears after admin `reviewed`.
- Private owner-signed workflow `52107876621` — SUCCESS; validation and `build-and-deliver` both passed. Android source snapshot: `f54d4de199b33689e468b4979d4b5f582b2914a3`.
- Built one APK: `CELIKOM-A1-497-24025668-UPDATE-CENTER-OWNER-CANDIDATE.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025668`; `UPDATE_EXISTING`; size 72,630,310 bytes.
- APK SHA-256: `55b4a1b0192f7cb752753da071c3481defc0ccf62674701aa994b73524ae01ef`. Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` — verified.
- Artifact `celikom-a1-497-24025668-update-center-owner-test-private`, ID `17976465006`; [workflow run](https://github.com/manufact-test/nomusic/actions/runs/52107876621). APK and full ZIP delivered to owner in chat.
- Source-scope, module build, current-song/ID-A/ID-B/UI, account/signing/static, final signed helper+DEX/provenance and APK integrity gates all PASS. Artifact uploaded successfully.
- Package-only: no Redroid or HONOR 50 runtime test in this build. Runtime acceptance remains pending.
- Public Stable stays `100.31 / 24025659`; no Stable/OTA/Floki/first-install/public release was run. Install over existing CELIKOM 100.40; do not uninstall or clear app data.
- A1-563 auxiliary run `52107876642` hit one stale workflow-name assertion (`A1-571 100.40`); compatibility anchor was added for its rerun.
- Next: HONOR 50 Suggest submit → close/reopen CELIKOM → verify persistent result card and disabled repeat submission; verify isolation on another song/account and receipt clear after admin review. Test Upload separately.

---

## АКТУАЛЬНО — 27.12.2026 / A1-572: ПРИВАТНАЯ CELIKOM 100.40 / 24025668 СОБРАНА И ВЫДАНА

- **Runtime evidence:** владелец прислал screenshot и `CELIKOM-A1-Diagnostics-1798370354330.txt` после установки A1-571 100.40 / `24025668`.
- **Фактический отказ:** `ADMIN_IDB_RESOLUTION STARTED / BOUNDED_WAIT` → `FAILED / STALE_IDENTITY` примерно через 19.864 секунды; административный POST не был достигнут.
- **Точный ID-B существовал:** A1-562 signed same-read и A1-513 exact selected MediaItem доказали ID `114056472` для «А мы на любовь гадали». Затем ID-A snapshot перешёл на другую песню/revision; stale guard корректно не позволил отправить устаревшую заявку.
- **Корень дефекта A1-571 latch:** A1-562 join хранит owner-selected SLOT_B holder, а A1-513 resolution хранит renderer Period. Код ошибочно сравнивал `owner[7]` / read-join с renderer Period. Из-за разных объектов proof latch не принимал уже существующее доказательство.
- **Исправление source-only в main:** commit `a4bac0dbba128e5cee214d049282e48c656ab979`. В `A1512IdBJoin` поле уточнено как `periodOrHolder`; A1-562 holder сравнивается с holder, A1-513 renderer Period остаётся отдельной привязкой. Коммит `706c201dde13d2fcde8b795f8cb7f66c65bdaf0a` — последующая корректировка двух regression tests, не сам source fix.
- **Suggest UI:** убрана отдельная плашка «Проверяем публичный ID песни…»; ожидание отображается на кнопке «Отправляем…». При подтверждённом `track_request_submitted` показывается карточка «Предложение отправлено»; callback старой песни игнорируется после смены song identity.
- **Новая приватная APK:** [Actions run 52102718436 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52102718436), artifact ID `17972984096`, ZIP size **52 752 166 байт**. APK `CELIKOM-A1-497-24025668-UPDATE-CENTER-OWNER-CANDIDATE.apk`, package `pro.celikom.yandex.nativeclonelab`, internal **100.40**, `versionCode=24025668`, size **72 630 310 байт**, SHA-256 `4ee7dc209f259e08b4d6e7734b9695e5b51a19453362a3b6bdcd70a9b7c2c1ee`.
- **Подпись:** прежний owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `owner_signer_verified=true`. Mode `UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`.
- **PASS:** A1-506 UI `52102068088`; A1-571 private/protected validation `52102068015`; A1-562 ID-B source/JVM `52102068054`; A1-511 full compile/JVM `52102068016`; owner-private build run `52102718436` — SUCCESS. GOLDEN audio-core integrity, current-song/ID-A/WebPanel/ID-B regressions, account-specific gates, DEX/provenance/signature/package checks — PASS.
- **Runtime НЕ проверен:** `build_mode=PACKAGE_ONLY_NO_EMULATOR_RUNTIME_TEST`, `native_runtime_tested=false`, `audio_tested=false`; Redroid guest runtime не запускался из-за известного инфраструктурного ограничения. Работу Suggest/Upload на HONOR 50 должен подтвердить владелец.
- **Текущий статус:** A1-572 APK выдана владельцу; ждём установки поверх текущей CELIKOM 100.40 и свежую диагностику HONOR 50. Не удалять приложение и не очищать данные. До runtime-подтверждения не объявлять Suggest/Upload исправленными.
- **Публичная Stable остаётся 100.31 / 24025659.** Stable, OTA, Floki, сайт, production и публичная публикация не менялись.
- **Не менять:** ID-A action gates, GOLDEN audio core, backend/API/БД/admin, Windows, extension, OTA/Update Center и signer/secrets.

---

## ИСТОРИЯ — 27.12.2026 / A1-571: ПЕРВАЯ ПРИВАТНАЯ CELIKOM 100.40 / 24025668 (ЗАМЕНЯЕТСЯ A1-572)

- **Владелец отдельно разрешил приватную APK после завершения A1-571 source-only исправления.** Это пересборка того же versionCode `24025668`, не новая публичная версия. Режим строго `UPDATE_EXISTING`; first-install запрещён.
- **Owner-private build:** [run 52098931334 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52098931334), artifact ID `17972272453`, ZIP size **52 751 733 байта**, ZIP SHA-256 `296bde7041a2448fabf99728c63d3b4a1db7e18c4c4d9e6ea02ac156b8889e35`.
- **APK:** `CELIKOM-A1-497-24025668-UPDATE-CENTER-OWNER-CANDIDATE.apk`, package `pro.celikom.yandex.nativeclonelab`, internal version **100.40**, Android `versionCode=24025668`, upstream Yandex `versionName=2025.10.4 #120.1gpr`, size **72 630 310 байт**, SHA-256 `1868b02cbc483d45599b4d013fdd512d3ebbf1ec88a7579690a7d7afcbd707cc`.
- **Подпись:** постоянный owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `owner_signer_verified=true`, сертификат совпал с установленным. `UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`.
- **Source snapshot APK:** `7486c9365537e888e5ae88d5f229dfc94428225b` (ветка `main`). Последующий `f3a96a7bb8028eaf6da808c6e086600996c1e19e` исправляет только ожидание A1-563 static test от имени A1-570 к A1-571; APK source не меняет.
- **PASS:** exact full-diff/prebuild; GOLDEN audio-core integrity; pinned XAPK/source generation; Android module Gradle build; ID-A/WebPanel/ID-B and account-specific regressions; pure-Java A1-571 identity/wait tests; final package, signer, package/version and provenance verification. Build run `52098931334` завершился `success`.
- **Runtime НЕ проверен:** `build_mode=PACKAGE_ONLY_NO_EMULATOR_RUNTIME_TEST`, `native_runtime_tested=false`, `audio_tested=false`, Redroid Android 13 gate не запускался из-за известного guest infrastructure limitation. APK собрана и подписана, но работу на HONOR 50 должен подтвердить владелец.
- **Следующий шаг:** установить эту пересборку поверх уже установленной CELIKOM 100.40 на HONOR 50; не удалять приложение и не очищать данные. Проверить Suggest и Upload, затем прислать свежий diagnostic TXT.
- **Публичная Stable остаётся 100.31 / 24025659.** Stable, OTA, Floki, сайт, production и публичная публикация не менялись и не запускались.
- **Не трогать:** ID-A action gates, GOLDEN аудиоядро, backend/API/БД/admin, Windows, extension, OTA/Update Center и signer/secrets.

---
## ИСТОРИЯ — 27.12.2026 / A1-570: ПЕРВАЯ ПРИВАТНАЯ CELIKOM 100.40 / 24025668 ВЫДАНА (ЗАМЕНЕНА A1-571)

- **Владелец разрешил и получил новую приватную APK.** Внутренняя версия **100.40**, Android versionCode **24025668**. Предыдущая приватная 100.39 / 24025667 сохранена как update base. Режим строго `UPDATE_EXISTING`; first-install запрещён.
- **Build:** [A1-570 owner-private run 52090138650 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52090138650), artifact ID `17968742477`. APK `CELIKOM-A1-497-24025668-UPDATE-CENTER-OWNER-CANDIDATE.apk`, package `pro.celikom.yandex.nativeclonelab`, размер **72 626 214 байт**, SHA-256 `e44e04465947f4a321f71258d11a2823eea16a59b7674971af625a0e5e3dbf77`.
- **Подпись:** прежний постоянный owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `owner_signer_verified=true`. `product_release=false`, `native_runtime_tested=false`, `audio_tested=false`.
- **Source:** bounded wait A1-569 перед обоими A1-566 administrative POST; повтор каждые 250 мс, максимум 45 секунд, fail-closed, без fallback на ID-A. Final package source snapshot `ac9da03c10f09fc7744e786f3b81a4c547c46dc9`; product fix `c5fd9f68835843ed6cc88aeeae4731be362c24ee`.
- **PASS:** A1-562 source-only 52089437528; A1-563 Java/JVM/ID-A/WebPanel/ID-B 52089437504; private prebuild/full-diff 52089437524; build and signature/provenance verification 52090138650.
- **Следующий шаг:** ручная UPDATE_EXISTING установка на HONOR 50 и свежий diagnostic TXT. Не удалять приложение и не очищать данные. До анализа диагностики новый build не запускать.
- **Публичная Stable остаётся 100.31 / 24025659.** Не запускать Stable promotion, OTA, Floki, публичную публикацию или rollout.
- **Не трогать:** ID-A action gates, аудиоядро/GOLDEN, Source/Period/Decoder/PCM/AudioTrack, FileInfo, backend/API/БД/admin, Windows, extension и OTA.

---

---

## АКТУАЛЬНО — 27.12.2026 / A1-568: OWNER TEST PRIVATE 100.39, WAIT FOR HONOR 50

- **Текущий строгий handoff:** [A1-568](CELIKOM-A1-568-10039-HONOR50-DIAGNOSTIC-WAIT-STRICT-HANDOFF-20261227.md). Private **100.39 / 24025667** подписана и передана владельцу, установку/функциональный результат ещё не подтвердили. Public Stable **100.31 / 24025659**, никаких OTA/Floki/promote.
- Source commit `561725ca17105b79bec5b695218ec15baa5dcf2b`, [signed CI 52025234424 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52025234424), artifact ID `17942895690`; APK **72 626 214 байт**, SHA-256 `5ada9368521e453c830a07edf23d8b400fb5406d92297ad7bebf974cbb4207ac`, persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING` only.
- **NO CODE / NO BUILD:** next chat should read A1-568, wait for HONOR 50 diagnostics, then perform read-only acceptance for A1-563 information statuses, A1-564 offline TXT evidence, A1-566 exact ID-B admin proposals/uploads and link. Do not touch ID-A/audio/Windows/extension/backend/OTA.
- Historical docs-only [CI 52026285191](https://github.com/manufact-test/nomusic/actions/runs/52026285191) failed on new A1-567 markdown not added to `HEAD^..HEAD` path allowlist; signed 100.39 and source tests from its build commit were SUCCESS. This is not device failure.

---

## CURRENT HANDOFF — 27.12.2026 / A1-567: SIGNED PRIVATE CELIKOM 100.39 ISSUED; HONOR 50 TEST PENDING

- **Private 100.39 / 24025667 READY:** signed APK owner-only, run [52025234424](https://github.com/manufact-test/nomusic/actions/runs/52025234424) **SUCCESS**, build commit `561725ca17105b79bec5b695218ec15baa5dcf2b`. Artifact `17942895690`.
- **APK:** 72,626,214 bytes, SHA-256 `5ada9368521e453c830a07edf23d8b400fb5406d92297ad7bebf974cbb4207ac`. Installed signer unchanged `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`, no first install.
- **Runtime PENDING:** A1-563 statuses + A1-564 offline TXT tool + A1-566 public ID-B administrative POST were included in source; no HONOR 50 100.39 diagnostics yet. Public Stable stays **100.31 / 24025659**. No OTA, Floki, or publication.
- **Complete release/rollback/next test handoff:** [A1-567](CELIKOM-A1-567-10039-PRIVATE-APK-ISSUED-HONOR50-RUNTIME-PENDING-20261227.md). Earlier A1-565 release hold was superseded by explicit owner authorization of this one private APK.

---

## CURRENT HANDOFF — 26.12.2026 / A1-565: NO NEW APK, HOLD RELEASE UNTIL ADMIN INTEGRATION

- **Public Stable Android:** 100.31 / 24025659. **Private HONOR 50:** 100.38 / 24025666. No new APK, versionCode, signed build, Stable, OTA, Floki, release or production update after 100.38.
- **A1-563 source prepared:** shared Android informational contribution statuses by exact A1-512/A1-513 proof-backed ID-B for WebPanel/form/notification, preserving ID-A action gates. [Source-only CI 51974685009 — PASS](https://github.com/manufact-test/nomusic/actions/runs/51974685009); no post-change phone acceptance.
- **A1-564 source prepared:** offline pre-existing TXT forensic correlation test; [CI 51977092683 — PASS](https://github.com/manufact-test/nomusic/actions/runs/51977092683). No runtime decoder hook; decoder/output remain UNPROVEN.
- [A1-563 repeat run 51977092600](https://github.com/manufact-test/nomusic/actions/runs/51977092600) did compile/tests, but historical Python path allowlist rejected four additive A1-564 files. Scope-only false failure; not audio or ID-B code failure. CI allowlist maintenance is restricted to those approved paths plus handoff documentation.
- **Owner instruction:** hold both changes in `main`; next chat reads [A1-565 handoff](CELIKOM-A1-565-IDB-UI-FORENSIC-READY-ADMIN-BRIEFING-WAIT-20261226.md), then waits for owner to explain admin integration/short wrong Track ID/Yandex link before doing anything. Only after admin work and explicit authorization plan one combined test APK and verification. Public Stable/OTA separately authorized.

---

## CURRENT STATUS — 26.12.2026: A1-562 100.38 HONOR 50 FIRST-SONG ID-B PASS; DECODER FORENSIC SEPARATE

- **PUBLIC STABLE remains 100.31 / 24025659.** No Stable promotion, public release, OTA, approval, Floki or public catalogue publication was run for 100.38.
- **PRIVATE HONOR 50 candidate:** CELIKOM 100.38 / versionCode 24025666, owner-signed, `UPDATE_EXISTING`. It is intended to update the existing 100.37 installation without uninstalling or clearing data.
- **Exact APK:** `CELIKOM-A1-497-24025666-UPDATE-CENTER-OWNER-CANDIDATE.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025666`; upstream Yandex versionName `2025.10.4 #120.1gpr`.
- **APK size:** 72,609,830 bytes. **SHA-256:** `1408d3e30b803eb1b7e2c3bfe966fa0b0adaa1b44fa3d28c3d90c2dc7e7f6706`.
- **Owner signer SHA-256:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Build provenance records `owner_signer_verified=true`; the owner-private build's apksigner/package verification gates passed.
- **Artifact ZIP:** `celikom-a1-497-24025666-update-center-owner-test-private.zip`, artifact ID `17912294881`, 52,733,011 bytes, SHA-256 `906e9dc0a534c104bd2958093c4c7440cd31fff834cf39b69151086b05f50c2c`. APK and provenance/README hashes match the artifact `SHA256SUMS.txt`.
- **Source:** repository `manufact-test/nomusic`, branch `main`, build source commit `932e1396da0f8c0a3cf7d011d7e4bdcf29f2f601`. A1-562 Creator→Flow fix commit `1fd19932a75be92a308365763a334d01d8888b8d`. Main commits `e2d44501dea23e07de154447d732689c810f08f0` and `288e7f741e0233ff216cd8c7a8756f3931a51c08` aligned workflow candidate-version guards and did not change APK product source. Subsequent commits `13f3fe273d8782c57d698ac14bffc396e834572e`, `aca508a4858b0dad236e9d162f0d669b0b92cad4` and `2872c313371c9d53d48160073d257e30535b8c4e` are documentation-only.
- **Owner-private build:** [run 51949667138](https://github.com/manufact-test/nomusic/actions/runs/51949667138) SUCCESS, both `validate-private-target-generators` and `build-and-deliver`. Build artifact ID `17912294881`. [Owner update-check / 100.38 prebuild gate](https://github.com/manufact-test/nomusic/actions/runs/51949962113) SUCCESS.
- **Install mode:** `UPDATE_EXISTING`; `first_install_authorized=false`; `product_release=false`; `distribution_only=true`. No first-install path or public release path was run.
- **HONOR 50 runtime result:** diagnostic `CELIKOM-A1-Diagnostics-1798290127456.txt` confirms `WINDOW_BUILD_VERSION=V24025666`. First random song «Девочка» — Kerry Force: first positive read preceded Creator Flow; A1-562 retained pending and accepted late original Flow for the same Track about 3 seconds later; exact public ID-B `56016655` joined with the same Source/DataSource. **First-song A1-562 ID-B: PASS** for this sample.
- **Runtime coverage:** A1-513 exact chains 19/19; A1-512 joins/binds 25/25; join refusals, ID mismatches and issuer conflicts 0. 118 extra callbacks without MediaItem are not unique failed tracks/Periods.
- **Separate decoder forensic:** Source→Decoder→Audio Output remains UNPROVEN because `NativeA1481ForensicJournal` records startup/mode/UI snapshots and pre-populates UNPROVEN labels; it does not observe an exact current Source-to-decoder join. This is an instrumentation gap, not evidence that audio or A1-562 failed. Do not touch the audio path to force proof.
- **Next:** no new APK. The next chat has two source-only tasks: (1) bounded optional investigation for a safe passive decoder forensic observation; if no safe path exists, document NO-GO and move on; (2) integrate the existing API v2 proposal/upload states into Android WebPanel and notification shade using only exact A1-512 ID-B. Preserve ID-A button/action gates. Windows and extension are the baseline. After these two tasks, stop and wait for the separate admin task. Full instructions: `CELIKOM-A1-562-10038-POST-DIAGNOSTIC-IDB-UI-AND-DECODER-FORENSIC-HANDOFF-20261226.md`.
- **Protected:** ID-A, GOLDEN 24025620, audio/ExoPlayer/Media3/decoder/PCM/Cipher, playback/queue, production FileInfo/API, UI/status/admin, Windows, extension, OTA and Floki were not changed or published.

## A1-562 100.38 implementation and build summary

- **Next-chat instructions:** see [CELIKOM-A1-562-10038-POST-DIAGNOSTIC-IDB-UI-AND-DECODER-FORENSIC-HANDOFF-20261226.md](CELIKOM-A1-562-10038-POST-DIAGNOSTIC-IDB-UI-AND-DECODER-FORENSIC-HANDOFF-20261226.md). The previous diagnostic-wait handoff is superseded.

- The pending proof now separates stable Creator-birth identity from delayed same-Track Flow confirmation.
- It waits only when the Creator birth is otherwise exact, scope-at-birth is 12, and the same Track's later original Flow emission has not yet been observed.
- Only `PENDING_SOURCE_CREATOR_FLOW_NOT_YET_EMITTED` is transient. Wrong/missing/conflicted Creator birth, unsupported scope, mismatched Source/DataSource/Track/Album, owner/setter conflict, weak-reference loss and TTL expiry remain fail-closed.
- The existing pending cap (16 weak-reference records), one-second wake-up and 90-second TTL remain unchanged.
- The source/JVM and Android diagnostic-source compile, current-song/status, A1-405 static, mobile upload, audio-core integrity, helper/DEX provenance, APK package/signature and artifact-delivery gates passed in the owner-private build.
- The build was package-only; it did not perform a device runtime test. The first-install authorization step was skipped.

---

## HISTORICAL — 26.12.2026: A1-562 100.37 PRIVATE OWNER-SIGNED APK ISSUED; SUPERSEDED BY 100.38

- **PUBLIC STABLE remains 100.31 / 24025659.** No public release, Stable promotion, OTA, approval or Floki operation was run for 100.37.
- **PRIVATE candidate:** CELIKOM 100.37 / versionCode 24025665. Owner-signed APK built from `main`, source commit `482279db66740b63b6f79c2436c230be101b8754`, private workflow run `51941991015` SUCCESS, artifact ID `17909622501`.
- **APK:** `CELIKOM-A1-497-24025665-UPDATE-CENTER-OWNER-CANDIDATE.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025665`; upstream Yandex versionName `2025.10.4 #120.1gpr`.
- **APK size:** 72,609,830 bytes. **SHA-256:** `c83250e2774e8fd4498eff40a5e1fffe7371f4b04ba5291a7e1437bab405036e`.
- **Owner signer SHA-256:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. APK Signature Scheme v3 verified, one signer. `owner_signer_verified=true`.
- **Artifact ZIP SHA-256:** `7bee4c656a3430511b77b683535a66761a0577ed09c34a41aa22cdfef349511d`. All entries in `SHA256SUMS.txt` were verified locally against the extracted artifact.
- **Install mode:** `UPDATE_EXISTING`; `first_install_authorized=false`; `product_release=false`; `distribution_only=true`. No first-install path, Stable, OTA or public promotion.
- **CI:** owner update/source check `51941991001` SUCCESS; A1-511 Android compile/JVM/protected-scope run `51941513164` SUCCESS; private owner build run `51941991015` SUCCESS.
- **Runtime status:** `native_runtime_tested=false`, `audio_tested=false`; Redroid guest runtime was not tested because of APEX infrastructure failure. This does not block delivery of the private APK, but ID-B is not runtime-accepted yet.
- **Next:** user installs 100.37 over 100.36 without uninstalling or clearing data, runs «Мою волну» with the first random song playing about 60 seconds, switches 10–15 songs, and sends a new diagnostic. Review it before declaring ID-B fixed.

## HISTORICAL — A1-562 100.37 implementation summary (superseded by 100.38)

- Pending first-positive-read records remain bounded to 16 weak-reference entries with a 90-second TTL.
- A one-second scheduled read-only wake-up rechecks the original signed Track object for up to 90 seconds without waiting for another renderer callback.
- Before and after the read, the proof revalidates Source, Wrapper, Track, Album, actual DataSource, owner holder and setter epoch.
- The A1-512 join stores the actual DataSource object and compares it again at consumption; a different DataSource cannot consume the late proof.
- Reason-coded diagnostics cover expiry, eviction, weak-reference loss and identity/owner/DataSource refusal.
- No MediaSession snapshot, MediaItem, production FileInfo response or neighboring-song ID is an authority.
- ID-A, GOLDEN 24025620, audio core, playback, queue, production APIs, UI/server logic and all unrelated platforms remain untouched.

---

## HISTORICAL — 26.12.2026 — A1-562: 100.36 HONOR 50 DIAGNOSTIC RECEIVED; SUPERSEDED BY PRIVATE 100.37

- **PUBLIC STABLE remains 100.31 / 24025659.** No public release, OTA, approval, promotion or Floki operation was run for 100.36.
- **PRIVATE HONOR 50 build tested:** 100.36 / 24025664, UPDATE_EXISTING. Exact APK: 72,601,638 bytes; SHA-256 584c52c1334d0c3895215ee38c0445a240350ef677c7ff17e202d0ceb96ad20b; owner signer SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Build run 51931509701 SUCCESS, artifact 17905309022, source commit 9f20f9c14c29c4bf0eba6fc17e66247f7a9d8b01. Source-only A1-562 run 51931509754 SUCCESS. A1-511 version-gate run 51932496570 SUCCESS after correction to 24025664.
- Latest HONOR 50 diagnostic: CELIKOM-A1-Diagnostics-1798280181402.txt; WINDOW_BUILD_VERSION=V24025664. First song «Минутная слабость»: Source 2DB5106, Track AB583C7, Album 59EDF4, original DataSource A8FD8F3, holder 71CCC1A, setter epoch 1. First positive read had no signed creator ID; A1-562 stored pending. No A1-562 late proof was emitted for that first Source.
- Pending coverage: observed 1, retained 0, consumed 0, expired 1, evicted 0, rejected 0. Pending is currently bounded to 16 weak-reference records and 30 seconds. Expiry counter does not yet distinguish age expiry from weak-reference loss. The later exact read for another song occurred about 59 seconds after the first pending record.
- **Do not assign ID 75371594 to «Минутная слабость».** Exact A1-562/A1-512 evidence binds it to the next song «Плачь и смотри» with different Source 4EDBE14, Track 9C36BD, Album E5F14B2 and DataSource 4B5944F. MediaSession snapshot title was stale.
- Five later tracks have exact A1-562/A1-512 first-read joins (IDs 75371594, 145513615, 101253094, 117374375, 107704515). This confirms later immediate proof, not first-song late retry.
- Diagnostic export contains MAINLINE_DIAGNOSTIC_SESSION_GAP / TAIL_DROPPED_BYTES_299478_EVENTS_1032. Preserve uncertainty about missing unrelated mainline events; use critical archive and summaries.
- **Next task:** read CELIKOM-A1-562-10036-DIAGNOSTIC-ANALYSIS-AND-10037-PRIVATE-APK-TASK-20261226.md. Investigate the 100.35 same-Source late-ID case against 100.36. Trace why the pending record was not rechecked when exact original Track ID became available; add bounded event-driven read-only ID-B wake-up and reason-coded expiry/rejection diagnostics. Keep exact Source/Wrapper/Track/Album/DataSource/holder/epoch checks. Never use next-track ID or stale MediaSession snapshot.
- Expected next private candidate: 100.37 / 24025665 after confirming current main and every version guard. Build and verify owner-signed UPDATE_EXISTING APK; deliver the actual APK directly in chat. No Stable/OTA/Floki. User manually installs over 100.36 and sends a new TXT.
- **Do not touch ID-A, audio core/GOLDEN/Exo/PCM/Cipher, Start/Stop/My Wave, production FileInfo, UI/status/actions, OTA, backend, Windows, extension, website/Floki, signing keys or A1-514 first-install.**

---

## HISTORICAL — A1-562: CELIKOM 100.36 / 24025664 PRIVATE APK ISSUED; PRE-DIAGNOSTIC STATUS (SUPERSEDED)

- PUBLIC STABLE **100.31 / 24025659** без изменений. PRIVATE **100.36 / 24025664** — UPDATE_EXISTING поверх 100.35; public release/OTA/Floki не запускались.
- Прямой APK в чате: `CELIKOM-100.36-24025664-private.apk`; artifact APK `CELIKOM-A1-497-24025664-UPDATE-CENTER-OWNER-CANDIDATE.apk`; 72,601,638 bytes; SHA-256 `584c52c1334d0c3895215ee38c0445a240350ef677c7ff17e202d0ceb96ad20b`.
- Package `pro.celikom.yandex.nativeclonelab`; versionCode `24025664`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; build pipeline apksigner verification SUCCESS.
- [Owner-signed private build 51931509701](https://github.com/manufact-test/nomusic/actions/runs/51931509701) SUCCESS; artifact ID `17905309022`; source commit `9f20f9c14c29c4bf0eba6fc17e66247f7a9d8b01`. [Source-only A1-562 checks 51931509754](https://github.com/manufact-test/nomusic/actions/runs/51931509754) SUCCESS.
- 100.35 HONOR 50 TXT: first song «с кем бы я ни уснул» / playingtheangel; first positive read `Source=FC8E157`, `Track=D7AA444`, `Album=BDCD92D`, `DataSource=736DBE2`, holder `83B3775`, epoch 1, ID UNKNOWN; ~10.6 sec later exact signed original ID `123200312` appears for same Source/Track/Album/DataSource, and A1-512 confirms. Another DataSource `B670E79` is not the first read and must not be used.
- A1-562 100.36 stores a bounded 30-second/16-entry pending tuple for first positive read, then retries only on a later exact renderer callback after signed original Track ID becomes available. It rechecks owner snapshots and exact Source/Wrapper/Track/Album/DataSource/holder/epoch; no MediaItem/FileInfo/neighbor ID authority. Emits `A1_562_IDB_CURRENT_READ_PENDING`, `A1_562_IDB_CURRENT_READ_A1513_LATE_PROOF`, `A1_562_IDB_CURRENT_READ_A1512_JOIN`.
- Test-only NAV48 fixture now retains all 16 weakly indexed objects to make the intended link eviction deterministic; assertion unchanged and no product audio logic altered.
- **Runtime NOT TESTED**: provenance `audio_tested=false`, `native_runtime_tested=false`, `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`. User must install over 100.35 without clearing data, test first random song ~60 sec + 10–15 switches, and provide new HONOR 50 TXT. Do not mark ID-B fixed until exact late proof and A1-512 join appear.
- A1-511 source-only workflow env stale 24025663 was corrected to 24025664 in `e49d8ff0bf499aa6f821ae84af5a8ce51c029fe7`; rerun `51932496570` pending at documentation time.
- Full handoff: `docs/android/CELIKOM-A1-562-10036-LATE-FIRST-READ-RETRY-PRIVATE-APK-ISSUED-HONOR50-RUNTIME-PENDING-20261226.md`.

---

## 26.12.2026 — A1-562: CELIKOM 100.35 / 24025663 PRIVATE APK ВЫДАН; ОЖИДАЕМ HONOR 50 TXT

- PUBLIC STABLE **100.31 / 24025659** без изменений. PRIVATE **100.35 / 24025663** — UPDATE_EXISTING поверх 100.34; новый публичный релиз и OTA **НЕ создавались**.
- Exact signed APK `CELIKOM-A1-497-24025663-UPDATE-CENTER-OWNER-CANDIDATE.apk`, 72,601,638 bytes, SHA-256 `ac6301293dd6f82ae68242592463314ad72e25cc3d51670ad10c0eb0333d2c53`; package `pro.celikom.yandex.nativeclonelab`; signed owner cert SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` (локально перепроверен). Direct sandbox APK выдан в текущем чате.
- Product source `624654e73256f350c0e172380f2622d635c43d2a`; build source `b977e029791f0e2fb89da8d5d9e878c4c3673e72`; version-only CI gate correction `4e1aad4e35d67c06351c86c16436e0527e66fca7`.
- [owner signed build 51862301546](https://github.com/manufact-test/nomusic/actions/runs/51862301546) SUCCESS, both jobs; artifact ID `17878990357`. Final source/JVM CI [51862529862](https://github.com/manufact-test/nomusic/actions/runs/51862529862) SUCCESS and [51862529948](https://github.com/manufact-test/nomusic/actions/runs/51862529948) SUCCESS. Old b977 source-only env failures superseded by latest green runs; no product-code change after APK.
- A1-562 ID-B-only adds strict original signed Track + current live owner SLOT_B/Period/Source + actual DataSource double-snapshot proof without requiring setter/MediaItem, with dedicated A1-513 and A1-512 status, fail-closed on mismatches. ID-A and GOLDEN remain protected.
- **Runtime NOT TESTED**. User to install without clearing data and supply a new HONOR 50 diagnostics TXT. Do NOT report first-song ID-B fixed until positive exact generation-1 source-read proof in TXT. Full handoff: `docs/android/CELIKOM-A1-562-10035-PRIVATE-SIGNED-APK-ISSUED-HONOR50-RUNTIME-PENDING-20261226.md`.

---

## 26.12.2026 — A1-562: АКТУАЛЬНОЕ ТЗ функционального ID-B first-read после успешной диагностики 100.34

**Полная актуальная передача:** `docs/android/CELIKOM-A1-562-10034-FIRST-READ-IDB-FUNCTIONAL-FIX-TZ-HANDOFF-20261226.md`. Этот блок имеет приоритет над прежним A1-559/100.32. **Никакого публичного Android релиза этим documentation commit не создаётся.**

- **PUBLIC STABLE:** 100.31 / 24025659; SHA-256 `309e8213f5f0322ff51562a7b1d12ad5cf8fc6e3cb95c90fe2d83d0dd29fb529`. **PRIVATE установленная:** 100.34 / 24025662; original source `94a0450a2668b39a00b956640d84ba534551c9db`; build [51858222239](https://github.com/manufact-test/nomusic/actions/runs/51858222239) SUCCESS; artifact ID `17876544961`; APK 72,597,542 bytes; SHA-256 `9d1d56f9655187f7aa54a802d51d810dadaa6a86f988c38ed3de95f8ebbe1311`, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. `UPDATE_EXISTING` only. Нет Stable-публикации 100.34.
- HONOR 50 TXT `CELIKOM-A1-Diagnostics-1798238683046.txt`; SHA-256 `acfd2b8e8cf78ad4a1c20441ad7d13c851e899b61680accf84734a9ef0f7e656`, `WINDOW_BUILD_VERSION=V24025662`. Экспорт содержит `MAINLINE_DIAGNOSTIC_SESSION_GAP;TAIL_DROPPED_BYTES_317952_EVENTS_1147`; нельзя считать невидимые данные отсутствующими.
- Read-only event `A1_561_FIRST_POSITIVE_READ_OWNER_JOIN`: 24 observations = 7 `SAME_LIVE_SOURCE_READ_AND_ORIGINAL_ID`, 6 `SAME_LIVE_SOURCE_READ_ID_PENDING`, 10 `DIFFERENT_DATASOURCE`, 1 `OWNER_NO_SUCCESSFUL_SETTER`. Это события, НЕ число песен. A1-530: 14 unique selected Period exact, 85 repeated unavailable callbacks.
- Первая «Моя волна» песня «Каин» — original creator ID `35680966` наблюдался, original FileInfo API argument `35680966` тоже наблюдался, но **не доказан точный same-Track issuer join**. На первом positive Exo read: owner selected Source = MATCH, DataSource SAME, setter ID = UNKNOWN, статус `SAME_LIVE_SOURCE_READ_ID_PENDING`. Значит текущую аудиосвязь нашли, но **ID-B первой песни не закрыт**, не выдавать «готово».
- Следующее разрешённое действие: безопасный независимый original Track-ID proof, связанный с live current owner/queue/Period/Source и читаемым DataSource на первой песне; подтверждение через оба ID-B этапа, zero wrong-track false-positives. ID-A, playback, FileInfo production, Windows, сайт, API, OTA, signing keys не менять.
- Следующий candidate **private 100.35 / 24025663** только после реальных CI/provenance checks, user получает напрямую signed APK по sandbox-ссылке, вручную устанавливает поверх 100.34, присылает TXT. Stable feed/approval/Floki — исключены. Build CI SUCCESS не означает runtime acceptance.

---

## 25.12.2026 — A1-559: 100.32 PRIVATE APK установлен на HONOR 50; same-read ID-B подтверждён на 10 из 11 Period (100.31 остаётся PUBLIC STABLE)

- **PUBLIC STABLE остаётся:** CELIKOM 100.31 / versionCode 24025659; SHA-256 `309e8213f5f0322ff51562a7b1d12ad5cf8fc6e3cb95c90fe2d83d0dd29fb529`.
- **PRIVATE TEST APK:** CELIKOM 100.32 / versionCode 24025660, UPDATE_EXISTING only; установлен и запущен на HONOR 50 — свежий TXT содержит `WINDOW_BUILD_VERSION=V24025660`.
- APK size 72,593,446 bytes; SHA-256 `06b584fee355f14ab727e412696ddc993d6dfc3f3b445c0055c48f7daf9b5842`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Source build commit `4cac2b704693d4b02055400b698cb1af9e8a2601`; A1-558 same-read product change `e7601e79bccbcf04315a1d146dbad30324284edd`.
- Owner build [51838709377](https://github.com/manufact-test/nomusic/actions/runs/51838709377) SUCCESS; exact APK verify [51839755995](https://github.com/manufact-test/nomusic/actions/runs/51839755995) SUCCESS; source/JVM [51838709274](https://github.com/manufact-test/nomusic/actions/runs/51838709274) and [51838709465](https://github.com/manufact-test/nomusic/actions/runs/51838709465) SUCCESS.
- Latest diagnostic: `CELIKOM-A1-Diagnostics-1798229799926.txt`, 1,104,038 bytes, SHA-256 `68dbd71e4a81d916af4d704fcacf34e60fa4fb88854940144d6f87d6f46d8175`.
- A1-513: 79 attempts, 10 exact complete chains, 11 selected Periods, 1 `NO_EXACT_ISSUER_EVIDENCE`, 68 repeated `SELECTED_MEDIAITEM_UNAVAILABLE`; 10 exact issuer Track-bound records, 0 issuer conflicts. A1-530 retains all 11 frames and 11 selected DataSource events with no evictions.
- A1-512 same-read join: 10 unique `idb_confirmed=YES` Periods, one Period fail-closed. Ten exact IDs/titles/artists and the single «Багаж» missing-issuer case are documented in [A1-559](CELIKOM-A1-559-10032-HONOR50-IDB-SAME-READ-RESULT-AND-NEXT-TASK-20261225.md).
- Previous 100.31 TXT `CELIKOM-A1-Diagnostics-1798225207500.txt`: A1-513 had 15/15 exact core chains, but A1-512 had zero same-read confirmations because its separate MediaItem re-read failed. 100.32 demonstrates the A1-558 same-read correction.
- **Do not infer next-track mismatch from global `snapshot_title`.** It is the separate ID-A snapshot and may lag. Only exact source Track metadata + same-read object chain proves ID-B. Prior statement that all IDs were one track ahead was unsupported and is withdrawn.
- One incomplete Period: «Багаж», candidate 146575031, setter NONE, no exact Track-bound FileInfo API argument in the TXT. Keep ID-B UNKNOWN; do not use TCA-only candidate or any fallback. Investigate read-only whether the FileInfo call was absent or not observed.
- **Release mode for ongoing ID-B work: private APK only.** No public Stable release, no Stable manifest/OTA update, no promotion request, no environment approval, no Floki root publication. Owner manually installs the exact APK delivered by the assistant. The failed protected run [51840140981](https://github.com/manufact-test/nomusic/actions/runs/51840140981) created no pending deployment and is abandoned; do not repair GitHub Environment or rerun it.
- If another source fix is proven necessary, next expected private candidate is 100.33 / 24025661 only after checking actual main, ledger and builder guards. Build owner-signed APK, independently verify exact package/version/signer/size/SHA, then deliver APK directly. Owner installs UPDATE_EXISTING and sends one fresh TXT.
- **Next action:** READ-ONLY audit of A1-558 same-read proof, the «Багаж» missing issuer, and the separate FileInfo-triggered reconcile path. If current implementation satisfies original A1-508/A1-513 acceptance criteria and missing issuer is safe fail-closed, do not write code or build another APK; report and wait for a separate owner instruction for admin integration.

---

## HISTORICAL — A1-558: CELIKOM 100.32 PRIVATE CANDIDATE; old protected approval attempt (superseded by A1-559)

- **Current PUBLIC STABLE:** CELIKOM **100.31 / versionCode 24025659**, package `pro.celikom.yandex.nativeclonelab`, install mode `UPDATE_EXISTING`. Its exact public APK SHA-256 remains `309e8213f5f0322ff51562a7b1d12ad5cf8fc6e3cb95c90fe2d83d0dd29fb529`.
- **Private candidate:** CELIKOM **100.32 / versionCode 24025660**, `UPDATE_EXISTING` only; first install is not authorized.
- **Exact candidate APK:** 72,593,446 bytes; SHA-256 `06b584fee355f14ab727e412696ddc993d6dfc3f3b445c0055c48f7daf9b5842`; persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; signer verified.
- **Source commit:** `4cac2b704693d4b02055400b698cb1af9e8a2601`.
- **Source/JVM CI:** [51838709274](https://github.com/manufact-test/nomusic/actions/runs/51838709274) and [51838709465](https://github.com/manufact-test/nomusic/actions/runs/51838709465) — SUCCESS.
- **Owner-signed private build:** [51838709377](https://github.com/manufact-test/nomusic/actions/runs/51838709377) — SUCCESS, attempt 1; private artifact ID `17869463133`.
- **Exact APK verification:** [51839755995](https://github.com/manufact-test/nomusic/actions/runs/51839755995) — SUCCESS; exact artifact ID `17869339098`. Genuine APK certificate, signed bytes, package and manifest verified.
- **Exact unpublished OTA metadata:** `versionName=100.32`, `versionCode=24025660`, exact APK SHA/signer above. The prepared immutable URL is `https://celikom.com/releases/android/a1/24025660-06b584fee355f14ab727e412696ddc993d6dfc3f3b445c0055c48f7daf9b5842.apk`; this is not evidence of public availability.
- **Owner approval blocker:** protected promotion run [51840140981](https://github.com/manufact-test/nomusic/actions/runs/51840140981) passed preflight, but its `approved-publication` job ended immediately with no pending deployment and no approval record. The environment `android-stable-production` allows only `feature/android-main-update-center-20261220`, not `main`. The current process is main-only; do not use the legacy feature branch. Owner must add `main` under GitHub Settings → Environments → `android-stable-production` → Deployment branches, then rerun only failed job `160268868383`. No rebuild/re-sign required. Until the pending deployment is approved and root publication succeeds, 100.31 remains public and 100.32 remains private.
- **Runtime not tested:** `PACKAGE_ONLY_NO_EMULATOR_RUNTIME_TEST`; `native_runtime_tested=false`, `audio_tested=false`, `account_prompt_owner_tested=false`; `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`. HONOR 50 acceptance is pending. Do not claim runtime confirmation.
- **A1-558 behavior:** validates A1-513's exact same-read resolution for the renderer-selected derived child without equating it to the original parent; FileInfo issuer ID remains distinct from public Track ID; exact Period/Source/Track/Wrapper/Album/MediaItem/setterEpoch/parent/child/descriptor/prepared DataSource/issuer gates remain strict.
- **Failed first build attempt:** [51837754762](https://github.com/manufact-test/nomusic/actions/runs/51837754762) stopped fail-closed because 24025660 was missing from the secondary builder version whitelist. No artifact or release was produced by that attempt. The whitelist, prebuild assertion and regression tests were corrected; the second build passed.
- **Historical next action — abandoned:** the old owner-approval/root-publication path was not completed and is not the current process. Do not repair environment branch policy, rerun approval or start root publication. Follow A1-559: private APK only.

---

## 25.12.2026 — A1-557: CELIKOM 100.31 PUBLIC STABLE; HONOR 50 ID-B SAME-READ RUNTIME ACCEPTANCE PENDING

- **PUBLIC STABLE:** CELIKOM **100.31 / versionCode 24025659**, package `pro.celikom.yandex.nativeclonelab`, install mode `UPDATE_EXISTING`.
- **Exact APK:** 72,593,446 bytes; SHA-256 `309e8213f5f0322ff51562a7b1d12ad5cf8fc6e3cb95c90fe2d83d0dd29fb529`; persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Source:** same-read ID-B fix [042b248](https://github.com/manufact-test/nomusic/commit/042b24828f8fbcf1e30732bf32d76cd34acf0e94); owner build source commit `7ffaa64f048ed3b9f5fa6c4623a229e9d064a568`.
- **A1-557 behavior:** passes the already-proven selected MediaItem and A1-513 resolution directly into A1-512 from the same renderer read. No second current-item lookup and no repeated A1-513 classification in late-bind. Same Period/Source/Track/Wrapper/Album/MediaItem/setterEpoch and exact same-Track issuer gates remain strict. The separate A1-556 issuer-source probe was removed; no new diagnostic subsystem was added.
- **Release chain:** owner-signed build [51817757913](https://github.com/manufact-test/nomusic/actions/runs/51817757913) SUCCESS; exact APK verification [51819513014](https://github.com/manufact-test/nomusic/actions/runs/51819513014) SUCCESS; protected owner approval [51819689663](https://github.com/manufact-test/nomusic/actions/runs/51819689663) SUCCESS; root import/publication and exact HTTPS verification [51824344961](https://github.com/manufact-test/nomusic/actions/runs/51824344961) SUCCESS. Corrected main-only automatic root workflow [51829695914](https://github.com/manufact-test/nomusic/actions/runs/51829695914) SUCCESS and confirmed `A1_497_STABLE_ALREADY_ACCEPTED` with public feed/APK HTTPS bytes matching the exact same SHA.
- **CI after release-path repair:** general CI [51829363478](https://github.com/manufact-test/nomusic/actions/runs/51829363478) SUCCESS; Windows integration CI [51829363480](https://github.com/manufact-test/nomusic/actions/runs/51829363480) SUCCESS.
- **HONOR 50:** owner reports 100.31 installed and application generally working. This does not yet prove the ID-B same-read join on real consecutive tracks. Fresh TXT must contain `WINDOW_BUILD_VERSION=V24025659`.
- **Required runtime pass:** one continuous My Wave session: two different songs for about 60 seconds each, then 10–15 ordinary quick transitions. Wait for each new track to start before switching again; no pause/seek/device switch. Export one TXT after the final track starts. Not only two songs and not rapid-fire Next tapping.
- **Read-only analysis:** inspect `A1_CURRENT_PERIOD_TRACK_ID_JOIN`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, `A1_548_IDB_CANDIDATE_CONTEXT`; verify same object references, setter epoch, exact issuer, ID equality and no cross-track carryover. Do not expect the removed `A1_556_IDB_FILEINFO_ISSUER_SOURCE_MATCH` marker.
- **Protected scope:** ID-A, playback/audio, Start/Stop, status UI/buttons, admin/API, Windows, extension, website, production FileInfo, OTA internals and A1-514 first-install remain untouched. ID-B is read-only and isolated.
- **Rollback baseline:** public Stable 100.30 / versionCode 24025658. Protected MAIN/GOLD audio baseline remains 24025620.
- **No repeated release work:** do not rebuild, re-sign, re-approve or republish 100.31. Next step is only HONOR 50 runtime diagnostic and read-only analysis.

---

## 25.12.2026 — A1-556: CELIKOM 100.30 PUBLIC STABLE; HONOR 50 ID-B RUNTIME ACCEPTANCE PENDING

- **PUBLIC STABLE:** CELIKOM **100.30 / versionCode 24025658**, package `pro.celikom.yandex.nativeclonelab`, install mode `UPDATE_EXISTING`.
- **Exact APK:** 72,593,446 bytes; SHA-256 `8057637fb2dfd353dd7f165fbe3b5d5f995857bebed42796af3a70df37bfdcc4`; persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Build source commit:** `28301a0294aa3661562d6f3fddf52a1e604a5be3`. The source change adds A1-556 signed Track-field FileInfo issuer binding on top of A1-549 Child-before-Flow handling and A1-550 signed-source analysis.
- **Release chain:** source-only [51801254263](https://github.com/manufact-test/nomusic/actions/runs/51801254263) SUCCESS; signed Track-field ID-B / JVM prebuild [51801254520](https://github.com/manufact-test/nomusic/actions/runs/51801254520) SUCCESS; owner-signed build [51801254311](https://github.com/manufact-test/nomusic/actions/runs/51801254311) SUCCESS; independent exact APK verification [51806296281](https://github.com/manufact-test/nomusic/actions/runs/51806296281) SUCCESS; protected owner approval [51806904475](https://github.com/manufact-test/nomusic/actions/runs/51806904475) SUCCESS; final Floki root publication and public HTTPS checks [51810569984](https://github.com/manufact-test/nomusic/actions/runs/51810569984) SUCCESS; final maintenance no-op cleanup [51810740369](https://github.com/manufact-test/nomusic/actions/runs/51810740369) SUCCESS.
- **Approval and publication:** reviewer `manufact-test`, environment `android-stable-production`. Root imported the exact approved APK; no rebuild/re-sign after approval. Root verified its private receipt and downloaded the stable feed, immutable APK and generic Stable APK routes over HTTPS; exact SHA/size matched. Final root marker: `A1_556_10030_STABLE_PUBLICATION_COMPLETE_TIMER_ACTIVE`.
- **Floki cleanup:** `.github/deploy/floki-maintenance-request.sh` restored to safe no-op; follow-up maintenance workflow succeeded. Do not repeat publication, approval or cleanup for this exact release.
- **Public URLs:** OTA feed https://celikom.com/updates/android/a1-stable.json; generic Stable APK https://celikom.com/downloads/android/CELIKOM-Android-stable.apk; immutable APK https://celikom.com/releases/android/a1/24025658-8057637fb2dfd353dd7f165fbe3b5d5f995857bebed42796af3a70df37bfdcc4.apk.
- **HONOR 50:** installation of 100.30 and runtime acceptance are **PENDING**. Required diagnostic marker: `WINDOW_BUILD_VERSION=V24025658`. The next combined test is one continuous session of 10–15 different tracks, about 30–60 seconds per track or until natural transition, with no pause/seek/manual skip/device switch; export one TXT after the final track begins. Do not require full songs or repeated one-track diagnostics.
- **A1-556 diagnostic acceptance:** inspect `A1_556_IDB_FILEINFO_ISSUER_SOURCE_MATCH` and `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`; verify issuer ID equals the exact signed Track-owned field on the same selected Track object, exact Child/Period/prepared DataSource and selected creator/Flow proof, plus no stale cross-track ID. FileInfo issuer ID is a separate signed Track field and is not automatically the public `idb_id`.
- **Source-file note:** build commit `28301a0` changed only A1-513 ID-B witness/classifier methods within `StageBAudioEvidence.java` (separate issuer ID, exact Track-field bind, ID-B resolver input). It did not change playback/decoder/audio output. Earlier file-freeze notes are superseded for this exact release only; do not make further edits to this file or revert the released change during runtime acceptance.
- **Rollback baseline:** previous public Stable 100.29 / versionCode 24025657. This is separate from the protected MAIN/GOLD baseline 24025620.
- **Do not repeat:** no new build, re-sign, owner approval, Floki root promotion or version bump for 100.30. Next step is only device acceptance on HONOR 50.

---

## 25.12.2026 — A1-549: CELIKOM 100.29 PUBLIC STABLE; HONOR 50 OTA ACCEPTANCE PENDING

- **PUBLIC STABLE:** CELIKOM **100.29 / versionCode 24025657**, package `pro.celikom.yandex.nativeclonelab`, install mode `UPDATE_EXISTING`.
- **Exact APK:** 72,593,446 bytes; SHA-256 `37b2d0656b64703063c0f86fd5c91638f1f271384cb936ad4d6c71fa042cf1f4`; persistent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Source:** A1-549 fix commit `015cd68976155868d8d33c5d07a8467984409604`; exact APK build source commit `b08750b9fc09c3b93da5795b337fcb9ff40041cb`.
- **Release chain — ALL SUCCESS:** source-only [51783857810](https://github.com/manufact-test/nomusic/actions/runs/51783857810); owner-signed build [51783857826](https://github.com/manufact-test/nomusic/actions/runs/51783857826); independent exact APK verification [51784879538](https://github.com/manufact-test/nomusic/actions/runs/51784879538); isolated Floki CI stage [51785677482](https://github.com/manufact-test/nomusic/actions/runs/51785677482); protected owner approval [51786300520](https://github.com/manufact-test/nomusic/actions/runs/51786300520); exact no-rebuild root publication [51787259654](https://github.com/manufact-test/nomusic/actions/runs/51787259654); read-only Floki timer/receipt/spool audit [51787568622](https://github.com/manufact-test/nomusic/actions/runs/51787568622); independent public manifest + immutable/generic APK full-byte HTTPS audit [51787560218](https://github.com/manufact-test/nomusic/actions/runs/51787560218).
- Root publication logs confirm exact approved SHA, root-origin owner HTTPS receipt, trusted approval/source ancestry, public Stable feed bytes and `FLOKI_MAINTENANCE_OPERATION_OK`. The independent public audit confirms manifest version 100.29 and both APK routes return HTTP 200 with exact size/SHA.
- **Floki cleanup:** root-origin receipt for 100.29 exists with `https_verified=true`; the current 100.29 intake folder is absent; `celikom-android-a1-497.timer` is active. Historical retired spool folders 24025622–24025624 remain intentionally untouched; they are not the 100.29 pending candidate.
- **Public URLs:** [Android Stable feed](https://celikom.com/updates/android/a1-stable.json); [generic Stable APK](https://celikom.com/downloads/android/CELIKOM-Android-stable.apk); [immutable APK](https://celikom.com/releases/android/a1/24025657-37b2d0656b64703063c0f86fd5c91638f1f271384cb936ad4d6c71fa042cf1f4.apk).
- **HONOR 50:** 100.29 installation/runtime acceptance is **PENDING**. Update only through the in-app CELIKOM Update Center. After installation, collect a fresh TXT with `WINDOW_BUILD_VERSION=V24025657`. No manual APK installation, uninstall or data clearing.
- **No repeated release work:** do not rebuild, re-sign, re-approve or republish this exact candidate. Previous public Stable 100.28 / 24025656 is superseded; it remains the rollback baseline record.


---

## 25.12.2026 — A1-548: CELIKOM 100.28 PUBLIC STABLE; HONOR 50 DIAGNOSTIC ANALYZED

- **PUBLIC STABLE:** CELIKOM **100.28 / versionCode 24025656**, package `pro.celikom.yandex.nativeclonelab`, install mode `UPDATE_EXISTING`.
- APK size: **72,589,350 bytes**. SHA-256: `3d13d89fb98f3d7d6b6454ee71b0234eaa75cd5c07a898be022c60d8dc8c03c5`. Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Source commit: `af692b4608e2bc54f64c51e8eb8769c6d1061107`. A1-548 source/gate commit: `dd354c27a126df7d74907afab815ea60117034f1`.
- **Release chain — ВСЁ SUCCESS:** source/JVM [51770360033](https://github.com/manufact-test/nomusic/actions/runs/51770360033), diagnostic compile/JVM [51770594489](https://github.com/manufact-test/nomusic/actions/runs/51770594489), owner-signed build [51770647141](https://github.com/manufact-test/nomusic/actions/runs/51770647141), exact APK verification [51771623975](https://github.com/manufact-test/nomusic/actions/runs/51771623975), isolated Floki CI stage [51771753547](https://github.com/manufact-test/nomusic/actions/runs/51771753547), protected owner approval [51772397475](https://github.com/manufact-test/nomusic/actions/runs/51772397475), Floki root promotion + public HTTPS APK/feed verification [51774621049](https://github.com/manufact-test/nomusic/actions/runs/51774621049).
- Root logs confirm exact candidate SHA/size, private owner HTTPS receipt, approved source ancestry, root acceptance receipt, public generic APK and stable feed bytes. No rebuild or re-sign occurred after approval.
- **Публичные адреса:** [Android Stable feed](https://celikom.com/updates/android/a1-stable.json), [Stable APK](https://celikom.com/downloads/android/CELIKOM-Android-stable.apk), [immutable APK](https://celikom.com/releases/android/a1/24025656-3d13d89fb98f3d7d6b6454ee71b0234eaa75cd5c07a898be022c60d8dc8c03c5.apk).
- **HONOR 50:** runtime diagnostic `CELIKOM-A1-Diagnostics-1798197400680.txt` confirms `WINDOW_BUILD_VERSION=V24025656`, first launch after update, no mode switch.
- **A1-513 ID-B:** 9 selected MediaItem reads / 9 complete exact chains; 10 issuer records all Track-bound; 0 unscoped issuer; 0 conflicts. The 50 `SELECTED_MEDIAITEM_UNAVAILABLE` outcomes are repeated callbacks without a selected MediaItem, not 50 different failed tracks.
- Exact source Period ID for «Наступит ночь» is `123721342`. A later candidate `1944596` shares the MediaSession snapshot/display metadata but has no matching Period/Child/DataSource chain; keep it unjoined.
- MediaSession starts unselected/inactive and ends PLAYING at 2,885 / 101,550 ms; no mid-track resume is demonstrated. `A1_481` remains `UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN`; decoder/audio identity is not claimed.
- **Conclusion:** strict ID-B core passed for all 9 selected Periods observed in 100.28. Full decoder-source acceptance is not established. No new APK/release is required. Any source-code follow-up requires separate explicit owner permission; do not change StageBAudioEvidence.java or ID-A/audio.
- **Следующий необязательный runtime test:** hold one song for 30–60 seconds without switching, then export a fresh TXT to test repeated selected-MediaItem availability and whether candidate `1944596` ever obtains an exact Period chain.
- **Root cleanup:** root publisher EXIT cleanup starts `celikom-android-a1-497.timer`. Remote read-only audit workflow [51775188962](https://github.com/manufact-test/nomusic/actions/runs/51775188962) reports SUCCESS, but its job output was not exposed in the connected view; a separately observed `timer=active` value is not recorded here.
- 100.27 / 24025655 is superseded; its historical release record remains below. Do not repeat any 100.28 release stage.
---

---

## 25.12.2026 — A1-547: CELIKOM 100.27 PUBLIC STABLE; OTA УСТАНОВЛЕНА НА HONOR 50; ЖДЁМ TXT

- **PUBLIC STABLE:** CELIKOM **100.27 / versionCode `24025655`**, package `pro.celikom.yandex.nativeclonelab`, install mode `UPDATE_EXISTING`. APK **72 585 254 байта**, SHA-256 `09ff4eca3389496d4e90e3102fa5e0e5cf14210ddecadfe5b933c00b01c88620`; persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Публичные адреса:** [Android Stable feed](https://celikom.com/updates/android/a1-stable.json), [Stable APK](https://celikom.com/downloads/android/CELIKOM-Android-stable.apk).
- **Release chain — ВСЁ SUCCESS:** source/JVM [51751457878](https://github.com/manufact-test/nomusic/actions/runs/51751457878); owner signed build [51751457940](https://github.com/manufact-test/nomusic/actions/runs/51751457940); exact independent APK verify [51752304887](https://github.com/manufact-test/nomusic/actions/runs/51752304887); isolated Floki CI [51752401391](https://github.com/manufact-test/nomusic/actions/runs/51752401391); protected owner approval [51752501626](https://github.com/manufact-test/nomusic/actions/runs/51752501626); final Floki root publication + public HTTPS APK/feed verification [51757838058](https://github.com/manufact-test/nomusic/actions/runs/51757838058). Root published the exact already-signed APK; no rebuild/re-sign after approval.
- **HONOR 50:** владелец подтвердил успешную установку CELIKOM 100.27. Это подтверждает факт установки, но не прохождение runtime-тестов и не корректность ID-B.
- **Ожидаем диагностику:** свежий TXT с `WINDOW_BUILD_VERSION=V24025655`. Файл ещё не получен. Не просить повторную установку и не запускать новую сборку/версию.
- **Следующий этап:** только READ-ONLY разбор A1-547 после получения TXT. Проверить version/session, exact Track-bound FileInfo issuer, original source-setter tuple, Period/Child/prepared DataSource chain, pre-call/post-return Child proof, exact object identity/tokens, conflicts/evictions и строгое `Track.default == creatorKey == setterId`. Сверить ID-B на последовательных реальных треках; отделить доказанные факты от гипотез. После анализа — отчёт и единый список работ. Кодовые изменения запрещены до отдельного явного разрешения владельца.
- **A1-547:** ID-B — независимая read-only диагностика. FileInfo issuer допустим только при доказанной привязке к тому же in-memory Track object; Child post-return retry допустим только при точном историческом source-setter tuple. Missing/conflicting/stale/mismatched evidence остаётся rejected/incomplete. Запрещены time-only, MediaSession, UI/display, surrogate и adjacent-track fallback.
- **АБСОЛЮТНО НЕ ТРОГАТЬ:** ID-A (определение текущей песни, основной Track ID, song identity, выбор/подмена песни, действия и production statuses); `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`; кнопки/статусы «Загрузить версию» и «Предложить песню»; playback, Start/Stop, «Моя волна», ExoPlayer, Media3, decoder и аудиоядро; MAIN/GOLD baseline `24025620`; production FileInfo; Update Center/OTA internals; auth/account; backend/API/admin/server; Windows; extension; website/CMS; signing keys, Floki/root/release infrastructure; отдельный A1-514 first-install. Не подключать ID-B к ID-A/UI/actions/statuses/API/admin.
- **MAIN:** product source code and release selectors — only `main`. `feature/android-main-update-center-20261220` — only protected owner-approval/root-promotion requests; do not develop there or merge it back. No branches/merge for the current diagnostic task. Future edits only after explicit owner permission, from actual latest `main`, within agreed files, with full diff/test review. No blind merge/cherry-pick, force push, hard reset or version bump.
- Подробная передача: [A1-547 — 100.27 installed on HONOR 50 / wait diagnostic](CELIKOM-A1-547-10026-IDB-TRACK-BOUND-ISSUER-POST-RETURN-CHILD-PROOF-20261225.md).

---

## ИСТОРИЧЕСКАЯ ЗАПИСЬ — A1-547: кандидат 24025655 до owner approval (25.12.2026; SUPERSEDED)

На момент этой записи APK 24025655 был только проверенным приватным кандидатом, owner approval и root publication ещё ожидались. Это состояние завершилось: текущий статус указан в самой верхней записи — CELIKOM 100.27 публично опубликована и установлена на HONOR 50; сейчас ждём диагностический TXT. Не выполнять повторный approval/build/root promotion для 100.27.

Точный APK SHA, build/verify runs и A1-547 scope сохранены в актуальной верхней записи и подробном handoff. Эта запись оставлена только как историческая последовательность событий.

---

## ИСТОРИЧЕСКАЯ ЗАПИСЬ — A1-546: CELIKOM 100.26 PUBLIC STABLE; SUPERSEDED BY 100.27

- **PUBLIC STABLE:** CELIKOM 100.26 / `versionCode=24025654`, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING`. APK 72 581 158 байт; SHA-256 `1fd79bc3bee9645d9c5ca89da104b848d4a7986f4f0a2291d8e680ea73385ce7`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **SUCCESS:** source/JVM [51679810909](https://github.com/manufact-test/nomusic/actions/runs/51679810909), signed build [51679810878](https://github.com/manufact-test/nomusic/actions/runs/51679810878), exact APK verification [51680958405](https://github.com/manufact-test/nomusic/actions/runs/51680958405), owner approval [51681668065](https://github.com/manufact-test/nomusic/actions/runs/51681668065), Floki root publication + HTTPS [51682392681](https://github.com/manufact-test/nomusic/actions/runs/51682392681) — все SUCCESS.
- Root publication logs подтвердили exact SHA/size, owner marker, root consumer, private receipt, public Stable feed и APK по HTTPS. Rebuild/re-sign после owner approval не было.
- **HONOR 50 ещё не подтверждён:** ждём штатную установку 100.26 через CELIKOM → Обновления → Проверить обновления → Скачать и установить и свежий TXT с `WINDOW_BUILD_VERSION=V24025654`. Не использовать ручную установку APK, uninstall или очистку данных.
- **Текущий период:** POST-RELEASE / DEVICE ACCEPTANCE. Следующая работа — read-only разбор свежей диагностики ID-B и сравнение с A1-545 baseline. Не писать код, не коммитить, не собирать и не выпускать следующую версию до отдельного разрешения владельца.
- 100.26 включает A1-545 signed ArtistSummary reader (`audio.c.extends`, сохранён `audio.b.finally`; без surrogate/MediaSession/adjacent fallback; core ID-B gate не ослаблен) и Android support provenance (`client.platform=android`, `client.version=AppVersion.NAME` для general/song; `report.version` совпадает).
- **ID-A и остальное неприкосновенны:** ID-A/song identification/primary Track ID/substitution/actions/status/buttons; playback/ExoPlayer/Media3/decoder; MAIN/GOLD `24025620`; production FileInfo; auth/account; Update Center internals; shared API/admin/server; Windows/extension/site; Floki/signing; отдельный A1-514. ID-B — только read-only диагностика, без UI/API/admin integration.
- Актуальный handoff: [A1-546](CELIKOM-A1-546-10026-PUBLISHED-WAIT-HONOR50-IDB-DIAGNOSTIC-HANDOFF-20261225.md). Старый A1-545 100.25 approval-wait — исторический, superseded.

---

## 24.12.2026 — A1-542: 100.22 HONOR 50 TXT проанализирован; SOURCE-ONLY код ID-B обновлён, APK НЕ выпускать

- Реальная диагностика `CELIKOM-A1-Diagnostics-1798136456461.txt` содержит `WINDOW_BUILD_VERSION=V24025650` — 100.22 запущена на HONOR 50. 102 ID-B чтения, 16 выбранных кадров, 16 Factory отказов, **0 полных ID-B**. Из original Track читаются ID/title/album, но 16 Artist invalid; `u24` typed CC2$a field missing. Три title mismatch требуют manual proof, не означают гарантированное смещение.
- Единый A1-542 read-only SOURCE-ONLY пакет коммитов: `53b3103350292a7aa66f217b0d9c0d0d9fc9e468` → `67fc8a82b062fe776639ca95d0f0eac80a665f59` → `a8237fc28bdd3768e4c45daf2d4c34f3ed8e4ef0`. Только `A1530IdBSessionAudit.java`, его JVM test и ID-B участок `StageBAudioEvidence.java`. Strict concrete/inherited Factory proof, signed artist subclasses, issuer fail-closed, A1-542 additional observation of source-vs-display lag. **Никакой интеграции ID-B в ID-A/admin/UI.**
- [Source-only CI 51644119553](https://github.com/manufact-test/nomusic/actions/runs/51644119553) SUCCESS. [Private validate 51644119534](https://github.com/manufact-test/nomusic/actions/runs/51644119534) SUCCESS, **build SKIPPED**. [Pinned signed-source Android compile 51644119570](https://github.com/manufact-test/nomusic/actions/runs/51644119570) проверить по фактическому итоговому статусу — при записи был ещё в работе.
- **PUBLIC STABLE неизменён: CELIKOM 100.22 / 24025650**, approved SHA `6b9e838be65dd88ae11a14beefc7da52b6da4e1466ab2026c29bde444866bb69`. Нового APK, сборки, продвижения, одобрения, Floki/OTA нет. Код не считать подтверждённым на телефоне. Следующий этап **только по отдельному разрешению владельца на выпуск**, предварительно показать результаты.
- Жёсткие запреты: ID-A, определение/подмена, UI-кнопки/статусы, аудиоядро, MAIN/GOLD, FileInfo production, Windows, сайт/сервер/API/админка, Floki, OTA и A1-514 не трогать. Подробный документ: [A1-542 SOURCE-ONLY HANDOFF](CELIKOM-A1-542-10022-HONOR50-IDB-FORENSIC-SOURCE-ONLY-READY-WAIT-OWNER-20261224.md).

---

## 24.12.2026 — A1-541: ВЛАДЕЛЕЦ ПОДТВЕРДИЛ ПОЛУЧЕНИЕ OTA 100.22 НА HONOR 50; ЖДАТЬ TXT

**НОВЫЙ СТАТУС, БЕЗ ИНТЕРПРЕТАЦИЙ:** владелец написал «Да, вижу новая версия пришла. Всё хорошо». Это **доказывает только, что обновление CELIKOM 100.22 предложено устройству HONOR 50**. Владелец **НЕ подтвердил установку** 100.22, запуск приложения после установки, корректность ID-B или диагностический результат. Предыдущий серверный root release и cleanup SUCCESS; повторно выполнять релиз нельзя.

- **PUBLIC STABLE**: 100.22 / `24025650`, UPDATE_EXISTING, APK SHA256 `6b9e838be65dd88ae11a14beefc7da52b6da4e1466ab2026c29bde444866bb69`, `72581158` байт. Signed source `97a6efff60b81271378f0eee1fd159234e929757`.
- **Подтверждённая цепочка:** source 51627954557, build 51627954516, independent verify 51629254796, isolated Floki CI 51629394836, owner approval **51636621556**, root HTTPS publication **51638735198**, safe-no-op cleanup **51639361837**, все SUCCESS. Owner нажал Approve ранее; **повторное одобрение не требуется**.
- **Текущая задача следующего чата:** ознакомиться с документами, затем **ждать свежий TXT диагностики HONOR 50 от владельца**. Пока TXT не получен, **НЕ ПИШИ КОД, НЕ КОММИТЬ НИЧЕГО, НЕ СОБИРАЙ APK, НЕ НАЧИНАЙ РЕЛИЗ И НЕ МЕНЯЙ SERVER/ADMIN/UI**. По получении TXT — READ-ONLY анализ, сравнительный отчёт с 100.21 и единый пул крупных исправлений. Любые изменения исходников или новый выпуск **только после отдельного явного разрешения владельца**.
- **Абсолютные запреты:** ID-A (определение песни, подмена, `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`, статусы/кнопки «Загрузить версию» и «Предложить песню»); playback, audio ExoPlayer/Media3/decoder, MAIN/GOLD 24025620; production FileInfo, Update Center/OTA, Floki, Windows, сайт/админка/API и отдельный проект A1-514 первого запуска. **ID-B разрешён исключительно для независимой read-only диагностики, не для production ID-A, кнопок, статусов, UI или admin до ручной проверки владельцем.**
- Новый обязательный подробный handoff: [A1-541 — 100.22 OTA VISIBLE / WAIT DIAGNOSTIC](CELIKOM-A1-541-10022-OTA-OFFER-VISIBLE-HONOR50-DIAGNOSTIC-WAIT-20261224.md). Исторические записи ниже следует читать в контексте этого более нового подтверждения.

---

## 24.12.2026 — A1-540: CELIKOM 100.22 / 24025650 ПУБЛИЧНО ВЫПУЩЕНА; ЖДАТЬ HONOR 50 TXT

- **PUBLIC STABLE: 100.22 / 24025650.** Точная подписанная UPDATE_EXISTING APK SHA256 `6b9e838be65dd88ae11a14beefc7da52b6da4e1466ab2026c29bde444866bb69`, размер **72 581 158 байт**, owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Source build commit `97a6efff60b81271378f0eee1fd159234e929757`.
- **Проверенные SUCCESS:** source 51627954557, signed build 51627954516, independent exact APK verify 51629254796, isolated Floki CI 51629394836, защищённое личное owner approval **51636621556 attempt 1**, [Floki root publication + HTTPS verified + timer active 51638735198](https://github.com/manufact-test/nomusic/actions/runs/51638735198), [safe no-op cleanup 51639361837](https://github.com/manufact-test/nomusic/actions/runs/51639361837).
- Floki root проверил exact APK, root-only private receipt, 401/200 HTTPS, реальное GitHub deployment approval `manufact-test`/`android-stable-production`, immutable + generic APK, `a1-stable.json` exact SHA и active timer. Cleanup скрипт `main:.github/deploy/floki-maintenance-request.sh` safe no-op `A1_540_10022_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`. **Никаких pending root операций.**
- **Сейчас ждём OTA-приёмку владельцем на HONOR 50:** CELIKOM → Обновления → Проверить обновления → Скачать и установить. После установки прослушать несколько разных песен в «Моей волне» и прислать свежий TXT (требуется `WINDOW_BUILD_VERSION=V24025650`). Ни device install, ни `idb_complete=YES`, ни верность ID-B ещё не проверены на телефоне. Никаких новых сборок без отдельной задачи.
- **НЕ ТРОГАТЬ:** ID-A (определение, подмена, статусы, кнопки), audio/Exo/Media3/decoder, MAIN/GOLD 24025620, FileInfo signer, backend/admin, Floki, OTA, Windows, first-install A1-514. ID-B только read-only диагностика. Текущий handoff: [A1-540 PUBLISHED / WAIT HONOR 50](CELIKOM-A1-540-10022-PUBLISHED-OTA-READY-IDB-HONOR50-HANDOFF-20261224.md); предыдущий A1-540 owner approved / pending root doc исторический и более не отражает текущий статус.

---

## 24.12.2026 — A1-537: ЕДИНЫЙ ID-B SOURCE-ONLY FIX ГОТОВ; ЖДАТЬ РЕШЕНИЯ ВЛАДЕЛЬЦА ПЕРЕД OTA

- **PUBLIC STABLE НЕ МЕНЯЛСЯ: CELIKOM 100.21 / versionCode `24025649`.** Нет нового APK, релиза, owner approval, Floki или OTA. **Не публиковать, не начинать выпуск без отдельной команды владельца.**
- A1-537 source-only коммит `4ef94e9e872ef67ad949bccb64afaf3a8d6c4e6e` (`main`): единым пакетом подписанная независимая Source-locked Factory ветвь, original Track/Artist/Album metadata (из подписанного original DEX), строгая сверка `Track.default == creatorKey == setterId` против соседних треков, расширение A1-530 bounded export, позитивные и отрицательные JVM тесты.
- **ВСЕ ПРОВЕРКИ SUCCESS:** [source/JVM + защита ID-A/audio 51626681710](https://github.com/manufact-test/nomusic/actions/runs/51626681710); [независимая signed XAPK Android module compile и JVM 51626681658](https://github.com/manufact-test/nomusic/actions/runs/51626681658); [private builder 51626681622](https://github.com/manufact-test/nomusic/actions/runs/51626681622): validation SUCCESS, `build-and-deliver=SKIPPED` (APK не создавался).
- **Результат только в исходниках:** корректное `idb_complete=YES`, отсутствие ID-B смещения и значения полей подписанного Track/Album на HONOR 50 **не подтверждены устройством**. Следующий шаг — после отдельного решения владельца один защищённый диагностический OTA-релиз, затем реальный TXT и ручная проверка ссылок на Yandex Track ID.
- **Жёсткие запреты:** не трогать ID-A (определение, подмена, статусы, кнопки, publisher), audio/Exo/Media3/decoder, MAIN/GOLD 24025620, FileInfo production, updater/signing/Floki, Windows, backend/admin, first-install A1-514. Новые ID-B только read-only, не admin/UI. Branch `feature/android-main-update-center-20261220` — только для owner-approved promotion. Не менять её при разработке.
- **Обязательный актуальный документ:** [A1-537 source-locked Factory / signed original metadata](CELIKOM-A1-537-10021-SOURCE-LOCKED-IDB-FACTORY-TRACK-ARTIST-ALBUM-READONLY-SOURCE-ONLY-20261224.md). Исторический A1-536 описывает предыдущий опубликованный OTA.

---

## 24.12.2026 — A1-536: CELIKOM 100.21 ПУБЛИЧНО ВЫПУЩЕНА, ЖДАТЬ HONOR 50 TXT

- **Текущий PUBLIC STABLE: 100.21 / `24025649`, UPDATE_EXISTING.** APK `72 577 062` байта; SHA-256 `51bedfc3f5d834bd7b6c35b1d2836416181ab098064aa22dcfb21fe93b993df9`. Signed source `5e72db9e84da9214b0467e27dcb612647515bf95`; ID-B A1-535 — только расширенная read-only диагностика, не подтверждённое исправление.
- **ВСЕ SUCCESS:** source/JVM 51619100203, owner signed build 51619100171, independent verify 51620059206, isolated Floki CI 51620194841, owner approval **51620343698 attempt 1**, root publication + HTTPS + timer 51622325139, mandatory no-op cleanup **51623100522**. Floki maintenance script возвращён в safe no-op, pending действий нет.
- **HONOR 50 100.21 ещё НЕ протестирована.** Следующая задача — **ждать свежий TXT владельца с `WINDOW_BUILD_VERSION=V24025649`**. Разобрать все `A1_530_IDB_AUDIT_SECTION`, `a1535_*`, Factory, selected/parent `Of6.gg6`, issuer/source/Period/Child/DataSource, prefetch и 100% подтверждения только вручную. Не собирать и не публиковать новые APK без отдельной команды.
- **ID-A, аудио MAIN/GOLD, подмена, кнопки/статусы, админка/API/Floki/OTA/Windows/A1-514 НЕ ТРОГАТЬ.** ID-B исключительно диагностика; никакой интеграции или предположений по соседним трекам. Точный актуальный handoff: [A1-536 100.21 PUBLISHED / WAIT HONOR 50](CELIKOM-A1-536-10021-PUBLISHED-OTA-READY-READONLY-IDB-DIAGNOSTIC-HANDOFF-20261224.md). Исторические A1-534/A1-533 superseded.

---

## 24.12.2026 — A1-534: ПЕРЕДАЧА СЛЕДУЮЩЕМУ ЧАТУ. CELIKOM 100.20 опубликована; ЖДАТЬ НОВЫЙ TXT, НИЧЕГО НЕ МЕНЯТЬ

- **Текущий PUBLIC STABLE: 100.20 / `24025648`**, SHA `0d6939f0271e2c6fc554fc0b89bf23ee6b06985505142517ff9f07741bc4397a`. Build/independent verify/isolated Floki CI/owner approval/root HTTPS/no-op cleanup **ВСЕ SUCCESS**. На HONOR 50 **установка 100.20 и runtime ID-B НЕ подтверждены**, нового TXT ещё нет.
- **Владелец попросил ТОЛЬКО сохранить полную передачу и ждать диагностику.** Следующему чату прочитать `A1-534` → `A1-533` → `A1-532` → исходное ТЗ `A1-508` → standard release procedure. Затем ответить кратко о готовности и **ЖДАТЬ владелеческий TXT** без сборок, правок, публикаций, новых approvals или самостоятельных экспериментов.
- **ID-A НЕ ТРОГАТЬ**: вся логика текущей песни, статусов/версий, кнопок и аудио; **ID-B только read-only**, без интеграции в admin/API/внутренние зелёные статусы до полной проверки владельцем и отдельного решения. Нельзя подставлять соседний трек, metadata по времени, ID-A или короткий ID. Не затрагивать Windows, сервер Floki, первую установку A1-514.
- **Единственный актуальный handoff:** [A1-534: WAIT HONOR 50 100.20 ID-B diagnostic](CELIKOM-A1-534-WAIT-HONOR50-10020-IDB-DIAGNOSTIC-NO-CHANGES-20261224.md). A1-533 — завершённый релиз и история; A1-532 — исходники/DEX; старые 100.19 задания исторические.

---

## 24.12.2026 — A1-533: CELIKOM 100.20 PUBLISHED, root HTTPS verified, HONOR 50 OTA pending

- **PUBLIC STABLE — CELIKOM 100.20 / versionCode `24025648`**, source `7a07ff29a4f646ad91e5cc80e116b76e0e2830f3`; owner-signed `UPDATE_EXISTING` APK **72 577 062 байта**; SHA-256 `0d6939f0271e2c6fc554fc0b89bf23ee6b06985505142517ff9f07741bc4397a`. Предыдущая 100.19/24025647 теперь НЕ последняя.
- Signed build [51599967968](https://github.com/manufact-test/nomusic/actions/runs/51599967968) SUCCESS; exact independent verification [51601486835](https://github.com/manufact-test/nomusic/actions/runs/51601486835) SUCCESS; isolated CI stage [51601682758](https://github.com/manufact-test/nomusic/actions/runs/51601682758) **SUCCESS при attempt 2**; owner protected approval [51605178076](https://github.com/manufact-test/nomusic/actions/runs/51605178076) **SUCCESS при attempt 2**; root import/publication/HTTPS/timer [51612772636](https://github.com/manufact-test/nomusic/actions/runs/51612772636) SUCCESS; mandatory maintenance no-op cleanup [51613533692](https://github.com/manufact-test/nomusic/actions/runs/51613533692) SUCCESS.
- **Root release markers:** `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_533_10020_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_533_10020_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Cleanup: `A1_533_10020_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`.
- **Изменения:** только read-only ID-B: signed original Factory branches, selected `Of6.case → gg6` title/artist/album, fail-closed exact current Source join. **Не трогать ID-A, определение/подмену песни, аудио, кнопки/статусы, админку и Windows.** Ни зелёных отметок, ни admin ID-B production интеграции ещё нет.
- **Текущий следующий шаг — HONOR 50 OTA:** владелец открывает CELIKOM → Обновления → Проверить обновления → Скачать и установить. **НЕ удалять приложение, не очищать данные, не устанавливать APK вручную.** После OTA получить свежую диагностику с `WINDOW_BUILD_VERSION=V24025648` и проверить A1-530/532 read-only ID-B конкретно по **текущему звучащему** треку, включая быстрые переключения и «Мою волну». ID-B runtime точность **НЕ подтверждена** одним лишь успешным CI; не обещать 100% и не менять ID-A.
- Новый полный [A1-533 release handoff](CELIKOM-A1-533-10020-PUBLISHED-OTA-READY-IDB-SIGNED-BRANCH-HANDOFF-20261224.md) — читать **первым**, затем A1-532, A1-531 и стандартную процедуру.

---

## 24.12.2026 — A1-532: ID-B исправлен в исходниках, **СТОП ПЕРЕД ВЫПУСКОМ**

- **Владелец разрешил только source-only исправления и тесты.** `main` commit `c35642036a45039c5a2e22d4e240cc9402d9023f`: в ID-B исправлена проверка отдельной signed Factory-ветви `u24→t24→Retry$b` против `Or2$a→Retry$b→Kf4$a`; чтение метаданных с выбранного `Of6.case→gg6`, а не MediaSession.
- Source-only Android/JVM + Golden [51598552543](https://github.com/manufact-test/nomusic/actions/runs/51598552543) SUCCESS. Owner-private [51598552517](https://github.com/manufact-test/nomusic/actions/runs/51598552517) `build-and-deliver=SKIPPED`. Extended CI [51598552530](https://github.com/manufact-test/nomusic/actions/runs/51598552530) — статус проверить. **НЕТ собранного APK и новой версии.**
- **PUBLIC STABLE неизменно 100.19 / `24025647`**, HONOR 50 установлен, новый TXT анализирован, но **ID-B runtime ещё НЕ подтверждён**. Жёстко не трогать ID-A, основные кнопки/статусы, аудио, админку/API/Windows, OTA и first-install. **Никакого выпуска до отдельного решения владельца.**
- Новый [A1-532 полный source-only handoff](CELIKOM-A1-532-SIGNED-FACTORY-OF6-IDB-SOURCE-ONLY-READY-STOP-BEFORE-RELEASE-20261224.md) — читать **первым**, затем A1-531 и A1-508.

---

## 24.12.2026 — A1-531: CELIKOM 100.19 PUBLISHED / OTA HONOR 50 pending

- **PUBLIC STABLE 100.19 / `24025647`**, signed SHA `8f83606519539217abadbb3fb914bb3f55bf6098f7ca706fe1d607ecf12fa371`, size 72 577 062 bytes, `UPDATE_EXISTING`.
- Release SUCCESS: source `51587129071`, build `51587128977`, exact verify `51588158656`, isolated CI `51588281383`, owner approval `51588443642`, root HTTPS + timer `51593155517`, safe no-op cleanup `51593803428`. Public manifest pins 100.19. **HONOR 50 ещё НЕ подтвердил установку или runtime ID-B.**
- Новый [A1-531 полный handoff](CELIKOM-A1-531-10019-PUBLISHED-OTA-READY-IDB-COMPREHENSIVE-DIAGNOSTIC-HANDOFF-20261224.md) — читать **первым**, потом A1-508, A1-530 и процедуру. Следующий шаг: владелец устанавливает через встроенные «Обновления», слушает «Мою волну» и присылает свежий 100.19 TXT. До его анализа **ни новых APK, ни изменений ID-A, кнопок, аудио, админки, API**.
- Старые A1-529 и ниже — исторические состояния предыдущих версий, не текущие инструкции.

---

## 24.12.2026 — A1-529: CELIKOM 100.18 УСТАНОВЛЕНА СО СЛОВ ВЛАДЕЛЬЦА; ЖДЁМ НОВЫЙ ID-B TXT, БЕЗ ИЗМЕНЕНИЙ

- **Владелец прямо подтвердил: CELIKOM 100.18 установлена на HONOR 50.** Это подтверждение пользователя, **ещё не подтверждение диагностикой**: новый TXT с `WINDOW_BUILD_VERSION=V24025646` / `version_code=24025646` пока НЕ получен. Не выдавать техпроверку ID-B за выполненную.
- **PUBLIC STABLE** 100.18 / Android `24025646`; подписанная сборка [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859) SUCCESS, exact verified [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157) SUCCESS, Floki CI [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362) SUCCESS, owner protected [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874) SUCCESS, root HTTPS/publication [51576155501](https://github.com/manufact-test/nomusic/actions/runs/51576155501) SUCCESS, обязательная no-op очистка [51576828664](https://github.com/manufact-test/nomusic/actions/runs/51576828664) SUCCESS. APK SHA `08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`; root payload удалён.
- **Что делать следующему чату сразу:** открыть актуальный `main`; прочитать этот новый [A1-529 handoff](CELIKOM-A1-529-10018-HONOR50-INSTALLED-WAIT-IDB-DIAGNOSTIC-STRICT-HANDOFF-20261224.md), исходное точное ТЗ [A1-508](CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md), [A1-528](CELIKOM-A1-528-10018-PUBLISHED-OTA-AND-IDB-FACTORY-PROBE-HONOR50-HANDOFF-20261224.md), [A1-497 release procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md), ledger. **Затем ждать, пока владелец пришлёт новый диагностический TXT**. Не запускать новую сборку/исправление/публикацию, не менять код или админку до анализа TXT и отдельного решения пользователя.
- **Жёсткое разделение:** ID-A — вся действующая система: определение песни, наличие версии, общие «найдено/не найдено», статусы, показ/доступность/открытие/закрытие двух кнопок. **Вообще не менять.** ID-B — *дополнительный* точный публичный Yandex Track ID **только** для внутреннего зелёного состояния «уже предложена» внутри «Предложить песню», «уже загружена» внутри «Загрузить версию» и в будущем для административной идентификации. **Сейчас ID-B только read-only диагностика.** Не менять API/admin, не включать ID-B в кнопки до полной телефонной проверки и отдельной команды.
- **Задача после TXT:** проверить фактическую версию, `A1_525_IDB_FACTORY_FIELD_PROBE.reason` (полный суффикс), `A1_513_IDB_CHILD_BIRTH`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`; выяснить конкретную причину старого `ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY`. Доказать, что публичный ID и title/artist/album принадлежат **одному** выбранному текущему `Period→Source→Child→MediaItem`, без соседнего трека/prefetch/временной эвристики. Прежняя 100.17: 20 Child births, 18 selected-source proofs, 0 exact ID-B. Никаких заявлений о готовности до нового runtime-доказательства.
- **Неприкосновенно:** ID-A и все его проверки; `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`; Audio MAIN/GOLD 24025620, подмена/плеер/decoder/My Wave/Stop/Start, FileInfo strict network, backend/API/admin, Windows, текущий UI/Update Center, A1-514 first-install.
- **Публикация последующих версий:** source и release selectors только `main`; подписывает **автоматический owner CI** тем же постоянным ключом; у владельца **одно** действие — `Review deployments → Approve and deploy` в protected `android-stable-production`. Никаких `Run workflow`, ручной подписи/пересылки APK/SSH. Full exact verify → isolated Floki CI → protected approval request **только** в `feature/android-main-update-center-20261220` → после апрува root Floki exact SHA/HTTPS → обязательный no-op cleanup. Ничего из этого не запускать, пока владелец не согласовал следующий выпуск.

---

## 24.12.2026 — A1-528 CELIKOM 100.18 / 24025646 ОПУБЛИКОВАНА, ЖДЁМ OTA HONOR 50 И ID-B TXT

- **PUBLIC STABLE — CELIKOM 100.18 / versionCode 24025646**. Все защищённые этапы успешны: source-only [51571607930](https://github.com/manufact-test/nomusic/actions/runs/51571607930), final owner signed APK [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859), exact APK verification [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157), isolated Floki CI [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362), protected owner approval [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874), root publication+HTTPS [51576155501](https://github.com/manufact-test/nomusic/actions/runs/51576155501), обязательная очистка [51576828664](https://github.com/manufact-test/nomusic/actions/runs/51576828664) — **все SUCCESS**.
- **Точный source:** `34eb4008fff9ac29374d060dc1309e03f660e3b7`; `UPDATE_EXISTING`; APK `CELIKOM-A1-497-24025646-UPDATE-CENTER-OWNER-CANDIDATE.apk`; SHA-256 `08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`; size **72 568 870 bytes**; package `pro.celikom.yandex.nativeclonelab`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Protected approved marker в `main:.github/release/android-a1-customer-stable.json` version_code 24025646, source_run 51571808859, approval_run 51573464874, точный SHA и owner_accepted true. Request `ca24e8ac0ac802c6fbe9f91d11c28a95d0370ca1`.
- Root-публикация commit `3d065aeaaa15c6e1cc762dc5a85fb88ccc4a9203` действительно импортировала private GitHub artifacts, проверила root private HTTPS receipt, настоящий GitHub owner reviewer и публичный feed+два APK по точному SHA и размеру; markers `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_527_10018_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_527_10018_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Root timer **active**.
- Cleanup commit `a9533e86f1887d23fe0cc95fa6c5b8628b218a49`; [51576828664](https://github.com/manufact-test/nomusic/actions/runs/51576828664) SUCCESS, markers `A1_527_10018_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`, `FLOKI_MAINTENANCE_OPERATION_OK`. В `.github/deploy/floki-maintenance-request.sh` только safe no-op; root payload **не оставлен**.
- Public URLs: `https://celikom.com/updates/android/a1-stable.json`, `https://celikom.com/releases/android/a1/24025646-08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b.apk`, `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. Floki root подтвердил HTTPS SHA+size, web search page необязателен.
- **HONOR 50:** последняя доказанная по присланному TXT версия — **100.17 / 24025645**. **100.18 пока НЕ подтверждена на телефоне.** Владелец обновляет штатно через CELIKOM → Обновления → Проверить обновления → Скачать и установить; не ставить APK вручную, не удалять приложение и не очищать данные.
- **Цель runtime 100.18 — A1-525 ID-B Factory read-only diagnosis.** Предыдущая 100.17 зарегистрировала 20 Child births и 18 same-selected источников, но 0 full ID-B; блокер `ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY`. Новый `A1_525_IDB_FACTORY_FIELD_PROBE.reason` экспортирует конкретную не обрезанную категорию, не меняя fail-closed gate. После OTA запустить 10–15 треков «Моя волна», часть 15–20 сек., скачать **полный диагностический TXT**, сверить Device 24025646 и exact Source/Child/Period/selected MediaItem, ID/title/artist/album без соседнего prefetch.
- **Жёстко не трогать:** ID-A, `publisherTrackIdForState/publisherForAction/windowVersionStatus/canSuggestWindow/canUploadWindow`, открытие/доступность главных CTA и общих статусов, audio MAIN/GOLD 24025620, FileInfo strict, Windows, backend/API/admin, A1-514 first-install. Не интегрировать ID-B в админку до полного подтверждения на телефоне и отдельной команды владельца.
- Полный handoff: [A1-528](CELIKOM-A1-528-10018-PUBLISHED-OTA-AND-IDB-FACTORY-PROBE-HONOR50-HANDOFF-20261224.md). Исторический A1-526 approval waiting завершён.

---

## 24.12.2026 — A1-526 / CELIKOM 100.18 (24025646) — EXACT OWNER APPROVAL REQUEST, NOT PUBLIC

- **PUBLIC STABLE остаётся 100.17 / 24025645**; владелец подтвердил её установку на HONOR 50 по свежему `CELIKOM-A1-Diagnostics-1798109484051.txt` с `WINDOW_BUILD_VERSION=V24025645`. Не объявлять 100.18 установленной или опубликованной до настоящего owner approval + root HTTPS + OTA TXT.
- **Только приватный подписанный кандидат 100.18**: итоговая сборка [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859), attempt 1, оба job **SUCCESS**, source commit `34eb4008fff9ac29374d060dc1309e03f660e3b7`, versionCode `24025646`, APK SHA-256 `08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`, package `pro.celikom.yandex.nativeclonelab`, signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`.
- Build artifact ID `17761234298`, name `celikom-a1-497-24025646-update-center-owner-test-private`, ZIP size `52691714`, ZIP digest `2afc9d7d4091510435b2dc67f9550339707942aad3de8d47d7eb9cdbb67c7a68`; standalone APK size must be read from exact provenance/verified manifest, **не подставлять ZIP size**.
- Exact independent APK verification [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157) **SUCCESS**, verify artifact ID `17762439103`, name `celikom-a1-497-24025646-exact-unpublished-ota-metadata`, ZIP size `464`, digest `147a79bd3f130d8ceae4551647a9343a8a825d0004787a59161d843f18f43c82`. Isolated Floki CI [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362) **SUCCESS**, marker `A1_497_PRIVATE_SPOOL_READY 24025646 08009250...`, **это НЕ root receipt, НЕ публикация**.
- Protected request branch **только** `feature/android-main-update-center-20261220`, exact request commit `ca24e8ac0ac802c6fbe9f91d11c28a95d0370ca1`, owner run [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874). Preflight/owner review должны быть проверены в GitHub; после `verify-owner-request SUCCESS` owner environment `android-stable-production` ожидает нажатия владельца **Review deployments → Approve and deploy**. Не считать одобрение полученным до `record` job SUCCESS и нового marker в `main`.
- A1-525 добавил ТОЛЬКО read-only диагностику связи оригинальной Child Factory и Nested Factory. В 100.17 Source-parent заработал, но `idb_complete=NO`, следующий reject `ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY`. В 100.18 новый лог `A1_525_IDB_FACTORY_FIELD_PROBE` выводит **не обрезанный** suffix причины (тип pinned owner, CC2$a, classloader, unique interface-typed field, reference equality). Запреты прежние: ID-A, `publisherTrackIdForState/publisherForAction/windowVersionStatus/canSuggestWindow/canUploadWindow`, кнопки/статусы, аудио MAIN/GOLD 24025620, FileInfo strict join, Windows, server/admin/API, A1-514 first-install.
- **Исключить** предыдущий signed build [51571202721](https://github.com/manufact-test/nomusic/actions/runs/51571202721) source `3f2b4383b2a2988e4d9ad6ccf6d005c188037462` — содержит усечённый diagnostics reason; только final source `34eb4008`/run `51571808859` разрешён для release.
- После owner approval: проверять protected `51573464874` SUCCESS + exact marker, затем Floki root one-time payload как в A1-497 standard, root/HTTPS/timer verified, затем **обязательный** no-op cleanup и документация. Затем HONOR 50 только штатное OTA, 10–15 «Моя волна», полный TXT, анализ `A1_525_IDB_FACTORY_FIELD_PROBE` и exact ID/title/artist/album, без админки до отдельной команды.
- Полный handoff: [A1-526](CELIKOM-A1-526-10018-EXACT-PRIVATE-OWNER-APPROVAL-HANDOFF-20261224.md).

---

## 24.12.2026 — A1-525: окончательный source fix / подписываемый кандидат 100.18

- Предыдущий **непубликовавшийся** build-source commit `3f2b4383b2a2988e4d9ad6ccf6d005c188037462` **исключён из продвижения**: инспекция показала, что `safeDiagnosticToken()` ограничивает статус 64 символами и обрезает конкретную причину отказа. Нельзя использовать APK/артефакт этого source commit в owner-stage, approval или root.
- После точечной read-only поправки `ExitCallsiteWitness` commit `dd566802f89d57211887f5ba51f015c84636ce4d` и JVM/Python regression commit `91e1181bb1da67739671adf2787eca6d140ebae8` `A1_525_IDB_FACTORY_FIELD_PROBE.reason` экспортирует **только полный суффикс ошибки**, менее 64 символов; код проверки и исходные factory refs НЕ меняются.
- Исправленный source-only [51571607930](https://github.com/manufact-test/nomusic/actions/runs/51571607930) **SUCCESS**. Owner validation [51571607763](https://github.com/manufact-test/nomusic/actions/runs/51571607763) **SUCCESS** (без APK). Только итоговый исходник после поправки может стать подписанным кандидатом.
- Публичная CELIKOM 100.17 / 24025645 без изменений; 100.18 — приватный `UPDATE_EXISTING` диагностический кандидат. Не интегрировать ID-B в админку; ID-A, общие CTA/статусы, FileInfo/audio, Windows и A1-514 не трогать.

---

## 24.12.2026 — A1-525 CELIKOM 100.18 / 24025646: ID-B FACTORY-REFERENCE DIAGNOSTIC, PRIVATE SIGNED CANDIDATE

- **Владелец разрешил** следующий read-only ID-B диагностический выпуск `100.18 / 24025646` для HONOR 50 поверх установленной `100.17 / 24025645`. Разработка строго в `main`, защитный owner-appproval отдельно; **публичная Stable пока 100.17**.
- Свежий телефонный TXT `CELIKOM-A1-Diagnostics-1798109484051.txt` подтвердил `WINDOW_BUILD_VERSION=V24025645`; прежняя ошибка Source-parent устранена (`CHILD_BIRTH_STORED_DISTINCT_SOURCE_PARENT_EXACT_CONTEXT`), но `IDB complete=0`. Новая граница: `ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY` в конкретном read-only ID-B классификаторе. Не считать candidate ID значением выбранной песни без полной цепочки.
- Новый A1-525 не ослабляет прежний `uniquelyReferencesOriginalChildFactory`: отдельно диагностирует pinned nested owner-class, CC2$a contract, class loader, число interface-typed полей, null и точное сравнение ссылки `==`. `A1_525_IDB_FACTORY_FIELD_PROBE` записывает только категории отказа и безопасные object tokens; **не меняет ID-A, присутствие/доступность кнопок/общие статусы, FileInfo strict join, audio MAIN/GOLD 24025620, подмену, Windows, backend, админку, OTA или A1-514 first-install**.
- Source-only commit `d96d366492508bf6264cf0e2ac302cf08b7fcfa2` и golden test-allowlist audit commit `6b4c03042fbe852611bdc6484438ffcb9be283e9`; source-only [51570959978](https://github.com/manufact-test/nomusic/actions/runs/51570959978) SUCCESS; owner prebuild validation [51570960049](https://github.com/manufact-test/nomusic/actions/runs/51570960049) SUCCESS. Отдельная extended source/JVM контрольная серия [51570959977](https://github.com/manufact-test/nomusic/actions/runs/51570959977) запущена.
- **Следующий этап:** ровно один подписанный owner APK `UPDATE_EXISTING` с постоянной подписью. Подписанная CI-сборка сама по себе **НЕ** публикуется. После сборки — независимая проверка APK, изолированный Floki CI stage и GitHub protected owner approval. Floki root/Stable только после ручного `Review deployments → Approve and deploy`.
- **После OTA** владелец экспортирует новый полный TXT, проверяем впервые точную причину rejection фабрики и следующий exact ID-B join. Никакой админки до полного доказательства и отдельной команды.

---

## 24.12.2026 — A1-524: CELIKOM 100.17 / 24025645 ОПУБЛИКОВАНА, OTA HONOR 50 ОЖИДАЕТ ПРИЁМКИ

- **PUBLIC STABLE: CELIKOM 100.17 / Android `24025645`**, root-публикация подтверждена. Владелец одобрил protected [51565508116](https://github.com/manufact-test/nomusic/actions/runs/51565508116), **SUCCESS**; protected marker в `main` ровно на SHA `3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757` и build run `51564008766`.
- **Подписанная версия:** единственная owner build [51564008766](https://github.com/manufact-test/nomusic/actions/runs/51564008766), attempt 1 SUCCESS, source `0174120ed05789b7b001c01fbe876bf2b1829295`, APK SHA-256 `3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757`, размер **72 568 870 bytes**; прежний signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING`. Source-only [51564008558](https://github.com/manufact-test/nomusic/actions/runs/51564008558), exact verify [51565283617](https://github.com/manufact-test/nomusic/actions/runs/51565283617), Floki CI [51565399291](https://github.com/manufact-test/nomusic/actions/runs/51565399291) — все SUCCESS.
- **Floki root:** [51567853752](https://github.com/manufact-test/nomusic/actions/runs/51567853752) **SUCCESS**, commit `3ddd4a29e78ccd0c00f84f69f58fa3c9711087d8`, подтвердил `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_523_10017_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_523_10017_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Root timer active.
- **Безопасная очистка:** commit `1d5e972334acb5a283308d38b85acad8b868bd6a`, [51568545184](https://github.com/manufact-test/nomusic/actions/runs/51568545184) **SUCCESS**, marker `A1_523_10017_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`, `FLOKI_MAINTENANCE_OPERATION_OK`. Временного root payload больше нет.
- HTTPS: manifest `https://celikom.com/updates/android/a1-stable.json`; immutable `https://celikom.com/releases/android/a1/24025645-3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757.apk`; generic `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. Точный SHA/размер manifest и обоих APK сверены root по HTTPS.
- **HONOR 50:** последняя подтверждённая телефоном версия — **100.16 / 24025644**. Пользователь обновляет только через CELIKOM → Обновления → Проверить обновления → Скачать и установить. **100.17 установлена НЕ подтверждено** до свежего TXT.
- **A1-522 ID-B ещё НЕ доказана в runtime.** После OTA: запустить «Мою волну» с 10–15 разными песнями, часть держать 15–20 сек.; выгрузить полный TXT. Проверить device `24025645`, `A1_513_IDB_CHILD_CALL_PROOF`, `A1_513_IDB_CHILD_BIRTH`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, точные issuer/producer и публичные ID+title+artist+album текущего selected Period/MediaItem; исключить соседний prefetch. **Никакой админки до полного доказательства и отдельной команды.**
- **Не трогать:** ID-A, `publisherTrackIdForState/publisherForAction/windowVersionStatus/canSuggestWindow/canUploadWindow`, общие статусы и доступность кнопок, audio/GOLD 24025620, FileInfo strict join, Windows, backend/API/admin, A1-514 first-install.
- Основной полный release handoff: [A1-524](CELIKOM-A1-524-10017-PUBLISHED-OTA-AND-IDB-HONOR50-HANDOFF-20261224.md). Исторический A1-523 `OWNER-APPROVAL-WAITING` уже закрыт публикацией и очисткой.

---

## 24.12.2026 — A1-523: CELIKOM 100.17 / 24025645, ТОЧНЫЙ OWNER APPROVAL WAITING

- **Владелец отдельно разрешил сборку и выпуск** A1-522 read-only ID-B Source-parent fix. Работа только в `main`; protected branch используется исключительно для approval.
- Source-only 100.17 [51564008558](https://github.com/manufact-test/nomusic/actions/runs/51564008558) SUCCESS. Подписанная ровно одна owner-сборка [51564008766](https://github.com/manufact-test/nomusic/actions/runs/51564008766) SUCCESS attempt 1; **source SHA `0174120ed05789b7b001c01fbe876bf2b1829295`**, versionCode **24025645**, APK SHA-256 `3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757`, размер **72 568 870 bytes**. `UPDATE_EXISTING`, persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Build artifact ID `17759521129`, ZIP digest `0f563eadca5752213601e95550966fcfbd49c3c15de6f340d77d5f4752a11cae`, 52690347 bytes. Exact owner-stage verify [51565283617](https://github.com/manufact-test/nomusic/actions/runs/51565283617) SUCCESS; verify artifact ID `17759329101`, ZIP digest `a1384060551b260a607b23a9665a89b4611e699d033f09747bb5dceedf07fe29`, 465 bytes; verify run SHA `d494eaf2e7060114580e85cb5519022959aac31f`.
- Isolated Floki CI stage [51565399291](https://github.com/manufact-test/nomusic/actions/runs/51565399291) SUCCESS, marker `A1_497_PRIVATE_SPOOL_READY`; **не считать root receipt или publication**.
- Protected promotion request в `feature/android-main-update-center-20261220`, SHA `6de2f4869ee6a70770d78da6232f1a8c03112b8e`; [51565508116](https://github.com/manufact-test/nomusic/actions/runs/51565508116) **preflight SUCCESS, owner environment `android-stable-production` WAITING**. Единственное действие владельца: **Review deployments → Approve and deploy**.
- **Public Stable пока по-прежнему CELIKOM 100.16 / 24025644**, HONOR 50 обновлён до 100.16 по прежнему TXT. Нельзя считать 100.17 опубликованной до успешных owner review, root Floki import, HTTPS SHA/size check, timer restore и no-op cleanup.
- **После кнопки owner** проверить exact protected approval SUCCESS и автоматически записанный `.github/release/android-a1-customer-stable.json`; выполнить штатную root-публикацию из [A1-497 procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md), сравнить immutable/generic APK/JSON по HTTPS, очистить временный maintenance payload no-op.
- Не менять ID-A, `publisherTrackIdForState/publisherForAction/windowVersionStatus/canSuggestWindow/canUploadWindow`, общие статусы и доступность кнопок, audio/GOLD/FileInfo strict join, Windows, backend/API/admin, A1-514 first-install. A1-522 **не доказывает runtime ID-B до нового TXT с HONOR 50 100.17**. После OTA владельцу собрать полный diagnostic TXT и проверить exact ID/title/artist/album одного выбранного Current Period, без соседнего prefetch.
- Подробная версия до approval: [A1-523 release handoff](CELIKOM-A1-523-10017-OWNER-APPROVAL-WAITING-20261224.md).

---

## 24.12.2026 — A1-521 / HONOR 50 100.16 INSTALLED (OWNER CONFIRMED), ID-B TXT PENDING

- Public Stable CELIKOM **100.16 / `24025644`** успешно опубликована и защищённо подтверждена, APK SHA-256 `9664679d808c7e88a348438941d72c25514c7ba4590c94d6b50617b23950911a`, размер 72 568 870 bytes. Owner build [51549079214](https://github.com/manufact-test/nomusic/actions/runs/51549079214), exact verification [51550360297](https://github.com/manufact-test/nomusic/actions/runs/51550360297), Floki CI [51550468127](https://github.com/manufact-test/nomusic/actions/runs/51550468127), owner deployment [51552579782](https://github.com/manufact-test/nomusic/actions/runs/51552579782), root publication [51555109271](https://github.com/manufact-test/nomusic/actions/runs/51555109271), cleanup [51555778660](https://github.com/manufact-test/nomusic/actions/runs/51555778660): все SUCCESS.
- **Владелец после OTA сказал «всё установилось» на HONOR 50; версия установлена по его сообщению.** Полный свежий TXT новой 100.16 пока не передан: внутренняя версия и фактическая точность ID-B ещё не верифицированы по runtime логу. Предыдущий `CELIKOM-A1-Diagnostics-1798100975625.txt` относится к **100.15**, а не 100.16.
- Относительно 100.15 в 100.16 только A1-518 read-only ID-B proof для отличающегося QAa Descriptor ctor Wrapper; финальное соответствие выбранному Period/MediaItem и public ID **не доказано**. ID-A, статусы/CTA, audio, Windows, backend/API/admin не менялись.
- Новому чату — прочитать [A1-521 full handoff](CELIKOM-A1-521-10016-HONOR50-INSTALLED-IDB-READONLY-DIAGNOSTIC-PENDING-20261224.md) и [A1-508 exact ID-A/ID-B contract](CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md), **ждать диагностику без каких-либо правок и выпусков**.

---

## A1-520 — CELIKOM 100.16 / 24025644 PUBLIC STABLE (24.12.2026)

- **Публичная версия 100.16 / `24025644` действительно опубликована** через A1-497 secure procedure, подписана постоянным owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`, установка `UPDATE_EXISTING`.
- **Точный source/build commit:** `a61e4487e7e6c69018b4b0e7f1d0d3de453f962a`. Одна подписанная приватная сборка [51549079214](https://github.com/manufact-test/nomusic/actions/runs/51549079214) SUCCESS attempt 1; APK SHA-256 `9664679d808c7e88a348438941d72c25514c7ba4590c94d6b50617b23950911a`, размер **72 568 870 bytes**.
- Source-only validation [51548874626](https://github.com/manufact-test/nomusic/actions/runs/51548874626) SUCCESS; owner preflight [51548874697](https://github.com/manufact-test/nomusic/actions/runs/51548874697) SUCCESS; tagged Android compile/JVM [51549079153](https://github.com/manufact-test/nomusic/actions/runs/51549079153) SUCCESS.
- **Независимая точная проверка APK:** [51550360297](https://github.com/manufact-test/nomusic/actions/runs/51550360297) SUCCESS, pinned owner artifact ID `17753891024` digest `e1453c1b78146472a0dec44ad59b415ba601e3ac31a98d22c70459ecb6790f6d`; verified metadata artifact ID `17752303903` digest `aae1febe82295040a4aa414f0f2c75787dcae74417c96854bfac81386edbf847`.
- **Изолированное Floki CI staging:** [51550468127](https://github.com/manufact-test/nomusic/actions/runs/51550468127) SUCCESS, `A1_497_PRIVATE_SPOOL_READY`; это не root receipt и не публичная публикация.
- **Защищённое одобрение владельца:** [51552579782](https://github.com/manufact-test/nomusic/actions/runs/51552579782) SUCCESS, `android-stable-production`; exact owner approval marker автоматически записан в `main` с versionCode 24025644, sourceRun 51549079214, точным SHA. Дополнительного approve не нужно.
- **Root import, verified owner-only HTTPS receipt, GitHub approval и public OTA:** [51555109271](https://github.com/manufact-test/nomusic/actions/runs/51555109271) SUCCESS. Подтверждены `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_518_10016_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED` и `A1_518_10016_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Root timer проверен active после публикации.
- **Обязательная очистка выполнена:** временный publisher заменён safe no-op в `.github/deploy/floki-maintenance-request.sh` (commit `0243d4d6a61c2663739ba15f397689119df3d2e5`); [51555778660](https://github.com/manufact-test/nomusic/actions/runs/51555778660) SUCCESS, `A1_518_10016_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`, `FLOKI_MAINTENANCE_OPERATION_OK`. Ни одного pending root payload.
- Публичные HTTPS адреса: `https://celikom.com/updates/android/a1-stable.json`; immutable exact APK `https://celikom.com/releases/android/a1/24025644-9664679d808c7e88a348438941d72c25514c7ba4590c94d6b50617b23950911a.apk`; generic stable `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. Root проверил фактический SHA/размер публичных APK и идентичность manifest.
- **HONOR 50 — приёмка 100.16 ещё НЕ подтверждена.** Последняя установленная версия по TXT пользователя — **100.15 / 24025643** (`CELIKOM-A1-Diagnostics-1798100975625.txt`). Пользователь ставит 100.16 **только через CELIKOM → Обновления → Скачать и установить**, без ручного APK, uninstall или очистки данных.
- После OTA: включить «Мою волну», последовательно 10–15 разных песен (часть 15–20 сек.), выгрузить **полный свежий TXT**, проверить `version_code=24025644`, `A1_513_IDB_CHILD_CALL_PROOF`, `A1_513_IDB_CHILD_BIRTH`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, точную связь public ID-B+title+artist+album с выбранным Track/MediaItem и реальным Period, setter epochs, предзагрузку/смещение и архив seq/drop. **ID-B не признан исправленным до реальной диагностики HONOR 50**.
- A1-518 исправляет **только read-only ID-B**: разный Wrapper конструктора Descriptor допускается как предварительное свидетельство при точном descriptor/child/source, окончательный ID-B требует Factory/DataSource/Period/MediaItem и FileInfo issuer. **Не менять ID-A, availability/status, основные кнопки, аудио/Player, строгий FileInfo, Windows, backend/API/admin или зелёные статусы**. Админка закрыта до отдельной команды владельца.
- Мелкая типографика `к\u00a0установке` (реальный NBSP) уже включена в 100.15 и сохранена в 100.16, повторной правки не требуется.

---

## 24.12.2026 — CELIKOM 100.16 / 24025644 SIGNED; PROTECTED OWNER APPROVAL WAITING

- **Официальный Public Stable пока 100.15 / 24025643.** HONOR 50 на 100.15, ID-B не доказан.
- Новая подписанная 100.16 / `24025644` содержит только ранее проверенный A1-518 ID-B distinct Descriptor constructor Wrapper fix; build [51549079214](https://github.com/manufact-test/nomusic/actions/runs/51549079214) SUCCESS, source `a61e4487e7e6c69018b4b0e7f1d0d3de453f962a`; APK SHA `9664679d808c7e88a348438941d72c25514c7ba4590c94d6b50617b23950911a`, size 72 568 870, persistent owner signer, `UPDATE_EXISTING`.
- Independent verify [51550360297](https://github.com/manufact-test/nomusic/actions/runs/51550360297) **SUCCESS**, isolated Floki CI staging [51550468127](https://github.com/manufact-test/nomusic/actions/runs/51550468127) **SUCCESS**, `A1_497_PRIVATE_SPOOL_READY`.
- Protected owner approval [51552579782](https://github.com/manufact-test/nomusic/actions/runs/51552579782): preflight **SUCCESS**, `approved-publication` **WAITING** for `android-stable-production`. **Next and ONLY owner action:** `Review deployments → Approve and deploy` in run 51552579782.
- After «нажал», verify approval SUCCESS and exact marker; then do root-authenticated Floki import/HTTPS publish, safe no-op cleanup, verify timer; never claim Stable public from staging alone. [Full A1-519 handoff](CELIKOM-A1-519-10016-SIGNED-CANDIDATE-AWAITING-OWNER-APPROVAL-20261224.md).
- Prior instructions to avoid release in A1-518 were superseded by explicit owner authorization for this single 100.16 candidate only. ID-A, buttons/status, audio, admin/API, FileInfo and Windows remain protected. ID-B runtime acceptance still pending.

---

## 24.12.2026 — CELIKOM 100.16 / 24025644 SIGNED A1-518 OWNER CANDIDATE AUTHORIZED

- Owner explicitly approved new signed diagnostic 100.16 / `24025644` on top of current Public Stable **100.15 / 24025643**. Prior A1-518 source-only hold below is superseded **only for this approved release**. No permission for ID-A, audio, buttons, FileInfo strict join, Windows, admin/API changes.
- A1-518 exact Descriptor constructor-wrapper ID-B fix is ready in `main`: `e467037493b26371de9015f7568fb28d97368a35`, `6d2c582828d709d415b6a4839d5225cee4f2aa47`, `bf44d5a684cd5cc632d591eefee1c4857afa6550`. Distinct ctor Wrapper is a provisional Child witness, never an identity grant. Final selected Period still requires exact Factory/DataSource/MediaItem and public ID evidence.
- **Prebuild SUCCESS:** source & JVM [51548874626](https://github.com/manufact-test/nomusic/actions/runs/51548874626) and owner workflow validation [51548874697](https://github.com/manufact-test/nomusic/actions/runs/51548874697); latter's `build-and-deliver` was skipped because no tag.
- **Current next step:** exactly one owner-private build via this main commit marker `[build-only-a1-497]`; source SHA must match. Then independently verify signed APK, isolated Floki CI stage, protected owner approval request on `feature/android-main-update-center-20261220`. Only owner action is `Review deployments → Approve and deploy` in exact GitHub run. **No publication before owner approval.**
- Existing package `pro.celikom.yandex.nativeclonelab`, persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING` only. No A1-514 first-install path.
- 100.16 is a **runtime ID-B verification candidate**, not proof of correct ID-B. After eventual OTA on HONOR 50, review `A1_513_IDB_CHILD_CALL_PROOF`, `A1_513_IDB_CHILD_BIRTH`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, public ID/title/artist/album, prefetch and diagnostics seq/drop. Do not touch admin until separately instructed.

---

## A1-517 — CELIKOM 100.15 / 24025643 PUBLIC STABLE (24.12.2026)

- **Publication verified:** owner-approved exact diagnostic 100.15 / `24025643`, `UPDATE_EXISTING`, package `pro.celikom.yandex.nativeclonelab`, persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Source commit:** `f3da3c1f70c25945c40940a8f4199da1d3e9dd77`; owner-signed build [51540809545](https://github.com/manufact-test/nomusic/actions/runs/51540809545) SUCCESS; APK size **72 568 870 bytes**; SHA-256 `910100aba236be14d0a6c056dfe4f91fb7254e00b3e6290bc3eda3df9fd13ac0`; private artifact `17750051729`.
- **Gate results:** source-only [51540628430](https://github.com/manufact-test/nomusic/actions/runs/51540628430) SUCCESS; independent signed APK verification [51541783888](https://github.com/manufact-test/nomusic/actions/runs/51541783888) SUCCESS, metadata artifact `17749544326`; isolated Floki CI stage [51541995382](https://github.com/manufact-test/nomusic/actions/runs/51541995382) SUCCESS.
- **Owner approval:** protected run [51542124408](https://github.com/manufact-test/nomusic/actions/runs/51542124408) SUCCESS; reviewer approved `android-stable-production`; exact owner marker was written to `main`. Do not request second approval.
- **Root publication:** [51544137601](https://github.com/manufact-test/nomusic/actions/runs/51544137601) SUCCESS. Exact GitHub build and verify artifacts imported to root-side spool; owner-only root HTTPS receipt and independent GitHub deployment approval verified. Markers `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_516_10015_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_516_10015_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Root timer restored active.
- **Cleanup:** safe no-op `.github/deploy/floki-maintenance-request.sh` commit `49afd0b19485a1f17ea053838f47a89cf3fd1a27`; maintenance cleanup [51544747800](https://github.com/manufact-test/nomusic/actions/runs/51544747800) SUCCESS and marker `A1_516_10015_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`. No pending root operation.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`; immutable exact APK: `https://celikom.com/releases/android/a1/24025643-910100aba236be14d0a6c056dfe4f91fb7254e00b3e6290bc3eda3df9fd13ac0.apk`; generic stable APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. Root independently checked public exact SHA and size.
- **HONOR 50: 100.15 NOT YET INSTALLED/TESTED.** Phone's last confirmed version is 100.14 / `24025642`, diagnosed in `CELIKOM-A1-Diagnostics-1798097814847.txt`. After owner installs 100.15 through built-in Update Center, request one fresh complete TXT from 10–15 My Wave song selections (some 15–20 seconds). Check actual device versionCode and `A1_513_IDB_CHILD_CALL_PROOF.reason`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, public ID/title/artist/album same song, sibling/prefetch isolation and critical archive seq/drop counts.
- **Do not declare ID-B fixed.** A1-516 provides additional diagnostics, not proven ID-B runtime success. ID-A, availability/status, buttons, FileInfo strict join, audio, Windows and admin remain untouched. No admin/green marks before separately approved post-proof task.


---

## PENDING RELEASE — 24.12.2026: CELIKOM 100.15 / 24025643 DIAGNOSTIC OWNER BUILD AUTHORIZED

- Owner approved next A1-516 diagnostic 100.15 / `24025643`, existing package and persistent signer, `UPDATE_EXISTING` only. Source-only/JVM gate [51540628430](https://github.com/manufact-test/nomusic/actions/runs/51540628430) SUCCESS, prebuild validation [51540628463](https://github.com/manufact-test/nomusic/actions/runs/51540628463) SUCCESS (no APK yet).
- Candidate includes read-only rejection reasons in `A1_513_IDB_CHILD_CALL_PROOF`, selected-read DataSource witness `A1_516_IDB_SELECTED_READ_DATASOURCE`, and typography `к\u00a0установке`. No ID-A/status/CTA/audio/FileInfo/admin/Windows changes.
- Until a successful signed build, independent verification, protected owner approval, Floki root publication and HTTPS verification, **Public Stable remains 100.14 / 24025642**. HONOR 50 installed 100.14 and exported `CELIKOM-A1-Diagnostics-1798097814847.txt`; it is not yet on 100.15. ID-B remains unproven.
- Single owner action: **Review deployments → Approve and deploy**, only when exact approval run is ready. OTA acceptance on HONOR 50 remains separate and pending after real publication.

---

## CURRENT APK LEDGER — 24.12.2026: CELIKOM 100.14 PUBLIC STABLE; HONOR 50 OTA ACCEPTANCE PENDING; A1-513 ID-B RUNTIME CHECK NEXT

- **Public Stable: CELIKOM 100.14 / Android versionCode 24025642**; source commit `1f7809b0a377b5e7cdd57c56c6a8867edd045b5e`. APK signed `UPDATE_EXISTING`, package `pro.celikom.yandex.nativeclonelab`.
- **Owner build:** [51453032697](https://github.com/manufact-test/nomusic/actions/runs/51453032697) — SUCCESS. APK SHA-256 `99283a9a820a4738bfa4c1791b97dbd0b4441de18968ac68939db06adce5e713`; **72 564 774 bytes**; persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Exact signed APK verification:** [51454579690](https://github.com/manufact-test/nomusic/actions/runs/51454579690) — SUCCESS; exact artifacts build `17712364000`, verify `17714500769`.
- **Isolated Floki CI stage:** [51534157356](https://github.com/manufact-test/nomusic/actions/runs/51534157356) — SUCCESS, not root release itself.
- **Protected owner approval:** [51534301296](https://github.com/manufact-test/nomusic/actions/runs/51534301296) — SUCCESS; reviewer confirmed and exact SHA recorded in `main`.
- **Floki root publication:** [51535894546](https://github.com/manufact-test/nomusic/actions/runs/51535894546) — SUCCESS. Exact build artifacts imported into root-side spool; root-owned private HTTPS receipt, real deployment approval and public APKs/manifest reverified by SHA and size. Root timer restored.
- **Safe maintenance no-op cleanup:** [51536459695](https://github.com/manufact-test/nomusic/actions/runs/51536459695) — SUCCESS; `A1_515_10014_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`.
- **Immutable APK:** https://celikom.com/releases/android/a1/24025642-99283a9a820a4738bfa4c1791b97dbd0b4441de18968ac68939db06adce5e713.apk
- **Stable manifest:** https://celikom.com/updates/android/a1-stable.json; **generic stable APK:** https://celikom.com/downloads/android/CELIKOM-Android-stable.apk
- **HONOR 50:** last confirmed installed 100.13 / 24025641. 100.14 installation is **not yet confirmed**. Owner must update via in-app Update Center and send a fresh My Wave diagnostic; do not require manual APK, uninstall or data clearing.
- **ID-B runtime still open:** exact same-Track ID + title/artist/album not yet proven on 100.14. A1-513 read-only-only work; ID-A, audio, statuses/buttons, FileInfo strict join and admin remain untouched. Continue [A1-515 handoff](CELIKOM-A1-515-10014-PUBLISHED-OTA-AND-IDB-RUNTIME-HANDOFF-20261224.md).

## PREVIOUS APK LEDGER — 23.12.2026: CELIKOM 100.13 (superseded by 100.14)

- **Public Stable: CELIKOM 100.13 / Android versionCode 24025641.** Corrected product source commit `d8cb7829bfdd4d66fbe9e68d3ef3f18a9feeea1e`; release/marker commit `77abdefe0839a0ab53e1c996956705ce16a2e8eb`.
- **Owner-signed build:** [51413756255](https://github.com/manufact-test/nomusic/actions/runs/51413756255) — **SUCCESS**; APK SHA-256 `829b8e0bceeb6a0bad9571011eb0c9591bf8fc2f6784cfb07464bf406878aef2`; size **72 552 486 bytes**; package `pro.celikom.yandex.nativeclonelab`; persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING`.
- **Exact independent APK verification:** [51415086871](https://github.com/manufact-test/nomusic/actions/runs/51415086871) — **SUCCESS**.
- **Isolated Floki CI stage:** [51415940968](https://github.com/manufact-test/nomusic/actions/runs/51415940968) — **SUCCESS**, marker `A1_497_PRIVATE_SPOOL_READY`. This was an isolated CI runner spool, not a root import or public release.
- **Protected owner approval:** [51416253923](https://github.com/manufact-test/nomusic/actions/runs/51416253923) — **SUCCESS**; reviewer `manufact-test`, environment `android-stable-production`; exact approved SHA recorded in `main`.
- **Floki root publication:** [51420487882](https://github.com/manufact-test/nomusic/actions/runs/51420487882) — **SUCCESS**. Root verified exact GitHub artifacts/provenance, imported the APK into the root-side spool, created the root-owned private HTTPS receipt, independently verified the real GitHub deployment approval, and published the immutable APK, generic stable APK and manifest.
- **Idempotent root confirmation:** [51420595515](https://github.com/manufact-test/nomusic/actions/runs/51420595515) — **SUCCESS**, same exact SHA; no rebuild or replacement.
- **Post-publication cleanup:** [51421445703](https://github.com/manufact-test/nomusic/actions/runs/51421445703) — **SUCCESS**. `.github/deploy/floki-maintenance-request.sh` restored to safe no-op in commit `cb801e3c65173f9294a8d6f640643abd46abcd1b`; no pending root operation and root timer active.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`. Immutable APK: `https://celikom.com/releases/android/a1/24025641-829b8e0bceeb6a0bad9571011eb0c9591bf8fc2f6784cfb07464bf406878aef2.apk`. Generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- **HONOR 50 OTA is confirmed:** diagnostic `CELIKOM-A1-Diagnostics-1798055884723.txt` contains `version_code=24025641`. Do not repeat the old instruction that the device is still on 100.12. The owner installed 100.13; no manual APK, uninstall or data clearing was used.

- **A1-514 first-install APK — REJECTED after real-device test:** GitHub Actions package-only build [51430048092](https://github.com/manufact-test/nomusic/actions/runs/51430048092) produced private artifact `celikom-a1-497-24025641-first-install-private` / artifact ID `17704121918`; APK `CELIKOM-A1-497-24025641-FIRST-INSTALL.apk`; SHA-256 `162a5d7418d0356b2b22f47041da8aa23718d0f18b52bf9ef22decaaf7e9f255`; size **72 552 486 bytes**. Package `pro.celikom.yandex.nativeclonelab`, versionCode `24025641`, persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; one APK with all 16 verified Yandex source splits and CELIKOM LSPatch module. **Recipient's observed failure:** after accepting Yandex terms, app shows a spinner and Android reports that Yandex Music keeps stopping. This is a process crash during/after the first-account/Passport path, not an installer failure. Crucial provenance was explicitly `PACKAGE_ONLY_NO_EMULATOR_RUNTIME_TEST`, `native_runtime_tested=false`, `account_prompt_owner_tested=false`, `redroid_account_prompt_test_status=NOT_TESTED`, `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`; successful APK packaging/signature/static Passport resource parity did not validate first launch or terms acceptance. Suspect boundary for investigation: clone-owned Passport/AccountManager and activity-result return after first acceptance; **not a proven root cause** until crash trace is captured. **Do not distribute this APK.** Keep original Yandex Music, installed CELIKOM data and account intact; no uninstall/data clear. Next action: capture device `logcat` crash buffer plus `dumpsys activity exit-info` for package `pro.celikom.yandex.nativeclonelab`; diagnose exact exception before changing product code. Any corrected test APK must be a higher versionCode (24025642 or later) with the same persistent signer so it can update over 24025641. No ID-A, audio, admin, public Stable or OTA changes.
- **100.13 runtime diagnostic result:** 96 A1-512 current-period join calls; 19 unique join records; 13 `EXACT_CURRENT_PERIOD_CREATOR_ID`; 6 `SOURCE_SETTER_ID_UNAVAILABLE`; all 96 MediaItem witnesses unavailable; `mediaitem_exact=0`; `idb_join_attempts=0`; `idb_join_successes=0`. Dedicated critical archive: 127 events, dropped=0. General session log is bounded and reports 825 tail events dropped.
- The previous setter epoch 14 issue from 100.12 appears resolved in 100.13: seq 13 has exact creator/setter ID `43054703` at epoch 14. Current missing setter epochs are 3, 12, 16 and 17.
- **A1-513 is the current task:** find why no exact MediaItem witness is available, prove that public ID + title/artist/album belong to the same current Period/SLOT_B Track/MediaItem, and explain remaining setter/event gaps. Candidate IDs and global snapshot metadata are not a verified mapping. The previous table of 13 songs must not be used as proof.
- **A1-513 read-only implementation verification — 24.12.2026:** implementation source commit `b058e59646dd264d285c776b875e684ac5a256aa`; source-only contracts/JVM regressions [51449995000](https://github.com/manufact-test/nomusic/actions/runs/51449995000) — SUCCESS; exact Android diagnostic-source compile against targets generated from the pinned publisher-signed 100.13 XAPK, pure-Java regression suites and protected ID-A/status/admin/audio file check [51449995010](https://github.com/manufact-test/nomusic/actions/runs/51449995010) — SUCCESS. This validates the diagnostic source only; it is **not** an APK release or HONOR 50 runtime proof.
- **Next diagnostic candidate:** CELIKOM 100.14 / versionCode `24025642`, subject to final ledger/selector preflight. Use the persistent owner signer and `UPDATE_EXISTING`; do not use or distribute the rejected A1-514 first-install package path. No new APK or OTA has been released yet.
- **ID-B is NOT complete.** Do not integrate it into admin/API/UI or the two green action-button marks. Do not change ID-A, song detection, general statuses, button conditions, audio/Player/patch, FileInfo strict join/network, Windows or MAIN/GOLD `24025620`. Follow [A1-513](CELIKOM-A1-513-10013-MEDIAITEM-WITNESS-GAP-AND-NEXT-IDB-DIAGNOSTIC-HANDOFF-20261223.md); stop and report only after all runtime proof criteria pass, then wait for the owner's separate admin instruction.
- Next versionCode must be strictly greater than `24025641`; verify versionName and all active pins against this ledger and workflow contracts before choosing it. Standard release steps are in [CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md). Owner's only GitHub action remains **Review deployments → Approve and deploy**.


---


## HISTORICAL APK LEDGER — 23.12.2026: CELIKOM 100.11 PUBLIC STABLE (superseded by 100.12)

- **Historical release: CELIKOM 100.11 / Android versionCode 24025639**. Source commit `c1724a6ac5d564754ea96418728e94311d7a1f1d`; owner-signed build [51300868992](https://github.com/manufact-test/nomusic/actions/runs/51300868992) SUCCESS; APK SHA-256 `763c53a82c617147d8cdefe982d277b1a231adceef708e52b6c6f0fe5812a2d8`, size **72 544 294 bytes**; package `pro.celikom.yandex.nativeclonelab`, signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`.
- Source-only gate [51300868961](https://github.com/manufact-test/nomusic/actions/runs/51300868961) PASS; exact independent verification [51302537009](https://github.com/manufact-test/nomusic/actions/runs/51302537009) PASS; isolated Floki CI stage [51302704871](https://github.com/manufact-test/nomusic/actions/runs/51302704871) PASS.
- Protected owner approval [51305854309](https://github.com/manufact-test/nomusic/actions/runs/51305854309) SUCCESS; reviewer `manufact-test`, environment `android-stable-production`.
- Root import + owner HTTPS receipt + independent approval verification + stable publication [51310609399](https://github.com/manufact-test/nomusic/actions/runs/51310609399) SUCCESS. Root verified immutable APK, generic APK and stable manifest over HTTPS; timer restored active.
- Cleanup [51311176880](https://github.com/manufact-test/nomusic/actions/runs/51311176880) SUCCESS; `.github/deploy/floki-maintenance-request.sh` restored to safe no-op. No pending root operation.
- Public manifest: https://celikom.com/updates/android/a1-stable.json. Immutable APK: https://celikom.com/releases/android/a1/24025639-763c53a82c617147d8cdefe982d277b1a231adceef708e52b6c6f0fe5812a2d8.apk. Generic APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk.
- **100.11 scope:** bounded read-only public Track ID candidate capture (`A1_509_PUBLIC_TRACK_ID_CANDIDATE_CAPTURE_20261223`, event `A1_PUBLIC_TRACK_ID_CANDIDATE`, max 384 deduplicated events). It does not feed candidates into ID-A, alter audio/song detection/general statuses/button availability, or integrate ID-B into admin.
- **HONOR 50 OTA is confirmed.** The owner installed 100.11 through the in-app Update Center; diagnostic `CELIKOM-A1-Diagnostics-1798023091581.txt` contains marker `A1_509_PUBLIC_TRACK_ID_CANDIDATE_CAPTURE_20261223` and `version_code=24025639`. Candidate-to-song correlation remains unresolved; see [A1-510](CELIKOM-A1-510-TRACK-ID-DIAGNOSTIC-CORRELATION-AND-HANDOFF-20261223.md). No new APK/build or further OTA was created for this analysis.
- Next versionCode must be strictly greater than `24025639`. Standard release steps are in [CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md). Product code stays in `main`; protected approval branch is only a gate.
- Preserve MAIN/GOLD `24025620`, audio core, FileInfo strict network/join, Windows, server/admin and OTA architecture unless explicitly instructed.

---

## HISTORICAL APK LEDGER — 23.12.2026: CELIKOM 100.10 PUBLIC STABLE (superseded by 100.11)

- **Public Stable: CELIKOM 100.10 / Android versionCode `24025638`**. Source commit `9b315242449eef9e60612139444c86eaab026708`; owner-signed build [51194056925](https://github.com/manufact-test/nomusic/actions/runs/51194056925) SUCCESS; APK SHA-256 `808d7b84b53ce374664bad356ac7ea98adf359033b22fdfbf3a860bbbbf8ce08`, size **72 540 198 bytes**.
- Exact independent verification [51195183249](https://github.com/manufact-test/nomusic/actions/runs/51195183249) PASS; isolated Floki stage [51195317520](https://github.com/manufact-test/nomusic/actions/runs/51195317520) PASS; root private HTTPS receipt [51195849431](https://github.com/manufact-test/nomusic/actions/runs/51195849431) PASS.
- Protected owner approval [51196189598](https://github.com/manufact-test/nomusic/actions/runs/51196189598) attempt 2 SUCCESS; root publication [51274816975](https://github.com/manufact-test/nomusic/actions/runs/51274816975) SUCCESS; cleanup [51275200761](https://github.com/manufact-test/nomusic/actions/runs/51275200761) SUCCESS.
- 100.10 restored the 100.2 UI/status/song behavior baseline and retained Update Center. It did not integrate ID-B. It is now historical; do not treat it as current Public Stable.

---

## A1-507 PRE-PUBLICATION SNAPSHOT / 23.12.2026 — 100.10 candidate before signing

- Scope: restore 100.2 current song identity, metadata status and Suggest/Upload button behavior, including the legacy current-song fallback. Public Track ID redesign is deliberately deferred to a separate future task; this release does not claim to correct it.
- Exact behavior baseline: 100.2 / 24025630 / `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`. NativeCurrentSong.java, NativeWindowSongPresence.java and NativeOwnerControlPlane.java are restored to that source; panel and notification behaviors are restored selectively, leaving the Update Center intact and no Restore button.
- Protected MAIN/GOLD 24025620, audio core, FileInfo strict network/join, server, Windows and already published 100.9 SHA remain unchanged. Candidate 100.10 is not yet signed, approved or public in this snapshot.
- Source-only gate [51193841390](https://github.com/manufact-test/nomusic/actions/runs/51193841390) SUCCESS; owner-private source validation [51193840939](https://github.com/manufact-test/nomusic/actions/runs/51193840939) SUCCESS. Follow the A1-497 owner signing → exact verification → isolated Floki stage/root receipt → protected GitHub approval → root publication/HTTPS/no-op → owner HONOR 50 OTA path.
- Source changes are only in main. The protected approval branch is a release gate, not a source/development branch. Do not mark the restore accepted before a fresh diagnostic from HONOR 50.

---

## HISTORICAL APK LEDGER — 23.12.2026: CELIKOM 100.9 PUBLIC STABLE (superseded by 100.10)

**Текущая инструкция:** [`CELIKOM-A1-506-1009-PUBLISHED-OTA-AND-NEXT-RELEASE-HANDOFF-20261223.md`](CELIKOM-A1-506-1009-PUBLISHED-OTA-AND-NEXT-RELEASE-HANDOFF-20261223.md). Более старые блоки ниже — история, даже если в их заголовках есть LATEST/CURRENT.

- **Public Stable: CELIKOM 100.9 / Android versionCode `24025637`**. Подписанный APK из `main`: build [51172883143](https://github.com/manufact-test/nomusic/actions/runs/51172883143), source `64cc5fe4ddd76fa0c114756efdc78d6f1ab95464`, SHA-256 `2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d`, размер **72 540 198 байт**; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`.
- Independent verification [51174581790](https://github.com/manufact-test/nomusic/actions/runs/51174581790) PASS; isolated Floki stage [51174817864](https://github.com/manufact-test/nomusic/actions/runs/51174817864) PASS; root-owned private HTTPS receipt verified. Actual owner approval [51186580015](https://github.com/manufact-test/nomusic/actions/runs/51186580015) **SUCCESS**, reviewer `manufact-test`, protected environment `android-stable-production`. Approved marker `.github/release/android-a1-customer-stable.json` committed in `main`.
- **Floki root publication:** [51187947246](https://github.com/manufact-test/nomusic/actions/runs/51187947246) **SUCCESS**: root verified real GitHub approval, immutable APK SHA/size, private origin receipt, public immutable and generic APK, stable HTTPS manifest and restored active root timer. Log markers: `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_497_ROOT_PUBLICATION_COMPLETE`, `A1_497_PUBLIC_HTTPS_FEED_VERIFIED`, `A1_497_ROOT_TIMER_RESTORED_ACTIVE`.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`. Immutable APK: `https://celikom.com/releases/android/a1/24025637-2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d.apk`. Generic URL: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- **Post-publication cleanup:** `.github/deploy/floki-maintenance-request.sh` возвращён в безопасный **no-op** commit `ac81eb6e0863d2ac38f36b68dbc608206767dd63`; confirmation [51189484270](https://github.com/manufact-test/nomusic/actions/runs/51189484270) **SUCCESS**. Не оставлять активный root-promotion payload в репозитории.
- **Владелец ещё НЕ подтвердил установку и поведение 100.9 на HONOR 50.** Следующий чат ничего не правит, не публикует и не запускает сборки до его диагностики TXT, скриншотов и списка правок. При реальной OTA использовать только CELIKOM → Обновления → Проверить обновления → Скачать и установить. Никаких APK вручную, uninstall/очистки данных.
- **Эталон UI/поиска:** 100.2 / `24025630` / `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`. Восстановлены Start/Stop, «Загрузить версию», «Предложить песню», нет «Вернуть оригинал»; canonical public Yandex Track ID, не внутренний MediaSession ID `93`. Истинное поведение поиска, My Wave, NOT_INDEXED, кнопок и admin подтверждать по новой диагностике, не считать runtime QA доказанной зелёными тестами.
- **Выпуск следующих версий:** только product source в `main`; новое значение versionCode должно быть **строго больше `24025637`** (условно `24025638`/100.10 только после постановки задачи). Собирать и stage/publish должен помощник, используя штатный marker `[build-only-a1-497]`, exact owner-stage, Floki-stage, root receipt, protected promotion через разрешённую только для review ветку `feature/android-main-update-center-20261220`. **Единственное обязательное действие владельца в GitHub — `Review deployments → Approve and deploy`. Никаких `Run workflow`.** Полный проверенный порядок описан в новом handoff.
- MAIN/GOLD `24025620`, аудиоядро, FileInfo strict join/network, Windows, server/admin, существующий OTA механизм и оригинальные подписанные файлы/SHA не менять без прямого задания. Следующий шаг — дождаться от владельца диагностики и задач, сначала проанализировать их.

---
## CURRENT HANDOFF — 23.12.2026: 100.9 signed and root-staged; protected approval pending

- Public Stable is CELIKOM **100.8 / Android 24025636**, APK SHA-256 `ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e`. Published, but contains the obsolete visible «Вернуть оригинал» button. Do not treat 100.8 as the corrected build.

- Selected private 100.9 build [51172883143](https://github.com/manufact-test/nomusic/actions/runs/51172883143) **SUCCESS** on `main`, source `64cc5fe4ddd76fa0c114756efdc78d6f1ab95464`. Exact APK SHA-256 `2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d`, size **72,540,198 bytes**; persistent owner signer and `UPDATE_EXISTING`.
- Independent verification [51174581790](https://github.com/manufact-test/nomusic/actions/runs/51174581790), isolated Floki stage [51174817864](https://github.com/manufact-test/nomusic/actions/runs/51174817864), root private import [51179040076](https://github.com/manufact-test/nomusic/actions/runs/51179040076) and root audit [51179357121](https://github.com/manufact-test/nomusic/actions/runs/51179357121) **PASS**. Root-owned receipt confirms `https_verified=true`, exact source run/commit, SHA and size. Root timer active.
- A second duplicate build [51173009045](https://github.com/manufact-test/nomusic/actions/runs/51173009045) is not selected and must not be used.
- Public Stable is still 100.8; 100.9 has not been published. One exact promotion request and protected `android-stable-production` deployment approval are next. The only owner action is **Review deployments → Approve and deploy**. After approval, root publication, public HTTPS verification and no-op maintenance restoration are internal.
- `.github/deploy/floki-maintenance-request.sh` is currently a one-shot root-only private staging request, not no-op. Restore it to safe no-op after final root publication and verify that no-op execution.
- Owner's exact UI baseline: CELIKOM **100.2 / 24025630 / merge commit `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`**. Current main `ORIGINAL_HTML` and `NATIVE_JS` match 100.2: Start, Stop, Upload, Suggest; no Restore button or WebView handler.
- Canonical public ID from current Yandex Media URI remains valid; MediaSession ID `93` stays internal. Metadata search is retained; raw MediaSession fallback is not restored. Real song detection/search still requires HONOR 50 acceptance.
- Source regression [51165738660](https://github.com/manufact-test/nomusic/actions/runs/51165738660) **PASS**; updated source-only 100.9 gate [51171206190](https://github.com/manufact-test/nomusic/actions/runs/51171206190) **PASS**: prebuild, Python contracts, JVM current-song/presence/public-ID suites and WebView JS A-B-A/My Wave checks.
- Latest owner-private validation [51171867083](https://github.com/manufact-test/nomusic/actions/runs/51171867083) **PASS** on current main; private target generators and protected source checks passed, `build-and-deliver` SKIPPED on push. No APK 100.9 exists.
- Release contract [51171206360](https://github.com/manufact-test/nomusic/actions/runs/51171206360) and offline delivery/approval safety [51171527039](https://github.com/manufact-test/nomusic/actions/runs/51171527039) **PASS**.
- Direct Gradle attempt [51165420484](https://github.com/manufact-test/nomusic/actions/runs/51165420484) failed because it did not run the official pinned-XAPK private target generators. The official owner-private workflow generates ephemeral sources (including `PrivateMediaItemSessionProducerTarget.java`) before Gradle and removes them afterwards. Do not treat this direct compile as a product blocker; do not commit a stub or change `ExitCallsiteWitness.java` for it.
- Historical stale source-only run [51165422878](https://github.com/manufact-test/nomusic/actions/runs/51165422878) failed on `24025635`; the active workflow now pins `24025637` and its replacement run [51171206190](https://github.com/manufact-test/nomusic/actions/runs/51171206190) **PASS**.
- Next monotonic candidate: **CELIKOM 100.9 / 24025637**. All four active main build/source pins now target 100.9 and passed their gates. Owner-stage and Floki-stage selector JSON still point to 100.8 / 24025636; do not advance them until the exact signed 100.9 build and independent verification provide run IDs, source commit and SHA. Historical release records remain unchanged.
- Build only after source gates pass, using [Main owner signing workflow](https://github.com/manufact-test/nomusic/actions/workflows/android-a1-497-owner-private.yml) on `main` → **Run workflow**. Push validation alone skips `build-and-deliver`. Official build generates ephemeral private targets, compiles, signs with the persistent owner signer and produces a private artifact only.
- After build: exact verification selector `.github/release/android-a1-497-owner-stage.json` → `android-a1-497-owner-stage.yml`; then exact Floki stage selector `.github/release/android-a1-497-floki-stage.json` → isolated `android-a1-497-floki-owner.yml`; then root private receipt/HTTPS staging. Pin exact run IDs, source commit, APK SHA and version at every stage.
- Promotion request schema v2 now pins the accepted baseline by exact identity: `baseline_version_code=24025630` and `baseline_source_commit=8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`. Approval preflight and Floki root independently verify ancestry; the old `baseline_24025625_ui_checked` boolean is rejected. Create one exact request only after 100.9 build, independent verification, Floki staging and root receipt; preserve `android-stable-production` **Review deployments → Approve and deploy** and post-promotion OTA commitment.
- `.github/deploy/floki-maintenance-request.sh` is currently safe no-op. Prepare one exact root-publication request only after approval; use the existing temporary-maintenance token bridge; verify root receipt, actual GitHub approval, signer/package/source/SHA/size and public HTTPS manifest + immutable + generic APK; then restore no-op and verify it. Root importer timer must remain enabled.
- Delivery to HONOR 50 is only in-app OTA: CELIKOM → Обновления → Проверить обновления → Скачать и установить. No manual APK, uninstall or data clearing. Fresh diagnostic required after update.
- MAIN/GOLD `24025620`, audio core, FileInfo network/strict join, server/admin, Update Center implementation, Windows and historical release binaries remain untouched.

Full runbook: `docs/android/CELIKOM-A1-506-1007-UI-REGRESSION-AND-PUBLIC-TRACK-ID-HANDOFF-20261222.md`.

---


- Current Public Stable remains CELIKOM **100.7 / Android 24025635**; signed APK SHA-256 `f1030468d0cf2bc1a7f0b7868f2ef94f156e1ac7ba0f5ba9818d7868ba0648c6`.
- A1-506 source fix is committed to `main`; source commit `b50cfc268de6434764644d7cf6cbb447c47385d9`.
- Removed unbound FileInfo candidate promotion into UI/admin identity. Public ID now comes only from the strict source-bound Publisher ID or canonical current-song Yandex URI. Internal MediaSession ID `93` is never public. Metadata resolver ID remains status-only and cannot supply Suggest/Upload/admin/notification action IDs.
- Positive metadata-only APPROVED/PENDING without exact source identity is shown as UNKNOWN; NOT_INDEXED may still show NONE. «Вернуть оригинал» button and both JS/native action handlers restored.
- Source-only workflow [51145421360](https://github.com/manufact-test/nomusic/actions/runs/51145421360) **SUCCESS**: Java 17 compilation; `NativeYandexTrackLinkTest`, `NativeCurrentSongTest`, `NativeWindowSongPresenceTest`; source contracts and WebView integration.
- Owner-private validation [51145421561](https://github.com/manufact-test/nomusic/actions/runs/51145421561) **SUCCESS**; exact diff gate and protected source checks passed; `build-and-deliver` **SKIPPED**.
- No APK build, signer action, protected promotion, Floki publication, Stable feed mutation or HONOR 50 OTA occurred. Public Stable remains 100.7.
- Audio core, strict FileInfo/MediaItem join and network hooks, Start/Stop, My Wave, server/admin schema, OTA updater, Windows and MAIN/GOLD `24025620` remain untouched.
- Main signing path is now pinned to **24025636 / CELIKOM 100.8** in `.github/workflows/android-a1-497-owner-private.yml`, `a1_497_prebuild_gate.py` and the packager's main version allowlist. Workflow validation [51149528456](https://github.com/manufact-test/nomusic/actions/runs/51149528456) SUCCESS; `build-and-deliver` was skipped because this was a push event.
- **Owner action:** [open Main owner signing workflow](https://github.com/manufact-test/nomusic/actions/workflows/android-a1-497-owner-private.yml), select `main`, click `Run workflow`. No manual APK install; after the private signed build I continue exact verification and Floki/OTA stages.
- After signing: protected approval → Floki root publication → independent HTTPS/SHA/size/signer verification → in-app OTA on existing HONOR 50. No manual APK, uninstall or data clearing.
- **Runtime acceptance is still pending.** Do not close A1-506 until the owner confirms OTA and the fresh device diagnostic verifies buttons/status/public admin ID.

---

## HISTORICAL RELEASE RECORD — 22.12.2026: CELIKOM 100.7 published to Stable; pre-A1-506 status

- Current public Stable: CELIKOM **100.7** / Android `24025635`.
- Exact signed APK SHA-256: `f1030468d0cf2bc1a7f0b7868f2ef94f156e1ac7ba0f5ba9818d7868ba0648c6`; size **72,540,198 bytes**. Package `pro.celikom.yandex.nativeclonelab`; persistent owner signer unchanged; install mode `UPDATE_EXISTING`.
- A1-505 source commit on `main`: `c87fea3401260a3cfb1faf58277357d4d6d056bc`.
- Build [51124676484](https://github.com/manufact-test/nomusic/actions/runs/51124676484) and source-only checks [51124676422](https://github.com/manufact-test/nomusic/actions/runs/51124676422) SUCCESS.
- Exact APK verification [51126185802](https://github.com/manufact-test/nomusic/actions/runs/51126185802) and isolated owner-data staging [51126378145](https://github.com/manufact-test/nomusic/actions/runs/51126378145) SUCCESS.
- Protected owner approval [51129145682](https://github.com/manufact-test/nomusic/actions/runs/51129145682) SUCCESS; approved marker written to `main`, exact request pinned to the main-built source run/commit/SHA.
- Floki root publication [51130795471](https://github.com/manufact-test/nomusic/actions/runs/51130795471) SUCCESS. Root verified its own owner-only HTTPS receipt, authenticated GitHub approval, exact APK signer/source/hash, then published stable manifest + immutable APK + generic APK. Both public APK routes returned HTTPS 200 and passed full SHA-256 and exact-size checks.
- One-time maintenance request restored to safe no-op; [51131178540](https://github.com/manufact-test/nomusic/actions/runs/51131178540) SUCCESS.
- Stable feed: `https://celikom.com/updates/android/a1-stable.json`.
- Immutable APK: `https://celikom.com/releases/android/a1/24025635-f1030468d0cf2bc1a7f0b7868f2ef94f156e1ac7ba0f5ba9818d7868ba0648c6.apk`.
- Generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- Last documented HONOR 50 diagnostic showed `V24025634`; if still installed, the required in-app OTA is `24025634 → 24025635`. No manual APK.
- **Device acceptance is pending.** Do not call A1-505 fixed/accepted until the owner completes the real OTA and a fresh diagnostic confirms current runtime behavior. The 100.6 strict-join diagnosis below is historical input for comparison.
- MAIN/GOLD `24025620`, Windows release pipeline and audio core unchanged by the release transport.

---

## HISTORICAL RELEASE RECORD — 22.12.2026: CELIKOM 100.6 published before 100.7

- Current public Stable: CELIKOM **100.6** / Android `24025634`.
- Exact signed APK SHA-256: `f2a99a5073160c14ab39ecf09e06cdfc56f43f5a025c17a6b5e8ee473bba1a80`. Package `pro.celikom.yandex.nativeclonelab`; persistent owner signer unchanged; install mode `UPDATE_EXISTING`.
- Source commit A1-503 on `main`: `83faf969188bce0255f29ec43e708574e11cf088`.
- Candidate build [51085701809](https://github.com/manufact-test/nomusic/actions/runs/51085701809) SUCCESS; source-only checks [51085701986](https://github.com/manufact-test/nomusic/actions/runs/51085701986) SUCCESS.
- Exact prepublication verification [51087013036](https://github.com/manufact-test/nomusic/actions/runs/51087013036) SUCCESS; isolated candidate staging [51087184175](https://github.com/manufact-test/nomusic/actions/runs/51087184175) SUCCESS.
- Protected owner approval [51104454428](https://github.com/manufact-test/nomusic/actions/runs/51104454428) SUCCESS.
- Floki root publication [51106276138](https://github.com/manufact-test/nomusic/actions/runs/51106276138) SUCCESS. Final safe no-op restoration [51106538727](https://github.com/manufact-test/nomusic/actions/runs/51106538727) SUCCESS.
- Stable feed: `https://celikom.com/updates/android/a1-stable.json`; immutable APK: `https://celikom.com/releases/android/a1/24025634-f2a99a5073160c14ab39ecf09e06cdfc56f43f5a025c17a6b5e8ee473bba1a80.apk`; generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- HONOR 50 diagnostic confirms active `V24025634`. This marker alone does not establish how the update was installed.
- **Runtime acceptance FAILED / A1-505 OPEN.** FileInfo API Track ID capture works, but 10/10 current-song captures lack exact producer MediaItem witness; strict join is unavailable/stale. Retrofit/OkHttp Call/Response hooks do not match runtime methods. Most observed UI payloads have `CTA_S0_U0`; only one has `CTA_S1_U1`.
- Audio diagnostics show both DTO patches and unavailable grants. Do not claim the entire audio path is fixed or completely broken.
- Keep 100.6 as the current public Stable baseline. Do not roll back to 100.5 or restore internal ID `93`. Next corrected candidate: **100.7 / versionCode 24025635**, only after A1-505 source/tests pass and owner approves.
- Main source and release flow only. No manual APK; next device acceptance must use the existing CELIKOM in-app OTA on HONOR 50.
- Detailed diagnosis and DЗ: `docs/android/CELIKOM-A1-505-1006-FILEINFO-MEDIAITEM-STRICT-JOIN-AND-OTA-HANDOFF-20261222.md`.

## HISTORICAL RELEASE RECORD — 22.12.2026: CELIKOM 100.5 published to Stable

- Current public stable: CELIKOM **100.5** / Android `24025633`; previous device-confirmed version 100.4 / `24025632`.
- Exact signed APK: SHA-256 `228011d33a77e5da0b2c325b465b4fef47f6d1dfb09031df7ad137c5ca742f11`; size **72,540,198 bytes**. Package `pro.celikom.yandex.nativeclonelab`; persistent owner signer unchanged; install mode `UPDATE_EXISTING`.
- Source commit `c83d2b92354864b0d25ffac4d9133618ef79851e` on `feature/android-main-update-center-20261220`; build [51038818535](https://github.com/manufact-test/nomusic/actions/runs/51038818535) SUCCESS; independent exact APK verification [51040365286](https://github.com/manufact-test/nomusic/actions/runs/51040365286) SUCCESS.
- Protected owner approval [51046670525](https://github.com/manufact-test/nomusic/actions/runs/51046670525), attempt 2, SUCCESS; reviewer `manufact-test`, environment `android-stable-production`.
- Floki root publication [51051181979](https://github.com/manufact-test/nomusic/actions/runs/51051181979), attempt 2, SUCCESS. Root-origin private HTTPS receipt, exact GitHub approval and pinned request/source/SHA were independently verified. Root verifier updated to reviewed blob `ce57d9fec770cf58ce6482ca0a4ccd7336eb77a8` to accept friendly `100.5` manifest versionName.
- Public feed `https://celikom.com/updates/android/a1-stable.json`; immutable APK `https://celikom.com/releases/android/a1/24025633-228011d33a77e5da0b2c325b465b4fef47f6d1dfb09031df7ad137c5ca742f11.apk`; generic APK `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. Floki independently fetched both APK routes over HTTPS and verified the exact SHA-256 and size. Log marker: `A1_502_1005_STABLE_PUBLICATION_AND_EXTERNAL_HTTPS_SHA_VERIFIED`.
- Initial root attempt failed closed because the stage job landed on isolated CI02. The same exact signed artifact was re-staged on CI01, then root precheck/import/publication passed. No rebuild or re-sign.
- One-time maintenance request restored to safe no-op in main commit `984bdfb6be7f7793a9e5b2b68e844a82697221b2`; [51051862687](https://github.com/manufact-test/nomusic/actions/runs/51051862687) SUCCESS.
- **Device acceptance pending:** HONOR 50 was last confirmed on 100.4 / `24025632`. Owner must update only via CELIKOM's in-app updater. No standalone APK/manual installation. Do not claim OTA/audio/runtime acceptance until the owner confirms.
- A1-502 includes the ID/status correction and three UI fixes. Previous unaccepted UI changes remain in the batch for owner verification. Strict FileInfo correlation and audio engine untouched. MAIN/GOLD `24025620`, Stop/Start, My Wave, source switching and Windows untouched. Source branch is not yet merged into `main`; wait for device acceptance before closeout.


### Repository/source state and next-chat instruction

- A1-502 source branch: `feature/android-main-update-center-20261220`, HEAD `2c16d69929a2839f97a7e3877b919cde05c72e6d`; exact APK source commit `c83d2b92354864b0d25ffac4d9133618ef79851e`.
- PR [#165](https://github.com/manufact-test/nomusic/pull/165) is closed without merge; PR [#164](https://github.com/manufact-test/nomusic/pull/164) is closed without merge (Draft). Do not treat A1-502 as merged into `main`; do not reopen/merge/cherry-pick without the owner's explicit decision.
- The current conversation confirms public 100.5 publication, but does not confirm installation on HONOR 50. Last explicitly device-confirmed version remains 100.4 / `24025632`.
- The next chat must read `README.md`, `docs/android/NEXT-CHAT.md`, the A1-502 and A1-501 handoffs, A1-497 updater/root-gate documents, and this ledger; then wait for the owner to send the next correction batch. No code changes, build, OTA or server publication before that batch arrives.

---

---

## LATEST FOLLOW-UP — 22.12.2026: CELIKOM 100.4 installed; post-OTA regression diagnosed

- Owner diagnostic `CELIKOM-A1-Diagnostics-1797925304534.txt` confirms marker `A1501_UI_TRACK_ID_GUARD_20261222` and Android `24025632` on device.
- The prior “HONOR 50 OTA pending” release note is superseded: the in-app update reached the device.
- A1-501's short-ID guard has a status-display regression: metadata-only current songs can reach a definitive metadata `NOT_INDEXED`; a subsequent status-only fallback may use the short internal ID `93` and return `NONE`, but this does not validate `93` as a public ID. `NativeCelikomWebPanel.windowVersionStatus()` still returns `UNKNOWN` before merging the metadata result.
- Required correction: roll back only the status-display early return; keep the long-public-ID requirement for suggestion/action/link generation. Never submit or link `93`; separate MediaSession ID from public Publisher Track ID.
- Next work is A1-502: fix the regression and implement the three collected UI corrections together. Full diagnosis, tests, frozen scope and release steps: `docs/android/CELIKOM-A1-502-POST-1004-ID-REGRESSION-AND-UI-BATCH-HANDOFF-20261222.md`.
- Current 100.4 release identity, APK SHA, signer, PR #163 and publication evidence remain exactly as recorded below. No new release or rollback has been made.

---

## RELEASE RECORD — 22.12.2026: CELIKOM 100.4 published to Stable; pre-OTA snapshot (superseded)

- Current public stable: CELIKOM **100.4** / Android `24025632`. Previous stable: CELIKOM 100.3 / Android `24025631`.
- Exact signed APK: `CELIKOM-A1-497-24025632-UPDATE-CENTER-OWNER-CANDIDATE.apk`; size **72,540,198 bytes**; SHA-256 **`b495fe8277d6b7dc5e75c09ae2311b9fc8e806114f07135fd23375e473bcf3d2`**.
- Package `pro.celikom.yandex.nativeclonelab`; persistent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING`.
- Source commit `a2b260d6c3bc195617a18d089a689bd2a292fffa`; PR #163 merged to main at `7738e40cf43cae24dbceefdd17d1f58d020fdb6f`.
- Owner build [50903954984](https://github.com/manufact-test/nomusic/actions/runs/50903954984) SUCCESS; build artifact `17482452250`. Independent verification [50906241284](https://github.com/manufact-test/nomusic/actions/runs/50906241284) SUCCESS; verified metadata artifact `17483930479`.
- Protected owner approval [50906531850](https://github.com/manufact-test/nomusic/actions/runs/50906531850) SUCCESS. Floki root publication [50998848655](https://github.com/manufact-test/nomusic/actions/runs/50998848655) SUCCESS. Root reverified the exact owner-only HTTPS receipt, actual GitHub environment approval, public stable feed and exact immutable + generic APK bytes. Final marker: `A1_501_STABLE_PROMOTION_100_4_PASS`.
- A1-501 changes: remove blue WebView tap flash; reject short numeric MediaSession tokens such as `93` as public Yandex track IDs and fail closed if a valid public ID cannot be verified. No intended audio-core change.
- **HONOR 50 OTA acceptance is still pending.** Last pre-release device diagnostic showed `V24025631`. The owner must update through CELIKOM → Обновления → Проверить обновления → Скачать и установить. No standalone APK, uninstall or data clearing.
- Build provenance explicitly says `native_runtime_tested=false`, `audio_tested=false`. The server publication is confirmed; phone OTA, UI acceptance, track-ID behavior and audio smoke test are not yet owner-confirmed. Repeated My Wave loading remains open/unproven.
- MAIN/GOLD `24025620` unchanged. One-time Floki maintenance request was restored to the reviewed safe no-op after publication.

---

## HISTORICAL HANDOFF — 21.12.2026: owner reports CELIKOM 100.2 working after OTA

**Читать первым:** `docs/android/CELIKOM-POST-1002-HONOR50-OTA-CONFIRMED-AND-NEXT-UI-BATCH-HANDOFF-20261221.md`.

- Current public stable: CELIKOM `100.2` / Android `24025630`; GitHub owner approval [50837603541](https://github.com/manufact-test/nomusic/actions/runs/50837603541) SUCCESS and Floki root publication [50839844626](https://github.com/manufact-test/nomusic/actions/runs/50839844626) SUCCESS. Exact APK SHA-256: `cfb34a7dbece92e046f07e763a4a623721f173342c6d9b2d397ae42e6d063d62`.
- Владелец после проверки сообщил: «Да, всё восстановилось. Всё появилось». По его оценке, новая версия работает. Свежего TXT пока нет: нельзя считать отдельно доказанным устранение повторной загрузки «Моей волны» или аудиодиагностических замечаний.
- PR #158 merged в `main`. MAIN/GOLD `24025620` не трогать. Следующий релиз проводить снова через `main`, owner approval в `android-stable-production`, Floki root publication, затем **обязательно OTA кнопкой на HONOR 50** — без отдельной ручной установки APK.
- Есть будущие мелкие визуальные правки; пользователь отправит всё пакетом. **Сейчас ничего не менять, не собирать и не публиковать.** Прочитать документы и ждать правок.

---

## CURRENT VERIFIED STATE — 21.12.2026: CELIKOM 100.2 published to stable; HONOR 50 OTA test pending

- Previous published stable: 24025629 = CELIKOM 100.1, confirmed installed on HONOR 50.
- Current published stable: 24025630 = CELIKOM 100.2.
- Build run 50829337605 SUCCESS; independent manifest verification 50835176887 SUCCESS.
- Exact signed APK SHA-256: cfb34a7dbece92e046f07e763a4a623721f173342c6d9b2d397ae42e6d063d62; size 72,536,102 bytes; persistent owner signer 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Owner deployment approval 50837603541 SUCCESS. Floki root publication 50839844626 SUCCESS. Root verified the approval, private HTTPS receipt, public stable feed and exact published APK bytes. Final log: A1_499_STABLE_PROMOTION_100_2_PASS.
- Stable pointer and feed now target 24025630 / 100.2. No manual APK installation: the required next test is in-app OTA from installed 24025629 using CELIKOM → Обновления.
- MAIN/GOLD 24025620 remains untouched. PR #158 merged to main at 8b5f42e511df79c76ae6a33ea94d54d17fd93b5b.
- Historical entries below remain the immutable release history; this state supersedes earlier notes that described 24025630 as build-only, private-only or awaiting approval.

## 21.12.2026 — A1-498: first real in-app OTA SUCCESS on HONOR 50 (24025628 → 24025629)

- Owner completed the update from the installed R4 `24025628` to stable `24025629` through CELIKOM → «Скачать и установить». Android requested the per-app “install unknown apps” permission for CELIKOM; the owner enabled it and continued. Download, system Package Installer update and app restart completed. Owner confirms the app works and UI looks normal.
- This is a real in-place OTA, not manual APK installation or fresh install. No uninstall/data clear was reported.
- Installed build corroborated by diagnostic `CELIKOM-A1-Diagnostics-1797863242306.txt`: `A1498_R4_20261221=ACTIVE`, `V24025629`, forensic `version_code=24025629`.
- Release APK: `CELIKOM-A1-497-24025629-UPDATE-CENTER-OWNER-CANDIDATE.apk`; size `72,536,102`; SHA-256 `59bfccff9fe05d91cf721e71e58c112919c2d2c409ec56b08fec1ffefe7e1228`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Build [50803471921](https://github.com/manufact-test/nomusic/actions/runs/50803471921), artifact `17438544384`; candidate verification [50804567900](https://github.com/manufact-test/nomusic/actions/runs/50804567900); owner approval [50811633469](https://github.com/manufact-test/nomusic/actions/runs/50811633469); root publication [50813953123](https://github.com/manufact-test/nomusic/actions/runs/50813953123); external HTTPS audit [50814190760](https://github.com/manufact-test/nomusic/actions/runs/50814190760) all SUCCESS.
- Android install-source permission is expected OS security behavior, not an updater defect.
- Post-OTA audio diagnostics: codec config/start and AudioTrack play observed; exact selected source/decoder join remains unproven. A1_481 STOP snapshot reports `playback=PLAYING`; investigate as a possible stale snapshot/state mismatch, not a confirmed bug. My Wave loading/status behavior remains open.
- PR #158 remains Draft/unmerged; MAIN/GOLD `24025620` unchanged. The next candidate requires the owner's upcoming small UI corrections and the protected owner-approval release flow.

## HISTORICAL — 21.12.2026: A1-498 R4 private diagnostic recovery 24025628 (BUILD SUCCESS; DEVICE TEST THEN PENDING)

- User explicitly approved private build-only R4 on versionCode 24025628. Workflow run 50792570662 (#63) — SUCCESS: validate, source XAPK provenance, native module build, R4 signing, APK signature verification, provenance and artifact integrity all passed. [GitHub Actions run](https://github.com/manufact-test/nomusic/actions/runs/50792570662).
- Build/source commit `06b65171245dc671a485dd960567a9630005287c`; branch `fix/android-a1-498-ota-check-diagnostics-20261221`. R4 source fix commit `265dd2e1e61e905ff426260b017ef7c704298fde`; source assertion correction `beaab61f40f83e6197b0eb9392d9b624b2900795`.
- Private artifact ID `17434726035`, name `celikom-a1-498-24025628-r4-owner-private-recovery`, ZIP size `52,657,766` bytes. APK `CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY-R4.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025628`; versionName `2025.10.4 #120.1gpr`; size `72,536,102` bytes; SHA-256 `47970d22d926e15bf3601a27acd21fc7985494ce01a58d764e68e54a6f610a10`.
- Persistent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; workflow matched APK signer to owner and installed-cert pins, exactly one signer, package/version, `UPDATE_EXISTING`, permissions and diagnostic DEX markers. Local ZIP extracted; APK, README, provenance and scope-proof SHA256SUMS entries all PASS.
- DEX contains `A1498_R4_20261221`, `hasSigningCertificate`, `CERT_INPUT_SHA256`, `SYSTEM_SIGNER_CHECK`, Apksig archive verification, HTTPS manifest and native/WebView callback diagnostics.
- Private recovery only: `native_runtime_tested=false`, `ota_tested=false`, account/data retention, audio, Stop/Start, My Wave and background not tested. Owner phone untouched by CI. Public stable manifest `24025626` unchanged; public release/feed unchanged; `24025629` not built or published; PR #158 remains Draft/unmerged.
- Current handoff state: waiting for the owner to send the R4 diagnostic TXT from HONOR 50. Device installation/test status is not assumed until confirmed by that file. Next chat must wait for the file; do not prompt for reinstall, make source changes, trigger another workflow or build another APK before analyzing it.
- When received, verify marker `A1498_R4_20261221` and versionCode `24025628`, then inspect `SYSTEM_SIGNER_CHECK`, `FEED_HTTP`, manifest parsing, native report and callback in order. If marker is absent, identify the actual build instead of treating it as R4. Find the earliest failed stage and base the next action on the trace.
- If R4 is not installed and that is clear from the file or owner's message, install only over existing CELIKOM; no uninstall, fresh install or data clearing. Because stable manifest 24025626 is lower than installed 24025628, «обновлений нет» is expected; it is not true OTA. A higher version and stable feed/release need separate approval.

## 21.12.2026 — A1-498 R3 HONOR 50 diagnosis + R4 source-only fix (HISTORICAL; superseded by latest R4 build entry)

- R3 artifact 17429872692 was installed and tested by owner on HONOR 50. Diagnostic `CELIKOM-A1-Diagnostics-1797850966269.txt` confirms `A1498_R3_20261221` ACTIVE.
- Device trace: system-PM raw/absolute path `DATA_APP`; canonical and process source paths `LSPATCH_ORIGIN`; `APK_FILE_STATE=READABLE_VALID`; `APK_FILE_CHECK=PASS`; `APKSIG=PASS/ONE_SIGNER`; `SIGNER_CHECK=FAIL/CERT_MISMATCH`; no `FEED_HTTP). Native report was queued as ERROR and WebView callback reached `EVALUATE_COMPLETED`; UI callback is not the failure.
- Root cause confirmed: pinned LSPatch v1.2 with `sigBypassLevel=2` installs a native `openat` hook redirecting reads from the patched APK path to cached publisher-origin APK. R3 preserved the correct raw path string, but Apksig's native file read was redirected; it verified the original publisher APK, not the CELIKOM wrapper. The pinned owner signer is not changed.
- R4 source fix checks installed package via system `PackageManager.hasSigningCertificate(PACKAGE, signerDigestBytes(), CERT_INPUT_SHA256)`, avoiding PackageInfo signer rewriting and the redirected APK path. The API checks system-verified signing history; signer rotation remains unauthorized. `ApkVerifier` and exact owner signer pin remain mandatory for downloaded OTA archive in `verifyArchive()`.
- R4 marker `A1498_R4_20261221`; versionCode remains `24025628`; same package and persistent signer; UPDATE_EXISTING only. Source commits: `265dd2e1e61e905ff426260b017ef7c704298fde`, then assertion-format correction `beaab61f40f83e6197b0eb9392d9b624b2900795`.
- Source-only/regression workflow 50788931217 — SUCCESS. Owner recovery validation workflow 50788931248 — SUCCESS. Python regression/scope gates and Java compilation against Android SDK 35 / Apksig passed. Build-only stage skipped; no APK artifact exists; no phone R4 test yet.
- R4 reserved output filename: `CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY-R4.apk`. A private build-only R4 on same versionCode 24025628 awaits separate owner confirmation.
- Public stable manifest 24025626 unchanged. VersionCode 24025629 not built or published. PR #158 remains Draft/unmerged. True OTA not achieved; current stable 24025626 is lower than installed 24025628, so R4 can validate system signer + HTTPS manifest check but cannot produce a newer OTA offer. A higher version and release/manifest update require separate approval.

## 21.12.2026 — A1-498 R3 raw-path verification recovery 24025628 (LATEST; HONOR 50 TEST PENDING)

- Source CI run 50781654824 — SUCCESS; full private recovery workflow 50781654834 — SUCCESS. APK source commit 2718d3b50b9f5480199adc23fb8bb40f164b5303; branch fix/android-a1-498-ota-check-diagnostics-20261221.
- Private GitHub Actions artifact ID 17429872692, name celikom-a1-498-24025628-owner-private-recovery. APK CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY.apk; package pro.celikom.yandex.nativeclonelab; versionCode 24025628; versionName 2025.10.4 #120.1gpr; size 72,536,102 bytes; SHA-256 62db9eacfc04aac5fd1c58bc2f497dc48db9e1097d912b1defb6d97ae1c746c6.
- Artifact ZIP SHA-256 2ac6d7d3f780dd9fdf6a019799c4e981bf3593a131b38c8ea948038f2b2728b0; size 52,659,976 bytes. ZIP extracted locally; all SHA256SUMS.txt entries PASS. Nested module DEX independently contains A1498_R3_20261221, BUILD_MARKER, PATH_RESULT, LSPPATCH_ORIGIN, APK_FILE_STATE, FEED_HTTP and Apksig classes. Build workflow verified package/version, persistent signer and UPDATE_EXISTING.
- Persistent owner signer SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf. Fresh install prohibited. Same versionCode and signer; no new version step.
- R2 device trace: raw system PackageManager paths are DATA_APP; only getCanonicalFile() classifies them as LSPATCH_ORIGIN. R2 rejected canonical path before APK_FILE_STATE/Apksig. R3 keeps raw absolute path as Apksig input, canonical path diagnostic-only; signer pin remains mandatory.
- R3 has not been installed/tested on HONOR 50 yet. Next: install artifact 17429872692 over current CELIKOM without uninstall/clear data; run one update check and save diagnostics. Inspect marker A1498_R3_20261221, APK_FILE_STATE, APKSIG, SIGNER_CHECK, FEED_HTTP and WEB_CALLBACK.
- Provenance: public_feed_changed=false, public_release=false, owner_phone_touched_by_ci=false, native_runtime_tested=false, ota_tested=false, audio/account/background/Stop-Start/My Wave tests=false. Public stable manifest 24025626 immutable; stable target 24025629 not built; PR #158 Draft/unmerged. A1-498 remains OPEN.

## 21.12.2026 — A1-498 R3 raw-path verification source checkpoint (SUPERSEDED BY LATEST ARTIFACT)

- R2 artifact 17428845813 was installed and tested on HONOR 50. Diagnostic `CELIKOM-A1-Diagnostics-1797848964309.txt` confirms marker A1498_R2_20261221 and working Bridge/dispatch/WebView callback.
- Device trace proves raw system IPackageManager paths are `DATA_APP`; `getCanonicalFile()` alone classifies them as `LSPATCH_ORIGIN`. R2 then rejected the canonical result before file-state/Apksig. Earlier interpretation that Binder itself returned LSPatch origin was incorrect.
- R3 source change: keep the raw absolute system-PM path as the Apksig input; only accept raw DATA_APP/EXPAND_APP; canonical path remains a diagnostic observation and cannot cause rejection. The direct Apksig signer check and pinned signer remain mandatory. No signer bypass or trust relaxation.
- Marker A1498_R3_20261221. Same package, versionCode 24025628, same persistent owner signer, UPDATE_EXISTING only. Audio core, account logic, stable manifest 24025626 and public release remain untouched.
- This earlier R3 source checkpoint was superseded by the completed source/build workflow 50781654834 and artifact 17429872692, recorded in the latest ledger entry above.
- Next: source CI PASS, then a dedicated `[build-only-a1-498]` trigger commit, full private recovery build, artifact ZIP/SHA/signature/DEX verification. Do not send R3 until all checks pass. No OTA success yet.

## 21.12.2026 — A1-498 same-version diagnostic recovery 24025628 R2 (HONOR 50 TESTED; CANONICALIZATION FALSE REJECTION)

- Full private recovery workflow 50778188374 — SUCCESS; source-only/regression workflow 50778188619 — SUCCESS; owner recovery validate — SUCCESS. APK source commit 028b42b48eeed98c04b6a831a0835e57caf7e52c; branch remains fix/android-a1-498-ota-check-diagnostics-20261221.
- Private GitHub Actions artifact ID 17428845813, name celikom-a1-498-24025628-owner-private-recovery. APK CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY.apk; package pro.celikom.yandex.nativeclonelab; versionCode 24025628; versionName 2025.10.4 #120.1gpr; size 72,536,102 bytes; SHA-256 0b1970f59311db72a840d8567c34197397cdef9e1bba5b983b0da118c86422b.
- Persistent owner signer SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf; signer verified; UPDATE_EXISTING; fresh install prohibited. Artifact ZIP downloaded; all SHA256SUMS.txt entries PASS. Nested owner module APK DEX independently inspected: A1498_R2_20261221, BUILD_MARKER, PATH_RESULT, LSPPATCH_ORIGIN, APK_FILE_STATE, FEED_HTTP, NativeOwnerUpdateCenter and diagnostic sink method names are present.
- R2 is diagnostic-only: no new APK path selection, signer logic, audio code or stable manifest changes. It adds a unique marker and exportable OTA stages for process/system Binder path classes, raw/canonical sourceDir/publicSourceDir, APK file state, Apksig, HTTP, Bridge and native callback. No raw paths, URL, signer fingerprint, account or response body are recorded.
- Previous R1 artifact 17424582679 (SHA 1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922) was installed and tested on HONOR 50; U01-APK-SOURCE remained. The previous statement that LSPatch origin path was the complete device root cause is withdrawn: process path rewriting is confirmed in LSPatch source, but the persistent runtime failure remains unexplained. The latest owner diagnostic file had versionCode 24025628 but no OTA events because previous updater logs went only to Logcat.
- R2 device test completed: U01-APK-SOURCE remains because code rejected the canonicalized path. The diagnostic proved raw system PackageManager paths are DATA_APP and canonicalized paths become LSPATCH_ORIGIN. Do not reinstall R2; R3 corrects this false rejection.
- Approved chain remains 24025628 private recovery → 24025629 stable. Public stable manifest 24025626 remains immutable; no public release, no stable build and no OTA. PR #158 remains Draft/unmerged. A1-498 stays OPEN until actual in-app OTA and owner device QA.

## 21.12.2026 — A1-498 same-version recovery 24025628 R1 (HISTORICAL; HONOR 50 RETEST FAILED)

- Latest workflow [50770744045](https://github.com/manufact-test/nomusic/actions/runs/50770744045) — **SUCCESS**; source commit `f9ea9df1635d41d3c69d4185c0fc353e94841bc5`; private Actions Artifact ID `17424582679`, name `celikom-a1-498-24025628-owner-private-recovery`.
- APK `CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025628`; versionName `2025.10.4 #120.1gpr`; size `72,536,102` bytes; SHA-256 `1a3dce1472da1ee23f2d0d44cfeed44e775df13d38bb53e6da5a2f5e4cbac922`.
- Persistent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; signer verified; `UPDATE_EXISTING`; fresh install prohibited.
- LSPatch v1.2 process-path rewrite is confirmed, but it does not explain the persistent U01 after direct Binder lookup. Owner retested R1 artifact 17424582679 and still saw U01-APK-SOURCE; the true device-side runtime cause remains unresolved. R2 adds diagnostics only and does not change path selection or signer logic.
- `HiddenApiBypass 6.2` required compileSdk 37 and failed against the project SDK 35 in run [50769568690](https://github.com/manufact-test/nomusic/actions/runs/50769568690); no APK was created. Version 6.1 is compatible with SDK 35.
- Source-only/regression CI [50770744051](https://github.com/manufact-test/nomusic/actions/runs/50770744051) — **SUCCESS**. Module DEX assertions confirm `com/android/apksig/ApkVerifier`, `getSignerCertificates`, and `org/lsposed/hiddenapibypass/HiddenApiBypass` packaged. CI confirms package/version/signer/hash, artifact ZIP and checksum manifest.
- Artifact ZIP was downloaded and locally checked: APK SHA matches provenance; all four `SHA256SUMS.txt` entries PASS.
- `owner_phone_touched=false`; native runtime, OTA, account/data preservation, audio, Stop/Start, «Моя волна» and background are **NOT TESTED**. Public stable manifest remains 24025626; no public release or manifest mutation. This latest artifact supersedes the earlier same-version 24025628 artifact ID `17422787224` (SHA `7b322eaadd71bb4d2abd487a90e88a2f9cff31e4fff31546c3e55636e3394898`).
- This historical next step was performed for R1 and failed with U01-APK-SOURCE. Current owner test is R2 artifact 17428845813, described in the latest ledger entry above.

## 21.12.2026 — A1-498 private recovery 24025628 initial build (SUPERSEDED BY LATEST SAME-VERSION ARTIFACT)

- Workflow [50764766621](https://github.com/manufact-test/nomusic/actions/runs/50764766621) — **SUCCESS**. Source commit `c3a4a03207fab595380f39fcca65347a9179843f`; private Actions Artifact ID `17422787224`, name `celikom-a1-498-24025628-owner-private-recovery`.
- APK: `CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025628`; versionName `2025.10.4 #120.1gpr`; size `72,527,910` bytes; SHA-256 `7b322eaadd71bb4d2abd487a90e88a2f9cff31e4fff31546c3e55636e3394898`.
- Signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; signer provenance `PERSISTENT_OWNER_SIGNER`; signer verified; install mode `UPDATE_EXISTING`; fresh install unauthorized. Owner and installed-compatibility expected fingerprints now use the same verified owner certificate variable.
- Native module DEX contains `com/android/apksig/ApkVerifier`, `getSignerCertificates`, native updater, WebPanel and diagnostic strings. APK signature/package/version/size/hash, artifact ZIP and SHA256SUMS verified by CI; local ZIP test and APK SHA recheck PASS.
- No owner phone touched by CI. Native runtime, OTA, account/data retention, audio, Stop/Start, «Моя волна» and background are **NOT TESTED**. Public stable manifest remains 24025626; no public release or manifest mutation. Next stable target remains 24025629 after HONOR 50 recovery test and separate release approval.

## 21.12.2026 — A1-498 24025628 first build attempt safely blocked by mismatched configured fingerprint

- Workflow [50763301732](https://github.com/manufact-test/nomusic/actions/runs/50763301732): exact-scope gate, regression tests, pinned XAPK SHA, native module build and DEX packaging of `ApkVerifier` all PASS.
- APK export did not occur. Builder correctly stopped at `OWNER_INSTALL_MODE_NOT_AUTHORIZED` because `CELIKOM_A1_OWNER_CERT_SHA256` was `048d76e1…8427c…`, while repository variable `CELIKOM_A1_INSTALLED_CERT_SHA256` was mistyped as `048d76e1…8428c…`. This was a configuration mismatch, not a certificate mismatch in a produced APK; no APK was signed/exported, no artifact uploaded, no public feed changed.
- Corrective workflow uses `vars.CELIKOM_A1_OWNER_CERT_SHA256` for both expected values, preserving exact same-signer UPDATE_EXISTING enforcement. Retry must pass all gates before artifact is delivered.

## 21.12.2026 — A1-498 next private recovery approved: 24025628 → stable 24025629

- Пользователь подтвердил, что установил последнюю переданную recovery APK 24025627; U01-CERT screenshot является результатом этой сборки. Не запрашивать повторно установленную версию.
- Root cause U01-CERT доказан: LSPatch level-2 подменяет signer-поля PackageManager; direct Apksig source fix and source CI/owner validation PASS.
- **Approved next version chain:** private recovery `24025628` (artifact label `428`) → next stable `24025629`. Build-only workflow must remain owner-private Actions Artifact, UPDATE_EXISTING, same package and persistent signer. No fresh install, uninstall, clear data or public release.
- Live stable feed stays at immutable `24025626`; do not change manifest or generic APK. After recovery is tested, stable 24025629 requires a separate release approval and real HONOR 50 OTA QA.

## 21.12.2026 — A1-498 U01-CERT diagnosed; direct APK verifier fix in source

- Before recovery, HONOR 50 had CELIKOM 24025625. Public stable feed remains 24025626 (already published, immutable). Browser screenshot on HONOR confirms manifest JSON loads over HTTPS and contains expected 24025626/package/signer/SHA/size.
- User screenshot now shows A1-498 diagnostic UI message **U01-CERT**: «Сертификат установленного CELIKOM не совпадает с ожидаемым». This proves the diagnostic code and native callback reach the UI. The screenshot does not display versionCode; confirm Android App info before recording 24025627 as the exact installed version. The panel also says «Аккаунт · подключён», which is a positive sign but not full data-preservation acceptance.
- U01-CERT is a **false positive in the old signer-reading method**, not evidence that the recovery APK was signed incorrectly. Current wrapper uses LSPatch compatibility level 2 (`-l 2`, config `sigBypassLevel=2`). Pinned LSPatch `SigBypass.java` hooks `getPackageInfo()` and `getPackageArchiveInfo()`, replacing PackageInfo signer fields with the original nested publisher certificate. Old `ensureSigner()` compared that spoofed signer to CELIKOM outer signer `048d76e1…`; the same problem existed in the downloaded archive signer check.
- A1-498 original source fix: direct APK signature verification via `com.android.apksig.ApkVerifier` from pinned Android SDK Build Tools 35.0.0 `lib/apksigner.jar`. The initial installed outer APK path lookup used `PackageManager.getApplicationInfo(PACKAGE,0).sourceDir`, but on HONOR 50 that returned LSPatch's `cache/lspatch/origin` path and was superseded by direct system `IPackageManager` Binder lookup + `HiddenApiBypass 6.1` in the latest same-version recovery. Downloaded staging APK remains verified directly from bytes. Do not disable LSPatch compatibility or weaken cryptographic signer verification.
- Source-only CI [50760657129](https://github.com/manufact-test/nomusic/actions/runs/50760657129) SUCCESS: 15 regression tests, scope/audio freeze and Java compile against SDK apksigner.jar. Owner validation [50760703397](https://github.com/manufact-test/nomusic/actions/runs/50760703397) SUCCESS. Full module DEX packaging/runtime remains pending until approved private recovery build.
- Current source branch: `fix/android-a1-498-ota-check-diagnostics-20261221`. Corrected recovery APK has **not** been built.
- **24025627 signed recovery artifact already built:** workflow [50754473174](https://github.com/manufact-test/nomusic/actions/runs/50754473174) SUCCESS; private Actions Artifact ID `17417838807`, name `celikom-a1-498-24025627-owner-private-recovery`. APK `CELIKOM-A1-498-24025627-OTA-DIAGNOSTIC-RECOVERY.apk`, package `pro.celikom.yandex.nativeclonelab`, versionName `2025.10.4 #120.1gpr`, size `72,101,926` bytes, APK signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, APK SHA-256 `2c39803f05e844971663722ed10dfa43c4baa8247ec389d92423332d5305f6fb`.
- Build CI verified the signed APK and artifact checksums. Important provenance clarification: `CELIKOM_A1_INSTALLED_CERT_SHA256` / `owner_apk_installed_cert_sha256` in the previous workflow were configured expected-signer values, **not a live read from HONOR 50**. Do not describe that field as device-side certificate verification. Actual Android PackageInstaller update compatibility is enforced by the OS at install time.
- Previous owner-approved version sequence was `24025627` private recovery → `24025628` stable. If 24025627 is now installed, corrected recovery must use a higher versionCode. Proposed revised sequence: **24025628 private recovery → 24025629 stable**. This sequence is pending owner approval; do not modify builder allowlists or build a new APK until approved.
- No real OTA has completed. No stable manifest change, no public promotion, no rebuild/overwrite of immutable 24025626. PR #158 remains Draft/unmerged. Android MAIN/GOLD 24025620 unchanged. A1-497/A1-498 remain OPEN until corrected in-app OTA and device QA.
- Required QA after actual OTA: account/data retention, playback, Stop/Start, «Моя волна» and background operation.

## 21.12.2026 — A1-497: GitHub owner approval + Floki Android stable RELEASED; HONOR 50 OTA still pending

- **Published live Android stable versionCode 24025626** after actual GitHub protected owner approval. Approval run [50684355573](https://github.com/manufact-test/nomusic/actions/runs/50684355573) SUCCESS; reviewer `manufact-test`, environment `android-stable-production`. Exact approved marker on `main`: `.github/release/android-a1-customer-stable.json`; approval source run `50672518214`, source commit `06369db6f999e1c9eec37309dd74d5b6e779b06f`.
- **Root production publication SUCCESS:** [50685089085](https://github.com/manufact-test/nomusic/actions/runs/50685089085). Installed independently tested root verifier Git blob `dcd5420d5470c254f584adefdb50863847f83422`. Root checked original owner-only HTTPS receipt, signer/package/source, authenticated real GitHub approval and exact marker, then published one stable feed and two identical public APK URLs. External HTTPS download SHA-256 verified for immutable + generic paths, size 72,097,830 bytes, SHA `7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78`. Published feed: `https://celikom.com/updates/android/a1-stable.json`; generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. Prepublication feed was 404 and owner APK without credentials 401; no rebuild or signing.
- Restored the pre-existing non-Android Floki administrative maintenance request after publication; [50685187329](https://github.com/manufact-test/nomusic/actions/runs/50685187329) SUCCESS. Android environment configuration audit [50683832743](https://github.com/manufact-test/nomusic/actions/runs/50683832743) SUCCESS. Protected-marker failure in run `50683904616` (`wanted` assignment bug) was fixed; recovery regression and 25 offline tests PASS [50684978436](https://github.com/manufact-test/nomusic/actions/runs/50684978436).
- **NOT YET ACCEPTED ON DEVICE:** HONOR 50 was on `24025625`; user must use in-app `Обновления → Проверить обновления → Скачать и установить` to validate actual OTA `24025625 → 24025626`, keeping account/data intact; then verify CELIKOM/original audio, Stop/Start, «Мою волну» and background behavior. No manual target install. Until user confirms real phone QA, **A1-497 remains open, draft PR #158 remains unmerged, and Android MAIN/GOLD 24025620 remains unchanged.**
- Windows pipeline, music substitution and app account code untouched by this release transport.

## 21.12.2026 — A1-497 SERVER CHECKPOINT / 24025626 OTA TARGET (PUBLIC NO-GO)

Accepted MAIN/GOLD Android 24025620; HONOR50 установлена 24025625, target 24025626 вручную НЕ ставить. Подписанная target APK неизменна: build run 50672518214, source commit 06369db6f999e1c9eec37309dd74d5b6e779b06f, artifact 17384643751, independent verify 50673347992, package pro.celikom.yandex.nativeclonelab, signer SHA256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf, size 72097830, APK SHA256 7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78.

APK не пересобирали, музыкальную систему не меняли. Только серверные gate fixes: mirror-sync PASS, root consumer updated blob 02a9415ab2c1d7456a13f6f50191ef40133adf03 и root HTTPS owner receipt PASS (50681965188), authenticated GitHub Actions API PASS (50681617804, 50681687908), offline root/protected approval 23 tests PASS (50681856849). До GO public Android feed 404, manual owner no-auth 401, Windows stable 200.

НЕ ВЫПУЩЕНО: GitHub protected environment android-stable-production отсутствует (HTTP 404); promotion request отсутствует; owner Approve and deploy не было, public APK/OTA не опубликованы; реальное HONOR50 OTA 24025625 -> 24025626 не выполнялось. PR #158 Draft, main Android accepted 24025620 не менялся. После конфигурации environment следующий шаг — exact signed no-rebuild promotion с единственным owner approval.

---
# CELIKOM Android — непрерывный журнал версий, изменений и откатов

## АКТУАЛЬНО НА 20.12.2026: A1-497 / 24025625 — владелец установил исправленную тестовую APK, OTA ещё НЕ подключён
**Текущая MAIN/GOLD остаётся 24025620** (owner-approved). У владельца на HONOR 50 — **тестовая 24025625**, успешно установленная поверх предыдущей. Он подтвердил, что приложение и обычная кнопка «Обновления» выглядят нормально, а сообщение «пока не готово» ожидаемо. Это PRELIMINARY UI/INSTALL GO, **не** успешный реальный OTA, не полный audio-regression GO и не разрешение на публичный релиз.

**24025625:** source commit `7247e8676ff50e56be699b326f5c5cc898ec4220`, branch `feature/android-main-update-center-20261220`, build run `50670239400` SUCCESS, ZIP artifact `17383488280`, APK SHA-256 `88b66319e9c9b4fe012416e3231ca6d7166043125f93577bf013abf7a0e84721`, size 72097830 B, installer `UPDATE_EXISTING`, package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `50670270469` source UI/security CI SUCCESS. Artifact ZIP и отдельно скачанная тестовая APK дают одинаковые exact bytes/hash и совпадают с `BUILD-PROVENANCE.json`.

**Изменение относительно 24025623/24025624:** полностью убраны приватные/test обновления, ввод логина и пароля из Android Update Center. Теперь единственный stable endpoint `/updates/android/a1-stable.json`; отдельные тестовые APK скачиваются вручную. Исходники: `NativeOwnerUpdateCenter.java` и `NativeCelikomWebPanel.java`; version allowlist, `a1_497_prebuild_gate.py`, single-channel regression test и owner-private build workflow. Аудио/StopStart/база не менялись. Source-safe revert — вернуть предыдущий commit/ветку или точный принятой 24025620 для сборки с **новым повышенным** versionCode; обычный downgrade установленного Android поверх более нового невозможен без потери данных.

**Следующая одна работа:** подключить сайт + серверный protected stable promotion и доказать реальный `24025625 → >24025625` OTA с **одним owner GitHub approval**. Не использовать закрытый in-app OTA 24025623→24025624, который владелец явно отменил; старый stage selector 24025624 требует правки до деплоя. Полное [ДЗ A1-497](CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md), [root/QA runbook](CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md). Production НЕ выпускали; PR #158 draft, main не менялся.

---


## АКТУАЛЬНО НА 20.12.2026: A1-496 / 24025621 — предварительно принята владельцем, OTA НЕ закрыт
**Читать прежде исторических «АКТУАЛЬНО», GOLDEN и BETA ниже.** MAIN/GOLD Android: owner-approved A1-495 **24025620**, main promotion checkpoint `1426f28f42dc5dfd0e06289ce752ad2d208d573e`, accepted APK SHA256 `aefec8953c449bbc8d1d61b55bb31e903b7e03bf856fc147915daf744781d1ee`. Rollback/main source: exact signed original `912db04859785b414d94b40e32ced8d468d28e3a`, repo archive branch `archive/android-a1-495-v24025620-owner-accepted-source-20261220`. Системное понижение versionCode поверх более новой сборки невозможно — это история безопасности, не готовая OTA rollback-функция.

**A1-496 owner test:** `feature/android-main-update-center-20261220`, exact binary source `65e67baae514c8f249a88449403dc54b30d01d00`, versionCode `24025621`, `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING`, signer cert SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; [private workflow 50660908059](https://github.com/manufact-test/nomusic/actions/runs/50660908059) SUCCESS, artifact `17380093961`, APK `CELIKOM-A1-496-24025621-UPDATE-CENTER-OWNER-CANDIDATE.apk`, 72097830 bytes, SHA256 `68ea84ca3d4317a18674bb4b44c371f2038676a3542d24999d339cd18eb6c2f5`. Изменённый механизм: только isolated `NativeOwnerUpdateCenter.java`, guarded Update Center UI в `NativeCelikomWebPanel.java`, scoped `REQUEST_INSTALL_PACKAGES`/owner builder, новая проверка/частный workflow. В нём HTTPS feed check → DownloadManager → SHA/size/signer/package/version → системная установка с подтверждением. Аудио/StopStart/песни и активная MAIN 24025620 не менялись. Source/tests CI PASS, **runtime Redroid не пройден (инфраструктурная проблема)**. Владелец установил APK поверх на HONOR 50 и подтвердил «вроде ок, вроде всё работает»; не проводил реальный следующий APK download/install через Update Center. Неподключённый stable feed вызывает ожидаемую ошибку проверки.

**Следующая единая задача:** довести Update Center + Android APK с сайта CELIKOM с admin-only test и protected stable promotion после одного owner GitHub approval. **Нельзя публиковать 24025621 публично автоматически.** Полное [ДЗ A1-497](CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md). Сохранять эту историческую версию и SHA; новый OTA update только с `versionCode>24025621`, той же подписью и проверкой реального устройства.

---


**Назначение:** перед каждой APK фиксировать исходный коммит, номер версии, затронутые механизмы, реальные проверки и точный способ отката. Этот документ сохраняется в GitHub, редактируется **в той же ветке, что код конкретной APK**, и дополняется, а не переписывает историю. Не путать `CI PASS` с подтверждением звука на HONOR 50.

## Правило для ВСЕХ следующих чатов — без исключений

**Каждый чат обязан вести ЭТОТ ОДИН постоянный журнал.** Новая APK без новой версии в журнале = задача не выполнена. Для каждой сборки отдельная запись: исходные `branch + full SHA + versionCode`; **точные пути, методы, события и механизмы «было → стало»**, что оставлено нетронутым, независимый diff, чем риск отличается от GOLDEN, как откатить **всю** сборку (включая manifest, host Dex, CI workflow и packer); реальный `source_commit` *из CI provenance*, signer и APK SHA-256, GitHub run + artifact, update-only установка, тесты (каждый отдельно), результаты владельца и GO/NO-GO. Документировать **до сборки**, уточнять после CI, закрывать после телефонной приёмки. Не подменять одобренные исторические записи и не выдавать зелёную сборку за рабочий звук.

**Только единый штатный Яндекс-плеер:** Stop = оригинал, Start = CELIKOM; без второго/отдельного плеера, двух выходов, отдельного приложения, VPN-обходов. Комбинированная Start+Stop APK, а не разные версии под кнопки. GOLDEN v24025593 защищён; разрешён только `UPDATE_EXISTING` с постоянной подписью и сохранением пользовательских данных. Старая APK может иметь меньший versionCode; обычное переустановление поверх нового тогда не равнозначно безопасному откату. 

**АКТУАЛЬНО НА 20.12.2026:** установленная тестовая **v24025606** существует, приватная owner-signed APK собрана из **`be6cc6dce0892acc8a96a43faab969100c956c49`**, GitHub run **50536499441**, artifact **17329127450**. После полного START→STOP→START цикла на HONOR 50 первые проверенные песни и «2010» прозвучали правильно, однако прежний редкий сбой «2010» после Stop **не доказан устранённым на всех запусках**. **Текущее исполнительное ДЗ следующему чату:** [A1-481-COMBINED-UI-FORENSIC-STOP-START-HANDOFF-20261220.md](A1-481-COMBINED-UI-FORENSIC-STOP-START-HANDOFF-20261220.md) — пять UI-фиксов и ограниченная диагностика first-launch/Stop/Start, одна следующая приватная APK. Исторический [A1-480 handoff](A1-480-SINGLE-YANDEX-PLAYER-STOP-START-HANDOFF-20261219.md) не использовать как текущее состояние. **v24025605 была неуспешной внутренней попыткой сборки, не выдана пользователю; v24025606 — подтверждённый CI artifact, но не глобальный акустический GO.**

## Неизменные точки восстановления

- **GOLDEN аудио:** v24025593, commit `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Не перезаписывать.
- **Последний установленный Stop/Start эксперимент до A1-479:** v24025603, ветка `experiment/android-a1-478-stop-dto-revoke-v24025603-20261219`, базовый commit `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1`. На HONOR 50 акустически **NO-GO**: Stop продолжал играть CELIKOM несколько переключений, Start сначала играл оригинал и только позднее CELIKOM, «2010» иногда зависала.
- **Проверенный Start restart helper:** сохранять без изменения PID-верификации, собственного отдельного процесса, nonce, одноразового token и recovery-пути. Подписывать тем же постоянным ключом для UPDATE_EXISTING.
- **Принцип отката:** на отдельную безопасную ветку брать **код конкретного коммита** (не только versionCode и не только APK). Не подменять успешно работающий GOLDEN поверх новых экспериментов.
- **Нельзя считать откатом:** изменение UI-флага без восстановления соответствующих Java-файлов, host helper, манифеста и сборочного workflow.

## История известных аудио-сборок

| Версия | Основа / ветка | Известные изменения и исход | Статус на телефоне |
|---|---|---|---|
| 24025593 | `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` | GOLDEN — работающая CELIKOM FileInfo-подмена и оригинальное воспроизведение Яндекса | GOLDEN, не менять |
| 24025596 / A1-471 | `experiment/android-a1-471-switch-diagnostic-v24025596-20261219` | По закреплённому CI-списку: диагностика режимов, начало экспериментальной линии own restart | Исторический эксперимент; акустический GO не подтверждён |
| 24025598 / A1-472 | `experiment/android-a1-472-switch-restart-forensics-v24025598-20261219` | Диагностика доказательства фактического завершения процесса, helper ACK и проверка PID | Исторический эксперимент, не GOLDEN |
| 24025600 / A1-474 | `experiment/android-a1-474-framework-activity-restart-v24025600-20261219` | Совместимый системный `android.app.Activity` helper вместо недоступного Android runtime собственного класса | Исторический эксперимент, требует телефонной приёмки |
| 24025602 / A1-476 | `experiment/android-a1-476-convergence-source-proof-v24025602-20261219` | Верификация сходимости режима и чтения источника после переключения | NO-GO по Stop/Start |
| 24025603 / A1-477 | `experiment/android-a1-477-source-read-export-v24025603-20261219` | Выгрузка первых source-read свидетельств после restart | Stop/Start не прошли |
| 24025603 / A1-478 | `experiment/android-a1-478-stop-dto-revoke-v24025603-20261219`, `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1` | Restore только собственных уже изменённых DTO на Stop; добавлена диагностика, нет вмешательства в текущий Exo source | **NO-GO** (подтверждено) |
| **24025604 / A1-479** | `experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219`; APK source `d46c52eb596ace7f8b0ddcede789cf4580443a0a` | Stop+Start перезапуск, ранний одноразовый Start bootstrap, перепроверка сервера, guards mode/nonce/generation/TTL; аудиоплеер и cache path не менялись | **NO-GO на HONOR 50: обе кнопки меняют звук только после многих песен, «2010» продолжает запаздывать** |

**Важно:** промежуточные номера, не подтверждённые установленными APK и коммитами, не выдумывать. Для каждого нового номера отныне отдельная запись и diff в GitHub; если понадобится полный ретроспективный реестр, восстанавливать только из signed build provenance + Git history.

## Кандидат A1-479 / 24025604

**База:** A1-478, source commit `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1`.

**Причина:** поздний Start `onActivityResumed` оставляет окно, когда FileInfo готовится с выключенным CELIKOM. Stop не уничтожает подготовленные в памяти CELIKOM sources. Локальный restart без ранней подготовки недостаточен.

**Фактически изменённые механизмы в source (телефон не проверялся):**
1. `CelikomOwnedRestartRequest`: сохранять `START/STOP`, nonce, generation и timestamp только для явно запрошенного режима; helper должен отсеивать неверный mode/generation.
2. `CelikomRestartTrampolineActivity`: reuse verified launcher/PID helper; без доступа к данным/очереди/Яндекс decoder; одноразовый переход.
3. `ExitCallsiteWitness`: до оригинального `Application.onCreate` восстановить STOP или авторизованный краткоживущий START из app-private handoff; сетевые действия запрещены в startup hook.
4. `NativeOwnerControlPlane`: отдельный локальный bootstrap с разрешением, **полученным сервером до restart**; фоновая повторная проверка не должна открывать старый generation; при отрицательной проверке fail-closed.
5. Никаких изменений в GOLDEN FileInfo patch, Cipher/PCM, `SOURCE_FIRST_BATCH_READ_ONLY`, стороннем кеше, пользовательских данных, очереди, чужих процессах.
6. Тесты: одноразовость, expiration, mode mismatch, Stop→Start→Stop, callback generation, сборка настоящего модуля; первая песня и «2010» подтверждаются **только прослушиванием HONOR 50**.

**Реальные Java-изменения:** `ExitCallsiteWitness.java` (ранняя инициализация, фактический framework helper, Stop restart, server recheck callback), `NativeOwnerControlPlane.java` (локальный ранний enable только по lease, 20с deadline, асинхронный server recheck), `CelikomOwnedRestartRequest.java` (mode/generation/nonce/commit), `CelikomRestartTrampolineActivity.java` (согласованная защита сохранённого host компонента), новая `CelikomModeBootstrapLease.java`. Изменён packer branch-lock только для v24025604. Добавлены отдельные JUnit/JVM и source tests, отдельный private CI. **Не изменены:** `CelikoFileInfoResponsePatcher`, Cipher, renderer, GOLDEN source-first gate, vendor XAPK, другие приложения.

**Проверка фактического helper:** обнаружено, что используемый на HONOR 50 A1-474 helper живёт в `ExitCallsiteWitness.onOwnFrameworkHelperCreated / performOwnFrameworkHelperRestart`, а не только в `CelikomRestartTrampolineActivity`. Добавлен явный mode/generation/TTL guard непосредственно в этот путь и отдельное CI-утверждение. Не выдавать защиту host DEX за достаточную.

**Отключённые устаревшие CI-контракты:** A1-470/472/474/477/478 неизменности `NativeOwnerControlPlane` или Start-only helper больше не подходят новой задаче. Вместо них A1-479 byte-for-byte проверка неизменности девяти GOLDEN аудио-классов, точная whitelist проверка всех изменённых source файлов, JVM lease и прежние независимые DTO/read/UI/ABI тесты. Это явное осознанное изменение тестовой стратегии, а не незаметное удаление ошибок.

**Критический остаточный риск:** перед ранним hook могут запуститься ContentProviders; даже при раннем `enabled=true` `grantForFileInfoResponse` не ждёт разрешения на main thread. Поэтому ни исходный код, ни успешная CI не доказывают мгновенно правильное аудио после первой песни. Проверить на HONOR 50.

**Diff:** `https://github.com/manufact-test/nomusic/compare/9e6a8368dc8958ba25e91a69d39a7fe65ea398b1...experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219`.

**APK SHA-256, CI run, signer и телефонная приёмка:** заполнять только после фактического результата. Нельзя ставить PASS заранее.

## Ежеверсионная запись (шаблон для новых APK)

```text
Версия / task:
База (commit / версия):
Новый commit / branch:
Что поменялось по файлам:
Что оставили без изменений:
Регрессии относительно GOLDEN:
JVM/static/source compile:
CI run / APK artifact URL:
APK SHA-256 / сертификат:
UPDATE_EXISTING или Fresh:
HONOR 50 Stop первые 3 песни:
HONOR 50 Start первые 3 песни:
«2010» первая/повторная загрузка:
Решение GO / NO-GO:
Точный rollback commit и список файлов:
```

## Сборка-кандидат 24025604 — контрольная запись

- **Заказана:** одна приватная подписанная APK `CELIKOM-A1-479-24025604-EARLY-STOP-START.apk`, UPDATE_EXISTING, только для владельца.
- **CI:** `.github/workflows/android-a1-479-early-mode-bootstrap-private.yml`, запуск из коммита с меткой `[build-only-a1-479]`.
- **Проверки:** исходные тесты и signing/manifest/build provenance обязаны завершиться до выдачи APK; телефонный звук не проверен до установки.
- **GitHub artifact, хеш и статус:** взять из *реально выполненного* run и `BUILD-PROVENANCE.json`/ `SHA256SUMS.txt`, не проставлять заранее.
- **Возврат к предыдущему коду:** `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1`. К аудио GOLDEN: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

## ФАКТИЧЕСКИ СОБРАННАЯ APK 24025604 — проверено 19.12.2026

- **Исходный коммит, вошедший в APK:** `d46c52eb596ace7f8b0ddcede789cf4580443a0a` (ветка `experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219`). Не путать с более поздними правками самого журнала: они в APK не входят.
- **GitHub Actions:** [run #50528025076](https://github.com/manufact-test/nomusic/actions/runs/50528025076), оба задания `validate-private-target-generators` и `build-and-deliver` завершены **success**.
- **Артефакт:** ID `17325534246`, `celikom-a1-479-24025604-early-mode-private`.
- **Точный файл APK:** `CELIKOM-A1-479-24025604-EARLY-STOP-START.apk`, 72 056 870 байт.
- **APK SHA-256:** `693e4e7e807e11ca9a6691d50982f9fe88210da1aca63cd8801946414c1c13fe`. Проверен повторным локальным хешированием файла из ZIP; совпал с `SHA256SUMS.txt` и `BUILD-PROVENANCE.json`.
- **Постоянный сертификат владельца SHA-256:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; CI проверил соответствие установленному ключу.
- **Режим установки:** только **UPDATE_EXISTING**; никакого удаления приложения, очистки данных, обновления других устройств или публикации.
- **Состав архива:** один APK + `SHA256SUMS.txt` + `BUILD-PROVENANCE.json` + русская инструкция.
- **CI результат:** signed APK/package/provenance PASS. **Android runtime NOT TESTED; HONOR 50 audio NOT TESTED.** Статус устройства и акустический GO не объявлять до пользовательской проверки.
- **Контрольный эксперимент на HONOR 50:** Stop → приложение перезапускается → первые три новые песни звучат оригиналом; Start → снова перезапуск → первые три песни звучат CELIKOM; «2010» первая и повторная загрузка; отсутствие тишины, случайных 403, сломанной очереди.
- **Откат по коду:** `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1` (предшествующий A1-478) или `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` (GOLDEN аудио). Для отката установленной версии обязателен безопасный update/migration с подходящим versionCode, без удаления данных.

## Итог приёмки 24025604 — 19.12.2026 (после установки на HONOR 50)

**РЕАЛЬНЫЙ РЕЗУЛЬТАТ: NO-GO.** Хозяин подтвердил, что переключение звука у Stop и Start остаётся медленным: после многих песен, а «2010» требует ещё нескольких дополнительных переключений и повторного возвращения. Наличие успешной CI-сборки не отменяет акустического провала.

**Что конкретно доказано:** Stop перевёл свежий MAIN pid `7684` в `STOP enabled=NO`; Start перевёл новый MAIN pid `8806` в `START`; ранний `EARLY_START_READY` и `SERVER_RECHECK VERIFIED` присутствуют **до и после старта приложения соответственно**. Режимы и перезапуски работают. Причина запаздывания не в одном лишь позднем включении флага.

**Неисправленный механизм:** некоторые `DTO_PATCH=APPLIED` не доходят до однозначно привязанного декодера; в новой диагностике есть `CIPHER_MARKER_INIT=AMBIGUOUS_PATCHED_TRACKS`, `JOIN_EXACT/KIND_UNKNOWN`, `JOIN_UNBOUND/KIND_CELIKOM`. Для «2010» источник отмечен `TARGET_2010=MULTIPLE_SESSIONS`, первый open `DEFERRED_ADMISSION_REJECTED` / `ORIGINAL_OPEN_RETURNED`, `SOURCE_REF_AT_EXPORT=WEAK_LOST`; прямой трековый ключ к `RESOLVE NOT_FOUND` не подтверждён.

**Запрет дальнейших бессистемных версий:** не делать 24025605 за счёт одних перезапусков, таймаутов, флагов, prefetch и массового очищения кеша. История A1-477/478/479 показывает, что источник/декодер и persistent cache/Yandex queue не принадлежат нынешнему режимному переключателю.

**Архив детального результата:** [A1-479-HONOR50-24025604-ACOUSTIC-NO-GO-20261219.md](A1-479-HONOR50-24025604-ACOUSTIC-NO-GO-20261219.md). Вся программа проверок, APK SHA256 и rollback SHA выше остаются неизменными. Никакой новой APK по этому отчёту не выпущено.

**Следующая ветка должна решать именно владение аудиоисточником в обоих режимах**, с точной связью TrackID + edition + queue + period + DataSource + decode и независимыми cache keys, а не переименовывать предыдущий эксперимент. Ранее предлагаемая архитектура собственного playback session в 24025604 **не была реализована**.

## Передача A1-480 следующему чату — документация, NO APK

- **Что сделано на этой передаче:** проанализирован подтверждённый акустический NO-GO v24025604, создан исполнимый документ A1-480, формализован обязательный журнал каждой будущей версии, уточнён запрет второго плеера; код Android, подписанные артефакты и версионные номера **НЕ изменены**.
- **Новый аудиофикс:** НЕ реализован. **Новая APK:** НЕТ. **Новый versionCode:** НЕ назначен.
- **Точный базовый установленный код:** `d46c52eb596ace7f8b0ddcede789cf4580443a0a` (v24025604); последующие docs-only коммиты в ветке не входят в ту APK.
- **Задача:** найти доказанную связь selected track/edition → current source/period → FileInfo/grant → DataSource/open/read → codec внутри единственного плеера Яндекса; выяснить причины STOP stale output и особенность «2010», только затем реализовать симметричный Stop/Start.
- **Ссылка:** [A1-480 handoff](A1-480-SINGLE-YANDEX-PLAYER-STOP-START-HANDOFF-20261219.md). Следующий чат сначала читает этот документ и ledger, затем работает в отдельной ветке.


## A1-480 — Android-загрузка: реализованная ветка до APK (NO APK, 19.12.2026)

**Статус:** только код и проверки, **APK не выпускалась**, новый versionCode **не назначен**. Stop/Start **не исправлены**; акустический GO невозможен без испытания на HONOR 50. Не выдавать результат этих UI-правок за исправленное аудио.

**Полная исходная база:** документированная HEAD A1-479 branch `experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219` commit `6827056e0b4d5e92d2874aa9c08c267739d6ccf8` (включает docs-only после сборки). **Исходный коммит реально установленной APK v24025604:** `d46c52eb596ace7f8b0ddcede789cf4580443a0a`; не смешивать. **GOLDEN:** v24025593 `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`, неизменен.

**Изолированная рабочая ветка:** `work/android-a1-480-upload-ui-and-single-player-20261219`. На этом checkpoint кодовый HEAD `060e23b1ae2abf7febd9622a3a74e1f0acc7d2e0`; последующие обновления этого журнала — отдельные коммиты документации. Сравнение: https://github.com/manufact-test/nomusic/compare/6827056e0b4d5e92d2874aa9c08c267739d6ccf8...060e23b1ae2abf7febd9622a3a74e1f0acc7d2e0.

**Точные изменения файлов (было → стало):**

- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeUploadDurationPolicy.java` — новый fail-closed Java policy: разрешать проверенный файл только с разницей длительности ≤1 500 мс (как desktop `extension/src/upload/mp3-duration.ts`), показывать оригинал/файл/причину блокировки, не отправлять непроверенный файл.
- `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeUploadDurationPolicyTest.java` — новые тесты на оба края допуска ±1,5 с и ошибочный / непроверенный звук.
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCustomerUpload.java` — **было:** SAF файл напрямую принимался до проверки локальной длительности, POST скрыт без прогресса, локальный hard limit 32 MiB; **стало:** ограниченная проверка MIME, числа аудиопотоков и длительности через `MediaExtractor` и fallback `MediaMetadataRetriever` на рабочем потоке, предварительное чтение с лимитом 30 MiB (совпадает с desktop), этапы progress/checking, progress/transfer, progress/server_wait. Сетевой сервер остаётся решающим арбитром, сканирование никогда не запускает музыку.
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java` — сохранены исходные customerUpload overloads и owner epoch/auth/signed grant; добавлен дополнительный callback прогресса только для текущего owner/song, добавлена прозрачная категория invalid_audio.
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java` — **было:** чекбокс прав требовался до диалога выбора файла и смена чекбокса сбрасывала файл; сообщение о проверке длительности/первом прогрессе и прогресс POST отсутствовали; встроенная Android форма показывала ненужное пояснение «Новые версии публикуются…», автоматические переносы с дефисами; **стало:** нативный выбор → предварительная проверка и красное/зелёное сообщение о файле → права проверяются только при окончательном submit → видимый прогресс реальной отправки и ожидания сервера → `pending` только после успешного ответа, иначе явная ошибка. Только из мобильной копии HTML удалено лишнее вступление, упрощена подсказка выбора файла и запрещён навязанный auto-hyphenation; desktop-файлы не затронуты. При выборе и отправке сохранены selected song / exact publisher ID, owner epoch и действующая серверная проверка.
- `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs` — дополнительные регрессии порядка прав, обеих полос прогресса, HTML и JavaScript syntax; имитация нового checkingFile.
- `.github/workflows/android-a1-480-upload-preflight-check.yml` — независимый workflow **только проверки, без APK**, Java/JVM и DOM + проверка защищённого GOLDEN кода.

**Намеренно не тронуты:** Yandex player / MediaSession / очередь / кэш / авторизация / privacy/data, серверный endpoint/модерация, настольное расширение, GOLDEN `CelikoFileInfoResponsePatcher`, `CelikoCipherPassthrough`, источник/декодер, Start/Stop и старые workflows сборки.

**Проверки:** GitHub Actions run https://github.com/manufact-test/nomusic/actions/runs/50531788090, source commit `a04010a8681fd3a7c2ea92d33a06f91ed59a0b0b`: **success** (JVM тест политики длительности, существующий Node test панели, компиляция `NativeCustomerUpload` по Android API 35, protected GOLDEN paths). Более поздние изменения в Node тесте, copy/типографике и сообщениях требуют новой проверки; **полный Android packer APK / телефон НЕ проверялись**. Ветка позже HEAD обновлена документацией. Нет CI signer / APK SHA256 / artifact, потому что нет APK. Риски: потенциальные Android SAF-провайдеры с неполной MediaExtractor metadata; UI-перерисовки и очередность файлов; реальный UX проверяется только на HONOR 50.

**Stop/Start (NO-GO исследования, пока NO APK):** `ModeTransitionSourceReadWitness` подтверждает только URI/weak-source + факт positive-read, но **не** строгую пару publisher Track ID + edition + selected Period + actual decoder. `UNKNOWN` открытие нельзя выдавать за ORIGINAL, patched DTO нельзя выдавать за звук. Read-only signed field generator `a1_private_current_mediaitem_source_target.py` удостоверяет отдельные MediaItem/Period поля, но не полный причинный join. Без доказанной точной границы current-source изменение запрещено. Приоритет следующего этапа: точные выбранные period/source/cache-key/first-read свидетельства на pinned XAPK и устройстве; затем симметричный Stop/Start в одном Yandex-плеере либо строгий technical NO-GO.

**Rollback:** поскольку **нет APK**, установленное v24025604 и данные пользователя не затронуты. Для отката исходников этой ветки — взять неизменный `d46c52eb596ace7f8b0ddcede789cf4580443a0a` как точный installed baseline или `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` для GOLDEN; копировать нужную полную сборочную цепочку и собирать подписанную owner UPDATE_EXISTING только с versionCode выше установленного. Никакого uninstall / downgrade / clear data.



## A1-480 продолжение — cache-key исследование, сборочная диагностика (19.12.2026)

**Предварительный кандидат:** `v24025605` — только *зарезервирован для возможной единой Stop+Start APK*. **Сейчас APK НЕТ, versionCode внутри собранного APK НЕ изменён.** Нельзя считать 24025605 выпущенным. Установленный на HONOR 50 `v24025604` source commit `d46c52eb596ace7f8b0ddcede789cf4580443a0a`. База кода рабочей ветки `6827056e0b4d5e92d2874aa9c08c267739d6ccf8`; protected GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

**Причина продолжения:** установленная APK уже перезапускает MAIN и выполняет раннее Start. Устаревшие audio bytes вероятно читаются из mode-unspecific Yandex cache / неактуального DataSpec. Это **гипотеза**, пока не подтверждены cache-key и first open текущей песни. Снимать edition/period gate или очищать кеш запрещено.

**Новые файлы и прямые изменения:**
- `android/native-yandex-hooklab/ci/a1_480_uc2_exact_cache_key_boundary.py` — новый только read-only приватный DEX-анализ подписанного publisher XAPK: проверяет уникальное поле `UC2 DataSpec`, число чтений его String-кандидата, конструктор и классы-потребители; имена полей/контент/URL наружу не пишет, не устанавливает runtime hooks.
- `android/native-yandex-hooklab/ci/test_a1_480_combined_source_contract.py` — новый независимый A1-480 gate: защищённые GOLDEN Java byte-for-byte, основной audio source неизменен от baseline, только перечисленные изменённые Android UI/CI файлы. **Важно:** исторический `test_a1_479_mode_bootstrap_contract.py` использовал whitelist только A1-479 и не должен применяться ко всем новым файлам.
- `.github/workflows/android-a1-480-upload-native-compile-only.yml` — полная компиляция только после генерации ephemeral publisher ABI; перед ней read-only UC2 audit. Перенос аудита после установки pinned `aapt`/`apksigner`, иначе signed verifier даёт `ANDROID_SDK_TOOLS_UNAVAILABLE` (ошибка конфигурации CI, не аудио).
- `.github/workflows/android-a1-480-fast-java-compile-no-apk.yml` — **удалён**: старый быстрый CI не генерировал приватный `PrivateMediaItemSessionProducerTarget.java` и закономерно не мог скомпилировать `ExitCallsiteWitness`; такой CI был ложным красным.
- Сохранены предшествующие файлы мобильной загрузки версии (перечислены выше), **GOLDEN и ранний Stop/Start source не тронуты**.

**Известные workflow результаты до этого checkpoint:** `50532720721` UI upload PASS; `50532720846` compile FAIL из-за отсутствующего сгенерированного приватного класса в неправильном «fast compile»; `50532720766` FAIL из-за исторического narrow A1-479 whitelist; `50534319667` FAIL из-за порядка запуска signed-audit до установки Android SDK tools. Эти сборки не создавали APK и не связаны с телефоном.

**Дальнейший gate:** получить позитивный результат signed DataSpec cache-key analysis и полный native source compile, затем доказать, что mode-specific key соответствует *реальному* `CacheDataSource` в одном плеере. Отрицательный или неуникальный результат — жёсткий NO-GO для изменений ключа. Только после этого возможны симметричный Stop+Start cache-key isolation, тесты, единая owner-signed private APK. Секреты, данные пользователя и cached content не очищать.

**Rollback:** исходный код `v24025604` коммит `d46c52eb596ace7f8b0ddcede789cf4580443a0a`, защищённый GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Данная работа не генерировала APK, установленный телефон и его данные не изменились; будущий аварийный owner UPDATE_EXISTING обязан иметь signer предыдущей версии и новый повышенный versionCode, никакого uninstall/clear data.


## v24025605 — ПЛАН объединённой APK (A1-480, 19.12.2026)

**Это НЕ выпуск APK:** этап `ПЛАН / SOURCE CANDIDATE`, build artifact/sha/signer пока отсутствуют. Пользовательский HONOR 50 по-прежнему содержит v24025604, build source `d46c52eb596ace7f8b0ddcede789cf4580443a0a`. База новой ветки `6827056e0b4d5e92d2874aa9c08c267739d6ccf8`; защищённая принятая GOLDEN v24025593 исходник `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Рабочая ветка `work/android-a1-480-upload-ui-and-single-player-20261219`, текущий *source candidate* до записи этого журнала `aedfcbdb4995d7b194a35c2ca29c0cedbd3758e6`; любые последующие commit обновляют candidate. В `BUILD-PROVENANCE.json` после успешной сборки должен быть записан **ровно фактический** source commit, не поздний HEAD. **Выпуск — только одна комбинированная owner-signed UPDATE_EXISTING APK**, тот же сертификат и без потери данных, без публичного релиза.

**Гипотеза:** старый оригинальный или CELIKOM аудиоконтент использует прежний persistent cache key даже после корректного симметричного process restart; разделение mode-specific `CacheKeyFactory` для **exact signed FileInfo аудио-URL** может устранить stale audio. Доказаны 2 приватные подписанные `(LUC2;)Ljava/lang/String;` factory implementations в pinned Yandex Music XAPK, подтверждены 1 String DataSpec key, 23 чтения, 2 соответствующих fallback factory shapes и вызовы интерфейса при `DataSpec.open`. **Не доказан реальный акустический результат и join всего decoder**, поэтому телефон после APK — обязательный GO/NO-GO. Всегда возвращаем *original* cache key при неопознанном URI, меняющемся поколении, невалидной подписи или неизвестном треке; никакого переопределения нераспознанного audio и маскировки ошибки оригинала.

**Полный набор файлов новой версии («было → стало»):**

1. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java` — **было** A1-479 ранний bootstrap плюс signed FileInfo/Cipher GOLDEN, без разных режимных cache keys; **стало** добавлен защитный `installA1480ExactAudioCacheKeyFactory()`, подписанный target resolution двух методов, оригинальный `chain.proceed()` вызывается ровно один раз, результат только для точного URL оборачивается отдельным ключом mode, состояние STOP/START на собственной owner epoch/generation, соответствующий bounded event `A1_480_MODE_CACHE_KEY`; при успешном CELIKOM DTO patch + epoch recheck регистрируется именно `grant.audioUrl` как START, при STOP original FileInfo response без grant, после прежнего DTO restore и точного publisher request регистрируются исходные URL, не меняя DTO; `ownerManualStopped` и `ownerNextTrackIntentGeneration` стали `volatile`. **Никаких прямых изменений vendor disk cache, декодера, реального Player, MediaSession или UI Яндекса**.
2. `.../NativeModeAudioCacheKeyScope.java` — новый bounded registry исключительно для аудио с SHA256 digests, exact numeric publisher Track ID, CELIKOM signed resource ID, original CDN URL, сроком 120 с и cap 64; START/STOP separate deterministic cache namespace; иначе оригинальный результат.
3. `.../NativeFileInfoUrlCapture.java` — новый bounded read-only fail-open FileInfo DTO URL-list extractor (без записи полей, глубина 4, cap 16).
4. `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeModeAudioCacheKeyScopeTest.java` — pure JVM: симметричный Stop/Start ключ, повторный вход, stale owner epoch, смена ресурса, отсутствие подписанной версии, некорректный ID и expire.
5. `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeFileInfoUrlCaptureTest.java` — pure JVM: signed-original DTO nested/cyclic, invalid audio URLs.
6. `android/native-yandex-hooklab/ci/a1_480_uc2_exact_cache_key_boundary.py` — read-only publisher signed 2025 XAPK DEX: уникальное UC2 String поле, конструктор, все factory кандидатные shapes, xref to data open; ни сырые vendor names/URLs, ни данные не экспортируются.
7. `android/native-yandex-hooklab/ci/a1_480_private_exact_cache_factory_target.py` — точная генерация **эпhemeral private** `PrivateA1480CacheKeyFactoryTarget.java` в изолированном GitHub Actions runner только из pinned SHA XAPK; 2 строго проверенных target shapes; нет приватного исходника в Git, без будущих guessed obfuscated ABI.
8. `android/native-yandex-hooklab/ci/test_a1_480_combined_source_contract.py` — guard для отдельного A1-480 полного diff, поимённый список изменённых файлов, защищённый GOLDEN byte exact, неизменный A1-479 bootstrap; не упрощать при падениях.
9. `.github/workflows/android-a1-480-signed-cache-audit-only.yml` — отдельная private signed статическая проверка + private target Java compile, **нет APK**.
10. `.github/workflows/android-a1-480-upload-native-compile-only.yml` — полный Android source compile + тот же приватный target generator, **нет APK**; старый false narrow A1-479 allowlist заменён на A1-480.
11. `.github/workflows/android-a1-480-combined-stop-start-private.yml` — **новый** шаблон единой production-like private signed `v24025605` owner-test APK, точный Yandex XAPK+signer+version, source-private generated target упаковка и проверка, независимые Start/Stop+UI gates, host DEX и исходный packer; только push commit `[build-only-a1-480]` либо workflow dispatch может вызвать private build, никакого public release.
12. Android upload исправления и тесты перечислены в предыдущем разделе: `NativeCelikomWebPanel.java`, `NativeCustomerUpload.java`, `NativeOwnerControlPlane.java`, `NativeUploadDurationPolicy.java`, `NativeUploadDurationPolicyTest.java`, `webpanel-current-song.test.mjs`, `.github/workflows/android-a1-480-upload-preflight-check.yml`. Они входят в **ту же** APK.
13. `.github/workflows/android-a1-480-fast-java-compile-no-apk.yml` — удалён после доказанной некорректной отсутствующей private target генерации; НЕ релизный инструмент.
14. Все изменения документации: этот ledger, `A1-480-SOURCE-BOUNDARY-TECHNICAL-NO-GO-20261219.md` и передаточный handoff; GOLDEN, backend, server, desktop, vendor XAPK/подписи, Yandex package остаются нетронутыми.

**Verified CI до текущей записи:** issuer signed cache audit `50534587836` PASS; generator signature and Java `50535193308` PASS; UI upload `50535461740` PASS; prior native full source `50535283850` PASS на ревизии без текущего audio hook. ПОЛНАЯ native source compile финального hook / single owner-signed APK / реальные первые песни HONOR 50 **не приняты** до отдельных финальных run результатов. Любая красная сборка требует исправления и нового полного source SHA; не подменять её старой успешной. Акустический результат **UNKNOWN**, GO пока не ставить.

**Реальный rollback всей версии:** вернуть исходники и workflows exact installed v24025604 `d46c52eb596ace7f8b0ddcede789cf4580443a0a` (включая подписанный pinned publisher XAPK, собственный host DEX/trampoline, Keystore), либо исходный GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` для безусловного аудио; **исходный versionCode понижать нельзя**, для обновления поверх установленного устройства понадобится НОВЫЙ повышенный versionCode с **тем же** owner signer, `UPDATE_EXISTING`. Никакого uninstall / clear data / blanket vendor cache wipe. В момент создания APK ДОПОЛНИТЬ здесь **фактический** commit, artifact ID, SHA256 APK, issuer cert SHA256, exact filename, CI URL, набор tests и незавершённых проверок. После телефона отдельно записать вердикт Start, Stop, первые 3 трека, «2010», seek/repeat, очередь, оригинал, тишину.


### v24025605 — owner-authorized private build trigger, не выдавать за акустический GO

Комбинированная A1-480 validation CI на `aedfcbdb4995d7b194a35c2ca29c0cedbd3758e6`, run `50535681446`: SUCCESS. UI CI run `50535681441`: SUCCESS. Issuer-pinned generated `PrivateA1480CacheKeyFactoryTarget.java` audit run `50535193308`: SUCCESS. Предыдущий standalone native compile run и build-only validations остаются независимо от реальной APK; производственный A1-480 workflow сам должен сгенерировать ephemeral private targets и скомпилировать в одной упаковке. **Commit этой записи (с маркером) запускает сборку, но ещё не подтверждает её успех; после результата обязательно внести exact source_commit и APK SHA256.**

**Файл APK запланирован:** `CELIKOM-A1-480-24025605-SIGNED-CACHE-STOP-START-UPLOAD.apk`. Состав: Stop/Start через оригинальный Yandex player (A1-479 verified process restart + новый ограниченный cache-key результата), mobile upload UI с проверкой длительности/прав и двумя прогрессами. **Owner-only `UPDATE_EXISTING`**, все предыдущие установки и данные сохраняются. **Не используй apk от другого commit; не обновляй описание после build задним числом.**


### v24025605 — внутренний RC, НЕ ОТДАВАТЬ ПОЛЬЗОВАТЕЛЮ

**Важно:** ранее запущенный owner-private workflow run `50535794132` был зафиксирован source commit `af06b08215e91de8018bf029c35f56ac968b1af6` ещё до дополнительного idempotence/STOP-UI-race исправления. Этот артефакт **считается SUPERSEDED/NO DELIVERY, даже если подписанный APK успешно скомпилируется**. Не передавать владельцу v24025605. История остаётся в Actions с точным исходным SHA/файлом; после завершения записать фактический APK SHA либо ошибку. Не делать тихой перезаписи под тем же номером.

### v24025606 — единственный окончательный кандидат для владельца (A1-480)

**Ожидаемая APK:** `CELIKOM-A1-480-24025606-SIGNED-CACHE-STOP-START-UPLOAD.apk`. Основа — весь набор A1-480 v24025605 выше **плюс**:
- `NativeModeAudioCacheKeyScope.java`: `scopedKey()` теперь возвращает уже помеченный `celikom-a1-mode-cache-v1-...` ключ без повторного SHA256 — два вложенных подписанных key-factory метода не могут создать два разных ключа для одного ресурса.
- `NativeModeAudioCacheKeyScopeTest.java`: два новых JVM assertions на повторный Stop и Start ключ и nested factories.
- `ExitCallsiteWitness.java`: для **Stop** регистрация исходного FileInfo URL теперь требует `ownerManualStopped && eligible && playbackRecent`, то есть подтверждённый playback FileInfo request/2xx/trackID, **но не зависит от возможного запаздывающего UI-коррелятора `recent`**. В критических первых песнях нельзя ждать загрузки UI. Оригинальная обработка FileInfo/декодер не изменена.
- `test_a1_480_combined_source_contract.py`: гарантирует неизменность protected GOLDEN и отдельный проверенный guard Stop provenance.
- `.github/workflows/android-a1-480-combined-stop-start-private.yml`: bumped versionCode/output filename/provenance from 24025605 to **24025606**; единственная owner-delivery APK после проверок.

**Финальная v24025606 ещё не выпущена, не установлена, не имеет SHA256 или подтверждённого звука.** Исторический v24025605 RC нельзя установить и тестировать вместо неё. Риски: если exact URL не дойдёт до cache factory (redirect/disk hit), исходный key останется без изменений; unknown audio возвращает оригинальный ключ. Настольное расширение и сервер не менялись. Вся система на HONOR 50 проверяется как новая экспериментальная единая сборка (Stop/Start, 2010, первые треки, upload).

**Rollback:** исходный установленный v24025604 `d46c52eb596ace7f8b0ddcede789cf4580443a0a`, GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`; после установки новой версии восстановление возможно только новым UPDATE_EXISTING с тем же owner signer и **большим** versionCode, никогда через удаление данных.


### v24025606 — подтверждённый trigger private owner build (ожидается результат)

Подтверждённая предварительная A1-480 validation CI `50536248413` **SUCCESS**: A1-480 исходный diff и сохранность GOLDEN, Java mode lease/Stop DTO, UI DOM, исходные guard tests. Обновлённая UI/preflight regression на source `d3ab096a11f16b31c64917dd4e2378ead63b6278` `50536177043` **SUCCESS** (включает idempotence nested factory и новое Stop audio-only provenance). Полная Android compile предыдущей версии hooks `50535461749` **SUCCESS** с подписанными ephemeral source targets. Следующее верифицированное действие: собрать **одну финальную приватную signed UPDATE_EXISTING APK 24025606**, без установки на телефон и без публикации продукта. `[build-only-a1-480]` в commit этой записи — точный build authorization; обязательный GitHub `BUILD-PROVENANCE.json` захватит source SHA и signer. До успешного `build-and-deliver` артефакт **не существует**.


### A1-480 — точный guard упаковщика v24025606 и повторный build

**Исторический run `50535794132` (v24025605): FAILURE, APK НЕТ.** Все Java/XAPK/CI тесты до шага упаковки прошли, упаковщик отверг неподписанную правилами новую ветку с сообщением `A1_463_EXPERIMENT_BRANCH_BUILD_ONLY_VERSION_AND_UPDATE_REQUIRED`. Он **не создавал артефакт**, signer и телефон не затронуты. Последовавший `50536327793` (v24025606 со старым упаковщиком) тоже не должен использоваться — запускается из source `b55dd91c3cf7d860ff230ac0c2480b0f330cb98d` до guard изменения.

**Новые точные изменения:** `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py` — дополнение ИСКЛЮЧИТЕЛЬНО пары `(work/android-a1-480-upload-ui-and-single-player-20261219, 24025606)` в существующий allowlist `CELIKOM_A1_RESTART_TRIAL`. Сохранены и не ослаблены: `GITHUB_REPOSITORY`, `CELIKOM_A1_BUILD_ONLY=1`, монотонный код версии, `CELIKOM_A1_ALLOW_FRESH_INSTALL=0`, pinned подписанный Yandex XAPK, owner persistent signing + match installed SHA. `android/native-yandex-hooklab/ci/test_a1_480_combined_source_contract.py` — добавлены exact assertions и whitelist для этого упаковщика, тест на отсутствие `(A1_480_RESTART_BRANCH, 24025605)`. Ни один другой эксперимент в allowlist не менялся.

**Следующий owner-only build v24025606** должен использовать именно source commit, содержащий эти проверки, и проверить signed `UPDATE_EXISTING` перед артефактом. Новый SHA/signature/artifact/CI URL записать только после успешной упаковки. Этот журнал и README являются источником truth для возврата к exact installed `d46c52eb596ace7f8b0ddcede789cf4580443a0a`, GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Не ставить прежнюю v24025605.



### v24025606 — СБОРКА УСПЕШНА, PRIVATELY SIGNED UPDATE_EXISTING, HONOR 50 НЕ ПРОВЕРЕН (19.12.2026)

**Фактический результат, не план:** GitHub Actions **SUCCESS**, workflow `CELIKOM A1-480 single-player scoped-cache symmetric Stop/Start + upload signed UPDATE v24025606`, run **50536499441**, https://github.com/manufact-test/nomusic/actions/runs/50536499441. В нём `validate-private-target-generators=SUCCESS` и `build-and-deliver=SUCCESS`. Исходный HEAD, захваченный GitHub Actions для этой APK: `be6cc6dce0892acc8a96a43faab969100c956c49`. Изменения, включённые в APK, сравнить с исходной installed v24025604 `d46c52eb596ace7f8b0ddcede789cf4580443a0a`: https://github.com/manufact-test/nomusic/compare/d46c52eb596ace7f8b0ddcede789cf4580443a0a...be6cc6dce0892acc8a96a43faab969100c956c49 . Все отдельные имена и механизмы изменённых файлов приведены выше в двух разделах v24025605 candidate + v24025606 delta + упаковщик: `ExitCallsiteWitness.java`, `NativeModeAudioCacheKeyScope.java`, `NativeFileInfoUrlCapture.java`, `NativeOwnerControlPlane.java`, `NativeCelikomWebPanel.java`, `NativeCustomerUpload.java`, `NativeUploadDurationPolicy.java`, их JVM/JS/Python CI тесты, `a1_480_private_exact_cache_factory_target.py`, `a1_480_uc2_exact_cache_key_boundary.py`, `owner_2025_lspatch2_namespaced_clone_arm13.py`, private workflows. Protected GOLDEN v24025593 source `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` неизменен.

**Приватная APK:**
- GitHub Actions artifact: `celikom-a1-480-24025606-combined-mode-cache-private`, artifact **17329127450**, ссылка: https://github.com/manufact-test/nomusic/actions/runs/50536499441/artifacts/17329127450 . Архив содержит APK, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`, `README-A1-405-RU.txt`. Доступно только авторизованным участникам приватного репозитория.
- Точное имя APK в архиве: `CELIKOM-A1-480-24025606-SIGNED-CACHE-STOP-START-UPLOAD.apk`. `versionCode=24025606`, package `pro.celikom.yandex.nativeclonelab`.
- **SHA-256 именно APK:** `80c6f39df36713790af765ea9d13d538af5d0942ea7ecae1641c1b67f4ef6df6`. Размер APK **72 069 158 байт**. Не путать с SHA-256 zip artifact `ae2b8a20aeb6269a388a73c836cec11925b8f5d11d65e0197f19ccf0253fd20a`.
- **Owner signing certificate SHA-256:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Совпадение с установленным signer подтверждено и `apksigner verify --verbose` PASS. `owner_apk_signer_provenance=PERSISTENT_OWNER_SIGNER`, `install_mode=UPDATE_EXISTING`, `owner_apk_fresh_install_authorized=false`, `binary_published=false`.
- Проверено: signed pinned Yandex publisher XAPK, 16 split, exact private `CacheKeyFactory` generated targets, полная компиляция модуля, JVM/JS/Python regression, сохранность protected GOLDEN paths, signed host trampoline DEX, один APK в archive, верификация сертификата и неизменного package/signing. Отдельная source compile `50535461749` SUCCESS. Запуск приложения и **реальное звучание на HONOR 50 НЕ ТЕСТИРОВАЛИСЬ**; текущая акустическая оценка `PENDING_OWNER_TEST`, НЕ `GO`.
- Приватная v24025605 ранее завершилась `FAILURE` ещё до создания APK, не является релизом, не использовать/не переименовывать.

**Проверка владельцем после установки:** только поверх существующей v24025604, без удаления и очистки: (1) убедиться, что запускается главное меню Яндекса и обычная музыка; (2) нажать Stop, проверить **первые три** песни и отдельно «2010»: оригинал Яндекса должен звучать уже в первой песне после предусмотренного restart, без 5–15 переключений; (3) Start, **первые три** песни и «2010»: только одобренная подмена; (4) повторить Stop→Start→Stop, повторы/перемотку/очередь/авторизацию; (5) загрузить неправильный по длительности MP3/M4A — увидеть блокирующую ошибку, правильный файл — зелёную готовность, затем галочка, upload progress, серверное «на проверке»; диагностический TXT приложить независимо от результата. При тишине, вылете или неверном источнике — **NO-GO**, архив не считать акустически принятой версией.

**Точный откат без потери данных:** не пытаться понизить Android versionCode установкой старого APK. Воспроизвести код из `d46c52eb596ace7f8b0ddcede789cf4580443a0a` (или GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` для восстановления принятого audio), выпустить **новую** приватную APK с `versionCode>24025606`, тем же постоянным owner cert и `UPDATE_EXISTING`. Устанавливать поверх, не выполнять uninstall/clear storage/cache reset. При отказе Android сохранить диагностику и не удалять приложение. Для кода текущего экспериментального кандидата использовать полный `be6cc6dce0892acc8a96a43faab969100c956c49`, а не последующие коммиты документации.


### v24025606 — HONOR 50 реальное тестирование, ЧАСТИЧНЫЙ АКУСТИЧЕСКИЙ GO / «2010» NO-GO (A1-480)

**Исходная диагностика пользователя:** `CELIKOM-A1-Diagnostics-1797713486855.txt` (3581 строк, полный сырой файл в чате, не добавлять публично в репозиторий). **Итог по фактическому звуку сообщён владельцем, а не измерен автоматическим аудиотестом:** после Stop первая следующая проверенная песня и остальные известные ему песни звучали оригиналом, **кроме «2010»**: при первом заходе неправильный источник; после нескольких переходов между уже исправными песнями и возврата «2010» тоже стала звучать как оригинал. После Start следующая проверенная песня и «2010» заработали сразу. Пользователь знает достоверные варианты лишь для четырёх песен, поэтому **нет подтверждения для всего каталога**. Не считать общий акустический GO; частичный прогресс относительно A1-479.

**Разбор файла, без подмены причинных связей:**
- `CELIKOM_MODE_SWITCH`: подтверждён Stop процесса `pid=5959→7091` с `PROCESS_MODE_LOADED mode=STOP enabled=NO intent_generation=3`, затем Start `pid=7091→8089` с `PROCESS_MODE_LOADED mode=START intent_generation=4`, `OWNER_BOOTSTRAP EARLY_START_READY`, `SERVER_RECHECK VERIFIED`. Флаговый/перезапускной механизм корректен.
- В текущем mainline-процессе Start зарегистрированы два issuer-attested factory hooks (`A1_480_MODE_CACHE_KEY SIGNED_FACTORY_HOOK TWO_REGISTERED`) и **12** событий `START_SCOPED`; CELIKOM `DTO_PATCH APPLIED`, `CIPHER_PASSTHROUGH FIRST`, `CODEC_START`, `AUDIOTRACK_PLAY`. Эти подтверждения не доказывают, что конкретный пользовательский выбор «2010» каждый раз входил в текущий аудио-декодер.
- `STOP_SCOPED` в этом exported файле не встретился; **важно**: полная mainline-префикс/хвост относится к последнему процессу **Start**, а Stop представлен лишь коротким ранее сохранённым `MODE_SWITCH` и durable `SOURCE_READ` boundary. Отсутствие `STOP_SCOPED` здесь **НЕ доказывает**, что Stop-factory не сработал, нужна отдельная диагностика, сохранённая пока Stop активен.
- `TARGET_2010=ONE_SESSION`; `SOURCE_REF_AT_EXPORT=WEAK_LOST`; в единственном read-only probe `CURRENT_GATE=...NO_ISSUER_EDITION`, `PUBLISHER_PERIOD_GATE=MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT`, `PUBLISHER_ITEM_GATE=...NO_ISSUER_EDITION`, `ARM_GATE=DEFERRED_ADMISSION_REJECTED`, `OUTCOME=ORIGINAL_OPEN_RETURNED`. **Это итог read-only source probe, экспортированного уже из Start-процесса; нельзя на его основании утверждать, что именно на первом Stop-проигрывании «2010» проигрывался такой же source.** Exact current publisher edition/selected Period/read-to-decoder join отсутствует.
- Один `MAINLINE_PLAYBACK_TRACE corr=A5FF3E8C380C44ED` шесть раз получил `RESOLVE NOT_FOUND`, без `DTO_PATCH`, без bound `CODEC_START`, при этом ещё ряд корреляций успешно получил `DTO_PATCH`. **Нельзя отождествлять A5FF с «2010»: числовой issuer Track ID и выбранная edition не связаны в этом диагностическом экспорте.** `NOT_FOUND` не доказывает серверную неисправность самой «2010».
- Повторные `STRICT_JOIN_UNAVAILABLE`, `STRICT_JOIN_STALE`, `NO_EXACT_PRODUCER_WITNESS`, `KIND_UNKNOWN`, `JOIN_UNBOUND`, 2 `AMBIGUOUS_PATCHED_TRACKS` показывают, что strict FileInfo→selected Period→read correlation ещё слабый и потенциально затрагивает больше одного трека. Не снимать безопасные gates.
- Качество сохранения mainline текущего процесса: `TAIL_DROPPED_EVENTS_0`, `TRUNCATED_EVENTS_0` (нет потерь его хвоста), но прошлые перезапущенные процессы представлены только отдельным кратким retained журналом. Полной Stop-аудиотрассы здесь нет.

**Решение по следующей APK:** намеренно **НЕ выпускать новую v24025607 только ради увеличения таймаута, повторного restart или ослабления guard** — полученные симптомы указывают не на косметическую правку; v24025606 остаётся установленной тестовой версией. Никаких изменений аудио-кода / установленного телефона после этого отчёта. Нужна воспроизводимая пара отдельных файлов **сохранить диагностику в режиме Stop ДО нажания Start**, затем отдельно **в Start**, с последовательностью одного контрольного трека и «2010», без очистки кэша. В Stop-файле проверить `STOP_SCOPED` и точное current selected media/Period; в Start-файле сравнить этот же трек. Требуется явное publisher Track ID / edition / current read, не prefetch. Только после доказанного causal join возможно корректное точечное исправление и новая одна owner-signed UPDATE_EXISTING APK.

**Rollback:** v24025606 source `be6cc6dce0892acc8a96a43faab969100c956c49`, installed predecessor v24025604 `d46c52eb596ace7f8b0ddcede789cf4580443a0a`, GOLDEN v24025593 `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Данные не удалять; восстановление только новым повышенным versionCode с прежним owner signing certificate и `UPDATE_EXISTING`. До новой проверки не переименовывать акустический partial GO в успешный релиз.


### v24025606 / HONOR 50 — три независимых режима (1797714069597 → 1797714124873 → 1797714184482)

**Новых APK нет.** Дополнительный акустический тест пользователя: исходный START, после Stop первая выбранная «2010» и две соседние дают оригинал, после Start снова с первой выбранной «2010» и две соседние дают CELIKOM. Этот конкретный цикл **PASS**, предыдущий неповторяющийся сбой первого Stop/«2010» не снят. В файле STOP `STOP_SCOPED=12`, `DTO_PATCH=0`, `PREFETCH OWNER_DISABLED=48`; в обоих START `START_SCOPED=12`, `DTO_PATCH=10`. Mainline session не потеряла ни одного tail event ни в одном из трёх файлов; `TARGET_2010=NO_EXACT_TARGET_ID` остаётся, точный current selected edition→read не доказан. Не считать `RESOLVE NOT_FOUND` относящимся к «2010» без точного числа. Полный разбор и имя каждого оригинального файла: `docs/android/A1-480-HONOR50-THREE-CAPTURE-STOP-START-2010-20261219.md`.

**Новый UI-баг для следующей сборки:** кнопка «Сохранить диагностику» пропадает при повторном открытии панели, несмотря на `DIAGNOSTIC_UI BUTTON ATTACHED`. Гипотеза обнаружена в конкурирующем UI `admin` callback + signed-state и 60-second scoped admin cache, 1800 ms timeout; потребуется исправление без ослабления серверного права экспорта. Добавлен как п.4 в `A1-480-POST-TEST-UPLOAD-UI-FOLLOWUPS-20261219.md`. Код/подпись/данные установленной v24025606 неизменны. Rollback: source `be6cc6dce0892acc8a96a43faab969100c956c49` или baseline `d46c52eb596ace7f8b0ddcede789cf4580443a0a`, новая owner-signed версия `>24025606`, `UPDATE_EXISTING` без удаления данных.


## A1-481 — ПЛАН СЛЕДУЮЩЕЙ СБОРКИ, ЕЩЁ НЕТ APK (20.12.2026)

**Статус:** только ДЗ и документация, **NO APK**, source code / audio behavior пока **НЕ изменены**. Пользователь разрешил следующему чату реализовать **в одной новой owner-private `UPDATE_EXISTING` APK** пять UI-фиксов + узкий read-only Stop/Start diagnostic, потом вернуться к отдельно найденным крупным проблемам. **Планируемый** `versionCode=24025607` только после проверки, что его ещё не использовали; никакого обещания о создании готового APK в этом чате. Новая рабочая ветка должна начинаться от HEAD `work/android-a1-480-upload-ui-and-single-player-20261219` на момент начала работ. Документационный baseline этого checkpoint перед записью журнала: `86dca43d38404df4609cf1ea6430a028a8d1f1de`; исходный **APK v24025606** base immutable `be6cc6dce0892acc8a96a43faab969100c956c49`. Protected GOLDEN v24025593: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

**Основное исполнимое ДЗ:** `docs/android/A1-481-COMBINED-UI-FORENSIC-STOP-START-HANDOFF-20261220.md`; требуемая спецификация всех дефектов `docs/android/A1-480-POST-TEST-UPLOAD-UI-FOLLOWUPS-20261219.md`; проверенные звук/логи START STOP START `docs/android/A1-480-HONOR50-THREE-CAPTURE-STOP-START-2010-20261219.md`. Исторические A1-480 docs сохранены; старые утверждения о NO-GO относятся к старым версиям.

**Реальные (теперь задокументированные) UI дефекты — ВСЕ пять обязательны в следующей APK:**

1. `NativeCelikomWebPanel.java` / `MOBILE_CSS`: длинные имена MP3/M4A с `_` обрезаются после «Файл проверен» → узкий `overflow-wrap:anywhere` на `[data-file-name]`, нормальный русский перенос и отсутствие обрезки.
2. `NativeCelikomWebPanel.java` / `ORIGINAL_HTML`: чекбокс прав на файл занимает три строки → короткий текст «Подтверждаю права на этот аудиофайл.», около двух строк; сохранять explicit checked before final POST, но **не** до выбора файла.
3. `NativeCelikomWebPanel.java` / `NATIVE_JS.renderCurrentSong`: кнопки «Загрузить версию» и «Предложить песню» становятся disabled после `pending/approved` → сделать кнопки **открываемыми для просмотра статуса** при доступном треке; внутри показать зелёный статус pending/approved, формы повторной отправки скрыть и отправку **не разрешать**.
4. `NativeCelikomWebPanel.java`: «Сохранить диагностику» иногда пропадает → убрать гонку `admin false`, late `auth/me`, TTL 60сек и `auth:signed_in`, сохранив server-verified session-scoped owner право **и** live check на `exportDiagnostics()`. Добавить role-display UI test, не показывать кнопку неавторизованным.
5. `NativeCurrentSong.State.versionLabel()` + `NativeCelikomWebPanel.renderCurrentSong()`: в нижней строке воспроизведения отображается «Версия CELIKOM на проверке» → разделить moderation/presence и actual-playback/source. Модерацию отображать только внутри соответствующей раскрытой кнопки. **Не утверждать «CELIKOM играет» без current source/decoder proof**; при недоказанном — нейтральное «Источник звука уточняется».

**Дополнительная новая гипотеза пользователя (НЕ ФАКТ):** возможно, редкая задержка «2010» возникала **именно на первом запуске после обновления APK**, а после нескольких обычных перезапусков приложения/Stop/Start сама исчезала. Кроме того, в успешных циклах уже **та же песня** после restart может сразу начать звучать в новом режиме, не обязательно ждать next-track. Реализовать bounded read-only forensic `first_launch_after_version_update`, `launch_ordinal_since_update`, `mode_switch_ordinal_since_update`, `first selected after restart`, exact Current-vs-Prefetch publisher TrackID/edition/Period, FileInfo, signed grant, `START_SCOPED/STOP_SCOPED`, cache-hit/upstream only if observable, first positive `DataSource.open/read` and bound decoder. Протоколировать только строгие `PROVEN_CELIKOM/PROVEN_ORIGINAL/UNPROVEN(reason)/MISMATCH`, без выдуманной корреляции или отключения strict gates. При рестарте сохранить небольшой bounded event tail предыдущего процесса без токенов, signed URL, содержимого аудио/PII. Сравнить **первый цикл сразу после UPDATE_EXISTING** и последующие тёплые циклы без очистки данных.

**Чего не менять:** штатный единственный плеер, текущая audio policy/CacheKeyFactory/ModeBootstrapping v24025606, protected GOLDEN FileInfo/Cipher, XAPK issuer signature, server upload API и модерацию, desktop extension, пользовательские данные. Новая диагностика — read-only; если невозможно построить точный source→decoder join безопасно, честно `UNPROVEN`, не включать силовую подмену. Другие «глобальные» проблемы, о которых говорит пользователь, пока **не описаны** и **не входят в A1-481**.

**Передача / PR / CI:** одна отдельная ветка и diff целой версии, единый workflow на базе `.github/workflows/android-a1-480-combined-stop-start-private.yml` с точной owner-packager branch/version allowlist, private pinned-signed XAPK, полные native Java+host DEX+UI/Python/JVM tests, сертификат SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING` no fresh install, **одна** private signed APK. Перед сборкой зафиксировать все изменённые файлы и методы «было→стало»/regressions/risks и новую full SHA; после сборки отдельной записью **реальный source_commit из `BUILD-PROVENANCE.json`**, CI run, artifact ID, SHA-256 APK, APK filename, signer, diff URL, package, тесты. После HONOR 50 — первый запуск после UPDATE, «2010», первые 3 трека Stop/Start и UI/диагностика, GO/NO-GO по каждой функции. `CI PASS` не значит «всё звучит».

**Rollback:** восстановить целую цепочку exact source commit v24025606 `be6cc6dce0892acc8a96a43faab969100c956c49` (или protected GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`) и выпустить **новый** APK versionCode выше установленного с тем же постоянным owner certificate, только `UPDATE_EXISTING`; нет uninstall/downgrade/clear data/vendor cache wipe. Нельзя называть откатом старую APK с меньшим versionCode.

**Журнал версий на момент передачи обновлён, новые APK/CI/подписи/аудиофайлы НЕ создавались.** Любой следующий чат обязан продолжать именно этот ledger, не начинать новый и не стирать историю.


## A1-481 — РЕАЛИЗАЦИЯ И ПРЕДСБОРОЧНАЯ ЗАПИСЬ v24025607 (20.12.2026)

**Статус перед запуском:** исходники и статические/DOM проверки подготовлены; `APK SHA-256`, `artifact ID` и фактический `BUILD-PROVENANCE.json` пока **неизвестны** и должны быть заполнены только по результатам реальной сборки. **Не считать телефонный звук проверенным.**

**Версия:** A1-481, `versionCode=24025607` (в первых 100 последних GitHub Actions artifacts совпадающих имён `24025607` не обнаружено; конкретная CI assembly и version gate должны дополнительно подтвердить свободный код). Новый artifact: `CELIKOM-A1-481-24025607-UI-FORENSIC-STOP-START.apk`. `UPDATE_EXISTING` с сертификатом владельца SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

**Точные исходники:**
- Установленная APK v24025606: `be6cc6dce0892acc8a96a43faab969100c956c49`. Protected audio GOLDEN: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.
- Полная база актуальной документации и исходников A1-480: `43204f7e548223ce0686a9b7b5d05f72c9814e5e`. Новая ветка `work/android-a1-481-ui-forensic-stop-start-20261220` **создана точно из этой HEAD**.
- Полный implementation checkpoint **до обновления самого ledger:** `df0e2d1485a8021774f05a4b4b1c39ae585ac414`. Точный source commit будущей APK берётся только из `BUILD-PROVENANCE.json`, не из этого checkpoint.

**Добавлены:**
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeA1481ForensicJournal.java` — приватный bounded cross-process журнал до 18 событий и 5500 символов, version/launch/switch ordinal, helper generation, первые три UI-selected hashed identities, все недоказанные audio joins строго `UNPROVEN`.
- `android/native-yandex-hooklab/ci/test_a1_481_combined_source_contract.py` — независимый byte-exact защитный контракт v24025606 и GOLDEN, узкий whitelist.
- `.github/workflows/android-a1-481-combined-ui-forensic-private.yml` — отдельный private signed `UPDATE_EXISTING` pinned-XAPK workflow с точным 24025607 и branch gate.
- `docs/android/A1-481-IMPLEMENTATION-AND-DEVICE-TEST-20261220.md` — доказательные границы и отдельный сценарий HONOR 50 cold/warm.

**Изменены:**
- `NativeCelikomWebPanel.java`: `ORIGINAL_HTML` длинный rights label → «Подтверждаю права на этот аудиофайл.»; `MOBILE_CSS` узкий перенос только `data-file-name`; `NATIVE_JS.renderCurrentSong` disabled при pending/approved → свободное открытие статуса и отдельный запрет final submit; нижний `versionLabel` от присутствия → neutral `audioSourceProof`/playback indicator (`UNPROVEN` по умолчанию); `snapshot` 60s UI admin TTL/late callbacks → same sealed-session verified display + per-panel serial/epoch/scope checks и fresh `auth/me` revalidation; UI-visible/hidden trace; `publishSongState` → только bounded selected snapshot без audio write.
- `ExitCallsiteWitness.java`: add-only `mainLaunch`, helper-authorized `mode boundary`, owner export journal and admin UI trace. Существующие хуки FileInfo/Cipher/renderer, source-first gates, mode switch и GOLDEN оставлены.
- `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`: embedded JS syntax, opens/duplicate cards, neutral source, Unicode filename/rights CSS, signed+verified admin display/logout/no flicker.
- `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py`: add-only **одна** точная пара `(A1_481_BRANCH, 24025607)`; все прежние exact gates и запрет fresh install сохранены.
- Этот постоянный `...ROLLBACK-LEDGER.md` — добавление записи; предыдущие записи не изменены.

**Удалённых файлов: НЕТ.** Все имена/типы изменённых файлов отслеживать через:
`https://github.com/manufact-test/nomusic/compare/43204f7e548223ce0686a9b7b5d05f72c9814e5e...work/android-a1-481-ui-forensic-stop-start-20261220`

**Намеренно неизменно:** все девять protected GOLDEN Java аудиоклассов, `NativeModeAudioCacheKeyScope`, `NativeFileInfoUrlCapture`, `ModeTransitionSourceReadWitness`, `CelikomModeBootstrapLease`, `CelikomOwnedRestartRequest`, `NativeOwnerControlPlane`, `NativeCurrentSong`, `NativeCustomerUpload`, оригинальный Yandex player/MediaSession/queue/cache, signed issuer XAPK, upload API/модерация, auth и privacy. Никаких новых аудио policy/codec/cache writes, второго плеера или очистки данных.

**Регрессии/непроверенное:** промежуточные CI `50541475993`, `50541531703`, `50541585463` — `validate-private-target-generators=success` на соответствующих промежуточных source commits; полная CI final source ещё ожидает запуска. Android compiler/pinned signed APK и GOLDEN checksum должны подтверждаться новым run. HONOR 50 STOP/START и «2010» **не проверены** новым кодом; проблемная задержка «2010» остаётся неустановленной. Новый forensic не может доказать Period/edition→decoder: отсутствие источника никогда не называется ORIGINAL.

**Полный rollback без удаления данных:** для возврата к исходникам v24025606 использовать `43204f7e548223ce0686a9b7b5d05f72c9814e5e` как полный checkout A1-480 (или код установленной APK `be6cc6dce0892acc8a96a43faab969100c956c49`); удалить/ревертнуть **только** перечисленные выше новые файлы/правки A1-481, не трогать пользовательскую память и vendor-cache, проверить девять GOLDEN/сертификат, выпустить новую owner-signed APK с `versionCode > 24025607` (не устанавливать старый downgrade), установить поверх существующей через `UPDATE_EXISTING` с неизменным package name/cert. При несовпадении signer или rejected update не удалять приложение. Для GOLDEN audio исходный SHA `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` служит защитной эталонной базой, не разрешением откатить пользовательские данные.

**После CI:** дописать фактический `source_commit`, run URL, artifact ID, точное APK имя, APK SHA256 и cert SHA256, результаты всех jobs, что осталось `NOT TESTED`. Ни один green CI не заменяет акустическую проверку HONOR 50.


### A1-481 — исправление CI регрессии ДО создания APK (20.12.2026)

**Первый signed-build запуск** `50541673231` на source `4d9226ec396c021b773e40be24946b0e1730081e` завершился **FAILURE до подписи/упаковки APK**, на `Run current-song status and identity regression gates` (job `155950832460`). **Никакого APK/артефакта версии 24025607 этот запуск НЕ создал.** Причина: тесты A1-393/A1-397 старой эпохи ожидали `suggestButton.disabled=!canSuggest` и `uploadButton.disabled=!canUpload` после `pending/approved`, что теперь прямо противоречит разрешённому просмотру зеленой карточки; тест A1-393 также фиксировал устаревшую форму `ui.postDelayed(()->{...`, хотя теперь безопасное раскрытие делается `ui.postDelayed(revealOnce,1800L)`. Android Gradle `assembleDebug` в этом запуске был **BUILD SUCCESSFUL**, а новые embedded JS tests прошли, проблема в старых Python source-shape assertions.

**Для корректного прохода внесены три дополнительных точно контролируемых изменения:**
- `android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py` — `disabled=!canSuggest/canUpload` → `disabled=!canOpenStatusPanel`, ожидание асинхронного UI `postDelayed(revealOnce,1800L)`; final submit `canSuggest/canUpload` осталось неизменным.
- `android/native-yandex-hooklab/ci/test_a1_397_song_identity_correlation.py` — только две устаревшие статические проверки `disabled` → `!canOpenStatusPanel`. Строгий issuer publisher identity/action gate не менялся.
- `.github/workflows/android-a1-481-combined-ui-forensic-private.yml` — эти и соседние A1-392/A1-396 static source tests добавлены в ранний validate-only job, чтобы не проходить полный pinned signed XAPK build при устаревших gate expectations.
- `android/native-yandex-hooklab/ci/test_a1_481_combined_source_contract.py` — whitelist дополнен двумя названными исходниками статических тестов, по-прежнему не допускает других аудиоизменений.

**Отдельная финальная проверка после этих исправлений:** GitHub Actions `50542214925`, коммит `db60b5f9daba818545c90662ed08fd4f343dabc5`: `validate-private-target-generators=SUCCESS`; `build-and-deliver=SKIPPED` ожидаемо без тега сборки. Старые промежуточные failing runs до whitelist актуальными доказательствами не считать.

**Новый подготовленный для единственного APK source checkpoint:** `db60b5f9daba818545c90662ed08fd4f343dabc5` (до этой ledger записи). Плановый повторный owner-private build **только** потому, что первая попытка не дошла до подписи/создания APK: прежний code `24025607` по-прежнему свободен. Замена/добавление новых цифровых версий не выполнялась. `BUILD-PROVENANCE.json` нового запуска будет единственным источником истины для source commit/artifact/cert/apk hash; до его фактической проверки НЕ называть версию готовой.

**После успешной сборки:** дополнить ledger настоящими source commit/run/artifact ID и двумя SHA256, затем акустический тест HONOR 50 остаётся обязательным. Rollback без удаления данных описан в предсборочной записи выше.


## A1-481 — v24025607 ПРИВАТНАЯ APK ВЫПУЩЕНА, OWNER RUNTIME PENDING (20.12.2026)

**Фактический результат:** одна приватная подписанная APK `CELIKOM-A1-481-24025607-UI-FORENSIC-STOP-START.apk`. `versionCode=24025607`; Android package `pro.celikom.yandex.nativeclonelab`; `versionName=2025.10.4 #120.1gpr`. Размер **72 073 254 байта**. ZIP приватного артефакта содержит **РОВНО одну APK** плюс `BUILD-PROVENANCE.json`, `SHA256SUMS.txt` и README. ZIP проверен (`testzip()=None`), APK извлечена и её SHA-256 независимо пересчитан; совпал и с `SHA256SUMS.txt`, и с `BUILD-PROVENANCE.json`, и с CI builder report.

**Source SHA (точно из `BUILD-PROVENANCE.json`):** `af47048ddba73ffa292f3a5d76c689519ee1fb1f`. `android_code_head` тот же. **Источник предшествующей установленной v24025606**: `be6cc6dce0892acc8a96a43faab969100c956c49`. **Новый exact A1-481 base**: `43204f7e548223ce0686a9b7b5d05f72c9814e5e`. **Protected GOLDEN**: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

**GitHub Actions:** `50542312537`, `https://github.com/manufact-test/nomusic/actions/runs/50542312537`; `validate-private-target-generators` job `155952689085` = **SUCCESS**, `build-and-deliver` job `155952817537` = **SUCCESS**. **Artifact ID:** `17331273488`; `celikom-a1-481-24025607-ui-forensic-private`, ссылка `https://github.com/manufact-test/nomusic/actions/runs/50542312537/artifacts/17331273488`; срок хранения GitHub Actions artifact до **02.01.2027**. Это именно один успешно выпущенный артефакт: первая попытка `50541673231` завершилась FAILURE до создания APK.

**Контрольные суммы APK и owner-сертификата (не ZIP!):**
- **SHA-256 APK:** `59a1485c02668bfe10f3768cf4855f3002ce063ca91e11c1415ba3db769f11db`
- **SHA-256 owner certificate:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Сверен с `owner_apk_installed_cert_sha256`: совпадает.
- `owner_apk_signer_provenance=PERSISTENT_OWNER_SIGNER`, `owner_apk_install_mode=UPDATE_EXISTING`, `owner_apk_fresh_install_authorized=false`. Никогда не использовать uninstall, очистку хранилища/кэша, подпись от disposable CI, downgrade, второй плеер или public release.

**Полный кодовый diff этой APK от A1-480 HEAD (11 файлов, удалённых НЕТ):**
`https://github.com/manufact-test/nomusic/compare/43204f7e548223ce0686a9b7b5d05f72c9814e5e...af47048ddba73ffa292f3a5d76c689519ee1fb1f`.
Добавлены: `.github/workflows/android-a1-481-combined-ui-forensic-private.yml`; `android/native-yandex-hooklab/ci/test_a1_481_combined_source_contract.py`; `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeA1481ForensicJournal.java`; `docs/android/A1-481-IMPLEMENTATION-AND-DEVICE-TEST-20261220.md`.
Изменены: `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py`; `android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py`; `android/native-yandex-hooklab/ci/test_a1_397_song_identity_correlation.py`; `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java`; `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`; `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`; `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`. Детальные изменения методов «было→стало»/намеренно неизменные audio classes/риски/rollback задокументированы в двух предшествующих записях и `A1-481-IMPLEMENTATION-AND-DEVICE-TEST-20261220.md`.

**Результаты CI (PASS):** pinned signed 16-split source XAPK, exact factory/Period/MediaItem read-only generators, full Gradle Android assembly, native Xposed module DEX and own HOST Activity DEX, source/issuer identity and catalogue HTTP↔JS integration, all 5 A1-481 UI regression branches and admin permission tests, gold-baseline byte-exact contract, branch/version allowlist, owner signer and install mode, signed APK verification, final one-APK assertion and artifact upload. Redroid Android13 `NOT_TESTED_INFRA_FAILURE`; real HONOR 50 `NOT_TESTED`; реальный `START→STOP→START`/«2010» **не проверен в новой APK**. CI PASS не означает акустический GO.

**Acceptance owner:** установка строго поверх текущей v24025606 и немедленно без лишних перезапусков «2010» + несколько известных контрольных песен в текущем Start, сохранение диагностики; Stop, проверка первой «2010» + ещё 2–3 песен, сохранение отдельного файла; Start, те же песни, отдельный файл; после нескольких перезапусков/циклов сравнить cold и warm; затем проверить все 5 UI исправлений, загрузку MP3/M4A и удаление возможности повторной отправки в статусе pending/approved. Только после этого выставлять акустический GO/NO-GO. Bounded journal может не доказать source→selected decoder join: `UNPROVEN` честен и не равен успешной подмене.

**Rollback без потери данных:** использовать целиком A1-480 HEAD `43204f7e548223ce0686a9b7b5d05f72c9814e5e` как точную базу; для установленного audio source ссылаться на `be6cc6dce0892acc8a96a43faab969100c956c49`; при необходимости GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Отменить только 11 изменённых/добавленных путей выше, включая A1-481 forensic и owner packer allowlist. Выпустить **новую** приватную APK с `versionCode>24025607`, точно тем же package и owner signing certificate, подписанный `UPDATE_EXISTING` поверх установленной v24025607. **Нельзя** напрямую поставить старую v24025606 из-за downgrade. Не делать uninstall, clear data/storage/vendor cache, не удалять аккаунты/треки. При проблеме сначала сохранить diagnostic TXT и прекратить установку, если Android просит удалить исходное приложение.


## A1-482 — восстановление статуса песни, диагностика и branded restart, private v24025608 (20.12.2026)

**PREBUILD; source exact base:** `4fbd01d4694b2c59b1806519e6859f49e80d5322` — A1-481 после записи реального релиза. Фактический source предыдущей APK v24025607: `af47048ddba73ffa292f3a5d76c689519ee1fb1f`. Protected audio GOLDEN: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. A1-482 отдельная ветка `work/android-a1-482-ui-status-forensics-restart-cover-20261220`, exact start from this A1-481 HEAD. **Implementation checkpoint до ledger:** `cdfaad8fd764f33504f29c855a57f7edaad27d2f`. Новый APK *source SHA* записать исключительно после чтения `BUILD-PROVENANCE.json`.

**Плановый приватный артефакт:** ровно один `CELIKOM-A1-482-24025608-CATALOGUE-RESTART.apk`; один build-only workflow `.github/workflows/android-a1-482-ui-status-restart-private.yml`; `versionCode=24025608` не встречался в существующих последних 100 owner-private GitHub Actions artifacts. Не менять `packageName=pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, owner signing mode `UPDATE_EXISTING`; без fresh install, удаления и очистки пользовательских данных.

**Добавлено:**
- `.github/workflows/android-a1-482-ui-status-restart-private.yml` — frozen XAPK + Gradle/module + owner signer/one APK/CI/BUILD-PROVENANCE, exact branch + version gate.
- `android/native-yandex-hooklab/ci/test_a1_482_status_restart_source_contract.py` — byte-by-byte сравнение A1-481 аудиоклассов и GOLDEN 9, whitelist кода, exact restartOnce safety check, строгая привязка текущей песни к статусу, forbid fresh install.
- `docs/android/A1-482-UI-FORENSIC-RESTART-OWNER-TEST-20261220.md` — дизайн и ограничения автономной экрана, точное тестирование cold/warm и UI.

**Изменено:**
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`: нижняя универсальная `audioSourceProof`/«Источник звука уточняется» → отдельный per-song catalogue status **`approved` доступна; `none/pending` недоступна; `checking` проверяем; `unknown` ошибка**, без текста модерации. `canOpenStatusPanel=hasTrack&&allowedSigned` (все песни активны) → два ограниченных `canOpenSuggest` и `canOpenUpload`, где разрешение на POST `canSuggestWindow/canUploadWindow` **или** проверенный `windowPresence.matchesPublisher` для `pending/approved`. Финальные submit и серверные gates не менялись, duplicate cards сохранены. Notify upload/suggest тоже используют проверенные разрешения. Добавлен privacy-safe UI snapshot каталога и подтвердившегося FileInfo grant для первых трёх выбранных треков, без audio path writes. Длинное имя, короткая подпись прав и admin-only экспорт оставлены.
- `NativeA1481ForensicJournal.java`: salt+MediaSession ID стабильный fingerprint не меняется от позднего publisher ID; status `UNKNOWN/CHECKING/NONE/PENDING/APPROVED` и issuer join `VERIFIED_CATALOGUE/UNPROVEN`, FileInfo grant observed yes/no, отдельное `SELECTED_CATALOGUE_UPDATE` для того же выбранного трека; <=18 событий/5500 символов, только main UI, никому не выдаёт source→decoder proof.
- `CelikomRestartTrampolineActivity.java`: прежний простой белый `TextView` → фирменный зелёно-тёмный полноэкранный `showRestartCover()` в уже зарегистрированном выделенном процессе `:celikom_restart`; индикатор, название режима и безопасный fallback. **`restartOnce()` неизменен байт-в-байт**; no process/audio/nonce/timing/caching changes. Потенциальная мгновенная белая системная splash ещё не исключена на устройстве.
- `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`: embedded JS, status vs moderation, pending/approved просмотр только с verified identity, unknown/refreshing fail-closed, A/B/A HTTP/DOM/regression.
- `android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py` и `test_a1_397_song_identity_correlation.py`: source-shape assertions `canOpenStatusPanel` заменены раздельными `canOpenSuggest/canOpenUpload`.
- `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py`: add-only `(A1_482_BRANCH,24025608)`, все предыдущие exact version gates и owner signer неизменны.
- Этот постоянный `CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`, add-only.

**Удалённых файлов: НЕТ.** Compare: `https://github.com/manufact-test/nomusic/compare/4fbd01d4694b2c59b1806519e6859f49e80d5322...work/android-a1-482-ui-status-forensics-restart-cover-20261220`.

**Строго не трогались:** GOLDEN FileInfo/Cipher и 17 protected audio classes (включая publisher/decoder grant, `NativeModeAudioCacheKeyScope`, `NativeCurrentSong`, `NativeOwnerControlPlane`, `CelikomOwnedRestartRequest`, `ModeTransitionSourceReadWitness`), оригинальный единственный Yandex player и очередь/аудиокэш, сервер/авторизация/модерация, подписанный XAPK, owner signing keys. Не изменён ни один период, `FileInfo`, factory URI, декодер, media session/queue, права.

**Риски и проверка:** 3 телефонных capture A1-481 показали субъективно корректное Start/Stop/Start, но `SELECTED_TO_DECODER=UNPROVEN`. A1-482 не претендует на изменение звука. UI может показывать `unknown`, если нет точного publisher identity, вместо ложного разрешения отправки — это допустимый fail-closed, требующий пользовательской проверки. Брендированный OWN helper может не скрыть системную white launch window до onCreate, требуется HONOR 50 реальный тест. CI обязан подтвердить node embedded DOM/HTTP status suite, Android Gradle, exact helper host DEX, source contract, signed private APK. Статус HONOR 50 до доставки: **NOT TESTED**. В случае падения CI не писать PASS / не выпускать APK.

**Полный rollback без удаления:** чек-аут на `4fbd01d4694b2c59b1806519e6859f49e80d5322`; очистить только эти узкие изменения A1-482 (UI/forensic/visual helper/tests/packer/workflow/docs), не затрагивая защищённые audio-core и user data/cache; при необходимости сравнить фактическую установленную v24025607 с `af47048ddba73ffa292f3a5d76c689519ee1fb1f`; собрать новую owner-signed private APK **`versionCode > 24025608`** с тем же package/cert и `UPDATE_EXISTING` поверх 24025608. Нельзя ставить старую 24025607 APK как downgrade и нельзя делать uninstall/clear storage/cache/смену подписи. При отказе Android установить поверх — STOP.

**Послесборочные обязательные поля:** реальный `source_commit` из `BUILD-PROVENANCE.json`, GitHub Actions run/jobs, artifact ID, точное имя APK, bytes, SHA256 APK, SHA256 signer, CI status и непроверенный HONOR 50 audio/cover tests. Сначала сохранить три owner TXT по сценариям в `A1-482-UI-FORENSIC-RESTART-OWNER-TEST-20261220.md`, затем пользовательский GO.


### A1-482 — точные результаты первых CI и разрешение повторного signed build

Исходный build `50545816436` на source `b3ec621ec414e35fca364cbedd0a41f70affe677` — `validate-private-target-generators=SUCCESS`; `build-and-deliver=FAILURE` на `test_a1_405_http_js_integration.py` **до подписания/упаковки APK**. Android модуль компилировался. Причина — старый synthetic `webpanel-current-song.test.mjs` предполагал для авторизованных и неавторизованных одинаковый вывод каталога, хотя real HTTP fixture включает signed-out и выводит «Войдите, чтобы проверить версию песни CELIKOM». Ошибка в тестовом ожидании, а не в звуковой логике.

Внесены минимальные изменения **после предыдущего ledger**: `webpanel-current-song.test.mjs` — проверка ожидаемого signed-out label и refreshing состояния; `.github/workflows/android-a1-482-ui-status-restart-private.yml` — перенесена реальная Java HTTP→JS интеграция в ранний validate-job, до затратной сборки XAPK. Исходный checkpoint после исправлений **`2174bf23c05795135f63d763b2b33db25fb24fa7`**. Этот checkpoint с `validate-private-target-generators=SUCCESS` подтверждён GitHub Actions `50546477298`, `build-and-deliver=SKIPPED` (обычное поведение при коммите без build-only тега). Предшествующий `50545756664` был PASS на ранних вариантах кода, но финальное доказательство — именно `50546477298`.

До данного момента **ни одного** APK artifact с `versionCode=24025608` не создано (проверено по GitHub artifacts). Повторный private signed `UPDATE_EXISTING` разрешён только потому, что первая попытка остановилась до упаковки. В итоговой записи требуются именно реальный source SHA из `BUILD-PROVENANCE.json`, artifact ID, SHA256 файла и signer, явное `NOT TESTED` для HONOR 50/реального скрытия системного splash.

Rollback прежний: source `4fbd01d4694b2c59b1806519e6859f49e80d5322` → новая подписанная APK `versionCode>24025608`, **ни uninstall, ни Clear data, ни очистка кэша**; от подписанного 24025607 audio baseline не отходить.


## A1-482 — итоговая private APK v24025608, owner acceptance pending (20.12.2026)

**APK реально собрана, подписана и извлечена из одного приватного GitHub Actions artifact.** Имя `CELIKOM-A1-482-24025608-CATALOGUE-RESTART.apk`; exact `versionCode=24025608`; `versionName=2025.10.4 #120.1gpr`; пакет `pro.celikom.yandex.nativeclonelab`; размер **72 081 446 bytes**. ZIP содержит **ровно одну APK** и `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`, README. ZIP целый (`ZipFile.testzip() is None`). Извлечённая APK независимо проверена по `BUILD-PROVENANCE.json`, `SHA256SUMS.txt` и CI builder-report. Без публичного релиза.

**Источник истины — действительный `BUILD-PROVENANCE.json` в artifact:** `source_commit=4b1a06825256d4b7e2e295021b95e5e1d175d768`; `android_code_head=4b1a06825256d4b7e2e295021b95e5e1d175d768` (совпадают). Previous A1-481 source `af47048ddba73ffa292f3a5d76c689519ee1fb1f`; точный branch base от postbuild A1-481 `4fbd01d4694b2c59b1806519e6859f49e80d5322`; GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

**GitHub Actions:** `50546575598` — `https://github.com/manufact-test/nomusic/actions/runs/50546575598`. `validate-private-target-generators` job `155965996906` **SUCCESS**; `build-and-deliver` job `155966142140` **SUCCESS**. **Artifact ID `17332958580`**, имя `celikom-a1-482-24025608-catalogue-restart-private`; приватная ссылка `https://github.com/manufact-test/nomusic/actions/runs/50546575598/artifacts/17332958580` (хранение до 02.01.2027).

**SHA-256 APK:** `05a84c5c8beb59485e1d96b99601b09dd39ab6a31d13e677192b847eae2c422e`. **SHA-256 OWNER сертификата:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, совпадает с `owner_apk_installed_cert_sha256` предыдущей APK, `PERSISTENT_OWNER_SIGNER`. `install_mode=UPDATE_EXISTING`; `owner_apk_fresh_install_authorized=false`, никаких данных/кэша не удалять. ZIP digest — другая сумма, не путать с APK.

**Полный source compare:** `https://github.com/manufact-test/nomusic/compare/4fbd01d4694b2c59b1806519e6859f49e80d5322...4b1a06825256d4b7e2e295021b95e5e1d175d768`. **11 файлов изменено/добавлено; удалений нет.** Добавлены `.github/workflows/android-a1-482-ui-status-restart-private.yml`, `android/native-yandex-hooklab/ci/test_a1_482_status_restart_source_contract.py`, `docs/android/A1-482-UI-FORENSIC-RESTART-OWNER-TEST-20261220.md`; изменены `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py`, `android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py`, `android/native-yandex-hooklab/ci/test_a1_397_song_identity_correlation.py`, `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/CelikomRestartTrampolineActivity.java`, `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeA1481ForensicJournal.java`, `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`, `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`, этот `CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`. Суть и точное «было→стало» — в предсборочном разделе A1-482 и `A1-482-UI-FORENSIC-RESTART-OWNER-TEST-20261220.md`.

**CI PASS:** exact protected A1-481 audio/GOLDEN 9 byte comparison, initial owner + helper nonce/process test, source whitelisting, embedded JS DOM + реальная Java HTTP↔JS fixture, MP3/M4A preflight regressions, admin authorization tests, Android Gradle compile, separate host component DEX, pinned signed XAPK and original assets, owner signer verify, exact version/package check, one signed UPDATE_EXISTING APK proof. **NOT TESTED:** реальный звук на HONOR 50, переключение первой «2010» после cold update, Green→Yandex restart splash (не обещаем, что Android launcher системно не мелькнёт), UI pending/approved с настоящим аккаунтом после установки. `audio_tested=false`, `native_runtime_tested=false` из provenance — их не переименовывать в PASS.

**Приёмка телефона:** `docs/android/A1-482-UI-FORENSIC-RESTART-OWNER-TEST-20261220.md` — холодная «2010» + 5 Stop/Start одной песни (с паузой и воспроизведением) + A/B/A queue/cached; 3 TXT по отдельным режимам; нижний catalog `доступна/недоступна`/checking/ошибка без слова «на проверке»; зеленые карточки внутри разрешённых кнопок, без повторного POST; загрузка MP3/M4A; админ диагностика дважды >60sec; branded full-screen cover и возврат в Yandex. До результатов человека **не закрывать P0 как гарантированный GO**.

**Rollback без удаления:** исходная A1-481 HEAD `4fbd01d4694b2c59b1806519e6859f49e80d5322`; отменить только перечисленные A1-482 пути и собрать новую owner-private с **`versionCode > 24025608`**, прежний package/cert и `UPDATE_EXISTING`. Не ставить 24025607 как downgrade поверх 24025608, **не удалять приложение, не очищать данные, не трогать vendor cache**, при несовпадении signer или запросе удаления отказаться. Сохранить owner TXT перед recovery.


## A1-482 OWNER HONOR 50 ACTUAL RESULT — 20.12.2026 (handoff A1-483)

**Не новый релиз, source unchanged, APK v24025608 unchanged.** Реальная установленная APK v24025608 / source 4b1a06825256d4b7e2e295021b95e5e1d175d768 / GitHub run 50546575598 / artifact 17332958580 / APK SHA256 05a84c5c8beb59485e1d96b99601b09dd39ab6a31d13e677192b847eae2c422e / owner signer SHA256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf / UPDATE_EXISTING.

### OWNER AUDIO GO, VISUAL UI NO-GO
20.12 владелец выполнил многократные Stop/Start, повторы быстрых нажатий, перемотки/очередь: **всё слышимо работает нормально**. P0 Stop/Start **OWNER ACCEPTED; FROZEN**. Ранее описанная задержка первых ~6–10 песен не воспроизведена в этой серии. В 4 последовательных TXT видны versionCode 24025608, пять MAIN launches и четыре mode boundaries, helper VERIFIED_MAIN_PID, MAIN_TERMINATION_REQUESTED и LAUNCHER_START_ACTIVITY_RETURNED без new helper abort. Инструментальный decoder-source link остаётся **UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN**; не приписывать формального decoder proof. Аудио-подмену, fileInfo/cipher/cache, processing original PID, Start/Stop policy далее **не менять**.

**Открытый дефект #1:** пользователь сообщает постоянное «Источник звука уточняется» под песней вместо статуса версии; screenshot в 00:46 был до зафиксированного first_launch_v24025608 ~01:26:47 (UTC+3), значит этот снимок не является доказательством текущего v24025608 UI; наблюдение пользователя всё равно держать открытым. Реальный backend в каждом TXT: WINDOW_STATUS_PAYLOAD CHECKING→APPROVED, свежий forensic SELECTED_CATALOGUE_UPDATE APPROVED. Source v24025608 и module APK dex уже содержат «Версия песни CELIKOM доступна/недоступна», не старый текст. Проблема в runtime/смеси старых снимков/рендеринге должна расследоваться, без смены аудио/бэкенда. Для опорной рабочей логики UI статусов брать A1-480 source ref 43204f7e548223ce0686a9b7b5d05f72c9814e5e, **только UI-код**, не весь проект.

**Открытый дефект #2:** реальный белый full-screen helper «Перезапуск CELIKOM…» в 01:30 после установки v24025608, одновременно с обычной паузой песни при restart. В v24025608 signed APK classes2.dex новая зелёная Activity и enum BRANDED_RESTART_COVER_SHOWN **присутствуют**, а в owner TXT helper ACK/MAIN_PID_VERIFY есть, но BRANDED_RESTART_COVER_SHOWN отсутствует. Это не подтверждённая причина: investigate реальный runtime Activity/DexPathList/host packaging (или ранний launch), **не** повторять слепую замену background. Сохранить original restartOnce(), nonce, PID, delay, launcher, pause behavior.

**Owner files:** CELIKOM-A1-Diagnostics-1797719253463.txt, -1797719299007.txt, -1797719334926.txt, -1797719375073.txt, два screenshot по сообщению владельца (время 00:46 и 01:30). Raw owner logs не загружены в repo из соображений приватности; точные имена и sha256 указаны в docs/android/A1-482-OWNER-RUNTIME-AUDIT-20261220.md.

**Документация сохранена:**
- docs/android/A1-482-OWNER-RUNTIME-AUDIT-20261220.md — forensic, source-vs-runtime analysis, 4 owner TXT, image timing, binary checks.
- docs/android/A1-483-HANDOFF-STOPSTART-FROZEN-UI-RESTART-20261220.md — автономное полное ДЗ следующему чату.

**Изменённые в этой передаче файлы:** только два новых Markdown в docs/android и append-only этот ledger. Android/CI/бэкенд файлы не менялись; новых APK не создавалось. Работа следующего этапа A1-483 = ровно две UI-задачи (наличие версии + branded helper), одна новая private UPDATE_EXISTING APK **versionCode>24025608**, после source/CI/DEX/signer проверки, с сохранением пользовательских данных. Rollback: если A1-483 сломает звук, вернуть только A1-483 code changes к аудио baseline v24025608 source 4b1a068..., собрать ещё более высокий versionCode same cert/package. Не делать downgrade или uninstall.


## A1-483 — PREBUILD: восстановление native label и действительно исполняемого restart UI (20.12.2026)

База: exact accepted A1-482 source 4b1a06825256d4b7e2e295021b95e5e1d175d768; branch work/android-a1-483-status-runtime-cover-20261220. Frozen P0 Stop/Start A1-482 v24025608 OWNER ACCEPTED, APK SHA256 05a84c5c8beb59485e1d96b99601b09dd39ab6a31d13e677192b847eae2c422e. Target v24025609, UPDATE_EXISTING only, cert 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf, package pro.celikom.yandex.nativeclonelab.

ROOT CAUSE COVER: signed clone manifests declare android.app.Activity in :celikom_restart; real ExitCallsiteWitness.onOwnFrameworkHelperCreated intercepted framework onCreate and used old white TextView «Перезапуск CELIKOM…». A1-482 green CelikomRestartTrampolineActivity is in host DEX but is NOT this manifest class and never ran. New cover now renders inside live framework hook, with A1483_COVER_RENDER_ENTER and BRANDED_RESTART_COVER_SHOWN / A1483_COVER_RENDER_FAILED. OWN-only manifest theme Light.NoActionBar→NoActionBar, no component or restart change.

UI: NativeCelikomWebPanel versionLabel restored from A1-480 per-song presence model (approved→доступна, none/pending→недоступна, checking→проверяем, unknown→ошибка). Embedded NATIVE_JS, verified publisher CTA, pending/approved green cards, submit/admin/rights/MP3-M4A unchanged. Backend, NativeWindowSongPresence and player untouched.

FILES modified: ExitCallsiteWitness.java (visual hook only), NativeCelikomWebPanel.java (native availability label only), ci/a1_463_host_trampoline_manifest.py (OWN theme), ci/test_a1_463_host_trampoline_manifest.py (new theme assertion), ci/owner_2025_lspatch2_namespaced_clone_arm13.py (add-only exact A1_483_BRANCH/24025609 gate), this append-only ledger.
FILES added: ci/test_a1_483_status_restart_source_contract.py, .github/workflows/android-a1-483-status-runtime-cover-private.yml, docs/android/A1-482-OWNER-RUNTIME-AUDIT-20261220.md, docs/android/A1-483-HANDOFF-STOPSTART-FROZEN-UI-RESTART-20261220.md, docs/android/A1-483-IMPLEMENTATION-OWNER-TEST-20261220.md.

PROTECTION: 17 A1-482 protected audio files and GOLDEN 9 byte exact, unused CelikomRestartTrampolineActivity unchanged, native JS and canSuggestWindow unchanged. performOwnFrameworkHelperRestart and verifiedOwnFrameworkTransition exact unchanged. No Yandex, FileInfo/Cipher, cache, decoder, original player, timing, nonce, PID, user data or server edits.

CI / artifact / source SHA / APK SHA256 / cert actual verdict: PENDING until genuine signed GitHub Actions run. OWNER HONOR 50: NOT TESTED; no claim of runtime or sound GO until manual acceptance. In case CI fails: NO-GO, no APK passed off as working.

ROLLBACK: revert ONLY A1-483 paths to accepted source 4b1a06825256d4b7e2e295021b95e5e1d175d768; issue a NEW higher owner-signed versionCode for UPDATE_EXISTING. Never downgrade to A1-480, uninstall, clear data/cache or change certificate.

### A1-483 — единственный owner-private build-only запуск

После PASS в validation-only run 50549722087, source/manifest/embedded module checks закреплены. Следующий коммит только документации инициирует один signed BUILD v24025609 через заранее согласованный branch/version allowlist. До чтения фактического artifact и provenance все SHA256/APK/owner-runtime поля остаются UNVERIFIED. Версия 24025608 остаётся текущей принятой до отдельной телефонной проверки.


### A1-483 — ФАКТИЧЕСКАЯ PRIVATE APK v24025609, CI PASS / owner runtime PENDING (20.12.2026)

**Одна APK действительно создана:** `CELIKOM-A1-483-24025609-STATUS-RUNTIME-COVER.apk` (72 081 446 bytes). Исходный source commit **`1a13046846ac17565fcec9ba0bcad87d50a1de76`** независимо сверен с `BUILD-PROVENANCE.json` в скачанном GitHub Actions artifact; exact base accepted A1-482 audio source **`4b1a06825256d4b7e2e295021b95e5e1d175d768`**. Ветка `work/android-a1-483-status-runtime-cover-20261220`; build-only token выпущен однократно.

**CI run:** `50549840110`, https://github.com/manufact-test/nomusic/actions/runs/50549840110 ; validate-private-target-generators job `155976239812` SUCCESS; build-and-deliver job `155976452662` SUCCESS. **Единственный artifact ID:** `17334856987`, `celikom-a1-483-24025609-status-runtime-cover-private`, https://github.com/manufact-test/nomusic/actions/runs/50549840110/artifacts/17334856987 ; expires `2027-01-02T22:55:08Z`. ZIP: ровно одна APK, BUILD-PROVENANCE.json, SHA256SUMS.txt и README; `ZipFile.testzip() is None`.

**SHA256 ФАКТИЧЕСКОЙ APK (не ZIP!):** `4c0679c1e58bfc249a1c026aa295e3b07e6a8e90448492eac699b1c5e8e687dc`; независимо пересчитан из распакованного APK, совпадает с `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`, JSON в билдер-логе и физическим файлом. **Подпись owner certificate SHA256:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `owner_apk_signer_sha256==owner_apk_installed_cert_sha256`, signed package `pro.celikom.yandex.nativeclonelab`; exact `versionCode 24025609`, `PERSISTENT_OWNER_SIGNER`, `UPDATE_EXISTING`, fresh install unauthorized. Verified by signed CI `apksigner` and package/aapt/provenance checks; no uninstall, clear data/cache or downgrade.

**Упаковка/реальный класс:** root `classes.dex` + `classes2.dex`; единственный вложенный модуль `assets/lspatch/modules/pro.celikom.a1exitwitness.apk`. У внешней и внутренней APK ZIP CRC PASS; именно вложенный module DEX содержит `ExitCallsiteWitness`, `NativeCelikomWebPanel`, новые `A1483_COVER_RENDER_ENTER`, `BRANDED_RESTART_COVER_SHOWN`, `A1483_COVER_RENDER_FAILED`, status labels APPROVED/NONE. Старого текста `Перезапуск CELIKOM` в исполняемом модуле нет. CI `A1_483_FINAL_OWNER_SIGNED_ACTUAL_FRAMEWORK_HOOK_AND_DEX_GATE_PASS` плюс Android Manifest framework Activity/process gates. Факт реальной отрисовки на телефоне всё ещё только OWNER тест.

**Проверки:** exact protected 17 audio + GOLDEN 9 + unused host helper exact byte integrity, exact authorization/performOwnFrameworkHelperRestart unchanged, strict source whitelist, native WebPanel labels, embedded JS exact and A/B/A/Wave(12), verified CTA green cards and fail-closed, 54 HTTP GET / 20 state Java↔JS fixture, MP3/M4A/rights/admin permission gates, full Android module Gradle build, pinned signed XAPK and owner APK signature/package/update parity, DEX and zip, single artifact. **CI PASS не равен акустическому GO:** `audio_tested=false`, `native_runtime_tested=false`, HONOR 50 new cover/status/Stop-Start regression **NOT TESTED**. Предыдущий audio P0 A1-482 ACCEPTED/FROZEN, его изменения отсутствуют.

**Тест владельца:** install only atop 24025608; known APPROVED and NONE plus pending green-card, 10–12 смен A/B/A/Wave; STOP→START→STOP одна песня и новая тёмная заставка; сохранить два диагностических TXT и один скриншот нового экрана. Если любая аудио-регрессия, immediately OWNER NO-GO, не чинить audio наугад.

**Rollback:** revert ONLY A1-483 files to exact accepted A1-482 source `4b1a06825256d4b7e2e295021b95e5e1d175d768`, сохранить protected audio и пользовательские данные; rebuild higher versionCode with same signer/package and UPDATE_EXISTING only. Никакого отката всей программы к A1-480, uninstall/downgrade/cache clearing.

## A1-484 — PREBUILD: UI playback status vs catalogue and Upload green pending card (20.12.2026)

**Exact base:** Accepted A1-483 v24025609, source 1a13046846ac17565fcec9ba0bcad87d50a1de76. A1-482 P0 Stop/Start frozen; 18 protected audio/trampoline classes + actual ExitCallsiteWitness restart helper byte-identical to A1-483; no cache, FileInfo/Cipher, decoder or original Yandex modification. Branch work/android-a1-484-restore-playback-status-and-upload-card-20261220. Target v24025610 UPDATE_EXISTING, owner cert 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.

**Root cause:** A1-482/A1-483 replaced the under-track playback/mode status with per-track catalogue availability; owner screenshots showed APPROVED/NONE labels beneath songs, which were never proof of live decoded sound. A1-483 owner TXT confirmed actual result APPROVED and NONE, HTML/JS evaluated, branded restart cover present. For Upload pending: current JavaScript gating accepted an already submitted status only when catalogue ID verification was true, even though server had already returned successful upload pending for this exact session.

**Changed UI:** NativeCelikomWebPanel.java: eliminate availabilityLabel from under-track field, use only mode/playback status, with truthful START text «Режим CELIKOM включён · воспроизведение идёт» and STOP «Играет оригинал Яндекса»; no source-to-decoder proof claimed. Status code and server requests kept behind two verified green CTA cards. For exact same identity after server upload pending, allow opening the green pending card, but never resubmit; prevent identity carry-over on song change. Java versionLabel compatibility also now uses existing connectionLabel. webpanel-current-song.test.mjs tests A/B/A, 54 HTTP fixture statuses, old upload/suggest grants, new mode/accepted-upload UI.
**New:** ci/test_a1_484_playback_status_and_upload_card_contract.py, dedicated owner-private workflow android-a1-484-playback-status-upload-card-private.yml, docs/android/A1-484-PLAYBACK-STATUS-AND-UPLOAD-CARD-OWNER-TEST-20261220.md. Owner builder extended only for (A1_484_BRANCH,24025610). Previous workflows untouched.

**PREBUILD:** Source SHA, CI run, APK SHA256 and owner app verdict not yet recorded. A1-484 owner Android runtime NOT TESTED. In case CI failure NO-GO; audio/StopStart changes prohibited. Permanent safe fallback is already accepted A1-483 v24025609. Rollback by reverting A1-484 UI paths only to its accepted A1-483 source and rebuilding higher owner-signed versionCode UPDATE_EXISTING, no uninstall/cache clear/downgrade.

### A1-484 — owner-private single build requested

Validation-only GitHub Actions run 50604832302: SUCCESS (Node real WebPanel and HTTP/Java, owner rights/admin, A1-484 byte-exact audio and Android restart test). This exact source commit requests one signed APK v24025610 under existing signer, UPDATE_EXISTING only. No new audio modifications. CI provenance, APK SHA256 and owner-runtime verdict must be filled only after actual successful artifact inspection.


### A1-484 — SINGLE SIGNED ARTIFACT VERIFIED / OWNER RUNTIME PENDING (20.12.2026)

**Exact APK:** CELIKOM-A1-484-24025610-PLAYBACK-STATUS-UPLOAD-CARD.apk, 72 081 446 bytes, SHA256 0eebd06a73401473ad9b0f508ae4d9de520888e30d17442821a8503b09b9b3ec (independently recomputed from actual downloaded GitHub artifact ZIP, matches BUILD-PROVENANCE.json and SHA256SUMS.txt).
**Source SHA:** b30e76efa931fbb280552be3cbf7d5e3f11c33d4. Exact frozen A1-483 audio base: 1a13046846ac17565fcec9ba0bcad87d50a1de76. A1-482 P0 audio accepted. Source branch work/android-a1-484-restore-playback-status-and-upload-card-20261220.
**CI:** GitHub Actions run 50604956820, https://github.com/manufact-test/nomusic/actions/runs/50604956820. validate-private-target-generators SUCCESS, build-and-deliver SUCCESS. Exactly one private artifact: ID 17356764540, celikom-a1-484-24025610-playback-status-upload-card-private, https://github.com/manufact-test/nomusic/actions/runs/50604956820/artifacts/17356764540, expires 2027-01-03T09:08:28Z.
**Signer:** persistent owner certificate SHA256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf, owner_signer_verified=true, same installed cert, package pro.celikom.yandex.nativeclonelab, versionCode 24025610, UPDATE_EXISTING, fresh install unauthorized. APK validated by signer, aapt, source/version checks in GitHub CI; no release to public.
**Independent ZIP/DEX:** downloaded artifact ZIP CRC PASS with exactly 1 APK + provenance + checksums + README. APK ZIP CRC PASS, one embedded Xposed module ZIP CRC PASS. Embedded module DEX includes current playback labels, acceptedUploadIdentity, BRANDED_RESTART_COVER_SHOWN. FULL CODE PROTECTION PASS: only NativeCelikomWebPanel.java changes in runtime app Java; all 18 protected audio/trampoline classes and actual ExitCallsiteWitness.java identical to A1-483. UI tests A/B/A My Wave(12), HTTP->Java->JS 54 requests/20 states, strict submit and green cards PASS. Admin/rights guard PASS.
**Owner acceptance:** NO HONOR 50 direct test of the new APK yet; no live source-to-selected-decoder proof. STATUS: SIGNED CI ARTIFACT VERIFIED, OWNER AUDIO/UI NOT TESTED. Status under song reports enabled playback MODE instead of proving actual decoded source. OWNER must check and accept; avoid premature GO.
**Rollback:** revert only A1-484 WebPanel/test changes to exact accepted A1-483 source 1a13046846ac17565fcec9ba0bcad87d50a1de76; repackage with a HIGHER versionCode than 24025610, same owner certificate/package, UPDATE_EXISTING. No uninstall/cache/data clear/downgrade. A1-483 signed APK remains safe reference.


## A1-485 — GOLDEN under-song status and Windows contribution-state rules (20.12.2026)

**Base:** A1-484 signed 24025610, CI source b30e76efa931fbb280552be3cbf7d5e3f11c33d4; branch source a612abd8b87fefbbb50348b7b7fbdd188058e499. Owner reports 24025610 regression: invented «Режим CELIKOM включён · воспроизведение идёт» under song, approved song has clickable Suggest/Upload and redundant green card. One-letter «в» orphan in upload green copy. Screenshot at 12:26 on HONOR 50.
**GOLDEN text source:** 24025593 commit 8bd2a7cc278f32ded8a262bb14a4026bf42847b7, NativeWindowSongPresence.View.label: approved «Версия песни CELIKOM доступна для подмены», none «Версия песни CELIKOM ещё не загружена», pending «Версия песни CELIKOM на проверке». Java WebPanel versionLabel restored to presence.label and GOLDEN JS default; A1-484 invented status removed.
**Windows contribution semantics source:** CompactContributionMemory.ParseState(request_status != upload status). User's Android-specific approved policy overrides current Windows presentation: approved both buttons disabled and panels closed, pending audio both open read-only info card, proposed-only Suggest shows already proposed but Upload remains form, none new actions allowed only when exact validated ID/rights. Incoming pending always fail-closed for file submit. NBSP for Russian «у администраторов», «в CELIKOM» avoids single-letter preposition at line end.
**Source branch:** work/android-a1-485-restore-golden-status-and-window-contribution-rules-20261220. Target 24025611 OWNER signer only, UPDATE_EXISTING, previous 18 frozen audio classes + actual ExitCallsiteWitness.java and restart helper byte-identical to A1-484. Only NativeCelikomWebPanel.java changes among app Java runtime. Tests: webpanel-current-song.test.mjs real JS DOM and new test_a1_485_golden_status_and_contribution_gates.py. Workflow android-a1-485-golden-status-windows-contributions-private.yml. Owner review doc docs/android/A1-485-GOLDEN-STATUS-WINDOWS-CONTRIBUTIONS-OWNER-TEST-20261220.md.
**PREBUILD:** validation, APK artifact and owner listening not yet accepted. Keep A1-484 v24025610 valid fallback until owner tests. Do not uninstall, clear data/cache or downgrade. Rollback by new higher owner-signed versionCode, restoring only WebPanel from accepted A1-484 if necessary.

### A1-485 — validation complete; one owner build requested

GitHub Actions validation-only run 50608626344 SUCCESS, exact mobile JS DOM GOLDEN status + approved-disabled/pending-info/requested-upload PASS; 54 local HTTP->Java->JS, source owner safety and audio/GOLDEN contracts PASS. Commit requests exactly one owner-signed 24025611 UPDATE_EXISTING via existing certificate and one private artifact; CI provenance + APK SHA and owner HONOR 50 listening are pending, not a released/accepted phone runtime yet.


### A1-485 — signed private APK VERIFIED / HONOR 50 owner acceptance pending (20.12.2026)

**Exact APK:** CELIKOM-A1-485-24025611-GOLDEN-STATUS-CONTRIBUTIONS.apk, 72,081,446 bytes, independently recomputed SHA256 `3266c39b1dc9cd8b35ccacb9c9bd78b9c03fbde5afbdda3f2f708df198abff3a`, identical to BUILD-PROVENANCE.json and SHA256SUMS.txt. Private artifact ZIP CRC PASS; resulting APK CRC PASS; embedded Xposed module APK CRC PASS.
**Source:** exact immutable build commit `d0aa52bb6c83cb83f820fa8b4172aa3b33eb4806`, branch `work/android-a1-485-restore-golden-status-and-window-contribution-rules-20261220`. Audio and actual framework restart helper identical to A1-484 accepted build. Only app runtime class modified: `NativeCelikomWebPanel.java`.
**CI:** GitHub Actions run 50608708520 https://github.com/manufact-test/nomusic/actions/runs/50608708520, validation SUCCESS, build-and-deliver SUCCESS. Exactly one owner-private artifact ID `17359351406`, name `celikom-a1-485-24025611-golden-status-windows-contributions-private`, expires 2027-01-03T09:47:03Z.
**Identity:** package `pro.celikom.yandex.nativeclonelab`, versionCode `24025611`, owner certificate SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; owner_signer_verified=true, only UPDATE_EXISTING. CI verified package/version and signer.
**Independent embedded DEX marker audit:** all 3 precise GOLDEN strings found, `Эту песню уже предложили` found, `acceptedUploadIdentity` found, existing branded restart witness `BRANDED_RESTART_COVER_SHOWN` found; invented `Режим CELIKOM включён · воспроизведение идёт` absent.
**Scope:** approved both top CTA disabled; verified audio pending informational panels, no resubmit; suggestion request pending only Suggest informational, Upload remains enabled when exact version status none; lower status authentic GOLDEN `versionLabel` not mode. Russian nonbreaking spaces in info cards.
**Important:** this is a signed CI artifact, NOT confirmed successful UI/listening test on HONOR 50. `native_runtime_tested=false`, `audio_tested=false` in provenance. Owner acceptance remains `PENDING`; do NOT mark product release accepted before phone report. Install only over v24025610 without clearing data.
**Rollback:** revert WebPanel to A1-484 code, reissue APK with versionCode greater than 24025611 and same owner certificate; do NOT uninstall/clear or attempt downgrade.


### 20.12.2026 — OWNER ACCEPTANCE A1-485 v24025611 (HONOR 50); new working baseline

Owner installed and tested signed A1-485 v24025611 on HONOR 50 and reports «Да, всё отлично», «кнопки вроде по правилам, всё окей», «последняя версия, можешь считать хорошей». **ACCEPTED AS CURRENT WORKING BASELINE**, replacing the previous PENDING owner acceptance note above; prior provenance `native_runtime_tested=false` reflected only CI build time before this owner report, and is not modified retroactively. Song GOLDEN labels and proposal/upload/approved/pending CTA behavior accepted by owner. No evidence that this changes original frozen P0 Stop/Start audio or its restart mechanism. No new APK produced here.

**One cosmetic UI follow-up only:** upload-rights checkbox text `Подтверждаю права на этот аудиофайл.` appears oddly wrapped over two lines on the HONOR 50 screenshot 13:02 (song «Предубеждение и гордость — Марсель», 03:28) despite visible unused right-hand area; investigate actual label/flex/grid sizing, `text-wrap:pretty` and typography. Do not merely shrink the font, modify wording silently, or drop the required rights confirmation. Owner asked next chat to READ only and STOP until other tasks are provided. Detailed handoff: `docs/android/A1-486-HANDOFF-A1-485-ACCEPTED-RIGHTS-CHECKBOX-ONLY-20261220.md`.

**Exact accepted APK/source are unchanged:** signed APK `CELIKOM-A1-485-24025611-GOLDEN-STATUS-CONTRIBUTIONS.apk`, SHA256 `3266c39b1dc9cd8b35ccacb9c9bd78b9c03fbde5afbdda3f2f708df198abff3a`, source SHA `d0aa52bb6c83cb83f820fa8b4172aa3b33eb4806`, CI `50608708520`, cert SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Later documentation commits do not change signed APK bytes. No uninstall/data clear/downgrade. Only future explicit permission can authorize new build with higher versionCode and same cert.


## A1-485 v24025611 — NEW OWNER GOLDEN, IMMUTABLE RECOVERY POINT (20.12.2026)

Owner HONOR 50 accepted source `d0aa52bb6c83cb83f820fa8b4172aa3b33eb4806`, exact APK `CELIKOM-A1-485-24025611-GOLDEN-STATUS-CONTRIBUTIONS.apk`, SHA256 `3266c39b1dc9cd8b35ccacb9c9bd78b9c03fbde5afbdda3f2f708df198abff3a`; CI run 50608708520 / artifact ID 17359351406. **Preserved directly on immutable-meaning dedicated branch** `golden/android-a1-v24025611-a1-485-accepted-20261220` at exact APK source SHA, separate from later documentation commits and next implementation. Package `pro.celikom.yandex.nativeclonelab`, cert SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. No overwrite or rebuild of accepted APK. Previous GOLDEN v24025593 remains historical audio reference only.

## A1-486 — first Start after email, rewards/friends UI and full rights width (20.12.2026)

**Branch:** `work/android-a1-486-trial-benefits-rights-20261220` derived from A1-485 acceptance documentation head `df751b056952c1efee287af84a493cc7dc66d129`; current accepted APK source remains `d0aa52bb6c83cb83f820fa8b4172aa3b33eb4806`.
**Target:** `versionCode 24025612`, single owner-signed private APK only if exact branch allowlist, CI success, same certificate and `UPDATE_EXISTING`. **Build status: NOT BUILT, SHA/CI/artifact pending**. No phone runtime or audio acceptance yet.
**App Java runtime diff:** only `NativeCelikomWebPanel.java`. Email register/verify/login no longer silently invoke Start; verified user deliberately presses the existing Start, at which time one-time 259200-second server trial begins. On enabled Start WebPanel refreshes entitlement for accurate UI. Fixed checkbox rights wrapping by dedicated text span + full-width grid label, preserving required and actual 13px size. Signed-in «Бонусы и друзья» now always visible with separate «За песни» from genuine `rewards` endpoint and «За друзей» from genuine `referrals` endpoint; unavailable features are explicitly labelled, friend monetary rewards remain unimplemented.
**Protected:** exact A1-485 GOLDEN audio/StopStart/owner restart helper and 20 protected Java files, host manifest, Windows, server entitlements/paid gating/rewards/referrals, FileInfo/Cipher/cache/decoder/original Yandex. No installation/uninstall/clear-data/downgrade.
**Source controls:** `android/native-yandex-hooklab/ci/test_a1_486_trial_benefits_rights_contract.py`, branch/version-only signer allowlist addition in `owner_2025_lspatch2_namespaced_clone_arm13.py`, dedicated `android-a1-486-trial-benefits-rights-private.yml`; owner acceptance instructions in `docs/android/A1-486-TRIAL-BENEFITS-RIGHTS-OWNER-TEST-20261220.md`.
**Rollback:** maintain accepted GOLDEN branch and exact APK; any further installer APK must monotonically increase versionCode above last installed, same package/cert, restoring only WebPanel if necessary. Never downgrade by clearing/uninstalling.

### A1-486 owner-private build request

A1-486 source and validation-only CI run 50612343701 passed; authorized exactly one v24025612 signed owner-private build, UPDATE_EXISTING only. No acceptance or APK hash assumed before actual artifact verification.


### A1-487 — notification actions and customer wording, v24025613 candidate (20.12.2026)

**Owner-authorized scope:** isolated quick fixes only; long-running false-NONE/metadata/duplicate bug intentionally deferred to next task. **Accepted prior GOLDEN v24025612** at `golden/android-a1-v24025612-a1-486-accepted-20261220` source `544df47796842040001b95eec92c65f5df743568`, APK SHA256 `71d5feda8977d6f98836ca2ef103a49904628ecff745251c8fde8e42fed599bc`. Previous owner GOLDEN v24025611 kept separately.

**Working branch:** `work/android-a1-487-notification-benefits-copy-20261220`. **Target v24025613**, package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, owner-signed private UPDATE_EXISTING only; **NO uninstall, clear-data, downgrade**.

**Runtime source delta:**
- `NativeCelikomNotification.java`: notification read-only `NativeWindowSongPresence` observer. Actions only when `none` is confirmed for exact revision/owner and after signed-grant evidence guard; hide on `approved/pending/unknown/checking`, stale or sign-out. No local player. The existing metadata resolver *including numeric fallback*, which may yield false NONE, is unchanged pending the next major issue.
- `ExitCallsiteWitness.java`: **exactly one constructor invocation** gains `()->nativeOwnerControl` for notification-only GET access; **all other original bytes identical to GOLDEN**. Audio, StopStart, restart, original player, FileInfo/Cipher/cache/decode unaffected.
- `NativeCelikomWebPanel.java`: only JavaScript UI text: remove payment-in-development phrases and referral unavailability statements, retain actual server values and the valid discount-time explanation.
- `NativeWindowSongPresence.java`, `NativeCurrentSong.java`, `NativeOwnerControlPlane.java`, all other Java components, PHP server, Windows, installed Yandex vendor bytes unchanged.
- `android/native-yandex-hooklab/ci/test_a1_487_notification_benefits_contract.py` freezes exact `544df477` source and allowlist. Signer allowlist adds only `(A1_487_BRANCH,24025613)`. Dedicated `.github/workflows/android-a1-487-notification-benefits-private.yml` validates before its separately token-triggered owner-signed build.

**Build status at creation:** source prepared; tests and actual APK pending. This ledger entry MUST be updated with real source SHA, CI run ID, artifact ID, APK SHA256 and owner acceptance status once verified. Until HONOR 50 accepts, **v24025612 remains current GOLDEN**. Acceptance instructions `docs/android/A1-487-NOTIFICATION-BENEFITS-OWNER-TEST-20261220.md`.

**Build authorization:** A1-487 read-only source-validation CI run 50617899098 PASS; authorized ONE owner-signed 24025613 UPDATE_EXISTING APK; signer and exact SHA/artifact must be verified before delivery. No GOLDEN promotion until HONOR 50 owner testing.


## A1-488 — ложный NONE при работающей аудиоподмене; 24025614 owner candidate (20.12.2026)

**СТАТУС: КАНДИДАТ; HONOR 50 ОЖИДАЕТСЯ.** Единственный и неизменный GOLDEN A1-487 24025613 в ветке `golden/android-a1-v24025613-a1-487-owner-accepted-20261220` на точном исходнике `f54cb32711ae50d95a9e7706f433f9d68b318bf5`. Никакие эксперименты не изменяют эту GOLDEN.

**Изолированная кандидатная ветка:** `investigate/android-a1-488-false-none-root-cause-20261220`, начата строго от указанного GOLDEN, target versionCode `24025614`, package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, UPDATE_EXISTING, только одна приватная signed APK после обязательных проверок. Build run, source_SHA, artifact_ID, APK_SHA256 заносить по факту; пока НЕ ВЫПУЩЕНО.

### Корень, точный существующий сигнал и read-only проверка каталога

В A1-487 `NativeWindowSongPresence.applyMetadata()` после отсутствия exact metadata row (`not_indexed`) выполнял `NativeYandexTrackLink.trackId(songId)` и `tracks/version-status?track_id=...`, получая ошибочный `none` для иначе идентифицированной песни. `NativeCelikomWebPanel.windowVersionStatus()` игнорировал принятые и строго привязанные к текущей песне данные `NativeCurrentSong.state().versionStatus` и `hasSignedGrantApproval()` из **уже работающего** FileInfo/grant аудиомеханизма; статус и CTA основывались только на параллельном каталожном lookup.

Реальная production SQL READ-ONLY, GitHub workflow #50624421904 и #50624481233: «Ау — 10AGE, Ramil'» `144530503`, artist `10AGE, Ramil'`, `album=''`, duration `180872`, APPROVED active; «Крылья» `50163052` SLIMUS, Ай-Q / «Мимими» / `272700`, APPROVED; отдельная «Крылья» `50163063` SLIMUS, Ай-Q, IGNAT BEATZ / «Холодно» / `284400`, APPROVED; «Хлоп-Хлоп» `42498648` GUF, Птаха / «Город дорог» / `163360`, APPROVED. **«Всем берегам — Баста, CENTR» не найдена** ни по названию «берег», ни в Basta/CENTR/ID-кандидатах в ограниченном read-only SELECT; нельзя объявить доказанный exact catalog approved. Сценарий audio-grant-корреляции остаётся owner-device проверкой.

### Точный code scope и ожидания A1-488

1. `NativeWindowSongPresence.java`: общий `selectedVersionStatus(...)` отдаёт приоритет только доказанной current-revision owner-bound положительной аудио/Publisher информации перед ложным независимым `none`, без подмены самой музыки. Остальные статусы/actual `none` остаются прежними. Общие *ограниченные* metadata-кандидаты: название сингла == display album -> дополнительная строгая проверка empty legacy album; строго помеченное «(Другая версия)»/«(Альтернативная версия)» -> сохранение полного набора артистов, album и duration и проверка каталожного названия без суффикса. Нет hardcoded song IDs, не смешивать «Крылья» разных edition.
2. `NativeCelikomWebPanel.java`: только source-bound current rev/owner-approved сигналы для статуса, версии подписи и CTA; прежние JS, CSS, HTML, согласованные карты, права, поддержка, бонусы A1-487 должны быть byte-identical.
3. `NativeWindowSongPresenceTest.java`: реально проверенные metadata-варианты, две редакции и My Wave real NONE, stale source/audio evidence, 163+ Java assertions; `test_a1_488_status.py`: точное сравнение frozen Java/JS/CSS/backend с GOLDEN; legacy `test_a1_405_status_trace_contract.py`: изменены только две устаревшие source-string проверки (source-aware status priority и refreshing), сохранив остальную матрицу.
4. `owner_2025_lspatch2_namespaced_clone_arm13.py`: только additive allowlist новой private branch/version `24025614`. Ни один audio/StopStart/FileInfo/Cipher/decoder/cache/restart helper/signature/signed Yandex источник не меняется.
5. `.github/workflows/android-a1-488-catalogue-readonly.yml`: SELECT-only real SQL evidence; `.github/workflows/android-a1-488-status-validation.yml`: static, integration/JVM, exact-file and rollback; `.github/workflows/android-a1-488-owner-private.yml`: isolated same signer/private UPDATE_EXISTING workflow, build-stage only from explicit `[build-only-a1-488]` commit; `a1_488_prebuild_diff_gate.py`: fail-closed full-index patch, old/new SHA256/Git blobs, per-file rollback verification on disposable worktree and immutable source manifest.
6. Документы `A1-488-ROOT-CAUSE-RESEARCH-20261220.md` и `A1-488-EXACT-DIFF-AND-ROLLBACK-PROTOCOL-20261220.md`: scope and exact audit. **Полный фактический diff + точные old/new hashes** должны присутствовать в GitHub Actions artifact и в owner APK bundle, полученных из immutable candidate HEAD. Ни APK, ни hashes не выдумывать заранее.

### Проверка/восстановление

Обязательные PASS: полный `A1_488_DIFF_EVIDENCE_COMPLETE_PASS` до упаковки, Java fixture + HTTP/JS+owner regressions, полный Android Java/Gradle compiler + actual protected-source tests, immutable branch/audio checksum. Отдельно проверяется signed package/version/signer/output SHA256. На HONOR 50 владелец проверяет «Ау», обе «Крылья», «Всем берегам», «Хлоп-Хлоп», 2010, My Wave real missing, A→B→A, panel/shade, Start/Stop. Никакого утверждения `OWNER_GO` без проверки.

**Точечный возврат**: на новой restoration branch от конкретного кандидата вернуть только файл через `git restore --source=f54cb32711ae50d95a9e7706f433f9d68b318bf5 -- <path>` или конкретный hunk через обратный diff; при новом added file `git rm -- <path>`. Для каждого файла проверить оригинальный GOLDEN Git blob + SHA256, остальные файлы не затрагивать. На телефон только новая подписанная версия с большим versionCode, без uninstall и очистки данных. Статус GOLDEN A1-487 не меняется.

**Pre-build validation 20.12.2026:** source-only/test/complete-diff workflow [#50625229738](https://github.com/manufact-test/nomusic/actions/runs/50625229738) SUCCESS at `dc7d024769793b877dc42caff75b69cb215ad2e7`; separate private owner workflow validation [#50625229802](https://github.com/manufact-test/nomusic/actions/runs/50625229802) SUCCESS. These are CI/source proofs only, NOT APK delivery or HONOR 50 acceptance. Next one-shot candidate build is explicitly marked by `[build-only-a1-488]` and must rerun all gates at exact final source; BUILD SHA/run/artifact/signature to append only when verified.


## A1-489 — ускорение статуса без изменения источника аудио (20.12.2026)

**СТАТУС: PRIVATE OWNER CANDIDATE 24025615, ещё НЕ GOLDEN; HONOR 50 владельцем НЕ проверен.** Единственный и неизменный принятый GOLDEN: A1-487 v24025613, `golden/android-a1-v24025613-a1-487-owner-accepted-20261220`, HEAD `f54cb32711ae50d95a9e7706f433f9d68b318bf5`. Пакет/подписант прежний; только UPDATE_EXISTING поверх установленной 24025614 или 24025613. Ветка `work/android-a1-489-status-resolution-20261220` начата ровно от собранной A1-488 `16f423f58b448c326c887400b42477892133b8b8`, не от GOLDEN с потерей A1-488 правок.

### Диагностика, проверенная по файлу владельца `CELIKOM-A1-Diagnostics-1797770796176.txt`

- **«Ау» — PASS на телефоне**: ранее ложное отсутствие, теперь сразу доступна. **«Хлоп-Хлоп» — PASS**, прежняя доступность не сломана.
- **«Крылья (Другая версия)» — статус APPROVED верен, но неприемлемая задержка.** Точная цепочка статуса revision=5, duration=284400: `METADATA_QUERY_STARTED elapsed_ms=567647492` → 24 HTTP metadata попытки, 23×`NOT_INDEXED`, 1×`APPROVED`, `METADATA_RESOLUTION APPROVED elapsed_ms=567651034`: ~3542ms в сетевой цепочке; затем CTA `S0_U0`. UI воспринимается ~8 секунд. Статус строился через **24 последовательных** независимых вызова из `NativeWindowSongPresence.resolveMetadataPath`. Другой одобренный одноимённый трек: id `50163052`, album «Мимими»/2 артиста/272700ms; правильная «Другая версия» id `50163063`, album «Холодно»/3 артиста/284400ms. Нельзя смешивать.
- **«Всем берегам» — отдельная история данных, НЕ косметический баг статуса.** В обрезанной prefix/tail диагностике нет её финальной статусной цепочки. В **production SQL READ ONLY**, GitHub Actions [#50627462088](https://github.com/manufact-test/nomusic/actions/runs/50627462088), проверены ВСЕ 1540 `tracks` (`service=yandex`), нет пустых title/artist, **нет записи с title «Всем берегам» / частью «берег», нет service_track_id `48591944`**, нет идентичной approved версии с подходящими 5:03 и Баста/CENTR. PHP `TrackUploadStatusService::state()` в отсутствие active replacement возвращает `none`, а `ResolveService::resolve()` использует тот же `CatalogRepository::findActive`. Поэтому обоснованного `APPROVED` для этой песни в каталоге сейчас нет: **не маскировать отсутствие версии** и не подменять идентификатор чужим треком. Для доступности нужен отдельно подтверждённый одобренный аудиофайл/запись в production catalog, а не патч статусной строки. Никаких записей в прод БД не внесено.
- Лог в заголовке `BOUNDED_PREFIX_AND_TAIL` и содержит `MAINLINE_DIAGNOSTIC_SESSION_GAP`; поэтому фактический MediaSession ID/альбом «Всем берегам» на устройстве данным файлом НЕ доказан.

### Изменения, границы и откат

1. `NativeWindowSongPresence.java`: изменён **только** read-only metadata resolver, сохранён первым оригинальный RAW exact-запрос, после `NOT_INDEXED` выполняются **не более четырёх одновременных запросов** с проверкой ВСЕХ канонических, переставленных artist-credit и edition-кандидатов. Переменный порядок ответов не меняет точности; разные кандидаты с разными ID/статусами → `unknown / ambiguous`; HTTP failure → fail-closed `unknown`; однозначное отсутствие → прежний fallback в текущий номер Yandex song; отсутствие/повторная песня / My Wave не наследуют `APPROVED`. Затронут только status/UI, **не audio hook, FileInfo, Cipher, decoder, Stop/Start, cache namespace, vendor Yandex, restart, server PHP/DB**.
2. `NativeWindowSongPresenceTest.java`: расширена реальная Java матрица на 24 async-probes, пик ≤4, ≤8 виртуальных волн, reverse-order replies, две «Крылья», conflicting publishers, network failure, raw early success, exactly-once callback; старые 163+ проверки retained. `test_a1_405_status_trace_contract.py`: обновлены только устаревшие строки, требовавшие именно serial recursion; identity, miss, ambiguity, trace всё проверяется. `test_a1_488_status.py`: только дополнительная статическая гарантия, что packer изменён ровно на один новый branch/version allowlist.
3. `owner_2025_lspatch2_namespaced_clone_arm13.py`: добавлен лишь `(A1_489_BRANCH, 24025615)`, старые версии/подписи/парсинг и все исполняемые audio части **не менялись**. Веточные private CI `.github/workflows/android-a1-489-catalogue-readonly.yml`, `android-a1-489-status-validation.yml`, `android-a1-489-owner-private.yml`; `a1_489_prebuild_diff_gate.py` выполняет полный **необрезанный** `git diff --binary --full-index` GOLDEN → точный candidate HEAD, проверяет SHA256 и Git blob каждого old/new файла, обратимость всего patch и отдельный `git restore` каждого файла на временном worktree без изменения остальных файлов. Всё evidence только GitHub, без Google Drive и лишних GOLDEN копий.
4. APK: package `pro.celikom.yandex.nativeclonelab`, versionCode `24025615`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` (все SHA/signing должны быть проверены на реально готовой подписанной APK). GitHub Actions run/artifact, source HEAD и точная APK SHA256 записываются **только после успешной сборки**, не заранее.

**Owner-check обязательно:** (1) «Крылья (Другая версия)» из «Холодно» должна быстро стать APPROVED; (2) второй трек «Крылья» из «Мимими» также получает свою одобренную версию, не чужой edition; (3) «Ау», «Хлоп-Хлоп» сразу доступны; (4) «Всем берегам» пока честно показывает отсутствие / требует отдельной каталогизации — если на телефоне реально играет CELIKOM, сохранить диагностику именно на этой песне для аудио-ID сверки; (5) новая песня из «Моей волны» по-прежнему предлагает загрузку только при уверенном NONE; (6) 10 быстрых A→B→A, шторка и кнопки не должны мигать; (7) несколько циклов Stop/Start и оригинал Яндекса без регрессий. **Никакого owner acceptance / GOLDEN promotion без ответа владельца.**

**A1-489 exact owner pre-build CI completed 20.12.2026:** [source/Java/status/rollback #50627990790](https://github.com/manufact-test/nomusic/actions/runs/50627990790) **SUCCESS** and [private owner packaging validation #50627990797](https://github.com/manufact-test/nomusic/actions/runs/50627990797) **SUCCESS** at source `2d656ae4d1b8a30a0fef5b110bc0f2a8e0df4270`. One explicit owner-candidate signing run follows. Real build SHA + artifact ID + APK SHA256 added only after verified output.

## A1-491 — canonical Floki status identity, v24025616, OWNER TEST CANDIDATE (20.12.2026)

- **Only accepted GOLDEN** is A1-487 24025613 at `f54cb32711ae50d95a9e7706f433f9d68b318bf5`; branch `golden/android-a1-v24025613-a1-487-owner-accepted-20261220` **unchanged**. A1-489 24025615 remains unaccepted experimental owner candidate. **A1-491 is NOT GOLDEN** until owner approval on HONOR 50.
- Isolated branch `fix/android-a1-491-floki-catalogue-identity-20261220`; source derived directly from frozen A1-489 `e101cf8d7c1371480eebcb39a12702f781a0141c`. New versionCode **24025616**, same package `pro.celikom.yandex.nativeclonelab`, expected signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, UPDATE_EXISTING only. No public release, no database writes, no original Yandex package changes.
- **Single catalogue authority:** `https://api.celikom.com/api/v1/` → FlokiNET (verified DNS `95.133.160.111`), DB `celikom_cutover_20261124`, 2312 `tracks`, 2245 `track_replacements`, 2239 `audio_assets`, 2234 approved active. Prior Hostinger SQL run counted only **old** 1540; all those 1540 publisher IDs plus their 1539 approved SHA256 media survive byte-identical on Floki (read-only parity run [50634593328](https://github.com/manufact-test/nomusic/actions/runs/50634593328)). **No dual catalogue used by new Android.** Every future Floki import becomes discoverable via the same API/DB; no static list or copied catalogue.
- Floki `Всем берегам — Баста, CENTR` is approved active Yandex ID **48591944**, MP3 verified. Live API service returns `APPROVED` for correct title/artist, duration 303010ms and DB album `''`; Yandex may display album `Баста+` and reordered artist credits (read-only run [50634217240](https://github.com/manufact-test/nomusic/actions/runs/50634217240)).
- Changes limited to status-only `NativeWindowSongPresence.java` and companion Java/Python/JS test harness, exact owner builder **branch/version allowlist**, build/CI workflows, docs. **NO** changed audio, FileInfo, Cipher, source/decoder, Stop/Start, restart, account, bonus, subscription, WebPanel UI source, notifications or media; evidence enforced before signing. Status resolver no longer trusts numeric MediaSession ID after `NOT_INDEXED`, so false `NONE` and duplicate upload CTA fail closed; existing unique catalogue ID remains valid `APPROVED`/`PENDING`, true NONE remains accessible only from independently source-bound publisher ID. Legacy albumless fallback tests precise same title, credits permutations ≤3, duration ±1500ms, excludes editions `Live/Remix/Remastered/Другая версия` and conflicts.
- CI: A1-491 identity-validation [run 50636341054](https://github.com/manufact-test/nomusic/actions/runs/50636341054) **PASS**; updated status trace static test and full owner prebuild [run 50636485763](https://github.com/manufact-test/nomusic/actions/runs/50636485763) **PASS** with `A1_491_DIFF_EVIDENCE_COMPLETE_PASS`. Owner APK **not yet built at this checkpoint**; pending CI on the exact build source SHA and owner signed artifact receipt below. A1-491 document `docs/android/A1-491-CANONICAL-FLOKI-STATUS-REPAIR-20261220.md`.
- Tests simulated Android HTTP response / WebPanel JS and existing Java status flow. **HONOR 50 test missing**, so cannot yet assert actual selected-song identity or audio behavior on phone. Critical QA: `Всем берегам` correctly approved, not fake NONE; `Ау`, `Хлоп-Хлоп`, distinct `Крылья` (50163052 vs 50163063), new genuinely missing My Wave (requires publisher proof), UI/shade CTA, rapid A→B→A, repeated reopen, Start/Stop+music original/CELIKOM, no silence or duplicate bonus.
- Rollback: original immutable accepted GOLDEN remains unchanged. Full-index A1-491 diff + per-file blob SHA256 and surgical restore instructions included in signed build workflow evidence artifact. For a failed owner APK, create new recovery branch and a newer versionCode signed by same owner; Android downgrade or losing owner data is not acceptable. Never reset/force-push GOLDEN.
- **P1** Крылья speed and **P2** Android updater intentionally deferred until explicit separate owner instruction. No server managed UI or download installer added.

**Owner-requested one-APK build trigger:** approved P0 implementation checkpoint `f67368905b2257dca68c31814fb10b0c458d826c`; sign only code 24025616 on this non-GOLDEN branch, exact tests and diff gate on resulting trigger HEAD, export private artifact for HONOR 50 QA; **do not deploy or mark GOLDEN**. Source code is unchanged by this documentation-only trigger.

### A1-491 FOLLOW-UP TASK QUEUE owner 20.12 — backlog only, no APK changes

After A1-491 owner testing, strictly one item at a time: **№2** «Крылья (Другая версия)» fast lookup (unchanged); **№3** Android «Бонусы и друзья» copy/data parity with extension, including exact understandable monthly approved-song earnings text («За одобренные песни за месяц»), no bonus-accounting changes; **№4** READ-ONLY investigation of possible Android background downloads/continuous activity, sporadic app restart while driving and unexpected next-song pause (distinguish Android OS/Yandex/Bluetooth/audio focus and CELIKOM; do not assume bug or alter Stop/Start); **№5** Android Update Center (former №3, explicitly last). Details in `docs/android/CELIKOM-ANDROID-AFTER-A1-491-TASK-QUEUE-20261220.md` at commit `7ea3440624e0fb36a8f12e323668fe04c4b0c1da`. Owner request registered while **A1-491 24025616 build #50636586915** was ongoing. Neither backlog change nor this docs-only entry enters the already pinned 24025616 APK; no GOLDEN promotion.

### A1-491 SIGNED OWNER TEST APK BUILD SUCCESS — 24025616, 20.12.2026

**Verified CI and build complete, owner phone QA NOT YET DONE; GOLDEN NOT CHANGED.** Exact signed binary source commit **`07544c3df993e0ed7f02bf7a690a422f62880fd7`**, branch `fix/android-a1-491-floki-catalogue-identity-20261220`. This was the triggering HEAD for run [50636586915](https://github.com/manufact-test/nomusic/actions/runs/50636586915). Subsequent docs-only commits on the branch do **not** enter this APK.

- Prebuild test/evidence job `156247101869`: **SUCCESS**, `A1_491_DIFF_EVIDENCE_COMPLETE_PASS`; 24 changed paths relative to immutable GOLDEN, full-index patch SHA-256 `d53cf4a09136cde1a23ab33ed6c51a0980a7458adff4320a2a235f72df7cf0a7`; full patch + manifest in artifact **`celikom-a1-491-exact-prebuild-diff`** (ID `17370073086`, ZIP SHA-256 `826ac5f282e2e9771f9fb1f4e6c9d6938fec0e0e249acb7c58d50cc6f66de2bd`). The pre-build check verified unchanged protected audio/StopStart and all JVM/JS/HTTP tests.
- Private owner signed build job `156247277108`: **SUCCESS**. APK `CELIKOM-A1-491-24025616-CATALOGUE-IDENTITY-OWNER-CANDIDATE.apk`, exactly **one APK** in output. Package `pro.celikom.yandex.nativeclonelab`; versionCode **24025616**; owner signing cert matches installed expected SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Install mode **UPDATE_EXISTING**; no fresh-install permission, no forced update, no public product release.
- Private download [owner APK ZIP artifact 17370846125](https://github.com/manufact-test/nomusic/actions/runs/50636586915/artifacts/17370846125), named `celikom-a1-491-24025616-catalogue-identity-owner-test-private`; ZIP size **52294466 bytes**, ZIP SHA-256 **`15212ff76771fbe9263ffde4a3faf884d4b89644e7fbd725471b7c9963f1e9ec`**. **This is the ZIP SHA, not the APK SHA**. Exact per-APK checksum is recorded in bundled `SHA256SUMS.txt` and owner receipt; do not substitute ZIP SHA for APK checksum.
- Build-only verdict: owner phone **NOT** accessed; audio on HONOR 50, real Yandex selected song status, Stop/Start and new owner-facing UI **NOT YET ACCEPTED**. Success is **CI, signer and artifact**, not proof of actual selected-song behavior. Owner must install over existing CELIKOM without uninstall and test «Всем берегам», «Ау», «Хлоп-Хлоп», 2 editions «Крылья», real absent My Wave song, shade+panel CTA and sound/StopStart.
- **No APK 24025617 generated**, no production DB write, no new GOLDEN. If this candidate fails, fix only isolated status paths on new version or restore named files from golden with a new higher signed code; preserve prior docs/tasks. Do not mark accepted until owner specifically confirms.

## A1-491 v24025616 — РЕАЛЬНАЯ ПРОВЕРКА HONOR 50 владельцем / checkpoint (20.12.2026)

- **Owner QA в пределах проверенного множества: GO.** Владелец установил 24025616 на HONOR 50, лично проверил множество загруженных песен и не увидел прежней ложной «версия CELIKOM не загружена» и пользовательских ошибок; сообщил «кучу песен проверил, всё хорошо вроде». Это подтверждение исправления отображения доступности песен в проверенном объёме, **не** утверждение, что вся библиотека/истинный NONE/все редакции/каждая цепочка Start/Stop перепроверены. По просьбе владельца 24025616 сохраняется **последним owner-проверенным источником для следующей кандидатной сборки**; историческая защищённая GOLDEN A1-487 24025613 и её ветка не изменены. A1-489 24025615 по-прежнему непринят.
- **APK exact source** `07544c3df993e0ed7f02bf7a690a422f62880fd7`, GitHub Actions `50636586915`, private artifact `17370846125`; **SHA256 APK** `2ff6bc3e4511c0c9e28b14cf0d53a5a405f0833e17f5b4a9a5ca2df75bfb3e6f` (вручную `sha256sum` файла и `SHA256SUMS.txt` в ZIP совпадают). Не перепутать с SHA256 ZIP. Owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`; update-only. **Никакого отдельного релизного APK после этой версии здесь не делалось.**
- Присланный владельцем локальный diagnostic `CELIKOM-A1-Diagnostics-1797777353602.txt` (3476 строк, 484911 bytes) содержит `METADATA_RESOLUTION=APPROVED` **9**, `WINDOW_MATCHED_ID=VERIFIED` **9**, `WINDOW_STATUS_APPLY=APPLIED` **9**; `SIGNED_GRANT=VALIDATED` и `DTO_PATCH=APPLIED` подтверждают успешные отдельные аудио-операции. В приватных digest нет прямой связи имени «Всем берегам» с log corr, владельческое воспроизведение — отдельное подтверждение UI.
- **Дефект полноты диагностики:** `DiagnosticSessionBuffer` 256 KiB (prefix 32 KiB + tail 224 KiB, отдельные priority 96 KiB): 2899 main событий / 598578 input bytes, `TAIL_DROPPED_EVENTS_1455`, `TAIL_DROPPED_BYTES_336720`, priority retained 128, dropped 0. Полный export включает ещё MODE/PASSPORT; `METRICA_EXCEPTION` наблюдалась, но диагностически установленного фатального crash/ANR нет. Имеются прочие NO_MATCH/STRICT_JOIN_* (сами по себе не playback failure). Лог содержит `MAINLINE_DIAGNOSTIC_SESSION_GAP`; нельзя заявлять «ошибок нигде не было» для отсутствующих серединных событий.
- Обнаружено конкретное несовпадение для будущей диагностики: `NativeCurrentSongStatusTrace.shouldEmit` проверяет строку `NO_UNIQUE_CANDIDATE`, а сохранённые `FILEINFO_BIND/NO_MATCH` часто говорят `NO_UNIQUE_CURRENT_REVISION_CANDIDATE` (**58**), что оставляет лишние повторы. Это **не подтверждённая причина ложной недоступности песни**; это подтверждённый кандидат улучшения логирования.
- **Следующий ОБЪЕДИНЁННЫЙ план A1-492 / v24025617:** (A) локально очищенная диагностика, правильный semantic dedup, при нужде bounded capacity + coverage counters и deep fallback; (B) точная быстрая edition-aware проверка `Крылья (Другая версия)`, сохраняя различие `50163063` / `50163052`. **Одна приватная owner-signed APK после обеих реализаций.** Version 24025617 — только резерв; source commit/CI/artifact/APK SHA256 и телефонные тесты для неё отсутствуют и не должны быть фиктивно заполнены. Следующему чату ДЗ `docs/android/A1-492-NEXT-CHAT-DIAGNOSTIC-CLEANUP-AND-KRYLYA-SPEED-HANDOFF-20261220.md`. №3 бонусы, №4 фон, №5 update, №6 лицензии+public source — только потом и в указанном порядке.


## A1-492 — diagnostic compaction and «Крылья (Другая версия)» latency, 24025617 (20.12.2026)

**СТАТУС: ИСХОДНЫЕ ПРАВКИ, ПРЕДСБОРОЧНАЯ ПРОВЕРКА.** Проверенный владельцем на HONOR 50 A1-491 / 24025616 остаётся рабочей точкой: signed APK исходник `07544c3df993e0ed7f02bf7a690a422f62880fd7`. A1-487 / 24025613 golden commit `f54cb32711ae50d95a9e7706f433f9d68b318bf5` и её protected branch неизменны. A1-492 branch `fix/android-a1-492-diagnostics-krylya-20261220` начат от HEAD A1-491 `8b6fc235f52d90b36d0b062758626845b4cd1378`, содержащего те же APK исходники `07544` и **только последующие handoff/docs**, без дополнительных исполняемых правок. Owner acceptance A1-492 **НЕ ЗАЯВЛЕНА**.

**Причины из настоящего owner export `CELIKOM-A1-Diagnostics-1797777353602.txt`:** `TAIL_DROPPED_BYTES_336720_EVENTS_1455_TOTAL_EVENTS_2899_TOTAL_INPUT_BYTES_598578_SESSION_CAP_BYTES_262144`, `PRIORITY_DROPPED_0`. Реальная причина повторяющегося `FILEINFO_BIND/NO_MATCH`: `NO_UNIQUE_CURRENT_REVISION_CANDIDATE`, а дедупликатор ожидал `NO_UNIQUE_CANDIDATE`. Самая частая рутина: `METRICA_API API_GET_REPORTER ENTER/RETURN`, `ACCOUNT_QUERY CLONE_OWN ONE`. Внимание: вложенные `PASSPORT` / `MODE` export sections остаются отдельными и не являются частью mainline ring.

**Было → стало в единственной версии 24025617:**
- `DiagnosticSessionBuffer.java`: session ring bounded 256→512 KiB, startup prefix 32 KiB неизменен, append только RAM без disk/network. Только заведомо дублируемые регистрационные/служебные `METRICA_API/ACCOUNT_QUERY/REGISTERED` теперь сохраняются в виде первого и каждого 64-го сигнала (регистрация — только первый), со счётчиками `MAINLINE_DIAGNOSTIC_COMPACT_SUMMARY`, `COMPACTED_EVENTS`, `COMPACTED_BYTES`. Увеличен явный priority набор результатов статуса/ошибок/restart/StopStart; старый `MAINLINE_DIAGNOSTIC_SESSION_GAP` сохраняется для честной фиксации выпадений. Исправлено обрезание UTF-8 по границе символа. Аудио/GUI код в этот класс не перенесён.
- `NativeCurrentSongStatusTrace.java`: дедупликатор распознаёт **оба** reason `NO_UNIQUE_CANDIDATE` / `NO_UNIQUE_CURRENT_REVISION_CANDIDATE`. Ключ привязан к session/media/publisher digest + revision/epoch/metadata callback + reason и к request correlation: одинаковые callback storms скрыты, разные track identity и FileInfo запросы сохранены.
- `NativeOwnerControlPlane.java`: у `customerGet` для **двух уже разрешённых** URL status-only каталога отдельный bounded pool 6 (вместо ожидания за customer/support через общий пул 2); транспорт, токены, API домен `https://api.celikom.com`, audio network + FileInfo lane, auth/support pool 2, Stop/Start — прежние.
- `NativeWindowSongPresence.java`: после оригинального RAW tuple `NOT_INDEXED` максимум **6 одновременных** strict HTTP metadata проб (ранее 4 логических, но только 2 физических воркера). **Не** удаляется проверка уникального ID, album, duration ±1500ms, полного списка артистов и qualifiers; конфликт ID/status или HTTP error → `UNKNOWN`. Исходные версии независимы: `Крылья` / `Мимими` / `50163052` / `272700` / 2 артиста и `Крылья (Другая версия)` / `Холодно` / `50163063` / `284400` / 3 артиста.
- `NativeCelikomWebPanel.java`: read-only trace `METADATA_FANOUT_SUMMARY` с числом HTTP probes и общей duration; `METADATA_RESOLUTION` теперь содержит end-to-end duration. Ни player, FileInfo, Cipher/decoder, restart helper, account, кнопки/CTA, server, БД, бинарные ключи/кеш, ни шторка по поведению не изменены.

**Проверки:** `.github/workflows/android-a1-492-validation.yml` исполняет JAVA `NativeWindowSongPresenceTest` (включая разные `Крылья`, reverse callbacks, conflicting status/IDs, A-B-A, My Wave), `NativeCurrentSongStatusTraceTest` (production actual reason), `DiagnosticSessionBufferTest` (15000 routine events, critical status+StopStart+exception retained, UTF-8 boundary), прежний JS/HTTP/static контракт и byte-identical frozen audio-source scope. Без `CI SUCCESS` сборку **НЕ** запускать. На HONOR 50 после APK измерить те же сценарии before v24025616 ~2с (оценка владельца) / after v24025617 по `METADATA_RESOLUTION.duration_ms`, предоставить реальные ms, не обещать теоретическое ускорение как факт.

**Единый owner candidate:** `24025617`, пакет `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING` **без удаления данных**. Перестройка источника именно из HEAD этой ветки с prebuild `ci/a1_492_prebuild_diff_gate.py`, проверкой неизменного GOLDEN, полным diff GOLDEN→HEAD и рабочего `07544`→HEAD, точными old/new SHA256 / Git SHA / обратным git apply и отдельными per-file restores. Записать сюда **только после успешной сборки** фактические `source_commit`, APK SHA256, CI run, artifact и прямую ссылку на отдельную APK, подписант, GO/NO-GO. Публиковать только как owner-only draft/private candidate, не как публичный release.

**Откат:** прежняя A1-491 / 24025616 source `07544c3df993e0ed7f02bf7a690a422f62880fd7` + подлинный signed APK сохраняются. Новую restoration-ветку формировать от точной базы с `git restore --source=07544c3df993e0ed7f02bf7a690a422f62880fd7 -- <конкретный файл>` или полный обратный patch A1-492; никогда не переписывать GOLDEN branch. При установке отката на телефон versionCode должен быть больше установленного; понижение напрямую через обычный update невозможно без риска данных.


**A1-492 PRE-BUILD GATES (verified 20.12.2026):** source/JVM 202 metadata statuses, 94 trace and compaction regressions, baseline source/edition-safe HTTP+DOM tests, `[validation run 50640475890](https://github.com/manufact-test/nomusic/actions/runs/50640475890)` **SUCCESS**. Full exact GOLDEN/owner 07544 source diff + per-file rollback/ABI/audio safeguards, source-only owner packaging validation `[run 50640479967](https://github.com/manufact-test/nomusic/actions/runs/50640479967)` **SUCCESS**. One explicit signed 24025617 APK build authorized by commit marker `[build-only-a1-492]`. **Это исходный GO на сборку, НЕ телефонная приёмка.** Точный signed source SHA, run, APK SHA256 и статус draft asset заполняются по реальному CI output после сборки.


**A1-492 ACTUAL SIGNED APK RECEIPT / 20.12.2026 (OWNER RUNTIME PENDING):**
- **Immutable built source commit:** `4db3535d2a81f30dc8eefe9b09d7d78b8518d208` (not the later documentation HEAD), branch `fix/android-a1-492-diagnostics-krylya-20261220`.
- **GitHub Actions build:** [run 50640551494](https://github.com/manufact-test/nomusic/actions/runs/50640551494), `validate-private-target-generators=SUCCESS`; `build-and-deliver` successfully compiled Java module, packaged and signed APK, ran checks including `aapt`, `apksigner verify`, verified single-apk and uploaded **artifact ID `17372246950`**, name `celikom-a1-492-24025617-diagnostics-krylya-owner-test-private`; artifact file is ZIP wrapper only.
- **APK direct extracted file:** `CELIKOM-A1-492-24025617-DIAGNOSTICS-KRYLYA-OWNER-CANDIDATE.apk`, **72,089,638 bytes**, **SHA-256 `f34355de77a4c234bfdb6959fc5601b28bc3d46cd938f61d4f9c3d2a096a5bfc`**, attested by build `BUILD-PROVENANCE.json` and independently verified after single-file extraction by connected owner ChatGPT session. Direct standalone APK attached in owner chat; no ZIP needed for install.
- **Package/version/signer:** `pro.celikom.yandex.nativeclonelab`; versionCode `24025617`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING` over known-good A1-491 `24025616` only. No uninstall/fresh install.
- **Important distribution-only failure:** trailing attempt to create GitHub draft release was rejected `HTTP 403 Resource not accessible by integration`; hence the *overall Actions run shows FAILURE* although all signing, size/cert/version, exact diff and artifact-upload steps were PASS. **No draft/public GitHub release was created; no permission or secret was changed; no second APK was built.** Standalone owner download was delivered by safely extracting the already signed Actions artifact into ChatGPT's file surface.
- **Test status:** static source/Java/JS/HTTP+diff CI PASS; **HONOR 50 runtime/audio/StopStart/speed NOT YET TESTED**. 491 remains last accepted owner-tested baseline. Read `METADATA_RESOLUTION.duration_ms` / `METADATA_FANOUT_SUMMARY.HTTP_PROBES_N` for `Крылья (Другая версия)`; check independent `Крылья` and Stop/Start. No new GOLDEN.


## A1-493 — 24025618, owner-only signed candidate (20.12.2026)

**Owner scope:** join (1) cold strict edition metadata lookup one request when deployed, (2) cold audio latency forensic (no speculative audio change), (3) extension-parity Android «Бонусы и друзья», (5) routine diagnostic compaction. **Not in this build:** background restarts/pauses, Android Update Center, licence/public GitHub, financial state changes, public rollout.

**Immutable bases:** GOLDEN A1-487 24025613 `f54cb32711ae50d95a9e7706f433f9d68b318bf5`; owner-accepted A1-491 24025616 exact APK source `07544c3df993e0ed7f02bf7a690a422f62880fd7`. A1-492 24025617 was phone-retested but no complete final GO. Neither historical branch, signer, package nor audio/grant/StopStart code changed. Signed owner cert expected `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. One APK v24025618 `UPDATE_EXISTING` over 24025617, no uninstall, no separate store release.

**Change summary:**
- Floki source narrow `GET /api/v1/tracks/version-status-by-metadata-batch`, authenticated status-only, read-only bounded GZIP candidate list (≤36 exact old metadata GET tuples, ≤30KiB decompressed). The first displayed raw tuple remains authoritative. Alias matching only with exact title/artist/album/duration, all existing rows must agree on publisher ID/status; conflict → `UNKNOWN`, never authorization, never cross-edition `APPROVED`. PHP regression covers separate `Крылья` / `Мимими` / `50163052` and `Крылья (Другая версия)` / `Холодно` / `50163063`.
- Android `NativeWindowSongPresence.resolveMetadataBatched` compresses 24 permitted edition variants into one bounded status-only request. Client `NativeOwnerControlPlane.customerGetAllowed` allows only strict Base64url route, metadata-specific pool unchanged. If Floki still returns 404, transparent fallback to EXACT A1-492 6-lane metadata fanout, preserving 24 probes and user-visible status correctness. **No production Floki deployment confirmed in this session.** GitHub commit by itself does not update Floki server; the one-HTTP speed improvement must be accepted only after live API deployment and real `METADATA_FANOUT_SUMMARY.HTTP_PROBES_1` on HONOR 50. Do NOT deploy to historical Hostinger Test.60.
- Android `NativeCelikomWebPanel`: under «Бонусы и друзья» shows real current-month cap from `GET rewards`, lifetime song bonuses/approved song count, available this month, carried to future, pending moderation. Friends show real registered count and the truthful status `Бонусы за оплату пока недоступны`. `server/src/Reward/*`, `Referral/*`, subscription/billing/auth remain frozen byte-for-byte; no made-up percentages or accruals.
- `DiagnosticSessionBuffer` now compacts repeated successful `METRICA_API API_REPORT_EVENT/API_DEVICE_ID`, `REPORTER_CALL REPORTER_EVENT`, `OWN_RES_ROUTE LATE_ALREADY_CACHED` at append-time first + every 64th. Same 512KiB buffer + independent priority ring, retained critical status/correlation/StopStart/HTTP failures/exception; per-family suppression counts. Diagnostic storm test covers 25k+ routine events and preserves cold audio pipeline stage records.
- Cold audio task: owner three-export forensic identified exactly one complete cold and one complete post-Start `PREFETCH→AUDIOTRACK_PLAY` correlation: 1809 vs 1177 ms, differing mainly `CODEC_START→AUDIOTRACK_PLAY` 925 vs 470 ms. This is **not** latency from UI Play to audible sound and cannot distinguish cold decoder/player/buffer/network definitively. No alteration to audio or Stop/Start without proof; new client still records these exact stages for repeated owner QA. Read `docs/android/A1-493-SOURCE-DELIVERY-HANDOFF-20261220.md` for evidence.

**CI evidence before owner-signed build:** A1-493 source/server/JVM/JS tests [validation run 50644635313](https://github.com/manufact-test/nomusic/actions/runs/50644635313) **SUCCESS** (PHP SQLite exact-edition, compressed batch with 1 HTTP and 404 legacy, source freeze, 202+ status cases, JS HTTP mocks, diagnostic storms). Source-only owner generator/checkpoint [run 50644635283](https://github.com/manufact-test/nomusic/actions/runs/50644635283) **SUCCESS**. Full exact GOLDEN and owner A1-491 change file SHA/patch/reversal manifest generated in private signing pipeline; no production Floki deployment. Owner QA pending. **Do not declare A1-493 accepted until independent HONOR 50 Stop/Start and audio + both editions + bonus values and owner diagnostics.**

**Rollback:** preserved A1-491 v24025616 source SHA `07544c3df993e0ed7f02bf7a690a422f62880fd7` and A1-492 signed candidate source `4db3535d2a81f30dc8eefe9b09d7d78b8518d208`. Restore exact changes from A1-493 full-index evidence in isolated worktree; for Android updating a lower version needs a higher monotonic versionCode signed by same owner, not uninstall or data loss.

**Pending signed receipt:** exact source commit/size/SHA256/workflow run/artifact ID to be filled only after actual signing; user will receive standalone `.apk` file, not ZIP.


### A1-493 ACTUAL SIGNED APK RECEIPT — 20.12.2026 (owner QA PENDING)
- **Immutable built source commit:** `9a79f7f3a176842cdbb6ae6d31c9c7004ab8f582` on `fix/android-a1-493-status-benefits-coldstart-20261220`. Documentation HEAD after this receipt is not the signed source.
- **Signing CI:** [GitHub Actions run 50644746263](https://github.com/manufact-test/nomusic/actions/runs/50644746263) **SUCCESS**; both `validate-private-target-generators` and `build-and-deliver` passed. Gradle built Android module; exact GOLDEN and A1-491 binary/source hashes, diff rollback manifests verified. `apksigner verify`, package/version and single APK checks PASSED. No draft or public release attempted.
- **Private uploaded artifact:** ID `17372749672`, `celikom-a1-493-24025618-batch-benefits-coldstart-owner-test-private`; ZIP archive is *build wrapper only*.
- **Actual standalone APK:** `CELIKOM-A1-493-24025618-BATCH-BENEFITS-COLDSTART-OWNER-CANDIDATE.apk`, size **72,089,638 bytes**, **SHA-256 `9c4f377d85bbe239d9c2e15f302faceb0da574a6cdf8a8eedc30e73f3f3d846b`**. Extracted as direct file in user chat and independently hash-matched `SHA256SUMS.txt` and `BUILD-PROVENANCE.json` (not the ZIP SHA).
- **Signer/package/update:** signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `pro.celikom.yandex.nativeclonelab`; versionCode `24025618`; `UPDATE_EXISTING`; `single_apk=true`; `audio_tested=false`; owner-accepted=false. No uninstall and no persisted-data reset.
- **Pre-release evidence:** [server/JVM/JS/status validation run 50644635313](https://github.com/manufact-test/nomusic/actions/runs/50644635313) and [source-only private packaging gate run 50644635283](https://github.com/manufact-test/nomusic/actions/runs/50644635283), both SUCCESS on the candidate code; signing workflow ran gates again at exact built source.
- **Unresolved external dependency:** Production Floki server `https://api.celikom.com/api/v1/` new PHP batch status endpoint was committed and PHP-tested but **NOT DEPLOYED/CONFIRMED** from the tools available in this chat. Current Android fallback on HTTP 404 uses original A1-492 24 probes, so phone speed benefit not yet proven. Cold first audio latency root cause not conclusively diagnosed or modified; do not claim fixed. Require real HONOR 50 QA, especially both `Крылья` IDs, Stop/Start, first-track latency, bonus values, `METADATA_FANOUT_SUMMARY.HTTP_PROBES_N` and diagnostic counters, before new GOLDEN.


### A1-493 OWNER NO-GO / My Wave, cold status latency, benefits (20.12.2026)

**Owner QA: REJECTED** for the *real signed v24025618*, source SHA `9a79f7f3a176842cdbb6ae6d31c9c7004ab8f582`. The user tested on HONOR 50, provided screenshot `Screenshot_20261220_184928.webp` and three diagnostic files `CELIKOM-A1-Diagnostics-1797781712898.txt` (initial Start), `1797781805031.txt` (Stop), `1797781862832.txt` (Start). **No GOLDEN promotion, no public rollout.**

- **Critical My Wave regression:** tracks not yet represented by a CELIKOM-owned version display `Не удалось сопоставить песню с каталогом CELIKOM` and disabled `Загрузить версию` / `Предложить песню`, regardless of Stop/Start. Screenshot `Юность — Ляпис Трубецкой`, 18:49. Source: `NativeWindowSongPresence.View.label()` contains that phrase since A1-491 (A1-489 had earlier `Песня пока не найдена в каталоге CELIKOM`). `NativeWindowSongPresence.applyMetadata()` produces UNKNOWN/not_indexed, while `NativeCelikomWebPanel.canSuggestWindow()` / `allowsSuggest()` and JS require verified catalogue ID + status NONE before allowing user actions. This gating predates A1-491 in some form: **do not claim a blind checkout of A1-487 solves My Wave**. Restore owner-observed pre-2300-catalogue functional UI specifically; do NOT import, recreate, or migrate 2300 songs, and do NOT invent a new ID resolver. No catalog-related negative text for otherwise valid Yandex songs. Preserve APPROVED/PENDING duplicate protections.
- **Unwanted status latency:** A1-493 new batch endpoint `tracks/version-status-by-metadata-batch` is missing on live Floki; all three diagnostics show `HTTP_404` immediately before older `CANONICAL_RETRY` status calls. Remove/don't use this newly added 404-triggering request for the next conservative candidate. Batch server code in GitHub was *not deployed*; do NOT deploy solely to justify this regression. Avoid claiming audio latency causation without direct proof. User confirms first track and general music responsiveness subjectively worse.
- **Benefits UX rejected:** Android currently has nested `За песни` and `За друзей` collapsibles inside `Бонусы и друзья`; must show all text directly on opening outer section. Remove invented `Оплата пока недоступна` and `Бонусы за оплату пока недоступны` from Android copy; restore exactly approved extension presentation without finance changes.
- Diagnostics evidence: `WINDOW_STATUS_PAYLOAD CTA_S0_U0` for UNKNOWN/not_indexed rows, actual `METADATA_HTTP_RESULT FAILED HTTP_404` and `UNKNOWN NOT_INDEXED` in initial/Stop/Start; there are also `CTA_S1_U1` for some verified NONE, demonstrating the issue is not missing HTML buttons. Mainline dropped events=0 and compaction active. Full test matrix/rollback constraints in [A1-494 handoff](A1-494-24025618-NOGO-RESTORE-MY-WAVE-BEFORE-CATALOGUE-AND-BENEFITS-HANDOFF-20261220.md).
- **Next:** A1-494 dedicated handoff, no additional Android/backend code changes and **no APK produced in this chat**. Candidate versionCode `24025619` only after complete validated changes; update-existing/same owner cert; GOLDEN A1-487 `f54cb32711ae50d95a9e7706f433f9d68b318bf5` and last limited-success A1-491 `07544c3df993e0ed7f02bf7a690a422f62880fd7` remain untouched. Background work, Update Center, licensing/public GitHub deferred.


### A1-494 — OWNER CORRECTION: ONE TASK ONLY (20.12.2026)

**Это последнее и единственно действующее решение владельца для следующего чата; оно отменяет предыдущую многозадачную передачу A1-494.**

**Задача №1 — восстановить прежний работающий механизм «Моей волны»** (как он работал несколько версий назад): вернуть правильный текст и функциональность «Загрузить версию» и «Предложить песню» для треков, на которые ещё не загружена версия CELIKOM, включая поведение при «Старт» и «Стоп». Не писать новые тексты или выдумывать новый путь: найти старую реально рабочую реализацию и вернуть её. A1-493 / 24025618 остаётся owner NO-GO. Исторический факт NO-GO не переписывать.

**Все остальные задачи — не в текущем ДЗ.** Следующий чат не занимается ими, пока владелец отдельно не поручит.

**Единственное действующее ДЗ:** [A1-494-ONE-TASK-RESTORE-MY-WAVE-20261220.md](A1-494-ONE-TASK-RESTORE-MY-WAVE-20261220.md). Предыдущий handoff с дополнительными пунктами аннулирован и перенаправлен на этот документ. Только документация; код и APK в этой передаче не менялись.


### A1-494 — FINAL OWNER SCOPE: ONE COMBINED TASK (1+2+3) (20.12.2026)

**Последняя корректировка владельца ОТМЕНЯЕТ предыдущую трактовку «в A1-494 только Моя волна» и является единственным действующим ДЗ.** Следующий чат обязан **ОБЪЕДИНИТЬ все три пункта (1+2+3) в ОДНУ первую задачу**, делать их одним куском и передать единую APK после полной проверки:

**(1) Моя волна:** восстановить прежний работающий механизм (несколько версий назад), включая правильный текст и обе рабочие кнопки «Загрузить версию» и «Предложить песню», убрать ошибочное «Не удалось сопоставить песню с каталогом CELIKOM»; проверить Start и Stop.

**(2) Скорость:** убрать регрессию скорости песен и первого запуска от A1-493, в том числе лишний неподдерживаемый status batch GET → HTTP 404 → fallback; проверить реальные задержки, не выдавать сетевой тайминг статуса за время до звука.

**(3) Бонусы и друзья:** раскрыть ОДИН раздел «Бонусы и друзья» с видимым сразу полным текстом без вложенных «За песни»/«За друзей»; вернуть актуальный утверждённый текст и данные, убрать придуманные «Оплата пока недоступна»/«Бонусы за оплату пока недоступны».

**Все остальные задачи — отложены.** Никаких иных тем в текущем ДЗ. A1-493 / 24025618 остаётся NO-GO; GO возможен только после проверки владельцем всей совокупности 1+2+3. Предыдущий одиночный scope My Wave и более длинное первоначальное ДЗ **устарели**.

**ЕДИНСТВЕННЫЙ ИСПОЛНИТЕЛЬНЫЙ ДОКУМЕНТ:** [A1-494-ONE-TASK-RESTORE-MY-WAVE-20261220.md](A1-494-ONE-TASK-RESTORE-MY-WAVE-20261220.md) (имя файла историческое, **его текущее содержание — одна задача из 1+2+3**).

Эта запись только обновляет ДЗ; исходники и APK здесь не изменялись.


## A1-494 — единая задача, исходники до тестов (20.12.2026)

- **Версия-кандидат:** 24025619, ветка `fix/android-a1-494-unified-20261220`. Предыдущая 24025618 — NO-GO. GOLDEN A1-487 24025613 `f54cb32711ae50d95a9e7706f433f9d68b318bf5` не меняется. Последний принятый исходник A1-491 24025616 `07544c3df993e0ed7f02bf7a690a422f62880fd7`.
- **Моя волна:** из GOLDEN возвращён только проверенный механизм `NOT_INDEXED → current Yandex ID → exact status request`; при доказанном `NONE` обе кнопки доступны, при `APPROVED/PENDING` действуют существующие ограничения. Многовариантный metadata matching и независимость аудио не изменены.
- **Скорость:** Android больше не обращается к ещё не развёрнутому `version-status-by-metadata-batch` (HTTP 404). Используется существующий ограниченный параллельный `resolveMetadata` без первого неуспешного сетевого запроса. Это исправляет подтверждённую лишнюю операцию; улучшение фактического Play→sound на HONOR 50 должно быть проверено отдельно.
- **Бонусы:** нет вложенных «За песни»/«За друзей», убраны две непрошенные фразы об оплате. Тексты и значения `rewards` + `friend_rewards` + `referrals` согласованы с `extension/src/auth/benefits-popup.ts`; никаких изменений серверных начислений.
- **Откат:** искать точный исходный commit этого кандидата и full-index patch в `A1-494-EXACT-DIFF-MANIFEST.json` после успешного prebuild gate. Для отката на телефон необходима **новая более высокая** versionCode с прежней owner-подписью — нельзя делать uninstall или downgrade с потерей данных.
- **Текущий статус:** исходные изменения, проверки и owner-signed build НЕ ПРОВЕДЕНЫ в момент этой записи; GO только после реальных CI/log/receipt, телефонная проверка — отдельно.


### A1-494 — реальная подписанная APK и результат CI (20.12.2026)

- **Одна итоговая APK:** `CELIKOM-A1-494-24025619-RESTORE-WAVE-SPEED-BENEFITS-OWNER-CANDIDATE.apk` — 72 089 638 байт, versionCode **24025619**.
- **APK SHA256:** `02c99cd3ffcfea4829ef07db35c137a424c9a207c204c94841a24c1590f9b336` — локально перепроверен после скачивания GitHub Actions артефакта, совпал с `SHA256SUMS.txt` и логом CI.
- **Подпись owner v3:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; совпадает с сертификатом установленной ранее версии. **UPDATE_EXISTING**, без удаления приложения и данных.
- **Source SHA:** `0593c5d8b1b8ccf75b15eed3e4de7087db2c07de`. Изменения сгруппированы в A1-494 unified; GOLDEN A1-487 неизменён.
- **Прогоны CI:** [validation success](https://github.com/manufact-test/nomusic/actions/runs/50649179286), [prebuild success](https://github.com/manufact-test/nomusic/actions/runs/50649179340), [signed APK workflow success](https://github.com/manufact-test/nomusic/actions/runs/50649268165).
- **Приватный Actions артефакт:** [скачать ZIP с единственной APK, SHA256SUMS и откатными patch+manifest](https://github.com/manufact-test/nomusic/actions/runs/50649268165/artifacts/17375636778); artifact ID `17375636778`, GitHub Actions run `50649268165`. Внутри ZIP ровно один файл `.apk`.
- **Статус:** **BUILD PASS / HONOR 50 OWNER TEST PENDING**. Не считать, что на реальном телефоне функциональность всех трёх исправлений уже подтверждена. A1-493 24025618 остаётся NO-GO.
- **Точечный откат:** полный diff от A1-487 и A1-491 с hashes, состоянием каждого файла находится в `A1-494-EXACT-DIFF-MANIFEST.json` + `A1-494-FULL-EXACT-*.patch` внутри артефакта. Для отката установленной версии необходима новая версия с более высоким versionCode и той же подписью, а не downgrade/uninstall.


## A1-495 — текущая единая задача (20.12.2026)

**Scope:** универсальный текст аккаунта, фоновый status-only prefetch, стабильность паузы, стабильность блокировки/разблокировки и аудит Android background lifecycle. Отдельная задача скачивания APK на сайте добавлена в backlog. База A1-494 signed 24025619 SHA256 `02c99cd3ffcfea4829ef07db35c137a424c9a207c204c94841a24c1590f9b336`, GOLDEN A1-487 неизменён. Новая кандидатная версия `24025620`, ветка `fix/android-a1-495-background-status-lifecycle-20261220`. Точный build receipt APK, фактические CI и SHA256 заполняются **только после выпуска**. Нет автоматического утверждения, что случайные перезапуски/паузы vendor-приложения исправлены.


### A1-495 — ФАКТИЧЕСКАЯ подписанная APK / CI receipt (20.12.2026)

- **Версия:** `24025620`, пакет `pro.celikom.yandex.nativeclonelab`; единственный файл `CELIKOM-A1-495-24025620-BACKGROUND-STATUS-STABLE-OWNER-CANDIDATE.apk`, размер **72 089 638 байт**.
- **Точный source commit (APK):** `912db04859785b414d94b40e32ced8d468d28e3a`; ветка `fix/android-a1-495-background-status-lifecycle-20261220`. Любой более поздний documentation commit не является исходником подписанной APK.
- **SHA256 APK:** `aefec8953c449bbc8d1d61b55bb31e903b7e03bf856fc147915daf744781d1ee`. Проверен после скачивания, совпадает с `SHA256SUMS.txt`, `BUILD-PROVENANCE.json` и фактическим логом signing CI.
- **Подпись owner:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `owner_signer_verified=true`; Android `apksigner verify` PASS; `UPDATE_EXISTING`, не сбрасывать данные и не удалять приложение.
- **CI:** [source/server/JVM/JS validation 50653486677](https://github.com/manufact-test/nomusic/actions/runs/50653486677) SUCCESS; [owner private gate 50653486661](https://github.com/manufact-test/nomusic/actions/runs/50653486661) SUCCESS (build skipped, source-only); [actual owner signed APK 50653559522](https://github.com/manufact-test/nomusic/actions/runs/50653559522) SUCCESS, private artifact ID `17377765560`: https://github.com/manufact-test/nomusic/actions/runs/50653559522/artifacts/17377765560.
- **Rollback evidence:** единственная ZIP-обёртка приватного GitHub Actions artifact содержит одну APK, `A1-495-EXACT-DIFF-MANIFEST.json` и full-index patches `A1-495-FULL-EXACT-GOLDEN-TO-CANDIDATE.patch`, `A1-495-FULL-EXACT-V24025616-TO-CANDIDATE.patch`, hashes и sha256 sums. Прямой downgrade `versionCode` не выполнять; откат для уже установленного устройства делается новым пакетом с **большим** versionCode, той же owner-подписью, без uninstall и потери данных. GOLDEN A1-487 неизменён.
- **Статус:** **BUILD PASS / OWNER HONOR 50 QA PENDING**. Автотесты статусов и статические аудио freeze gates PASSED; `audio_tested=false`, `product_release=false`, результат на HONOR 50 не подтверждён. Непредсказуемые перезапуски/паузы в фоне не доказаны и не выдаются за исправленные.

## A1-495 — OWNER GO / основная версия 24025620, 20.12.2026

**Подтверждение владельца после установки на HONOR 50:** «Всё в принципе работает нормально. У меня претензий нет». **Итог по всем пяти задачам A1-495: ЗАКРЫТО / OWNER ACCEPTED.** В проверенном объёме статус/кнопки, пауза, блокировка, вход и фоновое поведение приняты. Предыдущий `OWNER HONOR 50 QA PENDING` выше отражает историю ДО владельческой приёмки и теперь **снят**. Исторические непойманные непроизвольные паузы/перезапуски не считать подтверждёнными исправлениями.

**Канонический принятый бинарник:** версия `24025620`, signed source commit `912db04859785b414d94b40e32ced8d468d28e3a`, SHA256 `aefec8953c449bbc8d1d61b55bb31e903b7e03bf856fc147915daf744781d1ee`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; [успешная подписанная сборка](https://github.com/manufact-test/nomusic/actions/runs/50653559522), ZIP artifact `17377765560`. **Новых APK и других активных Android-версий не выпускать ради организационного переноса в main.** Исходник бинарника не равен более поздним doc-only commit.

**Поручение следующему чату:** сделать **единственную текущую `main` / GOLD версию** на базе принятого `24025620`, с безопасным сохранением истории и exact rollback. `main` ещё не переключён; SHA старого `main`: `800e0ff343d81986a6a1ca7eeb8a5c9f5a2dbcc2`, ветки разошлись существенно. Нельзя force-reset/push, удалять/переписывать чужую историю, сбивать подпись, модифицировать аудио или выпускать новую APK без отдельной причины. Старый `golden/android-a1-v24025613-a1-487-owner-accepted-20261220` оставить архивной страховкой, **не второй актуальной версией**.

Подробное ДЗ для передачи: `docs/android/CELIKOM-ANDROID-A1-495-OWNER-GO-MAIN-PROMOTION-HANDOFF-20261220.md`. Оставшиеся задачи: Update Center, выпуск APK на сайте, лицензии и отдельный публичный GitHub; весь остальной запуск сайта проверять отдельно.

## A1-497 OTA-only candidate — 20.12.2026 (NOT RELEASED)

- **24025626** signed immutable candidate for the **first real** Android stable OTA install from installed HONOR 50 **24025625**. This is **NOT** the new MAIN/GOLD and must **NOT be manually installed** on that phone before OTA.
- Private signed Actions source: https://github.com/manufact-test/nomusic/actions/runs/50672518214 — SUCCESS; exact artifact `17384643751`, `celikom-a1-497-24025626-update-center-owner-test-private`; APK name `CELIKOM-A1-497-24025626-UPDATE-CENTER-OWNER-CANDIDATE.apk`.
- Source commit `06369db6f999e1c9eec37309dd74d5b6e779b06f`. APK SHA-256 `7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78`; signed APK size **72097830 bytes**; persistent signer fingerprint `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Source scope and signing CI PASS; **no runtime or owner OTA QA**.
- Staging selector `.github/release/android-a1-497-owner-stage.json` pinned precisely to source run 50672518214 and SHA above; independent verification run https://github.com/manufact-test/nomusic/actions/runs/50673347992 (actual conclusion and metadata artifact must be checked). No rebuild or live deploy involved.
- Retired v24025624 manual/Floki stage selectors disabled. Floki real root/HTTPS/site, GitHub production reviewer rule, and device OTA acceptance still BLOCKED. Existing MAIN/GOLD **24025620** remains the accepted release; phone remains **24025625**.

### v24025626 independent prepublication verification
- Immutable signed APK source `50672518214` SUCCESS; independent APK signer/package/version/SHA verifier `50673347992` SUCCESS, metadata artifact `17385046672` (`a1-stable-UNPUBLISHED.json`).
- Private **CI-only** stage `50673453785` SUCCESS on `celikom-ci-smoke-only`: exact SHA `7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78` copied to `/home/runner/celikom-a1-497-spool`. This is NOT Floki root staging, not site publication and not proof of HTTPS.
- Real Floki root transfer/install, `android-stable-production` reviewer config, site integration and phone OTA are still **NOT DONE**. Production approval request was deliberately not created. Do not mark as MAIN/GOLD and do not manually install on HONOR 50 before OTA.

## A1-497 — 21.12.2026: LIVE owner-private Floki + website activated; NO STABLE RELEASE (latest state)

- **Accepted production Android:** v24025620 (package `pro.celikom.yandex.nativeclonelab`; signed SHA256 `aefec8953c449bbc8d1d61b55bb31e903b7e03bf856fc147915daf744781d1ee`). Main Android product not superseded.
- **HONOR 50 installed owner UI preliminary candidate:** v24025625 (SHA `88b66319e9c9b4fe012416e3231ca6d7166043125f93577bf013abf7a0e84721`); leave untouched for real OTA target.
- **Next exact signed candidate, currently OWNER PRIVATE ONLY:** v24025626, source commit `06369db6f999e1c9eec37309dd74d5b6e779b06f`, build run `50672518214`, artifact `17384643751`, independent verification `50673347992`, SHA256 `7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78`, 72097830 bytes, signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. The user independently confirmed `apksigner verify` exit 0 on Floki (v3 true; minSdk 28; targetSdk 35).
- **Floki root owner download installed and verified**: https://github.com/manufact-test/nomusic/actions/runs/50679262338 SUCCESS, root `celikom-android-a1-497.timer` active, immutable private manual download and latest exact SHA; Basic-protected; no test in-app feed.
- **Real website Android card + protected admin APK installed**: https://github.com/manufact-test/nomusic/actions/runs/50679732779 SUCCESS; live PHP CMS render before/after PASS, Windows remained functional; public Android stable still absent.
- **HTTP status before owner approval:** `/updates/android/a1-stable.json` 404, manual owner latest 401 without Basic, Windows stable 200. No `android-stable-production` owner approval; no stable public JSON/APK, no HONOR 50 OTA test. Draft PR #158 open, not merged.
- **Critical follow-up:** `celikom-mirror-sync.service` failed (root accepted marker requires refreshed `main` mirror); protected receipt checker points to `/home/runner/celikom-a1-497-spool/receipts` while verified root receipt originates `/srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts`; private GitHub Actions approval API access from root not yet proven; GitHub production environment reviewer not configured/verified. Do not start promotion until resolved.
- **Temporary main maintenance command cleared** to previous safe no-op in commit `c134723b42cc5ec8f884f7ca74e0b18f8a5965ed`; GitHub Actions run `50679885458` SUCCESS. Old v24025622/23/24 remain historical, never OTA target.
- Authoritative handoff/runbook: `docs/android/CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md` and `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md` (new priority sections dated 21.12). No changes to music, Stop/Start, My Wave, Windows binaries, payment or extension.



### A1-506 owner signing trigger — 22.12.2026

- Main owner candidate is pinned to **24025636 / CELIKOM 100.8** in the existing private owner workflow, prebuild gate and packager.
- The owner does not launch Actions manually. The owner-private signing run is triggered by the assistant's controlled Main documentation commit carrying the existing `[build-only-a1-497]` marker; the build job remains private and produces only the owner artifact.
- The user-facing approval is a separate later GitHub deployment review for environment `android-stable-production` — `Review deployments → Approve and deploy`. Do not send the user a workflow_dispatch/Run workflow link.
- Current step: trigger and monitor the private signed build; no APK, Stable feed, Floki publication or deployment approval has been created yet.

## A1-506 — CELIKOM 100.8 / 24025636 — PUBLIC STABLE RELEASE (22.12.2026)

- **Status:** RELEASED. Owner approved the exact signed candidate through GitHub environment `android-stable-production`; no rebuild occurred after approval.
- **Source commit:** `fad7b5c33518dcec25516cfe242762e55b84e8de`; owner signing build [51150593967](https://github.com/manufact-test/nomusic/actions/runs/51150593967) SUCCESS.
- **Independent exact artifact verification:** [51152348121](https://github.com/manufact-test/nomusic/actions/runs/51152348121) SUCCESS.
- **Version:** CELIKOM 100.8, Android `versionCode 24025636`, package `pro.celikom.yandex.nativeclonelab`, install mode `UPDATE_EXISTING`.
- **APK SHA-256:** `ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e`; size **72,540,198 bytes**.
- **Owner signer SHA-256:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` (unchanged).
- **Root-origin private receipt + authenticated HTTPS:** [51154537255](https://github.com/manufact-test/nomusic/actions/runs/51154537255) SUCCESS. Exact APK imported from the pinned GitHub Actions artifacts; root verified source, APK, package, signer and private HTTPS; public stable remained at 100.7 before owner approval.
- **GitHub owner approval:** [51155598770](https://github.com/manufact-test/nomusic/actions/runs/51155598770) SUCCESS; approval reviewer `manufact-test`; exact version/SHA/source pinned in the main approval marker.
- **Floki root publication:** [51157809475](https://github.com/manufact-test/nomusic/actions/runs/51157809475) SUCCESS. Root independently verified the real GitHub deployment approval and root-origin receipt, published stable manifest + immutable APK + generic APK, then fetched all public HTTPS routes and confirmed exact SHA/size. Owner manual APK route remains Basic-protected (unauthenticated 401). Periodic root importer timer re-enabled.
- **Live stable URLs:** feed `https://celikom.com/updates/android/a1-stable.json`; immutable APK `https://celikom.com/releases/android/a1/24025636-ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e.apk`; generic APK `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- **Next gate — HONOR 50 runtime OTA:** last documented installed version `24025635`; verify in-app OTA `24025635 → 24025636` using CELIKOM → Обновления → Проверить обновления → Скачать и установить. Do not manually install the APK, uninstall CELIKOM or clear data. Require a fresh diagnostic TXT and owner confirmation before closing A1-506.

- **Post-publication cleanup:** maintenance request restored to safe no-op; [51158450927](https://github.com/manufact-test/nomusic/actions/runs/51158450927) SUCCESS. Follow-up private validation [51158417834](https://github.com/manufact-test/nomusic/actions/runs/51158417834) SUCCESS; build-and-deliver SKIPPED.

- 2026-12-23: Owner-only 100.9 signed build is triggered through the workflow's existing `[build-only-a1-497]` main-commit path; this commit is the explicit candidate trigger. This keeps the user out of the build operation; the only owner action remains the later protected deployment approval. Do not treat this trigger note as evidence of a build result; record the exact run/artifact/SHA only after GitHub confirms them.


---

## 31.12.2026 — A1-613 — CELIKOM 100.72 / 24025700 — STABLE OTA PUBLISHED

- **Status:** PUBLIC STABLE FEED + APK PUBLISHED; physical HONOR 50 runtime QA is still pending.
- **PR/source:** [PR #190](https://github.com/manufact-test/nomusic/pull/190), merged to `main`; source/merge commit `300a6f3102067a2c0c58bae736c0cbb83b24f554`. A1-613 isolates the UI playback observers while explicit STOP is active; no unrelated functional changes.
- **Install target:** CELIKOM `100.72`, Android versionCode **24025700**, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING` over **100.71 / 24025699**. No first-install, uninstall or data clearing.
- **Exact signed APK:** `CELIKOM-A1-497-24025700-UPDATE-CENTER-OWNER-CANDIDATE.apk`; **72,683,558 bytes**; SHA-256 `48df59894f42d8a087cc91b61bb3f0d81e89b3065d3dda0bdcd46646b22af93f`. Persistent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Build:** owner workflow [52949640641](https://github.com/manufact-test/nomusic/actions/runs/52949640641) SUCCESS; private encrypted artifact ID `18323404112`, artifact name `celikom-a1-613-10072-24025700-update-existing-private-encrypted`.
- **Independent transport verification:** [52951009636](https://github.com/manufact-test/nomusic/actions/runs/52951009636) SUCCESS; exact metadata artifact ID `18324506342`.
- **Protected owner approval:** [52951091398](https://github.com/manufact-test/nomusic/actions/runs/52951091398) SUCCESS; marker `.github/release/android-a1-customer-stable.json` pins versionCode 24025700, exact SHA, source run 52949640641 and approval run 52951091398. Follow-up preflight [52951193475](https://github.com/manufact-test/nomusic/actions/runs/52951193475) SUCCESS and correctly skipped duplicate publication approval because the exact marker was already pinned.
- **Root publication:** [52954196262](https://github.com/manufact-test/nomusic/actions/runs/52954196262) SUCCESS. Verified exact encrypted transport/provenance, authenticated Floki intake receipt, owner approval marker, root APK signature and public HTTPS feed/APK bytes. Final log markers: `A1_497_ROOT_CANDIDATE_SIGNATURE_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_497_PUBLIC_FEED_AND_ROOT_ACCEPTANCE_RECEIPT_PASS`, `A1_497_PUBLIC_HTTPS_FEED_BYTES_PASS`, `FLOKI_MAINTENANCE_OPERATION_OK`.
- **Live URLs:**
  - Stable update feed: https://celikom.com/updates/android/a1-stable.json
  - Generic APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk
  - Immutable APK: https://celikom.com/releases/android/a1/24025700-48df59894f42d8a087cc91b61bb3f0d81e89b3065d3dda0bdcd46646b22af93f.apk
- **Recovery note:** initial root attempts #37/#38 failed before deployment because main still held the previous 100.71 promotion request while the protected branch and approved marker pinned 100.72. No APK issue and no rebuild. Main request was aligned in commit `601c9f7e21c0f81b40f6017858c1d52d945db345`; exact no-rebuild preflight #63 passed; root promotion #39 then succeeded. For future releases, synchronize the request JSON on both main and the protected approval branch before triggering approval.
- **Runtime boundary:** publication/build/signature/HTTPS checks are PASS; STOP/Start behavior on the physical HONOR 50 is **NOT YET CONFIRMED**. After in-app update, owner should test STOP (replacement stops) and Start (replacement resumes), plus ordinary playback. Do not call this runtime-tested until owner confirms.



---

## A1-614 — 31.12.2026: CELIKOM 100.73 / 24025701 — STABLE OTA PUBLISHED

- **Код:** PR [#193](https://github.com/manufact-test/nomusic/pull/193) merged; merge commit `0322cddbca2a2d344b53ab10056ba5e26c46dada`. Release source commit `5dc2f868e7483523509bf52778f8abe4c8121ed2`.
- **Версия:** CELIKOM **100.73 / versionCode 24025701**, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING` over **100.72 / 24025700**.
- **Публикация:** owner build [52971115134](https://github.com/manufact-test/nomusic/actions/runs/52971115134) SUCCESS; approved marker pins APK SHA-256 `1e02258fd9c9fea9c6f013f786f13ac6acd8e8e3ae1b00b997cad4d8ae5f1e97`, approval run `52972910475`; root publication [52973655076](https://github.com/manufact-test/nomusic/actions/runs/52973655076) SUCCESS. Stable feed: https://celikom.com/updates/android/a1-stable.json.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Physical HONOR 50 STOP/Start acceptance remains pending.

## A1-615 — 31.12.2026: PRIVATE 100.74 / 24025702 — PLAIN APK DELIVERED

- **Функциональный код:** PR [#194](https://github.com/manufact-test/nomusic/pull/194), head `2f52edb576b6bc48b7ebdda5a6a387427f5d7b56`, merged to `main` at `1e0f4d09ab8ef00756745135327248c6fe270b48`. Change: bounded source-origin route/key fingerprint diagnostic only; no playback, UI, ID-A/ID-B or audio-core changes.
- **Delivery-only workflow change:** commit `7e1e0127b1e06fbe64ea27dc604e2b66dd77ed2c` replaced only the CMS recipient public certificate with the certificate from the owner-provided P12. Tagged trigger commit `b593bcfa617111c327f7fc605f0191c12e05d41d`. No application source/function changes.
- **Checks:** final owner build [52988068719](https://github.com/manufact-test/nomusic/actions/runs/52988068719) SUCCESS; `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`. A1-562 [52988068707](https://github.com/manufact-test/nomusic/actions/runs/52988068707) and A1-563 [52988068791](https://github.com/manufact-test/nomusic/actions/runs/52988068791) — SUCCESS.
- **APK:** CELIKOM **100.74 / versionCode 24025702**, package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING` over **100.73 / 24025701**; `first_install_authorized=false`, `product_release=false`.
- **Ordinary APK delivered:** `CELIKOM-A1-497-24025702-UPDATE-CENTER-OWNER-CANDIDATE.apk`, **72,687,654 bytes**, SHA-256 `809df622468a3b82f76464be1611d00341cb2da3242e2190d921bce85c32d6c6`.
- **APK signer:** permanent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Workflow `apksigner verify` passed; extracted APK certificate fingerprint matches the permanent signer. The CMS transport key is separate and does not change APK signing.
- **Final CMS transport:** artifact ID `18339757442`, ZIP size **72,718,332 bytes**, ZIP SHA-256 `f43722c11ffbd64697e3e240b7f27925f198e364badd5a6658fb00ffd8672a86`; CMS SHA-256 `b1483fd62161d723c6220eec639f53376f954d51e7d9406a7c77eb3a1bb14b80`. Recipient certificate fingerprint `67:FE:81:C5:6F:AC:1C:1D:14:53:44:B6:9A:0E:3F:AF:90:05:CF:66:07:F4:E2:6C:A2:7D:59:26:C3:EE:FC:4F`, matching the uploaded owner P12. CMS decrypt succeeded; plaintext APK size and SHA matched the manifest exactly.
- **Superseded first transport attempt:** artifact `18338017531` used the old recipient certificate fingerprint `95:84:32:7A:96:34:20:09:84:0F:17:2E:99:86:AF:5D:54:9A:4F:5B:FC:D0:95:37:9B:D8:68:0C:E3:0C:E6:E7`; it was not used for delivery.
- **Publication/runtime boundary:** no Stable/OTA/Store publication. Build provenance records `native_runtime_tested=false` and `audio_tested=false`; physical HONOR 50 STOP/Start and audio acceptance remain pending.
