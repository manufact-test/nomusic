# CELIKOM Android P0 Stop/Start — A1-445: решение о варианте №1

> **ВАЖНО — исправление постановки задачи владельцем 19.12.2026.** Этот документ описывает ИСТОРИЧЕСКИЙ узкий вариант с требованием сохранить текущий Player/Period без перезапуска, которое ранее ошибочно ввёл ассистент. **Это требование ОТМЕНЕНО.** Stop=original, Start=CELIKOM, допускается немедленный restart/reopen/reselect/seek текущей песни **или** переключение со следующей; не нужна бесшовность. Прежний NO-GO нельзя считать запретом всей стратегии. Действует [каноническое актуальное ДЗ по трём вариантам](A1-P0-STOP-START-THREE-STRATEGY-EXECUTION-DZ-20261219.md) и [первое сообщение следующему чату](A1-P0-STOP-START-CHAT-FIRST-MESSAGE-20261219.md). Сохраняются signed grant/security/decoder-safety требования. P0 OPEN.


**Дата:** 19.12.2026. **Ветка:** `experiment/android-a1-stop-start-p0-20261219`. **P0 OPEN.**

## Решение: текущий подвариант 1 — NO-GO для интеграции

Не интегрировать существующий `Native120LiveChildFactory120` / `CelikomMode0SourceFirstChild120` как «переключатель Stop/Start». У него **нет доказанной безопасной future-only точки выбора**, и отсутствует вызываемый код, создающий обязательный независимый издательский Album/Edition receipt. Смена owner `enabled`, сохранение grant или добавление флага `audible` не переигрывают уже полученный при Stop original FileInfo и не дают точный будущий MediaSource.

**Граница вывода:** это **NO-GO текущего source-first Child/Factory подварианта**, а не математическое доказательство невозможности любой ранней подмены. Coroutine/heap transfer и более ранний оригинальный Track/Edition receipt *теоретически* могут существовать; однако в проверенном коде их связи с ещё не открытым N+1 не найдено. Для пользователя это не быстрый рабочий фикс; дальнейшая бесконечная диагностика в этой ветке №1 сейчас нерациональна. Оставить возможность возврата, если появится новая независимая issuer+future witness.

## Подтверждённое на issuer-signed оригинале

- **A1-441:** 1 direct `FileInfoApi` caller, 7 original source-constructor/selector callers; до четырёх direct ancestry уровней пересечений нет. [Signed CI #50386917104](https://github.com/manufact-test/nomusic/actions/runs/50386917104).
- **A1-442/443:** exact `FileInfoApi` HTTP handle доказанно проходит регистровый переход к методу, принимающему `retrofit2.Call` + Kotlin `Continuation`. В нём есть дальнейший original Retrofit receiver call. **Это не DTO-to-MediaSource переход.** 10 negative tests PASS. [Signed CI #50392393990](https://github.com/manufact-test/nomusic/actions/runs/50392393990).
- **A1-444:** 11 signed DTO-typed методов (10 signature, 2 field, 1 type opcode — категории пересекаются), 7 original source roots; **0** shared-method/direct DTO→source root, **0** direct DTO→source owner, **0** source-root→DTO direct, **0** HTTP consumer→source. 4 tests PASS. [Signed CI #50394166173](https://github.com/manufact-test/nomusic/actions/runs/50394166173).
- **A1-445:** отдельная проверка object-field пишет **0** точных полей из DTO-typed методов, читаемых напрямую в source root, а source-level issuer audit находит `onCertifiedOriginalSourceWithDuration(` только в её **объявлении** (один occurrence) и **нет caller** в существующем Android hook-модуле. Именно она единственная создаёт `certifiedPublisherSource`, без которого `certifiedCurrentQueueAtFirstOpen` отдаёт null. `Native120LiveChildFactory120` обязательно вызывает этот current-only gate. 6 negative/source-contract tests PASS. [Signed CI #50394514605](https://github.com/manufact-test/nomusic/actions/runs/50394514605).
- Оба signed-audit CI проверили pinned XAPK SHA, issuer signatures и 16 splits, выводят только агрегаты; приватные vendor DEX, source names, URL и account/audio не публикуются.

## Дополнительные ограничения live исходников

- `NativeOwnerControlPlane.stop()` инкрементирует epoch, уничтожает warm grants, выключает owner bridge и инвалидирует deferred cache. Подготовка CELIKOM **не** независима от слышимого Stop.
- `ExitCallsiteWitness.processFckFileInfoResponse` делает `DTO_PATCH` **при обработке original response**; Start не переобрабатывает Stop-era future responses.
- `NativeEarlySourceLifecycleBridge.originalPeriodCandidateForFactoryFirstOpen` требует уже sealed original Period; `certifiedCurrentQueueAtFirstOpen` ещё и строго проверяет CURRENT holder/Period/issuer. Prefetch `N+1` — это не доказательство current/selected/first-open.
- Нельзя «чинить» отказ удалением issuer Edition, Period/SLOT_B, grant signing, exact owner/session или generation proof. Нельзя Player.stop/pause/seek/reselect, byte overwrite AAC→MP3 после first-open, ошибочный HTTP/decoder fallback.

## Практическое следующее действие

**Перейти к исследованию стратегии №2**, сохранив №1 как резерв только при появлении новой причинной связки original issuer→unopened future source. Не строить два одновременно декодирующих потока. Для №2 сначала выяснить, можно ли иметь два *кандидата* (original и CELIKOM) для одного точного future Track/Album/Edition/Session и выбрать один до consumption, без изменения current. Первое стоп-условие: если candidate нельзя связать с независимой Edition и ещё не opened source, не пытаться обходить отказ; переходить к стратегии №3 — доказанному future-only refresh/rebind FileInfo.

**В главную Android-ветку переносить нечего**: аудио runtime, backend, owner data, Android build, signing и APK **не изменены**. Ветка содержит только read-only CI-аудиты, отрицательные тесты и документы. Main Android branch `integration/android-a1-main-app-fixes-20261219` не затронута. Пользовательская акустическая проверка не нужна до нового source-level GO.

## При каких условиях снова открыть вариант №1

Только при одновременном доказательстве: (a) из **оригинального publisher** до first-open получен Track/Album/Edition для точного N+1, (b) непотреблённый future source/holder привязан к нему и owner Session, (c) CELIKOM signed grant локально готов до выбора, (d) Start/Stop audible-policy не меняет текущий Player и проходит stale/offline/skip отрицательные тесты. Без любого пункта — original fallback и P0 OPEN.

## Стартовый source-level просмотр варианта №2 (без runtime изменения)

- `NativeDeferredDataSourceFactory` уже содержит модель **ровно одного** irreversible выбора при `DataSource.open()`: original или validated alternate; after first-open reselect запрещён. Это пригодная архитектурная заготовка, но не issuer/source proof для будущего трека.
- `Native120SourceFirstAdapter` валидирует `Selected`, verified signed asset и оригинальный Factory; при отсутствии ALT возвращает штатный original. Для pinned #120 старый интерфейсный Proxy упирается в signed class-backed listener ABI, поэтому нельзя использовать его вместо проверенного fB0 subclass.
- `Native120OwnerApprovedFileStore` прямо описан как **single-CURRENT-generation** store; `download(...)` требует `Selected.same(live.current())` и независимый Album/Edition + owner grant. Это **не два независимо заранее готовых N+1 кандидата**. При Stop текущий owner bridge/cache отключается.
- Значит, вариант №2 **ещё не подтверждён**, и копирование current-only FileStore ничего не даст. Следующий доказательный тест №2: можно ли удостоверить будущий оригинальный Track/Album/Edition/Session и держать approved ALT **до** первого открытия, не лезя в current PlaybackInfo. Без такого future issuer источника немедленно оценить №3 (future-only rebind/refetch к уже работающему FileInfo→DTO_PATCH).
