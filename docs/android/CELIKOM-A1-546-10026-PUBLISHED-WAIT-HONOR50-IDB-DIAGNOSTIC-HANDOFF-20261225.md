# CELIKOM A1-546 — 100.26 published / HONOR 50 OTA and ID-B diagnostic wait

**Статус на 25.12.2026.** CELIKOM 100.26 уже опубликована в Android Stable. Следующий этап — только реальная OTA-приёмка на HONOR 50 и read-only анализ свежей диагностики. **Установка 100.26 на телефон пока не подтверждена владельцем.**

## 1. Текущий релиз — подтверждённые факты

- **PUBLIC STABLE:** CELIKOM **100.26**, \`versionCode=24025654\`, package \`pro.celikom.yandex.nativeclonelab\`.
- **APK:** 72 581 158 байт; SHA-256 \`1fd79bc3bee9645d9c5ca89da104b848d4a7986f4f0a2291d8e680ea73385ce7\`.
- **Подпись:** постоянный owner signer SHA-256 \`048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf\`.
- **Режим:** только \`UPDATE_EXISTING\`. Fresh install, uninstall и очистка данных не разрешены.
- **Source commit:** \`792b3264ed3d1fe8e7a14b59a46a444b5ed49bf7\`.
- **Source/JVM:** [51679810909](https://github.com/manufact-test/nomusic/actions/runs/51679810909) — SUCCESS.
- **Owner-signed build:** [51679810878](https://github.com/manufact-test/nomusic/actions/runs/51679810878) — SUCCESS; оба job успешны, один APK собран и подписан.
- **Independent exact APK verification:** [51680958405](https://github.com/manufact-test/nomusic/actions/runs/51680958405) — SUCCESS.
- **Protected owner approval:** [51681668065](https://github.com/manufact-test/nomusic/actions/runs/51681668065) — SUCCESS. Одобрение владельца уже записано в main; повторное одобрение для этой версии не требуется.
- **Floki root publication:** [51682392681](https://github.com/manufact-test/nomusic/actions/runs/51682392681) — SUCCESS. Повторной сборки после approval не было; на Floki переданы и опубликованы те же точные подписанные APK bytes.

Root log подтвердил exact APK intake/SHA, owner approval marker, проверку исходника и root consumer, root-side import, root private HTTPS receipt, stable acceptance receipt, публичный APK и OTA feed по HTTPS. Ключевые финальные маркеры: \`A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED\`, \`A1_497_PUBLIC_FEED_AND_ROOT_ACCEPTANCE_RECEIPT_PASS\`, \`A1_497_PUBLIC_HTTPS_FEED_BYTES_PASS\`.

- Stable feed: https://celikom.com/updates/android/a1-stable.json
- Публичный APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk

**Оговорка по housekeeping:** root publisher EXIT trap вызывает \`systemctl start celikom-android-a1-497.timer\`. Отдельный read-only результат \`systemctl is-active\` после этой публикации не записан. Не утверждать независимо подтверждённый active status без такого аудита. Это не отменяет подтверждённую публикацию и не является основанием повторять root promotion.

Ранние неуспешные попытки root/staging не являются финальным результатом. Авторитетная финальная публикация — только run **51682392681 SUCCESS**.

## 2. Где остановились

<badge color="warning">ЖДЁМ HONOR 50 И СВЕЖУЮ ДИАГНОСТИКУ</badge>

- Владелец ещё не сообщил, что 100.26 установлена на HONOR 50.
- Нет подтверждённого запуска 100.26 на телефоне.
- Нет свежего TXT с \`WINDOW_BUILD_VERSION=V24025654\`.
- Нет подтверждения правильности ID-B по реально звучавшим песням.
- Следовательно, нельзя объявлять A1-545 runtime-проверку успешной и нельзя начинать следующую версию.

Владелец устанавливает обновление только штатно: **CELIKOM → Обновления → Проверить обновления → Скачать и установить**. Не предлагать прямую установку APK, uninstall, очистку данных или fresh install.

После установки владелец использует «Мою волну» обычным образом, прослушивает последовательность разных песен и присылает свежий TXT диагностики. Не нужно просить заранее составлять список песен: анализ начинается по фактическому файлу.

## 3. Что именно проверять в новой диагностике

Сначала установить, что файл действительно относится к новой версии:

- \`WINDOW_BUILD_VERSION=V24025654\`.
- Проверить время/сессию и убедиться, что это свежий файл после запуска 100.26, а не диагностика предыдущей версии.

Затем провести read-only анализ:

1. Раздел \`A1_530_IDB_AUDIT_SECTION\` и все связанные \`a1530_*\`, \`a1535_*\`, \`a1537_*\` markers.
2. Количество current-period reads, unique calls, duplicate suppression, selected frames, child events, prepared DataSource events, Factory probes и evictions.
3. Для каждого принятого ID-B — полную цепочку original source: issuer, Period, Child, DataSource, selected MediaItem/Track и FileInfo evidence. Не объединять события только по близкому времени.
4. Строгий anti-shift gate: \`Track.default == creatorKey == setterId\`. Если equality или issuer proof не доказаны — запись остаётся rejected/incomplete. Не ослаблять gate ради увеличения процента успешных чтений.
5. Original Track metadata: title, artist, album. Для нового signed ArtistSummary reader проверить \`SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE\`, \`SIGNED_ARTIST_LIST_C_n\`, заполненность \`a1537_source_artist\` и \`metadata_status=EXACT_ORIGINAL_SOURCE_TRACK_METADATA\` там, где вся исходная цепочка действительно доказана.
6. Убедиться, что не возникло смещения на соседнюю песню. ID-B нельзя считать верным только потому, что metadata заполнены или ID выглядит правдоподобно. Сопоставление с реально звучавшей песней требует ручной проверки владельцем по ссылкам Яндекса.
7. Проверить, что rejected frames остаются rejected, а MediaSession/UI/display metadata/соседний трек не используются как fallback.

### Предыдущая база для сравнения

A1-545 анализировал \`CELIKOM-A1-Diagnostics-1798147953123.txt\` с 100.24:

- 85 current-period calls; 18 unique; 67 duplicates suppressed.
- 85 join attempts; 11 exact chains / 11 complete core ID-B; 74 rejected/incomplete.
- 12 selected frames; во всех 12 первый original Track artist item был signed type \`ru.yandex.music.data.audio.c\`. Старый reader принимал только \`audio.b\`, поэтому artist оставался NONE.
- Подписанный DEX подтвердил у \`audio.c\` поле \`extends\` с семантикой \`artistTitle\`; у прежней \`audio.b\` сохранено точное поле \`finally=name\`.

Цель 100.26 — проверить этот exact signed reader на реальном HONOR 50, не подменяя его surrogate, MediaSession или соседними данными.

## 4. Что вошло в 100.26

### A1-545 / ID-B metadata reader

- Добавлено чтение только точного подписанного \`ru.yandex.music.data.audio.c.extends\` (\`artistTitle\`) для original Track artist metadata.
- Поддержка точного подписанного \`ru.yandex.music.data.audio.b.finally\` (\`name\`) сохранена.
- \`artistTitleSurrogate\`, MediaSession, UI/display metadata и adjacent-track fallback запрещены.
- Core ID-B acceptance, issuer gate и equality \`Track.default == creatorKey == setterId\` не ослаблялись.
- ID-B по-прежнему независимая read-only диагностика. Это не исправление и не разрешение подключить ID-B к production ID-A.

Подробный источник: [A1-545 signed ArtistSummary metadata correlation](CELIKOM-A1-545-10024-SIGNED-ARTIST-SUMMARY-IDB-METADATA-CORRELATION-SOURCE-ONLY-20261225.md).

### Android support client provenance — также включено

В той же сборке 100.26 присутствует отдельная ранее согласованная правка:

- \`MobileActions.support\` добавляет top-level \`client: { platform: "android", version: AppVersion.NAME }\` до ветки \`target != null\`, поэтому поле отправляется и для \`general\`, и для \`song\`.
- Для song \`report.version == client.version\`.
- \`request_key\`, SupportTrace, повторы и ограничение NativeApi 8 KiB сохранены.
- \`TestMobileActions\` содержит проверки Android source для обоих видов обращения и совпадения версий.
- Общий API и админка уже подготовлены ранее; ради этой клиентской правки повторно менять сервер/admin не нужно.
- Фактическое появление тестового обращения из 100.26 в админке ещё не подтверждено отдельным live тестом. Windows client adoption — отдельная задача и в эту сборку не входит.

## 5. Жёсткие запреты — без исключений в рамках текущего этапа

**ID-A нельзя менять вообще.** Это основная идентификация текущей песни и основной Track ID, логика подстановки/воспроизведения, аудиопоток и production поведение.

Не менять:

- ID-A, primary Track ID, определение текущей песни, выбор/подмену трека и действия с песней.
- \`publisherTrackIdForState()\`, \`publisherForAction()\`, \`windowVersionStatus()\`, \`canSuggestWindow()\`, \`canUploadWindow()\`, \`NativeWindowSongPresence\`, production song status и кнопки «Загрузить версию» / «Предложить песню».
- Playback, ExoPlayer, Media3, decoder, My Wave behavior, Start/Stop, аудио и MAIN/GOLD baseline \`24025620\`.
- Production FileInfo, account/authentication, updater/Update Center, OTA pipeline, signing keys, Floki server/root, public feed.
- Shared API/admin, Windows app, browser extension, website/CMS и их release pipelines.
- Отдельную задачу A1-514 первого запуска. Не переносить её файлы, изменения или сборку в этот цикл.

**ID-B разрешён только для read-only диагностики.** Запрещено использовать ID-B вместо ID-A, подставлять ID-B в production actions/statuses/buttons, подключать его к окнам/UI/API/admin или менять внутренние статусы на основании непроверенного ID-B.

Запрещены любые fallback по MediaSession, UI/display metadata, времени, соседнему треку, surrogate artist field, короткому/неполному ID. Не ослаблять fail-closed и anti-shift проверки.

## 6. Что разрешено сейчас

До получения TXT разрешено только ознакомиться с этим handoff и связанными документами. **Никакого кода, коммитов, сборок, новых APK, version bump, OTA, root promotion или новых диагностических циклов.**

После получения TXT разрешён только read-only разбор: подтвердить версию, извлечь фактические показатели, сравнить с предыдущей диагностикой, отделить доказанные факты от гипотез и подготовить один консолидированный список необходимых работ.

Изменения исходников возможны только после того, как владелец увидит вывод анализа и отдельно даст явное разрешение. Даже тогда менять можно только согласованный ID-B diagnostic scope; запреты ID-A и остальных систем сохраняются.

## 7. Release workflow — если отдельный будущий выпуск будет одобрен

- Продуктовый код, source selectors и owner build выполняются на \`main\`.
- \`feature/android-main-update-center-20261220\` — только защищённая ветка для owner approval/root promotion. Не разрабатывать на ней и не переносить туда продуктовые изменения.
- Порядок: source/JVM → owner-signed private build → independent exact APK verification → isolated Floki CI stage (если предусмотрен текущим workflow) → protected GitHub approval \`android-stable-production\` владельцем → отдельный exact root promotion на Floki без rebuild/re-sign → публичные HTTPS SHA/size checks → cleanup/read-only audit → OTA на HONOR 50.
- Владелец нажимает **Review deployments → Approve and deploy** только для конкретного нового выпуска. Для 100.26 approval уже завершён.
- Нельзя объявлять публикацию по одному CI artifact/spool. Нельзя повторно выпускать 100.26 или переигрывать её promotion.

## 8. Точная команда следующему чату

Прочитать \`docs/android/NEXT-CHAT.md\`, этот документ, [стандартную процедуру релиза](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md), [APK ledger](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md), A1-545 source-only handoff и [support provenance contract](../api/SUPPORT-CLIENT-PROVENANCE.md). После ознакомления коротко подтвердить понимание и **остановиться в ожидании TXT от владельца**. Не запускать никаких действий до получения диагностики.