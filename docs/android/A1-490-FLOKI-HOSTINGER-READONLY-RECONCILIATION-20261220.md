# A1-490 — read-only сверка реальной музыкальной библиотеки и статуса Android
Дата: 20.12.2026. **АУДИТ / БЕЗ ИЗМЕНЕНИЙ БОЕВОЙ БД / БЕЗ APK.** Ветка исследования: `work/android-a1-490-library-audit-readonly-20261220`.

## Неизменные ограничения

Принятая **единственная GOLDEN A1-487 24025613**, commit `f54cb32711ae50d95a9e7706f433f9d68b318bf5`. Не трогалась. A1-489 24025615 — тестовый кандидат, не принят как новая основная версия. P1 «Крылья» и P2 Android Update Center не выполнялись.

## Доказательства: три независимые READ ONLY проверки

1. **Hostinger / старая production-копия**: [run 50633817700](https://github.com/manufact-test/nomusic/actions/runs/50633817700) SUCCESS. Workflow `.github/workflows/android-a1-490-library-reconciliation-readonly.yml`, commit `083c5229a25679eaf291a8b769efda6282e52e79`. Открыта БД из `darkred-camel-588676.hostingersite.com/celikom/current`, `START TRANSACTION READ ONLY`, затем проверка физических объектов только на чтение.
2. **FlokiNET / актуальная БД `celikom_cutover_20261124`**: [run 50633989227](https://github.com/manufact-test/nomusic/actions/runs/50633989227) SUCCESS. Workflow `.github/workflows/android-a1-490-floki-reconciliation-readonly.yml`, commit `ef88d575226f1f4659ac0bb16884cde006c908a5`. Точный app/storage/database pin, `START TRANSACTION READ ONLY`, файловая инвентаризация только чтение.
3. **Floki status service + публичный API-маршрут**: [run 50634217240](https://github.com/manufact-test/nomusic/actions/runs/50634217240) SUCCESS. Workflow `.github/workflows/android-a1-490-floki-status-route-readonly.yml`, commit `d8972b2174496af907091fcd14d8077036b9c742`. Проверки PHP `TrackUploadStatusService` только внутри read-only transaction. DNS `api.celikom.com` → `95.133.160.111` (Floki), публичный `GET /api/v1/health` HTTP 200, remote IP `95.133.160.111`. Клиент A1-489 `NativeOwnerControlPlane.ORIGIN=https://api.celikom.com`. Это снимает гипотезу, что сам актуальный Android код направлен прямо на старый Hostinger; отдельный фактический HTTP-запрос с авторизованным owner-клиентом всё ещё не заснят.

### Сверка сущностей

| Метрика | Hostinger (старая копия) | Floki (актуальная) |
| --- | ---: | ---: |
| `tracks`, все `service='yandex'` | 1540 | **2312** |
| `track_replacements` / unfiltered admin uploads JOIN | 1546 | **2245** |
| `audio_assets` | 1544 | **2239** |
| `approved && is_active=1 && disabled_at IS NULL` | 1539 | **2234** |
| `rejected` | 4 | 8 |
| `disabled` | 3 | 3 |
| `pending` | 0 | **0** |
| `upload_submissions` | 219 | 332 |
| `track_requests` | 46 | 61 |
| `bulk_moderation_tombstones` | не проверено | 87 |
| `tracks` без `track_replacements` | 0 | 76 |
| `audio_assets` без `track_replacements` | 2 | 2 |
| зарегистрированных локальных файлов реально на месте | 1544 / 1544 | **2239 / 2239** |
| зарегистрированных файлов с неверным размером | 0 | 0 |
| аудиообъектов на диске без строки в `audio_assets` | 1 | 1 |

**Доказанная причина арифметического расхождения:** предыдущий run A1-489 измерял **старый Hostinger**, тогда как владелец видит обновлённую Floki библиотеку. Разница по `tracks`: **+772**, по `track_replacements`: **+699**. Указанные владельцем ≈2300 соответствуют порядку величины актуальных **2312 записей каталога**, но не равно числу отдельных аудиоактивов/загруженных версий. Не представлять эти показатели одним счётчиком.

По коду `server/src/Admin/AdminPanel.php`, unfiltered «Загруженные версии» считает `COUNT(*)` по `track_replacements JOIN tracks JOIN audio_assets`: **2245** на Floki, не 2312. Нужна визуальная owner-проверка текущей вкладки/сброшенных фильтров/подписи счётчика; авторизованная UI-сессия в ходе этого аудита **не открывалась**.

Декабрьская история импорта из прежней GitHub main:
- 5 подтверждённых импортов на Floki суммарно **473 pending** 1 декабря (runs 46597239314, 46603549228, 46611360182, 46613520214, 46616932932; replacement ID 1676–2148).
- 2 декабря ещё **77 pending** (run 46895624569; replacement ID 2212–2288).
- Документы: `docs/handoff/CELIKOM-MUSIC-LIBRARY-NEXT-CHAT-20261201.md` (commit 80b57cff83f2fa47383a2fce7f0593e907b747eb), `docs/music/CELIKOM-MUSIC-READY-77-IMPORT-PLAN-20261202.md` (commit e46922b10de2dfad1aa4f58661f1642e9fc456c2).
- 91-row direct-source attempt отмечен `NOT IMPORTED`; нельзя считать успешной загрузкой (commit ef3874b18b337a01a1e76f7c0a7e961d1385eaff).
- На момент 20.12 Floki **0 pending**; это актуальный факт и не противоречит истории, где записи были pending *сразу после импорта*. Точное время/действия позднейшей модерации ещё не реконструированы. PHP пользователь www-data не прочёл JSON-файлы import-ledger в расположении, упомянутом историческими документами; не утверждать, что файлы отсутствуют/удалены.

### «Всем берегам» — Баста, CENTR

**Floki, live DB:** `tracks.id=1775`, `service_track_id=48591944`, title `Всем берегам`, artist `Баста, CENTR`, album **пустой**, `duration_ms=303047`; `track_replacements.id=1774`, `approved`, `is_active=1`, `disabled_at IS NULL`; `audio_assets.id=1775`, MIME `audio/mpeg`. Инвентаризация подтвердила, что все зарегистрированные аудиообъекты Floki, включая этот, существуют и размеры совпадают. На Hostinger такой записи не было. Tombstones по этим кандидатам — 0.

**Floki PHP service read-only, по настоящему каталогу:**
- `state(yandex,48591944)` = `approved`, `can_upload=false`, `can_suggest=false`.
- `resolveMetadata(title='Всем берегам', artist='Баста, CENTR', album='', duration=303010)` = `approved`, `track_id=48591944`.
- Тот же запрос с album `Баста+` = `unknown/not_indexed`.
- Альтернативный порядок artist `CENTR, Баста` = `unknown/not_indexed`.
- Числовой ID `1` (искусственный контроль, **не ID этой песни на телефоне**) = `none`, `can_upload=true`, `can_suggest=true`.

**Причина дефекта по коду:** `TrackUploadStatusService::resolveMetadata` выполняет `HEX-exact` сравнение `title,artist,album`, duration ±1500 ms. Неудачный поиск корректно выдаёт `not_indexed/unknown`. Однако `NativeWindowSongPresence.applyMetadata` в A1-489 после `NOT_INDEXED` выполняет fallback `NativeYandexTrackLink.trackId(songId)` даже если это только numeric MediaSession ID, без независимого Yandex source proof. Затем `tracks/version-status?track_id=...` может ответить `NONE` и включить CTA. Это **подтверждённый небезопасный путь к ложному NONE**, а не отсутствие аудио или одобрения на сервере.

В privacy-safe owner диагностике `CELIKOM-A1-Diagnostics-1797773613550.txt`, revision=4, duration 303010 мс имела `NOT_INDEXED → NONE → CTA_S1_U1`, близко к длительности каталога (разница 37 мс). Но полный Yandex publisher ID и название на телефоне в raw trace скрыты, поэтому **не доказано**, что revision=4 действительно именно «Всем берегам». Revision=1 115580 мс имела аналогичный NONE path, но её идентичность не установлена. Нельзя обещать исправление уже завершённым или добавлять hardcoded ID.

### P0 — согласуемый план общего исправления (код пока не изменён)

1. Статус нынешнего selected song: различать независимо **подтверждённый publisher ID**, **уникальный edition-aware catalog match**, **отсутствие с проверенным publisher ID**, **не удалось сопоставить/UNKNOWN**, **проверяем/ошибка сети**. **Numeric MediaSession fallback без proof никогда не выдаёт достоверный NONE**.
2. Сначала использовать ID, независимо подтверждённый из current source-bound FileInfo либо подписанного approved grant для текущих song revision/owner epoch; не принимать prefetch/sibling track/grant за текущий ID. При отсутствии source proof — read-only метаданные.
3. Серверный endpoint/нормализация могут возвращать лишь unique candidate при безопасном сопоставлении title/artist, альбома/редакции и duration. Разный ID edition, неравнозначная версия/неоднозначное имя → UNKNOWN. Не присваивать APPROVED наугад и не склеивать две «Крылья» (ID 50163052, альбом Мимими, 272700 мс vs ID 50163063, альбом Холодно, 284400 мс). Можно начинать с корректности без ускорения P1.
4. Для UNKNOWN/неподтверждённого ID **не показывать ложное «не загружена» и не разрешать загрузку/предложение**, не начислять бонусы за дубликат; сохранять статусные подписи и работающий UI GOLDEN. Для настоящего подтверждённого NONE оставить штатные действия.
5. Только после согласования владельца: код в изолированной ветке, серверные тесты на отсутствие/approved/pending/disabled/duplicate names/album/editions/artist order/My Wave/network/owner epoch, статус UI+шторка; затем **одна** кандидатная APK, owner QA на HONOR 50 и раздельный акт принятия. До этого — **0 APK**, **0 production mutations**.
6. Дополнительно необходим безопасный owner proof exact selected publisher ID + actual title/artist/album/duration for revision 4 and revision 1 либо source-attached status, чтобы восстановить device-specific cause, не выводя токены/чужие данные. Новую диагностику не требовать автоматически — сначала использовать имеющуюся и собранный backend proof.

### Rollback и версия

Создана отдельная audit-only ветка от `work/android-a1-489-status-resolution-20261220`, со следующими добавленными **только файлами GitHub Actions**:
- `083c5229a25679eaf291a8b769efda6282e52e79`
- `ef88d575226f1f4659ac0bb16884cde006c908a5`
- `d8972b2174496af907091fcd14d8077036b9c742`

Rollback аудита — возврат только этой audit-ветки к A1-489 base или revert перечисленных diagnostic-only workflow commits. Файлы текущего Android, API и production БД не изменены. **Никакой новый versionCode/APK не создан, журнал версий не должен выдавать этот аудит за Android-релиз.**

## Дополнительная точная сверка всего набора Yandex Track ID и SHA-256

Workflow `.github/workflows/android-a1-490-cross-server-parity-readonly.yml` проводит только `SELECT` в двух READ ONLY-транзакциях, забирает данные в приватные временные файлы GitHub runner, печатает **только агрегаты**, в конце уничтожает временные данные. Workflow commit `a0b19b6e08bc56cd223823ccb569c7aff39a98d9`; диагностические исправления разбора ответа `36c4193994f6102eb4437c1570c4e7378b33adf5` и `bfd8e9ce002f3c4cc547d9cdde982321a2554226`. Первые два runs 50634413306/50634514396 **FAILED** при парсинге оболочки удалённого maintenance stdout, не из-за SELECT/потери данных. [Успешный окончательный run 50634593328](https://github.com/manufact-test/nomusic/actions/runs/50634593328) завершился `SUCCESS`, маркер `A1_490_CROSS_SERVER_READ_ONLY_COMPLETE`.

- Hostinger уникальных Yandex ID **1540**; Floki **2312**; пересечение **1540**.
- **Старых ID, отсутствующих на Floki: 0.**
- **Новых ID только на Floki: 772.**
- Активных одобренных Hostinger **1539**; **все 1539** присутствуют на Floki и имеют **идентичный SHA-256 аудио**.
- Старых активных, утративших active-статус на Floki: **0**.
- Среди общих ID изменённых SHA-256: **0**, title: **0**, artist: **0**, album: **0**, duration с изменением более 1500 мс: **0**.
- Floki active approved: **2234**, из них новых по отношению к Hostinger **695**. Ещё 77 новых ID не имеют active approved; это НЕ потеря старых ID или автоматически отсутствие физического файла. Причины/архивирование отдельных новых записей надо анализировать по конкретным tombstone/moderation данным, если потребуется.
- `48591944` отсутствовал на Hostinger и существует на Floki, как approved active.

**Доказательство:** прежняя общая цифра «1540 песен» была SQL-снимком старого Hostinger; 772 дополнительных Yandex ID сейчас реально зарегистрированы на Floki. Не только суммарные числа, но и все сохранённые старые publisher identities + approved audio hashes сверены. Не сводить 2312 catalogue IDs к 2245 загруженным версиям: разные сущности, часть новых catalog entries без текущей active version.
