# CELIKOM Android A1-405 — актуальное ТЗ следующему чату (17.12.2026)

> **ТОЛЬКО ЭТОТ ДОКУМЕНТ актуален.** Старые указания «исправить только Хлоп-Хлоп», 24025562/24025563 owner acceptance и ограничение «только reverse двух артистов» — ИСТОРИЯ, не новый план. Это **одна общая задача P0**, не два-три отдельных патча.
>
> **Не начинать с нового детектора текущей песни.** Окно CELIKOM уже правильно получает и показывает выбранную песню. **Аудио, MediaSession producer, FileInfo, Cipher, playback/seek/source setter/renderer/reselect/grant не трогать.**

**Репозиторий:** https://github.com/manufact-test/nomusic  
**Единственная рабочая ветка:** `experiment/android-a1-405-combined-owner-honor50-20261214`  
**HEAD до этого документального коммита:** `2a723c4621c073b1250830189dfceae8bd387699`; в новом чате проверить live HEAD перед правками.  
**История:** [A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md).  
**Новые реальные данные:** [A1-405-OWNER-24025564-FALSE-NONE-EVIDENCE-20261217.md](A1-405-OWNER-24025564-FALSE-NONE-EVIDENCE-20261217.md).

## 1. Цель и граница приёмки

Некоторые песни, чьи версии уже существуют в каталоге CELIKOM, ошибочно получают `NONE` («Версия песни CELIKOM ещё не загружена»), и **обе кнопки Suggest/Upload становятся активными**. Это риск засорения админки повторными заявками/загрузками. Надо исправить **общий механизм status presence и action admission** по данным песни, уже показанной в окне, без индивидуальных исключений по названиям.

**Обязательные инварианты одновременно:**
1. Уже существующая активная `APPROVED` → `APPROVED`, обе CTA закрыты. `PENDING` → `PENDING`, обе закрыты.
2. Действительно отсутствующая в CELIKOM песня, в том числе из «Моей волны», → `NONE` и **обе CTA доступны**. Не принимать в релиз блокировку всех неизвестных, не терять работающий My Wave.
3. `NONE` по неверному/неподтверждённому ID не может разрешать создание заявок/загрузок; action guard перепроверяет identity/current revision/ownerEpoch и не пропускает stale.
4. Никаких регрессий в звук/оригинал/перемотку/запуск/аккаунт/окно/прочие песни.
5. Если доступные метаданные не позволяют различить две редакции/алиаса, честно доказать ограничение и не выпускать якобы универсальный фикс: «всё UNKNOWN и кнопки закрыты» **не финальное решение**.

## 2. Что подтверждено и где ошибка

**Owner-сборка:** `24025564`, build commit `833aa35583d81e4e4e683382c74763c2ca451594`; [Actions PASS #50013456404](https://github.com/manufact-test/nomusic/actions/runs/50013456404), [APK artifact](https://github.com/manufact-test/nomusic/actions/runs/50013456404/artifacts/17095639272); APK SHA256 `43f4fb4df581b41d3643d7136466f8aeb1a55d37442164104650b42dfe3414ef`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. CI status/HTTP/Java/JS/Android compile PASS. **Owner status FAIL: сборку НЕ считать принятой.**

**Важное положительное:** `24025564` уже исправила «Хлоп-Хлоп» — общий последовательный resolver переставляет 2–3 разных comma-separated artist credits, сохраняя title, album, duration, NFC/NFD/whitespace; source commit `30a3137857cbcb17109be1b22dea8d2d99dee6e0`. Не ломать/откатывать это.

**Два новых owner-FAIL, UI на HONOR 50:**
- «Сверху видно всё (feat. TanDem Foundation)» — GUF, Tandem Foundation; **«Моя волна»**; скрин `Screenshot_20261217_120630.webp`; ложная надпись «ещё не загружена», обе CTA выглядят активными.
- «Кокаин 2025 (Remastered)» — Не будите спящих; альбом **«Олд клаб»**; скрин `Screenshot_20261217_120711.webp`; такой же ложный статус и активные CTA.
Владелец говорит, что версии обеих песен уже загружены. Это owner-утверждение + наблюдаемая UI ошибка, но **не SQL-подтверждение** `active approved` для конкретного `service_track_id`; проверить read-only.

**Новый raw diagnostics:** `CELIKOM-A1-Diagnostics-1797498458839.txt`, SHA256 `78c61634411ba442e666e4639fee0ed3fd9fbf23625a2729993642d21f414a41`, 435217 байт, около 3290 строк. Не коммитить/не раскрывать raw TXT, screenshot, токены, личные данные.

В нём `V24025564`; **corr=184 / rev=23 / duration=226920**:
`METADATA_HTTP_RESULT=UNKNOWN/NOT_INDEXED` → canonical retry тоже `NOT_INDEXED` → fallback `WINDOW_EXACT_RESULT=NONE` → `WINDOW_MATCHED_ID=VERIFIED` → **`WINDOW_STATUS_PAYLOAD=NONE;reason=CTA_S1_U1`**. Повтор после refresh. Это доказанный опасный *путь*. Также APPROVED CTA_S0_U0 для corr=173/rev21, 179/rev22, 189/rev24, 194/rev25 (последняя duration 163360 ms, как «Хлоп-Хлоп»).

**Не преувеличивать:** trace не содержит открытых title/ID (digest), экспорт потерял 2242 события; **невозможно доказать, к какому из двух новых скриншотов относится rev23**, и невозможно пока назвать сырой fallback ID неверным. Причинами могут быть разные metadata strings, издание, альбом/длительность, ID provenance, активность версии. Подробные line numbers — в owner evidence.

## 3. Архитектура — использовать существующее, ничего не переделывать заново

- `NativeCurrentSong` / существующий read-only MediaSession observer предоставляет title/artist/album/duration/display ID в окно. Экранный трек правильный.
- `NativeCelikomWebPanel` вызывает `NativeWindowSongPresence.observe(...)`, существующий status provider через `customerGet`.
- `NativeWindowSongPresence.java`: сначала exact source-bound Publisher Track ID; затем `tracks/version-status-by-metadata` по точным 4 полям (raw/NFC/NFD/whitespace/2–3 artists permutation); затем после `NOT_INDEXED` numeric `NativeYandexTrackLink.trackId(songId)` → `tracks/version-status?service=yandex&track_id=...`. Полученный `currentTrackFallbackId` используется в `publisherForStatus`, status CTA и action path.
- `NativeYandexTrackLink.trackId` доказывает синтаксическую валидность числа/ссылки, **не provenance** (это точно canonical Yandex Track ID). Лог `WINDOW_MATCHED_ID=VERIFIED` после fallback — не свидетельство соответствия текущей композиции.
- `server/src/Application/TrackUploadStatusService.php`: metadata exact title/artist/album по байтам + duration ±1500 ms, unique LIMIT 2; 0/ambiguous => UNKNOWN, не NONE. `state(service,id)` проверяет активную approved/pending **только для переданного ID** и при отсутствии возвращает NONE.
- `TrackRequestService::submit` и `UploadService` имеют проверки дублей по `track_id`. При неверном сопоставлении ID нельзя полагаться на то, что они автоматически заблокируют дубль оригинальной песни. **Факт реально принятого POST не доказан.**
- Исторический `mediaAlias=280` из другого Media3-пути не считать доказанным текущим MediaSession ID. Audio/source identity и FileInfo менять нельзя.

## 4. Полноценное техническое задание

### A. Установить причину двух новых ошибок ДО выбора алгоритма

1. Получить live HEAD, изучить этот ДЗ, owner evidence, history, `NativeWindowSongPresence.java`, соответствующий status-only участок `NativeCelikomWebPanel.java`, CTA/action gates, unit + HTTP/JS fixtures, read-only server status source.
2. Сравнить **только чтением** реальные строки существующего каталога двух owner-песен: `service_track_id`, точные `title/artist/album/duration_ms`, `replacement.status/is_active/disabled_at`. Ничего не менять в production DB. Если прямой доступ недоступен — не подделывать ответ, явно оставить эту проверку открытой.
3. Сравнить эти значения с уже отображаемым Android tuple. Отдельно выяснить, отличаются ли `feat.`, case/Unicode/пунктуация, `2025 (Remastered)`, альбом, длительность/издание либо Yandex ID. **Не предполагать**, что удаление этих частей всегда корректно: возможны реальные разные издания с одной базовой строкой.
4. Разобрать `NOT_INDEXED -> current ID fallback -> NONE -> CTA_S1_U1` и историю доверия к fallback ID. Проверить, где статус превращается в право действия; искать минимальную общую причину, а не патч на конкретные две песни.
5. Если точного сопоставления по уже существующим данным объективно нет, аргументированно показать, какого доказательства не хватает; не изобретать второй детектор/новые hooks и не сообщать о решении как о готовом.

### B. Исправить только status presence/guard, сохранить все рабочие кейсы

1. Разработка — прежде всего в `NativeWindowSongPresence.java` и тестах. `NativeCelikomWebPanel.java` допускается менять **только** строго локально в status-only provider/action guard, когда это необходимо, без изменения внешнего вида/источника песни.
2. Сохранить последовательные запросы и текущий reliable approved matching (включая «Хлоп-Хлоп»). Любые дополнительные обобщённые варианты — только с однозначным подтверждением нужной записи и **контролем издания/альбома/длительности**. Никакого title-only, слепого удаления `feat.`/`Remastered`/года, lowercasing всего каталога, массового перебора и hardcoded track IDs/titles.
3. Развести `catalogue-confirmed ID` и `current numeric ID без доказанного provenance`. Не позволить статусу `NONE` от произвольного numeric fallback самому по себе разрешать suggest/upload. **Однако не вводить в выпускаемую версию общий запрет CTA для настоящей missing My Wave песни.** Найти и подтвердить безопасный способ сохранить обе категории.
4. Жёсткий fail-closed для конфликтов, ambiguous, 401/429/5xx/network, устаревшего ответа, иной revision/ownerEpoch/песни. Не присваивать status и action ID от другого трека при A→B→A.
5. Аудит server-side duplicate checks только read-only: `TrackRequestService`, `UploadService`, `TrackUploadStatusService`. Без изменения API/БД и деплоя. Если нужен серверный guard, описать отдельно **с явным запросом разрешения**, не делать самовольно.

### C. Регрессионный набор перед любой APK

- «Как в 2010», «Хлоп-Хлоп» (оба порядка артистов), собственная версия в My Wave, любые прочие known approved → **APPROVED, CTA_S0_U0**.
- Два новых owner-кейса → после read-only подтверждения реальной активной версии **APPROVED, CTA_S0_U0** (без хардкода).
- Действительно отсутствующая песня в «Моей волне» → **NONE, CTA_S1_U1**. Этот критерий равнообязательный, не жертвуем им ради защиты.
- PENDING/уже предложена → оба действия закрыты; status должен соответствовать реальной записи.
- NOT_INDEXED→numeric fallback NONE с неподтверждённым provenance, artist/title alias, remastered/не-remastered, разные edition/album, одинаковые названия, отсутствие строк/ambiguous ID: не открывать ложные действия.
- Проверить `publisherForStatus`, `canSuggestWindow`, `canUploadWindow`, `matchesPublisherForAction` и реальный путь подтверждения suggest/upload; stale callback, ownerEpoch, refresh, A→B→A, logout/login, 401/429/5xx.
- Java state unit, HTTP local fixture→Presence/CTA→embedded JS, старые A1-392/393/396/397, privacy/static gates, Android **source compile-only**. Тестовые mock responses не считать подтверждением production-каталога.
- Protected diff от source baseline `167e17cdcb20733646a058f15686eac5a43fce28`: никаких audio/FileInfo/Cipher/source setter/renderer/reselect/playback/MediaSession producer/Account/Passport изменений.

## 5. Запреты, выпуск, отчёт владельцу

**Нельзя:** создавать новую ветку/PR/merge/rebase/cherry-pick, whole-branch rollback, менять A1-404 window/UI, production API/DB, original Yandex Music, Windows/Chrome extension, Account/Passport P0, платежи, релиз; брать токены/секреты из raw diagnostic; удалять приложение/чистить данные/выходить из аккаунта.

**Следующая APK:** только после всех PASS и защищённого diff, максимум одна новая подписанная `UPDATE_EXISTING` с `versionCode > 24025564`, текущим package/signer; никаких промежуточных диагностических APK. Последний owner-positive audio checkpoint 24025560 остаётся frozen; новые APK по звуку отдельно не объявлять PASS без owner confirmation.

**Owner acceptance одной серией:** «Как в 2010», «Хлоп-Хлоп», две новых существующих песни, обычная отсутствующая My Wave, известная собственная My Wave, PENDING если доступна. PASS только если одновременно устранён ложный NONE/двойной CTA, настоящие missing CTA не сломались, звук и старые сценарии без регрессий.

**Первое действие нового чата:** сразу приступить к чтению live HEAD и status/action code + evidence, затем к общему исправлению и тестам. Не просить уже известные repo/ветку/скриншоты. Если нет авторитетного ID/каталожного доказательства — объяснить техническую границу, не выдавать блокировку всего за решение. Дать владельцу только результаты, реальные ограничения и итоговые ссылки.


## 6. Проверка нового чата 17.12.2026 — доказан риск, установлена граница исправления

См. [A1-405-24025564-READONLY-CAUSE-AND-SAFETY-BOUNDARY-20261217.md](A1-405-24025564-READONLY-CAUSE-AND-SAFETY-BOUNDARY-20261217.md). На HEAD `ad6d69bc7da3c42357ae4423eda598e454042ec9` проверены source status/provider/guards и server-side duplicate checks. Подтверждена логическая ошибка: `NOT_INDEXED → numeric fallback ID → exact NONE` трактуется как разрешение CTA без доказательства canonical ID; при `refresh()` fallback может перепроверяться без metadata-first. Отдельно доказано, что тот же ответ API возможен для реально отсутствующей песни, поэтому глобальная блокировка CTA и сохранение старого недоказанного fallback оба нарушают критерии.

В текущем сеансе отсутствует авторизованный **read-only доступ к production каталогу** и нет необезличенного Android tuple, жёстко привязанного к двум owner-скриншотам. Legacy Yandex album log по одной песне не заменяет production SQL. Причина конкретных двух совпадений пока не подтверждена; по п.4A ТЗ **не выбирать патч и не выпускать APK до сверки**. Подготовлен конкретный read-only SQL, варианты доказательства и тестовые границы. В исходниках и сервере ничего не изменено; работа сохранена только документационными коммитами.


### Проверка доступа и production SQL 17.12.2026 — ВАЖНО

**Не запрашивать у владельца повторно доступы к Hostinger.** Проверенный способ: существующие SSH-secrets в GitHub Actions. [Read-only CI #50022326454](https://github.com/manufact-test/nomusic/actions/runs/50022326454) SUCCESS, только SELECT в READ ONLY транзакции. Получены две активные APPROVED записи:

- `148475008` — `Кокаин  2025` (двойной пробел), `Не будите спящих`, **album empty**, 226920 ms; owner UI `Кокаин 2025 (Remastered)`, альбом `Олд клаб`.
- `27323568` — `Сверху видно всё`, `GUF, Tandem Foundation`, `Дома`, 233090 ms; owner UI содержит дополнительное `(feat. TanDem Foundation)`.

Обе записи `status=approved, is_active=1, disabled_at=NULL`. Ранее сформулированное отсутствие production SQL **устарело**. Полный отчёт: [read-only cause and safety boundary](A1-405-24025564-READONLY-CAUSE-AND-SAFETY-BOUNDARY-20261217.md), раздел 5.

Остаётся неустановленным именно canonical сопоставление активной Android MediaSession песни с production Track ID при переименованном издании, в особенности `Remastered` и непустом runtime album против пустого production album. Ни `LIKE`, ни удаление `(Remastered)` само по себе не доказывают идентичность. Не выдать `APPROVED` только по title/artist, не отключать My Wave missing CTA. Строгое TЗ/тесты продолжают действовать; без достоверной edition-привязки новая APK запрещена.
