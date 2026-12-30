# CELIKOM A1-535 — HONOR 50 / 100.20: полный разбор и расширенная read-only диагностика

**24.12.2026. Только source-only. Никаких APK, релизных коммитов/markers, owner approval, Floki, OTA.** Приоритет актуального A1-534 не меняется.

## Факты из TXT владельца 100.20

`CELIKOM-A1-Diagnostics-1798125984518.txt`: `WINDOW_BUILD_VERSION=V24025648`, forensic `version_code=24025648`, первое включение после обновления. A1-530 archive сохранён BEGIN–END: 145 reads, 20 selected reads, 19 Factory probes, 23 Child events, 20 retained frames, 0 frame/Child eviction, 0 graph scan inaccessible. `idb_complete=YES` нет. Точные отказы: 19 Factory `INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE`, 125 `SELECTED_MEDIAITEM_UNAVAILABLE` (повторные чтения, не уникальные песни), 1 `NO_EXACT_ISSUER_EVIDENCE`. Все 20 selected `Of6.case→gg6`: `SIGNED_SELECTED_OF6_GG6_PARTIAL`, signed ID/title/artist/album = NONE. В 19 Factory topology issuer_exact=true, producer_exact=false; producer=false не является сам по себе финальным gate `idb_complete` текущего кода.

A1-532 factory dual-branch check и signed Of6 fields не исправили runtime. Предположения о public ID на основе title/order/time/MediaSession запрещены.

## A1-535 — изменения read-only

- `A1530IdBSessionAudit.java`: диагностика **всех** предикатов подписанных Factory-ветвей, фактического типа delegate/upstream/outer/nested; original Child parent `Of6` signed metadata **отдельно**, без превращения его в ID-B; selected `Of6` / `gg6` field shape; оригинальные Track/Album field names/types/nullness (без произвольных значений).
- `ExitCallsiteWitness.java`: только один дополнительный bounded observer внутри существующего ID-B audit.
- `A1530IdBSessionAuditTest.java`: новая positive/negative JVM проверка exact dual factory predicate; проверка появления новых полей без изменения fail-closed.
- **Не изменены:** signed acceptance `signedSourceFactoryBranchesExact`, `classifyA1513IdBCurrentPeriodItem`, `idb_complete`, ID-A, audio/decoder/Media3/Exo, кнопки, общие статусы, FileInfo strict, Update Center, API/admin/Windows, Floki, first-install A1-514.

## Стоп и дальнейшие действия

Нужны source/JVM проверки и review diff. По отдельному разрешению владельца только **одна** диагностическая OTA, в которой сразу собраны все эти признаки, не серия узких микрорелизов. По её TXT одновременно установить: какой конкретно signed factory predicate падает; есть ли signed metadata на exact original Child parent или в иных Track/Album полях; где именно не возникает issuer; сохранить строгую source identity и prefetch защиту. Публичный ID-B и UI/admin НЕ объявлять исправленными до runtime proof и ручной сверки владельцем.
