# CELIKOM Android — непрерывный журнал версий, изменений и откатов

**Назначение:** перед каждой APK фиксировать исходный коммит, номер версии, затронутые механизмы, реальные проверки и точный способ отката. Этот документ сохраняется в GitHub, редактируется **в той же ветке, что код конкретной APK**, и дополняется, а не переписывает историю. Не путать `CI PASS` с подтверждением звука на HONOR 50.

## Правило для ВСЕХ следующих чатов — без исключений

**Каждый чат обязан вести ЭТОТ ОДИН постоянный журнал.** Новая APK без новой версии в журнале = задача не выполнена. Для каждой сборки отдельная запись: исходные `branch + full SHA + versionCode`; **точные пути, методы, события и механизмы «было → стало»**, что оставлено нетронутым, независимый diff, чем риск отличается от GOLDEN, как откатить **всю** сборку (включая manifest, host Dex, CI workflow и packer); реальный `source_commit` *из CI provenance*, signer и APK SHA-256, GitHub run + artifact, update-only установка, тесты (каждый отдельно), результаты владельца и GO/NO-GO. Документировать **до сборки**, уточнять после CI, закрывать после телефонной приёмки. Не подменять одобренные исторические записи и не выдавать зелёную сборку за рабочий звук.

**Только единый штатный Яндекс-плеер:** Stop = оригинал, Start = CELIKOM; без второго/отдельного плеера, двух выходов, отдельного приложения, VPN-обходов. Комбинированная Start+Stop APK, а не разные версии под кнопки. GOLDEN v24025593 защищён; разрешён только `UPDATE_EXISTING` с постоянной подписью и сохранением пользовательских данных. Старая APK может иметь меньший versionCode; обычное переустановление поверх нового тогда не равнозначно безопасному откату. 

**АКТУАЛЬНО НА 20.12.2026:** установленная тестовая **v24025606** существует, приватная owner-signed APK собрана из **`be6cc6dce0892acc8a96a43faab969100c956c49`**, GitHub run **50536499441**, artifact **17329127450**. После полного START→STOP→START цикла на HONOR 50 первые проверенные песни и «2010» прозвучали правильно, однако прежний редкий сбой «2010» после Stop **не доказан устранённым на всех запусках**. **Текущее исполнительное ДЗ следующему чату:** [A1-481-COMBINED-UI-FORENSIC-STOP-START-HANDOFF-20261220.md](A1-481-COMBINED-UI-FORENSIC-STOP-START-HANDOFF-20261220.md) — пять UI-фиксов и ограниченная диагностика first-launch/Stop/Start, одна следующая приватная APK. Исторический [A1-480 handoff](A1-480-SINGLE-YANDEX-PLAYER-STOP-START-HANDOFF-20261219.md) не использовать как текущее состояние. **v24025605 была неуспешной внутренней попыткой сборки, не выдана пользователю; v24025606 — подтверждённый CI artifact, но не глобальный акустический GO.**

## Неизменные точки восстановления

- **GOLDEN аудио:** v24025593, commit `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Не перезаписывать.
- **Последний установленный Stop/Start эксперимент до A1-479:** v24025603, ветка `experiment/android-a1-478-stop-dto-revoke-v24025603-20261219`, базовый commit `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1`. На HONOR 50 акустически **NO-GO**: Stop продолжал играть CELIKOM несколько переключений, Start сначала играл оригинал и только позднее CELIKOM, «2010» иногда зависала.
- **Проверенный Start restart helper:** сохранять без изменения PID-верификации, собственного отдельного процесса, nonce, одноразового token и recovery-пути. Подписывать тем же постоянным ключом для UPDATE_EXISTING.
- **Принцип отката:** на отдельную безопасную ветку брать **код конкретного коммита** (не только versionCode и не только APK). Не подменять успешно работающий GOLDEN поверх новых экспериментов.
- **Нельзя считать откатом:** изменение UI-флага без восстановления соответствующих Java-файлов, host helper, манифеста и сборочного workflow.

## История известных аудио-сборок

| Версия | Основа / ветка | Известные изменения и исход | Статус на телефоне |
|---|---|---|---|
| 24025593 | `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` | GOLDEN — работающая CELIKOM FileInfo-подмена и оригинальное воспроизведение Яндекса | GOLDEN, не менять |
| 24025596 / A1-471 | `experiment/android-a1-471-switch-diagnostic-v24025596-20261219` | По закреплённому CI-списку: диагностика режимов, начало экспериментальной линии own restart | Исторический эксперимент; акустический GO не подтверждён |
| 24025598 / A1-472 | `experiment/android-a1-472-switch-restart-forensics-v24025598-20261219` | Диагностика доказательства фактического завершения процесса, helper ACK и проверка PID | Исторический эксперимент, не GOLDEN |
| 24025600 / A1-474 | `experiment/android-a1-474-framework-activity-restart-v24025600-20261219` | Совместимый системный `android.app.Activity` helper вместо недоступного Android runtime собственного класса | Исторический эксперимент, требует телефонной приёмки |
| 24025602 / A1-476 | `experiment/android-a1-476-convergence-source-proof-v24025602-20261219` | Верификация сходимости режима и чтения источника после переключения | NO-GO по Stop/Start |
| 24025603 / A1-477 | `experiment/android-a1-477-source-read-export-v24025603-20261219` | Выгрузка первых source-read свидетельств после restart | Stop/Start не прошли |
| 24025603 / A1-478 | `experiment/android-a1-478-stop-dto-revoke-v24025603-20261219`, `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1` | Restore только собственных уже изменённых DTO на Stop; добавлена диагностика, нет вмешательства в текущий Exo source | **NO-GO** (подтверждено) |
| **24025604 / A1-479** | `experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219`; APK source `d46c52eb596ace7f8b0ddcede789cf4580443a0a` | Stop+Start перезапуск, ранний одноразовый Start bootstrap, перепроверка сервера, guards mode/nonce/generation/TTL; аудиоплеер и cache path не менялись | **NO-GO на HONOR 50: обе кнопки меняют звук только после многих песен, «2010» продолжает запаздывать** |

**Важно:** промежуточные номера, не подтверждённые установленными APK и коммитами, не выдумывать. Для каждого нового номера отныне отдельная запись и diff в GitHub; если понадобится полный ретроспективный реестр, восстанавливать только из signed build provenance + Git history.

## Кандидат A1-479 / 24025604

**База:** A1-478, source commit `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1`.

**Причина:** поздний Start `onActivityResumed` оставляет окно, когда FileInfo готовится с выключенным CELIKOM. Stop не уничтожает подготовленные в памяти CELIKOM sources. Локальный restart без ранней подготовки недостаточен.

**Фактически изменённые механизмы в source (телефон не проверялся):**
1. `CelikomOwnedRestartRequest`: сохранять `START/STOP`, nonce, generation и timestamp только для явно запрошенного режима; helper должен отсеивать неверный mode/generation.
2. `CelikomRestartTrampolineActivity`: reuse verified launcher/PID helper; без доступа к данным/очереди/Яндекс decoder; одноразовый переход.
3. `ExitCallsiteWitness`: до оригинального `Application.onCreate` восстановить STOP или авторизованный краткоживущий START из app-private handoff; сетевые действия запрещены в startup hook.
4. `NativeOwnerControlPlane`: отдельный локальный bootstrap с разрешением, **полученным сервером до restart**; фоновая повторная проверка не должна открывать старый generation; при отрицательной проверке fail-closed.
5. Никаких изменений в GOLDEN FileInfo patch, Cipher/PCM, `SOURCE_FIRST_BATCH_READ_ONLY`, стороннем кеше, пользовательских данных, очереди, чужих процессах.
6. Тесты: одноразовость, expiration, mode mismatch, Stop→Start→Stop, callback generation, сборка настоящего модуля; первая песня и «2010» подтверждаются **только прослушиванием HONOR 50**.

**Реальные Java-изменения:** `ExitCallsiteWitness.java` (ранняя инициализация, фактический framework helper, Stop restart, server recheck callback), `NativeOwnerControlPlane.java` (локальный ранний enable только по lease, 20с deadline, асинхронный server recheck), `CelikomOwnedRestartRequest.java` (mode/generation/nonce/commit), `CelikomRestartTrampolineActivity.java` (согласованная защита сохранённого host компонента), новая `CelikomModeBootstrapLease.java`. Изменён packer branch-lock только для v24025604. Добавлены отдельные JUnit/JVM и source tests, отдельный private CI. **Не изменены:** `CelikoFileInfoResponsePatcher`, Cipher, renderer, GOLDEN source-first gate, vendor XAPK, другие приложения.

**Проверка фактического helper:** обнаружено, что используемый на HONOR 50 A1-474 helper живёт в `ExitCallsiteWitness.onOwnFrameworkHelperCreated / performOwnFrameworkHelperRestart`, а не только в `CelikomRestartTrampolineActivity`. Добавлен явный mode/generation/TTL guard непосредственно в этот путь и отдельное CI-утверждение. Не выдавать защиту host DEX за достаточную.

**Отключённые устаревшие CI-контракты:** A1-470/472/474/477/478 неизменности `NativeOwnerControlPlane` или Start-only helper больше не подходят новой задаче. Вместо них A1-479 byte-for-byte проверка неизменности девяти GOLDEN аудио-классов, точная whitelist проверка всех изменённых source файлов, JVM lease и прежние независимые DTO/read/UI/ABI тесты. Это явное осознанное изменение тестовой стратегии, а не незаметное удаление ошибок.

**Критический остаточный риск:** перед ранним hook могут запуститься ContentProviders; даже при раннем `enabled=true` `grantForFileInfoResponse` не ждёт разрешения на main thread. Поэтому ни исходный код, ни успешная CI не доказывают мгновенно правильное аудио после первой песни. Проверить на HONOR 50.

**Diff:** `https://github.com/manufact-test/nomusic/compare/9e6a8368dc8958ba25e91a69d39a7fe65ea398b1...experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219`.

**APK SHA-256, CI run, signer и телефонная приёмка:** заполнять только после фактического результата. Нельзя ставить PASS заранее.

## Ежеверсионная запись (шаблон для новых APK)

```text
Версия / task:
База (commit / версия):
Новый commit / branch:
Что поменялось по файлам:
Что оставили без изменений:
Регрессии относительно GOLDEN:
JVM/static/source compile:
CI run / APK artifact URL:
APK SHA-256 / сертификат:
UPDATE_EXISTING или Fresh:
HONOR 50 Stop первые 3 песни:
HONOR 50 Start первые 3 песни:
«2010» первая/повторная загрузка:
Решение GO / NO-GO:
Точный rollback commit и список файлов:
```

## Сборка-кандидат 24025604 — контрольная запись

- **Заказана:** одна приватная подписанная APK `CELIKOM-A1-479-24025604-EARLY-STOP-START.apk`, UPDATE_EXISTING, только для владельца.
- **CI:** `.github/workflows/android-a1-479-early-mode-bootstrap-private.yml`, запуск из коммита с меткой `[build-only-a1-479]`.
- **Проверки:** исходные тесты и signing/manifest/build provenance обязаны завершиться до выдачи APK; телефонный звук не проверен до установки.
- **GitHub artifact, хеш и статус:** взять из *реально выполненного* run и `BUILD-PROVENANCE.json`/ `SHA256SUMS.txt`, не проставлять заранее.
- **Возврат к предыдущему коду:** `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1`. К аудио GOLDEN: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

## ФАКТИЧЕСКИ СОБРАННАЯ APK 24025604 — проверено 19.12.2026

- **Исходный коммит, вошедший в APK:** `d46c52eb596ace7f8b0ddcede789cf4580443a0a` (ветка `experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219`). Не путать с более поздними правками самого журнала: они в APK не входят.
- **GitHub Actions:** [run #50528025076](https://github.com/manufact-test/nomusic/actions/runs/50528025076), оба задания `validate-private-target-generators` и `build-and-deliver` завершены **success**.
- **Артефакт:** ID `17325534246`, `celikom-a1-479-24025604-early-mode-private`.
- **Точный файл APK:** `CELIKOM-A1-479-24025604-EARLY-STOP-START.apk`, 72 056 870 байт.
- **APK SHA-256:** `693e4e7e807e11ca9a6691d50982f9fe88210da1aca63cd8801946414c1c13fe`. Проверен повторным локальным хешированием файла из ZIP; совпал с `SHA256SUMS.txt` и `BUILD-PROVENANCE.json`.
- **Постоянный сертификат владельца SHA-256:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; CI проверил соответствие установленному ключу.
- **Режим установки:** только **UPDATE_EXISTING**; никакого удаления приложения, очистки данных, обновления других устройств или публикации.
- **Состав архива:** один APK + `SHA256SUMS.txt` + `BUILD-PROVENANCE.json` + русская инструкция.
- **CI результат:** signed APK/package/provenance PASS. **Android runtime NOT TESTED; HONOR 50 audio NOT TESTED.** Статус устройства и акустический GO не объявлять до пользовательской проверки.
- **Контрольный эксперимент на HONOR 50:** Stop → приложение перезапускается → первые три новые песни звучат оригиналом; Start → снова перезапуск → первые три песни звучат CELIKOM; «2010» первая и повторная загрузка; отсутствие тишины, случайных 403, сломанной очереди.
- **Откат по коду:** `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1` (предшествующий A1-478) или `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` (GOLDEN аудио). Для отката установленной версии обязателен безопасный update/migration с подходящим versionCode, без удаления данных.

## Итог приёмки 24025604 — 19.12.2026 (после установки на HONOR 50)

**РЕАЛЬНЫЙ РЕЗУЛЬТАТ: NO-GO.** Хозяин подтвердил, что переключение звука у Stop и Start остаётся медленным: после многих песен, а «2010» требует ещё нескольких дополнительных переключений и повторного возвращения. Наличие успешной CI-сборки не отменяет акустического провала.

**Что конкретно доказано:** Stop перевёл свежий MAIN pid `7684` в `STOP enabled=NO`; Start перевёл новый MAIN pid `8806` в `START`; ранний `EARLY_START_READY` и `SERVER_RECHECK VERIFIED` присутствуют **до и после старта приложения соответственно**. Режимы и перезапуски работают. Причина запаздывания не в одном лишь позднем включении флага.

**Неисправленный механизм:** некоторые `DTO_PATCH=APPLIED` не доходят до однозначно привязанного декодера; в новой диагностике есть `CIPHER_MARKER_INIT=AMBIGUOUS_PATCHED_TRACKS`, `JOIN_EXACT/KIND_UNKNOWN`, `JOIN_UNBOUND/KIND_CELIKOM`. Для «2010» источник отмечен `TARGET_2010=MULTIPLE_SESSIONS`, первый open `DEFERRED_ADMISSION_REJECTED` / `ORIGINAL_OPEN_RETURNED`, `SOURCE_REF_AT_EXPORT=WEAK_LOST`; прямой трековый ключ к `RESOLVE NOT_FOUND` не подтверждён.

**Запрет дальнейших бессистемных версий:** не делать 24025605 за счёт одних перезапусков, таймаутов, флагов, prefetch и массового очищения кеша. История A1-477/478/479 показывает, что источник/декодер и persistent cache/Yandex queue не принадлежат нынешнему режимному переключателю.

**Архив детального результата:** [A1-479-HONOR50-24025604-ACOUSTIC-NO-GO-20261219.md](A1-479-HONOR50-24025604-ACOUSTIC-NO-GO-20261219.md). Вся программа проверок, APK SHA256 и rollback SHA выше остаются неизменными. Никакой новой APK по этому отчёту не выпущено.

**Следующая ветка должна решать именно владение аудиоисточником в обоих режимах**, с точной связью TrackID + edition + queue + period + DataSource + decode и независимыми cache keys, а не переименовывать предыдущий эксперимент. Ранее предлагаемая архитектура собственного playback session в 24025604 **не была реализована**.

## Передача A1-480 следующему чату — документация, NO APK

- **Что сделано на этой передаче:** проанализирован подтверждённый акустический NO-GO v24025604, создан исполнимый документ A1-480, формализован обязательный журнал каждой будущей версии, уточнён запрет второго плеера; код Android, подписанные артефакты и версионные номера **НЕ изменены**.
- **Новый аудиофикс:** НЕ реализован. **Новая APK:** НЕТ. **Новый versionCode:** НЕ назначен.
- **Точный базовый установленный код:** `d46c52eb596ace7f8b0ddcede789cf4580443a0a` (v24025604); последующие docs-only коммиты в ветке не входят в ту APK.
- **Задача:** найти доказанную связь selected track/edition → current source/period → FileInfo/grant → DataSource/open/read → codec внутри единственного плеера Яндекса; выяснить причины STOP stale output и особенность «2010», только затем реализовать симметричный Stop/Start.
- **Ссылка:** [A1-480 handoff](A1-480-SINGLE-YANDEX-PLAYER-STOP-START-HANDOFF-20261219.md). Следующий чат сначала читает этот документ и ledger, затем работает в отдельной ветке.


## A1-480 — Android-загрузка: реализованная ветка до APK (NO APK, 19.12.2026)

**Статус:** только код и проверки, **APK не выпускалась**, новый versionCode **не назначен**. Stop/Start **не исправлены**; акустический GO невозможен без испытания на HONOR 50. Не выдавать результат этих UI-правок за исправленное аудио.

**Полная исходная база:** документированная HEAD A1-479 branch `experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219` commit `6827056e0b4d5e92d2874aa9c08c267739d6ccf8` (включает docs-only после сборки). **Исходный коммит реально установленной APK v24025604:** `d46c52eb596ace7f8b0ddcede789cf4580443a0a`; не смешивать. **GOLDEN:** v24025593 `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`, неизменен.

**Изолированная рабочая ветка:** `work/android-a1-480-upload-ui-and-single-player-20261219`. На этом checkpoint кодовый HEAD `060e23b1ae2abf7febd9622a3a74e1f0acc7d2e0`; последующие обновления этого журнала — отдельные коммиты документации. Сравнение: https://github.com/manufact-test/nomusic/compare/6827056e0b4d5e92d2874aa9c08c267739d6ccf8...060e23b1ae2abf7febd9622a3a74e1f0acc7d2e0.

**Точные изменения файлов (было → стало):**

- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeUploadDurationPolicy.java` — новый fail-closed Java policy: разрешать проверенный файл только с разницей длительности ≤1 500 мс (как desktop `extension/src/upload/mp3-duration.ts`), показывать оригинал/файл/причину блокировки, не отправлять непроверенный файл.
- `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeUploadDurationPolicyTest.java` — новые тесты на оба края допуска ±1,5 с и ошибочный / непроверенный звук.
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCustomerUpload.java` — **было:** SAF файл напрямую принимался до проверки локальной длительности, POST скрыт без прогресса, локальный hard limit 32 MiB; **стало:** ограниченная проверка MIME, числа аудиопотоков и длительности через `MediaExtractor` и fallback `MediaMetadataRetriever` на рабочем потоке, предварительное чтение с лимитом 30 MiB (совпадает с desktop), этапы progress/checking, progress/transfer, progress/server_wait. Сетевой сервер остаётся решающим арбитром, сканирование никогда не запускает музыку.
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java` — сохранены исходные customerUpload overloads и owner epoch/auth/signed grant; добавлен дополнительный callback прогресса только для текущего owner/song, добавлена прозрачная категория invalid_audio.
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java` — **было:** чекбокс прав требовался до диалога выбора файла и смена чекбокса сбрасывала файл; сообщение о проверке длительности/первом прогрессе и прогресс POST отсутствовали; встроенная Android форма показывала ненужное пояснение «Новые версии публикуются…», автоматические переносы с дефисами; **стало:** нативный выбор → предварительная проверка и красное/зелёное сообщение о файле → права проверяются только при окончательном submit → видимый прогресс реальной отправки и ожидания сервера → `pending` только после успешного ответа, иначе явная ошибка. Только из мобильной копии HTML удалено лишнее вступление, упрощена подсказка выбора файла и запрещён навязанный auto-hyphenation; desktop-файлы не затронуты. При выборе и отправке сохранены selected song / exact publisher ID, owner epoch и действующая серверная проверка.
- `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs` — дополнительные регрессии порядка прав, обеих полос прогресса, HTML и JavaScript syntax; имитация нового checkingFile.
- `.github/workflows/android-a1-480-upload-preflight-check.yml` — независимый workflow **только проверки, без APK**, Java/JVM и DOM + проверка защищённого GOLDEN кода.

**Намеренно не тронуты:** Yandex player / MediaSession / очередь / кэш / авторизация / privacy/data, серверный endpoint/модерация, настольное расширение, GOLDEN `CelikoFileInfoResponsePatcher`, `CelikoCipherPassthrough`, источник/декодер, Start/Stop и старые workflows сборки.

**Проверки:** GitHub Actions run https://github.com/manufact-test/nomusic/actions/runs/50531788090, source commit `a04010a8681fd3a7c2ea92d33a06f91ed59a0b0b`: **success** (JVM тест политики длительности, существующий Node test панели, компиляция `NativeCustomerUpload` по Android API 35, protected GOLDEN paths). Более поздние изменения в Node тесте, copy/типографике и сообщениях требуют новой проверки; **полный Android packer APK / телефон НЕ проверялись**. Ветка позже HEAD обновлена документацией. Нет CI signer / APK SHA256 / artifact, потому что нет APK. Риски: потенциальные Android SAF-провайдеры с неполной MediaExtractor metadata; UI-перерисовки и очередность файлов; реальный UX проверяется только на HONOR 50.

**Stop/Start (NO-GO исследования, пока NO APK):** `ModeTransitionSourceReadWitness` подтверждает только URI/weak-source + факт positive-read, но **не** строгую пару publisher Track ID + edition + selected Period + actual decoder. `UNKNOWN` открытие нельзя выдавать за ORIGINAL, patched DTO нельзя выдавать за звук. Read-only signed field generator `a1_private_current_mediaitem_source_target.py` удостоверяет отдельные MediaItem/Period поля, но не полный причинный join. Без доказанной точной границы current-source изменение запрещено. Приоритет следующего этапа: точные выбранные period/source/cache-key/first-read свидетельства на pinned XAPK и устройстве; затем симметричный Stop/Start в одном Yandex-плеере либо строгий technical NO-GO.

**Rollback:** поскольку **нет APK**, установленное v24025604 и данные пользователя не затронуты. Для отката исходников этой ветки — взять неизменный `d46c52eb596ace7f8b0ddcede789cf4580443a0a` как точный installed baseline или `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` для GOLDEN; копировать нужную полную сборочную цепочку и собирать подписанную owner UPDATE_EXISTING только с versionCode выше установленного. Никакого uninstall / downgrade / clear data.



## A1-480 продолжение — cache-key исследование, сборочная диагностика (19.12.2026)

**Предварительный кандидат:** `v24025605` — только *зарезервирован для возможной единой Stop+Start APK*. **Сейчас APK НЕТ, versionCode внутри собранного APK НЕ изменён.** Нельзя считать 24025605 выпущенным. Установленный на HONOR 50 `v24025604` source commit `d46c52eb596ace7f8b0ddcede789cf4580443a0a`. База кода рабочей ветки `6827056e0b4d5e92d2874aa9c08c267739d6ccf8`; protected GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

**Причина продолжения:** установленная APK уже перезапускает MAIN и выполняет раннее Start. Устаревшие audio bytes вероятно читаются из mode-unspecific Yandex cache / неактуального DataSpec. Это **гипотеза**, пока не подтверждены cache-key и first open текущей песни. Снимать edition/period gate или очищать кеш запрещено.

**Новые файлы и прямые изменения:**
- `android/native-yandex-hooklab/ci/a1_480_uc2_exact_cache_key_boundary.py` — новый только read-only приватный DEX-анализ подписанного publisher XAPK: проверяет уникальное поле `UC2 DataSpec`, число чтений его String-кандидата, конструктор и классы-потребители; имена полей/контент/URL наружу не пишет, не устанавливает runtime hooks.
- `android/native-yandex-hooklab/ci/test_a1_480_combined_source_contract.py` — новый независимый A1-480 gate: защищённые GOLDEN Java byte-for-byte, основной audio source неизменен от baseline, только перечисленные изменённые Android UI/CI файлы. **Важно:** исторический `test_a1_479_mode_bootstrap_contract.py` использовал whitelist только A1-479 и не должен применяться ко всем новым файлам.
- `.github/workflows/android-a1-480-upload-native-compile-only.yml` — полная компиляция только после генерации ephemeral publisher ABI; перед ней read-only UC2 audit. Перенос аудита после установки pinned `aapt`/`apksigner`, иначе signed verifier даёт `ANDROID_SDK_TOOLS_UNAVAILABLE` (ошибка конфигурации CI, не аудио).
- `.github/workflows/android-a1-480-fast-java-compile-no-apk.yml` — **удалён**: старый быстрый CI не генерировал приватный `PrivateMediaItemSessionProducerTarget.java` и закономерно не мог скомпилировать `ExitCallsiteWitness`; такой CI был ложным красным.
- Сохранены предшествующие файлы мобильной загрузки версии (перечислены выше), **GOLDEN и ранний Stop/Start source не тронуты**.

**Известные workflow результаты до этого checkpoint:** `50532720721` UI upload PASS; `50532720846` compile FAIL из-за отсутствующего сгенерированного приватного класса в неправильном «fast compile»; `50532720766` FAIL из-за исторического narrow A1-479 whitelist; `50534319667` FAIL из-за порядка запуска signed-audit до установки Android SDK tools. Эти сборки не создавали APK и не связаны с телефоном.

**Дальнейший gate:** получить позитивный результат signed DataSpec cache-key analysis и полный native source compile, затем доказать, что mode-specific key соответствует *реальному* `CacheDataSource` в одном плеере. Отрицательный или неуникальный результат — жёсткий NO-GO для изменений ключа. Только после этого возможны симметричный Stop+Start cache-key isolation, тесты, единая owner-signed private APK. Секреты, данные пользователя и cached content не очищать.

**Rollback:** исходный код `v24025604` коммит `d46c52eb596ace7f8b0ddcede789cf4580443a0a`, защищённый GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Данная работа не генерировала APK, установленный телефон и его данные не изменились; будущий аварийный owner UPDATE_EXISTING обязан иметь signer предыдущей версии и новый повышенный versionCode, никакого uninstall/clear data.


## v24025605 — ПЛАН объединённой APK (A1-480, 19.12.2026)

**Это НЕ выпуск APK:** этап `ПЛАН / SOURCE CANDIDATE`, build artifact/sha/signer пока отсутствуют. Пользовательский HONOR 50 по-прежнему содержит v24025604, build source `d46c52eb596ace7f8b0ddcede789cf4580443a0a`. База новой ветки `6827056e0b4d5e92d2874aa9c08c267739d6ccf8`; защищённая принятая GOLDEN v24025593 исходник `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Рабочая ветка `work/android-a1-480-upload-ui-and-single-player-20261219`, текущий *source candidate* до записи этого журнала `aedfcbdb4995d7b194a35c2ca29c0cedbd3758e6`; любые последующие commit обновляют candidate. В `BUILD-PROVENANCE.json` после успешной сборки должен быть записан **ровно фактический** source commit, не поздний HEAD. **Выпуск — только одна комбинированная owner-signed UPDATE_EXISTING APK**, тот же сертификат и без потери данных, без публичного релиза.

**Гипотеза:** старый оригинальный или CELIKOM аудиоконтент использует прежний persistent cache key даже после корректного симметричного process restart; разделение mode-specific `CacheKeyFactory` для **exact signed FileInfo аудио-URL** может устранить stale audio. Доказаны 2 приватные подписанные `(LUC2;)Ljava/lang/String;` factory implementations в pinned Yandex Music XAPK, подтверждены 1 String DataSpec key, 23 чтения, 2 соответствующих fallback factory shapes и вызовы интерфейса при `DataSpec.open`. **Не доказан реальный акустический результат и join всего decoder**, поэтому телефон после APK — обязательный GO/NO-GO. Всегда возвращаем *original* cache key при неопознанном URI, меняющемся поколении, невалидной подписи или неизвестном треке; никакого переопределения нераспознанного audio и маскировки ошибки оригинала.

**Полный набор файлов новой версии («было → стало»):**

1. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java` — **было** A1-479 ранний bootstrap плюс signed FileInfo/Cipher GOLDEN, без разных режимных cache keys; **стало** добавлен защитный `installA1480ExactAudioCacheKeyFactory()`, подписанный target resolution двух методов, оригинальный `chain.proceed()` вызывается ровно один раз, результат только для точного URL оборачивается отдельным ключом mode, состояние STOP/START на собственной owner epoch/generation, соответствующий bounded event `A1_480_MODE_CACHE_KEY`; при успешном CELIKOM DTO patch + epoch recheck регистрируется именно `grant.audioUrl` как START, при STOP original FileInfo response без grant, после прежнего DTO restore и точного publisher request регистрируются исходные URL, не меняя DTO; `ownerManualStopped` и `ownerNextTrackIntentGeneration` стали `volatile`. **Никаких прямых изменений vendor disk cache, декодера, реального Player, MediaSession или UI Яндекса**.
2. `.../NativeModeAudioCacheKeyScope.java` — новый bounded registry исключительно для аудио с SHA256 digests, exact numeric publisher Track ID, CELIKOM signed resource ID, original CDN URL, сроком 120 с и cap 64; START/STOP separate deterministic cache namespace; иначе оригинальный результат.
3. `.../NativeFileInfoUrlCapture.java` — новый bounded read-only fail-open FileInfo DTO URL-list extractor (без записи полей, глубина 4, cap 16).
4. `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeModeAudioCacheKeyScopeTest.java` — pure JVM: симметричный Stop/Start ключ, повторный вход, stale owner epoch, смена ресурса, отсутствие подписанной версии, некорректный ID и expire.
5. `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeFileInfoUrlCaptureTest.java` — pure JVM: signed-original DTO nested/cyclic, invalid audio URLs.
6. `android/native-yandex-hooklab/ci/a1_480_uc2_exact_cache_key_boundary.py` — read-only publisher signed 2025 XAPK DEX: уникальное UC2 String поле, конструктор, все factory кандидатные shapes, xref to data open; ни сырые vendor names/URLs, ни данные не экспортируются.
7. `android/native-yandex-hooklab/ci/a1_480_private_exact_cache_factory_target.py` — точная генерация **эпhemeral private** `PrivateA1480CacheKeyFactoryTarget.java` в изолированном GitHub Actions runner только из pinned SHA XAPK; 2 строго проверенных target shapes; нет приватного исходника в Git, без будущих guessed obfuscated ABI.
8. `android/native-yandex-hooklab/ci/test_a1_480_combined_source_contract.py` — guard для отдельного A1-480 полного diff, поимённый список изменённых файлов, защищённый GOLDEN byte exact, неизменный A1-479 bootstrap; не упрощать при падениях.
9. `.github/workflows/android-a1-480-signed-cache-audit-only.yml` — отдельная private signed статическая проверка + private target Java compile, **нет APK**.
10. `.github/workflows/android-a1-480-upload-native-compile-only.yml` — полный Android source compile + тот же приватный target generator, **нет APK**; старый false narrow A1-479 allowlist заменён на A1-480.
11. `.github/workflows/android-a1-480-combined-stop-start-private.yml` — **новый** шаблон единой production-like private signed `v24025605` owner-test APK, точный Yandex XAPK+signer+version, source-private generated target упаковка и проверка, независимые Start/Stop+UI gates, host DEX и исходный packer; только push commit `[build-only-a1-480]` либо workflow dispatch может вызвать private build, никакого public release.
12. Android upload исправления и тесты перечислены в предыдущем разделе: `NativeCelikomWebPanel.java`, `NativeCustomerUpload.java`, `NativeOwnerControlPlane.java`, `NativeUploadDurationPolicy.java`, `NativeUploadDurationPolicyTest.java`, `webpanel-current-song.test.mjs`, `.github/workflows/android-a1-480-upload-preflight-check.yml`. Они входят в **ту же** APK.
13. `.github/workflows/android-a1-480-fast-java-compile-no-apk.yml` — удалён после доказанной некорректной отсутствующей private target генерации; НЕ релизный инструмент.
14. Все изменения документации: этот ledger, `A1-480-SOURCE-BOUNDARY-TECHNICAL-NO-GO-20261219.md` и передаточный handoff; GOLDEN, backend, server, desktop, vendor XAPK/подписи, Yandex package остаются нетронутыми.

**Verified CI до текущей записи:** issuer signed cache audit `50534587836` PASS; generator signature and Java `50535193308` PASS; UI upload `50535461740` PASS; prior native full source `50535283850` PASS на ревизии без текущего audio hook. ПОЛНАЯ native source compile финального hook / single owner-signed APK / реальные первые песни HONOR 50 **не приняты** до отдельных финальных run результатов. Любая красная сборка требует исправления и нового полного source SHA; не подменять её старой успешной. Акустический результат **UNKNOWN**, GO пока не ставить.

**Реальный rollback всей версии:** вернуть исходники и workflows exact installed v24025604 `d46c52eb596ace7f8b0ddcede789cf4580443a0a` (включая подписанный pinned publisher XAPK, собственный host DEX/trampoline, Keystore), либо исходный GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` для безусловного аудио; **исходный versionCode понижать нельзя**, для обновления поверх установленного устройства понадобится НОВЫЙ повышенный versionCode с **тем же** owner signer, `UPDATE_EXISTING`. Никакого uninstall / clear data / blanket vendor cache wipe. В момент создания APK ДОПОЛНИТЬ здесь **фактический** commit, artifact ID, SHA256 APK, issuer cert SHA256, exact filename, CI URL, набор tests и незавершённых проверок. После телефона отдельно записать вердикт Start, Stop, первые 3 трека, «2010», seek/repeat, очередь, оригинал, тишину.


### v24025605 — owner-authorized private build trigger, не выдавать за акустический GO

Комбинированная A1-480 validation CI на `aedfcbdb4995d7b194a35c2ca29c0cedbd3758e6`, run `50535681446`: SUCCESS. UI CI run `50535681441`: SUCCESS. Issuer-pinned generated `PrivateA1480CacheKeyFactoryTarget.java` audit run `50535193308`: SUCCESS. Предыдущий standalone native compile run и build-only validations остаются независимо от реальной APK; производственный A1-480 workflow сам должен сгенерировать ephemeral private targets и скомпилировать в одной упаковке. **Commit этой записи (с маркером) запускает сборку, но ещё не подтверждает её успех; после результата обязательно внести exact source_commit и APK SHA256.**

**Файл APK запланирован:** `CELIKOM-A1-480-24025605-SIGNED-CACHE-STOP-START-UPLOAD.apk`. Состав: Stop/Start через оригинальный Yandex player (A1-479 verified process restart + новый ограниченный cache-key результата), mobile upload UI с проверкой длительности/прав и двумя прогрессами. **Owner-only `UPDATE_EXISTING`**, все предыдущие установки и данные сохраняются. **Не используй apk от другого commit; не обновляй описание после build задним числом.**


### v24025605 — внутренний RC, НЕ ОТДАВАТЬ ПОЛЬЗОВАТЕЛЮ

**Важно:** ранее запущенный owner-private workflow run `50535794132` был зафиксирован source commit `af06b08215e91de8018bf029c35f56ac968b1af6` ещё до дополнительного idempotence/STOP-UI-race исправления. Этот артефакт **считается SUPERSEDED/NO DELIVERY, даже если подписанный APK успешно скомпилируется**. Не передавать владельцу v24025605. История остаётся в Actions с точным исходным SHA/файлом; после завершения записать фактический APK SHA либо ошибку. Не делать тихой перезаписи под тем же номером.

### v24025606 — единственный окончательный кандидат для владельца (A1-480)

**Ожидаемая APK:** `CELIKOM-A1-480-24025606-SIGNED-CACHE-STOP-START-UPLOAD.apk`. Основа — весь набор A1-480 v24025605 выше **плюс**:
- `NativeModeAudioCacheKeyScope.java`: `scopedKey()` теперь возвращает уже помеченный `celikom-a1-mode-cache-v1-...` ключ без повторного SHA256 — два вложенных подписанных key-factory метода не могут создать два разных ключа для одного ресурса.
- `NativeModeAudioCacheKeyScopeTest.java`: два новых JVM assertions на повторный Stop и Start ключ и nested factories.
- `ExitCallsiteWitness.java`: для **Stop** регистрация исходного FileInfo URL теперь требует `ownerManualStopped && eligible && playbackRecent`, то есть подтверждённый playback FileInfo request/2xx/trackID, **но не зависит от возможного запаздывающего UI-коррелятора `recent`**. В критических первых песнях нельзя ждать загрузки UI. Оригинальная обработка FileInfo/декодер не изменена.
- `test_a1_480_combined_source_contract.py`: гарантирует неизменность protected GOLDEN и отдельный проверенный guard Stop provenance.
- `.github/workflows/android-a1-480-combined-stop-start-private.yml`: bumped versionCode/output filename/provenance from 24025605 to **24025606**; единственная owner-delivery APK после проверок.

**Финальная v24025606 ещё не выпущена, не установлена, не имеет SHA256 или подтверждённого звука.** Исторический v24025605 RC нельзя установить и тестировать вместо неё. Риски: если exact URL не дойдёт до cache factory (redirect/disk hit), исходный key останется без изменений; unknown audio возвращает оригинальный ключ. Настольное расширение и сервер не менялись. Вся система на HONOR 50 проверяется как новая экспериментальная единая сборка (Stop/Start, 2010, первые треки, upload).

**Rollback:** исходный установленный v24025604 `d46c52eb596ace7f8b0ddcede789cf4580443a0a`, GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`; после установки новой версии восстановление возможно только новым UPDATE_EXISTING с тем же owner signer и **большим** versionCode, никогда через удаление данных.


### v24025606 — подтверждённый trigger private owner build (ожидается результат)

Подтверждённая предварительная A1-480 validation CI `50536248413` **SUCCESS**: A1-480 исходный diff и сохранность GOLDEN, Java mode lease/Stop DTO, UI DOM, исходные guard tests. Обновлённая UI/preflight regression на source `d3ab096a11f16b31c64917dd4e2378ead63b6278` `50536177043` **SUCCESS** (включает idempotence nested factory и новое Stop audio-only provenance). Полная Android compile предыдущей версии hooks `50535461749` **SUCCESS** с подписанными ephemeral source targets. Следующее верифицированное действие: собрать **одну финальную приватную signed UPDATE_EXISTING APK 24025606**, без установки на телефон и без публикации продукта. `[build-only-a1-480]` в commit этой записи — точный build authorization; обязательный GitHub `BUILD-PROVENANCE.json` захватит source SHA и signer. До успешного `build-and-deliver` артефакт **не существует**.


### A1-480 — точный guard упаковщика v24025606 и повторный build

**Исторический run `50535794132` (v24025605): FAILURE, APK НЕТ.** Все Java/XAPK/CI тесты до шага упаковки прошли, упаковщик отверг неподписанную правилами новую ветку с сообщением `A1_463_EXPERIMENT_BRANCH_BUILD_ONLY_VERSION_AND_UPDATE_REQUIRED`. Он **не создавал артефакт**, signer и телефон не затронуты. Последовавший `50536327793` (v24025606 со старым упаковщиком) тоже не должен использоваться — запускается из source `b55dd91c3cf7d860ff230ac0c2480b0f330cb98d` до guard изменения.

**Новые точные изменения:** `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py` — дополнение ИСКЛЮЧИТЕЛЬНО пары `(work/android-a1-480-upload-ui-and-single-player-20261219, 24025606)` в существующий allowlist `CELIKOM_A1_RESTART_TRIAL`. Сохранены и не ослаблены: `GITHUB_REPOSITORY`, `CELIKOM_A1_BUILD_ONLY=1`, монотонный код версии, `CELIKOM_A1_ALLOW_FRESH_INSTALL=0`, pinned подписанный Yandex XAPK, owner persistent signing + match installed SHA. `android/native-yandex-hooklab/ci/test_a1_480_combined_source_contract.py` — добавлены exact assertions и whitelist для этого упаковщика, тест на отсутствие `(A1_480_RESTART_BRANCH, 24025605)`. Ни один другой эксперимент в allowlist не менялся.

**Следующий owner-only build v24025606** должен использовать именно source commit, содержащий эти проверки, и проверить signed `UPDATE_EXISTING` перед артефактом. Новый SHA/signature/artifact/CI URL записать только после успешной упаковки. Этот журнал и README являются источником truth для возврата к exact installed `d46c52eb596ace7f8b0ddcede789cf4580443a0a`, GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Не ставить прежнюю v24025605.



### v24025606 — СБОРКА УСПЕШНА, PRIVATELY SIGNED UPDATE_EXISTING, HONOR 50 НЕ ПРОВЕРЕН (19.12.2026)

**Фактический результат, не план:** GitHub Actions **SUCCESS**, workflow `CELIKOM A1-480 single-player scoped-cache symmetric Stop/Start + upload signed UPDATE v24025606`, run **50536499441**, https://github.com/manufact-test/nomusic/actions/runs/50536499441. В нём `validate-private-target-generators=SUCCESS` и `build-and-deliver=SUCCESS`. Исходный HEAD, захваченный GitHub Actions для этой APK: `be6cc6dce0892acc8a96a43faab969100c956c49`. Изменения, включённые в APK, сравнить с исходной installed v24025604 `d46c52eb596ace7f8b0ddcede789cf4580443a0a`: https://github.com/manufact-test/nomusic/compare/d46c52eb596ace7f8b0ddcede789cf4580443a0a...be6cc6dce0892acc8a96a43faab969100c956c49 . Все отдельные имена и механизмы изменённых файлов приведены выше в двух разделах v24025605 candidate + v24025606 delta + упаковщик: `ExitCallsiteWitness.java`, `NativeModeAudioCacheKeyScope.java`, `NativeFileInfoUrlCapture.java`, `NativeOwnerControlPlane.java`, `NativeCelikomWebPanel.java`, `NativeCustomerUpload.java`, `NativeUploadDurationPolicy.java`, их JVM/JS/Python CI тесты, `a1_480_private_exact_cache_factory_target.py`, `a1_480_uc2_exact_cache_key_boundary.py`, `owner_2025_lspatch2_namespaced_clone_arm13.py`, private workflows. Protected GOLDEN v24025593 source `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` неизменен.

**Приватная APK:**
- GitHub Actions artifact: `celikom-a1-480-24025606-combined-mode-cache-private`, artifact **17329127450**, ссылка: https://github.com/manufact-test/nomusic/actions/runs/50536499441/artifacts/17329127450 . Архив содержит APK, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`, `README-A1-405-RU.txt`. Доступно только авторизованным участникам приватного репозитория.
- Точное имя APK в архиве: `CELIKOM-A1-480-24025606-SIGNED-CACHE-STOP-START-UPLOAD.apk`. `versionCode=24025606`, package `pro.celikom.yandex.nativeclonelab`.
- **SHA-256 именно APK:** `80c6f39df36713790af765ea9d13d538af5d0942ea7ecae1641c1b67f4ef6df6`. Размер APK **72 069 158 байт**. Не путать с SHA-256 zip artifact `ae2b8a20aeb6269a388a73c836cec11925b8f5d11d65e0197f19ccf0253fd20a`.
- **Owner signing certificate SHA-256:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Совпадение с установленным signer подтверждено и `apksigner verify --verbose` PASS. `owner_apk_signer_provenance=PERSISTENT_OWNER_SIGNER`, `install_mode=UPDATE_EXISTING`, `owner_apk_fresh_install_authorized=false`, `binary_published=false`.
- Проверено: signed pinned Yandex publisher XAPK, 16 split, exact private `CacheKeyFactory` generated targets, полная компиляция модуля, JVM/JS/Python regression, сохранность protected GOLDEN paths, signed host trampoline DEX, один APK в archive, верификация сертификата и неизменного package/signing. Отдельная source compile `50535461749` SUCCESS. Запуск приложения и **реальное звучание на HONOR 50 НЕ ТЕСТИРОВАЛИСЬ**; текущая акустическая оценка `PENDING_OWNER_TEST`, НЕ `GO`.
- Приватная v24025605 ранее завершилась `FAILURE` ещё до создания APK, не является релизом, не использовать/не переименовывать.

**Проверка владельцем после установки:** только поверх существующей v24025604, без удаления и очистки: (1) убедиться, что запускается главное меню Яндекса и обычная музыка; (2) нажать Stop, проверить **первые три** песни и отдельно «2010»: оригинал Яндекса должен звучать уже в первой песне после предусмотренного restart, без 5–15 переключений; (3) Start, **первые три** песни и «2010»: только одобренная подмена; (4) повторить Stop→Start→Stop, повторы/перемотку/очередь/авторизацию; (5) загрузить неправильный по длительности MP3/M4A — увидеть блокирующую ошибку, правильный файл — зелёную готовность, затем галочка, upload progress, серверное «на проверке»; диагностический TXT приложить независимо от результата. При тишине, вылете или неверном источнике — **NO-GO**, архив не считать акустически принятой версией.

**Точный откат без потери данных:** не пытаться понизить Android versionCode установкой старого APK. Воспроизвести код из `d46c52eb596ace7f8b0ddcede789cf4580443a0a` (или GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` для восстановления принятого audio), выпустить **новую** приватную APK с `versionCode>24025606`, тем же постоянным owner cert и `UPDATE_EXISTING`. Устанавливать поверх, не выполнять uninstall/clear storage/cache reset. При отказе Android сохранить диагностику и не удалять приложение. Для кода текущего экспериментального кандидата использовать полный `be6cc6dce0892acc8a96a43faab969100c956c49`, а не последующие коммиты документации.


### v24025606 — HONOR 50 реальное тестирование, ЧАСТИЧНЫЙ АКУСТИЧЕСКИЙ GO / «2010» NO-GO (A1-480)

**Исходная диагностика пользователя:** `CELIKOM-A1-Diagnostics-1797713486855.txt` (3581 строк, полный сырой файл в чате, не добавлять публично в репозиторий). **Итог по фактическому звуку сообщён владельцем, а не измерен автоматическим аудиотестом:** после Stop первая следующая проверенная песня и остальные известные ему песни звучали оригиналом, **кроме «2010»**: при первом заходе неправильный источник; после нескольких переходов между уже исправными песнями и возврата «2010» тоже стала звучать как оригинал. После Start следующая проверенная песня и «2010» заработали сразу. Пользователь знает достоверные варианты лишь для четырёх песен, поэтому **нет подтверждения для всего каталога**. Не считать общий акустический GO; частичный прогресс относительно A1-479.

**Разбор файла, без подмены причинных связей:**
- `CELIKOM_MODE_SWITCH`: подтверждён Stop процесса `pid=5959→7091` с `PROCESS_MODE_LOADED mode=STOP enabled=NO intent_generation=3`, затем Start `pid=7091→8089` с `PROCESS_MODE_LOADED mode=START intent_generation=4`, `OWNER_BOOTSTRAP EARLY_START_READY`, `SERVER_RECHECK VERIFIED`. Флаговый/перезапускной механизм корректен.
- В текущем mainline-процессе Start зарегистрированы два issuer-attested factory hooks (`A1_480_MODE_CACHE_KEY SIGNED_FACTORY_HOOK TWO_REGISTERED`) и **12** событий `START_SCOPED`; CELIKOM `DTO_PATCH APPLIED`, `CIPHER_PASSTHROUGH FIRST`, `CODEC_START`, `AUDIOTRACK_PLAY`. Эти подтверждения не доказывают, что конкретный пользовательский выбор «2010» каждый раз входил в текущий аудио-декодер.
- `STOP_SCOPED` в этом exported файле не встретился; **важно**: полная mainline-префикс/хвост относится к последнему процессу **Start**, а Stop представлен лишь коротким ранее сохранённым `MODE_SWITCH` и durable `SOURCE_READ` boundary. Отсутствие `STOP_SCOPED` здесь **НЕ доказывает**, что Stop-factory не сработал, нужна отдельная диагностика, сохранённая пока Stop активен.
- `TARGET_2010=ONE_SESSION`; `SOURCE_REF_AT_EXPORT=WEAK_LOST`; в единственном read-only probe `CURRENT_GATE=...NO_ISSUER_EDITION`, `PUBLISHER_PERIOD_GATE=MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT`, `PUBLISHER_ITEM_GATE=...NO_ISSUER_EDITION`, `ARM_GATE=DEFERRED_ADMISSION_REJECTED`, `OUTCOME=ORIGINAL_OPEN_RETURNED`. **Это итог read-only source probe, экспортированного уже из Start-процесса; нельзя на его основании утверждать, что именно на первом Stop-проигрывании «2010» проигрывался такой же source.** Exact current publisher edition/selected Period/read-to-decoder join отсутствует.
- Один `MAINLINE_PLAYBACK_TRACE corr=A5FF3E8C380C44ED` шесть раз получил `RESOLVE NOT_FOUND`, без `DTO_PATCH`, без bound `CODEC_START`, при этом ещё ряд корреляций успешно получил `DTO_PATCH`. **Нельзя отождествлять A5FF с «2010»: числовой issuer Track ID и выбранная edition не связаны в этом диагностическом экспорте.** `NOT_FOUND` не доказывает серверную неисправность самой «2010».
- Повторные `STRICT_JOIN_UNAVAILABLE`, `STRICT_JOIN_STALE`, `NO_EXACT_PRODUCER_WITNESS`, `KIND_UNKNOWN`, `JOIN_UNBOUND`, 2 `AMBIGUOUS_PATCHED_TRACKS` показывают, что strict FileInfo→selected Period→read correlation ещё слабый и потенциально затрагивает больше одного трека. Не снимать безопасные gates.
- Качество сохранения mainline текущего процесса: `TAIL_DROPPED_EVENTS_0`, `TRUNCATED_EVENTS_0` (нет потерь его хвоста), но прошлые перезапущенные процессы представлены только отдельным кратким retained журналом. Полной Stop-аудиотрассы здесь нет.

**Решение по следующей APK:** намеренно **НЕ выпускать новую v24025607 только ради увеличения таймаута, повторного restart или ослабления guard** — полученные симптомы указывают не на косметическую правку; v24025606 остаётся установленной тестовой версией. Никаких изменений аудио-кода / установленного телефона после этого отчёта. Нужна воспроизводимая пара отдельных файлов **сохранить диагностику в режиме Stop ДО нажания Start**, затем отдельно **в Start**, с последовательностью одного контрольного трека и «2010», без очистки кэша. В Stop-файле проверить `STOP_SCOPED` и точное current selected media/Period; в Start-файле сравнить этот же трек. Требуется явное publisher Track ID / edition / current read, не prefetch. Только после доказанного causal join возможно корректное точечное исправление и новая одна owner-signed UPDATE_EXISTING APK.

**Rollback:** v24025606 source `be6cc6dce0892acc8a96a43faab969100c956c49`, installed predecessor v24025604 `d46c52eb596ace7f8b0ddcede789cf4580443a0a`, GOLDEN v24025593 `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Данные не удалять; восстановление только новым повышенным versionCode с прежним owner signing certificate и `UPDATE_EXISTING`. До новой проверки не переименовывать акустический partial GO в успешный релиз.


### v24025606 / HONOR 50 — три независимых режима (1797714069597 → 1797714124873 → 1797714184482)

**Новых APK нет.** Дополнительный акустический тест пользователя: исходный START, после Stop первая выбранная «2010» и две соседние дают оригинал, после Start снова с первой выбранной «2010» и две соседние дают CELIKOM. Этот конкретный цикл **PASS**, предыдущий неповторяющийся сбой первого Stop/«2010» не снят. В файле STOP `STOP_SCOPED=12`, `DTO_PATCH=0`, `PREFETCH OWNER_DISABLED=48`; в обоих START `START_SCOPED=12`, `DTO_PATCH=10`. Mainline session не потеряла ни одного tail event ни в одном из трёх файлов; `TARGET_2010=NO_EXACT_TARGET_ID` остаётся, точный current selected edition→read не доказан. Не считать `RESOLVE NOT_FOUND` относящимся к «2010» без точного числа. Полный разбор и имя каждого оригинального файла: `docs/android/A1-480-HONOR50-THREE-CAPTURE-STOP-START-2010-20261219.md`.

**Новый UI-баг для следующей сборки:** кнопка «Сохранить диагностику» пропадает при повторном открытии панели, несмотря на `DIAGNOSTIC_UI BUTTON ATTACHED`. Гипотеза обнаружена в конкурирующем UI `admin` callback + signed-state и 60-second scoped admin cache, 1800 ms timeout; потребуется исправление без ослабления серверного права экспорта. Добавлен как п.4 в `A1-480-POST-TEST-UPLOAD-UI-FOLLOWUPS-20261219.md`. Код/подпись/данные установленной v24025606 неизменны. Rollback: source `be6cc6dce0892acc8a96a43faab969100c956c49` или baseline `d46c52eb596ace7f8b0ddcede789cf4580443a0a`, новая owner-signed версия `>24025606`, `UPDATE_EXISTING` без удаления данных.


## A1-481 — ПЛАН СЛЕДУЮЩЕЙ СБОРКИ, ЕЩЁ НЕТ APK (20.12.2026)

**Статус:** только ДЗ и документация, **NO APK**, source code / audio behavior пока **НЕ изменены**. Пользователь разрешил следующему чату реализовать **в одной новой owner-private `UPDATE_EXISTING` APK** пять UI-фиксов + узкий read-only Stop/Start diagnostic, потом вернуться к отдельно найденным крупным проблемам. **Планируемый** `versionCode=24025607` только после проверки, что его ещё не использовали; никакого обещания о создании готового APK в этом чате. Новая рабочая ветка должна начинаться от HEAD `work/android-a1-480-upload-ui-and-single-player-20261219` на момент начала работ. Документационный baseline этого checkpoint перед записью журнала: `86dca43d38404df4609cf1ea6430a028a8d1f1de`; исходный **APK v24025606** base immutable `be6cc6dce0892acc8a96a43faab969100c956c49`. Protected GOLDEN v24025593: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

**Основное исполнимое ДЗ:** `docs/android/A1-481-COMBINED-UI-FORENSIC-STOP-START-HANDOFF-20261220.md`; требуемая спецификация всех дефектов `docs/android/A1-480-POST-TEST-UPLOAD-UI-FOLLOWUPS-20261219.md`; проверенные звук/логи START STOP START `docs/android/A1-480-HONOR50-THREE-CAPTURE-STOP-START-2010-20261219.md`. Исторические A1-480 docs сохранены; старые утверждения о NO-GO относятся к старым версиям.

**Реальные (теперь задокументированные) UI дефекты — ВСЕ пять обязательны в следующей APK:**

1. `NativeCelikomWebPanel.java` / `MOBILE_CSS`: длинные имена MP3/M4A с `_` обрезаются после «Файл проверен» → узкий `overflow-wrap:anywhere` на `[data-file-name]`, нормальный русский перенос и отсутствие обрезки.
2. `NativeCelikomWebPanel.java` / `ORIGINAL_HTML`: чекбокс прав на файл занимает три строки → короткий текст «Подтверждаю права на этот аудиофайл.», около двух строк; сохранять explicit checked before final POST, но **не** до выбора файла.
3. `NativeCelikomWebPanel.java` / `NATIVE_JS.renderCurrentSong`: кнопки «Загрузить версию» и «Предложить песню» становятся disabled после `pending/approved` → сделать кнопки **открываемыми для просмотра статуса** при доступном треке; внутри показать зелёный статус pending/approved, формы повторной отправки скрыть и отправку **не разрешать**.
4. `NativeCelikomWebPanel.java`: «Сохранить диагностику» иногда пропадает → убрать гонку `admin false`, late `auth/me`, TTL 60сек и `auth:signed_in`, сохранив server-verified session-scoped owner право **и** live check на `exportDiagnostics()`. Добавить role-display UI test, не показывать кнопку неавторизованным.
5. `NativeCurrentSong.State.versionLabel()` + `NativeCelikomWebPanel.renderCurrentSong()`: в нижней строке воспроизведения отображается «Версия CELIKOM на проверке» → разделить moderation/presence и actual-playback/source. Модерацию отображать только внутри соответствующей раскрытой кнопки. **Не утверждать «CELIKOM играет» без current source/decoder proof**; при недоказанном — нейтральное «Источник звука уточняется».

**Дополнительная новая гипотеза пользователя (НЕ ФАКТ):** возможно, редкая задержка «2010» возникала **именно на первом запуске после обновления APK**, а после нескольких обычных перезапусков приложения/Stop/Start сама исчезала. Кроме того, в успешных циклах уже **та же песня** после restart может сразу начать звучать в новом режиме, не обязательно ждать next-track. Реализовать bounded read-only forensic `first_launch_after_version_update`, `launch_ordinal_since_update`, `mode_switch_ordinal_since_update`, `first selected after restart`, exact Current-vs-Prefetch publisher TrackID/edition/Period, FileInfo, signed grant, `START_SCOPED/STOP_SCOPED`, cache-hit/upstream only if observable, first positive `DataSource.open/read` and bound decoder. Протоколировать только строгие `PROVEN_CELIKOM/PROVEN_ORIGINAL/UNPROVEN(reason)/MISMATCH`, без выдуманной корреляции или отключения strict gates. При рестарте сохранить небольшой bounded event tail предыдущего процесса без токенов, signed URL, содержимого аудио/PII. Сравнить **первый цикл сразу после UPDATE_EXISTING** и последующие тёплые циклы без очистки данных.

**Чего не менять:** штатный единственный плеер, текущая audio policy/CacheKeyFactory/ModeBootstrapping v24025606, protected GOLDEN FileInfo/Cipher, XAPK issuer signature, server upload API и модерацию, desktop extension, пользовательские данные. Новая диагностика — read-only; если невозможно построить точный source→decoder join безопасно, честно `UNPROVEN`, не включать силовую подмену. Другие «глобальные» проблемы, о которых говорит пользователь, пока **не описаны** и **не входят в A1-481**.

**Передача / PR / CI:** одна отдельная ветка и diff целой версии, единый workflow на базе `.github/workflows/android-a1-480-combined-stop-start-private.yml` с точной owner-packager branch/version allowlist, private pinned-signed XAPK, полные native Java+host DEX+UI/Python/JVM tests, сертификат SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING` no fresh install, **одна** private signed APK. Перед сборкой зафиксировать все изменённые файлы и методы «было→стало»/regressions/risks и новую full SHA; после сборки отдельной записью **реальный source_commit из `BUILD-PROVENANCE.json`**, CI run, artifact ID, SHA-256 APK, APK filename, signer, diff URL, package, тесты. После HONOR 50 — первый запуск после UPDATE, «2010», первые 3 трека Stop/Start и UI/диагностика, GO/NO-GO по каждой функции. `CI PASS` не значит «всё звучит».

**Rollback:** восстановить целую цепочку exact source commit v24025606 `be6cc6dce0892acc8a96a43faab969100c956c49` (или protected GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`) и выпустить **новый** APK versionCode выше установленного с тем же постоянным owner certificate, только `UPDATE_EXISTING`; нет uninstall/downgrade/clear data/vendor cache wipe. Нельзя называть откатом старую APK с меньшим versionCode.

**Журнал версий на момент передачи обновлён, новые APK/CI/подписи/аудиофайлы НЕ создавались.** Любой следующий чат обязан продолжать именно этот ledger, не начинать новый и не стирать историю.


## A1-481 — РЕАЛИЗАЦИЯ И ПРЕДСБОРОЧНАЯ ЗАПИСЬ v24025607 (20.12.2026)

**Статус перед запуском:** исходники и статические/DOM проверки подготовлены; `APK SHA-256`, `artifact ID` и фактический `BUILD-PROVENANCE.json` пока **неизвестны** и должны быть заполнены только по результатам реальной сборки. **Не считать телефонный звук проверенным.**

**Версия:** A1-481, `versionCode=24025607` (в первых 100 последних GitHub Actions artifacts совпадающих имён `24025607` не обнаружено; конкретная CI assembly и version gate должны дополнительно подтвердить свободный код). Новый artifact: `CELIKOM-A1-481-24025607-UI-FORENSIC-STOP-START.apk`. `UPDATE_EXISTING` с сертификатом владельца SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

**Точные исходники:**
- Установленная APK v24025606: `be6cc6dce0892acc8a96a43faab969100c956c49`. Protected audio GOLDEN: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.
- Полная база актуальной документации и исходников A1-480: `43204f7e548223ce0686a9b7b5d05f72c9814e5e`. Новая ветка `work/android-a1-481-ui-forensic-stop-start-20261220` **создана точно из этой HEAD**.
- Полный implementation checkpoint **до обновления самого ledger:** `df0e2d1485a8021774f05a4b4b1c39ae585ac414`. Точный source commit будущей APK берётся только из `BUILD-PROVENANCE.json`, не из этого checkpoint.

**Добавлены:**
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeA1481ForensicJournal.java` — приватный bounded cross-process журнал до 18 событий и 5500 символов, version/launch/switch ordinal, helper generation, первые три UI-selected hashed identities, все недоказанные audio joins строго `UNPROVEN`.
- `android/native-yandex-hooklab/ci/test_a1_481_combined_source_contract.py` — независимый byte-exact защитный контракт v24025606 и GOLDEN, узкий whitelist.
- `.github/workflows/android-a1-481-combined-ui-forensic-private.yml` — отдельный private signed `UPDATE_EXISTING` pinned-XAPK workflow с точным 24025607 и branch gate.
- `docs/android/A1-481-IMPLEMENTATION-AND-DEVICE-TEST-20261220.md` — доказательные границы и отдельный сценарий HONOR 50 cold/warm.

**Изменены:**
- `NativeCelikomWebPanel.java`: `ORIGINAL_HTML` длинный rights label → «Подтверждаю права на этот аудиофайл.»; `MOBILE_CSS` узкий перенос только `data-file-name`; `NATIVE_JS.renderCurrentSong` disabled при pending/approved → свободное открытие статуса и отдельный запрет final submit; нижний `versionLabel` от присутствия → neutral `audioSourceProof`/playback indicator (`UNPROVEN` по умолчанию); `snapshot` 60s UI admin TTL/late callbacks → same sealed-session verified display + per-panel serial/epoch/scope checks и fresh `auth/me` revalidation; UI-visible/hidden trace; `publishSongState` → только bounded selected snapshot без audio write.
- `ExitCallsiteWitness.java`: add-only `mainLaunch`, helper-authorized `mode boundary`, owner export journal and admin UI trace. Существующие хуки FileInfo/Cipher/renderer, source-first gates, mode switch и GOLDEN оставлены.
- `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`: embedded JS syntax, opens/duplicate cards, neutral source, Unicode filename/rights CSS, signed+verified admin display/logout/no flicker.
- `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py`: add-only **одна** точная пара `(A1_481_BRANCH, 24025607)`; все прежние exact gates и запрет fresh install сохранены.
- Этот постоянный `...ROLLBACK-LEDGER.md` — добавление записи; предыдущие записи не изменены.

**Удалённых файлов: НЕТ.** Все имена/типы изменённых файлов отслеживать через:
`https://github.com/manufact-test/nomusic/compare/43204f7e548223ce0686a9b7b5d05f72c9814e5e...work/android-a1-481-ui-forensic-stop-start-20261220`

**Намеренно неизменно:** все девять protected GOLDEN Java аудиоклассов, `NativeModeAudioCacheKeyScope`, `NativeFileInfoUrlCapture`, `ModeTransitionSourceReadWitness`, `CelikomModeBootstrapLease`, `CelikomOwnedRestartRequest`, `NativeOwnerControlPlane`, `NativeCurrentSong`, `NativeCustomerUpload`, оригинальный Yandex player/MediaSession/queue/cache, signed issuer XAPK, upload API/модерация, auth и privacy. Никаких новых аудио policy/codec/cache writes, второго плеера или очистки данных.

**Регрессии/непроверенное:** промежуточные CI `50541475993`, `50541531703`, `50541585463` — `validate-private-target-generators=success` на соответствующих промежуточных source commits; полная CI final source ещё ожидает запуска. Android compiler/pinned signed APK и GOLDEN checksum должны подтверждаться новым run. HONOR 50 STOP/START и «2010» **не проверены** новым кодом; проблемная задержка «2010» остаётся неустановленной. Новый forensic не может доказать Period/edition→decoder: отсутствие источника никогда не называется ORIGINAL.

**Полный rollback без удаления данных:** для возврата к исходникам v24025606 использовать `43204f7e548223ce0686a9b7b5d05f72c9814e5e` как полный checkout A1-480 (или код установленной APK `be6cc6dce0892acc8a96a43faab969100c956c49`); удалить/ревертнуть **только** перечисленные выше новые файлы/правки A1-481, не трогать пользовательскую память и vendor-cache, проверить девять GOLDEN/сертификат, выпустить новую owner-signed APK с `versionCode > 24025607` (не устанавливать старый downgrade), установить поверх существующей через `UPDATE_EXISTING` с неизменным package name/cert. При несовпадении signer или rejected update не удалять приложение. Для GOLDEN audio исходный SHA `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` служит защитной эталонной базой, не разрешением откатить пользовательские данные.

**После CI:** дописать фактический `source_commit`, run URL, artifact ID, точное APK имя, APK SHA256 и cert SHA256, результаты всех jobs, что осталось `NOT TESTED`. Ни один green CI не заменяет акустическую проверку HONOR 50.


### A1-481 — исправление CI регрессии ДО создания APK (20.12.2026)

**Первый signed-build запуск** `50541673231` на source `4d9226ec396c021b773e40be24946b0e1730081e` завершился **FAILURE до подписи/упаковки APK**, на `Run current-song status and identity regression gates` (job `155950832460`). **Никакого APK/артефакта версии 24025607 этот запуск НЕ создал.** Причина: тесты A1-393/A1-397 старой эпохи ожидали `suggestButton.disabled=!canSuggest` и `uploadButton.disabled=!canUpload` после `pending/approved`, что теперь прямо противоречит разрешённому просмотру зеленой карточки; тест A1-393 также фиксировал устаревшую форму `ui.postDelayed(()->{...`, хотя теперь безопасное раскрытие делается `ui.postDelayed(revealOnce,1800L)`. Android Gradle `assembleDebug` в этом запуске был **BUILD SUCCESSFUL**, а новые embedded JS tests прошли, проблема в старых Python source-shape assertions.

**Для корректного прохода внесены три дополнительных точно контролируемых изменения:**
- `android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py` — `disabled=!canSuggest/canUpload` → `disabled=!canOpenStatusPanel`, ожидание асинхронного UI `postDelayed(revealOnce,1800L)`; final submit `canSuggest/canUpload` осталось неизменным.
- `android/native-yandex-hooklab/ci/test_a1_397_song_identity_correlation.py` — только две устаревшие статические проверки `disabled` → `!canOpenStatusPanel`. Строгий issuer publisher identity/action gate не менялся.
- `.github/workflows/android-a1-481-combined-ui-forensic-private.yml` — эти и соседние A1-392/A1-396 static source tests добавлены в ранний validate-only job, чтобы не проходить полный pinned signed XAPK build при устаревших gate expectations.
- `android/native-yandex-hooklab/ci/test_a1_481_combined_source_contract.py` — whitelist дополнен двумя названными исходниками статических тестов, по-прежнему не допускает других аудиоизменений.

**Отдельная финальная проверка после этих исправлений:** GitHub Actions `50542214925`, коммит `db60b5f9daba818545c90662ed08fd4f343dabc5`: `validate-private-target-generators=SUCCESS`; `build-and-deliver=SKIPPED` ожидаемо без тега сборки. Старые промежуточные failing runs до whitelist актуальными доказательствами не считать.

**Новый подготовленный для единственного APK source checkpoint:** `db60b5f9daba818545c90662ed08fd4f343dabc5` (до этой ledger записи). Плановый повторный owner-private build **только** потому, что первая попытка не дошла до подписи/создания APK: прежний code `24025607` по-прежнему свободен. Замена/добавление новых цифровых версий не выполнялась. `BUILD-PROVENANCE.json` нового запуска будет единственным источником истины для source commit/artifact/cert/apk hash; до его фактической проверки НЕ называть версию готовой.

**После успешной сборки:** дополнить ledger настоящими source commit/run/artifact ID и двумя SHA256, затем акустический тест HONOR 50 остаётся обязательным. Rollback без удаления данных описан в предсборочной записи выше.


## A1-481 — v24025607 ПРИВАТНАЯ APK ВЫПУЩЕНА, OWNER RUNTIME PENDING (20.12.2026)

**Фактический результат:** одна приватная подписанная APK `CELIKOM-A1-481-24025607-UI-FORENSIC-STOP-START.apk`. `versionCode=24025607`; Android package `pro.celikom.yandex.nativeclonelab`; `versionName=2025.10.4 #120.1gpr`. Размер **72 073 254 байта**. ZIP приватного артефакта содержит **РОВНО одну APK** плюс `BUILD-PROVENANCE.json`, `SHA256SUMS.txt` и README. ZIP проверен (`testzip()=None`), APK извлечена и её SHA-256 независимо пересчитан; совпал и с `SHA256SUMS.txt`, и с `BUILD-PROVENANCE.json`, и с CI builder report.

**Source SHA (точно из `BUILD-PROVENANCE.json`):** `af47048ddba73ffa292f3a5d76c689519ee1fb1f`. `android_code_head` тот же. **Источник предшествующей установленной v24025606**: `be6cc6dce0892acc8a96a43faab969100c956c49`. **Новый exact A1-481 base**: `43204f7e548223ce0686a9b7b5d05f72c9814e5e`. **Protected GOLDEN**: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

**GitHub Actions:** `50542312537`, `https://github.com/manufact-test/nomusic/actions/runs/50542312537`; `validate-private-target-generators` job `155952689085` = **SUCCESS**, `build-and-deliver` job `155952817537` = **SUCCESS**. **Artifact ID:** `17331273488`; `celikom-a1-481-24025607-ui-forensic-private`, ссылка `https://github.com/manufact-test/nomusic/actions/runs/50542312537/artifacts/17331273488`; срок хранения GitHub Actions artifact до **02.01.2027**. Это именно один успешно выпущенный артефакт: первая попытка `50541673231` завершилась FAILURE до создания APK.

**Контрольные суммы APK и owner-сертификата (не ZIP!):**
- **SHA-256 APK:** `59a1485c02668bfe10f3768cf4855f3002ce063ca91e11c1415ba3db769f11db`
- **SHA-256 owner certificate:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Сверен с `owner_apk_installed_cert_sha256`: совпадает.
- `owner_apk_signer_provenance=PERSISTENT_OWNER_SIGNER`, `owner_apk_install_mode=UPDATE_EXISTING`, `owner_apk_fresh_install_authorized=false`. Никогда не использовать uninstall, очистку хранилища/кэша, подпись от disposable CI, downgrade, второй плеер или public release.

**Полный кодовый diff этой APK от A1-480 HEAD (11 файлов, удалённых НЕТ):**
`https://github.com/manufact-test/nomusic/compare/43204f7e548223ce0686a9b7b5d05f72c9814e5e...af47048ddba73ffa292f3a5d76c689519ee1fb1f`.
Добавлены: `.github/workflows/android-a1-481-combined-ui-forensic-private.yml`; `android/native-yandex-hooklab/ci/test_a1_481_combined_source_contract.py`; `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeA1481ForensicJournal.java`; `docs/android/A1-481-IMPLEMENTATION-AND-DEVICE-TEST-20261220.md`.
Изменены: `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py`; `android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py`; `android/native-yandex-hooklab/ci/test_a1_397_song_identity_correlation.py`; `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java`; `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`; `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`; `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`. Детальные изменения методов «было→стало»/намеренно неизменные audio classes/риски/rollback задокументированы в двух предшествующих записях и `A1-481-IMPLEMENTATION-AND-DEVICE-TEST-20261220.md`.

**Результаты CI (PASS):** pinned signed 16-split source XAPK, exact factory/Period/MediaItem read-only generators, full Gradle Android assembly, native Xposed module DEX and own HOST Activity DEX, source/issuer identity and catalogue HTTP↔JS integration, all 5 A1-481 UI regression branches and admin permission tests, gold-baseline byte-exact contract, branch/version allowlist, owner signer and install mode, signed APK verification, final one-APK assertion and artifact upload. Redroid Android13 `NOT_TESTED_INFRA_FAILURE`; real HONOR 50 `NOT_TESTED`; реальный `START→STOP→START`/«2010» **не проверен в новой APK**. CI PASS не означает акустический GO.

**Acceptance owner:** установка строго поверх текущей v24025606 и немедленно без лишних перезапусков «2010» + несколько известных контрольных песен в текущем Start, сохранение диагностики; Stop, проверка первой «2010» + ещё 2–3 песен, сохранение отдельного файла; Start, те же песни, отдельный файл; после нескольких перезапусков/циклов сравнить cold и warm; затем проверить все 5 UI исправлений, загрузку MP3/M4A и удаление возможности повторной отправки в статусе pending/approved. Только после этого выставлять акустический GO/NO-GO. Bounded journal может не доказать source→selected decoder join: `UNPROVEN` честен и не равен успешной подмене.

**Rollback без потери данных:** использовать целиком A1-480 HEAD `43204f7e548223ce0686a9b7b5d05f72c9814e5e` как точную базу; для установленного audio source ссылаться на `be6cc6dce0892acc8a96a43faab969100c956c49`; при необходимости GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Отменить только 11 изменённых/добавленных путей выше, включая A1-481 forensic и owner packer allowlist. Выпустить **новую** приватную APK с `versionCode>24025607`, точно тем же package и owner signing certificate, подписанный `UPDATE_EXISTING` поверх установленной v24025607. **Нельзя** напрямую поставить старую v24025606 из-за downgrade. Не делать uninstall, clear data/storage/vendor cache, не удалять аккаунты/треки. При проблеме сначала сохранить diagnostic TXT и прекратить установку, если Android просит удалить исходное приложение.


## A1-482 — восстановление статуса песни, диагностика и branded restart, private v24025608 (20.12.2026)

**PREBUILD; source exact base:** `4fbd01d4694b2c59b1806519e6859f49e80d5322` — A1-481 после записи реального релиза. Фактический source предыдущей APK v24025607: `af47048ddba73ffa292f3a5d76c689519ee1fb1f`. Protected audio GOLDEN: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. A1-482 отдельная ветка `work/android-a1-482-ui-status-forensics-restart-cover-20261220`, exact start from this A1-481 HEAD. **Implementation checkpoint до ledger:** `cdfaad8fd764f33504f29c855a57f7edaad27d2f`. Новый APK *source SHA* записать исключительно после чтения `BUILD-PROVENANCE.json`.

**Плановый приватный артефакт:** ровно один `CELIKOM-A1-482-24025608-CATALOGUE-RESTART.apk`; один build-only workflow `.github/workflows/android-a1-482-ui-status-restart-private.yml`; `versionCode=24025608` не встречался в существующих последних 100 owner-private GitHub Actions artifacts. Не менять `packageName=pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, owner signing mode `UPDATE_EXISTING`; без fresh install, удаления и очистки пользовательских данных.

**Добавлено:**
- `.github/workflows/android-a1-482-ui-status-restart-private.yml` — frozen XAPK + Gradle/module + owner signer/one APK/CI/BUILD-PROVENANCE, exact branch + version gate.
- `android/native-yandex-hooklab/ci/test_a1_482_status_restart_source_contract.py` — byte-by-byte сравнение A1-481 аудиоклассов и GOLDEN 9, whitelist кода, exact restartOnce safety check, строгая привязка текущей песни к статусу, forbid fresh install.
- `docs/android/A1-482-UI-FORENSIC-RESTART-OWNER-TEST-20261220.md` — дизайн и ограничения автономной экрана, точное тестирование cold/warm и UI.

**Изменено:**
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`: нижняя универсальная `audioSourceProof`/«Источник звука уточняется» → отдельный per-song catalogue status **`approved` доступна; `none/pending` недоступна; `checking` проверяем; `unknown` ошибка**, без текста модерации. `canOpenStatusPanel=hasTrack&&allowedSigned` (все песни активны) → два ограниченных `canOpenSuggest` и `canOpenUpload`, где разрешение на POST `canSuggestWindow/canUploadWindow` **или** проверенный `windowPresence.matchesPublisher` для `pending/approved`. Финальные submit и серверные gates не менялись, duplicate cards сохранены. Notify upload/suggest тоже используют проверенные разрешения. Добавлен privacy-safe UI snapshot каталога и подтвердившегося FileInfo grant для первых трёх выбранных треков, без audio path writes. Длинное имя, короткая подпись прав и admin-only экспорт оставлены.
- `NativeA1481ForensicJournal.java`: salt+MediaSession ID стабильный fingerprint не меняется от позднего publisher ID; status `UNKNOWN/CHECKING/NONE/PENDING/APPROVED` и issuer join `VERIFIED_CATALOGUE/UNPROVEN`, FileInfo grant observed yes/no, отдельное `SELECTED_CATALOGUE_UPDATE` для того же выбранного трека; <=18 событий/5500 символов, только main UI, никому не выдаёт source→decoder proof.
- `CelikomRestartTrampolineActivity.java`: прежний простой белый `TextView` → фирменный зелёно-тёмный полноэкранный `showRestartCover()` в уже зарегистрированном выделенном процессе `:celikom_restart`; индикатор, название режима и безопасный fallback. **`restartOnce()` неизменен байт-в-байт**; no process/audio/nonce/timing/caching changes. Потенциальная мгновенная белая системная splash ещё не исключена на устройстве.
- `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`: embedded JS, status vs moderation, pending/approved просмотр только с verified identity, unknown/refreshing fail-closed, A/B/A HTTP/DOM/regression.
- `android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py` и `test_a1_397_song_identity_correlation.py`: source-shape assertions `canOpenStatusPanel` заменены раздельными `canOpenSuggest/canOpenUpload`.
- `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py`: add-only `(A1_482_BRANCH,24025608)`, все предыдущие exact version gates и owner signer неизменны.
- Этот постоянный `CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`, add-only.

**Удалённых файлов: НЕТ.** Compare: `https://github.com/manufact-test/nomusic/compare/4fbd01d4694b2c59b1806519e6859f49e80d5322...work/android-a1-482-ui-status-forensics-restart-cover-20261220`.

**Строго не трогались:** GOLDEN FileInfo/Cipher и 17 protected audio classes (включая publisher/decoder grant, `NativeModeAudioCacheKeyScope`, `NativeCurrentSong`, `NativeOwnerControlPlane`, `CelikomOwnedRestartRequest`, `ModeTransitionSourceReadWitness`), оригинальный единственный Yandex player и очередь/аудиокэш, сервер/авторизация/модерация, подписанный XAPK, owner signing keys. Не изменён ни один период, `FileInfo`, factory URI, декодер, media session/queue, права.

**Риски и проверка:** 3 телефонных capture A1-481 показали субъективно корректное Start/Stop/Start, но `SELECTED_TO_DECODER=UNPROVEN`. A1-482 не претендует на изменение звука. UI может показывать `unknown`, если нет точного publisher identity, вместо ложного разрешения отправки — это допустимый fail-closed, требующий пользовательской проверки. Брендированный OWN helper может не скрыть системную white launch window до onCreate, требуется HONOR 50 реальный тест. CI обязан подтвердить node embedded DOM/HTTP status suite, Android Gradle, exact helper host DEX, source contract, signed private APK. Статус HONOR 50 до доставки: **NOT TESTED**. В случае падения CI не писать PASS / не выпускать APK.

**Полный rollback без удаления:** чек-аут на `4fbd01d4694b2c59b1806519e6859f49e80d5322`; очистить только эти узкие изменения A1-482 (UI/forensic/visual helper/tests/packer/workflow/docs), не затрагивая защищённые audio-core и user data/cache; при необходимости сравнить фактическую установленную v24025607 с `af47048ddba73ffa292f3a5d76c689519ee1fb1f`; собрать новую owner-signed private APK **`versionCode > 24025608`** с тем же package/cert и `UPDATE_EXISTING` поверх 24025608. Нельзя ставить старую 24025607 APK как downgrade и нельзя делать uninstall/clear storage/cache/смену подписи. При отказе Android установить поверх — STOP.

**Послесборочные обязательные поля:** реальный `source_commit` из `BUILD-PROVENANCE.json`, GitHub Actions run/jobs, artifact ID, точное имя APK, bytes, SHA256 APK, SHA256 signer, CI status и непроверенный HONOR 50 audio/cover tests. Сначала сохранить три owner TXT по сценариям в `A1-482-UI-FORENSIC-RESTART-OWNER-TEST-20261220.md`, затем пользовательский GO.


### A1-482 — точные результаты первых CI и разрешение повторного signed build

Исходный build `50545816436` на source `b3ec621ec414e35fca364cbedd0a41f70affe677` — `validate-private-target-generators=SUCCESS`; `build-and-deliver=FAILURE` на `test_a1_405_http_js_integration.py` **до подписания/упаковки APK**. Android модуль компилировался. Причина — старый synthetic `webpanel-current-song.test.mjs` предполагал для авторизованных и неавторизованных одинаковый вывод каталога, хотя real HTTP fixture включает signed-out и выводит «Войдите, чтобы проверить версию песни CELIKOM». Ошибка в тестовом ожидании, а не в звуковой логике.

Внесены минимальные изменения **после предыдущего ledger**: `webpanel-current-song.test.mjs` — проверка ожидаемого signed-out label и refreshing состояния; `.github/workflows/android-a1-482-ui-status-restart-private.yml` — перенесена реальная Java HTTP→JS интеграция в ранний validate-job, до затратной сборки XAPK. Исходный checkpoint после исправлений **`2174bf23c05795135f63d763b2b33db25fb24fa7`**. Этот checkpoint с `validate-private-target-generators=SUCCESS` подтверждён GitHub Actions `50546477298`, `build-and-deliver=SKIPPED` (обычное поведение при коммите без build-only тега). Предшествующий `50545756664` был PASS на ранних вариантах кода, но финальное доказательство — именно `50546477298`.

До данного момента **ни одного** APK artifact с `versionCode=24025608` не создано (проверено по GitHub artifacts). Повторный private signed `UPDATE_EXISTING` разрешён только потому, что первая попытка остановилась до упаковки. В итоговой записи требуются именно реальный source SHA из `BUILD-PROVENANCE.json`, artifact ID, SHA256 файла и signer, явное `NOT TESTED` для HONOR 50/реального скрытия системного splash.

Rollback прежний: source `4fbd01d4694b2c59b1806519e6859f49e80d5322` → новая подписанная APK `versionCode>24025608`, **ни uninstall, ни Clear data, ни очистка кэша**; от подписанного 24025607 audio baseline не отходить.


## A1-482 — итоговая private APK v24025608, owner acceptance pending (20.12.2026)

**APK реально собрана, подписана и извлечена из одного приватного GitHub Actions artifact.** Имя `CELIKOM-A1-482-24025608-CATALOGUE-RESTART.apk`; exact `versionCode=24025608`; `versionName=2025.10.4 #120.1gpr`; пакет `pro.celikom.yandex.nativeclonelab`; размер **72 081 446 bytes**. ZIP содержит **ровно одну APK** и `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`, README. ZIP целый (`ZipFile.testzip() is None`). Извлечённая APK независимо проверена по `BUILD-PROVENANCE.json`, `SHA256SUMS.txt` и CI builder-report. Без публичного релиза.

**Источник истины — действительный `BUILD-PROVENANCE.json` в artifact:** `source_commit=4b1a06825256d4b7e2e295021b95e5e1d175d768`; `android_code_head=4b1a06825256d4b7e2e295021b95e5e1d175d768` (совпадают). Previous A1-481 source `af47048ddba73ffa292f3a5d76c689519ee1fb1f`; точный branch base от postbuild A1-481 `4fbd01d4694b2c59b1806519e6859f49e80d5322`; GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

**GitHub Actions:** `50546575598` — `https://github.com/manufact-test/nomusic/actions/runs/50546575598`. `validate-private-target-generators` job `155965996906` **SUCCESS**; `build-and-deliver` job `155966142140` **SUCCESS**. **Artifact ID `17332958580`**, имя `celikom-a1-482-24025608-catalogue-restart-private`; приватная ссылка `https://github.com/manufact-test/nomusic/actions/runs/50546575598/artifacts/17332958580` (хранение до 02.01.2027).

**SHA-256 APK:** `05a84c5c8beb59485e1d96b99601b09dd39ab6a31d13e677192b847eae2c422e`. **SHA-256 OWNER сертификата:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, совпадает с `owner_apk_installed_cert_sha256` предыдущей APK, `PERSISTENT_OWNER_SIGNER`. `install_mode=UPDATE_EXISTING`; `owner_apk_fresh_install_authorized=false`, никаких данных/кэша не удалять. ZIP digest — другая сумма, не путать с APK.

**Полный source compare:** `https://github.com/manufact-test/nomusic/compare/4fbd01d4694b2c59b1806519e6859f49e80d5322...4b1a06825256d4b7e2e295021b95e5e1d175d768`. **11 файлов изменено/добавлено; удалений нет.** Добавлены `.github/workflows/android-a1-482-ui-status-restart-private.yml`, `android/native-yandex-hooklab/ci/test_a1_482_status_restart_source_contract.py`, `docs/android/A1-482-UI-FORENSIC-RESTART-OWNER-TEST-20261220.md`; изменены `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py`, `android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py`, `android/native-yandex-hooklab/ci/test_a1_397_song_identity_correlation.py`, `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/CelikomRestartTrampolineActivity.java`, `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeA1481ForensicJournal.java`, `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`, `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`, этот `CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`. Суть и точное «было→стало» — в предсборочном разделе A1-482 и `A1-482-UI-FORENSIC-RESTART-OWNER-TEST-20261220.md`.

**CI PASS:** exact protected A1-481 audio/GOLDEN 9 byte comparison, initial owner + helper nonce/process test, source whitelisting, embedded JS DOM + реальная Java HTTP↔JS fixture, MP3/M4A preflight regressions, admin authorization tests, Android Gradle compile, separate host component DEX, pinned signed XAPK and original assets, owner signer verify, exact version/package check, one signed UPDATE_EXISTING APK proof. **NOT TESTED:** реальный звук на HONOR 50, переключение первой «2010» после cold update, Green→Yandex restart splash (не обещаем, что Android launcher системно не мелькнёт), UI pending/approved с настоящим аккаунтом после установки. `audio_tested=false`, `native_runtime_tested=false` из provenance — их не переименовывать в PASS.

**Приёмка телефона:** `docs/android/A1-482-UI-FORENSIC-RESTART-OWNER-TEST-20261220.md` — холодная «2010» + 5 Stop/Start одной песни (с паузой и воспроизведением) + A/B/A queue/cached; 3 TXT по отдельным режимам; нижний catalog `доступна/недоступна`/checking/ошибка без слова «на проверке»; зеленые карточки внутри разрешённых кнопок, без повторного POST; загрузка MP3/M4A; админ диагностика дважды >60sec; branded full-screen cover и возврат в Yandex. До результатов человека **не закрывать P0 как гарантированный GO**.

**Rollback без удаления:** исходная A1-481 HEAD `4fbd01d4694b2c59b1806519e6859f49e80d5322`; отменить только перечисленные A1-482 пути и собрать новую owner-private с **`versionCode > 24025608`**, прежний package/cert и `UPDATE_EXISTING`. Не ставить 24025607 как downgrade поверх 24025608, **не удалять приложение, не очищать данные, не трогать vendor cache**, при несовпадении signer или запросе удаления отказаться. Сохранить owner TXT перед recovery.


## A1-482 OWNER HONOR 50 ACTUAL RESULT — 20.12.2026 (handoff A1-483)

**Не новый релиз, source unchanged, APK v24025608 unchanged.** Реальная установленная APK v24025608 / source 4b1a06825256d4b7e2e295021b95e5e1d175d768 / GitHub run 50546575598 / artifact 17332958580 / APK SHA256 05a84c5c8beb59485e1d96b99601b09dd39ab6a31d13e677192b847eae2c422e / owner signer SHA256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf / UPDATE_EXISTING.

### OWNER AUDIO GO, VISUAL UI NO-GO
20.12 владелец выполнил многократные Stop/Start, повторы быстрых нажатий, перемотки/очередь: **всё слышимо работает нормально**. P0 Stop/Start **OWNER ACCEPTED; FROZEN**. Ранее описанная задержка первых ~6–10 песен не воспроизведена в этой серии. В 4 последовательных TXT видны versionCode 24025608, пять MAIN launches и четыре mode boundaries, helper VERIFIED_MAIN_PID, MAIN_TERMINATION_REQUESTED и LAUNCHER_START_ACTIVITY_RETURNED без new helper abort. Инструментальный decoder-source link остаётся **UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN**; не приписывать формального decoder proof. Аудио-подмену, fileInfo/cipher/cache, processing original PID, Start/Stop policy далее **не менять**.

**Открытый дефект #1:** пользователь сообщает постоянное «Источник звука уточняется» под песней вместо статуса версии; screenshot в 00:46 был до зафиксированного first_launch_v24025608 ~01:26:47 (UTC+3), значит этот снимок не является доказательством текущего v24025608 UI; наблюдение пользователя всё равно держать открытым. Реальный backend в каждом TXT: WINDOW_STATUS_PAYLOAD CHECKING→APPROVED, свежий forensic SELECTED_CATALOGUE_UPDATE APPROVED. Source v24025608 и module APK dex уже содержат «Версия песни CELIKOM доступна/недоступна», не старый текст. Проблема в runtime/смеси старых снимков/рендеринге должна расследоваться, без смены аудио/бэкенда. Для опорной рабочей логики UI статусов брать A1-480 source ref 43204f7e548223ce0686a9b7b5d05f72c9814e5e, **только UI-код**, не весь проект.

**Открытый дефект #2:** реальный белый full-screen helper «Перезапуск CELIKOM…» в 01:30 после установки v24025608, одновременно с обычной паузой песни при restart. В v24025608 signed APK classes2.dex новая зелёная Activity и enum BRANDED_RESTART_COVER_SHOWN **присутствуют**, а в owner TXT helper ACK/MAIN_PID_VERIFY есть, но BRANDED_RESTART_COVER_SHOWN отсутствует. Это не подтверждённая причина: investigate реальный runtime Activity/DexPathList/host packaging (или ранний launch), **не** повторять слепую замену background. Сохранить original restartOnce(), nonce, PID, delay, launcher, pause behavior.

**Owner files:** CELIKOM-A1-Diagnostics-1797719253463.txt, -1797719299007.txt, -1797719334926.txt, -1797719375073.txt, два screenshot по сообщению владельца (время 00:46 и 01:30). Raw owner logs не загружены в repo из соображений приватности; точные имена и sha256 указаны в docs/android/A1-482-OWNER-RUNTIME-AUDIT-20261220.md.

**Документация сохранена:**
- docs/android/A1-482-OWNER-RUNTIME-AUDIT-20261220.md — forensic, source-vs-runtime analysis, 4 owner TXT, image timing, binary checks.
- docs/android/A1-483-HANDOFF-STOPSTART-FROZEN-UI-RESTART-20261220.md — автономное полное ДЗ следующему чату.

**Изменённые в этой передаче файлы:** только два новых Markdown в docs/android и append-only этот ledger. Android/CI/бэкенд файлы не менялись; новых APK не создавалось. Работа следующего этапа A1-483 = ровно две UI-задачи (наличие версии + branded helper), одна новая private UPDATE_EXISTING APK **versionCode>24025608**, после source/CI/DEX/signer проверки, с сохранением пользовательских данных. Rollback: если A1-483 сломает звук, вернуть только A1-483 code changes к аудио baseline v24025608 source 4b1a068..., собрать ещё более высокий versionCode same cert/package. Не делать downgrade или uninstall.


## A1-483 — PREBUILD: восстановление native label и действительно исполняемого restart UI (20.12.2026)

База: exact accepted A1-482 source 4b1a06825256d4b7e2e295021b95e5e1d175d768; branch work/android-a1-483-status-runtime-cover-20261220. Frozen P0 Stop/Start A1-482 v24025608 OWNER ACCEPTED, APK SHA256 05a84c5c8beb59485e1d96b99601b09dd39ab6a31d13e677192b847eae2c422e. Target v24025609, UPDATE_EXISTING only, cert 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf, package pro.celikom.yandex.nativeclonelab.

ROOT CAUSE COVER: signed clone manifests declare android.app.Activity in :celikom_restart; real ExitCallsiteWitness.onOwnFrameworkHelperCreated intercepted framework onCreate and used old white TextView «Перезапуск CELIKOM…». A1-482 green CelikomRestartTrampolineActivity is in host DEX but is NOT this manifest class and never ran. New cover now renders inside live framework hook, with A1483_COVER_RENDER_ENTER and BRANDED_RESTART_COVER_SHOWN / A1483_COVER_RENDER_FAILED. OWN-only manifest theme Light.NoActionBar→NoActionBar, no component or restart change.

UI: NativeCelikomWebPanel versionLabel restored from A1-480 per-song presence model (approved→доступна, none/pending→недоступна, checking→проверяем, unknown→ошибка). Embedded NATIVE_JS, verified publisher CTA, pending/approved green cards, submit/admin/rights/MP3-M4A unchanged. Backend, NativeWindowSongPresence and player untouched.

FILES modified: ExitCallsiteWitness.java (visual hook only), NativeCelikomWebPanel.java (native availability label only), ci/a1_463_host_trampoline_manifest.py (OWN theme), ci/test_a1_463_host_trampoline_manifest.py (new theme assertion), ci/owner_2025_lspatch2_namespaced_clone_arm13.py (add-only exact A1_483_BRANCH/24025609 gate), this append-only ledger.
FILES added: ci/test_a1_483_status_restart_source_contract.py, .github/workflows/android-a1-483-status-runtime-cover-private.yml, docs/android/A1-482-OWNER-RUNTIME-AUDIT-20261220.md, docs/android/A1-483-HANDOFF-STOPSTART-FROZEN-UI-RESTART-20261220.md, docs/android/A1-483-IMPLEMENTATION-OWNER-TEST-20261220.md.

PROTECTION: 17 A1-482 protected audio files and GOLDEN 9 byte exact, unused CelikomRestartTrampolineActivity unchanged, native JS and canSuggestWindow unchanged. performOwnFrameworkHelperRestart and verifiedOwnFrameworkTransition exact unchanged. No Yandex, FileInfo/Cipher, cache, decoder, original player, timing, nonce, PID, user data or server edits.

CI / artifact / source SHA / APK SHA256 / cert actual verdict: PENDING until genuine signed GitHub Actions run. OWNER HONOR 50: NOT TESTED; no claim of runtime or sound GO until manual acceptance. In case CI fails: NO-GO, no APK passed off as working.

ROLLBACK: revert ONLY A1-483 paths to accepted source 4b1a06825256d4b7e2e295021b95e5e1d175d768; issue a NEW higher owner-signed versionCode for UPDATE_EXISTING. Never downgrade to A1-480, uninstall, clear data/cache or change certificate.

### A1-483 — единственный owner-private build-only запуск

После PASS в validation-only run 50549722087, source/manifest/embedded module checks закреплены. Следующий коммит только документации инициирует один signed BUILD v24025609 через заранее согласованный branch/version allowlist. До чтения фактического artifact и provenance все SHA256/APK/owner-runtime поля остаются UNVERIFIED. Версия 24025608 остаётся текущей принятой до отдельной телефонной проверки.


### A1-483 — ФАКТИЧЕСКАЯ PRIVATE APK v24025609, CI PASS / owner runtime PENDING (20.12.2026)

**Одна APK действительно создана:** `CELIKOM-A1-483-24025609-STATUS-RUNTIME-COVER.apk` (72 081 446 bytes). Исходный source commit **`1a13046846ac17565fcec9ba0bcad87d50a1de76`** независимо сверен с `BUILD-PROVENANCE.json` в скачанном GitHub Actions artifact; exact base accepted A1-482 audio source **`4b1a06825256d4b7e2e295021b95e5e1d175d768`**. Ветка `work/android-a1-483-status-runtime-cover-20261220`; build-only token выпущен однократно.

**CI run:** `50549840110`, https://github.com/manufact-test/nomusic/actions/runs/50549840110 ; validate-private-target-generators job `155976239812` SUCCESS; build-and-deliver job `155976452662` SUCCESS. **Единственный artifact ID:** `17334856987`, `celikom-a1-483-24025609-status-runtime-cover-private`, https://github.com/manufact-test/nomusic/actions/runs/50549840110/artifacts/17334856987 ; expires `2027-01-02T22:55:08Z`. ZIP: ровно одна APK, BUILD-PROVENANCE.json, SHA256SUMS.txt и README; `ZipFile.testzip() is None`.

**SHA256 ФАКТИЧЕСКОЙ APK (не ZIP!):** `4c0679c1e58bfc249a1c026aa295e3b07e6a8e90448492eac699b1c5e8e687dc`; независимо пересчитан из распакованного APK, совпадает с `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`, JSON в билдер-логе и физическим файлом. **Подпись owner certificate SHA256:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `owner_apk_signer_sha256==owner_apk_installed_cert_sha256`, signed package `pro.celikom.yandex.nativeclonelab`; exact `versionCode 24025609`, `PERSISTENT_OWNER_SIGNER`, `UPDATE_EXISTING`, fresh install unauthorized. Verified by signed CI `apksigner` and package/aapt/provenance checks; no uninstall, clear data/cache or downgrade.

**Упаковка/реальный класс:** root `classes.dex` + `classes2.dex`; единственный вложенный модуль `assets/lspatch/modules/pro.celikom.a1exitwitness.apk`. У внешней и внутренней APK ZIP CRC PASS; именно вложенный module DEX содержит `ExitCallsiteWitness`, `NativeCelikomWebPanel`, новые `A1483_COVER_RENDER_ENTER`, `BRANDED_RESTART_COVER_SHOWN`, `A1483_COVER_RENDER_FAILED`, status labels APPROVED/NONE. Старого текста `Перезапуск CELIKOM` в исполняемом модуле нет. CI `A1_483_FINAL_OWNER_SIGNED_ACTUAL_FRAMEWORK_HOOK_AND_DEX_GATE_PASS` плюс Android Manifest framework Activity/process gates. Факт реальной отрисовки на телефоне всё ещё только OWNER тест.

**Проверки:** exact protected 17 audio + GOLDEN 9 + unused host helper exact byte integrity, exact authorization/performOwnFrameworkHelperRestart unchanged, strict source whitelist, native WebPanel labels, embedded JS exact and A/B/A/Wave(12), verified CTA green cards and fail-closed, 54 HTTP GET / 20 state Java↔JS fixture, MP3/M4A/rights/admin permission gates, full Android module Gradle build, pinned signed XAPK and owner APK signature/package/update parity, DEX and zip, single artifact. **CI PASS не равен акустическому GO:** `audio_tested=false`, `native_runtime_tested=false`, HONOR 50 new cover/status/Stop-Start regression **NOT TESTED**. Предыдущий audio P0 A1-482 ACCEPTED/FROZEN, его изменения отсутствуют.

**Тест владельца:** install only atop 24025608; known APPROVED and NONE plus pending green-card, 10–12 смен A/B/A/Wave; STOP→START→STOP одна песня и новая тёмная заставка; сохранить два диагностических TXT и один скриншот нового экрана. Если любая аудио-регрессия, immediately OWNER NO-GO, не чинить audio наугад.

**Rollback:** revert ONLY A1-483 files to exact accepted A1-482 source `4b1a06825256d4b7e2e295021b95e5e1d175d768`, сохранить protected audio и пользовательские данные; rebuild higher versionCode with same signer/package and UPDATE_EXISTING only. Никакого отката всей программы к A1-480, uninstall/downgrade/cache clearing.

## A1-484 — PREBUILD: UI playback status vs catalogue and Upload green pending card (20.12.2026)

**Exact base:** Accepted A1-483 v24025609, source 1a13046846ac17565fcec9ba0bcad87d50a1de76. A1-482 P0 Stop/Start frozen; 18 protected audio/trampoline classes + actual ExitCallsiteWitness restart helper byte-identical to A1-483; no cache, FileInfo/Cipher, decoder or original Yandex modification. Branch work/android-a1-484-restore-playback-status-and-upload-card-20261220. Target v24025610 UPDATE_EXISTING, owner cert 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.

**Root cause:** A1-482/A1-483 replaced the under-track playback/mode status with per-track catalogue availability; owner screenshots showed APPROVED/NONE labels beneath songs, which were never proof of live decoded sound. A1-483 owner TXT confirmed actual result APPROVED and NONE, HTML/JS evaluated, branded restart cover present. For Upload pending: current JavaScript gating accepted an already submitted status only when catalogue ID verification was true, even though server had already returned successful upload pending for this exact session.

**Changed UI:** NativeCelikomWebPanel.java: eliminate availabilityLabel from under-track field, use only mode/playback status, with truthful START text «Режим CELIKOM включён · воспроизведение идёт» and STOP «Играет оригинал Яндекса»; no source-to-decoder proof claimed. Status code and server requests kept behind two verified green CTA cards. For exact same identity after server upload pending, allow opening the green pending card, but never resubmit; prevent identity carry-over on song change. Java versionLabel compatibility also now uses existing connectionLabel. webpanel-current-song.test.mjs tests A/B/A, 54 HTTP fixture statuses, old upload/suggest grants, new mode/accepted-upload UI.
**New:** ci/test_a1_484_playback_status_and_upload_card_contract.py, dedicated owner-private workflow android-a1-484-playback-status-upload-card-private.yml, docs/android/A1-484-PLAYBACK-STATUS-AND-UPLOAD-CARD-OWNER-TEST-20261220.md. Owner builder extended only for (A1_484_BRANCH,24025610). Previous workflows untouched.

**PREBUILD:** Source SHA, CI run, APK SHA256 and owner app verdict not yet recorded. A1-484 owner Android runtime NOT TESTED. In case CI failure NO-GO; audio/StopStart changes prohibited. Permanent safe fallback is already accepted A1-483 v24025609. Rollback by reverting A1-484 UI paths only to its accepted A1-483 source and rebuilding higher owner-signed versionCode UPDATE_EXISTING, no uninstall/cache clear/downgrade.

### A1-484 — owner-private single build requested

Validation-only GitHub Actions run 50604832302: SUCCESS (Node real WebPanel and HTTP/Java, owner rights/admin, A1-484 byte-exact audio and Android restart test). This exact source commit requests one signed APK v24025610 under existing signer, UPDATE_EXISTING only. No new audio modifications. CI provenance, APK SHA256 and owner-runtime verdict must be filled only after actual successful artifact inspection.


### A1-484 — SINGLE SIGNED ARTIFACT VERIFIED / OWNER RUNTIME PENDING (20.12.2026)

**Exact APK:** CELIKOM-A1-484-24025610-PLAYBACK-STATUS-UPLOAD-CARD.apk, 72 081 446 bytes, SHA256 0eebd06a73401473ad9b0f508ae4d9de520888e30d17442821a8503b09b9b3ec (independently recomputed from actual downloaded GitHub artifact ZIP, matches BUILD-PROVENANCE.json and SHA256SUMS.txt).
**Source SHA:** b30e76efa931fbb280552be3cbf7d5e3f11c33d4. Exact frozen A1-483 audio base: 1a13046846ac17565fcec9ba0bcad87d50a1de76. A1-482 P0 audio accepted. Source branch work/android-a1-484-restore-playback-status-and-upload-card-20261220.
**CI:** GitHub Actions run 50604956820, https://github.com/manufact-test/nomusic/actions/runs/50604956820. validate-private-target-generators SUCCESS, build-and-deliver SUCCESS. Exactly one private artifact: ID 17356764540, celikom-a1-484-24025610-playback-status-upload-card-private, https://github.com/manufact-test/nomusic/actions/runs/50604956820/artifacts/17356764540, expires 2027-01-03T09:08:28Z.
**Signer:** persistent owner certificate SHA256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf, owner_signer_verified=true, same installed cert, package pro.celikom.yandex.nativeclonelab, versionCode 24025610, UPDATE_EXISTING, fresh install unauthorized. APK validated by signer, aapt, source/version checks in GitHub CI; no release to public.
**Independent ZIP/DEX:** downloaded artifact ZIP CRC PASS with exactly 1 APK + provenance + checksums + README. APK ZIP CRC PASS, one embedded Xposed module ZIP CRC PASS. Embedded module DEX includes current playback labels, acceptedUploadIdentity, BRANDED_RESTART_COVER_SHOWN. FULL CODE PROTECTION PASS: only NativeCelikomWebPanel.java changes in runtime app Java; all 18 protected audio/trampoline classes and actual ExitCallsiteWitness.java identical to A1-483. UI tests A/B/A My Wave(12), HTTP->Java->JS 54 requests/20 states, strict submit and green cards PASS. Admin/rights guard PASS.
**Owner acceptance:** NO HONOR 50 direct test of the new APK yet; no live source-to-selected-decoder proof. STATUS: SIGNED CI ARTIFACT VERIFIED, OWNER AUDIO/UI NOT TESTED. Status under song reports enabled playback MODE instead of proving actual decoded source. OWNER must check and accept; avoid premature GO.
**Rollback:** revert only A1-484 WebPanel/test changes to exact accepted A1-483 source 1a13046846ac17565fcec9ba0bcad87d50a1de76; repackage with a HIGHER versionCode than 24025610, same owner certificate/package, UPDATE_EXISTING. No uninstall/cache/data clear/downgrade. A1-483 signed APK remains safe reference.


## A1-485 — GOLDEN under-song status and Windows contribution-state rules (20.12.2026)

**Base:** A1-484 signed 24025610, CI source b30e76efa931fbb280552be3cbf7d5e3f11c33d4; branch source a612abd8b87fefbbb50348b7b7fbdd188058e499. Owner reports 24025610 regression: invented «Режим CELIKOM включён · воспроизведение идёт» under song, approved song has clickable Suggest/Upload and redundant green card. One-letter «в» orphan in upload green copy. Screenshot at 12:26 on HONOR 50.
**GOLDEN text source:** 24025593 commit 8bd2a7cc278f32ded8a262bb14a4026bf42847b7, NativeWindowSongPresence.View.label: approved «Версия песни CELIKOM доступна для подмены», none «Версия песни CELIKOM ещё не загружена», pending «Версия песни CELIKOM на проверке». Java WebPanel versionLabel restored to presence.label and GOLDEN JS default; A1-484 invented status removed.
**Windows contribution semantics source:** CompactContributionMemory.ParseState(request_status != upload status). User's Android-specific approved policy overrides current Windows presentation: approved both buttons disabled and panels closed, pending audio both open read-only info card, proposed-only Suggest shows already proposed but Upload remains form, none new actions allowed only when exact validated ID/rights. Incoming pending always fail-closed for file submit. NBSP for Russian «у администраторов», «в CELIKOM» avoids single-letter preposition at line end.
**Source branch:** work/android-a1-485-restore-golden-status-and-window-contribution-rules-20261220. Target 24025611 OWNER signer only, UPDATE_EXISTING, previous 18 frozen audio classes + actual ExitCallsiteWitness.java and restart helper byte-identical to A1-484. Only NativeCelikomWebPanel.java changes among app Java runtime. Tests: webpanel-current-song.test.mjs real JS DOM and new test_a1_485_golden_status_and_contribution_gates.py. Workflow android-a1-485-golden-status-windows-contributions-private.yml. Owner review doc docs/android/A1-485-GOLDEN-STATUS-WINDOWS-CONTRIBUTIONS-OWNER-TEST-20261220.md.
**PREBUILD:** validation, APK artifact and owner listening not yet accepted. Keep A1-484 v24025610 valid fallback until owner tests. Do not uninstall, clear data/cache or downgrade. Rollback by new higher owner-signed versionCode, restoring only WebPanel from accepted A1-484 if necessary.

### A1-485 — validation complete; one owner build requested

GitHub Actions validation-only run 50608626344 SUCCESS, exact mobile JS DOM GOLDEN status + approved-disabled/pending-info/requested-upload PASS; 54 local HTTP->Java->JS, source owner safety and audio/GOLDEN contracts PASS. Commit requests exactly one owner-signed 24025611 UPDATE_EXISTING via existing certificate and one private artifact; CI provenance + APK SHA and owner HONOR 50 listening are pending, not a released/accepted phone runtime yet.


### A1-485 — signed private APK VERIFIED / HONOR 50 owner acceptance pending (20.12.2026)

**Exact APK:** CELIKOM-A1-485-24025611-GOLDEN-STATUS-CONTRIBUTIONS.apk, 72,081,446 bytes, independently recomputed SHA256 `3266c39b1dc9cd8b35ccacb9c9bd78b9c03fbde5afbdda3f2f708df198abff3a`, identical to BUILD-PROVENANCE.json and SHA256SUMS.txt. Private artifact ZIP CRC PASS; resulting APK CRC PASS; embedded Xposed module APK CRC PASS.
**Source:** exact immutable build commit `d0aa52bb6c83cb83f820fa8b4172aa3b33eb4806`, branch `work/android-a1-485-restore-golden-status-and-window-contribution-rules-20261220`. Audio and actual framework restart helper identical to A1-484 accepted build. Only app runtime class modified: `NativeCelikomWebPanel.java`.
**CI:** GitHub Actions run 50608708520 https://github.com/manufact-test/nomusic/actions/runs/50608708520, validation SUCCESS, build-and-deliver SUCCESS. Exactly one owner-private artifact ID `17359351406`, name `celikom-a1-485-24025611-golden-status-windows-contributions-private`, expires 2027-01-03T09:47:03Z.
**Identity:** package `pro.celikom.yandex.nativeclonelab`, versionCode `24025611`, owner certificate SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; owner_signer_verified=true, only UPDATE_EXISTING. CI verified package/version and signer.
**Independent embedded DEX marker audit:** all 3 precise GOLDEN strings found, `Эту песню уже предложили` found, `acceptedUploadIdentity` found, existing branded restart witness `BRANDED_RESTART_COVER_SHOWN` found; invented `Режим CELIKOM включён · воспроизведение идёт` absent.
**Scope:** approved both top CTA disabled; verified audio pending informational panels, no resubmit; suggestion request pending only Suggest informational, Upload remains enabled when exact version status none; lower status authentic GOLDEN `versionLabel` not mode. Russian nonbreaking spaces in info cards.
**Important:** this is a signed CI artifact, NOT confirmed successful UI/listening test on HONOR 50. `native_runtime_tested=false`, `audio_tested=false` in provenance. Owner acceptance remains `PENDING`; do NOT mark product release accepted before phone report. Install only over v24025610 without clearing data.
**Rollback:** revert WebPanel to A1-484 code, reissue APK with versionCode greater than 24025611 and same owner certificate; do NOT uninstall/clear or attempt downgrade.


### 20.12.2026 — OWNER ACCEPTANCE A1-485 v24025611 (HONOR 50); new working baseline

Owner installed and tested signed A1-485 v24025611 on HONOR 50 and reports «Да, всё отлично», «кнопки вроде по правилам, всё окей», «последняя версия, можешь считать хорошей». **ACCEPTED AS CURRENT WORKING BASELINE**, replacing the previous PENDING owner acceptance note above; prior provenance `native_runtime_tested=false` reflected only CI build time before this owner report, and is not modified retroactively. Song GOLDEN labels and proposal/upload/approved/pending CTA behavior accepted by owner. No evidence that this changes original frozen P0 Stop/Start audio or its restart mechanism. No new APK produced here.

**One cosmetic UI follow-up only:** upload-rights checkbox text `Подтверждаю права на этот аудиофайл.` appears oddly wrapped over two lines on the HONOR 50 screenshot 13:02 (song «Предубеждение и гордость — Марсель», 03:28) despite visible unused right-hand area; investigate actual label/flex/grid sizing, `text-wrap:pretty` and typography. Do not merely shrink the font, modify wording silently, or drop the required rights confirmation. Owner asked next chat to READ only and STOP until other tasks are provided. Detailed handoff: `docs/android/A1-486-HANDOFF-A1-485-ACCEPTED-RIGHTS-CHECKBOX-ONLY-20261220.md`.

**Exact accepted APK/source are unchanged:** signed APK `CELIKOM-A1-485-24025611-GOLDEN-STATUS-CONTRIBUTIONS.apk`, SHA256 `3266c39b1dc9cd8b35ccacb9c9bd78b9c03fbde5afbdda3f2f708df198abff3a`, source SHA `d0aa52bb6c83cb83f820fa8b4172aa3b33eb4806`, CI `50608708520`, cert SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Later documentation commits do not change signed APK bytes. No uninstall/data clear/downgrade. Only future explicit permission can authorize new build with higher versionCode and same cert.


## A1-485 v24025611 — NEW OWNER GOLDEN, IMMUTABLE RECOVERY POINT (20.12.2026)

Owner HONOR 50 accepted source `d0aa52bb6c83cb83f820fa8b4172aa3b33eb4806`, exact APK `CELIKOM-A1-485-24025611-GOLDEN-STATUS-CONTRIBUTIONS.apk`, SHA256 `3266c39b1dc9cd8b35ccacb9c9bd78b9c03fbde5afbdda3f2f708df198abff3a`; CI run 50608708520 / artifact ID 17359351406. **Preserved directly on immutable-meaning dedicated branch** `golden/android-a1-v24025611-a1-485-accepted-20261220` at exact APK source SHA, separate from later documentation commits and next implementation. Package `pro.celikom.yandex.nativeclonelab`, cert SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. No overwrite or rebuild of accepted APK. Previous GOLDEN v24025593 remains historical audio reference only.

## A1-486 — first Start after email, rewards/friends UI and full rights width (20.12.2026)

**Branch:** `work/android-a1-486-trial-benefits-rights-20261220` derived from A1-485 acceptance documentation head `df751b056952c1efee287af84a493cc7dc66d129`; current accepted APK source remains `d0aa52bb6c83cb83f820fa8b4172aa3b33eb4806`.
**Target:** `versionCode 24025612`, single owner-signed private APK only if exact branch allowlist, CI success, same certificate and `UPDATE_EXISTING`. **Build status: NOT BUILT, SHA/CI/artifact pending**. No phone runtime or audio acceptance yet.
**App Java runtime diff:** only `NativeCelikomWebPanel.java`. Email register/verify/login no longer silently invoke Start; verified user deliberately presses the existing Start, at which time one-time 259200-second server trial begins. On enabled Start WebPanel refreshes entitlement for accurate UI. Fixed checkbox rights wrapping by dedicated text span + full-width grid label, preserving required and actual 13px size. Signed-in «Бонусы и друзья» now always visible with separate «За песни» from genuine `rewards` endpoint and «За друзей» from genuine `referrals` endpoint; unavailable features are explicitly labelled, friend monetary rewards remain unimplemented.
**Protected:** exact A1-485 GOLDEN audio/StopStart/owner restart helper and 20 protected Java files, host manifest, Windows, server entitlements/paid gating/rewards/referrals, FileInfo/Cipher/cache/decoder/original Yandex. No installation/uninstall/clear-data/downgrade.
**Source controls:** `android/native-yandex-hooklab/ci/test_a1_486_trial_benefits_rights_contract.py`, branch/version-only signer allowlist addition in `owner_2025_lspatch2_namespaced_clone_arm13.py`, dedicated `android-a1-486-trial-benefits-rights-private.yml`; owner acceptance instructions in `docs/android/A1-486-TRIAL-BENEFITS-RIGHTS-OWNER-TEST-20261220.md`.
**Rollback:** maintain accepted GOLDEN branch and exact APK; any further installer APK must monotonically increase versionCode above last installed, same package/cert, restoring only WebPanel if necessary. Never downgrade by clearing/uninstalling.

### A1-486 owner-private build request

A1-486 source and validation-only CI run 50612343701 passed; authorized exactly one v24025612 signed owner-private build, UPDATE_EXISTING only. No acceptance or APK hash assumed before actual artifact verification.


### A1-487 — notification actions and customer wording, v24025613 candidate (20.12.2026)

**Owner-authorized scope:** isolated quick fixes only; long-running false-NONE/metadata/duplicate bug intentionally deferred to next task. **Accepted prior GOLDEN v24025612** at `golden/android-a1-v24025612-a1-486-accepted-20261220` source `544df47796842040001b95eec92c65f5df743568`, APK SHA256 `71d5feda8977d6f98836ca2ef103a49904628ecff745251c8fde8e42fed599bc`. Previous owner GOLDEN v24025611 kept separately.

**Working branch:** `work/android-a1-487-notification-benefits-copy-20261220`. **Target v24025613**, package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, owner-signed private UPDATE_EXISTING only; **NO uninstall, clear-data, downgrade**.

**Runtime source delta:**
- `NativeCelikomNotification.java`: notification read-only `NativeWindowSongPresence` observer. Actions only when `none` is confirmed for exact revision/owner and after signed-grant evidence guard; hide on `approved/pending/unknown/checking`, stale or sign-out. No local player. The existing metadata resolver *including numeric fallback*, which may yield false NONE, is unchanged pending the next major issue.
- `ExitCallsiteWitness.java`: **exactly one constructor invocation** gains `()->nativeOwnerControl` for notification-only GET access; **all other original bytes identical to GOLDEN**. Audio, StopStart, restart, original player, FileInfo/Cipher/cache/decode unaffected.
- `NativeCelikomWebPanel.java`: only JavaScript UI text: remove payment-in-development phrases and referral unavailability statements, retain actual server values and the valid discount-time explanation.
- `NativeWindowSongPresence.java`, `NativeCurrentSong.java`, `NativeOwnerControlPlane.java`, all other Java components, PHP server, Windows, installed Yandex vendor bytes unchanged.
- `android/native-yandex-hooklab/ci/test_a1_487_notification_benefits_contract.py` freezes exact `544df477` source and allowlist. Signer allowlist adds only `(A1_487_BRANCH,24025613)`. Dedicated `.github/workflows/android-a1-487-notification-benefits-private.yml` validates before its separately token-triggered owner-signed build.

**Build status at creation:** source prepared; tests and actual APK pending. This ledger entry MUST be updated with real source SHA, CI run ID, artifact ID, APK SHA256 and owner acceptance status once verified. Until HONOR 50 accepts, **v24025612 remains current GOLDEN**. Acceptance instructions `docs/android/A1-487-NOTIFICATION-BENEFITS-OWNER-TEST-20261220.md`.

**Build authorization:** A1-487 read-only source-validation CI run 50617899098 PASS; authorized ONE owner-signed 24025613 UPDATE_EXISTING APK; signer and exact SHA/artifact must be verified before delivery. No GOLDEN promotion until HONOR 50 owner testing.


## A1-488 — ложный NONE при работающей аудиоподмене; 24025614 owner candidate (20.12.2026)

**СТАТУС: КАНДИДАТ; HONOR 50 ОЖИДАЕТСЯ.** Единственный и неизменный GOLDEN A1-487 24025613 в ветке `golden/android-a1-v24025613-a1-487-owner-accepted-20261220` на точном исходнике `f54cb32711ae50d95a9e7706f433f9d68b318bf5`. Никакие эксперименты не изменяют эту GOLDEN.

**Изолированная кандидатная ветка:** `investigate/android-a1-488-false-none-root-cause-20261220`, начата строго от указанного GOLDEN, target versionCode `24025614`, package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, UPDATE_EXISTING, только одна приватная signed APK после обязательных проверок. Build run, source_SHA, artifact_ID, APK_SHA256 заносить по факту; пока НЕ ВЫПУЩЕНО.

### Корень, точный существующий сигнал и read-only проверка каталога

В A1-487 `NativeWindowSongPresence.applyMetadata()` после отсутствия exact metadata row (`not_indexed`) выполнял `NativeYandexTrackLink.trackId(songId)` и `tracks/version-status?track_id=...`, получая ошибочный `none` для иначе идентифицированной песни. `NativeCelikomWebPanel.windowVersionStatus()` игнорировал принятые и строго привязанные к текущей песне данные `NativeCurrentSong.state().versionStatus` и `hasSignedGrantApproval()` из **уже работающего** FileInfo/grant аудиомеханизма; статус и CTA основывались только на параллельном каталожном lookup.

Реальная production SQL READ-ONLY, GitHub workflow #50624421904 и #50624481233: «Ау — 10AGE, Ramil'» `144530503`, artist `10AGE, Ramil'`, `album=''`, duration `180872`, APPROVED active; «Крылья» `50163052` SLIMUS, Ай-Q / «Мимими» / `272700`, APPROVED; отдельная «Крылья» `50163063` SLIMUS, Ай-Q, IGNAT BEATZ / «Холодно» / `284400`, APPROVED; «Хлоп-Хлоп» `42498648` GUF, Птаха / «Город дорог» / `163360`, APPROVED. **«Всем берегам — Баста, CENTR» не найдена** ни по названию «берег», ни в Basta/CENTR/ID-кандидатах в ограниченном read-only SELECT; нельзя объявить доказанный exact catalog approved. Сценарий audio-grant-корреляции остаётся owner-device проверкой.

### Точный code scope и ожидания A1-488

1. `NativeWindowSongPresence.java`: общий `selectedVersionStatus(...)` отдаёт приоритет только доказанной current-revision owner-bound положительной аудио/Publisher информации перед ложным независимым `none`, без подмены самой музыки. Остальные статусы/actual `none` остаются прежними. Общие *ограниченные* metadata-кандидаты: название сингла == display album -> дополнительная строгая проверка empty legacy album; строго помеченное «(Другая версия)»/«(Альтернативная версия)» -> сохранение полного набора артистов, album и duration и проверка каталожного названия без суффикса. Нет hardcoded song IDs, не смешивать «Крылья» разных edition.
2. `NativeCelikomWebPanel.java`: только source-bound current rev/owner-approved сигналы для статуса, версии подписи и CTA; прежние JS, CSS, HTML, согласованные карты, права, поддержка, бонусы A1-487 должны быть byte-identical.
3. `NativeWindowSongPresenceTest.java`: реально проверенные metadata-варианты, две редакции и My Wave real NONE, stale source/audio evidence, 163+ Java assertions; `test_a1_488_status.py`: точное сравнение frozen Java/JS/CSS/backend с GOLDEN; legacy `test_a1_405_status_trace_contract.py`: изменены только две устаревшие source-string проверки (source-aware status priority и refreshing), сохранив остальную матрицу.
4. `owner_2025_lspatch2_namespaced_clone_arm13.py`: только additive allowlist новой private branch/version `24025614`. Ни один audio/StopStart/FileInfo/Cipher/decoder/cache/restart helper/signature/signed Yandex источник не меняется.
5. `.github/workflows/android-a1-488-catalogue-readonly.yml`: SELECT-only real SQL evidence; `.github/workflows/android-a1-488-status-validation.yml`: static, integration/JVM, exact-file and rollback; `.github/workflows/android-a1-488-owner-private.yml`: isolated same signer/private UPDATE_EXISTING workflow, build-stage only from explicit `[build-only-a1-488]` commit; `a1_488_prebuild_diff_gate.py`: fail-closed full-index patch, old/new SHA256/Git blobs, per-file rollback verification on disposable worktree and immutable source manifest.
6. Документы `A1-488-ROOT-CAUSE-RESEARCH-20261220.md` и `A1-488-EXACT-DIFF-AND-ROLLBACK-PROTOCOL-20261220.md`: scope and exact audit. **Полный фактический diff + точные old/new hashes** должны присутствовать в GitHub Actions artifact и в owner APK bundle, полученных из immutable candidate HEAD. Ни APK, ни hashes не выдумывать заранее.

### Проверка/восстановление

Обязательные PASS: полный `A1_488_DIFF_EVIDENCE_COMPLETE_PASS` до упаковки, Java fixture + HTTP/JS+owner regressions, полный Android Java/Gradle compiler + actual protected-source tests, immutable branch/audio checksum. Отдельно проверяется signed package/version/signer/output SHA256. На HONOR 50 владелец проверяет «Ау», обе «Крылья», «Всем берегам», «Хлоп-Хлоп», 2010, My Wave real missing, A→B→A, panel/shade, Start/Stop. Никакого утверждения `OWNER_GO` без проверки.

**Точечный возврат**: на новой restoration branch от конкретного кандидата вернуть только файл через `git restore --source=f54cb32711ae50d95a9e7706f433f9d68b318bf5 -- <path>` или конкретный hunk через обратный diff; при новом added file `git rm -- <path>`. Для каждого файла проверить оригинальный GOLDEN Git blob + SHA256, остальные файлы не затрагивать. На телефон только новая подписанная версия с большим versionCode, без uninstall и очистки данных. Статус GOLDEN A1-487 не меняется.

**Pre-build validation 20.12.2026:** source-only/test/complete-diff workflow [#50625229738](https://github.com/manufact-test/nomusic/actions/runs/50625229738) SUCCESS at `dc7d024769793b877dc42caff75b69cb215ad2e7`; separate private owner workflow validation [#50625229802](https://github.com/manufact-test/nomusic/actions/runs/50625229802) SUCCESS. These are CI/source proofs only, NOT APK delivery or HONOR 50 acceptance. Next one-shot candidate build is explicitly marked by `[build-only-a1-488]` and must rerun all gates at exact final source; BUILD SHA/run/artifact/signature to append only when verified.


## A1-489 — ускорение статуса без изменения источника аудио (20.12.2026)

**СТАТУС: PRIVATE OWNER CANDIDATE 24025615, ещё НЕ GOLDEN; HONOR 50 владельцем НЕ проверен.** Единственный и неизменный принятый GOLDEN: A1-487 v24025613, `golden/android-a1-v24025613-a1-487-owner-accepted-20261220`, HEAD `f54cb32711ae50d95a9e7706f433f9d68b318bf5`. Пакет/подписант прежний; только UPDATE_EXISTING поверх установленной 24025614 или 24025613. Ветка `work/android-a1-489-status-resolution-20261220` начата ровно от собранной A1-488 `16f423f58b448c326c887400b42477892133b8b8`, не от GOLDEN с потерей A1-488 правок.

### Диагностика, проверенная по файлу владельца `CELIKOM-A1-Diagnostics-1797770796176.txt`

- **«Ау» — PASS на телефоне**: ранее ложное отсутствие, теперь сразу доступна. **«Хлоп-Хлоп» — PASS**, прежняя доступность не сломана.
- **«Крылья (Другая версия)» — статус APPROVED верен, но неприемлемая задержка.** Точная цепочка статуса revision=5, duration=284400: `METADATA_QUERY_STARTED elapsed_ms=567647492` → 24 HTTP metadata попытки, 23×`NOT_INDEXED`, 1×`APPROVED`, `METADATA_RESOLUTION APPROVED elapsed_ms=567651034`: ~3542ms в сетевой цепочке; затем CTA `S0_U0`. UI воспринимается ~8 секунд. Статус строился через **24 последовательных** независимых вызова из `NativeWindowSongPresence.resolveMetadataPath`. Другой одобренный одноимённый трек: id `50163052`, album «Мимими»/2 артиста/272700ms; правильная «Другая версия» id `50163063`, album «Холодно»/3 артиста/284400ms. Нельзя смешивать.
- **«Всем берегам» — отдельная история данных, НЕ косметический баг статуса.** В обрезанной prefix/tail диагностике нет её финальной статусной цепочки. В **production SQL READ ONLY**, GitHub Actions [#50627462088](https://github.com/manufact-test/nomusic/actions/runs/50627462088), проверены ВСЕ 1540 `tracks` (`service=yandex`), нет пустых title/artist, **нет записи с title «Всем берегам» / частью «берег», нет service_track_id `48591944`**, нет идентичной approved версии с подходящими 5:03 и Баста/CENTR. PHP `TrackUploadStatusService::state()` в отсутствие active replacement возвращает `none`, а `ResolveService::resolve()` использует тот же `CatalogRepository::findActive`. Поэтому обоснованного `APPROVED` для этой песни в каталоге сейчас нет: **не маскировать отсутствие версии** и не подменять идентификатор чужим треком. Для доступности нужен отдельно подтверждённый одобренный аудиофайл/запись в production catalog, а не патч статусной строки. Никаких записей в прод БД не внесено.
- Лог в заголовке `BOUNDED_PREFIX_AND_TAIL` и содержит `MAINLINE_DIAGNOSTIC_SESSION_GAP`; поэтому фактический MediaSession ID/альбом «Всем берегам» на устройстве данным файлом НЕ доказан.

### Изменения, границы и откат

1. `NativeWindowSongPresence.java`: изменён **только** read-only metadata resolver, сохранён первым оригинальный RAW exact-запрос, после `NOT_INDEXED` выполняются **не более четырёх одновременных запросов** с проверкой ВСЕХ канонических, переставленных artist-credit и edition-кандидатов. Переменный порядок ответов не меняет точности; разные кандидаты с разными ID/статусами → `unknown / ambiguous`; HTTP failure → fail-closed `unknown`; однозначное отсутствие → прежний fallback в текущий номер Yandex song; отсутствие/повторная песня / My Wave не наследуют `APPROVED`. Затронут только status/UI, **не audio hook, FileInfo, Cipher, decoder, Stop/Start, cache namespace, vendor Yandex, restart, server PHP/DB**.
2. `NativeWindowSongPresenceTest.java`: расширена реальная Java матрица на 24 async-probes, пик ≤4, ≤8 виртуальных волн, reverse-order replies, две «Крылья», conflicting publishers, network failure, raw early success, exactly-once callback; старые 163+ проверки retained. `test_a1_405_status_trace_contract.py`: обновлены только устаревшие строки, требовавшие именно serial recursion; identity, miss, ambiguity, trace всё проверяется. `test_a1_488_status.py`: только дополнительная статическая гарантия, что packer изменён ровно на один новый branch/version allowlist.
3. `owner_2025_lspatch2_namespaced_clone_arm13.py`: добавлен лишь `(A1_489_BRANCH, 24025615)`, старые версии/подписи/парсинг и все исполняемые audio части **не менялись**. Веточные private CI `.github/workflows/android-a1-489-catalogue-readonly.yml`, `android-a1-489-status-validation.yml`, `android-a1-489-owner-private.yml`; `a1_489_prebuild_diff_gate.py` выполняет полный **необрезанный** `git diff --binary --full-index` GOLDEN → точный candidate HEAD, проверяет SHA256 и Git blob каждого old/new файла, обратимость всего patch и отдельный `git restore` каждого файла на временном worktree без изменения остальных файлов. Всё evidence только GitHub, без Google Drive и лишних GOLDEN копий.
4. APK: package `pro.celikom.yandex.nativeclonelab`, versionCode `24025615`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` (все SHA/signing должны быть проверены на реально готовой подписанной APK). GitHub Actions run/artifact, source HEAD и точная APK SHA256 записываются **только после успешной сборки**, не заранее.

**Owner-check обязательно:** (1) «Крылья (Другая версия)» из «Холодно» должна быстро стать APPROVED; (2) второй трек «Крылья» из «Мимими» также получает свою одобренную версию, не чужой edition; (3) «Ау», «Хлоп-Хлоп» сразу доступны; (4) «Всем берегам» пока честно показывает отсутствие / требует отдельной каталогизации — если на телефоне реально играет CELIKOM, сохранить диагностику именно на этой песне для аудио-ID сверки; (5) новая песня из «Моей волны» по-прежнему предлагает загрузку только при уверенном NONE; (6) 10 быстрых A→B→A, шторка и кнопки не должны мигать; (7) несколько циклов Stop/Start и оригинал Яндекса без регрессий. **Никакого owner acceptance / GOLDEN promotion без ответа владельца.**

**A1-489 exact owner pre-build CI completed 20.12.2026:** [source/Java/status/rollback #50627990790](https://github.com/manufact-test/nomusic/actions/runs/50627990790) **SUCCESS** and [private owner packaging validation #50627990797](https://github.com/manufact-test/nomusic/actions/runs/50627990797) **SUCCESS** at source `2d656ae4d1b8a30a0fef5b110bc0f2a8e0df4270`. One explicit owner-candidate signing run follows. Real build SHA + artifact ID + APK SHA256 added only after verified output.

## A1-491 — canonical Floki status identity, v24025616, OWNER TEST CANDIDATE (20.12.2026)

- **Only accepted GOLDEN** is A1-487 24025613 at `f54cb32711ae50d95a9e7706f433f9d68b318bf5`; branch `golden/android-a1-v24025613-a1-487-owner-accepted-20261220` **unchanged**. A1-489 24025615 remains unaccepted experimental owner candidate. **A1-491 is NOT GOLDEN** until owner approval on HONOR 50.
- Isolated branch `fix/android-a1-491-floki-catalogue-identity-20261220`; source derived directly from frozen A1-489 `e101cf8d7c1371480eebcb39a12702f781a0141c`. New versionCode **24025616**, same package `pro.celikom.yandex.nativeclonelab`, expected signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, UPDATE_EXISTING only. No public release, no database writes, no original Yandex package changes.
- **Single catalogue authority:** `https://api.celikom.com/api/v1/` → FlokiNET (verified DNS `95.133.160.111`), DB `celikom_cutover_20261124`, 2312 `tracks`, 2245 `track_replacements`, 2239 `audio_assets`, 2234 approved active. Prior Hostinger SQL run counted only **old** 1540; all those 1540 publisher IDs plus their 1539 approved SHA256 media survive byte-identical on Floki (read-only parity run [50634593328](https://github.com/manufact-test/nomusic/actions/runs/50634593328)). **No dual catalogue used by new Android.** Every future Floki import becomes discoverable via the same API/DB; no static list or copied catalogue.
- Floki `Всем берегам — Баста, CENTR` is approved active Yandex ID **48591944**, MP3 verified. Live API service returns `APPROVED` for correct title/artist, duration 303010ms and DB album `''`; Yandex may display album `Баста+` and reordered artist credits (read-only run [50634217240](https://github.com/manufact-test/nomusic/actions/runs/50634217240)).
- Changes limited to status-only `NativeWindowSongPresence.java` and companion Java/Python/JS test harness, exact owner builder **branch/version allowlist**, build/CI workflows, docs. **NO** changed audio, FileInfo, Cipher, source/decoder, Stop/Start, restart, account, bonus, subscription, WebPanel UI source, notifications or media; evidence enforced before signing. Status resolver no longer trusts numeric MediaSession ID after `NOT_INDEXED`, so false `NONE` and duplicate upload CTA fail closed; existing unique catalogue ID remains valid `APPROVED`/`PENDING`, true NONE remains accessible only from independently source-bound publisher ID. Legacy albumless fallback tests precise same title, credits permutations ≤3, duration ±1500ms, excludes editions `Live/Remix/Remastered/Другая версия` and conflicts.
- CI: A1-491 identity-validation [run 50636341054](https://github.com/manufact-test/nomusic/actions/runs/50636341054) **PASS**; updated status trace static test and full owner prebuild [run 50636485763](https://github.com/manufact-test/nomusic/actions/runs/50636485763) **PASS** with `A1_491_DIFF_EVIDENCE_COMPLETE_PASS`. Owner APK **not yet built at this checkpoint**; pending CI on the exact build source SHA and owner signed artifact receipt below. A1-491 document `docs/android/A1-491-CANONICAL-FLOKI-STATUS-REPAIR-20261220.md`.
- Tests simulated Android HTTP response / WebPanel JS and existing Java status flow. **HONOR 50 test missing**, so cannot yet assert actual selected-song identity or audio behavior on phone. Critical QA: `Всем берегам` correctly approved, not fake NONE; `Ау`, `Хлоп-Хлоп`, distinct `Крылья` (50163052 vs 50163063), new genuinely missing My Wave (requires publisher proof), UI/shade CTA, rapid A→B→A, repeated reopen, Start/Stop+music original/CELIKOM, no silence or duplicate bonus.
- Rollback: original immutable accepted GOLDEN remains unchanged. Full-index A1-491 diff + per-file blob SHA256 and surgical restore instructions included in signed build workflow evidence artifact. For a failed owner APK, create new recovery branch and a newer versionCode signed by same owner; Android downgrade or losing owner data is not acceptable. Never reset/force-push GOLDEN.
- **P1** Крылья speed and **P2** Android updater intentionally deferred until explicit separate owner instruction. No server managed UI or download installer added.

**Owner-requested one-APK build trigger:** approved P0 implementation checkpoint `f67368905b2257dca68c31814fb10b0c458d826c`; sign only code 24025616 on this non-GOLDEN branch, exact tests and diff gate on resulting trigger HEAD, export private artifact for HONOR 50 QA; **do not deploy or mark GOLDEN**. Source code is unchanged by this documentation-only trigger.

### A1-491 FOLLOW-UP TASK QUEUE owner 20.12 — backlog only, no APK changes

After A1-491 owner testing, strictly one item at a time: **№2** «Крылья (Другая версия)» fast lookup (unchanged); **№3** Android «Бонусы и друзья» copy/data parity with extension, including exact understandable monthly approved-song earnings text («За одобренные песни за месяц»), no bonus-accounting changes; **№4** READ-ONLY investigation of possible Android background downloads/continuous activity, sporadic app restart while driving and unexpected next-song pause (distinguish Android OS/Yandex/Bluetooth/audio focus and CELIKOM; do not assume bug or alter Stop/Start); **№5** Android Update Center (former №3, explicitly last). Details in `docs/android/CELIKOM-ANDROID-AFTER-A1-491-TASK-QUEUE-20261220.md` at commit `7ea3440624e0fb36a8f12e323668fe04c4b0c1da`. Owner request registered while **A1-491 24025616 build #50636586915** was ongoing. Neither backlog change nor this docs-only entry enters the already pinned 24025616 APK; no GOLDEN promotion.

### A1-491 SIGNED OWNER TEST APK BUILD SUCCESS — 24025616, 20.12.2026

**Verified CI and build complete, owner phone QA NOT YET DONE; GOLDEN NOT CHANGED.** Exact signed binary source commit **`07544c3df993e0ed7f02bf7a690a422f62880fd7`**, branch `fix/android-a1-491-floki-catalogue-identity-20261220`. This was the triggering HEAD for run [50636586915](https://github.com/manufact-test/nomusic/actions/runs/50636586915). Subsequent docs-only commits on the branch do **not** enter this APK.

- Prebuild test/evidence job `156247101869`: **SUCCESS**, `A1_491_DIFF_EVIDENCE_COMPLETE_PASS`; 24 changed paths relative to immutable GOLDEN, full-index patch SHA-256 `d53cf4a09136cde1a23ab33ed6c51a0980a7458adff4320a2a235f72df7cf0a7`; full patch + manifest in artifact **`celikom-a1-491-exact-prebuild-diff`** (ID `17370073086`, ZIP SHA-256 `826ac5f282e2e9771f9fb1f4e6c9d6938fec0e0e249acb7c58d50cc6f66de2bd`). The pre-build check verified unchanged protected audio/StopStart and all JVM/JS/HTTP tests.
- Private owner signed build job `156247277108`: **SUCCESS**. APK `CELIKOM-A1-491-24025616-CATALOGUE-IDENTITY-OWNER-CANDIDATE.apk`, exactly **one APK** in output. Package `pro.celikom.yandex.nativeclonelab`; versionCode **24025616**; owner signing cert matches installed expected SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Install mode **UPDATE_EXISTING**; no fresh-install permission, no forced update, no public product release.
- Private download [owner APK ZIP artifact 17370846125](https://github.com/manufact-test/nomusic/actions/runs/50636586915/artifacts/17370846125), named `celikom-a1-491-24025616-catalogue-identity-owner-test-private`; ZIP size **52294466 bytes**, ZIP SHA-256 **`15212ff76771fbe9263ffde4a3faf884d4b89644e7fbd725471b7c9963f1e9ec`**. **This is the ZIP SHA, not the APK SHA**. Exact per-APK checksum is recorded in bundled `SHA256SUMS.txt` and owner receipt; do not substitute ZIP SHA for APK checksum.
- Build-only verdict: owner phone **NOT** accessed; audio on HONOR 50, real Yandex selected song status, Stop/Start and new owner-facing UI **NOT YET ACCEPTED**. Success is **CI, signer and artifact**, not proof of actual selected-song behavior. Owner must install over existing CELIKOM without uninstall and test «Всем берегам», «Ау», «Хлоп-Хлоп», 2 editions «Крылья», real absent My Wave song, shade+panel CTA and sound/StopStart.
- **No APK 24025617 generated**, no production DB write, no new GOLDEN. If this candidate fails, fix only isolated status paths on new version or restore named files from golden with a new higher signed code; preserve prior docs/tasks. Do not mark accepted until owner specifically confirms.
