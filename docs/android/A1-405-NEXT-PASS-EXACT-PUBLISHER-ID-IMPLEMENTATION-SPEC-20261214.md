# A1-405 — следующий проход: устранить отсутствие exact Publisher Track ID в My Wave, 14.12.2026

**Статус:** P0 owner regression. Song-status **NOT ACCEPTED**. Ветка уже содержит Account / Passport и song status, повторный merge НЕ НУЖЕН. Цель — source-level fix, не просто ещё одна диагностическая сборка.

## Рабочие контрольные точки

- Repo: `https://github.com/manufact-test/nomusic`.
- ЕДИНСТВЕННАЯ work/integration branch: `experiment/android-a1-405-combined-owner-honor50-20261214`.
- Код последней прошедшей owner APK: `4886bafff7df748e8fa6ba4f37fb25f84ba01c72`; диагностический runtime код `acfd52ff05b8600def8164b6d07af8c64f403b56`. Перед любым write **получить актуальный HEAD**, не использовать коммит/HEAD handoff как lease.
- Последняя подписанная combined owner APK: Actions [#49347304331](https://github.com/manufact-test/nomusic/actions/runs/49347304331), 2-й attempt SUCCESS. Artifact `celikom-a1-405-honor50-apk` ID `16786169726`, APK SHA-256 `6205e15090a4989ea06c5697e840496db24bb17672b9bc294589f3dd80320298`, размер 71987180 bytes; package `pro.celikom.yandex.nativeclonelab`, source versionCode `24025542`, owner signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. **UPDATE_EXISTING ONLY**.
- Исходные две ветки уже объединены в integration branch. Не переписывать original branches; не делать повторный merge. Сохранить Account / Passport P0 fix.
- frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`, неизменяем.
- Owner TXT и доказательства: `docs/android/A1-405-THIRD-HONOR50-OWNER-DIAGNOSIS-20261214.md` (sha source `59a4262aa79b96a4280280b8a15d0f018b62d39885ea273e0d6a884cf4fe3e47`). Сырой TXT не публиковать.

## Проверенная новая проблема

16 revisions → только 4 `FILEINFO_CAPTURE` и 4 `FILEINFO_BIND BOUND`. Rev11–16 подряд не имеют захвата FileInfo или запроса presence. На rev16 user-export `OWNER_EXPORT_SNAPSHOT=WAITING` + `NO_EXACT_PUBLISHER_TRACK_ID` после 11.569 сек. На rev4 ID ждала 9.003 сек — часто уже поздно. Все 7 начатых presence HTTP завершились. Значит нерешённое место **до API CELIKOM**. MediaSession digest повторяется между разными revisions; у одного media digest в rev2/rev8 два разных publisher digest → запрет на MediaSession ID→Publisher ID, caching по нему и lookup по названию.

## Известные локаторы кода (актуальные методы, не доверять номеру строки без live fetch)

`android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java`:
- `hookConcretePublisherTrackIdProxy()` — original `FileInfoApi` Retrofit handler, capture строго аннотированного Track ID; `rememberFileInfoRequestTrackId()`.
- `bindPendingFileInfoRequestTrackId()` — proof-gated claim current vs next; `prefetchProven=false` должен сохраняться, пока не найден конкретный original prefetch proof.
- `installReadOnlyCurrentSongMetadata()`, `publishCurrentCustomerMediaSession()`, `selectLatestActiveCustomerMediaSession()` — single selected active MediaSession; metadata sequence, callback sequence, revision.
- `refreshCustomerSongStatus()` — при отсутствии bound publisher ID: `PRESENCE_DECISION SKIPPED NO_EXACT_PUBLISHER_TRACK_ID`, не сетевой сбой.
- `emitCustomerMediaSessionSnapshotTrace()`, `emitCurrentSongStatusTrace()`, `exportDiagnosticReport()` — уже добавлены privacy-safe latency и owner marker; не ломать.
- В существующих `AUDIO_NATIVE_TRACK_ALBUM_HOOK`, `AUDIO_NATIVE_TRACK_REQUEST_HOOK`, `AUDIO_NATIVE_MAIN_SOURCE_HOOK`, `AUDIO_ORIGINAL_MEDIAITEM_HOOK`, source/queue/creator и штатных player callbacks исследовать **ранний signed-original exact semantic Track ID**, который действительно принадлежит **текущему** selected playback source, а не очереди/следующей песне.
`.../NativeCurrentSong.java`: `Metadata.from()`, `observe()`, `setPublisherTrackId(pinned,id,ownerEpoch)`, `publisherTrackIdForRevision()`, `PublisherFileInfoRevisionCorrelation.claimForCurrentMetadata()/claimForNextMetadata()`, `State.hasPublisherIdentity()/canSuggest()/canUpload()/versionLabel()`.
`.../NativeCurrentSongStatusTrace.java`: process-salted digest + revision-safe event dedup.
`.../NativeYandexTrackLink.java`: канонические MediaSession track links НЕ доказывают тождество с FileInfo publisher ID.
Existing regressions: `android/native-yandex-hooklab/ci/test_a1_405_status_trace_contract.py`, Java state/correlation tests, WebPanel scenario tests и готовые owner workflow/сигнатурные контракты.

## План реализации (по порядку, обязательно с evidence gates)

**Шаг 1 — source audit, не новая бессмысленная диагностика:** проверить динамические code paths, где текущий Track/Album model и его exact signed Track ID доступны **раньше** FileInfo или независимо от него. Переиспользовать установленные original hooks, instrument only privacy-safe salted digest, origin enum, source/owner generation, selected current MediaSession revision. Параметры, auth headers, URL/cipher/аккаунты не логировать. Внимательно проверить предыдущий failed provenance audit: queue list/current index, Timeline Window и абстрактный FileInfo API без причинной связи уже НЕ проходят.

**Шаг 2 — доказать селекцию именно текущего трека:** receipt должен показывать неизменный semantic Publisher Track ID из оригинального signed-owned current song model, причинную связь с **тем же** actual source/selection generation и exact active MediaSession revision/ownerEpoch (не только порядок/время или одинаковый title/artist, не просто playback queue). Cross-check на ревизиях с original FileInfo: ранее увиденный Publisher ID должен совпасть с exact native candidate (сравнить внутри runtime, наружу вывести только `MATCH/DIFFERENT/UNAVAILABLE` и salted digests). При несовпадении/двух candidates/смене generation — fail closed. Ни username, ни raw ID, ни трековые названия в диагностику не писать.

**Шаг 3 — минимальный runtime fix:** только если receipt proof полный, верифицированный exact candidate привязать через существующий `CURRENT_CUSTOMER_SONG.setPublisherTrackId(pinned, exactId, ownerEpoch)` под той же `revision + selectedSession + metadataSequence + ownerEpoch + sourceGeneration` проверкой **до и после** bind. Прежний FileInfo путь оставить как fallback и контролирующую positive reference; не спаивать MediaSession.id и Publisher.id, не переприсваивать old ID при смене revision. После успешного early bind вызвать обычный guarded presence refresh (не заводить новый backend endpoint, не опрашивать периодически).

**Шаг 4 — если source proof отсутствует:** не писать unsafe bind; явно задокументировать, почему candidate не доказан, и продолжить локальное исследование original source по конкретному недостающему звену, не выдавая это за fixed. Можно отдельно рассмотреть fail-closed UI-терминальное сообщение после разумного ожидания (без ложного «версии нет»), но это только UX, не решение original bug. Не тратить ещё один телефонный тест на APK без нового проверяемого решения или адресной instrumentation.

**Шаг 5 — обязательные тесты:** матрица минимум 16 revisions с 4 FileInfo requests и 6 подряд без них; повторяющийся MediaSession ID, у двух разных publisher IDs одинаковый Media ID (rev2 vs rev8) → никаких ложных совпадений; быстрые 4–6 смен; late FileInfo 9+ s; prefetch без proof; source generation change между capture/bind; same-ID metadata revision; two active sessions ambiguous; old HTTP callback after revision switch; ownerEpoch invalidation; current track with no version; known version approved; никакие CTA до exact proven + presence. WebView dispatch, old A1-404, song status, Account/Passport и frozen audio regression must pass. Привязка не должна влиять на source, volume, pause/play, codec, renderer, Start/Stop/Restore.

**Шаг 6 — CI и выпуск только после test PASS:** Java/Node/Python, Gradle x64/ARM where available, source contract, safe privacy trace, owner signer, namespace, Android13 ARM Redroid clean startup, account regressions; ровно одна текущая combined owner-signed APK через существующий workflow. Если Redroid не загружается до установки приложения, фиксировать infra failure отдельно, повтор clean без обхода. Указать exact commit source, successful workflow attempt, SHA-256 APK, размер, signer, package, install `UPDATE_EXISTING`; никаких двух APK, GitHub Release/Draft, публичного релиза. Owner на HONOR 50 проверить My Wave 4–6 подряд *owned* versions, native album ↔ My Wave, быстрые переходы, медленные, отсутствующие версии, CTA lock, Account / Passport. **Не считать успешный Redroid доказательством исправления на телефоне**.

## Приёмка

**PASS только после владельческого теста:** на тех My Wave песнях, которые реально есть в CELIKOM, появляется корректный status с доказанным Publisher ID; песни без версии показывают корректно `none`; нет бесконечного `WAITING` и ложного `approved`, нет чужого статуса после быстрых смен; звук не сломан, кнопки fail-closed, Account/Passport не регрессировали. Если фактические own ID нельзя доказать — оставить `NOT ACCEPTED`, записать blocker, а не подменять доказательства.
