# W227 — Windows 0.24.98 / sequence45 and Yandex5.133.2

Owner authorized implementation and ordinary public release in main on25December2026.
Baseline accepted0.24.97/44. Do not invent a private/manual-install distribution path.
Keep the existing protected production approval, exact owner-artifact reuse and public
HTTPS/full-package/signature verification. No Android, authorization or audio runtime edit.

## Exact cause

Automatic runs51696589268 and51744399586 failed at RUNTIME_CONTRACT_CHANGED.
Installer signatures, exact native staging/install/restore and basic hook smoke passed.
The real signed5.132.0 and5.133.2 archives have identical player state/reload and
provider method operations after existing identifier normalization. The only method
contract difference is the transport-enum import address59178 ->60691. Both factories
are exactly `(t,e,r)=>{var n;r.d(e,{o:()=>n}),function(t){t.RAW="raw",t.ENCRAW="encraw"}(n||(n={}))}`.
This was a false rejection in our build-time checker, not a proved player failure.
Unlike5.132, no installed renderer/hook change is required. Native source stays exact.

## Change

The checker identifies an unambiguous import-free dependency by its entire AST,
including ALL identifier names, globals, exports, literals and operations. It ignores
only positions/comments/formatting and the external numeric module address. The
webpack require parameter may only declare exports through .d; actual imports,
computed/escaped require and ambiguous/missing factories keep exact numeric addresses.
Do not ignore arbitrary dependency IDs or waive a changed method contract. Negative
fixtures cover changed enum values, exports, code/globals, imported/escaped dependencies,
missing/duplicate factories. Both real vendor archives pass the corrected comparison.
Automatic publication additionally requires actual signed-vendor source ownership
smokes for BOTH reference and candidate, not merely successful basic attachment.
The catalog is only updated by the verified automation after Windows checks; never
hand-approve an unchecked pin. Keep v3 and minimumCompanionVersion0.24.91 unchanged.

UI0.24.98 binds short Russian words to the following word in update messages.
A compatibility-specific preparation failure no longer promises repair by automatic
retry; transient failures retain retry. A failure from another vendor version must
not explain the latest version. Admin labels separate new-update preparation from
per-computer history, show compatibility preparation failures distinctly and keep
stale data visibly unavailable. No technical error codes are added to user UI.

Required before public promotion: final-source general CI, W98 integration, x64,
exact vendor.129/.130/.132/.133, signing, independent artifact verification and
existing production review. The ordinary data-only Yandex publish is independent
of the new UI package because the installed native runtime is unchanged. Record
run IDs, artifact identity, deployed admin hashes and actual public verification below.

Local validation:18 targeted checker/publication contracts, real.132->.133 hook
comparison and source-ownership smokes pass. Broad native tests and remote Windows
checks follow. One existing Android handoff receives only its required final LF
for repository lint; no Android source or behavior changes.
