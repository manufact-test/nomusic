## Результат расследования A1-599 — 29.12.2026: PRIVATE 100.61 / 24025689 BUILD COMPLETE — HONOR 50 RUNTIME PENDING

**Состояние:** исправление повторного открытия «Предложить песню» из Android-шторки включено в `main` через PR [#178](https://github.com/manufact-test/nomusic/pull/178), squash commit `55a8b447328199cf4e11e759a424b3dbe6c24709`. Delivery-only certificate rotation commit `eccb334555f9e450312f07ab456a7d3f7c811c1a`. Одна приватная подписанная APK CELIKOM **100.61 / 24025689** построена успешно: [Actions #52488119517](https://github.com/manufact-test/nomusic/actions/runs/52488119517) `SUCCESS`, artifact `18130557620` — **только зашифрованный CMS**, без публичной APK. Готовая APK `CELIKOM-A1-599-10061-24025689-UPDATE_EXISTING.apk` передана владельцу прямой ссылкой в чате, не опубликована в GitHub Releases/Stable/OTA/Floki/Store.

**Точная причина:** `lastVerifiedContributionDisplay` была памятью отдельного объекта `NativeCelikomWebPanel`. Notification reopen создавал новый WebView/WebPanel без прежнего подтверждённого `PENDING`, а временно отсутствующий source-join иногда блокировал свежий GET (`SOURCE_READY_SESSION_NOT_JOINED`), поэтому в новое окно уходил `UNKNOWN` вместо read-only pending-карточки. Решение — общий только для UI verified display cache, ограниченный точным song object/revision/ownerEpoch/account. Восстановленный статус `verifiedSerial=0`: **не является подтверждением для POST**. Поздние callback закрытой панели игнорируются. `requestStatus=PENDING/audioStatus=NONE` не смешиваются. `UNKNOWN` никогда не разрешает повторную отправку. Исправлен `у\\u00a0администраторов` и соседняя типографика без изменения оформления.

**Проверки:** красный regression на старом коде воспроизвёл дефект до правки; затем 20 циклов reopen плюс PENDING/REVIEWED/NONE/APPROVED, account/owner/revision/A→B→A/stale/offline и защита POST прошли. Android source-only [#52486142196](https://github.com/manufact-test/nomusic/actions/runs/52486142196) `SUCCESS`; общий CI [#52486142047](https://github.com/manufact-test/nomusic/actions/runs/52486142047) `SUCCESS`; Windows integration [#52486142105](https://github.com/manufact-test/nomusic/actions/runs/52486142105) `SUCCESS`. Owner APK workflow полностью `SUCCESS`, GOLDEN/ID-A/ID-B/DEX/signature/provenance gates пройдены, тесты не отключались. Физический HONOR 50 **НЕ проверен**, успешный runtime не заявлять.

**APK факты:** package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING` поверх 100.60 / 24025688, without uninstall/data wipe; `first_install_authorized=false`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; APK size **72 667 174 bytes**, SHA-256 `2ec9010082ff20703857ad3dbed78fd2122a4ee66c567fb54e8630c0c1134218`. Эти значения совпадают с `BUILD-PROVENANCE.json` и `PRIVATE-DELIVERY-MANIFEST.txt`; ZIP CRC и повторное CMS-decrypt/byte-compare APK локально прошли. Не путать `versionName` оригинального Yandex-пакета `2025.10.4 #120.1gpr` из manifest с внутренней версией CELIKOM 100.61.

**Дальше:** владелец установит APK поверх 100.60 и проверит «Мало мало — Цинк Уродов» ID-B `53151391`: минимум 20 последовательных notification reopen, чередование с логотипом, карточку `PENDING`, отсутствие новых POST и скачков. Затем отдельный первый реальный тест A1-598 нового `none/pending/rejected → approved` во время воспроизведения (пример старых контрольных `53151327` / `53151325`); аудио **ни PASS, ни FAIL**, A1-599 аудиоядро не менял. При проблеме — новый диагностический TXT, не лезть в ID-A/ID-B/audio без отдельного поручения. Rollback только через ещё больший подписанный versionCode; обычный downgrade без удаления данных не гарантирован.

---


# CELIKOM — A1-599 / 29.12.2026 — HONOR 50: повторное открытие Suggest из Android-шторки

## Источники и пределы доказательств

- Установленная физически приватная **CELIKOM 100.60 / versionCode 24025688**; лог `WINDOW_BUILD_VERSION=V24025688`, в частности строки 336, 545, 623, 1475, 1551, 1595 и 1622 пользовательской диагностики.
- Два скриншота пользователя 29.12.2026 примерно в 10:42: `Screenshot_20261229_104245.webp`, `Screenshot_20261229_104257.webp`. На одном — корректная зелёная карточка **«Предложение уже на проверке»**, на втором — вместо неё **«Отправить предложение»**, визуально неактивная. Одна песня — **«Мало мало — Цинк Уродов»**, `requestStatus=pending`, аудиоверсия при этом пока отсутствует.
- Прикреплённый только в чате оригинальный диагностический TXT: `CELIKOM-A1-Diagnostics-1798530186685.txt`, ~1,2 МБ / 4807 строк. **Не коммитить оригинал**: содержит сведения о сессии/учётной записи, внутреннем воспроизведении и других песнях. Здесь только обезличенные ключевые события и номера строк оригинала. Не приписывать логу доказательства действий, которых он не содержит.
- Оригинальный лог пишет `MAINLINE_DIAGNOSTIC_SESSION_GAP;error=TAIL_DROPPED_BYTES_588273_EVENTS_2043` (строка 290): часть событий отсутствует. Это не непрерывный полный трассировочный журнал; отсутствие события **не доказывает**, что оно не происходило.

## Сообщённый пользователем точный сценарий

1. Пользователь уже отправил предложение по `Мало мало`; сервер считает его `PENDING`.
2. Вход обычным нажатием на логотип CELIKOM -> «Предложить песню»: карточка «Предложение уже на проверке» работает повторно.
3. Вход по кнопке «Предложить» **из Android-шторки**: первый раз зелёная карточка появляется.
4. Закрыть панель и **снова** войти через шторку на той же песне, не создавая новую заявку: карточка исчезает, рисуется неактивная кнопка **«Отправить предложение»**. Повторные открытия не восстанавливают правильный вид стабильным образом. Проблема именно во втором и следующих notification-entry; обычный вход работает.
5. Нажатие disabled-кнопки ничего не делает; пользователь **не просит разрешать вторую отправку**. Цель — всегда показывать уже подтверждённый pending/reviewed статус, без ложного разрешения POST, пока identity та же.

## Репродуцируемые события, подтверждающие разрыв UI/state

- **Стр. 508, 514–516:** текущий selected original source даёт строгий exact ID-B **`53151391`** для `Мало мало — Цинк Уродов`, `setter_epoch=15`. Это идентификатор из конкретной диагностики, не разрешение менять алгоритм ID-B.
- **Стр. 530, 536–537:** `IDB_PRESENCE_RESPONSE=PENDING`, `IDENTITY_CHECK=ACCEPTED;SAME_SONG_OWNER_ACCOUNT_AND_IDB`, `STORE=APPLIED;PENDING`, `revision=9`. Это подтверждённое серверное состояние *предложения*.
- **Стр. 545–549:** при открытии нового окна `WINDOW_BUILD_VERSION=V24025688`, `IDB_PRESENCE_WEBVIEW_PAYLOAD=PENDING;VERIFIED_SERVER_STATUS`, но **`WINDOW_STATUS_PAYLOAD=NONE;CTA_S1_U1`**. ВАЖНО: `WINDOW_STATUS_PAYLOAD=NONE` — статус каталога **аудиоверсии**, а не статус заявки! Одновременно `audioStatus=none` и `requestStatus=pending` — допустимое состояние; не «исправлять» одно другим.
- **Стр. 570–589:** открыть Suggest, свежий `IDB_PRESENCE_GET=STARTED;EXACT_IDB_PROOF`, `HTTP`/ответ `PENDING`, `IDENTITY_CHECK=ACCEPTED`, `STORE=APPLIED;PENDING`. Успешный путь.
- **Стр. 623–643:** следующее открытие новой WebView -> `IDB_PRESENCE_WEBVIEW_PAYLOAD=UNKNOWN;NO_VERIFIED_IDB_STATUS` при `WINDOW_STATUS_PAYLOAD=NONE`; открытие Suggest -> `IDB_PRESENCE_GET=SKIPPED;SOURCE_READY_SESSION_NOT_JOINED`. Состояние pending уже было подтверждено сервером, но новый экран не воспроизвёл его.
- **Стр. 1337–1351, 1355–1375, 1402–1422:** ещё есть несколько успешных строго проверенных `PENDING` GET/STORE для той же заявки.
- **Стр. 1475–1512:** очередной notification/reopen: `IDB_PRESENCE_WEBVIEW_PAYLOAD=PENDING` и `WINDOW_STATUS_PAYLOAD=NONE`, позднее `SAME_SONG_VERIFIED_PRESENTATION_NO_POST`, но `SUGGEST_PRESENCE_FORM=OPENED` и `IDB_PRESENCE_GET=SKIPPED;SOURCE_READY_SESSION_NOT_JOINED`. Это демонстрирует race, который надо воспроизвести на тестовом стенде.
- **Стр. 1551–1571, 1595–1615, 1622–1626:** повторяемая при открытии окон последовательность `IDB_PRESENCE_WEBVIEW_PAYLOAD=UNKNOWN;NO_VERIFIED_IDB_STATUS` -> `WINDOW_STATUS_PAYLOAD=NONE` -> `SUGGEST_PRESENCE_FORM=OPENED` -> `IDB_PRESENCE_GET=SKIPPED;SOURCE_READY_SESSION_NOT_JOINED`.
- **`SUGGEST_POST` в данном урезанном файле не встретился**; не приравнивать это к серверному доказательству отсутствия повторного запроса. Для приёмки нужны сетевой/мок-контракт и счётчик фактических POST.

## Подтверждение на уровне исходников 100.60

Файл `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`:

- `maybeOpenNotificationSuggest` раскрывает форму, вызывает `checkSuggestionRequest`; новая WebView создаётся в `open()/onPageFinished` с гидратацией и `notification-action`.
- `renderCurrentSong` показывает карточку при `contribution.available=true` + matching `revision/ownerEpoch` + `requestStatus=pending/reviewed`, либо при валидном `suggestionReceiptStatus`. Если этого состояния при открытии нет, `showSubmitSlot` становится true, а `submit.disabled=true` из-за отсутствия fresh NONE/NONE, поэтому появляется именно **неактивная** кнопка.
- `lastVerifiedContributionDisplay`/ `lastVerifiedContributionSong` — **память конкретного экземпляра WebPanel**, а не гарантированное восстановление следующего экземпляра. Гипотеза: повторный запуск из notification теряет presentation-only запись до восстановления exact Source/ID-B. **Гипотезу проверить; не объявлять корнем без трасс/тестов.**
- Native `case "suggest-presence"` при отсутствии подходящего `verifiedSerial`/identity или failed exact-source proof делает только `background.refreshContributionStatusForRead()`. В логе этот путь часто заканчивается `SOURCE_READY_SESSION_NOT_JOINED`; нельзя «исправить» путём ослабления source match/разрешения POST.
- В JS для `track_pending` использован текст **«Эта песня уже находится у администраторов на\u00a0рассмотрении.»**: NBSP после `на` есть, **после `у` отсутствует**, поэтому «у» висит в конце строки. Использовать узкое локальное исправление `у\u00a0администраторов` либо согласованную краткую формулировку; без глобальной переделки UI/CSS.

## Аудио P0 — не закрыто

`A1_598_APPROVED_SOURCE_REFRESH` в доступном TXT **не встретился**, а пользователь прямо сообщил, что **ещё не тестировал** сценарий нового approval при воспроизведении. Это **не подтверждение ни успеха, ни провала** аудиопереподготовки. Действующий P0 `NativeApprovedSongSourceRefreshGate` и FileInfo/Exo **не менять** в рамках A1-599; физическую приёмку P0 провести после восстановления UI. При проверке нужен именно переход `none/pending/rejected → approved` у уже выбранной песни, а не первый вход в уже approved трек.

## Вывод / строгие границы

**Доказан симптом:** успешный GET/STORE `PENDING` у exact Source ID-B предшествует повторному открытию, где WebPanel показывает `UNKNOWN` и rendering теряет pending-карточку, тогда как API/история предложения не изменилась. **Точный виновник** нового/старого экземпляра WebPanel, presentation-only памяти, порядка `current-song` / `notification-action`, статуса/receipt и Source-rejoin требует узкой проверки. Исправить только восстановление и представление read-only состояния; **никогда** не превращать `UNKNOWN` в `NONE` для POST, не создавать второй request и не связывать аудиостатус с заявкой.

Связанные документы: [полное ТЗ A1-599](CELIKOM-A1-599-10061-NOTIFICATION-SUGGEST-REOPEN-TZ-20261229.md), [NEXT-CHAT](NEXT-CHAT.md), [APK/rollback ledger](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md).
