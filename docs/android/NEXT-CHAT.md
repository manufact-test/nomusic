# A1-301 continuation addendum — 2026-12-08

**Read `A1-301-LIVE-MODE0-DEFERRED-FACTORY-RETURN-SOURCE-AND-CI-GATE-20261208.md` before A1-300.** On this same working branch, code commits `bf3ff4a` and `67d3434` changed the actual signed #120 mode-0 `ExitCallsiteWitness` return from the unconditionally original/null coordinator to a gated `Native120LiveChildFactory120.prepare(...)` that returns the rebuilt Child when exact original setter/proof/host ABI hold. Its selected provider consults independent publisher receipt + same current PeriodID/SLOT_B + original generation; the asset provider consults only a sealed `Native120OwnerApprovedFileStore`. No issuer receipt or download worker is produced by these commits: default actual ALT admission remains closed, no acoustic proof. Source-only regression `0effe391`; CI export gate `386b6a4` explicitly blocks any private BETA until issuer/owner-file/original-renderer proof. `SOURCE_FIRST_BATCH_READ_ONLY=true`; no BETA109, no APK published.

Compilation of the connected module: [#47930598189](https://github.com/manufact-test/nomusic/actions/runs/47930598189) **SUCCESS**. New three static regression tests: [#47930822200](https://github.com/manufact-test/nomusic/actions/runs/47930822200) JVM job **SUCCESS**. Its native Android13 job was pending at initial note; **check final**. Existing old #47927887388 both source JVM/compile SUCCESS. **Next**: do not expand beyond independent original publisher AlbumId+edition+duration proof and worker-only current signed file materialization; retain exact return/source/queue/Next/first-open fallback and explicit export block until actual original renderer proof. See A1-301 for bounded execution details.

---

# CELIKOM Android A1 — current handoff (2026-12-08)

**READ FIRST:**
1. `A1-300-DEFERRED-120-FACTORY-FIXTURE-LIVE-HOOK-HANDOFF-20261208.md` — code changes, JVM verification and the still-missing production connection.
2. `A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md` — mandatory competitor-led defect closure; always use ChromaSync for the relevant systematic failure, not open-ended self-invention.
3. `A1-294-BETA108-HONOR50-FAIL-REAL-FACTORY-SOURCE-FIRST-GAP-20261207.md`; `A1-295-BETA108-FAIL-FIRSTOPEN-CERTIFIED-ISSUER-BRIDGE-20261207.md`; `A1-296-SOURCE-FIRST-EXACT-ISSUER-CURRENT-PERIOD-QUEUE-JOIN-20261207.md`.
4. `A1-297-SIGNED-ALBUMID-ANNOTATED-CALLSITE-CFG-PROVENANCE-20261207.md` and `A1-298-DEX-REGISTER-DECODER-CONST4-WIDE-ALIAS-REPAIR-20261207.md`; then `A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`.
5. `A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md` and `A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md` for focused reference behavior.

## Repository and checkpoint

- Repo: `manufact-test/nomusic`.
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Last code HEAD before this documentation commit: `afeaf7027c01a1797cf2460dd3352a064efc2035`. Fetch the **live branch ref** before editing.
- Commits `896e879`, `79e50fd`, `b832106`, `afeaf702` introduce and correct **isolated deferred #120 Factory/Child fixture support**. This does not mean a live source substitution.
- `class-backed-120-signed-shape` **JVM job SUCCESS** in [run 47927887388](https://github.com/manufact-test/nomusic/actions/runs/47927887388). Check the companion `native120-owned-module-compile-only` job's final status.

## Product reality — do not confuse fixtures with phone audio

- **BETA108 / HONOR 50: audible ALT FAIL**, source `NOT_CONNECTED`, renderer `MISSING`. A separate producer logged 29,379 ALT reads but the original AAC played.
- **Production `ExitCallsiteWitness` live Child hook STILL invokes `chooseAtOriginalChild(...,null,null,null,null)` and returns `originalChild`.** No code in this handoff changes that hook. A larger tool-side patch attempt was not committed.
- Source-only `DeferredResult` now supports current selection, exact returned Child/Factory, first-open and sealed owner-file readiness on synthetic fixture. It still lacks actual publisher issuer/queue verification, real signed file materialization and live replacement.
- Publisher-semantic `AlbumId` and `editionId` are NOT independently certified. ChromaSync queue/object linkage is not issuer proof.
- No BETA109, no release, no owner test APK and no request for another listening attempt.

## Immediate next bounded work

**Install a real deferred Factory into the exact live #120 Child return and return the rebuilt Child**, preserving the original signed host ABI and fail-closed checks. Feed the pre-existing source/Track/generation + current PeriodID/SLOT_B/queue evidence into an issuer-certified `Selected`, then materialize a signed owner file asynchronously through the existing file store. Re-check the current source identity after every Next; test missing issuer/file, stale child/factory/queue and original fallback. If any gate is unproven, keep the full original audio and document the specific missing proof. Follow A1-299's narrow ChromaSync-first loop.

Keep **one original Yandex #120/HOST0 player**, owner signer, `UPDATE_EXISTING`, `SOURCE_FIRST_BATCH_READ_ONLY=true`. No PCM/AudioTrack, bypasses, public APK or work on Windows/main/backend/payment/Chrome Store. Do not restart architecture or repeat broad scans.

**Continue with source changes and tests — not more preliminary reports.**
