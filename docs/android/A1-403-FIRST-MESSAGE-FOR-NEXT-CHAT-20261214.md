# CELIKOM Android A1 — первое сообщение следующему чату A1-403

Продолжаем существующую ветку CELIKOM Android A1. Не начинай с нуля, не меняй MAINLINE-1 и frozen audio `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.

Repo: `manufact-test/nomusic`.
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Последний Android runtime: `43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae`.
Точный source commit уже собранной owner-test APK A1-402: `6d7b68a121d858a32e0c8ddf81127d3d643f8c1e`. Актуальный live branch HEAD получи самостоятельно (документация может быть новее).

**Сначала прочитай:**
1. `docs/android/A1-403-SIGNED-APK-AND-PENDING-HONOR50-ACCEPTANCE-20261214.md`;
2. `docs/android/A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md`;
3. `docs/android/A1-402-HONOR50-ACCEPTANCE-PLAN-RU-20261214.txt`;
4. `docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md`.

**Что уже готово:** A1-402 APK построена с persistent owner signer, UPDATE_EXISTING, точная package identity и SHA после скачивания проверены. [Build workflow #49231089667](https://github.com/manufact-test/nomusic/actions/runs/49231089667) SUCCESS. [Private draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-e329ff28b31745c6a314). Единственная текущая APK: `CELIKOM-A1-402-CURRENT-SONG-HONOR50-20261214.apk`; SHA-256 `0f2e5ac112fef9d529c9d825d3f871853983ae8e4704d262f215284150106a30`. Paired ARM13 25/25, clone-alone 25/25, x64 full compile, JVM/JS tests были SUCCESS на том же неизменённом Android runtime (отдельные run IDs в A1-403). После финального source/packaging коммита #49231089754 JVM SUCCESS; сверить live статус отдельного paired native job.

**Что ещё не принято:** Android startup/account prompts и передача current song/presence/двух CTA на реальном HONOR 50. Исторический A1-398 owner FAIL, новый APK ещё не проверен владельцем. AccountManager system grant trigger НЕ доказан. Audio Stage A frozen и не является проверкой текущей UI задачи.

**Сначала дождись фактов от владельца по приложенному HONOR 50 checklist, не требуя uninstall/clear data/logout/account grants.** После phone PASS пометь обе задачи owner-accepted. После phone FAIL разбирать конкретный воспроизводимый шаг/приватные diagnostics, исправить минимально и повторить технические проверки. Не собирать вторую APK без необходимости и не выпускать product release. Все изменения логировать документально с точными SHA/run/job.

Нельзя угадывать Publisher Track ID, вводить новый observer/polling или менять audio/Passport/Firebase/NAV17/подпись/backend без конкретного доказательства неисправности.
