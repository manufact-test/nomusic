# CELIKOM Android A1 — NEXT CHAT

Продолжение существующей разработки. Не начинать с нуля и не повторять диагностику.

**GitHub:** `manufact-test/nomusic`  
**Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Branch HEAD после документационного handoff:** `137c9b9b09b1fb780bf4d5d68f43752147b64cbf` (docs-only commit)  
**Последний Android code HEAD:** `592c737d831378e555088118e94b404ca6775568`  
**Frozen audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Прочитать только один документ

`docs/android/A1-394-FILEINFO-STATUS-RESTORE-HANDOFF-20261213.md`

В нём уже есть:
- результат установки A1-393 и точная причина, найденная в коде;
- что в A1-392 работало и что сломано в A1-393;
- конкретные файлы и методы для правки;
- обязательный алгоритм, тесты, ограничения и критерии приёмки;
- точный порядок сборки и передачи APK через существующий приватный GitHub draft release.

Не перечитывать историю проекта, не повторять общий аудит и не просить владельца снова присылать уже изученную диагностику.

## Единственная задача

Исправить существующую цепочку FileInfo publisher Track ID → правильная текущая MediaSession revision → существующий CELIKOM presence endpoint; сохранить корректный UI и убрать начальное мигание панели. Затем запустить CI и передать одну рабочую APK для HONOR 50.

## Порядок работы

1. Продолжить от указанного branch HEAD. Не создавать новую ветку и не откатывать всю A1-393.
2. Исправить только неправильную корреляцию в `ExitCallsiteWitness.java`. Не сравнивать publisher Track ID с `Snapshot.id`: это разные поля и они могут различаться. Не привязывать произвольный pending ID к текущей песне.
3. Сохранить строгие revision, owner epoch, request sequence, MediaSession identity и stale-callback guards. Использовать только уже существующий FileInfo API hook и существующий MediaSession hook.
4. Восстановить реальную проверку статуса через существующий `tracks/version-status?service=yandex&track_id=<publisherTrackId>`.
5. Довести initial hydration `NativeCelikomWebPanel`: первый видимый кадр должен быть стабильным; промокод/доступ и «Сохранить диагностику» не должны появляться с задержкой и сдвигать интерфейс.
6. Сохранить две основные кнопки постоянно видимыми; недоступные действия — только disabled. Оставить удалённым действие «Проверить версию» из шторки.
7. Добавить тесты на разные значения publisher ID и MediaSession ID, prefetch/переключение A→B→A, старые callback, initial hydration, кнопки и notification.
8. Запустить обязательные workflow, исправить все провалы.
9. Собрать одну APK по точному процессу из handoff-документа и отдать прямую ссылку на APK, SHA-256, commit SHA, ссылку на draft release и короткую инструкцию.

## Запреты

Не менять звук, MAINLINE-1, Start, Stop, «Вернуть оригинал», оригинальный player, FileInfo audio grant pipeline, сервер/backend, аккаунт, подпись, package identity и frozen baseline. Не добавлять detector, observer, player, polling, новый источник ID или запросы к Яндексу. Не публиковать продуктовый релиз. Установка только UPDATE_EXISTING, без удаления приложения и очистки данных.

**Не заканчивать анализом или очередным handoff: результатом должна быть исправленная APK, которую можно установить поверх текущей.**
