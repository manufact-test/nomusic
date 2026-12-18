# CELIKOM Android A1-438 — три стратегии Stop/Start: поэтапное исследование

**Создано:** 18.12.2026 по прямому решению владельца. **Режим работы:** по одной стратегии за раз, с сохранением результатов каждого шага. Этот документ — карта вариантов, не разрешение на рискованные runtime-правки и не свидетельство починенного звука.

## Исправление постановки задачи от владельца 19.12.2026 — приоритет над прежними NO-GO

**Каноническая инструкция для непрерывной реализации №1→№2→№3:** [A1-P0-STOP-START-THREE-STRATEGY-EXECUTION-DZ-20261219.md](A1-P0-STOP-START-THREE-STRATEGY-EXECUTION-DZ-20261219.md). **Готовое первое сообщение:** [A1-P0-STOP-START-CHAT-FIRST-MESSAGE-20261219.md](A1-P0-STOP-START-CHAT-FIRST-MESSAGE-20261219.md). Здесь ниже — история проверок, в том числе по ошибочно зауженному future-only условию; она не заменяет новое ДЗ.


**Stop должен выключать CELIKOM, Start — включать.** Пользователь принимает **ЛЮБОЙ рабочий момент переключения:** прямо в текущей песне или со следующей. Требование «никогда не менять / не переоткрывать current Player, Period, position» было **ошибочно добавлено ассистентом** и отменено. Допустимо исследовать корректное пересоздание текущего источника, повторный оригинальный FileInfo/DTO, seek/reprepare/reselect и точечное переключение следующего трека. Не требовать бесшовности, но не смешивать AAC/MP3 внутри открытого декодера и не делать ненужных сбоев.

Предыдущие A1-445/447/450 — **NO-GO исключительно для конкретных жёстких current-safe/future-only схем**, а НЕ запрет пользовательских вариантов. Возобновить работу над фактическим исправлением, включая прямой переотбор источника с новой одобренной версией. Подписанные гранты, корректные issuer Track/Album/Edition там, где они требуются, owner/session, безопасность данных и отрицательные тесты остаются обязательными. P0 OPEN до живой акустической проверки; APK собирает только главный чат.

## Исходное состояние (не терять)

- Репозиторий `manufact-test/nomusic`, ветка `fix/android-a1-438-start-recovery-panel-stability-20261218`, начало проверки: HEAD `1f2e73a61393c018e23736b8e078fd35d3fad1b3`.
- На HONOR 50 всё ещё подписанная `24025586`. Stop не прерывает текущую песню и даёт оригинал на следующей; **Start не возвращает слышимую одобренную версию CELIKOM на следующей песне — P0 OPEN**.
- Подтверждено: во время Stop Яндекс заранее получил **оригинальные** FileInfo для трёх будущих песен. После Start grants вновь успешно получены, но для выбранного подготовленного источника нет доказанного повторного FileInfo→DTO_PATCH; первый open отклонил deferred admission и остался AAC. Дамп содержит пропущенные события, не делать абсолютных выводов по отсутствию строки.
- Принятый ранее путь CELIKOM: `original FileInfo response → signed grant → DTO_PATCH → Cipher → MPEG → AudioTrack`. Не ломать.
- A1-439: 13 Exo queue methods; ни один не доказывает safe future-only original FileInfo refresh. A1-440: 1 direct original FileInfoApi caller, 7 source-constructor/selector callers, 0 общих direct/one-hop родителей; длинная coroutine/async цепь **не исключена**.
- P1/P2 в этой ветке уже реализованы в исходниках (стабильность окна C/CTA/статуса/диагностики, сообщения Start/Stop, ограниченное ожидание авторизации VPN), но **не выпущены**. Сохранять и проверять на регрессии.

## Общая гипотеза

**Не путать работающий движок и слышимый выбор.** При Stop CELIKOM может продолжать авторизацию, проверку каталога и безопасную подготовку подтверждённых аудиокандидатов; Stop/Start управляют **лишь политикой звучания для новых, ещё не потреблённых источников**, не ломая текущий Player/MediaPeriod. Кнопки «Загрузить версию» и «Предложить песню» относятся к каталогу, независимо от слышимого режима. «Четвёртый невозможный фактор» пользователя — метафора отдельного **audible-policy gate**, НЕ умышленная ошибка загрузки/декодирования и НЕ ослабление проверки grants.

Важное ограничение: **простой флажок на уже обработанном FileInfo не сработает после Start**. Нет гарантии «строго следующий трек», если он был материализован/открыт до изменения режима. Не обещать без доказанного safe future source replacement.

## Вариант 1 — непрерывная готовность CELIKOM + отдельный ранний выбор звучащего источника (первый в очереди)

**Принцип:** signed grant/разрешённый CELIKOM-кандидат подготавливается независимо от Stop. Перед окончательным построением/first-open источника для *точно идентифицированного будущего трека* gate выбирает ORIGINAL при Stop либо CELIKOM при Start, не касаясь текущего трека. Не генерировать ошибку для «fallback»: оригинал должен быть нормальным штатным кандидатом.

**Заготовки:** `ExitCallsiteWitness.java` и `Native120LiveChildFactory120.java`, read-only source-first `Native120Mode0Ir8ChildBridge`, original source descriptor/child factory. У экспериментального Child пути есть доказательственные разрывы: parent `Of6` vs derived child-owned `Of6`, недостаточная независимая issuer Album/Edition/selected Period до first-open, `DEFERRED_ADMISSION_REJECTED`. Исправление одного сравнения identity без issuer proof НЕ является GO.

**Мини-шаги:**
1. **Только чтение:** сверить live branch и точные оригинальные FileInfo→download descriptor→child/source factory→MediaPeriod/first-open точки; отличить prefetch от выбранного следующего трека, подтвердить, когда кончается возможность выбора. Читать существующие статические signed-audits, без публикации XAPK/обфусцированных private methods.
2. **Точечный доказательный аудит или безопасное наблюдение:** проследить 1 original FileInfoApi caller через coroutine/async continuation к реально выбранному future source; оценить наличие границы до first-open и необходимые track/album/edition/owner/period proofs. Если данных недостаточно, зафиксировать, *какое конкретное свидетельство нужно*, и расширять исследование, а не сразу «NO-GO».
3. **Изолированная модель policy** с тестом `Stop-era original FileInfo prefetched → Start → still-unopened next source selects approved CELIKOM`. Никогда не считать поздний grant успешной заменой уже выбранного original source.
4. Только при подтверждённой source-boundary — минимальный runtime implementation, anti-stale generations, затем полные CI/owner checks. Никакой APK до реального source-fix gate.

**GO:** exact future Track/Album/Edition/Session + signed grant до source consumption, проверяемая точка выбора, original штатно сохраняется, current не меняется. **NO-GO для текущего подварианта:** из доказанного lifecycle следует, что original для N+1 уже открыт до доступного gate или не хватает безопасной issuer/selected идентичности. Тогда исследовать верхнюю границу, а не ослаблять защиту. Не объявлять весь вариант невозможным на основании одного неудачного hook.

## Вариант 2 — две *возможности* воспроизведения, одна выбранная (второй)

**Принцип:** original metadata/source сохраняется, CELIKOM signed candidate подготавливается параллельно; на безопасной границе строится/активируется **только один** выбранный source. Два одновременно декодируемых AAC/MP3, `MergingMediaSource` для альтернатив и слепое переключение PCM — не цель.

**Что проверять:** момент подготовки Яндексом будущего MediaItem; можно ли держать CELIKOM-кандидат независимо от уже materialized original; кеширование, offline/VPN, ресурсная нагрузка; совпадение exact album/edition и периодов. Положительный тест: N+1 original заранее известен, Start до его first-open, корректный selected CELIKOM, дальнейшие треки и быстрые skip; отрицательный тест после first-open. Если доступен только один уже открытый source, переходить к варианту 3, не «ломать» его.

## Вариант 3 — безопасная замена/пересоздание *только будущего* source (третий, резервный)

**Принцип:** если Яндекс слишком рано создаёт оригиналы, доказать поддерживаемую операцию замены ровно future MediaItem/source без stop/seek/reselect current и с повторным прохождением безопасной фабрики/grant. Современный Media3 поддерживает playlist replacement концептуально, **это не доказательство наличия нужной точки в pinned Yandex**.

**Что проверять:** точный original future holder/source identity, гарантии `future != current`, отсутствие открытых/потреблённых samples, повторный source construction и FileInfo или иной подтверждённый новый выбор; карта races/skip/offline. A1-439 показал, что два непрозрачных queue writers НЕ подтверждают такой механизм. Не вызывать их вслепую. Допускается идти выше Exo queue: source/track producer, coroutine/async lifecycle.

## Не повторять

A1-413–A1-427 (retained DTO, unverified reprepare/reload, dedupe, прежние rollback), Player.stop/pause, seek, current reselect, late DTO mutation, принудительная ошибка decoder/URL, подмена AAC байтами MP3 после first-open, ослабление подписей/grants/identity/edition, выдача UI/статуса за доказательство звука. Не менять backend, аккаунты, данные, подпись, принятый audio baseline; не публиковать приватные логи/XAPK/IDs.

## Тесты и выпуск

Сначала source-level causal proof и негативные тесты Stop-era original prefetch; затем regression: Stop→next original; Start→первый допустимый approved CELIKOM; ещё 2–3 approved; быстрые skip/Stop/Start, переключение аккаунта, stale async, offline/VPN, unopened vs first-open boundary, стабильная панель C. Current track не останавливать, не перематывать и не перезапускать. Только после доказанного runtime fix, полного CI и подписанной сборки допускается **одна приватная UPDATE_EXISTING APK**, `versionCode>24025586`, прежний package/certificate. P0 PASS — лишь после акустического подтверждения владельца HONOR 50.

## Журнал движения (дополнять после каждого этапа)

- **2026-12-18 / сохранение плана:** варианты 1→2→3 зафиксированы. На этом этапе ни один из новых подходов ещё не прошёл runtime/source-acoustic proof; никакой APK не создавалось.
- **Следующий этап:** вариант 1, чтение реального source lifecycle и точечный fail-closed доказательный эксперимент. Сначала факт, затем код.

**Ссылки на основную передачу:** [A1-438-NEXT-CHAT-FIRST-MESSAGE-20261218.md](A1-438-NEXT-CHAT-FIRST-MESSAGE-20261218.md), [NEXT-CHAT.md](NEXT-CHAT.md), [полное A1-438 ДЗ](A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md).

## Вариант 1 — первый реальный checkpoint после чтения оригинальных хуков (18.12.2026)

- **Факт 1.** В действующем \`NativeOwnerControlPlane.stop()\` одновременно инкрементируется owner epoch, очищаются warm/prefetch grants, \`enabled=false\`, прекращается owner bridge. Это **не** независимый слышимый выключатель; вариант №1 потребует разделить готовность/авторизацию и audible-policy, но **не** менять owner lifecycle до подтверждения source choice.
- **Факт 2.** Рабочий \`processFckFileInfoResponse\` меняет DTO непосредственно при обработке конкретного оригинального ответа и подписанного grant. Для уже обработанного во время Stop original FileInfo повторный Start не запускает этот patch. Добавлять «четвёртый фактор» только сюда недостаточно.
- **Факт 3.** \`Native120SourceFirstAdapter\` уже содержит модель **original fallback** и \`Selected\` по exact publisher Track/Album/Edition/selected Period/queue. \`Native120LiveChildFactory120\` запускает эту ветку с оригинального Child/Factory, но не гарантирует выбор **будущего** источника: её допуск зависит от независимой issuer-справки + selected current Period; в старой диагностике первого открытия \`DEFERRED_ADMISSION_REJECTED\` и отсутствие issuer Edition. Разница parent и derived \`Of6\` дополнительно проверяется, но её нельзя «исправить» снятием identity-условия.
- **Факт 4.** В оригинальной подписанной цепочке проект уже наблюдает \`GetFileInfoDto → native download descriptor → Exo source factory/DataSource\`, однако связь одной конкретной future FileInfo coroutine и выбранного future source остаётся неаттестованной. «Source построен» и «Source выбран / first-open» — разные стадии.
- **Подготовленный эксперимент:** \`ci/a1_441_future_source_choice_callgraph.py\` (4 негативных unit tests) продолжает A1-440 на 2–4 прямых ancestry уровня, классифицирует coroutine-shape, пишет только агрегаты и не трогает audio. Подписанный CI: [run #50386917104](https://github.com/manufact-test/nomusic/actions/runs/50386917104). На момент этого checkpoint A1-441 шаг прошёл; остальная компиляция/окончательный вывод ещё подлежит проверке в логах.
- **Текущий вывод:** вариант №1 **не отклонён и не реализован**. Следующий исследовательский вопрос — не «можно ли зафиксировать policy-флаг», а «есть ли ещё не потреблённый future source + exact signed issuer edition *до* first-open, где флаг можно безопасно применить». Никакой device/owner APK не создавалось.


## A1-441 — подписанная read-only проверка варианта 1 завершена (18.12.2026)

- **CI PASS:** [GitHub Actions #50386917104](https://github.com/manufact-test/nomusic/actions/runs/50386917104). 4 новые negative unit tests PASS; подписанный оригинальный XAPK проверен; старые A1-439/440 и MediaItem source audit PASS; полный original-pinned Android Java compile PASS, **без сборки APK**.
- **Точный bounded callgraph:** original FileInfoApi direct caller — **1**, оригинальные source constructor/setter callers — **7**. Глубины прямых родителей 0..4: для FileInfo \`[1,2,2,1,0]\`, для Source \`[7,11,11,3,3]\`; **ноль пересечений на каждом уровне и в накопленном наборе вплоть до depth=4**. Лимит сканирования не достигнут, результаты не усечены.
- **Неожиданный полезный факт:** из 7 прямых source-caller методов **3** имеют coroutine/continuation-форму; такой признак есть и выше в цепочке. У единственного непосредственного FileInfoApi caller такого прямого признака нет. Это подсказка о **возможном асинхронном разрыве**, но ещё не доказанная связь между теми же future Track и MediaSource.
- **Граница вывода:** отсутствие общего метода до 4 прямых уровней НЕ означает, что безопасная точка source-choice отсутствует. Прямой вызов не включает coroutine scheduler, resume, field/heap handoff, virtual/interface dispatch; найденное пересечение даже при наличии не доказывало бы selected future source. Не снимать publisher identity, Album/Edition/selected Period или signing gates.
- **Следующий минимальный шаг варианта 1:** исследовать **конкретный original FileInfoApi call result / continuation-object / field-handoff** до source-producer coroutine по объектной идентичности и стадии lifecycle; проверить, какие стадии происходят до \`MediaSource.createPeriod/first-open\`. Поддерживать negative test для уже materialized stop-era original N+1. Если существует недоступная до первого открытия selected issuer-граница, искать более ранний оригинальный Track/Edition receipt, а не изменять ByteRoute поздно.
- **Решение на checkpoint:** **продолжаем вариант 1**, не перескакиваем сразу к вариантам 2–3 и не переписываем audio runtime на основе static graph. P0 открыт, подписанная v24025586 остаётся на владельческом HONOR 50; подписанной новой APK нет.

## A1-442 / A1-443 — signed FileInfo HTTP handle → coroutine wrapper (19.12.2026)

- **Экспериментальная ветка:** `experiment/android-a1-stop-start-p0-20261219`. Анализатор `android/native-yandex-hooklab/ci/a1_442_coroutine_field_handoff_audit.py`, 10 изолированных негативных тестов и read-only CI `.github/workflows/android-a1-442-signed-async-handoff-readonly.yml`. Финальный **PASS**: [signed CI #50392393990](https://github.com/manufact-test/nomusic/actions/runs/50392393990), HEAD `b1b5d6d3470df4b22406d6aafa8cf7e18ea0b02f`. Оригинал: pinned XAPK SHA/issuer/16 splits, signed DEX; приватный вход удаляется после CI. Нет APK/релиза/аудиопатча/экспорта приватных DEX.
- **Доказанное звено №1:** у одного exact `FileInfoApi` caller оригинальный результат — типизированный HTTP-handle, непосредственно за вызовом есть `move-result-object`. После устранения ложного обрыва alias на безрезультатном `iput` результат достигает **ровно одного** следующего вызова, где совпадают **конкретный регистр** и тип параметра `retrofit2.Call`; тот же target принимает Kotlin `Continuation` и возвращает общий `Object`. Это не простое совпадение callgraph и не доказательство готовой DTO.
- **Доказанное звено №2 (bounded внутри target):** целевой метод **один**, его определение присутствует в подписанном DEX; параметр `retrofit2.Call` трассируется по CFG до вызова публичного Retrofit interface-метода как **receiver** и до другого вызова как **argument**. По трассе **0 неизвестных состояний**, **0 прямых сохранений этого HTTP-объекта в поля** и **0 прямых return этого объекта**. Названия приватных методов, полей, URL, track/album IDs и media не выводятся. Конкретный callback/resume и полученная DTO пока **не привязаны к выбранному source**; эти два типа вызываемых методов ещё не являются доказанным source-choice.
- **Отрицательная граница:** `26` общих точных field-ID в широком контексте owner и source-reader — лишь пересечение структуры; **не** один heap-объект, не future N+1 и не Edition/Period/first-open proof. Совпадений field-store самого HTTP-result с source-reader **0**. Нельзя считать каталог/статус/DTO_PATCH независимо от audio фактом звучания.
- **Runtime review без правок:** `NativeOwnerControlPlane.stop()` сбрасывает epoch/grants/owner bridge; `processFckFileInfoResponse` обрабатывает один конкретный оригинальный ответ, а повторный Start не повторяет уже использованный Stop-era FileInfo. `Native120LiveChildFactory120` и `CelikomMode0SourceFirstChild120` имеют fail-closed current Period/issuer Edition first-open gate; наличие deferred структуры **не** доказывает ещё живой future source. Не снимать gate и не делать current Player stop/seek/reselect.
- **Следующий минимальный шаг варианта №1:** из этого **конкретного** Retrofit/suspend consumer проследить реальный callback/response и его DTO до coroutine/Source producer, затем доказать тот же ещё **не открытый** N+1 Track/Album/Edition и точку выбора source *до* first-open; на стоп-эру держать audio-policy отдельно от готовности, только после causal proof. Не тестировать на телефоне недоказанный hook; если раннего безопасного выбора не найдётся, оставить варианты №2/№3 открытыми и документировать почему. Обязательные негативные кейсы: Stop→будущий original, Start→будущий approved, Stop/Start races, stale account, offline/VPN, быстрый Next, current audible continuity.
- **Статус:** **P0 OPEN, вариант №1 продолжается**. Изменения находятся только в экспериментальном read-only audit/test/workflow; основная Android-ветка не изменена, APK не собрана. **Главному чату интегрировать нечего; сообщение о fix/phone verification пока не отправлять.**

 
## A1-444 / A1-445 — bounded verdict по варианту 1 (19.12.2026)

- **Signed CI PASS:** [A1-444 #50394166173](https://github.com/manufact-test/nomusic/actions/runs/50394166173), [A1-445 #50394514605](https://github.com/manufact-test/nomusic/actions/runs/50394514605), 6 последних негативных/source-contract тестов PASS (и 10 A1-442/443). Pinned 16 issuer-signed splits проверены, APK не создавалась.
- 11 original DTO-typed методов ↔ 7 original source roots: 0 direct calls, 0 exact DTO writer→source reader fields; source-first future identity и first-open пока **не доказаны**. Отсутствие прямых связей не исключает coroutine/heap handoff.
- **Строгий текущий блокер:** `NativeEarlySourceLifecycleBridge.onCertifiedOriginalSourceWithDuration` нигде не вызывается в hook-модуле (единственное совпадение имени метода — объявление). Только эта функция создаёт `certifiedPublisherSource`; `certifiedCurrentQueueAtFirstOpen` требует этот объект и CURRENT Period. Следовательно, текущий `Native120LiveChildFactory120` нельзя сделать работающим source-choice простым audible-флагом или удержанием grants.
- **Решение:** **NO-GO для интеграции текущего подварианта №1**; не NO-GO для мысли о раннем issuer-bound future source вообще. Больше не тратить время на ту же слепую direct/field диагностику. Перейти к отдельной проверке варианта №2 (два готовых кандидата, один chosen), затем №3 при его провале; не ослаблять issuer Edition/Period/owner/grant. Полная передача: [A1-P0-V1-FEASIBILITY-DECISION-A1-445-20261219.md](A1-P0-V1-FEASIBILITY-DECISION-A1-445-20261219.md).
- **P0 OPEN:** никакой audio runtime fix, integration/main commits, phone test или APK; главный чат продолжает независимо.

## A1-446 — вариант №2 начат: two candidates / one first-open choice (19.12.2026)

- **Реальный текущий ход:** изучены `NativeOwnerControlPlane`, `Native120OwnerApprovedFileStore`, `Native120LiveChildFactory120`, `CelikomMode0SourceFirstChild120`, `NativeDeferredDataSourceFactory`, `CelikomOriginalFB0Factory120`, `PublisherFileInfoRevisionJoin`, `NativeCurrentSong`, `ExitCallsiteWitness`. Подготовлен source-contract audit `ci/a1_446_dual_future_candidate_feasibility.py` и 8 негативных тестов в изолированной experimental branch; read-only workflow запускает их вместе с pinned signed-original baseline. **Никакой audio/runtime code и APK не изменяли.**
- **Барьеры (именно в существующей реализации):** `FileInfo` перехват постоянно фиксирует `prefetchProven=false` — будущий запрос не аттестован; `stop()` очищает signed warm/FileInfo grants и текущий Child store; owner FileStore имеет один `Ready` и `Selected.same(live.current())`; existing selectedProvider связан с `certifiedCurrentQueueAtFirstOpen`/current Period, выдающего issuer Edition caller нет.
- **Перспективное звено:** архитектура `NativeDeferredDataSourceFactory` + class-backed `CelikomOriginalFB0Factory120` уже умеет ORIGINAL-or-approved ALT single-choice на первом `DataSource.open()`, с original fallback и запретом reselect после открытия. Это **не подтверждает** возможность выбрать для *future* N+1, но значит не надо строить два декодера.
- **Решающий gate:** независимо удостоверить future `Track/Album/Edition/Session` + конкретный ещё unopened `Child/Source` в подписанном оригинале. Только после этого строить отдельное Stop-независимое staging хранилище approved MP3 и single-choice; иначе честный NO-GO для текущей стратегии №2 и переход к №3. Не приписывать `prefetchProven=false` точность или раннее издательское удостоверение.
- **Документ с бинарными GO-Gates, негативными тестами и правилами телефонной проверки:** [A1-P0-V2-DUAL-CANDIDATE-CHECKPOINT-A1-446-20261219.md](A1-P0-V2-DUAL-CANDIDATE-CHECKPOINT-A1-446-20261219.md). Телефон и главный чат **пока не нужны**, P0 OPEN.
- **A1-446 CI итог:** [signed/read-only run #50396257719](https://github.com/manufact-test/nomusic/actions/runs/50396257719) **SUCCESS**; **16** source-contract checks и **8** negative tests PASS. Verdict: `A1_446_EXISTING_CURRENT_ONLY_PATH_NOT_DUAL_FUTURE_READY`, `variant_two_fully_ruled_out=false`, `ready_for_phone_test=false`. Текущие блокеры G1 и G2 подтверждены; никакого audio runtime / APK.

## A1-447 — bounded signed future producer gate: вариант №2 NO-GO для текущих хуков

- **[Signed CI #50397581376 PASS](https://github.com/manufact-test/nomusic/actions/runs/50397581376):** A1-447 5/5 negative unit tests PASS, issuer-signed pinned оригинальный XAPK/16 splits; предыдущие A1-442/444/446 тоже PASS. Точный FileInfo API caller **1**, точный Retrofit/Continuation consumer **1**, owner-context методов **5**. В узком оригинальном классовом контексте **0** типизированных DTO↔MediaItem/Track/Source пересечений, **0** direct consumer→source root. Реальная async heap identity и future N+1 ещё не доказана; `NO-GO` не математическое опровержение любых подходов.
- Существующие Stop clearing, один current-only FileStore, `prefetchProven=false` и отсутствие оригинального independent Edition receipt **делают вариант №2 невнедряемым на текущих хуках** без новой причинной связки, вместо бесконечного generic callgraph исследования. Не строить dual-cache/audio runtime вслепую. P0 OPEN.
- **Вариант №3 — активен:** pinned read-only Media3 playlist API / internal original source holder probe A1-448. Наличие `replaceMediaItems` само по себе **не** означает будущую playlist mutability или новый original FileInfo; `T0` singleton source-list commit может затронуть current, запрещено применять вслепую. Документ решения: [A1-P0-V2-NO-GO-DECISION-A1-447-20261219.md](A1-P0-V2-NO-GO-DECISION-A1-447-20261219.md). Только экспериментальная ветка, main и APK не изменяли.

## A1-448 — вариант №3 signed original initial probe (19.12.2026)

- **[Signed CI #50397815559 PASS](https://github.com/manufact-test/nomusic/actions/runs/50397815559):** A1-448 4 negative tests PASS, issuer-signed pinned оригинальный XAPK/16 splits, все A1-442/444/446/447 также PASS. 112 concrete original `ExoPlayer.d` methods, 10 relevant list/source shape, 7 вызывают `T0(List;IJZ)V`, 9 имеют source/list-typed сигнатуру.
- Стандартный интерфейс `Landroidx/media3/common/Player;` и привычный именованный `replaceMediaItem(s)` **не обнаружены** в сканируемых определенияx; возможные обфусцированные/internal методы остаются. **7 T0 callers** — структурные кандидаты, но не future-only mutation, не fresh FileInfo и не safe current continuity. Известные `d.e/d.T` source setters используют singletonList→T0 и могут сбросить current.
- **A1-449** сфокусирован только на 7 original T0 callers: отличить known current/wide setters от list/holder candidates; не вызывать их. Все три hard gates и stop condition описаны в [A1-P0-V3-FUTURE-ONLY-REBIND-A1-448-20261219.md](A1-P0-V3-FUTURE-ONLY-REBIND-A1-448-20261219.md). Main/APK не изменяли, P0 OPEN.

## A1-449 — 7 T0 callers grouped on pinned signed original

- [CI #50398331704](https://github.com/manufact-test/nomusic/actions/runs/50398331704) **SUCCESS**, 4 negative tests PASS, issuer-signed original verified, no APK. Of 7 original `ExoPlayer.d.T0` direct callsites, **2** are known whole-source setters; among remaining **5**, **4** accept source `List`, **0** a single source, **1** calls singleton builder, **1** writes Exo fields, **0** directly write queue fields or invoke queue methods. No concrete future-only update proven.
- Next **A1-450** tracks exact signed list/index formal registers into these `T0` calls. Even exact forwarding is not guarantee T0 won't reset current or will refetch FileInfo. Details: [A1-P0-V3-FUTURE-ONLY-REBIND-A1-448-20261219.md](A1-P0-V3-FUTURE-ONLY-REBIND-A1-448-20261219.md). Main/APK untouched, P0 OPEN.

## A1-450 — signed T0 argument witness: NO-GO для T0-подварианта V3

- [Signed CI #50398868051](https://github.com/manufact-test/nomusic/actions/runs/50398868051) **SUCCESS**, 5 новых negative tests PASS, issuer-signed pinned original 16 splits, также весь предыдущий read-only CI PASS. У 5 non-whole-source T0 callers: 4 typed List parameter, 3 typed int, но **0** доказанных прямых неизменённых List→T0 и **0** int→T0 register handoff, **0** обоих. Промежуточный alias/CFG может существовать, поэтому отсутствие прямого handoff не равно его невозможности.
- **Текущий V3 T0 путь НЕ внедрять**: T0 не подтверждён как future-only, нет безопасного future holder, fresh FileInfo и сохранения current Period/позиции. Продолжать бесконечные T0 adjacency сканы без нового signed future producer witness нерационально. Резервный поиск — *до очереди*, exact original future MediaItem/source producer, read-only runtime correlation только после конкретного диагностического hook+tests. [V3 decision log](A1-P0-V3-FUTURE-ONLY-REBIND-A1-448-20261219.md).
- **Сводка решений:** V1 current Child/Factory NO-GO, V2 current dual-candidate NO-GO, V3 current T0 internal replace NO-GO; **не доказана невозможность любой стратегии в иной точке оригинального future source lifecycle**. P0 OPEN, код audio runtime, Main Android, APK/сервер/гранты не изменены.


## A1-451 — альтернативный прямой join original FileInfo URL → DataSource first-open

После уточнения владельца (разрешено переключение текущего или следующего трека) сделан **первый реальный read-only Java hook-макет**, не очередной безадресный DEX census:
- В оригинальном перехвате FileInfo сохраняются только в оперативной памяти **оригинальные URL до CELIKOM DTO patch**; при каждом первом `RetryingBalancingDataSource.open(UC2)` наблюдается оригинальный URI. Совпадение URL/epoch/момента Stop→Start и единственность оригинального FileInfo дают **диагностический кандидат** точного original transport, не signed audio grant/issuer Edition proof. Контент URL/track/session в логах не выводится.
- [GitHub Actions A1-451 #50401647834 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/50401647834): девять JVM тестовых сценариев PASS, включая Stop→Start URL-join, duplicate/sibling conflict, epoch, TTL, invalid URL, already opened source, untouched original DTO. Предыдущий запуск #50401545763 упал из-за неполного javac command с отсутствующим helper-классом, исправлено. Никакой APK.
- **Это ещё не рабочие кнопки:** нет runtime доказательства, что Yandex UC2 URI действительно равен FileInfo URL и что URL-join позволяет signed grant + новый MP3 source. Для уже открытого current нужен переотбор/перезапуск **целого** источника/декодера, он теперь допускается по требованию владельца, но без смешения байтов/авторизации.
- Дальше проверять на исходном lifecycle и в отдельно согласованной главной APK только конкретный positive audio gate. Не возвращать фиктивный `current untouched` запрет.
