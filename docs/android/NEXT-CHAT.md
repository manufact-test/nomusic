# CELIKOM Android A1 — NEXT CHAT (14.12.2026)

**Актуальная точка:** A1-404 runtime fix реализован. Java/A1-392/A1-393/A1-397, paired ARM13 25/25, clone-alone 25/25, full x64 compile и Node embedded WebPanel — PASS. Осталась одна финальная подписанная owner APK. Первый build attempt остановился на устаревшем A1-396 static contract, исправленном на A1-404. HONOR 50 owner acceptance пока OPEN.

**Полная передача и CI результаты:** [A1-404 current-state handoff](A1-404-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md).

**Готовое первое сообщение для следующего чата:** [A1-404 first message](A1-404-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md).

**Главное ТЗ, аудит и diagnostic decision:** [A1-404 specification](A1-404-CURRENT-SONG-UI-DIAGNOSTIC-AND-REPAIR-SPEC-20261214.md).

**Ручная проверка HONOR 50:** [A1-404 acceptance checklist](A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt).

**Предыдущая подписанная APK и provenance:** [A1-403](A1-403-SIGNED-APK-AND-PENDING-HONOR50-ACCEPTANCE-20261214.md).

**История предыдущих тестов и решений:** [A1-402 handoff](A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md).

## Контрольные точки

- Repository: manufact-test/nomusic.
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112.
- A1-404 runtime code commit: 3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be.
- Current source HEAD before this handoff/build-trigger update: 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363.
- A1-402 APK source commit: 6d7b68a121d858a32e0c8ddf81127d3d643f8c1e.
- Frozen audio: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — NEVER CHANGE.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner certificate SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.

## Что осталось

1. Убедиться, что повторный owner build-only workflow запустился по маркеру [build-only-a1-404].
2. Дождаться PASS оставшихся Python guards; Java и Node уже прошли в первом attempt.
3. Получить одну A1-404 signed UPDATE_EXISTING APK.
4. Проверить package, signer, ABI, provenance, downloaded-back SHA-256 и private unpublished Draft.
5. Передать владельцу APK и checklist.
6. Дождаться фактического PASS на HONOR 50; не объявлять задачу принятой до этого.

## Диагностика

Промежуточная Diagnostic APK не нужна и не собиралась: подтверждённый source bug и ownerEpoch gaps исправлены и покрыты тестами. Уже приложенный TXT использован; не просить владельца присылать его повторно.

## Owner build attempt 1

Node embedded WebPanel test прошёл. Workflow остановился до packaging на старом A1-396 static expectation `402`; исправлено на `404`. APK/Draft не созданы. Run: https://github.com/manufact-test/nomusic/actions/runs/49251828852.

## Отдельная P0 в проектной истории

В документации сохранена отдельная открытая P0 по Android account-access prompt. Она не входит в текущую задачу A1-404 current-song UI. Не расследовать и не менять Passport/AccountManager, account ownership, Firebase/NAV17, system grants или permissions в рамках этого handoff. Текущая owner acceptance относится только к current-song UI.

## Запреты

Не менять MAINLINE-1/frozen audio, Cipher/decoder/AudioTrack, Start/Stop/Restore, backend, package/signing identity и unrelated UI. Не публиковать product release. CI PASS не равен owner phone PASS.
