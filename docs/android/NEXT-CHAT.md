# A1-429 — 24025582 ПОДПИСАНА / OWNER-AUDIBLE 24025566 EXACT SOURCE RESTORE / P0 ACOUSTIC PENDING

**2026-12-18. Owner's 24025581 failed on HONOR 50** (private `CELIKOM-A1-Diagnostics-1797603827045.txt`, not published): `MAINLINE_OWNER_AUTO_START ENABLED` with `DTO_PATCH_0`, `AUDIO_FCK_RESPONSE_OBSERVATIONS NONE`, `CODEC_CONFIG AAC_NO_RECENT_CIPHER`, `AUDIO_STAGE_B_STATUS NOT_CONNECTED`; status-only `METADATA_RESOLUTION APPROVED` is NOT the actual selected stream. In 24025581 JS `ARMED` was changed to grey «Доступ активен» and Start disabled; this was a demonstrable UI/control regression. Last owner-audible v24025566 already had both Start and Stop buttons. Do not equate any green marker or static tests with acoustic PASS.

**Isolated recovery branch** `recovery/android-a1-429-v66-audio-controls-20261218`: restored three runtime files EXACT BYTE IDENTICAL to owner-audible v66 commit `be10fb04cb34b9a1d2ddef3569c7960f886e1a81`:
- `ExitCallsiteWitness.java` Git blob `fe95cae8f2c8c5dbc30917aa5b1c7491938a5f36`;
- `NativeCelikomWebPanel.java` `6ab924300f0bd45512af94a0e2d64481f30f5c5b`;
- `NativeCelikomNotification.java` `03dca7398d1ab42c543d3e61f85dd90e365972ee`.
GitHub compare v66→build commit `627a5403fc0ab8880b7b24de86c5105e1db924e4` shows **ZERO changes anywhere under the runtime module's app/src/**. Preserved original FileInfo/Cipher/decoder source, classic «Режим включён» and original Start/Stop wiring (v66 Stop merely revoked future grants; P1 instant same-song current-stream switch NOT proved).

**CI:** Full existing status/control/integration regressions [run 50316386782](https://github.com/manufact-test/nomusic/actions/runs/50316386782) **SUCCESS** using contemporary v66 controls tests and exact-blob recovery test; actual Android source compile-only [run 50315856462](https://github.com/manufact-test/nomusic/actions/runs/50315856462) **SUCCESS**. Signed owner build [run 50316611670](https://github.com/manufact-test/nomusic/actions/runs/50316611670) **SUCCESS**. Private [artifact 17236736349](https://github.com/manufact-test/nomusic/actions/runs/50316611670/artifacts/17236736349) contains exactly one `CELIKOM-A1-429-24025582-RESTORE-OWNER-AUDIBLE-V66-20261218.apk` (plus provenance/readme/checksums). APK SHA256 `ac4ee9d142880aff53148242b9a527c385195012dafd10163aed68d518e78eb9`; installer package `pro.celikom.yandex.nativeclonelab`; versionCode `24025582`; persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` matched installed; `apksigner`, one-APK and `UPDATE_EXISTING` gates **PASS**. The ZIP was extracted into a direct, validated APK for owner. No public release, no data wipe, no backend changes.

**NEXT REQUIRED OWNER GATE:** Install 24025582 OVER 24025581 (never uninstall/clear data). Play one previously confirmed uploaded, approved MP3 song and LISTEN before testing mid-stream buttons. If original still plays, P0 remains FAIL and the exact source parity proves code rollback alone was insufficient: investigate actual FileInfo request/response absence vs publisher-selected source and cache/edition, not new blind audio hooks. If audible CELIKOM, P0 restored; ONLY THEN resume separate P1 Stop→original/Start→CELIKOM same position acceptance. No claim of P0 or P1 owner PASS yet.

---

# A1-428 — ПРИВАТНАЯ ПОДПИСАННАЯ APK 24025581 ГОТОВА, P0 AUDIO НЕ ПОДТВЕРЖДЕНА

**18.12.2026. Сборка и доставка завершены: [GitHub Actions run 50312405558](https://github.com/manufact-test/nomusic/actions/runs/50312405558) SUCCESS. Один приватный [artifact 17233692453](https://github.com/manufact-test/nomusic/actions/runs/50312405558/artifacts/17233692453) с ZIP-архивом.** Внутри `CELIKOM-A1-428-24025581-START-CONTROL-HONOR50-20261218.apk`, `README-A1-407-RU.txt`, `BUILD-PROVENANCE.json` и SHA256SUMS. **APK SHA256 `f045815a861129a0ede8841ea5b3e7d4f1aa871d878ab900fc51d5417f5633a7`**, пакет `pro.celikom.yandex.nativeclonelab`, source versionCode **24025581**, постоянная подпись `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с установленной. `UPDATE_EXISTING` confirmed, `apksigner` PASS, single APK gate PASS, no public release. Build source commit `f7ceedc46cf05751f87bdc3e081f2e454afecfb8`.

Сборка включает ограниченное исправление управляющего Start: при уже enabled owner не будет ручного `REPREPARE_REQUESTED`, смена ревизии завершает ожидающую операцию, WebPanel не выдаёт ARMED за акустически подтверждённый ENABLED. Music Source/DataSource/ExoPlayer/Cipher/renderer/PCM, backend, package/signature, аккаунты не менялись. Кодовая CI: [status-controls #50308832048](https://github.com/manufact-test/nomusic/actions/runs/50308832048) SUCCESS, [Java Android compile-only #50308832075](https://github.com/manufact-test/nomusic/actions/runs/50308832075) SUCCESS. Каталог [read-only #50312064669](https://github.com/manufact-test/nomusic/actions/runs/50312064669) подтвердил: две исторические owner-тестовые позиции с активным MP3, одна историческая metadata-группа без approved. НЕ выводить приватные owner TrackID/URL/diagnostics в публичный Git.

**P0 НЕ РЕШЕНА без владельца:** до кнопок на установленной 24025580 звучал оригинал; единственное доказанное исправление v81 — controller/UI, а не исправленная аудиотрасса. На HONOR 50 установить **поверх v80**, ничего не удалять; если установщик требует удалить приложение — отменить. Прослушать известную композицию с проверенным approved MP3 перед нажатием Start/Stop, подтвердить **слышимое** CELIKOM или original FAIL. Слушательский PASS остаётся единственным решением для P0. Если FAIL, не собирать второй APK вслепую: определить точную связь genuine selected publisher FileInfo → approved MP3 → actual consumed current Source (не менять engine), внимательно сверить формат/edition/кеш. **P1 мгновенный Stop/Start той же песни не начинать до P0 PASS.**

---

# A1-428 — owner-requested single private v24025581 candidate (18.12.2026)

**Owner requested continuing through a testable APK instead of stopping at static analysis. P0 audio still NOT acoustically verified.** From exact installed 24025580 source, branch `fix/android-a1-428-v80-control-only-20261218` has the narrow Start-idempotency / stale verification / honest ARMED UI fix. Existing JVM, PHP, status, UI and auth regression [run #50308832048](https://github.com/manufact-test/nomusic/actions/runs/50308832048) SUCCESS; two distinct actual Android source compile-only Actions [#50308750545](https://github.com/manufact-test/nomusic/actions/runs/50308750545) and [#50308832075](https://github.com/manufact-test/nomusic/actions/runs/50308832075) SUCCESS. P0 sound remains OPEN.

A separately gated **production SELECT-only** check [run #50312064669](https://github.com/manufact-test/nomusic/actions/runs/50312064669) confirmed approved active MP3 and M4A both exist, and two historical owner-test candidate categories have **eligible MP3** (one metadata group has no approved version). No private TrackID/title/URL/token/audio bytes were exported or committed. Audio FileInfo policy intentionally rejects M4A because it writes MP3 codec/Cipher assumptions — do NOT enable MP4 as a blind fix. UI status-only APPROVED is not proof of selected MP3.

**One owner signed UPDATE_EXISTING APK candidate v24025581 is being prepared, with the same package and pinned certificate.** Workflow `.github/workflows/android-a1-407-owner-build-only.yml` is now constrained to this fix branch and explicit `[build-only-a1-428]` push marker; no automatic publication/release. Output `CELIKOM-A1-428-24025581-START-CONTROL-HONOR50-20261218.apk` is a private Actions artifact with provenance and signer/previous-version gates. No audio engine/Source/DataSource/ExoPlayer/Cipher/renderer/PCM code changes, and no server deployment. Build and delivery result must be verified before sending any link. **Never claim audible PASS until owner listens to a known MP3-approved song.**

Owner's P0 first test: install over v80 **without uninstall/data wipe**, play an owner-known approved MP3 song and listen before Start/Stop. A version/status/green badge or successful install is NOT audio proof. P1 seamless same-song control deferred. If original still audible on selected known MP3, inspect the already-present original stream/selected FileInfo relation and don't pretend a control-only fix repaired audio.

---

# A1-428 — проверка регрессий и новая сверка аудиотрассы (18.12.2026)

**P0 по звуку всё ещё FAIL. Никакой новой APK не собирать по одному control/UI исправлению.**
Изолированное исправление находится в `fix/android-a1-428-v80-control-only-20261218` от точного runtime baseline установленной `24025580`. Основную экспериментальную ветку не сливать с ней: содержит старые source-replay механизмы. Изменены только `ExitCallsiteWitness.java`, `NativeCelikomWebPanel.java` и существующие тесты; для безопасных проверок CI добавлены push-фильтры этой ветки в существующие **test-only** и **compile-only** workflow. Пакет/подпись/авторизация/музыкальный движок/сервер не менялись.

**Проверка настоящего CI:** [JVM, PHP status, song UI integration, A1-407/406/405, notifications, contract tests run #50308832048](https://github.com/manufact-test/nomusic/actions/runs/50308832048) **SUCCESS** на кодовом commit `0e0a85cf21169f70830b02b47e515b8e1304b768`. Старый [run #50308734020](https://github.com/manufact-test/nomusic/actions/runs/50308734020) FAILED из-за устаревшего ожидания «Режим включён» при `ARMED`; тест был обновлён и затем прошёл. Компиляция Android Java **без APK** [run #50308750545](https://github.com/manufact-test/nomusic/actions/runs/50308750545) **SUCCESS**; в сборке применён тот же production Java control/UI код, который находится в конечной ветке. Дополнительная контрольная компиляция после правки тестов [run #50308832075](https://github.com/manufact-test/nomusic/actions/runs/50308832075) была ещё IN_PROGRESS на момент этой записи; проверить итог перед APK. Ни один workflow не собирает и не подписывает APK. Предыдущие слова о 9 синтетических моделях — не доказательство Android-компиляции или звука.

**Повторная независимая проверка полного свежего приватного TXT** `1797599390798`: после `MAINLINE_OWNER_AUTO_START ENABLED` встречаются `CODEC_CONFIG AAC_NO_RECENT_CIPHER` и `AUDIOTRACK_PLAY NO_RECENT_CODEC`; далее один реальный `FILEINFO_REQUEST TRACK_ID_CAPTURED` → `FILEINFO_GRANT READY` → `DTO_PATCH APPLIED`; после него вновь `CODEC_CONFIG AAC_NO_RECENT_CIPHER` и `AUDIOTRACK_PLAY NO_RECENT_CODEC`. Корреляция патч→действительно выбранный аудиопоток не доказана; `MAINLINE_AUDIT_PROOF` говорит `EXACT_DTO_CIPHER_JOIN_UNPROVEN`, `AUDIO_STAGE_B_STATUS` — `NOT_CONNECTED`. После ручного Start — лишний `REPREPARE_REQUESTED` и смена ревизии без терминального Start. Кандидат убирает **только** этот подтверждённый управляющий дефект, не выдаёт его за восстановление звука.

**Проверяемая развилка backend:** текущий Android FileInfo вызывает `resolve?audio_formats=mp3` и требует `audio/mpeg`; `server/src/Application/ResolveService.php` возвращает `found=false` для `audio/mp4`, когда клиент не поддерживает M4A. Статус загрузки и window-APPROVED — независимые статусы каталога, **не гарантия MP3 для конкретного числового выбранного TrackID**. Нельзя объявить M4A причиной именно этой сессии без приватного совпадения ID/edition/MIME. Продолжить только read-only точную сверку selected publisher FileInfo/grant с моментом фактического audio open; уже провалившиеся callback/source/seek/Stop патчи не возвращать.

**Историческая проверка гипотезы о старых «Загрузить/Предложить» и status:** прямой GitHub compare `00ed460a...` (24025565, до кнопок) → `ecfd55ba...` (24025567) показывает изменения `ExitCallsiteWitness.java` (включая команды Start/Stop, сохранение manual_stop, owner intent generation и новые guards), `NativeCelikomWebPanel.java` и `NativeCelikomNotification.java` (status-only presence и защита действий). Аудио FileInfo patcher, Source/DataSource/Cipher/renderer при этом не менялись; владельцем звук в 24025566/67 ранее был подтверждён. Следовательно, прямого доказательства повторного использования старого **status** бага в текущем аудиосбое нет. В v80 установлен код v67, но звук FAIL: искать выбранный идентификатор/формат/фактический original-source open и асинхронный порядок; не переписывать старые кнопки загрузки/предложения наугад.

---

# АКТУАЛЬНО — 18.12.2026 / A1-428 / CONTROL FIX КАНДИДАТ, P0 AUDIO FAIL

**Установленная 24025580 по-прежнему воспроизводит оригинал. Звук CELIKOM не восстановлен и не подтверждён владельцем. P1 Start/Stop на текущей позиции заблокирована. НОВУЮ APK НЕ СОБИРАТЬ до доказательства причины отсутствия подмены, Android compilation и регрессионных тестов.**

## Подтверждённое по свежему приватному TXT и исходнику v80

Оригинальный приватный `CELIKOM-A1-Diagnostics-1797599390798.txt` найден в личной Library и прочитан напрямую (2312 строк; в публичный GitHub не загружать). В нём auto Start переходит в `ENABLED`, на ручной Start приходит `ALREADY_ENABLED`, затем `GRANT_READY → REPREPARE_REQUESTED → PLAY_FROM_MEDIA_ID → RESELECT_DISPATCHED_WAITING_FOR_APPROVED_FRESH_SOURCE` (в районе строки 639). Далее snapshot той же UI-песни меняет ревизию 3→4, а терминального события `CUSTOMER_PUBLISHER_TRANSPORT START` уже нет.

В установленной recovery-v80 `ExitCallsiteWitness.java` ручной `Commands.start()` сохранял `ownerManualStartSong=pinned` и вызывал `autoStartOwnerIfSession`, который при уже включённом режиме вызывал `requestManualCurrentTrackStart()` и принудительный reselect. При смене ревизии в `publishCurrentCustomerMediaSession` попытка просто обнуляется; 20×250 мс verification выходит по условию `ownerPublisherStartAttempt!=attempt` и не публикует завершение в WebPanel. Это конкретный воспроизводимый по коду путь зависания `Включаем…`. **Не доказано**, что он является всей причиной отсутствия звука: auto Start уже был включён, а owner слышал оригинал.

## Изолированное исправление без подмены музыкального движка

**Кандидат от точной базы установленной v80:** `fix/android-a1-428-v80-control-only-20261218`. Основная пользовательская ветка `experiment/android-a1-408-start-stop-audio-20261217` содержит другие старые аудиоэксперименты; не переносить их в кандидат. В кандидате только `ExitCallsiteWitness.java` (Start идемпотентен, больше не прикрепляет pinned song и не запускает ручной reselect; отмена ожидания при смене ревизии фиксирует терминальное событие и будит UI), `NativeCelikomWebPanel.java` (`ARMED` = «Доступ активен», не подтверждённое звучание), существующие тесты `test_a1_406_mobile_controls.py` и `webpanel-control-mode.test.mjs`. Music Source/DataSource/ExoPlayer/Cipher/renderer/PCM, аккаунт, авторизация, backend, package/signature, песни, статусы и уведомления не менялись.

**Проверено сейчас:** статический контракт реальных Java-методов — PASS; исходный встроенный JS панели компилируется и его состояния `ARMED/STARTING/ENABLED` прошли изолированный smoke — PASS; отдельная Java-модель с собственным разрешённым синтетическим PCM 440 Гц прошла 9 проверок на отсутствие seek/reprepare/stop — PASS. **Ограничение:** это НЕ Android Gradle compile, НЕ выполнение реального production Java-класса на устройстве и НЕ акустический тест. GitHub CI и signed APK для кандидата не запускались.

**Дальше:** проверка source-only/Android compilation и регрессий без сборки APK; затем отдельное доказательство, что для выбранного, реально воспроизводимого числового publisher TrackID/edition backend и текущий FileInfo дают пригодный MP3-grant до начала потока, а выбранный аудиопуть действительно потребляет замену. См. A1-427 в рабочей experiment-ветке. Старые попытки A1-420/423/424/425 не повторять. Не просить пользователя снова прогонять уже присланные диагностики.

---

# CELIKOM Android — NEXT CHAT (current: A1-408 P0)

**Актуальная задача:** реальное управляемое звуковое переключение текущей песни кнопками **«Старт» / «Стоп»** в Android, **без паузы, обнуления позиции и второго плеера**. На установленной `24025567` P0 **OWNER FAIL**. Это важнее любых UI доработок.

## СНАЧАЛА ПРОЧИТАТЬ — 2 документа

1. **[A1-408: готовое первое сообщение для следующего чата](A1-408-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md)** — скопировать полностью в новый чат.
2. **[A1-408: полное техническое ТЗ, свежая диагностика, карта кода, acceptance](A1-408-START-STOP-SOURCE-SWITCH-HANDOFF-SPEC-20261217.md)** — обязательное перед правками. Не начинать анализ проекта с нуля.

Дополнительный [A1-407 implementation/history](A1-407-IMPLEMENTATION-STATUS-20261217.md) и [A1-407 исходный owner rejection spec](A1-407-24025566-HONOR50-OWNER-REJECTION-REMEDIATION-SPEC-20261217.md) — контекст, **не активное ТЗ**.

**Repo:** `manufact-test/nomusic`.
**Source branch checkpoint:** `experiment/android-a1-407-owner-remediation-20261217` (включает все P1, восстановленные русские статусы и удаление оранжевой плашки). **Новому чату создать отдельную A1-408 ветку от свежего HEAD этой ветки**, не переписывать A1-405 и не коммитить в main. GitHub HEAD сверять перед работой.
**Installed owner test APK:** `24025567`, build commit `0c853dac6f24f18ee9aded19f1fdd73a87f9db08`, [Actions #50064999059](https://github.com/manufact-test/nomusic/actions/runs/50064999059); подпись и UPDATE_EXISTING PASS, но Start/Stop FAIL.
**Предыдущая owner-positive:** 24025565. **Protected audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Подпись сертификата `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Новая APK строго `versionCode >24025567`.

## Owner-confirmed: НЕ СЛОМАТЬ

- A1-407 P1 **PASS на HONOR 50**: одна WebView-панель при C↔шторка, стабильные элементы без прыжков, кнопки «Загрузить» / «Предложить» в уведомлении, обычная работа подмены.
- Оранжевая `stream-warning` плашка **удалена в source после owner теста**, как и ошибочные UI названия («Готов для новых треков», «Источник подтверждён»). **Это не выпущено отдельной APK**. Не возвращать баннеры или новые пользовательские режимы.
- **A1-408 P0 OPEN:** Stop = только revoke grants, текущая слышимая версия CELIKOM не меняется. Start получает signed grant, `playFromMediaId` dispatch проходит, но нет fresh source proof; в одном случае UI `revision=1→2` приводит к вероятному бесшумному сбросу `ownerPublisherStartAttempt`, а верхняя строка застревает «Включаем…».

**Новая owner диагностика:** `CELIKOM-A1-Diagnostics-1797517396501.txt`, строки 456 Stop, 564/580/601 Start auth/grant, 605–607 reselect, 628–632 смена revision, 969–970 нет свежего аудио proof. Сырой файл не публиковать. В полном ТЗ уже есть доказательная выжимка и методы Java с адресами.

**Механизм исправления:** terminal завершение Start при same-song revision churn и настоящий re-open/rebind источника действующего оригинального проигрывателя, чтобы **Stop реально выбрал original, Start реально выбрал CELIKOM** при прежней позиции. Не искусственно «ломать патч», не вызывать голый Player.stop/stop Yandex. До доказанного source/period/position NO_GO.

**Запреты:** не трогать Chrome, сервер, каталог, Account/Passport, A1-405, package/signature, прежние P1; не удалять приложение/данные, не возвращать «Вернуть оригинал», не выкладывать публично. При необходимости меняй аудиоконтракт только узко и доказательно; тесты и source compile обязательны. Только после корректной реализации одна подписанная private UPDATE_EXISTING APK; отдать владельцу **не ZIP, а прямой APK**, и только после проверки ссылки/файла. Финальный PASS — слышимая проверка на HONOR 50.

## Исторические документы

- [A1-407 owner remediations](A1-407-IMPLEMENTATION-STATUS-20261217.md) — P1 реализованы/приняты, acoustic P0 не выполнен.
- [A1-407 rejection spec](A1-407-24025566-HONOR50-OWNER-REJECTION-REMEDIATION-SPEC-20261217.md) — анализ 24025566.
- [A1-406 implementation spec](A1-406-MOBILE-START-STOP-IMPLEMENTATION-SPEC-20261217.md) — историческое A1-406, пользователь отверг его реализацию.
- [A1-405 audio/status regression history](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md) — что нельзя повторять.
