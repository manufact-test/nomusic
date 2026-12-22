## SUPERSEDED FOR CURRENT WORK — A1-506 (22.12.2026)

Текущая задача больше не является «только OTA 100.7» и не должна продолжать старый широкий A1-505 audio/FileInfo investigation.

**Сначала читать:** `docs/android/CELIKOM-A1-506-1007-UI-REGRESSION-AND-PUBLIC-TRACK-ID-HANDOFF-20261222.md`.

- 100.7 / 24025635 опубликована. Владелец сообщает о регрессии UI/status и кнопок; attached diagnostic `CELIKOM-A1-Diagnostics-1797956381682.txt` содержит V24025634 (100.6), поэтому не доказывает runtime 100.7.
- A1-505 diagnostic facts remain historical: 10/10 FileInfo captures had no exact producer MediaItem witness; strict join unavailable/stale; no exact current-source handoff. Do not weaken the join.
- В A1-506 scope входит восстановление status/button behavior по owner-selected 24025565, устранение долгоживущего unbound UI FileInfo candidate и корректная передача public Yandex Track ID в admin.
- Не менять FileInfo network/Retrofit/OkHttp implementation, strict join, audio core, decoder, playback, Stop/Start, My Wave, server/admin schema, OTA updater, Windows or MAIN/GOLD 24025620.
- Не выполнять исторический план ниже как самостоятельное ДЗ, не собирать APK и не публиковать до зелёных focused/source tests и owner approval.

---

# HISTORICAL — CELIKOM A1-505: 100.7 publication and 100.6 FileInfo/MediaItem diagnosis (superseded by A1-506)

Дата: 22.12.2026  
Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: **только `main`**.

## Текущее подтверждённое состояние

- CELIKOM **100.7**, Android `versionCode 24025635`, публичный Stable.
- Подписанный APK SHA-256: `f1030468d0cf2bc1a7f0b7868f2ef94f156e1ac7ba0f5ba9818d7868ba0648c6`; размер **72,540,198 bytes**.
- Package: `pro.celikom.yandex.nativeclonelab`; подпись владельца сохранена; `UPDATE_EXISTING`.
- Source commit on `main`: `c87fea3401260a3cfb1faf58277357d4d6d056bc`.
- Build [51124676484](https://github.com/manufact-test/nomusic/actions/runs/51124676484), source checks [51124676422](https://github.com/manufact-test/nomusic/actions/runs/51124676422), exact verification [51126185802](https://github.com/manufact-test/nomusic/actions/runs/51126185802), isolated stage [51126378145](https://github.com/manufact-test/nomusic/actions/runs/51126378145), owner approval [51129145682](https://github.com/manufact-test/nomusic/actions/runs/51129145682), Floki root publication [51130795471](https://github.com/manufact-test/nomusic/actions/runs/51130795471) — SUCCESS.
- Root publication independently checked the exact owner-only HTTPS receipt and real GitHub deployment approval. The stable manifest and both public APK routes were fetched over HTTPS; immutable and generic APKs both returned 200 and passed full SHA-256 + exact-size verification.
- Temporary root maintenance request restored to safe no-op; [51131178540](https://github.com/manufact-test/nomusic/actions/runs/51131178540) SUCCESS.
- Stable feed: `https://celikom.com/updates/android/a1-stable.json`.
- Immutable APK: `https://celikom.com/releases/android/a1/24025635-f1030468d0cf2bc1a7f0b7868f2ef94f156e1ac7ba0f5ba9818d7868ba0648c6.apk`.
- Generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.

## Следующий шаг — только реальное OTA на HONOR 50

Последняя документированная диагностика показывала `V24025634`. Если эта версия ещё установлена, ожидаемый переход — **24025634 → 24025635**.

1. На существующей установке CELIKOM открыть **Обновления → Проверить обновления → Скачать и установить**.
2. Не скачивать APK вручную, не удалять приложение, не очищать данные и не менять аккаунт.
3. После обновления проверить вход/данные, запуск CELIKOM и оригинальных треков, Stop/Start и «Мою волну».
4. Прислать свежий diagnostic TXT. Сверить установленный versionCode, состояние обновлятора и A1-505 FileInfo → MediaItem strict join.

**Важно:** публикация 100.7 полностью подтверждена, но функциональная приёмка на устройстве ещё не пройдена. Не заявлять, что A1-505 закрыта, пока не проверены реальное OTA и свежая диагностика.

## Неизменные ограничения

- Не возвращать внутренний ID `93` в публичные действия, ссылки или уведомления.
- Не ослаблять strict join и не угадывать public Track ID по title/duration/таймингам.
- Не менять audio core, Exo/Media3 playback, decoder, PCM, Stop/Start или MAIN/GOLD `24025620` без отдельного подтверждённого основания.
- Не давать отдельный APK для ручной установки.
- Windows release pipeline не трогать.

---

## HISTORICAL 100.6 DIAGNOSIS AND PRE-100.7 IMPLEMENTATION PLAN


## 1. Сначала прочитать

1. Этот раздел фиксирует исторический технический контекст 100.6; актуальная задача — OTA 100.7.
2. `docs/android/NEXT-CHAT.md` — точка входа.
3. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md` — релизная история.
4. `docs/android/CELIKOM-A1-502-POST-1004-ID-REGRESSION-AND-UI-BATCH-HANDOFF-20261222.md` — только исторический контекст; старый план больше не выполнять.
5. `docs/android/CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md` и `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md` — действующий релизный маршрут, с учётом их верхних актуальных блоков.

## 2. Исторический релизный контекст 100.6 до выпуска 100.7

- CELIKOM **100.6**, Android `versionCode 24025634`, публичный Stable.
- Подписанный APK SHA-256: `f2a99a5073160c14ab39ecf09e06cdfc56f43f5a025c17a6b5e8ee473bba1a80`.
- Package: `pro.celikom.yandex.nativeclonelab`; подпись владельца сохранена; режим установки `UPDATE_EXISTING`.
- Код A1-503 находится в `main`: commit `83faf969188bce0255f29ec43e708574e11cf088`.
- Build [51085701809](https://github.com/manufact-test/nomusic/actions/runs/51085701809), source-only checks [51085701986](https://github.com/manufact-test/nomusic/actions/runs/51085701986), exact prepublication verification [51087013036](https://github.com/manufact-test/nomusic/actions/runs/51087013036), isolated staging [51087184175](https://github.com/manufact-test/nomusic/actions/runs/51087184175), protected owner approval [51104454428](https://github.com/manufact-test/nomusic/actions/runs/51104454428), Floki root publication [51106276138](https://github.com/manufact-test/nomusic/actions/runs/51106276138) — все SUCCESS.
- Возврат одноразового maintenance-запроса в safe no-op [51106538727](https://github.com/manufact-test/nomusic/actions/runs/51106538727) — SUCCESS.
- Stable feed: `https://celikom.com/updates/android/a1-stable.json`.
- Immutable APK: `https://celikom.com/releases/android/a1/24025634-f2a99a5073160c14ab39ecf09e06cdfc56f43f5a025c17a6b5e8ee473bba1a80.apk`.
- Generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- Диагностика HONOR 50 подтверждает активную версию `V24025634`. Сам маркер не доказывает способ установки.
- Последний известный main до этого handoff: `438c8033ea04bae4f77e679d814c5c95a169ed1b`. Кодовая основа — A1-503; последующие изменения перед handoff были release/maintenance, не новый музыкальный фикс.

**Важно:** 100.6 опубликована и запущена на устройстве, но функциональная приёмка текущей задачи НЕ пройдена. Успешная CI-сборка и публикация не доказывают правильную runtime-привязку ID.

## 3. Суть проблемы — что доказано диагностикой

### 3.1. Сам ID из FileInfo перехватывается

- FileInfo API proxy hook зарегистрирован; classloader и интерфейс API совпадают.
- `AUDIO_FCK_REQUEST / TRACK_ID_RECORDED` — **10 раз**.

Значит, запрос FileInfo и его параметр `trackId` видны CELIKOM. Но это ещё не доказывает, что ID относится именно к песне, выбранной сейчас в Yandex Music.

### 3.2. Теряется точная связь с текущим MediaItem

- `MEDIAITEM_SESSION_PRODUCER / OBSERVER_READY` присутствует.
- `WITNESS_STORED_WEAK` — 11 записей.
- `FILEINFO_MEDIAITEM_FRAME / NO_EXACT_PRODUCER_WITNESS` — **10 из 10 FileInfo-захватов**.
- Маркер `EXACT_CURRENT_SOURCE_HANDOFF` в диагностике отсутствует.
- `FILEINFO_BIND` не получает MATCH: фиксируются `STRICT_JOIN_UNAVAILABLE`, позднее — `STRICT_JOIN_STALE`.

Producer hook вызывается и сохраняет слабое свидетельство MediaItem, но при захвате FileInfo не удаётся получить доказательство, что это **тот же самый Java-объект MediaItem**, который относится к выбранному текущему renderer source.

Это главный доказанный разрыв. Почему конкретно объект не совпадает или runtime-свидетельство недоступно, пока НЕ доказано. Нельзя выдавать гипотезу о неправильном методе, аргументе или ClassLoader за установленную причину.

### 3.3. Почему не включаются кнопки

A1-503 разделил:
- внутренний ID MediaSession — локальная идентичность снимка песни;
- публичный Yandex Track ID — отдельная идентичность для ссылок и действий;
- ID из FileInfo — пригоден для действий только после строгой привязки к точной текущей ревизии и owner epoch.

В сохранённых `WINDOW_STATUS_PAYLOAD` только одна ревизия имеет `CTA_S1_U1`; остальные наблюдавшиеся ревизии — `CTA_S0_U0`. Значит, кнопки выключены не из-за CSS/HTML, а потому что native eligibility не подтверждён.

### 3.4. Отдельная проблема ответа FileInfo / аудиогранта

- `AUDIO_FCK_RETROFIT_CALL_HOOK / NO_MATCHING_METHOD` — 10 раз.
- `AUDIO_FCK_PARSE_RESPONSE_HOOK / NO_MATCHING_METHOD` — 10 раз.
- В export summary Retrofit Call hooks, Parse Response hook, OkHttp Call Factory hook, OkHttp Response hook и Response Body hook — `NOT_REGISTERED`.
- Ответы показывают `REQUEST_TRACKID_UNSEEN`, `RESPONSE_NOT_ELIGIBLE`, `NO_CURRENT_SOURCE`; original source witness — `UNAVAILABLE`.
- Есть 3 события `AUDIO_FCK_REPLACEMENT / FILEINFO_DTO / PATCHED`, но также 10 событий `OWNER_GRANT / PENDING_OR_UNAVAILABLE`.

Нельзя заявлять, что аудиоподмена полностью перестала работать: в диагностике есть успешные DTO patch. Но стабильная связь запроса, ответа и исходного источника не доказана. Это второй, связанный по FileInfo, но отдельный runtime-участок. Не смешивать его с UI-исправлением без подтверждения общей причины.

В конце диагностики есть `A1_481_FORENSIC_SUMMARY` с verdict `UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN`. Это открытое свидетельство, не повод менять декодер наугад.

## 4. Что нельзя откатывать или ломать

1. **Не возвращать ID `93` в публичные действия.** Это внутренний MediaSession ID. `NativeYandexTrackLink.publicTrackId("93")` обязан возвращать null.
2. Не ослаблять `PublisherFileInfoRevisionJoin`: никаких привязок по одному title/artist/duration, порядку событий, таймеру, «последнему запросу» или совпадению короткого ID.
3. Не убирать owner epoch, metadata sequence, callback sequence, metadata callback sequence, source generation и Period identity.
4. Не менять audio core, Exo/Media3 playback, decoder, PCM, source switching, Stop/Start, grant lifecycle и GOLD baseline ради косметического включения кнопок.
5. Не трогать MAIN/GOLD `24025620`, package, signer, namespace и режим обновления.
6. Не возвращаться на 100.5 как на «готовое исправление»: там не доказана безопасная обработка внутреннего ID `93`.
7. Не давать владельцу отдельный APK. Следующая приёмка — только обычным OTA поверх существующего CELIKOM.

## 5. Точные файлы и места для расследования

**Текущая песня и публичная идентичность**
- `NativeCurrentSong.java`: `Metadata.from()`, `State.publicTrackId()`, `setPublisherTrackId()`.
- `NativeYandexTrackLink.java`: `publicTrackId()`, `isPublicTrackId()`, `publicTrackIdFromUri()`.
- `NativeCelikomWebPanel.java`: `publisherTrackIdForState()`, `publisherForAction()`, `canSuggestWindow()`, `canUploadWindow()`, `windowVersionStatus()`.
- `NativeWindowSongPresence.java`: `observe()`, `publisherForStatus()`, `applyMetadata()`. Сохранить: `NOT_INDEXED` может дать status-only NONE, но MediaSession ID не становится публичным ID.
- `NativeCelikomNotification.java`: тот же public-ID guard для notification actions.

**FileInfo → producer MediaItem → текущий renderer source**
- `ExitCallsiteWitness.java`: `currentMediaItemProducerCallFrame()`, `captureCurrentSourceJoinForMediaItem()`, `captureFileInfoRequest()`, `currentPublisherFileInfoRevisionJoinContext()`, `bindPendingFileInfoRequestTrackId()`, `installMediaItemSessionProducerWitness()`.
- `MediaItemProducerWitnessRegistry.java`: exact reference, weak reference, owner epoch, `findExact()`.
- `NativeRendererStreamEvidence.java`: `currentExactSourceMediaItemWitness()`, обновление/сброс выбранного source witness.
- `StageBAudioEvidence.java`: `publisherFileInfoCandidates()`, `joinPublisherFileInfoRequest()`, связь creator Track / Wrapper / Album / Source / MediaItem.
- `PublisherFileInfoRevisionJoin.java`: `evaluate()`, `hasExactMediaItemWitness()`, `matchesMetadataReadback()`, `matchesMetadataRevisionReceipt()`.

**Запрос → Retrofit Call → OkHttp Call → Response**
- `FileInfoCallResponseCorrelation.java`
- `FckOkHttpCallContract.java`
- `ExitCallsiteWitness.java`: `installFckRetrofitCallResponseWitness()`, `installFckOkHttpCallFactoryWitness()`, `installFckOkHttpCallResponseWitness()`, `installFckOkHttpCallParseResponseWitness()`, `processFckRetrofitResponseObject()`.

**Подписанные DEX-аудиты и ephemeral targets**
- `android/native-yandex-hooklab/ci/a1_405_narrow_mediaitem_handoff_audit.py`
- `android/native-yandex-hooklab/ci/a1_405_signed_mediasession_source_producer_audit.py`
- `android/native-yandex-hooklab/ci/a1_private_mediasession_mediaitem_edge_target.py`
- `android/native-yandex-hooklab/ci/a1_private_current_mediaitem_source_target.py`
- `android/native-yandex-hooklab/ci/a1_private_selected_mediaitem_metadata_identity.py`

Сгенерированный private target не переносить в репозиторий: он создаётся только в доверенном CI из закреплённого подписанного XAPK.

## 6. Исторический план расследования (использовать после свежей диагностики 100.7, если дефект сохраняется)

### Этап A — восстановить фактическую цепочку, не меняя поведение

1. Открыть именно `main`. Проверить HEAD, рабочее дерево и последние коммиты. A1-503 `83faf969...` — кодовая основа 100.6. Старую feature-ветку не использовать как стартовую.
2. Просмотреть diff A1-503 относительно предыдущего принятого источника, особенно перечисленные native-файлы. Убедиться, что после A1-503 в main нет незамеченных изменений музыкального ядра.
3. Пройти один конкретный FileInfo request по correlation ID: request capture → producer frame → source witness → metadata revision witness → candidate → strict join.
4. Добавить privacy-safe причины отказа на каждом шаге:
   - producer hook не вызван;
   - hook вызван, но registry не содержит exact текущий объект;
   - renderer MediaItem witness отсутствует;
   - producer MediaItem и renderer MediaItem — разные ссылки;
   - owner epoch не совпадает;
   - source generation / Period ID устарел;
   - metadata readback receipt отсутствует или устарел;
   - creator candidate отсутствует/неуникален;
   - request MediaItem не равен MediaItem candidate.
5. Не записывать raw ID, URL, токены, response body, аккаунт или аудио. Достаточно bounded enum-причин, sequence/generation, thread и уже используемых digest.
6. Проверить, почему `currentMediaItemProducerCallFrame()` не возвращает frame, хотя `WITNESS_STORED_WEAK` есть. Сам weak witness не доказывает current-source identity.
7. Для Retrofit безопасно снять реальную runtime-структуру Call: class/interface hierarchy, доступные методы и сигнатуры, return types и loader relation. Предположение о стандартных `enqueue/execute` не подтверждено. Не ставить hook на все методы подряд.

### Этап B — исправить только доказанный разрыв

1. Определить, какой конкретно объект связывает подписанный MediaItem-session producer с уже выбранным renderer source.
2. Сверить runtime с приватным DEX-аудитом и ephemeral target. В генераторе `a1_private_mediasession_mediaitem_edge_target.py` закреплён target token `612d87030ce047ac`, logical argument position 1; unit tests отдельно проверяют Xposed argument index для instance/static методов. Не менять token/index без нового подтверждения на закреплённом подписанном XAPK.
3. Если producer и renderer действительно получают разные объекты, найти подписанную цепочку, связывающую их с одним source revision. Не заменять identity equality на equals(), одинаковые поля, title/duration или временную близость.
4. Если теряется metadata readback receipt, восстановить точную связь: selected MediaSession, controller token, тот же metadata object, owner epoch, metadata sequence, song revision и metadata callback sequence.
5. Исправлять первый доказанный failing gate. Не переписывать весь механизм и не удалять независимые проверки «для прохождения».
6. Для Retrofit/OkHttp выбрать точку связывания только после получения реальной runtime-сигнатуры. Нужна одна точная цепочка request object → actual Call → response/callback object → FileInfo DTO. Не использовать глобальный последний request или порядок ответов.
7. Не смешивать response correlation с UI status. Ответ сервера не должен менять выбранную песню или разрешать чужой Track ID.

### Этап C — тесты до APK

Расширить:
- `NativeCurrentSongTest.java`: `93` остаётся внутренним; canonical public URI и строго привязанный FileInfo ID принимаются; stale revision/owner epoch и conflicting IDs отвергаются.
- `NativeWindowSongPresenceTest.java`: `NOT_INDEXED` даёт корректный status-only NONE; `93` не уходит в каталог, ссылки, Suggest или Upload.
- `NativeWindowStatusHttpFixtureRunner.java`: metadata resolution, duplicate/ambiguous results, stale callbacks, HTTP errors.
- `PublisherFileInfoRevisionJoin`: каждый обязательный gate отдельно, exact MediaItem reference, same session, owner epoch, callback/metadata sequences, source generation и Period identity.
- `FileInfoCallResponseCorrelation`: точный Call/Response на callback thread, параллельные запросы, обратный порядок ответов, request mismatch, stale/expired call.
- `webpanel-current-song.test.mjs`: валидный native ID включает нужные кнопки; отсутствие ID не включает; UI не подменяет native eligibility.
- Source contract tests для private target generators и существующих A1-405/A1-481/A1-495 регрессий.

Обязательные инварианты:
- внутренний `93` не появляется в public `trackId`, URL, API action payload или notification action;
- старый FileInfo response не открывает действия для новой песни;
- без строгого join — fail closed;
- успешный join открывает действие именно для текущей ревизии;
- никаких новых задержек в аудиопути и изменений GOLD audio core.

Запустить полный A1-497 prebuild/source-only gate и связанные A1-405, A1-481, A1-495 tests. Компиляция без runtime join regression не считается решением.

### Этап D — реальная проверка владельцем

1. После source-only зелёного статуса подготовить ровно один owner candidate поверх 100.6.
2. Следующий versionCode — **24025635**, friendly version — **100.7** (текущая функция `friendly_version()`). Не переиспользовать 24025634 и не собирать APK до завершения тестов.
3. Дать владельцу точный diff, тесты и список непроверенного.
4. Владелец выполняет привычное подтверждение/подписание через действующий Main flow. Не утверждать публикацию до реального protected approval.
5. После approval — exact stage/verification, Floki root publication, проверка stable feed и immutable/generic APK по HTTPS, SHA-256 и размеру.
6. Одноразовый Floki maintenance request после публикации вернуть в safe no-op и проверить успешный no-op run.
7. Владелец обновляет HONOR 50 только через CELIKOM → Обновления → Проверить обновления → Скачать и установить. Никаких ручных APK, uninstall или очистки данных.
8. Проверить несколько песен с прежним `S0_U0`, песню с внутренним ID `93`, canonical URI, песню вне каталога CELIKOM, быстрый Next/My Wave переход и поздний ответ старой песни. Проверить Suggest/Upload и обычное playback/pause/seek/Next/Stop/Start без новых задержек.
9. Получить новую диагностику после теста. Только по ней закрывать A1-505.

## 7. Правильный Main/release flow

- Все исходные изменения и тесты — в `main`. Не возвращаться на `feature/android-main-update-center-20261220`, не переносить оттуда коммиты и не открывать старый PR ради обхода Main.
- Source commit запускает source-only checks. Build candidate — через действующий `.github/workflows/android-a1-497-owner-private.yml` на main с новым versionCode 24025635 и обычным build-only trigger.
- Затем exact owner-stage verification и изолированная передача через `android-a1-497-owner-stage.yml` / `android-a1-497-floki-owner.yml`.
- Protected owner approval — через `android-a1-497-protected-promotion.yml` и environment `android-stable-production`. Не менять stable marker вручную и не обходить approval.
- Floki root publication — только через существующий защищённый maintenance flow. После публикации одноразовый request вернуть в safe no-op.
- Stable меняется только после owner approval и проверки точных байтов. Реальное принятие — OTA на HONOR 50.
- MAIN/GOLD `24025620` не трогать.

## 8. Критерии готовности

A1-505 закрывается только когда одновременно:
1. Доказана точная связка FileInfo Track ID с текущим selected MediaSession revision и renderer source.
2. Внутренний ID `93` нигде не используется как публичный.
3. Suggest/Upload доступны правильной песне и не переносятся на соседнюю/предыдущую.
4. Retrofit/Response path восстановлен или отдельно задокументирован как открытый дефект без ложного заявления о готовности аудиоподмены.
5. Полный source test suite PASS.
6. Owner-approved 100.7 опубликована на Floki; stable feed и APK bytes сверены.
7. Владелец подтвердил реальное OTA и проверку на HONOR 50.

**В этом handoff код и релиз не менялись. 100.6 остаётся текущим Stable; исправление и 100.7 — задача следующего чата.**
