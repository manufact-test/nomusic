# A1-386 — current implementation and owner-test handoff

## Актуальное обновление 12.12.2026 — status-only follow-up

В этой итерации Start / Stop / Original и аудиопуть не менялись.

Исправлена гонка: FileInfo prefetch мог начаться до публикации текущего трека в MediaSession. При успешном подписанном grant код теперь повторно читает текущий MediaSession snapshot и привязывает grant только при совпадении точного Track ID; известная на момент запроса revision также должна совпасть. После точного совпадения текущий статус переводится в `approved`, и Suggest / Upload блокируются.

Проверки: `NativeCurrentSongTest` PASS (78 cases), account UI contract PASS, native renderer observer JVM PASS, Android module compile PASS. Owner ARM13 runtime verdict остаётся `NO_GO_MANUAL_OWNER_TEST`; APK экспортирована только по owner-approved manual-test exception. Это не аудиоподтверждение и не продуктовый релиз.

Текущая приватная APK:
- [Draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-5df0484d808ed85ca7fa)
- [APK download](https://github.com/manufact-test/nomusic/releases/download/untagged-5df0484d808ed85ca7fa/CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk)
- SHA-256: `1f555eb04505a1d718efeae5d8c12ac148cb588b37cfd7dfefbc48b01b2dec36`
- Size: 71,966,700 bytes; signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- UPDATE_EXISTING only; no uninstall/data clear/logout.

Проверять только статус текущей песни и доступность Suggest / Upload. Start / Stop / Original не нажимать в этой итерации. Не загружать файлы и не отправлять предложения.

---
Дата обновления: 12.12.2026

**Текущий статус:** STATUS-ONLY PATCH BUILT; PRIVATE UPDATE_EXISTING APK READY FOR HONOR 50. Ожидается ручная проверка статуса песни. Start / Stop / Original не менялись; реальный звук и продуктовая приёмка не подтверждены.

## Рабочая точка

- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Последний Android code HEAD: `7338068d10041ec41335fb59f55e3170ba008ebc`
- Documentation base HEAD before this update: `8b6bf1352fa850f94e61cc9324253d1d92be79f6`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN
- Документационный HEAD до текущего handoff: `10e887669a58af02cd5a38348973d8bb6c6ea32e`

## Предыдущая приватная APK A1-386 (superseded by status-only follow-up)

- GitHub private draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-58ec3b5756d6eeb0463f
- Файл: `CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk`
- Размер: 71.97 MB
- SHA-256: `7638d10d7c1e6a20d6d340b5650d90ac9902810b31b0ab602bd81cef7af375dc`
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- Install mode: `UPDATE_EXISTING`; fresh install не разрешён.
- Это приватная ручная тестовая сборка, не продуктовый релиз. Не публиковать.

## Ранее внесённые изменения A1-386 (не изменялись в текущем status-only follow-up)

1. **Start:** привязка запуска к актуальному Track ID и metadata revision текущей песни.
2. **Stop:** exact active Player.stop() с поддерживаемым MediaSession STOP fallback. Обычная Pause не используется как эквивалент Stop.
3. **Original:** fresh original Source/FileInfo reselect для той же песни и восстановление позиции через существующий publisher/Yandex lifecycle.
4. **Смена песни:** старые callbacks Start/Stop/Original/Suggest и ответы статуса проверяются на совпадение текущего Track ID + revision.
5. **Статусы:** при смене песни/revision сбрасывается старый transport status и публикуется состояние новой песни; поздний ответ старого трека не должен перезаписать актуальный version status.
6. **Suggest:** UI принудительно обновляет статус перед предложением; проверка и асинхронный callback привязаны к актуальной revision.
7. **Upload:** существующий рабочий путь сохранён, его архитектура не переписывалась.

Это фактический перечень внесённых правок, не доказательство корректной работы на реальном устройстве.

## Автоматические проверки

- `NativeCurrentSongTest`: 73 assertions — PASS.
- `NativePublisherReloadTicketTest`: 27 cases — PASS.
- Account UI/security contract — PASS.
- Native renderer observer JVM regressions — PASS.
- Полный x64/module compile — PASS.

### Ограничение runtime gate

Disposable ARM13 runtime gate завершился `NO_GO`: нативные аудиохуки не наблюдались в тестовом клоне. В частности, отсутствие наблюдений не даёт подтверждения Host-0 playback/source hooks и FileInfo response path. Это ограничение CI-клона, а не доказательство результата ручной проверки на HONOR 50.

APK была экспортирована как owner-approved manual test после прохождения предусмотренной проверки экспорта. Устройство владельца в CI не затрагивалось; реальный аккаунт и звук не тестировались. Нельзя называть runtime gate PASS или утверждать, что подмена звука работает.

## Что известно о предыдущей версии до текущего patch

В предыдущей ручной проверке владелец сообщал:
- Start не запускал корректно CELIKOM-версию.
- Stop не останавливал текущую подмену.
- Original не возвращал слышимую оригинальную версию Яндекса.
- Suggest мог предложить песню, которая уже существует.
- Upload работал — это поведение необходимо сохранить.
- Нижние статусы были неверны и не согласованы с текущей песней/версией.
- Next/Previous отдельно не были подтверждены.

Это исходный результат предыдущей версии, который послужил причиной текущего patch. Не переносить его автоматически на новую APK и не придумывать результат её ручной проверки.

## Следующий шаг — диагностика владельца уже в следующем чате

Владелец передаст диагностику проверки текущей APK в следующем чате.

Обязательный порядок:
1. Дождаться файла/сообщения владельца и прочитать его целиком. Если это вложение — использовать Files; не просить прислать повторно уже приложенный файл.
2. Сопоставить фактические симптомы с изменениями A1-386 и конкретными существующими обработчиками.
3. Исправить подтверждённые проблемы непосредственно в коде текущей ветки.
4. Добавить только адресные регрессионные тесты для найденных ошибок.
5. Повторить тесты и сборку; падения исправлять, а не обходить.
6. После исправления подготовить одну следующую приватную UPDATE_EXISTING APK для HONOR 50.

Не создавать новую диагностику, диагностическую APK, новые счётчики или глобальные исследования. Не писать промежуточный отчёт вместо исправления. Если данные владельца однозначно показывают ошибку — сразу править соответствующий код.

## Критерии окончательной приёмки

- Start включает CELIKOM-версию именно текущей песни.
- Stop реально прекращает CELIKOM-подмену и блокирует её до следующего Start.
- Original возвращает слышимый оригинальный звук Яндекса для той же песни и позиции.
- Next/Previous корректно переключают треки.
- Название, версия и статусы соответствуют фактическому текущему треку.
- Existing/approved/pending песни не предлагаются повторно.
- Suggest появляется только при действительном разрешении.
- Upload продолжает работать.

Проверка владельца не ограничена пятью минутами. До подтверждения реального звука на HONOR 50 задачу не объявлять решённой.

## Ограничения проекта

- Не менять MAINLINE-1 и frozen baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.
- Не переписывать FileInfo/Cipher audio path и не создавать второй Player.
- Не менять backend, signer, package identity, stable Android/Windows или оригинальный Яндекс.
- Не удалять приложение, не очищать данные, не force-stop Яндекс.
- Не публиковать приложение и не отправлять его в Store/модерацию.

## Точки входа в код

Работать непосредственно с:
- `NativeCelikomWebPanel.Commands`
- `ExitCallsiteWitness.openBrandedCelikomPanel(...)`
- существующими Start/Stop/Original/status handlers и их непосредственными функциями.

Не начинать с архитектурной диагностики. Карты A1-385/A1-337 уже выполнены и остаются справочными.
