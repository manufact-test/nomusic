# CELIKOM Android — непрерывный журнал версий, изменений и откатов

**Назначение:** перед каждой APK фиксировать исходный коммит, номер версии, затронутые механизмы, реальные проверки и точный способ отката. Этот документ сохраняется в GitHub, редактируется **в той же ветке, что код конкретной APK**, и дополняется, а не переписывает историю. Не путать `CI PASS` с подтверждением звука на HONOR 50.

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
