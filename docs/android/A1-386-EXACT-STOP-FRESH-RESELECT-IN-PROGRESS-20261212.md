# A1-386 — owner rejection и следующий обязательный этап исправления
Дата обновления: 12.12.2026

**СТАТУС A1-386: OWNER REJECTED. Пользовательские Start / Stop / Original и состояние текущей песни не исправлены.**

## Версия

- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Последний Android code HEAD: `5fb8e494cbf2173e2ec28c588f8ef06cc5a0ac11`
- Branch HEAD до следующего документационного коммита: `5fb8e494cbf2173e2ec28c588f8ef06cc5a0ac11`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN

## Фактический результат владельца на HONOR 50

A1-386 установлена поверх существующего CELIKOM. Владелец сообщил:

- Start не запускает корректно CELIKOM-версию.
- Stop не останавливает текущую подмену.
- Original не возвращает слышимую оригинальную версию Яндекса.
- Suggest может предложить песню, которая уже существует.
- Upload работает — сохранить эту возможность.
- Нижние статусы приложения неверны и не согласованы с текущей песней/версией.
- Next/Previous в этой проверке отдельно не подтверждены.

Нового диагностического TXT после проверки A1-386 нет. Не приписывать результату владельца причины, которых он не сообщал.

## Что содержит A1-386

В A1-386 были добавлены:
- direct ExoPlayer.stop() для сохранённого original Player с проверками Track ID, engine, Queue SLOT_B, Period и Source;
- одноразовый Restore ticket с точным Media ID и publisher callback;
- проверка нового непатченного FileInfo response и нового Source для той же песни;
- Start через существующий Yandex Player lifecycle;
- revision/grant guards для Suggest/Upload и защиты от поздних ответов.

Это описание реализации, а не доказательство её работы. Фактический owner result выше имеет приоритет.

## Последняя кодовая правка после документационного HEAD

Кодовый HEAD `5fb8e494cbf2173e2ec28c588f8ef06cc5a0ac11` — commit **“Recheck current version before submitting a suggestion from notifications”**. Он добавил дополнительную проверку актуальной песни, version status, свежего FileInfo grant и verified replacement перед отправкой Suggest из уведомлений.

Это узкая защита одного пути Suggest. Она **не исправляет** Start, реальный Stop, Original, общую синхронизацию статусов или переключение треков. Не считать её завершением задачи.

## Исторические результаты A1-386

- Native renderer JVM regressions: PASS, run 48961358393.
- Account/UI policy checks: PASS, run 48961358375.
- Scoped module build: BUILD SUCCESSFUL.
- ARM13 runtime: `NO_GO_MANUAL_OWNER_TEST`, не PASS. Run 48961358489: 25 observations, 0 resumed observations; FileInfo и Host-0 playback hooks NOT_SEEN.
- Private APK export: run 48962842098, draft release `untagged-9ab454b6c1e1adab5dcd`.
- APK SHA-256: `129c092a4b043d0efe1b2fdcfa6fa52965f06cbb34b8da8f804a3912e57df668`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Install mode: UPDATE_EXISTING only. Release remains private draft.

Сборка, JVM/CI и экспорт APK не подтверждают слышимую работу. A1-386 не отправлять повторно как решение.

## Следующая задача — реализация, не диагностика

Работать по текущей ветке и последнему Android code HEAD. Начать с существующих обработчиков:
`NativeCelikomWebPanel.Commands` → `ExitCallsiteWitness.openBrandedCelikomPanel(...)` → непосредственные Start/Stop/Original/status функции.

Нужен один связный исправляющий patch для всех песен:

1. Start включает CELIKOM для текущего Track ID/revision.
2. Stop действительно прекращает CELIKOM-подмену текущего воспроизведения и блокирует последующие подмены до нового Start.
3. Original возвращает непатченный оригинальный звук Яндекса для той же песни/позиции.
4. Next/Previous обновляют текущую песню; старые команды и ответы не могут менять состояние нового трека.
5. Название песни, version status, Suggest и Upload синхронизированы с точным текущим Track ID/revision. Уже существующие/approved/pending песни повторно не предлагаются. Рабочий Upload не сломать.
6. В интерфейсе нет внутренних диагностических статусов и противоречивого состояния.

Все Track ID уже загружены в админке. Решение должно работать глобально для всех песен, не только для одного тестового трека.

### Обязательный режим следующей работы

- Не делать предварительную диагностику и не готовить диагностический отчёт.
- Не повторять уже проведённые исследования и не перечитывать архитектурные карты целиком.
- Смотреть только код обработчиков и непосредственные функции, которые нужно исправить.
- Не запускать новые логи, счётчики, DEX/ART/callsite census, глобальный поиск неизвестных внутренних объектов или reverse engineering.
- Не менять MAINLINE-1, frozen baseline, существующий FileInfo/Cipher audio path, backend/server/admin, signer, package identity, stable Android/Windows или оригинальную установку Яндекса.
- Не создавать второй Player и не переписывать аудиоархитектуру.
- Не чистить данные, не удалять приложение, не force-stop Яндекс.
- Не делать отдельную диагностическую APK.
- Не останавливаться на описании проблемы: внести кодовый patch, добавить адресные регрессионные тесты и проверить сборку.
- После исправления и проверок подготовить одну приватную UPDATE_EXISTING APK для HONOR 50. Публикации нет.

Если конкретный тест падает — исправлять код соответствующей ветки. Если для правки действительно недоступен один непосредственный контракт, обозначить только этот конкретный блокер, без расширения в глобальное исследование.

## Критерий приёмки

Владелец на HONOR 50 подтверждает:
- Start включает CELIKOM-версию текущей песни;
- Stop реально прекращает CELIKOM-подмену;
- Original возвращает слышимую оригинальную версию той же песни;
- Next/Previous корректно переключают треки;
- название песни и статусы совпадают с фактическим текущим треком;
- существующая/approved/pending песня не предлагается повторно;
- Upload продолжает работать.

Проверка владельца не ограничена пятью минутами. До реального подтверждения звука задачу не объявлять решённой.


## Обновление 2026-12-12 — реализация и приватный APK

- Последний Android code HEAD: `7f932515827e4428b4e48fc39407e789afb2619e`.
- Реализованы exact-current-track Start/Stop/Original handlers, fresh Source/FileInfo reselect и восстановление позиции; устаревшие callbacks Start/Stop/Original/Suggest и статусы защищены сравнением Track ID + metadata revision.
- Stop не использует Pause как замену остановке: сначала exact active Player.stop(), затем только поддерживаемый MediaSession STOP fallback.
- Статусы versionStatus теперь принимают только актуальный ответ для текущей revision; pending/approved не понижаются поздним ответом старого трека. UI принудительно обновляет статус перед Suggest.
- Адресные проверки: `NativeCurrentSongTest` — 73 assertions; `NativePublisherReloadTicketTest` — 27 cases; account UI/security contract, native renderer observer JVM regressions и полный x64/module compile — success.
- Подготовлена одна приватная UPDATE_EXISTING APK для HONOR 50. GitHub draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-58ec3b5756d6eeb0463f
- APK: `CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk`, SHA-256: `7638d10d7c1e6a20d6d340b5650d90ac9902810b31b0ab602bd81cef7af375dc`.
- Подпись проверена постоянным owner signer; install mode — UPDATE_EXISTING; fresh install запрещён; устройство владельца не затрагивалось; продуктовый релиз не опубликован.
- Важно: disposable ARM13 runtime gate остался NO_GO — нативные аудиохуки не наблюдались. Экспорт разрешён только как owner-approved manual test после проверки отсутствия crash/resume/exit. CI не подтверждает реальный звук.

Следующий шаг — только ручная проверка владельцем на HONOR 50: Start → Stop → Original с контролем той же песни/позиции, затем Next/Previous и соответствие статусов; отдельно проверить Suggest/Upload. Не объявлять задачу решённой до подтверждения реального звука.
