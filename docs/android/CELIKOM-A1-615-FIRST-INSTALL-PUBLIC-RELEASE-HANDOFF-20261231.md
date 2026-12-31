# CELIKOM A1-615 — 100.74 standalone APK: first-install acceptance and Stable release

**Дата:** 31.12.2026  
**Состояние:** подготовка публичного релиза; публикация НЕ выполнена.

## Цель

Разместить на сайте одну самостоятельную Android APK:

- внутри объединены все 16 проверенных Yandex Music XAPK splits и CELIKOM LSPatch module;
- один обычный файл `.apk`, без XAPK, split APK, второго установщика или ручной сборки;
- основа — последняя CELIKOM **100.74 / versionCode 24025702 / A1-615**;
- все диагностические изменения A1-615 сохраняются, ничего не вырезать;
- Yandex Music внутри — закреплённый источник `2025-10-4-120-1gpr`;
- постоянная owner APK-подпись остаётся `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

Публичная стабильная версия пока **100.73 / 24025701**. Постоянная ссылка сайта:
`https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`  
Stable feed: `https://celikom.com/updates/android/a1-stable.json`.

## Точный APK, который нужно использовать

A1-615 source PR [#194](https://github.com/manufact-test/nomusic/pull/194), head `2f52edb576b6bc48b7ebdda5a6a387427f5d7b56`, merged to main. В текущем коде находятся пассивные source-origin diagnostics; они обязательны и остаются в публичном пакете.

Уже собрана и передана владельцу одна полная APK A1-615:

- owner workflow [52988068719](https://github.com/manufact-test/nomusic/actions/runs/52988068719) SUCCESS;
- encrypted artifact ID `18339757442`;
- artifact `celikom-a1-615-10074-24025702-update-existing-private-encrypted`;
- APK `CELIKOM-A1-497-24025702-UPDATE-CENTER-OWNER-CANDIDATE.apk`;
- размер 72 687 654 bytes;
- SHA-256 `809df622468a3b82f76464be1611d00341cb2da3242e2190d921bce85c32d6c6`;
- постоянный owner signer подтверждён.

Build provenance говорит `UPDATE_EXISTING`, но это **не patch и не неполный пакет**: builder подтверждает `single_apk_achieved=true` и все 16 проверенных Yandex splits, объединённых в один подписанный APK с CELIKOM module. Режим UPDATE_EXISTING описывает целевой сценарий/проверку установленной подписи, а не состав APK. Тот же полный APK можно установить на чистое устройство. Чтобы не пересобирать 100.74 с тем же versionCode и не рисковать получить другой SHA, нужно использовать именно эти уже проверенные байты.

## Исторический риск первой установки

Старая попытка A1-514 на CELIKOM 100.13 / 24025641 падала после принятия условий Яндекса. Не возвращаться к 100.13. Обязательно повторить чистую установку и первый вход на актуальной 100.74.

Для этого релиза не нужен отдельный `FRESH_INSTALL_AUTHORIZED` rebuild: он не меняет бинарный состав APK, только provenance/authorization mode. Публичный pipeline сохраняет штатный `UPDATE_EXISTING` контракт; clean-install подтверждается реальным тестом того же полного APK на чистом устройстве.

## Что подготовлено в release branch

Ветка: `feature/android-a1-615-first-install-stable-20261231`.

- owner-stage и root workflow переведены с предыдущего A1-614 / 100.73 artifact на точный существующий A1-615 / 100.74 artifact;
- release contract строго фиксирует versionCode `24025702`, release ID `A1-615`, install provenance `UPDATE_EXISTING`, base `100.73 / 24025701` и `first_install_authorized=false`;
- root publisher сохраняет прежний постоянный signer и стандартное имя APK;
- функциональный Android builder и A1-615 source не меняются; новая APK-сборка не требуется;
- сайт уже использует динамический Stable feed и постоянный generic URL; после root promotion ссылка автоматически начнёт отдавать 100.74.

## Обязательный порядок

1. Проверить PR [#195](https://github.com/manufact-test/nomusic/pull/195) и все CI. Слить только эту release-infrastructure задачу в `main`.
2. **До публикации** проверить существующий APK `CELIKOM-A1-497-24025702-UPDATE-CENTER-OWNER-CANDIDATE.apk` на чистом Android-устройстве, где CELIKOM ещё не установлен. Не удалять CELIKOM с основного телефона владельца. Официальный Yandex Music не удалять. Установить один APK, открыть CELIKOM, принять условия Яндекса, войти в Yandex ID и убедиться, что приложение доходит до рабочего главного экрана и не падает. Это ключевой повторный тест старого A1-514 риска.
3. Если чистая установка и первый вход прошли, обновить `.github/release/android-a1-497-owner-stage.json` точными данными уже существующего run `52988068719`, attempt, source commit, APK SHA и versionCode `24025702`. Запустить owner-stage; он проверяет encrypted artifact и build provenance, но ничего не публикует.
4. Синхронизировать `.github/release/android-a1-497-promotion-request.json` на `main` и `feature/android-main-update-center-20261220`: `version_code=24025702`, APK SHA, build run `52988068719`, verify run owner-stage и source commit должны совпасть.
5. Запустить protected promotion. Владелец вручную подтверждает единственный production deployment через GitHub `Review deployments → Approve and deploy`.
6. Root promotion публикует **те же самые подписанные байты без пересборки**. После него проверить публичные HTTPS feed, immutable APK и постоянный `CELIKOM-Android-stable.apk`; SHA/size/version должны совпасть. Проверить, что сайт показывает 100.74 и кнопка ведёт на постоянную ссылку.
7. Только после подтверждённой публикации считать релиз завершённым и обновить NEXT-CHAT и ledger. При ошибке root publication сохранить закрытый intake для безопасного повтора; не пересобирать APK.

## Границы

- Не удалять диагностические классы A1-615 и не уменьшать объём диагностики.
- Не менять Yandex source version, аудио, декодер, ID-A/ID-B, UI, backend, API, POST/Upload, Windows или расширение.
- Не публиковать до фактической чистой установки и первого входа.
- Build/signature/CI PASS не равен runtime PASS. HONOR 50 STOP/Start/audio acceptance — отдельный статус, не выдумывать его.
