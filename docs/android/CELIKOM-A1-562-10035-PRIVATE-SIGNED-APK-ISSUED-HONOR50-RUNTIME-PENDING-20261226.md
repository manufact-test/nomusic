> **SUPERSEDED:** этот документ описывает приватную 100.35 / 24025663. Актуальная сборка — 100.36 / 24025664 с late-first-read retry: `docs/android/CELIKOM-A1-562-10036-LATE-FIRST-READ-RETRY-PRIVATE-APK-ISSUED-HONOR50-RUNTIME-PENDING-20261226.md`. Не использовать старые инструкции как актуальный план.

# CELIKOM Android — A1-562 / 100.35 PRIVATE SIGNED APK READY; HONOR 50 RUNTIME PENDING

**26.12.2026. Считать этот документ актуальным первым.** A1-562 перешёл из разработки в ожидание устройства, но НЕ закрыт как функциональная runtime-исправность.

## 1. Версии и доставка

- **PUBLIC STABLE неизменна:** 100.31 / versionCode `24025659`. Не публиковать 100.35 в Stable/OTA/Floki и не запускать Environment approval.
- **Предыдущая приватная версия на HONOR 50:** 100.34 / `24025662`, подтверждена прежним TXT.
- **Новый OWNER-SIGNED private APK создан и доставлен в чат:** CELIKOM **100.35 / `24025663`**, режим UPDATE_EXISTING, один файл `CELIKOM-A1-497-24025663-UPDATE-CENTER-OWNER-CANDIDATE.apk`. В чате выдана прямая sandbox-ссылка на извлечённый файл `CELIKOM-100.35-24025663-private.apk`.
- **Подлинность:** 72,601,638 байт, SHA-256 `ac6301293dd6f82ae68242592463314ad72e25cc3d51670ad10c0eb0333d2c53`; AndroidManifest package `pro.celikom.yandex.nativeclonelab`, versionCode `24025663`, исходный vendor versionName `2025.10.4 #120.1gpr`. Persistent CELIKOM signer cert SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Локально сверены ZIP, APK, SHA-256, бинарный AndroidManifest и DER сертификат из META-INF/OWN-KEY.RSA.
- **Изготовление:** source/fix commit `624654e73256f350c0e172380f2622d635c43d2a`; private APK build commit `b977e029791f0e2fb89da8d5d9e878c4c3673e72`; затем CI-only version fix commit `4e1aad4e35d67c06351c86c16436e0527e66fca7` (не изменяет APK source).
- **GitHub Actions owner signed build:** [run 51862301546](https://github.com/manufact-test/nomusic/actions/runs/51862301546), оба jobs SUCCESS; private artifact ID `17878990357`. После версии исправлены устаревшие hardcoded env в CI; обе source/JVM проверки последнего commit SUCCESS: [51862529862](https://github.com/manufact-test/nomusic/actions/runs/51862529862), [51862529948](https://github.com/manufact-test/nomusic/actions/runs/51862529948). Предыдущие b977 source-only check failures были только из-за старого `24025662` в env, не из-за product-source тестов.

## 2. Что изменено

Только независимый read-only **ID-B**. На первом положительном чтении Exo DataSource A1-562 повторно проверяет live Start/Stop owner selected `Player/Engine/SLOT_B/PeriodID→Source`, точный `Source→Track/Wrapper/Album`, creator birth, source setter generation, связанную source factory/descriptor и **именно реально читаемый DataSource**. Независимым вторым доказательством публичного ID служит original signed Track ID из `A1530IdBSessionAudit.exactSignedOriginalTrackMetadata(track,album)`. При отсутствии setter/MediaItem путь допустим только при полном signed original ID proof; все mismatch/stale/prefetch/ambiguous/weak/unavailable `UNKNOWN`.

Изолированное доказательство проходит этап A1-513 `resolveExactCurrentSourceRead` и A1-512 `recordA1562SignedReadJoin`; старый FileInfo/MediaItem strict route не изменён и не подделывается. События:
- `A1_562_IDB_CURRENT_READ_A1513_PROOF`: `idb_complete=YES/NO`, `outcome`, `stage_status`, `setter_epoch`, `source_token`, `read_ds_token`, `holder_token`.
- `A1_562_IDB_CURRENT_READ_A1512_JOIN`: `outcome=EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK`, `idb_complete=YES`, `idb_id`, точные токены источника/трека/DS, `fileinfo_status=NOT_ASSERTED`.
- При последующем renderer ID-B A1-512 reporting может подхватить сохранённый join при повторной проверке current owner. `A1_561_FIRST_POSITIVE_READ_OWNER_JOIN` остаётся только наблюдением.

**Абсолютно не менять** ID-A, рабочий Track ID, подмену, GOLDEN/Exo/FileInfo production/Cipher, Start/Stop, My Wave, UI, статусы, Android OTA, Windows, extension, сайт, API, подписи, первую установку A1-514.

## 3. Следующее действие — только HONOR 50

Пользователь устанавливает выданный APK поверх 100.34 **без удаления/очистки данных**, включает «Мою волну», первой случайной песне даёт проиграть около 60 секунд, затем переключает ещё 10–15 песен и выгружает новый diagnostic TXT.

**При получении TXT** сначала проверить `WINDOW_BUILD_VERSION=V24025663`; затем для generation 1 первой реально читаемой песни связать `A1_561_...` с `A1_562_IDB_CURRENT_READ_A1513_PROOF` и `A1_562_IDB_CURRENT_READ_A1512_JOIN` по токенам настоящих объектов, source epoch и read DS, а не заголовкам/UI. Убедиться, что IDs соседей и prefetch не получили positive join; проверить старые ID-B точные совпадения, звук и Start/Stop. 24 A1-561 наблюдения не считать 24 песнями.

**До реального TXT не объявлять функциональное ID-B исправление подтверждённым.** Успешный APK/CI ≠ Runtime acceptance. Если первой песни нет в proof, найти точный отсутствующий оригинальный сигнал и оставить UNKNOWN, не делать ненадёжный fallback.

Никаких следующих сборок без фактов из нового TXT. Старый документ A1-562 100.34 — обоснование текущей реализации, а не ещё неисполненное ТЗ.
