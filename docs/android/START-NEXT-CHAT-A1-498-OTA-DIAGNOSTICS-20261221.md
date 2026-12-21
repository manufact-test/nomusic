Привет. Продолжаем CELIKOM — **A1-498: починить реальный Android Update Center и довести OTA на HONOR 50**. Предыдущий чат сохранил состояние, изучил старый updater из прежней Android-сборки и подготовил безопасную диагностику. Не начинай с пересказа — подключись к GitHub и продолжай работу.

## Сначала прочитай документы

1. `docs/android/CELIKOM-A1-498-OTA-DIAGNOSTICS-OLD-UPDATE-CENTER-COMPARISON-AND-HANDOFF-20261221.md` — главный handoff, в нём точные факты, ветка, тесты, сравнение старого и нового updater и план.
2. `docs/android/CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md`
3. `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md`
4. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`

## Репозиторий и рабочая точка

- Repo: `manufact-test/nomusic`
- Текущая рабочая ветка: `fix/android-a1-498-ota-check-diagnostics-20261221`
- База ветки: head draft PR #158 `82757369121a7e31a4005580636275e23dce5ffa`
- Последний source/test commit A1-498: `51f34e943f3274c3e336aa46b6ad300a1c87daa3`; последующие коммиты ветки — только docs/передача.
- Source/test CI: [50748722338](https://github.com/manufact-test/nomusic/actions/runs/50748722338) SUCCESS.
- Финальный scope/docs CI: [50749173125](https://github.com/manufact-test/nomusic/actions/runs/50749173125) SUCCESS.
- Усиленный diagnostic CI: [50750721643](https://github.com/manufact-test/nomusic/actions/runs/50750721643) SUCCESS: signer subcodes, HTTP/JSON classification, safe WebView bridge lifecycle trace, watchdog regression и Android Java compile PASS.
- PR #158 остаётся Draft/unmerged. Не merge без согласия владельца.

## Что происходит

На HONOR 50 установлена 24025625. Публичный stable manifest уже содержит 24025626. Пользователь открыл manifest на том же телефоне в Chrome и прислал скриншот: JSON загрузился по HTTPS, `enabled=true`, `channel=stable`, `versionCode=24025626`, package `pro.celikom.yandex.nativeclonelab`, правильные signer/SHA/size. Значит, Chrome с телефона до manifest добирается.

Но внутри CELIKOM ручная проверка по-прежнему выдаёт «Не удалось проверить обновления. Попробуйте позже», кнопка выглядит бездействующей. OTA 24025625 → 24025626 НЕ прошёл. В браузере APK не устанавливать.

Важная находка: source updater в 24025625 и 24025626 один и тот же blob `b1e9f9e4ddb6feaf3cb693daec834ee832faf2e2`. В `NativeOwnerUpdateCenter.check()` локальный `ensureSigner(app)` выполняется до HTTP `readOffer(app)`; все ошибки маскируются одним текстом. Возможно, ошибка возникает до запроса, но это пока не доказано.

## Что уже подготовлено

В A1-498 изменены только:
- `NativeOwnerUpdateCenter.java`: U01 разделён на конкретные причины package/signingInfo/signer-count/digest/certificate; U11 TLS, U12 DNS, U13 timeout, U14 JSON/manifest, U15 HTTP status/I/O. Logcat `CELIKOM_OTA` фиксирует безопасные этапы без секретов.
- `NativeCelikomWebPanel.java`: мгновенная реакция кнопки, watchdog 28 секунд, U16 missing callback, U17 bridge error; добавлены breadcrumbs bridge receive/dispatch/native callback/evaluateJavascript.
- `test_a1_498_ota_diagnostics.py`: проверки новых subcodes, bridge trace safety и отсутствия payload leakage.
- `.github/workflows/android-a1-498-ota-diagnostic-check.yml`

В первой реализации watchdog случайно отменялся промежуточным native state `checking`; исправлено, тест подтверждает, что таймер остаётся активным. Усиленный CI 50750721643 SUCCESS.

**Это только source/diagnostic change. Новая APK не собрана, не подписана и не установлена.**

## Старый updater — обязательно изучи как образец

Ветка `backup/android-update-center-0356-signed-20261030`, файл:
`android/native-companion/addon/src/pro/celikom/nativeprobe/identitydiag/UpdateCenter.java` (blob `64c5642255a26e1724787d5aec9c96c75e9f882c`).

Там кнопка была прямым native Android listener `check(true)`, а не WebView bridge. Проверка шла в ExecutorService, результат — через main Handler. Ручная проверка обходила шестичасовой cooldown; фоновая — JobScheduler. Network connect проверял HTTPS host, redirect=false, timeouts, Accept-Encoding; manifest и APK проверялись по package/version/signer/SHA/size, установка через PackageInstaller.Session. Сопутствующие `UpdateCheckJob.java` и `UpdateInstallReceiver.java` тоже изучи.

Сравни две реализации и найди, где ломается нынешний путь. Старые host `lemonchiffon-narwhal-791953.hostingersite.com`, package `pro.celikom.nativeprobe` и signer `67fe...` НЕ переносить: сейчас `celikom.com`, package `pro.celikom.yandex.nativeclonelab`, signer `048d76e1...`.

## Твоя работа — продолжать самостоятельно

1. Проверь актуальный HEAD, CI, три A1-497 документа и новый handoff.
2. Разбери полный WebView bridge: injection UPDATE_JS, window.Celikom, dispatch update-check, send(update-state), dialog/pageReady lifecycle. Проверь, не теряется ли native callback.
3. Проверь локальный signer check на фактическом установленном package. Не ослабляй подпись и не убирай защиту ради «чтобы заработало».
4. Разведи локальную signer-проблему, TLS/HTTP, JSON parser и UI bridge. Если нужно — расширь безопасные диагностические тесты.
5. Для фактического выяснения причины нужна подписанная owner-private diagnostic recovery APK: текущая 24025625 не содержит A1-498 кодов. Существующий A1-497 owner-private workflow жёстко привязан к другой ветке и versionCode 24025626 — его нельзя запускать как есть или использовать для пересборки опубликованной версии. Владелец подтвердил последовательность: **24025627 — приватная diagnostic recovery; 24025628 — следующий stable OTA target**. Отдельный A1-498 workflow создан: `.github/workflows/android-a1-498-owner-recovery.yml`. Recovery build — только private Actions Artifact, UPDATE_EXISTING, тот же signer, без публикации. 24025628 зарезервирован, но stable manifest и публичный релиз не менять до отдельного release gate.
6. Не создавай production promotion request и не меняй публичный manifest до технической готовности и отдельного GO владельца.
7. После исправления проведи настоящий OTA и device QA: аккаунт/данные, воспроизведение, Stop/Start, «Моя волна», фон.
8. Не трогай музыку, Stop/Start, «Мою волну», Windows, оплату, расширение и остальное приложение. Не merge PR #158 и не закрывай задачу до реального OTA.

Работай большими законченными блоками через подключённые GitHub и Floki. Не присылай владельцу команды для SSH по одной. Никаких заявлений «готово», пока на HONOR не прошёл реальный OTA.
