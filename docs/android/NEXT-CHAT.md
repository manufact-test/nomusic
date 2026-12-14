# CELIKOM Android A1 — NEXT CHAT (14.12.2026)

**Актуальная точка:** A1-404 — source audit current-song UI завершён; подтверждён bug stale label во время refreshing; ownerEpoch gaps требуют исправления. Реализация A1-404 ещё не начата, новая APK не собрана, owner acceptance OPEN.

**Готовое первое сообщение для следующего чата:** [A1-404 first message](A1-404-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md).

**Главное ТЗ, аудит и conditional diagnostic decision:** [A1-404 specification](A1-404-CURRENT-SONG-UI-DIAGNOSTIC-AND-REPAIR-SPEC-20261214.md).

**Ручная проверка HONOR 50:** [A1-404 acceptance checklist](A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt).

**Предыдущая подписанная APK и provenance:** [A1-403](A1-403-SIGNED-APK-AND-PENDING-HONOR50-ACCEPTANCE-20261214.md).

**Полная история тестов, CI и ранних решений:** [A1-402 handoff](A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md).

## Статус и контрольные точки

- Repo: manufact-test/nomusic.
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112.
- Last confirmed Android runtime code: 43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae.
- A1-402 owner APK source commit: 6d7b68a121d858a32e0c8ddf81127d3d643f8c1e.
- Frozen audio: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — NEVER CHANGE.
- A1-402 private Draft APK: https://github.com/manufact-test/nomusic/releases/tag/untagged-e329ff28b31745c6a314; build #49231089667 SUCCESS; SHA-256 0f2e5ac112fef9d529c9d825d3f871853983ae8e4704d262f215284150106a30.
- Package: pro.celikom.yandex.nativeclonelab.
- Persistent owner certificate SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- A1-402 не принята по current-song UI. Не просить владельца повторно тестировать её.
- Android account-access prompt повторился 14.12.2026 и идентичен прежним скриншотам: исторически упоминались запросы к телефону, email и ещё одному доступу; отображался чужой российский номер; на прежнем скриншоте были «Яндекс Музыка» и «Яндекс». Это отдельная открытая P0-задача; точный API/caller не установлен. Скриншоты уже были переданы ранее, повторно у владельца их не просить.

## Что делать дальше

1. Прочитать A1-404 specification и первое сообщение целиком.
2. Получить live branch HEAD, сравнить с A1-402 source commit и последним runtime code; не считать старый SHA текущим HEAD без проверки.
3. Подтверждённый current-song UI bug: при versionStatusRefreshing label показывает старый NONE/PENDING/APPROVED, хотя CTA уже disabled. Исправить effective status и duplicate UI.
4. Закрыть ownerEpoch reset и atomic stale callback gaps тестами и минимальным runtime fix.
5. Отдельно расследовать повторный Android account-access prompt: восстановить исторические детали из A1-404 specification, найти точный API/caller/system component, при необходимости добавить узкую privacy-safe диагностику. Не просить владельца повторно присылать старые скриншоты; не менять AccountManager/Passport вслепую.
6. Сначала проверить, даст ли обновлённая read-only диагностика полезную event correlation для song UI. Если да и безопасно — собрать промежуточную private diagnostic APK и попросить владельца выполнить только нужные переходы. Если нет/не нужно — не задерживать исправление.
7. Пройти Java/Node/Python regression, x64, paired ARM13 25/25, clone-alone 25/25, signer/package gates.
8. Собрать финальную A1-404 UPDATE_EXISTING owner APK только после необходимых gates; проверить SHA-256 и provenance.
9. Получить реальный owner PASS на HONOR 50 по обеим отдельным задачам. CI PASS не закрывает owner acceptance.

**Не трогать:** MAINLINE-1/frozen audio, Passport/AccountManager, Firebase/NAV17, package/signing identity, backend и unrelated UI. Не публиковать product release.

**История:** A1-403 signed APK · A1-402 CI/handoff · A1-401 · A1-400 · A1-398 owner rejection.
