# A1-462 — вариант №3, bounded cold-restart safety gate: NO-GO без APK (19.12.2026)

**Verdict:** `STATIC SAFETY GATE = NO-GO / RUNTIME NOT TESTED`. Это не доказательство принципиальной невозможности Android cold restart, а конкретное отсутствие безопасной, исполнимой и верифицируемой реализации **в текущей GOLDEN-архитектуре**. Не продолжать автоматически к shadow-ready, runtime-патчу или APK. Ни одно аудиоизменение не выполнено.

## Исходный baseline и защита

- Ветка эксперимента: `experiment/android-a1-controlled-cold-restart-20261219`, создана **строго** от `09d8a1e3c445b060bcab94e392a094c506823627`, GOLDEN 24025588.
- Git compare `GOLDEN → integration/android-a1-main-app-fixes-20261219`: **identical (0 commits / 0 files)**; `GOLDEN → recovery/android-a1-v24025588-golden-source-20261219`: **identical**.
- Основная integration, immutable recovery, private GOLDEN ZIP, rejected 24025589, оригинальный publisher binary, signer и backend **не изменены**.
- Учтены A1-461, A1-457–460, архивный A1-456, A1-438, A1-405 prefetch audit, прошлые A1-439–441 и A1-459 owner FAIL. Никаких повторов старых Exo/reselect/PCM опытов.

## Что реально проверено — конкретный код pinned GOLDEN

1. **Форма host APK.** `exit-callsite-witness-module/app/src/main/AndroidManifest.xml` содержит только `application`, **ни одного** `activity/service/provider/receiver`. Это manifest вложенного модуля, а не AndroidManifest приложения-клона. Нельзя зарегистрировать видимую helper/trampoline Activity простым добавлением класса внутрь этого nested-модуля.
2. **Способ упаковки.** `ci/owner_2025_lspatch2_namespaced_clone_arm13.py` помещает owner module в `assets/lspatch/modules/*.apk`, отдельно перестраивает *наружный* host manifest ради package/authority/version и явно отклоняет изменения native/Dex payload (`NAMESPACED_DEX_OR_NATIVE_LIB_CHANGED`). В коде нет проверенного способа зарегистрировать и загрузить новый Android host component из nested module. Встраивание отдельной trampoline Activity или service потребовало бы новой host manifest + host class-loading/DEX packaging схемы и изменения/повторной аттестации защит сборки. Не подменять отсутствие этой поддержки предположением, что Android автоматически увидит Activity из LSPatch module.
3. **Действующий процессный gate.** `ExitCallsiteWitness.arm()` разрешает main hook только при совпадении `Application.getProcessName()` с package; `armPassport()` отдельно наблюдает Passport. Существующая регистрация `Process.killProcess()` в этих местах — **read-only observer**, не сервис автономного восстановления. Нет собственного `RestartTrampolineActivity`/`ColdRestartCoordinator`.
4. **Неполная карта живого player process.** Старый подписанный ARM13 audit (`ANDROID-A1-HELPER-SERVICE-LIFECYCLE-20261112.md`) показал **32 service** и самостоятельный auxiliary Metrica process; другой audit показал default process у MAIN Activity. Эти данные **не удостоверяют**, в каком именно процессе находится весь playback/MediaSession именно в текущем GOLDEN на HONOR 50 и какие процессы после точечного kill остаются живы. Нет гарантии полного cold reset.
5. **Нужен foreground launch.** `android.os.Process.killProcess(pid)` может завершить свои UID/PID при обычных kernel restrictions, но это **не API “перезапустить приложение и восстановить очередь”**. Android ограничивает background Activity launches; при убийстве единственной видимой Activity фоновой service нельзя доверить гарантированное мгновенное открытие нового экрана. Без заранее **загруженной и видимой** собственной helper Activity/полностью проверенного launcher handoff схема непредсказуема.
6. **Политика CELIKOM после process death.** `NativeOwnerControlPlane.enabled` — `volatile boolean` в оперативной памяти. `stop()` инкрементирует epoch, уничтожает warm grants и выключает bridge; `warmFileInfoGrantFromPublisherTrackId()` при `!enabled` отказывает. В `ExitCallsiteWitness.autoStartOwnerIfSession()` есть переактивация **после Activity.onResume** через асинхронный server config/access/entitlement flow. Она полезна, но **не доказывает**, что при restart grant уже разрешён **до первого автоматически материализованного FileInfo**, и не восстанавливает прежние warm-объекты.
7. **Ключевой причинный тест отсутствует.** Нет установленной экспериментальной APK, phone/Android runtime trace для сценария `Stop → same exact track original FileInfo prefetched → Start → all relevant processes genuinely dead → app relaunched → NEW same-track genuine FileInfo → DTO_PATCH → selected CELIKOM`. Нет доказательства, что Yandex disk/session cache не вернёт старый original. Android Force Stop/relaunch на rejected 24025589 уже получил **owner FAIL** (A1-459); он не тождественен helper restart, но не даёт причинного PASS.
8. **Queue / auth / пользовательские данные.** Нет доказательства сохранения текущей очереди, position, pause/Next/Prev/authorization при уничтожении основного/возможного player процесса. Нельзя в live app тестировать blind `killProcess` ради “проверим, авось восстановится”, пока нет безопасного foreground fallback и изолированной native host загрузки.

## Проверка, выполненная в этой сессии

Read-only connector audit выполнил **9/9 положительных структурных проверок наличия вышеперечисленных блокеров** в 4 pinned исходниках: manifest без Android-компонентов, nested module в asset, DEX invariant, manifest-scoped rewriting, memory-only enabled, prefetch disabled при Stop, auto-start через Activity resume, отсутствие нового restart coordinator, наблюдательный `killProcess`. Это **не JVM/Android/CI/acoustic test** и не свидетельство успешной подмены.

Дополнительно сверены обе GOLDEN refs с SHA (identical) и официальные Android API constraints:
- https://developer.android.com/reference/android/os/Process
- https://developer.android.com/guide/components/activities/secure-bal
- https://developer.android.com/guide/components/processes-and-threads

## Решение и границы

**NO-GO для минимального безопасного controlled cold restart на текущем доказательном базисе.** Не добавлять второй player, `Activity.recreate`, `AlarmManager/PendingIntent` auto-relaunch из фона, самоперезапуск однопроцессного Main или повтор старых Yandex methods. Эти замены не разрешают найденные блокеры и не гарантируют first next approved audio.

**Что намеренно НЕ сделано:** новое Android-компонентное внедрение, смена host DEX/manifest, вызов killProcess на реальном пользователе, правки `NativeOwnerControlPlane`/аудио, shadow-ready, сборка/подпись/публикация APK, claim owner PASS. Продуктовый Stop/Start P0 остаётся OPEN. Причина остановки — **нет безопасно аттестованного host-process relaunch + causal fresh FileInfo и queue preservation**. Это именно порог “если безопасная схема не подтверждается — NO-GO до APK” из A1-461, а не завершение теста на устройстве.

Не возобновлять по инерции. Пересмотр допустим **только** при наличии уже готового независимого безопасного host-component proof (зарегистрированная/загружаемая foreground trampoline + полная process map), воссозданного exact stop-era FileInfo и проверяемого queue/session restore; тогда отдельно обновить GO gate и только после него строить эксперимент. Никакого месячного reverse engineering Яндекса.

**Result:** документация в отдельной experiment branch, **нет runtime diff / нет APK**. GOLDEN 24025588 сохранён неизменным.
