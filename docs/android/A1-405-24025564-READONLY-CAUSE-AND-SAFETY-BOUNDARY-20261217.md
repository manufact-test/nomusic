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


## 5. Production read-only SQL VERIFIED, 17.12.2026 (supersedes earlier missing-access note)

Using the **already configured GitHub Actions `CELIKOM_HOSTINGER_SSH_KEY` / `CELIKOM_HOSTINGER_KNOWN_HOSTS`**, ran [owner-only purpose SELECT over SSH, workflow #50022326454](https://github.com/manufact-test/nomusic/actions/runs/50022326454), **SUCCESS**. This workflow uses a MySQL `START TRANSACTION READ ONLY`, SELECT, ROLLBACK and no production code/file/database changes. Query returned exactly two rows:

| `service_track_id` | `title` in production | `artist` | `album` | `duration_ms` | `status` | `is_active` | `disabled_at` |
|---|---|---|---|---:|---|---:|---|
| `148475008` | `Кокаин  2025` (**two spaces** between words) | `Не будите спящих` | empty | `226920` | `approved` | `1` | NULL |
| `27323568` | `Сверху видно всё` | `GUF, Tandem Foundation` | `Дома` | `233090` | `approved` | `1` | NULL |

**PROVEN:** both catalogued versions exist and are active APPROVED; owner-reported false NONE cannot be explained by absence of active replacement. Both persisted titles are different from screenshots:
- Android title `Сверху видно всё (feat. TanDem Foundation)` vs SQL title without the suffix, with featured artist stored in `artist`.
- Android title `Кокаин 2025 (Remastered)` in album `Олд клаб` vs SQL `Кокаин  2025` (two spaces), empty album. Edition marker difference and empty DB album mean it is **unsafe to blindly strip `(Remastered)` or ignore album**.
- `226920` coincides with raw diagnostic `corr184/rev23` duration but that **does not uniquely associate rev23 with the screenshot** because the sanitized trace hides identity. Likewise the earlier legacy Yandex evidence for `27323568` is confirmed consistent with the production catalogue row, not with the current exact Android tuple.

**Consequence:** metadata resolver cannot match either owner display title to the stored byte-exact title. The second additionally has an album mismatch. Numeric fallback NONE remains insufficient as proof of absence. A bounded title decomposition for `feat.` with matching featured artist and exact album/duration may be a safe generalizable candidate, **but it does not fix the Remastered+different-album case**, and cannot be shipped as a full solution. To safely resolve differing album/edition with current APIs we still need independently verified edition equivalence / trusted Yandex canonical identity; otherwise proposal of a read-only server identity response requires separate owner permission.

This inspection resolves the **production-access blocker**; no further owner credentials are needed. Do not request the already configured secrets. APK is still not authorized; requirements for missing My Wave `NONE/CTA_S1_U1` and no duplicate submissions remain mandatory.


## 6. Status-only generalized candidate — implementation and regression evidence

**Working client code:** `NativeWindowSongPresence.java` (current branch; no audio/MediaSession/source-grant changes).

- Metadata-first path retained. After raw + NFC/NFD/artist credit orders, it additionally tries removing a trailing `(feat. X)` **only when X is a separately credited artist** in the displayed artist list; original album and duration remain pinned.
- The trailing `(Remastered)` has one **bounded, year-qualified** candidate route: preserve all title text including explicit year, try the title without this suffix, then optional empty legacy catalogue album; for independently verified whitespace differences, try at most three single-boundary double spaces. Every path still calls the same authenticated exact 4-field `version-status-by-metadata`, which requires a unique catalogue ID and ±1500 ms duration. No title-only, no substring SQL search at runtime, no hardcoded production tracks.
- Existing approved/pending, permutations for «Хлоп-Хлоп», refresh and A→B→A guards remain. `refresh()` now rechecks metadata **before** a previous numeric fallback, so a newly indexed track can override a stale `NONE` on refresh.
- Exact numeric fallback after all metadata `NOT_INDEXED` is retained to preserve **true missing My Wave NONE/CTA_S1_U1**. Formal inability to establish provenance of arbitrary numeric MediaSession IDs remains the residual technical risk from §2. Do not claim absolute prevention of every possible alias duplicate without a stronger canonical server identity contract.
- Product audio, source setter, Cipher/FileInfo, MediaSession producer, JS UI, Account/Passport, production server and database are unchanged.

**Read-only production ambiguity audit**: [GitHub Actions #50025270957](https://github.com/manufact-test/nomusic/actions/runs/50025270957) SUCCESS. Exact aggregate: **1539 active APPROVED, 0 PENDING replacements**; among *all stored track rows* with the same artist and ±1500 ms duration as either owner case, exactly **2** rows total — those two approved tracks. Thus these particular candidate tuples are not ambiguous among catalogued near-duration same-artist editions. This is stronger evidence than treating a title substring as an identity.

**Test-only CI**: [GitHub Actions #50025030926](https://github.com/manufact-test/nomusic/actions/runs/50025030926) SUCCESS: Java source state/metadata, actual local HTTP fixture with both verified records → Presence/CTA → embedded JS, retained A1-392/393/396/397, privacy/static gates. Java fixtures explicitly verify `APPROVED/CTA_S0_U0` for both owner examples and `NONE/CTA_S1_U1` for a genuine missing My Wave, plus negative tests for uncredited feature, Live vs Remastered, and non-year remaster. **Fixtures are not owner HONOR 50 runtime proof**.

**Build gate:** wait for Android source compile-only PASS at same source revision, then protected diff check. Do not create a signed owner APK until all gates pass. Even a compiled APK cannot be considered product-accepted until owner verifies both new tracks, My Wave missing, earlier approved and sound on HONOR 50.


## 7. Owner test artifact 24025565 — signed, not product accepted

- **GitHub source commit at build:** `00ed460a2947b1a2dfea2f762ad296c141f5dc09`; same A1-405 working branch.
- **Test-only status contract:** [CI #50040524592](https://github.com/manufact-test/nomusic/actions/runs/50040524592) PASS after fixing both obsolete `24025564` test constants.
- **Android source compile-only:** [CI #50025030874](https://github.com/manufact-test/nomusic/actions/runs/50025030874) PASS with no APK. Code changes from pre-fix baseline were status-only (`NativeWindowSongPresence`) and test fixture contracts; audio code unchanged.
- **Only signed candidate for owner:** [GitHub Actions #50040694419](https://github.com/manufact-test/nomusic/actions/runs/50040694419), PASS, artifact `celikom-a1-405-honor50-apk`, APK versionCode `24025565`, package `pro.celikom.yandex.nativeclonelab`, signer verified, `UPDATE_EXISTING`, product release false, no server DB mutation.
- **APK SHA256:** `4743415e80f99dec682c56ff8e6493e282beda8e738ddafef12dd7d0fcde7bf6`; 72,019,948 bytes. Build provenance, archive integrity and SHA256SUMS cross-checked before delivery.
- No intermediate diagnostic APK produced. Prior failed build attempts had **no artifacts** and arose solely from stale build version assertions; resolved before the successful release candidate.
- **HONOR 50 owner acceptance still PENDING.** Owner must check two catalogue-approved false-NONE cases, true missing My Wave `NONE/CTA_S1_U1`, pending, «Хлоп-Хлоп», «Как в 2010», audio substitution without regression, and no Passport/A1-404 change. Do not mark issue closed based on test-only build alone.
