# CELIKOM Android — A1-487: три ложных «ещё не загружена» и кнопки в шторке

**Дата:** 20.12.2026. **СТАТУС: ИССЛЕДОВАНИЕ / НИКАКИХ ИЗМЕНЕНИЙ КОДА / APK НЕ СОБИРАЛИ.**

## Исходная проверенная база

**Последняя принятая владельцем GOLDEN:** A1-486 v24025612, source SHA `544df47796842040001b95eec92c65f5df743568`, dedicated snapshot `golden/android-a1-v24025612-a1-486-accepted-20261220`, APK SHA256 `71d5feda8977d6f98836ca2ef103a49904628ecff745251c8fde8e42fed599bc`. Рабочий код не трогать до согласованного ДЗ. Предыдущая GOLDEN A1-485 v24025611 остаётся резервом.

**OWNER HONOR 50, 20.12.2026:** диагностика `CELIKOM-A1-Diagnostics-1797763843948.txt` (578193 байт, 3950 строк; SHA256 `c87734a46058366e54fec087971c76290cc116da7c46815bf37600bcf26e20ed`), скриншоты `Screenshot_20261220_134723.webp`, `Screenshot_20261220_134757.webp`, `Screenshot_20261220_134929.webp`, `Screenshot_20261220_135015.webp`. **Сырые диагностические логи и картинки не коммитить в публичный Git.**

## Ошибка 1: кнопки в системной шторке у существующей версии (подтверждена по коду)

На шторке скрин 13:47 видно «Три слова — Татем» (по сообщению владельца уже есть в CELIKOM и играет), но в уведомлении «Яндекс Музыка • CELIKOM» присутствуют **«ПРЕДЛОЖИТЬ» и «ЗАГРУЗИТЬ»**.

**Root cause непосредственно в исходнике A1-486**, `NativeCelikomNotification.java` строки 116–127. Оба действия добавляются в `Notification.Builder` при `state.song != null && state.signedIn && !state.sessionSuspended`; **ни `approved`, ни `pending`, ни presence/identity не участвуют**. Авторский комментарий прямо предписывает показывать действия при pending и во время проверки. Уведомление слушает `NativeCurrentSong.Observer`, тогда как актуальный точный каталог `NativeWindowSongPresence` принадлежит `NativeCelikomWebPanel`: отдельные цепочки, состояние каталога не передаётся нотификации. Это не сбой Android или задержка: условия показа систематически слишком широкие.

**Требование на будущую задачу:** у `approved` не показывать ни одну из двух CTA, как в принятой главной панели; у остальных состояний (pending, requested, none, unknown, checking) согласовать ровно owner-матрицу A1-485 и в любом случае не показывать активное предложение/отправку без проверенного ID и server status. Передавать единый read-only status для выбранной песни, а не создавать новую звуковую или MediaSession цепочку. Смена/уход песни, owner epoch и поздние callbacks должны обновлять/удалять устаревшие actions. Не менять собственную нотификацию воспроизведения Яндекса.

## Ошибка 2: ложный каталог NONE и обе разрешённые кнопки (подтверждена по диагностике + коду)

Owner скриншоты: 
- **13:47** «Всем берегам — Баста, CENTR» — «Версия песни CELIKOM ещё не загружена», обе кнопки доступны.
- **13:49** «Крылья (Другая версия) — SLIMUS, Ай-Q, IGNAT BEATZ» — то же.
- **13:50** «Ау — 10AGE, Ramil'» — то же.
Владелец говорит, что все три CELIKOM-версии реально загружены. Live read-only состояние production DB **не проверялось**; по одним скриншотам нельзя установить canonical IDs или подтвердить внутреннюю строку каталога каждой.

### Доказанная цепочка в неполном экспортированном логе

В сохранённой части этой диагностики имеются 415 `CELIKOM_SONG_STATUS_TRACE` событий, шесть полных `METADATA_HTTP_RESULT APPROVED`, и **один отдельный полный случай `UNKNOWN/NOT_INDEXED → exact NONE → CTA_S1_U1`**. Два `WINDOW_STATUS_PAYLOAD NONE` относятся к **одной** песне/ревизии, а не к двум независимым случаям.

1. Строки 1244–1249: `corr=338`, `revision=53`, `media_digest=4ab2de5515697832`, `WINDOW_STATUS_PAYLOAD CHECKING`, подпись `METADATA_WITH_ALBUM`; duration 180880 мс. Status-only запрос начат для отображаемых metadata.
2. Строки 1267–1277: HTTP ответ `UNKNOWN/NOT_INDEXED`, после канонической повторной попытки ещё `UNKNOWN/NOT_INDEXED`. Запись `METADATA_FIELD_AUDIT K42498648_T0_A0_L0_D0_E0` — это **только диагностическое сравнение с исторической песней «Хлоп-Хлоп» 42498648**, и все 4 поля различаются. Это **не означает, что текущая песня — «Хлоп-Хлоп»**; как раз сравнения title/artist/album/duration не совпали с её reference. Источник: `NativeWindowSongPresence.known42498648MetadataAudit()`.
3. Строки 1278–1295: после финального `NOT_INDEXED` Android сделал `WINDOW_EXACT_QUERY` по запасному ID `publisher_digest=1b1f056bfe8812da`, получил `WINDOW_EXACT_RESULT NONE`, затем `WINDOW_MATCHED_ID VERIFIED/CATALOGUE_STATUS_ONLY` (то есть подтверждённая привязка **к самому проверенному запасному ID**, не доказательство, что он представляет правильную песню/edition), опубликовал `WINDOW_STATUS_PAYLOAD NONE; reason=CTA_S1_U1`. UI реальным образом разрешил обе кнопки.
4. Строки 1358–1359: `corr=339`, та же `revision=53` и `media_digest=4ab2de5515697832`, повторное `NONE/CTA_S1_U1` через ~32 с. Значит это не только краткая фаза `checking`.
5. Для той же metadata revision в аудио-диагностике `FILEINFO_CAPTURE` у `corr=52` показывает иной `publisher_digest=8bf08970230acf2c`, но `FILEINFO_BIND STRICT_JOIN_UNAVAILABLE/STALE`. Эти два разных salted publisher-digests в пределах ревизии **нельзя считать равными**, но аудио-FileInfo может принадлежать prefetch другого трека; поэтому нельзя объявлять `8bf...` настоящим ID текущей песни без доказанной source/metadata аттестации. Иначе получим старый A1-393 ложный join.
6. Вся сессия неполна: строка 395 `MAINLINE_DIAGNOSTIC_SESSION_GAP TAIL_DROPPED_BYTES_1097492_EVENTS_4627`, строка 1668 `TOTAL_EVENTS_6014`, `TAIL_DROPPED_EVENTS_4627`, `PRIORITY_DROPPED_0`. Нельзя напрямую сопоставить все три скриншота с отдельными корелляциями либо рассчитывать частоту отказа по этим записям. Скриншотные примеры 3/20 — выборка пользователя, **не статистика всей библиотеки**.

### Root cause как подтверждённая логическая ошибка

`NativeWindowSongPresence.observe` выбирает exact publisher ID при наличии; иначе status-only lookup metadata. `TrackUploadStatusService::resolveMetadata` в репозитории требует `HEX(title)=HEX(?)`, `HEX(artist)=HEX(?)`, `HEX(album)=HEX(?)`, duration ±1500 мс, **ровно один** candidate; при нуле/нескольких — `UNKNOWN/NOT_INDEXED`. Клиент имеет ограниченные варианты NFC/NFD, порядок 2–3 artist credits, отдельные guards для feat/Remastered. Они не гарантируют одинаковые данные в старой SQL-строке и текущей Яндекс MediaSession (альбом/название, версия, апострофы, отличия credits, длительность). Конкретные mismatch-поля у названных трёх песен без read-only reference DB check не установлены.

**Опасный fallback сохранён в A1-486**: `NativeWindowSongPresence.applyMetadata` строки 330–356: после `NOT_INDEXED` разрешает `currentTrackFallbackId=NativeYandexTrackLink.trackId(songId)` и `query(request,currentTrackFallback)`. Наличие parseable numeric `songId` НЕ доказывает правильный Yandex Publisher Track ID или нужную редакцию. `TrackUploadStatusService.state(service,id)` возвращает `none` при отсутствии activated replacement **именно для этого ID**, а не для фактически выбранного трека. `publisherForStatus/publisherForAction` затем разрешают статусный и action-only ID; `NativeWindowSongPresence.allowsSuggest()` разрешает оба CTA при `none` и matched ID. `WINDOW_MATCHED_ID VERIFIED` в этой ветке значит статусный ответ на ошибочно выбранный канонический аргумент, а не attestation верной identity.

Это механизм, который может превращать «не нашли точный metadata-кандидат» в **ложное утверждение «этой песни нет»**, а дальше открывать форму. **Вероятно системный дефект**, не только три исключения и не ошибка шрифта/кэша. Он соответствует архивному [A1-405 false NONE 24025564](A1-405-OWNER-24025564-FALSE-NONE-EVIDENCE-20261217.md): тот же провал NOT_INDEXED→numeric fallback→NONE→CTA_S1_U1.

### Защита сервера: что есть, чего нет

- `UploadService::existingTrackUpload` защищает от дубликатов по **одному и тому же** `(service, service_track_id)` (approved → reject, pending + same SHA → duplicate, pending + другой SHA → reject), idempotency request и SHA asset reuse; проверяет duration и фактический MP3/M4A. `TrackRequestService` также проверяет presence **перед insert** по указанному ID.
- Но если Android ошибочно отправляет **другой** `track_id` для того же аудио/исполнения/версии, сравнение по этому track_id уже **не доказывает** тождество с существующей записью. `LibraryManagementService::addTrack()` допускает новую строку при другом `service_track_id`. Это технический риск обхода per-track дедупликации, а не доказанный реальный дубль на этих скриншотах. Журнал не содержит факта POST или начисления.
- `RewardService::recordApprovedUpload` вызывается на этапе **админского одобрения**, а не при открытии кнопки или загрузке. Тем не менее массовые ложные кандидаты засорят модерацию, а при ошибочной ручной приёмке возможно награждение дубликатов: этот путь нужно проверять отдельно как серверную страховку.

## Будущая задача — НЕ ВЫПОЛНЯТЬ ДО УКАЗАНИЯ ВЛАДЕЛЬЦА

1. Сохранить GOLDEN без изменений; провести **read-only** выборку в реальном production каталоге **для трёх названных песен**, с истинными `service_track_id`, title, artist, album, duration и `track_replacements` state/active, отдельно снять фактические tuple/ID из Android с неперсональной корреляцией. Никаких synthetic fixtures и догадок о «правильном» ID.
2. Отличить конкретные причины несовпадения metadata (case/apostrophe, artist ordering, edition/subtitle, album, duration, невидимые символы) от identity fallback. Не убирать album/edition и не добавлять fuzzy title-only матч, чтобы не спутать ремиксы и разные редакции.
3. **Сначала прекратить выдавать `NONE` и доступную отправку при неопределённой identity**. `NOT_INDEXED` сохранять как `UNKNOWN` с fail-closed CTA, а не превращать numeric MediaSession ID в аттестованный publisher ID. Если используется альтернативный ID — доказать его provenance на конкретной текущей song revision и edition. Не переписывать защищённый audio source setter.
4. Отдельно привести `NativeCelikomNotification` к той же единой матрице, что WebPanel; после `approved` обе кнопки в уведомлении отсутствуют. Уведомление не должно выдумывать новый status provider и не должно изменять player.
5. Добавить независимый server-side двойной барьер от неверного `track_id` при upload/suggest и от автоматического reward дубля: сохранить семантическую/edition безопасность, а не обещать решение только отключением UI. Регистрировать в тестах сценарии разных ID одной записи и настоящих разных редакций.
6. Прогнать регрессию на «Хлоп-Хлоп», названных трёх песнях, «2010», разных артиста/альбома/ремастера и «Моя волна»; никаких аппаратных выводов до теста HONOR 50.

**СТОП:** только исследование и фиксация. **Никакой A1-487 APK, никакого изменения сервера/UI, новой версии или сброса GOLDEN.**
