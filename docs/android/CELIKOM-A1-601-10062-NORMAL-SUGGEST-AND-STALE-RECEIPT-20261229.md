# CELIKOM A1-601 — 100.62: очистка устаревшей квитанции Suggest после подтверждённого NONE/NONE

**Дата:** 29.12.2026  
**Статус:** кандидат приватного UPDATE_EXISTING 100.63 / versionCode `24025691` поверх 100.62 / `24025690`; исходная ветка PR [#180](https://github.com/manufact-test/nomusic/pull/180), ветка `fix/android-a1-601-normal-suggest-reconcile-20261229`.  
**Устройство/база:** HONOR 50, установленная CELIKOM 100.62 / versionCode `24025690`; кандидат обновления — 100.63 / `24025691`.

## Состав этой версии

В PR оставлена только задача №2: устранение устаревшей локальной квитанции «Предложение отправлено», когда администратор удалил заявку и сервер уже подтвердил, что заявки больше нет.

Первоначальная задача №1 — периодически disabled внутренняя кнопка «Отправить предложение» в обычной форме после ухода с песни и возврата — **удалена из кода и тестов PR**. Предложенная автоматическая проверка при смене song/account identity создавала второй `suggest-presence` и провалила существующий source CI. Это изменение не принимается и не должно возвращаться как workaround. Задача №1 остаётся отдельным расследованием; причина пока не объявлена доказанной.

## Задача №2 — устаревшая квитанция после удаления заявки в админке

Для «Предубеждение и гордость — Марсель» ранее была зафиксирована успешная проверка точного ID-B:

- `IDB_PRESENCE_RESPONSE=NONE`;
- `IDB_PRESENCE_IDENTITY_CHECK=ACCEPTED`;
- `IDB_PRESENCE_STORE=APPLIED`;
- `requestStatus=NONE`, `audioStatus=NONE`.

При этом интерфейс продолжал показывать локальный результат «Предложение отправлено». Причина: persisted receipt очищался при `requestStatus=reviewed`, но не при свежем подтверждённом `NONE/NONE`.

### Оставленное исправление

- Native `publishSongState()` очищает persisted receipt только при реальном доступном status view, не удерживаемом display-only presentation cache, когда `verifiedSerial` строго больше serial, сохранённого вместе с принятым POST, и сервер вернул `requestStatus=NONE`, `audioStatus=NONE`. Сам serial GET, разрешившего POST, сохраняется рядом с квитанцией, переносится при миграции session scope и передаётся renderer отдельным top-level полем `suggestionReceiptVerifiedSerial` в `window-status` payload.
- Display-only cache с `verifiedSerial=0` не может удалить квитанцию. Повторный WebView с тем же serial, который был до POST, также не может удалить её; только более новый verified GET может подтвердить удаление заявки.
- В открытой форме in-memory submitted result очищается только после более нового verified serial, чем serial, использованный для принятого POST. Для WebView recreation этот baseline теперь хранится вместе с persisted receipt.
- `PENDING`, `REVIEWED`, `APPROVED`, UNKNOWN, stale или display-only state не трактуются как подтверждённый NONE.

## Отдельное расследование задачи №1 — без автоматических повторных GET

Из runtime handoff известны факты: на 100.62 внутренняя кнопка была визуально disabled в отдельных возвратах к песне, а при последующих заходах снова работала. В диагностике `CELIKOM-A1-Diagnostics-1798551108615.txt` (5 466 строк) отмечено 18 `SUGGEST_PRESENCE_FORM`, 61 `IDB_PRESENCE_GET`, 42 `WEB_UI_DISPATCH`; буквальных stages `SUGGEST_IDB_REUSE` и `SUGGEST_POST` нет. Сырой TXT не публикуется в GitHub; в текущей рабочей сессии доступно только его handoff-описание, не сам файл, поэтому точную последовательность отдельных событий нельзя выдавать за заново проверенную.

В текущем renderer внутренняя кнопка зависит не только от серверного `NONE/NONE`, но и от:
- совпадения `suggestionReadIdentity` с текущим song/revision/owner/account key;
- `verifiedSerial > suggestionReadBaseline`;
- срока `suggestionReuseValidUntil`;
- актуального `NONE/NONE`.

При изменении song/account identity renderer сбрасывает локальную готовность. `primeSuggestionRead()` работает только при закрытой форме. Открытие формы запускает один существующий `checkSuggestionRequest()`; native `suggest-presence` может повторно использовать свежий verified GET через `resolveVerifiedContributionForSuggest()`, либо запросить read refresh при отсутствии подходящего proof. Это существующая модель, её нельзя заменять безусловным запросом при каждом payload/identity update.

Следующий анализ должен установить, почему при конкретном возврате не совпадает read identity / serial / verified reuse или почему native не возвращает `suggest-presence-reused`. Проверять корреляцию по revision, stateSequence, media digest, account scope, verifiedSerial и результату Source check. Не добавлять повторяющиеся GET, polling, таймеры, retry loops или автоматический запрос при каждом изменении песни. Не ослаблять exact ID-B / account / owner / POST gates.

## Изменённые файлы

1. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java` — только логика очистки stale receipt; автоматический read-on-song-change удалён.
2. `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs` — оставлены проверки persisted/in-memory receipt; A→B→A auto-read тесты удалены.

Документы:
- `docs/android/CELIKOM-A1-601-10062-NORMAL-SUGGEST-AND-STALE-RECEIPT-20261229.md`
- `docs/android/NEXT-CHAT.md`

## Проверки и ограничения

- Предыдущий CI на варианте с auto-read провалился: тест `test_embedded_webpanel_native_js_keeps_current_song_and_ctas_atomic` зафиксировал два `suggest-presence` вместо одного. Это и есть причина удаления первой правки.
- После удаления первой правки и привязки receipt к serial принятого POST требуется повторный source-only CI. До его завершения PASS не заявляется.
- Разрешена только приватная UPDATE_EXISTING APK 100.63 / 24025691 после PASS source/prebuild gates. Не публиковать в Stable/OTA/Floki/Store; не загружать plaintext APK в публичные Actions artifacts.
- Не менять ID-A/ID-B resolver, `NativeIdBCurrentSongIdentity`, `NativeTrackContributionPresence`, `NativeWindowSongPresence`, `ExitCallsiteWitness`, аудиоядро, FileInfo/Cipher/renderer/MediaPeriod/cache/Start/Stop, API/server/admin, Windows, Chrome extension, Stable/OTA/Floki/Store.

## Следующий шаг

Проверить source-only CI обновлённого PR #180. После PASS собрать только приватную UPDATE_EXISTING APK 100.63 / `24025691` поверх 100.62. Первая задача остаётся открытой; её неудачная автоматическая проверка удалена и в релиз не входит.
