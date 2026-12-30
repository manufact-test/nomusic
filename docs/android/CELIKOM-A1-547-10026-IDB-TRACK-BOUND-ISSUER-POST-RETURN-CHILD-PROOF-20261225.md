# CELIKOM A1-547 — ID-B exact-track issuer binding and post-return Child proof

**Актуальный статус: 25.12.2026.** Публичная CELIKOM 100.27 / `24025655` установлена на HONOR 50 по OTA. **Ждём свежий диагностический TXT; ID-B runtime acceptance ещё не подтверждён.**

**SUPERSEDED ДЛЯ ТЕКУЩЕЙ РАБОТЫ:** после A1-547 создан source-only пакет A1-548 с более строгой same-Track issuer проверкой и расширенной MediaSession/Period/Child диагностикой. Текущие указания, проверки и следующий шаг находятся в [NEXT-CHAT.md](NEXT-CHAT.md) и [A1-548 detailed handoff](CELIKOM-A1-548-10027-TRACK-BOUND-ISSUER-SESSION-CONTINUITY-WIDE-DIAGNOSTIC-HANDOFF-20261225.md). Этот файл сохраняет только факты и ограничения A1-547; его прежнее указание просто ждать TXT больше не является текущим статусом.

> Имя файла исторически содержит `10026`; оно сохранено, чтобы не ломать существующие ссылки. Документ описывает A1-547 и текущую сборку 100.27.

## 1. Текущий релиз и подтверждённые факты

- **PUBLIC STABLE:** CELIKOM **100.27 / versionCode `24025655`**.
- Package: `pro.celikom.yandex.nativeclonelab`; install mode: `UPDATE_EXISTING`.
- APK size: **72,585,254 bytes**.
- APK SHA-256: `09ff4eca3389496d4e90e3102fa5e0e5cf14210ddecadfe5b933c00b01c88620`.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Build source commit pinned by owner-signed build: `1cee1ea8817d4715f58c7b3b6e196602671ed43a`.
- Public Stable feed: https://celikom.com/updates/android/a1-stable.json
- Public Stable APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk

### Подтверждённая release chain — все SUCCESS

- Source/JVM checks: [51751457878](https://github.com/manufact-test/nomusic/actions/runs/51751457878).
- Owner-signed private build: [51751457940](https://github.com/manufact-test/nomusic/actions/runs/51751457940).
- Independent exact APK verification: [51752304887](https://github.com/manufact-test/nomusic/actions/runs/51752304887).
- Isolated Floki CI stage: [51752401391](https://github.com/manufact-test/nomusic/actions/runs/51752401391).
- Protected owner approval: [51752501626](https://github.com/manufact-test/nomusic/actions/runs/51752501626).
- Final Floki root promotion and public APK/feed HTTPS byte verification: [51757838058](https://github.com/manufact-test/nomusic/actions/runs/51757838058).

Root promotion доставила и опубликовала уже собранный exact signed APK. После owner approval не было повторной сборки или переподписи. Main approval marker pins version `24025655`, APK SHA, source run `51751457940` and owner approval run `51752501626`. Public APK and Stable feed exact bytes were verified over HTTPS.

### HONOR 50 status — installation confirmed, diagnostic pending

Владелец подтвердил: **CELIKOM 100.27 установилась на HONOR 50**.

Это подтверждает только факт установки. Не считать этим сообщением доказанными:
- успешный вход/авторизацию после обновления;
- работу Start/Stop и «Моей волны»;
- корректность ID-B на реальных последовательных треках;
- `idb_complete=YES`;
- отсутствие смещения ID-B.

**Следующий ожидаемый артефакт:** свежий TXT диагностики HONOR 50 с `WINDOW_BUILD_VERSION=V24025655`. Файл пока не получен. Не просить повторно устанавливать APK и не запускать новую сборку.

## 2. Что именно реализовано в A1-547

A1-547 расширяет только независимую read-only цепочку ID-B:

1. FileInfo issuer evidence может быть сохранено с привязкой к точному in-memory Track object, обнаруженному через unique original creator WrapperBirth. Привязка выполняется по identity объекта, не по широкому временному окну.
2. Если original successful source setter не раскрывает publisher ID, ID-B может использовать exact Track-bound FileInfo issuer только после доказательства исходного source-setter tuple и всех ссылок того же периода: source, Child и prepared DataSource.
3. Для ID-B Child proof добавлен post-return retry, когда исторический setter tuple всё ещё точный. Retry выполняется до legacy current-generation gate и не меняет этот gate.
4. Диагностика раскрывает ID-B setter source и source-setter frame status, а также pre-call/post-return Child proof phase и exact object tokens.

Это диагностическое усиление доказательств, а не разрешение менять production song identity или использовать ID-B в ID-A.

## 3. Неизменяемый критерий принятия ID-B

Единственный допустимый core result:

```text
Track.default == creatorKey == setterId
```

Также должны совпадать исходные подписанные Track metadata и вся требуемая object/source/Period/Child/DataSource/issuer цепочка.

- Missing, conflicting, stale, mismatched или неполное доказательство остаётся rejected/incomplete.
- Нельзя принимать ID-B только потому, что ID выглядит правдоподобно или заполнены title/artist/album.
- Нельзя соединять события только по близким timestamp.
- Никаких MediaSession, UI/display metadata, surrogate, adjacent-track или time-only fallback.
- Не ослаблять fail-closed, exact identity и anti-shift gates ради увеличения числа полных ID-B.

## 4. Что делать после получения TXT

**Первое действие следующего чата — дождаться файла от владельца.** Не начинать кодовую работу.

После получения TXT — только READ-ONLY forensic analysis:

1. Убедиться, что это свежая диагностика после установки 100.27 и содержит `WINDOW_BUILD_VERSION=V24025655`. Проверить timestamp/session; не анализировать старый файл как текущий.
2. Найти фактическую секцию ID-B диагностики и все реально присутствующие A1-530/A1-535/A1-537/A1-547 markers. Не придумывать имена отсутствующих полей; сверить названия с исходным кодом/логом.
3. Собрать фактические counters: current-period reads, unique calls, duplicate suppression, selected frames, Child events, prepared DataSource events, Factory probes, evictions, complete/rejected/incomplete outcomes.
4. Для каждого принятого и отклонённого ID-B построить цепочку доказательств: exact original Track object → original creator WrapperBirth → FileInfo issuer → source-setter tuple → Period → Child → prepared DataSource → selected MediaItem/Track. Проверить object tokens/identity, а не только временную близость.
5. Отдельно разобрать Child proof до вызова и после возврата; убедиться, что post-return retry сработал только при сохранённом точном историческом setter tuple и не обошёл legacy current-generation gate.
6. Для каждого кандидата проверить равенство `Track.default == creatorKey == setterId`, signed Track metadata и причины rejected/incomplete. Любое несовпадение оставить отказом.
7. Проверить последовательность нескольких реальных треков: нет ли сдвига на соседнюю позицию, пропущенного первого/последнего элемента, дубликатов или stale evidence. Не объявлять правильность ID-B без фактических доказательств; если диагностика не позволяет связать ID с реально звучавшей песней, прямо указать этот пробел.
8. Сравнить результаты с предыдущими доступными HONOR 50 diagnostics и baseline, не смешивая данные разных версий/сессий.
9. Подготовить короткий отчёт: подтверждённые факты, цифры, конкретные rejected причины, гипотезы отдельно, что доказать невозможно, и один консолидированный план дальнейших работ.

**После отчёта остановиться и дождаться решения владельца.** Никаких правок исходников без отдельного явного разрешения.

## 5. Абсолютные запреты — ID-A и все соседние системы

**ID-A нельзя менять вообще.** Это действующая логика определения текущей песни и основного Track ID, song identity, выбора/подмены песни и production actions.

Запрещено менять, рефакторить, переименовывать, обходить или «улучшать»:
- `publisherTrackIdForState()`;
- `publisherForAction()`;
- `windowVersionStatus()`;
- `canSuggestWindow()`;
- `canUploadWindow()`;
- `NativeWindowSongPresence`;
- основной Track ID, определение песни, song matching, подмену, действия и production statuses;
- кнопки и статусы «Загрузить версию» / «Предложить песню».

Также НЕ ТРОГАТЬ:
- Playback, Start/Stop, «Моя волна», ExoPlayer, Media3, decoder, audio pipeline и аудиоядро.
- MAIN/GOLD baseline `24025620`.
- Production FileInfo и production identity/action path.
- Update Center, OTA implementation, auth/account.
- Backend, shared API, admin и server.
- Windows app и его release pipeline.
- Browser extension.
- Website/CMS.
- Owner signing keys, Floki/root infrastructure, release workflows и production selectors.
- Отдельный проект A1-514 first-install. Не переносить его файлы, код или сборки в эту задачу.

**ID-B остаётся только независимой read-only диагностикой.** Запрещено подключать ID-B к ID-A, primary Track ID, production actions/statuses/buttons, UI, API, admin или Windows. Никаких интеграций и изменений production поведения в рамках текущего этапа.

## 6. Main, branches и безопасная интеграция

- Продуктовый Android-код, тесты и release selectors изменяются только в `main`.
- `feature/android-main-update-center-20261220` — только защищённая ветка для owner approval и exact root-promotion requests. На ней не вести разработку и не создавать продуктовые коммиты. Не вливать её обратно в `main`.
- В текущем диагностическом этапе нет ни одной причины создавать ветку, делать merge, cherry-pick или commit.
- Любая будущая правка возможна только после отдельного явного разрешения владельца по итогам диагностики. Начинать от фактического свежего HEAD `main`; менять только согласованные файлы/участки; до коммита показать точный scope и проверить полный diff, список файлов и защищённые тесты.
- Не делать blind merge/cherry-pick, force-push, `reset --hard`, rebase с переписыванием истории, удаление recovery branches или version bump «заодно». При любом расхождении веток остановиться и сначала показать владельцу точное сравнение.
- Если позже будет отдельно разрешён новый Stable release, использовать [CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md) целиком. Не сокращать цепочку и не повторять завершённые действия для 100.27.

## 7. Точная команда следующему чату

Прочитать:
- `docs/android/NEXT-CHAT.md`;
- этот A1-547 handoff;
- [APK version ledger](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md);
- [standard Android Stable release procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md).

После ознакомления коротко подтвердить:
1. CELIKOM 100.27 / 24025655 опубликована;
2. владелец подтвердил OTA-установку на HONOR 50;
3. свежий TXT ещё ожидается;
4. ID-B runtime acceptance не подтверждён;
5. ID-A и перечисленные системы неприкосновенны;
6. текущая задача — ждать TXT, затем только read-only анализ.

**После подтверждения остановиться и ждать диагностику. Не писать код, не коммитить, не собирать, не запускать релиз и не задавать владельцу повторные вопросы о том, что уже зафиксировано здесь.**
