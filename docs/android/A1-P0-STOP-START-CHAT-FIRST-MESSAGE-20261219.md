# Первое сообщение ОТДЕЛЬНОМУ P0-чату — CELIKOM Android Stop/Start (19.12.2026)

## ОБЯЗАТЕЛЬНАЯ ПОПРАВКА ОТ ВЛАДЕЛЬЦА — ВЫШЕ ВСЕХ СТАРЫХ ОГРАНИЧЕНИЙ (19.12.2026)

**ЦЕЛЬ ТОЛЬКО ОДНА: рабочие кнопки Stop и Start.** Stop выключает подмену CELIKOM, Start снова включает её. **Не важен момент срабатывания:** текущая песня в середине, повторная загрузка/пересоздание текущего источника, либо следующая песня. Ранее сформулированный ассистентом «обязательный запрет трогать/перезапускать/перематывать текущую песню» **НЕ БЫЛ ТРЕБОВАНИЕМ ВЛАДЕЛЬЦА И ОТМЕНЁН**. Не браковать перспективные способы лишь потому, что они затрагивают current Player/Period, могут переоткрыть источник или потребуют смены декодера. Бесшовное продолжение с позиции желательно, но НЕ критерий GO/NO-GO.

Два приемлемых результата: (а) Stop/Start начинает действовать на текущей песне — если удаётся надёжно; (б) начинает действовать на одной из следующих песен — если сразу нет. Пользователь **не выбирал «только future»**. Правильный порядок: искать самый надёжный и простой способ с положительным акустическим результатом, проверять аудио и гонки, а не бесконечно запрещать решения из-за самонавязанных идеальных условий.

Остаются реальные обязательные проверки: серверная авторизация/подписанный grant, корректная версия/исходный трек, безопасность аккаунтов, отсутствие смешения AAC/MP3 в одном декодере, запрет испорченных байтов и crash/loop, стабильный Stop/Start при быстрой смене состояния. Если нужен перезапуск текущего декодера, он должен получить **новый согласованный источник**, а не смешивать кодеки. Смена поколения/позиции допускается ради работоспособности; оценивается по фактическому результату.

Исторические «NO-GO» A1-445/447/450 **относятся только к узким подвариантам, исследованным под ошибочным требованием нетронутой current песни**, не к пользовательским вариантам как таковым. Пересмотреть расширенную область: reprepare/reseek/reselect/recreate настоящего source, оригинальный FileInfo/DTO заново, либо direct validated new future source; сравнивать по надёжности и времени достижения рабочего результата. APK выпускает только главный чат. **P0 OPEN, не утверждать работоспособность без телефонного теста.**

---


Продолжаем **CELIKOM Android A1**, но **ты теперь отдельный исследователь и разработчик только P0 Stop/Start**, а не владелец сборок APK и не интегратор всех правок. Главный чат параллельно выполняет остальные мобильные задачи, собирает/подписывает приватные APK, проверяет их с владельцем. Ты работаешь только в своей экспериментальной ветке, постепенно доводишь аудиорешение до доказанного результата и **передаёшь главному чату готовые сообщения через пользователя**, не коммитя напрямую в его рабочую ветку.

## Репозиторий и точные ветки

- **GitHub:** `manufact-test/nomusic`.
- **Твоя ЕДИНСТВЕННАЯ write-ветка:** `experiment/android-a1-stop-start-p0-20261219`. Сначала проверь **живой HEAD**.
- **Основная Android-ветка (только для чтения, без твоих push):** `integration/android-a1-main-app-fixes-20261219`. Главный чат здесь делает все UI/функциональные правки и приватные signed APK.
- Общий дораздельный снимок: `fix/android-a1-438-start-recovery-panel-stability-20261218` @ `2704ff8c5e64ff5bf84824e388159ea01822b487`, сверху общий governance commit `e929b3ae60b8a14db3517a336b428b3b759f8e30`; не использовать GitHub default `main` как актуальный Android код. Ветки разделены от одного источника.
- **Читай первым делом:** [A1-PARALLEL-MAIN-AND-P0-WORKSTREAMS-20261219.md](A1-PARALLEL-MAIN-AND-P0-WORKSTREAMS-20261219.md), [A1-438-THREE-SOURCE-STRATEGIES-ITERATIVE-RESEARCH-20261218.md](A1-438-THREE-SOURCE-STRATEGIES-ITERATIVE-RESEARCH-20261218.md), [A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md](A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md), [NEXT-CHAT.md](NEXT-CHAT.md). Предыдущая единая передача [A1-438-NEXT-CHAT-FIRST-MESSAGE-20261218.md](A1-438-NEXT-CHAT-FIRST-MESSAGE-20261218.md) — **исторический контекст, а не указание тебе самому выпускать APK**.

## Реальный P0

На HONOR 50 владельца стоит signed `24025586`, package `pro.celikom.yandex.nativeclonelab`. Stop **не останавливает текущую песню** и даёт оригинал со следующей — owner PASS. Но после Start одобренные песни остаются оригинальными — **owner FAIL**. Start/Stop не имеют права ставить pause/stop, перематывать, перемещать очередь, перезапускать или reselect текущий источник.

Подтверждённая причина: оригинальный FileInfo для как минимум трёх будущих песен был получен во время Stop, когда owner grants были выключены. После Start grants вновь разрешены, но отсутствует доказанный новый FileInfo→DTO_PATCH→Cipher→MPEG для уже подготовленного original next source, появляется `DEFERRED_ADMISSION_REJECTED` и AAC. При этом исходный до-Stop успешный CELIKOM путь `FileInfo → signed grant → DTO_PATCH → Cipher → MPEG → AudioTrack` необходимо сохранить. Не путай статус UI, наличие grant и реально звучащие байты. Из-за пропущенных событий лога отсутствие сообщения само по себе не абсолютное доказательство.

## НОВАЯ одобренная стратегия владельца: три варианта, последовательно и до конца

**Вариант 1 — сейчас приоритет.** Отделить постоянно готовый авторизованный CELIKOM (каталог/проверка/загрузка разрешённого кандидата) от **отдельной audible policy**. При Stop пользователь слышит original, но движок остаётся готов; при Start на ещё не потреблённой следующей песне разрешается CELIKOM. Метафора «четвёртого невозможного фактора» означает fail-closed разрешение на **нашу** альтернативу — не создавать нарочно ошибку decoding или network. Не вводить простой флаг только в `FileInfo`: уже подготовленный original источник не станет новым.

**Вариант 2.** Оригинальный источник/данные плюс отдельный verified signed CELIKOM-кандидат; **один** выбирается до source consumption/first-open. Не смешивать AAC/MP3 байты и не требовать двух параллельно декодируемых sources без доказательств.

**Вариант 3 (резерв).** Доказанный безопасный refresh/replace/rebind **только будущего** источника после Start, с сохранением current Player/Period и новой корректной идентичности. Нельзя просто вызвать непрозрачный метод очереди.

Не отбрасывать весь подход после одного fail-closed отклонения: выяснить, какого **конкретно** свидетельства не хватает, можно ли добыть раньше и где оно переходит в source path. Но **не смягчать** signed grants, Track/Album/Edition, session, Period/SLOT_B проверок ради PASS.

## Что уже исследовано

- **A1-439:** оригинальная подписанная Exo-очередь: 13 методов; 4 мутируют front/current, 2 непрозрачные другие поля, 7 без прямой записи; безопасный future-only refetch не доказан.
- **A1-440:** только один оригинальный direct `FileInfoApi` caller, 7 original source-constructor/selector callers; нет общего direct и одношагового родителя.
- **A1-441:** отчёт [signed CI #50386917104](https://github.com/manufact-test/nomusic/actions/runs/50386917104): **PASS** 4 негативных unit tests и Android Java compile (без APK). Прямой reverse-call ancestry original FileInfo глубины 0–4: `[1,2,2,1,0]`, original source `[7,11,11,3,3]`, **все cumulative intersection = 0** без превышения лимита. Из 7 source direct-callers **3 coroutine-shaped**, признаки coroutine выше тоже есть. Это **не подтверждает** фактическую async object-link и не доказывает невозможности gate.
- **Рабочие исходники:** `ExitCallsiteWitness.java` intercepts `processFckFileInfoResponse`, `NativeOwnerControlPlane.java` отдельно делает owner stop/start, `Native120LiveChildFactory120.java` и `Native120SourceFirstAdapter.java` содержат экспериментальный early source/first-open fallback с потребностью exact edition/period identity. В старом trace `DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING`, `EXACT_SELECTED_CHILD_PERIOD_FACTORY` и `DEFERRED_ADMISSION_REJECTED`; нельзя провозглашать GO только от одного позднего аттестата.
- **Успешные общие тесты** prior UI/JVM/JS [#50369141116](https://github.com/manufact-test/nomusic/actions/runs/50369141116), original-pinned compile [#50377460398](https://github.com/manufact-test/nomusic/actions/runs/50377460398).

## Следующее техническое действие

**Исследуй именно оригинальный асинхронный путь после `FileInfoApi`:** response/DTO → coroutine `invokeSuspend`/resume/field-store/read → будущий Track/MediaItem/source descriptor/Child/MediaSource и first-open. Найди, **когда Яндекс окончательно выбирает future original**, до/после MediaSource creation и first-open. Сохрани exact selected Track/Album/Edition/Session/Period witness (не metadata-only). Привязывай результаты к signed original pinned XAPK и unit/static negative tests; в аудитах из публичной ветки выдавай только безопасные агрегаты, без приватных обфусцированных символов, исходного XAPK или raw diagnostics.

Если проверка выявит перспективный момент, делай **минимальный изолированный source-level эксперимент** со строгими safety checks и негативным тестом «Stop original FileInfo prefetched → Start → Next approved CELIKOM without new FileInfo». Если доказательств недостаточно — углубляй цепочку field/heap/coroutine handoff, не возвращайся к blind reprepare Player или необоснованному NO-GO.

Нельзя трогать live audio baseline ради правок UI, A1-405 Passport side branch, сервер, аккаунты, signing/packaging workflows. Никаких принудительных Player.stop/pause/seek/reselect, byte overwrite AAC→MP3 после first-open, stale DTO patch или ослабления security gates. Тестируй stale owner epoch, account, race skip, VPN/offline.

## Правила связи с главным чатом

**Не собирай, не подписывай и не выдавай APK**. Даже если ты реализовал P0, **только главный чат** интегрирует и собирает новую owner-private signed APK; владелец вручную переносит туда твоё сообщение. Свою отдельную ветку продолжаешь независимо. Не делай merge/force-push/reset/rebase основного Android интегратора.

Когда нужен следующий шаг с телефоном или интеграцией, напиши владельцу **готовое сообщение для копирования в главный чат**, содержащее:
- Точный исходный branch и commit/range, что переносить (список файлов и почему).
- Какой original/source proof установлен, какие CI/test runs PASS, что остаётся недоказанным.
- Что именно главный чат должен сделать (cherry-pick/selective merge, проверка конфликтов с новой UI веткой, extra tests, private diagnostic APK или owner test) и какие есть риски для текущего воспроизведения.
- Если только анализ и ещё нет источникового исправления, так и скажи; не проси APK зря.

После акустического подтверждения владельцем (Stop→следующий оригинал; Start→следующая одобренная CELIKOM; 2–3 следующих песни; текущая без pause/seek) главный чат сможет отметить P0 PASS. До этого **P0 OPEN**.

**Начинай с конкретного async handoff/producer исследования варианта №1**, продолжай поэтапно и сохраняй результаты в собственной ветке и документе трёх стратегий. Не заменяй исполнение очередным общим планом.

 
## АКТУАЛИЗАЦИЯ 19.12.2026 ПОСЛЕ A1-445 (важнее исторических инструкций выше)

Первоначальное указание «вариант №1 сейчас приоритет» **историческое**. Проведены signed-original A1-442/443/444/445: точный HTTP-handle→Continuation bridge найден, но не подтверждён future MediaSource. У 11 DTO-typed методов нет прямого или точного field-store→source-read звена к 7 original source root. В hook-модуле **нет рабочего caller** единственной независимой функции mint publisher Album/Edition; без неё строгий selected-current Period gate запрещает альтернативу. [A1-445 signed CI PASS](https://github.com/manufact-test/nomusic/actions/runs/50394514605), 6 последних тестов PASS.

**Решение:** текущий Child/Factory подвариант 1 **NO-GO для интеграции**, но ранний future-only подход математически не отвергнут. Не делать очередной стоп-старт флаг и не ослаблять проверку edition/period. **Следующий этап — стратегия №2**, затем №3 при доказанном отсутствии безопасного допуска. Полный фактический checkpoint [A1-P0-V1-FEASIBILITY-DECISION-A1-445-20261219.md](A1-P0-V1-FEASIBILITY-DECISION-A1-445-20261219.md), журнал [A1-438-THREE-SOURCE-STRATEGIES-ITERATIVE-RESEARCH-20261218.md](A1-438-THREE-SOURCE-STRATEGIES-ITERATIVE-RESEARCH-20261218.md).

**P0 OPEN, audio runtime не менялся, APK не собирать в этой ветке, основную интеграционную ветку не трогать.**

## АКТУАЛИЗАЦИЯ ПОСЛЕ A1-446 — вариант №2 в работе (19.12.2026)

**Приоритет теперь — вариант №2:** два готовых кандидата для N+1 (штатный original и отдельно approved CELIKOM), но **один** выбор до первого `DataSource.open()`. История «№1 сейчас приоритет» выше больше не актуальна. Все фактические бинарные GO/NO-GO критерии, текущее состояние и следующий решающий источник доказательства записаны в [A1-P0-V2-DUAL-CANDIDATE-CHECKPOINT-A1-446-20261219.md](A1-P0-V2-DUAL-CANDIDATE-CHECKPOINT-A1-446-20261219.md).

**Актуальные открытия:** signed FileInfo callback не имеет original future request witness (`prefetchProven=false`), Stop очищает warm/FileInfo grants и owner store, owner FileStore single-CURRENT only; first-open one-of-two selector уже есть, но его exact issuer source gate current-only и без producer Album/Edition. Source-backed тесты A1-446 фиксируют эти ограничения. **Не строить новые audio-кэши и не просить телефон**, пока не найден publisher-signed future item/edition + still-unopened source.

**GO:** exact future Track/Album/Edition/Session/Source + separately staged approved MP3 + class-backed original-or-CELIKOM first-open choice + no current-player touches. При отсутствии первого свидетельства после сфокусированного оригинального future-producer audit — стратегия №3. Main Android branch не меняли, P0 OPEN, никакой APK в этой ветке.

**A1-446 CI подтверждён:** [run #50396257719](https://github.com/manufact-test/nomusic/actions/runs/50396257719) SUCCESS; 16 точных source-contract checks и 8 отрицательных unit tests PASS. Verdict: existing current-only path not ready for future dual candidates, **но стратегия №2 не опровергнута**. Сосредоточиться на signed future producer identity; ни runtime fix, ни APK пока нет.

## АКТУАЛИЗАЦИЯ ПОСЛЕ A1-447 — вариант №2 закрыт для текущего кода, №3 исследуется (19.12.2026)

**Исторические приоритеты №1/№2 выше больше неактуальны.** [A1-447 signed original CI PASS](https://github.com/manufact-test/nomusic/actions/runs/50397581376): exact FileInfo caller 1, coroutine consumer 1, owner-context 5 methods; нет структурного signed Data/MediaItem/source join, future N+1 не аттестован. [A1-446 PASS](https://github.com/manufact-test/nomusic/actions/runs/50396257719) подтвердил: Stop отзывает ready/grants, Store single-current, FileInfo request `prefetchProven=false`. **Решение — NO-GO для интеграции текущего варианта №2** (не глобальное опровержение идеи). Файл решения: [A1-P0-V2-NO-GO-DECISION-A1-447-20261219.md](A1-P0-V2-NO-GO-DECISION-A1-447-20261219.md).

**Следующий приоритет №3:** read-only проверка pinned original Media3 playlist replace API + original internal source admission без мутации active Player. Скрипт A1-448 `ci/a1_448_future_only_playlist_api_probe.py`; при наличии метода не обещать refetch/first-open без подписанного runtime объектного свидетельства. Никакой APK, main Android branch не изменена, P0 OPEN. Главному чату до безопасного source fix/обоснованного device experiment передавать нечего.

**A1-448 V3 current checkpoint:** [signed read-only CI #50397815559](https://github.com/manufact-test/nomusic/actions/runs/50397815559) PASS; у оригинального `ExoPlayer.d` 112 methods, 7 distinct callers внутреннего playlist/source-list T0, нет обнаруженного публичного Media3 `replaceMediaItems` на проверенной поверхности. **Не считать T0 безопасной future-only заменой.** A1-449 изучает только эти семь callers, ищет отличия от двух known whole-source setters; детали и G1/G2/G3 в [A1-P0-V3-FUTURE-ONLY-REBIND-A1-448-20261219.md](A1-P0-V3-FUTURE-ONLY-REBIND-A1-448-20261219.md). Main/APK не трогать; P0 OPEN.

**A1-449 V3 checkpoint:** [CI #50398331704](https://github.com/manufact-test/nomusic/actions/runs/50398331704) PASS: seven exact signed ExoPlayer.d.T0 callers; 2 whole-source setters, у других пяти 4 имеют List formal, 1 пишет Exo-поля, 0 queue writes. Это ещё не future-only reset-safe метод. A1-450 проверяет регистровые аргументы `List` и `int` к T0. См. [V3 decision log](A1-P0-V3-FUTURE-ONLY-REBIND-A1-448-20261219.md). Main/APK не трогать.

## АКТУАЛЬНЫЙ ФИНАЛЬНЫЙ CHECKPOINT A1-450 (19.12.2026)

**A1-450 [signed CI #50398868051 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/50398868051)**: 5 новых тестов PASS, 7 T0 invoke sites, 5 non-whole-source callers, из них 4 имеют List formal/3 int formal, но **0** доказанных прямых неизменённых List/index argument handoffs к T0. Это не опровергает возможный промежуточный heap/alias путь. T0 по-прежнему не доказан как **future-only** и **current-safe**. Полный журнал [V3 A1-448/449/450](A1-P0-V3-FUTURE-ONLY-REBIND-A1-448-20261219.md).

**Итог:** V1 current Child/Factory NO-GO, V2 current dual-candidate NO-GO, V3 через current T0/playlist API NO-GO **для интеграции сейчас**. Все три идеи могут существовать в другой, более ранней original future-source boundary; не утверждать глобальную невозможность. Прекратить blind T0/queue mutations и диагностические круги без новой future issuer/source причинной связи. Следующий *обоснованный* шаг — найти exact **pre-queue** future MediaItem/source creator с issuer/Session/proven unopened source или подготовить строго read-only корреляционную диагностику для главного чата с негативными тестами (без изменения audio). До этого **не переносить аудиокод, не собирать в этой ветке APK, не просить владельца проверять недоказанный hook**. Главная Android ветка независима. **P0 OPEN**.
