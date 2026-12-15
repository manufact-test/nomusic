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

Runtime source checkpoint: 7b4d37a3a23fc06133042afe7b441? **Перед изменением исходников сверить точный live SHA; известный runtime commit: 7b4d37a3a23fc06133042afe7b441?** 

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