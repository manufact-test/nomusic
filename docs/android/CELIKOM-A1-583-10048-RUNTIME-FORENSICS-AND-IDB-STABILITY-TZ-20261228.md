# CELIKOM — A1-583 / 28.12.2026
# АНАЛИЗ HONOR 50 / 100.48 И ПОЛНОЕ ТЕХНИЧЕСКОЕ ЗАДАНИЕ НА СТАБИЛИЗАЦИЮ ID-B / SUGGEST

**Статус:** исходная приватная APK 100.48 / versionCode 24025676 успешно собрана (source commit `821c6f82883c7c4dff181d235f7c4bdf2ef8c947`), но **runtime FAIL / НЕ ПРИНИМАТЬ** по нестабильному ID-B и статусу Suggest. Это ТЗ для следующего рабочего цикла, **не акт выполнения исправления**. Новая APK пока не собиралась. Задача следующего чата: реализовать, проверить и собрать **одну новую приватную UPDATE_EXISTING APK**, затем передать её владельцу для проверки на HONOR 50. Публичный релиз без runtime-подтверждения запрещён.

**Входные данные:** пользовательский TXT `CELIKOM-A1-Diagnostics-1798444287129.txt` от 28.12.2026 (~1 018 693 символа, 4 446 строк); Android подтверждает `WINDOW_BUILD_VERSION=V24025676`. Скриншот/описание владельца: «Нахуй» чаще подсвечена корректно; следующие песни определяются через одну; повторное возвращение к ранее успешной песне даёт то успех, то UNKNOWN. Проверка проводилась БЕЗ VPN. Диагностический TXT только в разговоре владельца; **не коммитить сырой лог** без проверки на секреты. Этого отчёта достаточно для воспроизведения первичных причин и написания регрессий.

## 1. Доказанные факты (НЕ смешивать с гипотезами)

- `CELIKOM_SONG_STATUS_TRACE`: **84× `IDB_PRESENCE_ID_RESOLVE=UNAVAILABLE/NO_EXACT_IDB_PROOF`**, затем **84× `IDB_PRESENCE_GET=SKIPPED/CURRENT_IDB_NULL`**. Это 84 попытки/события, **не 84 уникальные песни**.
- **8× `IDB_PRESENCE_GET=STARTED`**; точный ID-B иногда находится: **10× `IDB_PRESENCE_ID_RESOLVE=READY/A1513_STATUS_ONLY_IDB`**, **5× `READY/EXACT_IDB_PROOF`**. Успешная серверная проверка не гарантирована при каждом открытии формы.
- **6 `IDB_PRESENCE_RESPONSE=NONE`**, **2 `PENDING`**; **5 `IDENTITY_CHECK=ACCEPTED`**, **3 `STALE_DROP/SONG_OR_ACCOUNT_CHANGED`**. Налицо реальные ответы HTTP и работающий механизм защиты от устаревшего ответа. Не путать `NONE` с непроверенным `UNKNOWN`.
- **62 `METADATA_HTTP_RESULT=UNKNOWN/NOT_INDEXED`**, **134 `FILEINFO_BIND=PENDING/STRICT_JOIN_STALE`**. Это независимый контекст: MediaSession/ID-A, FileInfo и ID-B не должны насильно связываться эвристикой.
- Ключевая последовательность **доказательства следующей песни раньше смены MediaSession**:
  - В событии `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM=EXACT` с `idb_id=54161223`, `track_title=Бикса`, `setter_epoch=5`, `observed_at_ms=1241069869`, следующий `A1_CURRENT_PERIOD_TRACK_ID_JOIN` показывает `revision=3`, `snapshot_title=Силикон (prod. by g-ponik)`, при этом ID уже «Бикса» (строки диагностического TXT ~353–357). Только позже публикуется revision=4 «Бикса» (~378–387).
  - `idb_id=144547120`, `track_title=ВАТА`, `setter_epoch=6`, `observed_at_ms=1241076323`, но `snapshot_title=Бикса`, revision=4 (~594–598). Следующая ревизия отображает «ВАТА».
  - `idb_id=148802604`, `track_title=Не мани меня небо`, `setter_epoch=7`, `observed_at_ms=1241127044`, `snapshot_title=ВАТА`, revision=5 (около строки 1082).
  - Для `idb_id=35903329` «водка вино» `snapshot_title=водка вино` (около строки 1323) — совпадает; в ревизии 7 STATUS `NONE` и `STORE APPLIED` отрабатывают.
  - При возвращении к «Нахуй» `idb_id=1944608`, revision=8, лог содержит успешный `PENDING` и повторный GET. При этом экранная доступность может меняться на соседних треках.
- Для revision=5 лог показывает **56× `NO_EXACT_IDB_PROOF` + 56× `CURRENT_IDB_NULL`**, хотя тот же цикл имел точное доказательство на момент более раннего renderer callback. Revision=4 — 10 таких пар; revision=6 — 11; revision=7 — 3; revision=8 — 1. Это не сетевые ошибки: GET в перечисленных случаях вообще не запускался.
- В логе `MAINLINE_DIAGNOSTIC_SESSION_GAP;error=TAIL_DROPPED_BYTES_223984_EVENTS_719`: из-за bounded prefix/tail выпала часть событий. Следующий цикл обязан исправить пригодность диагностики (не увеличивать бездумно весь лог).

## 2. Главная причина и дополнительные механизмы

**Основная подтверждённая по событиям проблема — гонка двух временных линий.** Точный исходный ID-B / original Source / selected child появляется в callback потока раньше публикации нового `NativeCurrentSong.Snapshot` из MediaSession. В A1-582 `ExitCallsiteWitness.rememberA1513StatusReadIdentity(CURRENT_CUSTOMER_SONG.state(), ...)` немедленно прикрепляет полученный ID к `state.song + revision` **предыдущей** MediaSession-песни. Это не проверка, что snapshot относится к тому же Yandex Source. После публикации правильной ревизии `NativeIdBStatusReadLatch.currentId` уже не соответствует snapshot object/revision и ID пропадает. Иногда обе линии совпадают — отсюда эффект «через одну». Это нужно устранить не по названию/артисту, а надёжной независимой связью с original live Source и неизменной generation.

**Второй подтверждённый кодом механизм:** в `NativeCelikomBackgroundPresence.scheduleContributionWarm()` при `idb==null` вызывается `contributionPresence.observe(null, revision, ownerEpoch, accountScope, true)`, а `NativeTrackContributionPresence.observe` на смене acceptedId сбрасывает `view=unknown` и поколение результата. Значит, краткий пробел proof у уже подтверждённой той же песни способен погасить ранее показанный `NONE/PENDING`. Действительная смена песни/аккаунта обязана сбрасывать старый статус; **временный пробел у той же verified identity — отдельное состояние**.

**Третья проблема:** bounded `NativeIdBStatusReadLatch` содержит лишь один `Evidence`, ключи сейчас включают непосредственно `song` и `revision`, weak references source/holder и требуют текущий live source при каждом чтении. Даже корректно выданный exact proof может пропасть при snapshot reassociation или короткой смене holder; нужно различать active generation switch, prefetched next-source и seek/re-open той же песни.

**Четвёртая:** UI `WINDOW_EXACT_RESULT=NONE/STATUS_ONLY` и `WINDOW_STATUS_PAYLOAD=NONE;CTA_S1_U1` иногда показывают доступность **ID-A/status-only кнопки**, хотя отдельный `IDB_PRESENCE_WEBVIEW_PAYLOAD=UNKNOWN`. Это разные механизмы. Нельзя на основании одного сделать POST другим. Не заменять строгие ID-A/ID-B guards и не утверждать успешную отправку из-за одной зелёной кнопки.

**Важно:** точный `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM=EXACT` доказывает ID оригинального Source, **но сам по себе не доказывает**, что запаздывающая отображаемая MediaSession уже переключилась на него. Запрещены решение `приклеить по тексту названия`, numeric `mediaId=1/12`, nearest track или простой TTL на произвольный ID.

## 3. Целевое поведение (Definition of Done)

1. При воспроизведении песни exact ID-B из её фактического selected original Source не теряется лишь потому, что MediaSession публикует название чуть позже или обновляет revision. Внутренние proof и UI status остаются строго привязаны к **реальному Yandex track ID + source generation + owner/account**.
2. Статус предложения `none / pending / reviewed` и аудиоверсии `none / pending / approved` после успешного `tracks/version-status` не «мигает» на **той же доказанной песне** из-за служебного UNKNOWN/повторной проверки, но старый статус исчезает немедленно при **доказанной смене идентичности, logout или другого account**.
3. При переходе A→B→A каждая песня показывает **свой** серверный статус после подтверждения её identity; никогда не наследует чужой ID или receipt; старый поздний HTTP ответ отклоняется.
4. Кнопка Suggest/Upload не выдаёт ложное «готово» при `UNKNOWN` и не отправляет POST без прежнего exact submission proof. Никаких подмен ID-A из metadata/title.
5. Если exact binding не удалось доказать — fail-closed с понятным конечным сообщением, без бесконечного «Проверяем…»; retry только ограниченно/по новым реальным evidence events, без давления на сеть и UI.
6. Быстрые переключения, seek, пауза, re-open Suggest, screen lock и VPN transition не вызывают перепутанных заявок, зависания UI или вмешательства в проигрывание.

## 4. Строгие запреты — НЕ ТРОГАТЬ

- **ID-A целиком**: `NativeCurrentSong`, `NativeWindowSongPresence`, current-song detection, MediaSession ID-A action gates, ID-A Suggest/Upload permission/visibility contract, notifications gating. Метаданные/название нельзя делать источником exact ID-B.
- **Golden audio engine**: `StageBAudioEvidence`, `NativeRendererStreamEvidence` (кроме только read-only необходимой точки наблюдения с неизменностью golden comparison), Source/DataSource/ExoPlayer/PCM, FileInfo grant/cache, original playback switching, VPN audio continuity, Start/Stop, prefetch and mode gates; ни одной behavioral audio patch.
- Текущий `A1_512/A1_513` exact proof, `A1_562` signed read, `A1_571` POST submission latch, `NativeIdBCurrentSongIdentity.currentIdForSubmission` и `NativeIdBSubmissionWait`: **не ослаблять валидаторы/TTL, не подмешивать status-only ID в POST**.
- API/backend/admin/server schemas, Windows, Chrome extension, website/Floki, Google Pixel Fold parallel work, публичная Stable, release signing/keystore, уже опубликованные APK и OTA — не менять.
- Не делать "попутных" UI-правок и переформулировок. Не коммитить секреты, сырые токены, XAPK оригинала, приватные APK в публичный Git.

## 5. Реализация: обязательный технический маршрут

### Этап A — доказать причинность в тесте ДО изменения логики
- Зафиксировать baseline SHA `main`; провести regression-replay из приведённых пар:
  - Source Бикса `54161223`, epoch 5, когда MediaSession ещё revision 3/Силикон, затем revision 4/Бикса;
  - Source ВАТА `144547120`, epoch 6, когда metadata revision 4/Бикса, затем revision 5/ВАТА;
  - Source Не мани меня небо `148802604`, epoch 7, metadata revision 5/ВАТА;
  - синхронное `водка вино` и возврат `Нахуй` с PENDING.
- Прямо воспроизвести fail текущего A1-582 latch: proof записан по старому snapshot, rebind нового snapshot NULL несмотря на живой source. Отдельно reproduce `observe(null)`→уничтожение VERIFIED статуса при кратком пробеле.
- Задокументировать существующие exact boundary-guards; не редактировать аудио, пока тест не воспроизвёл дефект.

### Этап B — source-first identity broker, а не metadata-first latch
- Внести **отдельный read-only** coordinator (возможное имя `NativeIdBStatusIdentityCoordinator`, точное API определить по коду), который фиксирует pending exact evidence **по оригинальному Source/holder/track/wrapper/album + setterEpoch/ownerEpoch + exact verified ID-B**, а не мгновенно связывает его с `current.song/revision`.
- Два этапа: (1) capture exact, source-bound evidence из существующего renderer read callback; (2) **commit** к MediaSession `Snapshot` только после дополнительной доказанной связи между текущим source и текущим отображаемым track. Допустимые связи: existing exact selected MediaItem + source/producer lineage, либо другая уже имеющаяся строгая независимая связь, подтверждённая тестом на A→B overlap. **Сходство title/artist, скорость обновления, numeric MediaSession ID/metadata, URL без producer evidence или "последний кандидат" НЕ являются доказательством**. Если пока отсутствует надёжный bridge — держать status `UNRESOLVED` и отдельно диагностировать `SOURCE_READY_SESSION_NOT_JOINED`, не приклеивать ID к чужой песне.
- Смена snapshot той же фактической source/generation может переассоциировать доказательство к её новой revision **только с documented exact lineage**. Внутренний source-proof не должен исчезать при задержанной публикации metadata; true owner/epoch/track switch, source conflict, logout или GC weak refs должны корректно приводить к замене/отказу.
- Поддержать 2-3 short-lived generation entries для перекрытия prefetch/current в пределах малого bounded LRU или эквивалента; не создавать глобальное неограниченное history и не применять старый evidence к любому "похожему" треку. Первый запуск/first song без предыдущей revision — отдельный обязательный сценарий.
- Строго отделить `StatusProof` (GET, read-only) от `SubmissionProof` (POST). Существующие методы разрешения POST неизменны. При достижении новой exact identity probe у уже открытой формы — автоматически завершить pending GET, а не требовать повторного нажатия.

### Этап C — lifecycle стабильного статуса
- Перевести `NativeTrackContributionPresence` на различение `identity unknown`, `identity changed`, `temporary proof unavailable`, `verified same identity`. Выдать явные методы/события вместо слепого `observe(null)`.
- Сохранять `NONE/PENDING/REVIEWED` **только в пределах уже доказанной account+ID-B+owner/source generation** (не по экранному названию). Временный fail exact recheck при однозначно неизменном live source не инвалидирует verified data; true switch очищает немедленно. На eventual revalidation использовать прежние stale generation fences.
- При повторном A→B→A разрешён кэш статуса по `accountScope+exactIDB` в разумном bounded TTL с проверкой свежести и **повторной подтверждённой active identity**. Для `PENDING/REVIEWED` не разрешать ложный `NONE` на основании просроченного cache. Logout и account change полностью очищают.
- При `GET` network error/VPN transition не показывать `NONE`. Не обнулять verified PENDING случайным retriable error. Ограничить повторы (backoff + event-triggered); не плодить concurrent GET, stale callbacks должны отклоняться.

### Этап D — UI и журнал без маскировки
- Существующие подписи и расположение окна сохранить. Раздельно отображать `status_query_in_flight`, `verified server status` и `unknown identity/no network`. Не показывать бесконечное «Проверяем…»; fallback должен объяснять недостаток подтверждения и не показывать успешную отправку.
- Добавить узкие low-volume маркеры для каждого перехода: `SOURCE_PROOF_CAPTURED` (ID хэш, source generation), `SESSION_JOIN_PENDING`, `SESSION_JOIN_CONFIRMED`, `JOIN_REJECTED` (enum reason), `PROOF_RETAINED_SAME_SOURCE`, `PROOF_INVALIDATED_TRUE_SWITCH`, `STATUS_VERIFIED`, `STATUS_RETAINED_TEMPORARY_GAP`, `GET_REQUEST/RESPONSE/STALE_DROP`, `POST_GUARD`.
- Один compact summary на song generation + отдельный bounded ring последних ~30 identity transitions. Убирать многократное логирование одного и того же `CURRENT_IDB_NULL` каждую секунду; не логировать приватные account tokens, реальные URL/Authorization. Для отчёта исключить повторение 719 dropped events, по крайней мере сохранять критические transitions и summary даже при overflow. Включить из отчёта ясную причину для каждой открытой Suggest формы.

## 6. Обязательные автотесты и приёмка ДО APK

- JVM regression: next-source proof раньше MediaSession (Бикса/ВАТА/Не мани), delayed metadata, same-source revision bump, A→B→A, A→B→C, song ABA account switch, track with identical name different exact ID, metadata absent, first song, source/holder/epoch changes, weak-ref GC, pending prefetch, repeated exact evidence, quick seek/re-open; ноль misbinding.
- Status test: verified `NONE/PENDING/REVIEWED` survives temporary same-source proof loss; true identity switch/logout clears immediately; HTTP slow/out-of-order/429/offline/timeout/retry not treated as NONE; no stale response crosses song/account.
- WebPanel JS: кнопка и server status only with verified exact identity; `UNKNOWN` must not enable ID-B POST; strict `resolveContributionIdForSubmit` unchanged; receipt/account/song isolation.
- Golden regression / unchanged ID-A & audio source checks / old 100.2 behavior / source-scope gates / A1-495, A1-562, A1-563; source-only CI must pass **before** private build.
- CI negatives prove that arbitrary MediaSession song, same title/artist, neighbor/prefetch ID, stale source, revision mismatch, account switch cannot authorize a query/status/POST. Ensure initial proof isn't stranded waiting for callback after it is available.
- **Не менять тесты ради зелёного статуса**: если нужен новый baseline для разрешённых read-only файлов, описать точный дифф и сохранить жёсткие аудио и ID-A guards. Любой конфликт с Golden = блокировка выпуска.

## 7. Выпуск одной приватной APK после зелёных тестов

1. Убедиться в актуальном `main`, документировать source SHA и статус защищённых веток. Не выпускать сразу версию «100.49» по памяти: проверить текущий maximum versionName/versionCode и принять следующий монотонный код (предварительный кандидат **100.49 / 24025677**, только если свободен). Ни шага назад.
2. Все правки в строго перечисленных status-only read-only и тестовых файлах; никаких аудиопереключателей или массовых рефакторингов. Сверить scope/diff и выполнить local CI и GitHub source workflows.
3. Только после всех обязательных зелёных gates запустить owner-only build `UPDATE_EXISTING` из `main`, **`CELIKOM_A1_ALLOW_FRESH_INSTALL=0`** и без public release/OTA. Подписывать прежним signer владельца, никогда не менять сертификат. Провести static checks package, versionCode/versionName, signer fingerprint, size, SHA-256, provenance; сверить точный APK с ZIP и `SHA256SUMS`.
4. Отдать владельцу **прямую ссылку на один APK**, а не только ZIP, с размером, SHA-256, ссылкой на successful run, исходным commit; установка поверх 100.48 без удаления данных. Если какой-то gate красный — не выдавать кандидата за готовую сборку, объяснить конкретную причину и исправить.
5. Новый TXT на HONOR 50 после теста: первая песня сразу после входа, пять разных треков (включая «Нахуй», «Бикса», «ВАТА», «водка вино» и ещё один), 20 быстрых переключений A→B→A и возврат к ранее успешным, статус NONE/PENDING/REVIEWED, повторное открытие Suggest, пауза/seek/background/lock, затем несколько переключений VPN on/off. Без VPN — обязательный baseline; с VPN — обязательная runtime проверка, но **никаких изменений в audio/VPN engine** ради статуса.
6. Условие приёмки: на тестовых песнях с доказанным exact current source **каждый раз** корректная принадлежность ID-B и соответствующий verified server status, **0** чужих статусов и неправильных POST, **0** вечных проверок, **0** сбоев аудио. Если exact source не доказан, честный конечный fail-closed. Нельзя заявить production-ready на основании только CI; runtime HONOR 50 подтверждается владельцем.

## 8. Куда и что сохранять после работы

- Этот файл — **главное ТЗ A1-583**, читать до правок. См. также `docs/android/NEXT-CHAT.md`, `docs/android/CELIKOM-A1-582-10048-SUGGEST-IDB-READ-HONOR50-HANDOFF-20261228.md`, `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`, `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`, `docs/api/TRACK-CONTRIBUTION-STATE.md`.
- Сверить файлы `NativeIdBStatusReadLatch.java`, `ExitCallsiteWitness.java` (только статусные read-only участки), `NativeCelikomBackgroundPresence.java`, `NativeTrackContributionPresence.java`, `NativeCelikomWebPanel.java`; `NativeIdBCurrentSongIdentity.java` читать как защищённый контракт, **не менять submission path**.
- После сборки добавить отдельный release/handoff документ: commit SHA, private run, APK SHA256/size/signer, тесты, что доказано, что ждёт владельца. Обновить `NEXT-CHAT.md`, ledger, release procedure; продолжить с новой диагностики без потери требований.
- **Никакой повторной диагностики от владельца для начала работы не требовать**: она уже разобрана, воспроизвести проблемы из контрольных fixtures выше. Никаких вопросов вместо работы, если доступы и tools работают.

## Примечание по доказательности

В логе есть диагностика с bounded gap (~719 events). По ней **не доказано**, что абсолютно каждый пользовательский переключатель соответствует отдельной линии, и **не доказана** неисправность самого сервера или VPN. Доказаны временная рассинхронизация renderer Source и MediaSession, массовые status GET SKIPPED, и исходниками подтверждается обнуление статуса при transient unknown. Релевантные гипотезы нужно проверить указанными тестами, не вводить ослабление проверки ID-B ради процента покрытия.
