# CELIKOM Android A1 — CURRENT HANDOFF
Дата обновления: 12.12.2026

## Рабочая точка
- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android code commit: `7338068d10041ec41335fb59f55e3170ba008ebc`
- Documentation base HEAD before this update: `8b6bf1352fa850f94e61cc9324253d1d92be79f6`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN
- MAINLINE-1 не менять.

## Текущая задача — только статус текущей песни
В этой итерации Start / Stop / Original и аудиопуть НЕ менялись. Не проверять и не чинить их в рамках этой передачи.

Исправлена гонка между FileInfo prefetch и публикацией текущей песни в Yandex MediaSession:
- раньше prefetch мог стартовать до появления MediaSession metadata и сохранить `customerRevision=-1`;
- когда подписанный FileInfo grant успешно приходил позже, он не связывался с уже появившейся текущей песней;
- теперь на момент принятия grant код повторно читает текущий MediaSession snapshot;
- grant связывается только с тем же точным Track ID; если revision была известна при запросе, она обязана совпасть;
- чужой Track ID и устаревшая известная revision отклоняются;
- при точном совпадении текущий статус сразу переводится в `approved`, что скрывает повторные Suggest / Upload.

Изменены только:
- `NativeCurrentSong.java`
- `NativeOwnerControlPlane.java`
- адресные тесты `NativeCurrentSongTest.java`
- контракт CI для проверки этой связи.

## Проверки
- `NativeCurrentSongTest`: PASS, 78 cases.
- `android-a1-account-ui-security-contract`: PASS.
- `android-a1-native-renderer-observer-jvm`: PASS.
- A1 #170 read-only module compile: PASS.
- Полная Android module compilation в owner ARM workflow: PASS.
- Owner ARM13 workflow: завершён успешно только по ограниченному owner-test exception. Runtime verdict остаётся `NO_GO_MANUAL_OWNER_TEST`; это не подтверждение аудиоподмены и не продуктовый релиз.

## Приватная APK для проверки статуса на HONOR 50
- [Открыть приватный draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-5df0484d808ed85ca7fa)
- [Скачать APK](https://github.com/manufact-test/nomusic/releases/download/untagged-5df0484d808ed85ca7fa/CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk)
- Имя: `CELIKOM-A1-386-EXACT-PLAYER-STOP-FRESH-SOURCE-RESTORE-HONOR50-20261212.apk`
- Размер: 71,966,700 bytes
- SHA-256: `1f555eb04505a1d718efeae5d8c12ac148cb588b37cfd7dfefbc48b01b2dec36`
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- Install mode: `UPDATE_EXISTING` only. Uninstall / clear data / logout запрещены.
- Это приватная ручная тестовая сборка, не публикация. Аудио не тестировалось в CI.

## Что проверить владельцу
1. Установить APK поверх существующего CELIKOM, не удаляя приложение и не очищая данные.
2. В Яндекс Музыке включить песню, для которой CELIKOM-версия уже точно загружена и подмена ранее играла.
3. Открыть CELIKOM и проверить, что статус стал `approved` / «Версия песни CELIKOM доступна для подмены».
4. Убедиться, что Suggest и Upload для этой песни недоступны.
5. Если есть известная песня без версии, можно отдельно проверить, что для неё остаётся `none` и действуют обычные правила Suggest / Upload.

В этой проверке НЕ нажимать Start / Stop / Original, НЕ отправлять Suggest / Upload и НЕ загружать файлы. Эти функции в текущей итерации не менялись.

## Первое действие следующего чата
Дождаться результата проверки статуса на HONOR 50. Если статус всё ещё `none`, сверить фактическую идентичность Track ID текущей MediaSession и Track ID успешного FileInfo grant. Не начинать глобальную диагностику и не пересматривать MAINLINE-1.

## Постоянные ограничения
- Не менять MAINLINE-1 и frozen audio baseline.
- Не переписывать FileInfo/Cipher audio path и не создавать второй Player.
- Не менять backend, signer, package identity, оригинальный Яндекс, stable Android или Windows.
- Не удалять приложение, не очищать пользовательские данные, не force-stop Яндекс.
- Не создавать диагностические TXT.
- Не публиковать приложение и не отправлять его в Store/модерацию.
