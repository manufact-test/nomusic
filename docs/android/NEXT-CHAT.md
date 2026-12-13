# CELIKOM Android A1 — NEXT CHAT

**Актуальная полная передача и первое сообщение следующему чату:** [A1-401 — Current State & Execution Handoff](A1-401-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261213.md).

Сначала открыть A1-401 целиком. В нём:
- актуальные code/branch SHA и все документы, которые нужно прочитать;
- что частично сделано и что осталось по Android regression;
- что частично сделано и что осталось по current-song → WebPanel;
- точные известные CI runs/jobs/logs и их статусы;
- Account prompt как отдельный safety/acceptance risk;
- строгие ограничения;
- пошаговый план завершения;
- готовое первое сообщение для следующего чата в разделе 11.

## Рабочая точка до документационных коммитов A1-401

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Code/test HEAD: 20cda8e50e559317b514042e05a0fa0d74ea0fc8
- Last runtime code commit: c7a2fbf60eaf6c362823941d6a78dba39b9c01bd
- User-supplied earlier checkpoint 2fe3e0c1d793f5c3e9b379b8bb9071bec7d26eb8 is superseded.
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.

**Важно:** после документационных коммитов live HEAD будет новее. Следующий чат обязан получить актуальный live ref и отличить documentation-only commits от runtime commits.

## Текущие статусы

- Android regression: OPEN. Исторические Android 13 ARM13 native PASS есть на commit 7536d7fe18cf4af7d2d10f0bb40fdfcf51222889 (#43632882413 paired и #43632882460 clone-alone, оба 25/25). Новый clone-alone #49161768142 на c7a2fbf — NO_GO, но publisher intentionally absent и disposable signer; это не сопоставимый paired product BAD и не доказанный first-bad. Standard #49161981773 на 20cda8e: JVM SUCCESS, ARM13 был IN_PROGRESS — перепроверить.
- Song → UI: PARTIAL. Уже есть f37774e current metadata callback fix, 8995ea8 ownerEpoch/stateSequence publication и c7a2fbf owner guards. Незакрытый участок: production recentFileInfoRequests.record() около ExitCallsiteWitness.java:5147 всё ещё не передаёт prefetchProven=true; точный production provenance не доказан.
- Account prompt: OPEN SAFETY RISK. Не переписывать AccountManager, не менять ownership/account type/permissions/tokens и не обходить Android security.
- CI: #49161768208 account contract FAILURE (IndexError); #49161768161 x64 QUEUED на старом c7a2fbf; #49161981787 owner build-only SKIPPED. Старый x64 #49146178787 SUCCESS относится к 3a3c1f3, не к текущему HEAD.
- APK: не собрана; Draft Release не создан.

## Обязательные ограничения

Не трогать внутренний патч Яндекс Музыки, MAINLINE-1, frozen audio baseline, аудиотракт, Start/Stop/«Вернуть оригинал», backend/endpoints, промокод, «Сохранить диагностику», package identity, signer и UPDATE_EXISTING. Не добавлять второй источник песни, новые Track ID sources, generic observers, detectors, polling, дополнительные запросы к Яндексу или диагностические patches.

Не собирать APK до полного PASS. После PASS использовать только существующий .github/workflows/android-a1-388-owner-build-only.yml, создать приватную UPDATE_EXISTING APK и приватный GitHub Draft Release без публикации product release.

**Основная цель:** выполнить обе задачи, пройти реальные проверки и передать одну реально проверенную APK для HONOR 50. Не завершать работу только диагностикой или отчётом.
