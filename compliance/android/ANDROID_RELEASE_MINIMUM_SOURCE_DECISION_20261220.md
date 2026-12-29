# CELIKOM — minimum truthful source release, owner decision record (2026-12-20)

**Decision:** keep LSPatch for imminent launch; do not redesign, fork, encrypt, fake or stub required GPL source. No changes to customer APK, main or the release pipeline from this review branch. This is a conservative publication plan, not a claim that the current overall redistribution is lawful.

## What must be visible to license recipients if GPL scope includes the embedded Android module

1. Corresponding source of embedded **JingMatrix/LSPatch v1.2-487**, **Vector core** and the necessary pinned nested dependencies (already in upstream source archive candidate), original author notices and GPL-3.0 license.
2. **The actual CELIKOM module source used to build the distributed version**, including entry points, hooks, FileInfo and replacement logic, used helpers, interfaces and any generated source needed to reconstruct it. Cannot substitute a thin non-functional facade or obfuscated, non-editable source.
3. **Necessary build/install/packaging scripts** and precise dependency/version inputs, including Android Java/Gradle configuration, LSPatch embedding instructions and required app-owned class file ABI rewriting/generation. Corresponding source is the preferred form for modification; script portions not needed to generate, install, run, modify covered work can be omitted.
4. Release identification / checksum and a link to corresponding source adjacent to binary download.

Source: GPLv3 section 1 (Corresponding Source) and section 6 (convey object code): https://www.gnu.org/licenses/gpl-3.0.html ; FSF FAQ on plugins https://www.gnu.org/licenses/gpl-faq.html#GPLAndPlugins .

## What can be withheld without sabotaging a truthful source release

- Server-side API implementation, payment processing, stored music/audio catalog, database, account data, server-side license authorization/entitlement rules, deployment/infrastructure credentials and signing keys, as **independent server components**.
- Company identity/history, past PRs/issues/branches, private diagnostics, non-shipped experiments, dead test code, internal operational documents, Windows/Chrome source not part of this Android covered work, private release keys.
- Publisher's original proprietary APK binary and **its source**, which the GPL license does not grant permission to redistribute; a complete legal basis for any proprietary host redistribution remains a separate unresolved issue.
- Generated build artifacts that can be recreated automatically from corresponding source; no need to publish the final APK itself in the source GitHub if hosted elsewhere.
- Obfuscation mapping, local debug notes, internal datasets unrelated to required build/modification steps, unless they are actually essential to reconstruct/modify the covered code.

Do not remove secrets from a public source copy while leaving them present in the shipped APK; remove credentials from production architecture itself and use server-side access controls. Copyright/license notices belonging to upstream authors must remain.

## Size the actual source: pinned 24025620 candidate at accepted source commit

At `912db04859785b414d94b40e32ced8d468d28e3a`:

| Source root | Tracked Java files | Explicit source/build excludes |
| --- | ---: | --- |
| `exit-callsite-witness-module/app/src/main/java` | 55 | `NativePcmProbe.java` |
| `native-yandex-hooklab/app/src/main/java` | 28 | `NativeProductionFactoryProxyGate.java`, `NativeSourceInstanceFence.java` |
| `authorized-integration/src` | 5 | `CelikomLocalG73DataSource170.java`, `CelikomOriginalG73Factory170.java` |
| **Maximum initial candidates from tracked roots** | **88** | **5 explicit excludes, leaves 83 candidates** |

**83 is a source-selection estimate, not a validated compiler input manifest.** Confirm compiled/packaged inputs and generated classes against the exact release before shipping an export. Include matching manifest/resources, build files and packaging scripts; omit uncompiled experiments and historical branches. The final package should follow the actual covered build, not a handpicked list.

The module is an independently compiled `1.66 MB` APK embedded at `assets/lspatch/modules/pro.celikom.a1exitwitness.apk`, and its runtime Xposed entry classes extend `libxposed` APIs. Separate compilation alone is not sufficient proof of independent licensing. The safest near-term license posture **assuming a GPL combined work** is to provide corresponding source of the module, not claim the issue was solved by splitting the ZIP.

## Commercial and privacy protection consistent with license

- GPL recipients can study, modify, fork and distribute covered client code under its terms. A proprietary notice cannot forbid these acts over the GPL-covered part. **Copyright assignment and trademark/brand rights are distinct from source licensing**; CELIKOM name, marketing identity and independent server APIs need not be licensed via GPL.
- Keep value in the hosted service and access control. Shipped client code is always extractable; hiding signatures, breaking builds or fake source is neither durable IP protection nor GPL compliance.
- Configure a clean CELIKOM public Git author/committer identity. Do not copy previous Git history, local paths, private email addresses, addresses, tokens, private keys or personal IDs into export. Keep upstream authors' copyright notices intact.
- A public source repo can be a distribution mechanism; GPLv3 does not automatically require publishing to everyone if corresponding source is supplied as required to recipients. For this project a clean public repository alongside binary is the chosen pragmatic method.
- **No application distributor's anonymity is guaranteed** by cleaning Git metadata; signing, hosting, payment and jurisdictional disclosure duties need separate review.

## Next steps for this branch before release

1. Run actual packed-module-to-source class/build manifest, including ephemeral generated classes, used scripts and resources. Record exact inputs rather than heuristics.
2. Verify no private personal data, secrets, old company IDs or business configuration in required sources; sanitize safely at source without changing semantic binary correspondence, and preserve third-party notices.
3. Include matching module source and minimal build scripts in the source export only after precise validation. Keep server implementation and unrelated repositories omitted.
4. Make export gate reflect genuine completeness (never flip `BLOCK` just to pass). Check accepted shipping APK hash and update for each release.
