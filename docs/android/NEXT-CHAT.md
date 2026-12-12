# CELIKOM Android A1 — NEXT CHAT
Дата: 12.12.2026

## Сначала прочитать
1. Этот файл.
2. `docs/android/A1-386-EXACT-STOP-FRESH-RESELECT-IN-PROGRESS-20261212.md`.

## Рабочая точка
- GitHub: `manufact-test/nomusic`
- Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android code HEAD: `01c60f704372498c61dcaeb79e15bde657d32144`
- Documentation: текущий HEAD этой ветки.
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — не менять.
- MAINLINE-1 — не менять.

## Исправление A1-387
Проблема была в приоритете статуса:
- Существующий FileInfo signed grant и успешный DTO patch подтверждали CELIKOM-версию текущего трека.
- Поздний presence-ответ `none` мог перезаписать `approved`, когда временный аудиокеш grant (TTL 30 секунд) уже не проходил проверку.
- В `NativeCurrentSong` добавлено положительное подтверждение signed grant, привязанное к точному snapshot: Track ID + metadata revision + owner epoch.
- Presence `none` и сетевой сбой не стирают подтверждение в том же snapshot/epoch.
- Серверный `pending` остаётся авторитетным и блокирует повторную отправку.
- Смена owner epoch или metadata revision инвалидирует proof.
- Существующий `NativeOwnerControlPlane` записывает proof только после проверки действующего signed grant. WebPanel и Suggest/Upload guards используют это состояние.

Не создан новый детектор, Player, статусный объект или UI. Backend не менялся. FileInfo/Cipher audio implementation не переписывался.

## Проверки кода
- `NativeCurrentSongTest`: 88 cases PASS.
- Account/UI security contract: PASS.
- Native renderer observer JVM regressions: PASS.
- A1 #170 read-only module compile: PASS.
- Android module compile в owner workflow: PASS.
- Owner ARM13 workflow `48992445640`: SUCCESS; draft APK export создан.
- Первая попытка `48991968074` завершилась инфраструктурным guest-boot failure; повторная с owner approval прошла boot и завершилась экспортом.

## Новая приватная APK — использовать её, старую не ставить
- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-3bf6ce393c152a54b017
- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-3bf6ce393c152a54b017/CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk
- SHA-256: `f1392a9c84f3dc8afba78503cd6d8a0af8a56dea85c9d8e5731bb248ed0ff196`
- Размер: 71,970,796 bytes.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; совпадает с установленным сертификатом, signer verified.
- Install mode: `UPDATE_EXISTING`; fresh install запрещён.
- Draft only, не опубликована.

Важно: runtime verdict — `NO_GO_MANUAL_OWNER_TEST`, не runtime PASS и не акустическое подтверждение. Owner-approved manual-test exception разрешила экспорт только после signer/install checks. `owner_phone_touched=false`; реальное устройство не затрагивалось. Эта APK предназначена для ручной проверки исправления статуса, не для продуктового релиза.

## Ручная проверка HONOR 50
Встроенная инструкция: `docs/android/A1-386-HONOR50-OWNER-MANUAL-TEST-RU.txt`.
Проверять только:
1. Известную песню с уже подтверждённой CELIKOM-подменой: правильное наличие версии, Suggest/Upload скрыты.
2. Оставить её играть дольше 30 секунд, закрыть и снова открыть панель: approved должен сохраниться.
3. Для песни без версии после presence `none` должны быть доступны Suggest/Upload.
4. Для `pending` повторные действия должны оставаться недоступны.

Start / Stop / Original не трогать. Ничего повторно не загружать. Не удалять приложение и пользовательские данные. Диагностический TXT не создавать.

## Предыдущая APK — отрицательная, повторно не выдавать
- Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-5df0484d808ed85ca7fa
- SHA-256: `1f555eb04505a1d718efeae5d8c12ac148cb588b37cfd7dfefbc48b01b2dec36`
- Владелец проверил её на HONOR 50; статус версии оставался неправильным.
