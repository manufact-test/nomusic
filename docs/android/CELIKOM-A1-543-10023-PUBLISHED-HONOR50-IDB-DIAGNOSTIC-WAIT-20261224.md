# CELIKOM A1-543 — CELIKOM 100.23 опубликована; ждать HONOR 50 ID-B диагностику

**Дата:** 24 декабря 2026 года.
**Статус:** публичный выпуск CELIKOM 100.23 / `versionCode 24025651` успешно завершён и проверен на стороне Floki/HTTPS. Владелец собирается установить обновление на HONOR 50. **Установка на телефоне и runtime-результат ID-B пока НЕ подтверждены.** Следующее действие — получить новый диагностический TXT после установки и прослушивания примерно 15 песен.

## 1. Текущая публичная версия и подтверждённый выпуск

- **PUBLIC STABLE:** CELIKOM 100.23, Android `versionCode=24025651`, `UPDATE_EXISTING`.
- Package: `pro.celikom.yandex.nativeclonelab`.
- APK: `CELIKOM-A1-497-24025651-UPDATE-CENTER-OWNER-CANDIDATE.apk`, размер **72 581 158 байт**.
- APK SHA-256: `6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373`.
- Постоянный owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Source commit, из которого собран APK: `c73cbcb754b179c48fafa30491b55c718289a72a`.
- `main` SHA, закреплённый в успешном root promotion 100.23: `3adea5632292722f9ef7879abddeaad762f5dd2e`. После публикации в `main` добавлены только пять документационных изменений A1-543; product source и APK не менялись.
- Protected promotion branch head после выпуска: `ae3a9dcf176cc700571cb5c73e76663f36fde833`.
- Публичный OTA feed: https://celikom.com/updates/android/a1-stable.json
- Публичный generic APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk
- Публичный immutable APK: https://celikom.com/releases/android/a1/24025651-6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373.apk

### Подтверждённая цепочка выпуска — все ключевые этапы SUCCESS

1. Source-only ID-B checks: [51649270301](https://github.com/manufact-test/nomusic/actions/runs/51649270301).
2. Owner-signed private build: [51649270336](https://github.com/manufact-test/nomusic/actions/runs/51649270336), attempt 1.
3. Независимая точная проверка APK: [51650452672](https://github.com/manufact-test/nomusic/actions/runs/51650452672).
4. Изолированная Floki CI-проверка: [51650600319](https://github.com/manufact-test/nomusic/actions/runs/51650600319).
5. Защищённое owner approval: [51651828530](https://github.com/manufact-test/nomusic/actions/runs/51651828530), reviewer `manufact-test`, environment `android-stable-production`.
6. Финальная root-публикация Floki + HTTPS-проверки: [51658231271](https://github.com/manufact-test/nomusic/actions/runs/51658231271) — SUCCESS.

В `main:.github/release/android-a1-customer-stable.json` записано подтверждение владельца для точных `24025651`, SHA `6fbd...`, source run `51649270336` и approval run `51651828530`. Root run подтвердил restricted APK intake, root-side import, private receipt, точный owner-approved marker из доверенного mirror, source ancestry, публичный feed и APK по HTTPS. Маркеры включают `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_497_PUBLIC_FEED_AND_ROOT_ACCEPTANCE_RECEIPT_PASS` и `A1_497_PUBLIC_HTTPS_FEED_BYTES_PASS`.

Промежуточные попытки root promotion до `51658231271` завершались ошибками. Они исправлены; **единственный авторитетный итоговый root run — `51658231271 SUCCESS`**. Повторно выпускать 100.23, повторять approval или просить владельца нажать Approve ещё раз нельзя.

### Автоматические проверки после обновления документации

- Документационные изменения сравнивались с release-pinned `main` `3adea563...`: изменены только `NEXT-CHAT.md`, APK ledger, release procedure, A1-542 historical banner и добавлен этот A1-543 handoff. Android product source не менялся.
- Автоматический owner-private workflow [51659641665](https://github.com/manufact-test/nomusic/actions/runs/51659641665): `validate-private-target-generators` SUCCESS; `build-and-deliver` **SKIPPED**. Новая APK из документационных коммитов не собиралась.
- Отдельный read-only witness compile [51659631015](https://github.com/manufact-test/nomusic/actions/runs/51659631015) завершился на `actions/setup-java` до компиляции: `api.adoptium.net` вернул страницу временной недоступности/инцидента. Это инфраструктурный сбой загрузки JDK, не результат ID-B тестов и не ошибка Android source. Не трактовать его как провал A1-542; повторять только когда внешний JDK API восстановится и это действительно потребуется.

### Важные изменения release pipeline, которые нельзя откатывать

- Исправлена интерполяция GitHub Actions expressions в root-promotion workflow.
- GitHub token остаётся внутри GitHub runner: он проверяет успешный build/verify, реальное approval event и reviewer `manufact-test` в `android-stable-production`. GitHub token **не передаётся на Floki**.
- APK передаётся через ограниченный SSH intake `receive-a1-apk`, где проверяется SHA-256 и создаётся intake receipt.
- Одноразовый ограниченный root-publisher передаётся штатной командой `maintenance` через stdin. Это не произвольный SSH shell и не ручной root-доступ.
- Floki root сверяет owner-approved marker из доверенного `main` mirror, ancestry исходного commit, точный hash root consumer, provenance, APK signer/version/package/size/SHA, затем публикует и проверяет публичные HTTPS bytes.
- Root script использует EXIT cleanup trap для удаления временного каталога и intake-файлов и запуска systemd timer обратно. В финальном root workflow есть `FLOKI_MAINTENANCE_OPERATION_OK`; отдельный пост-релизный read-only вывод `systemctl is-active` в этом run не зафиксирован. Поэтому не заявлять timer active без отдельной read-only проверки.
- `.github/deploy/floki-maintenance-request.sh` в `main` остаётся безопасным no-op от A1-540; он не содержит активной root-команды и не является ожидающим запросом публикации.

## 2. Что показала предыдущая диагностика 100.22

Файл: `CELIKOM-A1-Diagnostics-1798136456461.txt`, фактическая версия `WINDOW_BUILD_VERSION=V24025650`.

- 102 ID-B read probes; 16 selected retained frames; 16 Factory probes; без evictions и graph read errors.
- **0/16 `idb_complete=YES`**; все 16 Factory checks завершились `INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE`.
- В selected `u24` source-locked branch: `a1537_child_typed_field_state=NO_TYPED_FIELD`, retry state `MISSING_OBJECT`, independent branch proof `NO`.
- Original signed Track ID/title/album удалось прочитать в 16/16; `Track.default == creatorKey == setterId` совпали во всех 16.
- Artist extraction завершился `ARTIST_LIST_TYPE_OR_NAME_INVALID` в 16/16; selected `Of6.case → gg6` metadata оставались пустыми.
- Title совпал в 13/16 случаях. Три расхождения — только признаки возможного display lag/alternate edition; это **не доказательство смещения ID на соседний трек**.
- Итог 100.22: расширенные данные original Track появились, но корректный полный публичный ID-B на телефоне не был доказан.

## 3. Что вошло в A1-542 / CELIKOM 100.23

Выпущенная 100.23 содержит единый read-only ID-B пакет A1-542. Основные изменения:

1. Строгая signed Factory proof для конкретной ветви `u24 → t24 → RetryingBalancingDataSource$b`, с проверкой реальных typed/inherited fields. Не подменять доказательство совпадением имени поля.
2. Чтение signed Artist name для допустимых подписанных наследников `ru.yandex.music.data.audio.b`; пустые, неоднозначные и чужие структуры отвергаются.
3. Fail-closed exact FileInfo issuer gate. Anti-shift правило `Track.default == creatorKey == setter.publisherTrackId` сохранено; fallback на ID-A, соседний трек, prefetch или UI-title запрещён.
4. Добавлены только наблюдательные диагностические поля `a1542_*`: `a1542_child_t24_field_state`, shape первого child field, runtime class/field shape signed Artist, original-vs-display title и preceding source title match. Последнее поле явно **NOT_PROOF** и не является основанием для принятия ID-B.
5. Добавлены positive/negative JVM tests для typed/inherited Factory, missing/ambiguous/wrong delegate, nested/prefetch, signed Artist subclass и отказов по некорректным значениям.

**Это изменения исходников и диагностических доказательств, а не доказательство runtime-успеха.** Даже успешные CI, APK signature и Floki publication не подтверждают правильное соответствие ID-B реально звучащей песне на HONOR 50.

## 4. ID-A и ID-B — постоянное разделение

### ID-A — основной рабочий идентификатор, полностью неприкосновенный

ID-A используется для определения текущей песни и действующей production-логики CELIKOM. Он остаётся единственным источником для текущего определения песни, существующей логики подмены оригинального аудио, текущих статусов и поведения кнопок.

**Нельзя менять, оптимизировать, переименовывать, заменять, обходить или использовать в экспериментах:**

- алгоритм определения текущей песни и основной Track ID;
- алгоритм подмены оригинального аудио и существующее поведение воспроизведения;
- существующие статусы загруженных, проверяемых и отклонённых альтернативных версий;
- кнопки «Загрузить версию» и «Предложить песню», их доступность и поведение;
- `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence` и связанные с ними зависимости;
- ExoPlayer, Media3, decoder, playback, MAIN/GOLD `24025620`, production FileInfo и signing.

**Запрещено использовать ID-B как замену, fallback или дополнительный вход ID-A.**

### ID-B — единственная область текущей диагностики и будущего развития

ID-B — второй публичный Yandex Track ID, который в будущем предназначен для точной идентификации песни в клиентских окнах и админке CELIKOM. **Сейчас ID-B разрешён исключительно для независимой read-only диагностики.**

До отдельного решения владельца ID-B не подключать к окнам, UI, кнопкам, статусам, API или админке. Он не должен управлять воспроизведением, подменой аудио, доступностью кнопок, статусами или существующим алгоритмом определения песни. Будущая интеграция возможна только после ручной проверки владельцем реального соответствия ID-B песням и отдельного прямого разрешения.

Если строгого доказательства нет — сохранять отказ и его причину. Нельзя выдавать `idb_complete=YES` на основании названия, времени, порядка My Wave, MediaSession, соседнего кадра или предзагрузки.

## 5. Что владелец должен сделать сейчас на HONOR 50

1. Установить CELIKOM 100.23 штатно через **CELIKOM → Обновления → Проверить обновления → Скачать и установить**. Не удалять приложение, не очищать данные и не устанавливать APK вручную.
2. После установки проверить, что в CELIKOM отображается **100.23 / `24025651`**.
3. Открыть Яндекс Музыку через CELIKOM, включить **«Моя волна»** и послушать примерно **15 песен подряд**, как при обычном использовании.
4. Не выбирать песни вручную, не делать намеренных пропусков, не ставить зелёные отметки, не открывать административные окна и не менять настройки во время наблюдения. Пусть My Wave выбирает композиции сама.
5. После прослушивания открыть CELIKOM и нажать **«Сохранить диагностику»** в правом верхнем углу.
6. Найти TXT в `Загрузки → CELIKOM A1` и отправить файл следующему чату.

Если обновление не установилось или версия в приложении не `100.23 / 24025651`, не продолжать тест как будто он выполнен на новой версии: сообщить фактическую версию и текст ошибки.

## 6. Что сделать следующему чату после получения TXT

До TXT — только прочитать документы и ждать. После получения файла:

1. Подтвердить точный runtime marker `WINDOW_BUILD_VERSION=V24025651`. Если marker другой или отсутствует, не выдавать TXT за диагностику 100.23.
2. Проверить целостность `A1_530_IDB_AUDIT_SECTION` (BEGIN/END), summary, selected frames, retained frames, evictions, read errors и число Factory probes. Не предполагать, что 15 прослушанных песен дадут ровно 15 selected frames.
3. Разобрать `a1542_*` вместе с `a1537_*` и предыдущими A1-530 полями: child typed field, t24 field state, retry object, signed Factory branch, exact Source/Period/DataSource, FileInfo issuer, creator/setter, original Track/Artist/Album.
4. Проверить, появились ли `idb_complete=YES`, публичные ID-B и корректные signed artist names. Считать все отказы и причины, не только успешные кадры.
5. Отдельно проверить соответствие каждого найденного ID-B именно текущей фактически звучавшей песне. Соседние и предварительно загруженные песни — обязательный отрицательный контроль. Не считать preceding-title match доказательством.
6. Сравнить результаты с 100.22: 102 probes, 16 selected frames, 0/16 complete ID-B, 16 Factory failures, 16 Artist failures.
7. Если есть публичные ID-B кандидаты, подготовить ссылки `https://music.yandex.ru/track/<ID>` для ручной проверки владельцем. До его подтверждения называть их только кандидатами.
8. Представить владельцу: что исправилось, что не исправилось, что доказано, что осталось неизвестным и один объединённый крупный пакет следующих работ. Не дробить исправления на серию мелких релизов.
9. **Не менять код после анализа автоматически.** Сначала показать выводы и план; любые изменения — только после прямого разрешения владельца. Новый APK/релиз — только после отдельного явного разрешения на выпуск.

## 7. Запреты, которые нельзя трактовать двусмысленно

- ID-A и все его production-пути полностью заморожены.
- ID-B — только read-only диагностика до доказательства и отдельного разрешения; никаких интеграций в UI/windows/admin/API сейчас.
- Не менять аудио, ExoPlayer, Media3, decoder, playback, подмену, MAIN/GOLD `24025620` и production FileInfo.
- Не менять Windows-версию, сайт, сервер, API, backend, админку, Floki, OTA/Update Center или signing без отдельной задачи.
- Не смешивать с отдельной задачей A1-514 по первой установке приложения.
- Не переписывать и не ослаблять защитные GitHub workflows, approval gates, root verification или cleanup, исправленные при выпуске 100.23.
- Продуктовый код изменять только в `main`. `feature/android-main-update-center-20261220` использовать только для защищённого owner approval/root promotion; не разрабатывать продуктовый код в этой ветке.
- Не просить владельца вручную загружать APK, менять GitHub JSON, выполнять SSH/root-команды, запускать workflow или повторно одобрять уже успешно принятое deployment.

## 8. Полная процедура будущей публикации Android

Публикация разрешена только после анализа диагностики, согласования плана и отдельного прямого разрешения владельца на выпуск.

1. **Source checks в `main`:** проверить diff, тесты, ID-A/audio freeze gates и точную базу; зафиксировать source commit.
2. **Owner-signed build:** штатный private owner workflow собирает один APK с постоянной owner-подписью и `UPDATE_EXISTING`; ассистент проверяет run/attempt, provenance, versionCode, package, signer, размер и SHA.
3. **Independent APK verification:** отдельный workflow скачивает именно выбранный artifact и независимо сверяет подпись, package, versionCode, manifest, размер и SHA. После проверки APK не пересобирать и не менять.
4. **Isolated Floki CI stage:** проверить точный candidate в изолированном runner. Это не root publication и не публичный релиз.
5. **Protected owner approval:** создать точный approval request на отдельной ветке `feature/android-main-update-center-20261220`. Владелец лично открывает конкретный GitHub run → **Review deployments → Approve and deploy** для `android-stable-production`. Это единственное действие владельца в release pipeline.
6. **Root promotion request:** отдельный `.github/release/android-a1-497-root-promotion-request.json` на protected branch должен pin-ить точные versionCode, SHA, build run, verify run, source commit, approval run и ожидаемый `main` commit.
7. **GitHub-side approval verification:** root-promotion workflow на GitHub runner проверяет реальное approval event, reviewer `manufact-test`, environment, успешные source/build/verify runs и точный owner-approved marker. GitHub token остаётся на runner и не передаётся Floki.
8. **Restricted Floki intake:** runner отправляет APK через ограниченную команду `receive-a1-apk`; сервер проверяет metadata и SHA-256 и возвращает intake receipt. Не использовать произвольный SSH shell.
9. **One-shot root publication:** ограниченный root-publisher передаётся через штатную команду `maintenance` по stdin. Floki root проверяет trusted `main` mirror, approval marker, source ancestry, hash установленного root consumer, APK provenance, signer, package, version, размер и SHA. Только затем публикует immutable APK, generic stable APK и OTA manifest.
10. **HTTPS и cleanup:** root повторно скачивает публичный APK/feed и сверяет exact SHA/size. EXIT cleanup удаляет временный root payload/intake и запускает timer обратно; после публикации отдельно подтвердить активность timer и отсутствие pending payload read-only проверкой. `.github/deploy/floki-maintenance-request.sh` должен оставаться безопасным no-op, если отдельный контролируемый maintenance workflow не требует иного.
11. **Документы и OTA-приёмка:** обновить A1 handoff, `NEXT-CHAT.md`, ledger и release procedure. Владелец устанавливает версию только через встроенный Update Center на HONOR 50; установка на телефоне и runtime acceptance фиксируются отдельно от серверной публикации.

**Владелец нажимает только Approve and deploy. Все технические действия выполняет ассистент.** Не публиковать, не менять код и не запускать новый release pipeline без отдельного разрешения.

## 9. Документы для следующего чата

1. Этот документ — A1-543, актуальная передача и единственный текущий статус.
2. `docs/android/NEXT-CHAT.md` — верхняя секция A1-543.
3. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md` — верхняя секция 100.23.
4. `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md` — актуальная процедура и точная цепочка 100.23.
5. A1-542 — исторический отчёт по диагностике 100.22 и source-only исправлениям, не текущий статус.
6. A1-541 и A1-540 — исторические handoff по 100.22.

**Первая задача следующего чата:** ознакомиться с A1-543, NEXT-CHAT, ledger, release procedure и A1-542. После этого коротко подтвердить, что понял запреты и текущую точку, и **ждать TXT от владельца**. Никаких изменений до получения TXT.
