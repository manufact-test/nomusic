# CELIKOM Android P0 Stop/Start — вариант №3, точечная замена только будущего источника

> **ВАЖНО — исправление постановки задачи владельцем 19.12.2026.** Этот документ описывает ИСТОРИЧЕСКИЙ узкий вариант с требованием сохранить текущий Player/Period без перезапуска, которое ранее ошибочно ввёл ассистент. **Это требование ОТМЕНЕНО.** Stop=original, Start=CELIKOM, допускается немедленный restart/reopen/reselect/seek текущей песни **или** переключение со следующей; не нужна бесшовность. Прежний NO-GO нельзя считать запретом всей стратегии. Действует [каноническое актуальное ДЗ по трём вариантам](A1-P0-STOP-START-THREE-STRATEGY-EXECUTION-DZ-20261219.md) и [первое сообщение следующему чату](A1-P0-STOP-START-CHAT-FIRST-MESSAGE-20261219.md). Сохраняются signed grant/security/decoder-safety требования. P0 OPEN.


**Дата:** 19.12.2026. **Ветка:** `experiment/android-a1-stop-start-p0-20261219`. **P0 OPEN, audio runtime не изменён.**

## Цель

Если во время Stop оригинальный FileInfo/Source для N+1 уже выбран, при новом Start найти **поддерживаемую оригинальную операцию** обновления `future N+1` так, чтобы пройти свежий original FileInfo→signed grant→DTO_PATCH→source admission **и не затронуть текущую песню**. Запрещены `Player.stop/pause/seek`, перемещение selected/front, неопределённые queue-mutators, stale MP3 override после first-open и снятие issuer/owner/grant gates.

### Три GO условия — все сразу

1. **V3-G1: exact future-only target.** Подписанный original `future MediaItem/Source/Holder` идентифицирован как один конкретный **не-current** элемент с доказанным index/slot/identity и still-unopened MediaPeriod/DataSource. Ни title, ни TrackID, ни queue-position guess не достаточны.
2. **V3-G2: supported replacement.** Исходный player/queue принимает замену или rebind ровно этого future элемента и создаёт **новый оригинальный source** без reset current state/decoder/position/period. Нужен конкретный original-dex method→future slot mutation, не просто имя метода или вызов `T0`.
3. **V3-G3: fresh FileInfo/approved audio proof.** После замены реально повторяется нужный original FileInfo (или эквивалентный подтверждённый новый выбор), а CELIKOM signed grant для правильных Track/Album/Edition/Session применяется **до first-open**. Fail closed при stale account/Next/stop/expiry/offline, original fallback.

### Проверено A1-448

[**Pinned original read-only signed CI #50397815559 — SUCCESS**](https://github.com/manufact-test/nomusic/actions/runs/50397815559). 4 отрицательных теста PASS, прошла проверка signed 16 splits. Вывод: `A1_448_PUBLIC_PLAYLIST_API_EXISTS_NOT_FUTURE_REBIND_PROOF` (метка означает только аудит наличия/отсутствия, **не найденный API**).

- Известного `Landroidx/media3/common/Player;` интерфейса в исходных определениях DEX не обнаружено; методы с обычными названиями `replaceMediaItem(s)` также **не найдены в исследованной области**. Это **не** доказательство отсутствия обфусцированной приватной операции.
- Подтверждён конкретный `Landroidx/media3/exoplayer/d;`: **112** concrete методов, **10** с relevant source/list shape; **7** методов вызывают внутренний `T0(List,int,long,boolean)`; **9** таких методов имеют source/list-typed сигнатуру.
- Два известных `d.e(source,long)` / `d.T(source)` используют original singletonList→T0 и **нельзя считать будущей выборочной заменой**: могут менять активный плейлист/позицию. Остальные T0 callers требуют отдельной типизированной проверки.
- A1-439 ещё раньше нашёл **13** original queue methods: часть пишет front/current, две записи в непрозрачные другие поля; невозможно присвоить им роль future-only по одному полю. Никаких queue write в экспериментах нет.

### A1-449 — следующий узкий шаг

Read-only signed checker `ci/a1_449_t0_future_only_internal_paths.py` + негативные тесты исследует **только семь** оригинальных `T0` callers: какие два — известные whole-source setters, какие имеют `List`/single source/MediaItem аргумент, кто вызывает queue `h`, кто пишет Exo/queue поля, где создаёт singleton. Имена private methods не публикуются, результат — числа и категории. Контракт: форма вызова `T0` **не** доказывает V3-G1/G2/G3 и не даёт разрешения изменять audio.

**Решение после A1-449:** если появится структурно перспективный не-current/list scoped original caller — изучать exact register/field object flow, не выполнять его без signed future-only proof. Если все кандидаты относятся к whole-current playlist, исключить эту точку и искать original MediaItem/source creator до Player queue, не маскируя риск текущего трека.

### Главному чату и телефону

До полного V3-G1/G2/G3 + unit/compile **не переносить ничего** в `integration/android-a1-main-app-fixes-20261219` и **не выпускать APK**. Акустический тест на HONOR 50 нужен лишь после безопасной сборки главного чата с явно доказанной future-only точкой; P0 PASS только после Stop→next original; Start→next approved CELIKOM; 2–3 subsequent approved; current uninterrupted; stale/offline/skip tests.

## A1-449 — результаты 7 original T0 callers (подписано)

[**Signed CI #50398331704 — SUCCESS**](https://github.com/manufact-test/nomusic/actions/runs/50398331704), 4 новых отрицательных теста PASS, подписанный pinned publisher XAPK/16 splits, всё исключительно read-only.

- **7** original `T0` invoke sites / distinct callers.
- **2** известные whole-source setters `d.e/d.T` не рассматриваем как future-only.
- У **5** остальных: **4** имеют `List` formal argument, **0** single `LSl6` source formal, **0** публичный MediaItem formal, **1** строит singleton, **0** напрямую вызывает очередь `h`, **0** напрямую пишет queue fields, **1** прямо пишет player fields. Три/четыре списка — **структурные кандидаты**, не проверенный future holder.
- **No-GO для интеграции сейчас:** ни один метод ещё не доказан как сохраняющий current Period/position, повторно создающий original FileInfo для N+1 или не-opened future Source. Не вызывать методы по индексу списка/имени.

**A1-450 — следующий строгий тест:** только эти 7 `T0`-callers: проверить точный регистр `List` и `int` параметра до вызова `T0`; если это лишь whole-list commit, не принимать за targeted replacement. Анализатор `ci/a1_450_t0_argument_witness.py`, negative tests, signed CI в экспериментальной ветке. Даже положительный register witness требует V3-G1/G2/G3.

## A1-450 — итог точного register-level T0 argument handoff

[**Signed CI #50398868051 — SUCCESS**](https://github.com/manufact-test/nomusic/actions/runs/50398868051), **5** новых unit/negative tests PASS; все A1-442/444/446/447/448/449 также PASS. Исследованы только **7** подтверждённых original T0 invoke sites на pinned issuer-signed XAPK/16 splits, без экспорта частных DEX/имён или APK.

- Из **5** не относящихся к известным whole-source setter вызовов: **4** caller метода имеют `List` typed formal; **3** имеют `int` formal.
- **0** вызовов, где данный анализ доказал, что неизменённый исходный `List` formal регистр напрямую пришёл как аргумент списка T0; **0** с неизменённым `int` formal в позиции индексного аргумента; **0** с обоими. Алгоритм намеренно fail-closed при любых промежуточных alias/cast/неопознанных записях, поэтому **это не доказательство отсутствия непрямого пути**.
- Связь T0 с **exact future Holder/MediaItem**, отсутствие изменения current Period/position, повтор оригинального FileInfo и допуск CELIKOM к ещё не opened source остаются **не доказаны**. `may_install_variant3_fix=false`, `may_request_phone_test=false`.
- **Практическое решение:** текущую гипотезу «просто вызвать внутренний T0/playlist-method после Start» **не внедрять**. Ни публичный named replace API (A1-448), ни один из этих T0 callers пока не аттестован как future-only. Дальнейший повтор того же структурного callgraph-анализа T0 без нового независимого original `future Item/Holder` witness нерационален. Не ослаблять issuer/period/grant, не трогать current Player.

### Открытая задача за пределами T0

Путь варианта №3 целиком **не опровергнут**: может существовать более ранний оригинальный **future MediaItem/source producer**, в котором future-only обновление/повторная подготовка происходит **до Exo queue/T0**. Для GO нужен causal оригинальный future `Track/Album/Edition/Session/Source` witness + unconsumed first-open + обновление только N+1, потом доказанный свежий `FileInfo`. Это уже новая независимая original pre-queue точка, а не доработка найденных 7 T0 методов. Если такой момент нельзя доказать статически, нужна строго ограниченная read-only runtime корреляция на устройстве через отдельное сообщение главному чату, **без изменения аудио**. До этого P0 OPEN и нет исправления для интеграции.
