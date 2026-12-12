# A1-386 — direct Stop / fresh original Restore
Дата обновления: 12.12.2026

**СТАТУС: OWNER REJECTED — функциональная задача не решена.**

## Версия и артефакт

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Android code HEAD: 0ee29570bfe935491ccb5861d2afd45557e38b1f
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN
- Workflow run: 48962842098 — private owner APK export SUCCESS
- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-9ab454b6c1e1adab5dcd
- APK: CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk
- Size: 71,966,700 bytes
- SHA-256: 129c092a4b043d0efe1b2fdcfa6fa52965f06cbb34b8da8f804a3912e57df668
- Owner signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf
- Install mode: UPDATE_EXISTING only; release remains private draft.

## Реальный результат владельца

A1-386 установлена поверх существующего CELIKOM на HONOR 50. Владелец сообщил:

- Start не запускает корректно CELIKOM-версию.
- Stop не останавливает текущую подмену.
- Restore original не возвращает слышимую оригинальную версию Яндекса.
- Suggest может предложить уже существующую песню.
- Upload работает.
- Нижние статусы приложения неверны и не согласованы с текущей песней/версией.
- Next/Previous в этой проверке отдельно не подтверждены.

Нового диагностического TXT после этой проверки нет. Не приписывать этому запуску диагностические причины, которых в сообщении владельца нет.

## Что было реализовано в A1-386

- Direct ExoPlayer.stop() для сохранённого original Player с проверками текущего Track ID, engine, Queue SLOT_B, Period и Source.
- Restore ticket сохраняет точный Media ID и разрешённый publisher callback до Stop; после подтверждённой остановки выполняет одноразовый reselect.
- Fresh-source verification требует новый непатченный FileInfo response и новый Source для того же Track ID/current selected Period/SLOT_B; повторное использование старого пропатченного Source не считается Restore.
- Start использует существующий Yandex Player lifecycle.
- Сохранены revision/grant guards для Suggest/Upload и защиты от поздних ответов.

Это описание реализации, а не подтверждение её работы на устройстве. Owner result выше имеет приоритет над предположениями из кода.

## Автоматические проверки и ограничения

- Native renderer JVM regressions: PASS, run 48961358393.
- Account/UI policy checks: PASS, run 48961358375.
- Scoped module build: BUILD SUCCESSFUL.
- ARM13 runtime: NO_GO_MANUAL_OWNER_TEST, не PASS. Run 48961358489: 25 observations, 0 resumed observations, no observed fatal crash/exit; FileInfo и Host-0 playback hooks NOT_SEEN.
- CI не тестировал аккаунт Яндекса и не подтверждал слышимую подмену/остановку/Restore.
- Успешный export run 48962842098 подтверждает выпуск приватного артефакта, а не функциональную приёмку.

## Вывод и следующий шаг

A1-386 не исправила пользовательские Start/Stop/Restore и рассинхронизацию статусов. Повторно не отправлять эту APK как решение.

Следующий чат должен работать сверху вниз по уже существующим обработчикам панели и состоянию песни: NativeCelikomWebPanel.Commands → ExitCallsiteWitness.openBrandedCelikomPanel(...) → существующие Start/Stop/Restore/status функции. Сначала проверить непосредственные вызовы, условия отказа и возврат результата в UI; затем внести один связный минимальный патч и адресные тесты.

Не запускать глобальную диагностику, новый DEX/ART census, повторную карту MAINLINE-1 или широкий поиск внутренних объектов без конкретного подтверждённого блокера. A1-385 и A1-337 уже содержат карту существующей архитектуры — не повторять её.

Не менять MAINLINE-1, frozen baseline, FileInfo/Cipher audio path, signer, package identity, backend, stable Android/Windows или оригинальный Яндекс. Не создавать второй плеер. Не делать диагностическую APK. После адресного исправления и тестов — одна приватная UPDATE_EXISTING APK для проверки владельцем; публикации нет.

Критерии owner acceptance: Start CELIKOM; настоящий Stop подмены; Restore оригинального звука той же песни/позиции; Next/Previous; верные текущая песня, version status и Suggest/Upload.
