# A1-390 — статус версии текущей песни и исправление интерфейса

Дата задачи: 12.12.2026  
Результат сборки: 13.12.2026

> **Важное обновление 13.12.2026:** A1-390 не считать принятой или полностью завершённой. Сборка и тесты прошли, но новая диагностика владельца показала, что статусная связка всё ещё не использует единый publisher Track ID. Следующая задача — A1-391: docs/android/A1-391-EXISTING-TRACK-ID-TO-VERSION-STATUS-BUTTONS-HANDOFF-20261213.md. Не просить владельца проверять старую A1-390 APK.

## Статус A1-390 на момент сборки

Приватная owner-test APK собрана. Владелец не подтвердил корректность нижнего статуса и двух кнопок. Runtime-приёмки нет.

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Final checkout/code HEAD: 44154108c0414c91e8c76d31eb5a715b903b8eb9
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN
- Build workflow run: [49028400150](https://github.com/manufact-test/nomusic/actions/runs/49028400150) — success
- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-d26c8f31e7978de89f2c
- APK: CELIKOM-A1-390-CURRENT-SONG-VERSION-STATUS-HONOR50-20261213.apk
- APK size: 71,966,700 bytes
- APK SHA-256: 89d1d3b5450a7bfd6c10747480baee476de88a5f65c20bc1cf6bc815ef19c5dd
- Signer provenance: PERSISTENT_OWNER_SIGNER
- Signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf
- owner_apk_signer_verified=true
- owner_apk_install_mode=UPDATE_EXISTING
- single_apk_achieved=true
- native_runtime_tested=false, audio_or_account_tested=false, owner_phone_touched=false
- Draft only. Product release was not published.

## Что было сделано

- Сохранён существующий FileInfo API hook и точный аргумент values[known.trackArgumentIndex].
- Сохранена связь publisher Track ID с revision через rememberFileInfoRequestTrackId().
- Учтён ранний Stage B prefetch: revision повторно читается при принятии signed grant.
- Удалены строка ID из панели, её JS-рендеринг и поле publisherTrackId из current-song UI event.
- Сохранены существующие состояния и правила кнопок approved / pending / none.

## Что выявлено после A1-390 — не повторять прежнюю ошибку

В исходниках на code HEAD 44154108c0414c91e8c76d31eb5a715b903b8eb9 остаются три незамкнутые связи:

1. В статическом блоке ExitCallsiteWitness callback NATIVE_EARLY_ADMISSION.setCurrentSongUiRefresh(CURRENT_CUSTOMER_SONG::refresh) только повторно публикует состояние песни. Он не запускает существующую refreshCustomerSongStatus(), когда становится доступен точный publisher ID.
2. refreshCustomerSongStatus() строит tracks/version-status с pinned.id, то есть с MediaSession ID, а не с publisher Track ID.
3. NativeCelikomWebPanel.publishSongState() передаёт song.id в hasFreshFileInfoGrant() и hasVerifiedCurrentTrackReplacement(), хотя эти owner-проверки индексируются по точному publisher Track ID.

Дополнительно нельзя передавать publisher ID в markCurrentCustomerSongVersionApproved() без проверки: текущая реализация этого метода сравнивает его с NativeCurrentSong.Snapshot.id (MediaSession ID). Для принятого publisher grant уже есть revision-bound путь markCurrentCustomerSongVersionApprovedFromAcceptedGrant() / markCurrentCustomerSongVersionApprovedForRevision().

## Последняя диагностика владельца

- CUSTOMER_CURRENT_SONG / IDENTITY / EXACT_TRACK_ID подтверждает работу MediaSession identity path, но не доказывает, что этот ID — publisher Track ID.
- CUSTOMER_VERSION_STATUS / PRESENCE_OK / NONE показывает ответ текущего presence-запроса. Поскольку запрос использует pinned.id, это не доказательство отсутствия версии для publisher Track ID.
- В сводных счётчиках этого экспорта ISSUER_HANDLER_INVOKE, ISSUER_TRACKID и FILEINFO_REQUEST_PREFETCH_CALL имеют NONE. Не выдумывать publisher ID и не считать MediaSession ID эквивалентным ему.

Полный план исправления — только в A1-391. Старые этапы и детали ниже сохраняются как история сборки, а не как критерий завершения.

## Историческая реализация A1-390

### Связь signed grant с revision

- NativeOwnerControlPlane получает resolver существующей связи через this::recentFileInfoRequestSongRevision.
- Stage B может начать prefetch раньше, чем FileInfo hook вызовет rememberFileInfoRequestTrackId(). Поэтому при принятии grant revision повторно читается из сохранённой FileInfo-связи.
- NativeCurrentSong.grantRevisionForCurrentSong(requestRevision,current) принимает grant только если request revision известна и совпадает с текущей revision.
- Перед обновлением статуса проверяются request revision, сохранённая revision grant, валидность signed grant, owner epoch и текущая revision.

### UI

- Удалена строка «ID трека» и её CSS.
- Удалены поле publisherTrackId из current-song UI event и JS-рендеринг ID.
- Название и исполнитель не менялись.
- Логика canSuggest / canUpload и существующее скрытие кнопок не переписывались.

### Проверки сборки A1-390

- JVM NativeCurrentSongTest: publisher Track ID может отличаться от MediaSession ID; grant для той же request revision принимается.
- Отсутствующая request revision -1 не привязывается к текущей песне позднее.
- Grant для старой revision R не утверждает новую revision R+1.
- Существующие тесты состояний проверяют approved / pending / none и доступность обеих кнопок.
- Python source-contract test проверяет неизменность существующего FileInfo capture, повторное чтение revision при принятии grant и отсутствие ID в UI.
- Build-export tests проверяют отдельное имя A1-390, UPDATE_EXISTING и отсутствие runtime report.
- Gradle module build и тесты финального workflow прошли.

## APK A1-390 — историческая сборка, не просить проверять повторно

[Скачать CELIKOM A1-390 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-d26c8f31e7978de89f2c/CELIKOM-A1-390-CURRENT-SONG-VERSION-STATUS-HONOR50-20261213.apk)

Установка была предусмотрена только как UPDATE_EXISTING, с прежней подписью. Не удалять приложение, не очищать данные, не выходить из аккаунта.

## Ограничения для продолжения

- Не создавать новые detector, observer, player, polling, поиск песни или дополнительные запросы к Яндексу.
- Не добавлять привязки по названию/исполнителю, renderer-кандидату или произвольному ID.
- Не менять Start / Stop / Original, аудиотракт, MAINLINE-1 и frozen audio baseline.
- Не менять backend, signer и package identity.
- Актуальная задача, порядок работ и критерии приёмки находятся в A1-391.
