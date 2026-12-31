# CELIKOM Android — сборка и передача приватной APK

## Текущая точка — 31.12.2026 (A1-616 / CELIKOM 100.75)

- **Последний публичный Stable:** A1-614 / CELIKOM **100.73 / versionCode 24025701**, PR [#193](https://github.com/manufact-test/nomusic/pull/193), merge commit `0322cddbca2a2d344b53ab10056ba5e26c46dada`; root publication [52973655076](https://github.com/manufact-test/nomusic/actions/runs/52973655076) SUCCESS. Stable feed: https://celikom.com/updates/android/a1-stable.json.
- **Последняя приватная APK:** A1-616 / CELIKOM **100.75 / versionCode 24025703**, PR [#196](https://github.com/manufact-test/nomusic/pull/196), merge commit `06c57225dc50fad0133e34f0974d49152cd9b660`; release-prep/source commit `6faec8e0aa1e1a889f7db08f06a984bb1e473a9e`; owner workflow [53024375281](https://github.com/manufact-test/nomusic/actions/runs/53024375281) SUCCESS.
- **APK передана владельцу:** `CELIKOM-A1-497-24025703-UPDATE-CENTER-OWNER-CANDIDATE.apk`, package `pro.celikom.yandex.nativeclonelab`, **72,691,750 bytes**, SHA-256 `4585de88448d7488f84c60183ee4380e8da4e93f453c59c22467243d1b27fbbd`. Только `UPDATE_EXISTING` поверх 100.74 / 24025702; `first_install_authorized=false`, `product_release=false`.
- **Encrypted transport:** artifact ID `18354793189`; CMS recipient certificate fingerprint `67:FE:81:C5:6F:AC:1C:1D:14:53:44:B6:9A:0E:3F:AF:90:05:CF:66:07:F4:E2:6C:A2:7D:59:26:C3:EE:FC:4F` matches owner P12; dummy CMS round-trip and final decrypt passed. Permanent APK signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `apksigner verify` v3 SUCCESS.
- **A1-562/A1-563:** runs [53024375218](https://github.com/manufact-test/nomusic/actions/runs/53024375218) and [53024375223](https://github.com/manufact-test/nomusic/actions/runs/53024375223) SUCCESS.
- **Server:** Floki deployment run `53022764862`; exact three Support PHP files from PR #196 deployed together, PHP lint/reload/API smoke PASS, no DB migrations. Rollback backup retained at `/root/celikom-a1-616-backup-06c57225dc50fad0133e34f0974d49152cd9b660`.
- **Runtime:** Redroid guest APEX infrastructure prevented automated native runtime test; physical HONOR 50 and two real support reports remain **NOT TESTED**. Owner will install 100.75 over 100.74 and send two reports for admin verification.
- **Публикация:** Stable/OTA/Store/site не публиковались. Public Stable remains 100.73. Не публиковать без отдельного прямого поручения.

## Быстрый порядок следующей приватной сборки

1. Дождаться прямого поручения владельца. Получить точный PR/commit, желаемую версию и фактически установленную базу. Диагностика или обсуждение сами по себе не разрешают сборку.
2. Обновить live `main` HEAD; проверить только порученный PR, base=`main`, точный head SHA, полный diff и все обязательные PR CI. Если всё соответствует задаче и CI зелёный — слить только этот PR штатно через GitHub Pull Request. Не переносить функциональный код прямыми коммитами, не делать force-push и не объединять соседние PR.
3. После merge заново проверить live `main`, merge commit и diff. Одним проходом сверить установленную базу, свободный versionCode, package, install mode, активные version guards и ожидаемые имена APK/artifact. Не угадывать номер и не считать последний Stable автоматически установленным.
4. Запустить обязательные source/JVM/Android compile проверки и A1-562/A1-563 для candidate commit. Owner workflow сам содержит основной exact-diff/source/JVM/JS/protected-scope validation; не дублировать тот же preflight без причины.
5. До сборки проверить CMS recipient certificate против доступного owner P12 и выполнить dummy encrypt/decrypt round-trip. CMS recipient key не является APK signer: постоянный owner signer не менять; приватный P12 и пароль не коммитить и не печатать в логах.
6. Для одной обычной приватной APK использовать `.github/workflows/android-a1-497-owner-private.yml` на `main`. Режим только `UPDATE_EXISTING`, `CELIKOM_A1_ALLOW_FRESH_INSTALL=0`, `CELIKOM_A1_FIRST_INSTALL_PRIVATE=0`. Запускать ровно один раз: commit marker `[build-only-a1-497]` **или** ручной `workflow_dispatch`; никогда оба. `[first-install-a1-497]` запрещён для обычного обновления.
7. Дождаться `validate-private-target-generators=SUCCESS` и `build-and-deliver=SUCCESS`, проверить один ожидаемый encrypted artifact. Расшифровать подходящим CMS recipient private key, сверить manifest/provenance size и SHA-256, `apksigner verify`, package, versionCode, постоянную подпись, базовую версию и `UPDATE_EXISTING`.
8. Передать владельцу только обычный устанавливаемый `.apk` и SHA-256, не ZIP/CMS. Build/signature PASS не равен физическому runtime PASS. Stable/OTA/Floki/Store — только по отдельному прямому поручению.
9. Обновить NEXT-CHAT и version ledger, записать реальные run/artifact IDs и результаты. После передачи остановиться и ждать следующего поручения.

**Скорость:** ориентир полного цикла 15–20 минут; штатный owner build ранее занимал около 8–9 минут. Это не повод пропускать проверки. До запуска одним проходом проверить версии, guards, базу, сертификат доставки и имена артефактов. Не исправлять ошибки по одной через серию повторных сборок.

## Архивная точка — 30.12.2026 (A1-604 / 100.66)

- A1-602 откатана; A1-603 объединена через PR [#183](https://github.com/manufact-test/nomusic/pull/183); A1-604 объединена через PR [#184](https://github.com/manufact-test/nomusic/pull/184).
- Собрана и передана владельцу одна обычная APK: **CELIKOM 100.66 / 24025694**.
- Установка предназначена только **поверх CELIKOM 100.65 / 24025693**, без удаления приложения и очистки данных; используется прежняя постоянная подпись.
- Owner workflow [#52791740508](https://github.com/manufact-test/nomusic/actions/runs/52791740508) — оба job SUCCESS; A1-562 [#52790441145](https://github.com/manufact-test/nomusic/actions/runs/52790441145) и A1-563 [#52790441198](https://github.com/manufact-test/nomusic/actions/runs/52790441198) — PASS.
- Физическая проверка на HONOR 50 ещё ожидается. Runtime-тест Redroid не выполнен из-за инфраструктурной ошибки APEX; фактический runtime PASS не заявляется.

## Как мы делаем APK

Единый обязательный пошаговый регламент находится в [`APK-RELEASE-PLAYBOOK.md`](APK-RELEASE-PLAYBOOK.md). Он является источником истины для merge PR, проверки version guards, одного owner workflow, CMS-расшифровки и передачи обычного APK. Не дублировать здесь технические команды и не создавать параллельный способ релиза.

Текущая контрольная точка, последний Stable/private APK и инструкции следующему чату находятся в [`NEXT-CHAT.md`](NEXT-CHAT.md). Перед каждой задачей перечитывать их с live `main`; старые разделы ниже — только история.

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

**Текущий следующий шаг:** приватная A1-615 / 100.74 передана владельцу. Открытых задач по этой сборке нет; Stable остаётся 100.73. Ждать следующего конкретного поручения владельца, не менять код и не запускать сборки самостоятельно.

## Основные документы

- [Первое сообщение следующему чату и текущая контрольная точка](NEXT-CHAT.md)
- [Обязательный пошаговый регламент приватного APK-релиза](APK-RELEASE-PLAYBOOK.md)
- [Журнал версий, SHA-256 и откатов](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md)
- [Текущая контрольная точка проекта](../project-status.md)
