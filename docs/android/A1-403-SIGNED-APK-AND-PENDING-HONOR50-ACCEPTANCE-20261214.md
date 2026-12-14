# A1-403 — подписанная APK A1-402, проверенная выдача и открытая HONOR 50 приёмка

Дата: 14.12.2026.
Статус: **PRIVATE OWNER APK BUILT AND VERIFIED / OWNER NOT TESTED**. Не считать две пользовательские задачи окончательно принятыми.
Это продолжение [A1-402](A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md), а не новая архитектура.

## 1. Рабочие контрольные точки

- Repository: `manufact-test/nomusic`.
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Точный исходный коммит выданной APK: `6d7b68a121d858a32e0c8ddf81127d3d643f8c1e`.
- Последний functional production runtime code: `43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae`.
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — НЕ менять.
- Между 5b67779 и 6d7b68a были только документация, CI tests, owner APK export helper и workflow. Ни один production Android Java-класс не менялся.
- Коммит `7870dd6ca419e44fdb7d8c59c2a8d2bf43309889` — A1-402 APK packaging; на нём CI JVM обнаружил старые проверки точной строки A1-397.
- Коммит `6d7b68a121d858a32e0c8ddf81127d3d643f8c1e` — исправлены эти legacy workflow assertions; повторный JVM CI = SUCCESS. Первый owner-build на 7870dd6 завершился FAIL на этих тестах ДО экспорта APK.

## 2. Technical evidence — точные run / ограничения

### Полностью подтверждённые gates на последнем неизменённом Android runtime source

На `5b67779d0ec179093635f97a30236ebaf60de66a`:
- Paired original-first native ARM13: [#49174332336](https://github.com/manufact-test/nomusic/actions/runs/49174332336), SUCCESS. Native job `151272531608`: 25/25 resumed, original publisher stable, FCK response boundary PASS, `PERSISTENT_OWNER_SIGNER`, `UPDATE_EXISTING`, signer verified, `native_clone_main_75s=true`. `stage_a=NO_GO` означает **НЕ тестировалось аудио**, а не падение startup.
- Clone-alone differential: [#49174332196](https://github.com/manufact-test/nomusic/actions/runs/49174332196), SUCCESS, 25/25, signer disposable; НЕ замена paired/product acceptance.
- Full x64 private module compile: [#49174332245](https://github.com/manufact-test/nomusic/actions/runs/49174332245), SUCCESS.
- JVM/static/WebPanel JS regression: #49174332336 JVM job `151272226605` SUCCESS; 190 Java NativeCurrentSongTest cases и 7 A1-397 tests.
- Read-only compile: [#49174332256](https://github.com/manufact-test/nomusic/actions/runs/49174332256), SUCCESS.
На `6d7b68a121d858a32e0c8ddf81127d3d643f8c1e`: [#49231089754](https://github.com/manufact-test/nomusic/actions/runs/49231089754) JVM job `151454965049` SUCCESS; paired ARM13 запущен отдельно на том же workflow. Его статус нужно читать live; на момент создания этого документа он ещё выполнялся.

**Граница доказательства:** native CI проверяет startup/coexistence/FCK registration, но не реальный current-song FileInfo binding, Android AccountManager prompts или интерфейс HONOR 50. Даже зелёный paired native не закрывает owner acceptance.

## 3. ОДНА актуальная APK A1-402

- Workflow: `.github/workflows/android-a1-388-owner-build-only.yml` (внутреннее историческое имя не менять).
- Build run: [#49231089667](https://github.com/manufact-test/nomusic/actions/runs/49231089667) — SUCCESS.
- Build job: `151454964477`, все production build / regression / signing / delivery steps SUCCESS.
- Private unpublished GitHub Draft Release: [CELIKOM A1-402 owner-test](https://github.com/manufact-test/nomusic/releases/tag/untagged-e329ff28b31745c6a314).
- Release tag: `celikom-a1-402-owner-test-49231089667-1` (GitHub draft URL использует `untagged-e329ff28b31745c6a314`).
- APK filename: `CELIKOM-A1-402-CURRENT-SONG-HONOR50-20261214.apk`.
- [Ссылка на APK в Draft](https://github.com/manufact-test/nomusic/releases/download/untagged-e329ff28b31745c6a314/CELIKOM-A1-402-CURRENT-SONG-HONOR50-20261214.apk).
- Size: `71978988` bytes.
- APK SHA-256: `0f2e5ac112fef9d529c9d825d3f871853983ae8e4704d262f215284150106a30`.
- GitHub release asset digest совпадает с этим SHA-256. В job выполнено `CELIKOM_A1_402_RELEASE_ASSET_SHA256_VERIFIED` ПОСЛЕ повторной загрузки assets; локальные и скачанные файлы совпали.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Owner certificate SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Signer: `PERSISTENT_OWNER_SIGNER`, verified, install mode `UPDATE_EXISTING` (не fresh install).
- Product release: FALSE; GitHub release `draft=true`, не публиковать.
- В черновике помимо одной APK лежат `README-A1-402-RU.txt`, `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`. Также есть зашифрованный CI artifact (не вторая owner APK).

## 4. Что по двум задачам

1. **Android startup/coexistence:** исправление auto `POST_NOTIFICATIONS` при `onActivityResumed` сохранено (`8bf7dea`), independent native 25/25 PASS. Но HONOR 50 launch/account screen ещё не проверен.
2. **Current song → CELIKOM UI:** runtime изменения `f37774e`, `8995ea8`, `c7a2fbf`, `517147c9`, `43b6bd2` сохранены. FileInfo Publisher Track ID, immutable ownerEpoch/revision/stateSequence и CTA fail-closed тестируются реальным WebPanel JS. На реальном HONOR 50 пока **OWNER NOT TESTED**.
3. **AccountManager prompts:** исторический A1-398 FAIL; точный trigger не доказан, A1-402 не объявлять решением проблемы. Нежелательный prompt на телефоне = FAIL.
4. **Prefetch:** у production FileInfo hook нет доказанного precise next-song prefetch provenance; неоднозначные запросы остаются unbound. Нельзя выдавать их за подтверждённый track или угадывать по времени.

## 5. Следующий шаг: ручная проверка владельцем

Пройти [A1-402 HONOR 50 acceptance checklist](A1-402-HONOR50-ACCEPTANCE-PLAN-RU-20261214.txt). Оригинальную Яндекс Музыку оставить установленной, APK обновить ПОВЕРХ CELIKOM, не uninstall, не clear data, не logout. Не нажимать Start/Stop/Restore во время этого UI-only test и не выдавать неизвестные account grants.

Короткий обязательный путь: запуск/restart без account prompt; наша песня A → наша B → A; Wave ↔ наши песни; минимум 12 переключений; reopen WebPanel 2–3 раза; полный рестарт CELIKOM; правильные title/artist/versionStatus и оба CTA; отсутствие ложного approved/pending, старой identity, permission prompts. Для unknown/checking/error обе CTA disabled.

Если FAIL: точные переходы, время/скриншот и штатная приватная диагностика. Сырые пользовательские TXT в публичный GitHub не загружать. Только доказанный минимальный bugfix существующего producer/consumer + регрессия, никаких обходов Android security.

**До ручного PASS обе задачи OPEN. Не менять MAINLINE-1/frozen audio, AccountManager/Passport, Firebase/NAV17, подпись, пакет, backend, промокод, диагностическую кнопку или мультимедиа.**

## 6. Docs для продолжения

Главное полное ТЗ: A1-402 handoff выше. Исторический owner FAIL / security witness: `A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md`.
Исходная спецификация: `A1-400-IMPLEMENTATION-SPEC-ANDROID-REGRESSION-AND-SONG-UI-20261213.md`.
Предыдущая передача: `A1-401-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261213.md`.
Актуальное первое сообщение: [A1-403 first message](A1-403-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md).
