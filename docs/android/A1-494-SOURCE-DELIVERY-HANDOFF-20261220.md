# A1-494 — единое исправление My Wave, 404 задержки и «Бонусы и друзья»

Нынешний владелец задач: A1-494. Исходная база: A1-493 NO-GO, `f01f4f2146e82557b66b845019a016a210d4872b`.
Защищённый GOLDEN A1-487: `f54cb32711ae50d95a9e7706f433f9d68b318bf5`; сохранённая рабочая версия A1-491: `07544c3df993e0ed7f02bf7a690a422f62880fd7`.

## Точные изменения
1. В `NativeWindowSongPresence` восстановлены конкретные фрагменты GOLDEN для подтверждённого `NOT_INDEXED`, проверка текущего Yandex ID, кэш и корректная очистка при refresh. Проверка метаданных по изданиям, статусам APPROVED/PENDING, Stop/Start и собственно аудио не изменялась. Предположительный Yandex ID используется только для старого **status-only** запроса, не для подмены аудио.
2. Android `NativeCelikomWebPanel` вызывает `NativeWindowSongPresence.resolveMetadata` вместо `resolveMetadataBatched`, не выполняя лишний HTTP404; backend Floki не трогали.
3. «Бонусы и друзья» отображаются плоским контентом (в одном открываемом разделе) по существующему extension. Данные берутся из auth GET rewards/referrals. Убраны лишние текстовые предупреждения об оплате, сохранены подтверждённые серверные данные, а друзья и общий % показаны только если сервер их отдаёт.

## Проверка и выпуск
- Сначала ветка A1-494 validation и prebuild/rollback CI.
- Только затем ровно одна owner-private signed APK `24025619`, сертификат SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`.
- На HONOR 50: отсутствующая песня в «Моей волне» — две рабочие CTA при Старт/Стоп, APPROVED/pending — без ложных CTA; первые треки без лишнего 404, две «Крылья» отдельно; бонусы с фактическими числами и без вложенных блоков.
- Журнал `CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`. Build SHA/CI/artifact/APK SHA заполнять только по факту.

## CI перед единственной сборкой
- Commit исходников и тестов: `600b8b56ec298068865eeffb584c28b481955a6c`.
- Validation run [50649179286](https://github.com/manufact-test/nomusic/actions/runs/50649179286) — **success**.
- Private prebuild validation run [50649179340](https://github.com/manufact-test/nomusic/actions/runs/50649179340) — **success**, APK build step на этом запуске был skipped (как и требовалось).
- Следующий commit только фиксирует разрешение на **одну** подписанную candidate APK 24025619; исходники уже прошли gates. Не считать телефонный acceptance пройденным.


## Результат единственной подписанной сборки 24025619

- **PASS:** https://github.com/manufact-test/nomusic/actions/runs/50649268165/artifacts/17375636778
- Скомпилированный APK `CELIKOM-A1-494-24025619-RESTORE-WAVE-SPEED-BENEFITS-OWNER-CANDIDATE.apk`: 72 089 638 bytes, SHA256 `02c99cd3ffcfea4829ef07db35c137a424c9a207c204c94841a24c1590f9b336`.
- CI: A1-494 validation `50649179286` PASS; private prebuild `50649179340` PASS; owner signed release `50649268165` PASS.
- Подпись совпала с владельцем: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; Android v3 signature; update without deleting user data.
- **Не GO на телефоне до фактического тестирования.** Проверить в режиме Старт/Стоп отсутствующую песню «Моей волны» и обе кнопки; первый трек без 404, разные «Крылья» не перепутать; «Бонусы и друзья» полностью раскрывается, без выдуманного текста об оплате.
- В ZIP находится ровно одна APK; локальный SHA256 скачанной APK сверен с BUILD-PROVENANCE.json и SHA256SUMS.txt.
