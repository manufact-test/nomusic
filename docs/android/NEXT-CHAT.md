# CELIKOM Android A1 — NEXT CHAT (14.12.2026)

**Актуальная точка:** A1-404 runtime fix и все технические проверки PASS. Финальная подписанная owner-test APK готова. Осталась только реальная проверка на HONOR 50; owner acceptance пока OPEN.

**[Скачать CELIKOM A1-404 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk)**  
SHA-256: `b6766b76f079fa68dbc2b817477d99d6a509b4d2750c85ed78cdcb317aae7f11`  
[Private unpublished Draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-11c07f457e0985ef0d92)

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
- APK source commit: 18b398f991f1c45063c3a344f60556b51e70ed81.
- A1-402 APK source commit: 6d7b68a121d858a32e0c8ddf81127d3d643f8c1e.
- Frozen audio: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — NEVER CHANGE.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner certificate SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.

## Что осталось

1. Скачать APK по ссылке выше.
2. Установить UPDATE_EXISTING поверх текущей CELIKOM, не удаляя приложение и не очищая данные.
3. Пройти acceptance checklist `A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt`.
4. Передать PASS/FAIL по каждому пункту. При FAIL — точный порядок переходов и скриншот/видео.
5. Не объявлять A1-404 принятой до фактического PASS на HONOR 50.

## Диагностика

Промежуточная Diagnostic APK не нужна и не собиралась: подтверждённый source bug и ownerEpoch gaps исправлены и покрыты тестами. Уже приложенный TXT использован; не просить владельца присылать его повторно.

## Owner build history

- Attempt 1: Node PASS, stopped before packaging on stale A1-396 expected version 402. No APK/Draft.
- Attempt 2: SUCCESS, all Java/Node/Python guards PASS, one signed A1-404 APK built, Draft uploaded, downloaded-back SHA-256 verified.
- Run: https://github.com/manufact-test/nomusic/actions/runs/49252609069.

## Отдельная P0 в проектной истории

В документации сохранена отдельная открытая P0 по Android account-access prompt. Она не входит в текущую задачу A1-404 current-song UI. Не расследовать и не менять Passport/AccountManager, account ownership, Firebase/NAV17, system grants или permissions в рамках этого handoff. Текущая owner acceptance относится только к current-song UI.

## Запреты

Не менять MAINLINE-1/frozen audio, Cipher/decoder/AudioTrack, Start/Stop/Restore, backend, package/signing identity и unrelated UI. Не публиковать product release. CI PASS не равен owner phone PASS.
