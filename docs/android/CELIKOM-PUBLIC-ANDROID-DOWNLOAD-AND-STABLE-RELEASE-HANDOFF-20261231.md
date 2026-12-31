# CELIKOM Android — публичная загрузка полной APK через сайт

**Дата передачи:** 31.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Текущая задача:** проверить на отдельном телефоне чистую установку уже опубликованной полной CELIKOM 100.74 / 24025702. После успешной установки перейти ко второму этапу — обновлению до 100.75 / 24025703 через Stable/Update Center.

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

## 2. Текущее состояние — Stable 100.74 опубликован, 100.75 ожидает второго этапа

### Публичный Stable A1-615 / 100.74 / 24025702

- Исходная сборка: [owner run 52988068719](https://github.com/manufact-test/nomusic/actions/runs/52988068719), artifact ID `18339757442`, artifact `celikom-a1-615-10074-24025702-update-existing-private-encrypted`.
- APK: **72,687,654 bytes**, SHA-256 `809df622468a3b82f76464be1611d00341cb2da3242e2190d921bce85c32d6c6`, package `pro.celikom.yandex.nativeclonelab`, постоянный signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Protected approval [53034300914](https://github.com/manufact-test/nomusic/actions/runs/53034300914) SUCCESS; root-only Floki publication [53034695086](https://github.com/manufact-test/nomusic/actions/runs/53034695086) SUCCESS. Root logs подтверждают exact signature/SHA, публикацию immutable APK и generic APK, проверку Stable feed и root acceptance receipt.
- Immutable APK: https://celikom.com/releases/android/a1/24025702-809df622468a3b82f76464be1611d00341cb2da3242e2190d921bce85c32d6c6.apk
- Generic APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk
- Stable feed: https://celikom.com/updates/android/a1-stable.json
- Это один полный APK из 16 Yandex Music splits + CELIKOM module, не delta/patch. `UPDATE_EXISTING` не означает patch. Clean install на отдельном телефоне ещё не выполнен и остаётся ближайшим ручным тестом.

### Следующий кандидат A1-616 / 100.75 / 24025703

- Приватная сборка [owner run 53024375281](https://github.com/manufact-test/nomusic/actions/runs/53024375281), artifact ID `18354793189`, APK SHA-256 `4585de88448d7488f84c60183ee4380e8da4e93f453c59c22467243d1b27fbbd`, размер 72,691,750 bytes.
- `UPDATE_EXISTING` поверх 100.74 / 24025702; `first_install_authorized=false`, `product_release=false`. Это ещё не Stable и не публичная версия.
- План: после успешной чистой установки 100.74 отдельно согласовать и провести release/OTA 100.75 поверх 100.74.

## 3. Что именно должно получиться

Нужен **один самостоятельный APK-файл**, который содержит проверенные Yandex Music splits и CELIKOM-модуль вместе. Пользователь сайта не должен скачивать XAPK, split APK, архив, дополнительные файлы или отдельную Яндекс Музыку для сборки приложения.

Важно: `UPDATE_EXISTING` в provenance не означает delta/patch APK. Это режим проверки постоянной подписи для обновления существующей установки. Сборщик формирует один полный APK. В предыдущем плане A1-615 прямо зафиксировано, что этот же полный APK может быть установлен на чистое устройство; это нужно подтвердить реальной clean-install проверкой на текущем 100.75, а не менять build mode наугад.

**Не включать** `CELIKOM_A1_ALLOW_FRESH_INSTALL=1`, `CELIKOM_A1_FIRST_INSTALL_PRIVATE=1` и не менять `first_install_authorized` на true ради публичного Stable. Текущий A1-497 stable contract намеренно принимает `UPDATE_EXISTING` + `first_install_authorized=false` и отклоняет `FRESH_INSTALL_AUTHORIZED`. Старый специальный first-install режим был ограничен 100.13 / 24025641; не переносить его на текущий релиз и не использовать старую 100.13.

100.74 уже опубликована, поэтому теперь выполнить clean-install проверку именно на втором устройстве, где CELIKOM ещё не установлена: обычная установка, первый запуск, вход в Яндекс ID и базовая работа/воспроизведение. Официальную Яндекс Музыку не удалять. Основной телефон владельца не трогать и данные не очищать. Если чистая установка не проходит — остановиться и прислать точную ошибку; 100.75 пока не продвигать.

## 4. Как устроена кнопка сайта

Кнопка уже предусмотрена кодом и не должна переписываться без причины:

- `website/app/src/AndroidReleaseInfo.php` читает root-verified файлы из `/srv/celikom-releases/public/android-a1-stable`: `a1-stable.json`, `accepted.json`, immutable APK и `CELIKOM-Android-stable.apk`. Сверяются версия, package, signer, SHA, размер и совпадение inode generic/immutable APK.
- `website/app/src/CmsV10OwnerMotion.php` получает версию через `AndroidReleaseInfo`. До принятой публикации показывает disabled-текст «Скачать для Android — после публикации», после принятой публикации автоматически показывает версию и ссылку **«Скачать для Android»**.
- Кнопка ведёт на `/downloads/android/CELIKOM-Android-stable.apk`.
- Приложение использует тот же Stable feed `/updates/android/a1-stable.json`.

Следовательно, правильная задача — безопасно опубликовать один точный APK через существующий A1-497 protected/root flow. Не нужно вручную менять HTML или создавать отдельную ссылку, если live smoke подтвердит, что динамическая кнопка работает.

**Отдельная граница сайта:** в `docs/website/NEXT-CHAT.md` сайт описан как закрытый Floki-сайт. Проверь фактическую анонимную доступность `celikom.com/#install`. Эта Android-задача разрешает подготовить публичную Android-загрузку и Stable-файлы, но не разрешает молча снимать HTTP Basic, открывать всю CMS/сайт или обходить отдельные website production gates. Если сайт остаётся закрытым и поэтому обычный посетитель не может увидеть кнопку, сообщи владельцу об этом отдельном блокере и получи явное решение по публичному открытию сайта.

## 5. Состояние release pins

Для публикации A1-615 / 100.74 все необходимые pins были согласованно обновлены и проверены. Включая owner-stage JSON/workflow, release contract и tests, root-promotion workflow, promotion request на main и approval branch. Root consumer сохранил проверки exact package/signer/SHA/size/source, root HTTPS receipt, GitHub owner approval, `UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`.

Для следующего этапа A1-616 / 100.75 нужно заново сверить актуальный main и обновить только нужные release-only pins одним проходом. Не менять функциональный Android-код и не пересобирать 100.75, если уже имеющийся точный candidate artifact остаётся пригодным и все его проверки проходят.

Ожидаемая идентичность A1-616 для release-stage: run `53024375281`, attempt `1`, source commit `6faec8e0aa1e1a889f7db08f06a984bb1e473a9e`, artifact `celikom-a1-616-10075-24025703-update-existing-private-encrypted`, versionCode `24025703`, SHA `4585de88448d7488f84c60183ee4380e8da4e93f453c59c22467243d1b27fbbd`. Перед использованием перепроверь каждый факт в live GitHub; не полагайся только на этот документ.

Существующие правила root consumer для текущего формата сохранять: точный package и постоянный signer, source main, `UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`, distribution-only provenance, immutable APK, root-owned HTTPS receipt, реальное GitHub owner approval. Не ослаблять проверку, не доверять runner-created receipt и не собирать APK заново между approval и publication.

## 6. Следующие действия

1. Владелец устанавливает 100.74 с immutable/generic ссылки на отдельный телефон без CELIKOM. Проверяет первый запуск, вход в Яндекс ID и базовое воспроизведение.
2. Если clean install успешен — фиксируем результат в ledger и переходим к следующему этапу: 100.75 / 24025703 поверх 100.74. Перед OTA нужно убедиться, что точный A1-616 candidate artifact и его build provenance доступны; при необходимости повторно выполнить только transport verification, без пересборки.
3. Для выпуска 100.75 обновить release-only pins под точный candidate run/artifact/source/SHA, выполнить owner-stage, protected approval и root-only Floki promotion. Не публиковать до отдельного подтверждения владельца после проверки 100.74.
4. После 100.75 проверить Stable feed и встроенный Update Center на устройстве с 100.74: обнаружение, download, SHA/signature verification, подтверждение Android и обновление поверх без удаления данных.
5. Отдельно проверить live `celikom.com/#install` и анонимную доступность страницы. Сами APK и Stable feed уже проверены root publisher; сайт по предыдущим документам закрыт. Не снимать HTTP Basic и не открывать весь сайт без отдельного решения.
6. Обновить NEXT-CHAT, playbook, ledger и project status фактическими результатами clean-install и OTA. Не объявлять OTA/runtime PASS без физического теста.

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
