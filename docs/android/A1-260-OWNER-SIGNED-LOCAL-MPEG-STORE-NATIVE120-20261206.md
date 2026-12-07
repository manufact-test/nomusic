> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# CELIKOM A1 №260 — один проверенный owner-approved MPEG в app-private cache, exact native120 scope

**06.12.2026. Прямое продолжение №255/257/258/259; архитектура №204 и ограничения №229 сохранены.**

## Что реализовано в коде

- `app/.../Native120OwnerApprovedFileStore.java` — новый **пока не подключённый к реальному Android owner source hook** загрузчик/хранилище для одного разрешённого MPEG. Принимает `Native120SourceFirstAdapter.Selected` и его текущую `LiveSelection` с точными оригинальными Track/Album/editionObject/queue/Child/Factory/generation; проверяет независимый grant через `NativeGrantContract`, оригинальные semantic IDs, entitlement, approved, duration, TTL, HTTPS-origin и session `sid`. Placeholder `BETA_*` не признаётся issuer metadata. Любая неподтверждённая selection/source или чужая grant не вызывает транспорт.
- На рабочем потоке получает только **полный** HTTP 200 MPEG без редиректа/компрессии, сверяет Content-Length, MIME, strong SHA256 ETag+version и фактический SHA256 всех байтов; cap 64 MiB. Сохраняет только целый файл после atomic move, изолированное app-private поддерево, process-wide файловый lock, защита от stale/Next/Stop/expiry и очистка неполных файлов. Готовая локальная binding по состоянию selection передаётся существующему `Native120SourceFirstAdapter.SignedAsset`, где на первом open ещё раз проверяется SHA/длина/expiry.
- Отдельный `Native120OwnerApprovedFileStoreTest.java`: отказ wrong Track/Album/edition/SID/owner approval/entitlement/TTL, stale Next во время загрузки, чужой queue, истечение, corrupted/truncated body, неправильный MIME/ETag, второй процесс и отсутствие повторного допуска.
- Расширен `CelikomMode0SourceFirstChild120Test.java`: **полный синтетический путь** verified owner grant → local file materialize → уже существующий exact original Ir8 Child → deferred CC2 Factory → class-backed fB0 → реальные считанные байты тестового локального файла, Next запрещает дальнейшее чтение и смешение. Это единственный синтетический тест, не утверждение звука в оригинальном Yandex.

## Проверка

[GitHub Actions #47648059899](https://github.com/manufact-test/nomusic/actions/runs/47648059899) — **SUCCESS, оба jobs**, source HEAD `daa7b6c5ff56b618b41760765051b045f306006b`:

- `NATIVE120_OWNER_SIGNED_LOCAL_ASSET_STORE_PASS checks=34`
- `NATIVE120_CHROMA_MODE0_FULL_SOURCE_FIRST_JVM=44` (включает file→Factory→decoder-facing bytes)
- остальные class-backed `fB0`, original Factory и `UC2` regression PASS
- `:app:compileDebugJavaWithJavac` Android-owned module PASS, **без сборки APK**.
- Ошибка intermediate CI `47648005637` (один повторно объявленный локальный `File f` в тесте) исправлена и последний CI зелёный. Не использовать FAIL промежуточного коммита как итог.

## Неподтверждённое и следующий кодовый блокер

**Реальный Yandex ALT на HONOR 50 всё ещё НЕ работает.** Класс хранилища пока доступен только как библиотечный компонент. Существующий `NativeOwnerControlPlane.WarmGrant` — разрешённый remote signed URL, **не** `Native120SourceFirstAdapter.SignedAsset` и не вызов `Native120OwnerApprovedFileStore.download()`. В живом `ExitCallsiteWitness` `CelikomMode0SourceFirstChild120` всё ещё вызван с `null Selected/LiveSelection` и возвращает ORIGINAL. Publisher selected issuer AlbumId/editionId, точный current Period/queue **до первого open**, owner-credential grant→one local source identity и seek mapping остаются открыты. Ни одна реализация теста не выдаёт publisher credentials или ID сама.

**Следующий порядок:** только реальные verified issuer/current source/callback → создать `Selected/LiveSelection` с exact Child/Factory/Period/queue → безопасно инициировать worker-only signed file download (через существующий authenticated owner разрешённый запрос), получить local `SignedAsset` → `CelikomMode0SourceFirstChild120`/deferred first-open → seek/Next/Prev native regression → одна APK. Не заполнять ID из backend trial token, названия песни, глобального prefetch и не пробовать подмену без issuer/owner source proof.

**Сохранено:** `SOURCE_FIRST_BATCH_READ_ONLY=true`; исходная BETA87, HOST0/#120, publisher code/signature, owner signer, private branch. Нет новой APK, не менялись Windows/backend/main/OTA/stable, конкурента не пересматривали.
