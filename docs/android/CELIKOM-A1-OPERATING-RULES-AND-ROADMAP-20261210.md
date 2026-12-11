## CURRENT OWNER RESULT — A1-380 (11.12.2026; supersedes the A1-378 owner-test next step)

**Latest owner test:** A1-378 is not accepted for current-track identity/version status and audible Stop/Restore. The owner reports that the correct song name appears in the CELIKOM panel and Android shade, but the same song is treated as unknown/not loaded and can still be submitted through Suggest/Upload even though it already exists in CELIKOM. Stop and Restore original do not work.

**New diagnostic:** `CELIKOM-A1-Diagnostics-1797013354274.txt` (2,613 lines, ~236 KB) is already in the owner's private Library. Retrieve it with Files search on `scope.surfaces=["library"]`; do not ask for re-upload. The GitHub repository is public, so the raw diagnostic is intentionally not committed there. Evidence and exact line references are in [A1-380](A1-380-OWNER-DIAGNOSTIC-TRACK-IDENTITY-STOP-RESTORE-LOGO-20261211.md).

Key evidence: MediaSession observer is ready; identity transitions from UNKNOWN to EXACT_TRACK_ID; FileInfo request/response Track ID can match while response eligibility/parser hooks still fail; presence is inconsistent; original source joins are not joined; current source/Period is not attested; Stop and Restore log `SOURCE_TRACK_ID_MISMATCH` + `NO_EXACT_CURRENT_SOURCE`. Correct visible metadata is not proof of a shared current-song identity.

**Next order:** (P0) exact current Track ID + revision shared across MediaSession, NativeCurrentSong, version-status, FileInfo/Resolve/cache/grant and publisher source/Period; (P0) hide/block duplicate Suggest/Upload for a song already present and fix false `unknown`; (P0) make Stop/Restore audibly operate on the exact current source without weakening PeriodID/SLOT_B/source/owner-generation guards; (P1) draggable logo with unchanged size, default position 20–30 px lower, saved coordinates across Yandex close/reopen and app restart. Previously open pause-state labels and compact shade criteria remain open until owner accepted.

Verified live branch base before this docs-only update: `1fdb4d8e7dde42ab61e1bf0a1e15046504114c7f`; latest code HEAD remains `e2a4396a20598a80ef037b8529efad3f7bc43ccc`. The supplied `7de06ad...` branch HEAD and `39a0c86...` code HEAD are ancestors (27 and 18 commits behind respectively). Do not reset or replan. Frozen baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` remains unchanged.

Do not create another APK until root causes are fixed and tests/CI pass. The current handoff is documentation-only; no Java/audio source or APK was changed.

> **CURRENT OWNER REJECTION — A1-370, 2026-12-11.** A1-369 is **REJECTED**: only dark Stop button color is accepted/closed. Fresh HONOR 50 screenshots + `CELIKOM-A1-Diagnostics-1796996618578.txt` show Start/Stop/Restore still do not audibly switch; version presence and Upload/Suggest are inconsistent; playback PAUSED is mislabeled Работает in panel and shade; notification action titles wrap to two lines. See [A1-370 detailed handoff](A1-370-OWNER-REJECTED-A1-369-AUDIO-IDENTITY-PAUSE-NOTIFICATION-20261211.md) and [NEXT-CHAT](NEXT-CHAT.md). **Next chat must work only these items, sequentially, starting with exact MediaSession Track ID/revision → prefetch/Resolve/cache → selected publisher source/Period identity and real audio switching.** No code or APK changed in docs-only handoff. Do not weaken source guards, do not trust a grant unless same current Track ID is proven. Then exact version status/action gating, then Работает/Пауза/Отключено state in both surfaces, then compact one-line shade actions. Stop color is CLOSED. Frozen baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`, main, server, installer/lifecycle and account/signature untouched; delayed post-install close monitor-only.

> **Current execution scope A1-369 (2026-12-11)**: user has narrowed work to only **Stop dark/non-red**, **real Stop/Start/Restore same-song acoustics**, and **version-status false negative**. See [NEXT-CHAT](NEXT-CHAT.md) for user TXT evidence, code commit `8c4e2525`, private release `6f11ccae` and [A1-369 three-point checklist](A1-369-HONOR50-STOP-START-PRESENCE-ONE-PASS-RU.txt). Status: code compiled and privately built, **HONOR 50 user acoustic acceptance pending**. Do NOT change installer/postinstall behavior until a regression is reproduced. Do NOT start other UX, support, or admin tasks before these are owner accepted. Audio baseline/main/server frozen.

> **A1-368 signed private owner candidate 11.12.2026:** [#48782878539](https://github.com/manufact-test/nomusic/actions/runs/48782878539) SUCCESS created ONE new A1-368 DRAFT APK from `580c8a061b57338dd4e59cf1c4372d6b9adc224a`, signer/UPDATE_EXISTING verified; see [A1-368](A1-368-GUARDED-EXACT-PUBLISHER-SOURCE-RESTORE-AND-ONE-PASS-OWNER-TEST-20261211.md) and [NEXT-CHAT](NEXT-CHAT.md). STOP/Restore/Start exact native reprepare added as a strictly verified candidate but acoustic result unproven on HONOR 50; delayed post-install closure root still unknown. Native ARM13 NO_GO manual owner exception, not PASS; do not call production ready. Do not change global main, frozen owner audio baseline, account, signer or package. User asked **one comprehensive owner test**, no repeated piecemeal diagnostics.

> **HIGHEST PRIORITY A1-364 HANDOFF / 11.12.2026:** пользователь отклонил owner-test A1-363: в Android реальные Stop/«Вернуть оригинал» не восстанавливают текущий трек, отсутствуют действующие Suggest/Upload из-за unknown version-status, форма/шторка сильно расходились с рабочим Chrome extension. Последний CODE checkpoint незавершённых static UI fixes — `4c242c5c5a5232fb53fbd0dc3a34e5ac8841b406`; подробный документ: [A1-364](A1-364-OWNER-REJECTED-ANDROID-UX-REPAIR-AND-APK-HANDOFF-20261211.md), актуальный handoff: [NEXT-CHAT](NEXT-CHAT.md). **Следующий чат должен доделать, проверить, передать одну новую PRIVATE/DRAFT owner-test APK**, не переиспользуя отвергнутую A1-363. Это разрешение только на приватный тест после исправлений/CI, не на публикацию, поддержку/загрузку реальных данных, смену аккаунта или обход аудиофиксации. P0 Stop/Restore и реальный server-version-status ОТКРЫТЫ; простая косметика не равно готовое приложение. Не изменять owner-accepted FileInfo/Cipher/AudioTrack/decoder вслепую. Old owner audio backup сохранён. Global `main` не трогать. Последний код ещё не был проверен на HONOR 50.

> **OWNER REJECTION A1-363 / A1-364 REPAIR (11.12.2026) — CURRENT PRIORITY.** User-installed A1-363 APK is **NOT accepted**: Android UI/notification, backend song-presence check and current-song original restoration do not have owner parity. Static UX fixes on working branch through `4c242c5c5a5232fb53fbd0dc3a34e5ac8841b406` address rounded sheet, support typography/native selects, status error/retry, gated discoverable Suggest/Upload, server-whitelisted song report diagnostics and dismissible lifecycle-bound notification. **Do not claim Stop or Return Original works immediately**: both presently only stop future owner grants and leave already-buffered alt audio untouched; no proven publisher reprepare. Do not generate/deliver another APK as complete without fixing or explicitly marking that blocker, matching full CI and real HONOR owner check. Preserve frozen FileInfo/Cipher/AudioTrack and owner backup. Detailed status: `docs/android/NEXT-CHAT.md` and `A1-363-ANDROID-OWNER-TEST-UX-PARITY-AND-MAINLINE-PROMOTION-20261211.md`.

> **Актуализация A1-363 — 11.12.2026 (после первого code pass).** Прежняя owner-accepted comprehensive APK source `9e691b709e37772e0f91a13342847a021f918029` закреплена в `backup/celikom-a1-pre-362-owner-accepted-20261210-9e691b` (обычная read-only branch, не protected tag). Для A1 создан отдельный primary development ref `development/celikom-android-a1-mainline-1-20261211` на A1-363 code commit `7cc27a2c75b0c47670d9dcff4f1a767189622cbc`. Глобальный GitHub `main` оставлен без изменений из-за большой diverged истории. В code commit исправлены monotonic current-song revision/backend response pin, один Start/Stop, scroll, точный promo/version copy и compact notification; текущая owner device acceptance открыта. UI isolated CI #48666419510 и JVM #48666419662 PASS; module/x64/ARM13/owner-build ещё выполнялись на момент записи. Ветку, CI links и device checklist смотреть в `NEXT-CHAT.md` и [A1-363](A1-363-ANDROID-OWNER-TEST-UX-PARITY-AND-MAINLINE-PROMOTION-20261211.md). Frozen audio MAINLINE-1 не изменён, APK владельцу пока не выдавалась. 
>
# CELIKOM Android A1 — обязательные правила работы и единый план

Дата: 10 декабря 2026  
Репозиторий: manufact-test/nomusic  
Рабочая ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112  
Единственная рабочая архитектура: MAINLINE-1  
Owner-accepted audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261

> **Это главный регламент проекта.** Он имеет приоритет над противоречащими старыми handoff-инструкциями, временными планами APK и предложениями из предыдущих чатов. Если старый документ предлагает сразу собрать APK, удалить класс, прекратить диагностику или начать отдельную архитектуру — сначала свериться с этим регламентом.

> **АКТУАЛЬНОЕ ДОПОЛНЕНИЕ A1-363 — 11.12.2026 (приоритет над прежним A1-362 handoff).** Владелец установил A1-362 owner-test APK на HONOR 50. На скриншоте музыка играет; Yandex media card и CELIKOM notification показывают «Пушка — 10AGE». Но панель C показывает другой трек («Как в 2010 — Татем, Ямы Восточный Округ») — проверить stale/mismatched current-song state. Обнаружены UX gaps: вместо одного Start/Stop toggle видны «Работает» + «Стоп»; не видны Suggest/Upload; подписи owner promo и version status неверны/непонятны; панель обрезана и не прокручивается до «Вид обращения»; account уже подключён, происхождение сохранённой auth session проверить без logout/clear-data и без логирования секретов. В шторке дублируется название песни; нужно одну белую строку «Название — Исполнитель» и connection status в header справа. Подробная задача: [A1-363](A1-363-ANDROID-OWNER-TEST-UX-PARITY-AND-MAINLINE-PROMOTION-20261211.md).
>
> **Backup / promotion:** предыдущая owner-accepted comprehensive APK source = `9e691b709e37772e0f91a13342847a021f918029` (run #48571206740 attempt 2). Сохранить её immutable tag/backup до promotion. Live рабочая ветка при постановке A1-363 = `1081349a512e3c2b121e4a9d694655b9a422cf8a` (7 commits ahead of ранее указанного `db53db7`). GitHub main = `b04dbdc43054f3e1f11213ecbae1039f2f6f895f`; сравнение с working branch: DIVERGED (6809 ahead / 3905 behind, merge base `a9f3b60ed42d3b4a2b2a07fd9be6834dbc0ecdf5`). Не выполнять blind merge/force push/reset. Сначала найти безопасный promotion path; если требуется destructive overwrite — остановиться и согласовать. Owner audio baseline `3be79da...` остаётся FROZEN.
>
> **CI / A1-362:** [#48654800659 attempt 2](https://github.com/manufact-test/nomusic/actions/runs/48654800659) workflow success, Android 13 guest booted; внутренний runtime gate остался `NO_GO_MANUAL_OWNER_TEST` (0/25 resumed observations, no fatal crash/main exit). APK — PRIVATE/DRAFT, не product release; owner screenshot is positive device smoke, not complete acceptance. Не повторять полный альбом, не менять FileInfo/DTO/Cipher/AudioTrack, не делать production deploy.


> **Дополнение A1-362 — актуальное состояние после CI follow-up, 10.12.2026.** Live code checkpoint перед docs-only обновлением: `c16b1b1ef7b76a3d87f334bec21ba696db3c517f`; последний code fix `9f91980e87be1b78f2152c7c16b10b6852eddfbe` убрал скрытый `Notification.Builder.setSilent`, сохранив тихий канал через публичные Android API. UI #48637971869, JVM #48636616187, x64 compile #48638371234 и #170 compile #48638380513 — PASS (на указанных в NEXT-CHAT коммитах). MAINLINE-1 #48637971768 и ARM13 #48637971795 — runtime FAIL/NO_GO: клон не вышел на стабильный RESUMED, `resumed_observations=0`; музыка/account не тестировались. Не выдавать это за PASS и не отключать гейты; эти результаты сами по себе не доказывают дефект A1-362. `NativeCurrentSong` и read-only MediaSession observer подключены к панели C и notification; Track ID берётся только из строгой MediaSession metadata, Suggest/Upload pinned по ID+revision. Это **source implementation, не device acceptance**: HONOR 50 Track ID, Android 13 permission/delivery и end-to-end действия ещё не проверены. APK не собиралась/не выдавалась. MAINLINE-1 FileInfo/Cipher/AudioTrack остаётся FROZEN. [Контракт и актуальный handoff A1-362](A1-362-ANDROID-NOW-PLAYING-NOTIFICATION-AND-ONE-TAP-SONG-ACTIONS-20261210.md); точный статус и следующий шаг — в `NEXT-CHAT.md`.
>
> **Актуализация A1-360 с учётом A1-362 — 10.12.2026.** Фирменный Android overlay `NativeCelikomWebPanel` остаётся локальной копией popup extension, круглая C не заменяет Яндекс UI. Ручные Track ID/ссылки/название/исполнитель/длительность удалены из мобильного сценария; данные приходят из общего `NativeCurrentSong`. Панель и Android notification используют один state source. **Это подтверждено исходниками и isolated UI contract, но не устройством**: точность publisher Track ID, Android 13 permission и фактические действия шторки требуют одного owner walkthrough после CI PASS и отдельного разрешения. Windows функциональный parity отдельно не объявлять. [A1-360](A1-360-ONE-UI-CHROME-DESKTOP-ANDROID-BRANDED-OVERLAY-20261210.md), [A1-362](A1-362-ANDROID-NOW-PLAYING-NOTIFICATION-AND-ONE-TAP-SONG-ACTIONS-20261210.md).
>
> **Актуализация 10.12.2026 — A1-358 (целый Android customer UX batch, одна приёмочная проверка).** После A1-348 владелец поручил без остановок собрать практически весь customer Android A1 UI и перейти к одному общему тесту вместо многих диагностических APK. Реализованы базовое меню CELIKOM, register/login/verify/resend/reset/logout, профиль/устройства, сроки доступа/подписки, промокоды, заявки на отсутствующий TrackId, статус версии, support inbox/history/pagination, подтверждённая правами bounded SAF MP3 upload в уже существующую очередь модерации. TXT диагностику видят только 2 разрешённых админа после fresh `auth/me` (включая recheck на экспорт). Customer network отдельно от музыкальных grant/prefetch. **Не трогать owner-accepted FileInfo/Cipher/AudioTrack**. Тесты исходников и полный module compile на последнем HEAD ещё подтвердить, реальная APK/UI runtime ещё не приняты. [A1-358 handoff](A1-358-ANDROID-CUSTOMER-PORTAL-FULL-BATCH-20261210.md). Одно owner approval/тест после CI; не выпускать/не деплоить без разрешения. Исследование Яндекса до нового этапа отложено.
>
> **Актуализация 10.12.2026 — A1-348 (новый приоритет: Android customer UX).** Владелец перенёс необязательную дальнейшую диагностику Яндекс Музыки на потом. На первом плане **пользовательский Android A1** и общие auth/entitlement/promo/track-request/upload/support backend функции, а не только web `AdminPanel`. Большая открытая `TXT`-кнопка заменена маленьким `CELIKOM` account menu; диагностический экспорт требует fresh `auth/me` и совпадения с двумя наследованными admin SHA256 email, проверяется дважды. Клиенту добавлены register/verify, доступ, промокод, заявка на отсутствующий TrackId (не аудио-upload). Полный отчёт: [A1-348](A1-348-CUSTOMER-ACCOUNT-UI-ADMIN-DIAGNOSTICS-AND-EXISTING-API-20261210.md). Native full-module compile/owner UI runtime пока не принят; отдельный audio owner baseline FROZEN. Никакой публикации/продакшен-деплоя, не строить вторую account/admin систему. Следом: подтверждение CI, SAF-upload и support/profile через существующие сервисы, без изменений FileInfo/DTO/Cipher/AudioTrack.
>
> **Актуализация 10.12.2026 — A1-345 (текущий этап админки).** Owner-pass Android MAINLINE-1 остаётся FROZEN, ни APK, ни production music не меняли. Добавлен owner-only read-only Track ID readiness в **существующий** `AdminPanel.php`, проверяющий точный approved active catalogue, локальный asset и условия signed Resolve/Range/Android MP3 без выдачи grant. Подробности и ограничения — [A1-345](A1-345-EXISTING-ADMIN-READONLY-RESOLVE-READINESS-AND-BILLING-GATES-20261210.md), PHP CI #48595991897 PASS. Исторический `NOT_FOUND` без live production данных по конкретному Track ID остаётся неатрибутированным. Native Android A1 не применяет `gain_db` как усиление; browser extension применяет через Web Audio, admin copy теперь точен. Платная подписка в backend подготовлена моделями, но `FEATURE_BILLING_VIEWS` read-only и paid user→Resolve→Range не активирован; до owner-approved provider integration не объявлять оплату готовой. Admin не деплоен, production не тронут, публикации не было. Следующее: existing admin/release consistency и отдельный safe billing enablement, **никакого повторного альбома/диагностических APK**.
>
> **Актуализация 10.12.2026 — A1-343 (приоритет над историческими checkpoint внутри раздела 2).** Один owner-only MAINLINE-1 comprehensive APK получен: CI #48571206740 attempt 2 PASS, приватный DRAFT. Owner TXT `CELIKOM-A1-Diagnostics-1796915526400.txt` разобран полностью в [A1-342](A1-342-MAINLINE-1-COMPREHENSIVE-OWNER-TXT-RESULT-AND-RELEASE-CLEANUP-20261210.md): 787 main events без потерь, 3 APPROVED grant/Range, 1 подтверждённый DTO_PATCH; Stage B source attribution остаётся отдельной недоказанной границей и не блокировала patch. Cipher/Codec/AudioTrack активны, exact сквозная identity не доказана. SOURCE_FIRST NOT_CONNECTED, PCM IDLE, alternate Exo 0; три orphan-класса уже исключены из APK, физический source/test/CI delete без retire_proof запрещён. Принятый ручной PASS альбома не повторять. **Никакой новой APK ради optional static gaps.** Следующий этап — существующая веб-админка: [A1-343](A1-343-EXISTING-ADMIN-MAINLINE-1-FIRST-INTEGRATION-20261210.md). Ошибочные тексты о mandatory Album/Edition identity исправлены в `AdminPanel.php`, отдельный PHP test CI #48578383345 PASS. Музыкальный код/подпись/серверная логика не менялись; деплой не выполнялся. Актуальный handoff — `NEXT-CHAT.md`.

> **ФИНАЛЬНЫЙ OWNER PASS — 10.12.2026, A1-344.** Владелец лично проверил на HONOR 50 **весь альбом заменённых CELIKOM песен в машине через мобильный интернет**: абсолютно без лагов, пауза/возобновление, перемотка и переключение треков работают идеально. Это **owner-accepted PASS именно диагностической APK**; считать музыкальное воспроизведение готовым/замороженным на этапе подготовки релиза. Запрещено снова просить прогонять альбом или менять работающий MAINLINE-1 из-за необязательного диагностического пробела. Исследованные FileInfo/Cipher и Stage B — см. A1-342. Сейчас работать в **существующей админке**, сначала согласовать каталог/Resolve/entitlement/gain, проверить NOT_FOUND по реальным данным без предположений, подготовить релизную готовность. Последняя правка админки A1-343 и PHP CI PASS; **ни публичного релиза, ни production-деплоя не было**.

## 1. Три конечные цели

### 1) Полностью понять рабочее подключение к музыке

Нужна воспроизводимая инженерная карта всей цепочки CELIKOM:
- как приложение узнаёт текущий оригинальный трек и его точную идентичность;
- где и как запускается CELIKOM Resolve;
- как проверяются signed grant, срок действия, owner/session и доступ к аудио;
- как работают FileInfoGrantCache, pending и ожидание результата;
- как CELIKOM попадает в оригинальный FileInfo/Retrofit response;
- как меняется DTO и как сохраняется fallback на оригинальный ответ;
- как marker Cipher пропускает байты только для CELIKOM-ответа;
- как данные доходят до штатных ExoPlayer/Media3, MPEG decoder, MediaCodec и AudioTrack;
- как реально работают Play, Pause, Resume, Seek, Next, Previous и смена поколения трека;
- где проходят ошибки, отмена, возврат к оригиналу и защита от устаревших callback.

Результат — карта «кто вызывает кого», какие объекты и идентификаторы связывают стадии, какие контракты используются, что доказано статически, что подтверждено диагностикой, а что неизвестно. В будущем правки выполняются по этой карте, а не вслепую.

### 2) Удалить весь действительно лишний код

Убираем ненужное из APK/runtime, диагностики, тестов, CI и старых экспериментальных модулей. Но ничего не удаляем по предположению: сначала устанавливаем назначение и зависимости, при необходимости добавляем диагностику, проверяем реальные сценарии и только затем принимаем решение.

### 3) Довести существующую админку до этой архитектуры

После понимания и очистки музыкальной архитектуры приводим существующую админку/backend в соответствие с реальным приложением: каталог и точная идентичность треков, album/edition identity, версии аудио и gain, доступ/trial/entitlement и signed Resolve, состояние интеграции и инциденты, диагностика и поддержка, роли и аудит действий.

Не создаём вторую админку и параллельную entitlement-систему. Сначала разбираемся, что уже есть и как оно связано с Android.

## 2. Текущий статус — не путать факты

### Рабочая версия
- MAINLINE-1 — единственная рабочая база.
- Владелец уже вручную подтвердил работу подборки примерно из 10–20 композиций, включая «Ау» и «Метамфетамир»: звук, пауза/возобновление, перемотка, возврат и переключение работают. Это принятый owner-reported PASS. Не заставлять повторно проходить весь альбом.
- Исторический APK, подпись и SHA не переписывать. Не возвращаться к старым BETA как к альтернативной рабочей базе.
- Последний проверенный live code/test checkpoint: bb9f9b486c0bab31766d8d7ce4f3627c8eb6e75a (static scanner/tests only; production audio unchanged). Последующий docs commit проверить отдельно.

### Ранее наблюдавшаяся рабочая цепочка

По ранее принятой owner-диагностике и коду (A1-326) зафиксирована последовательность:

**original Yandex TrackId context → CELIKOM signed Resolve → signed grant + audio Range validation → FileInfoGrantCache → Retrofit Response/FileInfo DTO patch → Cipher marker-key passthrough → штатный MPEG decoder / ExoPlayer → Android AudioTrack.**

Это доказательная карта ранее наблюдавшегося пути, но не разрешение считать каждую стадию подтверждённой в любой последующей сессии.

Ключевые узлы:
- **NativeOwnerControlPlane** запускает отдельный FileInfo Resolve, работает с owner epoch, pending/cache и проверяет grant.
- **FileInfoGrantCache** хранит короткоживущий результат для точного publisher TrackId и защищает от устаревших поколений.
- **ExitCallsiteWitness.processFckFileInfoResponse** проверяет FileInfo URL, совпадение response TrackId с недавно замеченным оригинальным FileInfo request, HTTP 2xx и распознанную FileInfo DTO shape; затем запрашивает signed grant для того же TrackId. StageBAudioEvidence.onConfirmedOriginalFileInfoResponse() вызывается отдельно для source-attribution diagnostics: его joined result не является DTO patch gate. Если response не eligible, body не распознан или пригодного grant нет — оригинальный DTO остаётся без подмены.
- **CelikoFileInfoResponsePatcher** меняет подходящий FileInfo DTO только при наличии проверенного CELIKOM HTTPS audio URL; при неполной/неудачной записи откатывает изменения.
- **CelikoCipherPassthrough** распознаёт только специально помеченный Cipher instance; посторонние Cipher продолжают штатную обработку.
- Далее используются штатные Yandex Exo/Media3, MPEG decoder, MediaCodec и Android AudioTrack.
- Серверный **AudioController** проверяет подписанный URL/token, optional session entitlement, локальный файл, размер/MIME, ETag и Range.

### Что показала последняя диагностика A1-334

Owner TXT CELIKOM-A1-Diagnostics-1796893750901.txt уже получен и разобран:
- экспорт полный: 750 событий, без dropped/truncated/write failures и missing context;
- две FileInfo response generation совпали со своими request TrackId, но не были связаны с текущим выбранным source: ORIGINAL_SOURCE_JOIN=NOT_JOINED;
- Resolve для этих поколений вернул NOT_FOUND, grant не появился, DTO_PATCH=0;
- одновременно оригинальная Yandex Exo-цепочка target «Как в 2010-м» наблюдалась; отдельная S08 current Track+Album+Source chain имела PASS;
- Source-first оставался NOT_CONNECTED, alternate Exo open/read — 0, PCM trial — IDLE;
- MediaSession callback invocation counters были 0. Это не опровергает ручное подтверждение работающих pause/seek; это означает, что конкретный observer не поймал реальный dispatch.

**Правильная интерпретация:** общий ручной PASS альбома сохраняется. Последний TXT показывает, что именно в этой диагностической сессии FileInfo response не был связан с выбранным target source и CELIKOM DTO patch не применился. Это пробел атрибуции конкретной сессии, а не основание объявлять сломанным весь звук или менять рабочий путь наугад.

### Последний статический аудит Player controls — A1-339

Подробный текущий результат: [A1-339 — MediaSession → Handler/Runnable dispatch](A1-339-MAINLINE-1-MEDIASESSION-RUNNABLE-DISPATCH-20261210.md).

- Signed Yandex #120: 16 splits, 6 DEX, 254 355 code bodies, 0 undecoded, 0 prototype-bound skips.
- [CI #48555390804](https://github.com/manufact-test/nomusic/actions/runs/48555390804) — PASS, 25 synthetic tests. Только static scanner/tests; owner audio не изменён. APK не собирался/не экспортировался; ARM13 и issuer JVM jobs SKIPPED.
- Direct Player API: Play/Resume — 9, Pause — 12, Seek/Next/Previous — 0. Platform MediaSession.setCallback — 4; TransportControls — 2 (Play/Pause); Media3 — 0. Generic Seek — Android MediaPlayer.seekTo(int), не Yandex Player.
- Новый статический путь: все пять callback groups доходят до общего helper 4AA76C4830AC, который передаёт конкретный Runnable class fingerprint 4C1E4D651485 в Android Handler handoff (Handler.post(Runnable)-shaped). Следующий шаг — exact run() только этого класса, не глобальные 1 248 Runnable implementors.
- Shared interface B172064DDBF3 имеет два package implementors; второй использует поле PLATFORM_MEDIA_SESSION через helper chain C19AC1065022 → 615C7B5627BB. Контракт пока не классифицирован.
- Bounded 8-edge callback→Player graph по-прежнему не находит Player API path. Это не runtime proof: runtime_dispatch_proven=false, virtual_dispatch_resolved=false, cross_dex_calls_resolved=false, current Player receiver identity false.
- Не путать main Player-action graph со вторичным callback-body census: у последнего interface_dispatch_truncated=true во всех пяти callback groups; Next/Previous summary cap — 96 из 600 reachable nodes. Полную nested closure не заявлять.
- Stage B и DTO→Cipher→Codec→AudioTrack остаются отдельными незакрытыми вопросами; детали и ограничения — в A1-339/A1-338.

**Важная граница FileInfo:** ORIGINAL_SOURCE_JOIN=NOT_JOINED — отдельный Stage B attribution result, а не причина отказа DTO patch. Для patch нужны eligible FileInfo response и пригодный signed grant. В A1-334 одна eligible response не имела grant (Resolve NOT_FOUND), поэтому DTO_PATCH=0; причина отсутствия Stage B join остаётся отдельным неизвестным.

### Не путать с рабочим путём
- SOURCE_FIRST_BATCH_READ_ONLY=true — старый source-first эксперимент остаётся read-only/not connected. Не активировать его для «улучшения диагностики».
- Native PCM/alternate Exo и renderer/Child/Factory/DataSource эксперименты не считать рабочим путём без отдельного доказательства.
- NativeHookEntry с #170 version gate нельзя путать с MAINLINE-1 на #120. В A1-333/A1-334 для #170 target наблюдалось attach YES / target NO.
- NativeOwnerControlPlane внутри Android — runtime-компонент signed Resolve/cache. Это не веб-админка.

## 3. Обязательный порядок работы

### Этап A — зафиксировать исходное состояние
1. Прочитать этот регламент и NEXT-CHAT.md.
2. Получить актуальный HEAD ветки и проверить историю коммитов.
3. Проверить, какие изменения после code checkpoint — только документация, а какие затрагивают код.
4. Зафиксировать baseline, APK provenance, signer и последний принятый owner PASS.
5. Не делать reset/rebase на старую BETA и не переписывать рабочую ветку без основания.

### Этап B — полностью картировать музыкальную архитектуру

Сначала читать исходники и прослеживать реальные вызовы. Не делать выводы только по названиям файлов или комментариям.

Для каждого узла фиксировать: файл/класс/метод; входящего caller и следующий callee; точный объект/идентификатор между стадиями; контракт и проверки; fallback и поведение при отказе; тесты/CI; статическое доказательство; runtime/owner evidence; статус и пробел.

Обязательно пройти:
1. Xposed entrypoints, manifest/list регистрации, host/version gates и загрузчики.
2. Выбор текущего трека и получение исходного TrackId/Album/Edition.
3. Resolve, HTTP transport, signed grant, expiry, owner/session и Range.
4. Cache/pending/complete/fail и смену owner epoch.
5. Retrofit/FileInfo response: request matching, response eligibility, current-source join.
6. DTO patcher: все изменяемые поля, rollback и original fallback.
7. Cipher init, marker identity, update/doFinal passthrough и unrelated Cipher.
8. Exo/Media3 factory, source, decoder, codec и AudioTrack.
9. Реальные dispatch точки Play/Pause/Resume/Seek/Next/Previous и смену трека.
10. Полный диагностический путь: emit → buffer → append → rotate → snapshot → export.
11. Все тесты, Gradle source sets, JavaCompile excludes, CI jobs и фактический DEX APK.

Отдельно построить карту управления плеером. Не считать регистрацию MediaSession callback доказательством реального вызова. Не выводить seek из одного AudioTrack.flush. Если точная точка управления неизвестна — сначала статически найти реальный dispatch, затем при необходимости добавить узкую диагностику.

**На этом этапе не переписывать музыкальную логику, не включать старые механизмы и не чистить классы.** Сначала закончить карту и явно обозначить неизвестные места.

### Этап C — диагностика только там, где не хватает доказательств
- Сначала использовать уже полученные owner TXT, CI, signed DEX и существующие counters. Не просить повторно присылать уже полученные материалы.
- Не дублировать работающие observers и не добавлять логи «на всякий случай».
- Если вопрос решается статически — решить статически, без APK.
- Если runtime-ответ необходим — добавить минимальный read-only observer только на подтверждённую точку.
- Для сквозной связи использовать эфемерный playback-generation/correlation ID, не раскрывающий TrackId.
- Экспортировать конечные категории/outcomes/reason codes. Не писать raw TrackId, URL, signed grant, ключи, токены, email, account IDs, аудиобайты и чувствительные exception message/stack.
- Observer должен быть fail-open: не менять аргументы/результаты исходных вызовов, не блокировать main thread, не делать sleep/wait на playback thread, не инициировать лишний Resolve и не вмешиваться в декодер.
- Диагностика bounded. Проверять каждый уровень буфера/ротации отдельно; явно показывать dropped/truncated/write-failure/missing-context. Нулевой dropped counter одного уровня не доказывает полноту остальных.
- Не добавлять диагностическую работу в per-byte/per-frame hot path без крайней необходимости.

**APK-политика:** сначала закрыть статический аудит и подготовить весь нужный набор diagnostics. Если без телефона никак, собрать одну комплексную диагностическую APK, а не серию частичных сборок. Вторая APK допустима только если первая выявила отдельный новый пробел, который нельзя было заранее включить. Не собирать APK ради проверки догадки или одного счётчика. Каждый build должен пройти полный JVM/static/Gradle/ARM13/signer/DEX gate. До готового проверенного артефакта владельцу ничего устанавливать не нужно.

### Этап D — классифицировать код

Классификация выполняется на уровне методов и зависимостей, не только целого класса:
- **ACTIVE_REQUIRED** — подтверждённый узел рабочего музыкального пути.
- **ACTIVE_SUPPORT** — нужные проверки, ownership, cache, fallback, expiry, security и инфраструктура.
- **OBSERVABILITY_REQUIRED** — диагностика, которая закрывает конкретный вопрос или нужна для сопровождения.
- **OBSERVABILITY_REDUNDANT** — диагностика дублирует другой доказанный источник и не добавляет ценности.
- **LEGACY_CANDIDATE** — старый/экспериментальный код, назначение или отсутствие использования ещё не доказаны.
- **UNUSED_PROVEN** — доказано, что узел не нужен.

Для UNUSED_PROVEN нужны все применимые проверки:
1. нет реальных production callers;
2. проверены reflection/Class.forName, entrypoint, manifest/list, dynamic loading и callbacks;
3. проверены Gradle sourceSet и JavaCompile;
4. проверены тестовые callers и CI scripts/workflows;
5. проверен фактический DEX собранной APK;
6. проверены runtime diagnostics и fallback;
7. доказано, что удаление не разрывает активную цепочку и не скрывает важную диагностику.

Ноль текстовых ссылок или ноль runtime events сам по себе ничего не доказывает. Нельзя считать hook неиспользуемым, пока не проверены его регистрация, host/version gate и достижимость.

### Этап E — безопасно очистить проект
- Сначала убирать только цельные доказанные dependency clusters.
- Если класс смешанный — выделять методы/ветви; не удалять весь класс.
- Удалять вместе с ненужной реализацией её тесты, фикстуры и CI, чтобы мёртвый код не оставался в диагностике.
- Нужные регрессионные тесты и полезные observers сохранять.
- Кандидаты, уже исключённые из APK, не считать автоматически доказанно ненужными: исходники и тесты пока сохранены, retire_proof=false.
- Три текущих staged candidates: NativePcmProbe, NativeProductionFactoryProxyGate, NativeSourceInstanceFence. Их DEX-исключение зафиксировано в A1-334; физическое удаление разрешено только после полного source/reflection/test/CI dependency review.
- Не удалять целиком смешанные ExitCallsiteWitness, NativeOwnerControlPlane, NativeTrackIdBetaPolicy, NativeHookEntry и другие shared classes без method-level разбора.
- После каждого cleanup cluster запускать соответствующие unit/JVM/static/Gradle/ARM13/DEX проверки. Сравнивать рабочую цепочку и fallback до/после.
- После очистки убрать устаревшие BETA-комментарии и диагностические события, но только после того, как их смысл и необходимость установлены.

### Этап F — закрепить чистую архитектуру

После карты и cleanup обновить документацию: схема всех стадий и вызовов; подтверждённые контракты и fallback; карта controls; карта diagnostics/export; оставшиеся ограничения; список ACTIVE/OBSERVABILITY/LEGACY/UNUSED_PROVEN; тесты/CI для каждого важного узла; новый baseline и provenance.

Будущий разработчик должен суметь найти точку правки и понять, какие связанные проверки запускать, не исследуя всё заново.

### Этап G — существующая админка

Только после этапов B–F. Сначала карта уже существующего backend/admin, затем список недостающего.

Подтверждённые точки входа:
- server/src/Admin/AdminPanel.php — существующий web admin и маршруты;
- server/src/Admin/NativeIdentityService.php — owner-only точная Yandex Track/Album/Edition identity с проверкой ожидаемого service_track_id и audit_log;
- server/src/Admin/AudioGainService.php — настройка gain −12…+12 dB с проверкой актуального значения и audit log;
- AdminPanel содержит маршруты metadata, native-identity, audio-gain и incidents;
- server/src/Http/AudioController.php — выдача аудио: подписанный token, optional session entitlement, storage, MIME/size, ETag и HTTP Range;
- NativeOwnerControlPlane на Android — отдельный runtime control plane для signed Resolve/grant/cache, не UI админки.

На этапе админки проследить цепочку **admin UI → authenticated route → service → DB/audit → Resolve/entitlement → Android runtime**. Проверить роли, CSRF, optimistic concurrency, owner-only identity, incident freeze и действующие entitlement. Не создавать параллельную таблицу/service/endpoint, если уже есть подходящий. Trial/payment функции считать готовыми только после проверки реального кода и тестов, не по старым планам.

## 4. Жёсткие запреты
- Не ломать подтверждённую MAINLINE-1 ради архитектурного эксперимента.
- Не активировать SOURCE_FIRST, PCM, alternate Exo или другие legacy paths ради красивых counters.
- Не менять FileInfo/grant/DTO/Cipher/decoder/AudioTrack без конкретного воспроизводимого дефекта.
- Не удалять неизвестное и не «комментировать наугад» код, который может участвовать в рабочем пути.
- Не просить владельца снова тестировать весь альбом или повторно присылать уже разобранный TXT.
- Не менять VPN, мобильную сеть, DNS и другие сетевые условия в текущем цикле: это отдельная будущая проверка.
- Не очищать данные, не удалять приложение, не выходить из аккаунта, не создавать вторую копию Yandex Music.
- Не менять signer, package identity и способ обновления существующей установки.
- Не публиковать APK/приложение и не выпускать production без отдельного разрешения.
- Не заявлять «готово», «работает» или «удалено», пока результат не подтверждён CI, DEX, runtime или owner evidence.
- Не уводить работу в соседние задачи. Любое новое направление должно быть напрямую необходимо для одной из трёх целей.

## 5. Передача между чатами

Каждый новый чат обязан:
1. прочитать этот регламент и актуальный NEXT-CHAT;
2. проверить live HEAD и последние commits;
3. не просить владельца повторять уже сделанное;
4. продолжить с конкретного незакрытого пункта, а не заново планировать проект;
5. перед любым APK/удалением показать конкретное доказательство и ожидаемый эффект;
6. по завершении этапа обновить этот документ/NEXT-CHAT и подготовить следующее первое сообщение.

**Текущая первая задача следующего чата — A1-383 CODE-FIRST:** обязательно следовать `docs/android/NEXT-CHAT.md` и `A1-383-CODE-FIRST-STOP-RESTORE-EXACT-IDENTITY-OWNER-APK-HANDOFF-20261211.md`. A1-383 supersedes diagnostic-first prompt A1-380. Владелец уже проверил A1-378 и сообщил отказ: правильный трек отображается, но считается неизвестным/незагруженным; Suggest/Upload доступны для уже существующей песни; Stop и Restore не работают. Полный диагностический TXT уже разобран и находится в личной Library — не просить его повторно и не начинать диагностику с нуля. A1-381/A1-382 source changes уже внесены: приоритет играющей MediaSession, draggable/persisted logo, защита от cancelled/stale presence, truthful playback label, точная metadata revision. Продолжить точечную реализацию единой Track ID + revision через FileInfo/Resolve/grant/current publisher source, затем реально исправить Stop/Restore/Start с сохранением PeriodID/SLOT_B/source-reference/owner-generation guards. Цель — после focused tests и обязательных compile/CI/DEX/signing gates выпустить один приватный UPDATE_EXISTING owner-test APK, а не ещё один диагностический отчёт. Если pipeline допускает только честный manual owner-test exception при ARM13 NO_GO, явно пометить `NO_GO_MANUAL_OWNER_TEST`; не выдавать его за PASS и не обходить проваленные обязательные проверки. Не менять frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`, global main, backend, package, signer, owner account или lifecycle.