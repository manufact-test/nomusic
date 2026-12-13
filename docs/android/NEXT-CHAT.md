# CELIKOM Android A1 — NEXT CHAT

Прямое продолжение разработки. Главная цель следующего чата — **исправить две задачи и в конце передать владельцу рабочую APK для HONOR 50**, а не завершить ещё одним отчётом.

## Сначала прочитать

1. [A1-400 — подробное ТЗ: Android regression + current song UI](A1-400-IMPLEMENTATION-SPEC-ANDROID-REGRESSION-AND-SONG-UI-20261213.md) — актуальный план по шагам и полное первое сообщение следующему чату.
2. [A1-399 handoff — song correlation + account P0](A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md) — предыдущая диагностика и открытые технические вопросы.
3. [A1-398 — HONOR 50 owner rejection](A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md) — исходные наблюдения владельца и история.
4. [A1-397 — song identity/presence repair](A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md) — только история.

## Текущая точка сохранения

- GitHub: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Live HEAD до записи A1-400: `a951291ecac50da3a5b2669e73a239eaf2666ff1`
- Последний code/workflow checkpoint: `7377d6f94b424f17066ad61c3e14ee069af851c4`
- Последний runtime application code commit из handoff: `3a3c1f33e590392cda2b3343ee3a6efca072f4b7`
- Runtime prefetch-proof commit: `c625d2442e6903663c2e320642067be73d95f6d0`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.
- Документ A1-400 создан commit `3a98017f0ecc4258dfbc744761fcd48ccff0d33b`; последующие обновления handoff/NEXT-CHAT — документационные.

Перед любыми изменениями повторно получить live HEAD и compare. Между `7377d6f` и `a951291` было шесть коммитов только с документацией; runtime application code не менялся.

## Две основные задачи

1. **Android regression:** найти все достоверно хорошие и плохие версии по commit/build/device/API/ABI/variant; определить точный first-bad commit; восстановить минимальным revert/cherry-pick/forward-fix, не откатывая всю ветку и не меняя package identity, signer или UPDATE_EXISTING.
2. **Current song → UI:** проследить существующий production path от current-song metadata до native state/publisher и JS WebPanel; найти точку неправильного подключения нашего consumer и исправить её. Не создавать второй источник песни, новые Track ID sources, generic observers, detectors, polling, диагностические patches или дополнительные запросы к Яндексу.

Account prompt из A1-399 — существующий safety/acceptance risk, не третья задача для переписывания AccountManager. Не менять аккаунты, ownership, permissions, account type или токены.

## Известные CI результаты — перепроверить актуальные статусы

- JVM A1-394 #49146178730 — SUCCESS на runtime commit 3a3c1f3, включая 159 NativeCurrentSongTest cases; это не device PASS.
- Native ARM13 #49146178717 — NO_GO: 25 observations / 0 resumed; FCK response boundary NO_GO.
- Account isolated #49146244425 — FAIL: IndentationError line 297.
- Предыдущий account workflow #49146178734 — FAIL: IndexError.
- x64 compile #49146178787 — был IN_PROGRESS на момент handoff.
- JVM A1-394 #49144814291 — намеренно упал на regression assertion, воспроизведя A→B correlation bug.
- Native ARM13 #49145544019 — FAILURE.

Все статусы выше исторические. Получить актуальные runs, jobs, logs, artifacts и head_sha. Не выдавать NO_GO/FAILURE/IN_PROGRESS/SKIPPED за PASS.

## Ограничения

Не трогать внутренний патч Яндекс Музыки, MAINLINE-1, frozen audio baseline, decoder/Cipher/AudioTrack, Start/Stop/«Вернуть оригинал», backend/endpoints, промокод, «Сохранить диагностику», signer, package identity и UPDATE_EXISTING. Не добавлять новые Track ID sources, generic observers, detectors, polling, альтернативный player или новые запросы к Яндексу. Не удалять аккаунты, не чистить данные, не делать logout/uninstall и не обходить Android ownership.

## Порядок и конечная цель

Сначала доказать last-good/first-bad и существующий song event flow; затем сделать два минимальных логических исправления отдельными коммитами, добавить поведенческие регрессии и пройти обязательные JVM/static, x64 compile, standard native ARM13 и реальные device/owner gates. Не собирать APK до полного PASS.

После PASS использовать существующий owner build-only workflow `.github/workflows/android-a1-388-owner-build-only.yml`, собрать одну приватную UPDATE_EXISTING APK для HONOR 50, проверить package/signature/provenance, SHA-256 и создать приватный GitHub Draft Release без публикации product release. Передать владельцу APK, SHA-256, ссылки на commit/workflow и короткий сценарий приёмки.

**Готовое первое сообщение для следующего чата находится в разделе 11 документа A1-400.**
