# CELIKOM — A1-592 / 28.12.2026
# P0: исправить зависание «Проверяем песню…» при «Отправить предложение»; сохранить полностью рабочий ID-A↔ID-B статус 100.56

**Репозиторий:** `manufact-test/nomusic`, `main`; base HEAD на постановке: `a0bb13d1f25db55fb1357169280aa8e6a21514aa`.
**Физический девайс:** HONOR 50. Установлено CELIKOM **100.56 / 24025684**, PRIVATE UPDATE_EXISTING.
**Следующий приватный кандидат:** **100.57 / 24025685**, UPDATE_EXISTING поверх 100.56. Сначала исходники и CI, затем owner-signed private APK, **сразу прямая ссылка на .apk, НЕ ZIP**. Никаких Stable/OTA/Floki/Store/public releases.
**Сырой TXT, переданный владельцем в чат:** `CELIKOM-A1-Diagnostics-1798473219793.txt`, SHA-256 `7b8fb46afb5692b640c9fc5efd9cbc24ad809a8f834538b93c7a33f7368a5ffa`, 4953 строки / 1 146 579 байт. Исходный TXT не публиковать, в репозиторий не заливать: пользоваться проверенными ниже извлечёнными фактами, при необходимости просить прикрепить оригинал именно для дополнительных срезов.

## 1. Что УЖЕ работает и запрещено ломать

**Владелец лично проверил на HONOR 50 в 100.56:** зелёные статусы и видимость CTA на первой песне, в том числе «Нахуй» — Зануда; переключения «Моя волна» ↔ альбом; кнопки появляются и работают, пропадания/мигания на переходах больше не наблюдал. Это **runtime PASS только статусной/визуальной части**, НЕ принятие отправки и не полного продукта.

A1-591 source-only GET: `ExitCallsiteWitness.currentA1513IdBForStatusRead(state)`, `currentA1591SelectedSourceCreatorForStatus`, `NativeIdBStatusReadLatch`, существующий текущий original `Source` / current renderer SLOT_B / PeriodID, `creatorKey` ID-B, ID-A `MediaSession` snapshot/revision. На статус GET больше не требуются selected MediaItem, FileInfo issuer или signed positive read. **Этот тракт не менять ни логически, ни побайтово без конкретного установленного регресса.** Не трогать `NativeRendererStreamEvidence`, `StageBAudioEvidence`, `NativeCurrentSong`, `NativeIdBStatusReadLatch`, ID-A, очереди, prefetch, mode audio, `FileInfo`, Cipher, замены аудио, Golden renderer и веб-API статусов. Не менять существующую WebPanel логику показа зелёных окон / `windowVersionStatus` / `canSuggestWindow` / `suggestionReadIdentity` / verifiedSerial, кроме **минимального** исправления lifecycle «Отправить предложение». Не переписывать загрузку файлов и её права.

Статусы `NONE` / `PENDING` / `REVIEWED` / `APPROVED` только от реального сервера. Не превращать UNKNOWN в NONE, не копировать ID-B из заголовка/артиста/плейлиста/соседнего трека/MediaSession ID-A. Предзагрузка B не является разрешением на POST для проигрываемой A. Старые ответы после A→B→A должны игнорироваться.

## 2. Главный баг 100.56 — установлен по реальному TXT и исходникам

**Факты, а не гипотезы:**

- Runtime build `WINDOW_BUILD_VERSION=V24025684` (TXT строка 308, далее 1514).
- Реальный GET для revision=10, corr=73: `SUGGEST_PRESENCE_FORM OPENED` L1530; `IDB_PRESENCE_ID_RESOLVE READY A1513_STATUS_ONLY_IDB` L1533; HTTP `IDB_PRESENCE_RESPONSE NONE` L1547, `IDB_PRESENCE_STORE APPLIED reason=NONE` L1549. То есть **тот же проверенный ID-B уже получен, ответ сервера NONE принят**.
- После нажатия: `SUGGEST_IDB_WAIT STARTED` L1554 и `ADMIN_IDB_RESOLUTION STARTED` L1558. В 100.56 `NativeCelikomWebPanel` после клика: очищает `lastVerifiedContributionDisplay` и `lastVerifiedContributionSong`, вызывает `background.refreshContributionStatus()` (эта ветка сбрасывает предыдущую проверку через `contributionPresence.invalidatePending()`), затем `background.resolveContributionIdForSubmit(suggested,...)`. Т. е. подтверждённый результат **намеренно обнуляется до POST**.
- Второй GET в это время снова успешно вернул NONE: `IDB_PRESENCE_RESPONSE NONE` L1576; `IDB_PRESENCE_STORE APPLIED NONE` L1578. Однако callback админского ожидания **не использует** этот уже подтверждённый ID-B.
- 11,804 секунды спустя при смене песни: `ADMIN_IDB_RESOLUTION FAILED STALE_IDENTITY` L1670; `SUGGEST_IDB_WAIT FAILED STALE_IDENTITY` L1671; `SUGGEST_RESULT QUEUED TRACK_CHANGED` L1672. То есть не POST-ошибка, а **сбой выбора ID-B до POST**.
- На revision=11 ещё раз: GET `NONE` L1865 + `STORE APPLIED` L1867, `SUGGEST_IDB_WAIT STARTED` L1872, `ADMIN_IDB_RESOLUTION STARTED` L1876, повторный GET `NONE` L1895 + `STORE APPLIED` L1897. К экспорту `OWNER_EXPORT_SNAPSHOT` L1925 прошло только ~5,84 с с этого нажатия: завершения или POST **в доступном срезе нет**. Не писать «подтверждено бесконечно»: штатный `NativeIdBSubmissionWait.DEFAULT_TIMEOUT_MS=45_000L`.
- **`SUGGEST_POST STARTED/COMPLETED` = 0 событий**; серверную отправку этот тест не достиг. Сессионный основной лог имеет `MAINLINE_DIAGNOSTIC_SESSION_GAP TAIL_DROPPED_EVENTS_1449` L266, поэтому отсутствие POST относится к сохранённому фрагменту и не доказывает абсолютное отсутствие любых событий; однако двойная трасса клика/GET/ожидания и отсутствие результата согласуются.
- Архив `A1_585_STATUS_ARCHIVE`: 77 записей, `dropped=0`; `A1591_ACTIVE_SOURCE_STATUS ACCEPTED` есть на первой Source epoch1 и поздних epoch10/11. Сам status GET действительно работает.

**Непосредственный кодовый разрыв:**
`NativeCelikomBackgroundPresence` lines ~40-55: GET ID-B допускает A1-591 `currentA1513IdBForStatusRead` (lines ~350-360); но `resolveContributionIdForSubmit` lines ~488-552 использует `NativeIdBCurrentSongIdentity.beginSubmission/currentIdForSubmission` + `NativeIdBSubmissionWait`. Последний требует старый `captureCurrentIdBContributionProof/takeCurrentIdBContributionProof` с более строгим selected MediaItem/issuer graph, который не всегда восстановим при реальном текущем Source. `NativeCelikomWebPanel` case `"suggest"` lines ~1171-1295 ставит кнопку в `idb_wait`, ждёт до 45 секунд, без `requestTrack`. Одновременно вызывает `refreshContributionStatus()` до получения POST ID-B. **Надо устранить именно вторую независимую проверку, не переписывая первую рабочую.**

## 3. Реализация A1-592 — целевой алгоритм

**Принцип:** уже существующий защищённый status GET проверил `trackIdB` для реального current original Source, текущей песни ID-A, owner epoch и аккаунта, получил сервер `NONE/NONE` после открытия формы; **при явном клике Suggest использовать этот exact ID-B для POST по тому же snapshot**, а не строить заново отдельное «доказательство» из `MediaItem` и `issuer`.

1. Добавить **минимальный read-only snapshot/accessor** текущего успешного status GET в `NativeTrackContributionPresence` (или маленький holder в `NativeCelikomBackgroundPresence`, если это проще и не требует менять существующий класс). Возвращать НЕ голый ID, а серверно подтверждённый кортеж: `trackIdB`, `NativeCurrentSong.State.song` / revision, ownerEpoch, accountScope, `verifiedSerial`, `requestStatus`, `audioStatus`, с временем фактического успешного GET, если уже есть. Доверять только реально `IDB_PRESENCE_STORE APPLIED`, не retention UI, не `verifiedSerial=0`, не сетевой ошибке, не старому `PENDING`/наследованному кэшу, не заголовку песни. Snapshot должен быть доступен **до** любых очисток / инвалидаций. Не менять схему/результаты GET.
2. При **явном** клике `data-suggest-submit` использовать существующую Java/WebPanel `requestToken + requestIdentity`, `SuggestionRequestGate`, pinned ID-A song, revision, owner epoch, account scope, server `none/none` и актуальный verified ID-B из точно того же current status GET. Обязательно совпадение ID-B с **текущим active selected original Source**, полученным через уже рабочий A1-591 метод, если дополнительная проверка нужна; **никаких новых** issuer/selected MediaItem/signed-read цепочек. Одна дешёвая проверка `currentSongState` / owner / scope / `idb` при входе и непосредственно перед POST, но не 45-секундный retry.
3. **Убрать до-POST `background.refreshContributionStatus()` / `invalidatePending()`** именно в `case "suggest"`: она уничтожает GET snapshot перед использованием. Нельзя очищать `lastVerifiedContributionDisplay` до того, как принято решение о POST; при ошибке исходный подтверждённый статус и кнопка должны оставаться валидными для **той же** песни. После успешного POST и принятого результата — обновлять серверный статус существующим путём; receipt от сервера хранить по аккаунту/песне как в A1-573/578.
4. Если на момент клика нет актуального exact ID-B+server NONE/NONE этого же аккаунта/песни — **не отправлять POST** и быстро/понятно показать «Не удалось проверить песню. Попробуйте ещё раз», вернуть кнопку из `Проверяем песню…` в обычное состояние. Можно запустить штатный refresh формы, но без бесконечной спиннер-цепочки и без фальшивого NONE. **Не заменять** strict wait глобально в `NativeIdBSubmissionWait` — это может испортить Upload. Для Suggest сделать узкий отдельный путь.
5. Если valid tuple есть — один `control.requestTrack(trackIdB, suggested.artist, suggested.title, existing guard, callback)`. Использовать существующие HTTP API, callbacks `SUGGEST_POST`, `SUGGEST_RESULT`, dedupe receipt, авторизацию. Нельзя автоматом POST при GET, загрузке окна, появлении статуса или переключении песни. Ровно одна отправка на явное нажатие, дубль блокировать `SuggestionRequestGate`. Старый HTTP callback после смены трека не влияет на новый.
6. В JS `NATIVE_JS`: сохранить `suggestionReadIdentity/suggestionReadBaseline` и правило свежего server verified NONE для submit; не ломать кнопки и зелёные блоки. Гарантированно освобождать `suggestionSubmitting` и `requestToken` на **каждом** завершении/ошибке native callback, включая reject, lost WebView callback, switch, close/reopen, network failure. Не оставлять «Проверяем песню…» вечно; использовать короткую управляемую ошибку и повторное нажатие. Не показывать успешную отправку до ответа API.
7. Добавить узкую читабельную трассу: `SUGGEST_IDB_REUSE GET_VERIFIED` (без raw token/account/id), `SUGGEST_IDB_REUSE CURRENT_MATCH`, `SUGGEST_POST STARTED/COMPLETED`, `SUGGEST_RESULT DELIVERED/IGNORED`, причины отказа `NO_CURRENT_VERIFIED_GET`, `TRACK_OR_ACCOUNT_CHANGED`, `WRONG_IDB`, `SERVER_NOT_NONE`. Не забивать и без того ограниченный основной лог. **Без фальшивых success-метрик.**

### Важная граница корректности
Просто использовать ID-B из последней песни — **НЕЛЬЗЯ**. Требуется тот же исходный current Source, pinned ID-A revision и тот же аккаунт, который получил подтверждённый GET NONE. Это не «тысяча защит», а одна связь: **клик → текущая песня → её ID-B → свежий подтверждённый сервер NONE → POST этого ID-B**. A→B→A, смена учётной записи или ещё не выбранный Source не могут отправить старую песню. Строгую аудио/Upload-валидацию не трогать.

## 4. Исследовать до первой правки

Сверить точные current-source/submit методы и тесты в:
- `NativeCelikomWebPanel.java`: `NATIVE_JS`, `case "suggest"` ~1171–1295, `sendSuggestionStage`, `sendSuggestionResult`, `applySuggestionResult`, `suggestionFreshForSubmit`, `SuggestionRequestGate`;
- `NativeCelikomBackgroundPresence.java`: `idbIdentity` ~40–55, GET ~112–202 и ~327–435, `refreshContributionStatus[ForRead]` ~464–481, `resolveContributionIdForSubmit` ~488–552;
- `NativeTrackContributionPresence.java`: verified `trackId`, account/revision/epoch + `View.verifiedSerial`, `observe/refresh/finish/viewFor`; менять только additive read-only accessor, **ни один** работающий статусный переход;
- `NativeIdBCurrentSongIdentity.java`, `NativeIdBSubmissionWait.java`: выяснить отличия строгой POST proof от рабочей A1-591, но **не менять** класс wait / глобальный алгоритм и Upload;
- `ExitCallsiteWitness.java`: `currentA1513IdBForStatusRead`, `currentA1591SelectedSourceCreatorForStatus`; читать, не переписывать.
- test suites `test_a1_563_idb_contribution_status.py`, `test_a1_495_status.py`, `NativeIdBStatusReadLatchTest`, WebPanel DOM/JVM `tests/webpanel-current-song.test.mjs`, `NativeIdBSubmissionWaitTest.java`, `NativeTrackContributionPresenceTest.java`, текущий prebuild allowlist и owner workflows.

**Маленький diff.** Не переписывать интерфейс, не добавлять широкую систему классов, не заниматься «параллельными» багами.

## 5. Регрессии / критерии приёмки

- **Базовый сценарий, не на симуляции:** на 100.57 HONOR 50 «Нахуй — Зануда», первая песня и песни из альбома: зелёные статусы и «Предложить песню» как в 100.56; в форме после server NONE/NONE нажать «Отправить предложение» → **POST стартует без старой 45-секундной проверки** → сервер подтверждает результат → показывается корректный «предложено/уже предложено» без зависания.
- JVM/DOM/HTTP fixture: verified GET NONE/NONE → click → ровно 1 POST с правильным ID-B; JS видит stage post, затем result, уходит из `suggestionSubmitting`; окно можно закрывать/открывать.
- Pending/reviewed/approved/UNKNOWN/error → нет повторного POST; показываются прежние server-state подписи и текущие зелёные окна; сервер не выдавал NONE — нет ложной разблокировки.
- A→B→A, My Wave↔альбом 20+ переходов, перемотка той же песни, холодный первый запуск: не терять статус/кнопку. Клик по A, переключение на B до callback: **нет POST старого A**, старый result не красит B. После возврата A обычная логика, без наследования верифицированного GET от предыдущего revision.
- Два быстрых тапа → один POST; 4xx/5xx/network timeout → явная ошибка, спиннер останавливается, повторное нажатие возможно без неожиданного двойного POST (проверить идемпотентность и статус server).
- Перезапуск WebView, выход/вход, смена токена/аккаунта: только тот же verified account, нет зависшего idb_wait и ложного успешного receipt; при смене сессии запрос блокируется.
- **Upload, права на файл, контроль длительности, оригинальная подмена аудио и ID-A не меняются.** Hash/source boundary или CI подтверждают отсутствие их правок.

**PASS только при:** реальном `SUGGEST_POST STARTED`, реальном API response, правильном UI result + ноль чужих/дублированных POST; зелёном source/JVM/WebPanel/owner CI; подпись совпадает с 100.56. Только зелёного CI без HONOR 50 не объявлять runtime PASS. Если API возвращает уже существующую заявку, подтвердить правильный статус, не считать новым созданием.

## 6. План работ следующего разработчика — без нового ожидания/переписки с владельцем

1. Разобрать прочитанный TXT и указанные вызовы. Не уходить в аудио и ID-A.
2. Исправить только Suggest: reuse подтверждённого current Source ID-B/GET, без повторного строгого MediaItem/issuer proof и без очистки server view до POST; обеспечить завершение UI.
3. Добавить нужные узкие тесты и откорректировать CI-контракт точечно; не ослаблять защиту POST от чужой песни. Запустить существующие source/JVM/DOM/HTTP/owner prebuild checks, исправить все failing.
4. Выпустить **приватную CELIKOM 100.57 / 24025685 UPDATE_EXISTING** через существующий owner-signed GitHub Actions workflow в `main`, без public/OTA/Stable/Floki. При необходимости обновить только версии в owner workflows/gates и точные тесты на них. Package `pro.celikom.yandex.nativeclonelab`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Пользователь установит поверх 100.56 без удаления данных.
5. Скачать приватный Actions artifact, вынуть **один оригинальный APK, не ZIP**, проверить manifest versionCode=24025685, signing v2/v3, digest против `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`; дать пользователю **прямую ссылку .apk** и краткий перечень тестов. Обновить `NEXT-CHAT.md`, этот файл и `CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md` с фактическим SHA/CI/artifact/status. Если build упал — исправить и довести, не заявлять готовый APK.
6. Просить после установки один runtime-тест: первая песня, My Wave↔альбом, нажать отправку на song с реальным NONE и снять диагностику. Не делать лишние релизы между тестами.

**Задача выполнена с точки зрения передачи только после:** source+tests+private APK и проверенной ссылки; runtime accept после HONOR 50. Не путать эти статусы.

## 7. Предыдущий рабочий контекст

- 100.56 / 24025684 owner private build [#52321578649](https://github.com/manufact-test/nomusic/actions/runs/52321578649) SUCCESS, source/build commit `535ede160debf53623938d57e3d2ee8eb9556d86`, full protected source CI [#52321922023](https://github.com/manufact-test/nomusic/actions/runs/52321922023) SUCCESS, standalone source/seek/album [#52321237388](https://github.com/manufact-test/nomusic/actions/runs/52321237388) SUCCESS.
- Полный prior source handoff: `docs/android/CELIKOM-A1-591-10056-ACTIVE-SOURCE-STATUS-HANDOFF-20261228.md`.
- 100.56 **STATUS/UI runtime PASS по сообщению владельца**, **Suggest POST runtime FAIL**; не менять уже исправленную работу.

## A1-592 implementation record / 28.12.2026

Реализована узкая передача проверенного exact ID-B из успешного серверного GET `NONE/NONE` в native Suggest: `NativeTrackContributionPresence.VerifiedGet` удерживает реальный ID-B/serial/account/revision/owner и допустимость 60 с, запрещая использование при stale GET, error, смене песни/аккаунта. `NativeCelikomBackgroundPresence.resolveVerifiedContributionForSuggest` делает один существующий A1-591 live original Source ID-B check без issuer/MediaItem и отдаёт значение обработчику `NativeCelikomWebPanel`, который использует прежний authenticated `control.requestTrack` и собственный dedupe guard. До POST `background.refreshContributionStatus()` больше не вызывается; после принятого ответа refresh остаётся. Загрузка аудио и strict `resolveContributionIdForSubmit` без изменений. В JS отправляется `verifiedSerial`, добавлен тайм-аут ответа 20 секунд, ошибка теперь показывается над видимой кнопкой и свежий GET необходим для retry. Тесты: JVM verified NONE/non-NONE/expiry/switch/account/error, JS contract/duplicate/stale/result, CI source-scope; owner-signer и UPDATE_EXISTING invariants. На время оформления исходного коммита: owner validation [52333902569](https://github.com/manufact-test/nomusic/actions/runs/52333902569), source-only [52333902469](https://github.com/manufact-test/nomusic/actions/runs/52333902469) — SUCCESS. APK/phone runtime ещё не зафиксированы.

## A1-592 final private APK delivery (28.12.2026)

Owner [private owner signed 100.57 build / 52334343206](https://github.com/manufact-test/nomusic/actions/runs/52334343206) — **SUCCESS** for build and source validation. Source `d7d7cf881fbffb6cd546a3fd7903270b2796d2e5`. Private artifact `celikom-a1-497-24025685-update-center-owner-test-private (artifact ID 18066762158)`, direct extracted APK `CELIKOM-A1-497-24025685-UPDATE-CENTER-OWNER-CANDIDATE.apk`, size 72 658 982 bytes, SHA-256 `0a52f56daf36c0e8a381d703852ba4691fc06210c097a0e45f2909cbbd344b95` matched build provenance and SHA256SUMS. VersionCode `24025685`, `UPDATE_EXISTING`, owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` validated by CI. Прямая ссылка на APK дана владельцу в текущем чате, не ZIP. Stable/OTA/Floki/Store не трогались. На HONOR 50 остаётся проверить GET NONE/NONE → один реальный POST → фактический ответ/UI без зависания; runtime acceptance не заявлена. Для rollback требуется отдельный higher-versionCode recovery без потери данных, а не установка старого code 24025684 поверх нового.
