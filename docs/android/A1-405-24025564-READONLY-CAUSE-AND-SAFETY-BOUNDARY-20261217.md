# CELIKOM A1-405 — 24025564: read-only проверка причины и границы безопасного исправления

**Дата:** 17.12.2026  
**Рабочая ветка:** `experiment/android-a1-405-combined-owner-honor50-20261214`  
**HEAD исходников при проверке:** `ad6d69bc7da3c42357ae4423eda598e454042ec9`  
**Статус:** P0 OWNER FAIL; общий фикс **НЕ доказан и НЕ выпущен**. Это уточнение к [актуальному ТЗ](A1-405-NEXT-CHAT-HANDOFF-20261217.md), не замена acceptance.

## 1. Проверено по актуальным исходникам и raw diagnostics

- `NativeWindowSongPresence.observe` (примерно строки 81–123): source-bound Publisher ID имеет приоритет; иначе точный четырёхпольный metadata lookup.
- `metadataStatusPaths/resolveMetadata` (273–437): raw, NFC/NFD/whitespace, перестановки 2–3 разных comma-separated артистов; title/album/duration зафиксированы, специальные суффиксы title не разбираются. Доказанное исправление «Хлоп-Хлоп» сохраняется.
- `applyMetadata` (238–271): после `unknown/not_indexed` принимается синтаксически числовой `NativeYandexTrackLink.trackId(songId)` как `currentTrackFallbackId`, затем выполняется exact `version-status`. У `trackId()` нет проверки происхождения/canonical-ID.
- `applyExact` (220–236): корректный ответ `none` принимается без проверки того, что fallback-ID соответствует показанному title/artist/album/duration.
- `publisherForStatus` (171–176) отдаёт fallback как ID для status и actions; `NativeCelikomWebPanel.publisherForAction` / `matchesPublisherForAction` (около 420–444), `canSuggestWindow` (541–567) и реальные suggest/upload guards (737–792, 817–945) проверяют revision/ownerEpoch/current song и grant, но **не доказывают canonical происхождение fallback-ID**. Это реальная точка допуска действия.
- `refresh()` (133–150) при наличии `currentTrackFallbackId` обращается сразу к exact-ID; metadata-first запрос при повторной проверке пропускается. Это объясняет возможность повторения прежнего результата, но не доказывает конкретное издание песни.
- `TrackUploadStatusService.resolveMetadata`: SQL сравнивает `HEX(title/artist/album)` и duration ±1500 ms, допускает только одну строку; 0 → `unknown/not_indexed`, 2+ → `unknown/ambiguous`. `state(service,id)` проверяет approved active / pending только по данному `service_track_id`.
- `TrackRequestService::submit` и `UploadService::upload/existingTrackUpload` защищают от дублей по **переданному** track ID. Это не глобальная проверка других редакций/алиасов.
- Raw `CELIKOM-A1-Diagnostics-1797498458839.txt`: `corr184/rev23/duration226920` → `NOT_INDEXED` → exact fallback `NONE` → `CTA_S1_U1`, повтор при refresh. `METADATA_FIELD_AUDIT=K42498648_T0_A0_L0_D0_E0` в той же ревизии сравнивает *только* с контрольной «Хлоп-Хлоп», поэтому не идентифицирует новую песню. Экспорт потерял 2242 события; название/id rev23 не выводить догадкой.
- Owner сообщает два собственных ложных NONE: «Сверху видно всё (feat. TanDem Foundation)» / GUF, Tandem Foundation / «Моя волна» и «Кокаин 2025 (Remastered)» / Не будите спящих / «Олд клаб». **Существование активных replacement строк для конкретных service_track_id пока не проверено SQL.**

### Независимая старая Yandex-улика — только для последующей сверки

В старом локальном логе каталога Яндекс Музыки от 06.11.2026 для альбома «Дома» встречался Yandex catalogueTrackId `27323568`, title `Сверху видно всё`, version `feat. TanDem Foundation`, displayTitle `Сверху видно всё (feat. TanDem Foundation)`, artist `GUF, Tandem Foundation`, duration `233090` ms. **Это не запись production CELIKOM, не доказательство совпадения с owner My Wave и не ID для hardcoded фикса.** В частности, `226920` ms из rev23 нельзя присваивать этой песне. Для второго нового кейса проверенного legacy ID нет.

## 2. Формальное ограничение текущих API/identity

При **одинаковой доступной цепочке наблюдений** `metadata NOT_INDEXED` → `numeric fallback ID=X` → `version-status(X)=NONE` допустимы два разных фактических мира:

1. Песня действительно отсутствует, `X` является её canonical service_track_id: обязательный результат `NONE/CTA_S1_U1`.
2. В каталоге есть активная версия под `Y≠X`, но Android tuple не совпал по exact metadata (alias, издание, длительность, написание, раздельный version field), поэтому `X` дал `NONE`: обязательный результат `APPROVED/CTA_S0_U0` для исходной песни.

Текущие ответы API не различают эти миры. Проверка numeric regex, свежей revision и ownerEpoch не добавляет сведений о `X=Y`. Следовательно, **нельзя одновременно гарантировать доступные CTA для всех настоящих missing My Wave и закрытие CTA для всех ложных fallback NONE** только переименованием UNKNOWN, перестановками без реальной проверки или глобальной блокировкой. Нужен **авторитетный identity/canonical mapping либо серверный read-only ответ о сопоставлении edition/aliases с уникальностью**, или подтверждённая provenance ID. Эти данные пока не установлены.

Отсюда: никакой runtime патч, который просто считает `NONE` надёжным или, наоборот, глобально отключает fallback, не допускается как завершённое исправление. Нельзя объявлять баг закрытым.

## 3. Необходимая read-only сверка, без production-записей

Нужны **реальные** записи `tracks` и их `track_replacements` для двух owner-композиций; выполнить авторизованным read-only PDO/SQL доступом, без изменения схемы, файлов, API или БД:

```sql
SELECT t.service_track_id, t.title, t.artist, t.album, t.duration_ms,
       r.status, r.is_active, r.disabled_at
FROM tracks AS t
LEFT JOIN track_replacements AS r ON r.track_id = t.id
WHERE t.service = 'yandex'
  AND (
       (t.title LIKE '%Сверху видно%' AND t.artist LIKE '%GUF%')
       OR
       (t.artist LIKE '%Не будите спящих%'
         AND (t.title LIKE '%Кокаин%' OR t.album LIKE '%Олд клаб%'))
      )
ORDER BY t.service_track_id, r.id;
```

`LIKE` здесь **только отбор для ручной проверки**, не matching-алгоритм. Проверить все edition/album варианты, активность/disabled_at и pending. Сохранить точные байтовые значения отдельно в закрытой owner-среде. Сопоставить со **строго той же ревизией** Android tuple и provenance `song.id`, не смешивая rev23 с другим скриншотом. Если подходящих строк нет — проверить alternate catalogue aliases только чтением и не объявлять APPROVED по словам/старому Yandex логу.

Без производственного read-only доступа в данном сеансе ни одно из этих SQL значений **не получено**, поэтому конкретная причина двух owner кейсов пока не доказана. Не выдумывать ID или статус.

## 4. Когда разрешена реализация

После доказанного расхождения выбрать минимальный **общий** способ сопоставления через существующие provider/API с контролем album/edition/duration, уникальности/конфликта и canonical identity; если это невозможно на существующем контракте, предложить серверное изменение **отдельно на согласование**, не внедрять его самовольно.

Обязательные регрессии: «Хлоп-Хлоп» обоих artist order, «Как в 2010», оба новых кейса по подтверждённым каталожным строкам, другая APPROVED/PENDING, реальная missing My Wave с `NONE/CTA_S1_U1`, wrong numeric fallback `NONE`, ambiguous/2 editions, feat/Remastered без слепого удаления, A→B→A, refresh, ownerEpoch/logout, 401/429/5xx/network, все action guards, JS/HTTP/Java, A1-392/393/396/397, protected diff и Android source compile.

**На момент документа:** нет изменений аудио, FileInfo, Cipher, MediaSession producer, JS UI, Account/Passport, production server/DB, status runtime или APK. APK 24025564 не принята; аудио baseline 24025560 остаётся frozen. Новую APK до разрешения P0 и всех PASS **не выпускать**.
