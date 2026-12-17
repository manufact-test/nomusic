# CELIKOM Android — NEXT CHAT (current: A1-407)

**A1-407 DEVELOPMENT IN PROGRESS (not accepted):** separate branch `experiment/android-a1-407-owner-remediation-20261217`. See [A1-407 implementation/status](A1-407-IMPLEMENTATION-STATUS-20261217.md) for singleton Dialog, stable UI, notification parity and safe Start/Stop intent status edits. Branch CI includes actual JS tests, source compilation and exact renderer tests. **A1-406 owner FAIL remains binding; audio Start/Stop P0 remains OPEN.** A1-407 source/binary tests do **not** substitute for acoustic proof on HONOR 50. Private signed `24025567` candidate may be produced **only after all latest gates pass** with `[build-only-a1-407]` and must remain owner unverified. No publication/uninstall/data clear.


**Статус на 17.12.2026: owner HONOR 50 ОТКЛОНИЛ Android APK `24025566` (A1-406).** CI #50051562417 PASS и подпись подтверждены, **но пользовательское качество FAIL**: реальный Start/Stop, уведомление без CTA, два наложенных окна, мигающие действия/диагностика. Не повторять ошибочный вывод «CI PASS = всё исправлено». **Историческое состояние документационной ветки A1-406: только документальный разбор; в отдельной ветке A1-407 уже начата реализация — см. выше.**

## ДВА ОБЯЗАТЕЛЬНЫХ ФАЙЛА ДЛЯ НОВОГО ЧАТА

1. **[Готовое первое сообщение A1-407](A1-407-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md)** — можно полностью скопировать в новый чат.
2. **[Полное доказательное ТЗ A1-407](A1-407-24025566-HONOR50-OWNER-REJECTION-REMEDIATION-SPEC-20261217.md)** — приоритеты, диагностика 24025566 с номерами строк, точные Java/JS узлы, тесты, safety boundaries и acceptance.

**Репозиторий:** `manufact-test/nomusic`. Документы добавлены в `experiment/android-a1-406-start-stop-owner-20261217` поверх уже собранного commit `be10fb04cb34b9a1d2ddef3569c7960f886e1a81`. Перед изменениями приложения нужно сверить live HEAD, сделать отдельную ветку A1-407 от актуального docs HEAD и защитить A1-405.

**Owner diagnostic:** `CELIKOM-A1-Diagnostics-1797511392345.txt` (3162 строк / 436869 байт). Выжимка всех решающих фактов **уже записана в spec**, включая обрезанный tail `982` событий, `STOP=GRANTS_REVOKED`, `START=GRANT_READY,RESELECT_DISPATCHED`, `FRESH_SOURCE_NOT_VERIFIED`, `68` повторных WebView UI dispatch и `WINDOW_STATUS_PAYLOAD CTA_S0_U0`. Поскольку в capture состояние окна APPROVED, он сам по себе **не доказывает**, почему исчезли CTA у конкретной отсутствующей песни; нужен side-by-side state of confirmed `none`.

**Приоритеты:** сначала singleton панели (C + notification используют одно окно), затем idempotent render без прыжков, затем унификация подтверждённого `none` CTA для Android notification (один ряд), затем реальное Start/Stop, exact publisher source evidence и честные состояния. **Stop revoke != уже слышимый оригинал.** Нельзя ломать звук ради иллюзии переключения. Новая private signed APK только после актуальных branch CI и защиты 24025565, `versionCode >24025566`. Не публиковать, не удалять приложение/данные.

## Protected versions

- **Более ранняя owner-accepted APK:** `24025565` / Android baseline commit `5ea054478b7e5c360002f9853a290a8d5a584afd`; signed build [#50040694419](https://github.com/manufact-test/nomusic/actions/runs/50040694419).
- **Последняя owner-rejected:** `24025566` / `be10fb04cb34b9a1d2ddef3569c7960f886e1a81`, signed [#50051562417](https://github.com/manufact-test/nomusic/actions/runs/50051562417).
- **Frozen audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Подпись, Android Account/Passport, FileInfo/Cipher и сервер вне scope.

## Архив завершённых или отвергнутых заданий — НЕ действующее ТЗ

- [A1-406 исходный Start/Stop spec](A1-406-MOBILE-START-STOP-IMPLEMENTATION-SPEC-20261217.md) — **реализовано в 24025566, но owner REJECTED**.
- [A1-406 прежнее первое сообщение](A1-406-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md) — архивная передача до разработки 24025566.
- [A1-406 owner-test checklist](A1-406-HONOR50-OWNER-TEST-20261217.txt) — выполнена владельцем с ошибками.
- [A1-405 первое сообщение](A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md).
- [A1-405 история/регрессии](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md).
- [A1-362 / notification UX](A1-362-ANDROID-NOW-PLAYING-NOTIFICATION-AND-ONE-TAP-SONG-ACTIONS-20261210.md), [A1-370 owner rejection](A1-370-OWNER-REJECTED-A1-369-AUDIO-IDENTITY-PAUSE-NOTIFICATION-20261211.md).
