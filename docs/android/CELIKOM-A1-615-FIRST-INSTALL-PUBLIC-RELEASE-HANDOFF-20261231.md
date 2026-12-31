# CELIKOM A1-615 — 100.74 standalone APK: first-install and Stable release

**Дата:** 31.12.2026  
**Состояние:** подготовка релизного процесса; публичная публикация НЕ выполнена.

## Цель

Подготовить одну самостоятельную Android APK для публичной кнопки сайта:

- внутри объединены все 16 проверенных Yandex Music XAPK splits и CELIKOM LSPatch module;
- один обычный файл `.apk`, без XAPK, split APK, второго установщика или ручной сборки;
- основа — последняя CELIKOM **100.74 / versionCode 24025702 / A1-615**;
- все диагностические изменения A1-615 сохраняются, ничего не вырезать;
- Yandex Music внутри — закреплённый источник `2025.10.4 #120.1gpr`;
- постоянная owner APK-подпись остаётся `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

Публичная стабильная версия пока **100.73 / 24025701**. Постоянная ссылка сайта остаётся:
`https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`  
Stable feed: `https://celikom.com/updates/android/a1-stable.json`.

## Исходная A1-615 сборка

A1-615 source PR [#194](https://github.com/manufact-test/nomusic/pull/194), head `2f52edb576b6bc48b7ebdda5a6a387427f5d7b56`, merged to main. Текущий код содержит пассивные source-origin diagnostics; они обязательны и остаются в публичном пакете.

Уже существует приватная A1-615 сборка в режиме UPDATE_EXISTING:

- workflow [52988068719](https://github.com/manufact-test/nomusic/actions/runs/52988068719) SUCCESS;
- artifact ID `18339757442`;
- APK `CELIKOM-A1-497-24025702-UPDATE-CENTER-OWNER-CANDIDATE.apk`;
- размер 72 687 654 bytes;
- SHA-256 `809df622468a3b82f76464be1611d00341cb2da3242e2190d921bce85c32d6c6`;
- signer — постоянный owner signer.

Эта сборка подтверждает упаковку в один APK и подпись, но её provenance говорит `UPDATE_EXISTING`. Она **не является подтверждением чистой первой установки**. Сборка не была публично опубликована.

## Исторический риск первой установки

Старая попытка A1-514 на CELIKOM 100.13 / 24025641 устанавливалась как один APK, но на чистом устройстве приложение падало после принятия условий Яндекса. Не возвращаться к 100.13 и не считать старую попытку рабочей. Новая проверка должна использовать актуальный 100.74 / 24025702 с A1-615 diagnostics.

## Что подготовлено в release branch

Ветка: `feature/android-a1-615-first-install-stable-20261231`.

- first-install guard ограничен текущим `24025702`, веткой `main`, build-only и явным commit marker `[first-install-a1-497]`;
- для clean-install build используется `FRESH_INSTALL_AUTHORIZED`, без предположения о ранее установленной подписи;
- бинарный APK сохраняет единое стандартное имя `CELIKOM-A1-497-24025702-UPDATE-CENTER-OWNER-CANDIDATE.apk`: это один полный APK, пригодный для новой установки; тот же постоянный signer сохраняет возможность последующих обновлений;
- encrypted Actions artifact: `celikom-a1-615-10074-24025702-first-install-private-encrypted`;
- owner-stage и root release contract принимают FRESH_INSTALL только при одновременном `first_install_authorized=true`; обычный UPDATE_EXISTING путь остаётся отдельным и требует `first_install_authorized=false`;
- plaintext APK не загружается в публичный GitHub artifact; он попадает только в закрытый Floki intake. В Actions artifact передаётся CMS и metadata.

## Обязательный порядок

1. Проверить PR и все CI на release branch. Слить только эту задачу в `main`.
2. После merge выполнить один release-prep commit в `main` с маркером `[first-install-a1-497]` и затронутым owner-workflow path. Это запускает один owner workflow: полный validation, затем одна first-install сборка.
3. Проверить `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`, точный source SHA, A1-562/A1-563 SUCCESS, один encrypted artifact, SHA/size/provenance и постоянную APK-подпись. Если build SKIPPED или failed — APK не готова.
4. Перед публикацией провести реальную чистую установку на Android-устройстве, где CELIKOM ещё не установлен. Официальный Yandex Music не удалять. Установить один APK, открыть CELIKOM, принять условия Яндекса, войти в Yandex ID и убедиться, что приложение доходит до рабочего главного экрана и не падает. Это ключевой повторный тест старого A1-514 риска. Не считать CI build/signature gate заменой этого теста.
5. Если чистая установка и первый вход прошли, запустить owner-stage на точном build run. Он проверяет зашифрованный artifact, source commit, APK SHA, размер, signer и metadata; он ничего не публикует.
6. Синхронизировать `.github/release/android-a1-497-promotion-request.json` на `main` и `feature/android-main-update-center-20261220`: `version_code=24025702`, точный APK SHA, build run, verify run и source commit должны совпасть.
7. Запустить protected promotion. Владелец вручную подтверждает единственный production deployment через GitHub `Review deployments → Approve and deploy`.
8. Root promotion публикует те же самые подписанные байты без пересборки. После него проверить публичные HTTPS feed, immutable APK и постоянный `CELIKOM-Android-stable.apk`; SHA/size/version должны совпасть. Проверить, что сайт показывает 100.74 и кнопка ведёт на постоянную ссылку.
9. Только после подтверждённой публикации считать релиз завершённым и обновить NEXT-CHAT и ledger. При ошибке root publication сохранить закрытый intake для безопасного повтора; не пересобирать APK.

## Границы

- Не удалять диагностические классы A1-615 и не уменьшать объём диагностики.
- Не менять Yandex source version, аудио, декодер, ID-A/ID-B, UI, backend, API, POST/Upload, Windows или расширение.
- Не публиковать до фактической чистой установки и первого входа.
- Build/signature/CI PASS не равен runtime PASS. HONOR 50 STOP/Start/audio acceptance — отдельный статус, не выдумывать его.
