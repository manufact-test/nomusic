> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# CELIKOM Android A1 №261 — deferred issuer/queue identity до настоящего #120 first open + безопасный owner MP3

**Дата:** 06.12.2026. **Продолжение №255, №258–260.** Главный №204 и ограничения №229 НЕ менять.

## Устранён второй преждевременный gate: весь issuer-selected proof при возврате Child

№259 позволил дождаться подписанного owner-файла до первого `CC2.if(UC2)`, но `chooseAtOriginalChild` всё ещё требовал уже готовые semantic TrackId/AlbumId/editionId, editionObject и выбранную queue **во время создания Child**. В оригинальном Yandex эти сведения могут ещё не быть доступны: оригинальный setter/track/source/child уже существуют, а текущая queue/issuer identity может быть подтверждена позднее.

Реальное source-only исправление в двух имеющихся классах (НЕ новый плеер, НЕ второй источник):

- `CelikomMode0SourceFirstChild120.chooseDeferredIdentityAtOriginalChild(...)`: после проверки точного оригинального `Ir8/Of6/CC2$a`, исходного Track/Source/generation и callback `sameOriginalSource` может поставить **существующую** deferred Factory **без придуманного AlbumId/editionId и без файла**. До первого open никакого ALT.
- `CelikomOriginalFB0Factory120.prepareDeferredIdentity(...)`: при **первом настоящем DataSource.open** требует `SourceBoundSelected`, в котором source **тот же самый оригинальный object**, Track/Child/Factory/generation точно равны захваченным в исходном Child и полный `Selected` равен заново полученному `LiveSelection.current()`. Подписанный файл и его SHA/MIME/expiry проверяются существующим `approvedSignedAsset`, UC2 map — исходным strict mapper. Несовпадение или исключение → один ORIGINAL; после ALT смешение источников запрещено.
- `sameOriginalSource` оборачивает `LiveSelection` на **все** subsequent read/seek/binding checks: новый Next/Prev или изменившийся setter epoch отменяет ALT даже если сторонний provider повторно выдаст равный `Selected`.
- Существующий `prepare(... Selected...)` сохранён и реализован через тот же `prepareWithFirstOpenResolver`, без смены старых сигнатур. Новый путь — только дополнительный безопасный вариант, когда issuer/queue становятся известны между Child и first open.

**Проверены негативные исходные сценарии:** late valid selection → file ALT bytes; sibling prefetch Source → ORIGINAL; missing issuer proof на первом open → ORIGINAL и не переключается после; Next до first open → ORIGINAL; Next после ALT → IOException без исходных байтов; wrong Track Java ref даже при одинаковых string IDs → ORIGINAL; исключение issuer resolver → ORIGINAL; слабый original setter на Child → исходный Child неизменён.

## Непосредственно исправлен настоящий race загрузчика signed owner-file

В `Native120OwnerApprovedFileStore` отдельный **уникальный in-flight token**, а не только `Selected`/LiveSelection: отменённая загрузка не может занять слот нового скачивания после `invalidate()`, когда retry/replay использует те же Java объекты. Есть deterministic concurrent latch test: две одновременные signed responses с одним selection, old отменён, new допустим; **только new** может опубликовать asset.

Также поддержано обновление истёкшего signed owner-файла **в том же original source**: старый курсор остаётся revoked, новый проверенный grant публикует только один файл. `asDeferredSourceView(originalIssuer)` связывает строго существующий original current selection с владельческим `verifiedSignedAsset`; original selection можно получить ДО скачивания, разрешение на ALT только ПОСЛЕ. Отдельно проверены wrong IDs/SID/owner approval/Next/expiry/tamper.

## Проверки

- [CI №47651597287](https://github.com/manufact-test/nomusic/actions/runs/47651597287) для source commit `374f5b097cc994c3d8d102e4f8959ae3dc6310b3`: `class-backed-120-signed-shape` **SUCCESS**, `NATIVE120_OWNER_SIGNED_LOCAL_ASSET_STORE_PASS checks=47`; `NATIVE120_CHROMA_MODE0_FULL_SOURCE_FIRST_JVM=54`, остальные class-backed fB0/Factory/UC2 negative suites PASS.
- **Компиляция реального собственного Android-модуля:** второй job `native120-owned-module-compile-only` в [CI №47651597287](https://github.com/manufact-test/nomusic/actions/runs/47651597287) тоже **SUCCESS**, `:app:compileDebugJavaWithJavac`. **Оба jobs PASS**, APK не собирали.
- Действительных звуковых ALT open/read на HONOR 50 **нет**, Android publisher runtime/ABI phone тестов нет.

## Текущие настоящие пробелы, без новых гипотез

1. **Production hook `ExitCallsiteWitness` всё ещё вызывает `chooseAtOriginalChild(..., null,null,null,null)`**. Он НЕ поставляет `SourceBoundSelected` даже для нового deferred-identity пути, потому что нет подтверждённого issuer AlbumId/editionId + live current queue/source generation producer. №254 BETA87: `SESSION_1_ID_PROVENANCE=ORIGINAL_CREATOR_KEY`, глобальный `ISSUER_ASYNC_CREATOR_BOUND=ONE` относится не обязательно к выбранному Source. Не выдавать его за issuer proof.
2. **`NativeOwnerControlPlane.WarmGrant` — это signed HTTPS grant, не app-private file**. Самостоятельный `Native120OwnerApprovedFileStore` и его deferred view пока НЕ подключены к аутентифицированному native owner request/hook. Без одного точного producer/source→grant файла преждевременное включение запрещено.
3. **Seek** на другом закодированном MP3: `Native120WholeFileRangeMap` допускает только initial zero-offset whole-file; original byte seek не является local MP3 byte seek. Тесты не делают вид, что mapping доказан.
4. `SOURCE_FIRST_BATCH_READ_ONLY=true`; сохранены signed owner, HOST0/#120, BETA87, main/Windows/backend/OTA/stable. **Не собирать новую owner APK до реального source→file→decoder hook и безопасного первого open**.

**Следующая практическая работа:** в текущем host/owner callback доказать original source setter/Child/queue/Period/generation и независимо issuer semantic IDs до first open, предоставить `SourceBoundSelected` на первом open с `sameOriginalSource` и подписанный app-private owner file. Никаких spoofed AlbumId/edition, title/global prefetch и повторных исследований ChromaSync/подписей. Если доказательства нет — только ORIGINAL. Пользователь просит работать **без постоянных промежуточных отчётов**.
