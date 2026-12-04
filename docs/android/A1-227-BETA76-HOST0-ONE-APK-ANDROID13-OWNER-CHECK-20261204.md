# CELIKOM Android A1 №227 — BETA76 HOST-0, одна APK и реальный Android 13 native test

> **АКТУАЛЬНОЕ РЕШЕНИЕ ВЛАДЕЛЬЦА ПОСЛЕ HONOR/BETA76, 04.12 — [ПЕРЕДАЧА №229](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md).** Одна #120/BETA76 APK реально установлена и работает на HONOR 50: штатный UI, авторизация, обычная музыка, живые mode0/1/2 и Exo open/read. Технический **HOST-0 запуск/совместные callbacks ПРИНЯТ как рабочая база**. **Не возвращаться к поиску подписей, иному host, #170 APK, переписыванию LSPatch и барьеру RELEASE-HOST для текущего приватного этапа.** Текущая задача — последовательная починка source-first → Album/Track/Child/Factory/DataSource → реальный ALT open/read → оригинальный декодер согласно №204. Подмена пока **НЕ работает**, `SOURCE_FIRST_BATCH_READ_ONLY=true`; не снимать guard без необходимых проверок. Публичный выпуск/правовая совместимость и собственный LSPatch — отдельные отложенные задачи **после рабочей музыки**, с решением владельца и средствами от пожертвований. Исторические указания ниже «HOST-0 OPEN/BLOCKED, не переходить к audio» относятся к периоду **до** приёмки BETA76 и больше не ограничивают эту музыку.


> **АКТУАЛЬНО ПОСЛЕ HONOR 50, 04.12.2026 — BETA76 ПРОВЕРЕНА ВЛАДЕЛЬЦЕМ.** [Новая передача №228](A1-228-BETA76-HONOR50-OWNER-PLAYBACK-ACCEPTANCE-NEXT-20261204.md). Владелец установил BETA76 на HONOR 50: штатный UI, авторизация и **обычная музыка работают**. Диагностика V76 подтверждает реальные вызовы mode 0/1/2, `EXO_OPEN_OK/EXO_READ_POSITIVE=MANY`, `OWNER_RESOLVE_APPROVED=ONE`, но **подмена песен не работает**: `SOURCE_FIRST=NOT_CONNECTED`, `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ=NONE`. Точные видимые проблемы: `MODE0_OWN_CLASS_PUBLISHER_CLASS_MISSING` / `MODE0_OWN_CLASS_PUBLISHER_LINKAGE_ERROR` (точная причина исключения ещё не установлена), `REAL_TRACK_ALBUM_CONSTRUCTOR_MISSING`, `MODE0_FIRST_OPEN_NO_EXACT_PREPREPARE_DATASOURCE`, `FIRST_OPEN_DEFERRED_ARM_REJECTED`. **HOST-0 запуск/штатный звук подтверждены на настоящем телефоне; полная source-first связность остаётся OPEN.** Продолжать в существующей #120, исправлять указанные связи, пользоваться всеми результатами ChromaSync/#170 по плану №204, без новой архитектуры, без собственного LSPatch сейчас. Не путать ошибку распознавания голоса «админы» с реальной задачей: владелец сказал «подмены песен». Старые утверждения «owner acceptance ещё не получена» ниже относятся к состоянию ДО этой проверки и здесь обновлены. 


Дата: 04.12.2026. **Приоритет только задача №1 из утверждённого плана №204.**

**Репозиторий:** `manufact-test/nomusic`.
**Единственная рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
**HEAD source tested:** `73c3ed3ae793aa42521b598f93891b31ba5fe99a`.
**Тест:** [GitHub Actions #47416624801](https://github.com/manufact-test/nomusic/actions/runs/47416624801), оба jobs SUCCESS; disposable native ARM13 job `145334137677` SUCCESS.
**Статус:** Успешная приватная сборка и тех. запуск/совместная регистрация. **OWNER ACCEPTANCE НА HONOR 50 ПОЛУЧЕНА: штатный UI, авторизация, обычное воспроизведение и вызовы mode 0/1/2 подтверждены (№228/№229); технический host принят. Source-first / реальная подмена остаются OPEN.** Смена на AlbumId/edition/звук до этого запрещена.

## Точное подтверждение

- Собрана **одна** original #120 based, CELIKOM namespaced, own-signed installable Android APK, не модуль сам по себе. Основа сохранённая BETA75 и тот же приватный publisher-input research LSPatch2 host; без смены курса на #170.
- 16 оригинальных publisher-signed source splits проверены, **оригинальный Яндекс установлен и жив**; CELIKOM единственная APK установлена рядом в тестовом Android13. MAIN обоих клиентов выдержал 25/25 наблюдений за 75 секунд.
- CELIKOM owner signer `PERSISTENT_OWNER_SIGNER`, `owner_apk_signer_verified=true`, `owner_apk_install_mode=UPDATE_EXISTING`; пользовательские данные на HONOR 50 и прежние архивы не затронуты.
- В **том же одном настоящем CELIKOM MAIN PID** подтверждены оригинальные три Chain хука: `MODE0_CHILD`, `MODE1_SOURCE`, `MODE2_PLAYER` все `REGISTERED`; 6 current Media3 setter/Period/Factory/Timeline hook, 8 original Exo descriptor/Factory/DataSource hook и 12 exact Track/creator hook тоже `REGISTERED`. Combined `host0_original_yandex_and_celikom_same_main_registration=true`, `host0_registration_gate=PASS`.
- Положительные результаты -- реальные оригинальные Android13 callback registrations, а не только компиляция. Но в CI нет авторизации или воспроизведения песни, а значит **активное выполнение этих callbacks при прослушивании не доказано**. Это именно оставшаяся owner acceptance задачи №1.
- `SOURCE_FIRST_BATCH_READ_ONLY=true`; альтернативный audio open/read и decoder **не проверялись**. Внешний релизный барьер прав/подписи **не** считается закрытым лабораторной моделью LSPatch level2.

## Готовая приватная сборка для владельца

Непубличный draft GitHub release:
[CELIKOM A1 BETA76 HOST0 — draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-77e7b50557f5d20933d9).

GitHub Release ID `469677362`, `draft=true`, исходник `73c3ed3a`, run `47416624801`, branch exact. Asset:
- `CELIKOM-A1-BETA76-HOST0-Y2025-HONOR50-20261204.apk`
- **71,765,996 bytes**;
- **SHA256 `64eb5191f6097029bc7664c0f5eeef2789ee2bd7622a85c3e10dac0910199bc8`**;
- вместе `README-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`.

Owner-only установка **поверх старой CELIKOM BETA75 без удаления или очистки данных**. Не трогать исходный Яндекс. Проверить обычный штатный экран и CELIKOM diagnostic UI, обычный playback/Next/pause на уже авторизованном устройстве, отправить `Скопировать диагностику` TXT без личных токенов. Если Android отклоняет подписанное обновление — не удалять приложение; прислать ошибку. APK без подтверждённой альтернативной музыки нельзя позиционировать как релиз.

**Точная выполненная работа:** `2cf77824` → `f4e24a72` → `cd558ce2` → `2cc79623` → `28afe361` → `09f674c0` → `5d80f923` → `974e01b8` → `447d2fdc` → `73c3ed3a`. Исправлен parser digit mode0/1/2, требование same-PID всех 29 hooks, собственный BETA76 build-id, private draft и защита owner update; старый BETA75 draft не менялся. Main/backend/Windows/OTA/stable и Honor не тронуты.

**Следующая задача после уже полученной owner acceptance:** восстановить реальную цепочку source-first и аудиоподмену в BETA76 по №204/№229, не возвращаясь к подписям и новому хосту. Не заявлять, что ALT audio уже работает.
