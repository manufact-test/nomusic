# W224 — automatic website Windows version,20December2026

Owner requested removal of manual version-label maintenance after.95 publication.
Windows OTA, stable download and admin installation reports were already automatic;
only three website installation labels were hardcoded. No new Windows binary.

WindowsReleaseInfo reads the EXISTING public windows-customer-stable feed from
local disk on each render. It verifies the established fixed publicP256 pin,
latest/immutable manifest+signature agreement, the publisher's matching
accepted.json HTTPS receipt, and the same hard-linked immutable installer/size
as the generic stable URL. Reads are bounded; no network, writes, credentials,
85MB hashing per page, new timers or independent release state. Signature expiry
does not erase the identity of the last accepted release; this presentation
helper does not authorize an update or bypass existing updater checks.

All three website labels use this one verified version, including existing admin
preview through CmsV10OwnerMotion. Missing/mid-promotion/invalid metadata renders
normal versionless labels and unchanged download link; no stale hardcoded number
and no site503. Page already sends Cache-Control:no-store. Next accepted publication
updates labels on next render without another code/website deploy. Owner approval
and release gates remain the existing process. Other platform release work unchanged.

Dedicated PHP8.3 CI includes real signed fixtures and actual v10 render across two
successive releases, rejects partial/unsigned/mismatched/symlink files and a wrong
stable installer, checks generic fallback, and runs existing website markup tests.
The repository legacy CmsV10OwnerMotionTest currently fails before this layer:
manifest expects template blob ece0795, tracked template is c6ddc9b. No approval
manifest/template/security rule is rewritten for this task. Dedicated tests cover
this post-CMS layer against unchanged canonical markup; deployment must also
read-only render the REAL existing approved CMS revision as celikom-site.
This distinguishes an unrelated existing repository CMS baseline discrepancy
from release-label functionality; do not claim the legacy CMS suite passed.
Deployment must retain exact old renderer hash, private rollback backup, PHP syntax,
production service-user read+render verification. Record source/CI/deploy below.
