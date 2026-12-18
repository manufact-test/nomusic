# Первое сообщение ГЛАВНОМУ чату — CELIKOM Android A1: все общие правки и приватные APK (19.12.2026)

Продолжаем **CELIKOM Android A1**. **Ты главный Android-интегратор**: выполняешь все текущие и будущие обычные правки по приложению, сохраняешь их в своей основной Android-ветке, запускаешь проверки и **единственный собираешь, подписываешь и выдаёшь владельцу тестовые APK**. Параллельный отдельный чат исследует исключительно P0 Stop/Start и передаёт тебе только проверенные изменения через сообщение владельца. Не жди завершения P0 для тестовых APK по остальным правкам.

## Репозиторий и твоя ветка

- **GitHub:** `manufact-test/nomusic`.
- **Твоя ЕДИНСТВЕННАЯ write-ветка:** `integration/android-a1-main-app-fixes-20261219`. Сначала проверь **живой HEAD**.
- Эта ветка создана от актуального A1-438, а не от GitHub default `main`. **Не работай напрямую в `main`**: на дату разделения она `4e21521fb1c95ec5e144b1a71c5486c1cd319d54`, у неё нет актуального Android WebPanel/owner build workflow, тысячи коммитов расходятся.
- Общий дораздельный baseline содержит `A1-438` P1/P2 исходники и A1-441 исследовательские scripts; базовый commit схемы `e929b3ae60b8a14db3517a336b428b3b759f8e30`. Ничего из этой ветки не нужно «восстанавливать из main».
- **Прочитай:** [A1-PARALLEL-MAIN-AND-P0-WORKSTREAMS-20261219.md](A1-PARALLEL-MAIN-AND-P0-WORKSTREAMS-20261219.md), [NEXT-CHAT.md](NEXT-CHAT.md), [A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md](A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md).

## Что есть сейчас

**На HONOR 50 владельца установлена подписанная v`24025586`. Следующая APK ещё не выпущена.** Package `pro.celikom.yandex.nativeclonelab`. Все дальнейшие версии устанавливаются **поверх старой**, без очистки данных/кэша, с прежним **постоянным подписывающим сертификатом**. Не проси переустановку, новый телефон или пересоздание аккаунта.

В исходниках этой ветки **УЖЕ сделаны, но ещё не проверены владельцем в новой APK**:
- окно C: устранение повторных скачков статусной строки, CTA «Загрузить версию» и «Предложить песню», «Сохранить диагностику»;
- 60-секундный verified status-only кэш с scope по точной песне, редакции и сессии/аккаунту; аудио grants НЕ кэшируются этим способом;
- серое пояснение Stop/Start скрыто при первом открытии; после действий короткое однострочное подтверждение / честная ошибка;
- более устойчивое получение `auth/me` при VPN с ограниченным ожиданием; сохраняется проверка прав при экспорте диагностики.
Проверено ранее: UI/JVM/JS [#50369141116](https://github.com/manufact-test/nomusic/actions/runs/50369141116), Java compile оригинального подписанного XAPK и аудиоаудиты [#50377460398](https://github.com/manufact-test/nomusic/actions/runs/50377460398). Последний read-only source audit + Java compile [#50386917104](https://github.com/manufact-test/nomusic/actions/runs/50386917104). **Эти PASS не подтверждают фактическое поведение новой APK на телефоне.**

**P0 звук ОТКРЫТ:** Stop → следующая оригинальная песня работает. Start после Stop → на следующей одобренной песне CELIKOM пока НЕ возвращается (подготовленные оригинальные FileInfo). **Не заявляй, что P0 решён.** Не трать время главного чата на самостоятельное расследование P0: это отдельная ветка.

## Текущая задача главного чата

1. Сверь исходники с требованиями и подготовь **приватную тестовую signed `UPDATE_EXISTING` APK** с уже готовыми P1/P2, чтобы владелец наконец мог проверить UI и прислать новые правки **не ожидая P0**. При необходимости приведи в порядок отдельный owner build-only workflow в **своей ветке**. Старый `.github/workflows/android-a1-437-owner-build-only.yml` привязан к другой ветке и `24025586`; его нельзя слепо повторно использовать. Версия должна быть **строго >24025586** и > ранее реально выпущенных versionCode. Сохрани пакет и точный persistent signer. Проверь внутренние build gates и signer SHA; выдай реальный адрес закрытого артефакта и SHA собранной APK. Не публикуй в открытом релизе или магазине. Проверяй приватность артефакта: сам GitHub-репозиторий на момент передачи **public**.
2. **Честно обозначь в описании APK, что это UI/общая тестовая сборка и P0 Stop→Start остаётся открытой**. Придерживайся запрета на Player.stop/pause/seek/reselect текущей песни. Изменения P1/P2 не должны нарушить frozen v86 audio.
3. После установки владелец будет присылать **новые правки** в этот главный чат; реализуй их итерациями, тестируй, собирай при необходимости следующие приватные APK, фиксируй версии, CI, SHA и owner feedback. По умолчанию не модифицируй P0-аудиологику сам.
4. **Только когда пользователь пришлёт сообщение из P0-чата** с branch/commits/tests/risks, просмотри diff, переносимые части и конфликты с твоей веткой. Переноси `cherry-pick` или аккуратно адресными изменениями, **без reset/force-push/автоматического merge всей экспериментальной ветки**. Общие файлы могут пересекаться: `ExitCallsiteWitness.java`, owner classes, иногда UI. Нельзя потерять поздние пользовательские правки.
5. Если P0-чат требует **runtime-проверку** на устройстве до полного исправления, ты выбираешь и собираешь подходящую приватную диагностическую APK по явной передаче. Подписывать эксперимент нужно только после source-level safety gates, не называя его решением P0 без проверки слухом. Ты управляешь последовательностью versionCode и одной установочной базой.

## Разделение ответственности (не нарушать)

- **Ты пишешь:** `integration/android-a1-main-app-fixes-20261219`; все прочие мобильные правки, UI/статус/диагностика, CI, интеграция, подписанные APK.
- **P0-чат пишет:** `experiment/android-a1-stop-start-p0-20261219`; только Stop/Start, 3 архитектурные гипотезы, источник, безопасные тесты, доказательства; **ни одной самостоятельной owner APK**.
- B → A передача **только через сообщение владельца** с точными SHA, исходными файлами, результатами проверок и инструкциями интеграции; синхронизации в фоне нет.
- **Не публикуй** в Play/Chrome, не меняй сервер и авторизацию без отдельной явной необходимости, не копируй приватные логи, XAPK или секреты в публичные коммиты.
- Задачи A1-405 Passport и прочие исторические ветки не смешивать автоматически.

## Как отчитываться владельцу

Кратко: что поправлено, какой commit, какие тесты реально PASS, versionCode/подпись/ссылка/SHA реально созданной приватной APK, что проверить на HONOR 50. Если что-то не доказано — назвать открытым. **Обычные правки и их тестовые APK теперь не заблокированы P0.**

**Начни с актуальной ветки и подготовь первую проверяемую APK с имеющимися P1/P2.** Это тестовая сборка для владельца, не публичный релиз и не доказательство восстановления звука после Start.


## Главный чат: UI A1-442 интеграция и первая тестовая сборка (19.12.2026)

- Изменения: `b2c41078` (один диалог, кнопки шторки, восстановление AUTO-Start), `f09303a6` (предложения отдельно от аудиоверсий, серверная проверка заявки), `30b57ffe` (HTTP-интеграционные фикстуры), `ab618a04` (физически заморожены четыре аудиофайла, UI уведомления проверяется отдельно), `2bc648e2` (убрано прямое предложение из уведомления и форсированный запрос статуса при открытии), CI/workflow в текущей ветке.
- UI/JVM/JS/HTTP источники протестированы GitHub Actions `50392504586` PASS; актуальные проверки `50392799903` по последнему commit, Android source compile-only `50392799888` ещё требуют финального результата. Не объявлять окончательный PASS до окончания.
- Только главная ветка выпускает APK `versionCode 24025587`, `UPDATE_EXISTING`, идентичный persistent cert. Предусмотрен отдельный workflow `.github/workflows/android-a1-main-owner-private-apk.yml`, который не загружает APK в открытые Actions artifacts; только закрытый draft-release после всех встроенных проверок.
- **P0 Stop→Start next-track audio остаётся OPEN**. Тестовая сборка нужна для исправлений UI и обычного поведения, не является решением P0.
- Проверка на HONOR 50: шторка и кнопки, единственный диалог, форма предложения после повторной заявки, возможность загрузить MP3 после предложения, статус оригинала, диагностика для подтверждённого администратора, стабильность при повторном входе/блокировке, автоматический Start. Не нажимать Stop для проверки этих UI-правок.


- Дополнительный CI fallback: `.github/workflows/android-a1-main-owner-private-apk-x64.yml` использует официальный Android SDK x64 aapt2 и те же исходники, signer и release gates. Предназначен только для случая длительной подготовки ARM runner; APK также попадает только в draft Release, никогда в открытый artifacts. Оба workflow проверяют уникальный draft tag, повторная загрузка запрещена.


### Owner APK 24025587: x64 signing runner correction
- First full x64 build [#50393824481](https://github.com/manufact-test/nomusic/actions/runs/50393824481) finished **FAIL-CLOSED**, `OWN_KEY_CONTROL_SINGLE_SIGNER_MISSING` when parsing apksigner signer printout after successful module compile and regression tests. **No owner APK, no draft release was exported**. Nonempty persistent signer secrets were available and masked in CI, so do not wrongly claim the owner key is missing.
- CI fix `9a261565`: prefer exact official Android SDK 35 `apksigner`/`zipalign`/`aapt`, pin `CELIKOM_A1_PINNED_SDK_VERSION=35.0.0`, remove fallback apt replacement symlinks. No change to key, source code, permission or package. If signer check still fails, stop and diagnose safely, do not bypass cert gate. ARM runner was slow at Java setup.
- A previous full source compile [#50393273721](https://github.com/manufact-test/nomusic/actions/runs/50393273721) PASS and status/UI regressions [#50392799903](https://github.com/manufact-test/nomusic/actions/runs/50392799903) PASS.


### Owner-private APK 24025587: signed binary PASS, delivery switched to encryption
- x64 signed APK full build and security gates PASS inside [#50395146424](https://github.com/manufact-test/nomusic/actions/runs/50395146424): package `pro.celikom.yandex.nativeclonelab`, version `24025587`, exact persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`. However CI job **FAIL at delivery only**: GitHub Actions `GITHUB_TOKEN` cannot create GitHub draft release (HTTP 403 Resource not accessible by integration). No raw APK published; runner output was ephemeral.
- The x64 workflow now uses RSA-3072/OAEP-SHA256 with a ONE-TIME AES-256-CTR encryption key and separate HMAC-SHA256 MAC, wrapping symmetric keys with a recipient PUBLIC key included only within the workflow. The RSA PRIVATE key is only in the chat's private container session, **never** in GitHub or CI. Only four encrypted files are passed through `actions/upload-artifact`: ciphertext, wrapped key, MAC, public manifest. No keystore, raw APK, account diagnostics or private decryption key enter publicly accessible repo artifacts.
- Following encrypted-only workflow completion, main chat retrieves the ciphertext artifact through connected GitHub tools, verifies HMAC and APK SHA-256, decrypts locally, delivers a direct private conversation sandbox link. **Until verified, there is no user-installable APK URL; do not pretend otherwise.**
- Existing full tests: [#50392799903](https://github.com/manufact-test/nomusic/actions/runs/50392799903) PASS, [#50393273721](https://github.com/manufact-test/nomusic/actions/runs/50393273721) PASS. P0 Stop/Start audio remains OPEN.


## A1-443 — mobile Russian text, Suggest confirmation, support draft (2026-12-19)

**This is the single main Android application.** Latest user-installed main APK is versionCode `24025587`. Changes here are **source-only**; no new APK has been released at this stage. Never call this a separate test or experimental application. Every future release must update existing package with same signer and a higher version code; no separate release channels or GitHub drafts.

Commits on `integration/android-a1-main-app-fixes-20261219`:
- `26c574d5986f21dca8ebbc03830ea86618ea64db`: mobile-only Russian text wrap/automatic hyphenation, remove anywhere breaks in custom selectors, typographic non-breaking spaces, hide lower duplicate suggestion and silent loading check, clear support description and prior message on change of issue type or category.
- `0c0321dd2adcbe220479b590261d428946951edf`: preserve an actual Suggest API error as a single note, keep success as one card, exercise suggestion and support-reset behavior.

Verified real embedded WebPanel JS with 449 assertions (PASS, including executed selector-change handlers) and the official isolated UI/JVM/JS workflow [#50400353301](https://github.com/manufact-test/nomusic/actions/runs/50400353301) PASS. Android source compile-only run [#50400353401](https://github.com/manufact-test/nomusic/actions/runs/50400353401) started; check its final result before any APK.

**Critical owner report:** In installed APK 24025587, owner hears no CELIKOM substitution at all (not merely the known Stop→Start next-track P0). Treat this as a phone-reported audio regression and investigate with the independent P0 team; the main UI commits above MUST NOT change audio sources, restart/seek/rescan current Yandex track, or claim audio restored. A1 P0 remains OPEN. Preserve one actual mainline APK and data.
