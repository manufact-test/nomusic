# A1-395 — устранить конфликт Android package/provider, сохранив поведение A1-394

> **Результат установки владельцем, 13.12.2026 — A1-395 REJECTED:** после установки появились системные окна Android о доступе к аккаунтам/данным; также проверка текущей песни и доступность кнопок нестабильны. A1-395 не использовать и не просить владельца устанавливать повторно. Владелец отдельно подтвердил, что «Сохранить диагностику» уже не прыгает; продолжает прыгать промокод/строка доступа при каждом открытии. Причина системных окон пока не доказана: A1-395 включила только namespaced Sync Provider authority, account-type trial оставался выключен. См. актуальное ТЗ `A1-396-UPPER-LEVEL-SONG-IDENTITY-PROMO-AND-PASSPORT-HANDOFF-20261213.md`.

Дата: 13.12.2026

## Рабочая точка
- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Исправление продолжает A1-394; подробное функциональное ТЗ по песням, FileInfo, статусам и UI остаётся в `docs/android/A1-394-FILEINFO-STATUS-RESTORE-HANDOFF-20261213.md`.
- Android функциональные изменения A1-394 не переписывать.

## Что произошло
A1-394 APK не установилась на HONOR 50. Android показал:
«Приложение не установлено, так как оно конфликтует с другим пакетом».

## Найденная причина в коде сборки
В `owner_2025_lspatch2_namespaced_clone_arm13.py`, функция `patch_manifest()`:
- Provider `*.core.sync.SyncProvider` пропускается, если его `android:authorities` задан ссылкой на ресурс.
- Комментарий к коду прямо требует отдельно обновить соответствующую строку в outer resources.arsc.
- В workflow A1-394 было `CELIKOM_A1_PASSPORT_SYNC_TRIAL: '0'`, поэтому `_repair_only_owned_passport_sync()` не запускался.
- В результате ресурс мог сохранить исходный authority издательской Яндекс Музыки: `com.yandex.passport.sync.ru.yandex.music`. Это конфликтует с оригинальным приложением при side-by-side install и соответствует сообщению Android.

Это точная статическая причина в текущем packaging path; на устройстве ещё не снят INSTALL_FAILED код. Не заявлять, что установку уже проверили.

## Единственное исправление A1-395
- Включить `CELIKOM_A1_PASSPORT_SYNC_TRIAL: '1'`.
- Оставить `CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL: '0'`.
- Функция `_repair_only_owned_passport_sync()` должна изменить ровно одну строку:
  `com.yandex.passport.sync.ru.yandex.music`
  на
  `com.yandex.passport.sync.pro.celikom.yandex.nativeclonelab`.
- Она меняет только authority собственного Sync Provider в ресурсах клона. Не меняет account type, аккаунт, логин, токены, код Passport, сервер или оригинальный APK.
- Не менять package name `pro.celikom.yandex.nativeclonelab`, постоянный owner signer, source version code `24025542`, аудио и управление.
- Добавлен запуск `test_a1_passport_sync_exact.py` в owner build CI.
- Выходное имя: `CELIKOM-A1-395-PACKAGE-AUTHORITY-FIX-HONOR50-20261213.apk`.

## Обязательные проверки
1. Регрессионные Java/Python tests A1-394 проходят.
2. Exact Passport sync resource test проходит.
3. Build-only package собран из текущего Android module.
4. Package identity, source version code и owner signer совпадают с закреплёнными значениями.
5. Установка только `UPDATE_EXISTING`; не публиковать product release.
6. Проверить Draft Release и скачать asset обратно; сравнить SHA-256.
7. Передать владельцу только проверенную прямую APK-ссылку и новый SHA-256.

## Проверка владельцем
- Оставить оригинальную Яндекс Музыку и прежнюю CELIKOM установленными.
- Установить A1-395 поверх CELIKOM без удаления, очистки данных и выхода из аккаунта.
- Если конфликт повторится — остановиться; запросить точный INSTALL_FAILED из диагностики/ADB, не предлагать удалять оригинальное приложение.
- После установки повторить сценарии из A1-394 manual test.

## Жёсткие ограничения
Не трогать звук, Start, Stop, «Вернуть оригинал», аккаунт, тип аккаунта, авторизацию, токены, сервер, grant policy и бизнес-логику. Не делать новых источников Track ID и не переписывать FileInfo/MediaSession correlation. Не считать APK проверенной на телефоне до фактической установки владельцем.
