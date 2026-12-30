> **АКТУАЛЬНО / 30.12.2026 — A1-603 PRIVATE 100.65 / 24025693: DIRECT APK DELIVERED.** Final owner workflow [#52772441338](https://github.com/manufact-test/nomusic/actions/runs/52772441338) — оба обязательных job SUCCESS. A1-562 [#52772441344](https://github.com/manufact-test/nomusic/actions/runs/52772441344) и A1-563 [#52772441262](https://github.com/manufact-test/nomusic/actions/runs/52772441262) SUCCESS. Artifact `18249563380`; package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING` over 100.64; first-install=false; product_release=false; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. **Обычная installable APK** `CELIKOM-10065-24025693.apk`, 72,671,270 bytes, SHA-256 `227d4519e145188e1410b42cdbe2fa3ba631a466c8a31bf9c5bf4d7e4c27d6b0`; workflow `apksigner verify` PASS, локально расшифрованная APK SHA совпала с manifest. Public GitHub artifact remains encrypted CMS only; one-time recipient key was used locally and deleted. Original workflow delivery certificate restored in commit `b468d503ed0ce6c496c17dfc707e9cac2a4b5851`; restore run's build job SKIPPED. HONOR 50 QA pending; no Stable/OTA/Floki/Store/public release.

---
> **АКТУАЛЬНО / 28.12.2026 — A1-586 100.52 OWNER PRIVATE:** **CELIKOM 100.52 / 24025680 PRIVATE UPDATE_EXISTING** (поверх установленной 100.51 / 24025679, без удаления данных). [Owner Actions #52279657577](https://github.com/manufact-test/nomusic/actions/runs/52279657577) — **validate-private-target-generators SUCCESS** и **build-and-deliver SUCCESS**; source commit `0b134a09ae2894bbc70e81b022212ec202a0a9a1`, build-trigger commit `d627c0bad581d7eb95c33f579af7fc1b46ae199f`. GitHub private artifact ID `18044116881` (`celikom-a1-497-24025680-update-center-owner-test-private`), в архиве ровно один `CELIKOM-A1-497-24025680-UPDATE-CENTER-OWNER-CANDIDATE.apk`; напрямую для владельца извлечён `CELIKOM-A1-586-10052-UPDATE_EXISTING.apk` (не ZIP). APK **72 650 790 байт**, SHA-256 `6c6273de79be461371d3b2040fed4476c4d078b23e0842b4bf640aa69ec899cb`, совпадает с настоящими байтами, `SHA256SUMS.txt` и `BUILD-PROVENANCE.json` (ZIP CRC OK). Постоянный owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с 100.51; `owner_signer_verified=true`, установленный package `pro.celikom.yandex.nativeclonelab`, `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`. Отдельные [A1-562 #52278682478](https://github.com/manufact-test/nomusic/actions/runs/52278682478), [A1-563 #52278682563](https://github.com/manufact-test/nomusic/actions/runs/52278682563) и [prebuild #52278682495](https://github.com/manufact-test/nomusic/actions/runs/52278682495) — **SUCCESS**. Никакого Stable, OTA, Floki, first install и public release. Проверка HONOR 50 **не выполнена**: signed first Source proof в 100.51 задержался на ~76 секунд, поэтому новый late-proof→status-only мост ещё нужно подтвердить реальным TXT. До этого **не объявлять runtime PASS**. [Сведения A1-586](CELIKOM-A1-586-10051-HONOR50-ROOT-CAUSE-AND-EVENT-BRIDGE-PLAN-20261228.md).

> **АКТУАЛЬНО / 28.12.2026 / A1-585 100.51 PRIVATE APK:** owner-signed **100.51 / 24025679 UPDATE_EXISTING поверх 100.50** готова: [оба job SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52270697657), artifact `18039994235`, один APK 72 650 790 байт, SHA-256 `ce45ed00cc6a095ec3130ee2f6f256dbe088f93ec1b620e2911dff94d7e9eb22`, прежний signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` подтверждён. Это приватный диагностический пакет, **НЕ runtime PASS**: точная причина отсутствия first-song proof ещё не подтверждена на HONOR 50. Не очищать данные, не переустанавливать с нуля, не публиковать Stable/OTA/Floki. [A1-585 подробности](CELIKOM-A1-585-P0-P1-FIRST-TRACK-STATUS-IMPLEMENTATION-AND-CI-20261228.md).

> **АКТУАЛЬНО / 28.12.2026 / A1-585 P0/P1:** read-only source-order fence и независимая первая Source/A1-513 диагностика внесены в `main` (code commit `1def236aff41f1c97bebc6a176150878e37bb1be`), но корневая причина отсутствия s1 proof **не доказана** и полноценная 100.51 APK **не готова**. Owner prebuild [52269271684](https://github.com/manufact-test/nomusic/actions/runs/52269271684) SUCCESS **без сборки**; A1-562/A1-563 source-only проверки ещё не объявлены PASS. `NativeCelikomBackgroundPresence` восстановлен byte-identical к pinned blob, Golden audio и ID-A неизменны. Все правила подписи/UPDATE_EXISTING и ограничения выпуска ниже остаются в силе. [A1-585 статус реализации и CI](CELIKOM-A1-585-P0-P1-FIRST-TRACK-STATUS-IMPLEMENTATION-AND-CI-20261228.md).

> **АКТУАЛЬНО / 28.12.2026 / A1-585:** приватная 100.50 / 24025678 реально **частично** работает на HONOR 50, НО runtime stability не подтверждена. В новом `CELIKOM-A1-Diagnostics-1798449894661.txt` 12 точных GET и 12 принятных серверных ответов, зато первая «Нахуй — Зануда» не получила exact status proof; позже возврат к ней успешно показывал `PENDING`. Для setter s1 нет `SOURCE_PROOF_CAPTURED`, s2–s8 появляются, присутствует пропущенный сегмент 499 событий; 15 GET SKIPPED из-за missing proof/session, ещё 15 — нормальный fresh/in-flight. **Новое [A1-585 полное ТЗ](./CELIKOM-A1-585-10050-FIRST-TRACK-TRANSITION-IDB-FORENSICS-AND-IMPLEMENTATION-TZ-20261228.md)** занимается только первым захватом Source и переходными окнами. **Код/сборка в этом docs-only обновлении не менялись.** До следующей версии соблюдать все запреты ID-A/Golden audio/POST/Upload/FILEINFO. Только private UPDATE_EXISTING кандидат 100.51 / 24025679 после полного PASS, никаких Stable/OTA/Floki.

> **АКТУАЛЬНО / 28.12.2026 / A1-584:** владелец получил **приватную CELIKOM 100.50 / 24025678** `UPDATE_EXISTING` **поверх 100.49**. 100.49 НЕ ПРОШЛА реальный тест HONOR 50: exact ID-B Source proofs существовали, но статусный FileInfo/MediaSession join никогда не подтверждался; 53 GET пропущены, Suggest бесконечно проверял. В A1-584 обновлён ТОЛЬКО read-only статусный Source-IDB broker и no-proof UI уведомление с защитой A→B→A / A→B→C. `NativeCurrentSong`, ID-A, Golden audio, строгий POST/Upload, backend, Stable/OTA/Floki НЕ тронуты. Source commit `1bf9e499a47faf619903cdfe76702558e84cb09a`, owner build commit `557182820c2927584930c278f23444dfc8d95f53`, [A1-563 PASS](https://github.com/manufact-test/nomusic/actions/runs/52261973500), [A1-562 PASS](https://github.com/manufact-test/nomusic/actions/runs/52260988162), [owner validation/build PASS](https://github.com/manufact-test/nomusic/actions/runs/52262689695), artifact ID **18035069717**. Один APK 72 646 694 байта, SHA-256 `f07b1d81aff91a607b8d43baef1ed022229e6e8da0d49873d9f45e09035917aa`, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` проверен из APK v2/v3, совпадает с 100.49. `first_install_authorized=false`, `product_release=false`. **HONOR 50 runtime не проверен**, не публиковать до ручного подтверждения. [A1-584 полный handoff](CELIKOM-A1-584-10050-EXACT-IDB-SUGGEST-STATUS-HONOR50-HANDOFF-20261228.md).

> **АКТУАЛЬНО / 28.12.2026 / A1-583:** приватная owner-signed **CELIKOM 100.49 / 24025677** успешно собрана из `192d40521347fd55d9a5c38e8c907ca3fd6f8abd` и только для **UPDATE_EXISTING поверх 100.48**. [Owner Actions 52256950465 — оба job SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52256950465), artifact ID **18035200719**, один APK **72 646 694 байта**, SHA-256 `ca098e95987b4516dfaabb812d7e7656ddb7bdbed84b325cc682ca475e0a4cf2`, signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` independently verified from APK v2/v3 (тот же 100.48). A1-562 [SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52256669224), A1-563 [SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52255957227). `first_install_authorized=false`, `product_release=false`; никакого Stable/OTA/Floki. Исправлен только read-only source-first ID-B статус, ID-A, Golden audio, POST/Upload не ослаблялись. **HONOR 50 runtime / VPN / звук НЕ TESTED** — не выпускать в публичный канал до реальных тестов. [A1-583 итоговый handoff](CELIKOM-A1-583-10049-SOURCE-FIRST-IDB-HONOR50-HANDOFF-20261228.md).

> **АКТУАЛЬНО / 28.12.2026 / A1-582:** owner-only приватная **CELIKOM 100.48 / 24025676** успешно собрана из `821c6f82883c7c4dff181d235f7c4bdf2ef8c947`. [Actions 52247195456 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52247195456); artifact ID **18031271503**, APK `CELIKOM-A1-497-24025676-UPDATE-CENTER-OWNER-CANDIDATE.apk` **72 642 598 байт** SHA-256 `681b2dfe52d15362eb3803150c052192298d54318ca3c3d64a7ad101dbe8f839`; persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Только **UPDATE_EXISTING поверх 100.47**, first-install/product release=false. Public Stable **100.31 / 24025659** не менялась. Исправлен только read-only статусный ID-B GET и бесконечная надпись; POST/Upload, аудио и ID-A proof не ослаблялись. **HONOR 50 runtime НЕ проверен.** Подробности [A1-582 handoff](CELIKOM-A1-582-10048-SUGGEST-IDB-READ-HONOR50-HANDOFF-20261228.md).

> **АКТУАЛЬНО / 28.12.2026 / A1-581:** Приватная owner-signed **CELIKOM 100.47 / 24025675** успешно собрана из `c0bf7e13e9cb76592fee2ff77838eae9e09d1f12`. [Owner-only Actions 52183318568 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52183318568); artifact ID **18005566585**. APK `CELIKOM-A1-497-24025675-UPDATE-CENTER-OWNER-CANDIDATE.apk` — **72 638 502 байта**, SHA-256 `8393386ef52714180b637f586bfb2594271b2d78f29b5e3d9aec26f6e892cbb8`; signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` не изменился. Только **UPDATE_EXISTING поверх 100.46** на HONOR 50, first-install/product-release=false. Public Stable **100.31 / 24025659** не менялась. Это read-only исправление Suggest: сохраняется проверенный статус при новом чтении, неизвестный ID-B больше не маскируется как серверная ошибка; защищённый resolver и audio core не менялись. **Runtime на HONOR 50 ещё НЕ подтверждён; ждем свежую диагностику и не строим следующую APK.** Подробности: [A1-581 handoff](CELIKOM-A1-581-10047-SUGGEST-READ-STABILITY-HONOR50-HANDOFF-20261228.md).

> **АКТУАЛЬНО / 28.12.2026 / A1-580:** Приватная owner-signed **100.46 / 24025674** собрана из source HEAD `fcf0963ad7cf17fb9a8fe093c11eca23ad4ff11e`; [Actions 52178613556 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52178613556), artifact ID **18004256040**; APK **72 638 502 bytes**, SHA-256 `f08582f1990d921bd506fe7d2146183c5f4ce73f7fbe7b185c762d133fb968ca`, тот же owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Только `UPDATE_EXISTING` поверх 100.45, `first_install_authorized=false`, `product_release=false`. Stable по-прежнему **100.31 / 24025659**, OTA/Floki/сайт/public release не трогали. **HONOR 50 runtime не подтверждён**, ждём диагностический TXT без нового кодинга/сборки. Читай [актуальный A1-580 handoff](CELIKOM-A1-580-10046-SUGGEST-SERVER-STATUS-HONOR50-HANDOFF-20261228.md).

> **ИСТОРИЧЕСКАЯ ЗАПИСЬ / A1-562 / 100.38:** Приватная 100.38 / 24025666 была собрана и выдана ранее. После неё были выданы приватные 100.39 / 24025667 и 100.40 / 24025668 (текущий HONOR 50 кандидат A1-570, см. актуальную запись выше). Исторические SHA, run и диагностики ниже относятся к прошлым пакетам и не задают текущий versionCode.

# CELIKOM A1-497 — текущая процедура выпуска Android Stable

> **ИСТОРИЧЕСКАЯ ЗАПИСЬ / A1-575:** предыдущая 100.41 / 24025669 не прошла runtime-тест; после неё была выдана приватная 100.42 / 24025670 в режиме UPDATE_EXISTING. Текущий кандидат и незакрытая проверка описаны ниже в разделе A1-576.

## 0. Текущий приватный Suggest цикл A1-580 и обязательный порядок owner APK

**Сейчас:** приватная CELIKOM **100.46 / 24025674** собрана, подписана и передана владельцу для ручного теста на HONOR 50; источник пакета `fcf0963ad7cf17fb9a8fe093c11eca23ad4ff11e`, owner workflow [52178613556 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52178613556), artifact ID `18004256040`. Размер APK **72 638 502 bytes**, SHA-256 `f08582f1990d921bd506fe7d2146183c5f4ce73f7fbe7b185c762d133fb968ca`; owner signer без изменений. Режим **только UPDATE_EXISTING поверх 100.45**, без удаления приложения или очистки данных. Stable остаётся **100.31 / 24025659**, выпуск в OTA/Stable/Floki запрещён.

**ДЗ A1-580:** серверная существующая заявка должна отображаться в форме Suggest по точному ID-B без локального receipt. Внесены узкая нормализация `customerGet(error="")`, и логирование resolve → GET → request_status → stale/accepted → UI. Старая диагностика для «Нахуй — Зануда» (`idb_id=1944608` по A1-513, затем MediaItem unavailable и DataSource mismatch) не доказывала, что полный proof был актуален и что GET до сервера выполнен. Нет основания выдавать runtime PASS до нового TXT. Все CI/source/compile/build/signature стадии последнего private run SUCCESS.

**Пауза:** пользователь сейчас передаст свежую диагностику **100.46** в следующем чате. До получения TXT — **только изучение проекта и ожидание**, никаких правок, новых APK, публикаций или объединения задач. После диагностики установить первый подтверждённый сбой, отдельно указать недоказанное; Suggest POST при обнаружении уже существующей pending/reviewed — ноль. Следующая отдельная задача — собственный receipt после POST/перехода в альбом; последняя — первая песня при запуске, зависающая на «Проверяем…». Подробности и строгие границы: [handoff A1-580](CELIKOM-A1-580-10046-SUGGEST-SERVER-STATUS-HONOR50-HANDOFF-20261228.md).

### Единственный допустимый private build workflow

- Workflow: `.github/workflows/android-a1-497-owner-private.yml`, только branch `main`.
- Required jobs: `validate-private-target-generators` и `build-and-deliver`; оба должны быть SUCCESS. Сборочный job зависит от prebuild job и запускается только для разрешённого события/маркера.
- Для обычного приватного обновления используется только commit message marker `[build-only-a1-497]` на изменённом файле, который отслеживается workflow. Не использовать `workflow_dispatch` как обход штатного процесса.
- **Запрещённый маркер:** `[first-install-a1-497]`. Не включать fresh-install режим.
- Фиксированные условия update-only: `CELIKOM_A1_ALLOW_FRESH_INSTALL=0`, `CELIKOM_A1_FIRST_INSTALL_PRIVATE=0`, `CELIKOM_A1_DELIVERY_MODE=UPDATE_EXISTING`.
- Постоянный owner signer не менять и не пересоздавать: SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

### Порядок перед каждым будущим APK

1. Получить актуальный `main` HEAD и проверить новые commits/активные Actions. Не использовать SHA из старой передачи без перепроверки.
2. Сформулировать узкий дефект по диагностике и получить отдельное разрешение владельца на исправление/новый APK. До этого не менять код.
3. Проверить versionCode в ledger и все связанные version guards. В предыдущем цикле проверялись owner-private workflow, `a1_497_prebuild_gate.py`, `test_a1_497_private_owner_update.py`, `test_a1_498_ota_diagnostics.py`, `owner_2025_lspatch2_namespaced_clone_arm13.py`, `android-a1-497-owner-update-check.yml` и `android-a1-511-current-period-track-id-jvm.yml`. Это перечень для повторной инспекции, не слепой список для массовой замены. Новый versionCode и versionName назначать только после проверки ledger и builder.
4. Разрешить только минимальный набор файлов. Не отключать и не ослаблять защитные тесты, prebuild gate, A1-495/GOLDEN/audio-core проверки или rollback evidence.
5. Пройти source/JVM tests, Android diagnostic-source compile, full diff/prebuild gate, protected-scope checks и все необходимые workflow checks. Если что-то упало — остановиться, открыть логи конкретного failed step и исправить только доказанную причину.
6. Только после полного PASS выполнить финальный main commit с `[build-only-a1-497]`. Не запускать повторные или параллельные сборки вслепую.
7. После build SUCCESS скачать artifact именно этого run. Проверить ZIP CRC, `SHA256SUMS.txt`, `BUILD-PROVENANCE.json`, README и `PRIVATE-DELIVERY-MANIFEST.txt`; сверить package, versionCode/versionName, signer, install mode, first-install=false, product_release=false, размер и SHA. Для encrypted transport проверить CMS SHA и recipient certificate fingerprint. Workflow обязан выполнить `apksigner verify` и зафиксировать plaintext APK SHA/size до шифрования.
8. **Для прямой выдачи обычного APK без публикации plaintext в публичном GitHub:** использовать одноразовый recipient certificate. Сгенерировать пару certificate/private key локально; в owner workflow заменить только публичный сертификат, оставив private key только в локальной рабочей среде. Запустить единственный штатный marker-gated owner build. Скачать encrypted CMS artifact, локально расшифровать `.apk.cms` matching private key, сверить размер/SHA-256 с `PRIVATE-DELIVERY-MANIFEST.txt`, проверить ZIP integrity APK и использовать workflow `apksigner verify`/signer provenance как подтверждение подписи. Выдать владельцу только обычный `.apk` прямой ссылкой. После успешной расшифровки удалить одноразовый private key и временные файлы, затем вернуть исходный recipient certificate в workflow отдельным commit без build marker; убедиться, что restore commit не запускает повторную APK-сборку. Никогда не загружать plaintext APK или private key в публичный репозиторий.
9. CI и подпись подтверждают корректность пакета, но не реальное воспроизведение. Runtime PASS ставится только после анализа диагностики HONOR 50.

### Запреты для каждого private ID-B цикла

- Не трогать ID-A, song detection/primary Track ID/matching/substitution, production actions/statuses/buttons.
- Не трогать ExoPlayer/Media3/decoder/PCM/Cipher/audio routing, playback/queue/Start/Stop/My Wave и GOLDEN `24025620`.
- Не трогать production FileInfo strict flow, Update Center/OTA internals, auth/accounts, backend/API/admin/server, UI/status/admin.
- Не трогать Windows, extension, website/CMS, signing keys/secrets, Floki/root, A1-514 first-install и несвязанные области.
- ID-B — отдельный read-only proof/diagnostic path; не подключать его к ID-A, аудио, production actions/statuses/API/UI.
- Никаких Stable manifest/OTA/promotion/approval/Floki/publication. Private Actions artifact не является публичным релизом.

---

**Последний подтверждённый PUBLIC STABLE: CELIKOM 100.31 / versionCode 24025659.**  
APK size: **72,593,446 bytes**. SHA-256: `309e8213f5f0322ff51562a7b1d12ad5cf8fc6e3cb95c90fe2d83d0dd29fb529`. Owner signer: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

- Build source: `7ffaa64f048ed3b9f5fa6c4623a229e9d064a568`.
- Owner build [51817757913](https://github.com/manufact-test/nomusic/actions/runs/51817757913) SUCCESS.
- Exact APK verify [51819513014](https://github.com/manufact-test/nomusic/actions/runs/51819513014) SUCCESS.
- Owner approval [51819689663](https://github.com/manufact-test/nomusic/actions/runs/51819689663) SUCCESS.
- Root publication and public HTTPS verification [51824344961](https://github.com/manufact-test/nomusic/actions/runs/51824344961) SUCCESS.
- Corrected main-only root workflow [51829695914](https://github.com/manufact-test/nomusic/actions/runs/51829695914) SUCCESS; exact 100.31 SHA was already accepted and public bytes were reverified.
- Stable feed: https://celikom.com/updates/android/a1-stable.json
- Generic APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk
- Immutable APK: https://celikom.com/releases/android/a1/24025659-309e8213f5f0322ff51562a7b1d12ad5cf8fc6e3cb95c90fe2d83d0dd29fb529.apk

**Do not repeat any build, verification, approval or root publication for 100.31.** Owner reports 100.31 installed on HONOR 50; current Android work is waiting for its ID-B runtime diagnostic, not another release.

## 1. Single source of truth: main

- All Android product code, tests, version selectors and release requests for new releases are committed directly to `main`.
- `feature/android-main-update-center-20261220` is legacy history only. Do not develop on it, do not create new product commits there, do not create new promotion requests there, and do not merge it into main.
- At the start of every session fetch the real current `main` HEAD, latest commits, working tree status and active Actions. Never assume a SHA from an old handoff is current.
- Before editing, state the exact allowed file list and scope. Inspect concurrent Android, Windows, website and extension changes. If main moved, fetch and inspect the new head; never overwrite it blindly.
- Never blind merge/cherry-pick, force-push, hard-reset, rewrite history or delete recovery branches.
- At the time of an earlier documentation handoff, main HEAD was `bb6590327b8abd6b0ab470e9fc26d0af7d02d9e4` and included separate website preview work. This SHA is historical, not a current checkout target. Always fetch the actual `main` HEAD. Preserve `.github/deploy/floki-maintenance-request.sh` and all website changes; they are not Android release files.
- Do not restore or rewrite website maintenance scripts as part of Android publication. The Android root publisher uses its own protected workflow and restricted Floki intake/maintenance command.

## 2. Boundaries before any Android work

- ID-A is frozen: current-song detection, primary/public Track ID, matching, substitution, production actions/statuses/buttons and their existing helper functions.
- Playback, Start/Stop, My Wave, ExoPlayer, Media3, decoder/audio routing/output and GOLDEN baseline `24025620` are frozen.
- Production FileInfo, Update Center/OTA internals, authentication/accounts, backend/API/admin/server, Windows, browser extension, website/CMS, signing keys, Floki root consumer and A1-514 first-install are outside scope unless the owner explicitly opens a separate task.
- ID-B is an isolated read-only proof/diagnostic path. Never wire it into ID-A, production actions/statuses/buttons, UI, API or admin.
- Do not create a build or release merely because source tests pass. A new build/release requires a separate explicit owner instruction after the diagnostic/report.

## 3. Current release chain for a genuinely new Android Stable version

This is the current workflow. Older feature-branch promotion instructions in the historical records below are superseded.

### Step A — preflight and source changes

1. Confirm explicit owner authorization for the exact change.
2. Fetch actual `main` HEAD and active workflows; inspect the exact current Stable manifest and owner marker.
3. List the exact files allowed to change. Change only those files.
4. Run focused JVM/source tests, Android compile/prebuild gate, A1-495 golden/protected-scope checks and required full CI.
5. Review the complete diff and changed-file list. Confirm ID-A/audio/status/admin boundaries remain unchanged.
6. Commit product code directly to main. For the owner-signed build trigger, use the existing `[build-only-a1-497]` marker only when a new build is explicitly authorized. Documentation-only commits must not carry this marker.

### Step B — one owner-signed private build

1. The workflow is `.github/workflows/android-a1-497-owner-private.yml`.
2. It builds from main and creates one private Actions artifact. It is not a public release and must not be sent for manual installation.
3. Both required jobs must be SUCCESS. Record exact build run ID/attempt, source commit, versionCode, package, signer, size and APK SHA.
4. Do not run duplicate builds or pick an artifact by filename alone.

### Step C — independent exact APK verification

1. Pin the exact successful build in `.github/release/android-a1-497-owner-stage.json`: run ID, attempt, source commit, APK SHA and versionCode.
2. The push selector starts `.github/workflows/android-a1-497-owner-stage.yml`.
3. It downloads that exact build artifact and independently verifies package, version, signer, manifest, APK bytes, size and SHA.
4. Once verified, the artifact bytes are immutable. Never rebuild or replace them after this step.

### Step D — protected owner approval on main

1. Prepare `.github/release/android-a1-497-promotion-request.json` on **main**, using its current schema 3 and exact fields: `schema`, `channel`, `version_code`, `sha256`, `build_run`, `verify_run`, `source_commit`, `publish`.
2. Every field must point to the exact already-successful build and independent verify. No approximate version, stale run ID, hand-copied guessed SHA or alternate APK.
3. A push to main starts `.github/workflows/android-a1-497-protected-promotion.yml`. It validates ancestry and exact marker, then waits for environment `android-stable-production`.
4. The owner's only action is **Review deployments → Approve and deploy** for this genuinely new candidate.
5. After approval, the workflow records the exact owner-approved marker in `.github/release/android-a1-customer-stable.json`. Do not edit that marker manually and do not ask for approval twice.

### Step E — automatic Floki root publication (no manual dispatch)

1. After the protected approval workflow completes SUCCESS on main, `.github/workflows/android-a1-497-root-promotion.yml` starts automatically through `workflow_run`.
2. Do not manually dispatch the root workflow. Do not create a separate feature-branch root request.
3. The root workflow checks out the current main source once and validates the exact approval workflow, build run, verify run, owner marker, main root consumer and transport helper. New product provenance must be from main.
4. It downloads the pinned build APK and independent unpublished metadata/provenance artifact. It recalculates exact SHA/size and checks package, signer, version and provenance.
5. The runner sends the APK through restricted `receive-a1-apk`; it does not expose a general SSH shell. It then invokes the bounded `maintenance` command with a one-shot payload over stdin.
6. Floki root independently validates the owner marker, main source ancestry, exact signed APK and installed root consumer. It imports the exact APK without rebuilding or re-signing.
7. Root checks the private receipt, then downloads the public OTA manifest, immutable APK and generic Stable APK over HTTPS and compares exact bytes/SHA/size.
8. The transport helper uses the general Android version range `24025626–2147483647`. Do not reintroduce the old artificial `24025637–24025799` restriction.
9. The root workflow must finish SUCCESS and expose the final public verification/maintenance markers. `A1_497_STABLE_ALREADY_ACCEPTED` means the exact same version/SHA is already public; it is a successful idempotent confirmation, not a reason to republish.

### Step F — close the release once

1. Confirm root run SUCCESS, private receipt, exact public HTTPS manifest/APK bytes and `FLOKI_MAINTENANCE_OPERATION_OK`.
2. Do not repeat any successful stage. If a stage fails, inspect logs for that exact failed job and fix only its failing assertion.
3. Do not recompile, re-sign, re-approve or rerun root publication just because a previous stage was slow.
4. Update `NEXT-CHAT.md`, the APK ledger, the current A1 handoff and this procedure. Mark previous handoffs as superseded; preserve historical records.
5. The owner performs no technical release work, no SSH and no manual APK upload. The only owner action is the protected environment approval.

## 4. Rules that prevent the previous release mistakes

- Never create new product or approval commits on the legacy feature branch.
- Never merge the approval branch back into main.
- Never use a stale main SHA or stale request JSON. Read current main and current request before each operation.
- Never modify more files than the approved scope.
- Never assume the latest build artifact is the correct one. Pin run ID, attempt, source SHA, artifact name, APK SHA and size.
- Never use a digest from an old chat or copy it by hand without checking the actual artifact metadata and APK bytes.
- Never rebuild after independent verification or approval.
- Never repeat owner approval after GitHub has recorded it.
- Never manually start root promotion when the successful approval workflow automatically triggers it.
- Never treat runner spool or Actions artifact as a root receipt or public release.
- Never ask the owner to run ADB/SSH, upload APK manually, edit JSON or repair CI.
- Do not touch `.github/deploy/floki-maintenance-request.sh` for Android work; current website preview deployment is separate.
- Keep the main branch's concurrent Windows/website/extension work intact.

---

## Исторические release records

The entries below are retained as history only. Their older branch, staging and publication instructions do not override the current main-only procedure above.

## Историческая запись — CELIKOM 100.23 / 24025651 (superseded by 100.31) (24.12.2026)

- A1-542 read-only ID-B package; signed source commit `c73cbcb754b179c48fafa30491b55c718289a72a`.
- Source-only checks [51649270301](https://github.com/manufact-test/nomusic/actions/runs/51649270301) SUCCESS; owner-signed build [51649270336](https://github.com/manufact-test/nomusic/actions/runs/51649270336) SUCCESS attempt 1; independent exact APK verify [51650452672](https://github.com/manufact-test/nomusic/actions/runs/51650452672) SUCCESS; isolated Floki CI [51650600319](https://github.com/manufact-test/nomusic/actions/runs/51650600319) SUCCESS.
- Protected owner approval [51651828530](https://github.com/manufact-test/nomusic/actions/runs/51651828530) SUCCESS; reviewer `manufact-test`, environment `android-stable-production`. Exact owner-approved marker is in `main:.github/release/android-a1-customer-stable.json`.
- Final root publication + exact public HTTPS verification [51658231271](https://github.com/manufact-test/nomusic/actions/runs/51658231271) SUCCESS. Earlier root attempts failed during pipeline hardening; do not treat them as final and do not request another owner approval.
- APK: CELIKOM 100.23 / `24025651`, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING`, size **72 581 158 bytes**, SHA-256 `6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373`, owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`; immutable APK: `https://celikom.com/releases/android/a1/24025651-6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373.apk`; generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- Root workflow confirmed restricted intake, root-side metadata/provenance, owner marker/source ancestry, private receipt and exact public HTTPS feed/APK bytes. Root EXIT trap handles temporary-file cleanup and timer restart; **separate post-release read-only confirmation of timer active was not recorded in this run**, so do not claim that detail without checking.
- `.github/deploy/floki-maintenance-request.sh` remained safe no-op (historical A1-540 marker); no active main maintenance payload was used. Current root-promotion path is documented in steps 6–7 above.
- **HONOR 50 install/runtime QA PENDING.** Owner must update only through in-app CELIKOM Update Center, verify 100.23/24025651, listen to ~15 My Wave songs and send TXT. Required runtime marker: `WINDOW_BUILD_VERSION=V24025651`. No ID-B accuracy claim until this TXT and owner manual song matching.
- Full current handoff: [A1-543](CELIKOM-A1-543-10023-PUBLISHED-HONOR50-IDB-DIAGNOSTIC-WAIT-20261224.md).

## Если какой-либо этап упал

- Остановиться на конкретном failed run и прочитать его логи.
- Не пропускать этап, не подменять SHA, не считать CI spool root receipt.
- Не запускать повторную сборку вместо исправления проблемы в точном этапе.
- Не выполнять повторное owner approval, если GitHub уже подтвердил его.
- Не объявлять публикацию завершённой без root log markers, публичного HTTPS SHA/size verification, активного root timer и успешного cleanup.

## Предыдущий проверенный пример — CELIKOM 100.11

- Source: `c1724a6ac5d564754ea96418728e94311d7a1f1d`.
- Source-only checks: [51300868961](https://github.com/manufact-test/nomusic/actions/runs/51300868961) — SUCCESS.
- Owner-signed build: [51300868992](https://github.com/manufact-test/nomusic/actions/runs/51300868992) — SUCCESS.
- Exact APK verification: [51302537009](https://github.com/manufact-test/nomusic/actions/runs/51302537009) — SUCCESS.
- Isolated Floki CI stage: [51302704871](https://github.com/manufact-test/nomusic/actions/runs/51302704871) — SUCCESS.
- Owner approval: [51305854309](https://github.com/manufact-test/nomusic/actions/runs/51305854309) — SUCCESS.
- Root import + publication + HTTPS checks: [51310609399](https://github.com/manufact-test/nomusic/actions/runs/51310609399) — SUCCESS.
- Maintenance no-op cleanup: [51311176880](https://github.com/manufact-test/nomusic/actions/runs/51311176880) — SUCCESS.
- APK: 100.11 / 24025639; SHA-256 `763c53a82c617147d8cdefe982d277b1a231adceef708e52b6c6f0fe5812a2d8`; size 72,544,294 bytes.


## Последний подтверждённый выпуск — CELIKOM 100.13 / 24025641

- Corrected product source commit: `d8cb7829bfdd4d66fbe9e68d3ef3f18a9feeea1e`; release/marker commit: `77abdefe0839a0ab53e1c996956705ce16a2e8eb`.
- Owner-signed build [51413756255](https://github.com/manufact-test/nomusic/actions/runs/51413756255) — SUCCESS; APK SHA-256 `829b8e0bceeb6a0bad9571011eb0c9591bf8fc2f6784cfb07464bf406878aef2`; size 72 552 486 bytes; package `pro.celikom.yandex.nativeclonelab`; persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING`.
- Exact independent verification [51415086871](https://github.com/manufact-test/nomusic/actions/runs/51415086871) — SUCCESS; isolated Floki CI stage [51415940968](https://github.com/manufact-test/nomusic/actions/runs/51415940968) — SUCCESS.
- Protected owner approval [51416253923](https://github.com/manufact-test/nomusic/actions/runs/51416253923) — SUCCESS; reviewer `manufact-test`, environment `android-stable-production`.
- Floki root import + publication + HTTPS checks [51420487882](https://github.com/manufact-test/nomusic/actions/runs/51420487882) — SUCCESS; exact GitHub artifacts were imported to root-side spool, owner-only HTTPS receipt and real deployment approval independently verified, immutable APK, generic APK and stable manifest published and checked.
- Idempotent root confirmation [51420595515](https://github.com/manufact-test/nomusic/actions/runs/51420595515) — SUCCESS; `A1_497_STABLE_ALREADY_ACCEPTED`, same exact SHA.
- Maintenance no-op cleanup [51421445703](https://github.com/manufact-test/nomusic/actions/runs/51421445703) — SUCCESS; safe no-op commit `cb801e3c65173f9294a8d6f640643abd46abcd1b`; no pending root operation; timer active.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`.
- Immutable APK: `https://celikom.com/releases/android/a1/24025641-829b8e0bceeb6a0bad9571011eb0c9591bf8fc2f6784cfb07464bf406878aef2.apk`.
- Generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- HONOR 50 remains on 100.12 / `24025640`; device OTA acceptance is pending. Install only through the in-app Update Center and obtain a fresh diagnostic before accepting the ID-B runtime result.

## Предыдущий подтверждённый выпуск — CELIKOM 100.12 / 24025640



## Последний подтверждённый выпуск — CELIKOM 100.14 / 24025642 (24.12.2026)

- Source: `1f7809b0a377b5e7cdd57c56c6a8867edd045b5e`. Owner build [51453032697](https://github.com/manufact-test/nomusic/actions/runs/51453032697) — SUCCESS; exact verify [51454579690](https://github.com/manufact-test/nomusic/actions/runs/51454579690) — SUCCESS; isolated stage [51534157356](https://github.com/manufact-test/nomusic/actions/runs/51534157356) — SUCCESS.
- Protected approval [51534301296](https://github.com/manufact-test/nomusic/actions/runs/51534301296) — SUCCESS; root import/publication/HTTPS verification [51535894546](https://github.com/manufact-test/nomusic/actions/runs/51535894546) — SUCCESS; no-op cleanup [51536459695](https://github.com/manufact-test/nomusic/actions/runs/51536459695) — SUCCESS.
- APK: 100.14 / `24025642`, SHA-256 `99283a9a820a4738bfa4c1791b97dbd0b4441de18968ac68939db06adce5e713`, size 72 564 774 bytes. Signed `UPDATE_EXISTING`, persistent owner certificate unchanged.
- **HONOR 50 runtime OTA acceptance pending.** ID-B is not confirmed complete until user provides fresh diagnostic. [A1-515 handoff](CELIKOM-A1-515-10014-PUBLISHED-OTA-AND-IDB-RUNTIME-HANDOFF-20261224.md).
 

## Последний подтверждённый выпуск — 100.15 / 24025643

См. [A1-517 complete receipt](CELIKOM-A1-517-10015-PUBLISHED-OTA-AND-IDB-PHONE-ACCEPTANCE-20261224.md). Build 51540809545, exact verify 51541783888, Floki isolated stage 51541995382, owner approval 51542124408, root publication 51544137601, safe no-op cleanup 51544747800 — all SUCCESS. APK SHA-256 `910100aba236be14d0a6c056dfe4f91fb7254e00b3e6290bc3eda3df9fd13ac0`, size 72 568 870 bytes. Device OTA acceptance pending; no claim that ID-B works yet.

## Последний подтверждённый выпуск — CELIKOM 100.16 / 24025644

См. [A1-520 exact root receipt](CELIKOM-A1-520-10016-PUBLISHED-OTA-AND-IDB-HONOR50-HANDOFF-20261224.md). Подписанная сборка 51549079214, независимая проверка 51550360297, Floki CI 51550468127, protected owner approval 51552579782, root verified publication 51555109271, safe no-op cleanup 51555778660 — **все SUCCESS**. APK SHA-256 `9664679d808c7e88a348438941d72c25514c7ba4590c94d6b50617b23950911a`, размер 72 568 870 байт. HONOR 50 OTA pending, ID-B runtime unproven.

## Последний подтверждённый выпуск — CELIKOM 100.17 / 24025645

- A1-522 read-only ID-B fix, source commit `0174120ed05789b7b001c01fbe876bf2b1829295`.
- Signed build [51564008766](https://github.com/manufact-test/nomusic/actions/runs/51564008766), exact verify [51565283617](https://github.com/manufact-test/nomusic/actions/runs/51565283617), Floki CI stage [51565399291](https://github.com/manufact-test/nomusic/actions/runs/51565399291), protected owner approval [51565508116](https://github.com/manufact-test/nomusic/actions/runs/51565508116), root HTTPS release [51567853752](https://github.com/manufact-test/nomusic/actions/runs/51567853752), no-op cleanup [51568545184](https://github.com/manufact-test/nomusic/actions/runs/51568545184) — все SUCCESS.
- APK SHA-256 `3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757`, 72 568 870 байт, прежний owner signer, `UPDATE_EXISTING`. Floki root подтвердил HTTPS SHA+размер и timer active; cleanup подтвердил no pending operation.
- Публичные HTTPS: `https://celikom.com/updates/android/a1-stable.json` и immutable `https://celikom.com/releases/android/a1/24025645-3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757.apk`.
- **HONOR 50 пока только подтверждённая 100.16.** 100.17 OTA и runtime ID-B ждут диагностику телефона. Подробнее: [A1-524](CELIKOM-A1-524-10017-PUBLISHED-OTA-AND-IDB-HONOR50-HANDOFF-20261224.md).


## Последний подтверждённый выпуск — CELIKOM 100.18 / 24025646

- A1-525 read-only ID-B factory-reference diagnostic. Signed source `34eb4008fff9ac29374d060dc1309e03f660e3b7`, owner build [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859) SUCCESS, exact verified [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157) SUCCESS, isolated Floki CI stage [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362) SUCCESS.
- Protected owner approval [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874) SUCCESS; root import/publication/HTTPS SHA+size [51576155501](https://github.com/manufact-test/nomusic/actions/runs/51576155501) SUCCESS; mandatory maintenance no-op [51576828664](https://github.com/manufact-test/nomusic/actions/runs/51576828664) SUCCESS, no pending root operation, timer active.
- APK SHA256 `08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`, 72 568 870 bytes, persistent owner signer unchanged, `UPDATE_EXISTING`. Stable manifest `https://celikom.com/updates/android/a1-stable.json`; immutable `https://celikom.com/releases/android/a1/24025646-08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b.apk`.
- **HONOR 50 OTA runtime acceptance PENDING:** last proven device version 100.17 / 24025645. Full release handoff: [A1-528](CELIKOM-A1-528-10018-PUBLISHED-OTA-AND-IDB-FACTORY-PROBE-HONOR50-HANDOFF-20261224.md).


## Последний подтверждённый выпуск — CELIKOM 100.19 / 24025647

- A1-530 comprehensive read-only ID-B, source `b4f408a0a3ba1e9fa1448d21a6528d0d23a5b349`.
- Source [51587129071](https://github.com/manufact-test/nomusic/actions/runs/51587129071), signed build [51587128977](https://github.com/manufact-test/nomusic/actions/runs/51587128977), independent verify [51588158656](https://github.com/manufact-test/nomusic/actions/runs/51588158656), isolated Floki CI [51588281383](https://github.com/manufact-test/nomusic/actions/runs/51588281383), protected approval [51588443642](https://github.com/manufact-test/nomusic/actions/runs/51588443642), root HTTPS [51593155517](https://github.com/manufact-test/nomusic/actions/runs/51593155517), mandatory cleanup [51593803428](https://github.com/manufact-test/nomusic/actions/runs/51593803428) — ВСЕ SUCCESS, root timer active.
- APK SHA-256 `8f83606519539217abadbb3fb914bb3f55bf6098f7ca706fe1d607ecf12fa371`, **72 577 062 bytes**, owner signer unchanged, `UPDATE_EXISTING`. Maintenance no-op `A1_530_10019_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`.
- Public feed `https://celikom.com/updates/android/a1-stable.json`, immutable `https://celikom.com/releases/android/a1/24025647-8f83606519539217abadbb3fb914bb3f55bf6098f7ca706fe1d607ecf12fa371.apk`. **HONOR 50 OTA+runtime pending; ID-B ещё не доказан.** Актуально [A1-531](CELIKOM-A1-531-10019-PUBLISHED-OTA-READY-IDB-COMPREHENSIVE-DIAGNOSTIC-HANDOFF-20261224.md).

## Последний подтверждённый выпуск — CELIKOM 100.20 / 24025648 (24.12.2026)

- Read-only ID-B source: `7a07ff29a4f646ad91e5cc80e116b76e0e2830f3`; source checks `51599967825` SUCCESS.
- Signed build `51599967968`, 72 577 062 bytes, package `pro.celikom.yandex.nativeclonelab`, signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, sha256 `0d6939f0271e2c6fc554fc0b89bf23ee6b06985505142517ff9f07741bc4397a`.
- Independent verify `51601486835` SUCCESS; isolated Floki CI `51601682758` SUCCESS attempt 2, original attempt 1 failed on GitHub Actions artifact Azure download (NOT APK defect).
- Protected approval `51605178076` SUCCESS attempt 2, owner `manufact-test`. First attempt recorded the correct immutable owner-approved marker in `main` but failed immediately on eventually consistent readback `APPROVED_MARKER_READBACK_FAILED`. Re-run of job required renewed owner approval; second approval was explicitly granted and GitHub confirms it. **Do not request a third approval for this release.** Root consumer independently confirmed exact owner/deployment and source ancestry.
- Root publication `51612772636` SUCCESS, with exact root import, private 401/200 receipt, original signer/SHA, public immutable and generic APK SHA, feed HTTPS verification, active timer. Root payload accepted exact protected approval attempt **2**, no weakened approval checks.
- Maintenance no-op cleanup `51613533692` SUCCESS; `main:.github/deploy/floki-maintenance-request.sh` contains only `A1_533_10020_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`; no pending root operation.
- URLs: public feed `https://celikom.com/updates/android/a1-stable.json`; immutable `https://celikom.com/releases/android/a1/24025648-0d6939f0271e2c6fc554fc0b89bf23ee6b06985505142517ff9f07741bc4397a.apk`; generic `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. All checked by authenticated root run, not by runner-only spool.
- **HONOR 50 OTA / runtime acceptance PENDING.** Use existing Update Center only. Evaluate fresh A1-530/532 ID-B diagnostic after update. ID-A, audio and UI unchanged. [A1-533 full handoff](CELIKOM-A1-533-10020-PUBLISHED-OTA-READY-IDB-SIGNED-BRANCH-HANDOFF-20261224.md).

