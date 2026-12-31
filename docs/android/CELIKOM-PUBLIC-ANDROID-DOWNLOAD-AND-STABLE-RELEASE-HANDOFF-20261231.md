# CELIKOM Android — публичная загрузка полной APK через сайт

**Дата передачи:** 31.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Задача следующего чата:** довести публичный Android-релиз до состояния, когда посетитель CELIKOM может нажать одну кнопку и скачать единую готовую APK с Яндекс Музыкой и CELIKOM внутри. Та же публикация должна обновить Stable feed для встроенного раздела «Обновления».

## 1. Сначала прочитать

1. `README.md` и `docs/project-status.md`.
2. `docs/android/NEXT-CHAT.md`.
3. Этот файл целиком.
4. `docs/android/APK-RELEASE-PLAYBOOK.md`.
5. `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`.
6. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`.
7. Источник кнопки сайта: `website/app/src/AndroidReleaseInfo.php`, `website/app/src/CmsV10OwnerMotion.php`, тест `website/tests/AndroidReleaseInfoTest.php`.
8. A1 release pipeline: `.github/workflows/android-a1-497-owner-private.yml`, `.github/workflows/android-a1-497-owner-stage.yml`, `.github/workflows/android-a1-497-protected-promotion.yml`, `.github/workflows/android-a1-497-root-promotion.yml`, `.github/scripts/android-a1-497-release-contract.py`, `.github/scripts/floki-a1-497-release-root.py`, `.github/scripts/floki-a1-497-root-promote.sh`.

Не запускай сборку/публикацию только потому, что прочитал workflow. Сначала сверяй live `main`, текущие файлы и реальные run/artifact IDs.

## 2. Текущее состояние — не перепутать кандидата и Stable

### Последний приватный кандидат

- A1-616 / CELIKOM **100.75 / versionCode 24025703**.
- PR [#196](https://github.com/manufact-test/nomusic/pull/196), PR head `7c10f8fe6b160fe5e2830a8844d4d47c1042dab0`, merge commit `06c57225dc50fad0133e34f0974d49152cd9b660`.
- Release-prep/source commit: `6faec8e0aa1e1a889f7db08f06a984bb1e473a9e`.
- Owner build: [53024375281](https://github.com/manufact-test/nomusic/actions/runs/53024375281), оба job SUCCESS.
- Точный encrypted artifact: `celikom-a1-616-10075-24025703-update-existing-private-encrypted`, ID `18354793189`.
- Обычная расшифрованная APK: `CELIKOM-A1-497-24025703-UPDATE-CENTER-OWNER-CANDIDATE.apk`, **72,691,750 bytes**, SHA-256 `4585de88448d7488f84c60183ee4380e8da4e93f453c59c22467243d1b27fbbd`.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Постоянный APK signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Сборка предназначена для `UPDATE_EXISTING` поверх 100.74 / 24025702. `first_install_authorized=false`, `product_release=false`.
- A1-562 [53024375218](https://github.com/manufact-test/nomusic/actions/runs/53024375218) и A1-563 [53024375223](https://github.com/manufact-test/nomusic/actions/runs/53024375223) — SUCCESS.
- **Владелец ещё проверяет диагностическую APK.** Физический runtime и два реальных support reports пока не подтверждены. До результата проверки и явного GO владельца не запускать protected approval и публичную публикацию.

### Текущий публичный Stable

- A1-614 / CELIKOM **100.73 / 24025701**.
- Stable marker `.github/release/android-a1-customer-stable.json` сейчас указывает на SHA-256 `1e02258fd9c9fea9c6f013f786f13ac6acd8e8e3ae1b00b997cad4d8ae5f1e97`.
- Owner build [52971115134](https://github.com/manufact-test/nomusic/actions/runs/52971115134), approval [52972910475](https://github.com/manufact-test/nomusic/actions/runs/52972910475), root publication [52973655076](https://github.com/manufact-test/nomusic/actions/runs/52973655076) — SUCCESS.
- Stable feed: `https://celikom.com/updates/android/a1-stable.json`.
- Generic full APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.

## 3. Что именно должно получиться

Нужен **один самостоятельный APK-файл**, который содержит проверенные Yandex Music splits и CELIKOM-модуль вместе. Пользователь сайта не должен скачивать XAPK, split APK, архив, дополнительные файлы или отдельную Яндекс Музыку для сборки приложения.

Важно: `UPDATE_EXISTING` в provenance не означает delta/patch APK. Это режим проверки постоянной подписи для обновления существующей установки. Сборщик формирует один полный APK. В предыдущем плане A1-615 прямо зафиксировано, что этот же полный APK может быть установлен на чистое устройство; это нужно подтвердить реальной clean-install проверкой на текущем 100.75, а не менять build mode наугад.

**Не включать** `CELIKOM_A1_ALLOW_FRESH_INSTALL=1`, `CELIKOM_A1_FIRST_INSTALL_PRIVATE=1` и не менять `first_install_authorized` на true ради публичного Stable. Текущий A1-497 stable contract намеренно принимает `UPDATE_EXISTING` + `first_install_authorized=false` и отклоняет `FRESH_INSTALL_AUTHORIZED`. Старый специальный first-install режим был ограничен 100.13 / 24025641; не переносить его на текущий релиз и не использовать старую 100.13.

До публикации нужно проверить текущий полный APK на отдельном устройстве, где CELIKOM ещё не установлен: обычная установка, первый запуск, вход в Яндекс ID и базовая работа. Официальную Яндекс Музыку не удалять. Не очищать данные и не переустанавливать основной телефон владельца ради этого теста. Если чистая установка не проходит — остановиться, прислать точную ошибку и не публиковать.

## 4. Как устроена кнопка сайта

Кнопка уже предусмотрена кодом и не должна переписываться без причины:

- `website/app/src/AndroidReleaseInfo.php` читает root-verified файлы из `/srv/celikom-releases/public/android-a1-stable`: `a1-stable.json`, `accepted.json`, immutable APK и `CELIKOM-Android-stable.apk`. Сверяются версия, package, signer, SHA, размер и совпадение inode generic/immutable APK.
- `website/app/src/CmsV10OwnerMotion.php` получает версию через `AndroidReleaseInfo`. До принятой публикации показывает disabled-текст «Скачать для Android — после публикации», после принятой публикации автоматически показывает версию и ссылку **«Скачать для Android»**.
- Кнопка ведёт на `/downloads/android/CELIKOM-Android-stable.apk`.
- Приложение использует тот же Stable feed `/updates/android/a1-stable.json`.

Следовательно, правильная задача — безопасно опубликовать один точный APK через существующий A1-497 protected/root flow. Не нужно вручную менять HTML или создавать отдельную ссылку, если live smoke подтвердит, что динамическая кнопка работает.

**Отдельная граница сайта:** в `docs/website/NEXT-CHAT.md` сайт описан как закрытый Floki-сайт. Проверь фактическую анонимную доступность `celikom.com/#install`. Эта Android-задача разрешает подготовить публичную Android-загрузку и Stable-файлы, но не разрешает молча снимать HTTP Basic, открывать всю CMS/сайт или обходить отдельные website production gates. Если сайт остаётся закрытым и поэтому обычный посетитель не может увидеть кнопку, сообщи владельцу об этом отдельном блокере и получи явное решение по публичному открытию сайта.

## 5. Что устарело в release pins

Текущая публикационная цепочка подготовлена под предыдущий A1-615 / 100.74 / 24025702 и **не должна запускаться вслепую**. Перед A1-616 нужно одним проходом проверить и согласованно обновить release-only pins:

1. `.github/release/android-a1-497-owner-stage.json` — сейчас старые run/source/SHA/versionCode A1-615 / 24025702.
2. `.github/workflows/android-a1-497-owner-stage.yml` — сейчас exact artifact name `celikom-a1-615-10074-24025702-update-existing-private-encrypted` и `--release-id A1-615`.
3. `.github/scripts/android-a1-497-release-contract.py` и `.github/scripts/tests/android-a1-497-release-contract.test.py` — сейчас transport contract зафиксирован на 24025702 / A1-615. Обновить тесты вместе с контрактом, сохранив negative checks.
4. `.github/workflows/android-a1-497-root-promotion.yml` — сейчас скачивает старый A1-615 encrypted artifact и передаёт release ID A1-615.
5. `.github/release/android-a1-497-promotion-request.json` — сейчас содержит уже опубликованный A1-614 / 24025701; заменить на точные A1-616 build/verify run IDs, source commit, versionCode и SHA только после owner GO и успешного exact verification.
6. Проверить `.github/scripts/floki-a1-497-root-promote.sh`, `.github/scripts/floki-a1-497-release-root.py` и их тесты на оставшиеся A1-615 pins. Не переписывать универсальные части без необходимости.

Ожидаемая идентичность A1-616 для release-stage: run `53024375281`, attempt `1`, source commit `6faec8e0aa1e1a889f7db08f06a984bb1e473a9e`, artifact `celikom-a1-616-10075-24025703-update-existing-private-encrypted`, versionCode `24025703`, SHA `4585de88448d7488f84c60183ee4380e8da4e93f453c59c22467243d1b27fbbd`. Перед использованием перепроверь каждый факт в live GitHub; не полагайся только на этот документ.

Существующие правила root consumer для текущего формата сохранять: точный package и постоянный signer, source main, `UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`, distribution-only provenance, immutable APK, root-owned HTTPS receipt, реальное GitHub owner approval. Не ослаблять проверку, не доверять runner-created receipt и не собирать APK заново между approval и publication.

## 6. Порядок выполнения после owner GO

1. Прочитать перечисленные документы и актуальные исходники. Проверить, что владелец завершил диагностику A1-616 и прямо подтвердил GO на публичный релиз.
2. Проверить clean-install на отдельном устройстве. Если он не пройден или нет возможности его проверить — не выдавать публичный релиз за полностью проверенный; сообщить владельцу конкретный blocker.
3. Сверить exact owner artifact и его расшифрованные байты: размер, SHA-256, package, versionCode, v3 signer. Не пересобирать без причины.
4. Обновить только release metadata, exact artifact pins и regression tests для A1-616. Функциональный Android-код, аудио, Stop/Start, UI, аккаунты, Suggest/Upload, Windows и extension не менять.
5. Запустить owner-stage verification на exact build artifact. Дождаться SUCCESS и проверить generated metadata.
6. Подготовить exact promotion request. Сверить source run, verify run, source commit, versionCode, SHA и baseline. Никаких приблизительных/старых ID.
7. Провести штатный protected GitHub approval в environment `android-stable-production` — владелец должен увидеть конкретный awaiting deployment и нажать **Review deployments → Approve and deploy**. Не подменять approval записью JSON.
8. После approval выполнить только существующий root-only Floki promotion без rebuild/re-sign. Root обязан независимо проверить receipt, GitHub approval, source, package, signer, SHA, size, immutable bytes и опубликовать:
   - immutable APK `/releases/android/a1/24025703-<SHA>.apk`;
   - generic APK `/downloads/android/CELIKOM-Android-stable.apk`;
   - Stable feed `/updates/android/a1-stable.json`;
   - root acceptance receipt.
9. Проверить все три публичных HTTPS URL снаружи по точной версии, SHA и размеру; проверить анонимный GET generic APK.
10. Проверить live `celikom.com/#install`: кнопка Android должна показывать 100.75 и открывать generic APK. Не считать HTML-рендер в CI заменой live smoke.
11. Проверить встроенный раздел «Обновления» на устройстве с предыдущей Stable: обнаружение новой версии, download, SHA/signer verification, Android confirmation и установку поверх без потери данных. Если тестовое устройство уже на 100.75, OTA-переход с него не доказывается — честно отметить.
12. Восстановить одноразовый Floki maintenance request в безопасный no-op, проверить его и убедиться, что штатный root timer/consumer в рабочем состоянии.
13. Обновить NEXT-CHAT, playbook, version ledger и project status реальными результатами/run IDs/SHA. Только после всех проверок отметить Stable/site download как опубликованные.

## 7. Запрещённые короткие пути

- Не публиковать A1-616 до завершения owner diagnostic check и прямого GO.
- Не использовать legacy `.github/workflows/android-stable-owner-floki-spool.yml`: это старый пакет `pro.celikom.nativeprobe`, а не A1 `pro.celikom.yandex.nativeclonelab`.
- Не использовать hard-disabled `.github/workflows/deploy-celikom-website.yml` как способ выкатить Android APK.
- Не делать ручной SCP/SSH upload, не копировать APK в публичный каталог напрямую, не обходить root consumer.
- Не публиковать CMS/ZIP вместо APK и не выкладывать plaintext APK в публичный GitHub artifact.
- Не обновлять Stable marker до protected owner approval.
- Не менять сайт целиком, не снимать HTTP Basic и не запускать CMS/public website deployment без отдельного согласования.
- Не трогать функциональный Android-код «заодно», не менять постоянный signer и не использовать first-install mode старой A1-514.
- Не объявлять clean-install, OTA, audio/runtime или сайт публично доступными без соответствующей реальной проверки.

**Ожидаемый конечный результат:** посетитель публично доступной страницы CELIKOM видит одну кнопку Android и получает одну полную устанавливаемую APK; установленная CELIKOM получает тот же релиз через встроенный Update Center; аккаунт и пользовательские данные при обновлении сохраняются.
