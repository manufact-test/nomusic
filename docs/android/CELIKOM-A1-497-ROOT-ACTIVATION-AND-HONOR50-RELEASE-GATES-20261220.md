# CELIKOM A1-497 — безопасное включение Android owner OTA и production (20.12.2026)

**Текущее состояние:** только подготовленные и CI-проверенные исходники и подписанные APK. Никаких подтверждённых изменений Nginx/root на действующем Floki нет. Не путать `celikom-ci-smoke-only` с root-сервером. MAIN/GOLD 24025620.

## Подписанные неподменяемые кандидаты
| Роль | VersionCode | GitHub Actions | SHA-256 APK |
| --- | ---: | --- | --- |
| Начальная установка закрытого Update Center (вручную поверх существующего CELIKOM) | 24025623 | 50666379093 | `d1e0a3331ed23a34d00e59bdedfafdcf21ffa57526fa4abc16325fae4a16a253` |
| Настоящее OTA-обновление 24025623→24025624, **не устанавливать заранее вручную** | 24025624 | 50667241158 | `2203227fcaccf570efcfbf225a231e146098c9b407a65a5ef1b0c49094162f50` |

Оба APK по 72 101 926 байт. Пакет `pro.celikom.yandex.nativeclonelab`; сертификат SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Подпись постоянная; режим `UPDATE_EXISTING`. Проверки реального HONOR50 ещё нет.

Независимые проверки: 24025623 [50667017109](https://github.com/manufact-test/nomusic/actions/runs/50667017109), 24025624 [50668094058](https://github.com/manufact-test/nomusic/actions/runs/50668094058) — SUCCESS. Доставка в изолированный spool: 24025623 [50667446335](https://github.com/manufact-test/nomusic/actions/runs/50667446335), 24025624 [50668179618](https://github.com/manufact-test/nomusic/actions/runs/50668179618) — SUCCESS. **Это не серверные HTTP/HTTPS проверки.**

## I. Root-сервер — только утверждённым оператором
1. Установить фактическую схему Floki и проверить, что root-оператор имеет доступ к `/srv/celikom-releases`, действующему `/etc/nginx/sites-enabled/celikom-site-https`, runner-spool и `/home/celikom-mirror/github-mirror.git`. Использовать только закреплённые SHA файлов из просмотренного commit, не исполнять непроверенный runner spool. Не менять существующие Windows/legacy Android Nginx, таймеры, сертификаты и API.
2. Передать в закрытый root-контур отдельно проверенные копии `.github/scripts/floki-a1-497-release-root.py` и `.github/scripts/floki-a1-497-install.sh`. Убедиться в совпадении их SHA256 с содержимым просмотренного коммита, в отсутствие symlink, `python3 -m py_compile`, `bash -n` и требуемых правах.
3. Только после проверки preflight вызвать **как root**:

```bash
bash /root/reviewed/floki-a1-497-install.sh \
  /root/reviewed/floki-a1-497-release-root.py \
  "$(sha256sum /root/reviewed/floki-a1-497-release-root.py | cut -d' ' -f1)"
```

Bootstrap не публикует непринятую stable APK: ожидаются **401** без авторизации для `/updates/android/a1-owner.json` и `/downloads/android/a1-owner/latest.apk`, **404** для `/updates/android/a1-stable.json`; `nginx -t` PASS; owner/root timer активен. При ошибке прекратить, сохранить старую Windows конфигурацию и проверить rollback.
4. Root-процесс берёт из spool **только данные**, заново проверяет certificate/package/size/SHA и импортирует владельческую APK, затем проверяет полную фактическую загрузку с **401 без** и **200 с** отдельной Android Basic авторизацией. Реальный root-owned receipt: `/srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts/a1-24025624-2203227fcaccf570efcfbf225a231e146098c9b407a65a5ef1b0c49094162f50.json`. Receipt с `https_verified: true` должен появиться только после реальных байтов по HTTPS.
5. Отдельный случайный Android test Basic credential создаётся в `/root/celikom-secrets/celikom-a1-owner-basic-verification.txt` с правами 0600. Передавать владельцу только через уже одобренный секретный канал (не GitHub и не публичный чат). Не использовать пароль от сайта/Windows.

## II. Административная страница CELIKOM
- Подготовить только `AndroidReleaseInfo.php`, `AndroidOwnerReleaseInfo.php`, `CmsV10OwnerMotion.php`, `public/admin/index.php` из аудированного source commit. Фиксированный root-инсталлятор: `.github/scripts/floki-a1-497-website-install.py`. Требуются исходный Windows-renderer SHA, live-approved CMS MySQL preflight, `php -l`, PHP run as `celikom-site`, резервная копия и rollback. Внешний сайт должен показывать Android инструкцию, но **не активную публичную кнопку до принятой стабильной версии**.
- Админ CMS после root owner HTTPS должен показывать закрытый Android APK и его версию. Без владельческой Basic пароль не скачивается. После owner-approved stable feed сайт автоматически показывает одну подтверждённую публичную версию.

## III. Обязательный HONOR 50 QA ДО публичного релиза
1. Не удалять приложение. Проверить установленный package/version/signature с `adb shell dumpsys package pro.celikom.yandex.nativeclonelab`; зафиксировать аккаунт/статусы/аудио/Stop/Start/«Моя волна».
2. Установить настоящую подписанную **24025623 поверх текущей** APK; открыть «Обновления → Закрытые тестовые обновления», ввести отдельные test Basic credentials, нажать «Проверить тестовые обновления».
3. **Должна появиться 24025624**, затем «Скачать и установить» → прогресс → SHA/size/cert/package/version verified → системный установщик Android → подтвердить установку **поверх**, без удаления. Повторно проверить `versionCode=24025624`, аккаунт/данные/музыку/фон/Stop/Start/статусы песен. Версия 24025624 не может попасть в публичный feed на этом этапе.
4. Проверить отказные сценарии: без сети, 401/неверные test creds, 404, битый файл/сертификат, отмена системной установки, нехватка памяти, повторная попытка скачивания, блокировка разрешения на установку. Безопасный отказ ≠ потеря данных/работы приложения. **Никакой результат этих сценариев не заявлять пройденным, пока он не воспроизведён на HONOR 50.**
5. Владелец отдельно подтверждает результаты теста — только после этого готовить публичный promotion request.

## IV. Единственный owner-approved GitHub production release
1. В GitHub Settings → Environments настроить **`android-stable-production`**, обязательного reviewer **`manufact-test`** и разрешённую ветку процесса. Без этого workflow принудительно отказывает.
2. После QA задать в `.github/release/android-a1-497-promotion-request.json` ровно одну версию/исходный build run/SHA и явные поля `owner_qa_honor50: true`, `publish: true`. Запуск `.github/workflows/android-a1-497-protected-promotion.yml` не пересобирает APK. Его production job **должен** остановиться на **Review deployments → Approve and deploy**.
3. После единственного одобрения GitHub workflow подтверждает reviewer+фактический deployment event+root HTTPS receipt, фиксирует SHA на main. Root publisher сам независимо повторно запрашивает у GitHub факт одобрения и проверяет APK, готовит immutable HTTPS, атомарно обновляет generic stable APK, stable manifest и receipt. Если событие отсутствует — **fail closed**. Сайт и Android читают только подтверждённую public stable.
4. Проверить фактический HTTPS, прямую APK, автоматическую версию на сайте, Update Center после public acceptance, а затем — и только после GO — согласованно переводить принятый код в main/GOLD.

**Незакрытые внешние условия:** настоящий root-доступ/развёртывание Floki, настройка GitHub protected environment и фактический HONOR 50. Не заменять их успешными unit tests, ZIP artifact или фактами из GitHub Actions.
