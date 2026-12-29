# CELIKOM — Source disclosure transfer checklist

Internal checklist. NEVER copy this document to the public source repository.

1. Source scope: LSPatch v1.2-487 and exact Vector core + recursively pinned dependencies. No unapproved CELIKOM module source.
2. Public folder `public-source-export/` has exactly 7 text files until adding the source archive.
3. Contact email in public README: celikom.music@proton.me (only allowed project email).
4. Preserve upstream license texts, copyright holders and third-party notices even when they have names/emails. Never remove legally required upstream attribution.
5. No internal identities, old company names, personal emails, host IPs, secrets, signing material, private source, local filesystem paths, or private repo links.
6. Generated upstream archive must include original LSPatch and Vector source, complete nested submodules, build scripts and legal notices. Source links alone do not guarantee GPLv3 compliance.
7. GPL combined-work scope of embedded CELIKOM module remains UNRESOLVED; do not claim Corresponding Source complete or flip release gate to PASS.
8. Prepare NEW repository from exported directory as clean initial import without `.git`, old branches, pull requests, actions artifacts, old authors and committer emails; confirm new commit author and committer details before publishing.
9. Move/close legacy repo only after approved transfer and owner permission; changing its visibility will not erase old mirrors or clones.
10. No merge into `main`, public push, release, transfer, or repackaging until owner separately authorizes each relevant action.
