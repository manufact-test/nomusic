# CELIKOM Android A1 — NEXT CHAT
Дата: 12.12.2026

## Сначала прочитать
1. Этот файл.
2. `docs/android/A1-386-EXACT-STOP-FRESH-RESELECT-IN-PROGRESS-20261212.md`.

## Рабочая точка
- GitHub: `manufact-test/nomusic`
- Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android code HEAD: `01c60f704372498c61dcaeb79e15bde657d32144`
- Documentation: текущий HEAD этой ветки; handoff обновлён отдельным docs-коммитом.
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — не менять.
- MAINLINE-1 — не менять.

## Текущий результат A1-387
Найдена и исправлена конкретная проблема статуса:
- Существующий FileInfo grant и успешный DTO patch уже подтверждали CELIKOM-версию текущего трека.
- Поздний ответ presence `none` мог перезаписать `approved`, когда временный аудиокеш grant (TTL 30 секунд) уже не проходил проверку.
- В `NativeCurrentSong` добавлено положительное подтверждение signed grant, привязанное к точному snapshot: Track ID + metadata revision + owner epoch.
- Presence `none` и сетевой сбой больше не стирают это подтверждение в том же epoch/revision.
- Серверный `pending` остаётся авторитетным и блокирует повторную отправку.
- Смена owner epoch или metadata revision инвалидирует proof.
- Существующий `NativeOwnerControlPlane` записывает proof только после проверки действующего signed grant. WebPanel и Suggest/Upload guards используют это состояние.

Не создан новый детектор, новый Player, новый статусный объект или новый UI. Backend не менялся. FileInfo/Cipher audio implementation не переписывался.

## Проверки кода
- `NativeCurrentSongTest`: 88 cases PASS.
- Account/UI security contract: PASS.
- Native renderer observer JVM regressions: PASS.
- A1 #170 read-only module compile: PASS.
- X64 full module compile: в работе.
- ARM13 run `48991968074`: инфраструктурный FAIL — тестовая Android guest-среда завершилась до boot после трёх попыток; до установки vendor APK не дошло.
- ARM13 run `48992445640`: повторная попытка с явным разрешением на приватный owner test export; в работе.

## Следующее действие
1. Проверить завершение workflow run `48992445640`.
2. Если ARM13 guest снова не загрузится — rerun только упавшую ARM13 job, не запускать новую полную диагностику.
3. При успешном gate проверить draft release и APK: SHA-256, подпись, package identity и режим UPDATE_EXISTING.
4. Передать владельцу только новую приватную APK. Не публиковать и не закрывать задачу до ручной проверки на HONOR 50.

## Ручная проверка HONOR 50
Инструкция: `docs/android/A1-386-HONOR50-OWNER-MANUAL-TEST-RU.txt`.
Проверяем только:
- известную песню с уже подтверждённой CELIKOM-подменой;
- правильное наличие версии и скрытые Suggest/Upload;
- сохранение статуса после 30 секунд и повторного открытия панели;
- доступность действий для песни без версии;
- отсутствие повторных действий для pending.

Start / Stop / Original не трогать. Ничего не загружать повторно. Не удалять приложение и данные. Диагностический TXT не создавать.

## Предыдущая APK — отрицательная, повторно не выдавать
- Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-5df0484d808ed85ca7fa
- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-5df0484d808ed85ca7fa/CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk
- SHA-256: `1f555eb04505a1d718efeae5d8c12ac148cb588b37cfd7dfefbc48b01b2dec36`
- Владелец проверил её на HONOR 50; статус версии оставался неправильным.
