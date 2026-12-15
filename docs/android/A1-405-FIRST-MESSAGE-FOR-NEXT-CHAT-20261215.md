# CELIKOM Android A1-405 — АКТУАЛЬНОЕ ПЕРВОЕ СООБЩЕНИЕ СЛЕДУЮЩЕМУ ЧАТУ

**Обновление: 15.12.2026, диагностика APK `24025545` от владельца разобрана. Статус: P0 / NOT ACCEPTED.** Музыка и статусы по фактической проверке владельца всё ещё не работают. **Успешные CI/Redroid, DTO_PATCH, Cipher/Codec и зелёные статические тесты НЕ являются owner audio PASS.**

Этот документ — **единое актуальное ДЗ**; прежние фразы в исторических документах («APK пока не было», «нужно повторное разрешение», «начать с merge») неактуальны.

## 1. Рабочие координаты — строго соблюдать

- GitHub: https://github.com/manufact-test/nomusic
- **Единственная рабочая ветка:** `experiment/android-a1-405-combined-owner-honor50-20261214`.
- **Android функциональный checkpoint:** `1f1b80398c9976bedaae938e9ea84f4388561b17`. Более поздние до APK коммиты исправляли только тесты, workflow и clone-only versionCode, не аудио runtime.
- **Точный source SHA последней успешно собранной APK:** `b54bfaa7cd0a352aa8d080dc1b2eb96de7e10d20`. Сразу получить живой Git HEAD ветки: после сборки были docs-коммиты.
- **Frozen audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. НЕ МЕНЯТЬ.
- Package: `pro.celikom.yandex.nativeclonelab`; owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- У владельца **один HONOR 50 и одна главная CELIKOM**. Не требовать другой телефон.
- Song-status и Account/Passport P0 уже в combined ветке. **Account / Passport P0 завершён, в активном ДЗ его нет.** Не трогать также A1-404; никакого нового branch, merge или cherry-pick.

## 2. Зачем вообще начали A1-405 и что сломалось

Цель: CELIKOM должен определять **точную** текущую песню в My Wave и «Наших песнях», привязывать Publisher Track ID к exact MediaItem/Track/source/PeriodID и current MediaSession revision, получать правильные статусы и для approved **собственных** песен реально заменять оригинальный аудиопоток на CELIKOM source.

После прежних изменений возникла **P0-регрессия**: ни одна песня не находилась; UI писал «невозможно найти песню / подождите или повторите»; «Наши песни» перестали подменять оригинальный звук. При отсутствии CELIKOM-версии оригинальный playback обязан работать как раньше. Ложная подмена, перенос статуса с соседней песни и stale responses недопустимы.

**Исторические счётчики из старого TXT (это НЕ текущая новая диагностика):**
- `FILEINFO_CAPTURE/CAPTURED=5`; `FILEINFO_REQUEST/TRACK_ID_CAPTURED=5`.
- `FILEINFO_MEDIAITEM_FRAME/NO_EXACT_CALL_FRAME=5/5`: producer ThreadLocal терялся до позднего FileInfo callback.
- `FILEINFO_BIND/NO_MATCH=38`; `STRICT_JOIN_UNAVAILABLE=4`, `STRICT_JOIN_STALE=36`.
- `PRESENCE_DECISION/NO_EXACT_PUBLISHER_TRACK_ID=7`; `NO_CURRENT_SNAPSHOT=2`.
- `AUDIO_FCK_PARSE_RESPONSE_HOOK/NO_MATCHING_METHOD=5` (summary NOT_REGISTERED).
- `AUDIO_FCK_RESPONSE_TRACK/REQUEST_TRACKID_UNSEEN=10`; `AUDIO_FCK_RESPONSE_JOIN/RESPONSE_NOT_ELIGIBLE=10`.
- `AUDIO_CHROMA120_MODE1_ORIGINAL_ROUTE/ORIGINAL_NON_OF6_RETURN=8` и `DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING` на отдельном Mode0 route.
- В старом TXT были также APPROVED/signed-grant/audio-range events. **Они не доказывают слышимую подмену** и не доказывают, что backend полностью неисправен.

Статический signed-original audit исходного field-register handoff — `MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN`. Это по-прежнему **отрицательный вердикт** по тому конкретному полю, не «PASS». Широкий повторный DEX-аудит не нужен.

## 3. Что исправили в Android-коде, но пока не подтвердили на телефоне

**P0.1 — producer → async MediaItem handoff** в `1f1b803`:
- Создан `MediaItemProducerWitnessRegistry` — bounded weak refs (32 записи, TTL 30 секунд), сохраняет точную ссылку producer MediaItem после успешного `chain.proceed()`, ownerEpoch и callSequence.
- Поздний FileInfo/MediaSession callback использует ссылку лишь если существующий `NativeRendererStreamEvidence.currentExactSourceMediaItemWitness()` независимо подтверждает **тот же объект по `==`**, затем повторно проверяются live SLOT_B / PeriodID / generation / source tuple / ownerEpoch.
- Missing, expired, different object, wrong epoch, stale, конфликт → fail-closed. Никаких title/artist, queue, time-window, numeric ID, callback order как identity.
- JVM-тест producer return → другой executor → exact object PASS. Это **не подтверждение реального HONOR 50** и не отменяет отрицательный metadata field-register audit.

**P0.2 — FileInfo Request → Call → Response**:
- `FileInfoCallResponseCorrelation` хранит отдельные слабые identity links для Retrofit Call, raw OkHttp Call и Response.
- Добавлен Request scope вокруг поздних Retrofit `enqueue/execute`, `OkHttpClient.newCall`, callback/execute, raw Response и Retrofit constructor/body. Constructor original вызывается ровно один раз; диагностические сбои изолированы.
- JVM/contract проверки PASS. Но прежний runtime имел `NO_MATCHING_METHOD`, поэтому **фактический join в новой APK пока НЕ подтверждён**.

**P0.3 — аудиоподмена и статусы**:
- `processFckFileInfoResponse` допускает signed grant и patch FileInfo DTO только при `joined == true` для текущего exact source. При отсутствии proof оригинальный response не портить.
- `ORIGINAL_NON_OF6_RETURN` был сигналом read-only Mode1 observer, `DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING` — fail-closed отдельного Mode0 deferred-child route. **Не форсировать Of6 и не обходить PeriodID/setter/first-open proof.**
- Фактический CELIKOM audio source должен подтверждаться цепочкой exact FileInfo → Response → current-source join → signed CELIKOM URL/source → реально воспроизводимый CELIKOM поток, **не просто статус APPROVED**.

## 4. Почему сборка трижды падала и что именно починили

Это были ошибки **CI/упаковки**, не доказанные новые audio runtime ошибки:

1. [Actions #49583904221](https://github.com/manufact-test/nomusic/actions/runs/49583904221) — FAIL: owner `javac` не включал `MediaItemProducerWitnessRegistry.java` → добавлено в workflow (`f1cb665`).
2. [Actions #49585339585](https://github.com/manufact-test/nomusic/actions/runs/49585339585) — FAIL: устаревший Python тест требовал `24025542` при правильно повышенном `24025543` → monotonic проверка (`8a5d3d1`), отдельный test-only [#49586896719](https://github.com/manufact-test/nomusic/actions/runs/49586896719) PASS.
3. [Actions #49587280119](https://github.com/manufact-test/nomusic/actions/runs/49587280119) — FAIL: `NAMESPACED_SIGNED_CLONE_PACKAGE_OR_SPLIT_DRIFT`, outer clone AndroidManifest оставался на `24025542` → в `a077ce7` добавлен clone-only versionCode update с негативными тестами; [test-only #49589241712](https://github.com/manufact-test/nomusic/actions/runs/49589241712) PASS. Original publisher-signed XAPK, embedded LSPatch origin, DEX/native и 16 split identities не меняли.

До финального PASS эти запуски APK не выдавали. **Ошибки упаковки уже устранены, без повода не повторять их расследование.**

## 5. ЕДИНСТВЕННАЯ ГОТОВАЯ ДИАГНОСТИЧЕСКАЯ APK

- **[GitHub Actions #49589453723](https://github.com/manufact-test/nomusic/actions/runs/49589453723) — SUCCESS.** Генераторы, Android module, Java/WebPanel/retained A1/Account contracts, упаковка, подпись, Redroid Android 13 ARM64 установка/запуск, provenance и upload — PASS.
- APK source commit: `b54bfaa7cd0a352aa8d080dc1b2eb96de7e10d20`.
- Artifact: `celikom-a1-405-honor50-apk`, ID `16905101848`. ZIP: `CELIKOM-A1-405-HONOR50-20261214.apk`, README, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`.
- APK SHA-256: `d99591f87e73396616b0dcbcec0cdf0762801cb6d40d4bc8c4d9370368b989e6`; размер `72007660` байт; `versionCode 24025543`; same package/owner signer.
- **Только UPDATE_EXISTING** поверх установленной CELIKOM. Не удалять приложение, не чистить data/cache, не выходить из аккаунта, не удалять Android accounts. Если предлагается удалить старое — остановить установку.
- Redroid verdict: `REDROID_ANDROID13_STARTUP_PASS_ACCOUNT_PROMPT_NOT_TESTED` — доказывает запуск APK в тестовой среде, **не доказывает работу музыки на HONOR 50**.
- Владелец уже получил прямую ссылку на готовый файл в предыдущем чате. **Новая диагностика будет прислана следующему чату.** НЕ предполагать, что тест уже прошёл, пока не увидели TXT и фактические наблюдения.

## 6. Главное ДЗ нового чата: получить и РАЗОБРАТЬ новый TXT

Первое действие после получения диагностического TXT: **открыть полный файл и анализировать его**, не отправлять пользователя на повторную сборку и не начинать очередное широкое исследование.

**Шаг 1 — атрибуция:** проверить версию/build/session в TXT, если есть; отличить **новую** `24025543` от старой регрессии. Сопоставить последовательность событий, exports summary, event counts; не путать отсутствие записи с доказанным нулём.

**Шаг 2 — точный old vs new по трём независимым P0:**
- **MediaItem/Publisher identity:** `MEDIAITEM_SESSION_PRODUCER`, `FILEINFO_CAPTURE`, `FILEINFO_REQUEST`, `FILEINFO_MEDIAITEM_FRAME` (`EXACT_PRODUCER_WITNESS_ATTACHED` / `NO_EXACT_PRODUCER_WITNESS`), `FILEINFO_BIND`, `STRICT_JOIN_UNAVAILABLE`, `STRICT_JOIN_STALE`, наличие exact current source / live PeriodID / revision / ownerEpoch, `PRESENCE_DECISION`. Установить, на каком именно guard пропадает доказуемая identity после producer return.
- **Request/Call/Response:** `AUDIO_FCK_PARSE_RESPONSE_HOOK`, FileInfo proxy → Request → Retrofit Call → OkHttp Call → raw Response → Retrofit Response, `AUDIO_FCK_RESPONSE_TRACK`, `AUDIO_FCK_RESPONSE_JOIN`, `REQUEST_TRACKID_UNSEEN` и `RESPONSE_NOT_ELIGIBLE`. Отделять **hook REGISTERED** от реально наблюдаемого capture / same Request object. Не приписывать реальный MATCH только потому, что JVM-тест PASS.
- **Actual audio:** на confirmed approved own track связать exact ID/current revision/status/grant с реальным CELIKOM source и слышимой заменой аудио. На no-version track удостовериться, что оригинал играет, без ложного approved/подмены. Mode0/Mode1/Mode2 трактовать отдельно, не форсировать Of6.

**Шаг 3 — сопоставить с краткими словами владельца:** My Wave, «Наши песни», что слышно (CELIKOM/original/тишина), время ожидания и статус, A→B→A, pause/resume, WebPanel. Если факта слышимой подмены нет — не объявлять Stage B PASS.

**Шаг 4 — исправлять код только по новому конкретному evidence:** выбрать **первый падающий causal edge**, добавить positive/negative JVM/contract test (same object, wrong owner, missing/stale/ambiguous, concurrent response, no-version fallback), прогнать test-only CI, при изменении Android Java — source compile-only, затем нужные gates. Не делать фейковый MATCH и не отключать защиту для красивых статусов.

**Шаг 5 — обоснованная следующая APK при необходимости:** владелец 15.12.2026 разрешил диагностические/проверочные сборки **без повторного согласования**, когда они реально нужны. Нельзя делать сборки «абы было» или параллельные версии. После конкретного исправления — ровно одна combined APK в той же ветке, с новым `versionCode > 24025543`, same owner signer/package, UPDATE_EXISTING, provenance/Redroid/CI. **Нет Release/Draft/публикации**. Если изменять код не пришлось — новую APK не создавать.

## 7. Что считать окончательной приёмкой

My Wave и «Наши песни» реально находят песни. Publisher Track ID относится к точной текущей revision; не переносятся чужие статусы и stale ответы. Approved собственная CELIKOM-версия **реально слышна** вместо оригинала. Песня без CELIKOM-версии играет оригиналом. A→B→A, pause/resume, background, экран и повторное открытие WebPanel работают. Suggest/Upload не доступны без exact identity/допустимого статуса. Владелец сам подтверждает PASS на HONOR 50.

**Пока этого нет: A1-405 = NOT ACCEPTED**, независимо от зелёного Actions/Redroid.

## 8. Жёсткие запреты и документы

- Не трогать Account/Passport P0 (завершён), A1-404, frozen audio baseline, Cipher, decoder, AudioTrack, renderer, routing, MAINLINE-1, Start/Stop/Restore, backend, оплату, Firebase/NAV17, permissions, package и owner signer.
- Не ослаблять identity, revision, ownerEpoch, live PeriodID, generation, selected MediaSession, semantic proof и stale/ambiguity/prefetch guards.
- Запрещены joins по title/artist, queue, времени, порядку, numeric ID и callback proximity. Не добавлять второй источник current song, polling или новый endpoint.
- Не коммитить owner diagnostic TXT, сырые Track IDs, titles, токены, URL, object addresses, vendor binaries; в Git — только privacy-safe enum/counter summary.
- Не повторять merge и новые ветки; никакой публикации или Release/Draft. Не просить владельца снова ставить прежнюю регрессионную APK.

**Прочитать при необходимости конкретной работы, а не для широкого переисследования:**
- `docs/android/A1-405-IMPLEMENTATION-CHECKPOINT-20261215.md`
- `docs/android/A1-405-REGRESSION-DIAGNOSIS-20261215.md`
- `docs/android/A1-405-CREATOR-FILEINFO-SEMANTIC-AUDIT-20261215.md`
- `docs/android/A1-405-POST-COMBINED-HONOR50-RETEST-PLAN-RU-20261214.txt`
- `docs/android/A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt`
- `.github/workflows/android-a1-405-status-latency-jvm.yml`, `android-a1-405-source-compile-only.yml`, `android-a1-405-owner-build-only.yml`.

**СТАРТ СЛЕДУЮЩЕГО ЧАТА:** пользователь присылает свежий диагностический TXT новой сборки. Твоя работа — определить точный остаточный сбой, исправить по evidence, проверить и вернуть реально работающий CELIKOM. Не писать очередное исследовательское ТЗ.

## 9. ФАКТИЧЕСКАЯ новая диагностика HONOR 50 и причина полного отключения аудио — 15.12.2026

- Диагностика получена и полностью прочитана только локально; сырой TXT, названия/Track IDs и private поля **не помещать в GitHub**.
- 8 `FILEINFO_REQUEST/TRACK_ID_CAPTURED`, 8 `NO_EXACT_PRODUCER_WITNESS`, 8 `AUDIO_FCK_RETROFIT_CALL_HOOK/NO_MATCHING_METHOD`. `PRESENCE_DECISION/NO_EXACT_PUBLISHER_TRACK_ID` повторяется; status/UI не имеет подтверждённого exact Publisher ID.
- Для 4 попыток есть `RESOLVE/APPROVED`, `SIGNED_GRANT/VALIDATED`, `AUDIO_RANGE/VALIDATED`; это подтверждает серверный разрешённый аудиодоступ, **не звук**.
- На телефоне экспорт сообщил `AUDIO_NATIVE_2025_WITNESS/PINNED_2025/NOT_APPLICABLE`; `AUDIO_FCK_RESPONSE_HOOK`, `AUDIO_FCK_PARSE_RESPONSE_HOOK`, `AUDIO_FCK_CIPHER_HOOK` — `NOT_REGISTERED`; DTO patch, marker init, actual alternate audio — 0. WebPanel JavaScript callback выполнялся, поэтому не считать WebPanel основной причиной.
- **Доказанный причинный баг по source:** `isPinned2025Host()` и `installExact2025NativeRendererReadWitness()` проверяли, что installed **outer CELIKOM clone** `versionCode == 24025542`; однако последняя корректная UPDATE_EXISTING APK имеет `24025543`. Из-за этого не устанавливались важные FileInfo/Cipher и renderer/producer hooks, а основной audio-route был полностью выключен. Проверка подписанного original `24025542` внутри сборки при этом не равна требованию, чтобы номер собственного клона вечно оставался `24025542`.
- **Исправление в рабочей ветке:** `ad405d6a8d6de9c83c0209b43c06295069e3517d`. Два runtime gate используют единое `supportsPinned2025OwnerCloneVersion(code >= 24025542)`, применяемое только в clone package. Защита signed-original XAPK на этапе CI, package/signer, exact identity/ownerEpoch/source/PeriodID и frozen baseline остаются. Добавлены Java позитивные/негативные проверки версии и Python source-contract. Test-only Actions [#49597748544](https://github.com/manufact-test/nomusic/actions/runs/49597748544) — SUCCESS. Compile-only [#49597748487](https://github.com/manufact-test/nomusic/actions/runs/49597748487) на момент записи ещё выполняется. Новую APK пока **не собрали**.
- **Отдельный остаточный blocker:** `NO_MATCHING_METHOD` для concrete Retrofit Call и прежняя недоказанная async MediaItem/response join. Починка version gate необходима, но сама по себе **не доказывает**, что второй blocker исчез. После source compile PASS допустима одна проверочная APK с `versionCode >24025543`; её результат необходимо проверить по новой диагностики и слышимому audio, не выдавая host тесты за приёмку.
- **Позиция владельца:** первоначальная задача была только про текст текущей песни/статус/кнопки, не про изменение работающего звукового тракта. Любые дальнейшие изменения обязаны сохранять приоритет существующей MAINLINE-1 подмены; не вводить вторую аудиосистему и не использовать неподтверждённый UI-status для ложного переключения source. Account/Passport P0, A1-404 и frozen audio не трогать.


## 10. Фактический восстановительный APK build 24025544 — 15.12.2026

- Причинный fix code: `ad405d6a8d6de9c83c0209b43c06295069e3517d` (проверки версии outer clone в двух Android runtime gates, Java/Python regression). Canonical source / APK build commit: `e5f05038733332b644e79a216c240a7a146d8287`. Это единственная новая Android APK после диагностики владельца, source branch unchanged.
- [Test-only regression #49597748544](https://github.com/manufact-test/nomusic/actions/runs/49597748544) — SUCCESS. [Android source compile-only #49597748487](https://github.com/manufact-test/nomusic/actions/runs/49597748487) — SUCCESS. [Combined owner build #49598665054](https://github.com/manufact-test/nomusic/actions/runs/49598665054) — SUCCESS, оба jobs completed success, включая Redroid Android 13 launch.
- GitHub Actions artifact ID `16907773950`, `celikom-a1-405-honor50-apk`; expires 2026-12-29. ZIP содержит APK (имя внутри исторически `CELIKOM-A1-405-HONOR50-20261214.apk`, однако **фактический versionCode 24025544**, подтвержденный BUILD-PROVENANCE.json), BUILD-PROVENANCE.json, README-A1-405-RU.txt, SHA256SUMS.txt. Не путать одинаковое историческое имя APK внутри ZIP со старой версией 24025543. В разговоре файл выдан владельцу напрямую под однозначным именем `CELIKOM-A1-405-HONOR50-24025544.apk` без изменения APK bytes.
- APK SHA-256 `5b42362712bec87f2d683eb6e98e1e6916676fb27bcc113993410c1419ae0d78`; 72007660 bytes; source version `24025544`, package `pro.celikom.yandex.nativeclonelab`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; signed and UPDATE_EXISTING only. No uninstall/clear or alternate phone needed. Build provenance `audio_tested=false`; Redroid Android 13 startup PASS, music **not tested**.
- **Статус A1-405 остаётся NOT ACCEPTED до звуковой проверки владельцем на HONOR 50.** Следующий шаг: владелец ставит `24025544` поверх текущей установки, проверяет My Wave, «Наши песни», approved owned track audible replacement, original no-version playback, status/title/button; передает наблюдения и свежий diagnostic TXT, если есть P0. Отличать положительный `AUDIO_FCK_*` registration от actual Request→Response join, marker/DTO patch, alternate audio source. Не снимать `joined` или stale guards вслепую; возможен дополнительный block при Retrofit `NO_MATCHING_METHOD` и async MediaItem witness даже после восстановления version gates. Account/Passport и frozen audio не менять.


## 10. HONOR 50 owner diagnostic after 24025544, P0 regression still real — 15.12.2026

- Owner installed APK `24025544` and explicitly confirmed **zero working CELIKOM substitution, incorrect current-song display/status**. The build remains **NOT ACCEPTED**, irrespective of CI success. New local diagnostic `CELIKOM-A1-Diagnostics-1797355401530.txt` reviewed; do not commit raw TXT, track IDs, or private content.
- Unlike 24025543, `DIAGNOSTIC_HOST/Y2025_PINNED/ARMED`, `AUDIO_FCK_RESPONSE_HOOK/REGISTERED` and `AUDIO_FCK_CIPHER_HOOK/REGISTERED` prove version gating was repaired, **but not actual audio**.
- Of 7 FileInfo API captures, all 7 had `NO_EXACT_PRODUCER_WITNESS`, all 7 `AUDIO_FCK_RETROFIT_CALL_HOOK/NO_MATCHING_METHOD` and parseResponse method not found. Fourteen Retrofit response observations were `REQUEST_TRACKID_UNSEEN` and `RESPONSE_NOT_ELIGIBLE`. FileInfo replacement, marker cipher init and pass-through each remained 0. WebPanel JavaScript callbacks completed; playback audio remained original.
- Backend `APPROVED`, signed grant and audio range verification appeared repeatedly. The missing audio was caused by the **new strict UI status Request→MediaItem→MediaSession join being wired into the old audio DTO patch admission**, not by unavailable approved files.
- Source comparison found confirmed owner-accepted audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` allowed 2xx FileInfo DTO patch when original signed FileInfoApi TrackId was recently recorded (bounded 120 sec/64 entries) and signed owner grant existed. Its read-only original source join was never a required audio patch gate. New code had changed this to `if (!eligible || body == null || !joined)`, thereby making audio depend on failing UI join.
- **Restoration code commit:** `5f1469468e1d53b0d531ffd12447a5ecf9b409f9` on the **existing** branch, no merge. Reintroduced bounded hashed, audio-only signed FileInfoApi request ledger, original Stage B issuer witness and audio admission based on recent original request ID + original 2xx FileInfo DTO + signed grant, without strict UI `joined` veto. Status retains exact Request↔MediaSession↔revision proof and does not infer a green state from an unjoined audio DTO patch. Frozen Cipher, decoder, renderer, owner signer, Account/Passport P0, Start/Stop/Restore untouched.
- Test-only GitHub Actions `49602394808` **SUCCESS**. Source compile-only `49602394744` was in progress when this section was authored. **No new owner-install APK from this code yet, no claim of audible PASS.**
- NEXT: after source compile success, one monotonic UPDATE_EXISTING APK; verify on one HONOR 50: approved own songs audible substitution, no-version songs original audio, fast skip/restart, title/artist, status and button gating. Recheck `AUDIO_FCK_PLAYBACK_REQUEST`, `AUDIO_FCK_REPLACEMENT/FILEINFO_DTO/PATCHED`, `AUDIO_FCK_CIPHER_MARKER_INIT` and pass-through. If audio works but UI still lacks exact Publisher ID, fix UI separately **without putting its join back into audio**. Account/Passport P0 not to be reworked.


### 10.1. Один owner UPDATE_EXISTING APK после аудиореставрации — 15.12.2026

- Source behavior restoration commit: `5f1469468e1d53b0d531ffd12447a5ecf9b409f9`.
- Status+audio regression JVM/Python/embedded WebPanel Actions [#49602394808](https://github.com/manufact-test/nomusic/actions/runs/49602394808): **SUCCESS**.
- Source compile-only Actions [#49602394744](https://github.com/manufact-test/nomusic/actions/runs/49602394744): **SUCCESS**, pinned signed XAPK and ephemeral native targets verified, **no APK**.
- Single source/owner APK Actions [#49603232888](https://github.com/manufact-test/nomusic/actions/runs/49603232888): **SUCCESS**, source commit `aee16ffddae7747931fbc782d19d8d1f287ffd96`; artifact ID `16911691812`, one apk, package `pro.celikom.yandex.nativeclonelab`, versionCode `24025545`, UPDATE_EXISTING, persistent owner signer verified and Android 13 Redroid startup PASS.
- APK SHA-256 `1ca09a74d19dee508623b44555b46580af08aae150969e95597dfe9411260a35`; 72007660 bytes. Direct conversation artifact extracted and SHA-256 independently verified. **No store publication or product release.**
- **STILL NOT ACCEPTED for audio or status** until one HONOR 50 owner verifies audible approved-version replacement, original no-version playback, correct song title, status and button behavior. Note separately if audio works but identity UI remains stuck. Future changes to title/status/buttons must never gate MAINLINE-1 replacement. Do not mix source version number with pinned publisher-original XAPK validation.


## 11. HONOR 50 24025545 owner result: FAILED — no further speculative rollback/APK (15.12.2026)

- Владелец проверил `24025545` на единственном HONOR 50: **фактически подмена и статусы не работают**. Owner FAIL имеет приоритет над GitHub Actions/Redroid. Не объявлять возвращение аудио или UI исправленным.
- Диагностический TXT от владельца `CELIKOM-A1-Diagnostics-1797356576687.txt` изучен локально. **Не коммитить сам файл** (в нём могут быть приватные сведения и digest). Export quality: 995 captured events, zero drops/truncations, 0 write failures. `DIAGNOSTIC_HOST=ARMED`, FileInfo Response и Cipher hooks зарегистрированы; host-version regression уже устранён.
- **Факт, которого не было в 24025544:** оригинальный FileInfoApi request track ID соответствует audio request ledger (`AUDIO_FCK_PLAYBACK_REQUEST=MATCHED`). Две FileInfo DTO правки `PATCHED`; 1 chain `CIPHER_MARKER_INIT` → `CIPHER_PASSTHROUGH` (5896 calls) → `MPEG codec` → `AUDIOTRACK_PLAY`. Эти **локальные** события НЕ подтверждают точное соединение с пользовательским selected track и НЕ опровергают owner FAIL. Прямо в diagnostics: `EXACT_DTO_CIPHER_JOIN_UNPROVEN_TEMPORAL_ONLY`; альтернативный exact-source route `GRANT_ADMITTED`, `DECISION_ALTERNATE`, `ALT_EXO_OPEN`, `ALT_EXO_READ` = NONE. Нельзя считать два `DTO_PATCH` end-to-end воспроизведением нужной версии.
- На других запросах — `RESOLVE=NOT_FOUND`, `FILEINFO_GRANT=UNAVAILABLE` и `OWNER_GRANT=PENDING_OR_UNAVAILABLE`. Значит доступность отдельных файлов/версий неоднородна; не утверждать, будто сервер во всех случаях APPROVED.
- **Текущая песня/статус стабильно сломаны:** FileInfo identity callbacks постоянно `NO_EXACT_PRODUCER_WITNESS`, `STRICT_JOIN_UNAVAILABLE` / `STRICT_JOIN_STALE`, MediaSession `PRESENCE_DECISION=SKIPPED/NO_EXACT_PUBLISHER_TRACK_ID`. При этом MediaSession snapshots обновляются и WebPanel JavaScript eval callbacks завершаются; первичная причина не в отсутствии JS исполнения, а в неполной доказанной identity цепочке.
- Retrofit Call/parseResponse hooks до сих пор `NO_MATCHING_METHOD`/NOT_REGISTERED, `REQUEST_TRACKID_UNSEEN` для статусной Request→Response корреляции. Подтверждённое audio-only `MATCHED` НЕ является статусной exact Request→MediaItem→MediaSession identity.
- **Главная ошибка реализации:** во время разработки статусов затронут общий с ранее принятой MAINLINE-1 аудиоподменой FileInfo путь. Попытка восстановления в `5f14694` лишь частично вернула audio admission, а не восстановила весь original accepted behavior. Нельзя делать следующую APK из-за очередного изменения одного флага и считать Green CI исправлением.
- Следующее действие: точечно сравнить исходный owner-accepted `3be79da` с веткой по **всем границам выбранного source и фактического playback**, не делать большой reset или копирование кусков наугад. Сохранить уже завершённый Account/Passport P0, не трогать Cipher/renderer/Start-Stop/owner signer. Доказать новый exact MediaItem/Publisher identity источник на реальном runtime-ABI, прежде чем менять статус. Отдельно проверить track/version availability. **Не публиковать, не создавать новую ветку и не выпускать ещё одну APK без конкретного causal fix и проверок**.
