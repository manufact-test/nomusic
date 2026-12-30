# CELIKOM A1-529 — Передача следующему чату: 100.18 установлена, ждём новый TXT ID-B

**Дата:** 24.12.2026. **Репозиторий:** `manufact-test/nomusic`. **Ветка разработки, документации и исходников:** ТОЛЬКО `main`.

## 0. Немедленное правило для нового чата

Владелец **уже сообщил, что установил CELIKOM 100.18 на HONOR 50**. Полный диагностический TXT из установленной 100.18 он **пришлёт следующим сообщением**. **Сейчас ничего не исправлять, не коммитить в код, не собирать APK, не запускать релиз, не подключаться к админке и не просить владельца повторно подтвердить установку.** Сначала прочесть документы, разобраться с ограничениями и **ждать TXT**. Не интерпретировать отсутствие TXT как команду исследовать и выпускать версию.

Отчёт пользователя об установке — достоверный факт коммуникации, но техническая проверка `WINDOW_BUILD_VERSION=V24025646` / `A1_481_FORENSIC.version_code=24025646`, воспроизведения и самой корреляции ID-B возможна только по **новому** TXT. Старую диагностику 100.17 нельзя выдавать за новую.

## 1. Исходное ТЗ ID-A и ID-B. Никакой двусмысленности

**ID-A — существующий основной идентификатор и весь действующий механизм CELIKOM.** Именно существующий механизм без изменений продолжает:
- определять текущую песню;
- проверять, существует ли версия CELIKOM для текущей песни;
- выдавать «найдено» / «не найдено», «есть» / «нет» и прочие ОБЩИЕ статусы;
- определять видимость, возможность нажать, открытие, закрытие, активность/неактивность кнопок **«Загрузить версию» и «Предложить песню»**;
- выполнять все текущие рабочие проверки, выбор/подмену трека и действия в приложении.

**Не менять ID-A НИКАК — ни источник, ни вычисление, ни переменные, ни вызовы, ни проверки, ни обработку статусов.** Не заставлять ID-A читать ID-B, не заменять его на ID-B, не объединять ID-A и ID-B. Не объявлять по имени поля, что ID-A — это конкретный MediaSession/FileInfo/publisher ID: проследить существующую цепочку read-only, не трогая реализацию. **Нельзя использовать ID-B для исправления якобы неправильного определения песни, общей доступности кнопок или их показа.**

**ID-B — второй, отдельный настоящий публичный Yandex Track ID точно текущей выбранной песни.** Это не новый основной ID. У ID-B ровно две будущие сферы:
1. **Только две внутренние зелёные отметки ВНУТРИ уже открываемых существующих окон/кнопок:** в «Предложить песню» — «уже предложена», в «Загрузить версию» — «уже загружена». Эти отметки должны при будущем разрешении сверяться с правильной административной записью по ID-B. **Они НЕ являются общим статусом песни или доступностью/видимостью кнопки.** Не создавать новые кнопки, не менять текст/функции основных кнопок, не менять условия их открытия.
2. **Только административная идентификация в будущем** — чтобы администратор получил правильный публичный Yandex Track ID именно предложенной/загруженной песни, без ID соседнего трека.

**СЕЙЧАС НЕ РЕАЛИЗУЕМ ОБЕ СФЕРЫ.** Текущая задача — исключительно **read-only диагностика и доказательство ID-B** на реальном HONOR 50. Админку, API, отправку данных и UI зелёных отметок пока НЕ менять. Переход к ним только после полного подтверждения соответствия ID-B реальной песне владельцем и получения НОВОЙ прямой команды владельца отдельно на интеграцию.

Если ID-B отсутствует, неоднозначен или не доказан, внутреннюю отметку нельзя считать подтверждённой. При этом **ID-A продолжает прежнюю работу абсолютно без изменений.** Ни короткий внутренний ID (например `93`), ни ID-A «на замену», ни ID соседней песни, ни догадка по title/time не становятся ID-B.

**Эталон существующего поведения кнопок и поиска:** CELIKOM 100.2 / `24025630` / `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`. Это эталон для охраны поведения, а **не команда откатить код к 100.2**. Исходное точное разделение ID-A/ID-B читать в `docs/android/CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md`. Исторические A1-502/A1-506 с более широкими формулировками **не имеют права переопределять A1-508**.

## 2. Жёстко запрещено трогать

- Любую логику ID-A: поиск/определение текущей песни, проверку наличия версии, общие подписи и статусы `найдено/не найдено`, видимость/доступность/открытие/закрытие кнопок `Загрузить версию` и `Предложить песню`.
- Конкретно `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`; не менять их ради ID-B.
- Воспроизведение и подмену: MAIN/GOLD `24025620`, Player/decoder/cache/LSPatch, Source/Factory как **рабочий аудиопуть**, My Wave, Start/Stop, VPN, FileInfo strict network/producer-witness/revision joins. Допустима только отдельная наблюдательная read-only диагностика ID-B, не перенаправляющая исполнение, не ослабляющая fail-closed проверки и не изменяющая observable playback.
- UI основных кнопок, шторку, общие статусы, существующий OTA/Update Center, сервер, каталог, аккаунт, API, административную систему, Windows и отдельный эксперимент A1-514 first-install.
- Подбирать ID-B по совпадению имени/исполнителя/альбома, времени, порядку callback, соседнему prefetch, `/track/93`. Никаких heuristics или fallback при неполном `current-selected` доказательстве.
- Самостоятельно придумывать новые задачи, переносить работу в другую ветку, выпускать новую версию без согласованного цикла и просить владельца делать технические действия вместо его единственного апрува.

**Точная граница:** при будущих изменениях в файлах с аудиоклассами можно добавлять исключительно **изолированные read-only диагностические наблюдения ID-B**; изменение функциональности этих классов запрещено. «Трогать ради ID-B» НЕ означает переписать рабочую систему.

## 3. Актуальная установленная версия и доказанный публичный выпуск

**Владелец сообщил: HONOR 50 обновлён до CELIKOM 100.18 / versionCode `24025646`.** Текущий `Public Stable` действительно **100.18**; её выпуск полностью подтверждён серверными проверками. Факт установки зафиксирован **со слов владельца**, нового телефонного TXT пока нет.

- Финальный исходный build commit `34eb4008fff9ac29374d060dc1309e03f660e3b7`.
- Подписанная CI сборка [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859), attempt 1, **SUCCESS**; package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING`.
- APK SHA-256 `08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`; 72 568 870 байт; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Независимая точная APK-проверка [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157), **SUCCESS**.
- Изолированный Floki CI stage [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362), **SUCCESS**. **Это не серверная root-публикация!**
- GitHub protected owner approval [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874), **SUCCESS**, reviewer `manufact-test`, `android-stable-production`; автоматический exact approved marker находится в `main:.github/release/android-a1-customer-stable.json`.
- Настоящая Floki root-публикация [51576155501](https://github.com/manufact-test/nomusic/actions/runs/51576155501), **SUCCESS**: root проверил private receipt, independent owner approval, manifest и **оба** публичных APK по SHA/размеру/HTTPS, timer active.
- Обязательная очистка одноразовой команды в `.github/deploy/floki-maintenance-request.sh`: [51576828664](https://github.com/manufact-test/nomusic/actions/runs/51576828664), **SUCCESS**, остался только safe no-op. Не запускать публикацию 100.18 заново.
- `https://celikom.com/updates/android/a1-stable.json`; `https://celikom.com/releases/android/a1/24025646-08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b.apk`; `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- Последняя server/docs-only `main` точка до этого handoff: `4621017b9fda18ba8cd2d80c383643b0928c49dc`. После документации смотреть актуальный `main`, не восстанавливать старую ветку и не пересобирать 100.18.

## 4. Что уже выяснили об ID-B

- На 100.16 / `24025644` были точные вызовы Child, но 0 доказанных Child births: linkage Parent Source/Child отклонял корректные разные объекты.
- На 100.17 / `24025645` A1-522 исправил **только read-only** Parent Source linkage. Диагностика дала **20 Child births**, 18 сопоставлений выбранного Source/Child MediaItem и **0 полных ID-B exact**. Следующий воспроизводимый отказ: `ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY`. Не утверждать, будто ID-B теперь точно совпадает с текущей песней.
- 100.18 / A1-525 добавила отдельную *наблюдательную* классификацию отказа в factory-reference проверке. Событие `A1_525_IDB_FACTORY_FIELD_PROBE` с полем `reason=` содержит полный **короткий суффикс** причины: pinned owner/contract type, classloader, нулевое/несколько точных interface-typed полей, null, другой reference `==`. Старый `uniquelyReferencesOriginalChildFactory` **не ослаблен**; если бы он отклонил, новая диагностика не разрешает такой ID.
- Текущий статус: **не доказано ни одного exact ID-B ↔ current title/artist/album выбранной песни; задача не завершена.** Нового phone TXT для 100.18 пока нет.

## 5. Задача после получения НОВОГО TXT — и только после

1. Установить фактическую `100.18 / 24025646` по файлу: `WINDOW_BUILD_VERSION=V24025646`, `A1_481_FORENSIC.version_code=24025646`, проверить непротиворечивость.
2. Разобрать **весь** TXT, дедуплицировать повторяющиеся события, посчитать уникальные source/period/child доказательства, сгруппировать `A1_525_IDB_FACTORY_FIELD_PROBE.reason`, отдельно показать, сколько ранних отказов и сколько доходят до factory gate.
3. Проверить `A1_513_IDB_CHILD_CALL_PROOF`, `A1_513_IDB_CHILD_BIRTH`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM` и связанные source/epoch/owner/track/album/selected-period события; **никаких** cross-song guesses.
4. Доказательство успеха — только одна и та же действительно выбранная текущая песня в строгой цепочке `setter → Source/Wrapper/owner/epoch → Child → Descriptor → Factory → DataSource → selected Period → MediaItem`; один правильный публичный длинный Yandex Track ID **и одновременно** принадлежащие этому MediaItem title/artist/album. Если есть кандидат ID без такого proof — статус *candidate*, **не ID-B found**.
5. Сравнить прежний отказ и новый `reason`, назвать доказанный следующий blocker, предложить **ровно узкий read-only способ** диагностики/исправления, не менять пользовательскую систему. Показать владельцу конкретные результаты; он решает дальнейший цикл.
6. **Не начинать** изменения/подписанный выпуск/approval до решения владельца на основании этой диагностики. Никакой административной интеграции сейчас или автоматически после хорошего TXT.

Владелец слушает «Мою волну» и не обязан составлять ручной список песен. Списка не требовать. Если в TXT нет доказательства exact title/artist/album — прямо сказать, что доказательства нет.

## 6. Обязательная процедура каждого следующего Android-релиза — выполнять сам ассистент

**Документ-первоисточник:** `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`. Важно различать **подписать APK** (автоматический CI с постоянным owner keystore) и **одобрить публичную публикацию** (единственное ручное действие владельца).

1. Только после разрешения владельца на **конкретный диагностический релиз** открыть актуальный `main`, сравнить public Stable marker/versionCode и scope diff. Следующая версия, если потребуется и будет разрешена, должна иметь **versionCode строго больше 24025646** (например `24025647` / условная `100.19`; не присваивать эту версию без подготовки и проверки).
2. Изменения исходников, тестов, CI-версии, документации и release selectors вносить **ТОЛЬКО в `main`**. Сначала source-only checks (workflow `.github/workflows/android-a1-497-owner-update-check.yml`) и регрессии ID-A/UI/audio; все должны быть SUCCESS. Ни один source-only test не является готовым APK.
3. **APK создаёт и подписывает штатный CI в `main`**, workflow `.github/workflows/android-a1-497-owner-private.yml`, исходный push с пометкой `[build-only-a1-497]`; оба job `validate-private-target-generators` и `build-and-deliver` SUCCESS. Использовать **старый постоянный owner signer**, установленный package `pro.celikom.yandex.nativeclonelab`, режим `UPDATE_EXISTING`; не генерировать новый ключ, не просить владельца подписать файл вручную, не делать standalone/manual или first-install APK.
4. Зафиксировать точный build `run_id`, `run_attempt`, `source_commit`, APK `SHA-256`, байтовый размер, signer и versionCode. **Одну выбранную** сборку. Не подменять сборкой с того же номера версии, но иным source SHA или другими байтами.
5. Записать эти exact данные в **`main:.github/release/android-a1-497-owner-stage.json`**; workflow `.github/workflows/android-a1-497-owner-stage.yml` независимо скачивает точный artifact и проверяет APK package/cert/manifest/SHA/size. Только SUCCESS.
6. Затем записать exact build+verify identifiers в **`main:.github/release/android-a1-497-floki-stage.json`**; workflow `.github/workflows/android-a1-497-floki-owner.yml` должен выдать SUCCESS и `A1_497_PRIVATE_SPOOL_READY`. **Это только isolated CI, не Floki root и не публикация!**
7. **ЕДИНСТВЕННОЕ исключение из правила «только main»:** защищённая ветка `feature/android-main-update-center-20261220` используется **исключительно для файла запроса owner approval** `.github/release/android-a1-497-promotion-request.json`. **Никакой разработки, Android-кода, сборки, release selectors и документов в этой ветке!** Request `schema=2` с exact versionCode, SHA, source run/commit; `baseline_version_code=24025630`, `baseline_source_commit=8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`, `ota_test_after_promotion=true`, `publish=true`. Push запускает `.github/workflows/android-a1-497-protected-promotion.yml`; preflight SUCCESS → wait environment `android-stable-production`.
8. **Владелец делает РОВНО одно действие:** ему отправляют **прямую ссылку на конкретный GitHub run**, он нажимает **Review deployments → Approve and deploy** и пишет `нажал`. **НЕ** просить `Run workflow`, не просить подпись, код, JSON, загрузку APK, SSH или публикацию Floki. **Ассистент после «нажал» сам проверяет оба job SUCCESS**, реальное reviewer approval `manufact-test` и автоматический exact marker `main:.github/release/android-a1-customer-stable.json`. До успешного апрува public server/OTA НЕ трогать. Marker вручную не редактировать.
9. **Ассистент сам** публикует через защищённый Floki maintenance `main:.github/deploy/floki-maintenance-request.sh` и штатный workflow `.github/workflows/floki-temporary-maintenance.yml` (точное имя проверить в `main`). Одноразовый root payload из проверенного A1-497 сценария, exact build/verify/approval run IDs, source SHAs, artifact IDs/ZIP size+digest и APK SHA+size — каждое значение **из фактического результата CI**, не угадывать и не заимствовать значения старой версии. Root отдельно сверяет GitHub approval и сертификат, собственный private HTTPS receipt, два публичных APK и Stable JSON по HTTPS, восстанавливает timer active. Нельзя считать CI spool общим mount с root, нельзя выполнять произвольный SSH/обходить security gate.
10. **СРАЗУ после настоящего root SUCCESS** заменить одноразовый maintenance shell в `main` безопасным no-op без команд публикации. Проверить **отдельный** cleanup workflow SUCCESS и `NO_PENDING_OPERATION`, active timer, exact approved marker. Не оставлять root-права/одноразовый payload в `main`.
11. Обновить `NEXT-CHAT.md`, APK ledger, release handoff и стандартную процедуру. Только после этого владелец устанавливает новую опубликованную версию **через встроенные «Обновления»**, не uninstall и не manual APK. Реальное runtime-подтверждение — лишь после свежего TXT. **Не объявлять ID-B или задачу завершённой по успеху сборки, подписи, GitHub approval или OTA.**

**Проверенная схема предыдущего релиза 100.18:**
- owner build [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859);
- independent verify [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157);
- Floki CI [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362);
- protected approval [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874);
- root publication+HTTPS [51576155501](https://github.com/manufact-test/nomusic/actions/runs/51576155501);
- root no-op cleanup [51576828664](https://github.com/manufact-test/nomusic/actions/runs/51576828664).

## 7. Что ответить владельцу прямо сейчас

Подтвердить, что прочитаны документы, понял точное разделение ID-A/ID-B, **НЕ** изменяешь исходники/админку/общие статусы и **НЕ** запускаешь сборку до диагностического TXT. Владелец пришлёт диагностику следующим сообщением; после получения анализировать по п. 5, сначала представить доказательства/новые узкие выводы, **затем согласовать дальнейший шаг с владельцем**.
