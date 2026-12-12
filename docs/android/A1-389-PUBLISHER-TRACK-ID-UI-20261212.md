# A1-389 — publisher Track ID в current-song UI

**Статус:** кодовая часть внесена; приватная APK UPDATE_EXISTING собирается отдельным build-only workflow. Runtime-проверка на телефоне ещё не выполнена.

## Исходное состояние

A1-388 отклонена: строка `data-track-id` выводила `NativeCurrentSong.Snapshot.id`, то есть MediaSession ID. Для «Как в 2010» это короткое значение `1`, а не настоящий publisher Track ID.

## Реализация

- В существующий event `current-song` добавлено отдельное поле `publisherTrackId`.
- Название, исполнитель, внутренний `id`, revision, статусы версии, Suggest и Upload оставлены без изменения.
- Источник publisher ID — существующая FileInfo API аргументация `values[known.trackArgumentIndex]`, контракт определяется существующей аннотацией `Query("trackId")`.
- Позднее точное разрешение ID передаётся через отдельный UI-only callback из `NativeRendererStreamEvidence` в `NativeEarlySourceLifecycleBridge`.
- UI getter возвращает ID только при успешном исходном setter, подтверждённом текущем renderer source read и совпадении поколения.
- Для FileInfo request сохраняется revision текущего MediaSession. ID не переносится на другой revision; старый кандидат очищается при invalidation нового source generation.
- Если точная связь не подтверждена, UI показывает «ID трека: не определён». MediaSession ID как запасной вариант не используется.

## Ограничения

Не создавались поиск песни, detector, observer, player, polling или дополнительные запросы к Яндексу. UI-only late callback не меняет NativeSourceBatchTrace, grants, lifecycle admission или аудиомаршрут.

Не менялись:
- MAINLINE-1 и frozen audio baseline;
- аудиотракт;
- Start / Stop / Original;
- backend, signer, package identity и режим UPDATE_EXISTING.

## Коммиты

- Android code HEAD: `cf4232a7d8db8e27e5dcdc5f4f268addc5f6c741`
- Документационная база до A1-389 handoff: `91c93215ff5f6e88d6801266aa575117e87659c8`

## Сборка и проверка

Workflow: `.github/workflows/android-a1-389-owner-build-only.yml`

Ожидаемое имя APK: `CELIKOM-A1-389-PUBLISHER-TRACK-ID-HONOR50-20261212.apk`

CI выполняет Gradle build, JVM regression tests, package/signer checks и создаёт только unpublished draft release. Android runtime/audio tests не выполняются.

Ручная проверка: `A1-389-HONOR50-OWNER-MANUAL-TEST-RU.txt`. Сборка принимается только если «Как в 2010» показывает длинный publisher Track ID, а при переключении ID очищается и затем меняется на ID нового трека. Пустое значение не считается успешным результатом.
