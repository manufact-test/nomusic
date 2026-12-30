## A1-599 — 29.12.2026: PRIVATE 100.61 / 24025689 BUILD COMPLETE — HONOR 50 RUNTIME PENDING

**Состояние:** исправление повторного открытия «Предложить песню» из Android-шторки включено в `main` через PR [#178](https://github.com/manufact-test/nomusic/pull/178), squash commit `55a8b447328199cf4e11e759a424b3dbe6c24709`. Delivery-only certificate rotation commit `eccb334555f9e450312f07ab456a7d3f7c811c1a`. Одна приватная подписанная APK CELIKOM **100.61 / 24025689** построена успешно: [Actions #52488119517](https://github.com/manufact-test/nomusic/actions/runs/52488119517) `SUCCESS`, artifact `18130557620` — **только зашифрованный CMS**, без публичной APK. Готовая APK `CELIKOM-A1-599-10061-24025689-UPDATE_EXISTING.apk` передана владельцу прямой ссылкой в чате, не опубликована в GitHub Releases/Stable/OTA/Floki/Store.

**Точная причина:** `lastVerifiedContributionDisplay` была памятью отдельного объекта `NativeCelikomWebPanel`. Notification reopen создавал новый WebView/WebPanel без прежнего подтверждённого `PENDING`, а временно отсутствующий source-join иногда блокировал свежий GET (`SOURCE_READY_SESSION_NOT_JOINED`), поэтому в новое окно уходил `UNKNOWN` вместо read-only pending-карточки. Решение — общий только для UI verified display cache, ограниченный точным song object/revision/ownerEpoch/account. Восстановленный статус `verifiedSerial=0`: **не является подтверждением для POST**. Поздние callback закрытой панели игнорируются. `requestStatus=PENDING/audioStatus=NONE` не смешиваются. `UNKNOWN` никогда не разрешает повторную отправку. Исправлен `у\\u00a0администраторов` и соседняя типографика без изменения оформления.

**Проверки:** красный regression на старом коде воспроизвёл дефект до правки; затем 20 циклов reopen плюс PENDING/REVIEWED/NONE/APPROVED, account/owner/revision/A→B→A/stale/offline и защита POST прошли. Android source-only [#52486142196](https://github.com/manufact-test/nomusic/actions/runs/52486142196) `SUCCESS`; общий CI [#52486142047](https://github.com/manufact-test/nomusic/actions/runs/52486142047) `SUCCESS`; Windows integration [#52486142105](https://github.com/manufact-test/nomusic/actions/runs/52486142105) `SUCCESS`. Owner APK workflow полностью `SUCCESS`, GOLDEN/ID-A/ID-B/DEX/signature/provenance gates пройдены, тесты не отключались. Физический HONOR 50 **НЕ проверен**, успешный runtime не заявлять.

**APK факты:** package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING` поверх 100.60 / 24025688, without uninstall/data wipe; `first_install_authorized=false`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; APK size **72 667 174 bytes**, SHA-256 `2ec9010082ff20703857ad3dbed78fd2122a4ee66c567fb54e8630c0c1134218`. Эти значения совпадают с `BUILD-PROVENANCE.json` и `PRIVATE-DELIVERY-MANIFEST.txt`; ZIP CRC и повторное CMS-decrypt/byte-compare APK локально прошли. Не путать `versionName` оригинального Yandex-пакета `2025.10.4 #120.1gpr` из manifest с внутренней версией CELIKOM 100.61.

**Дальше:** владелец установит APK поверх 100.60 и проверит «Мало мало — Цинк Уродов» ID-B `53151391`: минимум 20 последовательных notification reopen, чередование с логотипом, карточку `PENDING`, отсутствие новых POST и скачков. Затем отдельный первый реальный тест A1-598 нового `none/pending/rejected → approved` во время воспроизведения (пример старых контрольных `53151327` / `53151325`); аудио **ни PASS, ни FAIL**, A1-599 аудиоядро не менял. При проблеме — новый диагностический TXT, не лезть в ID-A/ID-B/audio без отдельного поручения. Rollback только через ещё больший подписанный versionCode; обычный downgrade без удаления данных не гарантирован.

---


# CELIKOM — A1-599 / 29.12.2026 — ПОЛНОЕ ТЗ: исправить повторное открытие «Предложить песню» из Android-шторки и выдать приватную APK

**Приоритет P0 пользовательского интерфейса.** Владелец прямо поручил следующему чату самостоятельно исследовать, исправить, протестировать, собрать и передать **ОДНУ приватную подписанную APK** без дополнительного согласования по шагам. **Это не разрешение на Stable/OTA/Floki/Store или публикацию.**

## 0. Исходная точка / передача

- Репозиторий: публичный `manufact-test/nomusic`, `main` (GitHub API reports `visibility=public`). Исходники релиза 100.60 из PR [#177](https://github.com/manufact-test/nomusic/pull/177) squash-merged в commit `4434ff592e588b0eb3c09453f5497c1ac099bdec`. После релиза были docs-only коммиты: их **не откатывать и не переписывать**.
- Текущая установленная на HONOR 50 версия **100.60 / versionCode `24025688`**. Приватный owner Actions [#52468618339](https://github.com/manufact-test/nomusic/actions/runs/52468618339) SUCCESS; APK SHA-256 `957ba7a7066e5858598de09a21f6e164de8ce204c54c07308830874bf1fc91b2`, owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`.
- Следующая приватная версия при свободном номере: **100.61 / versionCode `24025689`**, режим **`UPDATE_EXISTING`**, тот же постоянный owner signer. При коллизии выбрать **следующий свободный строго больший** versionCode, обновив все пины тестов и provenance. APK должна ставиться поверх 100.60 без деинсталляции/сброса данных.
- Авторитетный отчёт по диагностике / коридору исправления: [A1-599 forensic](CELIKOM-A1-599-10060-HONOR50-NOTIFICATION-SUGGEST-FORENSICS-20261229.md). Пользовательские входные материалы: `CELIKOM-A1-Diagnostics-1798530186685.txt` и скриншоты `Screenshot_20261229_104245.webp`, `Screenshot_20261229_104257.webp` (в исходной беседе). Сырые диагностические логи/персональные данные/снимки **не коммитить** в GitHub; сохранять только обезличенные доказательства.
- Обязательное чтение: `docs/android/NEXT-CHAT.md`, `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`, документ A1-598 об audio source refresh, действующий `.github/workflows/android-a1-497-owner-private.yml` и тесты owner-version/signer/OTA.
- P0 **аудио A1-598** после approval уже реализован в коде 100.60, но **НЕ ПРОВЕРЕН на реальном HONOR 50**. Владелец остановился на новой ошибке UI до audio-теста. Не объявлять playback PASS и не ковырять аудиоядро на основании отсутствующего теста.

## 1. Основная проблема — повторная шторка «Предложить песню»

**Тестовая песня:** «Мало мало — Цинк Уродов»; в диагностике exact original ID-B **`53151391`**, заявка в серверном состоянии `requestStatus=pending`, `audioStatus=none` (это допустимая комбинация). Оригинальный Yandex track ID из текущего Source не заменять догадками.

**Воспроизведение:**
1. Открыть в Яндекс Музыке уже предложенную песню. Нажать на логотип CELIKOM -> «Предложить песню» — карточка «Предложение уже на проверке». Повторять: обычный путь корректен.
2. Нажать **«Предложить» в Android-шторке**. Первый вход часто показывает корректную зелёную карточку «Предложение уже на проверке».
3. **Закрыть всю панель CELIKOM**, снова нажать «Предложить» из шторки **для той же песни, той же учётной записи, без смены статуса на сервере**. В 100.60 карточка иногда исчезает и появляется **неактивная** «Отправить предложение» (два скриншота).
4. Повторить минимум 10–20 циклов закрыть/открыть, включая паузу/воспроизведение, быстрые переходы и нормальный (через логотип) вход между notification-входами. Проверить, что после одного нажатия «Предложить» не создаются новые POST и приложение не зависает.

**Подтверждённая трасса:** `IDB_PRESENCE_RESPONSE=PENDING; IDENTITY_CHECK=ACCEPTED; STORE=APPLIED;PENDING`, затем на новом окне `IDB_PRESENCE_WEBVIEW_PAYLOAD=UNKNOWN;NO_VERIFIED_IDB_STATUS`, `SUGGEST_PRESENCE_FORM=OPENED`, `IDB_PRESENCE_GET=SKIPPED;SOURCE_READY_SESSION_NOT_JOINED`. На других открытиях GET снова возвращает PENDING. `WINDOW_STATUS_PAYLOAD=NONE` — это статус **аудиоверсии**, не статус заявки, его нельзя подменять на PENDING. См. forensic со строками.

**Задача:** найти **точную** потерю presentation-only verified pending в цепочке `NativeCelikomNotification / PendingIntent -> Activity onNewIntent -> NativeCelikomWebPanel.open/onPageFinished -> notification-action -> current-song/suggest-presence -> renderCurrentSong`. Проверить порядок событий и время жизни `lastVerifiedContributionDisplay`, `suggestionReceiptStatus`, `contributionPayload`, exact Source/ID-B session join и `pendingNotificationSuggest`. Не принимать предварительную гипотезу за root cause без проверяемого регрессионного теста.

**Ожидаемое поведение (две разные обязанности):**
- **Представление:** при уже верифицированном `requestStatus=pending/reviewed` для ТОЙ ЖЕ оригинальной песни/ID-B, ownerEpoch/account/revision показывать правильную **read-only зелёную карточку** при каждом повторном входе как с логотипа, так и из шторки. Уже подтверждённая `pending` заявка не «исчезает» просто из-за уничтожения одного экземпляра WebPanel или краткого отсутствия очередного Source read.
- **Безопасность:** никакого права на новую отправку без актуального exact ID-B/account/source и свежего сервера `requestStatus=none AND audioStatus=none`. Если доказательство pending устарело или identity сменилась, показывать нейтральное **«Проверяем статус предложения…»** (или уже существующий эквивалент) и безопасный недоступный action до GET. **Не показывать ложную карточку по названию трека и не делать enabled на UNKNOWN.** После успешного GET pending — карточка, даже если audio versionStatus=none. Отдельно проверять `reviewed`, `approved`, `audio pending`, `none`.
- Не связывать `requestStatus` с `audioStatus`: уже предложенная песня без загруженного аудио может и дальше разрешать **«Загрузить версию»**, если соответствующий audioStatus/права подтверждены. Не ломать верхнюю форму Upload.
- Не допускать перехода «зелёная карточка -> кнопка», мигания/смены тени/самопроизвольного переключения во время гидратации при стабильной верифицированной личности. Ни новых POST, ни стирания server receipt, ни сброса сервера/кэша ради вида.
- Проверить, что старые protection коды `resolveVerifiedContributionForSuggest`, `refreshContributionStatusForRead`, native `suggest-presence`, `primeSuggestionRead`, `checkSuggestionRequest` работают как задумано. Для состояния verified pending допускается восстановление только read-only UI по действительно проверенной identity; не разрешать отправку через прежний/незавершённый запрос.

## 2. Мелкая, но обязательная правка типографики

На зелёной карточке фраза **«Эта песня уже находится у администраторов на рассмотрении.»** на HONOR 50 разрывается после односимвольного предлога **«у»**. В коде `NativeCelikomWebPanel.java` сейчас неразрывный `на\u00a0рассмотрении`, но **`у администраторов` с обычным пробелом**. Исправить узко:

- В тексте `track_pending` поставить `у\u00a0администраторов` и сохранить `на\u00a0рассмотрении`, либо переписать согласованно на краткую естественную фразу **«Администраторы уже рассматривают эту песню.»** без висячих предлогов. Приоритет — минимальная типографская правка без смены смысла и без перелопачивания вёрстки.
- Проверить **все непосредственно связанные пользовательские строки** карточек `pending/reviewed/submitted` и уведомлений внутри этого блока: короткие `в/к/с/у/о/и/а` не остаются сиротами; соблюдены корректные пробелы, тире, переносы, адаптивность.
- Проверить длинные и короткие русские названия и узкие экраны (~320/360/393/430 CSS px). Не применять глобально `white-space:nowrap` ко всей карточке; перенос длинных предложений должен работать. CSS/цвета/отступы/шрифты/общую структуру не менять, кроме **доказанно необходимого**.

## 3. Не трогать — жёсткий запрет на расширение scope

Это **UI-only / notification handoff / read-only presentation**. НЕЛЬЗЯ:

1. **ID-A, ID-B и identity proof:** не переписывать `NativeCurrentSong.java`, `NativeWindowSongPresence.java`, `NativeIdBCurrentSongIdentity.java`, `NativeTrackContributionPresence.java`, `NativeCelikomBackgroundPresence.java`, signed exact-current-source/issuer checks, account ownerEpoch, publisher matching, revision, request correlation и baseline golden. Их разрешено **читать и тестировать, но запрещено изменять в A1-599**. Не ослаблять защиту и не вычислять ID из названия, MediaSession-кандидата или соседней песни. Если диагностика неожиданно укажет на один из защищённых классов, **не править его в этой задаче**: задокументировать отдельно и найти read-only UI решение внутри разрешённого WebPanel/notification scope. Никаких исключений по ID-A.
2. **Аудиоядро и P0 A1-598:** запрещено менять FileInfo/DownloadInfo DTO patching, Cipher, source select/Exo DataSource/MediaPeriod/renderer, signed grant, `NativeApprovedSongSourceRefreshGate`, `NativePublisherTransport.prepareRestore`, Stop/Start/Pause/Next, seek, audio cache, player, `ExitCallsiteWitness` audio paths, mode0/1/2, existing protected golden. Никаких новых таймаутов/обходов/«подменить URL ещё раз» ради UI.
3. **Server/API/админка/сайт:** не менять endpoints статуса/отправки/загрузки, договорённые `requestStatus` и `audioStatus`, upload ограничения/дубликаты, auth, оплату/промокоды/аккаунты, расширение Chrome, Windows, сайт/Floki.
4. **Визуальная область:** не перерисовывать мобильную панель, не менять кнопки Старт/Стоп, другие тексты, шторку и иконки без необходимости. Не маскировать ошибку UI disabled-кнопкой вместо сохранения pending или дополнительным POST.
5. **Публикации:** НИКАКИХ Stable, OTA, Floki, Store, публичных GitHub releases, новых first-install вариантов; не менять публичную доступную версию, не делать force-push/переписывать main и не удалять рабочие файлы. Никакого uninstall/clear storage у пользователя.
6. **Зависимые тесты:** не отключать CI/golden или signer/owner prebuild guards и не снижать проверки для «зелёного» результата. Если меняется `versionCode`, синхронно обновить **строгие** проверки новых версий, не обходить их.

**Предпочтительный изменяемый scope:** `NativeCelikomWebPanel.java` и соответствующий JS-тест `webpanel-current-song.test.mjs`; `NativeCelikomNotification.java` / Android activity intent path — **только если трасса докажет**, что неправильный момент передачи action находится именно там. Допускаются новые узкие pure-Java/unit tests и read-only диагностические логи. Не менять audio исходники.

## 4. Обязательные автоматические тесты (красный -> фикс -> зелёный)

До правки создать минимальный воспроизводимый **failing** тест именно состояния двух разных способов входа и полного уничтожения/создания WebPanel:

- Signed current Source exact ID-B, revision/account/owner fixed: `requestStatus=pending`, `audioStatus=none`; первый notification-open показывает карточку; **destroy/dispose/open NEW panel from notification** -> карточка remains after hydration (без POST). 10–20 циклов и after logo-open. Отдельно fresh render/snapshot updates, `current-song` vs `notification-action` arrival order (обоими порядками), GET до/после открытия, `SOURCE_READY_SESSION_NOT_JOINED` transient.
- `pending` и `reviewed` возвращаются с read-only карточкой; `requestStatus=none/audioStatus=none` — кнопка активна **только после точного fresh GET**, при неизвестном статусе disabled/«проверяем», а `audioStatus=pending` не позволяет upload/suggest вопреки серверу.
- Логически допустимое `requestStatus=pending/audioStatus=none`: Suggest card read-only и Upload отдельно доступен после своего verified GET, **без смешивания** статусов.
- Граница identity: A→B→A, песня с тем же title и иным ID, смена account / logout / ownerEpoch / revision / selected Source / publisher ID-B / stale callback, first cached approved, missing IDB, offline/timeout. Старую карточку чужой песне не показывать, POST не разрешать. Восстановление только в соответствующем подтверждённом scoped состоянии, в остальных — fail-closed.
- No duplicate `suggest` POST across 20 notification opens, no accidental Upload POST, no background unauthorized refresh loop, no 10–45s wait for normal verified pending. Сохранение формы после закрытия и повторного входа через логотип.
- Вёрстка: unit DOM snapshot/layout/line-break test, `у\u00a0администраторов`, `на\u00a0рассмотрении`, длинные названия, узкий экран, никакого hanging предлога и налезания. Существующие цвета/стили/строки не должны меняться произвольно.
- Обязательные старые **A1-563 ID-B**, A1-562 same-source, A1-495 protected golden audio, owner signer/OTA/public guards, WebPanel current-song, P1/P2 и общий CI. Source/JVM/WebPanel/Windows CI должны PASS. Проверка только исходников **не является** физическим HONOR50 PASS.

## 5. Выпуск одной приватной APK после тестов — разрешён прямо сейчас

1. Разрабатывать на отдельной ветке/PR с узким diff; проверить реальный root cause и регрессионные тесты. Не просить владельца снова формулировать сценарий: входные данные выше.
2. При всех зелёных тестах подготовить `main` только после проверки scope/документов. Запустить существующий штатный owner private workflow `.github/workflows/android-a1-497-owner-private.yml` **строго** с `UPDATE_EXISTING`, `CELIKOM_A1_ALLOW_FRESH_INSTALL=0`, корректным `versionCode>24025688` (предпочтительно 24025689), тем же owner signer. Никакой публикации.
3. Взять результат GitHub Actions, извлечь **один APK** и дать владельцу **прямую ссылку на APK**, а не только на GitHub Actions/ZIP. Сверить build SHA, package, versionCode/versionName, payload, signer SHA-256 против 100.60, APK signing verification, **SHA-256 файла vs SHA256SUMS + BUILD-PROVENANCE**. Не считать APK готовым, если нет файла/подписи/успешного workflow.
4. Выдать короткий отчёт: конкретная причина, что изменено, какие тесты реально PASS, приватный APK URL/ссылка, размер, SHA-256, signer, GitHub Actions ID, что **физический HONOR50 runtime ещё ждёт проверки**. Обновить `NEXT-CHAT.md`, версионный ledger, A1-599 forensic и текущее ТЗ до нового фактического статуса.
5. **Rollback**: при необходимости только подписанный recovery с **ещё большим versionCode**, не удалять приложение/данные (обычная переустановка старой 100.60 поверх 100.61 может блокироваться Android).

## 6. Порядок живой приёмки на HONOR 50 после APK

**Сначала** основная проблема: у `Мало мало — Цинк Уродов` уже `PENDING` предложение и нет аудио. 20 повторных открытий Suggest из шторки, логотипа и чередование, без пропажи зелёной карточки и без повторного POST. Проверить отдельную «Загрузить версию», нормальное оформление строк и отсутствие лишней задержки.

**Только затем** отложенная аудиопроверка **A1-598 P0**: во время воспроизведения ещё не одобренной песни публикация новой CELIKOM-версии (`none/pending/rejected → approved`) на том же selected original Source. Слушать реальную подмену без переключения трека, проверить позицию, Stop/Start, pause, A→B→A, VPN, не ломать другие песни. Контрольные старые проблемные ID `53151327` («БУГИ-ВУГИ»), `53151325` («БОНИ И КЛАЙД») — **регрессионная проверка**, но не выдавать уже имеющийся approved за новый transition. Если не работает, собрать свежий TXT с `A1_598_APPROVED_SOURCE_REFRESH`, `A1_476_FIRST_POSITIVE_READ` и selected Source/ID-B; вернуться к P0 отдельным строго доказанным исправлением. Не менять P0 в текущем UI-патче.

**Критерий сдачи A1-599:** повторное открытие Suggest из notification больше не теряет verified `PENDING` карточку, UI не мигает/не показывает disabled submit, не выполняет незаконный POST, typographic NBSP исправлен, all golden/safety gates PASS, приватная 100.61 UPDATE_EXISTING подписана и напрямую передана владельцу. Полный runtime PASS — только после его установки/отзыва.
