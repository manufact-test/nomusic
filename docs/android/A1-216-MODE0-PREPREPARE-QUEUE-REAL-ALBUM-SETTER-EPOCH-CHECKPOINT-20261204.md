# CELIKOM Android A1 — №216: продолжение существующей #120 mode0 линии. План №204 НЕ МЕНЯТЬ

**04.12.2026. Только ветка** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`, репозиторий `manufact-test/nomusic`.
Это прямое продолжение №215, №214, №212 и №204. Рабочая основа **#120/BETA75**, не #170. Никаких иных плееров, PCM/AudioTrack, изменений `main`/backend/Windows/OTA/stable, личных данных, оригинального клиента или архивов.

## 1. Что теперь реально сделано в исходниках

**Коммит `7a006854fa8aa46b01f0cc417ed62984b284dc1f`.** В старый `NativeRendererStreamEvidence` добавлен read-only `classifyMode0CurrentOriginalPeriodBeforePrepare(originalPeriod, originalSource)`. В старом `ExitCallsiteWitness` он вызван из **существующего** `mode0OriginalPrepareObserver` при настоящем `Lo96` до исходного vendor `prepare`. Совпадение допустимо только для уже привязанного реального `SLOT_B`, текущего `PlaybackInfo PeriodID` (UID и два index-поля), и **точно того же** экземпляра `Lo96` и source. Все промежуточные указатели перечитываются после проверки, sibling prefetch с совпадающим source отсекается; новые значения результата только категориальные и приватные. Если на этом раннем этапе holder ещё не attached, возвращается `NO_LIVE_SLOT`; это **не** основание для выбора другого child. Test `testMode0CurrentQueueAtOriginalPrePrepareIsNotPrefetch` проверяет уже-attached / no slot / sibling / Next / source rebind. JVM CI `#47388042296` SUCCESS; Android module CI `#47388042344` SUCCESS.

**Коммит `40b4f551b59f034ba2a0206164fcd4189395add0`.** В `StageBAudioEvidence.classifyMode0OriginalSetterAtChild` исправлено недостижимое условие: реальный Album, **независимо обнаруженный** через original `Track`/Flow/descriptor, никогда нельзя требовать в успешном setter-tuple `Track+realAlbum+Source`, если фактический original setter сохранил там **wrapper token**. Теперь проверяется именно успешный `Track+wrapperToken+Source` в token-route, но без присвоения token статуса Album. Если видны независимый real Album + token original setter, это только `REAL_ALBUM_CONSTRUCTOR_WITH_SETTER_TOKEN_NO_EDITION_QUEUE` — не publisher albumId, editionId, queue или S02/S08. Второй realAlbum setter с тем же source отвергается как неоднозначный. Добавлен реальный Java fail-closed fixture `testMode0TokenSetterRequiresIndependentRealAlbum` в существующий Python/JDK тестовый harness. JVM CI `#47388605671` SUCCESS. **Никакой audio swap не разблокирован.**

**Продолжение после этих двух коммитов в том же checkpoint:** привязка успешного original setter к **тому же setter generation** (не только к Track/Album/Source, которые могли повториться после Next/replay). В `NativeSourceBatchTrace` добавлен `hasExactSuccessfulTupleInSetterGeneration(generation,wrapper,track,album,source)`; ранний mode0 child требует такой же конкретный source epoch, а harness проверяет stale epoch, неверный wrapper и смешанные Album/token epochs. Работает только для оригинальной пятикомпонентной пары native setter, не создаёт право на alternate.

## 2. Незакрытые доказательства: НЕ обманывать статус

- Оригинальный **publisher albumId и editionId**, не wrapper-token и не подписанный идентификатор CELIKOM backend, ещё не подтверждены на `#120`.
- **Текущая выбранная очередь до открытия**: read-only `SLOT_B/PeriodID` observer может отвечать `NO_LIVE_SLOT` до attach; нельзя превращать поздний renderer `S08` в разрешение на раннюю подмену.
- **S02/S08**, publisher semantic triple, owner-approved asset и один однозначный original Ir8/Factory/DataSource → реальный альтернативный `open/read` **в активном штатном декодере** пока не подтверждены. Исходный original `open/read` не равен alternate.
- `SOURCE_FIRST_BATCH_READ_ONLY=true`; `CelikomMode0SourceFirstChild120` всё ещё безопасно возвращает original из-за отсутствующих обязательных live source/edition/queue/asset свидетельств. **Единая рабочая APK с подменой пока НЕ ГОТОВА.**
- Учитывать, что ранее запущенный host BETA75 исторически использовал LSPatch signature bypass. Его запуск нельзя выдавать за допустимую релизную модель; не повторять старые startup/clone/DEX исследования без новой гипотезы.

## 3. Проверки CI, которые нужно отличать друг от друга

- JVM и Android module для `7a006854` — success (выше).
- JVM для `40b4f551` — success `#47388605671`. Текущие Android/native CI следует проверять по **фактическому HEAD**, а не объявлять успех заранее.
- `#47388042270` (standalone clone differential на `7a006854`) завершился FAILURE **на этапе Boot fresh native ARM64 plus ARMv7 Android13 guest** с категорией `CONTAINER_ARM_ANDROID_TWO_CLEAN_BOOT_ATTEMPTS_FAILED`, это не ошибка сборки нашего Java-кода.
- Старые native `#47368739746`, `#47368739747` и `#47384312071` завершились success, но не были демонстрацией альтернативного звука.

## 4. Точное продолжение (только №204)

Продолжать **в существующем hook `#120`**. Доказать original publisher albumId+editionId на *том же* Track+real Album+Source+generation, отмести wrapper token и многодетный prefetch. Разрешать selection только с подтверждённым текущим queue, S02/S08 и тем же original `Ir8`/Factory/DataSource перед самим open. Затем привязать уже staged original `CelikomMode0SourceFirstChild120`/local `fB0` к утверждённому audio asset в штатном декодере и установить **реальный альтернативный** `open/read` на устройстве. До этого — only-original, fail-closed. Никакого нового плана, повторного #170 и отдельного плеера.

**Полная главная спецификация:** `A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`; передача №215, №212 и исходный `NEXT-CHAT.md`.
