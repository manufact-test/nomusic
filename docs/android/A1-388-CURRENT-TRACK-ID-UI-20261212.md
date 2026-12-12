# CELIKOM A1-388 — неверный источник Track ID в панели
Дата обновления: 12.12.2026

## Итог проверки владельцем

A1-388 проверена пользователем на устройстве. Результат: НЕ ПРИНЯТА.

Строка ID в панели появилась и меняется при переключении песен, но это не тот Track ID, который использует сам Яндекс. На песне «Как в 2010» отображается значение «1»; на других песнях показываются другие короткие/несовпадающие значения. Это не решает задачу.

A1-388 нельзя считать готовой или успешной сборкой. Повторно её не выдавать как исправление.

## В чём конкретно ошибка A1-388

В панели выведен не тот источник:

1. NativeCurrentSong.Metadata.from() получает id из MediaSession METADATA_KEY_MEDIA_ID или METADATA_KEY_MEDIA_URI.
2. NativeCelikomWebPanel.publishSongState() передаёт song.id в событии current-song.
3. NATIVE_JS renderCurrentSong() выводит currentSongState.id в строку data-track-id.

Таким образом, строка показывает значение из MediaSession metadata. Код не подключил к ней настоящий publisher Track ID, который уже присутствует в существующем вызове FileInfo API.

Событие CUSTOMER_CURRENT_SONG / IDENTITY / EXACT_TRACK_ID само по себе не доказывает, что MediaSession ID совпадает с настоящим publisher Track ID.

## Где уже есть правильный Track ID

Не нужно искать другой источник и не нужно создавать новый механизм.

Правильное значение уже приходит в существующий вызов Yandex FileInfo API:

1. PublisherTrackIdProxyContract.inspect() определяет точный метод FileInfoApi и его параметр с аннотацией Query("trackId").
2. В существующем proxy hook в ExitCallsiteWitness.java берётся values[known.trackArgumentIndex]. Это исходный аргумент publisher API, а не MediaSession mediaId.
3. Этот же аргумент уже передаётся в STAGE_B_AUDIO.onPublisherAnnotatedTrackId(...).
4. Для FileInfo API он также проходит через rememberFileInfoRequestTrackId(...), после чего используется в warmFileInfoGrantFromPublisherTrackId(...).

Важная деталь: rememberFileInfoRequestTrackId() сейчас сохраняет digest для корреляции запросов, а recordPublisherFileInfoRequest() обслуживает существующую проверку Restore. Эти методы не передают исходное значение в интерфейс CELIKOM. Поэтому правильный ID уже есть в коде, но UI получает другой ID.

В StageBAudioEvidence уже существует работа с publisher Track ID и связями исходных Track/Album объектов. Если для привязки к текущей песне нужен контекст, использовать только эту существующую связь. Не брать произвольный последний ID от другой песни.

## Что подтверждает последняя диагностика

Файл владельца: CELIKOM-A1-Diagnostics-1797103562722.txt.

- CUSTOMER_CURRENT_SONG / ACTIVE_MEDIASESSION / OBSERVER_READY — существующий MediaSession observer установлен (строка 118).
- FILEINFO_REQUEST / TRACK_ID_CAPTURED зафиксирован в двух корреляциях (строки 435 и 548).
- В обеих корреляциях видны Resolve APPROVED, принятый grant, FILEINFO_GRANT READY и DTO_PATCH APPLIED (строки 435–471 и 548–584).
- Это подтверждает, что правильная точка с publisher Track ID уже вызывается и что существующая цепочка FileInfo/Resolve до DTO patch проходит. Это не доказывает, что данный ID попадает в UI.
- В диагностике нет открытого значения Track ID: не подставлять в документы или код выдуманные числовые значения.
- Диагностика отдельно сообщает CURRENT_SOURCE_ID_UNAVAILABLE / NO_CREATOR_KEY_MATCH для корреляции исходного source (строки 452 и 565). Не обходить это глобальным «последним ID»: отображать ID только когда он однозначно относится к текущей песне.
- MAINLINE_AUDIT_PROOF сообщает EXACT_DTO_CIPHER_JOIN_UNPROVEN_TEMPORAL_ONLY (строка 804). Не объявлять на основании этой диагностики аудиотракт полностью доказанным.

## Следующая задача — исправить только передачу ID в UI

Цель: в существующей строке «ID трека» панели CELIKOM показывать точный Track ID из существующего publisher FileInfo API вызова для текущей песни.

Сделать:
1. Взять точное значение из уже установленного proxy hook: values[known.trackArgumentIndex] для подтверждённого FileInfoApi метода с Query("trackId").
2. Передать это значение через существующий путь состояния/событие current-song в уже существующую строку data-track-id.
3. Название и исполнитель продолжать брать из существующего MediaSession metadata.
4. Не показывать ID, если его связь с текущей песней не подтверждена; при смене песни старый ID должен сразу исчезать, а не оставаться от предыдущего трека.
5. Сохранить внутреннюю логику NativeCurrentSong и version-status/Suggest/Upload. Не подменять внутренний song.id на новое значение вслепую: сначала сохранить его действующую семантику, а правильный publisher ID использовать для отображения в UI.
6. Внести минимальное изменение в существующий путь. После исправления собрать одну приватную APK для проверки владельцем.

Запрещено:
- снова выводить ID из MediaSession mediaId/mediaUri и считать его publisher Track ID;
- создавать второй поиск песни, новый detector/observer/player, polling, отдельный запрос к Яндексу или новую систему слежения;
- придумывать ID по названию/исполнителю, использовать случайный или глобальный последний ID;
- менять аудиотракт, MAINLINE-1, frozen audio baseline, backend, signer, package identity;
- менять Start / Stop / Original или возвращаться к этим задачам в рамках этой работы;
- тратить следующий проход на повторный обзор всей архитектуры или повторный сбор диагностик вместо исправления и сборки.

## Рабочая точка

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Android code HEAD: df77b4004e3aff3a546481e1cb8becbf167a1970
- Documentation HEAD: актуальный HEAD рабочей ветки; handoff-инструкции — в docs/android/NEXT-CHAT.md.
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.
- MAINLINE-1 не менять.

## A1-388 APK — проверена и отклонена

- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-9265c2e191d506d267db
- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-9265c2e191d506d267db/CELIKOM-A1-388-TRACK-VERSION-STATUS-HONOR50-20261212.apk
- SHA-256: 9f7be6c9246225b80f75149be8e9c2605e0fbdd6a9b68e4f90fba57a8b96255c
- Size: 71,966,700 bytes.
- Signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- UPDATE_EXISTING only; fresh install запрещён.
- APK была build-only: emulator runtime test не проводился. Пользовательская проверка показала неправильный ID. Эту сборку не считать успешной.

## Критерий готовности следующей APK

- Для «Как в 2010» показывается настоящий publisher Track ID из FileInfo API, а не «1».
- При переключении на другую песню отображается её собственный publisher Track ID.
- Старый ID не остаётся после смены песни.
- Название/исполнитель остаются правильными.
- Внутренние статусы версии и существующие действия не ломаются.
- Сборка проходит обязательные проверки; APK собирается с UPDATE_EXISTING и правильной подписью.
- Пользователю отдаётся готовая APK и коротко указывается, что именно проверять. Не выдавать build-only проверки за подтверждение работы на устройстве.
