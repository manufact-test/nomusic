# A1-345 — существующая админка: read-only проверка Track ID, Resolve/Range и коммерческие границы

Дата: 10 декабря 2026  
Репозиторий: `manufact-test/nomusic`  
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Предыдущий этап: [A1-343](A1-343-EXISTING-ADMIN-MAINLINE-1-FIRST-INTEGRATION-20261210.md).  
**Owner-accepted Android MAINLINE-1 audio frozen**, baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Ни APK, ни production audio code, ни серверный signed Resolve в этом этапе не менялись.

## Подтверждённая фактическая цепочка

1. `PdoCatalogRepository::findActive('yandex', exactTrackId)` выбирает только `approved + is_active=1 + disabled_at IS NULL` и внутренне соединяет `tracks`, `track_replacements`, `audio_assets`.
2. `ResolveService::resolve` выдаёт `found=false` при отсутствии такой строки, MP4 без явно объявленного `audio_formats=mp3,m4a`, нелокальном хранилище или отсутствии физического файла. Это **не одно и то же**, поэтому старый owner TXT с одним `NOT_FOUND` не доказывает конкретную причину.
3. `AudioController` независимо от положительного Resolve проверяет подписанный token/version/expiry/session, entitlement при session-bound запросе, существование файла, точное соответствие `size_bytes`, допустимый MIME и HTTP Range. Поэтому `found=true` не гарантирует 206/200.
4. Android `NativeOwnerControlPlane` для активного FileInfo просит `audio_formats=mp3`. `NativeFileInfoReplacementPolicy` пропускает именно `audio/mpeg` + exact TrackId + проверенный signed grant/Range; Album/Edition metadata nullable. Не путать `StageBAudioEvidence` с patch gate.
5. `ReplacementCatalogueService` показывает metadata-only наличие активной approved версии **без проверки файла и поддерживаемого аудиоформата**. Такая карточка сама по себе не доказывает успешный Resolve. Это существующее поведение, не изменённое в A1-345.

## Что сделано

- Добавлен `server/src/Admin/ResolveReadinessService.php` — только read-only локальная проверка **точного Yandex Track ID** по настоящим таблицам и StorageAdapter, без подписывания URL, без обращения к пользователям и без записи в базу. Возвращает конечные reason codes и три разных результата: `resolve_default`, `range_ready`, `android_a1_ready`. Не возвращает storage_key, URL, токены, IDs аккаунтов.
- В существующий `server/src/Admin/AdminPanel.php`, раздел «Загруженные версии», встроена форма **только для owner**. Никаких вторых админок и новых публичных API. Инспектор показывает: нет трека / approved-active, неоднозначность, missing audio asset, формат M4A, nonlocal storage, пропавший файл, size mismatch, unsupported MIME, MP3 readiness. **Никакого production запроса в этом чате не производилось.**
- Подтверждено различие gain: браузерное `extension/src/player/replacement-player.ts` применяет `gain_db` через Web Audio. В текущем Android A1 FileInfo `NativeFileInfoReplacementPolicy.parseResolve` читает signed audio metadata, но не применяет gain к native MP3 output; в `NativeGrantContract.Grant` усиление не передаётся. Админка теперь прямо говорит, что gain пока **не регулирует Android A1**. Android звук не меняли.
- Изучены `EntitlementService`, `AudioAccessService`, `Application::userAccess`, `Billing/*`, `server/config/app.php`. `FEATURE_BILLING_VIEWS` по коду **только read-only**; маршрут реального user checkout / production webhook provider в `Application.php` не подключён, а пользовательский Resolve, entitlement endpoint и AudioController session check используют `EntitlementService` без включённого `billingEnabled=true`. Платный подписочный grant в работающем user→Resolve→Range пока **не активирован**. Trial/promo — отдельные действующие источники. **Нельзя включать оплату одним UI toggle без полной провайдерской интеграции и отдельного end-to-end CI.**
- Правило длительности ±1,5 с действительно встречается в browser-extension `replacement-controller.ts` / `replacement-player.ts`, но не является gate нативного FileInfo Android A1. Существующее сообщение админки явно говорит про **расширение**; оно не изменялось.

## Проверки

- `server/tests/android-a1-resolve-readiness.php`: SQLite synthetic cases `TRACK_NOT_REGISTERED`, pending, READY MP3, M4A default reject, nonlocal storage, missing file, Range size mismatch, WAV Range-positive/Android-negative, disabled and missing asset. Проверяет, что read-only инспектор не возвращает приватные значения и доступен в UI только owner.
- `server/tests/android-a1-native-identity.php`: регрессия честного Album/Edition и нового gain-warning.
- `.github/workflows/android-a1-native-identity-contract.yml`: добавлены PHP syntax проверки и isolated readiness test без production данных.
- [PHP CI #48595636650](https://github.com/manufact-test/nomusic/actions/runs/48595636650) — **PASS** первого блока; [PHP CI #48595991897](https://github.com/manufact-test/nomusic/actions/runs/48595991897) — **PASS** последней интеграции, включая все прежние identity/Resolve и catalogue tests.

## Что НЕ доказано / ограничения

- Без конкретного exact Track ID из owner TXT и **доступа к актуальной базе и storage production** нельзя назвать точную историческую причину пяти `NOT_FOUND`. Не угадывать по именам песен, не писать реальные идентификаторы/URL/токены в GitHub. Достоверная проверка станет возможна после разрешённого деплоя существующей админки и owner-only проверки текущего Track ID.
- Inspector проверяет текущую запись и локальное состояние при открытии owner UI, **не выполняет signed Resolve HTTP, не проверяет entitlement, токен, реальный Range response или фактический playback**. Label READY — только готовность каталога/файла к запросу.
- Admin code **не деплоен**; неизвестны реальные флаги, данные и файлы production. Billing/payment **не готов считать live** до настроенного provider checkout, verified webhook, инцидентов и end-to-end entitlement session/Range CI.
- Для Android A1 `gain_db` пока информативное поле Resolve, не регулятор native output; не менять замороженный музыкальный маршрут без отдельного согласованного изменения.

## Следующая работа без отката принятого звука

1. Продолжить аудит существующих admin workflows версий, asset consistency, exact approved rows и безопасного owner review; не добавлять публичные raw-diagnostics.
2. Отдельно подготовить **план включения платной подписки через существующие Billing/Entitlement сервисы** с provider readiness, flags, checkout/webhooks и тестами; не включать live оплату без owner authorization.
3. По разрешению владельца деплоить проверенный existing admin backend, после чего владелец сможет сравнить реальные Track ID со статусами на текущих данных. Не искать причину NOT_FOUND по одним TXT агрегатам.
4. Не собирать APK и не переигрывать полный альбом; не удалять физически три APK-excluded кандидата при `retire_proof=false`.
