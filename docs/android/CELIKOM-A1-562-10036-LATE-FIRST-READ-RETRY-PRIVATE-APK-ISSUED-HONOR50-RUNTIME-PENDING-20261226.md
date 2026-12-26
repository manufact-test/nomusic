> **SUPERSEDED AS THE CURRENT NEXT STEP (26.12.2026).** This file records the 100.36 build and the pre-diagnostic test plan. The user has now supplied the 100.36 HONOR 50 diagnostic. Do not repeat the 100.36 install/test. The current analysis and executable task for private 100.37 are in CELIKOM-A1-562-10036-DIAGNOSTIC-ANALYSIS-AND-10037-PRIVATE-APK-TASK-20261226.md.

# HISTORICAL — CELIKOM Android — A1-562 / 100.36 PRIVATE APK ISSUED; PRE-DIAGNOSTIC HANDOFF

**ИСТОРИЧЕСКАЯ ЗАПИСЬ.** Этот документ фиксирует сборку 100.36 и план до получения HONOR 50 TXT. Диагностика уже получена; текущий разбор и новое ТЗ находятся в CELIKOM-A1-562-10036-DIAGNOSTIC-ANALYSIS-AND-10037-PRIVATE-APK-TASK-20261226.md.

## 1. Диагностика 100.35: установленная причина

Файл пользователя: `CELIKOM-A1-Diagnostics-1798277365256.txt`. В нём `WINDOW_BUILD_VERSION=V24025663`.

Первая песня — **«с кем бы я ни уснул» / playingtheangel**, оригинальный ID **123200312**.

- Первое положительное чтение: `observed_at_ms=1074146281`; Source `FC8E157`, Track `D7AA444`, Album `BDCD92D`, реальный DataSource `736DBE2`, owner holder `83B3775`, setter epoch `1`. На первом чтении creator ID ещё UNKNOWN / `TRACK_FLOW_NOT_OBSERVED`.
- Позже, около **10,606 мс** после первого чтения, A1-513 получил оригинальный signed Track ID `123200312`. Совпали тот же Source, Track, Album и тот же DataSource `736DBE2`; A1-513 доказал точные подписанные исходные метаданные, а A1-512 выдал `idb_confirmed=YES`.
- Между этими событиями встречалось чтение с другим DataSource `B670E79`; оно не является исходным DataSource первого положительного чтения и не должно использоваться для переноса ID. Важен только первоначальный `736DBE2`, который позже снова совпал в точном A1-513 proof.

**Причина:** система выбирает правильный первый источник и реально читает его, но оригинальный ID Track становится доступен позже. Существовавшая проверка выполнялась только в момент первого чтения и не переносила позднее доказательство назад на исходный read.

## 2. Что добавлено в A1-562 / 100.36

Только изолированный read-only ID-B:

- При первом положительном Source/DataSource read, если signed creator ID ещё неизвестен, сохраняется ограниченная pending-запись: слабые ссылки на точные Source, Wrapper, Track, Album, реальный DataSource и owner holder, setter epoch, ID setter при наличии, timestamp и краткая read evidence.
- TTL pending-записи — 30 секунд; максимум 16 записей. Дедупликация по Source + setter epoch. Другой DataSource для того же Source/epoch не заменяет первую запись.
- Следующий точный renderer callback служит только сигналом повторной проверки. Late retry разрешён лишь когда появился публичный ID из оригинального signed Track и совпали те же объекты Source/Wrapper/Track/Album/DataSource/holder/epoch.
- До и после проверки делается независимый live owner snapshot. При изменении owner/Period/SLOT_B, конфликте ID, несовпадении DataSource, истечении TTL или неполных signed metadata результат остаётся UNKNOWN/REJECTED.
- MediaItem, FileInfo-кандидат, MediaSession title и соседняя песня не являются источником ID для late proof.
- A1-512 join создаётся до публикации текущего renderer join, чтобы тот же callback мог потребить подтверждение.

Новые диагностические события:
- `A1_562_IDB_CURRENT_READ_PENDING` — `status=STORED`, причина и токены первого чтения.
- `A1_562_IDB_CURRENT_READ_A1513_LATE_PROOF` — `proof_phase=LATE_CURRENT_RENDERER_READ`, `idb_complete=YES/NO`, оригинальный ID и исходные токены.
- `A1_562_IDB_CURRENT_READ_A1512_JOIN` — точный A1-512 join, `fileinfo_status=NOT_ASSERTED`.

Существующий строгий A1-513 FileInfo/MediaItem путь не ослаблялся. ID-A, аудиоядро, GOLDEN/Exo/PCM/Cipher, Start/Stop, My Wave, UI, статусы, OTA, Floki, Windows, extension, backend и первая установка не менялись.

## 3. Приватная сборка и проверка

- **PUBLIC STABLE неизменна:** 100.31 / versionCode `24025659`. Публичный релиз, Stable/OTA/Floki deployment не выполнялись.
- **PRIVATE:** CELIKOM **100.36 / versionCode `24025664`**, режим `UPDATE_EXISTING` поверх 100.35.
- Файл, переданный в текущем чате: `CELIKOM-100.36-24025664-private.apk`. Внутреннее имя APK: `CELIKOM-A1-497-24025664-UPDATE-CENTER-OWNER-CANDIDATE.apk`.
- Размер: **72,601,638 bytes**. SHA-256: `584c52c1334d0c3895215ee38c0445a240350ef677c7ff17e202d0ceb96ad20b`.
- Android package: `pro.celikom.yandex.nativeclonelab`; versionCode `24025664`; vendor versionName `2025.10.4 #120.1gpr`.
- CELIKOM owner signer certificate SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Build pipeline `apksigner` verification passed; locally extracted certificate fingerprint matches; APK SHA-256 совпал с `SHA256SUMS.txt`.
- Build: [GitHub Actions run 51931509701](https://github.com/manufact-test/nomusic/actions/runs/51931509701) — SUCCESS; artifact ID `17905309022`. APK build source commit `9f20f9c14c29c4bf0eba6fc17e66247f7a9d8b01`.
- Source-only tests [run 51931509754](https://github.com/manufact-test/nomusic/actions/runs/51931509754) — SUCCESS, включая A1-513/A1-530 JVM regressions и frozen audio/source checks. В NAV48 fixture теста слабых ссылок удерживаются все 16 тестовых объектов; assertion не ослаблялся, product logic не менялась.
- A1-511 source-only workflow имел устаревший env `24025663`; он исправлен на `24025664` в commit `e49d8ff0bf499aa6f821ae84af5a8ce51c029fe7`. Повторный run `51932496570` — проверить его итог перед следующей работой.

**Ограничение:** в `BUILD-PROVENANCE.json` указано `audio_tested=false`, `native_runtime_tested=false`, `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`, `product_release=false`. Это private install candidate, а не runtime acceptance. Реальное подтверждение — только диагностика HONOR 50.

## 4. Следующее действие — HONOR 50

1. Установить APK 100.36 поверх текущей приватной 100.35. **Не удалять приложение и не очищать данные.**
2. Запустить «Мою волну». Первую случайную песню прослушать около 60 секунд.
3. Переключить ещё 10–15 треков и выгрузить новый полный diagnostic TXT.

Проверить:
- `WINDOW_BUILD_VERSION=V24025664`.
- Для первой песни должен быть либо immediate A1-562 proof, либо `A1_562_IDB_CURRENT_READ_PENDING status=STORED`, а затем `A1_562_IDB_CURRENT_READ_A1513_LATE_PROOF` с `proof_phase=LATE_CURRENT_RENDERER_READ`.
- В late proof должны совпасть Source, Track, Album, original DataSource, holder, setter epoch и `first_read_at_ms` с первоначальной pending-записью. A1-512 должен подтвердить тот же ID.
- Для повторного проигрывания той же первой песни ожидаемый signed ID — `123200312`. Если случайная песня будет другой, сравнивать её ID с её собственным signed original Track, не с этим числом.
- Убедиться, что чужой DataSource `B670E79` или соседний трек не получил ID первого Source; pending-запись не должна переживать mismatch/TTL.
- Проверить звук, Start/Stop и обычные переключения. Не объявлять ID-B исправленным до положительного exact proof на телефоне.

**До нового HONOR 50 TXT не делать следующую сборку и не менять ID-A/аудиоядро.**
