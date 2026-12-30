# CELIKOM A1-531 — 100.19 опубликована, ждём установку на HONOR 50 и комплексную диагностику ID-B

**24.12.2026.** Репозиторий `manufact-test/nomusic`; только `main` для разработки/сборки/документов. Ветка `feature/android-main-update-center-20261220` допускается исключительно для protected owner approval.

## Текущее подтверждённое состояние

- **PUBLIC STABLE CELIKOM 100.19 / versionCode `24025647`.** Сборка `UPDATE_EXISTING` на существующий HONOR 50 поверх 100.18. На телефоне **пока не установлена и не проверена**; не заявлять обратное.
- APK `pro.celikom.yandex.nativeclonelab`, SHA-256 `8f83606519539217abadbb3fb914bb3f55bf6098f7ca706fe1d607ecf12fa371`, **72 577 062 байта**. Постоянный owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Fresh install запрещён.
- Исходный build commit `b4f408a0a3ba1e9fa1448d21a6528d0d23a5b349`. A1-530 комплексные исходники — `2f7fb0adf34282dd40bb8dc0625f756102c4f1de` (+ два малых scope/test исправления), затем версия 100.19.
- Релизная цепочка **вся SUCCESS**: source `51587129071`; подписанная сборка `51587128977`; независимая проверка APK `51588158656`; изолированный Floki CI `51588281383` (`A1_497_PRIVATE_SPOOL_READY`); защищённое owner approval `51588443642`; Floki root import/publication+HTTPS `51593155517`; обязательный no-op cleanup `51593803428`.
- Stable approved marker `main:.github/release/android-a1-customer-stable.json`: `24025647`, SHA выше, `approval_run=51588443642`. Maintenance в `main:.github/deploy/floki-maintenance-request.sh` **строго no-op**. Cleanup подтвердил `A1_530_10019_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`, `FLOKI_MAINTENANCE_OPERATION_OK`.
- Root log: `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_530_10019_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_530_10019_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Root timer active.
- HTTPS feed: `https://celikom.com/updates/android/a1-stable.json`. Immutable APK: `https://celikom.com/releases/android/a1/24025647-8f83606519539217abadbb3fb914bb3f55bf6098f7ca706fe1d607ecf12fa371.apk`. Generic `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. Не предлагать ручной APK вместо OTA.

## Что именно добавлено — широкая диагностика, а не исправление ID-B

Согласно просьбе владельца прекращаем цикл узких диагностических микрорелизов. A1-530 создал самостоятельный **read-only `A1530IdBSessionAudit.java`**: bounded evidence по `(setter_epoch, Period, Source)` (не более 96 frames + eviction counters), Child birth/derived/parent/descriptor/factory, selected DataSource, текущий MediaItem, локальные title/artist/album/mediaId, отдельно display snapshot, histogram всех отказов и bounded рефлексивную топологию Factory (direct и два перехода). Собирается именно **выбранная** цепочка без привязки по времени, названию, соседнему треку или prefetch. Само совпадение имён никогда НЕ считается доказательством ID-B.

При owner TXT экспортируются `A1_530_IDB_AUDIT_SECTION` BEGIN/END, `A1_530_IDB_AUDIT_SUMMARY`, `A1_530_IDB_CHILD_EVIDENCE`, `A1_530_IDB_PERIOD_EVIDENCE`, `A1_530_IDB_FACTORY_TOPOLOGY`, `A1_530_IDB_GATE_HISTOGRAM` **прямо в отдельном разделе TXT**, не через теряющий середину основной logtail. JVM и prebuild проверки SUCCESS. Пределы сохранения/ошибки сканирования отражаются счётчиками.

Установленная ранее 100.18 и файл `CELIKOM-A1-Diagnostics-1798112690733.txt` показали `INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE`; ноль полных ID-B proof. **Выпуск 100.19 не доказывает, что ID-B исправлен.** Нужен свежий TXT именно с HONOR 50.

## Что делать владельцу

1. HONOR 50 → CELIKOM → **Обновления → Проверить обновления → Скачать и установить**. Не удалять CELIKOM, не очищать данные, не устанавливать APK вручную.
2. Запустить, проверить звук и привычные кнопки, послушать «Мою волну» и переключить несколько треков. Не требуется заранее перечислять песни.
3. Открыть прежний admin-only пункт **«Экспорт диагностики · TXT»** и прислать свежий TXT. Если обновление/звук ведёт себя неправильно — сообщить факт, не считать runtime acceptance завершённым.

## Следующему чату при получении нового TXT

- Убедиться в `WINDOW_BUILD_VERSION=V24025647` / `A1_481_FORENSIC.version_code=24025647`. Проверить полноту раздела A1-530 BEGIN/END, evictions, errors, а также A1-513/516/525. Не двойным счётом суммировать повторные записи в архиве.
- По точным `setter_epoch`, `Period`, `Source`, объектным токенам связать Child, selected DataSource, selected MediaItem, nested/outer/child Factory и metadata; проверить ранние отказные ветки и смещение на соседний трек. Отдельно выяснить почему typed target не является записанным Child Factory.
- `A1_530` фиксирует наблюдения и **НЕ атрибутирует метаданные к ID-B без всех исходных fail-closed gates**. Никогда не выдавать кандидата или совпадение названий за доказательство. Для зелёного статуса ID-B требуется полное same-item proof и ручная проверка владельца.
- Разобрать **всю** новую диагностику и дать один конкретный план дальнейших действий. **Без новой сборки и кодовых правок по инерции**; владелец решает следующий шаг.

## Неприкосновенные ограничения

**ID-A — существующий основной идентификатор и ВСЯ рабочая система:** определение текущей песни, существует ли версия CELIKOM, общие found/not found, любые общие статусы, показ/скрытие, открытие, доступность кнопок «Загрузить версию» и «Предложить песню», аудиоподмена, обработка источников. **НЕ менять его источник, вычисление, проверки, переменные, вызовы, статусы, поведения.** `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`, реальный Exo/Source/Factory/аудио, FileInfo, root, LSPatch — закрыты.

**ID-B — отдельный публичный Yandex Track ID точно текущей песни.** Его будущее назначение исключительно две **внутренние зелёные отметки ВНУТРИ уже открытых окон** «Предложить песню» («уже предложена») и «Загрузить версию» («уже загружена»), затем точная административная идентификация; **не меняет общий статус/кнопки или ID-A**. Сейчас исключительно read-only диагностика; **никаких новых API, админки, сервера, UI, аудио или Windows** до доказательства на телефоне и отдельной прямой команды владельца. Отдельная first-install A1-514 также не затрагивается.

Дополнительно читать `docs/android/CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md`, `docs/android/CELIKOM-A1-530-COMPREHENSIVE-IDB-SOURCE-PREPARED-PRE-RELEASE-20261224.md`, `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md` и APK ledger.
