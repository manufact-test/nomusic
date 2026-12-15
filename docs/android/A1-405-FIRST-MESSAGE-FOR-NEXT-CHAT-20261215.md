# CELIKOM Android A1-405 — ЕДИНСТВЕННОЕ АКТУАЛЬНОЕ ДЗ / ПЕРЕДАЧА СЛЕДУЮЩЕМУ ЧАТУ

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