# CELIKOM Android A1-491 — один источник песен, достоверный статус
Дата: 20.12.2026. **Рабочая ветка исправления, НЕ GOLDEN**.

## Один реальный каталог (обязательное правило для всех следующих чатов и импортов)

**Единственный действующий каталог CELIKOM: FlokiNET**, production API **`https://api.celikom.com/api/v1/`**, публичный DNS 20.12.2026 указывал на Floki `95.133.160.111`. Клиент Android `NativeOwnerControlPlane.ORIGIN` использует этот URL. Production DB там `celikom_cutover_20261124`, медиа хранятся в Floki `/srv/celikom/data/candidate-20261124/audio`. **Новые импорты идут только туда; Android не должен искать копии на Hostinger.**

Старая Hostinger DB (`darkred-camel-588676.hostingersite.com`) — **историческая**, не альтернативный источник для текущих проверок. В прошлых A1-488/A1-489 отдельных SQL audit workflows случайно обращались именно туда: поэтому казалось, что 760 песен потеряно. НЕ использовать прежние Hostinger-only audit workflow как свидетельство актуальной библиотеки. Перед любой следующей проверкой указывать подтверждённый endpoint и `SELECT DATABASE()`; SQL в других местах не считается production-проверкой.

READ-ONLY доказательства 20.12.2026:
- Floki: **2312** разных Yandex Track ID в `tracks`, **2245** записей `track_replacements`, **2239** `audio_assets`, **2234** active+approved, **0 pending**. Админская вкладка «Загруженные версии» считает replacement records с JOIN; текущее серверное оформление может дополнительно скрывать bulk-moderation tombstones. Не считать 2312 строго числом аудиофайлов или видимых карточек без фильтра.
- Hostinger 1540 publisher ID — все **1540** есть на Floki, **772** новых ID сверху, **0** старых ID отсутствуют. Все **1539** legacy active/approved аудио сохраняют совпадающий SHA-256. Источник: [перекрёстная сверка](https://github.com/manufact-test/nomusic/actions/runs/50634593328).
- «Всем берегам» Баста, CENTR — Floki `tracks.id=1775`, Yandex ID **48591944**, approved active replacement `1774`, аудио asset `1775` (MP3, файл присутствует), duration **303047 ms**, **альбом в каталоге пуст**. Точный ID и title/artist/пустой album через live Floki status-service дают `APPROVED`, повторные заявки не разрешаются. Источник: [live status](https://github.com/manufact-test/nomusic/actions/runs/50634217240).
- Каталог содержит разные отдельные «Крылья» ID **50163052** («Мимими» 272700 ms) и **50163063** («Холодно» 284400 ms): **не объединять**. 
- По owner privacy-safe diagnostic в A1-489 revision=4, 303010 ms: `NOT_INDEXED → numeric fallback → NONE → CTA`; это возможно при непустом display album, которого нет в legacy DB, и при numeric MediaSession ID, который НЕ является Yandex publisher ID. Сам selected revision 4 **ещё не подтверждён полным track ID на HONOR 50**.

## Исправление A1-491 — Android status-only

Рабочий исходный candidate base: A1-489 успешный source `e101cf8d7c1371480eebcb39a12702f781a0141c`. Sole **OWNER-ACCEPTED GOLDEN A1-487 24025613**, exact `f54cb32711ae50d95a9e7706f433f9d68b318bf5`; ни GOLDEN branch, ни FileInfo/audio/decoder/StopStart/restart/billing/signing не изменять.

1. `NativeWindowSongPresence`: после `NOT_INDEXED` **НИКОГДА** не передавать `NativeCurrentSong.Snapshot.id` в `tracks/version-status?track_id=` только за числовой формат. Источники истины — verified source-bound publisher ID **или** однозначный каталог `track_id`. При неудаче `UNKNOWN`, без кнопок загрузки/предложения/бонусов, без ложной надписи «не загружена».
2. Для старых импортов с пустым `tracks.album` запрашивать в самом конце точный title + полный artist (допустимые перестановки до 3) + duration, с `album=''`, только если display album непустой и **нет явных Live/Remix/Remaster/Другая версия**. Граница до 3 отдельных корректных artist credits; 4+ и пустые/повторяющиеся кредиты запрещены. Все кандидатные catalogue IDs должны согласоваться, иначе UNKNOWN. **Это не fuzzy по названию** и не hardcoded ID 48591944.
3. Неподтверждённая `UNKNOWN` версия не открывает действия в шторке или панели, а `APPROVED` и `PENDING` из server/source evidence сохраняются.
4. **Ограничение точности:** albumless legacy запись не содержит версии альбома; если существуют несколько одноимённых редакций с практически одинаковой длительностью, нельзя объявлять безошибочное сопоставление одним только display title/artist/duration. Перед массовым запуском нужна server-side уникальность / publisher-evidence и тесты. Внешне подтвердить результат на HONOR 50, не принимать candidate по одним CI.
5. Сохранить одну подписанную owner APK `versionCode=24025616` только после CI, как `UPDATE_EXISTING` с сохранением данных. Не записывать как новую GOLDEN до QA владельца. Тесты: «Всем берегам»; Ау; Хлоп-Хлоп; две «Крылья»; отсутствующая песня в «Моей волне» (для настоящего NONE должен быть independently verified publisher ID); быстрые A→B→A, закрытие/открытие, Start/Stop, статус+шторка.

## Подтверждение после тестов / откат

Новые изменения — отдельная `fix/android-a1-491-floki-catalogue-identity-20261220`. Предшествующий A1-489 24025615 — непринятый кандидат. Для каждой APK: точный source SHA, full-index untruncated patch against GOLDEN, protected-file hash audit, owner signer, SHA256 APK, workflow job и отдельное повторное тестирование на HONOR 50. При отказе обратный APK должен быть заново подписан c новым большим versionCode (обычный downgrade Android не гарантирует). НИКОГДА не force-push GOLDEN.

Задача № 2 (ускорение «Крыльев») и задача № 3 (Update Center) **не выполнялись и не включены в этот релиз**.

## Актуальная очередь задач после A1-491

20.12.2026 владелец добавил ещё две последующие задачи и перенёс Android Update Center на последнее место. **Строгий порядок: №1 каталог/«Всем берегам» (текущая APK 24025616) → №2 скорость «Крылья (Другая версия)» → №3 полный текст «Бонусы и друзья» по образцу расширения, включая «За одобренные песни за месяц» → №4 диагностика фоновых загрузок/перезапусков/самопроизвольных пауз, особенно в машине → №5 Android Update Center.** Полные требования и ограничения: `docs/android/CELIKOM-ANDROID-AFTER-A1-491-TASK-QUEUE-20261220.md`, commit `7ea3440624e0fb36a8f12e323668fe04c4b0c1da`. Текущая сборка **не включает** задачи №2–5. Не считать уведомление Android о фоновой работе доказательством бага без логов.

## Результат APK A1-491 24025616

**Подписанная private owner APK успешно собрана; телефон не тестировался.** Immutable candidate source `07544c3df993e0ed7f02bf7a690a422f62880fd7`. CI [run 50636586915](https://github.com/manufact-test/nomusic/actions/runs/50636586915) **SUCCESS**, pre-build exact-diff gate 24 paths, patch SHA-256 `d53cf4a09136cde1a23ab33ed6c51a0980a7458adff4320a2a235f72df7cf0a7`. Signing/installed owner cert verified; install existing package `pro.celikom.yandex.nativeclonelab`, versionCode `24025616`. **[Private zip artifact, including exactly one APK](https://github.com/manufact-test/nomusic/actions/runs/50636586915/artifacts/17370846125)**. Archive ZIP SHA-256 `15212ff76771fbe9263ffde4a3faf884d4b89644e7fbd725471b7c9963f1e9ec`; do not confuse with APK checksum within bundled `SHA256SUMS.txt`.

**Нужно решение после owner-тестирования HONOR 50:** не просто отсутствие ложной подписи, а реальное APPROVED для «Всем берегам» и аналогов, правильная загрузка новой реальной NONE, «Крылья» отдельными редакциями, работа UI/шторки, музыка и Stop/Start. При ошибке — не переименовывать в GOLDEN. Основная A1-487 24025613 без изменений. Последующие задачи №2–5 записаны в `CELIKOM-ANDROID-AFTER-A1-491-TASK-QUEUE-20261220.md` и ещё не начаты.

## Постскрипт 20.12.2026 — фактический owner GO и новый handoff

Слова «телефон не тестировался» в предыдущих разделах относятся к **состоянию на момент сборки**, а не к текущему статусу. Владелец **после установки на HONOR 50** проверил много разных своих песен и сообщил, что прежняя ложная недоступность исчезла, видимых ошибок нет. В присланной диагностике v24025616 зарегистрированы **9** `METADATA_RESOLUTION=APPROVED`, **9** `WINDOW_MATCHED_ID=VERIFIED`, **9** `WINDOW_STATUS_APPLY=APPLIED`; отдельные audio source grants подтверждают работу подмены. Scope GO: проверенные треки; ни вся библиотека, ни настоящая неподтверждённая песня, ни каждый edition-path этим не доказаны. Не изменять старую защищённую GOLDEN A1-487 24025613; **последний owner-accepted рабочий checkpoint — A1-491 24025616**.

SHA256 самого APK: `2ff6bc3e4511c0c9e28b14cf0d53a5a405f0833e17f5b4a9a5ca2df75bfb3e6f`; точный binary source `07544c3df993e0ed7f02bf7a690a422f62880fd7`. Экспорт содержит `MAINLINE_DIAGNOSTIC_SESSION_GAP`: потеряно 1455 обычных событий среднего участка main ring (336720 bytes). Обнаружен недедуплицируемый вариант `FILEINFO_BIND/NO_MATCH` из-за несовпадения expected `NO_UNIQUE_CANDIDATE` / emitted `NO_UNIQUE_CURRENT_REVISION_CANDIDATE`.

**Новая единая следующая задача владельца:** до следующих backlog-задач объединить **очистку и улучшение диагностики** и **ускорение «Крылья (Другая версия)»** в одной следующей owner-signed test APK, после аудита и раздельных code checkpoints. Полное исполняемое ДЗ: `docs/android/A1-492-NEXT-CHAT-DIAGNOSTIC-CLEANUP-AND-KRYLYA-SPEED-HANDOFF-20261220.md`; очередь №3–6 неизменна, №6 публичный GitHub после Android. Документация обновлена, код Android, сервер, ZIP/APK и CI после 24025616 не изменялись.
