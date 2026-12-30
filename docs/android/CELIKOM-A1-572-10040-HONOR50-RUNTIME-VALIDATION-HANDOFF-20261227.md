# CELIKOM — A1-572: 100.40 / 24025668 — HONOR 50 RUNTIME VALIDATION HANDOFF

**Дата:** 27.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Единственная рабочая ветка:** `main`  
**Назначение этого handoff:** передать следующий чат в состояние ожидания свежей диагностики владельца. Source fix и приватная APK уже готовы. Не начинать новые правки вслепую.

## 1. Текущий статус

- A1-572 source correction внесена в `main`; исправление отделяет owner-selected SLOT_B holder из A1-562 от renderer Period из A1-513.
- Приватная APK CELIKOM **100.40 / Android versionCode 24025668** собрана и выдана владельцу для установки поверх уже установленной 100.40.
- Build run: [52102718436 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52102718436). Artifact ID: `17972984096`.
- APK: `CELIKOM-A1-497-24025668-UPDATE-CENTER-OWNER-CANDIDATE.apk`.
- Package: `pro.celikom.yandex.nativeclonelab`; size **72 630 310 bytes**; SHA-256 `4ee7dc209f259e08b4d6e7734b9695e5b51a19453362a3b6bdcd70a9b7c2c1ee`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `owner_signer_verified=true`.
- Build mode: `UPDATE_EXISTING`; `first_install_authorized=false`; `product_release=false`.
- Source fix commit: `a4bac0dbba128e5cee214d049282e48c656ab979`. Test-only follow-up: `706c201dde13d2fcde8b795f8cb7f66c65bdaf0a`. Build source snapshot: `5c7fb5fa9cfef24a4a836e83f61773e9bfdb2f11`. Текущий docs HEAD намеренно не фиксируется в этом документе: при входе получить актуальный HEAD `main` через GitHub и не использовать старые SHA как текущую вершину.
- Public Stable remains **100.31 / 24025659**. No OTA, Floki, website, production or public publication was performed.

## 2. Предыдущая HONOR 50 диагностика и причина отказа A1-571

Диагностический файл: `CELIKOM-A1-Diagnostics-1798370354330.txt`; владелец также прислал screenshot формы Suggest.

- A1-571 запускала `ADMIN_IDB_RESOLUTION / BOUNDED_WAIT`, затем завершала его как `FAILED / STALE_IDENTITY` примерно через **19.864 секунды**. Административный POST не достигался.
- Точный ID-B для песни «А мы на любовь гадали» — Татем — **существовал: `114056472`**. Он подтверждён A1-562 signed same-read и A1-513 exact selected MediaItem.
- Корень дефекта A1-571: A1-562 read join хранит owner-selected SLOT_B holder; A1-513 proof привязан к renderer Period. A1-571 latch ошибочно сравнивал holder/read-join с renderer Period и отбрасывал валидное доказательство.
- После этого ID-A/current-song snapshot сменился. Существующая stale-identity защита корректно заблокировала отправку старой заявки. **Эту защиту нельзя ослаблять.**
- A1-572 correction разделяет holder и renderer Period binding. Это source correction, не доказательство успешного runtime POST.

## 3. Что изменено в A1-572

- В ID-B proof join исправлено сопоставление owner-selected SLOT_B holder и renderer Period. A1-562 holder сравнивается с holder; A1-513 renderer Period остаётся отдельной точной привязкой.
- В Suggest UI удалена отдельная статусная плашка «Проверяем публичный ID песни…».
- Пока идёт отправка, обратная связь должна быть на самой кнопке: **«Отправляем…»**. Повторные нажатия блокируются.
- После подтверждённого сервером `track_request_submitted` должна открываться карточка **«Предложение отправлено»** с текстом «Песня передана администраторам на рассмотрение.»
- Результат старой песни не должен отображаться после смены song identity.
- Эти изменения прошли source/UI/JVM/build regressions, но поведение на реальном HONOR 50 ещё не подтверждено.

## 4. CI / проверки

Успешные проверки:

- A1-506 UI regressions: run `52102068088`.
- A1-571 private/protected source validation: run `52102068015`.
- A1-562 ID-B source/JVM regressions: run `52102068054`.
- A1-511 full Android compile/JVM: run `52102068016`.
- A1-572 owner-private APK build: run `52102718436` — SUCCESS.
- GOLDEN audio-core integrity, ID-A/WebPanel/ID-B regressions, account-specific gates, DEX/provenance/package/signer verification — PASS.

Ограничение: build был `PACKAGE_ONLY_NO_EMULATOR_RUNTIME_TEST`; `native_runtime_tested=false`, `audio_tested=false`. Ни CI, ни APK packaging не подтверждают фактическую работу Suggest/Upload на HONOR 50.

## 5. Что должен сделать следующий чат

1. Сначала прочитать этот документ, `docs/android/NEXT-CHAT.md`, Android version/rollback ledger и старый A1-571 handoff (он содержит подробную историю диагностики и source investigation).
2. Получить актуальный HEAD `main`. Работать только в `main`.
3. Ознакомиться с состоянием и **ждать**, пока владелец передаст свежую диагностику и дальнейшие правки. Владелец прямо сообщил, что будет отправлять диагностику и все новые изменения в следующий чат.
4. Не просить повторно старый TXT или screenshot: они уже описаны в этом handoff. Не смешивать старую диагностику A1-571 с новой диагностикой A1-572.
5. Когда придёт новая диагностика, сначала разобрать именно её целиком: фактический runtime flow, ID-B proof, ID-A/current-song snapshot, статус POST/response, UI result. Сопоставлять с A1-571 только для объяснения разницы.
6. Не вносить новые правки, не запускать сборку и не менять версию до получения свежей диагностики и отдельного указания владельца. Не объявлять задачу решённой по одному факту успешной сборки.

## 6. Обязательные запреты — ничего лишнего не трогать

**Нельзя менять:**

- ID-A detection, current-song identity/revision, publisher pin, account/action gates и stale-identity protections.
- GOLDEN audio core и воспроизведение: ExoPlayer/Media3, Source/Period/DataSource, FileInfo strict flow, Cipher/Decoder/PCM/AudioTrack, routing, Start/Stop, очередь и «Моя волна».
- Backend, API, БД, административную панель и серверные контракты.
- Windows-клиент, Chrome extension, сайт и FlokiNET.
- OTA / Update Center, публичный release pipeline, signer/secrets и ключи подписи.
- Public Stable **100.31 / 24025659**.

**Нельзя делать без нового прямого указания владельца:**

- Выпускать новую APK/versionCode или новую приватную сборку.
- Запускать first-install, OTA, Stable, Floki, production deployment или публичную публикацию.
- Перестраивать архитектуру, добавлять новые player/audio hooks или ослаблять проверки ради прохождения отправки.

Текущая выданная A1-572 APK — только приватная `UPDATE_EXISTING` сборка для проверки на телефоне. Новые правки сначала должны быть обоснованы свежей диагностикой.

## 7. Критерий подтверждения на HONOR 50

Suggest считается подтверждённым только если свежая диагностика доказывает:
- точный ID-B proof привязан к правильному holder/renderer контексту;
- ID-A/current-song action snapshot остаётся действительным до отправки;
- административный POST реально достигнут и сервер вернул подтверждённый `track_request_submitted`;
- UI показывает карточку результата, а не зависшую форму или ложное сообщение об успехе;
- при смене песни/ревизии старый запрос корректно отменяется.

Upload проверять отдельно и не считать исправленным только потому, что прошёл Suggest.

---

**Точка остановки следующего чата:** ознакомиться с документами, проверить HEAD `main`, подтвердить владельцу, что контекст принят, и ждать свежую диагностику/указания.
