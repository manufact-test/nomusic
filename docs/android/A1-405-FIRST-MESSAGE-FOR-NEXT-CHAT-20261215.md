# CELIKOM Android A1-405 — ЕДИНСТВЕННОЕ АКТУАЛЬНОЕ ДЗ / ПЕРЕДАЧА СЛЕДУЮЩЕМУ ЧАТУ

> **ВАЖНО — исправление ТЗ после замечания владельца 15.12.2026:** разделы 5, 10 и 11 ниже НЕ разрешают редактировать общий музыкальный путь и методы `ExitCallsiteWitness`/FileInfo. Их предложения о непосредственном «исправлении bindPendingFileInfoRequestTrackId» и «переподключении Request/Response» как способе восстановления статусов **ОТМЕНЕНЫ**. Приоритет имеет раздел 12: сначала проект отдельного пассивного потребителя уже существующих доказанных событий/состояния, без вмешательства в аудиопоток. Актуальная APK 24025546 — защищённый рабочий аудиобазис.

**15 декабря 2026 года. P0: BROKEN / NOT ACCEPTED.** Владелец проверил на единственном HONOR 50 последнюю APK `24025545`: **ни прежняя слышимая подмена песен, ни корректные названия/статусы/кнопки CELIKOM не работают**. Любые прошлые фразы ассистента «исправлено», «аудиопуть восстановлен», «готово» — **ОШИБОЧНЫ**. Зеленый CI, Redroid, `APPROVED`, `DTO_PATCH` и `AudioTrack` сами по себе не доказывают слышимый CELIKOM звук. **Приоритет — вернуть уже ПРИНЯТЫЙ рабочий аудиопатч**, а не строить новую систему.

**Источник истины:** этот файл, текущая живая ветка GitHub, оригинальная принятая source-база и свежая диагностика владельца. Старые разделы исторических документов могут противоречить этому состоянию; их даты и прежние «READY» не считать актуальными.

## 1. ЧТО БЫЛО ДО ПОЛОМКИ И ЧТО ПРОСИЛ ВЛАДЕЛЕЦ

Со слов владельца, до трёхдневной работы над определением текущей песни **основная аудиоподмена уже реально работала**; проект был примерно **на 80% готов**, а одним из главных оставшихся дефектов была «Моя волна» (в ней не всегда работала правильная подмена/определение). Исходный рабочий патч передали для **связывания с отображением текущей песни, статусом её версии и доступностью кнопок**. **Не просили переписывать или отбирать существующую аудиоподмену.**

Предыдущие ассистенты ошибочно внесли дополнительные проверки в общий FileInfo → audio pathway, сломали рабочее воспроизведение, три дня устраняли последствия и неоднократно объявляли частичные изменения «починкой». Это **регрессия, вызванная нашей реализацией**, а не новый исходный запрос владельца. Не переносить ответственность на владельца, не требовать другого телефона и не заставлять повторять бесконечные установки.

## 2. ЖЁСТКИЕ РАБОЧИЕ КООРДИНАТЫ

- Репозиторий: https://github.com/manufact-test/nomusic
- **Единственная ветка:** `experiment/android-a1-405-combined-owner-honor50-20261214`. **Не создавать ветку, не merge/cherry-pick, не начинать работу заново.**
- На момент передачи HEAD: `cec288922a0f4aa3dcef1deedbe3569d972a08b5` (документация после собранной версии). **Сначала проверить ЖИВОЙ HEAD**, поскольку этот документ обновляется коммитом.
- **Принятый владельцем рабочий аудиобазис:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Это source baseline для целевого сопоставления; не объявлять его готовой APK для установки без проверки сборки/подписи/версии.
- Поздний функциональный код A1-405 до первых восстановлений: `1f1b80398c9976bedaae938e9ea84f4388561b17`.
- Попытка исправить version gate: `ad405d6a8d6de9c83c0209b43c06295069e3517d`.
- Попытка частично вернуть audio admission: `5f1469468e1d53b0d531ffd12447a5ecf9b409f9`.
- Последняя реально установленная владельцем **неработающая** APK: `24025545`; source/build commit `aee16ffddae7747931fbc782d19d8d1f287ffd96`; Actions https://github.com/manufact-test/nomusic/actions/runs/49603232888 (CI SUCCESS, **owner FAIL**).
- `package`: `pro.celikom.yandex.nativeclonelab`; SHA-256 подписи владельца: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Один HONOR 50, одно установленное CELIKOM. Только `UPDATE_EXISTING`; **нельзя удалять приложение, очищать data/cache, разлогиниваться, менять Android Account/Passport, требовать другой телефон**. Не трогать установленную оригинальную Яндекс Музыку.
- **Account/Passport P0 уже ЗАКРЫТ**, A1-404 вне задачи. Не менять `Cipher`/decoder/AudioTrack/renderer/MAINLINE-1 frozen audio, Start/Stop/Restore, backend, оплаты, Firebase/NAV17, package, signer и permissions без отдельно доказанной необходимости. Не делать публикаций, Release/Draft.

## 3. ПОСЛЕДОВАТЕЛЬНОСТЬ ПОВРЕЖДЕНИЙ И НЕУДАЧНЫХ APK

| Сборка | GitHub Actions / исходник | Итог на HONOR 50 |
| --- | --- | --- |
| `24025543` | https://github.com/manufact-test/nomusic/actions/runs/49589453723 ; source `b54bfaa7cd0a352aa8d080dc1b2eb96de7e10d20` | **FAIL**: новые runtime-проверки `versionCode == 24025542` ошибочно блокировали нужные обработчики у обновлённого клона. Ни статус, ни подмена не работают. |
| `24025544` | https://github.com/manufact-test/nomusic/actions/runs/49598665054 ; source `e5f05038733332b644e79a216c240a7a146d8287` | **FAIL**: version gate исправили, но FileInfo ↔ MediaItem/Response строгая связка не работает; audio substitution 0. |
| `24025545` | https://github.com/manufact-test/nomusic/actions/runs/49603232888 ; source `aee16ffddae7747931fbc782d19d8d1f287ffd96` | **FAIL**: попытались отвязать audio DTO от strict UI join. Получены локальные PATCH/Cipher-события, но **владелец по-прежнему не слышит рабочей подмены, статус и текст также не работают**. |

**Ни одна из этих APK не принята.** Технический SUCCESS сборки означает сборку/установку/старт, но **не работающую музыку**. Не выдавать их снова, не заставлять пользователя возвращаться на них и не считать `24025545` успешной.

## 4. ПОСЛЕДНЯЯ ДИАГНОСТИКА `24025545` (ОТДЕЛИТЬ ФАКТ ОТ ГИПОТЕЗ)

Файл владельца: `CELIKOM-A1-Diagnostics-1797356576687.txt` — загружен **в предыдущем чате**, в GitHub **НЕ КОМИТТИЛСЯ**, так как может содержать личные данные. Если в следующем чате файл недоступен как attachment, использовать зафиксированные ниже privacy-safe события; не просить перезаписывать его просто ради повторения.

1. Export summary: 995 captured events в основной сессии, отсутствие dropped/truncated, 0 write failures. `DIAGNOSTIC_HOST/Y2025_PINNED/ARMED`, `AUDIO_FCK_RESPONSE_HOOK=REGISTERED`, `AUDIO_FCK_CIPHER_HOOK=REGISTERED`. Ошибка version gate из `24025543` действительно ушла.
2. **Аудио частично проходит через старые точки, но end-to-end не подтверждено:** `AUDIO_FCK_PLAYBACK_REQUEST/ORIGINAL_FILEINFO_API/MATCHED` встречается 10 раз; `AUDIO_FCK_REPLACEMENT/FILEINFO_DTO/PATCHED` — 2; есть один проход `CIPHER_MARKER_INIT → CIPHER_PASSTHROUGH → MPEG_CODEC → AUDIOTRACK_PLAY`. Однако **этого недостаточно для exact selected song/слышимой альтернативной композиции**. Аудиоисточник владельца по-прежнему **owner FAIL**. `ALT_EXO_OPEN/READ` и подтверждённые exact alternate source decisions не наблюдались; не называть DTО/Cipher counters успешной подменой.
3. **Случаи отказа контента:** встречается `RESOLVE/NOT_FOUND`, `FILEINFO_GRANT/UNAVAILABLE`, `OWNER_GRANT/PENDING_OR_UNAVAILABLE`; одновременно встречаются `APPROVED`, `SIGNED_GRANT/VALIDATED`, `AUDIO_RANGE/VALIDATED`. **Не утверждать, что сервер не работает для всех песен или что все одобрены.** Различать конкретные версии и точный текущий source.
4. **UI current-song identity broken:** `FILEINFO_MEDIAITEM_FRAME/NO_EXACT_PRODUCER_WITNESS` — 6, `STRICT_JOIN_UNAVAILABLE`/`STRICT_JOIN_STALE` продолжаются; `PRESENCE_DECISION/NO_EXACT_PUBLISHER_TRACK_ID`. MediaSession snapshots публикуются, JS WebPanel callback завершается. Отсутствие статуса вызвано недоказанным exact Publisher ID текущей ревизии, а не тем, что WebPanel никогда не получает событий.
5. **Transport strict identity broken:** `AUDIO_FCK_RETROFIT_CALL_HOOK/NO_MATCHING_METHOD` — 6, `AUDIO_FCK_PARSE_RESPONSE_HOOK/NO_MATCHING_METHOD` — 6; summary call/parse/OkHttp response hooks NOT_REGISTERED. При FileInfoResponse статусный join пишет `REQUEST_TRACKID_UNSEEN`/`RESPONSE_NOT_ELIGIBLE`/`NO_CURRENT_SOURCE`, хотя независимый аудиоледжер иногда видит `MATCHED`. Аудио-маркер и статусная exact identity **не одно и то же**.
6. Несколько source-route диагностик: `MODE1 ORIGINAL_NON_OF6_RETURN`, `MODE0 DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING`, gate `DEFERRED_ADMISSION_REJECTED`; это **не повод форсировать Of6, игнорировать PeriodID или переподключать renderer наугад**.
7. **Что уже установлено по diff:** до статусов проверка успешного FileInfo DTO для аудио не требовала `joined == true` с UI MediaSession. Позднее был внесён `if (!eligible || body == null || !joined)` — доказанная ошибочная зависимость нового статуса от аудиоподмены. Коммит `5f14694` убрал именно этот veto и вернул ограниченный request ledger, но **восстановил только часть пути**; этого оказалось недостаточно. Не заявлять, что все оставшиеся сбои уже объяснены только одним guard.

## 5. ОБЯЗАТЕЛЬНОЕ ДЗ: ПОЧИНИТЬ, А НЕ ПИСАТЬ ЕЩЁ ОДНУ ТЕОРИЮ

### Этап A — восстановить принятую аудиоподмену, а не переписывать её

1. **Прочитать** source коммита `3be79da`, текущей ветки и весь список diff по audio-классам; определить каждое изменение общего аудиотракта, сделанное ради song-status. Сопоставлять **семантику реального audio admission и source selection**, а не только один `if (!joined)`. Пройти связку original publisher FileInfoApi → Request/Response → owner signed grant → DTO patch → actual source → Cipher/MPEG → **слышимо выбранная версия**. Разобрать, чем нынешняя цепочка отличается от рабочего патча, и почему местные `DTO_PATCH` и `Cipher` не привели к нужной слышимой версии.
2. Подробно проверить в первую очередь `ExitCallsiteWitness.java`, `StageBAudioEvidence.java`, `NativeOwnerControlPlane.java`, `NativeCurrentSong.java`, `FileInfoCallResponseCorrelation.java`, `NativeRendererStreamEvidence.java`, `NativeSourceBatchTrace.java` и текущие `Mode0/Mode1` guards. Ранее рабочие условия из `3be79da` вернуть **точечно и с доказательством**; **не заменять целые классы старой версией** — так можно потерять рабочий Account/Passport P0 и новые безопасные функции.
3. **Не привязывать звук к UI статусу.** Нельзя, чтобы `WAITING`/`NO_EXACT_PUBLISHER_TRACK_ID`, MediaSession revision, WebPanel и доступность Suggest/Upload отключали ранее принятую подмену. При этом **никакого подставного Track ID**, track-title, очереди, временного «соседнего» соответствия или смешения source/epoch/PeriodID. Песни без CELIKOM должны играть обычным источником. У аудио должна остаться строгая корректная привязка к своей оригинальной композиции и одобренной версии, но **не к новой сломанной UI-корреляции**.
4. **Никакой широкой пересборки модели проигрывателя, новой аудиосистемы, массового revert ветки, merge, новых endpoints/поллинга, обнуления прогресса**. Проверить каждое нужное исправление на source-level positive/negative tests: approved currently selected → alternate; нет версии → original; другой/устаревший трек, разный ownerEpoch/PeriodID, skip A→B→A → не допускают неправильной подмены; параллельный ответ не потребляет чужую заявку.
5. Если после восстановления source не хватает реального runtime ABI, доказать **точное первое отсутствующее звено** по существующим событиям/минимально необходимой диагностике, прежде чем выпускать очередную сборку. Не делать новую версию «на всякий случай».

### Этап B — отдельно восстановить названия/статусы/кнопки

1. После изоляции аудио разобраться с MediaItem producer witness → async FileInfo request → concrete Retrofit Call/parseResponse → current MediaSession revision. Сейчас `NO_MATCHING_METHOD` указывает, что метод, который мы предположили для hook, не совпадает с реальным runtime ABI; `NO_EXACT_PRODUCER_WITNESS` означает, что точный MediaItem всё ещё не привязан.
2. Найти **доказанный exact object/call/response handoff** в исходном pinned runtime. Не «чинить» статус посредством numeric Track ID, title/artist, простого совпадения времени/callback order, старого snapshot или соседней песни. Сохранять `ownerEpoch`/selected session/MediaItem object/PeriodID/source generation/revision и fail-closed при ambiguous/stale/prefetch. Случайные сигналы `EXACT_TRACK_ID` в метаданных не заменяют Publisher ID нужной композиции.
3. После точной identity status вычисляется для **текущей композиции**. Правильно отображать название/исполнителя, различать `APPROVED`/`NONE`/`WAITING` и обеспечивать корректность Suggest/Upload. Кнопки не активируются без подтверждённых прав и текущего состояния. **UI изменения никогда не меняют audio route**.
4. Не затрагивать Account/Passport P0 и A1-404.

### Этап C — gates, APK и фактическая приёмка

1. Точечные Java/Python regression tests и реальные source diff assertions; CI test-only `.github/workflows/android-a1-405-status-latency-jvm.yml`, source compile-only `.github/workflows/android-a1-405-source-compile-only.yml`, затем все retained A1/Account/WebPanel/gates.
2. Только после **конкретного исправления**, тестов и source compile PASS — **одна** combined owner APK по `.github/workflows/android-a1-405-owner-build-only.yml`, `versionCode > 24025545`, тот же package/signer/исходный publisher-signed XAPK, `UPDATE_EXISTING` и Redroid/provenance PASS. Пользователь уже разрешил действительно необходимые диагностические сборки, не спрашивать повторно. **Не выпускать параллельные/диагностические «пустые» APK, не создавать Release/Draft, не публиковать.** Обязательно дать **ПРЯМУЮ ссылку для скачивания** APK, не только Actions.
3. Минимальный первый тест на **единственном HONOR 50** — песня из «Наших песен», на которой ранее работала оригинальная принятая подмена: нужно **реально услышать CELIKOM**. Далее одна песня без версии — обычный оригинал. Только после аудио PASS — «Моя волна», правильное название/статус/кнопки, переключение A→B→A, pause/resume, WebPanel reopen.
4. Не гонять владельца по десяткам сценариев, если базовая проверка опять провалилась. При owner FAIL **A1-405 = NOT ACCEPTED**, анализировать точную причину, а не объявлять green build победой.

## 6. ЧТО УЖЕ ДЕЛАЛИ, ЧТО ПОЛУЧИЛОСЬ, ЧТО НЕТ

- Реализовали MediaItemProducerWitnessRegistry (32 weak refs / TTL 30s), FileInfoCallResponseCorrelation, статусные trace/callback и UI. JVM контрактная проверка была зелёной, **но HONOR 50 не дал exact identity join**.
- Починили три причины CI FAIL: некомпилируемый список source files, устаревшая проверка versionCode, drift clone manifest. Все эти ошибки упаковки уже исторические; не повторять исследование без нового evidence.
- Починили runtime version gate `==24025542` для clone-upgrades (сборка `24025544`); восстановили часть прежнего FileInfo admission (сборка `24025545`). На телефоне обе **FAIL**, статус и слышимая подмена не приняты. Итог: **полного восстановления НЕ БЫЛО**.
- Account/Passport P0 остался закрытой задачей, не открывать её повторно.
- Документ фиксирует **ответственность предыдущей реализации** за регрессию. Следующий чат не должен делать вид, будто работающая музыка никогда не существовала.

## 7. ОБЯЗАТЕЛЬНАЯ ПОСЛЕДОВАТЕЛЬНОСТЬ ДЛЯ НОВОГО ЧАТА

1. Проверить живую ветку и прочитать эту каноническую передачу.
2. Сравнить `3be79da` с текущим source **по всей фактической аудиоцепочке**, выделив вмешательства song-status/transport. Выдать коротко: «что в рабочем патче выполнялось, что перестало выполняться, какой узел это сломал».
3. **Исправить исходники**, сохранив все другие готовые части, и добавить regression tests.
4. Прогнать CI/gates. Никаких обещаний результата до PASS.
5. Если оправдано фиксом — одна корректная обновляющая APK и **прямая ссылка**. Если пока невозможно доказать правильность fix — не расходовать время владельца на новый слепой тест.
6. После подтверждённого слышимого восстановления аудио — добить exact current-song/status/buttons и нерешённый путь «Моя волна», не вмешиваясь опять в работающую подмену.

**ПРИЁМКА:** Владелец лично подтверждает, что подмена approved собственных песен реально слышна, песни без версии идут оригиналом, My Wave и «Наши песни» определяют правильную композицию, статусы и кнопки соответствуют этой композиции, переключение/пауза/фон/повторное открытие не переносят статус на чужую песню. Пока это не случилось — **BROKEN / NOT ACCEPTED**.

## 8. ССЫЛКИ НА ИСТОРИЧЕСКИЕ ДОКУМЕНТЫ (НЕ НОВОЕ ДЗ)

- `docs/android/A1-405-REGRESSION-DIAGNOSIS-20261215.md` — исследование исходной регрессии.
- `docs/android/A1-405-IMPLEMENTATION-CHECKPOINT-20261215.md` — исторические реализации и CI checkpoint.
- `docs/android/A1-405-CREATOR-FILEINFO-SEMANTIC-AUDIT-20261215.md` — issuer/creator/response semantics, negative audit.
- `docs/android/A1-405-POST-COMBINED-HONOR50-RETEST-PLAN-RU-20261214.txt` — исторический сценарий с устаревшей `24025543`. НЕ считать его актуальной инструкцией установить старый APK.
- Предыдущие полные диагностические TXT оставались в разговоре, не в GitHub.

**Следующему чату:** это не задача «написать ещё один статус» и не разрешение снова ломать музыку. Это задача **восстановить принятый рабочий патч, затем закончить связывание UI с точной текущей песней**, с доказательствами, а не догадками.

---

## 9. UPDATE 15.12.2026 — ТОЧЕЧНОЕ ВОССТАНОВЛЕНИЕ AUDIO MAINLINE-1 / HONOR 50

**СТАТУС: ИСХОДНИКИ И APK ПРОВЕРЕНЫ В CI, РЕАЛЬНЫЙ ЗВУК НА HONOR 50 ЕЩЁ НЕ ПОДТВЕРЖДЁН. A1-405 = NOT ACCEPTED.** Этот раздел обновляет старую передачу выше без её удаления.

### 9.1 Что сделано в одной существующей ветке

- До работ HEAD был `4c49cd7284935e5f2a2bab62f572e620e824b75c`. Принятая аудиобаза для сравнений: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.
- `4837020e77ca970643fa084c21e51715d7c07d54`: в `NativeOwnerControlPlane.java` валидный signed FileInfo grant больше **не удаляется** из аудиокеша только из-за mismatch ревизии UI. Неподписанные/просроченные/невалидные разрешения всё ещё отклоняются. В `StageBAudioEvidence.java` восстановлена принятая read-only `reconcileLateIssuerForSelectedSource` в отдельном `onAcceptedOriginalFileInfoResponseForAudio(String)`, который вызывается в `ExitCallsiteWitness.java` независимо от строгого UI join. Этот witness **не выдаёт разрешение на подмену** и не доказывает слышимый звук.
- `886b36b81908875c0c14d7cdaece2c364fd3ad39`: в оригинальном `FileInfoApi` proxy сначала независимо фиксируется signed numeric playback Track ID и запускается prefetch approved signed grant; лишь потом выполняется потенциально падающий/недоступный `MediaItem`/status observer. Выделен `rememberPlaybackFileInfoRequestTrackId`, аудиоledger не зависит от `MediaSession`/producer frame. Если UI correlation падает, её ошибка не препятствует warm-up аудио. Source code и status-консервативная защита сохранены. Добавлены позитивные/негативные проверки в `test_a1_405_status_trace_contract.py`.
- Проверено, что `CelikoFileInfoResponsePatcher.java`, `FckResponseConstructorContract.java`, `NativeFileInfoReplacementPolicy.java` имеют одинаковые blob SHA в принятом baseline и текущем коде: исходный DTO patcher и eligibility не переписаны.
- Account/Passport P0, A1-404, package, подпись, Cipher, decoder, AudioTrack, renderer, Start/Stop/Restore не менялись. Новая ветка, merge, cherry-pick, GitHub Release не создавались.

### 9.2 Тесты и APK

- A1-405 JVM/Python/WebPanel/retained source regressions: **SUCCESS**, Actions `49608761578` (исходники `886b36b`).
- Android source compile-only из pinned signed XAPK: **SUCCESS**, Actions `49608761457` (исходники `886b36b`).
- Одна owner-signed APK `versionCode 24025546` создана коммитом workflow `7913735ee322ebf904471a810413f2001d1319b0`; Actions `49609938734`: **SUCCESS**, в том числе package, Java/Python/status/account gates, подпись, Redroid Android 13 startup.
- GitHub Actions artifact `celikom-a1-405-honor50-apk`, ID `16912533837`, содержит одну APK `CELIKOM-A1-405-HONOR50-20261214.apk` (имя исторически сохраняется), README, provenance и hashes. Прямой APK из ZIP извлечён и checksum-проверен для выдачи владельцу в текущем чате как `CELIKOM-A1-405-HONOR50-24025546.apk`.
- APK: 72 007 660 байт, SHA-256 `478643b14af273ae4bd9ba3f2ee2724a1eb2cbec71669e3fba9c620b8516c643`; package `pro.celikom.yandex.nativeclonelab`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING` только поверх 24025545. `REDROID_ANDROID13_STARTUP_PASS_ACCOUNT_PROMPT_NOT_TESTED`.
- CI PASS, DTO_PATCH, Codec/AudioTrack events и Redroid startup **не являются доказательством реальной слышимой подмены на HONOR 50**. Owner-device validation остаётся обязательной.

### 9.3 Следующий шаг / то, что НЕ закрыто

1. Владелец устанавливает ровно эту единственную APK поверх текущей, **без удаления или сброса**, включает CELIKOM, проверяет ранее работающую approved собственную композицию в «Наших песнях» на слух; затем трек без CELIKOM-версии должен играть оригиналом. При FAIL анализировать новый bounded privacy-safe TXT, не выдумывать успешную подмену и не делать слепых APK.
2. Лишь после owner PASS слышимого audio отдельно исправить доказанный exact `MediaItem → Publisher Track ID → selected MediaSession revision` status join. Старые `NO_EXACT_PRODUCER_WITNESS`, `NO_MATCHING_METHOD`, `STRICT_JOIN_STALE`, `NO_EXACT_PUBLISHER_TRACK_ID` **ещё не считаются исправленными**. UI кнопки должны оставаться fail-closed, но не мешать аудио.
3. После этого отдельно «Моя волна», A→B→A, пауза, фон, повторное открытие, отсутствие переноса чужого статуса. Никаких обещаний full PASS без owner HONOR 50.

**Текущий исходный код для APK:** `7913735ee322ebf904471a810413f2001d1319b0` (два source-коммита и workflow version bump). Последующий documentation-only HEAD может отличаться; не путать с APK source commit.


---

## 10. OWNER CHECKPOINT — 24025546: AUDIO RESTORED; SONG STATUS/BUTTONS REGRESSED

**15 December 2026. Latest HONOR 50 report: user's own CELIKOM audible replacements are back on APK 24025546. This is owner-observed AUDIO restoration, NOT A1-405 full acceptance. The displayed current-song title/artist work; CELIKOM presence status and Suggest/Upload availability do NOT.** Do not re-open or rewrite the working audio path, build a second player, or ship APK until a precise UI/identity-only source correction is demonstrated.

### Confirmed runtime evidence in owner's diagnostic (not committed; private TXT remains chat-only)

- Source: `CELIKOM-A1-Diagnostics-1797359008143.txt`, a 3060-line bounded prefix-and-tail diagnostic. No raw tracks, exact IDs, or private content are in this repository.
- 8 `FILEINFO_MEDIAITEM_FRAME / NO_EXACT_PRODUCER_WITNESS` out of 8 observed FileInfo captures. Signed producer does store weak witnesses, but none attaches at current FileInfo request boundary.
- `AUDIO_FCK_PARSE_RESPONSE_HOOK / NO_MATCHING_METHOD`: 8 runtime failures plus NOT_REGISTERED export summary. `AUDIO_FCK_RESPONSE_TRACK / REQUEST_TRACKID_UNSEEN`: 16 response observations. The new exact Retrofit Request–Call–Response join remains broken.
- `FILEINFO_BIND`: 68 `STRICT_JOIN_STALE`, 10 `STRICT_JOIN_UNAVAILABLE`, 54 `NO_UNIQUE_CURRENT_REVISION_CANDIDATE` events (including trace/playback duplicates). `PRESENCE_DECISION`: 11 `NO_EXACT_PUBLISHER_TRACK_ID` skips, 2 `NO_CURRENT_SNAPSHOT`; owner export revision 6 WAITING.
- 4 `AUDIO_FCK_REPLACEMENT / FILEINFO_DTO / PATCHED` events; at least one correlated cipher→MPEG→AudioTrack route, consistent with the owner's explicit audible PASS. Counts alone never prove audible audio; owner report is decisive.
- UI WebPanel JavaScript callbacks complete; title/artist MediaSession snapshots publish. The blocking condition is the attempted publisher identity/status join, **not lack of UI rendering or total loss of status/button implementation**.

### Historical status code was preserved — DO NOT REBUILD IT

- Historic source `88c58644a6` (A1-392), `6bc8b7855e` (A1-393), and `a4b9b20d281bd6701e9227ded988ac5f501cd822` (A1-397) remain accessible in GitHub. They contain prior `NativeCurrentSong.State.canSuggest/canUpload/versionLabel`, publisher ID correlation, and `NativeCelikomWebPanel` current-song payload.
- Earlier `A1-392` and `A1-397` State logic only required signed-in, status=`none` (and refresh guard in A1-397) to enable buttons. Current `NativeCurrentSong.State` additionally requires `hasPublisherIdentity()`, correct ownerEpoch/revision, and selected session not suspended. The strict current join cannot establish that identity in actual HONOR 50 runtime, so the state stays waiting and actions fail closed. **Do not remove the identity guard blindly**: older builds still had correctness issues during track switches / My Wave.
- Current `NativeCelikomWebPanel.java` still publishes title, artist, duration, version label/status and canSuggest/canUpload; no need to redo UI layout or buttons. It resets any version status when current publisher ID cannot be proven, correctly avoiding stale incorrect status, but makes this specific regression visible.
- Current strict `PublisherFileInfoRevisionJoin.evaluate` requires request MediaItem identity, selected source/PeriodID and selected MediaSession revision all exact. Current `currentMediaItemProducerCallFrame` can only recover it from live exact renderer source + producer weak registry; owner runtime proves that handoff was not obtained for observed FileInfo requests.

### Single next engineering task (NO AUDIO MUTATIONS)

1. Keep last owner-audibly-working APK source `7913735ee322ebf904471a810413f2001d1319b0` and installed APK `24025546` as protected AUDIO baseline. The current branch HEAD can be documentation-only newer. Never reset full branch or edit Cipher/decoder/AudioTrack/renderer/Start-Stop/Restore/Passport/A1-404.
2. Diff previous near-working current-song/UI correlators (A1-392–A1-397) against current `ExitCallsiteWitness`, `NativeCurrentSong`, `PublisherFileInfoRevisionJoin`, `MediaItemProducerWitnessRegistry` and `NativeCelikomWebPanel`. Recover exact source of available identity and state transitions without copying old unsound prefetch mappings.
3. Fix the missed causal request→MediaItem/source and Request→Call→Response handoffs in the **status-only** path. Prefer signed-original object identity and proven async handoff; reject stale/ambiguous/prefetch/previous-track identities. A null/unavailable status must never affect audible FileInfo grant cache or DTO patch route.
4. Add positive (ordinary album, My Wave other-track, approved own-track) and negative (next-track prefetch, A→B→A, stale revisions, source switch, different/collected MediaItem, account epoch) regression tests, then source compile and isolated tests before **one** owner update. Do not send speculative APK merely to test whether an `if` helps.
5. After owner confirms restored statuses and Suggest/Upload, complete originally remaining bug: own CELIKOM songs specifically when they appear in **«Моя волна»**, without perturbing ordinary playback.

**Acceptance now split:** AUDIO for approved own songs = owner-reported PASS on 24025546; versions/status/buttons = FAIL; My Wave own songs = NOT ACCEPTED; overall A1-405 = NOT ACCEPTED. Protect audible PASS at all costs.


---

## 11. FINAL OWNER SCOPE — SALVAGE A1-404 STATUS COMPONENT ONLY (NOT AN APK ROLLBACK)

**15.12.2026, owner instruction for next work:** Current installed owner-tested `24025546` is the MASTER baseline. Its audible approved-song substitution was restored and Account/Passport P0 is complete. **Do not revert the APK, do not transplant an entire historical file, do not touch working music or Android Passport.** The deliverable is the repaired and completed historical ~70%-working **status/buttons/current-song correlation component**, integrated in place in the same branch; then one higher versionCode update APK only after passing gates.

### Exact donor — not a whole-branch rollback

- Historical partial-status source: `18b398f991f1c45063c3a344f60556b51e70ed81` (A1-404). See `docs/android/A1-404-CURRENT-SONG-UI-DIAGNOSTIC-AND-REPAIR-SPEC-20261214.md` §18. Owner-observed My Wave status largely stable; album sometimes correct; own-song presence intermittent/slow (up to ~10 seconds); diagnostic had 15 FileInfo captures and 12 bound-to-current revision events. NOTE: diagnostic lacked an unambiguous exact APK/source receipt. This was PARTIAL, not accepted or safe to restore wholesale. Historical A1-397 `29d60248a921ea5e7f124d2a01e36b6210296864` was owner-REJECTED for false/cross-track statuses after transitions/relaunch and must NOT be treated as a stable ready APK.
- Current built source: `7913735ee322ebf904471a810413f2001d1319b0`; APK `24025546` and owner-reported audible PASS, no new audible regressions permitted.
- Current docs-only branch HEAD may advance. Protect all commits and functional changes after A1-404, including A1-404 UI state fixes, A1-405 Account/Passport P0 and 24025546 audio recovery.

### Exact comparison and confirmed regression

1. Older `ExitCallsiteWitness.rememberFileInfoRequestTrackId()` recorded original exact FileInfo ID/session/revision/ownerEpoch and asked `bindPendingFileInfoRequestTrackId()` to claim the unique current metadata request and revalidate selected session/metadata before assigning exact Publisher ID.
2. Current `NativeCurrentSong.PublisherFileInfoRevisionCorrelation.claimForCurrentMetadata()` still has essentially the A1-404 same-generation/current-revision, non-prefetch, metadata-callback constraints. **Do not throw it out or re-implement it without a failing test.**
3. Current `ExitCallsiteWitness.bindPendingFileInfoRequestTrackId()` additionally requires `STAGE_B_AUDIO.joinPublisherFileInfoRequest() == PublisherFileInfoRevisionJoin.MATCH` both before and after the `setPublisherTrackId()`. That join requires exact MediaItem producer-frame→FileInfo request, selected source/PeriodID and MediaController metadata readback; on HONOR 50 all 8 observed FileInfo captures emit `NO_EXACT_PRODUCER_WITNESS`, and `FILEINFO_BIND` stays `STRICT_JOIN_UNAVAILABLE/STALE`. This is the demonstrated immediate block of current-song status, not a basis to modify audio.
4. `refreshCustomerSongStatus()` correctly refuses presence without `currentPublisherTrackIdForRevision()`, `NativeCurrentSong.State.hasPublisherIdentity()` correctly disables CTA without exact current identity, `NativeCelikomWebPanel.publishSongState()` still emits current song and action flags. Hence **do not paper over missing ID by forcing enabled buttons, copying a previous status, or hiding the check**.
5. The concurrent `FileInfoCallResponseCorrelation` Retrofit/OkHttp join reports `NO_MATCHING_METHOD`/response track unseen, and the witness registry exists but fails the current runtime handoff. Treat as unproven status-provenance instrumentation, not proof the audio path is faulty.

### Implementation assignment (STATUS PATH ONLY)

A. Diff **methods, not files** between A1-404 `18b398f...` and current live branch in:
`ExitCallsiteWitness.java` (`rememberFileInfoRequestTrackId`, `bindPendingFileInfoRequestTrackId`, `publishCurrentCustomerMediaSession`, `refreshCustomerSongStatus`),
`NativeCurrentSong.java` (request correlation, state, publisher identity/status refresh),
`NativeCelikomWebPanel.java` (immutable state publication/buttons),
`PublisherFileInfoRevisionJoin.java`, `MediaItemProducerWitnessRegistry.java`, `FileInfoCallResponseCorrelation.java` (status evidence only). Use historical A1-397 / A1-404 tests as behavioral references, not source to paste blind.

B. Re-enable the previously functional **exact current-metadata FileInfo → Publisher ID → pinned revision → presence → UI** positive path for ordinary album playback, while retaining correct current owner epoch, session reference, unique request, non-prefetch, metadata callback/revision, stale-response rejection. The present renderer-period/source identity join is over-constrained for UI at the observed FileInfo boundary; redesign which proof is essential for UI instead of requiring a missing synchronous audio renderer witness. An unproven/ambiguous FileInfo ID must remain UNKNOWN/disabled, never guessed. No title/artist/time/queue/neighbor track inference or forcing prefetchProven.

C. Repair remaining My Wave handoff: current song A → new song B, including **own CELIKOM B** and normal/without-version songs; late original response of A cannot decorate B; UI must not reuse approved/pending/none from A. Prove a true next-track prefetch independently; do not convert every current-track FileInfo request after a playback-state callback into a prefetch, nor any different request in current generation into the current song.

D. Preserve already implemented `versionStatusRefreshing` consistency: while checking, label must say checking and Suggest/Upload disabled. APPROVED or PENDING: buttons visible and disabled; NONE: correct eligible actions available if signed in and duration permits; unknown/error: visible disabled; no stale states, ownerEpoch/session changes flush status as appropriate. Don't touch button design/layout.

E. The status path may observe publisher FileInfo request/response **read-only**, but may not alter timing/order/conditions of `rememberPlaybackFileInfoRequestTrackId`, `warmFileInfoGrantFromPublisherTrackId`, `processFckFileInfoResponse`, accepted signed grants, DTO patch, original response, alternate source, StageB audio admission, renderer, Cipher, codec/AudioTrack. Existing Android Passport, account bridge, A1-404 resolved behavior, Start/Stop/Restore and existing WebPanel work are protected. Must demonstrate audio-first order survived in source test.

### Mandatory tests and release barrier

- Positive: approved own song from album, ordinary song with NONE, PENDING, actual upload/suggest eligibility, an own song appearing inside My Wave. Correct ID, revision, owner epoch, label and action flags from ONE immutable state. Resolve delay and prove callbacks eventually publish.
- Negative: A→B→A, `>=12` changes including My Wave↔album, pause/resume/buffering, duplicate/reordered callbacks, true next-track prefetch vs same-track request after playback-state, late response from A, source switch, different MediaSession/owner epoch, reused same ID with new metadata revision, multiple pending requests, app background/WebPanel reopen; no wrong APPROVED, enabled CTA or wrong audio.
- Read-only audio contract: signed existing approved current target remains substituted, no target falls back to original, nonapproved/unavailable original fallback; no UI failure can disable the audio grant, patch, Cipher/renderer routes or Android Passport.
- Execute targeted behavioral Java/JVM regressions (not only static grep), Python status contract checks, retained A1/Account/WebPanel tests, Android pinned-XAPK source compile-only and retained CI. **PASS CI != owner functional PASS**.
- Only if there is an actual reviewed, tested source correction, produce one **owner-signed** APK with versionCode `>24025546`, package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`; verify archive/provenance/Redroid, send **direct APK link**. One HONOR 50 only. Do not remove app, clear data/cache, logout, request new phone or Release.
- Owner acceptance: CELIKOM audible own-song audio still works; statuses and buttons correct in album and My Wave; no cross-song bleed after 12+ switches, A→B→A, pause/reopen; Passport remains unchanged. If any failure, FAIL: preserve owner-working `24025546`, investigate exact failed stage, no mass rollback or speculative build.

**Priority:** recover status-boundary proof without audio mutations; then specifically finish the My Wave own-song scenario. This is a finish-the-existing-70%-component task, not a new identity architecture project.


---

## 12. OWNER CORRECTION — STATUS IS AN INDEPENDENT READ-ONLY CONSUMER; AUDIO CODE OUT OF SCOPE

**15 December 2026 — authoritative owner constraint, overrides all contradictory implementation instructions above.** User explicitly rejected another attempt to fix status inside the very same shared audio code that was previously broken. Prior assistant proposed changing `ExitCallsiteWitness.bindPendingFileInfoRequestTrackId` to remove/replace a guard; **this proposal is withdrawn**. Do not edit that function, audio FileInfo proxy/transport, `NativeOwnerControlPlane` grants, `StageBAudioEvidence`, source bridge, renderer, Cipher, DTO patch, callback dispatch or other shared audio runtime to make UI statuses work. Treat APK 24025546 and the completed Passport P0 as frozen.

### Confirmed available, read-only surfaces (as of source at 7eb8aa29)

- `NativeCurrentSong` already exposes an immutable `State` with selected MediaSession snapshot, revision, owner epoch, publisher ID (when actually proven), version status, refresh flag, and action flags; it has observer registration. The title and artist reach the panel without audio intervention.
- `NativeCelikomWebPanel` already subscribes to `NativeCurrentSong`, republishes the latest state with ownerEpoch/stateSequence guards, and renders button/status flags; this is a consumer/UI area, not the audio provider.
- `NativeEarlySourceLifecycleBridge` has `currentPublisherTrackIdForUi()` and `setCurrentSongUiRefresh(Runnable)`, **but this candidate is conditional on a successful, conflict-free exact selected-source generation**. Its presence does NOT prove that My Wave has a usable Publisher ID; its availability and identity must be demonstrated first **without changing the bridge**.
- `NativeOwnerControlPlane.currentPublisherTrackIdForRevision` currently calls `ExitCallsiteWitness.customerPublisherTrackIdForRevision`; if status binding failed, it returns null. Merely using the current state cannot conjure the absent identity.

### Correct assignment before changing any code

1. Inventory all **already emitted** production events and read-only state/observer boundaries around `NativeCurrentSong`, `NativeCelikomWebPanel`, the existing owner event channel, and the original source bridge, including their provenance. Determine whether any event provides an **independent, exact, current song Publisher Track ID** tied safely to selected MediaSession/revision/owner epoch, without touching or intercepting the music/transport code.
2. If a valid existing read-only proof surface is found, design an **isolated status-only consumer** (new adapter/component if needed) subscribing to the proven event/snapshot. It may read data and call the existing CELIKOM presence endpoint in the existing authorized context, but must not modify playback data, FileInfo request/response, source selection, warm grant, DTO patch, or trigger new FileInfo requests. Status and buttons derive from one immutable verified song snapshot; unclear proof -> UNKNOWN with disabled actions.
3. If no such independently proven ID is already available, **explicitly report this architectural gap**. Do not make up a track ID, reuse a prior song, bypass identity safety, reintroduce a shared audio hook, silently weaken a guard or claim full status recovery. A safe read-only publication boundary would require a separately reviewed architectural change; the owner has not authorized modifying the audio pathway.
4. Unit-test the adapter/event flow entirely outside the audio code, including A→B→A, My Wave own songs and other songs, immediate switching, late responses, prefetch, owner epoch/session lifecycle, WebPanel reopen, pending/approved/none/unknown, and action availability. Compare the protected audio and Passport file hashes against the 24025546 source; **zero changes to these classes** is the enforced source gate.
5. Do not compile a new owner APK until there is an actual independent viable status solution and tests PASS; preserve signed version 24025546. No new branches, APK variants, merge or release. Real HONOR 50 validation still needed after any future legitimate fix.

**Critical distinction:** The failed `PublisherFileInfoRevisionJoin.MATCH` is a *diagnostic finding*. It is not an invitation to edit that shared code again. The previous section 11 suggestion to fix `bindPendingFileInfoRequestTrackId` in place was unsafe and is explicitly rescinded. This document now establishes the architecture boundary **before** source changes.


---

## 13. OWNER-IDENTIFIED ENTRY POINT — ATTACH STATUS TO OUR ALREADY WORKING CURRENT-SONG WINDOW

**15 December 2026: owner explicitly identified the desired boundary.** The existing CELIKOM window reliably displays the current Yandex Music song title and artist. Do **not** go searching for a new playback interceptor; do **not** touch the patched playback pipeline or its upstream FileInfo/renderer/metadata hooks. Subscribe to the already delivered **current-song UI event** and build status lookup/application on the consumer side.

### Verified exact implementation in live source

1. `NativeCurrentSong.observe(Metadata)` stores a selected current-song `Snapshot`; its `State` is published to observers. `Metadata.from(mediaId,mediaUri,...)` extracts `Snapshot.id` **only** when numeric or canonical `https://music.yandex.ru/track/<id>` / `/album/<id>/track/<id>`, and rejects conflicting mediaId and mediaUri. It provides title/artist/duration and monotonic revision/owner epoch/state sequence.
2. `NativeCelikomWebPanel.publishSongState()` already receives that state and sends `send("current-song",json(...))`: `hasTrack,id,title,artist,duration,revision,ownerEpoch,stateSequence,trackId,versionStatus,canSuggest,canUpload`.
3. The embedded JS `renderCurrentSong(data)` already accepts this event, discards stale stateSequence/revision/epoch, updates the actual song label, status text, and buttons. This is **exactly the existing window-entry point requested by owner**. A status-only observer/consumer must react to the same event/state; **do not create a second song source or intercept renderer/FileInfo**.
4. **Important distinction:** `id` is a validated MediaSession Yandex URL/number-derived track identity, while `trackId` is separately proven FileInfo Publisher Track ID; current tests explicitly cover cases in which they differ. Thus the current-song event is a proven **trigger/current-song snapshot** but automatic equivalence `id==trackId` is NOT proven by the code. No blind request to `tracks/version-status?service=yandex&track_id=<id>` until semantic equivalence for the real selected Yandex song is confirmed by existing evidence/contracts. Do not match status by title alone.

### Narrow execution, no audio source changes

- Use the existing `current-song` notification / `NativeCurrentSong.Observer` as the sole trigger and immutable song-snapshot key. A lightweight **consumer-only status controller** may be in the window/UI layer and use the existing owner API to request presence, with strict revision/epoch/sequence guards and cancellation on a new song. Do not refresh/reselect audio.
- First verify whether the canonical Yandex `Snapshot.id` already is the appropriate current-track ID for CELIKOM status API on actual A1 runtime. This is a bounded contract check, NOT open-ended code archaeology. If exact semantics are proven, invoke existing presence check once per new confirmed song and guard application against stale responses; if disproven, explain the missing current-song-to-Publisher-ID mapping at the UI boundary without introducing any music hook.
- UI labels and buttons are derived from the status result for exactly this visible `current-song` event (and the current CELIKOM session permissions). Incoming own CELIKOM song in My Wave is a mandatory test. Approved/pending/none/unknown and A→B→A, delayed responses, reopen, pause/resume are mandatory.
- **Zero diffs in audio/Passport code** from `24025546`; no speculative installation. This section takes priority over all previous proposals to patch `ExitCallsiteWitness` / FileInfo / StageB in place.
