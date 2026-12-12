# CELIKOM A1-388 — вывод существующего Track ID в панели
Дата: 12.12.2026

## Задача и решение
Нужно было показать в панели CELIKOM тот Track ID, который уже определён существующим механизмом текущей песни. Повторно искать песню или создавать второй механизм определения запрещено.

Использована готовая цепочка:
1. `NativeCurrentSong.Metadata` получает ID из существующего MediaSession через `NativeYandexTrackLink.trackId(...)`.
2. Единый `CURRENT_CUSTOMER_SONG` хранит ID текущей песни.
3. `NativeCelikomWebPanel.publishSongState()` уже передавал `song.id` в событие `current-song`.
4. В `NativeCelikomWebPanel.renderCurrentSong()` добавлен только вывод этого же `currentSongState.id` в строку «ID трека: ...» под названием и исполнителем.

Если текущая песня не определена, показывается «ID трека: не определён». При смене песни строка обновляется вместе с названием и исполнителем.

Не добавлялись новый поиск, новый запрос к Яндексу, второй детектор, новый источник Track ID или новый статусный объект. Изменён только UI-вывод существующего ID. Исходный CSS расширения оставлен без изменений; дополнительный стиль расположен в Android MOBILE_CSS.

## Рабочая точка
- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android code HEAD: `df77b4004e3aff3a546481e1cb8becbf167a1970`
- Build-only trigger commit: `b26fc2b87d8078894d4b846bd938c51c6ae67a85`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN
- MAINLINE-1 не менять.

## Проверки
- Android CELIKOM module build: PASS.
- Account/UI security contract: PASS.
- Canonical extension CSS equality: PASS.
- JavaScript syntax check: PASS.
- `NativeDiagnosticAccessTest`: PASS.
- `NativeYandexTrackLinkTest`: PASS.
- `NativeCurrentSongTest`: PASS.
- Owner build/export safety tests: PASS.
- Exact publisher-signed source XAPK verification: PASS.
- Persistent owner signer verification: PASS.
- APK release asset SHA-256 and size match provenance: PASS.

Workflow: `49014735888` — SUCCESS.
Это build-only путь: Android emulator runtime test не запускался, аудио не тестировалось, HONOR 50 не затрагивался.

## Приватная тестовая APK
- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-9265c2e191d506d267db
- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-9265c2e191d506d267db/CELIKOM-A1-388-TRACK-VERSION-STATUS-HONOR50-20261212.apk
- SHA-256: `9f7be6c9246225b80f75149be8e9c2605e0fbdd6a9b68e4f90fba57a8b96255c`
- Size: 71,966,700 bytes.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Signer verified and matches installed certificate.
- Install mode: `UPDATE_EXISTING` only. Fresh install запрещён.
- Draft only; не опубликована.
- Runtime verdict: `OWNER_PACKAGE_ONLY_BUILD_READY_NOT_RUNTIME_TESTED`. Не считать runtime PASS или акустическим подтверждением.

## Ручная проверка
Инструкция включена в APK и хранится в `docs/android/A1-388-HONOR50-OWNER-MANUAL-TEST-RU.txt`.

Основная проверка:
1. Запустить известную песню и открыть CELIKOM.
2. Убедиться, что под названием показан правильный существующий Track ID.
3. Переключить песню: название, исполнитель и ID должны измениться вместе; старый ID не должен оставаться.
4. Проверить, что статус версии относится к тому же текущему треку.

Не нажимать Start, Stop или Original. Не загружать MP3, не очищать данные и не выходить из аккаунта. Диагностический TXT заранее не нужен.

## Ограничения
- Эта сборка нужна только для проверки вывода существующего ID в UI и связи его с текущей песней.
- Аудиотракт и frozen audio baseline не изменялись.
- Не публиковать APK и не считать её продуктовым релизом.
