# CELIKOM A1 — QAa/Of6 constructor map и точные блокеры S02/S08, 30.11.2026

**Статус:** только read-only исследование; ни альтернативный codec/Range/seek, ни новая звуковая APK не подтверждены. Ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`, исходный owner APK BETA57 `6ab157f1f5d0869db2e9b4bc953be26f50253754` НЕ меняли.

## Подписанный оригинал — фактический новый CI

- [GitHub Actions #46317150754](https://github.com/manufact-test/nomusic/actions/runs/46317150754) **SUCCESS**, source commit `7e75e1901514e17153a389435debd0f3b06a3c10`. Проверен pinned оригинальный Yandex 2025.10.4 XAPK: signed 16 splits, 6 DEX, original `download2/o.while` → `LQAa.<init>` (ровно один точный constructor call); exact `LlLb.if` вызывает original Exo factory `c.for` (один), но это не доказывает chronological runtime ordering.
- [GitHub Actions #46317160168](https://github.com/manufact-test/nomusic/actions/runs/46317160168) **SUCCESS**, commit `21548ac9f5002207cbc087f586cd0f2540193896`, 3 старых + 6 новых unit tests PASS, signed-original report как выше.
- Первая промежуточная CI `46317127936` ошиблась на экранировании regex поиска *.dex; ошибка анализатора исправлена commit `7e75e190`, обе последующие проверки SUCCESS. Не путать её с регрессией Яндекса.
- Аудит дополнен в `android/native-yandex-hooklab/ci/a1_source_first_wide_lineage.py`. Экспорт содержит только анонимные номера полей и типы/аргументы, не значения, имена полей, URL, аудио или аккаунт.

### QAa: 6 из 6 точных связок параметр → поле

Все записи выполнены `iput` в **этом же** конструкторе: исходный регистр аргумента и `this` не переопределяются, не реконструируются из другого файла. Для этой pinned подписанной версии это сильнее прежнего простого подсчёта полей.

| QAa поле | Аргумент QAa.<init> | Типовая группа | Читается напрямую |
| --- | ---: | --- | --- |
| QAa_01 | #5 | OTHER | factory/child — нет; другие scoped readers |
| QAa_02 | #4 | OTHER | **Exo factory и child**, одно и то же exact field-ref |
| QAa_03 | #6 | OTHER | child |
| QAa_04 | #2 | OTHER | другие scoped readers |
| QAa_05 | #3 | NATIVE_BUILDER_INPUT | Exo factory |
| QAa_06 | #1 | OTHER | child |

**Важно:** эти позиции и совпадение поля — **не семантика codec, URL, duration или Range**; нет права присваивать роли по внешнему виду или привычкам Exo. Другие методы могли преобразовывать исходные параметры builder до ctor.

### Of6: 7 прямых записей, но объявлено 14 полей

Конструктор `Of6.<init>` получает 6 аргументов (первый — STRING, остальные OTHER). Точно записывает: `Of6_13 ← arg1`, `Of6_01 ← arg2`, `Of6_03 ← arg3`, `Of6_04 ← arg3`, `Of6_02 ← arg4`, `Of6_07 ← arg5`, `Of6_05 ← arg6`. Это **7 прямых полей**, не «все 14 поля покрыты». `Of6_06` и `Of6_08–14` не получили доказательства прямой записи из аргумента этого конструктора. Объявление поля не доказывает его использование или значение; статус остальных полей UNKNOWN.

## BETA57 Honor 50 — S02, S08: точные причины, не путать со звуком

### S02_DESCRIPTOR = MISSING: подозрение на пробел диагностической метки

- `ExitCallsiteWitness` hook original `download2/o.while` после `chain.proceed()` вызывает `onNativeExoDescriptorBuiltForCurrentWrapper(result)`, который требует thread-local `currentScope(activeWrapperScopes)`. Если на этом потоке нет scope, callback возвращается без `S02` (это **возможная причина**, не доказано конкретное исполнение на Honor 50).
- В `StageBAudioEvidence.bindOriginalDescriptor(...)` original child hook может раньше установить **тот же точный объект** `QAa` в `link.descriptor` по проверенному `wrapper/item/playerSource`, но сейчас сообщает `S04`, **не `S02`**. Поздний builder callback при уже установленном том же descriptor тоже выходит как idempotent, не выдавая S02. Следовательно, `S03/S04 SAME_SELECTION + S02 MISSING` **логически совместимы** с рабочей исходной цепью, а не доказывают отсутствие исходного QAa.
- Безопасная последующая read-only коррекция: на **успешной точной привязке** descriptor в `bindOriginalDescriptor` записывать `S02` с тем же треком/источником (не по факту наличия `S03`, не из глобального счётчика). Добавить JVM regression на before-setter и повторный exact descriptor. В BETA57 этой коррекции нет; не заявлять телефонное подтверждение.

### S08_RENDERER = MISSING: более узкий настоящий blocker доказательства live source

**Исходный TXT (тот же 30.11, приватный, НЕ коммитить):**
- `LIVE_QUEUE_SLOT_B_TYPE1_STATE2_READ_MINUS4=FEW`; `PLAYER_PERIOD_EOS_UNKNOWN_UID_INTS=FEW`.
- `LIVE_PERIOD_ORIGINAL_SOURCE_RESOLVED=MANY` и `LIVE_PERIOD_TRACK_WRAPPER_SOURCE_MATCH=MANY`; источник и typed current period физически наблюдались.
- **`PLAYER_PERIOD_EOS_UNKNOWN_LATE_FLOW_NO_LINK=FEW`**, `LIVE_PERIOD_SCOPED_WRAPPER_FLOW_ALBUM_NO_LINK=MANY`, `LIVE_PERIOD_SCOPED_ALBUM_NO_LINK_ALBUM_UNSET=FEW`.
- `PLAYER_PERIOD_EOS_UNKNOWN_LATE_FLOW_SAME_CALLBACK=NONE`, `PERIOD_ADAPTER_STARTED_NON_EOS_SOURCE_MATCH=NONE`, `PLAYER_MEDIAITEM_SOURCE_SAME_CALLBACK_DIFFERENT=ONE`.
- `PLAYER_PERIOD_AT_READ_SAME_REFERENCE=NONE`, `PLAYER_PERIOD_AT_READ_UID_AND_INDEX_MATCH=NONE` не противоречат `EOS_UNKNOWN_UID_INTS=FEW`: исходный observer учитывает непроверенный EOS **в отдельной группе**, не в non-EOS счетчиках.

**В коде** `NativeRendererStreamEvidence` выдаёт active original observer только на `STATE2/-4/EOS_UNKNOWN` **в том же callback**, если совпали PeriodID/UID+индексы, scoped late Flow Album и live original source; затем повторно проверяются live SLOT_B, source, holder. Имеющаяся `FEW` запись `EOS_UNKNOWN_UID_INTS` не проходит ветку `JOINT_UNKNOWN_EOS_PERIOD_FLOW_SAME`, потому что `LATE_FLOW_NO_LINK=FEW`. Поэтому точная текущая `S08` **не аттестована**, хотя оригинальный Exo играет и current period/source виден. Ни `AudioTrack.play`, ни `SOURCE_MATCH=MANY` не заменяют этот same-call proof.

**Следующий инженерный узел:** определить почему поздний Flow/Album не связан с тем же original wrapper/Track/epoch. Исследовать уже существующий exact creator/scope/callback и immutable Track/Album refs, а также `Of6` producer/consumer и selected PeriodID; **не ослаблять renderer guard и не заменять 1:1 разные MediaItems по названию**. Если Flow является необязательной асинхронной веткой, нужен другой **независимо аттестованный exact original album/edition+epoch** до prepare; без него H17/H19 UNKNOWN.

## Проверка готовности

- H05/H07/H08/H09/H10/H15: PASS_STATIC прежней формы; новая карта подтверждает QAa ctor arg→field, Of6 7/14 прямых полей.
- H11: **UNKNOWN** (значения/metadata codec/duration/file format ещё не связаны с выбранным альтернативным source).
- H12/H13/H14/H16: **UNKNOWN** (codec, seek-map, byte Range); H17/H18/H19/H20: **UNKNOWN** (issuer edition/current renderer/seek/Next).
- `source_first_ready_to_ship=false`. Не трогать owner BETA57 draft/APK, BETA48/BETA56, backend, Windows, main/stable/OTA/production; новых звуковых APK и отдельных проигрывателей нет.
