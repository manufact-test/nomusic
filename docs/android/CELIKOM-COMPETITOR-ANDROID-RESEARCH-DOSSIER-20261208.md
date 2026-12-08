# CELIKOM — единое досье по конкурентным Android-реализациям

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

## 2. ChromaSync — отдельный APK (параллельное исследование, ожидается)

**Ответственный чат:** параллельный чат, которому пользователь передаст другой APK ChromaSync.

Пока не заполнено. Исследователь должен:
- зафиксировать имя, версию, размер и SHA-256 полученного APK;
- извлечь и перечислить embedded APK, DEX, LSPatch/LSPosed модули, origin.apk и ресурсы;
- найти package/version и точный embedded source revision, если он присутствует;
- проверить публичные репозитории, релизы и commit history разработчика;
- сравнить найденную реализацию с уже описанным F_ckCensor, не повторяя его анализ;
- отдельно отметить точные узлы, которые подтверждают/опровергают ChromaSync 3.0.1 crosswalk A1;
- не делать вывод о runtime success без логов/реального теста;
- добавить результаты сюда, не меняя раздел 1.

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
