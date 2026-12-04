# CELIKOM A1 №220 — #120 original Flow Album через wrapper-token и signed getter audit

**04.12.2026. Только план №204**, его НЕ менять. База #120/BETA75, а не #170. Ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.

## Исправлено в живом original #120 hook коде

- `61a43cb9f38a4d4c0cd4a4a8f1573f86bb672050`: в `StageBAudioEvidence.exactFlowCreatorBirthForLiveSource` прежняя проверка невозможного original setter tuple `Track+realAlbum+Source` заменена проверкой текущего успешного **реально сохранённого** `Track+wrapperToken+Source` (либо реального Album при исходном setter). Real constructor/Flow Album остаётся отдельным реальным объектом и не становится издательским AlbumId/editionId.
- `70db44ff9094666f5247c1777039ece5c8db4b41`: сохранена прежняя **только read-only** real Album атрибуция исторического оригинального четырехаргументного setter без wrapper, но ни в коем случае НЕ при token. Первый вариант сломал NAV71 Java regression `#47395016998`; после коррекции JVM [#47395186039](https://github.com/manufact-test/nomusic/actions/runs/47395186039) **SUCCESS**. Полный `NativeSourceBatchTraceTest` проверяет wrapper/source, pending Next, revoked, historical duplicates, legacy no-wrapper. Реальная Java reflection fixture вызывает исходный `exactFlowCreatorBirthForLiveSource` при настоящем constructor Album + setter token и отвергает старую эпоху после Next. Android/native `#47395185732`, static `#47395185921`, clone `#47395185812` — проверять окончательный статус отдельно, на момент документа ещё шли.

## Подписанная проверка semantic AlbumId / editionId

`f6e1239d` и коррекция `9fb4ffb0978593bad7c81e7130d2aa84d84812db` добавили exact signed issuer #120 accessor census в существующий annotation workflow. Использовался SHA-pinned издательский XAPK, проверенные 16 split APK, без вывода vendor binaries, raw names, media и IDs. [CI #47395570339](https://github.com/manufact-test/nomusic/actions/runs/47395570339) **SUCCESS**.

Фактические отрицательные результаты:
- Publisher Album model: **16** числовых/String-like полей, **4** нулевых числовых getter-like метода; **0** whitelisted `id/albumId` named field/getter.
- Publisher Track model: **17** таких полей, **4** метода; **0** whitelisted named `editionId/versionId` getter/field.
- `album_semantic_id_candidate=false`, `independent_edition_candidate=false`.
- Это ограниченный signed white-list test, НЕ доказательство отсутствия семантики во всех API; не объявлять произвольный obfuscated getter issuer `getAlbumId` по одной форме. Не повторять тот же скан косметически.

## Продолжать в №204

Publisher-signed exact **AlbumId + editionId** до первого выбранного `open`, `PlaybackInfo/Timeline + SLOT_B/PeriodID` текущего трека, exact original `Ir8→Factory→DataSource`, ранний selected source, S02/S08, законный approved signed asset и настоящий ALT `open/read` того же штатного decoder **не доказаны**. Signed Child→Factory direct edge подтверждён (#218), но третья Factory переменная — STATIC_FIELD, не доказанный album ID. Продолжать только реальную original publisher semantic callsite/queue lineage, не подменять отсутствие ID backend placeholder, title или token.

`SOURCE_FIRST_BATCH_READ_ONLY=true`; `CelikomMode0SourceFirstChild120` пока только original/fail-closed. Старая BETA75 исторически использовала LSPatch signature bypass — отдельный release host NO-GO. **Одна рабочая owner APK пока не готова.** Нельзя трогать `main`, backend, Windows/OTA/stable, BETA75 archives, исходный Yandex, Honor/data; не создавать отдельный плеер, PCM, новую архитектуру или #170 APK.
