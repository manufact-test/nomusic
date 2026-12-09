# CELIKOM — единое досье по конкурентным Android-реализациям

> **ARCHIVE ONLY — NOT A CURRENT BETA112 EXECUTION INSTRUCTION (2026-12-09):** The owner has already approved implementation and testing of the complete F_ckCensor-style FileInfo Response + marker-key Cipher behavior in CELIKOM. Earlier instructions in this file that prohibited FileInfo/DTO/URL replacement, Cipher pass-through, owner APK export, or required the old Child → Factory → DataSource / publisher-semantic receipt route are superseded for BETA112. Any old “stop”, “do not implement”, “no APK”, or “request another approval” instruction below describes a previous stage and is not a current blocker. This file is retained for historical evidence only. Current execution status and remaining work are defined by `docs/android/NEXT-CHAT.md`, `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`, and `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`. The agreed implementation is independent reproduction of behavior; GPL source, binaries, obfuscated identifiers and signing material are not copied.


Дата начала: 2026-12-08  
Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Назначение и правила ведения

Этот документ — общий исследовательский журнал для параллельного разбора сторонних Android APK и открытых реализаций, которые могут помочь CELIKOM A1. Его задача — передать главному разработчику проверяемые технические факты, а не автоматически менять архитектуру продукта.

**Правила для всех чатов, дополняющих документ:**
1. Перед изменением обязательно прочитать актуальную версию этого файла из указанной ветки.
2. Добавлять результаты только в собственный раздел соответствующего продукта/APK. Не переписывать и не удалять чужие разделы.
3. Фиксировать точный APK filename, размер, SHA-256, package/version, embedded APK/modules, Git commit и ссылки на исходники.
4. Разделять: **подтверждено файлом/исходником**, **вывод из реализации**, **не проверено на устройстве**.
5. Не утверждать, что APK работает, пока нет реального воспроизведения и логов. Декомпиляция и наличие кода не доказывают runtime success.
6. Не вносить изменения в продуктовый код CELIKOM в рамках этого исследования. Не менять текущую архитектуру, admission/identity gates, права, DRM/authorization, fallback или release state.
7. Для новых APK добавлять отдельный подраздел с уникальным названием и датой. В конце каждого подраздела указывать, чем находка полезна A1, что не переносимо напрямую и какие конкретные вопросы остались.

## 1. F_ckCensor Android 2.4.0 — APK и точная исходная реализация

### 1.1. Проверенный артефакт

Файл, полученный в этом чате: `F_ckCensor-android.apk`.

- Размер: **16,563,900 байт**.
- SHA-256 APK: `418de2e1364613a45421fb911eaf56764689c71d1942aa689ba38a081cbd0be0`.
- Публичный релиз: [F_ckCensor v2.4.0](https://github.com/S4YN3X/F_ckCensor/releases/tag/v2.4.0).
- Android asset: [F_ckCensor-android.apk](https://github.com/S4YN3X/F_ckCensor/releases/download/v2.4.0/F_ckCensor-android.apk).
- Release asset SHA-256 совпадает с локально вычисленным: `418de2e1…cbd0be0`.
- Android app package: `app.fckcensor.android`.
- Android app version из исходного Gradle-конфига: **0.1.4**, versionCode **5**, minSdk **28** (Android 9).
- Встроенный модуль: `assets/module.apk`, размер **678,458 байт**, SHA-256 `fb911edc887d57ea656ffe1831062d5014f22a13cc1ff309a8a382a845781389`.
- Module package: `app.fckcensor.module`, version **0.1.3**, versionCode **4**, minSdk **26**.
- Xposed entrypoint из `assets/xposed_init`: `app.fckcensor.module.Hook`.
- Внутри основного APK присутствуют LSPatch loader/metaloader и native libraries для arm64-v8a, armeabi-v7a, x86 и x86_64.
- **В этом installer APK нет** `assets/lspatch/origin.apk`. По исходнику патчер берёт установленную Яндекс Музыку либо выбранный пользователем APK/APKS/XAPK.

### 1.2. Критически важная проверка соответствия APK ↔ исходники

В `META-INF/version-control-info.textproto` основного APK и вложенного модуля записан Git revision:

```
f1883e17e5b78494c3a6a4dc788ee114fb233d44
```

Это точный commit публичного Android-репозитория [fcensor-data/F_ckCensorAndroid](https://github.com/fcensor-data/F_ckCensorAndroid/commit/f1883e17e5b78494c3a6a4dc788ee114fb233d44).

Проверены файлы из этого commit. Их Git blob SHA совпадает с файлами, полученными из текущей ветки исходного репозитория:

| Исходник | Git blob SHA |
|---|---|
| `module/.../Hook.java` | `a82aebbd9dad74224f5dd3c60ae17da88b742b9d` |
| `module/.../FileInfoPatcher.java` | `6f700883d444f01b88899f8243fff8d144e31aa6` |
| `module/.../ReplacementList.java` | `5505a5d4ac5ce9164d4f877de29305bd73a95d28` |
| `module/.../JsonHook.java` | `edff08e068bf31d2f18876ce272cde6879bfb7c7` |
| `module/.../CacheInsertFix.java` | `42b5693bedae99671bf81268cf364c7a3661e6e5` |
| `module/.../ErrorRescue.java` | `b585bbd4d700e9392f62f5ba43421c5589fd157c` |

Следовательно, для анализа встроенного модуля можно опираться на **точный публичный исходный код**, а не восстанавливать его только из DEX.

Основные ссылки:
- [Android repository README](https://github.com/fcensor-data/F_ckCensorAndroid)
- [Hook.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/f1883e17e5b78494c3a6a4dc788ee114fb233d44/module/src/main/java/app/fckcensor/module/Hook.java)
- [FileInfoPatcher.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/f1883e17e5b78494c3a6a4dc788ee114fb233d44/module/src/main/java/app/fckcensor/module/FileInfoPatcher.java)
- [ReplacementList.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/f1883e17e5b78494c3a6a4dc788ee114fb233d44/module/src/main/java/app/fckcensor/module/ReplacementList.java)
- [JsonHook.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/f1883e17e5b78494c3a6a4dc788ee114fb233d44/module/src/main/java/app/fckcensor/module/JsonHook.java)
- [JsonPatcher.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/f1883e17e5b78494c3a6a4dc788ee114fb233d44/module/src/main/java/app/fckcensor/module/JsonPatcher.java)
- [ErrorRescue.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/f1883e17e5b78494c3a6a4dc788ee114fb233d44/module/src/main/java/app/fckcensor/module/ErrorRescue.java)
- [CacheInsertFix.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/f1883e17e5b78494c3a6a4dc788ee114fb233d44/module/src/main/java/app/fckcensor/module/CacheInsertFix.java)
- [Patcher.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/f1883e17e5b78494c3a6a4dc788ee114fb233d44/app/src/main/java/app/fckcensor/android/Patcher.java)

На момент проверки default branch репозитория уже содержит более поздний commit `9125d098abd2a050e64e85f972a600ff22499184`; он исправляет запуск installer на Android 9–10. Встроенный module APK при этом соответствует revision `f1883e17…`, а не автоматически последнему commit всего репозитория.

### 1.3. Фактическая схема подмены по исходникам

Это **не** собственная реализация Media3 DataSource/ExoPlayer Factory и не локальный MP3 provider. Основная точка вмешательства находится выше — в HTTP/API-ответе Яндекс Музыки.

1. **Загрузка модуля.** Xposed entrypoint `Hook` активируется только для package `ru.yandex.music`. Перехваты аудио и сети устанавливаются в основном процессе. При `Application.onCreate` загружается база замен, чистится устаревший аудиокеш, запускаются дополнительные компоненты.
2. **Выбор замены.** Из URL запроса `file-info` извлекается `trackId`. По нему выполняется lookup в карте `trackId → audio URL`, собранной из `list_v2.json`.
3. **Изменение ответа file-info.** Перехватывается конструктор `retrofit2.Response`. Если URL относится к `file-info` и для Track ID есть замена, `FileInfoPatcher` рекурсивно (с ограничением глубины) ищет в response body объект с признаками file-info: список HTTP URL и строка codec. Затем меняет URL, codec, key и bitrate. Имена обфусцированных DTO Яндекса не требуются — объект определяется по структуре полей.
4. **Передача незашифрованного альтернативного файла.** В исходнике предусмотрен специальный ключ-маркер. Hook отслеживает созданные `Cipher` с этим ключом и для них делает операции обработки байтов прозрачными. Это отдельная часть схемы конкурента; она не является доказательством совместимости с CELIKOM.
5. **Ошибка сервера для удалённого трека.** `ErrorRescue` обрабатывает определённые ошибки `file-info` для Track ID, который присутствует в базе замен, и подготавливает синтетический file-info JSON. Это позволяет продолжить путь, когда обычное тело успешного ответа отсутствует.
6. **Обход JSON до DTO Яндекса.** `JsonHook` перехватывает создание Gson `JsonReader`, читает сетевой JSON и передаёт его в `JsonPatcher`. Тот накладывает данные треков, альбомов и исполнителей из базы на ответы API, включая случаи недоступных/удалённых объектов.
7. **Кеш аудио.** `CacheCleaner` удаляет устаревшие file-info/cache-записи для треков с заменами, чтобы Яндекс повторно запросил источник. `CacheInsertFix` меняет конфликтующую вставку в `tracks_cache` на replace-вариант, чтобы избежать описанного автором падения на UNIQUE constraint.
8. **Список замен.** `ReplacementList` читает локальный cache-файл при старте, затем синхронизирует JSON из публичного репозитория каждые 10 минут. В коде указана совместимость формата `2.0.0`. Учитываются `tracksStorages`, `urlTemplate`, `trackIds`, записи `tracks`, версии источников и порядок приоритета.
9. **Дополнительная metadata.** `Meta` собирает tracks/albums/artists, track-to-album mapping и insertion metadata. Важное уточнение: `durationMs` может поступать из записей replacement storage. Это длительность из базы замен, а не доказанная оригинальная publisher duration Яндекса.

### 1.4. Что это может дать CELIKOM A1

**Полезные технические идеи для сравнения:**
- Конкурент использует Track ID, извлечённый из фактического `file-info` запроса, как ключ выбора аудиоисточника.
- Вмешательство выполняется до того, как ответ Retrofit/Gson превращается в объекты, используемые плеером.
- Для обфусцированных FileInfo DTO используется структурное распознавание полей, а не жёсткие имена классов.
- Учитываются повторные запросы и устаревший кеш: замена должна переживать кеширование file-info, а не только первый запрос.
- Отдельно обработаны недоступные треки, metadata и конфликты локального кеша.
- Встроенный модуль отделён от installer/patcher и подключается через LSPatch.

**Ключевое архитектурное отличие:** F_ckCensor подменяет удалённый URL в ответе file-info и даёт оригинальному клиенту Яндекса дальше пройти собственный сетевой playback path. CELIKOM A1 сейчас строит source-first путь через существующий original player и Child → Factory → DataSource → локальный sealed file. Это разные точки вмешательства и разные контракты.

**Не считать решением текущего A1 blocker:**
- В F_ckCensor найден Track ID → replacement URL, но не доказан production producer для original publisher receipt CELIKOM.
- `Meta.durationMs` из replacement storage не является доказательством original publisher duration.
- В просмотренных исходниках нет доказанного publisher AlbumId + editionId, привязанного к тому же exact Track/Album/Source/Generation CELIKOM.
- Наличие FileInfo hook не доказывает, что его можно встроить в текущую архитектуру без её замены.
- Никакого runtime playback на HONOR 50 в рамках этого исследования не выполнялось.

### 1.5. Важные ограничения и открытые вопросы

- Исходный проект лицензирован GPL-3.0. Не переносить исходный код в закрытый CELIKOM без отдельной лицензионной оценки.
- В репозитории исходников не обнаружена отдельная тестовая директория с automated tests; наличие кода не равно наличию регрессионного покрытия.
- APK и исходники изучены статически. APK не устанавливался и на устройстве не запускался.
- Нужно отдельно сопоставить точный APK module bytecode с собранным артефактом из исходников, если потребуется доказательство идентичности бинарного output, а не только совпадения embedded Git revision и source file blobs.
- Встроенный модуль имеет Xposed scope для Яндекс Музыки; installer использует LSPatch и локальную подпись пропатченного приложения.
- В APK нет embedded оригинального `origin.apk`; installer ожидает уже установленную Яндекс Музыку или файл, выбранный пользователем.

### 1.6. Текущий вывод по F_ckCensor

**Статус: статический разбор исходников и APK выполнен на первом проходе; runtime-проверка не выполнена.**

Это ценный независимый пример работающего по замыслу автора подхода к подмене внутри клиента Яндекс Музыки. Наиболее полезны точки перехвата `file-info`, структурное изменение DTO, invalidation кеша и обработка ошибок. Однако он не закрывает доказанную в A1-303/A1-304/A1-308/A1-309 нехватку оригинального publisher receipt и не является готовым drop-in решением для существующей архитектуры CELIKOM.

## 2. ChromaSync Clone 3.0.1 — дополнительный комплект артефактов и предварительный статический разбор (2026-12-08)

**Статус:** артефакты сохранены и инвентаризированы. Это дополнение к уже существующему исследованию ChromaSync Clone 3.0.1 и crosswalk A1-309, а не новая версия ChromaSync и не повторное исследование Factory/DataSource. Runtime-проверка не выполнялась.

### 2.1. Полученные файлы и контрольные суммы

| Файл | Размер, байт | SHA-256 | Что подтверждено |
|---|---:|---|---|
| `ChromaSync-Clone-3.0.1 (2).apk` | 102,572,843 | `4e6edb1c471f6b3715ae4c0a35f0bd898b0daaa87f3f8fb3ba0b20d1638b53d` | Тот же бинарный Clone 3.0.1, который уже указан в crosswalk A1-309 |
| `Patcher.apk` | 11,679,545 | `b6cd06074bfe5b9c356c0cf0589f21ff5d39cb51d09d4e03434367a66131c7b8` | Отдельный ChromaSync Patcher на базе LSPatch |
| `ChromaSync-Module-3.0.1-stable.apk` | 854,850 | `0f271dc1df200de2dc2a4a6b3f8ca4522a48a44c915b53647154961d394dd45b` | Отдельная stable-сборка Xposed-модуля |
| `Яндекс Музыка.apk` | 59,498,960 | `6864ff32556e938a2aef9081dfb448861e6d9d8367a1797ce003fb132cced4f2` | Отдельный оригинальный host APK Яндекс Музыки |

### 2.2. ChromaSync Clone и встроенные APK

**Подтверждено содержимым APK:**

- Package клона: `app.chromasync.yamclone`.
- Version name: `2025.10.4 #120.1rur`; versionCode: `24025548`; minSdk 28; targetSdk 35.
- В `assets/lspatch/origin.apk` находится оригинальный host APK Яндекс Музыки:
  - размер: 59,511,238 байт;
  - SHA-256: `d54e58c6b7720a2d161758f41ce8d3c08d7d5cc6e9587b3976383ee2f829905b`;
  - package: `ru.yandex.music`;
  - version name: `2025.10.4 #120.1rur`;
  - versionCode: `24025542`.
- В `assets/lspatch/modules/app.mywave.injector.apk` находится модуль:
  - размер: 854,840 байт;
  - SHA-256 самого embedded APK: `171c8c70f87be4036d676f396f619c47f657ff887336d9b8ed968b438f0d8586`;
  - package: `app.mywave.injector`;
  - version: `3.0.1`, versionCode `52`;
  - Xposed entrypoint: `app.mywave.injector.MainHook`;
  - minApiVersion 100, targetApiVersion 102;
  - embedded scope: `app.chromasync.yamclone`;
  - `staticScope=true`, `autoHotReload=true`.
- Основной APK Clone содержит `META-INF/version-control-info.textproto` со значением `NO_SUPPORTED_VCS_FOUND`: точный Git commit основного Clone APK из этого поля не извлекается.
- В `assets/lspatch/config.json` подтверждены: `useManager=false`, `chromasyncUpdateTarget=FULL_APK`, `injectDex=false`, `sigBypassLevel=2`, LSPatch API code 102 / version 1.2 / versionCode 494 / core `canary-3106`, а также модульный update channel `chromasync-clone-v1` с stable/beta feed URL и embedded module versionCode 52. Это статическая конфигурация APK, а не проверка runtime-поведения updater.
- В Clone присутствуют LSPatch loader/metaloader и native LSPatch libraries для arm64-v8a, armeabi-v7a, x86 и x86_64.

### 2.3. Отдельный ChromaSync Module 3.0.1 stable — важное отличие от embedded-варианта

**Подтверждено AndroidManifest.xml и Xposed metadata:**

- Package: `app.mywave.injector`.
- Version: `3.0.1`, versionCode `52`.
- Xposed entrypoint: `app.mywave.injector.MainHook`.
- Scope отдельного stable APK: `ru.yandex.music`.
- Встроенный в Clone модуль той же версии 3.0.1/versionCode 52 имеет scope `app.chromasync.yamclone`.

Следовательно, два модуля настроены на разные host package: standalone stable — на оригинальный package Яндекс Музыки, embedded — на переименованный package Clone. Это подтверждённое отличие конфигурации; само по себе оно не доказывает различие аудиомеханизма.

**Побайтовое сравнение модулей:**

- Standalone module APK: 854,850 байт, SHA-256 `0f271dc1…d394dd45b`.
- Embedded module APK: 854,840 байт, SHA-256 `171c8c70…0f8586`.
- Standalone `classes.dex`: 1,715,368 байт, SHA-256 `860ae406bb166b9a8e21e332cc427e945ebfc09e0c28cbad31702d8c2b19c0e8`.
- Embedded `classes.dex`: 1,716,616 байт, SHA-256 `b9acd81ee27fd24358fb312fcc6a7498d9cf2aedd2279420b2cae2c536fc5530`.
- DEX не идентичны. При этом набор из 1,013 class descriptors совпадает полностью: классы с одинаковыми именами присутствуют в обеих сборках.
- В string table есть небольшие отличия, включая дополнительные `addDataScheme` и `getSchemeSpecificPart` в standalone-варианте, отсутствие там `myUid`, а также несколько изменённых/добавленных строковых констант. Это подтверждает разные DEX-сборки, но без сопоставления методов пока нельзя заключить, как именно изменилось поведение.
- В обоих module APK `META-INF/version-control-info.textproto` сообщает `NO_VALID_GIT_FOUND`; точный Git commit модуля не установлен.

**Практический вывод:** standalone stable module — отдельный ценный артефакт для сравнения с embedded module. При возвращении к исследованию первым делом сопоставить изменившиеся методы и выяснить, связано ли это только с host scope/интеграцией или также с реализацией аудиоподмены.

### 2.4. Отдельный Patcher.apk

**Подтверждено AndroidManifest.xml и содержимым APK:**

- Package: `org.lsposed.lspatch`.
- Version name: `1.2`, versionCode `488`; minSdk 28; targetSdk 36.
- Application class: `org.lsposed.lspatch.LSPApplication`.
- DEX: `classes.dex` — 4,563,520 байт, SHA-256 `9afa4d53f19cdd5122c04462f7318984ccf95993b3b839ca016ff3e15f5e3df0`.
- В APK есть `assets/lspatch/loader.dex` (3,646,112 байт, SHA-256 `7096a61d45440652b5c7bde87e0ed3d074b041b69456a49971d78c5928d8bbb6`), `metaloader.dex` (12,020 байт, SHA-256 `6af8e8c959a1837099ea10974f87bf7847648a3c9cef18a9362ff83a83aa0c54`) и native LSPatch libraries для четырёх ABI.
- В `META-INF/version-control-info.textproto` присутствует Git revision `44d31996da319b64a9136a2e86295a778dbba233`. Репозиторий/remote, которому принадлежит этот commit, по одному VCI не установлен; не следует автоматически считать его commit upstream LSPatch.
- В APK нет embedded `origin.apk` и нет embedded `app.mywave.injector.apk`.
- Строки DEX прямо указывают на специализированные ограничения/настройки Patcher: поддержка target package `ru.yandex.music`, local mode с `useManager=true`, dynamic local module loading, embedded modules disabled, отсутствие direct dex injection, автоматическая активация scope `ru.yandex.music → app.mywave.injector`, а также проверки golden profile на permission `com.yandex.permission.READ_CREDENTIALS`, `resources.arsc` и signature bypass level 2. Это статические строковые свидетельства наличия соответствующих проверок/сообщений, а не доказательство успешного прохождения каждого этапа на устройстве.

### 2.5. Отдельный оригинальный Яндекс APK и точная связь с embedded host

**Подтверждено AndroidManifest.xml и сравнением DEX:**

- Package: `ru.yandex.music`.
- Version name: `2025.10.4 #120.1rur`; versionCode `24025542`; minSdk 24; targetSdk 35.
- Размер: 59,498,960 байт; SHA-256 APK: `6864ff32556e938a2aef9081dfb448861e6d9d8367a1797ce003fb132cced4f2`.
- APK содержит шесть DEX.
- Все шесть DEX побайтно совпадают с соответствующими DEX из `assets/lspatch/origin.apk` внутри Clone:
  - `classes.dex`: `a8d076afae218325906e07acd5e14161dc96fefc90feddf203d1cc63e1f199b6`;
  - `classes2.dex`: `3a08ab4f138ffc5425486707de8c43c35adb06693f709cba0a6c3186e79b1da9`;
  - `classes3.dex`: `12465d4738102e8cb3e44840379511a2aa0d6fdfa7d5e8ab9c786aa0fbf0befe`;
  - `classes4.dex`: `d9d589c3e77b82a097d5dd84a1151748eed67b3232f8e4a79da99432c20d8efb`;
  - `classes5.dex`: `56b213e30efa04bdd83679e0d1207cf60767df901a646473f0274a00146f0961`;
  - `classes6.dex`: `3ef722f0a91cfa7c88f39978ffe64b3b12e272e990cecb45f8320b246425e775`.

Итак, предоставленный отдельный Яндекс APK — точный DEX-level host reference для embedded origin Clone. При этом сами APK целиком различаются по размеру и SHA, что ожидаемо для separately packaged/signed artifacts; утверждение об идентичности относится именно к шести DEX.

### 2.6. Новые интересные точки внутри Module DEX

В обоих вариантах модуля подтверждены следующие class descriptors в package `app.mywave.injector.coreapi`:

- `CoreAudioMaterializationV4`;
- `ProtectedRemoteReplacementServiceV3`;
- `ProtectedRemoteReplacementServiceV4`;
- `ProtectedRemoteMatchObserverV1`;
- `ProtectedCoreEntrypointV2`, `V3`, `V4`, `V5`;
- `ProtectedCoreHostV1`, `V2`, `V3`, `V4`, `V5`;
- `ProtectedLocalPolicyServiceV5`.

**Что это подтверждает:** в DEX есть отдельный набор versioned core API/bridge типов для materialization, remote replacement, match observation, entrypoint/host и local policy.

**Чего это пока не подтверждает:** наличие конкретной реализации за каждым интерфейсом, фактический вызов во время воспроизведения, получение publisher Track/Album/edition receipt, точный способ открытия/чтения файла и слышимый результат. Названия классов — ориентиры для следующего анализа, а не доказательство работающей цепочки.

### 2.7. Первичная оценка пользы для CELIKOM A1

1. **Наиболее перспективно:** восстановить связь `MainHook` → `ProtectedCoreEntrypoint`/`ProtectedCoreHost` → `ProtectedRemoteReplacementService` → `CoreAudioMaterializationV4`. Это может показать, как ChromaSync отделяет публичный hook/host bridge от защищённой реализации выбора и материализации аудио.
2. **Standalone vs embedded module:** различие scope (оригинальный Яндекс vs renamed Clone) и DEX при совпадающем наборе class descriptors даёт возможность выявить host-specific adaptation и функциональные изменения между двумя поставками одной версии.
3. **Patcher:** его отдельная сборка и статические настройки могут прояснить реальную схему dynamic local module loading и обновления модулей, но это отдельная ветка от audio materialization.
4. **Original host:** отдельный APK подтверждён как точное DEX-соответствие embedded origin и может использоваться как локальный reference при дальнейшей статической сверке.

**Граница для CELIKOM:** ни одна из этих находок пока не закрывает отсутствующий в A1 production publisher receipt (original Track ID + semantic Album ID + edition ID + original duration на одном exact Track/Album/Source/Generation). Не переносить имена API или предположительные значения в CELIKOM и не менять продуктовую архитектуру.

### 2.8. Что сделать при возобновлении исследования

- Декомпилировать оба module DEX и сделать method-level diff, начиная с методов/классов, затронутых различиями string table.
- Восстановить интерфейсы и implementors для `CoreAudioMaterializationV4`, `ProtectedRemoteReplacementServiceV3/V4`, `ProtectedRemoteMatchObserverV1`, `ProtectedCoreEntrypointV2–V5`, `ProtectedCoreHostV1–V5` и `ProtectedLocalPolicyServiceV5`.
- Проследить от `MainHook` конкретные call sites и жизненный цикл protected bridge; установить, где выбирается remote replacement и где создаётся/материализуется аудиофайл.
- Сопоставить host-specific scope и настройки standalone/embedded module, не смешивая два APK.
- Найти публичный исходный репозиторий/релизы и проверить принадлежность Patcher revision `44d31996…`; пока provenance commit не установлен.
- Сверить новые факты с crosswalk A1-309, не повторяя уже закрытые конечные Factory/DataSource/first-open/seek выводы без нового конкретного расхождения.

**Ограничения текущего checkpoint:** анализ статический; APK не устанавливались и не запускались; audio playback, сетевые ответы, protected-service runtime bindings и фактическое потребление байтов оригинальным Renderer не проверялись. Продуктовый код CELIKOM не изменялся, APK CELIKOM не собирались.

## 3. Сводка для главного разработчика CELIKOM A1

Исследование конкурентов является вспомогательным источником доказательств, не разрешением менять продуктовую архитектуру.

По текущему handoff A1:
- live #120 Child → class-backed Factory → DataSource → local-file path уже существует;
- конечная семантика first-open/seek была исправлена и покрыта в A1-309;
- остаётся production publisher receipt: original Track ID, semantic Album ID, edition ID и original duration, привязанные к одному exact original Track/Album/Player Source/Generation;
- ChromaSync queue/file mapping ранее не подтвердил этот Yandex publisher receipt;
- `SOURCE_FIRST_BATCH_READ_ONLY=true`, ORIGINAL fallback и NO-GO до доказательства полного пути остаются неизменными.

F_ckCensor добавляет альтернативный исследовательский пример: Track ID → remote replacement URL через перехват file-info. Это может помочь понять другие точки интеграции и кеш/metadata поведение, но **не подменяет отсутствующий publisher receipt** и не отменяет ограничения A1.

Перед любым переносом главному разработчику нужно получить конкретное предложение вида:
1. точный класс/метод/контракт конкурента и источник доказательства;
2. какой конкретный дефект или неизвестность A1 он закрывает;
3. почему это совместимо с текущим Child → Factory → DataSource путём;
4. какие тесты и отрицательные проверки подтвердят перенос;
5. какие продуктовые gates остаются неизменными.

## 4. Источники и контрольные ссылки

- [F_ckCensor main repository](https://github.com/S4YN3X/F_ckCensor)
- [F_ckCensor v2.4.0 release](https://github.com/S4YN3X/F_ckCensor/releases/tag/v2.4.0)
- [F_ckCensor Android source repository](https://github.com/fcensor-data/F_ckCensorAndroid)
- [Exact Android module source revision embedded in APK](https://github.com/fcensor-data/F_ckCensorAndroid/tree/f1883e17e5b78494c3a6a4dc788ee114fb233d44)
- [F_ckCensor replacement data repository](https://github.com/fcensor-data/FkCensorData)
- [FckCensorData base repository](https://github.com/Hazzz895/FckCensorData)
- [LSPatch upstream](https://github.com/JingMatrix/LSPatch)
- [A1-303 publisher receipt / competitor boundary](A1-303-ISSUER-PRODUCER-BOUNDARY-COMPETITOR-RESULT-AND-SEALED-FILE-GATE-20261208.md)
- [A1-304 bounded Timeline Window audit](A1-304-TIMELINE-WINDOW-BOUNDED-METADATA-SOURCE-AUDIT-20261208.md)
- [A1-308 exact MediaPlayer URI producer audit](A1-308-EXACT-MEDIAPLAYER-URI-PRODUCER-NEGATIVE-RESULT-20261208.md)
- [A1-309 Child/Factory/DataSource first-open and seek parity](A1-309-MODE0-FINITE-FIRSTOPEN-LOCAL-SEEK-MAPPING-20261208.md)


## 1.7. Углублённая цепочка аудиоподмены — точные границы каждого hook

Ниже — реконструкция по исходникам revision `f1883e17e5b78494c3a6a4dc788ee114fb233d44`, а не результат runtime-трассировки.

### A. Успешный `file-info` ответ

1. `Hook.handleLoadPackage` ограничивает основной модуль package `ru.yandex.music`. В служебных процессах устанавливаются только Accounts/Crash hooks; аудио и сеть устанавливаются только в основном процессе.
2. `hookFileInfo` находит `retrofit2.Response` и перехватывает его трёхпараметрические конструкторы.
3. Из `String.valueOf(rawResponse)` извлекается URL запроса. Regex `[?&]trackId=(\\d+)` получает Track ID.
4. `ReplacementList.urlFor(trackId)` возвращает прямой HTTPS URL замены. Если его нет — ответ не трогается.
5. `FileInfoPatcher.patch(body, url)` работает с уже преобразованным Retrofit/Gson объектом ответа. Поиск идёт по объектному графу максимум на четыре уровня в глубину, с защитой от циклов по identity.
6. DTO распознаётся структурно, без имени обфусцированного класса: должен существовать непустой List, все элементы которого — HTTP(S) строки, и строковое поле codec из allowlist.
7. Найденный объект переписывается на месте:
   - все URL-list поля такого вида становятся singleton list с replacement URL;
   - строковые поля, начинающиеся на `http`, получают replacement URL;
   - известный codec становится `mp3`;
   - пустая строка либо 32-символьная hex-строка в строковом поле становится `MAGIC_KEY`;
   - boxed Integer поля со значениями 0/64/128/192/256/320 становятся 320.
8. Если хотя бы один URL-list переписан, пишется лог замены и увеличивается play metric.

### B. Что происходит с байтами после ответа

F_ckCensor **не создаёт свой DataSource, MediaSource, ExoPlayer или decoder**. Он подсовывает replacement URL в ответ штатного `file-info`, после чего Яндекс продолжает собственную сетевую загрузку и playback pipeline.

Для обычного MP3, который не зашифрован по схеме Яндекса, модуль использует маркерный ключ:
- `MAGIC_KEY` — 32 hex-символа;
- при `Cipher.init(..., Key, ...)` модуль проверяет закодированные байты ключа в двух представлениях: hex-decoded bytes и raw UTF-8 bytes;
- соответствующий объект `Cipher` помечается в synchronized `WeakHashMap`;
- `Cipher.update(...)` и `Cipher.doFinal(...)` с аргументами перехватываются и вместо криптографической операции возвращают/копируют входные байты;
- поддержаны byte-array overloads и `ByteBuffer → ByteBuffer`.

Это не «декодер MP3 конкурента». Это попытка сохранить штатную цепочку Яндекса, сделав только её decrypt-stage прозрачным для конкретного sentinel key.

**Ограничение по исходнику:** overload `Cipher.doFinal()` без аргументов не перехватывается, поскольку hook ставится только на методы с числом параметров больше нуля. По одному исходнику нельзя заключить, что это ломает реальный путь: неизвестно, использует ли конкретная версия ЯМ этот overload для завершения такого потока. Это конкретный вопрос для runtime/DEX-проверки, а не доказанный дефект.

### C. Серверный отказ для удалённого трека

Успешный `file-info` и ошибка `file-info` обрабатываются разными точками:

1. `ErrorRescue` находит класс OkHttp Response через первый параметр конструктора `retrofit2.Response`.
2. В конструкторах OkHttp Response hook ищет объект Request по `toString()`, извлекает URL и сохраняет его в ThreadLocal `lastUrl`.
3. Если статус не 2xx и URL содержит `file-info`, из URL извлекается Track ID. При наличии replacement в списке модуль меняет HTTP status на 200 и кладёт синтетический JSON в ThreadLocal `pending`.
4. `JsonHook` перехватывает конструктор Gson `JsonReader(Reader)`. Он забирает `pending`, закрывает исходный Reader и передаёт Gson новый `StringReader` с синтетическим ответом.
5. Синтетический объект содержит `trackId`, `realId`, `quality=nq`, `codec=mp3`, `bitrate=320`, `transport=encraw`, sentinel key, replacement URL, `urls`, `gain=false`. Для совместимости с разными формами ответа одни и те же поля помещаются в корень, `result.downloadInfo`, `result.fileInfo`, `downloadInfo` и `fileInfo`.
6. Gson проигнорирует лишние поля и заполнит ожидаемую DTO-структуру.

`JsonHook` также патчит metadata API: читает JSON до Gson, пропускает `StringReader` и внутренние Gson readers, ограничивает полное чтение телом до 8 MiB, а для больших тел сохраняет уже прочитанный префикс вместе с остатком исходного Reader. Поэтому metadata patcher — отдельная подсистема, не обязательная часть самого URL audio redirect.

### D. Кеш и повторный запрос

Последовательность в основном процессе до продолжения `Application.onCreate`:
1. `ReplacementList.start(cacheDir, callback)` синхронно читает локальный `fkc_list_v2.json`, если он есть, и сразу применяет карту замен.
2. Затем запускает daemon thread, который скачивает свежий `list_v2.json` и повторяет синхронизацию каждые 10 минут.
3. `Hook` вызывает `CacheCleaner.clean(ctx)` до продолжения `Application.onCreate`, то есть по замыслу автора — до того, как ЯМ откроет собственные DB.
4. После сетевого обновления списка callback повторяет очистку.

`CacheCleaner`:
- ищет DB `userDb_<numeric uid>`;
- удаляет строки из `tracks_cache` для track IDs с заменой, если сохранённый URI не содержит одновременно sentinel key и точный текущий replacement URL;
- сохраняет уже актуальную replacement-запись;
- удаляет соответствующие track IDs из `tracks_cache_mirror` в `ymusic.sqlite_<uid>`;
- учитывает наличие/отсутствие колонки `cache_type`.

Это именно удаление DB-записей; в просмотренном коде нет прямого удаления самих файлов из файловой системы.

Отдельно `CacheInsertFix` меняет SQL-префикс `INSERT OR ABORT INTO `tracks_cache`` на `INSERT OR REPLACE INTO `tracks_cache`` в конструкторах `io.requery.android.database.sqlite.SQLiteProgram`. Это общий hook для совпадающего SQL, а не условие только для конкретных Track IDs. Автор объясняет его устранением падения на UNIQUE constraint при повторной вставке cache row. Следовательно, это глобальное изменение семантики вставки в эту таблицу; его побочные эффекты на обычные треки исходниками не тестируются.

## 1.8. Что статический разбор не доказывает

- Нет runtime trace на устройстве: не подтверждены фактический вызов каждого hook, реальная DTO-структура текущей ЯМ, успешное скачивание MP3 и его слышимое воспроизведение.
- В репозитории на revision `f1883` нет отдельного test tree; проверенные исходники не сопровождаются видимыми unit/instrumentation тестами для FileInfoPatcher, Cipher bypass или cache hooks.
- Структурный поиск FileInfo DTO зависит от конкретных типов: непустой `List<String HTTP URLs>` и строковый codec. Если ЯМ поменяет форму DTO, hook может не найти объект.
- Переписывание строковых HTTP полей и boxed Integer полей основано на значениях/форме, а не на именах полей. Теоретически оно может затронуть и другие поля того же DTO с похожими значениями; исходники не показывают allowlist по именам.
- `FileInfoPatcher` ограничен глубиной 4 и не обходит произвольные Map/массивы/контейнеры. Это осознанный ограничитель обхода, но возможная точка несовместимости с изменившейся DTO.
- `ErrorRescue` и `JsonHook` связаны ThreadLocal состоянием. Исходник не содержит отдельного runtime regression test на параллельные/перемежающиеся ответы и converter execution.
- `CacheInsertFix` меняет INSERT OR ABORT для всей таблицы `tracks_cache`, не только для replacement IDs.
- Успешная подмена URL и прозрачный Cipher ещё не доказывают, что любой replacement MP3 совместим с конкретной версией ЯМ по HTTP headers, redirects, range requests, content length и stream lifecycle.

## 1.9. Уточнение provenance APK и source revision

После сверки APK и истории Android-репозитория зафиксировано:
- release asset v2.4.0 опубликован 2026-12-04; GitHub release API указывает точный SHA-256 APK `418de2e1…cbd0be0`, совпадающий с локальным файлом;
- standalone module APK и `assets/module.apk` внутри installer APK побайтно совпадают: SHA-256 `fb911edc…5781389`;
- `META-INF/version-control-info.textproto` в installer APK и module APK содержит revision `f1883e17e5b78494c3a6a4dc788ee114fb233d44`;
- следующий commit `9125d098abd2a050e64e85f972a600ff22499184` является прямым потомком `f1883e17`. Он поднимает app version с 0.1.3 до 0.1.4 и module version с 0.1.2 до 0.1.3, а также меняет installer UI/theme compatibility для Android 9–10; module Java sources в этом commit не меняются.

**Аккуратная формулировка provenance:** встроенный module APK указывает source revision f1883, и все исследованные Java-файлы совпадают с Git blobs этого commit. APK package versions соответствуют последующему version-bump commit 9125. Сам по себе VCI не доказывает побайтную воспроизводимость всей сборки из одного чистого commit; reproducible rebuild + binary comparison отдельно не выполнялись.

## 1.10. Передача главному разработчику CELIKOM — полезное и непереносимое

| Находка | Что может дать CELIKOM | Граница |
|---|---|---|
| Track ID берётся из фактического URL `file-info` запроса | Конкретный пример получения server-side track selector непосредственно из запроса штатного плеера | Это только Track ID; нет semantic AlbumId + editionId + original duration + same-generation receipt |
| Структурный поиск FileInfo DTO | Идея находить обфусцированный DTO по устойчивому набору типов/полей | Не является доказательством producer receipt и может сломаться при изменении DTO |
| URL redirect в уже разобранном Retrofit Response | Альтернативная точка интеграции выше штатного player network path | Не эквивалент CELIKOM Child → Factory → DataSource → sealed local file; потребует отдельного архитектурного решения |
| Sentinel key + Cipher passthrough | Демонстрирует, как автор сохраняет оригинальный decrypt pipeline для незашифрованного MP3 | Это другой audio contract; не переносить в A1 без отдельного разрешения и полной проверки |
| Cache invalidation по Track ID и точному replacement URL | Показывает, что cache invalidation — часть аудиоподмены, а не необязательная уборка | DB names/schema и SQLite hook специфичны для этой версии ЯМ; INSERT OR REPLACE глобален |
| Synthetic file-info при серверном отказе | Демонстрирует recovery path для недоступного/удалённого Track ID | Не доказывает publisher Album/edition/duration provenance и не должно использоваться для выдумывания receipt |

**Главное архитектурное наблюдение:** F_ckCensor обходит необходимость в локальном selected-source receipt не потому, что нашёл AlbumId/editionId/duration, а потому что использует другой контракт: реальный `trackId` из `file-info` запроса → replacement URL → штатный Yandex network/decrypt/player pipeline. Это отдельная архитектурная ветка исследования, не исправление текущего A1 publisher-receipt gate.

По действующему A1-299/NEXT-CHAT это не разрешает:
- менять текущую архитектуру;
- отключать `SOURCE_FIRST_BATCH_READ_ONLY=true`;
- подменять или выдумывать publisher receipt;
- обходить sealed-file, identity, generation или ORIGINAL fallback gates;
- создавать BETA109 или owner APK.

Для главного разработчика это **альтернативный конкурентный механизм для оценки**, а не готовый патч и не основание объявлять текущий A1 blocker закрытым.


## 1.11. Разрешение конфликтов в `list_v2.json` и источник duration

По `ReplacementList.parse` и `Meta.parse` установлено:

- `ReplacementList.COMPAT_VERSION = 2.0.0`. Источник с `supportedVersions`, который не удовлетворяет хотя бы одному constraint, пропускается; отсутствующий constraint считается совместимым.
- Для аудио URL сначала собираются `tracksStorages`. Storage-группы более позднего source вставляются в начало общего списка, поэтому совместимый source, расположенный позже в JSON, получает более высокий приоритет.
- Внутри одного storage явная запись `tracks[trackId]` проверяется раньше `trackIds`. Уже найденный Track ID повторно не перезаписывается: первый подходящий URL выигрывает.
- `tracks` поддерживает прямой URL либо значение/объект, которое разрешается через `urlTemplate`; объект может добавить query-параметр `v`. `trackIds` поддерживает строковые/числовые IDs и объект `{id, v}`.
- URL без схемы нормализуется в HTTPS.
- В отличие от аудио URL priority, `Meta.parse` объединяет tracks/albums/artists через `mergeFirst` в исходном порядке sources: первая запись metadata для ID выигрывает. Следовательно, при конфликтующих источниках порядок приоритета аудио URL и metadata может различаться.
- `Meta` дополнительно читает `durationMs` из replacement storage: из object-записей `tracks` и object-записей `trackIds`. Это replacement metadata, а не оригинальная publisher duration.

Для CELIKOM это означает: нельзя брать длительность или album association из F_ckCensor replacement database и объявлять их исходными данными издателя Яндекса. Даже сам конкурент разделяет аудио URL mapping и metadata overlay, а их приоритеты могут отличаться.


## 5. CELIKOM GPL boundary — source audit (2026-12-08)

This section records a technical source audit, not a legal opinion.

### 5.1. Current CELIKOM Xposed module dependency

Inspected:
- `android/native-yandex-hooklab/app/build.gradle.kts`
- `android/native-yandex-hooklab/app/src/main/java/pro/celikom/yandex/nativehooklab/NativeHookEntry.java`
- `android/native-yandex-hooklab/app/src/main/resources/META-INF/xposed/module.prop`
- `android/native-yandex-hooklab/app/src/main/resources/META-INF/xposed/scope.list`

Verified facts:
- The inspected CELIKOM module declares only `compileOnly("io.github.libxposed:api:102.0.0")`.
- The upstream `libxposed/api` project identifies its API license as Apache-2.0.
- Because this dependency is `compileOnly`, it is a compile-time API dependency, not a runtime library packaged by this module.
- The module is an Xposed module scoped to `ru.yandex.music`, loaded into the Yandex process. The inspected entrypoint uses LibXposed hooks.
- The inspected module is explicitly described in source as a read-only research observer; it does not mutate playback or audio source.
- The inspected source/build file does not declare a dependency on F_ckCensor or on F_ckCensor's GPL module.

Conclusion limited to this inspected module: **the LibXposed API dependency itself does not impose GPL on CELIKOM; it is Apache-2.0.** The fact that a module runs in the Yandex process does not by itself make that CELIKOM module GPL. Other copyright/licensing questions about the relationship with the proprietary host application are outside this GPL dependency finding.

### 5.2. LSPatch use found in the current repository

Inspected:
- `android/native-yandex-hooklab/clone_lspatch_loader_zero.py`
- `docs/android/ANDROID-A1-2025-ORIGINAL-INPUT-LSPATCH2-NATIVE-75S-PASS-20261112.md`
- `docs/android/ANDROID-A1-2025-LSPATCH2-NAMESPACED-COEXIST-NATIVE-RESULT-20261112.md`

Verified facts:
- The research scripts pin LSPatch v1.2-487 and verify its JAR SHA-256.
- The LSPatch upstream project declares GPL-3.0.
- The generated research wrapper is checked for embedded `assets/lspatch/loader.dex`, `assets/lspatch/origin.apk`, config and native `liblspatch.so` resources.
- The research workflow uses LSPatch in disposable GitHub Actions Android guests. The referenced handoff explicitly says no owner handset, user login, audio substitution, public release or consumer delivery was performed.
- The script itself marks its output `consumer_release: false`; its module embedding is an optional lab witness path.
- Therefore, the inspected evidence proves LSPatch is used in research APK construction and that its runtime pieces are embedded in those research wrappers. It does **not** prove that the current consumer CELIKOM release APK is distributed with LSPatch, nor that the current A1 owner APK has been released.

### 5.3. F_ckCensor module is a separate GPL component

- The F_ckCensor Android repository declares GPL-3.0.
- Its module build uses `compileOnly("de.robv.android.xposed:api:82")`; this is distinct from CELIKOM's inspected LibXposed API 102 dependency.
- The module's Xposed entrypoint is loaded into the Yandex Music process and hooks Yandex methods.
- If CELIKOM adopts or modifies this module, that creates an additional GPL/source-compliance question. Do not assume it is covered merely by publishing LSPatch sources.
- The GNU GPL FAQ treats plugin/host combinations as fact-specific and says intimate in-process linking and shared data structures can constitute one combined program. This is an important issue to send to counsel, not a final determination that every Xposed module necessarily changes the license of every host.

### 5.4. What this means for the planned manual source-export folder

The owner's preferred workflow is **not a repository mirror and not a two-GitHub automated connection**.

Proposed workflow:
1. Keep the existing CELIKOM monorepo as the sole development source of truth.
2. Keep the monorepo private at the planned release stage, after the existing ADR-0002 backup, credential, CI and secret checks.
3. At an explicitly approved release checkpoint, prepare a versioned staging directory inside the private repository, e.g. `compliance-export/android/<release-version>/`.
4. That directory must contain the complete legally required Corresponding Source for the actual GPL-covered distributed components, exact source revisions, required build/install scripts, license texts, copyright notices and a manifest of APK/component hashes. It must not include unrelated private CELIKOM source, secrets, credentials, production data or Yandex proprietary APK payloads unless a separate legal basis requires/permits them.
5. The owner manually copies/uploads that frozen directory to a separate public repository. No cross-repository automation, token, mirror or second working copy is required.
6. For every later distributed Android release, regenerate a new versioned export from the exact release commit. Never manually maintain a second editable source tree.
7. Before each export, perform a scope review: the required Corresponding Source may be larger than one module if the distributed GPL component is modified or combined with other code. A folder containing only a convenient subset is not sufficient if GPLv3 requires more.

This is a workable **operational** workflow. It does not by itself settle whether CELIKOM's proprietary module is a separate work or part of a GPL-covered combined work. That classification must be resolved before commercial Android distribution.

### 5.5. Required legal review questions

Counsel should receive the exact source tree, build scripts and final APK composition and answer:
- Does the distributed LSPatch loader/runtime combine with the patched Yandex APK as a GPL-covered combined work, and what Corresponding Source is required for our distribution model?
- Is CELIKOM's Xposed module, which runs in the Yandex process through LibXposed API 102 (Apache-2.0 compileOnly), a separate work or part of a combined work with any GPL component we distribute?
- If the F_ckCensor GPL module is adopted, does its in-process Xposed integration with the proprietary Yandex host create a license incompatibility or require permission/exception from relevant copyright holders?
- Exactly which source files, generated resources, build scripts and installation information must be included in the public export for each shipped APK?
- Can the browser extension, backend, website and admin application remain proprietary and outside that Corresponding Source based on the actual process/API boundaries?

No release/legal clearance is implied by this source audit.


## 6. F_ckCensor Android — source-level behavioral findings (2026-12-08)

Inspected public source revision: [fcensor-data/F_ckCensorAndroid @ 9125d098abd2a050e64e85f972a600ff22499184](https://github.com/fcensor-data/F_ckCensorAndroid/commit/9125d098abd2a050e64e85f972a600ff22499184). The owner-supplied APK and this source revision have not been proven byte-for-byte/build-for-build identical.

The Android module's main audio strategy is a **Retrofit file-info response rewrite**: it identifies a matching `file-info` request, resolves a replacement by Track ID, and rewrites the response DTO's source URL/codec/key/bitrate before Yandex consumes it. The module pairs this with a special `Cipher` pass-through hook. It separately contains:
- an error-response rescue path that supplies a synthetic file-info JSON body for mapped tracks when the server returns an error;
- a Gson `JsonReader` interception layer for metadata JSON (tracks/albums/artists/search/artist profiles/likes);
- stale `tracks_cache` / `tracks_cache_mirror` cleanup;
- a narrowly matched `INSERT OR ABORT` → `INSERT OR REPLACE` cache insertion adjustment.

The separate Android wrapper runs LSPatch, embeds the module and re-signs Yandex APK splits; this is not the CELIKOM module target.

CELIKOM's current LibXposed API 102 module is still a read-only observer with `ALLOW_SOURCE_MUTATION=false`; it does not currently implement those F_ckCensor response, cipher, metadata or cache mutations. The detailed exact-source links, evidence limits, current CELIKOM file inventory, experiment sequence and explicit exclusions are in [A1-FCKCENSOR-ANDROID-MODULE-REWORK-HANDOFF-20261208.md](A1-FCKCENSOR-ANDROID-MODULE-REWORK-HANDOFF-20261208.md).

**Important boundary:** F_ckCensor's repository is GPL-3.0. No GPL source, code, identifiers, magic-key constant, implementation or LSPatch wrapper is to be copied into CELIKOM. The response-boundary idea is a research reference only. The Cipher pass-through path conflicts with the current A1 restriction against weakening DRM/authentication boundaries; do not implement it without a separate explicit decision. Preserve all A1 identity, publisher receipt, signed-grant, sealed-file, ORIGINAL fallback, Next, seek and selected-Renderer requirements.

## 7. Deferred legal/source-copy checkpoint

The owner explicitly chose **no mirror and no automated synchronization**. After the Android version is fully working and owner-accepted, and before any public release/distribution, reopen [A1-POST-MOBILE-GPL-REVIEW-AND-MANUAL-SOURCE-COPY-GATE.md](A1-POST-MOBILE-GPL-REVIEW-AND-MANUAL-SOURCE-COPY-GATE.md). At that time review the exact final APK/component composition, settle the legal obligations, and only then prepare a versioned static folder for the owner to copy manually into a separate GitHub repository. Do not publish or create that repository now.
