# CELIKOM A1-603 — владелец уточнил реальную задачу; исправить Android UI без поломки воспроизведения

**Дата:** 30.12.2026  
**Репозиторий:** manufact-test/nomusic, ветка main  
**Статус:** A1-603 реализована в PR #183 (`56dd3152b7f59de90384724dcf29ab73bcc0878f`) и объединена в `main` merge commit `073c2441833227f1cd7e32082f2b2a667db293a3`. Rollback A1-602 `9ad77e81384a0294fb6bc91fdca1254af70b78d0` уже включён. Одна приватная CELIKOM 100.65 / 24025693 `UPDATE_EXISTING` APK собрана и передана владельцу напрямую как обычный `.apk`: 72,671,270 байт, SHA-256 `227d4519e145188e1410b42cdbe2fa3ba631a466c8a31bf9c5bf4d7e4c27d6b0`. Final owner workflow #52772441338 и A1-562/A1-563 PASS. Одноразовый ключ доставки использован только локально и удалён; штатный сертификат workflow восстановлен. HONOR 50 физически ещё не тестировался.

> **Порядок работ:** rollback commit `9ad77e81384a0294fb6bc91fdca1254af70b78d0` и A1-603 PR #183 уже включены в `main`. Приватная APK `100.65 / 24025693` собрана один раз для получения зашифрованного артефакта, затем один раз повторно упакована с одноразовым сертификатом доставки и передана как обычный APK. Рабочий сертификат workflow восстановлен. Не откатывать и не переписывать A1-603; повторную APK не собирать без отдельного разрешения. 
**Этот документ и последнее уточнение владельца ПОЛНОСТЬЮ ПЕРЕОПРЕДЕЛЯЮТ пользовательский смысл A1-602. Не следовать тексту старого A1-602 handoff про надпись «одобрена · ожидаем подключения».**

## 1. Главное: что владелец действительно просит

Владелец явно поправил первоначальную формулировку A1-602. Его последнее уточнение является единственным источником истины.

Нужно сохранить прежний пользовательский сценарий CELIKOM и корректно определить момент, когда одобренная аудиоверсия **реально попала в текущий плеер и уже воспроизводится**.

- Зелёные кнопки/информационные карточки не должны пропадать только из-за серверного APPROVED. Не закрывать и не скрывать их преждевременно.
- Если пользователь отправил Suggest и заявка находится на проверке, показывать привычную зелёную карточку **«Предложение уже на проверке» / «Предложение отправлено»** — ровно по существующему request status и существующей логике. Не заменять её статусом аудиоверсии.
- Статус предложения и статус загруженной аудиоверсии — два разных состояния. requestStatus нельзя подменять audioStatus.
- Сам факт загрузки файла в админке, серверный APPROVED, наличие grant, DTO_PATCH=APPLIED, выбор Source или чтение байтов не означает, что замена уже играет.
- Пока замена фактически не попала в текущий воспроизводимый Source/плеер, сохранить привычное поведение и внешний вид. **Не вводить новый текст** «Версия песни CELIKOM одобрена · ожидаем подключения».
- Только когда доказано, что CELIKOM-аудио именно этой текущей песни реально поступило в плеер и воспроизводится, обе верхние кнопки «Загрузить версию» и «Предложить песню» остаются видимыми, но становятся некликабельными. Нижний статус переключается на уже существующую стандартную формулировку активной версии.
- Каноническая старая формулировка для APPROVED в Android 100.63: **«Версия песни CELIKOM доступна для подмены»** (NativeWindowSongPresence.View.label() на baseline). Не придумывать новые пользовательские фразы; сверить точное поведение других клиентов.
- Основной экран и Android notification shade должны показывать один и тот же фактический статус и одинаково блокировать действия.

**Важно:** владелец отдельно сказал, что музыка должна продолжать играть как раньше. Это задача состояния/отображения, а не разрешение менять audio pipeline. Если диагностика показывает, что фактическая подмена перестала работать, сначала локализовать причину по существующим свидетельствам и остановиться перед любым изменением защищённого аудиоядра.

## 2. Что сейчас есть и что было ошибочно сделано

### Репозиторий / коммиты

- Контрольная точка main перед этим обновлением передачи: `7aa2f9723676f9ac2769963480c9718d7f35e051`; следующий чат обязан проверить актуальный HEAD перед изменениями.
- Rollback commit этапа 1: `9ad77e81384a0294fb6bc91fdca1254af70b78d0` (parent `1c20667c6457fd8c23b7c0263c5a7fdec58f3154`).
- Документирующий commit после rollback: `7aa2f9723676f9ac2769963480c9718d7f35e051`.
- A1-602 source merge / PR #182: `3f53b57133a48825946fd44d2f86de97d0284ded`; PR #182 остаётся merged в истории. Build-marker commit: `967cb5601f34e93eb40b1e44e6d9f389898b575b`.
- Проверенный UI baseline: delivery checkpoint 100.63 `38095acb16111f8d3bf43ca78c4798bca500d0a8`.
- 100.64 / 24025692 уже собрана и передана, но владельцем не принята по UI/runtime поведению. Диагностика `CELIKOM-A1-Diagnostics-1798616802777.txt` относится к V24025692.
- PR #182, main history и version history сохранять. Запрещены reset/force-push всей main и удаление истории.

### Неверные изменения A1-602

Сравнение checkpoint 38095acb... с текущим main показывает, что A1-602 затронул, среди прочего:

- NativeCelikomWebPanel.java: добавлены approvedAudioReadProof / approvedAudioPlaybackConfirmed, новый текст «Версия песни CELIKOM одобрена · ожидаем подключения», override кнопок для approved-waiting и скрытие панелей после подтверждения.
- NativeCelikomNotification.java: добавлен отдельный waiting/active label и новый gate действий шторки на той же proof-связке.
- ExitCallsiteWitness.java: proof mark/clear вызовы добавлены в существующий A1-598 source-refresh путь.
- webpanel-current-song.test.mjs: проверки новой логики.
- Добавлен android/native-yandex-hooklab/ci/test_a1_602_approved_playback_gate.py.
- Изменены workflow, prebuild/version guards, тесты и документы под 100.64.

Старая ветка A1-602 частично добавила proof/waiting UI ещё до checkpoint eeef7a2...; затем PR #182 расширил это. Поэтому недостаточно откатить только PR #182 и оставить раннюю waiting-надпись. Использовать baseline 38095acb... как источник прежнего UI для сравнения трёх основных Java-файлов, затем внести только действительно нужную минимальную логику по этому документу.

**Этап 1 уже выполнен — повторный rollback не нужен.** Commit `9ad77e8...` восстановил побайтно к baseline следующие файлы:
- `ExitCallsiteWitness.java`;
- `NativeCelikomNotification.java`;
- `NativeCelikomWebPanel.java`;
- `tests/webpanel-current-song.test.mjs`;
- `ci/test_a1_393_presence_state_ui_stability.py`.

SHA-256 Git blob для каждого из этих пяти файлов на baseline `38095acb...` и после rollback `9ad77e8...` совпадает. Удалён A1-602-only JVM proof test и его вызовы из CI/prebuild; временный A1-602 delivery certificate удалён, прежний A1-601 recipient certificate восстановлен. Monotonic version guards, builder history, PR #182 и документы сохранены. Не повторять rollback и не сбрасывать main.

**Этап 2 теперь разрешён владельцем.** Реализовать только вторую задачу из раздела 4. Сначала изучить, что именно восстановлено commit `9ad77e8...`, и актуальные runtime witnesses. Не копировать код/идею из PR #182 как готовое решение: его proof привязка оказалась недостаточной для реальной диагностики.

## 3. Скриншот владельца и диагностика 100.64

Владелец прислал скриншот экрана CELIKOM на HONOR 50. На нём:

- текущая песня: «Как в 2010 — Татем, Ямыч Восточный Округ»;
- обе зелёные кнопки «Загрузить версию» и «Предложить песню» видимы и выглядят активными;
- открыта карточка загрузки версии;
- под песней ошибочно отображается **«Версия песни CELIKOM одобрена · ожидаем подключения»**;
- аккаунт подключён, режим CELIKOM включён.

Диагностика из Library: CELIKOM-A1-Diagnostics-1798616802777.txt (не коммитить сырой TXT в публичный GitHub).

Подтверждённые факты из неё:

- WINDOW_BUILD_VERSION содержит V24025692 (строки 465, 658, 1003, 1038): это именно 100.64.
- Для revision 1: WINDOW_STATUS_PAYLOAD=NONE, CTA_S1_U1; есть SUGGEST_PRESENCE_FORM OPENED и REUSED (строки 469, 482–483). Это отдельный контур заявки Suggest.
- Для revision 2 и revision 3: WINDOW_STATUS_PAYLOAD=APPROVED, CTA_S0_U0 (строки 662, 1007, 1042). Нативный payload сообщил APPROVED и исходные native CTA-флаги 0/0; WebView затем применяет A1-602 approved-waiting override, поэтому на скриншоте кнопки видимы/активны.
- AUDIO_FCK_REPLACEMENT PATCHED встречается, но это подтверждает патч FileInfo DTO, **не фактическое воспроизведение**.
- Для CELIKOM_PATCHED source read на строках 714 и 1000 A1_561_FIRST_POSITIVE_READ_OWNER_JOIN показывает DIFFERENT_DATASOURCE: прочитанный DataSource не совпал с привязанным selected DataSource.
- На revision 2 есть положительное чтение/ID-B evidence для текущего оригинального трека, но оно само по себе не доказывает, что CELIKOM replacement bytes были поданы в текущий плеер.
- AUDIO_DECODE_WITNESS в начале файла подтверждает регистрацию hooks; в доступном runtime-фрагменте нет фактического события декодирования/PCM write, которое доказывало бы воспроизведение replacement. Поиск PLAYING в этой диагностике совпадений не дал.

**Вывод по диагностике:** она подтверждает 100.64, APPROVED UI payload и наличие DTO patch, но НЕ доказывает реальное воспроизведение CELIKOM replacement. Нельзя объявлять, что музыка точно играла или точно не играла, только по этим событиям. Следующий чат должен сопоставить скриншот, весь trace и существующие playback/decode witnesses. Не выдавать APPROVED, PATCHED, Source selection или read bytes за доказательство звучащей замены.

## 4. Что именно исправить

1. Разделить Suggest request state и audio-version state. Сохранить PENDING/REVIEWED/NONE для предложения и NONE/APPROVED для аудиоверсии. Серверный APPROVED не должен стирать/перезаписывать карточку «Предложение уже на проверке» или локально подтверждённое «Предложение отправлено».
2. Сохранить зелёные карточки и видимость кнопок во время модерации/ожидания. Не закрывать формы и не очищать подтверждённый результат лишь из-за APPROVED.
3. Удалить ошибочную надпись «Версия песни CELIKOM одобрена · ожидаем подключения». Не заменять её другой новой фразой. До реального воспроизведения показывать прежнее пользовательское состояние по правильному request/audio state.
4. После реального воспроизведения exact CELIKOM replacement для той же песни — показать существующий стандартный label (сверить 100.63 и другие клиенты; Android baseline label: «Версия песни CELIKOM доступна для подмены») и отключить обе кнопки, не скрывая их.
5. Доказательство должно относиться к той же песне, revision, Publisher ID, owner и аккаунту. Требуется фактический selected replacement source / его положительные CELIKOM bytes и состояние реального PLAYING. Не считать оригинальные bytes, другой DataSource, grant, APPROVED, DTO patch, выбранный Source или один только read достаточным.
6. До первого доказанного PLAYING PAUSED/BUFFERING не подтверждают активную замену. После подтверждения сохранять latch только в пределах той же identity; при смене песни/revision/Publisher ID/owner/account/session инвалидировать.
7. Основной WebPanel и notification shade должны пользоваться одним и тем же доказательством и одинаковым состоянием.
8. Не менять существующие submit/upload checks: кнопка открытия панели и внутренняя отправка/загрузка — разные уровни. Не разрешать новый POST или повторный upload из-за UI gate.

## 5. Регрессии

Добавить реальные тесты, а не только source string assertions:

- Suggest request PENDING при audio NONE: привычная зелёная карточка «Предложение уже на проверке» сохраняется.
- Уже отправленное предложение не исчезает и не заменяется аудио-статусом APPROVED.
- APPROVED без фактического replacement playback: нет нового waiting label, карточки и привычные действия сохраняются.
- APPROVED + Source selected без CELIKOM bytes: всё ещё не active.
- Bytes от original source или другого DataSource: не active.
- CELIKOM_PATCHED read на DataSource, который не является текущим selected source: не active.
- Текущий selected CELIKOM replacement bytes без PLAYING: не active.
- PAUSED/BUFFERING до первого подтверждённого PLAYING: не active.
- Точная текущая CELIKOM replacement identity + реальные bytes + PLAYING: существующий активный label, обе кнопки видимы, но disabled.
- После подтверждённого PLAYING pause не должен случайно возвращать действия для той же identity.
- Смена песни A→B→A, revision, Publisher ID, owner, account/session: proof не переносится.
- Main window и notification shade синхронны.
- Не появляется второй suggest-presence/GET, polling, retry loop или таймер.
- Существующие POST, Upload, rights, authorization, ID-B и GOLDEN tests остаются строгими.

## 6. Жёсткие границы

**Не трогать:** ID-A/ID-B и их resolver/identity/proof; ExoPlayer/Media3; FileInfo/Cipher; DataSource/Renderer/MediaPeriod/decoder/PCM/cache/source selection; Start/Stop; очередь/preload; API/server/admin/auth; Windows/Chrome extension; существующие POST/Upload/rights gates; GOLDEN/protected CI.

Не использовать IDA. Не добавлять polling, таймеры, retry loops, дополнительные GET или suggest-presence. Не ослаблять CI.

Музыка должна играть как раньше. Если существующих безопасных сигналов недостаточно для доказательства фактического PLAYING, сначала доложить точную причину/ограничение; не менять аудиоядро по собственной инициативе.

## 7. Выпуск и фактический результат

- CELIKOM 100.64 / versionCode 24025692 — установленная базовая версия. Выпущена одна приватная CELIKOM 100.65 / versionCode 24025693, только `UPDATE_EXISTING`.
- **Финальный owner workflow:** [#52772441338](https://github.com/manufact-test/nomusic/actions/runs/52772441338), оба job SUCCESS. A1-562 [#52772441344](https://github.com/manufact-test/nomusic/actions/runs/52772441344) и A1-563 [#52772441262](https://github.com/manufact-test/nomusic/actions/runs/52772441262) SUCCESS. Artifact ID `18249563380`.
- Package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING` over 100.64; first-install=false; product_release=false. Owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Обычная installable APK передана владельцу напрямую:** `CELIKOM-10065-24025693.apk`, 72,671,270 bytes; SHA-256 `227d4519e145188e1410b42cdbe2fa3ba631a466c8a31bf9c5bf4d7e4c27d6b0`. Workflow `apksigner verify` PASS; после локальной CMS-расшифровки SHA совпал с manifest.
- Публичный GitHub Actions artifact остался encrypted CMS transport. Для одноразовой локальной расшифровки создан временный recipient key; после получения APK временный ключ/файлы удалены. Штатный сертификат доставки восстановлен в workflow commit `b468d503ed0ce6c496c17dfc707e9cac2a4b5851`; restore run не запускал вторую сборку (`build-and-deliver` SKIPPED).
- Никаких Stable/OTA/Floki/Store/public release. HONOR 50 physical installation/playback test is still pending. Build/signature PASS is not runtime acceptance.

## 8. Что следующий чат должен прочитать

1. Этот документ.
2. docs/android/NEXT-CHAT.md.
3. docs/android/CELIKOM-A1-602-10064-APPROVED-AUDIO-ACTUAL-PLAYBACK-GATE-HANDOFF-20261229.md — только как историю неправильной реализации; его waiting-label requirement superseded.
4. docs/android/CELIKOM-A1-598-10060-ANDROID-AUDIO-FIRST-PLAY-AND-NOTIFICATION-TZ-20261229.md.
5. docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md.
6. docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md.
7. docs/android/CELIKOM-A1-601-10063-START-NEXT-CHAT-20261229.md — для baseline 100.63 и сохранённых Suggest behavior.

Сначала самостоятельно изучить diff 38095acb... → текущий main и текущую диагностику. Кратко зафиксировать, какие именно UI изменения будут откатаны/переписаны. Затем выполнить задачу; не заканчивать очередной передачей работы ещё одному чату.

---

## Первое сообщение следующему чату (скопировать целиком)

Продолжаем CELIKOM Android. A1-603 уже реализована, включена вместе с rollback A1-602 и собрана. Код повторно не разрабатывать и APK не пересобирать.

- PR #183: https://github.com/manufact-test/nomusic/pull/183
- A1-603 merge commit: `073c2441833227f1cd7e32082f2b2a667db293a3`; rollback A1-602 `9ad77e81384a0294fb6bc91fdca1254af70b78d0` уже включён.
- Приватная CELIKOM 100.65 / 24025693 передана как обычная installable APK. Размер 72,671,270 байт; SHA-256 `227d4519e145188e1410b42cdbe2fa3ba631a466c8a31bf9c5bf4d7e4c27d6b0`.
- Финальный owner Actions #52772441338 SUCCESS; A1-562 #52772441344 и A1-563 #52772441262 SUCCESS. Package `pro.celikom.yandex.nativeclonelab`; UPDATE_EXISTING поверх 100.64; owner signer прежний.
- Временный ключ доставки использован локально и удалён. Штатный workflow certificate восстановлен; build при восстановлении SKIPPED.
- Никаких Stable/OTA/Floki/Store/public release. HONOR 50 physical install/playback ещё не тестировался.
- Следующий шаг — установить полученную APK поверх 100.64 без удаления приложения/данных, проверить A1-603 на HONOR 50 и прислать диагностический TXT. Не менять код до анализа фактического результата.
