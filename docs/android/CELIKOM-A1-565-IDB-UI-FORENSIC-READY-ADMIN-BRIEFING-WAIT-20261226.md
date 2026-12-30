# CELIKOM — A1-565: ID-B статусы и forensic-проверка подготовлены; ждём обсуждения админки

**Дата:** 26.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Единственная рабочая ветка:** `main`  
**HEAD перед A1-565:** `4cb49b2a26c64bdf56aa0ffe57a1030d7409e6fe`. Следующий чат обязан перепроверить актуальный HEAD; финальный SHA этого документа в момент его создания ещё не существовал.  
**Режим:** HANDOFF / WAIT. Не создавать новых задач и не менять код до сообщения владельца.

## Текущее зафиксированное состояние

- **Public Stable Android:** 100.31 / versionCode `24025659`; не менять.
- **Последняя частная версия на HONOR 50:** 100.38 / `24025666`, `UPDATE_EXISTING`. Её диагностика уже получена и разобрана. Первая песня A1-562 ID-B: **PASS в имеющемся тестовом образце** (public ID-B 56016655, те же Source/DataSource). Не гонять повторно прежний TXT и не объявлять это доказательством работы декодера.
- **Изменения A1-563 и A1-564 находятся только в исходниках `main`**. После них **не было** новой APK, versionCode bump, новой установки на телефон, owner-private build, Stable, OTA, Floki или публикации сайта. Следовательно, готовность исходников/CI **не равна проверке новой функции на устройстве**.
- **Сейчас ничего не выкладываем.** Две подготовленные правки остаются в `main`; пользователь хочет сначала отдельно рассказать требования по интеграции с админкой, затем согласовать изменения и только после полного пакета запустить единый цикл сборки/проверки **по прямой команде владельца**.

## Правка 1 — A1-563: единые информационные статусы предложений и загрузки по ID-B

**Реализовано в исходниках Android, без публикации.**

- `NativeIdBCurrentSongIdentity.java` получает ID-B **только** при точном A1-512 signed current Source/DataSource read join **и** A1-513 exact current MediaItem proof. Любая неполнота, устаревание owner epoch / song revision / setter generation = UNKNOWN, без fallback на короткий ID-A, MediaSession ID, имя песни или соседний трек.
- `NativeTrackContributionPresence.java` даёт общий state и две независимые информационные отметки.
- `NativeCelikomBackgroundPresence.java` держит один server-backed источник: существующий `GET /api/v1/tracks/version-status?service=yandex&track_id=<proven-ID-B>` с account/song/epoch/request fencing, bounded polling и refresh после действий.
- `NativeCelikomWebPanel.java` показывает статусы на кнопках и в двух формах; `NativeCelikomNotification.java` показывает их в уведомлении. `request_status`: `pending` → «Песня уже предложена», `reviewed` → «Предложение рассмотрено»; `status`: `pending` → «Версия на проверке», `approved` → «Версия доступна». Одновременно могут отображаться оба статуса.
- **Статусы ID-B только информационные!** Они не управляют `canSuggest`, `canUpload`, доступностью кнопок, POST, разрешениями, авторизацией, проверками прав на файл или аудио. Существующие **ID-A action gates сохранены**. ID-A не заменён новым ID-B и не должен заменяться в ходе интеграции админки.
- Контракт API v2 уже существует; **backend, DB, server API, админка, extension и Windows в A1-563 не менялись**.
- CI: A1-563 source-only Java compile + ID-A/ID-B JVM/Node/Python tests **PASS** в [run 51974685009](https://github.com/manufact-test/nomusic/actions/runs/51974685009); **APK не собирали**.

## Правка 2 — A1-564: безопасная диагностика границы Decoder

**Реализован только повторяемый offline-тест существующих диагностических TXT**, а не новый Android decoder hook.

- `android/native-yandex-hooklab/ci/a1_564_decoder_gap_probe.py` сопоставляет точные A1-512 и A1-513 события одной Source/Period/MediaItem/DataSource/Track по восьмиполевому exact join. Учтены song/epoch/ID, bounded elapsed-time и несовпадения. Вывод — только обезличенные summary/counters, без сырых ID/URL.
- `test_a1_564_decoder_gap_probe.py` содержит 6 тестов; [A1-564 CI 51977092683](https://github.com/manufact-test/nomusic/actions/runs/51977092683) **PASS**.
- Без новых аудио hooks, Media3/decoder/PCM/AudioTrack/DataSource callback, без дополнительного Android runtime observation, APK и побочных аудиоэффектов.
- **Source → Decoder → Audio Output по-прежнему UNPROVEN**. Это не ошибка воспроизведения, а граница доказательства. Тест пригоден для сравнения **будущих** диагностик, когда они будут получены в обычном рабочем цикле.
- Запуск по локальному TXT: `python3 -B android/native-yandex-hooklab/ci/a1_564_decoder_gap_probe.py /path/to/CELIKOM-A1-Diagnostics.txt --json`.
- Не публиковать пользовательские диагностические TXT в публичный GitHub.

## Известная CI-особенность после A1-564

[A1-563 run 51977092600](https://github.com/manufact-test/nomusic/actions/runs/51977092600) выполнил Java compile и тесты успешно, **но завершился FAILURE на старом change-scope allowlist**, который счёл четыре **новых файла A1-564** неожиданными относительно своего исторического whitelist. Это **не обнаруженная ошибка ID-B/декодера**, а устаревшая проверка разрешённых путей. A1-564 отдельный CI — PASS. Перед объединённым релизом убедиться, что актуальный A1-563 scope gate учитывает эти строго известные файлы и снова PASS. Изменять аудиоядро ради исправления CI нельзя.

## СЛЕДУЮЩИЙ ЭТАП: только выслушать владельца об интеграции админки

Ожидается рассказ владельца о неправильном коротком Track ID и ошибочной ссылке на Яндекс Музыку в карточке admin request, а также о желаемом контракте/поведении интеграции. **Это не ТЗ на немедленную реализацию**. Не делать предположений о том, где именно надо менять ID/URL и что передаёт сервер. Не начинать анализ с изменением файлов, исправление, PR, Actions, миграцию DB, API, backend, админку, сборку, релиз или публикацию **до объяснений и следующего прямого поручения**.

После нового ТЗ: отделить ID-A (production detection and action gates) от ID-B (exact track identification/metadata/status), проверить происхождение полей admin card, работу контрактов и безопасную привязку ссылки к той же конкретной песне. Не подставлять короткий publisher/MediaSession ID как public ID-B. Не чинить админку «на глаз» и не менять старые данные без отдельного разрешения.

**Последовательность по решению владельца:** (1) ознакомиться с проектом и ждать → (2) выслушать детали админки → (3) согласовать конкретный безопасный план → (4) выполнить и проверить весь интеграционный пакет в `main` → (5) только по команде владельца собирать одну новую тестовую APK/релизный пакет с обеими подготовленными правками и админкой и проводить комплексную проверку. Публичный релиз и OTA отдельно разрешаются, не автоматически.

## НЕ ТРОГАТЬ ни при каких подготовительных действиях

1. **ID-A целиком:** обнаружение текущей песни, `NativeCurrentSong`, `NativeWindowSongPresence`, `publisherTrackId`, ID-A matching, publisher/current-song correlation, action gates `publisherForAction` / `matchesPublisherForAction` / `canSuggestWindow` / `canUploadWindow`; нельзя переписывать ID-A на ID-B и наоборот.
2. **Весь аудиотракт:** GOLDEN `24025620`, ExoPlayer/Media3/Player, MediaSource/MediaPeriod, decoder/PCM/Cipher, AudioTrack, renderer, DataSource, audio routing/output, protected FileInfo, start/stop, pause/seek, queue, «Моя волна», duration/grants/rights.
3. **Установка и распространение:** HONOR 50 100.38, A1-514 first-install, persistent signing, UPDATE_EXISTING, Android OTA/update-center, owner/private/public build, Stable, Floki, website, Windows, extension — до отдельной явной команды.
4. **Backend/API/DB/admin** — пока только чтение при подготовке после нового задания; никаких изменений или публикаций до согласованного ТЗ. Credentials/secrets не выводить и не заносить в диагностику.
5. Работать **исключительно `main`**, проверять HEAD перед действиями, не создавать параллельную feature branch и не делать force-push.

## Документы, обязательные к прочтению следующему чату

1. `docs/android/NEXT-CHAT.md` — актуальная шапка важнее исторического нижнего раздела.
2. **Этот A1-565 handoff** — текущие статус и строгая последовательность.
3. `docs/android/CELIKOM-A1-563-DECODER-NO-GO-AND-IDB-CONTRIBUTION-STATUS-20261226.md` — архитектура информационных статусов.
4. `docs/android/CELIKOM-A1-564-DECODER-BOUNDARY-TXT-PROBE-20261226.md` — возможности и пределы TXT-теста.
5. `docs/android/CELIKOM-A1-562-10038-POST-DIAGNOSTIC-IDB-UI-AND-DECODER-FORENSIC-HANDOFF-20261226.md` — baseline диагностики.
6. `docs/api/TRACK-CONTRIBUTION-STATE.md` — server API v2, отличие `status` от `request_status`.
7. Документы A1-508, A1-512, A1-513 и `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md` — цепочка ID-B и безопасный релиз.

**Следующий чат после чтения должен лишь кратко подтвердить, что понимает текущее состояние и запреты, и ЖДАТЬ новых объяснений владельца.**
