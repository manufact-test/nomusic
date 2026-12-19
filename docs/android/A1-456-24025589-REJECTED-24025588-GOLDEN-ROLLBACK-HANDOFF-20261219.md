# A1-456 — ВЛАДЕЛЕЦ ОТКЛОНИЛ 24025589. ЗАМОРОЖЕН ПОЛНЫЙ GOLDEN 24025588

**Решение владельца 19.12.2026 (имеет приоритет над старыми обещаниями/PASS):** подписанная APK `24025589` — НЕУДАЧНАЯ, не считать её эталоном и не наращивать патчи сверху. APK `24025588` с исправленным мобильным интерфейсом и подтверждённой владельцем обычной подменой — **последняя рабочая / GOLDEN**. Её **исходное дерево, сборочные инструкции, тесты, версия, APK и provenance** должны быть восстановимы полностью. Не путать `24025588` с `24025587`, `24025586`, `24025585` или исходной v65.

## 1. Реально сохранённый полный baseline

- Репозиторий: `manufact-test/nomusic`.
- **Отдельная неизменяемая по договорённости ветка**: [`recovery/android-a1-v24025588-golden-source-20261219`](https://github.com/manufact-test/nomusic/tree/recovery/android-a1-v24025588-golden-source-20261219). **Не коммитить в неё и не двигать ref.**
- **Точный Git commit, с которого собрана доставленная APK 24025588:** `09d8a1e3c445b060bcab94e392a094c506823627`. Проверено, что recovery branch HEAD равен именно ему.
- **Точное Git tree**: `96882028367d6689146ec28aa3fea1199db49713`. Проверено по обоим коммитам. Этот Git tree включает всё дерево репозитория на момент сборки, не только три Java-файла.
- Оригинальный owner-private x64 [build #50403555740](https://github.com/manufact-test/nomusic/actions/runs/50403555740): **SUCCESS**, `head_sha=09d8a1e3...`. Original MySQL/JS/JVM/HTTP [#50403377540](https://github.com/manufact-test/nomusic/actions/runs/50403377540): **SUCCESS** (CI не равен phone-аудио-тесту).
- Подлинный файл `CELIKOM-A1-MAIN-24025588-UI-P0-OPEN.apk` **снова проверен**: 72 179 692 bytes, **SHA256** `3b3366f36adedb1fbee5533844e195fd4bf8b0bb25905fb7f459e6f773955d2d`. Package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` (выпуск удостоверен исходным CI).
- Приватный backup ZIP с **оригинальной signed APK + MANIFEST.json + инструкцией восстановления**: `CELIKOM-A1-GOLDEN-24025588-RESTORE-20261219.zip`, SHA256 `8b2f991bd3123f388dd313a4b48eb1244dce0949b07d126a26af70ef3280aa06`. Проверен hash APK внутри ZIP. **Постоянная приватная библиотека владельца**: `/CELIKOM/Android/CELIKOM-A1-GOLDEN-24025588-RESTORE-20261219.zip`, Library file ID `libfile_82c7978a3c408191b40e5ea36d683411` — [папка](https://chatgpt.com/library/d/6ae37a5c106c8191a8c9b8a20c21eb35). В GitHub/public releases/Artifacts голый APK не класть.
- Зависимости **оригинальной повторной сборки** из замороженного workflow: закреплённый XAPK `yandex-music-2025-10-4-120-1gpr.xapk`, SHA256 `8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053`, draft release `a1-yandex-2025-gpr-private-test` (ID 442137464); SDK build-tools 35.0.0; persistent owner-keystore GitHub Actions secrets. **Не удалять pinned XAPK и signer secrets.** Они остаются внешними зависимостями, одного Git commit для нового подписанного билда недостаточно.

## 2. Как сделать ПОЛНЫЙ откат без частично оставшихся P0-правок

**Не откатывать отдельные классы; не делать обратный cherry-pick; не начинать с HEAD отклонённой main ветки.** Начать новую рабочую/восстановительную ветку **непосредственно от exact 24025588 commit**, сверить tree SHA; восстановить ВСЕ исходники, Java module, assets, tests, CI workflow и конфигурацию от него. Отложить любые UI/p0 изменения до верификации pristine baseline.

1. Для исходного состояния достаточно frozen Git commit/branch; для установки исходного бинарника — отдельный приватный ZIP из Library. Сверить SHA256 APK.
2. **После установленной 24025589 нельзя установить 24025588 поверх обычным способом:** Android блокирует downgrade `versionCode`. Для сохранения данных требуется пересобрать **то же дерево golden** с единственной минимальной корректировкой номера `versionCode > 24025589` (например, `24025590`, если он свободен) и связанных текстовых build labels; никакого кода 24025589/P0. Подписывать **тем же** persistent сертификатом. По diff убедиться, что аудио, интерфейс, зависимости и сборочные шаги полностью соответствуют golden. После сборки verify APK hash, package, signer и version, затем UPDATE_EXISTING.
3. Старую 24025588 APK можно ставить после удаления нынешней версии, **но удаление стирает данные** — не предлагать как незаметный downgrade. `adb install -d` не считать универсальным безопасным решением для release APK.
4. Production backend/состояние БД/Chrome/Windows не откатываются вместе с Android Git tree. Server payment был не развёрнут по A1-444; не деплоить сервер ради этой задачи.
5. Нынешняя `integration/android-a1-main-app-fixes-20261219` остаётся **историей провального 24025589**, но **не** рабочим базисом. Удалять историю/ломать публичный репозиторий не нужно.

## 3. Что не прошло на HONOR 50 в 24025589

- Владелец: Stop → уже открытая CELIKOM-версия может доиграть, потом оригинал; Start → зелёный статус, но на последующих песнях **нет звучащей подмены**. Ручная проверка слухом — **FAIL**, независимо от CI.
- Скриншот: песня **«Ау — 10AGE, Ramil'»**, UI «Режим включён», «Версия песни CELIKOM ещё не загружена» и активные кнопки, хотя владелец говорит, что версия существует. В логах имена/ID обезличены: **нельзя привязать конкретный digest/все NONE к «Ау» только по логу**, не угадывать.
- Приватный исходный owner TXT `CELIKOM-A1-Diagnostics-1797670803862.txt` (в чате владельца, **не публиковать raw в GitHub**): `WINDOW_BUILD_VERSION=V24025589`, `CUSTOMER_PUBLISHER_TRANSPORT;STOP;NEXT_TRACK_ONLY_PLAYER_UNTOUCHED` (стр.470), `START;EXACT_CURRENT_RESELECT_IF_VERIFIED` (1117), `START_GRANT_WAIT=GRANT_READY` (1150), `START_FRESH_RELOAD=REPREPARE_REQUESTED` (1154), `PLAYER_CONTROL=PLAY_FROM_MEDIA_ID` (1156). **Подписанный доступ и callback-команда ≠ новый выбранный звуковой источник**.
- Сводка в retained TXT: `MAINLINE_AUDIT_CORE;DTO_PATCH_0...FIRST_PASSTHROUGH_0` (~1596); многократные `FILEINFO_BIND=NO_MATCH/STRICT_JOIN_STALE`, `RESPONSE_GRANT=OWNER_DISABLED` при Stop, `FIRST_OPEN_URI_UNAVAILABLE/SOURCE_ALREADY_OPEN_ATTEMPTED/ORIGINAL_URL_NO_EXACT_MATCH`. Журнал ограничен prefix/tail, отсутствие отдельного события в нём не абсолютное доказательство, но **фактический звук уже отвергнут владельцем**.
- В status-only trace: metadata `UNKNOWN` → затем `WINDOW_EXACT_RESULT=NONE`, `WINDOW_MATCHED_ID=VERIFIED`, `WINDOW_STATUS_PAYLOAD=NONE` (rev8: ~1083–1112; rev9: ~1204–1231; rev11: ~1377–1404). `VERIFIED` подтверждает статус запрошенного ID, **не обязательное совпадение ID с реально звучащей редакцией**. Ложные NONE — исторически известная A1-405 проблема, **не утверждать без причинного доказательства, что именно Stop/Start их впервые создал**.
- В main code `NativeCelikomWebPanel` зелёный «Режим включён» берёт `control.enabled()`, а не акустический выбор; не называть его подтверждённым запуском.
- **Stop не обязан прерывать текущую песню**: по согласованному продукту он запрещает CELIKOM для будущих источников. То, что текущий уже открытый поток доигрывает, само по себе **не баг**. Баг — после Start не вернулась слышимая одобренная CELIKOM-версия.
- **НЕ ПРИНИМАТЬ 24025589 ПО ТЕСТАМ:** сборка [#50467224223](https://github.com/manufact-test/nomusic/actions/runs/50467224223) была CI SUCCESS, но телефон owner FAIL.

## 4. Исследование: уже сделано, нельзя тупо повторять

**Сначала обязательно прочитать старые документы и восстановить полную историю:**

1. [A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md) — **основная летопись** статусов, аудио, восстановлений, регрессий, недопустимых shortcut. Развёрнутое исправление false NONE проверялось много раз!
2. [A1-405-24025564-READONLY-CAUSE-AND-SAFETY-BOUNDARY-20261217.md](A1-405-24025564-READONLY-CAUSE-AND-SAFETY-BOUNDARY-20261217.md) и [A1-405-OWNER-24025564-FALSE-NONE-EVIDENCE-20261217.md](A1-405-OWNER-24025564-FALSE-NONE-EVIDENCE-20261217.md) — metadata NOT_INDEXED → numeric fallback → `NONE` для **чужого издания** уже известен. Выполнены read-only SQL, варианты UI/каталога; нельзя просто ещё раз «сверить ID» и объявить починку. Не путать настоящую отсутствующую My Wave песню с неверным ID уже загруженной версии.
3. [A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md](A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md) — exact Publisher ID, metadata resolver, status alias index (резерв, **не авторизован без подтверждения**). Не придумывать новый matcher на основании одного скрина.
4. [A1-405-RECOVERY-24025559-ROLLBACK-STATUS-ONLY-20261216.md](A1-405-RECOVERY-24025559-ROLLBACK-STATUS-ONLY-20261216.md) — исторический **частичный откат, не вернувший звук**. На этот раз только exact golden whole tree.
5. [A1-436-24025585-HONOR50-OWNER-AUDIO-OBSERVED-STOP-START-FORENSICS-20261218.md](A1-436-24025585-HONOR50-OWNER-AUDIO-OBSERVED-STOP-START-FORENSICS-20261218.md) — старый reselect/start на v65: `REPREPARE_REQUESTED` уже был и не доказал источник; старый Player.stop/pause ломал UX.
6. [A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md](A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md) — Stop-era prefetch original, fresh grant after Start ≠ DTO_PATCH/exo decoder/new selection.
7. [A1-438-THREE-SOURCE-STRATEGIES-ITERATIVE-RESEARCH-20261218.md](A1-438-THREE-SOURCE-STRATEGIES-ITERATIVE-RESEARCH-20261218.md) — **три уже согласованные стратегии**, old A1-413–A1-427 попытки и список запретов. Вариант 1 current source readiness, 2 dual candidates, 3 controlled future-source replacement; V1/V2 уже source-level исследованы и не дали достаточного безопасного proof.
8. [A1-P0-STOP-START-EXPERIMENTAL-IMPLEMENTATION-HANDOFF-20261219.md](https://github.com/manufact-test/nomusic/blob/experiment/android-a1-stop-start-p0-20261219/docs/android/A1-P0-STOP-START-EXPERIMENTAL-IMPLEMENTATION-HANDOFF-20261219.md) — experimental P0 reselect, влит в 24025589, **отвергнут телефоном**. Не возвращаться к тому же `MediaSession.playFromMediaId` под новым названием без нового причинного доказательства.
9. [A1-MAIN-UI-NEXT-CHAT-HANDOFF-20261219.md](A1-MAIN-UI-NEXT-CHAT-HANDOFF-20261219.md) — полное UI-решение владельца; baseline 24025588 подтверждён по обычному звучанию/формам.
10. [NEXT-CHAT.md](NEXT-CHAT.md), [A1-PARALLEL-MAIN-AND-P0-WORKSTREAMS-20261219.md](A1-PARALLEL-MAIN-AND-P0-WORKSTREAMS-20261219.md) — историческая архитектура; если текст противоречит этому A1-456, **A1-456 актуальнее**.

## 5. Что реально изменилось между GOLDEN 24025588 и отвергнутой 24025589

Проверенное Git compare [`09d8a1e3...aa027a7c`](https://github.com/manufact-test/nomusic/compare/09d8a1e3c445b060bcab94e392a094c506823627...aa027a7c3acee347eaa5ef59d5f61ead49234023): **13 коммитов, 14 файлов**. Из runtime: `ExitCallsiteWitness.java`, `NativePublisherTransport.java`, добавленные `NativeP0StartReloadCausalGate.java`, `NativeOriginalFileInfoUrlOpenWitness.java`, изменённый `CelikoFileInfoResponsePatcher.java`; UI `NativeCelikomWebPanel.java` — **только удаление серой подсказки в техподдержке**, полезная отдельная правка. Ещё обновились workflows, P0 tests и документация. **Не считать «откатили три класса» эквивалентом exact tree rollback**.

## 6. Следующему главному чату: задача и правила

1. **Начать с exact GOLDEN branch/commit** в новой feature ветке, frozen backup не двигать. Изучить **все** разделы 4 и 5; восстановить уже испробованные решения, отметив исключённые подходы. Не выдавать повторную сверку ID/общий план за исправление.
2. Разделить **работоспособную обычную подмену**, **Stop→Start акустическую P0**, **status-only false NONE**. Внутренние подписанные гранты и UI `enabled` не равны слышимому источнику. Избегать разрастания новых эвристик, blind retries, player.stop/seek/failed codec/late DTO mutation или ослабления origin/entitlement.
3. **Уточнить по реальному коду и проверяемым тестам** новую причинную границу, которую не решили прежние A1-405/413–427/436/438/эксперимент 24025589; исправлять только её. Сохранить private APK and traces, не публиковать сырой диагностический TXT или подпись.
4. Сохранить в новом рабочем билде успешную мелкую UI-правку из rejected v89 — убрать подсказку «Песня и техническая диагностика приложатся автоматически. Ответ по почте не требуется.» — **отдельным минимальным diff** после baseline verification.
5. Source/test gates+компиляция, один приватный signed UPDATE_EXISTING APK с **versionCode > 24025589**, старым package и cert SHA. Только после устной проверки владельцем на HONOR 50 считать Stop/Start реально исправленным. Если архитектурная проверка провалилась — не тратить новую APK просто на «ещё логов», опираясь на старую диагностику.
6. Обновить эту передачу и историю только с **реальными** результатами, коммитами, тестами и номером private APK. Никаких обещаний «всё починено» по CI.

**Владелец сейчас просил только GOLDEN backup, документы и передачу — новых code/audio fixes, branch reset и APK в A1-456 НЕ ДЕЛАЛИ.**
