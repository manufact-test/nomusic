> Актуальный порядок A1-285: новое разрешение для каждой приватной тестовой APK не запрашивать; CI и DRAFT выполнять автономно. Старые требования согласования ниже отменены; публичный релиз и изменение подписи по-прежнему запрещены.

> **Актуальный порядок:** в CELIKOM Android A1 отдельное разрешение на каждую приватную диагностическую APK больше не запрашивать. Самостоятельно пройти CI, сохранить owner-подпись и сделать неопубликованный DRAFT. Правило A1-285 имеет приоритет над прежними условиями согласования. Публичный релиз не разрешён.

# CELIKOM Android A1 №231 — передача после BETA77: следующий чат начинает с диагностики HONOR 50

**Дата:** 05.12.2026. **Продолжение, не новый план.** Строгий приоритет: утверждённый [№204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md), решение владельца [№229](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md), накопленная реализация [№230](A1-230-BETA76-SOURCE-FIRST-CLASSLOADER-PREPREPARE-PROGRESS-20261205.md). НЕ менять №204, архитектуру, host, базовую #120 и подпись.

## Репозиторий и контрольная точка

- GitHub `manufact-test/nomusic`.
- **Только ветка** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- HEAD **перед записью передачи** `1b5cbf7a30735c63548f7c6d8273e5c37a2d9203`. После записи этого документа SHA изменится: **сначала проверить текущий HEAD**, ничего не сбрасывать.
- №228: `A1-228-BETA76-HONOR50-OWNER-PLAYBACK-ACCEPTANCE-NEXT-20261204.md` — принятая владельцем стабильная базовая работа BETA76 на HONOR 50 / Android 13: установка, оригинальные UI/логин/музыка, mode0/1/2, оригинальный Exo open/read; **подмена не работает**. На BETA77 такой же факт владельцем ещё **не подтверждён**.
- №227, №225 и №226 описывают оригинальный HOST0, конструкцию Ir8/Factory, source-first и first-open. Исследования ChromaSync/#170 использовать для контрактов, **НЕ заменять #120 на #170**.

## Реальный результат BETA77 и доставка

- BETA77 исходник — `e9f7a3a069c52588acde1489ae471ceab5bd0b45` (включает код исправлений и маркировку сборки; последующие изменения документации не входят в APK).
- APK: `CELIKOM-A1-BETA77-HOST0-Y2025-HONOR50-20261205.apk`, SHA256 `8188e202d6f35a08f80c8361d68ba6681baec19233b6b3de81c6741881033b23`.
- Внутренний [GitHub draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-b4968835c484e756f06a), [APK asset](https://github.com/manufact-test/nomusic/releases/download/untagged-b4968835c484e756f06a/CELIKOM-A1-BETA77-HOST0-Y2025-HONOR50-20261205.apk). ТОЛЬКО приватный owner test; `target=main` у черновика — метаданные доставки, **не коммит в main**.
- [Native ARM13 workflow #47430585670](https://github.com/manufact-test/nomusic/actions/runs/47430585670) **SUCCESS**, исходный APK подписан уже имеющимся постоянным ключом, сборка/установка/оригинальное native воспроизведение в CI проверены, доставка сделана. JVM/Android package DEX ABI positive: `NATIVE120_OWN_F_B0_PACKAGED_DEX_METHOD_ABI_PASS_NO_PUBLISHER_PATCH` (три раза).
- **Важное новое проверенное CI наблюдение:** `mode0_packaged_source_startup=MODE0_STARTUP_CLASS_MISSING_AT_MODULE_CC2`. В нативном Android 13 запуске `CC2` не находится модульным classloader, хотя издательский host-loader его знает; значит **упаковка DEX корректна, но classloader visibility/linkage ещё не совместимы**. Этот результат CI, а не утверждение о будущем логе HONOR. НЕ угадывать «достаточно сменить loader», не отключать проверки, не исправлять host/signing заново.
- BETA77 добавила ограниченные причины отказов `AUDIO_CHROMA120_MODE0_ORIGINAL_CHILD_ABI_REASON`, `AUDIO_CHROMA120_MODE0_FIRST_OPEN_MISSING_REASON` и `AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI_STARTUP`; более ранние `AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI`, `AUDIO_CHROMA120_MODE0_SETTER_CHILD_JOIN`, `AUDIO_CHROMA120_MODE0_ORIGINAL_BIRTH` остаются.
- Stage B сохраняет подлинное рождение Child до позднего независимого Track/Album Flow **только с strict original identity**; это НЕ даёт разрешения ALT. `SOURCE_FIRST_BATCH_READ_ONLY=true`; оригинальный Exo поток не изменён. **Настоящая подмена BETA77 не подтверждена**.

## Следующий чат: задача сразу после пользовательской диагностики

Пользователь пришлёт **новый TXT диагностики BETA77** в следующем чате. **Сначала реально прочитать именно его** (и уточнять версию маркера, не принимать накопленные старые V75/V76 строки за BETA77). В первую очередь:

1. Проверить `DIAGNOSTIC_BUILD=NAV_V77_Y2025_SOURCE_FIRST_ABI_DIAGNOSTICS` и `DIAGNOSTIC_BETA_BUILD=A1_BETA77_SOURCE_FIRST_ABI_PREPARE_DIAGNOSTICS_20261205`, а также установку, логин и реальный оригинальный play/open/read, включая отсутствие новых крэшей.
2. Собрать фактические `AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI_STARTUP`, `AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI` и `AUDIO_CHROMA120_MODE0_STAGED_COUPLING` и сопоставить с CI `MODULE_CC2` missing. Выяснять точный *defining classloader* и owner/module ABI, не копировать Java классы/издательскую подпись и не менять LSPatch.
3. Разобрать `AUDIO_CHROMA120_MODE0_ORIGINAL_CHILD_ABI_REASON`, `AUDIO_CHROMA120_MODE0_SETTER_CHILD_JOIN`, `AUDIO_CHROMA120_MODE0_ORIGINAL_BIRTH`, original Track+независимый настоящий Album+Flow+Child+Factory; сверить early/late epoch и причины `REAL_TRACK_ALBUM_CONSTRUCTOR_MISSING`, не подставлять wrapper-token как AlbumId.
4. Разобрать `AUDIO_CHROMA120_MODE0_ORIGINAL_PREPARE`, `AUDIO_CHROMA120_MODE0_FACTORY_PLAYER_CURRENT`, `AUDIO_CHROMA120_MODE0_FIRST_OPEN_MISSING_REASON`, `AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN`, `AUDIO_EXO_FIRST_OPEN_ARM`; проверять исключительно original Factory→PeriodID→exact same unopened DataSource→actual first open и текущую queue/edition.
5. Сверить `OWNER_RESOLVE_APPROVED`, `SIGNED_AUDIO_READY`, `SOURCE_BATCH_READ_ONLY`, `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ` и объективное воспроизведение разрешённой версии **«Как в 2010-м» через штатный декодер**. Не считать успешный hook, signer, CI или read оригинала успешной подменой.
6. По полученным **реальным** причинам исправлять соответствующие классы #120 в текущей ветке, запускать JVM + ARM13 CI, и только после конкретных изменений выпускать следующую **одну** приватную APK для HONOR. Сохранить результат и диагностику как безопасные выводы (не коммитить owner TXT с приватной информацией).

**Запрещено:** новый план, новая архитектура, новый host, подписи/LSPatch, переход на #170, второй аудиоплеер, PCM-микшер, ослабление `SOURCE_FIRST_BATCH_READ_ONLY` ради зелёных логов, изменения `main`, backend, Windows, OTA, stable и архивов. Форк LSPatch только после работающей музыки и отдельного решения владельца. Не писать владельцу промежуточные отчёты вместо работы.

**Владелец намерен передать BETA77 TXT сразу после этого handoff:** сначала проверить вложение и на основе его фактических событий продолжить существующую разработку.
