# CELIKOM Android — сборка и передача приватной APK

## Текущая точка — 31.12.2026 (A1-613 / CELIKOM 100.72)

- PR [#190](https://github.com/manufact-test/nomusic/pull/190) объединён в `main`; source/merge commit `300a6f3102067a2c0c58bae736c0cbb83b24f554`.
- Выпущен **CELIKOM 100.72 / versionCode 24025700**, package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING` поверх 100.71 / 24025699. Постоянная owner-подпись сохранена.
- Owner build [52949640641](https://github.com/manufact-test/nomusic/actions/runs/52949640641) SUCCESS; независимая проверка [52951009636](https://github.com/manufact-test/nomusic/actions/runs/52951009636) SUCCESS; protected approval [52951091398](https://github.com/manufact-test/nomusic/actions/runs/52951091398) SUCCESS; root Stable publication [52954196262](https://github.com/manufact-test/nomusic/actions/runs/52954196262) SUCCESS.
- APK SHA-256 `48df59894f42d8a087cc91b61bb3f0d81e89b3065d3dda0bdcd46646b22af93f`, size 72 683 558 bytes; owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Stable OTA опубликована: https://celikom.com/updates/android/a1-stable.json. Установка только через CELIKOM → Обновления; не удалять приложение и не очищать данные.
- **Физический runtime STOP/Start на HONOR 50 ещё не подтверждён.** Build/signature/HTTPS PASS не считать device acceptance.
- После release документационные коммиты вызвали owner validation [52954641195](https://github.com/manufact-test/nomusic/actions/runs/52954641195) SUCCESS с `build-and-deliver=SKIPPED`, и A1-563 [52954616353](https://github.com/manufact-test/nomusic/actions/runs/52954616353) SUCCESS. Новая APK не собиралась.
- Для следующих задач использовать текущий `docs/android/NEXT-CHAT.md` и `APK-RELEASE-PLAYBOOK.md`; перед каждой задачей обновлять live `main` HEAD и уточнять фактически установленную у владельца версию.

## Быстрый порядок следующей приватной сборки

1. `main` — единственная каноническая производственная линия. Функциональную задачу готовим в конкретном PR с base=`main`; перед merge проверяем полный diff и все обязательные CI, затем сливаем только этот PR в `main`. Не переносим функциональный код прямыми коммитами в main и не объединяем соседние PR.
2. Исправляем только согласованную задачу. Не меняем аудиоядро, ID-A/ID-B, сервер и другие части без отдельной необходимости и разрешения.
3. До сборки должны пройти нужные source/JVM/Android compile проверки, A1-562, A1-563 и полный prebuild/diff gate. Защитные проверки не отключаем и не обходим.
4. Для приватной APK используем workflow `.github/workflows/android-a1-497-owner-private.yml` на `main`. После успешных проверок запускаем его штатным commit marker `[build-only-a1-497]`. Маркер первой установки `[first-install-a1-497]` не используем.
5. В workflow должны успешно завершиться оба обязательных этапа: `validate-private-target-generators` и `build-and-deliver`. Режим сборки — только `UPDATE_EXISTING`, с прежней постоянной подписью CELIKOM. Новая версия должна иметь корректный увеличенный versionCode; его меняют согласованно во всех связанных проверках и ограничителях, а не в одном месте.
6. Workflow собирает один подписанный APK, проверяет подпись, package, версию, signer и режим обновления, затем формирует provenance и контрольные SHA-256.
7. GitHub Actions artifact в текущей конфигурации — ZIP с **зашифрованным CMS-файлом**, а не готовая APK. ZIP/CMS нельзя отправлять владельцу как установочный файл. Зашифрованный файл расшифровывается локально подходящим ключом; после этого сверяются SHA-256 и размер из manifest, а владельцу передаётся непосредственно обычный файл `.apk`.
8. Закрытый транспортный ключ не является ключом подписи APK. После сверки SHA-256 временный recipient private key удаляется; постоянный owner signer и его подпись APK не меняются. Закрытые ключи не загружаются в GitHub и не отправляются владельцу.
9. Владелец устанавливает APK поверх текущей версии без удаления приложения/данных и проверяет её на устройстве. Успешная сборка и подпись сами по себе не означают, что работа на телефоне принята.

## Архивная точка — 30.12.2026 (A1-604 / 100.66)

- A1-602 откатана; A1-603 объединена через PR [#183](https://github.com/manufact-test/nomusic/pull/183); A1-604 объединена через PR [#184](https://github.com/manufact-test/nomusic/pull/184).
- Собрана и передана владельцу одна обычная APK: **CELIKOM 100.66 / 24025694**.
- Установка предназначена только **поверх CELIKOM 100.65 / 24025693**, без удаления приложения и очистки данных; используется прежняя постоянная подпись.
- Owner workflow [#52791740508](https://github.com/manufact-test/nomusic/actions/runs/52791740508) — оба job SUCCESS; A1-562 [#52790441145](https://github.com/manufact-test/nomusic/actions/runs/52790441145) и A1-563 [#52790441198](https://github.com/manufact-test/nomusic/actions/runs/52790441198) — PASS.
- Физическая проверка на HONOR 50 ещё ожидается. Runtime-тест Redroid не выполнен из-за инфраструктурной ошибки APEX; фактический runtime PASS не заявляется.

## Как мы делаем APK

1. `main` — единственная каноническая производственная линия. Функциональную задачу готовим в конкретном PR с base=`main`; перед merge проверяем полный diff и все обязательные CI, затем сливаем только этот PR в `main`. Не переносим функциональный код прямыми коммитами в main и не объединяем соседние PR.
2. Исправляем только согласованную задачу. Не меняем аудиоядро, ID-A/ID-B, сервер и другие части без отдельной необходимости и разрешения.
3. До сборки должны пройти нужные source/JVM/Android compile проверки, A1-562, A1-563 и полный prebuild/diff gate. Защитные проверки не отключаем и не обходим.
4. Для приватной APK используем workflow `.github/workflows/android-a1-497-owner-private.yml` на `main`. После успешных проверок запускаем его штатным commit marker `[build-only-a1-497]`. Маркер первой установки `[first-install-a1-497]` не используем.
5. В workflow должны успешно завершиться оба обязательных этапа: `validate-private-target-generators` и `build-and-deliver`. Режим сборки — только `UPDATE_EXISTING`, с прежней постоянной подписью CELIKOM. Новая версия должна иметь корректный увеличенный versionCode; его меняют согласованно во всех связанных проверках и ограничителях, а не в одном месте.
6. Workflow собирает один подписанный APK, проверяет подпись, package, версию, signer и режим обновления, затем формирует provenance и контрольные SHA-256.
7. GitHub Actions artifact в текущей конфигурации — ZIP с **зашифрованным CMS-файлом**, а не готовая APK. ZIP/CMS нельзя отправлять владельцу как установочный файл. Зашифрованный файл расшифровывается локально подходящим ключом; после этого сверяются SHA-256 и размер из manifest, а владельцу передаётся непосредственно обычный файл `.apk`.
8. Для A1-603 и A1-604 при прямой передаче использовался одноразовый транспортный сертификат CMS. Его закрытый ключ создавался и хранился только локально для расшифровки артефакта; он **не является ключом подписи APK**. После сверки SHA-256 стандартный публичный сертификат workflow восстановлен, временный закрытый ключ удалён. Постоянный owner signer и его подпись APK не менялись. Закрытый транспортный ключ не загружался в GitHub и не отправлялся владельцу.
9. Владелец устанавливает APK поверх текущей версии без удаления приложения/данных и проверяет её на устройстве. Успешная сборка и подпись сами по себе не означают, что работа на телефоне принята.

## Что нельзя делать без отдельного разрешения

- Не собирать новую APK до диагностики или нового поручения владельца.
- Не использовать first-install режим и не менять постоянную подпись.
- Не отправлять ZIP или `.apk.cms` вместо устанавливаемой APK.
- Не публиковать Stable/OTA/Floki/Store и не менять публичную версию.
- Не объявлять runtime PASS до проверки владельцем на реальном устройстве.

## Результат A1-604

| Параметр | Значение |
|---|---|
| Версия CELIKOM | 100.66 |
| versionCode | 24025694 |
| База обновления | 100.65 / 24025693 |
| Режим | UPDATE_EXISTING |
| Package | `pro.celikom.yandex.nativeclonelab` |
| APK | `CELIKOM-10066-24025694.apk` |
| Размер | 72 671 270 байт |
| SHA-256 | `4728f9a8d563480893487e7517f97a82cc308125e2faddb2aaf0b0af59c59ed5` |
| Owner signer SHA-256 | `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` |
| Owner workflow | [#52791740508](https://github.com/manufact-test/nomusic/actions/runs/52791740508) — SUCCESS |
| A1-562 / A1-563 | [#52790441145](https://github.com/manufact-test/nomusic/actions/runs/52790441145) / [#52790441198](https://github.com/manufact-test/nomusic/actions/runs/52790441198) — PASS |
| Зашифрованный Actions artifact | ID `18259425812`; CMS расшифрован локально, SHA и размер совпали с manifest |

**Runtime:** APK собрана и подпись подтверждена; физическая проверка на HONOR 50 ожидается. В provenance `native_runtime_tested=false`, Redroid startup gate не прошёл из-за инфраструктурной ошибки APEX. Stable/OTA/Floki/Store не менялись.

**Следующий шаг:** владелец устанавливает APK поверх 100.65 без удаления приложения и очистки данных, проверяет A1-604 и A1-603 на HONOR 50 и при необходимости присылает свежий TXT.

## Результат A1-603

| Параметр | Значение |
|---|---|
| Версия CELIKOM | 100.65 |
| versionCode | 24025693 |
| База обновления | 100.64 / 24025692 |
| Режим | UPDATE_EXISTING |
| Package | `pro.celikom.yandex.nativeclonelab` |
| APK | `CELIKOM-10065-24025693.apk` |
| Размер | 72 671 270 байт |
| SHA-256 | `227d4519e145188e1410b42cdbe2fa3ba631a466c8a31bf9c5bf4d7e4c27d6b0` |
| Owner signer SHA-256 | `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` |
| Owner workflow | [#52772441338](https://github.com/manufact-test/nomusic/actions/runs/52772441338) — SUCCESS |
| A1-562 / A1-563 | [#52772441344](https://github.com/manufact-test/nomusic/actions/runs/52772441344) / [#52772441262](https://github.com/manufact-test/nomusic/actions/runs/52772441262) — PASS |

**Текущий следующий шаг:** ждать от владельца результат ручной проверки CELIKOM 100.66 на HONOR 50 или диагностический TXT. До этого — без изменений кода и новой сборки.

## Основные документы

- [Текущая передача A1-603](CELIKOM-A1-603-OWNER-CORRECTED-UI-PLAYBACK-HANDOFF-20261230.md)
- [Журнал версий и откатов](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md)
- [Первое сообщение следующему чату](NEXT-CHAT.md)
