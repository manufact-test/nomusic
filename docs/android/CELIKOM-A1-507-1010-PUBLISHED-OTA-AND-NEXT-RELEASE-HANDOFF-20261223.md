# CELIKOM A1-507 — 100.10 опубликована через официальный OTA; ожидаем HONOR 50 QA

**Дата:** 23.12.2026. **Репозиторий:** `manufact-test/nomusic`. **Продуктовая ветка:** `main`.

## 1. Проверенное состояние релиза

- **Public Stable: CELIKOM 100.10 / Android versionCode `24025638`**. Опубликована через официальный root publisher FlokiNET после защищённого одобрения владельца.
- Source commit: `9b315242449eef9e60612139444c86eaab026708`.
- Подписанная owner-сборка: [51194056925](https://github.com/manufact-test/nomusic/actions/runs/51194056925) **SUCCESS**.
- Exact independent APK verification: [51195183249](https://github.com/manufact-test/nomusic/actions/runs/51195183249) **SUCCESS**.
- Изолированный Floki owner stage: [51195317520](https://github.com/manufact-test/nomusic/actions/runs/51195317520) **SUCCESS**.
- Root private import / HTTPS receipt: [51195849431](https://github.com/manufact-test/nomusic/actions/runs/51195849431) **SUCCESS**.
- Protected owner approval: [51196189598](https://github.com/manufact-test/nomusic/actions/runs/51196189598) **SUCCESS, attempt 2**. Реальное GitHub deployment approval от `manufact-test` для `android-stable-production` независимо подтверждено root publisher. Первая попытка записала approved marker, но завершилась ошибкой readback; владелец повторно одобрил deployment, вторая попытка прошла. Повторно одобрять ничего не нужно.
- Root publication: [51274816975](https://github.com/manufact-test/nomusic/actions/runs/51274816975) **SUCCESS**. Логи подтверждают:
  - `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED 24025638 ...`
  - `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED 51196189598`
  - `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED 24025638 ...`
  - `A1_497_ROOT_PUBLICATION_COMPLETE 24025638 ...`
  - `A1_497_PUBLIC_HTTPS_FEED_VERIFIED`
  - `A1_497_ROOT_TIMER_RESTORED_ACTIVE`
- Mandatory maintenance cleanup: [51275200761](https://github.com/manufact-test/nomusic/actions/runs/51275200761) **SUCCESS**. `.github/deploy/floki-maintenance-request.sh` снова безопасный no-op в commit `02c20a774123cd4e68185ffecbe8ab3fe36eafa3`; лог `A1_507_1010_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`.

## 2. Точный опубликованный APK

- Package: `pro.celikom.yandex.nativeclonelab`.
- Version: **100.10 / 24025638**.
- SHA-256: `808d7b84b53ce374664bad356ac7ea98adf359033b22fdfbf3a860bbbbf8ce08`.
- Размер: **72 540 198 байт**.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Install mode: `UPDATE_EXISTING`; существующее приложение и пользовательские данные не удалять.
- Public manifest: https://celikom.com/updates/android/a1-stable.json
- Immutable APK: https://celikom.com/releases/android/a1/24025638-808d7b84b53ce374664bad356ac7ea98adf359033b22fdfbf3a860bbbbf8ce08.apk
- Generic stable APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk

Root publication independently verified the private origin receipt, immutable APK bytes, generic APK over HTTPS, stable manifest and restored active root timer.

## 3. Что восстановлено и что пока НЕ принято

- Эталон поведения UI и определения песни: **100.2 / `24025630` / `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`**.
- В 100.10 восстановлено состояние UI/логики 100.2 для Start/Stop, «Загрузить версию», «Предложить песню», статусов наличия и определения текущей песни; Update Center сохранён. Кнопки «Вернуть оригинал» быть не должно.
- Изменения 100.10 не являются полным откатом всего проекта на 100.2.
- Отдельная задача по передаче правильного публичного Yandex Track ID в админку **не заявляется исправленной в этом релизе** и остаётся отложенной. Не подменять публичный ID внутренним MediaSession ID `93`.
- Source checks и успешный релиз не доказывают работу на телефоне. **Фактическая установка, поиск/определение песен, My Wave, NOT_INDEXED, статусы и поведение кнопок на HONOR 50 ещё не подтверждены владельцем.**

## 4. Следующий шаг владельца

1. На существующем HONOR 50 открыть CELIKOM → **Обновления** → **Проверить обновления** → **Скачать и установить**.
2. Установить обновление штатным Update Center. Не использовать ручной APK, не удалять приложение и не очищать данные.
3. После установки прислать свежий диагностический TXT и список наблюдений/правок.
4. До получения диагностики ничего самостоятельно не менять, не собирать и не публиковать. Сначала установить фактическую версию и разобрать runtime-поведение, затем выполнять только согласованные исправления.

## 5. Ограничения для следующих задач

- Следующий versionCode — строго больше `24025638`.
- Все изменения продукта — исключительно в `main`. Ветка `feature/android-main-update-center-20261220` используется только как защищённый approval gate, не для разработки или сборки.
- Следующие релизы — по A1-497 playbook: official owner build, exact owner-stage, isolated Floki stage, root HTTPS receipt, protected deployment approval, root publication, HTTPS verification, maintenance no-op.
- Не менять MAIN/GOLD `24025620`, аудиоядро, FileInfo strict network/join, Windows, сервер/админку и OTA-механизм без прямого задания.
- Не оставлять активный maintenance payload в `.github/deploy/floki-maintenance-request.sh`.
