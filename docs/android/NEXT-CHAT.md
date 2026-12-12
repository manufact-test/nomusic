# CELIKOM Android A1 — NEXT CHAT
Дата: 12.12.2026

## Сначала прочитать
1. Этот файл.
2. docs/android/A1-388-CURRENT-TRACK-ID-UI-20261212.md — актуальная задача, точная причина ошибки и критерии готовности.
3. docs/android/A1-386-EXACT-STOP-FRESH-RESELECT-IN-PROGRESS-20261212.md — только история и ограничения. A1-386/A1-387 заново не начинать.

## Рабочая точка
- GitHub: manufact-test/nomusic
- Ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Android code HEAD: df77b4004e3aff3a546481e1cb8becbf167a1970
- Documentation HEAD: текущий HEAD этой ветки (последний documentation commit).
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.
- MAINLINE-1 не менять.

## Что произошло
Пользователь скачал и проверил A1-388. Она НЕ принята: строка ID появилась, но показывает не настоящий Yandex publisher Track ID. На «Как в 2010» выводится «1», на других песнях — несовпадающие значения.

Причина уже найдена в коде. A1-388 вывела в интерфейс MediaSession mediaId/mediaUri, а не тот Track ID, который Яндекс передаёт в собственный FileInfo API.

## Что именно нужно сделать
Исправить только передачу уже существующего publisher Track ID в строку «ID трека» панели CELIKOM.

Правильная точка уже существует:
- PublisherTrackIdProxyContract.java определяет точный FileInfoApi метод и параметр с аннотацией Query("trackId").
- В существующем proxy hook ExitCallsiteWitness.java исходный ID уже доступен как values[known.trackArgumentIndex] при known.originalFileInfoApi.
- Это значение уже передаётся в STAGE_B_AUDIO.onPublisherAnnotatedTrackId(...), rememberFileInfoRequestTrackId(...) и warmFileInfoGrantFromPublisherTrackId(...).

Сейчас этот ID не доходит до UI. rememberFileInfoRequestTrackId() хранит digest для корреляции, а recordPublisherFileInfoRequest() используется для Restore; это не передача ID в панель.

Неправильная цепочка A1-388:
- NativeCurrentSong.Metadata.from() берёт ID из MediaSession METADATA_KEY_MEDIA_ID / METADATA_KEY_MEDIA_URI.
- NativeCelikomWebPanel.publishSongState() передаёт song.id.
- NATIVE_JS renderCurrentSong() печатает currentSongState.id.

Нужно:
1. Взять точное значение из существующего FileInfoApi аргумента Query("trackId").
2. Передать его через существующее событие current-song в уже существующую строку data-track-id.
3. Название и исполнитель оставить из текущего MediaSession metadata.
4. Связать ID именно с текущей песней через уже имеющийся контекст publisher Track/Album в StageBAudioEvidence. Не использовать произвольный глобальный последний ID.
5. Если точная связь с текущей песней не подтверждена — очистить строку и показать «ID трека: не определён». При смене песни старый ID не должен оставаться.
6. Не менять внутренний song.id и version-status/Suggest/Upload вслепую. Для строки отображения можно передать отдельное поле в том же событии current-song; не создавать отдельную подсистему состояния.

## Чего НЕ делать
- Не использовать MediaSession mediaId/mediaUri как publisher Track ID.
- Не искать песню заново и не добавлять второй механизм определения.
- Не создавать новые detector, observer, player, polling, запрос к Яндексу или систему слежения.
- Не выводить ID из названия/исполнителя и не брать случайный «последний ID».
- Не начинать новый разбор диагностики и архитектуры. Последняя диагностика уже приложена и разобрана; она показывает, что FileInfo Track ID capture и существующая цепочка Resolve → grant → DTO patch уже вызываются, но ID не передан в UI.
- Не делать диагностическую APK и не отдавать повторно A1-388.
- Не менять аудиотракт, MAINLINE-1, frozen audio baseline, backend, signer, package identity.
- Не менять Start / Stop / Original. Эти задачи вне текущей работы.

## Последняя диагностика — что она подтверждает
Файл: CELIKOM-A1-Diagnostics-1797103562722.txt.
- MediaSession observer: OBSERVER_READY.
- FileInfo API: TRACK_ID_CAPTURED в двух корреляциях.
- В обеих корреляциях есть Resolve APPROVED, grant accepted, FILEINFO_GRANT READY и DTO_PATCH APPLIED.
- Это не означает, что ID уже выведен в CELIKOM UI.
- Диагностика не содержит открытых числовых ID — ничего не выдумывать.
- В source join есть CURRENT_SOURCE_ID_UNAVAILABLE / NO_CREATOR_KEY_MATCH. Поэтому не показывать ID, если текущая привязка не доказана.
- Полное подтверждение аудиосвязки DTO → Cipher в этой диагностике отсутствует; аудиотракт сейчас не трогать.

## Что требуется от следующего чата
Не присылать промежуточные диагностические APK и не просить пользователя снова собирать диагностику. Сразу внести минимальное исправление в существующий путь, прогнать необходимые проверки, собрать одну приватную APK для UPDATE_EXISTING и отдать её пользователю.

Перед выдачей проверить:
- В UI для «Как в 2010» отображается настоящий publisher Track ID, а не «1».
- При переключении песни ID меняется на ID нового трека.
- Старый ID очищается, если новая песня ещё не получила подтверждённый publisher ID.
- Название и исполнитель остаются корректными.
- Существующие version-status, Suggest/Upload и текущие действия не сломаны.
- APK собрана с правильной подписью и режимом UPDATE_EXISTING; свежую установку не предлагать.
- Не публиковать APK и не называть build-only проверки подтверждением работы на устройстве.

Главная мысль: правильный Track ID уже есть в существующем вызове FileInfo API. Нужно передать именно его в уже существующую строку интерфейса. Ничего заново не искать и не изобретать.
