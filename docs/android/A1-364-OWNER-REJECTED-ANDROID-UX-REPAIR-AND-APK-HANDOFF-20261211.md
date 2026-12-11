# A1-364 — отклонённая A1-363, ремонт Android UX, подготовка одной новой APK

**Дата:** 11.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Последний SOURCE checkpoint:** `4c242c5c5a5232fb53fbd0dc3a34e5ac8841b406`. Перед работой проверить live HEAD: после SOURCE были docs-only коммиты.  
**Замороженная owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.  
**Backup предыдущей принятой comprehensive версии:** `backup/celikom-a1-pre-362-owner-accepted-20261210-9e691b` → `9e691b709e37772e0f91a13342847a021f918029`.  
**Android dev branch:** `development/celikom-android-a1-mainline-1-20261211`, по последней проверке `d294a17addb29bcf446dac88e1aa66004afcb719`, *отстаёт от незаконченных A1-364 исправлений намеренно*. Не сливать туда не принятую версию без испытаний. Global `main` имеет отдельную историю и может меняться независимо; не merge/force/reset его.

## Решение владельца и наблюдения на HONOR 50

Владелец **отклонил** ранее выданную A1-363 owner APK: [CI #48668332616](https://github.com/manufact-test/nomusic/actions/runs/48668332616), PRIVATE/DRAFT; тот артефакт **не передавать повторно** как исправленный. Шесть скриншотов из реального Android показывают:
- «Старт»↔«Стоп» и статус «Работает» визуально меняются, но нажатия «Стоп»/«Вернуть оригинал» не переключают уже начатую CELIKOM песню на оригинал и не останавливают аудио.
- «Предложить песню», «Загрузить версию» не отображались; вместо понятного presence-state показано «Не удалось проверить версию песни CELIKOM». При этом сама музыка играет: **проигрывание не равно успешной проверке version-status API**.
- У уведомления CELIKOM неправильное поведение: остаётся после закрытия Yandex, нельзя смахнуть. Отсутствуют ожидаемые действия с песней. Стандартная компоновка HONOR не равна желаемой фирменной шторке.
- Модальное окно панели имеет квадратные углы, форма и кнопки не сопоставимы с расширением. `<select>` «Вид обращения» вызывает огромный системный Android picker; кнопка промокода «Активировать» и шрифты великоваты. Owner promo «Промокод · доступ навсегда» уже показывался корректно.
- Аккаунт обозначен «подключён»; ранее проверен только код хранения зашифрованной сессии (Android Keystore, UPDATE_EXISTING сохраняет данные). **Дата/способ реального входа пользователя не доказаны**, самовольный автологин в исходниках не найден. Не logout/clear-data/uninstall.
- На последних снимках трек «Как в 2010 — Татем, Ямыч Восточный Округ» совпадает в Yandex media card, панели и CELIKOM notification. Не объявлять весь A→B sync доказанным без реального переключения, но и не утверждать, что в этом кейсе они расходились.
- В версии до исправления `customerSupportSong(...)` собирал `diagnostics:{ }`: сервер получал описание/ID/метаданные, но не полноценные техполя.

## Что уже сделано в SOURCE после отклонения APK

Серия узких code commits от `84f455cc2ca14dd0c4f502913eeb903db8808962` до `4c242c5c5a5232fb53fbd0dc3a34e5ac8841b406` и сопутствующие docs checkpoints. Не считать владельцем проверенным:
1. `NativeCelikomWebPanel`: нативное скругление и clip WebView, мобильные размеры элементов, компактный HTML-выбор вида обращения и категории с сохранением значений из расширения, уменьшение формы промокода, видимый повтор read-only version-status, видимые, но **disabled** Suggest/Upload во время unknown/checking, live connection для динамической подписи «Старт/Стоп». Embedded canonical `extension/popup/popup.html/css` не переопределять как готовый полноценный parity-контракт: Chrome popup controller отличается от Android bridge.
2. `NativeCurrentSong` + `ExitCallsiteWitness`: фейл-клоуз категории ошибок version-status (404/429/5xx/network, invalid response), повторная проверка не выдаёт unknown за `none`; тесты устаревших revisions и отрицательных статусов. Реальная причина production ответа остаётся неизвестна.
3. `NativeOwnerControlPlane` + панель: song-support отправляет точно закреплённые поля трека и разрешённые PHP whitelist diagnostics: `enabled`, `phase`, `controllerPresent`, `durationMs`. `server/src/Support/SongReport.php` игнорирует любые произвольные поля. Полной Chrome diagnostics parity ещё нет, отправку настоящей заявки без отдельного согласия не тестировать.
4. `NativeCelikomNotification`: `setOngoing(false)`, скрытие при отсутствии трека/при остановленном CELIKOM, безопасная кнопка «Проверить версию» при unknown/checking. Read-only observer `MediaSession.setPlaybackState` очищает состояние при STOPPED/NONE/ERROR. Не доказано, что HONOR корректно закрывает шторку при любом выходе из приложения; не изменяли медиапоток или штатный player.
5. Все repair-коммиты использовали маркер `[static-only]` — новая владельческая APK НЕ выдавалась. Freeze audio/signing/package сохранён.

## Нерешённое: приоритет, не маскировать косметикой

**P0 — реальное управление.** В `ExitCallsiteWitness.openBrandedCelikomPanel(...)` Commands `stop()` ставит `ownerManualStopped=true`, вызывает `NativeOwnerControlPlane.stop()`. `restore()` буквально вызывает `stop()`. Это убирает будущие CELIKOM grants, но **не переинициализирует** уже буферизованный в штатном Yandex player audio. В отличие от desktop extension `COMMANDS.restoreOriginal`, нативный «Вернуть оригинал» не возвращает текущую песню. Надо исследовать **реальный publisher MediaSession/control dispatch** (как минимум различие stop = отключить замену на следующие загрузки, restore = гарантированно выбрать original); выбрать безопасный контракт и проверить device. Запрещены слепые `seek/skip/playFromMediaId` и вмешательство в замороженные FileInfo/Cipher/AudioTrack/decoder. Не обещать мгновенный Return original до proof. При невозможности корректного восстановления не делать ложные подписи «Оригинал восстановлен».

**P0 — server version-status.** В репозитории есть валидный GET `/api/v1/tracks/version-status?service=yandex&track_id=<numeric>` в `server/src/Application.php`, `TrackUploadStatusService::state()` отвечает `none/pending/approved`. Но что реально развёрнуто и какой код приходит на HONOR 50 — не установлено. Проверить read-only production path/auth/http code безопасно; при необходимости узкая не-секретная диагностика. **Нельзя показывать/активировать реальные Suggest/Upload до authenticated exact Track ID + verified `none` (Upload ещё duration).** Проверить, что шторка и панель открывают соответствующие формы, не отправляя файлы/заявки при тестировании.

**P1 — notification lifecycle/parity:** состояние «Стоп», закрытие приложения/MediaSession, пауза, следующее воспроизведение, отключение сети, swipability, кнопки и текст/цвет на HONOR 50. ОС контролирует вёрстку обычного системного уведомления; не обещать pixel-perfect без custom RemoteViews и совместимости.

**P1 — UI/support/promo:** одна крупная кнопка Start/Stop только согласно фактическому статусу; отдельная корректно работающая Restore; порядок и подписи как в `extension/popup/popup.html`, `popup.css`, `extension/src/popup/popup.ts`; `version-status.ts`, `access-status.ts`; скругления, прокрутка до отправки обращения при открытой клавиатуре; компактный список категорий; поле промокода и кнопка «Активировать»; состояние auth. Проверить с реальным устройством. UI по скриншотам до repair был неприемлем.

**P1 — support report:** проверить локальными unit/mock тестами серверную валидацию и точные diagnostic поля, особенно что `version=1.0.0` соответствует серверному regex. Настоящую заявку, audio upload, track proposal не отправлять без отдельного действия пользователя.

## CI / APK release gate

На SOURCE `4c242c5c5a5232fb53fbd0dc3a34e5ac8841b406` при последней проверке:
- isolated account/UI #48736605534 — **SUCCESS**;
- full read-only #170 compile #48736605478 — **SUCCESS**;
- owner-test workflow #48736605499 — **SUCCESS**, но этот `[static-only]` прогон **НЕ выпускал APK** и не доказывает handset/runtime acceptance;
- x64 #48736605598 — queued;
- clone-alone ARM13 #48736605399 — in_progress. Следующему чату обязательно перепроверить фактический финальный status; `NO_GO` эмулятора не выдавать за `PASS`. Исторически Android 13 клону мог не удаваться `RESUMED` при работающей на HONOR 50 музыке.

**Прямая новая задача от владельца:** следующий чат должен закрыть неисправности **и дать одну НОВУЮ private/draft owner-test APK**, когда код/CI/подпись/provenance проверены. Отдельно о разрешении на тестовую APK переспрашивать не нужно, но это не разрешение на публичный релиз, Chrome Store review, backend deploy, real support/suggest/upload отправку, смену аккаунта/подписи или модификацию аудиоядра без доказательств.

Нельзя переиспользовать файл/ссылку из `#48668332616` как новую версию. После исправлений новый code checkpoint, только один build/export через существующий workflow с owner approved gates и историческим owner signer, `UPDATE_EXISTING`, только PRIVATE DRAFT. Verify provenance `source_commit`, `workflow_run_id`, signer, package, SHA256; не выдавать артефакт при fail без объяснения.

## Чек-лист передачи следующему чату

- Сначала прочитать главный регламент `CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md`, `NEXT-CHAT.md`, этот файл, `A1-363...`, `A1-362...`, `A1-360...`.
- Получить текущий HEAD рабочей ветки и исходные exact Android/extension файлы, не гадать по историческим хенд-оффам.
- Проверить нерешённые P0 и CI, исправить узко с unit/contract checks; не ковырять звуковой baseline и не повторять альбом.
- Отдать **одну** проверенную PRIVATE DRAFT APK для HONOR 50 поверх существующей установки и короткий план ручного приёмочного теста (Start, Stop, Restore, track A→B, version status, Suggest/Upload gated, support, logout untouched, shade shutdown).
- По окончании обновить `NEXT-CHAT.md`, этот документ и общий регламент с доказательствами, не писать `готово` до device acceptance.
