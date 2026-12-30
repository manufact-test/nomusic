# CELIKOM A1-532 — Исправление read-only ID-B в исходниках. СТОП ПЕРЕД ВЫПУСКОМ

**Дата:** 24 декабря 2026 г. **Репозиторий:** `manufact-test/nomusic`, разработки только `main`.

## Явное решение владельца / текущий статус

Владелец прямо разрешил **подготовку исправления исходников и проверок**, но приказал **НЕ выпускать новую версию**, пока не ознакомится с результатами и отдельно не даст согласие. Этот документ — отчёт о **source-only** изменениях, не approval на выпуск.

- **Публичная и установленная на HONOR 50 версия остаётся CELIKOM 100.19 / `24025647`.**
- `main` source-only commit: `c35642036a45039c5a2e22d4e240cc9402d9023f`. Нет повышения `versionCode`, APK, build trigger `[build-only-a1-497]`, approval, Floki или OTA.
- `main:.github/release/android-a1-customer-stable.json` сохраняет одобренный APK 100.19: `8f83606519539217abadbb3fb914bb3f55bf6098f7ca706fe1d607ecf12fa371`. Защищённый root maintenance оставлен безопасным no-op.
- Базовый A1-531 handoff: [CELIKOM-A1-531](CELIKOM-A1-531-10019-PUBLISHED-OTA-READY-IDB-COMPREHENSIVE-DIAGNOSTIC-HANDOFF-20261224.md).

## Факты из нового TXT владельца (CELIKOM 100.19)

Файл `CELIKOM-A1-Diagnostics-1798119357191.txt`, `WINDOW_BUILD_VERSION=V24025647`.
Комплексный A1-530 read-only аудит: **104 чтения**, **20 чтений с выбранным MediaItem**, **20 Factory-probes**, **20 отдельных retained frames**, **21 Child birth**, evicted frames=0, child evictions=0, graph errors=0. В 20 из 20 выбранных Factory-probes: `INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE`, внутренний target — `Kf4$a`, записанная Original Child Factory — `u24`. Во всех данных старой версии `idb_complete=NO`, что правильно, если строгая связь не доказана. Обычная лента потеряла часть событий, но новый отдельный A1-530 экспорт сохранился без eviction.

## Проверенная структура оригинальных подписанных DEX

Для разбирательства использован **исходный publisher-signed original APK #120, встроенный в уже опубликованный owner-signed 100.19 APK**, с проверкой тождественности SHA. Объектные типы и связи исследованы локально без отправки чужого APK/DEX, аудиофайлов, персональных данных или содержимого полей в репозиторий.

1. Реальный оригинальный `Ir8` Child содержит поле интерфейса `CC2$a` с экземпляром **`u24`**. Сама `u24` содержит единственное typed `CC2$a` поле, указывающее на **`t24`**. `t24` хранит один typed field `RetryingBalancingDataSource$b`, а не прямую ссылку на вложенную Factory выбранного читающего DataSource. Это первая ветвь.
2. Отдельная цепочка фактически открытого DataSource: внешний **`Or2$a`** (typed `CC2$a` поле) → вложенная `RetryingBalancingDataSource$b` → typed `CC2$a` поле с объектом **`Kf4$a`**. Это вторая ветвь. Оба пути существуют в оригинальных DEX, их объектное равенство **не требуется**, иначе старый ID-B gate ошибочно отклоняет реальные источники.
3. Подписанный выбранный `Of6` — это обфусцированный Media3 MediaItem, не Java-объект с полем `mediaMetadata`. Его exact typed поле `Of6.case:Lgg6;` ведёт к оригинальному MediaMetadata. В `gg6`: поля `if:CharSequence` (title), `for:CharSequence` (artist), `new:CharSequence` (albumTitle); значения читаются с **выбранного** `Of6`, не из MediaSession и не по времени.
4. Публичный creator ID остаётся привязан к уже доказанной original `Period→Source→Child→DataSource` цепочке и issuer FileInfo. Новый gate срабатывает **только после старых строгих Source/Child/descriptor/selected-item/producer-source/issuer проверок** и не разрешает чужую ветвь/неизвестный класс/неоднозначное поле.

## Изменено ТОЛЬКО в read-only ID-B

- `A1530IdBSessionAudit.java`: добавлены `signedSourceFactoryBranchesExact`, `signedBranchesByTypedIdentity`, `exactSignedOf6Metadata`; строгая проверка классов + **единственного exact typed поля** на каждом звене без вызова методов поставщика. В прямой A1-530 TXT export добавлены `a1532_signed_media_id/title/artist/album/status` именно selected `Of6`.
- `StageBAudioEvidence.java`: ID-B-only `classifyA1513IdBCurrentPeriodItem` теперь допускает **два независимо проверенных подписанных пути Factory** вместо невозможного прямого равенства, но только после существующих source gates. Existing fail-closed safeguards не ослаблены; аудио/ID-A здесь не участвуют.
- `ExitCallsiteWitness.java`: ID-B-only выбранные метаданные читаются из `Of6.case → gg6`, а не из отсутствующего `mediaMetadata`. `idb_complete=YES` требует доказанного exact source/issuer, полного заголовка/исполнителя/альбома из подписанного выбранного MediaItem и валидного публичного Track ID.
- `A1530IdBSessionAuditTest.java`: positive доказательство независимых подписанных factory branches и отрицательные тесты чужой вложенной Factory, неверного типа, третьей фабрики и неподходящего MediaItem.

**НЕ менялось:** ID-A (его исходный ID, определение песни, наличие песни, общие статусы, доступность/видимость/открытие кнопок `Загрузить версию` / `Предложить песню`), ни подмена аудио, ни Media3/Exo Player, ни FileInfo/signer/OTA, ни UI зелёных отметок, ни API/админка/Windows/first-install A1-514.

## Проверки и что ещё не доказано

- Source-only Android 35, JVM и Golden A1-495 scope: [51598552543](https://github.com/manufact-test/nomusic/actions/runs/51598552543) **SUCCESS**; лог `A1_497_OWNER_UPDATE_CANDIDATE_SAFE_SCOPE_PASS`, `A1_532_SIGNED_BRANCH_FACTORY_AND_METADATA_FAIL_CLOSED_JVM_PASS`, `A1_530_COMPREHENSIVE_IDB_READONLY_JVM_PASS`.
- Extended pinned original signed-source, full Android module compile, JVM regressions and explicit ID-A/audio/admin immutability: [51598552530](https://github.com/manufact-test/nomusic/actions/runs/51598552530) **SUCCESS**.
- Owner-private automation: [51598552517](https://github.com/manufact-test/nomusic/actions/runs/51598552517), `validate-private-target-generators=SUCCESS`, **`build-and-deliver=SKIPPED`**. Это ключевое подтверждение, что APK НЕ собирался.

**Не объявлять работу ID-B окончательно подтверждённой.** Положительный JVM-тест доказывает строгую логику относительно тестовых структур; точный original DEX подтверждает class layout и связи. Но только после отдельного решения пользователя, нового подписанного APK и воспроизведения в «Моей волне» на HONOR 50 можно доказать реальные runtime-совпадения `idb_complete=YES` для текущих песен. `gg6` может не иметь всех трёх метаданных для некоторых треков: функция оставляет `NO`, а не угадывает. MediaSession producer witness ранее был `producer_exact=false`; это не приравнивается к доказательству текущего ID-B.

## Следующий шаг / стоп-условие

Сейчас **остановиться перед новым выпуском** и представить владельцу, что найдено, что закоммичено и какие тесты пройдены. Владелец может попросить ещё исходную проверку или отдельно согласовать **одну новую тестовую OTA-версию**; только в последнем случае запускать штатную owner-signed процедуру, с отдельно защищённым approval владельца. Без прямой команды никакой новой версии, публикации или изменений API/админки.
