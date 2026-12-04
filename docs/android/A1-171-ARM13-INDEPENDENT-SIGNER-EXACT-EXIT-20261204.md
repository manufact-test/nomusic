# CELIKOM Android A1 — ARM13 exact MAIN exit, независимая подпись, 04.12.2026

**Исходная ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; контрольный HEAD при входе `8ab6fcd9`.
**Диагностический код:** `ea0628b0d9ea8f38412f46c0e5e9d28f08b5050c`.
**Новый CI:** https://github.com/manufact-test/nomusic/actions/runs/47296176928 — **SUCCESS (диагностика, не APK)**.
**Продуктовый статус:** **NO-GO**. Полный CELIKOM Android A1 со штатным плеером и разрешённой заменой «Как в 2010-м» по-прежнему не запущен.

## Сведения, подтверждённые в настоящем ARM13

На чистом disposable Android 13 ARM64/ARMv7 поочерёдно установлены два пяти-split варианта с одним исходным package name `ru.yandex.music`. DEX, resources, manifest и native payload исходного издателя не изменены. Лабораторный вариант напрямую независимо подписан **без ZIP-перепаковки**; исходный издательский Source Stamp не подделывался. Контрольный вариант подписан издателем. Никаких account/music/proxy/hooks/DRM действий в этой проверке нет.

- **Lab-signed:** установка принята, launch-intent принят, `MAIN` уже не жив на раннем снимке; activity не resumed. Из `dumpsys activity exit-info` выделены **3 новые записи точного MAIN process** после cold launch, не старые PID/не helper. В последней записи `REASON_EXIT_SELF=1`, exit status `0`; нет обнаруженного AndroidRuntime FATAL Exception, не обнаружен native signal и относимые к MAIN fatal log lines. MAIN также отсутствует через 75 секунд.
- **Publisher-signed original:** MAIN жив и activity resumed рано и через 75 секунд; нет новых MAIN exit-records. У обоих вариантов совпадает ранее наблюдавшийся профиль install grants (16 Android + 2 Yandex, credential focus granted); matched ОС denial нет.
- **Новый read-only инструмент:** `android/native-yandex-hooklab/ci/original_package_independent_signer_ab.py` теперь изолирует именно свежие MAIN exit-записи, классифицирует status/Java/native по фиксированным безопасным меткам и не экспортирует PID, сырые логи, stack, paths, аккаунты или APK. Пять синтетических unit tests покрывают `EXIT_SELF`, старые записи, чужой helper/пакет, ограниченную классификацию Java fatal и чужой PID. В workflow unit tests прошли, ARM13 сравнение успешно закончилось, временные файлы и ключ уничтожены.

## Строгое инженерное заключение

**Доказано:** независимая подпись исходного app namespace без модификации кода связана с ранним само-завершением MAIN. Это не Java crash и не native signal по доступным данным. ZIP repack, простое переименование пакета и сопоставленные разрешения уже не являются достаточным объяснением (предыдущие A/B `47290251758`, `47291971077`, `47292660898`).

**Не доказано:** вызывающий `System.exit`/finish код, exact проверка сертификата или иной механизм, значение отдельных vendor состояний и то, можно ли разрешить это без издательской интеграции. Не утверждать, что причиной гарантированно являются DRM, Source Stamp, AppMetrica, auth, Play Integrity или определённая проверка подписи. Находка `EXIT_SELF=ZERO` — категория ОС, **не имя виновного метода**.

**Практическое ограничение:** на сегодня у ветки нет рабочего, независимо подписываемого и разрешённого #170 MAIN host. Поэтому существующий `NativeProductionFactoryProxyGate.prepareDeferred` остаётся не подключенным к живому Yandex decoder. Подтверждён только JVM/модульный уровень source-first, а не аудиоподмена. Нельзя выпускать owner APK и включать `SOURCE_FIRST_BATCH_READ_ONLY=false` ради видимости прогресса.

## Допустимый путь к релизу

Получить реально разрешённый publisher-integrated способ запуска/подписи или независимо доказанный иной легальный совместимый host без обмана подписи/DRM/auth. В отсутствие этого внешний startup-blocker сохраняется: повторение тех же A/B не обосновано.

Только после **живого MAIN PASS** доказать точный Track/Album/edition+queue→Factory/Kg8→selected SampleStream→decoder→approved local bytes; реальные cold play, Next, play/pause, seek, фон, долгий простой, VPN/сеть и отсутствие смешивания. Затем собрать **одну installable owner APK** и отдельно подтвердить её звуковое воспроизведение на устройстве владельца.

Оригинальный publisher-signed клиент, архивы BETA48/NAV68/BETA74/BETA75, `main` и backend не менялись.
