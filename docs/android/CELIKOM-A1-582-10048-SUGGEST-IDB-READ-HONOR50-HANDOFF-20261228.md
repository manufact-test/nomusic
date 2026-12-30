> **ДОПОЛНЕНИЕ / 28.12.2026 / A1-583:** Владелец проверил 100.48 на HONOR 50: Suggest/ID-B нестабильны даже без VPN, **runtime FAIL**. Подтверждена гонка Source exact ID-B перед обновлением MediaSession revision и массовый `GET SKIPPED`; новый отчёт и обязательное ТЗ: [A1-583](CELIKOM-A1-583-10048-RUNTIME-FORENSICS-AND-IDB-STABILITY-TZ-20261228.md). Этот A1-582 документ хранить как историю сборки, не как доказательство стабильности. Новая APK не выпускалась.

# CELIKOM — A1-582 / 100.48 / 24025676 — Suggest exact ID-B status-only read

**28.12.2026. Приватная owner-signed APK собрана. HONOR 50 runtime пока не подтверждён.**

## Сборка

- Репозиторий `manufact-test/nomusic`, ветка `main`. **Source APK commit:** `821c6f82883c7c4dff181d235f7c4bdf2ef8c947`. Коммит с этой документацией будет новее, но не относится к исходникам APK.
- GitHub Actions [52247195456 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52247195456); **оба job SUCCESS** — `validate-private-target-generators` и `build-and-deliver`. Источниковые независимые регрессии: A1-562 [52247195458 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52247195458), A1-563 [52247195361 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52247195361) и [52246829723 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52246829723).
- Приватный owner-only artifact ID **18031271503**, ZIP `celikom-a1-497-24025676-update-center-owner-test-private`, **52 762 866 байт**; ZIP прошёл CRC, извлечён один APK.
- APK **`CELIKOM-A1-497-24025676-UPDATE-CENTER-OWNER-CANDIDATE.apk`**, **72 642 598 байт**, SHA-256 **`681b2dfe52d15362eb3803150c052192298d54318ca3c3d64a7ad101dbe8f839`** — сверено с фактическим APK, `SHA256SUMS.txt` и `BUILD-PROVENANCE.json`. Package `pro.celikom.yandex.nativeclonelab`; CELIKOM **100.48 / Android versionCode 24025676**.
- Подпись владельца: SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, прежняя; signer verified по отчёту. Строго **`UPDATE_EXISTING` поверх 100.47**, нельзя удалять приложение или очищать данные. `first_install_authorized=false`, `product_release=false`, `native_runtime_tested=false`, `audio_tested=false`.
- Публичная Stable **100.31 / 24025659** без изменений. Не было публикации OTA, Floki, сайта, Chrome, Windows, backend/API, админки или Stable.

## Диагностика, по которой внесено исправление

Владелец прислал `CELIKOM-A1-Diagnostics-1798441833204.txt` и скриншот `Screenshot_20261228_101011.webp` с «Выход — Легенды Про»: на 100.47 **все песни показывают «Проверяем статус существующей заявки…»**. Лог фиксирует **58 `IDB_PRESENCE_ID_RESOLVE=UNAVAILABLE/NO_EXACT_IDB_PROOF`**, затем **58 `IDB_PRESENCE_GET=SKIPPED/CURRENT_IDB_NULL`**. В данном сеансе ни один version-status GET из Suggest не получил ответа: это не доказательство ошибки сервера. В то же время другие callback показывали отдельные успешные ID-B issuer/selected-MediaItem свидетели A1-513, которые не доходили до статуса Suggest из-за более строгого позднего A1-512 current-audio-read proof.

**Корень проблемы:** read-only проверка серверной заявки использовала тот же строго ограниченный и часто кратковременный ID-B resolver, что отправка POST. A1-581 лишь убрал ложную красную ошибку, превратив её в бесконечное ожидание.

## Изменения A1-582 (узкий status-only канал)

- `NativeIdBStatusReadLatch.java` — новый read-only latch: сохраняет exact A1-513 ID-B **только** в renderer callback после подтверждения выбранного дочернего MediaItem, связанного original source/issuer и живого holder/source/wrapper/track/album. Внутренние ссылки weak; сверяются snapshot object, revision, ownerEpoch и setterEpoch. При смене песни, владельца/аккаунта, источника или поколения старый ID-B нельзя использовать.
- `ExitCallsiteWitness.java` — `rememberA1513StatusReadIdentity` в уже существующем read-only renderer callback; `currentA1513IdBForStatusRead` повторно проверяет текущий original source и совпадение ID. Не вызывает звуковых операций. Строгий `takeCurrentIdBContributionProof` остаётся прежним.
- `NativeCelikomBackgroundPresence.java` — только путь **GET `tracks/version-status`** при нехватке строгого доказательства использует ранее подтверждённый exact A1-513 status-only ID; повторно проверяет эту же ID на ответе. Отдельная метка `A1513_STATUS_ONLY_IDB`. **`resolveContributionIdForSubmit`, POST Suggest/Upload не менялись:** они по-прежнему требуют строгий A1-512/A1-513 proof.
- `NativeCelikomWebPanel.java` — когда статус GET не удалось получить, вместо вечного «Проверяем…» показывается «Статус заявки сейчас недоступен. Переключите трек и попробуйте снова.»; кнопка остаётся заблокирована. Нельзя считать эту надпись равной подтверждённому серверному `none`.
- `NativeIdBStatusReadLatchTest.java`, WebPanel JS tests, source-gates, prebuild version allowlist, Golden source stripping и приватная workflow-кандидат 100.48. Проверки включают смену song/revision/owner/source/holder/setter; существующие protected audio, ID-A, POST/Upload и signed source остались неизменны.

**Изменения коммитов:** `1eb322bae41103070780e344f559929262db7eb5` (source + tests), `52757bb3efe7b84a6dc849f46a9941357a6d7980` (исправление названия переменной в legacy test), `821c6f82883c7c4dff181d235f7c4bdf2ef8c947` (private build trigger; тот же код).

## Что проверить на HONOR 50

Установить 100.48 **поверх 100.47**, не удаляя приложение и не очищая данные. Открыть Suggest на ранее падавших песнях, включая «Выход — Легенды Про» и «Нахуй — Зануда»; проверить существующую pending, reviewed и none, переход между песнями и повторное открытие. `PENDING/REVIEWED` должны отображаться без POST. Только подтверждённое `NONE/NONE` допускает раскрытие штатной кнопки, затем сама отправка всё ещё требует строгий ID-B.

Если на каком-то треке точный A1-513 тоже недоступен — будет сообщение о недоступном статусе вместо бесконечного ожидания. **100.48 ещё НЕ runtime PASS и не гарантирует, что каждая песня получит ID-B.** Если кнопка при none не отправляет — это отдельный, более строгий путь POST, требующий нового TXT. Нельзя применять ID-A/MediaSession/название как замену ID-B.

Владелец пришлёт диагностический TXT со 100.48; собирать новую APK или править исходники **только после проверки этого TXT**. Не трогать ID-A detection/action gates, Source/DataSource/ExoPlayer/PCM/GOLDEN, аудиоподмену, публичную Stable, backend и Update Center. Следующие отдельные вопросы из старых handoff: исчезающая отметка после отправки/альбома; первая песня при входе «Проверяем…». Не смешивать их с данной задачей.
