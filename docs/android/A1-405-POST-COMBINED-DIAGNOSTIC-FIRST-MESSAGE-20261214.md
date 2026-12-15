> **Историческая передача; не использовать как текущее ДЗ (15.12.2026).** Единственный актуальный документ: [A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md](A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md). Новая проверочная APK `24025543` уже успешно собрана (Actions #49589453723), но HONOR 50 music/audio пока NOT ACCEPTED; новый TXT придёт в следующий чат. Account/Passport P0 завершён, не повторять.

# CELIKOM Android A1-405 — первое сообщение следующему чату
## Продолжение после combined APK и новой диагностики от 14.12.2026

Продолжаем существующую задачу CELIKOM Android A1-405. Это не новый проект и не повторное расследование с нуля. Нужно закончить проблему определения точного Publisher Track ID и нижнего статуса текущей песни, затем собрать **одну обновлённую combined APK для проверки владельцем на HONOR 50**.

Главная задача сейчас — понять, почему текущая песня в MediaSession уже определяется, но точный Publisher Track ID не всегда привязывается к соответствующей ревизии. Не переписывай интерфейс и не трогай аудиодвижок.

## 1. Рабочая точка: ветка уже объединена

Репозиторий: https://github.com/manufact-test/nomusic

Работай в существующей integration branch:

`experiment/android-a1-405-combined-owner-honor50-20261214`

На момент этой передачи live HEAD до документационного обновления:
`3a3dd4cee9c1d7592e704889010df5c29f12001f`

Это контрольная точка, не замена проверке live HEAD. Перед первым изменением получи актуальный HEAD и проверь, что не появилось чужих изменений.

Интеграция уже выполнена. Не создавай ветку заново и не повторяй merge:

- merge commit: `096c6433c71df5f31451987edc3c1c22cf27457`;
- current-song parent: `b66c11c7b72a16bb3f04498c69e015d238121cc8`;
- Account / Passport parent: `3b191e646089c6a532b149b1ed30c79b60e8f921`;
- source commit уже собранной combined APK: `5fd754dfa1b7d975c51518083176fca16663d122`.

Ветка содержит обе работы: song-status и Android Account / Passport. Account / Passport не расследуй и не переписывай в этой задаче — сохрани уже интегрированный код. Не меняй исходные ветки.

## 2. Уже выпущенная combined APK — контрольная точка

Последняя собранная единая APK:

- файл: `CELIKOM-A1-405-HONOR50-20261214.apk`;
- GitHub Actions run #36: https://github.com/manufact-test/nomusic/actions/runs/49315346933;
- artifact: `celikom-a1-405-honor50-apk`;
- artifact ID: `16767271801`;
- SHA-256: `003b939b0e9589426b838a32368810b675c9a9d8ee1ca9aa7e62ebc6d6120320`;
- размер: 71,983,084 bytes;
- package: `pro.celikom.yandex.nativeclonelab`;
- versionCode: `24025542`;
- owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`;
- install mode: UPDATE_EXISTING, fresh install запрещён.

Redroid Android 13 boot/install/foreground launch прошли. Это не HONOR 50 acceptance. Владелец прислал новую диагностику и скриншот после проверки на телефоне; однако сам TXT не содержит однозначной provenance-записи с commit/versionCode установленного APK. Не утверждай, что файл технически доказывает конкретный build commit.

После исправления собери **одну** новую combined APK на этой же ветке, сохранив Account / Passport изменения. Не создавай вторую диагностическую или отдельную приватную версию. Не создавай GitHub Release/Draft и не публикуй продукт. Используй существующий owner Actions artifact workflow.

## 3. Сначала прочитай документацию

В этой ветке:

1. `docs/android/NEXT-CHAT.md`;
2. `docs/android/A1-405-POST-COMBINED-DIAGNOSTIC-FIRST-MESSAGE-20261214.md` — это текущая инструкция;
3. `docs/android/A1-405-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md`;
4. `docs/android/A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md`;
5. `docs/android/A1-405-CURRENT-SONG-STATUS-LATENCY-SPEC-20261214.md`;
6. `docs/android/A1-405-COMBINED-APK-INTEGRATION-PLAN-20261214.md`;
7. `docs/android/A1-405-POST-COMBINED-HONOR50-RETEST-PLAN-RU-20261214.txt`;
8. `docs/android/A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt`.

Старый `A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md` и прежние инструкции о будущем merge — исторические. Интеграция уже завершена.

## 4. Что уже сделано и что нельзя сломать

Runtime commit с текущей song-status логикой:
`dc18f1abe78b271b1f92d14fe7b6b73da4435abd`.

В нём уже есть:

- нейтральная подпись «Определяем песню для проверки версии CELIKOM…», если точного Publisher Track ID пока нет;
- реальные API errors по-прежнему имеют отдельные подписи;
- `canSuggest()` и `canUpload()` остаются fail-closed;
- bounded semantic dedup диагностических событий;
- прежний лимит DiagnosticSessionBuffer — 256 KiB;
- синтетический тест 12 ревизий с callback storms.

Ранее пройдены:
- test-only run #49286728760 — PASS;
- x64 compile #49286270328 — PASS;
- clone-alone ARM13 #49286270292 — PASS.

Combined build run #36 прошёл SUCCESS и включил обе ветки. Эти проверки не доказывают, что реальная задержка Publisher Track ID устранена на HONOR 50.

## 5. Новая диагностика владельца: точные факты

Приложения:

- `CELIKOM-A1-Diagnostics-1797261450254(1).txt`;
- `CELIKOM-A1-Diagnostics-1797261450254 (2).txt`;
- `photo_2026-12-14_18-22-44.jpg`.

Оба TXT — побайтовые копии одного файла, не два отдельных лога.

Размер: 428,692 bytes.  
Строк: 3,314.  
SHA-256: `7a246d9f3c06a37c166001eef9dcacf6b6ee555f46c3b08a44940619ffa5b306`.

Сырой TXT не коммитить в публичный репозиторий. Хеш и аналитические результаты уже записываются в документацию.

### 5.1. Что видно на скриншоте

- В панели открыт режим «Моя волна».
- CELIKOM показывает рабочее состояние.
- Нижний статус: «Определяем песню для проверки версии CELIKOM…».
- Кнопки визуально выглядят заблокированными.
- На скриншоте нет однозначной метки альбома и нет названия текущего трека.

Это подтверждает отображение нейтрального ожидания в данном кадре. По одному скриншоту нельзя подтвердить внутренние boolean-состояния CTA или связать кадр с конкретной ревизией лога.

### 5.2. Song-status trace

В файле:

- CUSTOMER_CURRENT_SONG: 271 — 260 EXACT_TRACK_ID, 10 UNKNOWN, 1 OBSERVER_READY. Это MediaSession/current-song identity, а не доказательство наличия Publisher Track ID.
- CUSTOMER_VERSION_STATUS: 6 итогов — 5 NONE, 1 APPROVED.
- FILEINFO_CAPTURE: 13 CAPTURED; все с `prefetch_proven=0` / PREFETCH_UNPROVEN.
- FILEINFO_BIND: 13 BOUND / CLAIM_CURRENT.
- FILEINFO_BIND: ещё 40 NO_MATCH / NO_UNIQUE_CANDIDATE.
- PRESENCE_DECISION: 31 SKIPPED / NO_EXACT_PUBLISHER_TRACK_ID и 5 SKIPPED / NO_CURRENT_SNAPSHOT.
- PRESENCE_REQUEST: 18 STARTED.
- HTTP: все 18 запросов завершились HTTP COMPLETED; длительность 69–156 ms, медиана 94 ms.
- NETWORK_WORKER wait: 0–2 ms.
- AUTH: READY, 0–1 ms.
- MAIN_CALLBACK delivery: 0–19 ms.
- PRESENCE_CALLBACK: 6 APPLIED, 12 STALE_DROP; все stale drops имеют `REQUEST_SEQUENCE_CHANGED`.
- WEB_UI_DISPATCH: 0–8 ms.
- WEB_EVAL_CALLBACK: 1–16 ms.

Следовательно, сеть, auth и WebView не выглядят главным источником задержки в этих сохранённых событиях. Основной повторяющийся блокер — отсутствие точного Publisher Track ID для конкретной ревизии. 12 stale drops нельзя автоматически считать дефектом: защита от применения ответа старой песни должна сохраниться. Но необходимо проверить, не создаются ли лишние повторные запросы и не остаётся ли последняя ревизия без нового запроса.

### 5.3. Последняя сохранённая последовательность

В конце song-status trace:

- revision 49 имела Publisher digest;
- проверка для revision 49 завершилась APPLIED;
- для неё зафиксированы cache hits;
- затем появилась revision 50;
- на revision 50 Publisher digest = NONE;
- FILEINFO_BIND дал NO_MATCH / NO_UNIQUE_CANDIDATE;
- PRESENCE_DECISION пропустил проверку: NO_EXACT_PUBLISHER_TRACK_ID;
- WebPanel передал payload, JavaScript evaluation завершилась примерно за 2–3 ms.

Это хорошо согласуется с нейтральной надписью на скриншоте: для последней видимой ревизии нечего проверять, пока нет точного Publisher ID. Но файл не содержит названий песен и не позволяет доказать, что revision 49 и 50 — один и тот же трек либо конкретный переход альбом → My Wave.

### 5.4. Альбом и My Wave: важное ограничение

В TXT нет надёжного маркера, который разделяет события альбома и «Моей волны». Скриншот показывает только «Мою волну». Поэтому сравнение двух сценариев по этому вложению невозможно.

Отдельные source probes показывают:

- TARGET_TRACK_REF_REUSE = UNDER_TWO_SUCCESSFUL_EPOCHS;
- TARGET_SOURCE_REF_REUSE = UNDER_TWO_SUCCESSFUL_EPOCHS;
- TARGET_ALBUM_REF_REUSE = UNDER_TWO_SUCCESSFUL_EPOCHS;
- CURRENT_CREATOR_SOURCE_JOIN = NOT_ATTEMPTED;
- A1_SOURCE_BATCH TARGET_2010 = NO_EXACT_TARGET_ID;
- SOURCE_FIRST = NOT_CONNECTED;
- SEEK = NOT_VERIFIED.

Это не доказывает, что album reference можно безопасно использовать как идентификатор текущего трека. Не подменяй Track ID album ID, не используй название/исполнителя/порядок событий как эвристику.

AUDIO_STAGE_B_STATUS / CELIKOM_REPLACEMENT = NOT_CONNECTED и AUDIO_OWNER_PCM_TRIAL = IDLE относятся к отдельному audio replacement/PCM контуру, а не к нижнему UI-статусу версии. Не меняй этот контур.

### 5.5. Качество выгрузки

Файл не является полной сессией:

- total input: 937,567 bytes;
- session cap: 262,144 bytes;
- prefix retained: 32,754 bytes;
- tail retained: 229,339 bytes;
- dropped: 675,474 bytes / 3,305 events;
- total events: 4,872;
- truncated events: 0;
- local log: KEEP_LAST_32KB, last rotation 32,830 bytes;
- Passport file snapshot: retained 47,796 bytes, unread 0;
- diagnostic export quality counters: COUNTERS_NOT_OBSERVED.

Не увеличивай буфер автоматически. Сначала выясни, какие шумные диагностические семейства заполняют его, и добейся сохранения целевых song-status transitions без потерь. Не добавляй I/O в audio hot path.

## 6. Что известно об источнике Publisher Track ID

Ключевые места:

- `ExitCallsiteWitness.java`: IssuerTrackProxyLink и флаг originalFileInfoApi около 4421–4429;
- создание link около 4572;
- вызов hook около 4601;
- `rememberFileInfoRequestTrackId()` около 5160;
- `bindPendingFileInfoRequestTrackId()` около 5226 и далее;
- `NativeCurrentSong.java`: `claimForCurrentMetadata()`, `claimForNextMetadata()`;
- `ExitCallsiteWitness.refreshCustomerSongStatus()`;
- `NativeCelikomWebPanel.java`: songObserver / publishSongState / send.

Подтверждённое по коду:

1. `originalFileInfoApi` становится true потому, что интерфейс имеет точное имя `com.yandex.music.shared.player.content.remote.fileinfo.FileInfoApi`. Это подтверждает тип API, но не доказывает, что конкретный вызов является prefetch следующей песни.
2. `rememberFileInfoRequestTrackId()` всегда сохраняет `prefetchProven=false`.
3. `claimForNextMetadata()` требует явное `prefetchProven=true`, известный previous Publisher ID и дополнительные sequence/revision guards.
4. `claimForCurrentMetadata()` требует точного совпадения MediaSession, metadata sequence, revision и metadata callback sequence либо того же уже известного Publisher ID.
5. Если доказательств нет, request остаётся unbound. Это намеренный fail-closed механизм.

Предыдущее Deep Research нашло Ynison queue/currentPlayableIndex, но не доказало связь с точным Track ID/FileInfo API, Timeline ID, album/edition DTO и playback generation. Не считать сам факт наличия queue/currentPlayableIndex достаточным доказательством prefetch.

## 7. Пошаговое задание

### Шаг 0. Зафиксировать состояние

- Получить live HEAD integration branch.
- Проверить, что branch содержит merge commit и оба набора runtime changes.
- Проверить, что build source commit 5fd754d является предком текущей ветки.
- Не делать merge повторно.
- Сохранить единственную combined APK и A1-404 artifacts.
- Не менять package, signer и version guard.

### Шаг 1. Разобрать новую диагностику по ревизиям

Не повторять старые подсчёты вслепую. Воспроизвести таблицу:
- revision;
- MediaSession digest;
- metadata sequence;
- callback sequence;
- metadata callback sequence;
- Publisher digest;
- FILEINFO_CAPTURE / BIND outcome;
- PRESENCE_DECISION;
- request sequence;
- HTTP result;
- APPLIED / STALE_DROP;
- WEB payload/eval.

Особенно изучить revision 49 → 50 и повторные запросы на одной revision (например 35, 37, 38 и 49). Выяснить, почему sequence меняется и какие из запросов относятся к одной и той же актуальной песне. Не считать разные ревизии одной песней без доказательства.

### Шаг 2. Найти реальный callsite FileInfo

- Проследить не только интерфейс FileInfoApi, но и фактического caller/метод, который вызывает его для текущей или следующей песни.
- Изучить связанные queue/currentPlayableIndex, currentPlayable item, timeline/metadata callback и generation только если можно построить точную связь.
- Нужен callsite-level факт, что запрос относится к next-song prefetch.
- Если доказательства нет — оставить `prefetchProven=false`. Не включать true глобально и не обходить claimForNextMetadata().
- Не связывать Publisher ID с MediaSession ID только потому, что они похожи или совпали в одном наблюдении.

### Шаг 3. Разобрать stale callbacks и повторные запросы

- Проверить, почему на некоторых ревизиях создаётся больше одного presence request.
- Установить, почему 12 из 18 ответов получили REQUEST_SEQUENCE_CHANGED.
- Убедиться, что после stale drop последняя текущая ревизия либо имеет собственный новый request, либо остаётся в корректном нейтральном ожидании из-за отсутствующего ID.
- Не удалять stale guard и не применять старый ответ к новой песне.
- Сохранить dedupe/cache semantics, если нет доказательства их ошибки.

### Шаг 4. Разобрать альбом отдельно от My Wave

- Не делать вывод о сравнении режимов из одного неразмеченного файла.
- Найти в существующем потоке только те признаки, которые точно различают album track и My Wave, не добавляя второй источник текущей песни.
- Проверить, можно ли связать exact album/track reference с текущим MediaSession snapshot через существующий callback и две успешные независимые эпохи.
- Если точной связи нет, зафиксировать NOT PROVEN и не использовать album reference для Publisher ID.
- Не добавлять новый observer, polling, endpoint, запрос или таймер ради маркировки режима.

### Шаг 5. Внести минимальное исправление

Только после доказанного механизма:
- привязать точный Publisher ID к правильной текущей revision;
- обеспечить refresh последней актуальной revision;
- не применять ответ предыдущей песни;
- не оставлять текущую песню в UNKNOWN/CHECKING после корректного появления ID;
- не показывать API error, если API вообще не вызывался;
- не ослаблять fail-closed CTA.

Если точный next-prefetch proof не найден, не изобретай его. Тогда исправляй только подтверждённый дефект текущей привязки и документируй оставшийся предел.

### Шаг 6. Регрессии и проверки

Добавить тесты на:
- request до metadata callback;
- exact current metadata callback;
- реальный next-prefetch только при доказанном callsite;
- revision change во время HTTP;
- stale callback после A → B → A;
- несколько requests в одной revision;
- новый трек без Publisher ID;
- появление ID после задержки;
- альбомная последовательность;
- My Wave → native → My Wave → native;
- pause ≥10 секунд → next;
- повторное открытие WebPanel;
- сохранение neutral label;
- fail-closed Suggest/Upload;
- отсутствие raw IDs и секретов в trace;
- отсутствие потерь целевых trace events.

Пройти Java, embedded WebPanel Node, Python/static, Gradle, x64, paired ARM13 25/25, clone-alone ARM13 25/25 и относящиеся account/provenance/signer gates combined branch. Redroid не заменяет проверку владельцем.

### Шаг 7. Собрать одну APK для проверки

После технического PASS:
- собрать один combined owner APK в текущей integration branch;
- сохранить Android Account / Passport fix без изменений;
- package: `pro.celikom.yandex.nativeclonelab`;
- owner signer: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`;
- versionCode не ниже 24025542 и без downgrade;
- UPDATE_EXISTING only;
- fresh install = false;
- один Actions artifact `celikom-a1-405-honor50-apk`;
- скачать artifact и перепроверить SHA-256, package, version, ABI, signer и provenance;
- никаких GitHub Releases/Drafts и публикации продукта.

### Шаг 8. Передать владельцу

Дать одну ссылку на APK artifact, SHA-256, версию, package, signer и короткую инструкцию установки поверх текущей CELIKOM. Приложить новый checklist из `A1-405-POST-COMBINED-HONOR50-RETEST-PLAN-RU-20261214.txt`.

Не объявлять задачу принятой. Это owner-test build. Ожидать результат проверки на единственном HONOR 50.

## 8. Жёсткие запреты

- Не менять MAINLINE-1 и frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.
- Не менять Cipher, decoder, AudioTrack, audio source, renderer, creator joins и PCM route.
- Не менять Start / Stop / Restore, Firebase / NAV17, backend/payment, системные permissions.
- Не трогать Android Account / Passport fix, кроме сохранения его в combined APK.
- Не добавлять polling, новый observer, second song source, endpoint, сетевой запрос или таймер.
- Не использовать title/artist, album ID, callback order или timing как эвристику Publisher Track ID.
- Не ослаблять ownerEpoch, revision, metadata/callback sequence и stale response guards.
- Не удалять A1-404 artifacts.
- Не делать uninstall, clear data/cache, logout или fresh install.
- Не создавать две APK и не публиковать релиз.

## 9. Условия завершения этого этапа

Следующий чат должен вернуть:
1. Краткий отчёт, что именно доказано новой диагностикой.
2. Причину задержки — только если она доказана исходным кодом и трассой.
3. Список изменённых файлов и коммитов.
4. Результаты всех обязательных тестов и CI.
5. Одну подписанную combined APK для owner check.
6. SHA-256 и provenance.
7. Пошаговый чек-лист проверки на HONOR 50.

Пока владелец не проверил APK, статус — READY FOR OWNER TEST / NOT ACCEPTED.
