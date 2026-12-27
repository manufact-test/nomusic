# W230 — restore the existing Windows footer,0.24.101/48

The owner reports0.24.100 has a blank main status under the song. W229 exceeded
the requested deletion-only scope: it removed the existing mapping availability
fallback and introduced CurrentSourceMessage. Its tests explicitly expected that
blank state. The100 screenshot confirms installation; footer behavior is rejected.

Correction: CompactPopup.cs is byte-identical to public0.24.99 source
dee071b339f2ca6479c4d84032784a7ae32fe853 with ONLY the global moderation
append block removed. Restore original activelyReplacing/mappingOnly/originalPlaying
conditions, label precedence, literal wording and colors. Restore
CompactPlaybackPresentation.cs exactly to99. Remove the W229-only helper and
tests which demanded empty mapping status. Existing690 Windows tests retain the
legacy source/mapping/availability contracts. One-off source comparison checks the
entire CompactPopup and presentation files against99, allowing only the requested
moderation-block deletion. No UI copy rewrite, no new selector or source conditions.

Do not change native/audio, auth, contribution panels, typography, support,
updater mechanism, server, Yandex compatibility or runner infrastructure.
Version101/48 is packaging metadata only. Required independent checks and exact
signed owner-byte promotion through existing protected production environment.
Record CI/artifact/public evidence below. Do not claim runtime UI fixed until
owner checks101.
