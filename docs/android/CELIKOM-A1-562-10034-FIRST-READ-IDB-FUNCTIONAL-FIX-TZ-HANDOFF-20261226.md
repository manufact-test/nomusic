> **SUPERSEDED — HISTORICAL ONLY (26.12.2026).** This file records the earlier 100.34 → 100.35 task. That stage has been completed and replaced by the 100.36 HONOR 50 diagnostic review. Do not execute this document as the current task. Read CELIKOM-A1-562-10036-DIAGNOSTIC-ANALYSIS-AND-10037-PRIVATE-APK-TASK-20261226.md instead.

# CELIKOM Android — A1-562: authoritative handoff / точное ТЗ ID-B first-read → PRIVATE APK

**Дата:** 2026-12-26. **Статус:** готовое ТЗ для СЛЕДУЮЩЕГО чата. **Не выполнено:** функциональное исправление первого трека. **Выполнено:** read-only диагностика 100.34 на HONOR 50.  
**Репозиторий:** `manufact-test/nomusic`; только `main`. **Зафиксированный HEAD исходников 100.34:** `94a0450a2668b39a00b956640d84ba534551c9db`; перед любыми изменениями перечитать АКТУАЛЬНЫЙ main HEAD.  
**Никаких изменений кода/новых APK в рамках именно этого documentation handoff.** Эта инструкция заменяет верхний блок `docs/android/NEXT-CHAT.md` A1-559 и все старые указания ждать 100.32/100.33/100.34, использовать protected Stable approval или «искать Багаж».

## 0. Что это за проект и что делаем

CELIKOM — проект подмены оригинального аудио треков Яндекс Музыки на подготовленные альтернативные версии с сохранением пользовательского воспроизведения. Есть самостоятельные направления Android, Windows, расширение браузера, сайт/админка/API. **Здесь задача исключительно Android, исключительно ID-B.**

- **ID-A** — действующая основная система определения текущей песни, пользовательских статусов и применения подмены. Это production; его нельзя перестраивать или исправлять «заодно».
- **ID-B** — **независимая, read-only** проверка точного публичного Track ID текущей песни из оригинальных объектов Яндекс Музыки. Не подаёт ID в ID-A, не управляет подменой, не меняет музыку и UI. Цель: достоверный оригинальный ID даже для **первого, уже наполовину воспроизводимого или кэшированного** трека, с нулевой терпимостью к ID соседней/предзагруженной песни.
- Основной тест: **HONOR 50**, вход в **«Мою волну»**. Трек случайный: **НИКОГДА не просить искать по названию «Багаж», «Каин» или другую конкретную песню**. Важна первая реально выбранная песня, плюс переключения.

## 1. НЕПРИКОСНОВЕННЫЕ ГРАНИЦЫ — строго и без исключений

**Не изменять ни алгоритм, ни код, ни контракт ID-A:** основной публичный/пользовательский Track ID, основное определение песни, метаданные окна, сопоставление/подмену, кнопки, статусы, запросы API, поиск и выдачу альтернатив, production FileInfo. Никаких изменений в статусах «предложить песню», UI, админке и сервере.

**Не изменять поведение аудио и владельца:** Golden 24025620, Яндекс Музыку, оригинальную очередь, My Wave, Start/Stop, текущий production grant, Player/ExoPlayer/Media3/decoder, PCM, Cipher, источники, порядок открытия/чтения/закрытия потока, тайминги, seek/pause/resume, cache namespace, автоматические переключения, original audio output. Никакого повторного старта/остановки, переподготовки Period, установки Source, переназначения ID, реинициализации плеера.

**Не трогать:** OTA/центр обновлений (кроме строго обязательного номера приватной сборки и проверок версии), подпись и секреты, оплату/аккаунты/авторизацию, сайт/Floki, Windows, расширение, backend, A1-514 first-install. Не менять существующие строгие ветки ID-B с FileInfo и не ослаблять уже проверенные фильтры конфликтов.

**Разрешены только точечные/additive read-only изменения ID-B** в `StageBAudioEvidence.java`, `A1513IdBReadOnlyWitness.java` и его собственных тестах, минимально необходимая передача доказательства в `ExitCallsiteWitness.java`, и только при необходимости чистый read-only observer в `NativeRendererStreamEvidence.java` без изменения существующего поведения. Плюс тесты и строго необходимые build/version guards. Если потребуется что-то за пределами этого scope, остановиться, объяснить конкретную необходимость, не изменять чужие механизмы самостоятельно.

## 2. Версии и доставка: без двусмысленности

**PUBLIC STABLE неизменна:** CELIKOM **100.31**, versionCode **24025659**, public SHA-256 `309e8213f5f0322ff51562a7b1d12ad5cf8fc6e3cb95c90fe2d83d0dd29fb529`. НЕ публиковать следующую версию в Stable feed/OTA/Floki. Никаких promotion-request, GitHub Environment approvals, root release и ручных действий пользователя на GitHub.

**На HONOR 50 запущена приватная диагностическая 100.34**, versionCode **24025662** (TXT: `WINDOW_BUILD_VERSION=V24025662`). Package `pro.celikom.yandex.nativeclonelab`; install mode **UPDATE_EXISTING**, NOT first-install. Исходники/build SHA `94a0450a2668b39a00b956640d84ba534551c9db`. Owner-only GitHub Actions run **51858222239** — оба jobs SUCCESS; private APK artifact **17876544961**, `celikom-a1-497-24025662-update-center-owner-test-private`; APK 72,597,542 bytes; SHA-256 `9d1d56f9655187f7aa54a802d51d810dadaa6a86f988c38ed3de95f8ebbe1311`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Это не public release.

**Следующая ожидаемая функциональная PRIVATE APK — CELIKOM 100.35 / versionCode 24025663**, если main/manifest не успели уйти вперёд. Перед работой сверить последний `main`, CI и version allowlists; ни в коем случае не переиспользовать 24025662. Если версия уже занята, взять следующий свободный монотонный код и согласованно обновить все guards.

**ПОРЯДОК ДОСТАВКИ ОБЯЗАТЕЛЕН:** закончить код и тесты → коммиты в `main` → существующий `.github/workflows/android-a1-497-owner-private.yml`, workflow trigger `[build-only-a1-497]` ТОЛЬКО в финальном коммите, когда все изменения готовы → дождаться SUCCESS обеих jobs → скачать точный private Actions artifact через подключённый GitHub `mcp__GitHub__download_workflow_artifact` → извлечь **именно один APK** в `/mnt/data` → сверить provenance, package, versionCode, persistent signer, размер, APK SHA-256 → **дать пользователю ПРЯМУЮ ссылку `sandbox:/mnt/data/...apk` в чате**. Не ограничиваться GitHub Actions URL, ZIP, ссылкой на Stable или просьбой самому запускать сборки. Не выдавать неуспешный/устаревший APK и не заявлять runtime-pass только по CI. Владелец вручную устанавливает APK поверх 100.34 и присылает TXT.

## 3. ПОСЛЕДНЯЯ ДИАГНОСТИКА 100.34 — доказанные факты

**Источник:** пользовательский файл `CELIKOM-A1-Diagnostics-1798238683046.txt` (1,242,382 bytes, SHA-256 `acfd2b8e8cf78ad4a1c20441ad7d13c851e899b61680accf84734a9ef0f7e656`). Версия в TXT = `V24025662`. **Экспорт ограничен**: `MAINLINE_DIAGNOSTIC_SESSION_GAP;TAIL_DROPPED_BYTES_317952_EVENTS_1147`. Анализировать retained prefix и critical archive, но **не выдавать пропущенные события за доказанное отсутствие**.

Диагностический read-only observer A1-561: `A1_561_FIRST_POSITIVE_READ_OWNER_JOIN`:
- **24 записи**, не 24 разных трека.
- `SAME_LIVE_SOURCE_READ_AND_ORIGINAL_ID` = **7** — 3 разных generation с подтверждённым setter + совпавшим DataSource.
- `SAME_LIVE_SOURCE_READ_ID_PENDING` = **6** — **generation 1 и 2**, в том числе первая песня: живой Source и DataSource совпали, `owner_selection=MATCH`, но **setter_id=UNKNOWN**. Это НЕ «ID-B уже доказан».
- `DIFFERENT_DATASOURCE` = **10** — owner_selection может быть MATCH, но DataSource **не от выбранного Source**, строго НЕ принимать.
- `OWNER_NO_SUCCESSFUL_SETTER` = **1** — строго НЕ принимать.
- Первая песня **«Каин» — Гарри Топор**: первичный original creator `35680966` (generation 1, Source `FF458E9`, Track `B57096E`, Album `202B80F`), оригинальный FileInfo API тоже наблюдал кандидат `35680966`; на положительном чтении `SRC_4_SEL_1`: `owner_selection=MATCH`, `data_source_relation=SAME`, `read_ds_token=linked_ds_token=DC4F807`, `creator_key=35680966`, `setter_id=UNKNOWN`, `creator_status=SOURCE_SETTER_ID_UNAVAILABLE`. **ВАЖНО:** наблюдение оригинального FileInfo API с тем же числом НЕ означает, что он уже строго привязан к тому же объекту Track: проверка связывания ещё нужна. ID-B первого Source `35680966` не доказан.
- generation 2: creator `49257132`, `owner_selection=MATCH`, `DataSource=SAME`, setter отсутствует на первом чтении; **позже** его ID-B подтверждён существующим FileInfo-exact путём (A1-513 outcome EXACT). Это показывает, что `ID_PENDING` не обязательно означает конечную потерю.
- Следующие generation 3/5/6 показывают `SAME_LIVE_SOURCE_READ_AND_ORIGINAL_ID` с подтверждёнными setter/creator; это контрольные положительные примеры.
- A1-530 агрегат на sample: `reads=99`, `selected_reads=14`, `EXACT=14` разных selected Period, `SELECTED_MEDIAITEM_UNAVAILABLE=85` повторных callbacks, не 85 песен. A1-513 содержит 23 `EXACT` записи, но **14 уникальных ID**; не считать callbacks песнями. FileInfo-путь остаётся работоспособным.
- MediaSession окно имеет свои ID (например `21`), которые **не являются публичным Track ID**; `snapshot_title` может отставать на трек. Никогда не проводить идентификацию по названию/исполнителю, MediaSession ID или номеру позиции в «Моей волне».

**Строгий вывод:** A1-561 подтвердил существование для первой песни альтернативного живого **Source/Period/Player/Queue + DataSource** proof без `MediaItem`, но **не подтвердил сам публичный оригинальный ID полным ID-B правилом**: setter отсутствует. Следующий шаг — именно безопасно довести второй read-only путь до строгого ID-B результата, не объявлять успех по `MATCH/SAME` автоматически.

## 4. ЦЕЛЬ И КОНКРЕТНОЕ ТЗ A1-562

**Задача:** во время первой реально выбранной песни, включая запуск посреди трека, получить надёжный **оригинальный public Track ID**, подтверждённый одновременно оригинальным ID и точно текущим читаемым Source. Не ослаблять existing FileInfo route. ID-B никогда не должен дать ID соседнего/prefetched Track.

**Исходные механизмы уже есть**:
1. `NativeRendererStreamEvidence.inspectA1561OwnerCurrentSourceAtRead()` — read-only оригинальный Player→Engine→queue slot B/current Period/Source на первом успешном `Exo DataSource.read()`, проверка `ownerSelectedPeriodStatus(...)=MATCH`, поколения, Source/Track/Wrapper/Album.
2. `ExitCallsiteWitness.emitA1561FirstPositiveSourceJoin(...)` — диагностическая корреляция того же живого source с **точным объектом** читаемого `DataSource` через `StageBAudioEvidence.linkedSourceInstanceForCreatorOrBeta(wrapper,source)`. Сейчас **ТОЛЬКО логи**, не решение ID-B.
3. `StageBAudioEvidence.inspectCurrentPeriodSourceTrackId(source)` — creator candidate; `StageBAudioEvidence.classifyA1513IdBCurrentPeriodItem(...)` и `isExactA1513IdBResolutionForCurrentPeriod(...)` — старый строгий путь с MediaItem; `A1513IdBReadOnlyWitness`, `A1530IdBSessionAudit.exactSignedOriginalTrackMetadata(track,album)` — имеющиеся проверки оригинального Track/metadata.
4. `ExitCallsiteWitness.recordA1512IdBJoin(...)`, `findA1512IdBJoin(...)`, `tryBindA1512LateIdBForCurrentSource(...)` — вторая ступень, которая **также** должна принимать новый *строго подтверждённый* proof, иначе первый шаг ничего не исправит.

**Рабочая последовательность:**
1. Прочитать фактические методы в текущем `main` (не копировать код из старого документа), воспроизвести на тестовом mock exact-read сценарий A1-561 generation 1: `owner_selection=MATCH`, `SAME` DataSource, `creator=35680966`, `setter=null`, `MediaItem=null`. Выявить фактическую недостающую **вторую независимую проверку ID** и источник signed Track metadata на том же объекте.
2. Ввести/доработать **отдельный ID-B-only proof** (напр. `EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK`) с **живой** проверкой в одном поколении: Player/Engine/current slot B/Period→Source→Track/Wrapper/Album, точно выбранный Source, ровно читаемый связанный `DataSource`, original creator ID и **подтверждённый signed original Track field/metadata ID** для того же объекта. Сопоставлять по идентичности объектов (`==`), не названиям/хешам/строкам токенов. Проверять epoch до и после чтения, не использовать устаревшие слабые ссылки.
3. Если оригинальный setter ID отсутствует, отсутствие допускается **только** если другая независимая original source-track evidence надёжно и точно подтверждает **тот же numeric ID**; при существующем несовпадающем setter/FileInfo/Track или неоднозначности — `UNKNOWN`, не fallback по заголовку. При одном лишь creator number + совпавшем DataSource **не разрешать ID-B**, пока нет второй проверки ID. Не утверждать, что FileInfo отсутствовал: на «Каине» API аргумент 35680966 реально есть, но его exact Track binding не доказан.
4. Провести доказательство **через обе существующие ступени ID-B** (A1-513 classification/resolve и A1-512 binding/reporting) без обязательности `MediaItem` **только для нового доказанного read-source route**. Текущий `EXACT` FileInfo/MediaItem путь оставить неизменным. `issuerExact` и FileInfo-status **не подделывать**; записывать отдельные статусы и `proof_source`.
5. Если на фактическом первом треке независимый signed ID получить невозможно, не отключать защиту: оставить `UNKNOWN`, объяснить конкретный отсутствующий оригинальный сигнал и добавить **только целевую диагностику**. Не превращать source match в ID admission. Это fail-closed обязательное условие.
6. Добавить тесты: первый трек в середине песни; cached FileInfo не вызван; setter отсутствует; второй/следующий prefetched DataSource (OTHER); `MediaItem=null`; скрытая смена generation/queue/Period/Source; pause/seek/Stop→Start; два близких FileInfo ID; отрицательные signed Track mismatch, setter mismatch, stale/weak object, ambiguous birth, duplicate / child replacement; прежний exact A1-513/A1-512; run A1-495 frozen Golden tests. Ноль false-positive для соседа важнее количества подтверждённых.
7. Выполнить полные нужные source/JVM/Android build gates, проверить все diff + тесты. **Не удалять/не «обновлять ради зелени» ограничения A1-495** — допустимо только точное исключение additive read-only кода с сохранением сравнения оригинального аудиоядра.
8. После успешной проверки сделать **ОДИН финальный private owner-signed build** (следующая 100.35 / 24025663, если актуально). Встроить события, по которым будет видно, подтвердил ли именно `generation 1` новый second route. Извлечь и отдать **сам APK прямо в чат**, не только ссылку на GitHub Actions. Никакой Stable/OTA выкладки. Сразу дать короткий тест: установить поверх 100.34, запустить «Мою волну», дать первой случайной песне играть ~60 секунд, затем 10–15 переключений, выгрузить TXT. **Не просить найти конкретный трек**.
9. Тест на HONOR 50 — обязательная runtime приемка. **CI SUCCESS и выданный APK сами по себе не закрывают ID-B**. Если случайно «первая песня» совпадёт с поздней generation, анализировать реальные epoch/Source, не сравнивать с UI по заголовкам.

**Критерии принятия:** стабильная первая песня ID-B подтверждена оригинальным публичным ID, принадлежащим именно текущему source/current DataSource; никакой ID соседней/preloaded песни ни при каком trace; старый путь при FileInfo работает; ID-A, Start/Stop, звук, My Wave, UI, OTA не изменены; все тесты + owner signed APK SUCCESS; окончательное подтверждение после нового HONOR 50 TXT. Нельзя обещать 100% результата до реального теста.

## 5. Не повторять старые ошибки

- «10 успешных проверок» ≠ «10 независимых подтверждений одной песни». `A1_561` counts = callbacks, `A1_530` selected Periods = уникальные выбранные цепочки.
- «На первой песне FileInfo отсутствует» — **не утверждать**: для «Каин» FileInfo API видел 35680966. Проблема в exact binding/ID-B proof, а не обязательно в самом сетевом вызове.
- `owner_selection=MATCH` **не доказывает**, что произвольный прочитанный DataSource принадлежит текущему source. В TXT 10 реальных OTHER.
- `SAME_LIVE_SOURCE_READ_ID_PENDING` **не success**: setter ещё UNKNOWN. Не брать ID по совпадению с экраном.
- `A1_561_FIRST_POSITIVE_READ_OWNER_JOIN` — это **диагностическая запись**, а не security proof для admission; при реализации повторять точную проверку из живых объектов в том же read/call-frame, а не делать join по текстовым логам.
- Не разрабатывать вслепую ещё один глобальный трек-детектор, не сдвигать окно отображения, не просить пользователя искать старые песни и не выпускать серию диагностических APK, пока не отработаны уже имеющиеся A1-561 факты.
- Старые A1-559/100.32 документы — исторические, не отменяют эти ограничения. Пользователь уже поручил **реализовать исправление и отдать приватный APK**, повторного согласования обычных ID-B правок/сборки не требуется.

## 6. Перед началом следующему чату

Открой этот файл и первые актуальные блоки `docs/android/NEXT-CHAT.md`, `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`, `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`. Посмотри реальный `main` и оригинальные исходники/тесты, затем **выполни ТЗ полностью до отправки файла APK**, не останавливаясь на проектном плане. В конце кратко сообщи: что поправлено, какой CI, APK SHA/package/version/signer, прямая загрузка APK, и какой TXT прислать. При ошибке сборки исправь её; при отсутствии безопасного ID proof не маскируй отсутствие успешного результата.
