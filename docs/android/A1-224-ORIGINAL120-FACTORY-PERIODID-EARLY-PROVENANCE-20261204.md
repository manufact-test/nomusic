# CELIKOM Android A1 №224 — точный издательский PeriodID оригинального #120 до MediaPeriod.prepare

**04.12.2026. Прямое продолжение плана №204 и передачи №223. Архитектуру и целевую #120/BETA75 не менять.**

**GitHub:** `manufact-test/nomusic`, единственная ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Исходный HEAD подтверждён: `32357ed4b52b8b406667c901c5f001de37ead884`. Изменения: [`c642b196`](https://github.com/manufact-test/nomusic/commit/c642b196abb455d6db1c8eefb20a5272df648314), [`69abdc23`](https://github.com/manufact-test/nomusic/commit/69abdc23c564edcdd9213b6f0361ba93a442d8f7).

## Реально изменённый код

- В исходном, уже подключённом NAV30-хуке издательского `p96.goto(Sl6$b,...)` и `p96.transient(Sl6$b,...)` сохраняется **тот же самый оригинальный объект PeriodID**, если обе издательские функции получили идентичную ссылку, в том же receiver/thread frame, и исходный `o96` действительно является возвращённым period/adapter. Дополненная `NativePeriodAdapterLink` хранит слабые ссылки, без значений ID, аудио или метаданных.
- Новая read-only классификация `classifyMode0OriginalFactoryPeriodIdBeforePrepare(originalPeriod,originalSource)` вызывается на уже существующем callback непосредственно до оригинального `o96.prepare`; вывод `AUDIO_CHROMA120_MODE0_FACTORY_PERIOD_ID`. Она проверяет исходный настоящий `o96`, тот же source и доказанное factory-контрактное PeriodID. **Не** утверждает selected PlaybackInfo, Queue, publisher Track/Album/edition или декодирование.
- Повторное применение того же периода с другим PeriodID, несовпадение ID двух фабричных вызовов, повторное связывание, отсутствие исходной ссылки, потерянные WeakReference и смена оригинального source после factory creation запрещают положительную диагностическую классификацию.
- Регрессии: `NativeRendererStreamEvidenceTest.testMode0OriginalFactoryPeriodIdBeforePrepare`: точное совпадение, foreign source, подмена source при сохранении Java period, повторное использование с другим PeriodID, wrong inner ID, legacy без ID.
- `SOURCE_FIRST_BATCH_READ_ONLY=true`; не включались ALT bytes, не менялись original player/decoder, релизный signing, `main`, backend, Windows, OTA, stable, BETA75 архивы или телефон.

## Результат и необходимые продолжения

[JVM CI #47403089500](https://github.com/manufact-test/nomusic/actions/runs/47403089500) **SUCCESS** для `c642b196`; [JVM CI #47403530196](https://github.com/manufact-test/nomusic/actions/runs/47403530196) **SUCCESS** для `69abdc23`. Android/native guest CI для нового кода запускались, при записи этого checkpoint их окончательный исход **не был подтверждён**; всегда проверять статус по текущему HEAD.

Это новый оригинальный factory→PeriodID pre-prepare **структурный** свидетель, **не** true currently-selected queue/PeriodID и не publisher semantic ID. Следующий участок по неизменному №204: доказать издательский selected `PlaybackInfo/Timeline + PeriodID/SLOT_B` **до** первого original source open, получить TrackId+AlbumId+editionId со строгой идентичностью current creator/queue (не wrapper-token, не обфусцированный getter наугад), связать с current original Child→Factory→DataSource и утверждённым signed owner file; только затем positive ALTERNATE open/read на том же декодере и Android13 регрессии. Не повторять отрицательные DEX-проверки №222 без новой конкретной гипотезы.

**APK не готова.** Исторический LSPatch signature-compat level 2 нельзя считать допустимым релизным хостом. Не менять план №204, не уходить в #170 или отдельный плеер.
