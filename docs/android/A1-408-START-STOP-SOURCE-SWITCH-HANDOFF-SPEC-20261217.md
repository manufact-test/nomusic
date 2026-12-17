# CELIKOM Android — A1-408: реальный «Старт» / «Стоп»

> **ВАЖНО: НИЖЕ ИСТОРИЧЕСКОЕ ТЗ ДЛЯ ОТВЕРГНУТОЙ APK 24025567.** Не выполнять заново команды «создать ветку A1-408», «новая APK не готова», «сначала ищи селектор». От 17.12.2026 уже создана ветка `experiment/android-a1-408-start-stop-audio-20261217`, реализован свежий штатный publisher Source replay, подписанная частная **24025568** построена успешно [Actions #50094062774](https://github.com/manufact-test/nomusic/actions/runs/50094062774). **Следующая задача — сначала проанализировать НОВУЮ диагностику, которую пользователь уже приложил в следующем чате.** Текущая авторитетная передача: [A1-408 24025568 owner diagnostic handoff](A1-408-24025568-OWNER-DIAGNOSTIC-NEXT-CHAT-HANDOFF-20261217.md). Здесь ниже полезны старые ошибки/первые логи 24025567 и требования, но не стартовые инструкции. P0 на устройстве до анализа/аудиотеста не принят.


**17.12.2026 · P0 OPEN · передача в следующий чат.** Этот документ — ДЕЙСТВУЮЩЕЕ ТЗ. Старые A1-406 и A1-407 — история и источник данных, а не повод вновь собирать неработающие кнопки.

**Репозиторий:** `manufact-test/nomusic`.
**Ветка с новейшим кодом и исправлениями UI:** `experiment/android-a1-407-owner-remediation-20261217`. Следующий чат должен проверить её live HEAD и создать отдельную ветку `experiment/android-a1-408-start-stop-audio-20261217` от этой базы. Не откатывать А1-405 и не работать от default.
**Последний установленный owner APK:** `24025567` (source/build commit `0c853dac6f24f18ee9aded19f1fdd73a87f9db08`, Actions [50064999059](https://github.com/manufact-test/nomusic/actions/runs/50064999059)), подпись/UPDATE_EXISTING PASS, **Start/Stop OWNER FAIL**. Предыдущий owner-positive `24025565`; защищённая audio-база `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Подпись SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
**Дополнительно:** [A1-407 implementation/status](A1-407-IMPLEMENTATION-STATUS-20261217.md), [A1-407 owner rejection](A1-407-24025566-HONOR50-OWNER-REJECTION-REMEDIATION-SPEC-20261217.md), [A1-405 regression history](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md).

## 1. Что принято и что сломано

**OWNER PASS для `24025567`:** одна панель из кружочка C/уведомления без наложения, отсутствие прыгающих элементов, действия «Загрузить» и «Предложить» в уведомлении на подходящей песне. Сама обычная подмена работает. **Никаких правок этих функций**, кроме неизбежных регрессий, не делать.

**OWNER FAIL:** «Стоп» выключает новые grants, но **продолжает звучать CELIKOM**. «Старт» зависает на «Включаем…» и **не переключает** слышимый текущий трек. Скриншот: «Как в 2010 — Татем, Ямыч Восточный Округ», версия доступна. Оранжевый блок с сообщением о старом потоке — **не нужен пользователю**, как и самостоятельно придуманные статусы.

Уже выполнено **после owner-проверки, только в source A1-407**: возвращены прежние слова «Режим включён» / «Остановлено», удалены HTML `data-stream-warning`, CSS `.stream-warning` и JS показ оранжевой плашки; тесты синхронизированы. **В APK 24025567 этих source-правок нет.** Не собирать новую APK только ради косметики.

## 2. Owner diagnostic: точные факты, а не предположения

Файл пользователя `CELIKOM-A1-Diagnostics-1797517396501.txt`, ~2295 строк, 284473 байта. Сырой файл в git не коммитить. `MAINLINE_DIAGNOSTIC_SESSION_QUALITY` (стр. **821**) указывает `TAIL_DROPPED_EVENTS_0` в захваченном mainline, но экспорт bounded prefix/tail.

- **430:** `WINDOW_BUILD_VERSION=V24025567`.
- **456:** `CUSTOMER_PUBLISHER_TRANSPORT; STOP; CELIKOM_GRANTS_REVOKED_YANDEX_PLAYBACK_UNCHANGED`. Это означает: Stop не меняет **уже открытый** Exo source. Оранжевая плашка была лишь пояснением.
- **564, 580:** `MAINLINE_OWNER_AUTO_START; START_REQUESTED → ENABLED`: активировалась owner-сессия, не обязательно новый audio.
- **601:** `START_GRANT_WAIT=GRANT_READY`: сервер выдаёт valid grant; не пытаться лечить отсутствие разрешения.
- **605–607:** `START_FRESH_RELOAD=REPREPARE_REQUESTED`; `PLAYER_CONTROL=PLAY_FROM_MEDIA_ID`; `START=RESELECT_DISPATCHED_WAITING_FOR_APPROVED_FRESH_SOURCE`. Отправлен MediaSession reselect, **не подтверждён новый активный source/Period**.
- **628–632:** после reselect UI snapshot меняет `revision=1→2` при том же `media_digest=c3189f36c2523ef3`. По словам владельца та же песня. Это указывает на **вероятную** потерю in-flight Start из-за несовпадения служебной revision, не доказывая, что фактически сменилась песня.
- **969–970:** grant/reselect есть, но audio correlation `PATCHED_NO` и нет `FRESH_CELIKOM_SOURCE_AND_POSITION_VERIFIED` для Start. Не принимать зелёный статус или отправленный транспорт за слышимый успех.
- **498–508:** `AUDIOTRACK_PAUSE/FLUSH/STOP` без привязки (`UNBOUND`); не выдавать за доказанный результат кнопок.

## 3. Точные места исходников

Module: `android/native-yandex-hooklab/exit-callsite-witness-module/`.
Java: `app/src/main/java/pro/celikom/a1exitwitness/`.

**`ExitCallsiteWitness.java`:**
- около **6986** `sameCustomerSongSnapshot` сравнивает UI `id && revision`.
- **10667–10730** обновление MediaSession: `ownerPublisherStartAttempt=null` при `!sameCustomerSongSnapshot`, **без terminal finish и очистки `ЗАПУСК`**. Похоже, поэтому «Включаем…» висит после рефреша ревизии. Проверить и починить на уровне same-logical-track vs genuine switch.
- **7460–7480** `finishPublisherStartAttempt`; **7479–7537** `schedulePublisherStartVerification`: проверяет свежий source, grant, восстановление позиции.
- **11558–11644** `Commands.start/stop/modeStatus`: Stop сейчас `setMobileManualStop(true)` + `control.stop()` + UI, **без source rebind**.
- **11890–12022** `autoStartOwnerIfSession`, **12024–12185** `requestManualCurrentTrackStart`: exact Publisher ID → grant → `prepareRestore/dispatchOnce()` → `playFromMediaId` → verification.
- около **7390–7440** старый `dispatchExactOwnerPlayerStop` и недоступный пользователю Restore-flow: **не подключать вслепую**, возможны обрыв музыки и потеря позиции.

**`NativeOwnerControlPlane.java`:** `stop()` отзывает будущие grants и увеличивает owner epoch; не заменяет открытый decoder/source.

**`NativePublisherTransport.java`:** `ReloadTicket`, точная MediaSession, `playFromMediaId` и позиция — команда доставки, **не подтверждение выбора нового аудио**. Обычный reselect уже пробовали.

**`NativeRendererStreamEvidence.java`:** `armFreshPublisherSourceReload`, `verifyFreshPublisherSourceReload`, `currentOriginalSourceGeneration`, `currentExactPublisherTrackIdForSource`: источник подтверждён только после **нового source setter generation, нового source object, активного player/engine и выбранного period SLOT_B**.

**`NativeCelikomWebPanel.java`:** оранжевая плашка уже выпилена в рабочей ветке; внутренний `STOPPED_STREAM_UNVERIFIED` может остаться для telemetry, но не выводить его отдельно пользователю.

## 4. Что сделать следующему чату, последовательно

**Шаг 0 — база.** Прочитать этот документ, проверить live HEAD A1-407, fork A1-408. Убедиться, что сохранены owner-проверенные P1 и удалена плашка. Не начинать расследование всего проекта с нуля.

**Шаг 1 — исправить залипание Start.** Проследить sequence после `playFromMediaId`: rev 1→2, кто делает `ownerPublisherStartAttempt=null` и почему terminal handler не вызывается. Различать обновление UI-ревизии **той же композиции** и настоящую смену песни/сессии. Защитить по exact publisher TrackID/current source+session/ownerEpoch/intentGeneration, не смешивать MediaSession ID с source Publisher TrackID. На любой отмене обязательно снять pending `STARTING` и завершить status; stale Start не оживляет Stop. Не увеличивать timeout/retries.

**Шаг 2 — переключать реально открытый источник, а не статус.** Исследовать **точку вызова source setter действующего Яндекс-проигрывателя** и найти безопасный re-open/rebind того же трека с прежней позицией. Зафиксировать доказуемую цепочку `grant → actual new source setter → current selected player/period → exact audio bytes → restored position`. При **Stop** revoke новых grants + реально активировать **оригинальный** источник уже звучащего трека; при **Start** включить grants + реально выбрать **CELIKOM**. Команда `playFromMediaId` или `control.enabled()` — не success. Не заводить второй player, не ломать FileInfo/Cipher/decoder/PCM/AudioTrack без узкого доказанного плана, не вызывать голый `Player.stop()` ради «переключения».

**Про предложенную пользователем «искусственную мини-ошибку».** Не делать: отключение или исключение в патче не меняет уже открытый stream, может дать тишину/обрыв вместо оригинала. Единственный полезный аналог — **контролируемая инвалидация вместе с доказанным повторным открытием исходного source**.

**Шаг 3 — UI/регрессии.** На экране только существующие кнопки/статус; **никаких новых баннеров, оранжевых/жёлтых карточек, технических сообщений и новых пользовательских режимов**. Ранее восстановлены слова «Режим включён» и «Остановлено»; не возвращать «Готов для новых треков» и «Источник подтверждён». Не давать вечного «Включаем…», не показывать «Остановлено» как доказательство оригинала до проверки. Тесты: same-song revision churn, genuine track change, Start→Stop→Start, stale callbacks, close/reopen, source setter proof, same position, no warning/DOM jitter, notification buttons, singleton, My Wave, account, статус песен. Запустить старые A1-405/406/407 регрессии, native renderer JVM, Android compile.

**Шаг 4 — APK ТОЛЬКО после работающего кода/CI.** Одна private signed UPDATE_EXISTING APK `versionCode>24025567` (например 24025568), package `pro.celikom.yandex.nativeclonelab`, **тот же signer**, без release/публикации, без uninstall и очистки данных. Предоставить владельцу **не ZIP, а прямой APK**, лишь после подтверждения реального файла/ссылки. CI PASS не означает акустический PASS.

**Приёмка на HONOR 50:** трек с готовой версией звучит CELIKOM → Stop **слышно оригинал без паузы и обнуления позиции** → Start **слышно CELIKOM без паузы и обнуления позиции**, повторный цикл; всё остальное (уведомления, одно окно, стабильный интерфейс, обычные треки/My Wave, аккаунт) как в 24025567; баннеров нет.

## Итог checkpoint

**Готово:** принятые P1, восстановленные status labels в source, удалённая оранжевая плашка в source, owner diagnostics/точная карта Start/Stop.
**НЕ ГОТОВО:** фактическое переключение audio, fix silent-revision-cancel, новая APK. **P0 остаётся открытой до проверки на HONOR 50.**
