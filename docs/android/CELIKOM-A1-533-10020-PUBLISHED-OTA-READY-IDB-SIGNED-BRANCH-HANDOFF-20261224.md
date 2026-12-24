# CELIKOM A1-533 — 100.20 PUBLISHED / OTA HONOR 50 NEXT

**Дата:** 24 декабря 2026 года. **Статус:** PUBLIC STABLE PUBLISHED; DEVICE OTA + ID-B RUNTIME ACCEPTANCE PENDING. **Репозиторий:** `manufact-test/nomusic`, `main` (весь product source и release staging), защищённая ветка `feature/android-main-update-center-20261220` **исключительно для approval**.

## Выпуск и неизменяемые идентификаторы

- Версия CELIKOM: **100.20** / `versionCode=24025648`; версия для **UPDATE_EXISTING**, на единственном тестовом HONOR 50 через OTA в CELIKOM.
- APK: `CELIKOM-A1-497-24025648-UPDATE-CENTER-OWNER-CANDIDATE.apk`; размер **72 577 062 байта**, SHA-256 `0d6939f0271e2c6fc554fc0b89bf23ee6b06985505142517ff9f07741bc4397a`; package `pro.celikom.yandex.nativeclonelab`; persistent signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Код signed owner build: `7a07ff29a4f646ad91e5cc80e116b76e0e2830f3`. A1-532 — источник нового read-only ID-B исправления (`c35642036a45039c5a2e22d4e240cc9402d9023f`). A1-533 повысила только `versionCode` и release/test gates без изменения аудио, ID-A, UI или admin.
- Build [51599967968](https://github.com/manufact-test/nomusic/actions/runs/51599967968) SUCCESS; exact verify [51601486835](https://github.com/manufact-test/nomusic/actions/runs/51601486835) SUCCESS; isolated CI [51601682758](https://github.com/manufact-test/nomusic/actions/runs/51601682758) SUCCESS **attempt 2**; owner approval [51605178076](https://github.com/manufact-test/nomusic/actions/runs/51605178076) SUCCESS **attempt 2**; root publish [51612772636](https://github.com/manufact-test/nomusic/actions/runs/51612772636) SUCCESS; cleanup [51613533692](https://github.com/manufact-test/nomusic/actions/runs/51613533692) SUCCESS.
- Source-only [51599967825](https://github.com/manufact-test/nomusic/actions/runs/51599967825) SUCCESS; 100.20 APK verified `apksigner`, `aapt`, SHA, size, package and provenance independently.
- Root publication markers verified: `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED 51605178076`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED 24025648`, `A1_533_10020_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_533_10020_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`.
- **Clean root state**: `main:.github/deploy/floki-maintenance-request.sh` is safe no-op; cleanup SUCCESS `51613533692`, marker `A1_533_10020_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`. No pending approval, root publication or maintenance payload.

## Самый важный контекст ID-A/ID-B

- **ID-A НЕ ТРОГАТЬ НИ ПРИ КАКИХ ДИАГНОСТИЧЕСКИХ РАБОТАХ ПО ID-B.** Это текущий рабочий идентификатор для определения песни, подмены, состояний и кнопок. Не менять `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, определение/подмену песни и логику UI, статусы, аудио.
- **ID-B** — второй публичный Yandex Track ID **ровно текущей звучащей композиции**. Он сейчас используется только для read-only диагностики; будущие внутренние зелёные статусы в существующих окошках/админке — только после ручной сверки владельцем. Ни admin-сервис, ни зелёные отметки, ни UI-настройки ID-B в этом релизе НЕ вводить.
- A1-532 с опорой на original publisher-signed DEX установила, что `u24→t24→RetryingBalancingDataSource$b` и `Or2$a→RetryingBalancingDataSource$b→Kf4$a` — две отдельные signed Factory-ветви, совпадение которых старый gate требовал ошибочно. Selected `Of6` имеет signed metadata `Of6.case:Lgg6;` и `gg6.if` / `gg6.for` / `gg6.new` (title/artist/album), а не Java-field `mediaMetadata`. Новые read-only ID-B проверки допущены только после прежних строгих source/issuer/producer gates. Логика `idb_complete` fail-closed, угадывание ID запрещено.
- A1-530 диагностика на 100.19 показывала 20/20 Factory mismatch и 0 exact ID-B; 100.20 впервые проверит новое исправление. CI и static DEX **не доказывают runtime ID-B**, особенно при предзагрузке / сдвиге показанной песни.

## Отдельно про сбой при выпуске

- Изолированный Floki CI `51601682758`: первая попытка зависла на Azure GitHub artifact download; job cancelled. Вторая попытка с **теми же build, source, SHA** SUCCESS; не перегенерировали APK.
- Protected approval `51605178076`: владелец нажал Approve and deploy, первая попытка успешно записала immutable marker в `main`, но job упал на GitHub eventual-consistency readback: `APPROVED_MARKER_READBACK_FAILED`. Повтор job потребовал ещё одного owner approval, которое пользователь предоставил. **Attempt 2 успешно завершён, API /approvals подтверждает `manufact-test`.** Root script отдельно проверил protected approval attempt=2, environment, source ancestry, immutable marker. Это устранённый релизный сбой, а не повод вновь запрашивать approval.
- Root server `51612772636` отработал SUCCESS без перестройки APK и подтвердил root-owned receipt, 401/200, public APK+feed SHA и активный timer. Cleanup `51613533692` SUCCESS.

## Как проверять на HONOR 50 и что делать дальше

1. В CELIKOM открыть **Обновления → Проверить обновления → Скачать и установить**. Целевая версия **100.20 / `24025648`**. Пользователь сам устанавливает и подтверждает успешный запуск. Не делать uninstall, clear data, загрузку APK вручную, не подменять OTA.
2. После установки воспроизвести разные песни из «Моей волны», в том числе быстрые переключения (не составлять вручную список треков, если владелец не хочет). Проверить обычный звук и работу кнопок.
3. Собрать **свежий CELIKOM Android diagnostic TXT**, где видно `WINDOW_BUILD_VERSION=V24025648`. Разобрать `A1_530_IDB_AUDIT_SECTION`, `idb_complete`, Source/Period/Child/DataSource, выбранный `Of6.case→gg6`, проблемы `producer_exact` и асинхронного отображения. Сопоставлять кандидаты только с реально звучащими треками, вручную проверять публичные Яндекс-ссылки с владельцем. Никаких 100% утверждений по совпадениям без подтверждения.
4. Если ID-B остаётся fail-closed, расследовать только ID-B read-only, не трогать ID-A/аудио/общие статусы. Следующий релиз — только после новой явной команды владельца по штатной процедуре; никаких автоматических выпусков.
5. Если OTA в интерфейсе пока не проявляется, проверять ровно манифест `https://celikom.com/updates/android/a1-stable.json`, Update Center и текущий versionCode, не придумывать обходной путь.

## Ссылки и процедура

- Stable feed: https://celikom.com/updates/android/a1-stable.json
- Immutable APK: https://celikom.com/releases/android/a1/24025648-0d6939f0271e2c6fc554fc0b89bf23ee6b06985505142517ff9f07741bc4397a.apk
- Generic stable: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk
- Главная release procedure: [CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md).
- A1-532 source analysis: [CELIKOM-A1-532-SIGNED-FACTORY-OF6-IDB-SOURCE-ONLY-READY-STOP-BEFORE-RELEASE-20261224.md](CELIKOM-A1-532-SIGNED-FACTORY-OF6-IDB-SOURCE-ONLY-READY-STOP-BEFORE-RELEASE-20261224.md).

