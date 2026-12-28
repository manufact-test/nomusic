# CELIKOM — A1-587 / 100.53 / 24025681 — PRIVATE UPDATE_EXISTING, HONOR 50 runtime pending

**Дата:** 2026-12-28. **Репозиторий:** `manufact-test/nomusic`, `main`. **База для установки:** PRIVATE 100.52 / 24025680 (A1-586), уже установлена на HONOR 50. **Пакет:** `pro.celikom.yandex.nativeclonelab`.

## Что изменено

**P0 — первый Source epoch 1 (status-only):** добавлен отдельный A1-587 архив причин первого positive Source read, session/owner/read состояния; после подписанного `EXACT_SIGNED_CURRENT_SOURCE_READ` A1-562 выполнена строгая проверка текущего selected original Period/MediaItem и A1-513 proof. Если выбранный элемент ещё не готов, только для первого epoch 1 сохраняется слабая ссылка на строгий tuple; существующие события original Period/child и current-song инициируют ограниченное повторное status-only доказательство. Никаких таймеров, доверия одному числовому кандидату ID, мутирования audio/PCM/Source или запросов GET без A1-513 proof. Отказ документируется. Фактическое отсутствие доказанного epoch1 в предыдущей 100.52 (из-за 833 dropped events) ещё требует реального теста.

**P1 — форма «Предложить песню»:** открытие сохраняет видимый verified server status без принудительного `refreshing`. Submit остаётся в фиксированном слоте, request PENDING/REVIEWED не исчезает во время тихого GET; для NONE кнопка не меняет место. Успешный GET получает монотонный `verifiedSerial`, привязанный к track/revision/owner/account; только новый успешный ответ на той же identity разрешает новую заявку. Ошибка/UNKNOWN, смена песни или аккаунта, повторное быстрое открытие не разблокируют POST. Protected POST/Upload и ID-A не менялись.

**Не изменено:** GOLDEN audio-core, PCM, Source, оригинальный FileInfo, Start/Stop, Mode0/Mode1, замороженный `NativeRendererStreamEvidence.java`, backend/admin API, Chrome, Windows, сайт, Stable/OTA/Floki/first-install. Полный runtime PASS не заявлен.

## Проверки

- A1-562: [GitHub Actions #52288556586](https://github.com/manufact-test/nomusic/actions/runs/52288556586) — SUCCESS.
- A1-563: [GitHub Actions #52288556464](https://github.com/manufact-test/nomusic/actions/runs/52288556464) — SUCCESS, включая компиляцию Android Java и JVM/DOM регрессии.
- A1-506 UI/DOM: [GitHub Actions #52288030703](https://github.com/manufact-test/nomusic/actions/runs/52288030703) — SUCCESS.
- Golden/owner prebuild: [GitHub Actions #52288556707](https://github.com/manufact-test/nomusic/actions/runs/52288556707) — SUCCESS; приватный build-trigger prebuild повторно SUCCESS.
- Единственная PRIVATE `build-and-deliver`: [GitHub Actions #52289553010](https://github.com/manufact-test/nomusic/actions/runs/52289553010) — **SUCCESS**. Build commit `1ab12fdcfb0a5d44422f0373c541d85ccac15cba` содержит единственный `[build-only-a1-497]`; публичная доставка не активирована.

## Артефакт и локальная проверка

- Прямой APK: `CELIKOM-A1-587-10053-UPDATE_EXISTING.apk` (не ZIP); исходный GitHub private artifact ID **18048487109**.
- Размер: **72 654 886 байт**; SHA-256 **`2e33e52ba34ee47cfdd5126774b90f61a3b70585aad0d5fdc329faa895b57fa0`**; совпал с `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`.
- Android manifest: `package=pro.celikom.yandex.nativeclonelab`, `versionCode=24025681`; owner signer SHA-256 **`048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`**, тот же сертификат, что у 100.52.
- Installation: **UPDATE_EXISTING поверх установленной 100.52, без удаления приложения и данных**. Не использовать first-install.

## Обязательный HONOR 50 runtime acceptance

1. Установить APK поверх 100.52. Выполнить **не менее 5 холодных запусков с разными первыми треками**; первый exact status должен появляться без переключения.
2. Выполнить **20 переходов A→B/B→C/A→B→A**: следующие песни не должны терять статус, ошибочный ID недопустим.
3. Открывать Suggest сразу и через 20+ секунд для NONE, PENDING, REVIEWED. Проверить, что кнопка ни на кадр не прыгает, нет ложного NONE и двойного POST. Проверить переключение песни и смену аккаунта.
4. Экспортировать полный TXT с `A1587_FIRST_*`, `A1586_LATE_SIGNED_TO_STATUS`, `A1_585_STATUS_ARCHIVE`; до анализа **runtime PENDING**, не считать проблему первой песни доказанно закрытой.

**Rollback:** PRIVATE 100.52 / 24025680, [owner Actions #52279657577](https://github.com/manufact-test/nomusic/actions/runs/52279657577), private artifact ID `18044116881`. Android не поддерживает downgrade `versionCode` обычной установкой без удаления данных; не выполнять rollback без отдельного проверенного сценария.
