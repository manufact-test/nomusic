# CELIKOM A1-541 — 100.22 ПРЕДЛОЖЕНА НА HONOR 50; ЖДАТЬ ДИАГНОСТИКУ

**Дата:** 24 декабря 2026 года. **Статус передачи:** выпуск успешно завершён и предложен на HONOR 50. Установка на телефоне и корректность ID-B **ЕЩЁ НЕ ПОДТВЕРЖДЕНЫ**. Следующий чат вначале читает документы и затем ждёт TXT владельца; никаких предварительных коммитов/сборок/релизов.

## 1. Что завершено и что не завершено

- **PUBLIC STABLE = CELIKOM 100.22**, `versionCode=24025650`, `UPDATE_EXISTING`, package `pro.celikom.yandex.nativeclonelab`. Signed APK `CELIKOM-A1-497-24025650-UPDATE-CENTER-OWNER-CANDIDATE.apk`, размер **72 581 158 байт**, SHA-256 `6b9e838be65dd88ae11a14beefc7da52b6da4e1466ab2026c29bde444866bb69`, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Source build commit `97a6efff60b81271378f0eee1fd159234e929757`.
- Подтверждённые GitHub workflow **SUCCESS**: [source checks 51627954557](https://github.com/manufact-test/nomusic/actions/runs/51627954557), [owner signed build 51627954516](https://github.com/manufact-test/nomusic/actions/runs/51627954516), [independent APK verification 51629254796](https://github.com/manufact-test/nomusic/actions/runs/51629254796), [isolated Floki CI 51629394836](https://github.com/manufact-test/nomusic/actions/runs/51629394836), [owner protected approval 51636621556](https://github.com/manufact-test/nomusic/actions/runs/51636621556) attempt 1 (reviewer `manufact-test`, environment `android-stable-production`), [actual Floki root/HTTPS OTA publication 51638735198](https://github.com/manufact-test/nomusic/actions/runs/51638735198), [root maintenance cleanup 51639361837](https://github.com/manufact-test/nomusic/actions/runs/51639361837).
- GitHub `main:.github/release/android-a1-customer-stable.json` подтверждает `owner_accepted=true`, `approved.version_code=24025650`, exact SHA and source/approval run. `main:.github/deploy/floki-maintenance-request.sh` safe no-op `A1_540_10022_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`, не содержит активных root-команд. Floki root независимо подтвердил приватный receipt/401/200, публичные HTTPS APK/manifest, SHA, timer active.
- **Последнее подтверждение владельца:** «Да, вижу новая версия пришла. Всё хорошо». Значит, обновление 100.22 **отображается в Update Center на HONOR 50**. **Не считать это подтверждением установки, запуска, версии в runtime TXT, отсутствия багов или корректного ID-B.**
- User will send the **new HONOR 50 TXT in the next chat**. Do not ask for a song list: owner listens «Моя волна», список заранее не предоставляет. Do not suggest uninstall, clear data, manual APK installation or a second approval.

## 2. Зачем выпустили 100.22: ID-B, не ID-A

Рабочий основной идентификатор **ID-A** управляет текущей песней, подменой и существующими статусами/кнопками. Его поведение сохраняется **без изменений**. Второй публичный Yandex Track ID **ID-B** нужен **только** для независимой read-only диагностики и, исключительно после 100% ручной проверки владельцем, возможного будущего отображения в админке. Сейчас никакой связи ID-B с production ID-A/подменой/статусами/UI/admin нет и не разрешено делать.

Диагностика предыдущей **100.21 / V24025649**: `A1_530_IDB_AUDIT_SECTION` read=72, selected=11, factory probes=11, retained frames=11, evictions=0; `idb_complete=YES` = 0. Все 11 Factory не проходили из-за `INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE`; selected `Of6.case → gg6` имел пустые signed ID/title/artist/album, parent тоже пуст; возможны соседние/предзагруженные треки.

**A1-537** source-only commit `4ef94e9e872ef67ad949bccb64afaf3a8d6c4e6e` вошёл целиком в выпущенную 100.22. Он содержит один большой пакет:
1. Строго source-locked доказательство независимых подписанных Factory-ветвей, разрешающее только `EXACT_TYPED_NULL` в конкретном типизированном поле, не путать NULL с unreadable/ambiguous/wrong delegate. Все предварительные exact Period/Source/Child/DataSource/issuer gates обязательны.
2. Метаданные ID-B только из оригинального signed `Track`/ `Artist`/ `Album` того же выбранного Source/Period; signed `gg6` не единственный источник. Никаких MediaSession, UI-title или догадок.
3. Anti-shift: original Track ID должен строго совпасть **с creatorKey и setter publisher ID одновременно**; соседние, prefetch и чужие Album отвергаются.
4. Ограниченный архив A1-530 включает `a1537_*` предикаты Factory (typed field state, independent branch) и signed source ID/title/artist/album, artist-list shape, creator/setter agreement.
5. Позитивные/отрицательные JVM тесты, source CI и signed Android compile SUCCESS.

**Критически:** успешные тесты и опубликованная сборка НЕ означают, что ID-B уже выдаётся правильно на HONOR 50. Реальное значение и совпадение ID с песней предстоит доказать по новому TXT и ручной сверке. `idb_complete` fail-closed.

## 3. Абсолютный запрет на изменения — прочитать буквально

**НИКОГДА НЕ МЕНЯТЬ при работе над ID-B без новой отдельной прямой команды владельца:**

- **ID-A целиком:** любые алгоритмы определения текущей песни, основной Track ID, подмену оригинального звука/внешней версии, учёт статуса загруженной/на проверке/отклонённой версии, кнопки «Загрузить версию» и «Предложить песню», `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence` и их зависимости. Не делать ID-B запасным ID-A или входом для этих функций.
- **Аудиоядро полностью:** воспроизведение, перехват/подмена, ExoPlayer/Media3, декодер, плеер, MAIN/GOLD `24025620`, Xposed/LSPatch core, FileInfo production gates и подписывание.
- **Действующий UI/продукт:** никаких изменений кнопок, статусов, существующих окон и диагностики Update Center без нового согласованного задания. Никакой ID-B интеграции в клиентский UI или админку до ручного подтверждения владельцем.
- **Сторонние системы:** Floki root, OTA feeds/updater, Windows-версия, сервер, API, backend, админка, сайт, платежи, защитные GitHub workflows без отдельной задачи.
- **Независимый A1-514:** отдельная работа по первому запуску/первой установке. Её не смешивать с Android UPDATE_EXISTING и не включать в следующий APK.
- **Нельзя угадывать ID-B** по позиции трека, соседней строке, времени, плейлисту, предзагрузке, совпадению имени или MediaSession. Если нет строгих доказательств, выводить причину отказа, а не ложный `idb_complete=YES`.

**Запрет на действия до получения TXT:** НЕ МЕНЯТЬ исходники, НЕ СОЗДАВАТЬ коммиты, НЕ ЗАПУСКАТЬ сборку, НЕ ПУБЛИКОВАТЬ APK, НЕ ТРОГАТЬ ФЛОКИ И АДМИНКУ. После TXT **только анализ и план**, до отдельного решения пользователя.

## 4. Следующий шаг при получении TXT

1. Сначала подтвердить фактическую версию **`WINDOW_BUILD_VERSION=V24025650`** или эквивалентный точный build marker; если TXT от 100.21, сказать об этом прямо, не считать новым тестом.
2. Проверить целостность `A1_530_IDB_AUDIT_SECTION` BEGIN/END, summary/evictions, 11+ потенциальных selected frames, уникальные пары `setter_epoch + Period + Source`, `issuer_exact`, current selected Source/DataSource, отсутствие переноса ID соседней песни. Не предполагать, что число треков совпадёт с предыдущим тестом.
3. В каждом выбранном frame проверить `a1537_child_typed_field_state`, `a1537_child_retry_field_state`, `a1537_source_locked_independent_branch`; old `a1535_*` и точный reason chain. Различать NULL/UNREADABLE/AMBIGUOUS/WRONG_NON_NULL.
4. Проверить `a1537_source_track_status/id/title/artist/album`, artist list, `a1537_source_id_matches_creator_setter` и строгое согласование original Track/creator/setter. Проверить `Of6.gg6` отдельно.
5. Подсчитать selected/complete/rejected и точные причины, сравнить с 100.21 без ложных обещаний. Если есть публичные ID-B, показывать `https://music.yandex.ru/track/<ID>` как **кандидаты**, требующие ручного сравнения владельцем с реально проигрывавшимися песнями; **не объявлять 100% совпадений без этой проверки**.
6. Вернуть краткий предметный отчёт: что заработало, что не работает, что действительно доказано и один объединённый **крупный пул исправлений**, а не несколько выпусков по мелочам. **Пока владелец не разрешил — ничего не менять и не выпускать.**

## 5. Репозиторий и строгая процедура будущего выпуска

- GitHub **`manufact-test/nomusic`**, product branch **`main`**. Feature branch `feature/android-main-update-center-20261220` — **только** защищённое owner approval, никакой разработки там.
- Авторизованное устройство для OTA-теста — **HONOR 50**. Владелец устанавливает по **CELIKOM → Обновления → Проверить обновления → Скачать и установить**, экспортирует TXT сам.
- При **отдельной будущей команде владельца на выпуск**, полностью следовать [A1-497 STANDARD ANDROID RELEASE PROCEDURE](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md): source-only → owner-signed build → independent APK verify → isolated Floki CI → protected owner approval (нажимает только владелец) → Floki root import/public HTTPS SHA/size/timer → mandatory safe no-op cleanup → документация. Не пропускать этапы; не отправлять пользователю APK для ручной установки.
- Полный выпущенный handoff: [A1-540 100.22 PUBLISHED](CELIKOM-A1-540-10022-PUBLISHED-OTA-READY-IDB-HONOR50-HANDOFF-20261224.md), [NEXT-CHAT](NEXT-CHAT.md), [APK LEDGER](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md), [A1-537 source-only](CELIKOM-A1-537-10021-SOURCE-LOCKED-IDB-FACTORY-TRACK-ARTIST-ALBUM-READONLY-SOURCE-ONLY-20261224.md).
