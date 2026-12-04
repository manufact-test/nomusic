# A1 №230 — BETA76 #120: выполнение №229, classloader и first-open (05.12.2026)

> Это **только запись выполненных изменений и проверок**. Главный утверждённый план — [№204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md), приоритетная передача — [№229](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md). Никакого нового плана, архитектуры, host или подписи.

## Исходные подтверждённые условия

- BETA76 исходного коммита `73c3ed3a` установлена и работает на HONOR 50 Android 13: UI, логин, оригинальная музыка, mode 0/1/2, оригинальный Exo open/read.
- **Альтернативный звук «Как в 2010-м» не подтверждён и не воспроизводится.**
- Анализ `CELIKOM-A1-Diagnostics-1796417457222.txt` и №228: `MODE0_OWN_CLASS_PUBLISHER_CLASS_MISSING`, `MODE0_OWN_CLASS_PUBLISHER_LINKAGE_ERROR`, `REAL_TRACK_ALBUM_CONSTRUCTOR_MISSING`, `MODE0_FIRST_OPEN_NO_EXACT_PREPREPARE_DATASOURCE`.
- Конструктор Album наблюдался у других Track: `TRACK_ALBUM_CONSTRUCTOR_LINK=MANY` **не доказывает** Album у текущего Track. `FLOW_TRACK_ALBUM_LINK=ONE` также не разрешает придумывать AlbumId.
- `SOURCE_BATCH_READ_ONLY=ONE`, `DEFERRED_ARM_ENTER=NONE`, `DEFERRED_ARM_ACCEPTED=NONE`. Отказ arm **ожидается**, это не основание снимать read-only gate.

## Реально изменено в Android-ветке

1. `edc6a47c`: для существующего `Native120Mode0Ir8ChildBridge.inspectPackagedSourceAbi` введён поэтапный **read-only** runtime verdict: identity классов `CC2/UC2/fB0/CC2$a` между host/module loader; OWN load → init → hierarchy → exact method ABI; тип `LinkageError` и категория первого отказа. Никаких объектов Factory/MP3, исключений с приватными путями или переключения аудио. Различаются `ClassNotFoundException`, `NoClassDefFoundError`, `VerifyError`, initializer error и split classloader.
2. `a0fc1383`: реальные synthetic #120 JVM проверки позитивного одного loader, отсутствия `CC2` в модульном loader и verifier error, не зависящие от телефона.
3. `8f41b31c` + `683f6aaf`: в существующем `NativeEarlySourceLifecycleBridge` и на фактическом первом `RetryingBalancingDataSource.if(UC2)` добавлен **только диагностический** enum `AUDIO_CHROMA120_MODE0_FIRST_OPEN_MISSING_REASON`. Он различает отсутствие оригинального Period, смену epoch/Track/Album/Source, повторный prepare, DataSource, ещё не созданный до prepare, слабую ссылку и другой DataSource на первом open. Прежний `AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN` и отказ arm оставлены без изменений.
4. `0bb76887`: актуализированы регрессионные CI-маркеры с давно снятой BETA75 на настоящую BETA76; прежняя CI-проверка ломалась на устаревшем текстовом assert, не на Java-коде.
5. `67c780e3`: добавлены JVM-regressions original period→DataSource первого open: exact, другой DataSource, Next epoch, повторный prepare.
   
## Подтверждённые проверки

- Signed-shape #120 class-backed JVM workflow #47425209934: **SUCCESS** (после изменений).
- Exact native renderer observer JVM #47425965725: **SUCCESS**; после теста `67c780e3` workflow #47426111802: **SUCCESS**.
- Native BETA76 HOST0 workflow, запущенный push: #47426111929 **на момент записи ещё выполняется**. Не считать APK собранной или звук проверенным до завершения.
- Старый failed #47425719697 объяснён устаревшим assert `NAV_V75_Y2025_PINNED_OWNER_DIAGNOSTICS` в workflow. Обновлён на настоящий `NAV_V76_Y2025_HOST0_NATIVE_INTEGRATION`, CI после обновления зелёный.

## Что НЕ сделано / критерий продолжения

- Не устранена runtime classloader/linkage в владельческой APK: **новые verdict требуют реального отчёта после обновления APK**; при проверке кода без телефона нельзя угадать фактический loader exception и менять ABI наугад.
- Не восстановлена проверенная идентичность выбранного Track + независимого настоящего Album + publisher AlbumId/editionId + queue + original Child + original Factory + exact period/DataSource.
- Не активирован approved source-first ALT read через штатный декодер. **Подмену нельзя считать работающей**.
- Вся диагностика строго fail-closed. Никакого нового подписания, LSPatch, #170 host, второго плеера, main, Windows, backend, OTA или stable.
- В следующем реальном owner test искать `AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI` с уточнённым `_AT_` и `AUDIO_CHROMA120_MODE0_FIRST_OPEN_MISSING_REASON`, затем исправлять **конкретно обнаруженную несовместимость** исходных классов и original период/источник по №204/229. Не перепрыгивать к снятию защиты на основе одной диагностики.


## Дополнение 05.12 — BETA77 source-first ABI/first-open (пока без подтверждённой альтернативы)

**Основа строго прежняя:** #120/BETA76 owner-confirmed HOST0, свой ключ, существующий LSPatch2 host. Никаких изменений main, Windows, backend, OTA, подписей, original publisher, #170 базы.

- В точном оригинальном `Ir8` donor теперь выдаётся безопасный reason: несоответствие фактического возвращённого класса, null constructor Factory, другой `Of6`, отсутствие/двойной тип поля. Сохранены предыдущие `inspectOriginalChild` fail-closed решения и original `chain.proceed()`.
- Startup `AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI_STARTUP` сравнивает только идентичность оригинальных классов `CC2/UC2/fB0/CC2$a` в host/module classloader. **Не загружает собственные классы даже через initialize=false**; их упаковка и DEX ABI проверяются отдельно в CI, runtime linker/initializers — только на оригинальном mode0 callback. Полная `inspectPackagedSourceAbi` сохраняется только на original mode0.
- Реальный источник потери original preprepare DataSource теперь категоризируется на actual Exo first open, проверка правильного `originalPeriod` и отказ arm не ослаблены.
- Добавлен независимый CI-верификатор **собранного DEX** `ci/a1_own_mode0_packaged_dex_abi.py`: проверяет в own module DEX пакеты `CelikomLocalFB0DataSource120`, `CelikomOriginalFB0Factory120`, `CelikomMode0SourceFirstChild120`, точные `CC2.if/read/close/new/for` сигнатуры и отсутствие compileOnly publisher определений, не анализируя/изменяя чужие APK. Три уже существующие Gradle-сборки модуля проверяются одинаково.
- Сохранена BETA77 диагностическая метка и имя будущего приватного файла `CELIKOM-A1-BETA77-HOST0-Y2025-HONOR50-20261205.apk`; доставка только после штатного native ARM13 и собственного постоянного signer.
- JVM signed-shape #120 [run 47427659729](https://github.com/manufact-test/nomusic/actions/runs/47427659729) SUCCESS. JVM renderer [run 47427975245](https://github.com/manufact-test/nomusic/actions/runs/47427975245) SUCCESS. Для полного native/D8 owner gate [run 47428966836](https://github.com/manufact-test/nomusic/actions/runs/47428966836) **результат на момент дополнения ещё не подтверждён**.
- Архив BETA76 остаётся эталоном запуска на HONOR. Никакой BETA77 нельзя объявлять работающей с альтернативой до реального `ALT open/read>0` в одном оригинальном decoder и личного подтверждения владельца.

Открытые блокеры без выдуманной диагностики: подлинный owner runtime classloader/linkage; выбранные original Track/настоящий AlbumId/edition/queue/Ir8/Factory; exact PeriodID→unopened DataSource; включение разрешённой версии только после всех этих доказательств, с guard `SOURCE_FIRST_BATCH_READ_ONLY=true` до этого.

## Уточнение source-first #120: сохранение исходного Child до позднего Album/Flow

На HONOR BETA76 зарегистрированы original child hook и Child setter, но `REAL_TRACK_ALBUM_CONSTRUCTOR_MISSING` на раннем mode0; при этом в общей диагностике есть независимые Track Album constructor и поздний Flow. Ранний `rememberOriginalMode0ChildForLaterCurrentRead` до изменения полностью забывал исходный Child, если его Album/Flow ещё не связаны. В рабочем `StageBAudioEvidence` теперь сохраняется **только строго аутентифицированный исходный Ir8-child snapshot** в существующем weak ledger при подтверждённых original coroutine+Of6+wrapper-token+Track+source+descriptor+setter generation+Factory. Появляется статус `MODE0_BIRTH_PENDING_REAL_ALBUM_FLOW_READ_ONLY`. Это ещё не положительная выбранная песня: на `MediaPeriod.prepare`, current Timeline и позднем original SLOT_B read **по-прежнему обязательно независимо доказывается real Track Album+Flow**, Factory, original period и тот же epoch; альтернативный source не выбирается, `SOURCE_FIRST_BATCH_READ_ONLY=true`. Если source/child/descriptor конфликтует — исходный звук остаётся штатным.

Синтетическая Stage B Java-регрессия для рождения до original Flow, последующей Flow-привязки, неаттестованного Album и Next epoch добавлена; [CI #47430319902](https://github.com/manufact-test/nomusic/actions/runs/47430319902) **SUCCESS**. Полный нативный BETA77 host-gate для новых правок проверять отдельно: положительный JVM тест и DEX упаковка не доказывают ALT open/read или воспроизведение на HONOR.

## Подтверждение после полного BETA77 ARM13 CI (run #47430585670)

- Workflow [#47430585670](https://github.com/manufact-test/nomusic/actions/runs/47430585670) **SUCCESS**: собственный финальный D8 ABI verifier печатал `NATIVE120_OWN_F_B0_PACKAGED_DEX_METHOD_ABI_PASS_NO_PUBLISHER_PATCH` после всех трёх сборок модуля; Java/подпись/native guest gating зелёные. Это НЕ подтверждение музыки.
- В реальном Android 13 native test **получен конкретный ответ** нового bounded startup probe: `mode0_packaged_source_startup=MODE0_STARTUP_CLASS_MISSING_AT_MODULE_CC2`. Он означает: в текущем именно **модульном** class loader через `Class.forName("CC2", false, ownModuleLoader)` не находится оригинальный publisher `CC2`, хотя тот загружался через original host loader. Следовательно, собственный `CelikomLocalFB0DataSource120 extends fB0` нельзя пока безопасно подключить к оригинальному `CC2/fB0` через этот модульный loader. **Собственный DEX правильный, но linker/class loader между host и модулем несовместим.** Это подтверждено CI-пробой на эмуляторе, а не ещё владельческим runtime mode0-звуком.
- Нельзя «чинить» это принудительным игнорированием проверки, простой сменой `Class.forName` и выдуманным cast или утверждать `MODE0_OWN_CLASS_BACKED_SOURCE_INITIALIZED`: это классический `NoClassDefFoundError` при первом реальном использовании собственных классов. Сохранять оригинальный Exo/DataSource hook path и строго fail-closed; возможность корректного доступа к #120 publisher class identity требует доказательства на том же загруженном Class loader, а не только совпадения имени.
- Сборка `CELIKOM-A1-BETA77-HOST0-Y2025-HONOR50-20261205.apk` **создана, подписана постоянным owner signer и доставлена в приватный черновик** [release `celikom-a1-owner-47430585670-1`](https://github.com/manufact-test/nomusic/releases/tag/untagged-b4968835c484e756f06a). Размер 71 765 996 байт; SHA256 из CI: `8188e202d6f35a08f80c8361d68ba6681baec19233b6b3de81c6741881033b23`; дата завершения 2026-12-04T21:50:24Z. Черновик НЕ public release; `target=main` в конверте **только метаданные доставки**, исходный код на рабочей Android-ветке. Запрещены авто-публикация stable/OTA и любое заявление о работающей ALT без HONOR.
- На очередной фактической проверке владельцем искать `AUDIO_CHROMA120_MODE0_ORIGINAL_CHILD_ABI_REASON`, `AUDIO_CHROMA120_MODE0_ORIGINAL_BIRTH`, `AUDIO_CHROMA120_MODE0_SETTER_CHILD_JOIN`, `AUDIO_CHROMA120_MODE0_FIRST_OPEN_MISSING_REASON`. Если runtime подтверждает `MODULE_CC2` missing, дальнейшая работа по API signer ничего не решит: класс нужно определять/использовать с совместимым publisher-defining loader. Пока source-first read-only и оригинальный звук сохраняются.
