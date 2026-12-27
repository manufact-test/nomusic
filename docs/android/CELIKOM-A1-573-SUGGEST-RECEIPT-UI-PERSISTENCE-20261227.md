# CELIKOM — A1-573: HONOR 50 RUNTIME REVIEW + SUGGEST RECEIPT PERSISTENCE

**Дата:** 27.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Единственная рабочая ветка:** `main`  
**Source commit:** `ecbd23719a4909890422b22566a3af5cc391d638`  
**Назначение:** зафиксировать разбор новой HONOR 50 диагностики и source-only исправления потери результата Suggest после повторного открытия WebView.

## 1. Runtime findings

Входные материалы владельца:
- `CELIKOM-A1-Diagnostics-1798372634084.txt`
- screenshot с карточкой «Предложение отправлено» для **«Нахуй» — Зануда**.

### Первая попытка — Can You Feel My Heart

- `ADMIN_IDB_RESOLUTION` запущен для revision 1, correlation 10.
- Resolver не получил точный ID-B proof для закреплённой первой песни.
- Пока выполнялось ожидание, текущая песня сменилась на **«Нахуй» — Зануда**, revision 2; media identity изменилась.
- Для уже новой песни был зафиксирован точный ID-B proof `1944608`.
- Первая операция завершилась `STALE_IDENTITY` через 14,568 мс. До `NativeOwnerControlPlane.requestTrack` она не дошла, следовательно, первый административный POST не запускался.
- Это правильное поведение stale protection. Нельзя брать proof новой песни для предыдущей и нельзя ослаблять ID-A/song identity checks.

### Вторая попытка — «Нахуй» / Зануда

- Для revision 2 точный ID-B `1944608` получил `EXACT_IDB_READY` за 8 мс.
- После возвращения к той же песне proof повторно восстановился за 9 мс.
- Владелец подтвердил, что предложение появилось в административной панели.
- Screenshot показывает карточку success. В коде `NativeOwnerControlPlane.requestTrack` статус `track_request_submitted` выставляется только после multipart `POST /api/v1/track-requests` с HTTP 202. Поэтому screenshot + фактическое появление записи в admin подтверждают успешную вторую отправку; отдельной POST/HTTP строки в приложенном TXT нет.

## 2. Root cause: lost Suggest result after reopen

- Success state хранился только в JS-переменных внутри WebView.
- При закрытии CELIKOM panel WebView уничтожался; новое окно создавалось с пустым JS state.
- A1-563 `requestStatus` является информационным и не должен менять action gates. Использовать его как новый ID-B gate нельзя.
- Поэтому сервер мог уже хранить pending request, а новая WebView снова показывала доступную форму Suggest.

## 3. A1-573 source-only fix

Изменены только:
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`
- `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`

Что сделано:
1. После server-confirmed Suggest response сохраняется локальный UI receipt в private SharedPreferences.
2. Receipt key — SHA-256 от account-session scope + существующего ID-A publisher track ID. Сырые ID, email, session token не сохраняются.
3. Allowlisted receipt statuses: `track_request_submitted`, `track_pending`, `track_already_approved`.
4. При повторном открытии той же песни receipt восстанавливает карточку и бейдж «Уже отправлена», даже если WebView и revision изменились.
5. Другой ID-A и другая account session не наследуют receipt.
6. При server `requestStatus=reviewed` локальный receipt удаляется, чтобы reviewed-предложение не блокировало последующее действие.
7. ID-B `requestStatus` остаётся display-only; `canSuggestWindow`, `canUploadWindow`, `publisherForAction`, `matchesPublisherForAction` и ID-A action gates не менялись.
8. Если текущая песня меняется во время ID-B wait, UI теперь явно сообщает: «Текущая песня изменилась во время проверки. Предложение не отправлено.» Stale protection остаётся неизменной.
9. В текстах «на рассмотрение» и «на рассмотрении» добавлен non-breaking space после «на».

## 4. Protected scope

Не менялись:
- ID-A detection, binding, identity rules и action gates.
- ID-B resolver/proof latch и source/Period/holder binding.
- GOLDEN audio core, ExoPlayer/Media3, Source, Period, DataSource, FileInfo, Decoder, PCM, AudioTrack.
- Backend, API, БД и административная панель.
- Upload flow.
- Windows, Chrome Extension, сайт и FlokiNET.
- OTA / Update Center, подписи, сертификаты, secrets и ключи.

## 5. CI and package state

- A1-506 UI/source regression: run `52106496653` — SUCCESS. Node test for actual embedded Suggest/Upload UI and pure-Java identity regressions passed.
- A1-562 source-only same-read checks: run `52106496671` — SUCCESS.
- A1-563 source-only/JVM workflow: run `52106496660` — SUCCESS. Android diagnostic Java source compilation, ID-A/WebPanel/ID-B contribution regressions, pure-Java suites and protected-scope checks passed. No APK build in this workflow.
- A1-571 owner-private workflow: run `52106496628` — SUCCESS; `validate-private-target-generators` passed, `build-and-deliver` was SKIPPED because no build authorization marker was present.
- No APK was built, no versionCode changed, no OTA/first-install/Stable/Floki/publication was started.
- Installed private CELIKOM 100.40 / `24025668` remains the pre-A1-573 build. Public Stable remains `100.31 / 24025659`.

## 6. Next steps

1. Wait for the owner's separate authorization before building a new private `UPDATE_EXISTING` 100.40 APK. Do not build or publish autonomously.
2. After authorized installation, test Suggest: successful POST, card after closing/reopening WebView, same song after revision change, no receipt leakage to another song/account, and receipt clearing after admin review.
3. Test Upload separately. Upload was not changed and is not runtime-validated by A1-573.

**Do not change any protected scope listed above.**
