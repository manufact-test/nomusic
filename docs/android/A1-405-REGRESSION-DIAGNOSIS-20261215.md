> **CURRENT ENTRYPOINT — 17.12.2026:** this file is historical evidence, not the current work order. Use [A1-405-NEXT-CHAT-HANDOFF-20261217.md](A1-405-NEXT-CHAT-HANDOFF-20261217.md) for execution and [A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md) for chronology. The 24025560 build succeeded; owner runtime acceptance is not recorded.

---

# ВАЖНО: ИСТОРИЧЕСКОЕ ИССЛЕДОВАНИЕ — НЕ ТЕКУЩЕЕ ДЗ

**Обновлено 16.12.2026:** после APK 24025559 владелец подтверждает отсутствие CELIKOM аудиоподмены. Исходная основная подмена ранее работала до доработок статусов; последующие изменения нарушили общий аудиопуть. DTO_PATCH и локальные Cipher/Codec traces не являются user-accepted audio. Восстановление выполнять от frozen baseline `3be79da`. **Единственное каноническое актуальное ДЗ:** `docs/android/A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md`. Всё ниже — исследование и история; следовать новому handoff.

---

# CELIKOM Android A1-405 — регрессия после combined APK, 15.12.2026

**Статус: P0 REGRESSION CONFIRMED / NOT ACCEPTED.** Этот документ фиксирует новый owner report и проверяемые source/runtime причины. Он не объявляет проблему исправленной.

## 1. Симптом владельца

После последней combined A1-405 APK владелец сообщает:

- ни одна песня больше не находится;
- CELIKOM показывает «невозможно найти песню / подождите или повторите»;
- My Wave не даёт ожидаемого результата;
- в сценарии «Наши песни» пропала подмена оригинального аудио.

Это регрессия основного пользовательского сценария. APK нельзя считать кандидатом на приёмку только потому, что она собирается и запускается.

## 2. Источник диагностики и ограничения

- Получен owner TXT: «Вставленный текст(20261215-074234).txt».
- Доступный текст содержит 1000 строк и явно маркирован как BOUNDED_PREFIX_AND_TAIL. Это не полная история logcat.
- В TXT указаны DIAGNOSTIC_BUILD=MAINLINE_1_COMPREHENSIVE_READONLY_AUDIT_20261210 и DIAGNOSTIC_BASELINE=MAINLINE_1 / OWNER_ACCEPTED_SOURCE_3BE79DA.
- TXT не содержит проверяемых A1-405 source commit, versionCode или APK SHA. Связь этой диагностики с последним owner artifact устанавливается по хронологии handoff, но не подтверждается самим TXT.
- Raw TXT, raw track IDs, названия треков и приватные данные в GitHub не добавлять.

Не переносить частичные счётчики этой сессии на все возможные песни или на все режимы воспроизведения. Они подтверждают конкретную неработающую сессию и согласуются с жалобой владельца.

## 3. Что прямо зафиксировано в TXT

### 3.1. FileInfo ID получен, но доказательство MediaItem не прикреплено

- Hook signed MediaItem-session producer зарегистрирован: MEDIAITEM_SESSION_PRODUCER / OBSERVER_READY. Это доказывает регистрацию hook, а не успешную передачу identity.
- FILEINFO_CAPTURE / CAPTURED: 5.
- FILEINFO_REQUEST / TRACK_ID_CAPTURED: 5.
- FILEINFO_MEDIAITEM_FRAME / NO_EXACT_CALL_FRAME: 5 из 5.
- FILEINFO_BIND / NO_MATCH / NO_UNIQUE_CURRENT_REVISION_CANDIDATE: 38.
- FILEINFO_BIND / PENDING / STRICT_JOIN_UNAVAILABLE: 4.
- FILEINFO_BIND / PENDING / STRICT_JOIN_STALE: 36.
- PRESENCE_DECISION / SKIPPED / NO_EXACT_PUBLISHER_TRACK_ID: 7.
- Ещё 2 PRESENCE_DECISION пропущены из-за NO_CURRENT_SNAPSHOT.
- Последний OWNER_EXPORT_SNAPSHOT: revision 4, WAITING, publisher_digest=NONE, reason=NO_EXACT_PUBLISHER_TRACK_ID; duration_ms=18459.

Ключевой факт: original FileInfo hook получает числовой Track ID, но новый строгий join не может доказать, что этот ID относится к exact MediaItem текущей ревизии. Поэтому он корректно отказывается связывать ID.

### 3.2. FileInfo response не связан с исходным Request

- AUDIO_FCK_PARSE_RESPONSE_HOOK / NO_MATCHING_METHOD: 5 наблюдений.
- Export summary: AUDIO_FCK_PARSE_RESPONSE_HOOK / NOT_REGISTERED.
- AUDIO_FCK_RESPONSE_TRACK / REQUEST_TRACKID_UNSEEN: 10.
- AUDIO_FCK_RESPONSE_JOIN / RESPONSE_NOT_ELIGIBLE: 10.
- Наблюдавшиеся HTTP status events были HTTP_2XX, однако это не даёт exact Request → Response identity.

Это отдельный blocker от отсутствующего producer frame. Response constructor/body observation сама по себе не восстанавливает точный Request. При отсутствии exact link ответ не становится допустимым для текущего запроса.

### 3.3. Аудиоподмена

- AUDIO_CHROMA120_MODE1_ORIGINAL_ROUTE / ORIGINAL_NON_OF6_RETURN: 8 наблюдений.
- AUDIO_CHROMA120_MODE0_STAGED_COUPLING / DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING зафиксирован в сессии.
- В агрегированных счётчиках есть OWNER_RESOLVE_APPROVED, OWNER_SIGNED_GRANT_VALID, OWNER_AUDIO_RANGE_VALID и FILEINFO_RESOLVE_APPROVED со значением FEW.

Следовательно, нельзя объявлять backend или выдачу signed grant полностью неработающими. Некоторые grant/audio этапы в сессии выполнялись. Но они не доказывают, что конкретный текущий Track/source прошёл полный join и что оригинальный source был заменён на CELIKOM OF6. Наблюдения ORIGINAL_NON_OF6_RETURN и DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING согласуются с жалобой на исчезновение подмены.

### 3.4. UI не выглядит первичным блокером

В этой сессии 13 WEB_EVAL_CALLBACK завершились с JAVASCRIPT_EVALUATED. Главный подтверждённый блокер находится до корректной identity binding и response join, а не в скорости выполнения JavaScript.

## 4. Подтверждённая ошибка реализации producer witness

Runtime source checkpoint: 7b4d37a3a23fc06133042afe3b44106c7ace2680.

В ExitCallsiteWitness.java:

1. mediaItemProducerCallStack объявлен как ThreadLocal<ArrayDeque<MediaItemProducerCallFrame>>.
2. installMediaItemSessionProducerWitness() создаёт frame и помещает его в ThreadLocal только на время chain.proceed() внутри signed producer method.
3. В finally frame удаляется, а пустой ThreadLocal очищается.
4. rememberFileInfoRequestTrackId() позднее вызывает currentMediaItemProducerCallFrame() и пытается прикрепить найденный frame к exact Request.
5. Если FileInfo proxy invocation выполняется после возврата producer method или на другом потоке, ThreadLocal frame уже недоступен. Все пять наблюдавшихся Request получили NO_EXACT_CALL_FRAME.
6. Hook MediaSession.setMetadata() также читает currentMediaItemProducerCallFrame(); следовательно, source capture на этом boundary тоже нельзя считать доказанным только по факту OBSERVER_READY.

**Корень ошибки:** архитектура предполагала синхронное совпадение call stack producer → FileInfo request → MediaSession metadata setter. Реальный runtime этого не обеспечивает. ThreadLocal годится только для синхронного участка одного потока; он не является механизмом передачи identity через асинхронную работу.

Это не повод убрать строгую проверку. Нужно исправить способ передачи точного identity evidence.

## 5. Отдельная ошибка FileInfo Call → Response

В ExitCallsiteWitness.java после original FileInfo proxy вызова сохраняется exact Call instance через rememberFileInfoCallRequest(), после чего installFckOkHttpCallParseResponseWitness() пытается найти parseResponse method через FckOkHttpCallContract.matchingParseResponseMethodsForInstance().

В runtime этот поиск возвращает NO_MATCHING_METHOD. Поэтому hook не получает exact response boundary, а fileInfoRequestForResponse() не может вернуть исходный Request. Диагностика показывает REQUEST_TRACKID_UNSEEN и RESPONSE_NOT_ELIGIBLE.

Следующий проход обязан исследовать фактический runtime Call/delegate/Response path и найти реальную точку, где один и тот же Call identity возвращает Response. Не связывать ответ по URL, track ID, времени, порядку или близости событий.

## 6. Почему прежние тесты пропустили дефект

PublisherFileInfoRevisionJoinTest проверял положительный сценарий, вручную вызывая attachMediaItemWitness() и прикрепляя заранее известный MediaItem к synthetic Request.

Это проверяет логику join при уже существующем witness, но не проверяет, может ли приложение реально перенести producer MediaItem в более поздний асинхронный FileInfo Request. В тестах не воспроизведён жизненный цикл ThreadLocal frame: producer возвращается, затем FileInfo request приходит позже/на другом потоке.

Нужен integration-level regression test, который повторяет реальный порядок и concurrency:
- producer hook enters;
- producer method returns и ThreadLocal frame очищается;
- FileInfo proxy вызывается позднее, в том числе с другого executor/thread;
- exact MediaItem identity должна быть передана только по доказанному source-level handoff;
- stale, missing, conflict, ownerEpoch mismatch и source/PeriodID switch остаются fail-closed.

Отдельно тестировать реальный exact Call → Response association и сценарий, когда parseResponse method не найден.

## 7. Обязательное направление исправления

### A. Producer → asynchronous FileInfo / MediaSession witness

- Повторно проследить pinned signed-original producer method и фактическую асинхронную цепочку до FileInfo API и MediaSession.setMetadata().
- Заменить ThreadLocal-only lifetime на доказанный explicit identity handoff, переживающий реальный async boundary.
- Допустим только exact object/reference association с bounded lifetime, weak references, ownerEpoch, producer callSequence и повторной проверкой current source generation, live PeriodID, Track/wrapper/Album/source, selected MediaSession и metadata revision.
- Найти место, где original code сохраняет/передаёт конкретный MediaItem или объект запроса. Не создавать ассоциацию из предположения.
- Если signed-original causal edge не найден, результат должен остаться UNAVAILABLE; не подделывать MATCH.

### B. FileInfo Call → Response

- Исследовать runtime concrete Call class, delegate chain, classloader и реальные методы ответа на pinned Android/Yandex runtime.
- Исправить exact parseResponse target discovery или использовать другой доказанный exact response boundary.
- Сохранить Request → Call → Response identity через bounded weak references и conflict checks.
- Добавить runtime contract tests на точный call/response, missing call, different response, duplicate/conflict, collected reference и method-not-found.
- Не использовать track ID, URL, time-window, order или raw response text как замену identity.

### C. Stage B / audio replacement

- Проследить, почему current source setter / proof отсутствует и почему Mode1 возвращает ORIGINAL_NON_OF6_RETURN.
- Разделить identity blocker, FileInfo response blocker и независимые причины Stage B deferral.
- Добиться положительного exact join для разрешённого current track и корректного fail-closed для неподтверждённого/неразрешённого трека.
- Проверить реальную подмену оригинального аудио на CELIKOM source; одних grant counters или build tests недостаточно.

## 8. Жёсткие ограничения

- Не ослаблять Publisher ID semantic gate, selected-session, ownerEpoch, revision, metadata/callback sequences, source generation, PeriodID, ambiguity, prefetch и stale-response guards.
- Не связывать MediaSession ID и Publisher Track ID.
- Не использовать title/artist, queue index, порядок, время, числовой формат ID, первый candidate или один callback.
- Не добавлять polling, новый observer, новый endpoint или второй источник текущей песни.
- Не менять frozen audio baseline 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261, MAINLINE-1, Cipher, decoder, AudioTrack, renderer/audio routing и Start/Stop/Restore.
- Не переписывать уже интегрированный Android Account / Passport P0.
- Не коммитить raw owner TXT или приватные данные.

## 9. Acceptance

A1-405 остаётся NOT ACCEPTED, пока не выполнено всё:

1. Реальный async producer → FileInfo witness работает для exact текущего трека.
2. FileInfo Request → Call → Response связывается по точной identity.
3. Положительные и отрицательные semantic join tests проходят.
4. My Wave и «Наши песни» снова корректно распознают текущую песню.
5. CELIKOM подмена оригинального аудио работает для approved own track; при отсутствии approved версии оригинальный playback не ломается.
6. Быстрые переключения, pause/resume, background, screen lock/unlock и повторное открытие панели не переносят старую identity/status.
7. Suggest/Upload остаются fail-closed до точного ID и допустимого статуса.
8. Account / Passport P0 не регрессировал; owner prompt отдельно проверен на HONOR 50.
9. Полный CI/build/provenance/signer/Redroid gate пройден.
10. Владелец подтвердил реальный PASS на единственном HONOR 50.

**Вывод:** текущая APK — регрессия, а не кандидат на приёмку. Следующий чат должен исправить две exact identity цепочки и восстановить аудиоподмену до следующей установки.

---

## 10. Implementation checkpoint — 15.12.2026, после owner regression

Кодовый HEAD перед documentation update: bf2eb3839369ed33a079ab0e9b9f72e1154e68e9.

### 10.1 FileInfo Call / Response implementation progress

Последовательность изменений в существующей ветке:
- 244fd6537525df1bb5c11c4b954cae82b95d6fce — добавлены отдельные weak identity maps для Retrofit Call, raw OkHttp Call и Response; несколько точных delegate Call identities могут принадлежать одному Request; добавлены correlation tests.
- 6c7b304d5b7f6d7f387a7c8a942950602e227f1c — добавлен OkHttp factory/response boundary и exact raw Response → Retrofit Response mapping; original Response constructor вызывается один раз.
- fcedad86bec61c40216bc6a2fee82a6331371148 — исправлена readiness tracking ошибка в raw OkHttp hooks.
- 514d8bb5eb0f05088f4d3183b94286bb408c1ea6 — fail-safe guards вокруг диагностических interceptors, exact Response receiver mapping и summary counters.
- bf2eb3839369ed33a079ab0e9b9f72e1154e68e9 — добавлены Retrofit Call enqueue/execute hooks. Request scope охватывает позднее создание raw OkHttp Call внутри Retrofit execution, а не только первоначальный API proxy invocation.

Новая последовательность, которую необходимо подтвердить на runtime:
FileInfo Request → Retrofit Call/delegate → Retrofit enqueue/execute scope → OkHttpClient.newCall → raw OkHttp Call → raw callback/execute Response → Retrofit Response constructor/body → тот же Request.

### 10.2 Тесты и compile

- Actions #49565222754 — SUCCESS на bf2eb383. В логах явно присутствуют:
  - A1_405_PUBLISHER_FILEINFO_REVISION_JOIN_TESTS_PASS;
  - A1_405_FILEINFO_CALL_RESPONSE_CORRELATION_TESTS_PASS;
  - FCK_OKHTTP_CALL_RESPONSE_CONTRACT_PASS;
  - 247 current-song/state/stale-action/version cases;
  - 90 trace/correlation/privacy/dedup/buffer cases;
  - embedded WebPanel сценарии;
  - retained A1-392/A1-393/A1-396/A1-397 tests.
- Actions #49564414129 — SUCCESS, source compile-only на 514d8bb5; BUILD SUCCESSFUL. Никакого APK output.
- Actions #49565222855 — SUCCESS на bf2eb383: seven private targets generated, javac BUILD SUCCESSFUL, cleanup complete, no APK.
- Actions #49565222922 — validation job SUCCESS, build-and-deliver SKIPPED, artifacts отсутствуют. APK не создавалась.

Промежуточный compile #49564114144 на 6c7b304d завершился ошибкой: undefined readiness variable в ExitCallsiteWitness.java. Исправлено в fcedad86; последующий compile #49564414129 прошёл.

### 10.3 Отдельный отрицательный результат producer audit

Narrow signed-original audit в Actions #49564414129 завершился технически успешно, но содержательный verdict:
MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN.

Direct producer call count = 0; metadata field owner/receiver path не совпал; field writer не найден. Это не доказывает causal identity handoff. Существующий ThreadLocal producer frame по-прежнему не переживает producer return и async boundary. Не называть OBSERVER_READY или audit workflow SUCCESS доказательством MediaItem witness.

### 10.4 Текущий вывод

Call/Response source code получил более правильную точку request scope — Retrofit enqueue/execute. JVM correlation/contract tests прошли. Но actual runtime Call → Response association ещё не доказана на HONOR 50. Producer → async MediaItem handoff остаётся отдельным открытым P0 blocker. Stage B replacement не восстановлена и не принята. No APK / no owner install / no product release.


## 11. Final source compile-only result for latest code checkpoint — 15.12.2026

Actions #49565222855 on code commit bf2eb3839369ed33a079ab0e9b9f72e1154e68e9 — **SUCCESS**.

- Pinned signed original XAPK verified.
- Narrow MediaItem handoff audit executed; semantic verdict remains MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN.
- Seven ephemeral private targets generated.
- Android module Java compile completed: BUILD SUCCESSFUL.
- Cleanup step completed; generated private targets and build output removed.
- Explicit marker: A1_405_ANDROID_SOURCE_COMPILE_ONLY_PASS_NO_APK.
- No APK assemble, signing, upload or owner delivery was performed.

This confirms source compilation of the Retrofit enqueue/execute scope change. It does not prove producer async MediaItem identity, real device Call/Response mapping or Stage B audio replacement.


## 12. Implementation follow-up — 15.12.2026, code 1f1b803

Latest code commit: `1f1b80398c9976bedaae938e9ea84f4388561b17`.

### Producer handoff implemented

A bounded weak registry now retains the exact MediaItem argument from the signed producer after the original call returns. Later FileInfo/MediaSession callbacks can resolve it only when the existing live renderer witness independently returns the same object reference. The current renderer witness revalidates the exact live SLOT_B/PeriodID, source generation, source tuple and ownerEpoch before the producer frame is accepted. No ID/title/artist/queue/time/order inference was added.

The new regression test covers producer return, ThreadLocal cleanup, a later executor/thread, exact same object, different object, ownerEpoch mismatch and expiry. It passes in Actions #49570862711.

### FileInfo replacement gate strengthened

The FileInfo response patcher now requires `joined == true` before it can request the signed grant and patch the DTO. A response without the exact current-source join remains original. The Call/Response JVM correlation and execution-scope tests pass, but actual runtime Request → Retrofit Call → OkHttp Call → Response → Retrofit Response association remains unconfirmed on HONOR 50.

### Stage B diagnosis

The old owner TXT is evidence from the regressed APK:
- Mode1 is a read-only observer; its original return is passed through unchanged. Mode2 selected the original Exo player in that session.
- Mode0 deferred because the exact current setter/proof and first-open source chain were not fully attested. The same TXT records missing exact IR8 factory linkage and `CURRENT_SOURCE_NOT_ATTESTED`.
- These are separate fail-closed experimental routes. Do not force an Of6 return or bypass the setter/PeriodID/first-open guards. The mainline replacement to validate is FileInfo → exact Response/current-source join → signed CELIKOM URL → existing Cipher/audio path.

### Validation

- Actions #49570862711 — test-only regressions SUCCESS.
- Actions #49570862801 — pinned XAPK verified, six existing plus new MediaItem target generated, Android Java compile BUILD SUCCESSFUL, cleanup complete, no APK.
- Actions #49570862963 — owner validation SUCCESS; build-and-deliver SKIPPED.
- Narrow field-register audit still returns `MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN`. This remains a negative verdict for that original field/register path; it is not the verdict for the new exact renderer-reference bridge.

**A1-405 remains NOT ACCEPTED.** Runtime identity, real Call/Response mapping, actual CELIKOM audio replacement and HONOR 50 owner acceptance remain open. No APK was created.


## 13. Successful rebuilt owner diagnostic APK — 15.12.2026

After correcting owner CI source-list, stale version assertions and the clone-only outer AndroidManifest version update, the owner build on `b54bfaa7cd0a352aa8d080dc1b2eb96de7e10d20` completed **SUCCESS** in [Actions #49589453723](https://github.com/manufact-test/nomusic/actions/runs/49589453723).

The single APK passed persistent owner signer/package/version proof and Redroid Android 13 startup. Artifact `celikom-a1-405-honor50-apk` (ID 16905101848) contains APK SHA-256 `d99591f87e73396616b0dcbcec0cdf0762801cb6d40d4bc8c4d9370368b989e6`, versionCode 24025543, persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, UPDATE_EXISTING only. No product release.

**This validates packaging and startup, not song search, real FileInfo Request/Response join or audible CELIKOM replacement.** These P0 blockers require direct HONOR 50 verification with a new diagnostic TXT. Account/Passport P0 remains completed/out of scope. A1-405 is still NOT ACCEPTED.


## 15. Diagnostic comparison handoff — after the successfully built 24025543 APK

Historical old-owner TXT markers (`NO_EXACT_CALL_FRAME=5/5`, `FILEINFO_BIND/NO_MATCH=38`, `STRICT_JOIN_STALE=36`, `AUDIO_FCK_PARSE_RESPONSE_HOOK/NO_MATCHING_METHOD=5`, `REQUEST_TRACKID_UNSEEN=10`, `RESPONSE_NOT_ELIGIBLE=10`) **must not be presented as the results of the new APK**.

New build source `b54bfaa7`, Actions #49589453723 SUCCESS, artifact 16905101848, APK versionCode 24025543. Real owner runtime diagnostic has not yet been provided. A1-405 remains NOT ACCEPTED.

On receiving the user's ONE new complete HONOR 50 TXT in the next chat, examine separately:
1. Exact producer handoff `MEDIAITEM_SESSION_PRODUCER`, `FILEINFO_MEDIAITEM_FRAME` (`EXACT_PRODUCER_WITNESS_ATTACHED` vs `NO_EXACT_PRODUCER_WITNESS`), `FILEINFO_BIND`, source generation, live PeriodID, ownerEpoch and current revision, `PRESENCE_DECISION`.
2. Exact FileInfo Request → Retrofit Call / enqueue/execute → OkHttp Call → raw Response → Retrofit Response: `AUDIO_FCK_PARSE_RESPONSE_HOOK`, `AUDIO_FCK_RESPONSE_TRACK`, `AUDIO_FCK_RESPONSE_JOIN`; distinguish successful hook registration from an actual same-object response correlation.
3. Approved *own* song actual CELIKOM audible source versus original; negative no-version original playback; do not infer source handoff from status/grant counters. Treat Mode0 deferred/Mode1 observer outcomes as separate diagnostics.

Preserve owner log privacy (never commit raw TXT/track titles/IDs/tokens), all exact identity/stale guards, and frozen audio. Fix the earliest real failing causal edge with positive and negative regression tests before contemplating one further justified APK. Canonical full handoff: `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md`.


---

## Addendum — 24025559 owner audio FAIL and exact current runtime gates (16.12.2026)

The owner reports that 24025559 restores the earlier status wording but CELIKOM audio substitution is absent. This confirms that the status-only recovery did not recover the audio behavior.

### Diagnostic 24025559

File CELIKOM-A1-Diagnostics-1797453109165.txt explicitly identifies V24025559 (the separate file CELIKOM-A1-Diagnostics-1797450053965.txt identifies V24025558).

Observed counters:
- 4 AUDIO_FCK_ORIGINAL_SOURCE_WITNESS / UNAVAILABLE.
- 4 AUDIO_FCK_RESPONSE_TRACK / REQUEST_TRACKID_UNSEEN.
- AUDIO_FCK_RESPONSE_JOIN: 2 RESPONSE_NOT_ELIGIBLE, 2 NO_CURRENT_SOURCE.
- FILEINFO_BIND: 29 NO_UNIQUE_CURRENT_REVISION_CANDIDATE, 2 STRICT_JOIN_UNAVAILABLE, 7 STRICT_JOIN_STALE.
- 2 AUDIO_FCK_REPLACEMENT / FILEINFO_DTO / PATCHED.
- 8 AUDIO_CHROMA120_MODE1_ORIGINAL_ROUTE / ORIGINAL_NON_OF6_RETURN.
- Mode0 DEFERRED_NOT_ELIGIBLE.
- AUDIO_EXO_FIRST_OPEN_CURRENT_SOURCE_GATE / CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED.
- AUDIO_EXO_FIRST_OPEN_ARM_GATE / CURRENT_SOURCE_NOT_ATTESTED.
- AUDIO_STAGE_B_STATUS / CELIKOM_REPLACEMENT / NOT_CONNECTED.

The two DTO patches and one correlation with Cipher/codec/AudioTrack activity are not proof of CELIKOM bytes reaching the exact selected current source. The response/request and current-source witnesses are still unavailable/stale, while the observed Mode1 route returns original non-OF6 and Mode0 does not arm.

### 24025557 is not a proven audio-good rollback

A prior recovery note incorrectly promoted the seven 24025557 DTO_PATCH events to an owner-confirmed working replacement. This is withdrawn. No explicit owner confirmation of audible CELIKOM replacement on 24025557 was found in the retrieved conversation context. The 24025557 diagnostic is not an audio acceptance test.

### APK 24025557 vs 24025559

Direct comparison of the two owner APK artifacts found 6587 outer ZIP entries each, with five outer entries differing. The embedded module APK ZIP binary differs, but all nine extracted module APK entries have identical SHA-256 contents, including classes.dex, classes2.dex, classes3.dex, manifest and resources. The rest of the outer APK payload (including embedded origin.apk and loader) is identical. Thus 24025559 did not introduce new extracted module class content compared with 24025557. This does not by itself explain the owner runtime discrepancy and must not be used to dismiss the reported failure.

### Required action

Restore audio-critical logic from frozen baseline 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 using scoped changes. Do not revert the whole A1-405 branch: preserve status-only UI and completed Account/Passport P0. The authoritative execution plan is A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md.
