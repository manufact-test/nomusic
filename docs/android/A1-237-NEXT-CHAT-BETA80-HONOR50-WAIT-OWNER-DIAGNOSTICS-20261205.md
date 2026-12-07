> Актуальный порядок A1-285: новое разрешение для каждой приватной тестовой APK не запрашивать; CI и DRAFT выполнять автономно. Старые требования согласования ниже отменены; публичный релиз и изменение подписи по-прежнему запрещены.

> **Актуальный порядок:** в CELIKOM Android A1 отдельное разрешение на каждую приватную диагностическую APK больше не запрашивать. Самостоятельно пройти CI, сохранить owner-подпись и сделать неопубликованный DRAFT. Правило A1-285 имеет приоритет над прежними условиями согласования. Публичный релиз не разрешён.

# CELIKOM Android A1 — №237 BETA80 HONOR 50: ждать диагностику владельца, затем продолжить, 05.12.2026

## ВАЖНО: ПЕРЕД ЛЮБЫМИ ДЕЙСТВИЯМИ ЖДАТЬ ФАЙЛ

Владелец открыл этот чат, чтобы передать свежую диагностику BETA80 с HONOR 50.

**До получения нового TXT-файла BETA80 ничего не делать.**
- Не начинать анализ кода или новые исследования.
- Не создавать коммиты и не менять файлы.
- Не запускать CI, сборки, APK или повторные проверки.
- Не менять архитектуру, hooks, guards, host, signer или конфигурацию.
- Не просить владельца повторно прислать BETA78/BETA79: старые диагностики уже разобраны и зафиксированы.
- Не выдавать отчёты о «продолжающейся работе» вместо ожидания.

Когда владелец прикрепит **новый полный TXT BETA80**, сначала внимательно изучить именно его, отделить новые события BETA80 от накопленных логов предыдущих версий, затем продолжить разработку по фактическим результатам и утверждённому плану №204. Не делать предположений до чтения файла.

## Репозиторий и контрольная точка

- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- HEAD на момент передачи: `7b2a84cf3dae8501c0c549b293797e897e281875`
- CI source commit для BETA80: `7b2a84cf3dae8501c0c549b293797e897e281875`
- BETA80 workflow: [#47508741302, attempt 2](https://github.com/manufact-test/nomusic/actions/runs/47508741302) — **SUCCESS**.
- Это документационная передача; runtime/source code не менялся этим checkpoint.

## Обязательные документы

Прочитать перед продолжением после получения диагностики:

1. Этот документ №237 — текущая передача и запрет начинать до TXT.
2. [№236 — BETA80 exact Child Factory → opened DataSource correlation](A1-236-BETA80-HONOR50-EXACT-FACTORY-SOURCE-LINK-20261205.md).
3. [№235 — разбор диагностики BETA79 и Factory/source correlation](A1-235-BETA79-HONOR50-FACTORY-SOURCE-CORRELATION-20261205.md).
4. [№204 — утверждённый главный план](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md). Не менять.
5. [№229 — ограничения и приоритеты, source-first, no signing detour](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md).

## Текущая BETA80 — готова к проверке владельцем

Приватный draft-релиз:
https://github.com/manufact-test/nomusic/releases/tag/untagged-5aa1318aef30c25209cd

Прямая APK:
https://github.com/manufact-test/nomusic/releases/download/untagged-5aa1318aef30c25209cd/CELIKOM-A1-BETA80-HOST0-Y2025-HONOR50-20261205.apk

- File: `CELIKOM-A1-BETA80-HOST0-Y2025-HONOR50-20261205.apk`
- Size: `71,770,092` bytes
- SHA256: `5bfd1759e7555fdc473f593f733d9fa287871032ba5de070d431a2f6fb94b9da`
- #120 / HOST0 / одна APK / постоянная подпись владельца.
- Обновление поверх BETA79; удалять приложение и очищать данные не нужно.
- Release — private draft, не stable и не публичный выпуск.

## Что именно подтверждено CI

Workflow [#47508741302](https://github.com/manufact-test/nomusic/actions/runs/47508741302), attempt 2, completed SUCCESS:

- JVM issuer/proxy contract — SUCCESS.
- Native Android 13 ARM64 + ARMv7 guest boot — SUCCESS.
- No-suppression publisher-first side-by-side 75s test — SUCCESS.
- Publisher и CELIKOM clone установлены одновременно; lifecycle стабилен.
- Постоянная owner signature проверена.
- Одна owner APK упакована и выпущена как private draft.
- Cleanup временного окружения и секретных файлов — SUCCESS.

**Это startup/coexistence/diagnostic CI, не подтверждение музыкальной подмены.** CI verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; `host0_product_done=false`; `host0_verified_same_runtime_playback=false`; `acoustic_replacement_proven=false`; `stage_a=NO_GO`.

В CI также не подтверждены current Track/Album/edition attestation и реальные MediaDataSource reads: read-only MediaDataSource hooks зарегистрированы, но read counters = 0. Не выдавать регистрации hooks за вызовы, а запуск приложения — за подмену.

## Что добавлено в BETA80

Read-only событие на точном первом открытии DataSource:

`AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK`

Оно сопоставляет по Java object identity:
1. Factory, сохранённый у оригинального #120 Child при рождении;
2. nested Factory, который создал именно открываемый экземпляр DataSource;
3. тот же descriptor, Track/source tuple и актуальное поколение setter.

Важные ограничения сохранены:
- `SOURCE_FIRST_BATCH_READ_ONLY=true`;
- никаких изменений источника или реальной подмены на этом диагностическом шаге;
- никаких ослаблений admission/identity guards;
- host, #120, signer и одна APK не меняются.

## Действия владельца (уже переданы вместе с APK)

1. Установить BETA80 поверх BETA79 без удаления приложения/данных.
2. Убедиться, что обычная музыка Яндекса работает.
3. Проверить контрольный трек: **Рамиль — «Ау»**, Album ID `38902809`, Track ID `144530503`.
4. Оставить трек играть 20–30 секунд; ориентироваться на фактический звук, не на UI-индикатор.
5. Пока трек играет, экспортировать и прислать полный свежий TXT BETA80.

## Приоритет разбора нового TXT

После получения файла:
1. Сначала отделить события `NAV_V80` / новые BETA80 events от накопленных NAV_V79/V78 и более старых логов. Использовать timestamp/session/selection correlation, не суммировать старые события с новым запуском.
2. Прочитать все статусы `AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK`.
3. Сопоставить их с `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN`, source batch S01–S07, выбранными Track/Album/edition/queue, PeriodID, setter generation.
4. Проверить renderer state/read и наличие готового non-EOS buffer read `-4`. DataSource open/read сам по себе не доказывает доставку samples в оригинальный renderer/decoder.
5. Зафиксировать точный первый разрыв цепочки и только затем продолжить исправления по №204. Не придумывать новый план и не переключаться на другой этап.

Интерпретация Factory event из №236:
- `MODE0_CHILD_FACTORY_IS_ACTIVE_EXO_NESTED_FACTORY`: Factory identity совпала; дальше проверить selected PeriodID/current queue/generation и renderer activation.
- `MODE0_CHILD_FACTORY_DIFFERS_FROM_ACTIVE_EXO_NESTED_FACTORY`: Factory различаются; проследить фактическую factory path. Не менять постороннюю/неактивную Factory.
- `MODE0_FACTORY_SOURCE_CHILD_SETTER_EPOCH_REVOKED` или `MODE0_FACTORY_SOURCE_CHILD_BIRTH_NOT_FOUND`: current-generation Child/descriptor join отсутствует или отозван; не переиспользовать старые birth-записи.

## Неприкосновенные ограничения

- Не менять утверждённый план №204 и не менять архитектуру.
- Не искать новые подписи, не менять host/LSPatch, не переходить на #170 APK.
- Не запускать второй плеер.
- Не отключать `SOURCE_FIRST_BATCH_READ_ONLY` без необходимых доказательств и отдельного обоснования.
- Не ослаблять publisher signature, Track/Album/edition/queue/PeriodID/Child/Factory/epoch guards.
- Не трогать `main`, Windows, backend, OTA, stable и пользовательские данные.
- Все дальнейшие изменения — только в указанной рабочей ветке.
- Реальная подмена считается подтверждённой только когда разрешённая альтернатива реально доходит до оригинального декодера и это подтверждено диагностикой и владельцем на HONOR 50.

**Состояние на передачу:** BETA80 private draft готова и CI прошёл. Теперь ждём новый TXT владельца. До его получения — никаких действий.
