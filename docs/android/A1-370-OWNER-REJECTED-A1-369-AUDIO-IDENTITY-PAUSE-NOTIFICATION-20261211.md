# A1-370 — OWNER REJECTION A1-369: audio switching, exact track identity, pause status and notification layout

> **Текущая реализация после A1-370:** продолжение зафиксировано в [A1-376-CURRENT-CODE-STATE-AND-OWNER-APK-HANDOFF-20261211.md](A1-376-CURRENT-CODE-STATE-AND-OWNER-APK-HANDOFF-20261211.md). Исходные требования и диагностика ниже остаются актуальной базой; для текущего HEAD и следующих действий использовать A1-376 и верхний блок NEXT-CHAT.md.


Дата: 11 декабря 2026  
Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Owner-accepted audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` (FROZEN)  
Код A1-369: `6f11ccae0fb00b2e2ccd07885ecdfb79979064c1`  
HEAD до этого docs-only handoff: `5a77ba2ea28adee010bbd8ad361e48112a8327e2`

## 0. Решение владельца и границы

Владелец установил приватную A1-369 и прислал два скриншота + свежий TXT `CELIKOM-A1-Diagnostics-1796996618578.txt`.

**Результат A1-369: REJECTED.**
- «Стоп» теперь правильного тёмного цвета — это единственный принятый пункт. Закрыть задачу цвета, не перекрашивать снова.
- Реальное переключение Start / Stop / «Вернуть оригинал» не работает.
- Версия текущей песни отображается как «Версия песни CELIKOM ещё не загружена», хотя диагностика содержит успешный signed grant в одном из потоков; в UI остаются «Загрузить версию» и «Предложить песню».
- В панели и шторке написано «Работает», хотя системный Yandex media player на скриншоте показывает play-треугольник (текущий playback paused). Нужен отдельный статус «Пауза».
- В шторке действия «ПРЕДЛОЖИТЬ ПЕСНЮ» и «ЗАГРУЗИТЬ ВЕРСИЮ» переносятся на две строки; владелец просит компактнее, меньший шрифт и по одной строке.

**В этом handoff сделана только документация.** Java/HTML/CSS/JS, сервер, CI, APK, подпись, настройки аккаунта и данные не менялись. Не собирать новую APK в рамках передачи. Следующий чат работает постепенно, только над пунктами ниже; никакие другие UX/admin/support/installer задачи не добавлять.

## 1. Свежая диагностика — что доказано

Файл: `CELIKOM-A1-Diagnostics-1796996618578.txt` (2079 строк).

### 1.1 Stop / Restore: команда не доходит до доказанного текущего источника

- Stop: `CUSTOMER_NATIVE_ORIGINAL_SOURCE / STOP = NO_EXACT_SOURCE_TRACK_ID` и `CUSTOMER_PUBLISHER_TRANSPORT / STOP = CURRENT_SELECTED_PERIOD_NOT_PROVEN` (строки 478–479).
- Restore повторяет те же отказы: `NO_EXACT_SOURCE_TRACK_ID` + `CURRENT_SELECTED_PERIOD_NOT_PROVEN` (строки 501–509).
- `AUDIO_CHROMA120_MODE1_ORIGINAL_ROUTE = ORIGINAL_NON_OF6_RETURN`; позже `MODE1_RETURN_DIFFERENT_CURRENT_PERIOD_SOURCE` (строки 406, 452, 465, 476, 489, 498).
- Следовательно, нажатие Stop/Restore не доказывает, что Yandex переключил уже открытый текущий Exo/Media3 source на оригинал. Командный вызов не равен слышимому переключению.

### 1.2 Start: два независимых trace flow расходятся по результату

В начале Start:
- correlation `6BF10778BC254197`: `RESOLVE=APPROVED`, `SIGNED_GRANT=VALIDATED`, `AUDIO_RANGE=VALIDATED`, `GRANT_CACHE=COMPLETE_ACCEPTED` (строки 519–526).
- после replay creator prefetch появляется отдельный correlation `8ED9588C9B2F4C53`; его `RESOLVE=NOT_FOUND`, затем pending release (строки 514–528).
- итог Start: `CUSTOMER_PUBLISHER_TRANSPORT / START = CURRENT_GRANT_NOT_READY_OR_TRACK_CHANGED` (строка 529).

Важно: значения `corr=...` — trace correlation tokens, а не опубликованные значения Yandex Track ID. TXT не содержит фактических ID в этих событиях, а `CUSTOMER_CURRENT_SONG / IDENTITY = EXACT_TRACK_ID` не печатает само значение. Поэтому пока нельзя утверждать, что это точно два разных Track ID или какой из correlation соответствует текущему MediaSession ID. Но доказано, что параллельные/replayed prefetch-resolve потоки расходятся: один подтверждён, другой NOT_FOUND, и Start завершается fail-closed.

**Задача следующего чата:** проследить один точный ID от выбранной активной Yandex MediaSession metadata через `NativeCurrentSong.Snapshot.id + revision`, owner prefetch/resolve, `FileInfoGrantCache`, version-status и source/Period selection. Установить, почему возникает дополнительный flow `8ED...`, почему Start ждёт именно его или теряет pinned snapshot, и как устранить расхождение без title/artist guess, aliasing и ослабления exact-track guards.

### 1.3 Нет доказательства, что текущий replacement реально подключён

- `AUDIO_STAGE_B_STATUS / CELIKOM_REPLACEMENT = NOT_CONNECTED` (строка 864).
- `A1_SOURCE_BATCH / SOURCE_FIRST = NOT_CONNECTED` (строка 1384).
- `AUDIO_OWNER_PCM_TRIAL`: stage/transition `REVOKED`, accepted bytes 0, write attempts 0 (строки 1386–1397 и 1392–1393).
- Значит, наличие одного APPROVED signed grant не доказывает, что он относится к текущему выбранному треку, что FileInfo/DTO patch реально применён или что replacement audio дошёл до активного renderer. Не объявлять подмену рабочей по одному grant.

### 1.4 Version status и видимость действий

В TXT `CUSTOMER_VERSION_STATUS / PRESENCE_OK / error=NONE` (строки 445, 500) подтверждает только успешный status operation/error code; событие не содержит самого returned `versionStatus`. Поэтому по одному этому событию нельзя утверждать, что сервер ответил `approved` или `none`.

Скриншот владельца показывает фактический UI: `Версия песни CELIKOM ещё не загружена` + видимые `Загрузить версию` и `Предложить песню`. При этом в аудиотрассе есть один APPROVED grant, но его соответствие текущему MediaSession Track ID не доказано. Исправлять нужно идентичность/согласованность, а не просто текст.

## 2. Source review — точные места для следующего чата

### Current song / version / connection state
`NativeCurrentSong.java`:
- `State` хранит `versionStatus`, `versionFailure`, `connectionStatus`, но не хранит Yandex playback state.
- `connectionLabel()`: `working -> Работает`, `connecting -> Восстанавливаем связь…`, `error -> Сбой интеграции`, иначе `Остановлен`.
- `canSuggest()` / `canUpload()` зависят от `versionStatus=none`, авторизации и duration.
- Это смешивает состояние CELIKOM integration и реальное состояние Yandex player.

### Existing MediaSession observer
`ExitCallsiteWitness.java`, метод `installCustomerMediaSessionObserver()`, hook `MediaSession.setPlaybackState(PlaybackState)` около строк 8701–8745:
- hook уже получает playback state выбранной MediaSession;
- `STATE_NONE / STATE_STOPPED / STATE_ERROR` очищают current song;
- `STATE_PLAYING` может заново опубликовать песню, если snapshot отсутствует;
- `STATE_PAUSED` не сохраняется и не публикуется в общем состоянии.
`syncCustomerSongState()` около 8818–8839 ставит `connectionStatus=working`, когда `control.enabled()`, независимо от того, играет ли Yandex или стоит на паузе.

### Modal
`NativeCelikomWebPanel.java`:
- `publishSongState()` передаёт один общий `NativeCurrentSong.State` в WebView.
- NATIVE_JS `renderCurrentSong()` выводит `connectionLabel` в `[data-status]`.
- Сейчас JS принудительно оставляет обе кнопки видимыми и enabled: `suggestButton.hidden=false`, `uploadButton.hidden=false`. Native handler отдельно запрещает реальную операцию, если точный state не разрешает её. Это объясняет, почему UI показывает действия даже в неподходящем состоянии.
- Нужна согласованная видимость: approved/pending — не показывать повторные Suggest/Upload; none — показывать доступные действия только при выполнении условий; unknown/checking — не называть версию отсутствующей и не предлагать повторную загрузку до завершения точной проверки. Все реальные native guards оставить.

### Notification shade
`NativeCelikomNotification.java`:
- subtitle строится из того же `state.connectionLabel()`, поэтому отсутствие PAUSED в общем state одновременно ломает статус панели и шторки;
- действия создаются стандартными `Notification.Action.Builder` с названиями `Предложить песню` и `Загрузить версию`; скриншот HONOR показывает перенос каждого названия на две строки;
- стандартные action buttons отображаются SystemUI/OEM. У стандартного Notification.Action нет обычного публичного setter для размера шрифта. Следующий чат сначала проверяет, сохраняет ли SystemUI `SpannableString + RelativeSizeSpan`; если нет — изучает безопасный RemoteViews/другой поддерживаемый layout и проверяет на HONOR 50. Не ломать PendingIntent и не менять Yandex media notification. Короткие подписи вместо запрошенных полных слов — только как согласованный fallback.

## 3. Задачи и порядок выполнения

Не делать всё одним заходом. После каждой части — статическая проверка/тесты, затем следующая часть. Не выпускать APK до готовности всего согласованного набора и одного короткого owner walkthrough.

### P0-A — реальное аудиопереключение и одна точная identity

1. Сначала установить точную identity текущей песни: один активный MediaSession Track ID и revision должны совпадать в snapshot, version-status, Resolve/cache, Start grant и текущем publisher source/Period.
2. Разобрать дублирующий/replayed creator prefetch и два расходящихся Resolve flow. Не принимать чужой APPROVED grant и не ждать NOT_FOUND flow, если он не соответствует pinned текущей песне.
3. Start должен возвращать CELIKOM только при approved signed grant и exact same current song/source; без этого — fail closed.
4. Stop и Restore должны приводить к реально слышимому оригинальному Yandex audio на том же треке. Найти корректный selected current period/source; текущие guards `NO_EXACT_SOURCE_TRACK_ID` и `CURRENT_SELECTED_PERIOD_NOT_PROVEN` не обходить ослаблением.
5. Нужны доказательства реального переключения, а не только command dispatch, state label или MediaSession metadata.

### P0-B — честный version status и кнопки

- Для того же exact current MediaSession Track ID получить и отобразить реальный signed server status.
- Если approved: показать, что версия уже доступна, и скрыть Suggest/Upload.
- Если pending: показать проверку/модерацию и скрыть повторную отправку.
- Если none подтверждён именно для текущего ID: показать «ещё не загружена» и только разрешённые действия.
- Если unknown/checking/network/auth failure: показывать проверку/ошибку, не выдавать unknown за none.
- UI visibility и native submission guards должны использовать один state; не оставлять видимые действия, которые затем молча блокируются.

### P1 — три состояния работы в панели и шторке

Использовать отдельные поля: состояние CELIKOM (enabled/disabled/connecting/error) и состояние выбранной Yandex MediaSession (PLAYING/PAUSED/BUFFERING/STOPPED/NONE/ERROR). Не подменять одно другим.

Обязательные пользовательские подписи в панели и шторке:
- `Работает` — CELIKOM включён и Yandex playback реально PLAYING;
- `Пауза` — CELIKOM включён, Yandex playback PAUSED;
- `Отключено` — CELIKOM выключен (это выше playback pause);
- connecting/error — сохранить отдельные честные сообщения.

Существующий MediaSession hook уже наблюдает setPlaybackState, но нужно добавить PAUSED в общий read-only state и корректно обновлять обе поверхности без переоткрытия панели. Проверить также resume, buffering и смену трека, чтобы не показывать stale pause.

### P1 — компактные действия в шторке

- `Предложить песню` и `Загрузить версию` должны помещаться каждая в одну строку и выглядеть компактнее.
- Сохранить оба отдельных действия и их точные PendingIntent.
- Проверить styling через Spannable title на реальном HONOR 50; если OEM SystemUI его игнорирует, исследовать поддерживаемый custom RemoteViews/layout, не делать непроверенный hack.
- Не менять чужую Yandex media card.

## 4. Owner acceptance — один короткий тест после CI

На одной известной песне, для которой CELIKOM версия точно существует:
1. Start — слышно CELIKOM.
2. Stop — Yandex продолжает играть и слышно оригинал.
3. Start — снова слышно CELIKOM.
4. Restore original — слышно оригинал.
5. Статус точно соответствует Play/Pause/Disabled в панели и шторке.
6. Версия отображается как доступная; повторные Suggest/Upload отсутствуют.
7. В шторке обе action подписи в одну строку.

Если звук не меняется — результат FAIL независимо от надписей и событий dispatch. Не заставлять владельца прогонять альбом. Не трогать обновление/закрытие приложения: в этой задаче оно не воспроизводилось и остаётся monitor-only.

## 5. Жёсткие ограничения

- Не трогать глобальный `main`, server/backend, installer/lifecycle, package/signature/account и frozen owner-accepted audio baseline.
- Не менять FileInfo/DTO/Cipher/AudioTrack/decoder baseline вслепую; сначала точная трассировка и доказательство конкретного участка.
- Не удалять диагностические классы и не добавлять новые архитектуры.
- Не использовать title/artist/album matching вместо exact Track ID.
- Не заявлять, что A1-369 исправила звук, presence или pause status.
- Не делать новые APK/CI export только ради промежуточных косметических изменений.
- Следующий чат должен начать с P0-A и использовать этот документ + NEXT-CHAT + operating rules.

