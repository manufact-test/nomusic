> **Актуальный порядок:** в CELIKOM Android A1 отдельное разрешение на каждую приватную диагностическую APK больше не запрашивать. Самостоятельно пройти CI, сохранить owner-подпись и сделать неопубликованный DRAFT. Правило A1-285 имеет приоритет над прежними условиями согласования. Публичный релиз не разрешён.

# CELIKOM Android A1 — #175 передача следующему чату, 04.12.2026

**Репозиторий:** `manufact-test/nomusic`  
**Единственная рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Последний HEAD перед этой записью:** `88632a4b8af96b3df09f6242a086bede60a6c01c`  
**После передачи первым делом перепроверить актуальный HEAD ветки.**  
**Релиз:** NO-GO. Нет подтверждённой рабочей единой APK и слышимой подмены «Как в 2010-м» в оригинальном плеере Яндекса.

## Цель и приоритет

Завершить **одну функциональную CELIKOM Android A1 APK** с нативным Яндекс-плеером и действительно играющей разрешённой локальной версией «Как в 2010-м» вместо исходной дорожки в одном и том же выбранном декодере. Не выдавать отдельный плеер, WebView, fake/diagnostic-only APK, module-only assemble и успешный JVM/CI как пользовательскую рабочую версию. Реальный акустический тест на телефоне владельца возможен только после внутреннего GO.

**Не откатываться к BETA48/NAV68 или BETA74/75 #120**, не пересоздавать неделями реализованную source-first цепочку #170. Изучить существующие исходники, проверить текущие условия и найти именно недостающую **разрешённую live native host / selected-source boundary**. Нельзя обходить подписи, auth, DRM, Play Protect или защиту издателя. Если издательский host законно недоступен, честно оставить NO-GO, не маскируя его очередными исследованиями.

## Реально сделанное и проверенное в последнем проходе

- [Commit `58d7731a`](https://github.com/manufact-test/nomusic/commit/58d7731a1ee98e6c8e2a8711ccb2ba7958bd47d2) — `NativeDeferredDataSourceFactory`: исправлена регистрация transfer-listener до первого open и после него. При отказе `p(listener)` регистрация корректно повторяется на **том же** выбранном DataSource, accepted callbacks не дублируются, original Factory не создаётся повторно. Два детерминированных synthetic regression cases.
- [Source-first JVM #47314136604](https://github.com/manufact-test/nomusic/actions/runs/47314136604) — **SUCCESS**. [Two-level JVM #47314136521](https://github.com/manufact-test/nomusic/actions/runs/47314136521) — **SUCCESS**. [Read-only Android module compile #47313978101](https://github.com/manufact-test/nomusic/actions/runs/47313978101) — **SUCCESS**. Эти CI **НЕ** доказывают звук.
- Signed original static DEX [#47313469895](https://github.com/manufact-test/nomusic/actions/runs/47313469895) — **SUCCESS**. Точный branch guard `Lxx0.run→killProcess` имеет outcome `CONFLICTING_OR_UNKNOWN_GUARD`; **нельзя** утверждать, что производитель именно по подписи проверяет и закрывает процесс.
- Exact constructor argument dataflow: `Lby0.a→mode=1`, `Lby0.p→mode=0`, `Lhi2.j→mode=2` — это **статическая** передача аргумента, а не runtime доказательство причин выхода.
- Controlled ARM13 A/B signed original vs independently signed [#47296176928](https://github.com/manufact-test/nomusic/actions/runs/47296176928): original подписанный издателем MAIN resumed/alive, independently signed same package MAIN self-exits `EXIT_SELF`, status zero; точная причина не доказана. Старые package-rename, ZIP repack, permission grants A/B уже исключили — не повторять механически.
- Read-only `#170` и source-first Proxy contracts остаются **dormant**: `NativeProductionFactoryProxyGate.prepareDeferred`, `NativeDeferredDataSourceFactory`, `NativeProxyDataSourceFactory`, `NativeAuthorizedLocalAssetStore`. `SOURCE_FIRST_BATCH_READ_ONLY`/source mutation не активировать без реального owner-selected Player→Period/Factory→Kg8 DataSource→Tuq SampleStream→decoder proof, native Track/Album/edition+signed grant и законного host.
- `main`, backend, Windows, стабильная OTA, исходный publisher APK и архивные BETA **не тронуты**.

## Где читать и как продолжать

1. `docs/android/NEXT-CHAT.md` — актуальная точка входа; `docs/android/A1-CHROMASYNC-19-TASK-PRE-APK-RELEASE-GATE-20261203.md` — 19 проверяемых release criteria; `docs/android/A1-170-UNIFIED-CELIKOM-NEXT-CHAT-HANDOFF-20261204.md` — архитектура одной APK.
2. `docs/android/A1-174-SIGNED-EXIT-AND-DEFERRED-LISTENER-20261204.md` — последний подтверждённый код и диагностика; `docs/android/A1-171-ARM13-INDEPENDENT-SIGNER-EXACT-EXIT-20261204.md`, `docs/android/A1-173-EXACT-EXIT-MODE-CFG-20261204.md` — строгая граница доказательств про self-exit.
3. Следующим инженерным действием проверить **конкретный допустимый native host и его право на original selected source/decoder**; только после подтверждения — выполнить недостающую strict live join цепочку и подать уже подготовленные source-first Factory/Proxy в тот же действующий плеер. Без такого интерфейса не плодить новые read-only версии из десяти одинаковых статических анализов.
4. Реальные тесты: один выбранный Track/Album/edition, отсутствие подмены соседнего prefetch, точная принадлежность байтов декодеру/PCM, оригинальный fallback, Next/seek/repeat/pause, долгий background/VPN, отсутствие двух потоков и миксов. Перед выдачей владельцу — все 19 gates, сборка/подпись/установка и независимые проверки; **акустическая приёмка владельцем после внутреннего GO**.
5. Если найдена проверяемая ошибка в своём dormant коде, исправлять её с регрессиями и CI; в документации различать PASS source/JVM от PASS live/playback. Сохранять маленькие проверяемые коммиты и ссылки на проходы.

## Стиль исполнения следующего чата

Пользователь не хочет предварительных отчётов, повторных вопросов и остановок ради частичных результатов. **Проверять GitHub и продолжать работу инструментами сразу**, большими связными итерациями; не объявлять задачу готовой без рабочей APK. Пользователю писать по существу только когда есть законченный полезный результат, новый подтверждённый blocker, который нельзя обойти допустимым способом, или готовый функциональный пакет; никаких «иду работать, жди» и голословных обещаний.

## Первое сообщение следующему чату

Продолжаем CELIKOM Android A1 в `manufact-test/nomusic`, ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Сначала открой `docs/android/A1-175-NEXT-CHAT-CONTINUE-IMPLEMENTATION-20261204.md`, `docs/android/NEXT-CHAT.md` и 19-task release gate, проверь актуальный HEAD (перед передачей `88632a4b8af96b3df09f6242a086bede60a6c01c`, после неё будет новый документационный commit). Основа — #170/source-first, не BETA48/BETA75 и не новый отдельный плеер. Цель: одна рабочая APK с нативной Яндекс.Музыкой и слышимой подменой «Как в 2010-м» в её выбранном плеере. Последние source-first listener fixes и тесты успешны: JVM #47314136604, #47314136521, Android module #47313978101; но live host/selected decoder/audio и 19 GO-гейтов не закрыты. Independently signed original-package MAIN в ARM13 завершается `EXIT_SELF`, publisher-signed original работает; точный vendor guard не доказан, обход подписей/auth/DRM/Play Protect запрещён. Не повторяй старые опровергнутые A/B и не выдавай диагностическую APK за рабочую. Продолжай сразу реальную инженерную работу над разрешённой native-интеграцией, строгой связью selected source→DataSource→decoder/PCM, необходимыми исправлениями, CI и итоговым релизом только после GO. Не меняй main/backend/Windows/stable/архивы. Мне не нужны промежуточные отчёты, постоянные остановки и вопросы — выполняй задачу последовательно и сообщи уже проверенный результат.