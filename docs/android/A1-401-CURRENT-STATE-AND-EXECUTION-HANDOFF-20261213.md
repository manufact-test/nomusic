> **A1-402 UPDATE (14.12.2026): THIS A1-401 DOCUMENT IS HISTORICAL.** New source/test commits, new paired/clone passes, and a newer live HEAD supersede the CI statuses and first-chat prompt below. Read [A1-402 current handoff](A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md), then [A1-402 first chat message](A1-402-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md). The two owner-facing tasks remain OPEN and no new A1-402 APK has been released.
> 
# A1-401 — текущая точка CELIKOM Android A1 и подробное ТЗ на завершение двух задач

Дата: 13.12.2026  
Статус: **PARTIAL IMPLEMENTATION / NOT ACCEPTED / NOT READY FOR APK.**

Этот документ — актуальная передача следующему чату. Он фиксирует, что уже есть в коде и CI на момент сохранения, что пока является только гипотезой, и что обязательно довести до конца. Цель не изменилась: исправить обе задачи, проверить их на реальном Android и передать владельцу одну рабочую UPDATE_EXISTING APK для HONOR 50.

## 0. Краткий статус

| Направление | Что подтверждено | Что осталось | Статус |
|---|---|---|---|
| Android regression | Есть исторические Android 13 ARM13 native PASS 25/25 на прежних source checkpoints; есть новый clone-alone NO_GO на более позднем коде | Нет сопоставимой GOOD/BAD матрицы на одном workflow/configuration; first-bad commit и причина текущего regression не доказаны; актуальный paired ARM13 run ещё выполняется | OPEN / P0 |
| Current song → CELIKOM UI | В коде уже внесены два узких изменения: current A после playback callback больше не классифицируется как prefetch B; native state и WebPanel получили ownerEpoch/stateSequence guards | Production prefetch provenance по-прежнему не передаётся явно; требуется подтвердить весь production event path, реальный payload и последовательности на device | PARTIAL / P0 |
| Account prompt | В A1-398 добавлен read-only AccountManager caller witness; функциональный AccountManager bridge в текущих изменениях не переписывался | Точный trigger системного prompt не доказан; повторный prompt на HONOR 50 — acceptance failure, не повод менять AccountManager наугад | OPEN SAFETY RISK |
| CI | На текущем HEAD JVM song suites прошли; есть новый ARM13 run в процессе | Native ARM13 не завершён; x64 не подтверждён на актуальном HEAD; isolated account contract всё ещё падает | NOT GREEN |
| APK / Draft Release | Существующий owner build-only workflow сохранён | Новая APK не собрана; latest owner build-only run SKIPPED; нового Draft Release нет | NOT STARTED |

**Ничего из этого не является полным PASS.** Успешная JVM-проверка не доказывает Android runtime. Старые native PASS не доказывают, что текущий код исправен. Никакую новую APK пока не выдавать.

## 1. Репозиторий и точка сохранения

- Repository: manufact-test/nomusic
- Рабочая ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Live branch HEAD до документационных изменений A1-401: 20cda8e50e559317b514042e05a0fa0d74ea0fc8
- Родительский checkpoint, который пользователь передал в начале этой сессии: 2fe3e0c1d793f5c3e9b379b8bb9071bec7d26eb8
- Последний runtime application code commit на момент сохранения: c7a2fbf60eaf6c362823941d6a78dba39b9c01bd
- HEAD 20cda8e содержит последующие test-only commits; между runtime commit c7a2fbf и HEAD добавлялись regression/source-contract tests.
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.

Ветка продвинулась после 2fe3e0c. Не продолжать работу от старого SHA и не считать его live HEAD. Первым действием следующего чата снова получить live ref, сделать compare и записать актуальные SHA. После записи этого handoff будут добавлены документационные коммиты; они не должны менять runtime code.

### Runtime/test commits, появившиеся после 2fe3e0c

1. f37774e0ae01cc416e70344dc3035778be647eec — узкая правка current FileInfo correlation: current-song request A после playback-state callback теперь сопоставляется по неизменившейся metadata callback sequence, а не по общему callback sequence.
2. 5c094beea4e90e74ba738aef056c906ad2afcf0a — обновление regression/source-contract test для metadata callback sequence.
3. 46aad4d0bc94b6febef032d850fce8921656f676 — обновление A1-392 test contract.
4. 8995ea864f9278f7256a56e838a6f4324f34e1ab — добавлены ownerEpoch/stateSequence/publisherTrackIdOwnerEpoch в NativeCurrentSong.State и единая публикация в WebPanel.
5. 06154f5dc90e54108db5ecfc33fddcd1ace7d700 — test contract для owner-scoped Publisher Track ID.
6. c7a2fbf60eaf6c362823941d6a78dba39b9c01bd — дополнительные guards: Publisher Track ID нельзя записать/вернуть при несовпадении текущего ownerEpoch; signed approval сбрасывается при смене owner.
7. f925690aeb4c13ee4b85dbc9f7368eacdb853cdf — обновлён behavioral regression contract для current A, proven prefetch B и серии переключений.
8. 20cda8e50e559317b514042e05a0fa0d74ea0fc8 — test assertion для owner epoch и state sequence.

Эти изменения уже находятся в ветке. Следующий чат должен проверить их в контексте всего production flow и не переписывать повторно то, что уже сделано.

## 2. Обязательные документы — прочитать до работы

Сначала прочитать документы, которые пользователь передал в предыдущую сессию:

1. docs/android/A1-401-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261213.md — этот документ, актуальная точка и полное ТЗ.
2. docs/android/A1-400-IMPLEMENTATION-SPEC-ANDROID-REGRESSION-AND-SONG-UI-20261213.md — исходное согласованное ТЗ на две задачи.
3. docs/android/A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md — точные незакрытые места prefetch provenance, native/WebPanel state и AccountManager witness.
4. docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md — результат HONOR 50, диагностика 9 FileInfo requests / 1 binding и история account prompt.
5. docs/android/NEXT-CHAT.md — краткий индекс и ограничения.
6. docs/android/A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md — только история A1-397; её реализацию и APK не считать принятыми.

Для Android regression дополнительно использовать как исторические доказательства:

- docs/android/ANDROID-A1-METRICA-INIT-STATE-OBSERVER-20261112.md
- docs/android/ANDROID-A1-FIREBASE-PROVIDER-NAMESPACE-HANDOFF-20261113.md
- docs/android/ANDROID-A1-NATIVE-STARTUP-25X25-20261113.md
- docs/android/ANDROID-A1-OWNER-ONBOARDING-CRASH-TRIAGE-20261113.md
- docs/android/ANDROID-A1-NAV17-PASSPORT-PROVIDER-AUTHORITY-FIX-20261114.md
- docs/android/NEXT-CHAT-ANDROID-A1-METRICA-NOSUPPRESSION-ARM13-20261112.md

Старые документы не удалять и не переписывать задним числом. Если код или свежие CI противоречат документу, доверять фактическому коду/результату, установить расхождение и внести addendum с точными SHA.

## 3. Задача 1 — Android regression: что известно и что доказать

### 3.1. Исторические GOOD — только в пределах проверенного сценария

Есть достоверные исторические Android 13 ARM native startup/coexistence PASS:

| Commit / run | Конфигурация | Результат | Граница доказательства |
|---|---|---|---|
| 0b8591329aae1e8b4c7f8f71815a12ee4dcc8e01; runs #43412506017 / #43412506076 и повтор #43413689898 / #43413689837 | Android 13 ARM, original Yandex first + CELIKOM alongside; resource namespace witness | 25/25 native startup для оригинала и клона; Firebase resources разрешаются в OUTER_OWN namespace | Startup/coexistence only; не доказывает login, музыку, audio или controls |
| 1ddb7811c74dd2b298f21421f4a523659649bce5; run #43450303301 | Android 13 ARM, paired original-first | 25/25 idle MAIN | Не проверял onboarding taps, login, playback |
| 7536d7fe18cf4af7d2d10f0bb40fdfcf51222889; runs #43632882460 и #43632882413 | NAV17 Passport provider authority fix; clone-alone и publisher-first paired Android 13 | Оба native startup gate SUCCESS 25/25 | Совместимость и startup; не owner login/audio acceptance |

Дополнительный исторический контекст:
- В ноябре был доказан Firebase provider namespace mismatch: runtime clone читал ресурсы из пространства издателя вместо собственного. Исправление ресурсного namespace дало отдельные native 25/25 startup passes.
- NAV16 имел отдельный Passport provider authority mismatch. NAV17 исправил три clone-owned provider authorities по SDK-совместимому правилу, сохранив original embedded APK и постоянный signer. NAV17 native CI прошёл, но owner login/audio acceptance в соответствующем документе не подтверждён.
- Старые Metrica/Push fatal experiments включали реальные NO_GO до исправления Firebase namespace. Не переносить старые гипотезы на текущий regression без нового diff/runtime evidence.
- Не откатывать исторические Firebase/NAV17 исправления наугад. Это разные домены и разные причины.

### 3.2. Текущий BAD/NO_GO — не считать доказанным first-bad

- Run #49161768142, head c7a2fbf60eaf6c362823941d6a78dba39b9c01bd: clone-alone fresh Android 13 diagnostic run, 25 observations / 0 resumed, native_clone_main_75s=false, FCK response boundary NO_GO.
- В отчёте publisher intentionally absent, disposable per-CI signer, owner phone untouched, diagnostic_only_not_product_or_releasable=true.
- Это BAD/NO_GO для данного clone-alone diagnostic gate, но он не эквивалентен историческому publisher-first paired run. Нельзя на основании одного этого run объявить c7a2 первым плохим product commit.
- Run #49161981773 на актуальном HEAD 20cda8e — standard A1-394 workflow, JVM уже прошёл, ARM13 job на момент handoff остаётся IN_PROGRESS. Не объявлять его PASS или FAIL до завершения и чтения полного job report.

### 3.3. First-bad и root cause пока НЕ установлены

Нельзя утверждать, что точный first-bad уже найден. На текущем checkpoint нет доказанной таблицы GOOD/BAD на одинаковой матрице для:
- одного и того же workflow;
- одинакового original-first/clone-alone режима;
- одинакового build variant, package и signer;
- одинакового Android API/ABI;
- одинакового install order и 75-second/25-observation gate.

Следующий чат обязан:

1. Получить актуальный результат #49161981773, включая jobs, logs, artifacts, head_sha и финальный verdict.
2. Если paired gate проходит — зафиксировать, что текущий стандартный Android 13 startup не регрессировал в этом тесте; отдельно разобраться, почему clone-alone diagnostic gate даёт NO_GO, не смешивая эти режимы.
3. Если paired gate падает — взять этот run как first current BAD candidate, но не как root cause. Сопоставить его с самым близким историческим GOOD по точно той же workflow/configuration.
4. Найти все промежуточные commits от last comparable GOOD до first comparable BAD. Составить таблицу commit → workflow run → job → device/API/ABI → package/signer → result.
5. Сравнить точные diffs по Android manifest/package/provider authority, permission/exported declarations, Metrica/Firebase initialization, process/lifecycle, native libraries/ABI, dependencies и packaging.
6. Найти конкретное код/config изменение, которое совпадает с первым плохим результатом. Отдельно записать доказанный root cause, сопутствующие изменения и неподтверждённые гипотезы.
7. Только после этого сделать минимальный revert/cherry-pick/forward-fix отдельным логическим коммитом. Не откатывать всю ветку и не затрагивать независимые рабочие исправления.
8. Повторить ровно ту же GOOD/BAD матрицу после fix. Не заменять device PASS компиляцией или JVM.

Не менять package identity, signer, update mode, provider authorities, manifest или Metrica route без подтверждённого diff и доказанного причинного отношения.

## 4. Задача 2 — Current song → наш UI: текущий код и незакрытые места

### 4.1. Существующая production цепочка

Работать только с уже существующей цепочкой:

1. Yandex MediaSession metadata / setMetadata / setActive / setPlaybackState.
2. CELIKOM publishCurrentCustomerMediaSession().
3. Существующий FileInfo API proxy hook, точный Publisher Track ID берётся из аргумента метода, найденного через Query("trackId").
4. rememberFileInfoRequestTrackId() записывает request в recentFileInfoRequests.
5. bindPendingFileInfoRequestTrackId() сопоставляет request с точной MediaSession metadata revision.
6. NativeCurrentSong хранит snapshot/revision, Publisher Track ID, version status и owner scope.
7. NativeOwnerControlPlane.currentPublisherTrackIdForRevision() возвращает ID только при совпадении текущей revision/owner epoch.
8. refreshCustomerSongStatus() использует существующий CELIKOM endpoint tracks/version-status?service=yandex&track_id=<Publisher Track ID>.
9. NativeCelikomWebPanel.publishSongState() публикует единый current-song event.
10. JS renderCurrentSong() применяет title/artist, статус и canSuggest/canUpload.

Не создавать второй источник песни, второй Track ID, generic observer, detector, polling, дополнительные запросы к Яндексу или новый backend endpoint.

### 4.2. Что уже изменено в текущем коде

**A. Current A после playback-state callback — узкая правка уже внесена.**

В NativeCurrentSong.PublisherFileInfoRevisionCorrelation.claimForCurrentMetadata():
- раньше условие требовало request.callbackSequence == request.metadataCallbackSequence;
- теперь проверяется request.metadataCallbackSequence == currentMetadataCallbackSequence;
- общий active callback sequence может измениться из-за playback-state callback, но metadata callback sequence остаётся привязана к прежней metadata revision;
- request A после pause/resume/buffering больше не должен из-за одного playback callback становиться кандидатом prefetch B;
- claimForNextMetadata() по-прежнему требует request.prefetchProven=true.

В NativeCurrentSongTest.java изменён поведенческий сценарий:
- metadata A;
- playback-state callback;
- FileInfo request A;
- A связывается с revision A;
- после metadata B тот же ID A не может быть повторно связан с B;
- отдельный request с явным prefetchProven=true может быть принят только как B prefetch.

Это частичное исправление модели и regression test, не доказательство реального HONOR 50 результата.

**B. Единое owner-scoped native state → WebPanel — частично реализовано.**

В NativeCurrentSong.State уже присутствуют:
- revision;
- ownerEpoch;
- stateSequence;
- publisherTrackIdOwnerEpoch.

Добавлены:
- setOwnerEpoch();
- очистка Publisher Track ID при смене owner epoch;
- сброс signed approval, если owner epoch изменился;
- stateSequence++ при публикации нового состояния;
- проверка ownerEpoch внутри setPublisherTrackId() и publisherTrackIdForRevision().

В ExitCallsiteWitness.syncCustomerSongState() текущий owner epoch передаётся в NativeCurrentSong.

В NativeCelikomWebPanel.publishSongState():
- observer callback используется как wake-up, а публикуется последний immutable state из songState.state();
- сверяется owner epoch;
- при несовпадении publisher ID состояние fail-closed;
- перед отправкой повторно проверяются latest state, owner epoch и stateSequence;
- в одном current-song payload передаются title, artist, Publisher Track ID, publisherTrackIdOwnerEpoch, revision, ownerEpoch, stateSequence, versionStatus, canSuggest и canUpload.

В JS renderCurrentSong():
- игнорируется более старый ownerEpoch;
- в том же owner epoch игнорируется более старый stateSequence;
- при равной sequence игнорируется более старая revision;
- внутренний data-track-id доступен только при совпадении publisherTrackIdOwnerEpoch и ownerEpoch;
- две основные CTA остаются видимыми и управляются существующими canSuggest/canUpload. Не расширять права и не включать кнопки вручную.

**C. Production prefetch provenance — НЕ исправлен. Это главный незакрытый участок.**

В актуальном ExitCallsiteWitness.java единственный production вызов recentFileInfoRequests.record() находится около строки 5147 и вызывает старый overload без boolean prefetchProven:
- старый overload записывает prefetchProven=false;
- в актуальном production call site явный true не передаётся;
- значит, настоящий next-song prefetch не может пройти claimForNextMetadata() в production;
- тестовая фикстура с true не доказывает, что реальный production caller передаёт это значение.

Следующий чат должен:
1. Проследить все реальные production caller/callee от FileInfo proxy handler до recentFileInfoRequests.record().
2. Найти только уже существующий точный признак, который действительно доказывает, что запрос относится к next-song prefetch.
3. Если этот признак уже существует в caller path — провести его через существующий record call минимально и без нового observer.
4. Если доказательства нет — не придумывать эвристику по времени, callback sequence, отличию Track ID, названию метода или warm-cache side effect. Оставить ambiguous prefetch unbound.
5. При этом доказать штатный current-song request path, чтобы current song не оставалась постоянно unknown.
6. Сохранить строгую защиту от привязки A к B и от поздних callbacks.

### 4.3. Что обязательно проверить по live code

- recentFileInfoRequests.record() и все production call sites;
- prefetchProven и реальное происхождение значения;
- requestSession identity;
- metadataSequence и metadataCallbackSequence;
- Publisher Track ID — только из точного аргумента существующего FileInfo API;
- MediaSession Snapshot.id — только как MediaSession identity, никогда не сравнивать его напрямую с Publisher Track ID;
- NativeCurrentSong.State;
- ownerEpoch, stateSequence, publisherTrackIdOwnerEpoch;
- currentPublisherTrackIdForRevision();
- refreshCustomerSongStatus() и requestSequence/stale callback guards;
- publishCurrentCustomerMediaSession();
- NativeCelikomWebPanel.publishSongState();
- JS renderCurrentSong();
- canSuggest() и canUpload().

Не добавлять новые observers, detectors, polling, Track ID sources или запросы к Яндексу.

### 4.4. Обязательные поведенческие регрессии

Проверять не только source-contract assertions, но и модель, production call path и фактический WebPanel payload:

1. Current A → playback-state callback → FileInfo A → A остаётся на revision A.
2. После появления metadata B Publisher Track ID A не может перейти на B.
3. Настоящий prefetch B, если его принадлежность доказана существующим caller path, привязывается только к B.
4. Если prefetch provenance не доказан — он не привязывается к чужой revision.
5. A → B → A.
6. «Моя волна» → наша песня → «Моя волна» → наша песня.
7. Не менее 12 последовательных переключений.
8. Повторное появление той же песни с новой metadata revision.
9. Закрыть/открыть WebPanel и перезапустить CELIKOM во время воспроизведения.
10. Поздний FileInfo callback A после перехода на B.
11. Поздний presence response A после перехода на B.
12. Смена owner epoch/logout.
13. Смена активной MediaSession.
14. На каждом шаге title/artist, Publisher Track ID, revision, ownerEpoch, stateSequence, status, canSuggest/canUpload и обе кнопки должны относиться к одному snapshot.

При approved/pending/checking/unknown/error и неподтверждённой корреляции обе кнопки видимы, но disabled. При none доступность строго определяется существующими правилами аккаунта и длительности.

## 5. Account prompt — отдельный safety/acceptance риск, не третья задача на переписывание

История:
- A1-396: владелец сообщил, что новых системных account prompts не наблюдал; промокод стабилен.
- A1-397: владелец отклонил APK на HONOR 50; song status остался нестабильным и повторно появилось системное окно запроса доступа к аккаунту.
- Диагностика A1-397: 9 FileInfo captures, только 1 bound to current revision; 2 PRESENCE_OK APPROVED нельзя безопасно привязать к конкретному title/revision.
- Account bridge counters: stock→own query/constructor remaps, clone-owned add attempts DENIED, publisher authenticator present / clone-owned authenticator absent. Эти события не доказывают точный API, открывший системный prompt.
- A1-398 добавил read-only witness для getAuthToken/getAuthTokenByFeatures в существующем bridge. Это не функциональное изменение AccountManager и не доказательство, что именно этот API вызвал окно.

Обязательные границы:
- Не переписывать AccountManager.
- Не добавлять blanket hooks или новые diagnostic patches.
- Не менять аккаунты, ownership, account type, permissions, токены, signer или package identity.
- Не нажимать «Разрешить», не удалять аккаунты, не очищать app data, не делать logout/uninstall.
- Не обходить Android account ownership и не подменять auth result.
- Если prompt повторяется на HONOR 50, это acceptance FAIL. Зафиксировать существующим безопасным evidence и остановиться; не скрывать prompt и не обходить системную защиту.

## 6. CI: актуальные известные результаты

Ссылки на runs:

| Run | HEAD | Результат | Что это значит |
|---|---|---|---|
| #49146178730 — A1-394 standard | 3a3c1f33e590392cda2b3343ee3a6efca072f4b7 | Overall FAILURE; JVM job SUCCESS, native ARM13 job FAILURE | JVM PASS не компенсирует ARM13 NO_GO |
| #49146178717 — clone-alone ARM13 | 3a3c1f33e590392cda2b3343ee3a6efca072f4b7 | FAILURE / NO_GO, 25 observations / 0 resumed | Не device/product PASS |
| #49146244425 — isolated account contract | 7377d6f94b424f17066ad61c3e14ee069af851c4 | FAILURE, IndentationError line 297 | Workflow contract сломан |
| #49146178734 — isolated account contract | 3a3c1f33e590392cda2b3343ee3a6efca072f4b7 | FAILURE, IndexError | Workflow contract сломан |
| #49146178787 — x64 compile | 3a3c1f33e590392cda2b3343ee3a6efca072f4b7 | SUCCESS | Не текущий HEAD и не ARM13 acceptance |
| #49161768142 — clone-alone ARM13 | c7a2fbf60eaf6c362823941d6a78dba39b9c01bd | FAILURE, 25 observations / 0 resumed, native_clone_main_75s=false, FCK response boundary NO_GO | Diagnostic-only; publisher intentionally absent, disposable signer |
| #49161768208 — isolated account contract | c7a2fbf60eaf6c362823941d6a78dba39b9c01bd | FAILURE, IndexError: list index out of range | После 9 policy checks упал Python contract; это не runtime proof account prompt |
| #49161768161 — x64 compile | c7a2fbf60eaf6c362823941d6a78dba39b9c01bd | QUEUED на момент handoff | Не PASS и не current HEAD |
| #49161981773 — A1-394 standard | 20cda8e50e559317b514042e05a0fa0d74ea0fc8 | IN_PROGRESS на момент handoff; JVM job SUCCESS, ARM13 job IN_PROGRESS | Обязательно получить финальный job/run result |
| #49161981787 — owner build-only | 20cda8e50e559317b514042e05a0fa0d74ea0fc8 | SKIPPED | APK не собиралась |

JVM #49161981773:
- A1-392 Python suite: 7/7 PASS.
- A1-393 Python suite: 8/8 PASS.
- A1-397 Python suite: 3/3 PASS.
- NativeCurrentSongTest.java скомпилирован и выполнен без ошибки.
- Дополнительные static suites в этом job также прошли.
- Это не Android device PASS.

Следующий чат обязан повторно получить актуальные run/job statuses, head_sha, logs и artifacts. Не считать старые IN_PROGRESS/QUEUED завершёнными. Не считать SKIPPED успешной сборкой.

## 7. Что уже НЕ нужно переделывать

- Не возвращаться к A1-393 ошибочному равенству Publisher Track ID == MediaSession Snapshot.id.
- Не откатывать f37774e current metadata callback fix без нового failing evidence.
- Не удалять ownerEpoch/stateSequence guards из A1-400/новых commits.
- Не считать тестовую фикстуру prefetchProven=true доказательством production provenance.
- Не пересобирать A1-392/393/395/396/397 APK для повторной проверки.
- Не трогать промокод: на A1-396 владелец подтвердил стабильность.
- Не трогать «Сохранить диагностику»: владелец ранее подтвердил, что скачки устранены.
- Не переписывать AccountManager из-за prompt без точного caller evidence.

## 8. Жёсткие ограничения

Не трогать:
- внутренний патч Яндекс Музыки;
- MAINLINE-1 и frozen audio baseline 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261;
- decoder, Cipher, AudioTrack, audio source/response join и playback pipeline;
- Start, Stop, «Вернуть оригинал»;
- backend, endpoints и entitlement contract;
- промокод;
- кнопку «Сохранить диагностику»;
- package identity, signer и UPDATE_EXISTING.

Не добавлять:
- второй источник current song;
- новые Track ID sources;
- generic observers, detectors или polling;
- дополнительные запросы к Яндексу;
- альтернативный player;
- диагностические patches/instrumentation только ради зелёного статуса.

Не собирать APK и не создавать release до полного PASS.

## 9. План завершения — выполнять по порядку

### Этап 0. Проверка точки
- Получить live HEAD.
- Сверить его с этим handoff и frozen baseline.
- Проверить, какие commits после 20cda8 являются только documentation.
- Прочитать перечисленные документы и актуальные CI.

### Этап 1. Android regression
- Дождаться #49161981773 и сохранить полный результат.
- Построить сопоставимую GOOD/BAD таблицу для одинакового native workflow.
- Установить last-good и first-bad commit.
- Доказать root cause конкретным diff.
- Сделать один минимальный Android restore отдельным коммитом.
- Повторить тот же Android 13 ARM13 test на исправленном commit.

### Этап 2. Song consumer
- Проследить реальный production caller/callee от MediaSession и FileInfo proxy до WebPanel.
- Подтвердить текущую корреляцию после f37774e на живом production call path.
- Найти доказуемое production prefetch provenance либо безопасно оставить ambiguous prefetch unbound.
- Проверить ownerEpoch/stateSequence и stale callback guards на полном event flow.
- Убедиться, что title, artist, Track ID, revision, owner, status и обе CTA относятся к одному snapshot.
- Сделать минимальное song/UI исправление отдельным коммитом.

### Этап 3. Тесты и CI
- Behavioral Java regression tests для current A after playback callback, true prefetch B, A→B→A, late callbacks, owner change.
- Production/source-contract tests для record() call site, provenance, native state и WebPanel payload.
- JVM/static suites.
- x64 compile на актуальном HEAD.
- Standard paired native ARM13 без suppression/manual exception.
- Clone-alone differential ARM13 — отдельная матрица, не смешивать с paired gate.
- Account isolated contract починить как CI contract only; не расширять функциональный scope AccountManager.
- Любой NO_GO/FAILURE блокирует APK.

### Этап 4. Реальный HONOR 50
После полного CI PASS подготовить ровно одну owner-test APK. Владелец устанавливает её поверх существующей CELIKOM через UPDATE_EXISTING, не удаляя приложение и не очищая данные.

Проверить:
1. обычный запуск и повторный запуск;
2. наша песня → другая наша песня;
3. «Моя волна» → наша песня → «Моя волна» → наша песня;
4. минимум 12 переключений;
5. закрытие/открытие WebPanel;
6. полный перезапуск CELIKOM во время воспроизведения;
7. корректные title/artist/status/две кнопки на каждом переходе;
8. отсутствие повторного системного account prompt;
9. отсутствие регрессии промокода и «Сохранить диагностику».

Если prompt появляется — остановиться, не выдавать неизвестные разрешения и не обходить Android security.

### Этап 5. APK и приватная передача
Только после всех PASS:
1. Использовать существующий workflow .github/workflows/android-a1-388-owner-build-only.yml.
2. Собрать одну приватную UPDATE_EXISTING APK для HONOR 50.
3. Проверить package/application ID, version, signer certificate SHA-256, ABI, artifact provenance и UPDATE_EXISTING.
4. Проверить, что signer совпадает с постоянным owner signer, а не disposable CI signer.
5. Создать приватный GitHub Draft Release. Product release не публиковать.
6. Скачать APK обратно и проверить SHA-256.
7. Передать владельцу сам APK, SHA-256, commit SHA, ссылки на CI/Release и короткую инструкцию проверки.
8. Не просить uninstall, очистку данных или logout.

## 10. Финальные условия PASS

**Android regression PASS**
- last-good и first-bad доказаны на сопоставимых Android device/API/ABI/workflow;
- root cause подтверждён точным diff;
- минимальный restore исправляет поведение на том же gate;
- package, signer и UPDATE_EXISTING сохранены;
- обязательный native CI PASS.

**Current song → UI PASS**
- реальный production flow прослежен от существующего metadata/FileInfo event до JS WebPanel;
- current request и настоящий prefetch не путаются;
- Publisher Track ID не смешивается с MediaSession Snapshot.id;
- ownerEpoch/stateSequence/revision guards работают;
- title/status/обе CTA относятся к одной песне;
- A→B→A, My Wave transitions, 12+ switches, app restart и late callbacks проходят.

**HONOR 50 PASS**
- владелец подтверждает правильное поведение обеих задач;
- системный account prompt не появляется;
- нет регрессии промокода и «Сохранить диагностику».

**Delivery PASS**
- owner build-only workflow SUCCESS;
- APK package/signer/provenance/UPDATE_EXISTING проверены;
- SHA-256 проверен;
- приватный Draft Release создан;
- APK передана владельцу.

Пока все условия одновременно не выполнены, статус: OPEN / NOT READY FOR APK.

## 11. Первое сообщение следующему чату — отправить целиком

Продолжаем разработку CELIKOM Android A1. Это прямое продолжение текущей работы. Не начинай с нуля и не ограничивайся новой диагностикой: нужно завершить две задачи, пройти реальные проверки и в конце передать мне одну рабочую APK для проверки на HONOR 50.

Репозиторий: manufact-test/nomusic  
Рабочая ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112  
Live HEAD до документационных изменений этого handoff: 20cda8e50e559317b514042e05a0fa0d74ea0fc8  
Последний runtime code commit: c7a2fbf60eaf6c362823941d6a78dba39b9c01bd  
Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.

Сначала прочитай:
1. docs/android/A1-401-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261213.md
2. docs/android/A1-400-IMPLEMENTATION-SPEC-ANDROID-REGRESSION-AND-SONG-UI-20261213.md
3. docs/android/A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md
4. docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md
5. docs/android/NEXT-CHAT.md
6. docs/android/A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md — только история.
7. Для Android regression используй исторические документы ANDROID-A1-METRICA-INIT-STATE-OBSERVER-20261112.md, ANDROID-A1-FIREBASE-PROVIDER-NAMESPACE-HANDOFF-20261113.md, ANDROID-A1-NATIVE-STARTUP-25X25-20261113.md, ANDROID-A1-OWNER-ONBOARDING-CRASH-TRIAGE-20261113.md и ANDROID-A1-NAV17-PASSPORT-PROVIDER-AUTHORITY-FIX-20261114.md.

Перед любыми изменениями получи live HEAD, проверь compare и актуальные workflow runs/jobs/logs/artifacts. После документационных коммитов HEAD изменится, поэтому не используй SHA из этого сообщения вслепую.

**Задача 1 — Android regression.** Найди последние достоверно хорошие и плохие версии на одинаковой Android device/API/ABI/workflow матрице. Исторические Android 13 ARM13 native PASS существуют: в частности, NAV17 commit 7536d7fe18cf4af7d2d10f0bb40fdfcf51222889, paired run #43632882413 и clone-alone #43632882460 прошли 25/25. Но текущий clone-alone diagnostic run #49161768142 на c7a2fbf завершился NO_GO: 25 observations / 0 resumed, publisher intentionally absent, disposable signer. Это не сопоставимый product/paired BAD и не доказанный first-bad. Standard A1-394 run #49161981773 на HEAD 20cda8e был IN_PROGRESS: JVM job SUCCESS, ARM13 job ещё выполнялся. Сначала получи его итог. Если текущий paired gate падает, найди точный first-bad commit, сравни last-good → first-bad и восстанови только минимальный виновный diff отдельным коммитом. Не откатывай всю ветку. Не ломай исторические Firebase/NAV17 исправления без доказательств.

**Задача 2 — подключение песни к нашему UI.** Существующий поток уже есть. Проследи production цепочку от MediaSession metadata и существующего FileInfo proxy до NativeCurrentSong, NativeOwnerControlPlane, publishSongState() и JS renderCurrentSong(). В ветке уже присутствуют частичные исправления:
- f37774e изменил current metadata claim: теперь он привязан к metadataCallbackSequence, а не к общему callbackSequence, который меняется на playback-state callbacks. Добавлен тест current A после playback callback и защиты от повторного binding на B.
- 8995ea8 добавил ownerEpoch/stateSequence/publisherTrackIdOwnerEpoch в NativeCurrentSong.State и публикацию этих полей в WebPanel.
- c7a2fbf усилил owner epoch guards для Publisher Track ID и signed approvals.
- 20cda8e — последующий test-only checkpoint.

Не переписывай эти участки без failing evidence. Главное незакрытое место: production вызов recentFileInfoRequests.record() в ExitCallsiteWitness.java около строки 5147 всё ещё использует overload без boolean prefetchProven; он сохраняет false. В тесте true prefetch существует, но реальный production caller его не передаёт. Найди уже существующий точный признак настоящего next-song prefetch и передавай его только если он доказан. Не выводи provenance из времени, callback order, другого Track ID, имени метода или warm-cache side effect. Если доказательства нет — ambiguous prefetch оставляй unbound; при этом обычный current-song path обязан работать. Не сравнивай MediaSession Snapshot.id с Publisher Track ID.

Проверь реальный state/payload end-to-end: title, artist, Publisher Track ID, metadata revision, ownerEpoch, stateSequence, versionStatus, canSuggest и canUpload должны относиться к одной песне и одному snapshot. Старые callbacks не должны менять новую песню. A→B→A, My Wave ↔ our songs, 12+ переключений, reopen, full app restart, late FileInfo/presence callbacks и смена owner epoch должны пройти. Две CTA всегда видимы, но при unknown/checking/error/approved/pending и неподтверждённой корреляции disabled. Бизнес-правила не менять.

**Account prompt:** это существующий safety/acceptance risk из HONOR 50, не третья задача на переписывание AccountManager. A1-398 добавил read-only witness getAuthToken/getAuthTokenByFeatures, но точный trigger системного окна не доказан. Не добавляй blanket hooks, не меняй аккаунты/ownership/account type/permissions/tokens, не нажимай «Разрешить», не удаляй аккаунты, не очищай данные и не обходи Android ownership. Если prompt появляется на HONOR 50 — acceptance FAIL, остановись и зафиксируй факт.

**Известный CI:**
- #49161981773 standard A1-394 на 20cda8e: JVM SUCCESS; ARM13 был IN_PROGRESS — перепроверить.
- #49161768142 clone-alone ARM13 на c7a2fbf: FAILURE / NO_GO, 0/25 resumed, publisher absent, disposable signer.
- #49161768208 account isolated на c7a2fbf: FAILURE, IndexError в Python contract.
- #49161768161 x64 compile на c7a2fbf: QUEUED, не PASS.
- #49161981787 owner build-only на 20cda8e: SKIPPED.
- #49146178787 x64 compile на 3a3c1f3: SUCCESS, но это не актуальный HEAD.
- #49146178730 overall FAILURE: JVM job SUCCESS, native ARM13 job FAILURE.
Все статусы обновить по live API, не переносить старые статусы как текущие.

Не трогай внутренний патч Яндекс Музыки, MAINLINE-1, frozen audio baseline, аудиотракт, Start/Stop/«Вернуть оригинал», backend/endpoints, промокод, «Сохранить диагностику», package identity, signer и UPDATE_EXISTING. Не добавляй новые Track ID sources, generic observers, detectors, polling, новые запросы к Яндексу или диагностические patches.

Делай два минимальных логических исправления отдельными коммитами. Добавь поведенческие regression tests. Пройди JVM/static, x64 compile, standard paired native ARM13 и необходимые Android runtime checks. Не собирай APK до полного PASS.

После полного PASS используй только существующий .github/workflows/android-a1-388-owner-build-only.yml. Собери одну приватную UPDATE_EXISTING APK для HONOR 50, проверь package/signer/provenance/SHA-256, создай приватный GitHub Draft Release без публикации product release. В конце передай сам APK, SHA-256, commit и ссылки на CI, подтверждение проверок и короткую инструкцию теста на HONOR 50.

Главное: не заканчивай очередным отчётом или предложением новых диагностик. Нужны обе исправленные задачи и одна реально проверенная APK.
