# CELIKOM Android A1 — NEXT CHAT (14.12.2026)

**Актуальная задача: A1-405 — устранить задержку статуса текущей песни CELIKOM.**

A1-404 runtime fix и технические CI gates PASS, но owner retest дал только PARTIAL: My Wave выглядит стабильной, а статус собственных песен может появляться с задержкой до примерно 10 секунд. CTA при UNKNOWN, по наблюдению владельца, остаются заблокированными. A1-404 не принята.

**Сначала читать:**
1. A1-405-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md
2. A1-405-CURRENT-SONG-STATUS-LATENCY-SPEC-20261214.md
3. A1-405-HONOR50-DIAGNOSTIC-TEST-PLAN-RU-20261214.txt
4. A1-404-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md
5. A1-404-CURRENT-SONG-UI-DIAGNOSTIC-AND-REPAIR-SPEC-20261214.md
6. A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt
7. A1-403-SIGNED-APK-AND-PENDING-HONOR50-ACCEPTANCE-20261214.md
8. A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md
9. A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md

**Готовое первое сообщение:** A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md.

## Контрольные точки

- Repository: manufact-test/nomusic.
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112.
- Branch HEAD before this docs update: d10e08351cb45da188ca345ab8f633d1063feae5; verify live HEAD.
- A1-404 runtime: 3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be.
- A1-404 APK source: 18b398f991f1c45063c3a344f60556b51e70ed81.
- Frozen audio: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — NEVER CHANGE.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.

## Новый diagnostic TXT уже разобран

- File: CELIKOM-A1-Diagnostics-1797242061490.txt.
- SHA-256: 1919a5541774d7da3e269e88d56b477fc50b2181d2fa9824970b8bbe44af4392.
- 297,224 bytes; 3,185 lines.
- 221 current-song events; 20 successful presence results (14 NONE, 6 APPROVED); 15 FileInfo requests captured, 12 bound to current revision.
- TXT lacks request lifecycle timing and exact correlation to revision/ownerEpoch/stateSequence/WebPanel render.
- Search Files for the exact attachment in the next chat; do not ask the owner to regenerate or re-upload it if it is accessible.

## Что делать

1. Verify live branch and frozen audio.
2. Read the A1-405 spec and handoff.
3. Add targeted privacy-safe event correlation to existing callbacks only.
4. Measure exact Publisher ID capture/bind, presence request queue/auth/HTTP/main callback, and WebPanel render latency.
5. Build a separate private A1-405 diagnostic APK; preserve A1-404 Draft. Existing owner workflow is hardcoded to 404 and deletes A1-404 drafts during cleanup, so it must be adapted before use.
6. Give owner the exact diagnostic test plan and receive one TXT.
7. Prove which stage causes delay, then implement the smallest safe fix.
8. Run Java, Node, Python, x64, paired ARM13 25/25 and clone-alone 25/25 regressions.
9. Build one final signed A1-405 owner APK and verify package, signer, ABI, provenance, UPDATE_EXISTING and downloaded-back SHA-256.
10. Keep private unpublished Draft. Do not claim accepted until real HONOR 50 PASS.

## Запреты

No MAINLINE-1/frozen audio changes, Cipher/decoder/AudioTrack, Start/Stop/Restore, audio source/creator joins, Passport/AccountManager, Firebase/NAV17, account prompts, permissions, backend/payment, package/signing identity, polling, new observers, new endpoints, title/artist/time heuristics or second current-song source. No public release.
