> **SUPERSEDED BY A1-364 / owner rejection 11.12.2026.** A1-363 APK от [#48668332616](https://github.com/manufact-test/nomusic/actions/runs/48668332616) установлена на HONOR 50 и **отклонена** по реальным скриншотам. Новая задача и перечень source fixes/незакрытых P0/CI/PRIVATE APK: [A1-364-OWNER-REJECTED-ANDROID-UX-REPAIR-AND-APK-HANDOFF-20261211.md](A1-364-OWNER-REJECTED-ANDROID-UX-REPAIR-AND-APK-HANDOFF-20261211.md). Последний незавершённый CODE checkpoint `4c242c5c5a5232fb53fbd0dc3a34e5ac8841b406`. Owner acceptance на ремонте **нет**, новый APK **не выпускался**. Не считать статическую сборку лечением Stop/Restore или version-status. Новый запрос пользователя — доделать всё в следующем чате и только после проверок передать одну новую PRIVATE DRAFT APK.

## A1-364 — owner rejected A1-363 APK; repair checkpoint, NOT accepted (11.12.2026)

The A1-363 private APK delivered from run #48668332616 is **not owner-accepted**. The owner's six HONOR 50 screenshots show major failures: new control wording/Stop vs the real audio, Restore original is just Stop, missing Suggest/Upload because version status is unknown, giant OS support selectors and promo-activation button, square dark sheet, stale unswipeable shade after Yandex exit, and support song diagnostics sent as an empty object.

**Source fixes under review** (working branch source through `8b11032115342a42c6fb45e3b9ff74f52691147e`, not a new APK):
- Rounded native WebView clip and source-matched compact mobile support/account styles; support-kind and support-category use a compact in-panel menu with original extension option values and category labels, no system picker. Added explicit read-only version retry and disabled-but-visible Suggest/Upload while presence remains unknown/checking. The buttons MUST unlock only after exact current publisher Track ID has server-confirmed `none`.
- Version-status transport now distinguishes 404/429/5xx/network, uses fail-closed `NativeCurrentSong.setVersionFailure`, and explains a concrete failure rather than asserting absent version. Backend `TrackUploadStatusService` route is valid in source; production deploy/network state is **NOT verified**.
- Song support report now attaches exact pinned track plus server-whitelisted diagnostics `enabled`, `phase`, `controllerPresent`, `durationMs`, NOT raw email/token/URLs/diagnostic events; server normalizes via `server/src/Support/SongReport.php`. General support remains a separate email-response request; full extension diagnostic parity is not claimed.
- Native CELIKOM notification is non-ongoing, cancels on missing song or when CELIKOM disabled, offers safe `Проверить версию` when status is unknown/checking, and observes read-only `MediaSession.setPlaybackState` to clear on STOPPED/NONE/ERROR while leaving original publisher method execution unchanged. No promise of exact HONOR icon/header alignment until device acceptance.
- A1-364 native JVM regression covers HTTP 404 fail-closed and successful retry, source test state from `NativeCurrentSongTest`. Earlier UI static CI has passed on intermediate commits; full x64/ARM13 and scoped compile must be checked at **latest** code SHA.

**Still blocking new APK / production parity:** `stop()` and `restore()` in `NativeCelikomWebPanel.Commands` both currently delegate to disabling owner control (safe future source); that does not switch out already buffered CELIKOM audio during the current track. Do not mark Stop/Restore fixed or claim immediate original playback; a verified publisher MediaSession/player dispatch path is required. Do not blindly mutate frozen FileInfo/Cipher/AudioTrack/player or re-test the whole accepted album. Owner device check of new layout/notification/version query still pending. No new owner APK has been released for this repair.

---

## A1-363 — повторный parity/security аудит и приватная выдача (11.12.2026)

**Owner permission:** проверка всего UX и выдача ровно одной private draft APK разрешены. Коммит для export `7699de04f554773f2f4fb9271fe49b8ec4943b1d` содержит только обязательный workflow comment + маркеры `[export-mainline-1] [owner-approved-a1-362-test]`; не меняет Android code, audio/signature/package identity. [Owner export CI #48668332616](https://github.com/manufact-test/nomusic/actions/runs/48668332616). До появления DRAFT и provenance **не выдавать** файл как готовый; не заменять его предыдущей A1-362.

### Источники истины и соответствие
| Компонент | Canonical extension | Android A1-363 source | Приёмка |
|---|---|---|---|
| Start/Stop | `extension/src/popup/popup.ts`, `playback-presentation.ts` | `NativeCelikomWebPanel.NATIVE_JS`: единый user-requested toggle, `Commands.start/stop` существующего owner gate | Device: реально меняет Старт↔Стоп, пауза Яндекса не тронута |
| Return original | `extension/popup/popup.html`: «Вернуть оригинал» | отдельный `restore`, прекращает будущую подмену; текущая загруженная песня может доиграть | Device |
| Theme/layout | `extension/popup/popup.css` | `EXTENSION_CSS` exact embedded source, мобильные overrides: один столбец управления и root scroll | Device: весь support / keyboard |
| Now playing | `extension/src/popup/popup.ts` actual track + artist | `NativeCurrentSong` получает строго MediaSession exact ID; WebView и notification один источник; revision stale guard | Device: Yandex media card == C == shade при A→B |
| Version text | `extension/src/popup/version-status.ts` | `none`: «Версия песни CELIKOM ещё не загружена»; `pending`: «Версия песни CELIKOM на проверке»; `approved`: «Версия песни CELIKOM доступна для подмены» | Device/API; unknown not none |
| Suggest / Upload | `extension/popup/popup.html` + `extension/src/popup/popup.ts` | gates: signed + exact track + server `none`; Upload additionally duration; native pending-safe actions use existing APIs | Проверить видимость; **не отправлять реальные данные** |
| Entitlement/promo | `extension/src/auth/access-status.ts` | promo allowed + `valid_until=null` ⇒ «Промокод · доступ навсегда» | Device API |
| Session/account | `extension/src/auth/auth-popup.ts`; Android native session | Encrypted `NativeOwnerSession`; `auth/me` gives email, not Yandex login. `UPDATE_EXISTING` retains user-owned secrets. | Device/server read-only provenance still open |
| Notification | Android native status, separate from Yandex player | `NativeCelikomNotification` one content line `title — artist`, title `Яндекс Музыка • CELIKOM`, subText connection | Device OEM visual, permissions |
| Support | `extension/popup/popup.html` | unchanged native WebView support forms, root scroll fix | Device bottom + keyboard |

**Account audit evidence:** `NativeOwnerSession.read` initially empty without saved encrypted `refresh_token`; `NativeOwnerControlPlane.login` and `verify` write session on explicit credentials/code; `access` refresh requires already valid stored refresh token, so it cannot mint an independent account. `NativeCelikomWebPanel.snapshot` calls `auth/me` only with session and then renders email from authenticated response. No hardcoded owner email/default credentials found in this path. This strongly supports update persistence rather than cross-device auto-login, but earlier human login time and handset session provenance **remain unproven**. Never clear or log secrets.

**CI status:** isolated UI #48666419510 PASS; native observer #48666419662 PASS; #170 compile #48666419758 PASS. Independent clone-alone ARM13 #48666419429 FAIL: `CLONE_ONLY_MASTER_KEY_INIT_OR_MAIN_NO_GO` (different lab environment; not owner handset validation). Owner private workflow #48668332616 currently active; *do not assume that compilation/workflow success is device runtime PASS*. Only distribution with matching provenance and owner signer + SHA256 is deliverable.

## Реализация A1-363: кодовый checkpoint 11.12.2026 (owner acceptance ещё нет)

- **Code commit:** `7cc27a2c75b0c47670d9dcff4f1a767189622cbc`; изменения только в 5 Android UI/current-song файлах и Java regression test.
- **Backup:** `backup/celikom-a1-pre-362-owner-accepted-20261210-9e691b` → `9e691b709e37772e0f91a13342847a021f918029`; read-only branch, не технически protected Git ref. Предыдущий artifact остаётся связан с run #48571206740 attempt 2. Сравнение previous source → checkpoint: 101 последовательный ancestor commits на pre-fix docs HEAD.
- **Безопасная dev promotion:** `development/celikom-android-a1-mainline-1-20261211` → кодовый checkpoint `7cc27a2...`. Это выделенная Android основная development baseline, **не** global `main`. Global main diverged, никаких переписываний и merge.
- **Current-song:** NativeCurrentSong revision передаётся во все состояния (включая отсутствие трека), version-status callbacks проверяют revision, inactive session callbacks не подменяют selected current; WebView отбрасывает запоздалую UI публикацию. Проверка при реальном переключении A→B на HONOR 50 остаётся обязательной.
- **Панель:** canonical embedded CSS из extension неизменён; один runtime Start/Stop с динамическим handler, отдельный Return original; Android CSS поправлен для document root-scroll и single full-width control. Точность scroll/soft keyboard на устройстве ещё не подтверждена.
- **Статусы:** true owner lifetime promo → «Промокод · доступ навсегда»; version labels exactly из `extension/src/popup/version-status.ts`. Не приравнивать unknown/checking к none. Если API не вернул none, действия правильно остаются скрыты; причину ответа/Track ID нужно установить device test, не делать force display.
- **Шторка:** header + connection subText, только одна строка title — artist; визуальный оттенок и точное header placement определяются Android/HONOR skin. Native actions продолжают использовать pinned ID+revision, без автоматической реальной отправки в рамках теста.
- **Auth provenance:** в source `NativeOwnerSession` хранит encrypted session через Android Keystore, UPDATE_EXISTING сохраняет; явный login/verify или refresh существующей сессии. Почему владелец видит конкретную почту — пока не подтверждено real-device audit. Не выходить и не очищать app data.
- **CI:** #48666419510 и #48666419662 PASS; #48666419758, #48666419536, #48666419429, #48666419494 ещё выполнялись при записи. Новая APK не вручена, public release/deploy отсутствуют.
- **Не затрагивалось:** frozen FileInfo/Cipher/AudioTrack/decoder и audio grants; не создавались новый player, second MediaSession, backend/admin и billing.

# A1-363 — Android: parity с расширением, current-song consistency, account-session audit и promotion baseline

**Дата:** 11 декабря 2026  
**Репозиторий:** `manufact-test/nomusic`  
**Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN  
**Предыдущая owner-accepted APK/code checkpoint:** `9e691b709e37772e0f91a13342847a021f918029`  
**A1-362 owner-test source:** `1081349a512e3c2b121e4a9d694655b9a422cf8a`  
**Актуальный live branch HEAD при постановке задачи:** `1081349a512e3c2b121e4a9d694655b9a422cf8a`  
**After the A1-362 code checkpoint:** subsequent commits are documentation-only; verify the live branch ref before making changes.  
**Статус:** A1-362 установлена на HONOR 50 и показала работающую музыку/уведомление, но владелец обнаружил заметные UI/parity и current-song consistency проблемы. Следующий этап — не новая аудиодиагностика, а безопасное закрепление версии и доведение Android UI до канонического UX расширения.

> Владелец прямо поручил: текущую A1-362 считать кандидатом на новую основную базу разработки; предыдущую рабочую версию сохранить как backup; после этого продолжать правки уже на новой базе. Это **не** разрешение на публичный релиз, production deploy, биллинг или публикацию приложения.

## 1. Контекст и подтверждённые факты

### A1-362 / CI / устройство
- CI run [#48654800659, attempt 2](https://github.com/manufact-test/nomusic/actions/runs/48654800659) завершился success; свежий Android 13 ARM64/ARMv7 guest загрузился, scoped module build и JVM job прошли.
- Важно: внутренний native runtime verdict остался `METRICA_READONLY_NATIVE_MAIN_NO_GO` / `NO_GO_MANUAL_OWNER_TEST`. На CI clone был установлен, entry screen/hooks наблюдались, но main activity имела 0/25 resumed observations; fatal crash/main exit не наблюдались. Одноразовый owner-approved export не превращает NO_GO в PASS.
- Owner-test APK A1-362 выпущена только как PRIVATE/DRAFT, не product release: [A1-362 owner-test draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-b993597903cfe46571fe). APK SHA-256: `1d6deb0b0fceda4f043bfbf5af6a3ff43b80f1f9fe1785fbbd5098a416ddf782`; signer — постоянный owner signer; install mode — UPDATE_EXISTING.
- На HONOR 50 владелец показал работающий Yandex media player и CELIKOM notification для «Пушка — 10AGE». Владелец не сообщил о прерывании воспроизведения. Это положительный smoke observation, но не полный тест всех кнопок/статусов и не основание повторять полный альбом.
- Аудио MAINLINE-1 остаётся принятой и замороженной базой. Не менять FileInfo/DTO/Cipher/AudioTrack/decoder и не запускать новую многодневную диагностику Яндекса.

### Замечания по скриншотам владельца от 11.12.2026
1. **Разные песни в разных поверхностях:** системный Yandex media card и CELIKOM notification показывают «Пушка — 10AGE», а панель C показывает «Как в 2010 — Татем, Ямы Восточный Округ». Это потенциально stale/mismatched current-song state. Обязательно проверить общий snapshot, revision, observer update и render binding; не считать текущий трек подтверждённым, пока все три поверхности не согласованы.
2. **Панель C:** сейчас видны две соседние кнопки «Работает» и «Стоп». Каноническое управление должно быть одной кнопкой-тумблером «Старт» / «Стоп» по реальному состоянию. Сохранить отдельную кнопку **«Вернуть оригинал»**.
3. В панели не видны ожидаемые **«Предложить песню»** и **«Загрузить версию»**. Проверить, почему они отсутствуют, восстановить их и применить точные server-state gates из расширения. Не показывать действия при `pending`, `approved`, `unknown` или `checking`; показывать только при достоверном `none`.
4. Текст **«Доступ по промокоду»** не соответствует понятному владельцу состоянию. У владельца постоянный доступ по его owner promo. Проверить реальный entitlement/API response и перенести точную формулировку из расширения; не менять entitlement/backend ради подписи.
5. **«Статус версии CELIKOM пока не проверен»** выглядит как ошибочный/непонятный статус. Не подменять им `none`, `pending`, `approved` или состояние подключения. Разделить version status, connection status, playback mode и entitlement; брать тексты/переходы из канонического расширения и фактического API.
6. Панель не помещается по высоте: нижняя часть, включая **«Связь с поддержкой» → «Вид обращения»**, обрезана; вертикальная прокрутка не работает. Сделать корректную прокрутку всего содержимого на экране HONOR 50, не теряя header/close и не ломая soft keyboard/navigation insets.
7. **Аккаунт уже отображается подключённым**, хотя владелец не помнит, что входил в этот email. Скриншот не доказывает самовольную авторизацию: A1-362 устанавливалась в режиме UPDATE_EXISTING, поэтому могла сохраниться сессия/данные прежней установки. Обязательно проследить происхождение состояния: старый сохранённый auth session, SharedPreferences/secure storage, login flow, auth/me и clone package. Подтвердить, что приложение не выполняет вход/привязку почты без явного действия пользователя. Не выводить токены, пароли, полные email или иные секреты в логи. Не делать logout, clear-data, uninstall/reinstall и не менять аккаунт во время аудита.
8. **Android notification shade:** Yandex media card показывает название и исполнителя, а CELIKOM notification повторяет название: отдельная строка «Пушка» плюс строка «Пушка — 10AGE». Убрать дубль; отображать один компактный текст **«Название — Исполнитель»** белым цветом. В header «Яндекс Музыка • CELIKOM» вынести реальное состояние подключения справа (например, «В сети», «Подключаемся», «Сбой» — только если такие точные labels/state mapping есть в расширении). Не дублировать «CELIKOM работает» отдельной строкой под песней. Version status не должен отображаться как бессмысленное «пока не проверен».

## 2. Сначала закрепить предыдущую версию и безопасно определить main

### 2.1 Backup предыдущей owner-accepted версии
- Предыдущий owner-accepted comprehensive APK была собрана run [#48571206740, attempt 2](https://github.com/manufact-test/nomusic/actions/runs/48571206740), source commit: `9e691b709e37772e0f91a13342847a021f918029`.
- До любой интеграции A1-362 создать immutable backup tag (и при необходимости backup branch) с понятным именем, например `celikom-a1-pre-362-owner-accepted-20261210`, строго на source commit `9e691b...`.
- Сохранить ссылку на прежний PRIVATE/DRAFT APK, его provenance, SHA-256 и signer. Не удалять старые owner-test releases.
- Не использовать `3be79da...` как backup code version: это отдельный owner-accepted audio baseline ancestor, не source commit предыдущей comprehensive APK.
- Не переписывать и не удалять предыдущий рабочий commit, APK или owner signer.

### 2.2 Promotion текущей A1-362 в основную базу разработки
- Владелец просит закрепить A1-362 как новую основную базу разработки после backup. Это не production release.
- При постановке задачи live working branch HEAD = `1081349...`; указанный ранее `db53db7...` — его ancestor, между ними 7 commits. Перед действиями заново проверить live refs.
- **Критично:** GitHub `main` на момент проверки = `b04dbdc43054f3e1f11213ecbae1039f2f6f895f`; compare `main` ↔ working branch показывает DIVERGED: branch ahead 6809, behind 3905, merge base `a9f3b60ed42d3b4a2b2a07fd9be6834dbc0ecdf5`. Поэтому нельзя делать blind merge, force-push, reset main или переносить всю историю без анализа.
- Сначала изучить реальную структуру истории/дерева main и рабочей ветки, понять, почему они разошлись, и предложить минимальный безопасный способ сделать A1-362 основной development baseline. Не терять чужие изменения и не включать случайно тысячи commits.
- Если безопасный promotion невозможен без destructive overwrite или неясно, что должно быть в main, остановиться и коротко объяснить владельцу конкретный риск/вариант. Не выполнять force update без отдельного подтверждения.
- После безопасного закрепления зафиксировать новый основной ref и backup ref в документации. Сохранить owner audio baseline неизменным.

## 3. Канонический UX-аудит: расширение — источник истины

Перед исправлениями открыть и внимательно разобрать:
- `extension/popup/popup.html` — структура, точные названия, порядок и видимость controls;
- `extension/popup/popup.css` — размеры, spacing, цвета, typography, responsive/scroll rules;
- реальный JS/controller расширения и связанные services/API — определить точные обработчики и условия каждого control; найти их actual path, не угадывать;
- при необходимости Windows companion использовать только как дополнительную сверку, не вместо канонического extension popup.

Составить короткую parity-таблицу для каждого элемента: **точный label → порядок → состояние/видимость → click action → backend/API → loading/success/error label**. Обязательно разобрать:
- CELIKOM connection state;
- Start/Stop и Return original;
- current song identity;
- version status и его реальные состояния;
- Suggest song / Upload version;
- account/login state;
- owner promo и постоянный entitlement;
- support / request type / submission states;
- тексты ошибок, pending/success и offline states.

Не придумывать и не нормализовать тексты «по смыслу»: взять exact strings, порядок и логику из extension. Не смешивать connection state, version status, entitlement и playback mode.

## 4. Реализация после аудита

1. Сверить общий `NativeCurrentSong` snapshot между MediaSession observer, panel C и notification: Track ID, title, artist, revision и stale callback protection. Исправить расхождение, найденное на скриншотах. Не брать Next/prefetch и не менять музыкальный путь.
2. Перенести точные подписи, кнопки, порядок, цвета и spacing из extension.
3. Сделать один динамический Start/Stop toggle; сохранить Return original.
4. Вернуть Suggest/Upload и точную state gating. Использовать только существующие API; не создавать новые endpoints/admin/backend. Реальные заявки/загрузки в production moderation queue не отправлять без отдельного разрешения владельца.
5. Исправить owner promo/permanent access presentation на основе существующего entitlement, без изменения доступа.
6. Разделить connection status / version status / playback status / account entitlement. Убрать неверные или преждевременные статусы.
7. Сделать panel content vertically scrollable в пределах видимого viewport, доступным до самого низа. Проверить поддержку keyboard, status/navigation bars и закрытия панели.
8. Упростить notification: одна строка «Название — Исполнитель» белым цветом, без дубля; connection state справа в header; корректные контекстные действия и version status.
9. Проверить auth persistence и источник connected account без вывода секретов и без изменения сессии.

## 5. Проверки и приёмка
- Статические/JVM/UI tests на точные labels, state mapping, button visibility, current-song revision and notification formatting.
- Проверить, что panel C и notification показывают один и тот же актуальный Track ID/title/artist при A→B и после Pause/Resume; stale/prefetch не допускается.
- Проверить один Start/Stop toggle, Return original, Suggest/Upload visibility по реальным статусам; реальные отправки не делать без owner approval.
- Проверить scroll до конца, включая «Вид обращения» и форму поддержки.
- Проверить сохранённую auth session: откуда она пришла и нет ли автоматического login/link без действия владельца.
- Не повторять полный альбом и не запускать широкую диагностику Яндекса. Аудио MAINLINE-1 FROZEN; достаточно не менять аудио и сделать короткую sanity-проверку только при необходимости.
- После изменений — полный применимый CI, один согласованный owner-test APK максимум после CI PASS и signer/provenance checks. Никаких серий APK.

## 6. Жёсткие ограничения
- Не менять MAINLINE-1 FileInfo/DTO/Cipher/AudioTrack/decoder и не создавать второй player/MediaSession.
- Не делать logout, clear-data, uninstall/reinstall, не менять account, VPN, сеть и DNS.
- Не писать raw email, token, password, account ID, URL/grant или другие secrets в logs.
- Не создавать новые admin/auth/entitlement/backend системы.
- Не отправлять реальные Suggest/Upload без разрешения владельца.
- Не публиковать приложение, не делать production deploy, не включать billing/checkout.
- Не force-push/reset/overwrite main и не менять signer/package identity.
- Не собирать несколько APK ради частичных проверок.

**Цель владельца:** сохранить уже работающую музыку, сделать Android UI таким же понятным и точным, как проверенное расширение, синхронизировать текущую песню во всех поверхностях, сохранить предыдущую рабочую версию и закрепить A1-362 как основную development baseline безопасным способом.