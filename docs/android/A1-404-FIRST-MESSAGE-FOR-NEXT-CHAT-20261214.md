Продолжаем разработку CELIKOM Android A1-404. Это прямое продолжение текущей работы; не начинай с нуля, не меняй архитектуру MAINLINE-1 и не ограничивайся новой диагностикой.

## Сначала прочитай

1. docs/android/A1-404-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md
2. docs/android/A1-404-CURRENT-SONG-UI-DIAGNOSTIC-AND-REPAIR-SPEC-20261214.md
3. docs/android/A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt
4. docs/android/A1-403-SIGNED-APK-AND-PENDING-HONOR50-ACCEPTANCE-20261214.md
5. docs/android/A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md
6. docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md
7. docs/android/NEXT-CHAT.md

## Контрольные точки

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Runtime fix commit: 3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be
- APK source commit: 18b398f991f1c45063c3a344f60556b51e70ed81
- A1-402 APK source commit: 6d7b68a121d858a32e0c8ddf81127d3d643f8c1e
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN
- Package: pro.celikom.yandex.nativeclonelab
- Owner certificate SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf

## Диагностика

Использован уже приложенный CELIKOM-A1-Diagnostics-1797234297133.txt.
SHA-256: d856a42820d207e0b505268f507d5b8dc4ac7c5a93db1233b2ac726311bbdc5c.
Не просить владельца повторно отправлять его, если вложение доступно.

Промежуточная Diagnostic APK не нужна и не собиралась: source bug и ownerEpoch gaps подтверждены кодом, исправлены и покрыты тестами. Новый TXT заранее не запрашивать.

## Уже исправлено

- Refreshing label показывает checking вместо сохранённого NONE/PENDING/APPROVED.
- WebPanel получает versionStatusRefreshing; effective status синхронизирует label, duplicate panels и обе CTA.
- JS CTA дополнительно fail-closed при effective status != NONE.
- OwnerEpoch change очищает stale Publisher Track ID, signed-grant proof, presence status/failure и refreshing.
- Begin/status/failure/signed-grant callbacks атомарно проверяют snapshot + expected ownerEpoch.
- Сохранены единый NativeCurrentSong source и существующая MediaSession → revision → Publisher Track ID correlation.
- Runtime изменения ограничены NativeCurrentSong.java и NativeCelikomWebPanel.java.

## Уже пройдено

- Java NativeCurrentSongTest: 206 PASS.
- A1-392: 7/7; A1-393: 8/8; A1-397: 7/7.
- Paired ARM13: 25/25.
- Clone-alone ARM13: 25/25, stable=true; diagnostic-only control, publisher app намеренно отсутствует.
- Full x64 private module compile: PASS.
- A1 #170 read-only module compile: PASS.
- Isolated account/diagnostic UI static contract: PASS.

Подробные CI links и ограничения результатов находятся в handoff.

## Что сделать сейчас

1. Скачать финальную APK: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk
2. Сверить SHA-256: `b6766b76f079fa68dbc2b817477d99d6a509b4d2750c85ed78cdcb317aae7f11`.
3. Установить UPDATE_EXISTING поверх текущей CELIKOM. Не удалять приложение, не очищать данные, не выходить из аккаунта.
4. Пройти checklist `A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt`: refreshing, label, обе CTA, duplicate panels, A→B→A, Wave, 12+ switches, reopen, background resume и full restart.
5. Если всё PASS — прислать отчёт. Если FAIL — точную последовательность и скриншот/видео; не выполнять Start/Stop/Restore, upload или suggest.
6. Не объявлять работу принятой до реального owner PASS на HONOR 50.

## Отдельная P0 — вне scope текущего A1-404

В проектной истории сохранена отдельная открытая P0 по Android account-access prompt. Исторические свидетельства и прежние counters находятся в A1-404 specification и A1-398. Текущий запрос владельца прямо исключает эту задачу. Не расследовать и не менять Passport/AccountManager, account ownership, Firebase/NAV17, system grants или permissions в рамках A1-404. Не просить старые скриншоты повторно.

## Запреты

Не трогать MAINLINE-1/frozen audio, Cipher/decoder/AudioTrack, Start/Stop/Restore, Passport/AccountManager, Firebase/NAV17, permissions/system grants, package/signing identity, backend/payment и unrelated UI. Не публиковать product release.


## Финальный артефакт

- APK: CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk
- Download: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk
- SHA-256: `b6766b76f079fa68dbc2b817477d99d6a509b4d2750c85ed78cdcb317aae7f11`
- Package: `pro.celikom.yandex.nativeclonelab`
- Owner certificate SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- Install mode: UPDATE_EXISTING
- Source commit: `18b398f991f1c45063c3a344f60556b51e70ed81`
- Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-11c07f457e0985ef0d92
- Owner build run: https://github.com/manufact-test/nomusic/actions/runs/49252609069

APK signed/provenance/ABI/downloaded-back hash verification passed. It is an owner-test package only; no HONOR 50 runtime acceptance has occurred yet.
