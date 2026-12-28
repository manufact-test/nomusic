# CELIKOM — A1-588 / 100.54 / 24025682 — HONOR 50 status/event replay + single-slot Suggest

**Дата:** 2026-12-28. **База:** приватная 100.53 / 24025681, уже установлена на HONOR 50. **Режим выпуска:** один приватный подписанный `UPDATE_EXISTING`; публичные Stable, OTA, Floki и first-install не трогать. **Статус HONOR 50 runtime:** PENDING после установки.

## Исходная диагностика (100.53)

Источник: `CELIKOM-A1-Diagnostics-1798460476049.txt` (RAW не коммитить), 5219 строк, один `MAINLINE_DIAGNOSTIC_SESSION_GAP`: `TAIL_DROPPED_BYTES_729761_EVENTS_2340`. Первая песня и следующие визуально начинали работать. После перехода альбом → «Моя волна» было 2–3 пропуска; в журнале rev11–13 фиксировались `NO_EXACT_IDB_PROOF`, `SOURCE_READY_SESSION_NOT_JOINED`, дальнейшие proof/GET иногда опаздывали до следующего переключения. Для first Source epoch1: `A1587_FIRST_POSITIVE_READ=OWNER_MATCH_DATASOURCE_SAME`, `A1587_FIRST_SESSION_GATE=READY`, затем `A1586_LATE_SIGNED_TO_STATUS=REJECTED/CURRENT_SELECTED_MEDIAITEM_NOT_PROVEN`; одно событие `A1587_FIRST_LATE_WAKE=WAITING/SELECTED_CHILD_NOT_READY`, позже `REJECTED/WEAK_REFERENCE_OR_SESSION_CHANGED`. `A1513_STATUS_PROOF_GATE=ACCEPTED` отдельно встречается, но нельзя подменять им доказательство полного exact-IDB status GET. Весь gap не позволяет считать потерю всех 2–3 переходов доказанно восстановленной.

Скриншоты: Suggest показывал одновременно кнопку и текст `Статус заявки сейчас недоступен`, либо оставлял пустой отступ после исчезновения текста. Причина в A1-587 CSS: `min-height:34px` и принудительный `display:block!important;visibility:hidden!important` для `[data-suggest-note][hidden]`, а JS оставлял submit-кнопку видимой при UNKNOWN.

## Реализовано (source-only)

**P0 — не терять exact-IDB событие во время занятого identity worker.** В `NativeCelikomBackgroundPresence.java` добавлен coalesced `identityWakePending`; вместо глухого `IDENTITY_WORK_ALREADY_QUEUED` теперь сохраняется один флаг и выполняется `scheduleContributionWarm(songState.state())` из `finally` уже после завершения предыдущей проверки. Новый HTTP GET всё равно требует старого A1-562/A1-513 proof текущего Source, совпадения owner/revision/account. Никаких новых таймеров, доверия публичному candidate ID, POST/Upload и аудио изменений. Предыдущий protected BG SHA `bec5463f67627d6571bc234eb745d25abf85bc8a`; новый полностью закреплённый SHA `22f1719d1a064d28eea70507ffcee65cbf903194`, обе версии проверяются независимыми Golden/prebuild pin.

**P1 — одна область формы.** В `NativeCelikomWebPanel.java` добавлен `data-suggest-action-slot`: внутри только кнопка либо текст проверки; не одновременно. Удалён искусственный нижний отступ / hidden-but-visible CSS. Для ранее verified NONE/NONE кнопка видна при открытии и при повторном GET без перестроения. При UNKNOWN/неподтверждённом ID-B вместо кнопки отображается сообщение. Серверный PENDING/REVIEWED сразу показывает результат. Свежий успешный exact GET с `verifiedSerial` по-прежнему обязателен для POST; stale/account switch/cancelled/duplicate не открывают заявку.

## Проверки и выпуск

- A1-506 UI/DOM: [Actions #52295020337](https://github.com/manufact-test/nomusic/actions/runs/52295020337) — SUCCESS.
- A1-562 exact current original Source: [Actions #52295546365](https://github.com/manufact-test/nomusic/actions/runs/52295546365) — SUCCESS.
- A1-563 status/JVM/Android Java: [Actions #52295546235](https://github.com/manufact-test/nomusic/actions/runs/52295546235) — SUCCESS.
- Golden A1-495 + приватный owner prebuild: [Actions #52295267606](https://github.com/manufact-test/nomusic/actions/runs/52295267606) — SUCCESS; private build-trigger `validate-private-target-generators=SUCCESS`.
- Приватный build-only Actions: [Actions #52296590502](https://github.com/manufact-test/nomusic/actions/runs/52296590502) — validate and build-and-deliver SUCCESS.
- Прямой APK `CELIKOM-A1-588-10054-UPDATE_EXISTING.apk` (не ZIP); build commit `5390bfea86845d9d1c5838746434ac477fd801f4`, artifact `18049584429` (`celikom-a1-497-24025682-update-center-owner-test-private`), размер 72 654 886 байт, SHA-256 `c66ed282556b22da25dd355807a86af22d4fc38809019a5f43f1cafa31b5ee28`.
- Package `pro.celikom.yandex.nativeclonelab`; versionCode `24025682`; signer SHA-256 ожидается прежний owner `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` — должен быть проверен по самому APK и build receipt.
- Public release: **NO**; HONOR 50 runtime: **PENDING** до проверки владельцем.

## Следующая приёмка HONOR 50

Поставить **поверх 100.53 без удаления данных**. На 5 холодных запусках проверить первую песню; затем повторить сценарий «Моя волна → альбом → песня альбома → Моя волна» и 20 быстрых переключений A→B/B→C/A→B→A. Проверить Suggest сразу и через 20+ секунд, NONE/PENDING/REVIEWED/UNKNOWN, отсутствие пустоты и скачка, отсутствие неверного ID или двойного POST. Экспортировать полный TXT, включая `IDB_PRESENCE_ID_RESOLVE` (`DEFERRED/IDENTITY_EVENT_REPLAY_QUEUED`, `REPLAYED/COALESCED_CURRENT_SONG_EVENT`), `A1_585_STATUS_ARCHIVE`; из-за предыдущих dropped events не объявлять runtime PASS без этого теста.

**Rollback:** приватная 100.53 / 24025681, [owner Actions #52289553010](https://github.com/manufact-test/nomusic/actions/runs/52289553010). Обычная установка более низкого versionCode Android невозможна без специального сценария; не удалять приложение ради отката без проверки.


---

**Runtime HONOR 50 после публикации A1-588 / 100.54 (28.12.2026): FAIL.** Первый трек иногда без статуса; альбом ↔ «Моя волна» вызывает длительную потерю status proof. Не считать 100.54 исправлением. Новый forensic/TZ: [A1-589](./CELIKOM-A1-589-10054-RUNTIME-FAIL-ROOT-CAUSE-AND-10055-IMPLEMENTATION-TZ-20261228.md), source TXT `CELIKOM-A1-Diagnostics-1798465128798.txt` (RAW приватный, не в GitHub; 5055 строк, 3563 пропущенных events). Status-only coalescing активен; проблема в exact selected/issuer/source→session join. Никаких новых APK/изменений code в рамках этой docs-only передачи.
