> **OWNER CORRECTION 30.12.2026 — current UI task supersedes A1-602 wording:** do not show «Версия песни CELIKOM одобрена · ожидаем подключения». Preserve the established green Suggest/status cards and the separate request/audio states. Only after the exact CELIKOM replacement is actually playing should the existing actions become disabled and the established active-version label appear. See [A1-603 corrected handoff](CELIKOM-A1-603-OWNER-CORRECTED-UI-PLAYBACK-HANDOFF-20261230.md). This notice does not authorize audio-core changes.

> **НОВОЕ A1-599, 29.12.2026 — ВАЖНО:** на физическом HONOR 50 установлена **100.60 / 24025688**; пользователь подтвердил дефект **повторного открытия «Предложить песню» из Android-шторки** (серверный `PENDING` исчезает из presentation, становится disabled `Отправить предложение`). Исправление P0 A1-598 по newly-approved song **ещё не тестировалось**, не объявлять ни PASS, ни FAIL. Действующее новое задание — [A1-599 полное ТЗ](CELIKOM-A1-599-10061-NOTIFICATION-SUGGEST-REOPEN-TZ-20261229.md), [forensic](CELIKOM-A1-599-10060-HONOR50-NOTIFICATION-SUGGEST-FORENSICS-20261229.md), [первое сообщение следующему чату](CELIKOM-A1-599-START-NEXT-CHAT-20261229.md), [NEXT-CHAT](NEXT-CHAT.md). **Дальнейшие старые слова «не собирать APK», «100.60 не создана», «ветка Draft» в данном историческом документе относятся к состоянию ДО 100.60 и не являются действующей инструкцией.** Для A1-599 разрешён один приватный UPDATE_EXISTING owner signed APK после строго узкого UI fix и PASS тестов; ID-A, ID-B, audio/golden/Start/Stop НЕ трогать. Никаких Stable/OTA/Floki/Store.

---

# CELIKOM — A1-598: полное ТЗ для следующего чата (29.12.2026)

## 0. Решение владельца — ОБЯЗАТЕЛЬНО

Продолжить разработку самостоятельно: расследовать, минимально исправить подтверждённую Android-проблему, проверить регрессии, собрать и передать ОДНУ НОВУЮ ПРИВАТНУЮ подписанную APK для установки поверх CELIKOM 100.59, обновить документы. Это разрешение на приватную APK, НЕ на публичную публикацию. Не задавать повторно уже отвеченные вопросы. Не представлять зелёный CI как проверку на физическом HONOR 50.

Приоритет: P0 реальная подмена аудио сразу на первом новом старте песни после одобрения; P1 вход в «Предложить песню» из Android-шторки и задержка появления действий в ней; P2 редкое моргание кнопки, ТОЛЬКО если можно воспроизвести без побочного вмешательства. Всё иное — вне задачи.

Репозиторий: manufact-test/nomusic, ветка main. Исходная проверенная владельцем установленная APK — CELIKOM 100.59, versionCode 24025687, private UPDATE_EXISTING, package pro.celikom.yandex.nativeclonelab. Последний на момент составления ТЗ исходный HEAD до docs-only handoff: 3a902cd81fc006f81521786637d7b67757e83bd7. В начале работы проверить новый HEAD и versionCode; потенциальная следующая приватная версия 100.60 / 24025688 ТОЛЬКО если номер по-прежнему свободен и больше установленного. Не делать downgrade или установку с удалением данных.

## 1. Что подтверждено и больше НЕ является гипотезой

1. На HONOR 50 в 100.57 нижний Suggest GET→POST работал: реальные заявки с корректными ID-B, правильными ссылками и без дублирующих POST. 100.58 верхний Upload получил такую же схему verified current Source ID-B; реальный Android Upload принят админкой. 100.59 исправила внешний вид: надпись у кнопки Upload, дубли статусов/отступы в карточке, две «C» в уведомлении. Владелец не сообщает о регрессиях этих исправлений — не переделывать.
2. «БОНИ И КЛАЙД» — Цинк Уродов: Yandex service track ID 53151325, replacement 2338, активна, approved, audio/mpeg MP3 целый. «БУГИ-ВУГИ» — Цинк Уродов: ID 53151327, replacement 2344, approved, активна, MP3 целый. Контроль «Метамир» — Johnyboy: ID 42601865, replacement 34, approved и активна.
3. Реальный READ-ONLY аудит FlokiNET показал для всех трёх: файл присутствует; filesize и SHA совпадают; PdoCatalogRepository.findActive находит; ResolveService.resolve('yandex', id, ..., supports_mp3/m4a) -> found=true; signed audio grant валидный; внутренний AudioController HEAD -> HTTP 200. «БУГИ-ВУГИ» сразу после одобрения появилась в Chrome-расширении. Проблема НЕ в «передаче файла пять минут» и НЕ в неверном ID при загрузке. Существующую админку, API, каталог, Floki и другие клиенты не править.
4. На Android обе песни показывали «Версия песни CELIKOM доступна для подмены», но фактически сначала играл оригинал. После 15–20 переходов по песням/альбомам, повторных запусков и около шести минут «БУГИ-ВУГИ» наконец ЗАЗВУЧАЛА подменой (со слов владельца). Это недопустимая случайная задержка.
5. Сразу после одобрения Android-лог фиксировал за правильным ID 53151327: MAINLINE_PLAYBACK_TRACE RESOLVE APPROVED, SIGNED_GRANT VALIDATED, AUDIO_RANGE VALIDATED, FILEINFO_GRANT READY, DTO_PATCH APPLIED. Затем на первом открытии Exo: AUDIO_EXO_FIRST_OPEN_CURRENT_SOURCE_GATE CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED и AUDIO_EXO_FIRST_OPEN_ARM_GATE CURRENT_SOURCE_NOT_ATTESTED; замена не подключалась. В ранних чтениях видны A1_561_FIRST_POSITIVE_READ_OWNER_JOIN DIFFERENT_DATASOURCE / SAME_LIVE_SOURCE_READ_ID_PENDING, а также FILEINFO_BIND STRICT_JOIN_UNAVAILABLE/STRICT_JOIN_STALE.
6. В свежей диагностике, снятой после того, как владелец УСЛЫШАЛ подмену, для той же 53151327 на setter_epoch=3 появились A1_561_FIRST_POSITIVE_READ_OWNER_JOIN SAME_LIVE_SOURCE_READ_AND_ORIGINAL_ID и A1_548_IDB_CANDIDATE_CONTEXT track_bound_status=EXACT_TRACK_BOUND_MATCH, idb_id=53151327. До этого подтверждения отсутствовали. Это сильная корреляция, НЕ полная трасса реально проигранных альтернативных байтов. Нельзя объявить причину или Android runtime PASS только по этим событиям.
7. Основной лог ограничен BOUNDED_PREFIX_AND_TAIL, и наблюдения соседних песен/событий имеют разные корреляции. ID 86086142, 147651944 и прочие из соседних треков НЕЛЬЗЯ объявлять «двойными ID» песни 53151327. Отдельно различать UI status, signed grant, DTO patch, реально выбранный DataSource и действительно воспроизводимые bytes.

### Источники и живые проверки

- Android после появления аудио: пользовательский файл CELIKOM-A1-Diagnostics-1798491966717.txt (не коммитить; нет гарантии, что он автоматически доступен в новом чате). Основные строки исходного txt: примерно 330–365, 475–500 — неудачное подключение; 792, 802, 851–854 — более поздняя правильная связь; аудио-аудит примерно 1656. Строки архива с archive_copy не считать новым независимым событием.
- До появления звука: пользовательская диагностика и скриншоты из предыдущего чата, включая 100.59 и более раннюю 100.58. Использовать для сравнения одного ID.
- FlokiNET live READ-ONLY audit для всех трёх: https://github.com/manufact-test/nomusic/actions/runs/52384578262 ; первоначальные проверки https://github.com/manufact-test/nomusic/actions/runs/52380084435 и https://github.com/manufact-test/nomusic/actions/runs/52382440205 . Это тесты сервера, НЕ тесты физического Android.
- Последняя подписанная приватная 100.59: https://github.com/manufact-test/nomusic/actions/runs/52373230431 ; исходная сборка badd505884c9a5da33c1607578f67d578121d5f6; artifact ID 18083267310. SHA-256 APK 9a94b6880182da6a55e08ae3bda4f70f9cb10550cddba61fd2cc09c2072f668e. Owner signer SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.

## 2. P0 — РЕАЛЬНАЯ подмена с первого корректного старта после публикации

Цель: если опубликованный файл уже доступен через серверный resolve, первое НОВОЕ воспроизведение соответствующей песни после одобрения использует аудио CELIKOM без обхода 15–20 треков и без ожидания минут. Не требовать насильственной замены посреди уже начатого аудиопотока. Но после явного переключения на другую песню и обратно очередное открытие текущего оригинального аудиоисточника должно быть достаточным.

### До правки

- Пройти точную цепь для 53151327 в актуальном ExitCallsiteWitness.java: оригинальный FileInfo request/response -> grant/DTO patch -> original child/source and period birth -> DataSource creation -> first-open preprepare -> exactCurrentSourceAtFirstOpen -> deferred arm -> actual alternate audio open/read/decoder. Сопоставлять по одной correlation + source token + setter epoch, а не только по названию UI.
- Найти, почему на первом источнике current-source/factory/period не аттестованы, хотя серверные RESOLVE/SIGNED_GRANT/AUDIO_RANGE и DTO_PATCH прошли. Сопоставить предметы linked DataSource, justReadDataSource, selected period, original child factory, parent/child MediaItem, initial setter generation. Проверить порядок событий и stale/weak witness: наличие в нужный момент, а не последующую валидность.
- Сравнить провальный setter_epoch=1/2 и поздний успешный setter_epoch=3. Особенно почему на первом запуске уже «патченный» FileInfo не был привязан к активному DataSource. Определить минимальную точку передачи/сохранения существующего trusted identity/source proof до first open, если она действительно отсутствует.
- Не путать: один удачный A1_561 join или approved UI ещё не доказывают, что alternate bytes реально поступают в декодер. Добавить узкую безопасную диагностику, если существующей не хватает (без сырого токена/приватного пути/пользовательских данных), и проверить, что нет ложного PASS.

### Исправление

Внести МИНИМАЛЬНОЕ изменение только после локализации реального разрыва. Добиться правильной последовательности сохранения уже существующего подтверждения source/period/track для первого допустимого открытия. Использовать текущую source-bound identity, не добавлять независимый ID-B resolver, сетевой опрос или blind retry. Не «лечить» ожиданием 5–10 минут, принудительным переключением 15–20 песен, отключением fail-closed либо заменой original аудио наугад. Если нет доверенного evidence на конкретный first-open, всегда оставить оригинал, а не проигрывать чужую песню.

Запрещено менять GOLDEN Renderer, ExoPlayer architecture, FileInfo/Cipher crypto, очередь, предзагрузку и активный механизм оригинальной подмены без ДОКАЗАННО необходимого узкого исправления. При объективной необходимости изменения в protected участке: минимальный адресный diff, тест, трасса до/после и явная фиксация причины. Никаких широких рефакторингов.

### Приёмка P0

- На тех же ID 53151327 и 53151325 (оба уже одобрены) новый clean play после перехода с другой песни должен начать реально играть CELIKOM на первой попытке, НЕ только показать «Версия доступна».
- Холодный запуск на первой песне с существующей подменой и минимум несколько clean replays с альбома/«Моей волны». Не пропускать первую песню, не спутать metadata, не допустить начала оригинала при подтверждённом alternate и обратного скачка посреди песни.
- В диагностике сопоставить exact current ID, valid signed grant, DTO patch, выбранный DataSource/period, фактическое принятие alternate audio и codec/decoded playback (в рамках доступных probes). Нельзя помечать PASS, если есть только UI status или grant.
- После переключений A→B→A, перемотки, остановки, паузы, смены плейлиста и смены аккаунта не проигрывать аудио чужой песни. Если идентичность недоказана, безопасно оставить оригинал и кратко диагностировать причину; никаких зависаний/падений.
- Реальное HONOR 50 подтверждает владелец ПОСЛЕ получения новой APK. CI/эмуляторы — только предварительная валидация. Если на эмуляторе нельзя проверить vendor audio hook, не заявлять runtime audio PASS.

## 3. P1 — «Предложить песню» из шторки Android: ~10 секунд неактивна

Владелец в 100.59: в Android-шторке действия «Предложить» и «Загрузить» появляются с заметной задержкой. Нажатие «Предложить» из шторки открывает ту же панель, но submit/CTA около 10 секунд disabled, хотя при обычном входе в меню эта же песня сразу доступна. При этом открытие «Загрузить» из шторки работает нормально.

Задача: одинаковый результат для одноимённого действия вне зависимости от точки входа. Устранить лишний refresh/reset/ожидание, если это он; не создавать отдельную схему ID или ослаблять проверку. Сравнить normal open и PendingIntent notification-action -> NativeCelikomWebPanel.receiveNotificationAction -> onPageFinished/initial hydration -> JS form open -> verified GET snapshot/serial -> enable submit. Отдельно снять временную шкалу от current-song verified NONE до появления action в шторке и от нажатия до готовой CTA. Не объявлять уже найденной причиной конкретный 10-секундный таймер без трассы.

Искать в NativeCelikomNotification.java (showActions, catalogue.observe/update, background contribution listener, PendingIntent), NativeCelikomWebPanel.java (notification-action, suggest-presence, suggests, lastVerifiedContributionDisplay, NATIVE_JS), NativeCelikomBackgroundPresence.java (refreshContributionStatusForRead vs destructive refresh), NativeTrackContributionPresence.java и существующем статусном/кнопочном JS.

Разрешено повторно использовать только тот же verified server GET/ID-B для ТОЙ ЖЕ song/revision/owner/account, как уже сделано в A1-592. Нельзя вызывать POST автоматически при тапе по уведомлению: пользователь должен явно подтвердить предложение в открывшейся форме. Не использовать устаревший serial/verified NONE от предыдущей песни и не показывать активную кнопку при UNKNOWN/pending/approved. Нельзя вводить новый 45-секундный NativeIdBSubmissionWait, новые защитные параллельные цепи, глобальные задержки UI и искусственные таймеры, маскирующие причину.

Приёмка: для настоящего NONE/NONE предложение из шторки и из внутренней панели открывается в одном состоянии (нет ~10s disabled), после явного отправления ровно один POST на правильный ID-B; Upload из шторки не регрессирует. Для pending/approved/unknown кнопки остаются безопасно недоступны. После первой песни, «Моей волны»↔альбома, A→B→A и смены аккаунта прежний ID не попадает в POST. Действия появляются при получении того же валидного статуса, что и у панели, без дополнительного независимого ожидания; отдельно показать доказанные причины оставшихся задержек, если есть.

## 4. P2 — мелкое моргание CTA

Ранее владелец отмечал, что иногда кнопка кратко моргает при смене состояния трека. Не считать, что это уже исправлено, но и не трогать вслепую. Проверить воспроизводимость на переключении песни и фоновом обновлении того же server state. Только если доказано дублирующее UI-применение или перерисовка, устранить узко и тестом. Не вводить debounce, который замедляет появление/нажатие CTA, и не делать широких CSS/JS правок. Если не воспроизводится — отметить P2 OPEN без риска для P0/P1. P2 не повод выпускать вторую APK.

## 5. ЖЁСТКИЕ ЗАПРЕТЫ

- НЕЛЬЗЯ менять сервер FlokiNET, админку, публикацию, live БД, REST API, storage/audio signatures, Windows или Chrome-расширение: READ-ONLY сравнение уже доказало правильную публикацию. Не искать «куда исчез MP3» и не менять ID заявки.
- НЕЛЬЗЯ трогать нижний рабочий Suggest GET→POST, серверную отправку/статусы/receipts/дедуп; верхний рабочий Upload/форматы MP3/M4A/30 МиБ/длительность/права/защиту от дублей. No extra safeguards.
- НЕЛЬЗЯ менять ID-A: MediaSession, текущую песню, publisher identity, revision; ID-B: signed original Source track id, active source, подтверждённый GET, current selected song, owner epoch/account fence, запрет подмены чужой песни.
- НЕЛЬЗЯ менять зелёные карточки, согласованные тексты, отступы Upload после 100.59, скрытый статус у верхней кнопки и раздельные иконки уведомления. Отсутствие нового замечания владельца означает, что эти UI пункты считаются принятыми.
- НЕЛЬЗЯ ломать аудио GOLDEN/ExoPlayer/Renderer/активные очереди/seek/VPN/паузы, автозамены оригинала, авторизацию, лицензирование, signature/update flow, приватные данные. Только доказанный минимальный bug-fix P0 в нужной текущей точке.
- Никаких Stable, OTA, Floki, Store, публичного APK, сайта, публикаций в расширениях или самостоятельного обновления production. Не удалять/переустанавливать приложение и не очищать данные. Не заявлять, что все проблемы исправлены по одному зелёному CI.
- Не записывать в репозиторий диагностические файлы пользователя, токены, куки, ключи подписи, полный private server response, чужие песни и личные данные.

## 6. Порядок работы и тесты

1. Прочитать этот документ, актуальные верхние записи docs/android/NEXT-CHAT.md и docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md; проверить main HEAD. Прочитать актуальные source + тесты, упомянутые в P0/P1. Использовать живой сервер только для READ-ONLY при действительно новой необходимости.
2. Локализовать P0 по одному track ID, вывести краткую причину в одном предложении и сопоставимую трассу failure/success; исправить минимально. Не переходить к косметике, пока не сохранён гарантирующий scope и тест.
3. Исправить P1 в текущем едином notification→panel flow, не переписывать Suggest. P2 — только при воспроизводимости.
4. Добавить минимальные JVM/JavaScript и source regression tests, покрывающие ранний/поздний Source witness, first-open, поздние чужие ответы, A→B→A, normal vs notification Suggest, unavailable status, двойной tap; использовать существующие тестовые средства и fixture. Запустить существующие source/JVM/DOM/GOLDEN/owner checks; документировать точные результаты, не обходить устаревшие asserts ложным зелёным.
5. После PASS source-тестов сделать одну новую PRIVATE подписанную UPDATE_EXISTING сборку для владельца (условно CELIKOM 100.60 / versionCode 24025688, если номер свободен). Только existing owner signer; package pro.celikom.yandex.nativeclonelab, signer SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf. Точный рабочий build: .github/workflows/android-a1-497-owner-private.yml, source version prebuild gates и тесты менять лишь в объёме необходимого для новой версии; build-only push не должен вызвать Stable/OTA.
6. Скачать приватный Actions artifact, вынуть ОРИГИНАЛЬНЫЙ APK, не ZIP, проверить aapt package/versionCode, v2/v3 owner signer, SHA-256 и соответствие BUILD-PROVENANCE.json / SHA256SUMS.txt. Передать прямую скачиваемую ссылку .apk владельцу, не просто Actions run, если возможно с имеющимися инструментами. Если скачать APK не удалось, прямо сообщить причину и дать подтверждённый private artifact/Actions URL, не придумывать ссылку и не утверждать доставку.
7. Обновить NEXT-CHAT.md, ledger и этот TZ с commit, CI run IDs, versionCode, artifact ID, SHA, статусом: SOURCE PASS / APK READY / HONOR 50 PHYSICAL PENDING. Не объявлять physical playback PASS до теста владельца; приложить краткий чек-лист из двух основных проверок.
8. После установки владелец проверяет на HONOR 50: (а) первая чистая попытка уже одобренной «БУГИ-ВУГИ» реально играет CELIKOM, без минутного ожидания и 20 переходов; (б) «Предложить» из шторки при NONE работает так же быстро, как из меню; Upload из шторки, статусы и первая песня не сломаны. Только тогда закрывать задачу.

## 7. Что означает «выполнено»

Готова ОДНА новая приватная подписанная APK, есть GitHub commit/зеленые обязательные тесты, доказанная локализация P0, точечное исправление P1 и сохранены защитные границы. Владелец получает именно .apk и краткие инструкции, без длинной истории переписываний. После ручного теста аудио и шторки можно поставить runtime PASS; до этого честно указывать PENDING. Если причина P0 не доказана — нельзя отключать source gate, объявлять исправление, выпускать бесполезную «косметическую» APK вместо решения.


---

## A1-602 continuation — 29.12.2026: APPROVED IS NOT ACTUAL PLAYBACK

This follow-up narrows the remaining acceptance condition: an admin APPROVED catalogue status is not proof that the current Android player is already playing CELIKOM audio.

For the exact current song, proof requires both positive CELIKOM bytes read by the selected Source and actual PLAYING state. Selected Source, approved grant, positive read while PAUSED, and BUFFERING alone do not count. Only after first confirmed PLAYING should the UI show working and block both Upload/Suggest action openers in the main CELIKOM panel and Android notification shade.

The partial UI proof cache and A1-598 handoff calls are on main, but the implementation is not complete. The current JS still blocks actions on APPROVED immediately, notification shade still hides actions on APPROVED, PAUSED/BUFFERING can still be labelled connected, and A1-563 Android compile fails because of a stale call to a missing ModeTransitionSourceReadWitness.setUiStatusListener method. No new APK exists.

Use the current [A1-602 handoff and completion task](CELIKOM-A1-602-10064-APPROVED-AUDIO-ACTUAL-PLAYBACK-GATE-HANDOFF-20261229.md). Do not change the existing A1-598 audio/reprepare pipeline or any protected ID-A/ID-B/audio-core mechanism. No additional polling, timers, retries or network requests.
