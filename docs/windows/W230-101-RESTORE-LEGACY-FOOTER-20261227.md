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

## Verified correction and signed package

- Source `bb24cca5c190243a44d72fb977504b795b22e976`; complete Windows
  tree `d01d832d22e7ef2084c25435b8e0f2fac37b26cb`.
- Independent tree comparison against99 found exactly four changed Windows files:
  CompactPopup.cs (ONLY global moderation append deleted), GUI/Supervisor project
  version metadata, installer version metadata. All other Windows blobs, including
  CompactPlaybackPresentation.cs and Program.cs, exactly match99. No new selector,
  copy rewrite, source-proof rule, layout or color rule.
- Required exact-source runs all SUCCESS:
  CI52147659974; Windows/Linux integration52147659787; x6452147659983;
  publisher safety52147659756; Yandex5.12952147659783,
  5.130.152147659788,5.13252147659870,5.133.252147659739.
- Windows contract tests690 PASS; Supervisor39 PASS. The23 W229 tests demanding
  the new empty-state behavior were removed along with that incorrect helper.
- Owner [52147659784](https://github.com/manufact-test/nomusic/actions/runs/52147659784)
  SUCCESS, version0.24.101/sequence48/revision1.
- Transfer artifact17991526807, outer digest
  `39bde87ca4f8a509889f0bcb14dbd0171842a35bdd559b3af77f2bdf7784519f`.
  Stable artifact17991715640.
- Independent transfer download verified outer SHA256, exact six feed files,
  both P256 signatures with pinned public DER
  `46b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95`,
  installer PE0.24.101.0, complete85,186,704-byte EXE SHA256
  `5220e212218bac47927301d867cbb303466adeb774d6f3d5909335bb685036d2`.
- Native host and renderer remain exactly the public100 hashes; no audio code change.

## Concrete protected publication handoff

One-shot request52148026797 SUCCESS; it checked all eight exact-source runs,
Windows/release identity, owner artifact digest and ancestry before dispatch.
Actual production [52148124173](https://github.com/manufact-test/nomusic/actions/runs/52148124173)
prepare161252493171 SUCCESS, stage161252712057 WAITING. GitHub
pending_deployments confirms `windows-stable-production`.

Owner final step: **Review deployments → Approve and deploy** on actual run.
Do not approve on his behalf, rebuild, dispatch again or substitute an installer.
After approval monitor THIS run through protected stage and public HTTPS/full EXE
verification, then ask owner to verify ordinary100->101 update and legacy footer.
Public101 and runtime behavior are not yet claimed. Public100 remains baseline
until101 publication; screenshot proves100 installed but its footer was rejected.
