# CELIKOM Android A1 — NEXT CHAT

Прямое продолжение разработки. Не начинать с нуля, не менять MAINLINE-1 и не пересматривать принятые решения без доказательств.

**Сначала прочитать:** [A1-399 handoff — song correlation + account P0](A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md). В нём находится актуальный checkpoint и готовое первое сообщение для следующего чата.

Затем прочитать:
1. `docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md` — исходная диагностика HONOR 50 и addendum A1-399.
2. `docs/android/A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md` — только история A1-397.
3. Этот файл — текущий короткий индекс продолжения.

## Текущая точка

- GitHub: `manufact-test/nomusic`
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Последний non-documentation checkpoint: `7377d6f94b424f17066ad61c3e14ee069af851c4` (после него в ветку записаны только handoff-документы; перед работой получить live HEAD).
- Последний runtime code commit: `3a3c1f33e590392cda2b3343ee3a6efca072f4b7`
- Runtime prefetch-proof commit: `c625d2442e6903663c2e320642067be73d95f6d0`
- Последний функциональный runtime code commit A1-397: `a4b9b20d281bd6701e9227ded988ac5f501cd822`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Две P0-задачи остаются открыты

1. **Song correlation / buttons.** Explicit `prefetchProven` guard добавлен, но production recorder не передаёт true ни в одном call site. Все реальные FileInfo requests сейчас default false, поэтому настоящий next-song prefetch не привязывается. Кроме того, State/JS пока не защищены ownerEpoch + stateSequence; JS проверяет только revision. Исправить оба места доказуемо, не добавляя timing heuristics.
2. **Android account prompt.** Read-only witness для `getAuthToken` и `getAuthTokenByFeatures` добавлен, но фактический trigger grant screen не пойман. Точный requester/API/caller ещё не установлен. Account CI contract workflow сейчас падает на inline Python indentation error.

## CI / APK

- JVM A1-394 на commits c625 и 3a3 — SUCCESS, включая `NativeCurrentSongTest` 159 cases.
- Native ARM13 #49146178717 — **NO_GO**: 25 observations / 0 resumed; FCK response boundary NO_GO.
- Account isolated #49146244425 — **FAIL**, `IndentationError` line 297.
- x64 compile #49146178787 — был IN_PROGRESS на момент handoff; перепроверить.
- Новая APK после A1-397 не собиралась. **Сейчас APK не собирать.**

Не трогать внутренний патч Яндекс Музыки, MAINLINE-1, frozen audio baseline, decoder/Cipher/AudioTrack, Start/Stop/«Вернуть оригинал», backend/endpoints, промокод, «Сохранить диагностику», signer, package identity и способ UPDATE_EXISTING. Не добавлять новые Track ID sources, generic observers, detectors, polling, альтернативные плееры или новые запросы к Яндексу. Не удалять аккаунты, не чистить данные, не делать logout и не обходить Android account ownership.

Финальная цель: доказуемо исправить обе P0-задачи, пройти все поведенческие регрессии и обязательные JVM/static + x64 compile + standard native ARM13 gates без suppression/manual exception. Только затем собрать одну приватную UPDATE_EXISTING APK для HONOR 50 и создать приватный GitHub Draft Release. Product release не публиковать. Отдать владельцу APK и SHA-256.
