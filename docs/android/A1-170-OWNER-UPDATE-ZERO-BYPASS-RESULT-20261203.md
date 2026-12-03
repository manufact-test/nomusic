# CELIKOM A1 — BETA75 NAV95 #170 owner update: zero-bypass launch result (2026-12-03)

## Decision and owner requirement

Owner requires one full in-place CELIKOM A1 update, package `pro.celikom.yandex.nativeclonelab`, with fresh diagnostics in the existing top copy button. No standalone module, sessionProbe, native-companion, equalizer, second player, or request for an old TXT as a substitute for that update. Test track is «Как в 2010-м» — Тотемы и Ямыч, «Восточный округ». No new install is requested because no accepted APK exists.

## Verified CI evidence

| Run | Result | Observation |
| --- | --- | --- |
| 47133620828 | failed | Zero-bypass preliminary gates passed; native #170 clone launch failed. |
| 47137170809 | failed | Resource and clone-owned account namespace parity checks passed; native clone still exited. |
| 47139667291 | failed | Diagnostic module compiled and expanded enum-only parser ran; clone still exited. Only module artifact #15745345605 exists; not a full owner update. |

Code checkpoint: `2191acd2e52f643b0decc005313e90e90c89591e`. Last run: https://github.com/manufact-test/nomusic/actions/runs/47139667291

The last test reports `NATIVE_ARM13_CLONE_MAIN_OR_COEXISTENCE_NO_GO`: clone main not alive at 75 seconds; original alive; observer and panel loaded. Direct and split clone controls also exited. Resource namespace changes passed, signer retained, nested publisher origin and DEX/native payloads unchanged; sigBypassLevel=0. No owner phone touched, no full APK exported, no playback, login or audio test performed.

Two publisher-granted permissions are not granted to the clone when both packages are installed. This difference is correlation, not causality. Do not grant or override publisher permissions.

The enum-only witness observed a signature-category exception and a separate AppMetrica Push SDK initialization-category exception in the same exited main process population. The latter was DETAIL_NOT_INITIALIZED / EXC_SDK_INIT / SDK_PUSH / PUSH_IMPL. Same PID context is not same throwable identity, order or causal proof. Missing activation markers are inconclusive. The 2025 #120 historical BETA74 native startup test (run 46616813744) used signature compatibility level 2, and is not evidence that a #170 zero-bypass build can launch. Do not restore or emulate that bypass.

## Current decision

Stop repeating the failed #170 zero-bypass clone build with unchanged inputs. Preserve BETA74 as installed runtime baseline and BETA48 NAV68 as historical acoustic baseline. A compatible publisher-authorized host or supported integration interface is required before issuing a full update that meets the owner's security constraints. No changes to official publisher signature, integrity checks, permissions, authorization, DRM, or Play Protect. Do not suppress exceptions, alter startup guard results, or relax release acceptance.

Track/album/edition and local-file mapping remain unverified; 78608850 and 48592121 are not confirmed test-track IDs. Selected child/delegate and audio substitution remain unverified. Keep all existing static evidence and do not claim acoustic success. Any future independent testing of the local-source contract must use CELIKOM-owned code and authorized test audio without protected third-party integration.

No production library mutations authorized or performed.

## Subsequent isolated Proxy repair — 2026-12-03

Code commit `1fa7a8ea18b6ac0585cf6752b9672746aaa71bec` changes the dormant `NativeProxyDataSourceFactory` and its JVM test. The original Factory is now invoked only outside the binding-admission try/catch, preventing the accidental retry of an original-Factory RuntimeException. Missing/empty local files decline replacement before DataSource creation and fall back once. Unit tests cover both cases and exact original throwable identity. Pass: #47158585357 (38 assertions), #47158585276 (38 + 10 + 53). This does **not** make a #170 owner APK available and does **not** demonstrate a live-audio fix.

## Проверка 2026-12-04 — повторный нативный #170 full clone gate #47206374908

CI [#47206374908](https://github.com/manufact-test/nomusic/actions/runs/47206374908) завершился **FAILURE**: сборка diagnostic-module в отдельной задаче **SUCCESS**, но нативное сравнение zero-bypass клона с оригинальным #170 на ARM13 — **FIVE_SPLIT_IDENTITY_BLOCKED**, финальная стадия `NATIVE_ARM13_CLONE_MAIN_OR_COEXISTENCE_NO_GO`. Пять independently signed clone splits, прямой объединённый APK и LSPatch level0 не удержали MAIN; подлинный publisher-signed original MAIN жив. Клон после старта завершает процесс как `EXIT_SELF` со статусом `ZERO`; совпадающие по PID `ILLEGAL_STATE` наблюдались, но это не доказывает первопричину. Часть publisher-only разрешений отсутствует у клона — также лишь корреляция. Hook entry на clone MAIN не подтвердился, исходный audio Proxy не активировался, APK владельцу не экспортировалась. Результат **не обнуляет** код #170 Factory/DataSource/selected period/Proxy; но он блокирует реальный native audio test.

**Решение владельца:** продолжать на #170, не откатывать основной путь на архив BETA48/74/#120, не начинать Chain-анализ заново. Первый барьер — *разрешённая* совместимая загрузка native #170 MAIN, без вмешательства в защиту и проверки подписей. Дальше — подключение существующего selected-period/Factory/DataSource к декодеру и проверенному Track/Album/edition/local-file binding. 19 пунктов остаются обязательным release gate, но без host startup никакого GO/APK. Не инициировать тот же дорогой full-clone тест только потому, что изменились read-only observability-классы; новый runtime-test должен иметь конкретную отличающуюся гипотезу.

## Изоляция CI native #170 startup от обновлений read-only observer (2026-12-04)

Коммиты [`7980327`](https://github.com/manufact-test/nomusic/commit/7980327f422a6dfc81a22f055deb6ac29b05b3bc) и [`9308c33`](https://github.com/manufact-test/nomusic/commit/9308c33d1a10eaa164f771e6a9a2d7002837ba41) изменили workflow `android-a1-170gpr-owner-readonly-diagnostic.yml`: push на observer code запускает только сборку оригинального read-only module без повторения полного #170 launch и без публикации full APK. Дорогой `owner-update` выполняется лишь при явном `workflow_dispatch`, после появления новой разрешённой bootstrap-совместимости. Первый push `7980327` вызвал YAML syntax failure [#47209658022](https://github.com/manufact-test/nomusic/actions/runs/47209658022) до начала jobs из-за незакавыченного `#170` в выражении `run-name`; исправлено `9308c33`. Повторная [#47209784832](https://github.com/manufact-test/nomusic/actions/runs/47209784832) SUCCESS является **только успешной сборкой модуля**, а НЕ исправлением zero-bypass host MAIN, декодера или аудиоподмены. Основной #170 остаётся в работе, BETA48/74 не трогать.

## Единственный продукт и следующий чат — 2026-12-04

Активный следующий handoff: [`A1-170-UNIFIED-CELIKOM-NEXT-CHAT-HANDOFF-20261204.md`](A1-170-UNIFIED-CELIKOM-NEXT-CHAT-HANDOFF-20261204.md). Сохранять #170 как основную разработку; комбинировать законный запуск и source-first pipeline в **одном приложении**, без прямой склейки разных обфусцированных версий. Этот документ — evidence о startup blocker `#47206374908`, не инструкция возвращаться на #120.
