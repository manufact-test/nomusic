# CELIKOM A1-563 — decoder forensic NO-GO + Android ID-B contribution status

**Дата:** 26.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Ветка:** исключительно `main`  
**HEAD перед A1-563:** `debb04be8e120d9eea25de9c7c9b06e9e7dd56cf`.  
**Итоговый HEAD:** `a92cc03f5cee8938320ce0ff713a6e9549940731`.  
**A1-563 GitHub Actions:** [run #51974685009 — PASS](https://github.com/manufact-test/nomusic/actions/runs/51974685009).  
**Релизы:** не выполняются. APK не собирается, versionCode не меняется.

## Итог

- A1-562 first-song ID-B для HONOR 50 / 100.38 остаётся **PASS** на уже полученном sample. Повторная диагностика 100.38 не проводилась.
- Задача №1, Source → Decoder → Audio Output: **NO-GO для безопасной дополнительной read-only диагностики**. Связь остаётся **UNPROVEN**; это не доказательство неисправности звука.
- Задача №2: Android подключает единый server-backed ID-B contribution view для WebPanel и notification shade. Статусы предложения и загрузки независимы и являются только отображением.
- Третья задача — короткий Track ID и ссылка на Яндекс Музыку в admin request card — **не начиналась**.

## 1. Decoder forensic: NO-GO

Исследованы `NativeA1481ForensicJournal.java`, `NativeRendererStreamEvidence.java` и статический аудит `ci/exact_mediasource_player_sink.py`.

- `NativeA1481ForensicJournal` прямо описывает себя как UI/lifecycle snapshot, который не выполняется внутри decoder, DataSource.open/read или AudioTrack callback. Он записывает состояния `UNPROVEN_NO_CURRENT_DECODER_LINK`, `UNPROVEN_NO_EXACT_SELECTED_PERIOD_DECODER`, `UNPROVEN_NO_SELECTED_SOURCE_TO_DECODER_JOIN` и итоговый `UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN`; нужную связь он не наблюдает.
- `NativeRendererStreamEvidence` уже хранит read-only свидетельства owner Source/Period/Track/MediaItem и отдельных source/read этапов. Его собственные комментарии запрещают трактовать эти ссылки как decoder/PCM proof. В нём нет готового точного read-only join для текущего Source → decoder output → AudioTrack/output.
- `exact_mediasource_player_sink.py` — статический анализ исходника, не runtime-наблюдатель. Его результат `same_selected_track_album_edition_generation_to_decoder_proven=false`.
- Добавление нового hook в Media3/decoder/renderer/PCM/AudioTrack/DataSource callback ради корреляции пересекло бы запрещённую границу аудиотракта. Без такого наблюдателя доказательство получить нельзя.

**Решение:** новый decoder observer не добавлялся. Никаких изменений в ExoPlayer, Media3, renderer, decoder, PCM, Cipher, DataSource, audio routing или playback нет. Оставить статус **UNPROVEN / NO-GO**, не создавать фиктивное доказательство и не блокировать ID-B UI задачу.

## 2. Android ID-B contribution status

### Точный источник ID-B

Новый `NativeIdBCurrentSongIdentity` не генерирует и не угадывает ID. Он принимает ID только из пересечения уже существующих доказательств:

1. `NativeRendererStreamEvidence.inspectA1561OwnerCurrentSourceAtRead()` подтверждает текущий owner-selected Period, Source, Wrapper, Track, Album и setter generation.
2. `StageBAudioEvidence.inspectCurrentPeriodSourceTrackId(source)` должен вернуть точную creator identity для тех же объектов и setter generation.
3. `StageBAudioEvidence.linkedSourceInstanceForCreatorOrBeta(wrapper, source)` возвращает тот же DataSource.
4. Существующий `findA1562SignedReadJoin(owner, identity, dataSource)` должен вернуть положительный A1-512 signed current-source read join для того же Period/Source/Track/Wrapper/Album/DataSource и setter generation. ID для API берётся исключительно из `readJoin.idbId`.
5. `NativeRendererStreamEvidence.currentExactSourceMediaItemWitness()` должен показать выбранный MediaItem для того же Period и Source.
6. `StageBAudioEvidence.classifyA1513IdBCurrentPeriodItem(...)` и `isExactA1513IdBResolutionForCurrentPeriod(...)` должны подтвердить точную A1-513 связь того же MediaItem, DataSource и setter ID.
7. Owner Source/Period, MediaItem и текущий NativeCurrentSong snapshot перечитываются до публикации proof. Если какой-либо объект, revision, owner epoch или setter generation изменился — proof отклоняется.

В lookup не используются MediaSession ID, короткий ID-A / `publisherTrackId`, название, исполнитель или соседний Track. ID-A остаётся только в прежнем отдельном production flow и существующих action gates. При отсутствии полного A1-512 + A1-513 proof ID-B равен UNKNOWN: GET не выполняется, отметки скрыты.

### Единый server state

- `NativeCelikomBackgroundPresence` владеет одним `NativeIdBCurrentSongIdentity` и одним `NativeTrackContributionPresence`.
- Он использует существующий API v2: `GET /api/v1/tracks/version-status?service=yandex&track_id=<proven-ID-B>`.
- WebPanel и notification shade получают один и тот же view через `background.contributionViewFor(state)`; независимые ID-B status requests на экранах не создаются.
- WebPanel event `suggest-presence` теперь только просит обновить общий ID-B источник. Старый отдельный GET по `publisherTrackId` удалён.
- При открытии Suggest/Upload, перед отправкой, после успешного proposal POST и после успешной audio upload выполняется refresh. Пока песня текущая, server state перепроверяется с ограниченным интервалом.
- Account scope, song snapshot/revision, owner epoch, identity generation и request sequence проверяются до применения ответа. Поздние GET после переключения песни, logout/account change или смены owner epoch отбрасываются.
- Ошибка API, неизвестный ID-B, неизвестное состояние или несовпадение revision/owner epoch не создают отметку.

### Две независимые отметки

| API поле | Состояние | Отметка |
| --- | --- | --- |
| `request_status` | `pending` | Песня уже предложена |
| `request_status` | `reviewed` | Предложение рассмотрено |
| `status` | `pending` | Версия на проверке |
| `status` | `approved` | Версия доступна |

- Главные кнопки Suggest/Upload показывают короткие отметки.
- Внутри обеих форм показываются полные отметки.
- Notification shade показывает обе отметки вместе в `contentInfo`; playback/connection `subText` остаётся отдельным.
- Если proposal и audio upload существуют одновременно, обе отметки отображаются одновременно.
- API v2 возвращает rejected history как публичное `none`; клиент не создаёт rejected badge.
- `can_suggest` и `can_upload` из ID-B ответа не читаются и не используются в UI.

### Доступность кнопок и ID-A

**ID-B — исключительно информационная интеграция.**

- Contribution badges не участвуют в disabled/hidden условиях кнопок, формах, разрешении действий или POST.
- Существующие Java методы `publisherForAction`, `matchesPublisherForAction`, `canSuggestWindow`, `canUploadWindow` остаются побайтно неизменными относительно baseline.
- Существующий `NativeWindowSongPresence` и его ID-A/audio-status path не заменяются.
- JS сохраняет существующие ID-A `canSuggest` / `canUpload` условия. Старый отдельный `suggestionRequestState` gate удалён вместе с ID-A based `suggest-presence` GET: он не должен подменять display-only ID-B и менять доступность кнопок. Дублирующие proposal POST по-прежнему обрабатывает существующий серверный контракт.
- Account/access, права на файл, duration checks, FileInfo grants и существующие submit guards не меняются.
- Notification action gate остаётся прежним; contribution view только добавляет текст статуса.

## 3. Изменённые и добавленные файлы

- `NativeIdBCurrentSongIdentity.java` — bounded exact proof cache/revalidation.
- `NativeTrackContributionPresence.java` — общий parser/view двух независимых статусов, stale-response fencing и invalidation после write.
- `ExitCallsiteWitness.java` — read-only адаптер к существующим A1-512/A1-513 evidence; никаких новых аудио hooks.
- `NativeCelikomBackgroundPresence.java` — единый owner, account/song/epoch fencing, GET/poll и listener fan-out.
- `NativeCelikomWebPanel.java` — display-only badges, общий refresh на открытие/submit/после POST.
- `NativeCelikomNotification.java` — тот же shared view в отдельном notification `contentInfo`.
- JVM/Node/Python regression tests и source-only GitHub Actions workflow обновлены.
- `docs/api/TRACK-CONTRIBUTION-STATE.md`, extension, Windows, backend, БД и admin не изменяются.
- APK version ledger не изменяется, поскольку нового APK/release нет.

## 4. Проверки

Добавлены/обновлены проверки:

- `NativeIdBCurrentSongIdentityTest`: только exact A1-512/A1-513 proof может дать ID-B; snapshot/MediaSession/publisher ID не используются как fallback; account/owner changes и stale proof закрывают доступ.
- `NativeTrackContributionPresenceTest`: none/requested/reviewed/pending/approved, две независимые отметки, отсутствие запроса без ID-B, stale GET после song switch, account/owner change и invalidation после POST.
- `webpanel-current-song.test.mjs`: обе отметки на кнопках и в формах, отсутствие отметок при UNKNOWN/stale ID-B, неизменная доступность кнопок при любом ID-B state.
- `test_a1_563_idb_contribution_status.py`: точная A1-512/A1-513 привязка, общий shared view и защита ID-A gates.
- Существующие `test_a1_392_fileinfo_publisher_id_status_buttons.py`, `test_a1_393_presence_state_ui_stability.py`, `NativeCurrentSongTest`, `NativeWindowSongPresenceTest` сохранены и включены в исполняемые проверки.
- `test_a1_485_golden_status_and_contribution_gates.py` сохранён без изменений и проходит Python syntax check. Его исполняемые assertions фиксируют исторический A1-485 request-status gate и scope allowlist, поэтому он не запускается как A1-563 regression; новый `test_a1_563_idb_contribution_status.py` проверяет сохранность ID-A gates и display-only ID-B.
- Source-only Gradle compile использует только `:app:compileDebugJavaWithJavac`; APK/Bundle tasks не запускаются.

**CI status: PASS.** Source-only Gradle compile, ID-A/WebPanel/ID-B Python and Node regressions, JVM compilation and all JVM suites, protected-scope diff checks and A1-563 exact-ID-B static guard completed successfully in [run #51974685009](https://github.com/manufact-test/nomusic/actions/runs/51974685009). No APK/Bundle task was run.

## 5. Release boundary и следующая задача

- Нет APK, versionCode bump, owner-private build, Stable, OTA, approval, Floki или website publication.
- Public Stable остаётся CELIKOM 100.31 / 24025659; тестовая HONOR 50 версия 100.38 / 24025666 не изменялась.
- GOLDEN 24025620, A1-514 first-install, audio core, ID-A production flow и backend не затрагивались.
- Следующий этап — отдельная административная задача: исправить короткий Track ID и ссылку на Яндекс Музыку в admin request card. **Не начинать до отдельного указания владельца.**
