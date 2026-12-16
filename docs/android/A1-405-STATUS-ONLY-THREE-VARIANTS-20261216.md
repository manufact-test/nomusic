> **CURRENT ENTRYPOINT — 17.12.2026:** do not follow the historical instructions below as current work orders. The authoritative handoff is [A1-405-NEXT-CHAT-HANDOFF-20261217.md](A1-405-NEXT-CHAT-HANDOFF-20261217.md); the consolidated task/regression history is [A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md). This variant map is historical decision context. Variant 3 remains unauthorized; use the 17 Dec handoff for current execution. Verify the live branch HEAD before acting.

---

> **P0 OVERRIDE 16.12.2026:** status-only work is paused. Owner reports no CELIKOM audio substitution on APK 24025559. First execute [A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md](A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md) and restore the frozen audio baseline 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 with scoped changes. Do not start variant 3 or continue status refinements until audible substitution is owner-confirmed.
>
> **Correction:** 24025557's 7 DTO_PATCH events were not an owner-confirmed audio PASS; do not describe that APK as a working replacement build.
>
# CELIKOM A1-405 — актуальное состояние карты решений

> **АКТУАЛЬНО ПОСЛЕ РЕГРЕССИИ APK 24025558:** сначала использовать recovery handoff [A1-405-RECOVERY-24025559-ROLLBACK-STATUS-ONLY-20261216.md](A1-405-RECOVERY-24025559-ROLLBACK-STATUS-ONLY-20261216.md). Статусный resolver возвращён к поведению 24025557; audio source не изменялся. Owner APK 24025559 ещё требует проверки на HONOR 50. Вариант 3 не начинать.

> **ИСТОРИЧЕСКОЕ СОСТОЯНИЕ ДО РЕГРЕССИИ:** текущая задача и обязательное ДЗ следующему чату — [A1-405-NEXT-CHAT-HANDOFF-24025557-OWNER-FAIL-20261216.md](A1-405-NEXT-CHAT-HANDOFF-24025557-OWNER-FAIL-20261216.md). Диагностика 24025557 уже получена: 4 APPROVED, 2 UNKNOWN/NOT_INDEXED; последняя проверка corr=106 — песня «Хлоп-Хлоп» по Yandex track ID 42498648. Вариант 2 продолжается. Вариант 3 не начинать. Музыку, подмену, FileInfo, Cipher, MediaSession, playback, Passport, Android Account, vendor XAPK, server/DB не трогать.

> **ИСТОРИЧЕСКИЕ HANDOFF:** [24025554](A1-405-NEXT-CHAT-HANDOFF-24025554-OWNER-DIAGNOSTIC-20261216.md) и [24025553](A1-405-NEXT-CHAT-HANDOFF-24025553-SONG-ID-STATUS-20261216.md) сохраняются как история; их инструкции ожидать старые диагностики больше не действуют.

# CELIKOM Android A1-405 — три сохранённых варианта восстановления статусов/кнопок

**Дата актуализации: 16.12.2026. Состояние: вариант 2 реализован и проверяется владельцем на HONOR 50 (APK `24025548`). Следующий чат НЕ начинает ничего менять, пока не придёт диагностика.**

Это **отдельная неизменяемая по смыслу карта решений**, созданная на основе зафиксированного после исследования плана в разделе 9 основного ДЗ [A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md](A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md). Она нужна, чтобы не потерять запасные варианты после текущей попытки. Полный текст/файл первоначального внешнего исследования отдельно не пересоздан; утверждённые в диалоге варианты сохранены здесь и в основном ДЗ.

## Что именно сломано, а что уже работает

- **Работают:** музыка, определение и отображение текущей песни, аудиоподмена **и в «Наших песнях», и в «Моей волне»**. Их не изменять, не проверять «на всякий случай» через FileInfo, Cipher, MediaSession, playback, original-XAPK.
- **Не работали на последней проверенной владельцем `24025547`:** статусы песен и зависимые от них кнопки Suggest/Upload **в обоих режимах**, а не только в «Моей волне».
- Новую APK `24025548` владелец получил **16.12.2026 и ушёл проверять**. Нет ещё результатов его реального тестирования и diagnostic TXT. Нельзя считать исправление доказанным.
- Статусы определяются **только** по подтверждённому каталожному ключу; отсутствие доказанного соответствия — `unknown`, никогда не придумывать `none`. Это отдельная status-only задача, музыка не является предметом текущего ДЗ.

## Попытка 1 — точный Publisher Track ID из уже имеющегося состояния

**Состояние: проверена и признана недостаточной, возвращаться без новых оснований не нужно.**

- В `NativeCelikomWebPanel` и `NativeWindowSongPresence` уже был готов путь `NativeCurrentSong.State.publisherTrackId` → `GET /api/v1/tracks/version-status?service=yandex&track_id=...`.
- Допуск к статусу только при совпадении `revision` и `ownerEpoch`. Статусные кнопки требуют тот же актуальный идентификатор.
- Предыдущая сохранённая диагностика для нескольких последовательных песен показывала `NO_EXACT_PUBLISHER_TRACK_ID` и `publisher_digest=NONE`. Значит у показанной песни в тот момент подтверждённого ID не было, статус не запрашивался; это не доказывает, что ID никогда не придёт на `24025548`.
- **Вывод:** этот путь уже реализован, но не закрывает проблему всех песен. Не писать дубликат, не подставлять MediaSession ID в Publisher ID, не лезть в аудиотракт ради получения этого ID. При новых доказательствах можно использовать его как первоочередной exact-ID путь.

## Попытка 2 — текущая: сопоставление по метаданным на статусном сервере

**Состояние: реализована в Android и на фактическом сервере FlokiNET; выдана APK `24025548`; РЕАЛЬНАЯ ПРОВЕРКА ПОЛЬЗОВАТЕЛЕМ В ПРОЦЕССЕ.**

- Источник только **уже отображаемой** песни: `title`, `artist`, `album`, `durationMs`. Не запускаем другой song detector и не меняем текущую песню.
- На сервере `api.celikom.com` (FlokiNET) узко добавлен защищённый GET `/api/v1/tracks/version-status-by-metadata`. Сервер берёт готовую таблицу `tracks`, требует точного совпадения title/artist/album, допуск ±1500 мс по duration и **ровно одного** кандидата. Возвращает `track_id` и `approved/pending/none` только после успешного поиска. Нет / несколько кандидатов → `unknown`, без `track_id`; нет самовольного присвоения ID.
- FlokiNET production имеет более свежий `TrackUploadStatusService.state()`, чем Android-ветка: дополнительно учитывает `track_requests` (pending suggestion → pending). В серверном деплое **вставлены только новый маршрут и метод**, оригинальный `state()` и music/audio/DB не перезаписывались.
- Проверены live FlokiNET HTTP 200 health, 401 для старого и нового статуса без токена, 401 для resolve без токена; 2308/2308 строк каталога имеют метаданные; 250/250 sample-строк однозначно возвращают собственный ID, а неиндексированная — `unknown` без ID. Это тест сервера, НЕ тест Android на HONOR 50.
- Android `NativeWindowSongPresence` использует этот путь только когда exact Publisher ID отсутствует. Callback привязан к активным `revision`, `ownerEpoch` и generation; результаты старых A→B→A и смены аккаунта отбрасываются. Кнопки используют только текущий связанный ключ; `unknown/checking` не должны включать CTA.
- Точная версия `24025548`: package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING` поверх `24025547`, подпись owner SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. [GitHub Actions build SUCCESS #49651328248](https://github.com/manufact-test/nomusic/actions/runs/49651328248), artifact ID `16932728196`, APK SHA256 `51bd03bd898dc4d32ca70b1f7e61aca421c3174ce66a703d86958277b86c7d16`. **Redroid НЕ проверен**: эмулятор сам падал до запуска APK; owner-result ожидается.
- **Сначала дорабатывать вариант 2, если диагностика покажет конкретный исправимый дефект именно статусного пути:** отсутствующее/неподходящее поле album/duration, код HTTP/авторизация, статус `unknown` при реально имеющемся каталожном ID, неверная блокировка CTA, перезапись обновлённого статуса, задержанные callbacks, неверная семантика pending. Править только строго подтверждённый виновный участок + regression, без музыки и Passport.
- Слабость: нет в `tracks` → `unknown`; однозначная строка каталога не означает гарантированно то же самое издание на стороне провайдера; метаданные должны действительно совпадать. Не обещать 100% покрытие всех песен без диагностики.

## Попытка 3 — резерв: отдельный подтверждённый status-alias индекс

**Состояние: НЕ начиналась; сохранить, если корректировка варианта 2 не решит задачу.**

- Только при доказанной недостаточности прямого сопоставления по `tracks` строится отдельная **статусная** таблица/индекс для `normalized_title + normalized_artist + duration + album/edition?` → **подтверждённый** `service_track_id`.
- Заполнять из уже проверенных каталогом/Upload/Suggest/модерацией данных; не угадывать ID по похожему названию. Для 0/нескольких матчей — `unknown`, кнопки закрыты. Для проверки статуса использовать существующий status API.
- Это резервный план, **не разрешение на немедленный деплой, изменение схемы БД или работу с музыкой**. Требуется отдельное обоснование из новой диагностики и отдельное узкое разрешение на изменение схемы/сервисных записей, если понадобится.
- Дополнительные альтернативы вне трёх путей можно обсуждать только если эти доказанно не подходят; никакой скрытой четвёртой попытки через аудиотракт.

## Действия следующего чата после owner-diagnostic TXT

1. **До получения файла:** прочитать основное ДЗ, эту карту и самостоятельное сообщение передачи; ждать. Не писать код, не запускать сборки/деплои.
2. **После получения TXT:** сначала установить точный факт версии `24025548` и наблюдаемое поведение **обоих режимов**, статус и обеих кнопок. Извлечь только существующие status/current-song UI trace и HTTP status/response, сопоставить с report владельца. Избегать исследования audio code.
3. **Если всё работает:** явно подтвердить, что это owner PASS, зафиксировать results в docs; ничего не переделывать и не выпускать новые APK без надобности.
4. **Если частично работает:** доказать, что ломается именно: metadata input, matching/index, серверный status, клиентская инвалидация/stale callback, CTA gating или `can_suggest`/`can_upload`. Внести минимальную status-only правку в текущую ветку и тесты. **Не делать несколько параллельных APK**.
5. **Если вариант 2 объективно исчерпан:** обсудить/задействовать вариант 3 из этого файла, не теряя ограничений. Никаких изменений music/audio, Passport, permissions, vendor XAPK, signing identity, account sync.
6. Любая будущая owner APK — та же единственная ветка, package и owner signer, `UPDATE_EXISTING`, `versionCode >24025548` **при условии подтверждения установки 24025548** (иначе всё равно новая версия строго выше реально установленной); прямая ссылка на проверенный файл, не ZIP, одна сборка после доказанного исправления. Пользователь сам устанавливает и подтверждает.

**Запреты абсолютны:** не менять оригинальное воспроизведение, подмену, аудиофайлы, FileInfo, Cipher, MediaSession, Audio pipeline, source/owner hooks, Passport, Android Account, Audio grants, подписку/платежи, релизную публикацию. Main — только отдельные разрешённые защищённые server-операции, никакого merge или переноса Android-ветки. Не подменять отсутствие ID на статус `none`.


## Актуализация 16.12.2026 после комплексной status-only работы

Вариант 2 продолжен в ЕДИНСТВЕННОЙ рабочей ветке. Исправлены: смешивание signed-grant и catalogue approved, неприменение metadata при нечисловом displayed ID, двойной запрос observe+refresh, ложный none при grant, pending track_requests в exact GET, trace Context, neutral unknown, проверка current Publisher/action key. HTTP→реальный Java Presence/CTA→embedded JS теперь покрыт изолированным fixture; ни один production сервис не вызывается fixture. Test-only [49751667869](https://github.com/manufact-test/nomusic/actions/runs/49751667869) PASS, Java source compile [49751132806](https://github.com/manufact-test/nomusic/actions/runs/49751132806) PASS на предшествующей ревизии; финальный compile после текста unknown ещё выполняется. Следующая версия APK подготовлена `24025551`, **не считать выпущенной**, пока не запущена единственная подписанная build-and-deliver после gates.

Перепроверка Floki production через re-run старого main acceptance [49651014749](https://github.com/manufact-test/nomusic/actions/runs/49651014749) attempt 2 была отклонена по `FLOKI_STALE_REQUEST_REFUSED` (защита от устаревшего SHA), без выполнения запроса и без изменений сервера; результаты оригинального PASS attempt 1 и deployment script сохранены. Никаких обходов gateway, правок main, Floki, БД или Passport. **Вариант №3 по-прежнему НЕ НАЧИНАТЬ; только с отдельным согласием, если после owner-проверки исправленный вариант 2 объективно недостаточен.** Подробности: основное ДЗ, раздел 22.


## A1-405 owner APK 24025551 — verified single build after integrated status-only repair (16.12.2026)

- Единственная owner APK после комплексной status-only работы успешно собрана: [GitHub Actions 49752290552](https://github.com/manufact-test/nomusic/actions/runs/49752290552), **SUCCESS** по build-and-deliver, без других APK-кандидатов. Финальный source SHA `42dc7dc11f640e36af90a9fa16565dec062c3e7b`, ветка `experiment/android-a1-405-combined-owner-honor50-20261214`, artifact `celikom-a1-405-honor50-apk` ID `16977113046`.
- Архив извлечён, в нём **ровно одна APK**; отдельный файл `CELIKOM-A1-405-HONOR50-24025551.apk`, размер `72015852` байт, SHA256 `892b107d40b0c6b15e0ca57920054698b3af3f28eae769fd3d4a3d79fe4c54ba`. Самостоятельно из APK Signing Block и AndroidManifest проверены `versionCode=24025551`, package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. `UPDATE_EXISTING` поверх 24025550, без удаления данных.
- Перед сборкой [test-only 49751667869](https://github.com/manufact-test/nomusic/actions/runs/49751667869) **PASS** с изолированной HTTP→Java Presence/CTA→embedded JS матрицей; [Android source-only compile 49751440651](https://github.com/manufact-test/nomusic/actions/runs/49751440651) **PASS** для финального Java-кода, последующие коммиты до сборки — тестовые ожидания, versionCode, документы и build marker. В owner build интеграционная проверка повторно прошла перед упаковкой, signer/package/version/hash gates PASS.
- **Owner runtime НЕ ПРОВЕРЕН**: HONOR 50 должен подтвердить статусы approved/pending/none/unknown, реальные CTA и actual Suggest/Upload (при подходящей duration) для «Наши песни» и «Моя волна», 12–16 переключений и A→B→A, сохранность работающей музыки. Redroid до сих пор **NOT_TESTED_INFRA_FAILURE**, CI не подменяет owner PASS. Это **не product release**.
- Protected diff от `75cc8dbe...` содержит только status-only `NativeWindowSongPresence.java`/`NativeCelikomWebPanel.java`, JVM/JS/Python tests, test-only/owner-build workflow и эти docs. Ни audio/FileInfo/Cipher/MediaSession/playback/Passport/vendor/сервер/БД не менялись. Вариант 3 **не начинался**. Production read-only re-run 49651014749 attempt 2 был отклонён старым SHA fence `FLOKI_STALE_REQUEST_REFUSED`, без серверных операций; исторический original PASS 49651014749 attempt 1 и deploy 49650784524 сохранены.
- **Ссылка на APK в конкретном чате**: `sandbox:/mnt/data/CELIKOM-A1-405-HONOR50-24025551.apk` (в другом container/session этот sandbox путь НЕ предполагать существующим). Для повторной передачи скачивать artifact 16977113046, извлекать одну APK, сверять SHA256/package/version/signer; нельзя давать ZIP вместо прямого APK.


## Актуализация варианта 2 после диагностики 24025551 (16.12.2026)

Продолжается только вариант 2. Диагностика 1797409978308 показала 4 APPROVED / 5 UNKNOWN из 9 metadata запросов. Причина конкретных UNKNOWN в этом файле не сохранена: прежний trace записывал общий STATUS_ONLY, а не JSON reason.

Внесено клиентское status-only улучшение без server/DB changes: raw exact lookup → при unknown/not_indexed повтор по канонически эквивалентным NFC/NFD и whitespace metadata. Сервер по-прежнему проверяет все четыре поля и единственность записи. Несовпадающие IDs/status из разных форм дают UNKNOWN/ambiguous. Никакого fuzzy/title-only сопоставления. Теперь diagnostics сохраняет not_indexed/ambiguous и итоговое применение. Test-only [49765163096](https://github.com/manufact-test/nomusic/actions/runs/49765163096) SUCCESS, 20 HTTP→Java→JS payloads. Android source compile [49765061659](https://github.com/manufact-test/nomusic/actions/runs/49765061659) SUCCESS. Следующая единственная owner APK 24025553 разрешена после PASS test-only 49765163096 и source compile 49765061659. Вариант 3 не начинать.


## Важное дополнение варианта 2 — pending metadata request (16.12.2026)

До выдачи обнаружено: metadata GET не нормализовал комбинацию status=none + request_status=pending + state=requested, хотя exact-ID GET это делал. Это могло ложно разрешить Suggest/Upload. Исправлено общим exactCatalogueStatus() в NativeCelikomWebPanel; добавлен production-shaped HTTP fixture и Java/JS regression. Матрица теперь 21 payload. Owner-кандидат 24025552 superseded, не выдавать/не устанавливать; следующий кандидат 24025553 только после свежих тестов и source compile. Вариант 3 по-прежнему не начинать.


## Финальный status-only gate перед APK 24025553 (16.12.2026)

Исправлен pending metadata request: status=none + request_status=pending + state=requested нормализуется в pending тем же exactCatalogueStatus(), что и exact-ID GET. Test-only [49767007211](https://github.com/manufact-test/nomusic/actions/runs/49767007211) SUCCESS, 21 payloads. Android source compile [49766615368](https://github.com/manufact-test/nomusic/actions/runs/49766615368) SUCCESS. Build candidate 24025552 ([49766016399](https://github.com/manufact-test/nomusic/actions/runs/49766016399)) был собран до этой правки, superseded, не использовать. Единственная выдаваемая следующая APK — 24025553. Вариант 3 не начинать.


## Owner APK 24025553 — package verified, runtime pending (16.12.2026)

Build [49767499609](https://github.com/manufact-test/nomusic/actions/runs/49767499609) SUCCESS; artifact 16984856042; exactly one APK. versionCode 24025553, package pro.celikom.yandex.nativeclonelab, UPDATE_EXISTING over 24025551, SHA256 26e8d2669d48f23fe9c0000cdaa1b184ee2013611bde112fcdb4bdc7e6c6361c, owner signer 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf. Test-only 49767007211 PASS (21 payloads); source compile 49766703318 PASS. Runtime owner acceptance on HONOR 50 still pending. 24025552 superseded, do not install. Variant 3 not started.


## Актуальное состояние после owner FAIL APK 24025553 (16.12.2026)

APK 24025553 собрана успешно (build 49767499609, artifact 16984856042, SHA256 26e8d2669d48f23fe9c0000cdaa1b184ee2013611bde112fcdb4bdc7e6c6361c), но owner runtime status acceptance = FAIL: заметного улучшения нет. Две проблемные песни на скриншотах: «Ты знаешь, мама — FEARSTbeats» (My Wave) и «Хлоп-Хлоп — Птаха, GUF» (альбом CELIKOM). «Как в 2010» иногда UNKNOWN при первом входе и определяется после повторного входа.

TXT 1797415978547: 11 metadata responses, 5 APPROVED, 6 UNKNOWN/NOT_INDEXED; все запросы получили JSON и применили callback. В нескольких ревизиях нет Publisher ID, но текущая MediaSession snapshot identity существует. Это не сетевой/UI-only сбой.

**Владелец разрешил** читать существующий song.id из выбранной активной MediaSession для status/UI identity и stale fencing. Однако audit сохраняет важное различие: MediaSession ID не доказан как tracks.service_track_id. Поэтому один read-only production contract check обязателен до прямого exact-ID lookup. Не подставлять song.id в Publisher ID или Suggest/Upload без доказанного контракта; action использует только verified catalogue ID.

Вариант 2 продолжается; не повторять широкий аудит, не пересобирать APK до полного integration gate. Вариант 3 (status-alias index) остаётся резервом, не начинать. Полный порядок — в [новом handoff](A1-405-NEXT-CHAT-HANDOFF-24025553-SONG-ID-STATUS-20261216.md). Никаких audio/FileInfo/Cipher/MediaSession producer/Passport/server/DB изменений.


## Production ID contract gate after owner FAIL 24025553 (16.12.2026)

Read-only FlokiNET evidence confirms exact /tracks/version-status is keyed by tracks.service_track_id; metadata lookup returns that verified ID only for one exact title/artist/album + duration candidate. Missing/ambiguous candidates have no ID. Passing an arbitrary MediaSession song.id to exact status is unsafe: state() may return none/can_suggest=true/can_upload=true even when no catalogue row exists. The existing Android status layer already keeps song.id as UI identity and uses only verified catalogue IDs for status/actions.

Owner diagnostic's six NOT_INDEXED results therefore cannot be safely converted to approved/pending/none within the current production contract. Resolving them requires an authorized MediaSession-ID → service_track_id mapping (variant 3 or a separate server contract change). Neither is authorized now. Variant 2 stops at this concrete blocker; do not make a cosmetic client change, build an APK, or start variant 3. Historical read-only acceptance: 49651014749 attempt 1 PASS; attempt 2 FLOKI_STALE_REQUEST_REFUSED, do not bypass.


## 17. Единые тексты статусов для Android / расширения (16.12.2026)

Не придумывать новые пользовательские названия статусов. Android использует уже существующие тексты расширения:

- APPROVED → «Версия песни CELIKOM доступна для подмены».
- PENDING → «Версия песни CELIKOM на проверке».
- Подтверждённый NONE → «Версия песни CELIKOM ещё не загружена».
- Проверка в процессе → «Проверяем наличие версии CELIKOM…».
- UNKNOWN / NOT_INDEXED / identity unresolved / ambiguous → «Не удалось проверить версию песни CELIKOM».

Важно: NOT_INDEXED остаётся внутренним UNKNOWN без verified catalogue ID; его нельзя превращать в NONE, открывать Suggest/Upload или заявлять, что отсутствие версии доказано. Для UI используется существующая нейтральная строка ошибки расширения. Только подтверждённый NONE сохраняет семантику «ещё не загружена» и соответствующие CTA. Никаких новых строк вроде «Песня не найдена в каталоге CELIKOM» или «Статус песни CELIKOM пока не определён».

## 16. APK 24025554 — status-only correction, owner diagnostics pending (16.12.2026)

После owner FAIL 24025553 удалён экспериментальный direct lookup, который передавал numeric MediaSession song.id в exact endpoint. Production contract (см. technical audit §15) подтверждает, что exact endpoint ожидает tracks.service_track_id. В 24025554 song.id остаётся только UI current-song identity/stale fence; при отсутствии Publisher ID используется существующий metadata resolver, который должен вернуть отдельный verified service_track_id для уникальной точной записи.

Добавлен numeric-ID regression: MediaSession ID 12345 запускает metadata resolution; отдельный server catalogue ID 9109 может быть применён как APPROVED; NOT_INDEXED остаётся UNKNOWN без action ID. Test-only 49808424547 PASS (HTTP→Java→Presence/CTA→embedded JS: 17 states, 28 GETs; status trace tests PASS). Android source compile 49808249439 PASS. Owner build 49808608700 SUCCESS, artifact 17005881812, APK SHA256 8a3929dcc418c4cee2f1ce3b475e3e8832e7a9de1f4995f107a514a9efd25998, versionCode 24025554, прежний owner signer. HONOR 50 runtime ещё не подтверждён; ждём диагностику 24025554. Redroid не прошёл старт guest-инфраструктуры до установки.

Эта APK не создаёт mapping Yandex MediaSession ID → service_track_id и не решает серверный NOT_INDEXED, если точного каталожного совпадения нет. Не выдавать сборку/CI за owner PASS. Если диагностика покажет NOT_INDEXED, не делать NONE, не открывать CTA и не начинать вариант 3 без отдельного разрешения. Полный handoff — в новом документе, ссылка выше.


## 18. Owner FAIL APK 24025557 — текущая точка и следующий шаг (16.12.2026)

APK 24025557 собрана успешно, но владелец проверил её на HONOR 50 и подтвердил, что основная проблема осталась. Изменения 24025555–24025557 в основном меняли отображение UNKNOWN/NOT_INDEXED и повторно использовали существующие тексты; механизм поиска и сопоставления каталога они не исправили. Не продолжать текстовые косметические правки.

Диагностика CELIKOM-A1-Diagnostics-1797433281114.txt содержит V24025557 и шесть status-only metadata queries:
- corr=60 → UNKNOWN / NOT_INDEXED;
- corr=83, 88, 94, 101 → APPROVED с WINDOW_MATCHED_ID=VERIFIED;
- corr=106 → UNKNOWN / NOT_INDEXED. Владелец идентифицировал последнюю проверку как «Хлоп-Хлоп» — GUF, Птаха, Yandex album 62048 / track 42498648: https://music.yandex.ru/album/62048/track/42498648.

HTTP, JSON response, callback delivery и WINDOW_STATUS_APPLY проходят. Для corr=60 и corr=106 сервер возвращает именно NOT_INDEXED; это не сетевой сбой и не потерянное UI-обновление. Диагностика содержит digest вместо сырых title/artist/album/track ID, поэтому нельзя самостоятельно сопоставлять digest с песней. Сопоставление corr=106 с указанным треком подтверждено владельцем.

Текущая цепочка Android передаёт в metadata resolver title, artist, album и durationMs уже отображаемого Snapshot. Resolver пробует исходные поля и ограниченные NFC/NFD/whitespace варианты. Серверный resolveMetadata требует точное совпадение title + artist + album и duration в пределах ±1500 мс; ноль совпадений даёт NOT_INDEXED без ID. Для «Хлоп-Хлоп» следующий чат обязан найти существующую запись в библиотеке по Yandex track ID 42498648 и установить точное поле расхождения. Скриншот у владельца не запрашивать.

Проверить также corr=60 и другие песни вне библиотеки: не обобщать один дефект на весь набор. Песня в tracks без активной версии может получить подтверждённый NONE; песня без уникальной строки каталога остаётся UNKNOWN/NOT_INDEXED без ID. Не превращать NOT_INDEXED в NONE и не открывать CTA.

Build run 49819185403 SUCCESS (artifact 17011960300); test-only 49819185396 SUCCESS; Android source compile 49819185414 SUCCESS. Эти результаты не отменяют owner FAIL. Следующий шаг — исправить доказанную причину только в status-only варианте №2, затем полный test gate и одна финальная APK. Никаких промежуточных APK, server/DB writes/deploy, варианта №3 или изменений защищённых слоёв.

Полное актуальное ДЗ: [A1-405-NEXT-CHAT-HANDOFF-24025557-OWNER-FAIL-20261216.md](A1-405-NEXT-CHAT-HANDOFF-24025557-OWNER-FAIL-20261216.md).
