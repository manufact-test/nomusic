# CELIKOM Android A1 — NEXT CHAT

Продолжение существующей разработки. Не начинать с нуля и не менять принятые архитектурные решения.

**GitHub:** manufact-test/nomusic  
**Рабочая ветка:** experiment/android-a1-metrica-init-state-observer-arm13-20261112  
**Android code HEAD:** cf4232a7d8db8e27e5dcdc5f4f268addc5f6c741  
**Frozen audio baseline:** 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN

## Сначала прочитать
1. docs/android/A1-390-CURRENT-SONG-VERSION-STATUS-UI-20261212.md — единственная актуальная задача.
2. docs/android/A1-386-EXACT-STOP-FRESH-RESELECT-IN-PROGRESS-20261212.md — только ограничения, ничего из аудиозадач не выполнять.
3. docs/android/A1-389-PUBLISHER-TRACK-ID-UI-20261212.md — только чтобы понять, что было сделано неправильно и что нужно убрать. A1-389 отклонена.
4. docs/android/A1-389-HONOR50-OWNER-MANUAL-TEST-RU.txt устарела. Не просить владельца проверять ID.

## Что делаем сейчас
A1-390: исправляем только статус наличия версии CELIKOM у уже определённой текущей песни и связанное состояние кнопок.

На последнем скриншоте:
- песня «Как в 2010 — Татем, Ямыч Восточный Округ» определяется правильно;
- в интерфейсе ошибочно добавлена строка «ID трека: не определён» — её нужно удалить полностью;
- статус говорит, что версия CELIKOM не загружена;
- «Загрузить версию» и «Предложить песню» остаются доступными, хотя версия CELIKOM уже воспроизводится.

Точный publisher Track ID уже находится в существующем FileInfo API hook: Query("trackId") → values[known.trackArgumentIndex]. В rememberFileInfoRequestTrackId() уже сохраняется digest точного ID и revision текущей песни в момент запроса. Использовать эту существующую request revision при принятии уже существующего signed grant. Не строить новую привязку через renderer-кандидат, MediaSession ID, название или исполнителя. Подробный разбор разрыва и точные методы — в A1-390.

Важно: NativeCurrentSong.State и NATIVE_JS уже умеют скрывать Suggest/Upload при approved/pending. Не переписывать кнопки. Нужно добиться правильного versionStatus в том же состоянии текущей песни.

## Порядок работы
1. Открыть только методы, перечисленные в A1-390: FileInfo proxy hook, rememberFileInfoRequestTrackId/recentFileInfoRequestSongRevision, warmFileInfoGrantFromPublisherTrackId, принятие signed grant и обновление versionStatus.
2. Исправить передачу подтверждения по сохранённой request revision. Защитить от позднего grant после смены песни и от смены owner epoch.
3. Удалить лишнюю строку ID трека из панели, JS-рендеринга и ненужное поле publisherTrackId в current-song UI event. Сам захват точного ID в FileInfo API не трогать.
4. Добавить узкие регрессионные тесты на approved для той же revision, запрет переноса после смены песни, защиту от позднего none и состояния кнопок.
5. Собрать одну приватную APK: UPDATE_EXISTING, прежние package identity и signer. Не делать fresh install и не публиковать.
6. Передать готовую APK владельцу. Проверяем только статус и доступность двух кнопок.

## Жёсткие ограничения
- Не собирать диагностики и не начинать новый аудит. Не просить пользователя присылать ещё один TXT для начала работы.
- Не создавать поиск песни, detector, observer, player, polling, дополнительные запросы к Яндексу или новые механизмы слежения.
- Не использовать NATIVE_EARLY_ADMISSION.currentPublisherTrackIdForUi() как новую привязку статуса.
- Не выводить ID в интерфейс.
- Не менять название/исполнителя и существующее определение текущей песни.
- Не менять Start / Stop / Original, аудиотракт, MAINLINE-1, frozen baseline, backend, signer и package identity.
- Не выдавать отчёты вместо готовой APK. Не объявлять работу принятой до проверки владельцем.

**Критерий:** для песни с уже воспроизводимой версией CELIKOM статус показывает, что версия доступна, а Upload/Suggest скрыты. Для песни без версии статус показывает, что версия не загружена, и действия доступны. Для pending оба действия недоступны. После смены песни старое approved не переносится.
