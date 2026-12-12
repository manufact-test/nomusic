# CELIKOM Android A1 — NEXT CHAT
Дата: 12.12.2026

## Сначала прочитать
1. Этот файл.
2. `docs/android/A1-388-CURRENT-TRACK-ID-UI-20261212.md` — текущая задача, код, проверки и APK.
3. `docs/android/A1-386-EXACT-STOP-FRESH-RESELECT-IN-PROGRESS-20261212.md` — история A1-386/A1-387 и ранее принятые ограничения. Не начинать эти задачи заново.

## Рабочая точка
- GitHub: `manufact-test/nomusic`
- Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android code HEAD: `df77b4004e3aff3a546481e1cb8becbf167a1970`
- Documentation: текущий HEAD этой ветки.
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN, не менять.
- MAINLINE-1 не менять.

## Последняя задача — A1-388: вывести существующий Track ID
Пользователь просил не создавать новый поиск или второй детектор, а вывести в CELIKOM тот ID, который уже определён для текущей песни.

Сделано:
- `NativeCurrentSong` уже получает Track ID из существующего MediaSession через `NativeYandexTrackLink`.
- `CURRENT_CUSTOMER_SONG` уже хранит этот ID.
- `NativeCelikomWebPanel.publishSongState()` уже передавал `song.id` в интерфейс.
- В `renderCurrentSong()` добавлен только вывод того же `currentSongState.id` под названием и исполнителем.
- При отсутствии песни показывается «ID трека: не определён».
- Нового поиска, нового запроса к Яндексу или второго механизма определения нет.
- Аудиокод и frozen audio baseline не менялись.

## Проверки и APK
- Android module build: PASS.
- UI security contract, JS syntax и canonical CSS: PASS.
- NativeCurrentSong / NativeYandexTrackLink / NativeDiagnosticAccess tests: PASS.
- Owner build/export safety tests и source XAPK verification: PASS.
- Owner signer verified; install mode UPDATE_EXISTING.
- Build-only workflow `49014735888`: SUCCESS.
- Draft APK и SHA-256 находятся в `A1-388-CURRENT-TRACK-ID-UI-20261212.md`.
- Это build-only сборка: emulator runtime test и аудиотест не проводились; устройство не затрагивалось. Не считать runtime PASS или продуктовым релизом.

## Что делать дальше
Не возвращаться к диагностике и не переписывать уже существующую логику. Пользователь должен установить APK только поверх текущей версии (UPDATE_EXISTING) и проверить:
1. На известной песне в панели виден правильный ID.
2. При переключении песни название, исполнитель и ID обновляются вместе.
3. Старый ID не остаётся привязанным к новой песне.

В этой проверке не нажимать Start / Stop / Original, не загружать MP3, не очищать данные и не выходить из аккаунта. Диагностический TXT заранее не запрашивать.

Если пользователь подтвердит, что ID отображается и обновляется правильно, только тогда обсуждать следующий шаг. Не придумывать дополнительные механизмы определения песни.
