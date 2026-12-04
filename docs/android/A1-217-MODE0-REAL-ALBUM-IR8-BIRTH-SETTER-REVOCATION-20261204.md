# CELIKOM Android A1 — №217: исправление рождения original Ir8 с настоящим Album и отзывом setter generation

**04.12.2026. Прямое продолжение №216 и утверждённого плана №204.**
Рабочая ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; база только реальный #120/BETA75, а не #170, не новый плеер.

## Новое в текущем рабочем коде

1. **`a56a1d8b269db8ebf6ec8239a38a06d915da90b0` — устранена подтверждённая логическая ошибка** в реально встроенном `StageBAudioEvidence.rememberOriginalMode0ChildForLaterCurrentRead()`, вызываемом из исходного `ExitCallsiteWitness` на оригинальном `lLb.if` / `Ir8`. Прежнее условие `creator[2]==wrapper || creator[2]==albumOrToken` **невыполнимо** для подлинного конструктора `Track+real Album`, если успешный original setter #120 передал `wrapper` как служебный Album token: прежний код терял положительный Ir8 прямо при рождении, хотя соседняя `classifyMode0OriginalSetterAtChild` уже различала реальные Album и token. Исправлено без синтеза метаданных: только оригинальный `Track`/независимый `findTrackAlbum(track)`, точный `exactOriginalTrackAlbumForWrapper(wrapper)`, тот же `item`/descriptor/source и **успешный оригинальный setter epoch** по `NativeSourceBatchTrace.hasExactSuccessfulTupleInSetterGeneration`. Неподтверждённый child, иной wrapper/source/Album или setter epoch → fail-closed. Исходный Factory, DataSource, PCM и `chain.proceed()` не изменены.
2. В существующий JDK/CI harness `test_a1_stage_b_audio_evidence.py` добавлены **реальные Java регрессии**: на настоящем creator Album при setter wrapper-token Ir8 birth теперь сохраняется; без успешного setter — reject; повтор идентичного child idempotent; позднее без real factory остаётся `MODE0_LATE_EXO_FACTORY_NOT_OBSERVED`; устаревший callback предыдущей generation не стирает текущий birth.
3. **`ac61725c0c21688d10bfa9751ec8e41c6737b8c9` — запрещено повторное признание ранее сохранённого Ir8**, если после его рождения оригинальный `NativeSourceBatchTrace` отверг/инвалидировал тот же successful setter. Новый read-only epoch-recheck в **существующих** `classifyMode0BirthAtOriginalPeriodPrepare` и `classifyMode0BirthAtCurrentRendererRead` проверяет `generation+wrapper+actual AlbumOrToken+Track+source`. Никаких admission side effects. Java harness после `trace.rejected(101)` требует `MODE0_PREPARE_ORIGINAL_SETTER_EPOCH_REVOKED` и `MODE0_LATE_ORIGINAL_SETTER_EPOCH_REVOKED`.

## Проверки (различать строго)

- Для `a56a1d8b`: existing native renderer JVM workflow **#47389904455 SUCCESS**. Его Android module `#47389903887`, native `#47389906109` и clone `#47389903932` сверять отдельно; build/boot не утверждают звук.
- Для `ac61725c`: JVM workflow **#47390134405 SUCCESS**. Android module **#47390134479**, native ARM13 **#47390134269** и clone **#47390134943** выполнялись/стояли в очереди на последней проверке, не объявлять успех заранее.
- На `b20912a5` signed Track/Album static audit `#47389171982` продолжался. Не приписывать ему findings до получения успешного итогового лога.
- `#47389172035` не прошёл clone ARM13; не выдавать такие проверки за успешный модуль или реальное аудио.

## Что НЕ закрыто и что делать дальше

**Изолированное сохранение Ir8 birth с реальным Album != publisher Album ID/edition ID.** Даже `MODE0_LATE_...` — лишь позднее доказательство выбранного оригинального source, не разрешение поздно переключить уже активный decoder. Исторический `SOURCE_FIRST_BATCH_READ_ONLY=true`; оригинальный `CelikomMode0SourceFirstChild120` staged/fail-closed. Нет exact publisher albumId+editionId, ранней уже выбранной queue, доказанного S02/S08 для одной песни, подтверждённого альтернативного `open/read` того же штатного декодера, допустимого non-bypass release-host и проверенной owner APK.

**Следующая единственная цель №204:** на одном #120 исходном writer/issuer selection установить из publisher-signed source, как именно появляется `albumId+editionId` и через какой оригинальный объект они привязываются к `Track`/настоящему `Album`/текущему `queue` ДО реального first `open`. Сверить результаты уже запущенного подписанного аудита, не перезапускать слепые DEX/host эксперименты. Как только идентичность доказана — подключать только уже существующий `CelikomMode0SourceFirstChild120` и `fB0` с approved asset, затем реальный selected alternative decoder read на устройстве. Не подменять отсутствие доказательства фиктивным UI, wrapper-token или голыми CI counters. Документ №204 НЕ менять.

Не трогать `main`, backend, Windows/OTA/stable, BETA75 archives, исходный Яндекс, HONOR и user data; не выпускать APK до звуковой проверки.
