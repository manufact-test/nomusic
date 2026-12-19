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
| 24025603 / A1-477 | `experiment/android-a1-477-source-read-export-v24025603-20261219` | Выгрузка первых source-read свидетельств после restart | Stop/Start не прошли |
| 24025603 / A1-478 | `experiment/android-a1-478-stop-dto-revoke-v24025603-20261219`, `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1` | Restore только собственных уже изменённых DTO на Stop; добавлена диагностика, нет вмешательства в текущий Exo source | **NO-GO** (подтверждено) |
| **24025604 / A1-479** | `experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219` | **Кандидат:** симметричный Stop/Start restart, ранний mode bootstrap, одноразовое server-authorized START handoff, generation fencing собственных задач | Ещё не собран / не слушали |

**Важно:** промежуточные номера, не подтверждённые установленными APK и коммитами, не выдумывать. Для каждого нового номера отныне отдельная запись и diff в GitHub; если понадобится полный ретроспективный реестр, восстанавливать только из signed build provenance + Git history.

## Кандидат A1-479 / 24025604

**База:** A1-478, source commit `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1`.

**Причина:** поздний Start `onActivityResumed` оставляет окно, когда FileInfo готовится с выключенным CELIKOM. Stop не уничтожает подготовленные в памяти CELIKOM sources. Локальный restart без ранней подготовки недостаточен.

**Запланированные/проверяемые изменения (записывать реальный результат):**
1. `CelikomOwnedRestartRequest`: сохранять `START/STOP`, nonce, generation и timestamp только для явно запрошенного режима; helper должен отсеивать неверный mode/generation.
2. `CelikomRestartTrampolineActivity`: reuse verified launcher/PID helper; без доступа к данным/очереди/Яндекс decoder; одноразовый переход.
3. `ExitCallsiteWitness`: до оригинального `Application.onCreate` восстановить STOP или авторизованный краткоживущий START из app-private handoff; сетевые действия запрещены в startup hook.
4. `NativeOwnerControlPlane`: отдельный локальный bootstrap с разрешением, **полученным сервером до restart**; фоновая повторная проверка не должна открывать старый generation; при отрицательной проверке fail-closed.
5. Никаких изменений в GOLDEN FileInfo patch, Cipher/PCM, `SOURCE_FIRST_BATCH_READ_ONLY`, стороннем кеше, пользовательских данных, очереди, чужих процессах.
6. Тесты: одноразовость, expiration, mode mismatch, Stop→Start→Stop, callback generation, сборка настоящего модуля; первая песня и «2010» подтверждаются **только прослушиванием HONOR 50**.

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
