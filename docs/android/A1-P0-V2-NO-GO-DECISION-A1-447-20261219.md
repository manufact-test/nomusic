# CELIKOM Android P0 Stop/Start — решение варианта №2 (A1-447)

> **ВАЖНО — исправление постановки задачи владельцем 19.12.2026.** Этот документ описывает ИСТОРИЧЕСКИЙ узкий вариант с требованием сохранить текущий Player/Period без перезапуска, которое ранее ошибочно ввёл ассистент. **Это требование ОТМЕНЕНО.** Stop=original, Start=CELIKOM, допускается немедленный restart/reopen/reselect/seek текущей песни **или** переключение со следующей; не нужна бесшовность. Прежний NO-GO нельзя считать запретом всей стратегии. Действует [каноническое актуальное ДЗ по трём вариантам](A1-P0-STOP-START-THREE-STRATEGY-EXECUTION-DZ-20261219.md) и [первое сообщение следующему чату](A1-P0-STOP-START-CHAT-FIRST-MESSAGE-20261219.md). Сохраняются signed grant/security/decoder-safety требования. P0 OPEN.


**Дата:** 19.12.2026. **Изолированная ветка:** `experiment/android-a1-stop-start-p0-20261219`. **P0 OPEN.**

## Решение: NO-GO для текущей реализации варианта №2; приоритет варианта №3

Два *кандидата* (оригинал и утверждённый CELIKOM MP3) с выбором одного до first-open — технически допустимая архитектура, но **не готовое решение на имеющихся оригинальных хуках**. Подготовка второго кандидата без подтверждения конкретного будущего publisher Track/Album/Edition/Session/Source может дать не тот файл или вмешаться в текущую песню. **Не внедрять** альтернативный FileStore/selector на основании одного `trackId`.

### Что подтверждено кодом и подписанным оригиналом

- [A1-446 signed CI PASS](https://github.com/manufact-test/nomusic/actions/runs/50396257719): 16 source-contract checks и 8 negative tests. `ExitCallsiteWitness.rememberFileInfoRequestTrackId()` всегда пишет `prefetchProven=false`; предусмотренный `claimForNextMetadata()` в текущем hook не вызывается. `NativeOwnerControlPlane.stop()` очищает warm/FileInfo grants и owner source file-store. `Native120OwnerApprovedFileStore` имеет один `Ready` и требует `Selected.same(live.current())`. Существующий `Native120LiveChildFactory120` использует **CURRENT** Period/queue и независимую issuer certification, для которой пока нет caller.
- [A1-447 signed CI PASS](https://github.com/manufact-test/nomusic/actions/runs/50397581376): 5 негативных тестов и pinned publisher XAPK issuer 16 splits. Выделены **ровно 1** оригинальный direct FileInfoApi caller, **1** точный HTTP/coroutine consumer, **5** методов классов их окружения. **0** методов с типизированным FileInfo DTO и MediaItem/Source/Track внутри этого ограниченного контекста; **0** direct consumer→exact source root. Подтверждённой causal связи **future FileInfo → selected future MediaItem/source** нет, original Album/Edition/owner future context и first-open time не доказаны.
- A1-447 не делает вывода о невозможности **любой** async heap/callback-связи: статический DEX может иметь непрямые объекты. Вывод ограничен проверенным текущим source-first/dual-candidate путём; **не объявлять глобальную невозможность стратегии**.

### Почему сейчас не пишем runtime

Слой подготовки CELIKOM-кандидата — это G2, но обязательные G1 (issuer future identity) и G3 (неоткрытый exact future Child/Period) отсутствуют. Без G1/G3 тесты двух потоков/двух кэшей будут демонстрацией вымышленного контракта, а не исправлением Start после Stop. Игнорировать signer/Album/Edition/Period, преобразовывать AAC в MP3 после first-open или делать current `Player.stop/seek` запрещено.

## Что делать следующим

**Исследовать вариант №3:** точечный original future MediaItem/source rebind/refetch после Start, только если `future != current`, исходный будущий источник ещё не потреблён и операция не трогает текущий decoder/Period. Первое исследование — pinned signed Media3 playlist API / internal exact source holder. Уже создан **A1-448 read-only probe** `ci/a1_448_future_only_playlist_api_probe.py` и негативные тесты, но даже наличие `replaceMediaItems` **не доказывает**, что Яндекс работает через него или что вызов заставит повторить оригинальный FileInfo/DTO_PATCH. Встроенный `ExoPlayer.d.T0` принимает список source и известный singleton path, сам по себе не future-only.

**Стоп-условие варианта №3:** отсутствие безопасной операции по exact future object/queue slot или повторного source/FileInfo при сохранении current. Не применять opaque методы queue h из A1-439: они не аттестованы как future-only. Никакого audio runtime fix сейчас нет.

## Ограничения интеграции и телефона

Ни A1-447, ни A1-448 source code анализ не редактируют Audio/Player/Backend/Android. Основную `integration/android-a1-main-app-fixes-20261219` не трогать. **APK в этой ветке не собирать.** Главному чату передавать runtime-изменения только после доказанного fix или обоснованного read-only диагностического APK. Сейчас нечего интегрировать/проверять на HONOR 50. P0 остаётся OPEN.
