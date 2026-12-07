> Актуальный порядок A1-285: новое разрешение для каждой приватной тестовой APK не запрашивать; CI и DRAFT выполнять автономно. Старые требования согласования ниже отменены; публичный релиз и изменение подписи по-прежнему запрещены.

# CELIKOM Android A1 №259 — MODE0 late signed grant: Child→deferred Factory→first open, источник остаётся оригинальным без гранта

**06.12.2026. Прямое продолжение №255, №257 и №258.** Исходная точка HEAD `96e9da4a0a09db46383bcafd795b6644e060b0e6`. №204 и №229 неизменны. Все изменения — только экспериментальная Android ветка.

## Конкретный найденный блокер в существующем исходнике

`CelikomOriginalFB0Factory120.prepare(...)` уже откладывал выбор **ORIGINAL или ALT на первый `CC2.if(UC2)`**, чтобы принять разрешённый подписанный файл, который появился после создания Factory, но **до первого открытия**. Однако `CelikomMode0SourceFirstChild120.chooseAtOriginalChild(...)` раньше требовал `live.verifiedSignedAsset(selected)` + SHA/expiry **во время возврата исходного Child** — раньше, чем проходит поздняя асинхронная доставка. Поэтому настоящий late grant не мог пройти Mode0 путь даже при его приходе до `open()`; это была логическая несовместимость двух уже существующих этапов, а не ещё одна проблема поиска issuer ID.

**Исправлено:** Mode0 строит сохранённый `Ir8` только при exact original Child/Factory/Of6 + full `Selected`/live selection same generation и строгом signed `UC2` ABI. **Не требует `SignedAsset` на Child-return**. Вместо этого уже существующая class-backed Factory вызывает `verifiedSignedAsset` только при **первом настоящем DataSource.open**. Тогда SHA/length/MIME/expiry/current identity повторно проверяются, и ровно одна из двух ветвей навсегда закрепляется за этим DataSource. После первого выбора ORIGINAL поздний файл не может перевести decoder в ALT; после выбора ALT не допускается fallback к original bytes при seek/read failures. Неподтверждённая selection или ABI shape → исходный Child без изменения.

### Реальные отрицательные проверки

В `CelikomMode0SourceFirstChild120Test` расширен synthetic original `CC2` source, чтобы доказать не только ALT happy-path, но и **оригинальные байты**:
- грант отсутствует на Child-return, появляется до первого open → тот же rebuilt Child и ALT local bytes, original Factory не вызвана;
- гранта нет при первом open → вся оригинальная запись, один original Factory; грант после open → остаётся ORIGINAL;
- invalid SHA, expiry, удалённый файл → Child только staged, первый open возвращает целиком ORIGINAL; никакого ложного ALT;
- Next / другой Album Java object после Child, но до first open → ORIGINAL;
- неверный `Of6`, unknown selected, отсутствующий exact `UC2` контракт → original Child;
- валидный signed proof + стабильная selection → одобренные local bytes; source-only тест не является real Yandex playback.

**JVM CI** [#47646972796](https://github.com/manufact-test/nomusic/actions/runs/47646972796) PASS; новая CI компиляция `#120` Android-owned module проверена отдельно: [#47647053596](https://github.com/manufact-test/nomusic/actions/runs/47647053596) PASS **обоих jobs** (JVM и `:app:compileDebugJavaWithJavac`, `BUILD SUCCESSFUL`). Без сборки/подписи APK, без изменения publisher DEX.

## Что осталось и почему звука пока нет

1. **Самая важная live gap:** в `ExitCallsiteWitness` реальный mode0 hook вызывает staged coordinator с `null` в `Selected/LiveSelection/ranges/URI`, возвращает original `Ir8`. Нет правдивого producer, который даст одновременно selected Track/real Album/**editionObject**/queue/Child/Factory/generation и независимую issuer identity/доказанную approval привязку. Текущий `NativeSourceBatchTrace.exactCurrentTargetTrackAlbumForSource` требует уже успешный original open/read, поэтому **его нельзя использовать для допуска до first open** — доказательство ретроспективное.
2. **Подготовленный signed MPEG ≠ локальный файл:** `NativeOwnerControlPlane.WarmGrant` хранит подписанный HTTPS grant и `verifiedRange`; оно НЕ вызывает `NativeAuthorizedLocalAssetStore.materialize` и не создаёт app-private `Native120SourceFirstAdapter.SignedAsset`. Существующий store в первую очередь использует `#170` `NativeCurrentSourceIdentityWitness.SelectedSourceProof`; его нельзя считать готовой `#120` live provenance без отдельного проверенного адаптера.
3. **Смещения/seek:** `Native120WholeFileRangeMap` допускает только zero-position, whole unbounded source. Без mapping original->local encoded offsets произвольный seek остаётся NO-GO.
4. **Read-only не меняли**: `SOURCE_FIRST_BATCH_READ_ONLY=true`; нет `GRANT_ADMITTED`, `DATASOURCE_ARMED`, реальных `ALT AUDIO_OPEN/READ`. HOST0, issuer/owner signing и BETA87 не затронуты.

**Следующий технический шаг в №255.2–4:** создать на существующих source-first/live Owner hooks достоверный pre-open producer exact current selection и одну безопасную материализацию подписанного owner-файла, **не подменяя** издательские AlbumId/editionId локальными пробными токенами. Только после проверки такого producer подать `Selected/LiveSelection` в действующий `CelikomMode0SourceFirstChild120`. Если source/queue нельзя засвидетельствовать ДО первого open — честно NO-GO, не придумывать ID и не собирать диагностическую BETA.

**Не делали:** новый host, подписи, ChromaSync audit, Windows/OTA/backend/main/stable, owner APK, PCM-плеер. Результат №259 — исправление реального причинного разрыва и Android source-build proof, **не** акустическая подмена.
