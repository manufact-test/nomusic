> **АКТУАЛЬНОСТЬ:** этот файл сохраняет подробную историю A1-571. Текущая точка работы — **A1-572: приватная APK 100.40 / 24025668 собрана, ожидается свежая HONOR 50 runtime-диагностика**. Сначала читать [A1-572 runtime handoff](CELIKOM-A1-572-10040-HONOR50-RUNTIME-VALIDATION-HANDOFF-20261227.md) и `docs/android/NEXT-CHAT.md`. Не использовать старые разделы ниже как текущее задание; новые правки запрещены до свежей диагностики и указания владельца.

---

# CELIKOM — A1-571: 100.40 — зависает отправка предложения/версии из-за transient ID-B proof

**Дата:** 27.12.2026. **Репозиторий:** `manufact-test/nomusic`. **Единственная рабочая ветка:** `main`.
**HEAD до этого документа:** `7397bcb07fb7094620bad02655b1bef611d228ad`. Перед любой работой обязательно получить фактический текущий HEAD `main`.

## 0.1. Отдельная авторизация владельца и приватная пересборка A1-571 — 27.12.2026

Исходный запрет на APK в разделе 0 действовал до отдельного распоряжения. После завершения source-only правки владелец явно приказал выпустить APK. Выпущена только приватная owner-test пересборка:

- Run [52098931334 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52098931334), artifact `17972272453`.
- APK `CELIKOM-A1-497-24025668-UPDATE-CENTER-OWNER-CANDIDATE.apk`, internal 100.40 / Android `24025668`, package `pro.celikom.yandex.nativeclonelab`.
- APK size **72 630 310 bytes**, SHA-256 `1868b02cbc483d45599b4d013fdd512d3ebbf1ec88a7579690a7d7afcbd707cc`.
- Source snapshot: `7486c9365537e888e5ae88d5f229dfc94428225b`; owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Mode `UPDATE_EXISTING`; first install запрещён; `product_release=false`. Public Stable 100.31 / 24025659 не менялась. Нет OTA, Floki, сайта или public publication.
- CI: exact-scope/prebuild, module build, ID-A/WebPanel/ID-B regressions, pure-Java tests, package and signer verification — PASS. Runtime/audio на HONOR 50 не проверены (`native_runtime_tested=false`, `audio_tested=false`).
- Установка: поверх уже установленной CELIKOM 100.40; не удалять приложение и не очищать данные. После теста Suggest/Upload прислать новый diagnostic TXT.

## 0.2. HONOR 50 runtime diagnosis → A1-572 source correction — 27.12.2026

The A1-571 100.40 APK did not complete Suggest submission on the owner phone. The diagnostic `CELIKOM-A1-Diagnostics-1798370354330.txt` and screenshot show:

- Suggest entered `ADMIN_IDB_RESOLUTION / BOUNDED_WAIT` and ended `STALE_IDENTITY` after ~19.864 s. No administrative POST was reached.
- The exact ID-B for «А мы на любовь гадали» was present: `114056472`, confirmed by A1-562 signed same-read and A1-513 exact selected MediaItem.
- The A1-562 read join stores owner-selected SLOT_B holder; the A1-513 proof stores renderer Period. A1-571 incorrectly compared `owner[7]` and the read-join holder against renderer Period, so the transient proof latch rejected valid evidence. The player then changed to a new song/revision, and the existing stale-identity guard correctly cancelled the old request.
- Actual source correction commit: `a4bac0dbba128e5cee214d049282e48c656ab979`. `A1512IdBJoin.periodOrHolder` keeps owner holder and renderer Period semantics separate; capture and revalidation retain the exact A1-513 Period binding. Follow-up test-only commit: `706c201dde13d2fcde8b795f8cb7f66c65bdaf0a`.
- Suggest UI no longer shows the misleading separate «Проверяем публичный ID песни…» panel. It uses button-level «Отправляем…» and displays a result card only after server-confirmed `track_request_submitted`; stale callbacks from a different song identity are ignored.
- PASS: A1-506 UI regressions `52102068088`; A1-571 private/protected source validation `52102068015`; A1-562 source/JVM regressions `52102068054`. Full A1-511 source compile/JVM run `52102068016` was still running when recorded.
- New APK is not yet built in this section. Any replacement must remain private 100.40 / `24025668`, same owner signer, `UPDATE_EXISTING`; no Stable/OTA/Floki/publication.

## 0. Немедленное задание следующему чату

Это уже выданное владельцем задание на узкую source-only правку. Не начинать новый общий аудит CELIKOM и не возвращаться к старым тестам первой песни.

1. Прочитать этот документ, `docs/android/NEXT-CHAT.md`, A1-569/A1-570, A1-566, A1-563, A1-562, исходные документы A1-508/A1-512/A1-513, `docs/api/TRACK-CONTRIBUTION-STATE.md`, Android version/rollback ledger и стандартную процедуру релиза.
2. Перепроверить текущий HEAD `main` и прочитать фактический код перечисленных ниже классов. Не полагаться только на этот диагноз: подтвердить каждый вывод в актуальном коде.
3. Исправить только Android-путь получения уже доказанного ID-B для административной отправки предложения/версии и обратную связь кнопки. Добавить регрессионные тесты. Предпочитать минимальную правку; не перестраивать архитектуру.
4. Сохранить строгие ID-A/action gates и точные критерии A1-512/A1-513. Если ID-A для текущего действия перестал быть действительным, отправка обязана отмениться. Нельзя «лечить» это ослаблением проверок.
5. Работать только в `main`. После минимальной правки выполнить source-only проверки, проверить полный diff и сообщить результат. **На момент первоначальной передачи APK была запрещена без отдельного указания. Позднее владелец выдал такое указание; см. раздел 0.1. Новую версию/versionCode, Stable, OTA, Floki и public publication это не разрешает.**
6. Не просить владельца повторно прислать этот TXT или скриншот. Новая диагностика уже приложена и должна быть единственным источником для этого разбора.

## 1. Текущий релизный baseline

- Последняя частная APK для HONOR 50: **100.40 / versionCode `24025668`**, пакет `pro.celikom.yandex.nativeclonelab`, режим `UPDATE_EXISTING`, signer владельца сохранён.
- Последняя сборка: A1-571 private rebuild, source snapshot `7486c9365537e888e5ae88d5f229dfc94428225b`; run `52098931334`, artifact `17972272453`. APK SHA-256: `1868b02cbc483d45599b4d013fdd512d3ebbf1ec88a7579690a7d7afcbd707cc`. Предыдущая сборка A1-570 — историческая.
- Публичная Stable остаётся **100.31 / `24025659`**. Не менять.
- Предыдущая A1-571 APK на HONOR 50 не выполнила административную отправку; причина зафиксирована в разделе 0.2. Новая A1-572 correction APK собрана, но её runtime на HONOR 50 ещё не проверен.
- Владелец разрешил только приватную пересборку того же 100.40 / `24025668` для `UPDATE_EXISTING`. Это не разрешает новый versionCode, Stable, OTA, Floki, сайт или production publication.

## 2. Единственный диагностический источник

Файл: **`CELIKOM-A1-Diagnostics-1798365844918.txt`** (432 181 байт, создан 27.12.2026).

Это TXT, не скриншот. Не использовать старые изображения и не повторять старые разборы A1-562/первой песни 100.38.

### 2.1. Что доказано по ID-B

Для текущей песни **«А мы на любовь гадали» — Татем** диагностика содержит точное доказательство публичного ID-B:

- ID-B: **`143534969`**.
- A1-513: `seq=1`, `outcome=EXACT`, `idb_complete=YES`, `issuer_exact=YES`, `fileinfo_issuer_id=143534969`, `proof=EXACT_PERIOD_SOURCE_TRACK_CHILD_PREPARED_DATASOURCE_FILEINFO_ORIGINAL_SETTER_ID_MATCH`, `observed_at_ms=1162706077`.
- В этом же точном событии: Period `969C414`, Source `73EC4BD`, Track `CD98AB2`, Wrapper `1373929`, Album `88E7A03`, DataSource `F7EA46B`, setter epoch `2`.
- Уже через **2 мс**, `observed_at_ms=1162706079`, A1-513 `seq=2` сообщает `SELECTED_MEDIAITEM_UNAVAILABLE`. Следующие проверки того же Period также не получают selected MediaItem.
- A1-562 отдельно подтверждает signed original Source/Track ID-B `143534969` с теми же Source/Track/DataSource и setter epoch `2` (положительные события около `1162706017` и `1162706209`).

Вывод: точный ID-B существует и доказывается. Но selected MediaItem доступен очень короткое время; последующее чтение часто уже не может получить его. Нельзя трактовать `SELECTED_MEDIAITEM_UNAVAILABLE` после точного положительного события как доказательство, что предыдущего proof не было.

### 2.2. Что доказано по административной отправке

- В `ADMIN_IDB_RESOLUTION` есть два запуска `corr=10`, оба привязаны к revision `1`, owner epoch `1`, state sequence `10`.
- Первый запуск начался около `1162666283`; второй — около `1162694323`.
- Они завершились `FAILED / STALE_IDENTITY`: один через `11 833 мс` (`elapsed_ms=1162706156`), второй через `39 940 мс` (`elapsed_ms=1162706223`).
- Между началом ожидания и появлением точного ID-B состояние NativeCurrentSong перешло на revision `2` / state sequence `14`. Старый запрос, закреплённый за revision `1`, закономерно стал stale.
- Позже появился новый запуск `corr=18`, revision `2`, state sequence `18`, `ADMIN_IDB_RESOLUTION STARTED` около `1162708375`.
- На момент экспорта диагностики этот третий запуск ещё не имел `READY` или `FAILED`: экспорт произошёл примерно через **7,9 секунды** после его старта. Это не доказательство завершившегося timeout.
- В конце окна экспорта есть `OWNER_EXPORT_SNAPSHOT WAITING` с причиной `NO_EXACT_PUBLISHER_TRACK_ID`. Ранее в revision `2` был отдельный `WINDOW_IDENTITY_AUDIT / EXACT_TRACK_ID`, но наличие ID-A не сохранялось непрерывно. Следовательно, нельзя считать ID-A действительным для отправки только по более раннему событию.
- Есть `A1_481_ADMIN_UI / BUTTON_VISIBLE / SERVER_VERIFIED` и запуски `ADMIN_IDB_RESOLUTION`. Значит, native-путь административной отправки действительно запускался; это не просто отсутствующий click listener.
- Успешная отправка предложения/загрузки и успешный POST в этой диагностике **не доказаны**. Не объявлять сбой сервера: до подтверждённого ID-B запрос не должен доходить до POST.

### 2.3. Почему пользователь видит «нажал — ничего не произошло»

- `NativeIdBSubmissionWait` ждёт до **45 секунд**, повторяя попытку каждые **250 мс**.
- Внутренний `NativeIdBCurrentSongIdentity` имеет собственный интервал повторного захвата **1000 мс**.
- При этом exact selected MediaItem в диагностике доступен около **2 мс**. Обычный polling раз в секунду может пропустить это окно.
- После получения ID-B текущая проверка актуальности снова вызывает resolver. `NativeIdBCurrentSongIdentity` проверяет proof повторным захватом и сравнением `sameProof`; сравнение требует тот же объект MediaItem. Если MediaItem уже недоступен, ранее полученный proof может быть отброшен.
- Дополнительно `resolveContributionIdForSubmit` закрепляет запрос за исходным snapshot/revision. `isCurrentContributionSubmission` требует тот же snapshot, revision, owner epoch и account scope. При реальном изменении состояния старый запрос завершается `STALE_IDENTITY`. Эту защиту нельзя убирать.
- В JS-обработчике Suggest на время ожидания выставляется `suggestionSubmitting=true`, очищается текст ошибки и кнопка становится disabled/`aria-busy`. Видимого сообщения «проверяем ID песни» на период ожидания нет. Поэтому ожидание до 45 секунд выглядит как отсутствие реакции.

## 3. Точные места кода для проверки

Проверить актуальную версию каждого файла в `main` до изменения:

- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeIdBSubmissionWait.java` — bounded wait, 45 000 мс / 250 мс.
- `.../NativeIdBCurrentSongIdentity.java` — `currentId`, `Proof.matches`, `Proof.sameProof`, weak references и повторная проверка `isCurrent`.
- `.../NativeCelikomBackgroundPresence.java` — `resolveContributionIdForSubmit`, `isCurrentContributionSubmission`, `scheduleContributionWarm`.
- `.../NativeCelikomWebPanel.java` — Java `case suggest`, `case upload-submit`, callbacks `send("suggest", ...)` / `send("upload", ...)` и JS `suggestionSubmitting`.
- `.../ExitCallsiteWitness.java` — существующие read-only `captureCurrentIdBContributionProof` и `isCurrentIdBContributionProof`; проверить, где уже доступен точный A1-512/A1-513 proof.
- `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeIdBSubmissionWaitTest.java`.
- `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeIdBCurrentSongIdentityTest.java`.

## 4. Что именно нужно исправить

### A. Получение и срок жизни ID-B proof

1. Не пытаться бесконечно ловить короткоживущий selected MediaItem polling-ом. Проверить, можно ли использовать уже полученный точный A1-512/A1-513 proof в момент его появления и передать его в ограниченный submission-scoped latch/cache.
2. Если нужен latch, он должен хранить **только уже полностью доказанный** public ID-B вместе с точными Source/Period/Track/Wrapper/Album/DataSource/setter epoch и контекстом owner/revision/account. Никаких candidate ID, MediaSession ID, publisherTrackId/ID-A, title/artist или соседних элементов.
3. Повторная проверка после захвата должна подтверждать актуальность сохранённого source identity и контекста, а не требовать, чтобы исчезающий selected MediaItem был повторно получен тем же callback. Не ослаблять сами критерии A1-512/A1-513.
4. Срок жизни proof должен быть ограничен одной административной отправкой и текущей идентичностью. Немедленно аннулировать его при смене реального Source/Track/Period/DataSource, owner epoch, account/session scope или текущего ID-A action snapshot.
5. Не добавлять новых player/renderer/decoder/audio observers и не вмешиваться в обработку звука. Использовать уже существующие read-only доказательства; если безопасно подключить latch без нового аудио-хука нельзя — остановиться и описать ограничение, а не обходить его.

### B. Сохранить ID-A и все исходные action gates

1. Не менять `isCurrentContributionSubmission` так, чтобы запрос revision `1` автоматически продолжался на revision `2`.
2. Не переносить proof с новой ревизии на старый action. Не подменять старый ID-A новым ID-B.
3. Перед POST оставить действующими все исходные проверки `publisherForAction`, `matchesPublisherForAction`, `songState.same`, `canSuggestWindow`, `canUploadWindow`, owner/account, grants, rights, file identity и duration. Проверить их до отправки и в существующих request guards.
4. Если текущий ID-A snapshot/revision больше не совпадает с закреплённым действием или exact publisherTrackId отсутствует — **не отправлять POST**. Вернуть явный `track_changed`/`idb_unavailable` по фактической причине, разблокировать кнопку и разрешить пользователю повторить действие после обновления текущей песни.
5. Для успешного POST использовать только точный публичный ID-B. Fallback на короткий ID-A запрещён.

### C. Видимая реакция кнопки и завершение ожидания

1. Сразу после нажатия Suggest показывать видимый текст ожидания, например «Проверяем публичный ID песни…». Одного disabled/`aria-busy` недостаточно.
2. При READY показать/передать результат обычным существующим путём и выполнить POST ровно один раз.
3. При stale identity, timeout, invalid ID, недоступной очереди или другой ошибке показать понятную причину, очистить busy/submitting и снова разрешить повторную попытку, если исходные ID-A gates позволяют её выполнить.
4. Не оставлять кнопку навсегда disabled. Защитить от двойного нажатия и повторного POST.
5. Для Upload сохранить выбранный файл при временной недоступности ID-B. Не менять подтверждение прав, preflight, file identity и длительность. Показать отдельное состояние ожидания ID-B после подготовки файла.

## 5. Обязательные регрессионные тесты и критерии приёмки

1. **Proof доступен один раз:** тест получает полный exact A1-512/A1-513 proof, затем следующий selected MediaItem read возвращает unavailable. При неизменных Source/Track/Period/DataSource/setter epoch, owner, account и исходном ID-A action snapshot submission должен использовать уже сохранённый exact ID-B, не требуя повторного MediaItem.
2. **Реальная смена песни:** если меняется текущий ID-A snapshot/revision, Source/Track/Period/DataSource или owner/account, старое действие отменяется. Никакого POST и никакого fallback.
3. **ID-A отсутствует:** даже при наличии ID-B proof POST запрещён, если существующий ID-A action gate не подтверждает текущую песню. UI показывает понятную ошибку и разблокирует действие.
4. **Повторная проверка proof:** доказанный ID-B не теряется только из-за того, что selected MediaItem перестал быть доступен повторно; но смена любого привязанного source identity немедленно аннулирует proof.
5. **Wait:** тесты READY, timeout, stale song, account/owner change, invalid ID, queue unavailable и однократное завершение callback. Проверить, что нет второго POST.
6. **UI:** во время ожидания есть видимый текст; при каждом терминальном результате кнопка выходит из busy; ошибка не исчезает молча. Двойной тап не создаёт две заявки.
7. **Upload:** выбранный файл сохраняется при ID-B unavailable/stale; rights, file identity и duration gates остаются прежними.
8. Прогнать существующие ID-A, A1-512/A1-513, A1-563 WebPanel/JVM и source-only suites. Все проверки защиты должны оставаться включёнными.

**Успех:** на стабильном действительном ID-A action snapshot уже доказанный ID-B `143534969` может быть использован без повторного чтения исчезающего MediaItem; при реальной смене ID-A/песни действие безопасно отменяется с понятным сообщением. Никакого POST с ID-A вместо ID-B.

## 6. Категорически запрещено менять

- **ID-A и текущую песню:** `NativeCurrentSong`, `NativeWindowSongPresence`, Snapshot/revision semantics, publisherTrackId, `publisherForAction`, `matchesPublisherForAction`, `songState.same`, `canSuggestWindow`, `canUploadWindow`, текущую детекцию/сопоставление песни, action gates и разрешения.
- **Аудиоядро и playback:** GOLDEN `24025620`, ExoPlayer/Media3, MediaSource/MediaPeriod/DataSource, FileInfo production semantics/strict flow, Cipher, Decoder, PCM, AudioTrack, routing, очередь, подмена, Start/Stop и «Моя волна».
- **A1-512/A1-513 proof criteria:** нельзя снижать строгость exact Source/Track/Period/DataSource/issuer join; нельзя принимать `MATCH`, title/artist, MediaSession ID или candidate ID за proof.
- **Остальные продукты:** backend/API/БД/admin, Windows, Chrome extension, сайт/CMS, Floki, OTA/Update Center, подпись/сертификаты/secrets, first-install/A1-514.
- **Релизы:** не менять Stable `100.31 / 24025659`; не выпускать APK/versionCode, не собирать owner-private APK, не публиковать OTA/Floki/сайт без отдельного поручения.
- **Git:** только `main`; без новых веток, force push и постороннего рефакторинга. Не загружать диагностический TXT, его содержимое, session/account identifiers или сырые пользовательские данные в GitHub.

## 7. Итоговый формат отчёта следующего чата

- Что именно в коде вызывало пропуск/отбрасывание proof и почему это подтверждается диагностикой.
- Какие минимальные файлы изменены и почему каждый из них входит в scope.
- Какие тесты добавлены и результаты source-only проверок.
- Подтверждение, что ID-A/action gates, A1-512/A1-513 критерии, аудиоядро и остальные продукты не менялись.
- Отдельно указать, что APK не собиралась и публикаций не было.
- После отчёта остановиться и ждать владельца. Не начинать следующий этап самостоятельно.
