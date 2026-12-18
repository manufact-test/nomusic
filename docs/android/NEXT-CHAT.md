# A1-428 — проверка регрессий и новая сверка аудиотрассы (18.12.2026)

**P0 по звуку всё ещё FAIL. Никакой новой APK не собирать по одному control/UI исправлению.**
Изолированное исправление находится в `fix/android-a1-428-v80-control-only-20261218` от точного runtime baseline установленной `24025580`. Основную экспериментальную ветку не сливать с ней: содержит старые source-replay механизмы. Изменены только `ExitCallsiteWitness.java`, `NativeCelikomWebPanel.java` и существующие тесты; для безопасных проверок CI добавлены push-фильтры этой ветки в существующие **test-only** и **compile-only** workflow. Пакет/подпись/авторизация/музыкальный движок/сервер не менялись.

**Проверка настоящего CI:** [JVM, PHP status, song UI integration, A1-407/406/405, notifications, contract tests run #50308832048](https://github.com/manufact-test/nomusic/actions/runs/50308832048) **SUCCESS** на кодовом commit `0e0a85cf21169f70830b02b47e515b8e1304b768`. Старый [run #50308734020](https://github.com/manufact-test/nomusic/actions/runs/50308734020) FAILED из-за устаревшего ожидания «Режим включён» при `ARMED`; тест был обновлён и затем прошёл. Компиляция Android Java **без APK** [run #50308750545](https://github.com/manufact-test/nomusic/actions/runs/50308750545) **SUCCESS**; в сборке применён тот же production Java control/UI код, который находится в конечной ветке. Дополнительная контрольная компиляция после правки тестов [run #50308832075](https://github.com/manufact-test/nomusic/actions/runs/50308832075) была ещё IN_PROGRESS на момент этой записи; проверить итог перед APK. Ни один workflow не собирает и не подписывает APK. Предыдущие слова о 9 синтетических моделях — не доказательство Android-компиляции или звука.

**Повторная независимая проверка полного свежего приватного TXT** `1797599390798`: после `MAINLINE_OWNER_AUTO_START ENABLED` встречаются `CODEC_CONFIG AAC_NO_RECENT_CIPHER` и `AUDIOTRACK_PLAY NO_RECENT_CODEC`; далее один реальный `FILEINFO_REQUEST TRACK_ID_CAPTURED` → `FILEINFO_GRANT READY` → `DTO_PATCH APPLIED`; после него вновь `CODEC_CONFIG AAC_NO_RECENT_CIPHER` и `AUDIOTRACK_PLAY NO_RECENT_CODEC`. Корреляция патч→действительно выбранный аудиопоток не доказана; `MAINLINE_AUDIT_PROOF` говорит `EXACT_DTO_CIPHER_JOIN_UNPROVEN`, `AUDIO_STAGE_B_STATUS` — `NOT_CONNECTED`. После ручного Start — лишний `REPREPARE_REQUESTED` и смена ревизии без терминального Start. Кандидат убирает **только** этот подтверждённый управляющий дефект, не выдаёт его за восстановление звука.

**Проверяемая развилка backend:** текущий Android FileInfo вызывает `resolve?audio_formats=mp3` и требует `audio/mpeg`; `server/src/Application/ResolveService.php` возвращает `found=false` для `audio/mp4`, когда клиент не поддерживает M4A. Статус загрузки и window-APPROVED — независимые статусы каталога, **не гарантия MP3 для конкретного числового выбранного TrackID**. Нельзя объявить M4A причиной именно этой сессии без приватного совпадения ID/edition/MIME. Продолжить только read-only точную сверку selected publisher FileInfo/grant с моментом фактического audio open; уже провалившиеся callback/source/seek/Stop патчи не возвращать.

**Историческая проверка гипотезы о старых «Загрузить/Предложить» и status:** прямой GitHub compare `00ed460a...` (24025565, до кнопок) → `ecfd55ba...` (24025567) показывает изменения `ExitCallsiteWitness.java` (включая команды Start/Stop, сохранение manual_stop, owner intent generation и новые guards), `NativeCelikomWebPanel.java` и `NativeCelikomNotification.java` (status-only presence и защита действий). Аудио FileInfo patcher, Source/DataSource/Cipher/renderer при этом не менялись; владельцем звук в 24025566/67 ранее был подтверждён. Следовательно, прямого доказательства повторного использования старого **status** бага в текущем аудиосбое нет. В v80 установлен код v67, но звук FAIL: искать выбранный идентификатор/формат/фактический original-source open и асинхронный порядок; не переписывать старые кнопки загрузки/предложения наугад.

---

# АКТУАЛЬНО — 18.12.2026 / A1-428 / CONTROL FIX КАНДИДАТ, P0 AUDIO FAIL

**Установленная 24025580 по-прежнему воспроизводит оригинал. Звук CELIKOM не восстановлен и не подтверждён владельцем. P1 Start/Stop на текущей позиции заблокирована. НОВУЮ APK НЕ СОБИРАТЬ до доказательства причины отсутствия подмены, Android compilation и регрессионных тестов.**

## Подтверждённое по свежему приватному TXT и исходнику v80

Оригинальный приватный `CELIKOM-A1-Diagnostics-1797599390798.txt` найден в личной Library и прочитан напрямую (2312 строк; в публичный GitHub не загружать). В нём auto Start переходит в `ENABLED`, на ручной Start приходит `ALREADY_ENABLED`, затем `GRANT_READY → REPREPARE_REQUESTED → PLAY_FROM_MEDIA_ID → RESELECT_DISPATCHED_WAITING_FOR_APPROVED_FRESH_SOURCE` (в районе строки 639). Далее snapshot той же UI-песни меняет ревизию 3→4, а терминального события `CUSTOMER_PUBLISHER_TRANSPORT START` уже нет.

В установленной recovery-v80 `ExitCallsiteWitness.java` ручной `Commands.start()` сохранял `ownerManualStartSong=pinned` и вызывал `autoStartOwnerIfSession`, который при уже включённом режиме вызывал `requestManualCurrentTrackStart()` и принудительный reselect. При смене ревизии в `publishCurrentCustomerMediaSession` попытка просто обнуляется; 20×250 мс verification выходит по условию `ownerPublisherStartAttempt!=attempt` и не публикует завершение в WebPanel. Это конкретный воспроизводимый по коду путь зависания `Включаем…`. **Не доказано**, что он является всей причиной отсутствия звука: auto Start уже был включён, а owner слышал оригинал.

## Изолированное исправление без подмены музыкального движка

**Кандидат от точной базы установленной v80:** `fix/android-a1-428-v80-control-only-20261218`. Основная пользовательская ветка `experiment/android-a1-408-start-stop-audio-20261217` содержит другие старые аудиоэксперименты; не переносить их в кандидат. В кандидате только `ExitCallsiteWitness.java` (Start идемпотентен, больше не прикрепляет pinned song и не запускает ручной reselect; отмена ожидания при смене ревизии фиксирует терминальное событие и будит UI), `NativeCelikomWebPanel.java` (`ARMED` = «Доступ активен», не подтверждённое звучание), существующие тесты `test_a1_406_mobile_controls.py` и `webpanel-control-mode.test.mjs`. Music Source/DataSource/ExoPlayer/Cipher/renderer/PCM, аккаунт, авторизация, backend, package/signature, песни, статусы и уведомления не менялись.

**Проверено сейчас:** статический контракт реальных Java-методов — PASS; исходный встроенный JS панели компилируется и его состояния `ARMED/STARTING/ENABLED` прошли изолированный smoke — PASS; отдельная Java-модель с собственным разрешённым синтетическим PCM 440 Гц прошла 9 проверок на отсутствие seek/reprepare/stop — PASS. **Ограничение:** это НЕ Android Gradle compile, НЕ выполнение реального production Java-класса на устройстве и НЕ акустический тест. GitHub CI и signed APK для кандидата не запускались.

**Дальше:** проверка source-only/Android compilation и регрессий без сборки APK; затем отдельное доказательство, что для выбранного, реально воспроизводимого числового publisher TrackID/edition backend и текущий FileInfo дают пригодный MP3-grant до начала потока, а выбранный аудиопуть действительно потребляет замену. См. A1-427 в рабочей experiment-ветке. Старые попытки A1-420/423/424/425 не повторять. Не просить пользователя снова прогонять уже присланные диагностики.

---

# CELIKOM Android — NEXT CHAT (current: A1-408 P0)

**Актуальная задача:** реальное управляемое звуковое переключение текущей песни кнопками **«Старт» / «Стоп»** в Android, **без паузы, обнуления позиции и второго плеера**. На установленной `24025567` P0 **OWNER FAIL**. Это важнее любых UI доработок.

## СНАЧАЛА ПРОЧИТАТЬ — 2 документа

1. **[A1-408: готовое первое сообщение для следующего чата](A1-408-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md)** — скопировать полностью в новый чат.
2. **[A1-408: полное техническое ТЗ, свежая диагностика, карта кода, acceptance](A1-408-START-STOP-SOURCE-SWITCH-HANDOFF-SPEC-20261217.md)** — обязательное перед правками. Не начинать анализ проекта с нуля.

Дополнительный [A1-407 implementation/history](A1-407-IMPLEMENTATION-STATUS-20261217.md) и [A1-407 исходный owner rejection spec](A1-407-24025566-HONOR50-OWNER-REJECTION-REMEDIATION-SPEC-20261217.md) — контекст, **не активное ТЗ**.

**Repo:** `manufact-test/nomusic`.
**Source branch checkpoint:** `experiment/android-a1-407-owner-remediation-20261217` (включает все P1, восстановленные русские статусы и удаление оранжевой плашки). **Новому чату создать отдельную A1-408 ветку от свежего HEAD этой ветки**, не переписывать A1-405 и не коммитить в main. GitHub HEAD сверять перед работой.
**Installed owner test APK:** `24025567`, build commit `0c853dac6f24f18ee9aded19f1fdd73a87f9db08`, [Actions #50064999059](https://github.com/manufact-test/nomusic/actions/runs/50064999059); подпись и UPDATE_EXISTING PASS, но Start/Stop FAIL.
**Предыдущая owner-positive:** 24025565. **Protected audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Подпись сертификата `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Новая APK строго `versionCode >24025567`.

## Owner-confirmed: НЕ СЛОМАТЬ

- A1-407 P1 **PASS на HONOR 50**: одна WebView-панель при C↔шторка, стабильные элементы без прыжков, кнопки «Загрузить» / «Предложить» в уведомлении, обычная работа подмены.
- Оранжевая `stream-warning` плашка **удалена в source после owner теста**, как и ошибочные UI названия («Готов для новых треков», «Источник подтверждён»). **Это не выпущено отдельной APK**. Не возвращать баннеры или новые пользовательские режимы.
- **A1-408 P0 OPEN:** Stop = только revoke grants, текущая слышимая версия CELIKOM не меняется. Start получает signed grant, `playFromMediaId` dispatch проходит, но нет fresh source proof; в одном случае UI `revision=1→2` приводит к вероятному бесшумному сбросу `ownerPublisherStartAttempt`, а верхняя строка застревает «Включаем…».

**Новая owner диагностика:** `CELIKOM-A1-Diagnostics-1797517396501.txt`, строки 456 Stop, 564/580/601 Start auth/grant, 605–607 reselect, 628–632 смена revision, 969–970 нет свежего аудио proof. Сырой файл не публиковать. В полном ТЗ уже есть доказательная выжимка и методы Java с адресами.

**Механизм исправления:** terminal завершение Start при same-song revision churn и настоящий re-open/rebind источника действующего оригинального проигрывателя, чтобы **Stop реально выбрал original, Start реально выбрал CELIKOM** при прежней позиции. Не искусственно «ломать патч», не вызывать голый Player.stop/stop Yandex. До доказанного source/period/position NO_GO.

**Запреты:** не трогать Chrome, сервер, каталог, Account/Passport, A1-405, package/signature, прежние P1; не удалять приложение/данные, не возвращать «Вернуть оригинал», не выкладывать публично. При необходимости меняй аудиоконтракт только узко и доказательно; тесты и source compile обязательны. Только после корректной реализации одна подписанная private UPDATE_EXISTING APK; отдать владельцу **не ZIP, а прямой APK**, и только после проверки ссылки/файла. Финальный PASS — слышимая проверка на HONOR 50.

## Исторические документы

- [A1-407 owner remediations](A1-407-IMPLEMENTATION-STATUS-20261217.md) — P1 реализованы/приняты, acoustic P0 не выполнен.
- [A1-407 rejection spec](A1-407-24025566-HONOR50-OWNER-REJECTION-REMEDIATION-SPEC-20261217.md) — анализ 24025566.
- [A1-406 implementation spec](A1-406-MOBILE-START-STOP-IMPLEMENTATION-SPEC-20261217.md) — историческое A1-406, пользователь отверг его реализацию.
- [A1-405 audio/status regression history](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md) — что нельзя повторять.
