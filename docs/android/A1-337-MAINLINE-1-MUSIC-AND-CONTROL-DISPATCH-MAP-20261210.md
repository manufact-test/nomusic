# CELIKOM Android A1 — MAINLINE-1 music and player-control map

**Дата:** 10.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Code/test checkpoint:** `f0c1b0fa5fae65e62a1b8434602680bff35a9b6f` (static scanner/tests only; audio runtime unchanged).  
**Live HEAD перед этим документационным обновлением:** `f0c1b0fa5fae65e62a1b8434602680bff35a9b6f`; после code/test checkpoint изменялись только документы.
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`  
**Архитектура:** только MAINLINE-1.

Это статическая карта существующего пути и результата read-only DEX census. Runtime audio code, FileInfo/Cipher, decoder, AudioTrack и SOURCE_FIRST не менялись.

## 1. Краткий вывод

1. Рабочая модель остаётся: оригинальный Yandex TrackId → CELIKOM Resolve/grant → FileInfo response DTO patch → marker Cipher passthrough → оригинальный Yandex Exo/Media3 → штатный MPEG/MediaCodec/AudioTrack.
2. Важнейшая граница: DTO→Cipher→Codec→AudioTrack связывается сейчас не сквозной object identity, а выбором единственного свежего кандидата в окне 30 секунд. После binding события уже привязываются к конкретным Cipher/Codec/AudioTrack объектам. При неоднозначности корреляция fail-closed.
3. В подписанном Yandex #120 обнаружены прямые Player API вызовы Play и Pause. Отдельного Player `resume()` нет: Resume использует `play()`.
4. Seek/Next/Previous пока не закрыты. В Player API и Android TransportControls прямые вызовы этих команд не обнаружены. Найдены callback implementations и два сторонних `seekTo` callsites, но их dispatch до текущего Player не доказан.
5. Owner TXT содержит отдельную восьмиэтапную source-batch цепочку, но она относится к TrackId-кандидату `132465315`, не подтверждённому как точный ID «Как в 2010-м». Не объединять эту цепочку с не присоединившимся FileInfo response.
6. Ручной PASS владельца по подборке примерно 10–20 песен и управлению остаётся действующим. Полный альбом повторно не проверять.

## 2. FileInfo request: от оригинального TrackId до CELIKOM Resolve

### 2.1. Где берётся TrackId

В `ExitCallsiteWitness` установлен read-only witness вокруг `Proxy.newProxyInstance`.

`PublisherTrackIdProxyContract` находит точный метод FileInfo API по Retrofit-аннотации и аргументу:

- `@Query("trackId")` для FileInfo;
- `@Path("trackId")` для DownloadInfo;
- поддерживаются inherited interface methods и obfuscated annotation descriptors конкретного подписанного #120;
- неоднозначные методы/параметры, неправильный proxy interface или classloader fail-closed.

После создания proxy перехватывается вызов его исходного `InvocationHandler.invoke`. Проверяются конкретный proxy, handler и выбранный Method; исходный handler вызывается ровно один раз, остальные аргументы передаются без изменения.

Для FileInfo:
- точный TrackId запоминается как request identity;
- вызывается `NativeOwnerControlPlane.warmFileInfoGrantFromPublisherTrackId`;
- оригинальный Retrofit вызов продолжается.

Сырые TrackId не записываются в MAINLINE correlation TXT: для корреляции используется SHA-256 digest.

### 2.2. Отдельный FileInfo grant pipeline

Это отдельный pipeline внутри существующего `NativeOwnerControlPlane`, не старый `warmGrant`:

- отдельный `fileInfoNetwork` с тремя worker threads;
- отдельный `FileInfoGrantCache`;
- cache keyed by exact TrackId + owner epoch;
- до 64 grants и 32 pending;
- TTL grant — 30 секунд;
- одинаковые параллельные запросы одного TrackId coalesce;
- completion от старого owner epoch или устаревшего pending token не может заменить новый grant.

Запрос идёт на существующий CELIKOM endpoint:

`GET /api/v1/resolve?audio_formats=mp3&service=yandex&track_id=<exact TrackId>`

Используется текущая CELIKOM owner session и Bearer access token. Если access token скоро истекает, сначала используется существующий `auth/refresh`. HTTP-клиент не следует redirect, не использует cache, ограничивает connect/read timeout и размер JSON response.

### 2.3. Проверка Resolve и signed grant

`NativeFileInfoReplacementPolicy`:
- принимает только положительный числовой TrackId допустимого формата;
- требует `found=true`;
- если в ответе есть `track_id`, он обязан совпасть с request TrackId;
- проверяет `approved`, `entitled`, `audio/mpeg`, duration, version, replacement ID, expiry и URL;
- signed URL обязан вести на разрешённый HTTPS origin и ожидаемый audio resource path;
- URL query допускает только token/expires/sid без дубликатов и посторонних параметров;
- срок в URL должен совпасть с grant expiry.

`NativeGrantContract` прямо фиксирует: проверка точного token/session выполняется сервером CELIKOM. Android выполняет структурную проверку контракта и точного TrackId.

Для FileInfo пути используются локальные scope labels `CELIKOM_FILEINFO_TRACK_ONLY` и `CELIKOM_SIGNED_AUDIO_GRANT`. Они **не являются** Yandex AlbumId/editionId и не доказывают издательскую идентичность альбома/издания.

### 2.4. Range validation

До принятия grant выполняется отдельная HTTPS Range-проверка:
- запрос ограниченного начального диапазона;
- redirects запрещены;
- требуется HTTP 206;
- проверяются Content-Type и Content-Range;
- читается небольшой prefix;
- для FileInfo replacement допускается только валидный MP3 stream с `audio/mpeg`.

После успешной проверки grant сохраняется в FileInfoGrantCache. При ошибке, невалидной подписи/структуре, неверном MIME, Range или смене owner epoch cache не получает пригодный grant.

## 3. Retrofit response → DTO patch

В `ExitCallsiteWitness` response наблюдается с нескольких сторон, чтобы пережить обфускацию и варианты Retrofit:

1. все объявленные constructors точного `retrofit2.Response`;
2. getter `body()` или единственный подходящий structural object getter;
3. точный `OkHttpCall.parseResponse(okhttp3.Response) → retrofit2.Response`, включая inherited method и wrapper/delegate Call.

`processFckFileInfoResponse`:
1. проверяет, что raw response относится к FileInfo URL;
2. извлекает response TrackId;
3. сверяет его с недавно замеченным оригинальным FileInfo request TrackId;
4. проверяет HTTP 2xx и распознанную FileInfo DTO shape;
5. только для eligible response запрашивает grant по тому же TrackId;
6. при отсутствии grant оставляет исходный response без изменения;
7. после появления grant помечает raw response processed и вызывает patcher.

**Критически важное разделение gates:** `joined = STAGE_B_AUDIO.onConfirmedOriginalFileInfoResponse(trackId)` вычисляется только как дополнительная source-attribution диагностика и экспортирует `ORIGINAL_SOURCE_JOIN`. Результат `joined` нигде не участвует в условии DTO patch. Реальный patch gate — eligible response (FileInfo URL + точное совпадение request/response TrackId + HTTP 2xx + распознанная DTO shape), непустой body и пригодный signed grant для того же TrackId. Если Stage B join не состоялся, но response eligible и grant пригоден, сам по себе `NO_CURRENT_SOURCE` не блокирует patch.

### DTO patcher

`CelikoFileInfoResponsePatcher` ищет FileInfo-подобный объект по структуре, а не по обфусцированному имени класса; поиск ограничен вложенностью.

Он изменяет исходный response body object:
- URL list и URL field → подписанный CELIKOM audio URL;
- codec → `mp3`;
- key → marker key;
- подходящее bitrate поле → 320;
- TrackId и посторонние поля сохраняются.

При ошибке записи patcher откатывает уже изменённые поля. Если body не распознан, response не 2xx, request TrackId не совпал или grant отсутствует — оригинальный DTO продолжает путь без CELIKOM patch.

## 4. Marker Cipher → штатный decoder

### 4.1. Cipher marker

После успешного DTO patch оригинальный Yandex response содержит marker key.

В `ExitCallsiteWitness`:
- `Cipher.init` сначала вызывает оригинальный метод;
- затем проверяется key marker;
- marker Cipher object заносится в weak object map;
- обычный Cipher удаляется из marker map и работает штатно.

Для marker Cipher перехватываются `update` и `doFinal`. Поддержанные byte[]/offset/ByteBuffer overloads возвращают исходные байты без расшифровки. Неподдержанный overload возвращает управление оригинальному Cipher. Глобального отключения шифрования нет.

### 4.2. Где identity точная, а где временная

`FileInfoPlaybackCorrelation`:
- TrackId хранится как digest; track generation живёт в 120-секундном окне;
- DTO patch → Cipher: выбирается единственный свежий patch в 30-секундном окне;
- Cipher → Codec: выбирается единственный свежий Cipher в 30-секундном окне;
- Codec → AudioTrack: выбирается единственный свежий Codec в 30-секундном окне;
- если подходящих кандидатов несколько, binding отклоняется как ambiguous;
- после binding события связываются с конкретным Cipher/Codec/AudioTrack object через weak object maps.

Поэтому точная object identity подтверждается **внутри уже привязанного этапа**, но переходы DTO→Cipher, Cipher→Codec и Codec→AudioTrack остаются temporal unique-candidate joins. Не называть их сквозной object identity.

### 4.3. Exo/Media3, MPEG, MediaCodec, AudioTrack

Владелец использует оригинальный Yandex Player. CELIKOM не создаёт собственный ExoPlayer и не подменяет штатный decoder.

Read-only observers покрывают:
- original Exo/Media3 source/factory/DataSource open/read;
- MediaCodec configure/start/flush и lifecycle;
- AudioTrack play/pause/flush/stop/release.

Ранее подтверждённая source/player ancestry показывает, что оригинальный ExoPlayer связан с обфусцированным Player-like interface `LfH7`; `play()` и `pause()` — его прямые методы. Exact source handoff docs сохраняют доказательство передачи одного source object через исходный Player setter. Это не доказывает само по себе exact DTO→decoder object identity в конкретной сессии.

## 5. Player controls: результат signed #120 DEX census

Первый static-only CI: [#48531119464](https://github.com/manufact-test/nomusic/actions/runs/48531119464). Расширенный bounded caller/target pass: [#48532659333](https://github.com/manufact-test/nomusic/actions/runs/48532659333) — SUCCESS.

Проверены:
- exact pinned issuer-signed XAPK;
- 16 подписанных splits;
- 6 DEX;
- 254 355 code-bearing method bodies;
- 0 undecoded code bodies.

Результат — static direct-callsite census, не runtime proof.

| Control | Прямые Player API callsites | Уникальные direct callers |
|---|---:|---:|
| Play/Resume | 9 | 9 |
| Pause | 12 | 11 |
| Seek | 0 | 0 |
| Next | 0 | 0 |
| Previous | 0 | 0 |

Дополнительные факты:
- `resume()` как отдельный Player API method отсутствует; Resume использует `play()`.
- Play/Pause имеют подтверждённые direct Player API calls. Найдены UI listener и Kotlin callback ancestry.
- Platform `MediaSession.setCallback`: 4 callsites.
- Platform `MediaController.TransportControls`: 2 callsites — один `play`, один `pause`.
- Media3 Session callback registration и Media3 TransportControls callsites: 0.
- В DEX есть по две callback method bodies для platform `onPlay`, `onPause`, `onSeekTo`, `onSkipToNext`, `onSkipToPrevious`.
- Ни один из этих callback bodies не имеет найденного прямого Player API call или bounded direct-invoke пути к Player API в пределах пяти рёбер.
- Найдены два generic `seekTo` callsites с target family OTHER. Уникальный target, обнаруженный для них, не имеет соответствующего code body в DEX с callsite; bounded путь от него к Player API не найден.
- Generic `resume`, `fastForward`, `rewind` calls тоже относятся к OTHER и не являются доказанным Player dispatch.
- Для generic `play`/`pause` targets найдены отдельные тела методов, напрямую вызывающие соответствующий Player API; это не доказывает, что конкретный UI event доходит именно до текущего Player receiver.

Static limitations:
- cross-DEX caller edges не разрешены;
- virtual/interface dispatch не разрешён полностью;
- runtime dispatch не доказан;
- identity текущего Player receiver не доказана;
- точные vendor class/method symbols не экспортировались.

**Вывод по controls:** Play/Pause имеют реальные прямые Player API callsites и UI/Kotlin ancestry. Seek/Next/Previous всё ещё не локализованы. MediaSession callbacks не подтверждены как путь к Player. Следующий статический шаг — исследовать command/queue dispatch и внешний контракт target для `seekTo`, а не добавлять runtime hooks наугад.

## 6. Owner TXT: source batch и FileInfo response — разные графы

В последнем owner TXT:
- export полный: 750 events, без dropped/truncated/write failures;
- `NativeSourceBatchTrace` содержит одну последовательность из восьми этапов: S01 FileInfo identity → S02 descriptor → S03 factory → S04 child source → S05 player setter → S06 period prepare → S07 DataSource open → S08 renderer; каждый этап помечен SAME_SELECTION;
- `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`.

Но source-batch label основан на TrackId-кандидате `132465315`. Он пока не подтверждён как authoritative Yandex TrackId песни «Как в 2010-м». Эта последовательность доказывает связность наблюдавшихся объектов для кандидата, но не подтверждает название песни.

Отдельный `MAINLINE_PLAYBACK_CORRELATION` graph:
- две FileInfo response generations сопоставились со своими request TrackId;
- одна response body была BODY_OTHER и не прошла eligibility; её `ORIGINAL_SOURCE_JOIN=NOT_JOINED` не означает выполненный неуспешный Stage B join;
- другая response имела FILEINFO_SHAPE и была eligible, а отдельная source-attribution диагностика `StageBAudioEvidence.onConfirmedOriginalFileInfoResponse` вернула NO_CURRENT_SOURCE;
- Resolve для соответствующего FileInfo request вернул NOT_FOUND; grant отсутствовал; DTO_PATCH=0. Непосредственный patch blocker в этом поколении — отсутствие пригодного grant; `NO_CURRENT_SOURCE` не является patch gate и не объявляется причиной DTO_PATCH=0;
- другие correlation generations имели Resolve APPROVED, grant/Range validation и cache acceptance, но не дали связанного FileInfo DTO patch.

Не объединять эти отдельные correlation/source-batch graphs. Точный reason, почему Stage B не присоединил eligible response к своему current source, ещё не экспортирован.

## 7. Diagnostic emit → buffer → append → rotate → snapshot → export

### Main process
1. `emit()` формирует безопасную строку, пишет Logcat и вызывает local append.
2. До Application Context события попадают в `NativePendingDiagnosticEvents` (до 256).
3. После активации контекста ранние события drain-ятся в основной sink.
4. MAINLINE process пишет в `DiagnosticSessionBuffer` — только memory, без файловых операций в playback path.
5. Buffer ограничен 256 KiB: prefix 32 KiB + tail 224 KiB; quality snapshot отражает потери/усечения/счётчики.

### Passport process
- отдельный append-only diagnostic file;
- при превышении 64 KiB ротация с сохранением последних 32 KiB;
- `DiagnosticFileSnapshot` читает ограниченный snapshot до 128 KiB;
- эта ротация не является ротацией MAINLINE memory buffer.

### Export
`saveDiagnosticReportToDownloads()` собирает один TXT: build/baseline, main memory buffer, quality, bounded Passport snapshot и другие безопасные summaries. Используется MediaStore Downloads с pending state; файл становится видимым после успешного завершения записи. Высокочастотные DataSource read/source/extractor events остаются в Logcat и не пишутся в постоянный журнал, чтобы не создавать file I/O в аудиопотоке.

## 8. Тесты, покрывающие основные контракты

- `PublisherTrackIdProxyContractTest` — exact Retrofit annotation, inherited method, proxy interface/classloader, один вызов оригинального handler, отказ при ambiguity.
- `FckResponseConstructorContractTest` — Response constructors, status extraction, eligibility gates.
- `FckOkHttpCallContractTest` — obfuscated/inherited `parseResponse` signature и wrapped Call.
- `NativeFileInfoReplacementPolicyTest` — exact TrackId, signed grant binding, entitlement/MIME/session/expiry rejection.
- `FileInfoGrantCacheTest` — per-track cache, coalescing, owner epoch, stale completion, TTL, waiter release.
- `CelikoFileInfoResponsePatcherTest` — nested/obfuscated DTO, field patch, preservation unrelated fields, foreign host rejection.
- `CelikoCipherPassthroughTest` — marker detection, byte[]/ByteBuffer/offset overloads, unsupported signature fallback.
- `FileInfoPlaybackCorrelationTest` — unique temporal binding, ambiguity/expiry fail-closed, no raw TrackId/URL in summary.
- Backend contract tests: `server/tests/android-a1-native-identity.php`, `smoke.php`, `http.mjs`, `entitlement.php`, `auth.php`.

## 9. CI/process note

- [Static-only run #48532659333](https://github.com/manufact-test/nomusic/actions/runs/48532659333) — SUCCESS. Pinned signed-XAPK verification, bounded synthetic tests, read-only DEX scan. JVM build job и native ARM13 job были SKIPPED. APK не собирался, не экспортировался, owner device не затрагивался.
- Предыдущий baseline scan [#48531119464](https://github.com/manufact-test/nomusic/actions/runs/48531119464) также SUCCESS. Расширение scanner добавило bounded callback reachability и проверку тела generic `seekTo` target; новые тесты прошли.
- Ранее из-за ошибочного включения нового scanner path в основной workflow был случайно запущен полный pipeline [#48526549633](https://github.com/manufact-test/nomusic/actions/runs/48526549633). Он завершился без owner APK artifact и без owner device changes, но выполнил лишний private module build/native CI. Это процессная ошибка; не повторять. В отдельном dedicated workflow был 403 на draft-release read; он удалён.
- Никакой release/publication/moderation не выполнялись.

## 10. Неизвестное и следующий порядок

1. **Seek/Next/Previous dispatch:** статически продолжить от двух `seekTo` OTHER callsites и queue/command interfaces; найти actual callers/callees и связи с UI/Kotlin callbacks. Не добавлять runtime hooks до закрытия статического пути.
2. **Stage B join reason:** определить, какой из gates `reconcileLateIssuerForSelectedSource` не прошёл для eligible FileInfo response: wrapper birth/creator key, exact Track+Album before source setter, NativeTrackSourceLink/playerSource, exact current original setter. Сначала статически; reason-coded runtime diagnostics — только если статикой нельзя.
3. **DTO→Cipher→Codec→AudioTrack:** exact cross-stage object identity не доказана. Не расширять 30s windows и не менять рабочую корреляцию без конкретного воспроизводимого дефекта.
4. **Target TrackId:** `132465315` остаётся кандидатом. Не переименовывать его в «Как в 2010-м» и не менять allowlist по догадке.
5. **Cleanup:** ничего не удалять. Для трёх staged candidates `NativePcmProbe`, `NativeProductionFactoryProxyGate`, `NativeSourceInstanceFence` по-прежнему `retire_proof=false`.
6. **Admin:** после карты и доказательной очистки исследовать существующий `server/src/Admin/AdminPanel.php`; не создавать вторую админку/entitlement system.

**Следующий шаг:** статически исследовать queue/command dispatch и внешний target для `seekTo`, а также локализовать точный failed gate в `reconcileLateIssuerForSelectedSource`. Это два разных вопроса. APK не собирать, пока статический путь не исчерпан. FileInfo/grant/DTO/Cipher/decoder/AudioTrack не менять. Ничего физически не удалять.


## 11. Addendum A1-338 — cross-DEX audit results (10.12.2026)

Подробный результат и следующий план вынесены в [A1-338](A1-338-MAINLINE-1-CROSS-DEX-CONTROL-DISPATCH-STAGE-B-IDENTITY-20261210.md). Этот addendum supersedes старые предварительные выводы о generic Seek и пяти-edge callback scan.

- Signed #120 CI #48548135889 PASS: 18 tests, 16 splits, 6 DEX, 254 355 code bodies, 0 undecoded, 0 proto skips.
- Generic Seek target теперь точно классифицирован как Android \`MediaPlayer.seekTo(int)\`, external owner, 2 callsites из Kotlin lambda/coroutine. Это не ExoPlayer Player API.
- Cross-DEX direct/interface/abstract graph расширен до bounded depth 8. От Platform MediaSession callback bodies до Player API путь не найден; callback-reachable truncation counters пусты. Это bounded static result, не runtime proof.
- \`onSeekTo\`, \`onSkipToNext\`, \`onSkipToPrevious\` callback bodies существуют, но downstream queue/command interface calls остаются opaque; named queue/state/custom command categories в callback bodies не обнаружены.
- \`NO_CURRENT_SOURCE\` остаётся отдельной source-attribution диагностикой. DTO patch gate — eligible FileInfo response + пригодный signed grant. Resolve NOT_FOUND объясняет DTO_PATCH=0 независимо от Stage B join.
- DTO→Cipher→Codec→AudioTrack всё ещё использует 30s unique-candidate joins; exact cross-stage object identity не доказана.
- Изменялись только scanner/tests. Production audio runtime и owner-accepted baseline не менялись.


## 12. Addendum A1-339 — nested callback argument flow (10.12.2026)

A1-337 остаётся исходной картой прямых Player callsites. Его прежний callback summary superseded расширенным анализом A1-338/A1-339. Последний [A1-339](A1-339-MAINLINE-1-MEDIASESSION-RUNNABLE-DISPATCH-20261210.md) подтверждает общий callback helper, Android Handler/Runnable handoff и конкретный Runnable class fingerprint \`4C1E4D651485\`. Не утверждать, что это уже путь к Player API: точный \`run()\` body и current Player receiver ещё не прослежены. A1-339 также уточняет, что secondary nested callback-body census имеет interface-dispatch truncation и body-summary caps, хотя основной bounded Player-action graph не нашёл Player path.
