# CELIKOM Android A1 №222 — original #120 token/Flow Album и signed albumId API

04.12.2026. Прямое продолжение №221 по НЕИЗМЕННОМУ плану №204. Единственная ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112. #120/BETA75 — база, #170 — источник уже полученных алгоритмов, не новая APK.

## Сделанный и проверенный код оригинального #120

cf723e21fe86b0e8db006b50999fdbbcf4d916ed: реальный StageBAudioEvidence.noteExactChildContract теперь сохраняет в NativeSourceBatchTrace отдельное наблюдение exact original Child + current original successful setter wrapper-token + independent real creator/Flow Album. Прежняя попытка sourceScopedChild с realAlbum не могла найти Frame setter, где actual Album slot = wrapper-token, поэтому факт терялся. Новый ORIGINAL_TOKEN_INDEPENDENT_FLOW_ALBUM_AT_CHILD не меняет S02/S08, publisher albumId/edition/queue, read-only gate или байты.

bb5af6bb106c3ea42f579b75a78a2061ceac1c00: анонимная UNVERIFIED_SESSION диагностика сохраняет этот marker, когда upstream publisher TrackId ещё не подтверждён. Никогда не маркирует unknown сессию целевой песней. Java тест проверяет исходный Stage→trace, запрет продвижения S02. JVM #47398754849 SUCCESS.

4c6b1b16923d4207a5d86fc560d4efed0de76b09: если несколько разных child descriptors рождаются в одном и том же setter/source epoch (prefetch), новый read-only marker переходит в sticky MULTIPLE_ORIGINAL_CHILD_DESCRIPTORS, без повторного положительного первого child. Java регрессии на identical, sibling, Next. JVM #47399523139 SUCCESS. ЭТО НЕ выбранный decoder или звук. Native clone guest на некоторых прогонах не загрузился, например #47399523016 FAIL на boot Android13, не на Java compile.

ВАЖНО: legacy sourceScopedChild S02/S08 остаётся fail-closed для wrapper-token, поскольку original setter album token и реальный independent constructor Album — РАЗНЫЕ ссылки. Новый marker не является доказательством issuer ID/edition, S02/S08, очереди или готового альтернативного потока.

## Проверенная issuer-signed #120 семантика AlbumId

d3184f9b5ab906b278cba1217cc8eadfa62bd881, CI #47399109601 SUCCESS: в 111 оригинальных Yandex *Api классов есть 8 оригинальных annotated albumId API методов и 10 callsites. Прямых переходов результата original Album.if():String getter в их albumId аргумент — 0. Этот getter действительно читает String field, но его ID семантика не доказана.

7c7b07babb0945acf012a9f305908a5dea7f0b40, CI #47399674206 SUCCESS: 10 actual albumId API argument producer shapes = 9 BRANCH_PATH_UNPROVEN, 1 OTHER_OBJECT_FIELD; ни один не доказывает original Album selected Track и edition.

6209c4fdf300b691ab1d6db956110f195535ce79, CI #47400005867 SUCCESS: для подписанных Album и Track моделей явных JSON/serialization field annotations id/albumId/editionId/versionId по Gson/Moshi/kotlinx/Jackson — НЕТ (signed_semantic_field_annotations пусты у обоих). Нельзя переименовать обфусцированный String getter в publisher AlbumId по одной форме. Все аудиты читали pinned publisher-signed original 16 split XAPK только в закрытом CI; не экспортировали APK, raw fields/IDs/audio.

## Продолжать строго №204

Нужны issuer TrackId+AlbumId+editionId на ТОЧНО выбранном original Track/Queue/PeriodID ДО первого source open; exact original Ir8→Factory→DataSource, S02/S08, owner-approved signed asset и настоящий positive ALTERNATE open/read активного единственного штатного decoder. На текущих проверенных model/annotated API direct-callsite путях ID/edition не установлены; не угадывать по wrapper, backend placeholder, title, prefetch. Не повторять тот же generic DEX scan. Ищем только новое оригинальное semantic metadata/selected queue событие либо иной уже доказанный publisher-origin источник с точной связью.

SOURCE_FIRST_BATCH_READ_ONLY=true, coordinator staged/original. Старый BETA75 host запускался с историческим LSPatch bypass: product release без обхода подписи — отдельный NO-GO. Единой готовой owner APK НЕТ. Не трогать main, backend, Windows/OTA/stable, BETA75 archives, исходный Yandex, Honor/data. Не добавлять второй player/PCM и не менять №204.
