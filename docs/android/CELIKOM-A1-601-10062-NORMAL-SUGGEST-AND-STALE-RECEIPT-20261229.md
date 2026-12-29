# CELIKOM A1-601 — 100.62: обычная форма Suggest и устаревшая локальная квитанция

**Дата:** 29.12.2026  
**Статус:** source-only draft PR [#180](https://github.com/manufact-test/nomusic/pull/180), ветка `fix/android-a1-601-normal-suggest-reconcile-20261229`.  
**Устройство/база:** HONOR 50, CELIKOM 100.62 / versionCode `24025690`.

## Важное уточнение сценария

Первая задача относится к **обычной встроенной форме CELIKOM**. Пользователь обычным способом переключает песни, открывает «Предложить песню» и нажимает внутреннюю кнопку «Отправить предложение». На одной и той же песне кнопка периодически оказывается тусклой/disabled, затем после переключений снова становится активной.

Системная шторка Android, уведомления и повторное открытие формы из уведомлений к этому сценарию не относятся. Android — только платформа приложения.

## Задача 1 — кнопка disabled при обычном переключении песен

### Найденная причина в UI-потоке

При смене song/account identity `renderCurrentSong()` сбрасывал предыдущий `suggestionReadIdentity` и freshness baseline — это правильно, поскольку GET другой песни нельзя переносить на текущую.

Но затем вызывался только `primeSuggestionRead()`. Эта функция специально прекращает работу, пока форма Suggest уже открыта. В результате при переходе A → B → A с открытой формой новая песня теряла readiness, но новый read для неё не запускался. Внутренняя кнопка могла оставаться disabled до следующего открытия формы или другого обновления.

### Исправление

При изменении song/account identity, если обычная форма уже открыта и новая песня определена, запускается `checkSuggestionRequest(true)`:

- выполняется только существующий read-only `suggest-presence`;
- запрос привязан к новой identity/revision/account;
- никакой POST этим вызовом не выполняется;
- кнопка остаётся disabled до свежего exact-ID-B GET со статусом `NONE/NONE`;
- прежний GET другой песни не переиспользуется.

ID-A/ID-B resolver и механизмы получения identity не изменялись.

## Задача 2 — «Предложение отправлено», хотя заявки нет в админке

Для «Предубеждение и гордость — Марсель» текущая диагностика зафиксировала успешный exact-ID-B status GET:

- `IDB_PRESENCE_RESPONSE=NONE`;
- `IDB_PRESENCE_IDENTITY_CHECK=ACCEPTED`;
- `IDB_PRESENCE_STORE=APPLIED`;
- `requestStatus=NONE`, `audioStatus=NONE`.

При этом UI продолжал учитывать сохранённую локальную квитанцию. Причина: `publishSongState()` очищал квитанцию только при `requestStatus=reviewed`, но не при свежем подтверждённом `NONE/NONE`.

### Исправление

- Локальная квитанция очищается при свежем фактическом status view: `available=true`, `presentationHeld=false`, `verifiedSerial>0`, `requestStatus=NONE`, `audioStatus=NONE`.
- Display-only cache с `verifiedSerial=0` не может стереть квитанцию.
- В открытой форме in-memory результат отправки очищается только когда новый verified serial больше serial, использованного для принятого POST.
- После подтверждённого сервером `NONE/NONE` старое «Предложение отправлено» больше не должно удерживать кнопку скрытой.

## Изменённые файлы

1. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`
2. `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`

Добавлены регрессии:
- обычная открытая форма A → B → A запускает отдельную проверку для каждой identity;
- readiness песни A не переносится на B или обратно;
- кнопка активируется только после GET именно текущей песни;
- display-only NONE не очищает локальную квитанцию;
- новый verified NONE/NONE после удаления заявки очищает старый результат отправки.

## Проверки и ограничения

- Извлечённый реальный JS renderer прогнан в отдельном V8 harness: сценарий A → B → A — PASS; stale receipt → newer verified NONE/NONE — PASS.
- Синтаксис встроенного JS и тестового файла проверен.
- Полная Android Java compilation / Android source-only CI пока не заявляется как PASS: PR создан черновиком, дальнейшие проверки должны выполняться без owner APK workflow.
- Изменения не затрагивают ID-A/ID-B resolver, `NativeIdBCurrentSongIdentity`, `NativeTrackContributionPresence`, `NativeWindowSongPresence`, `ExitCallsiteWitness`, аудиоядро, FileInfo/Cipher/renderer/MediaPeriod/cache/Start/Stop, API/server/admin, Windows или расширение.
- Не добавлялись диагностические события.
- **APK не собиралась. 100.63 не создавалась. PR не слит. Stable/OTA/Floki/Store не затрагивались.**

## Следующий шаг

Владелец просматривает PR #180 и diff. До отдельного решения не сливать PR и не запускать сборку APK.
