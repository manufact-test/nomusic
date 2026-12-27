# CELIKOM — A1-581 / 100.47 / 24025675 — приватная APK после нестабильности чтения Suggest

**28.12.2026. Приватный пакет собран и проверен, HONOR 50 runtime пока НЕ подтверждён.**

## 1. Источник, сборка и ограничения

- Репозиторий `manufact-test/nomusic`, только `main`. **Source commit APK:** `c0bf7e13e9cb76592fee2ff77838eae9e09d1f12`. После документационного коммита `main` может быть новее: всегда перепроверять.
- Owner-only GitHub Actions [52183318568 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52183318568), оба job `validate-private-target-generators` и `build-and-deliver` **SUCCESS**. Остальные текущие source-only проверки: A1-562 [52183318578 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52183318578); A1-563 [52183318619 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52183318619).
- Private artifact ID **18005566585**, имя `celikom-a1-497-24025675-update-center-owner-test-private`; ZIP **52 762 154 байта**. ZIP скачан и локальная CRC проверка PASS.
- **APK:** `CELIKOM-A1-497-24025675-UPDATE-CENTER-OWNER-CANDIDATE.apk` — **72 638 502 байта**; SHA-256 **`8393386ef52714180b637f586bfb2594271b2d78f29b5e3d9aec26f6e892cbb8`**. SHA-256 получен заново из фактической распакованной APK и совпал с `SHA256SUMS.txt` и `BUILD-PROVENANCE.json`.
- Пакет `pro.celikom.yandex.nativeclonelab`; CELIKOM **100.47 / versionCode 24025675**. Persistent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, прежний. Встроенный отчёт пакета и workflow подтверждают signer.
- Только **`UPDATE_EXISTING` поверх 100.46** на HONOR 50, без удаления приложения и очистки данных. `first_install_authorized=false`, `product_release=false`, `native_runtime_tested=false`, `audio_tested=false`.
- Публичная **Stable 100.31 / 24025659 НЕ менялась**. OTA, Update Center, Floki, сайт, Chrome, backend, Windows и публичный релиз не трогались.
- В чате владельцу передана отдельная raw APK; путь из этого сеанса НЕ переносить в другой чат без фактической проверки файла. GitHub run/artifact служит постоянным источником.

## 2. Суть проблемы по трём диагностикам 100.46

Владелец прислал `CELIKOM-A1-Diagnostics-1798410226720.txt`, `CELIKOM-A1-Diagnostics-1798410875759.txt`, `CELIKOM-A1-Diagnostics-1798410984905.txt`, а также красный скриншот.

- «Нахуй — Зануда», ID-B `1944608`: когда существует полный текущий proof, GET получает `PENDING`, сохраняет ответ и доставляет карточку «Предложение уже на проверке» без POST.
- В смешанном TXT 100.46 было **8 успешных ID-B GET**: 4 `NONE` и 4 `PENDING`, все `IDB_PRESENCE_IDENTITY_CHECK=ACCEPTED` и `IDB_PRESENCE_STORE=APPLIED`; фактических ошибок этих GET не было.
- При иных переключениях: `IDB_PRESENCE_ID_RESOLVE=UNAVAILABLE` / `NO_EXACT_IDB_PROOF`, затем `IDB_PRESENCE_GET=SKIPPED/CURRENT_IDB_NULL`. В этом TXT зафиксировано 56 `UNAVAILABLE` против 9 `READY`. Это реальные отсутствующие подтверждения точного ID-B, не ошибки сервера. На одном треке SCHOKK сначала была красная карточка, а после переключения туда-обратно корректный `NONE`.
- В 100.46 `checkSuggestionRequest()` на каждом открытии формы насильственно ставил `contribution=unknown/refreshing`. Нативный `case "suggest-presence"` вызывал `background.refreshContributionStatus()`, который делал `contributionPresence.invalidatePending()` и стирал даже достоверный предыдущий результат; при отсутствующем ID-B GET не запускался, WebView получал `unknown` и показывал ложную красную серверную ошибку.

**Важно:** A1-581 убирает ненужную инвалидацию и ложную красную UI-ошибку при чтении, но **не исправляет и не ослабляет внутренний ID-B resolver**. В случае длительного отсутствия proof статус может остаться в ожидании, POST по-прежнему запрещён. Нельзя объявлять всю нестабильность ID-B устранённой до runtime-проверки.

## 3. Изменения A1-581 (минимальный объём)

- `NativeCelikomBackgroundPresence.java`: отдельный метод `refreshContributionStatusForRead()` для открытия формы; не вызывает `invalidatePending()`, сохраняет уже verified song/account server state до нового GET. Старый `refreshContributionStatus()` с необходимой инвалидацией **сохранён** для Suggest POST и Upload.
- `NativeCelikomWebPanel.java`: `suggest-presence` вызывает только новый read-only метод. JS при повторном открытии той же revision/owner сохраняет проверенный `pending/reviewed/none` как отображаемое состояние, но помечает `refreshing=true` — это **не разрешает повторный POST** до свежего `NONE/NONE`. При неготовом ID-B/unknown показывает нейтральное «Проверяем статус существующей заявки…», а не автоматически красную ошибку. Поздние ответы другой песни игнорируются прежней identity-логикой.
- Тест `webpanel-current-song.test.mjs`: сохранение `pending` при read-only reopen, ожидание вместо красного при `unknown`, запрет кнопки и отсутствие Suggest POST. Обновлены узкие source guards, version/prebuild gates и private build workflow на 100.47.
- **Не изменены:** `NativeIdBCurrentSongIdentity.java`, `NativeIdBSubmissionWait.java`, `NativeTrackContributionPresence.java`, `ExitCallsiteWitness.java` и логика ID-A, Source/Period/DataSource, GOLDEN/ExoPlayer/PCM/audio, Upload implementation, API/backend, админка, авторизация, OTA и публичная Stable.
- Source/workflow commits: `996dc7363535ee319b64bef8e8e68f17f296438c` (продукт), `1594b48923c10666c3978993f983b37fb6520ab6` (test correction), `130d247b7bf3adba884d5f471db1c45804753d39` (source-only rehearsal version), `c0bf7e13e9cb76592fee2ff77838eae9e09d1f12` (один owner-only `[build-only-a1-497]`).

## 4. Следующая проверка HONOR 50

Владелец ставит APK поверх 100.46 (сохранить данные) и присылает свежий полный diagnostic TXT 100.47. Желательно на тех же песнях: «Нахуй — Зануда» (существующая pending), SCHOKK (раньше red → none при возвращении), другая без заявки. Проверить открытие Suggest, повторное открытие, переключение туда-обратно и отсутствие дублирующего POST. Если статус остаётся на «Проверяем…» — **сразу экспортировать диагностику в момент проблемы**, не переключая песню до экспорта, и сопоставить `IDB_PRESENCE_ID_RESOLVE → GET → RESPONSE → STORE → WEBVIEW_PAYLOAD` по revision/owner.

**Не путать следующую отдельную задачу:** исчезновение собственной отметки после реального Suggest POST и перехода в альбом. **Последняя** отдельная задача: первая песня при запуске висит на «Проверяем…». Не смешивать.

**После этой передачи:** никаких новых правок и новых APK без свежей диагностики владельца. Текущая 100.47 — приватный кандидат, runtime PASS НЕ присваивать.
