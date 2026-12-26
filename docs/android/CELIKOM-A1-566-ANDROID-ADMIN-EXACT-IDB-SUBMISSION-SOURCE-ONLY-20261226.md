# CELIKOM A1-566 — Android administrative submissions use exact public ID-B

**Дата:** 26.12.2026. **Ветка:** только `main`. **Режим:** SOURCE-ONLY; никакой APK, versionCode, установки, Stable, OTA, Floki или деплоя.

## Подтверждённая причина

Расширение отправляет `track_id=uploadTargetFromStatus(state).id` при `POST /api/v1/track-requests` и `POST /api/v1/uploads`. Windows использует текущий подтверждённый TrackId для обоих POST. API уже принимает `service=yandex`, `track_id` и метаданные; админка отображает `service_track_id` из записи и формирует `https://music.yandex.ru/track/<ID>`. Исправлять серверный URL-конструктор, менять БД или мигрировать старые записи не требуется для новых заявок.

До A1-566 Android отправлял в оба POST короткий ID-A (`publisherTrackId`), хотя отображаемые название и исполнитель были верны.

## Минимальное изменение Android

- Для каждого **административного отправления** используем уже существующий `NativeIdBCurrentSongIdentity`: exact A1-512 signed Source/DataSource read + A1-513 selected MediaItem для текущих Source/Period/Track/epoch. Асинхронно подтверждаем ID-B на существующем identity handler непосредственно перед отправкой, затем повторно проверяем текущий snapshot, owner epoch и account scope. Никогда не подставляем ID-A.
- Suggest: старые `publisherForAction` / `matchesPublisherForAction` / `canSuggestWindow`, права и прочие ID-A guards сохранены; **только аргумент network POST** меняется на доказанный ID-B.
- Upload: прежняя `chosenMetadata.trackId` остаётся ID-A для существующих action gates и проверки выбранного файла. После отдельного подтверждения ID-B создаётся новая immutable metadata для `customerUpload` с публичным ID-B. Проверки FileInfo, прав, длительности, текущей песни и сетевой загрузки не менялись.
- Если exact ID-B отсутствует или устарел — **никакого POST**, ошибка в интерфейсе, возможность повторить. Кнопки и их разрешения по ID-A от ID-B не зависят. Уже выбранный файл при временном отсутствии ID-B не сбрасывается в WebPanel.
- Аудио/декодер/PCM/Player/Start/Stop/My Wave, ID-A, `NativeOwnerControlPlane`, `NativeCustomerUpload`, production FileInfo, Windows/extension, сервер/API/БД/админка, подписывание и OTA не менялись. A1-563 server-backed информационные статусы и A1-564 TXT decoder forensic остаются как были.

## Проверки и релизная граница

Source-only CI включает Android Java compile (без APK), ID-A/WebPanel/ID-B regressions, JVM tests, protected scope и проверку обоих admin POST. После коммита обязательно проверить фактический результат CI; наличие кода в `main` **не означает проверку на HONOR 50**.

**Public Stable:** 100.31 / 24025659. **Последняя частная HONOR 50:** 100.38 / 24025666. Релиз/подписанная APK/OTA/Floki **не запускались**. Старые admin-заявки с короткими ID автоматически не переписываются: такой перенос потребует отдельной согласованной миграции.

**Следующее действие:** после source-only PASS остановиться. Новую общую тестовую APK (A1-563 + A1-564 + A1-566) — только по прямому разрешению владельца. Старую 100.38 и диагностику первой песни повторно не исследовать.
