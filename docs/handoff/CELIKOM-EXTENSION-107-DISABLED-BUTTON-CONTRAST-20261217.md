# Extension 0.4.107 — readable disabled Original button

17 December 2026. Owner reports 0.4.106 functionality is good and requests only
a more visible disabled Restore Original button for a sunlit monitor. Keep the
button unclickable. No behavior, audio, timing, authentication or other platform
changes are authorized/needed here.

Visual change is limited to one popup CSS selector:
`button[data-action="restore"]:disabled`. Remove inherited whole-button opacity
for this selector, use muted text #99aaa3 and a visible gray-green outline
#60736b. Existing background #141b1f remains. Text/background contrast is 7.16:1;
outline against popup background #0b1013 is 3.79:1. Enabled style and other
buttons are unchanged. Existing HTML disabled attribute and live control guard
from 0.4.106 remain unchanged; brighter appearance does not enable the action.

Version metadata only is updated elsewhere. No new tests for a CSS color edit;
existing 570 extension tests, build, manifest and security pass locally. Actual
appearance on the owner's monitor is pending. Private source/build/HTTPS proof
follows below after release verification. No customer/Store publication.

## Verified private owner delivery

- Exact source `d4d27366b6a8e12fbf396b94e3af208b10f05360`.
- Floki build `50146991240`, job `154634185710`: SUCCESS; 570 tests,
  build/manifest/security, checksum/origin/private spool and actual Chromium
  decoded-media regression passed. No Chrome/runner repair was made.
- Independent trusted private-spool verification `50147256845`, job
  `154635131242`: SUCCESS before owner approval.
- Owner-channel approval `5d67a1e0a99bd6135919602e6b3de0586e20e7c9`.
- Trusted delivery `50147523451`, job `154636069289`: SUCCESS.
  Receipt `owner-only / https_verified=true`; versioned/latest anonymous 401
  and authorized 200 downloads verified with full bytes/SHA256. Independent
  Work request also observed versioned anonymous 401.
- Receipt time: 17 December 2026 20:14:40 UTC / 23:14:40 Moscow.
- ZIP 2,517,039 bytes; SHA256
  `ccecde412a33e8f35306be95f0cc06e195c0806c345570d6b90222176fe7bdba`.
- Owner download:
  https://celikom.com/downloads/extension/celikom-extension-0.4.107.zip
- Private owner candidate only; `public_stable` remains null. No customer/Store
  submission. Actual appearance acceptance on the owner's monitor is pending.
- Replace files in the existing unpacked-extension folder, reload extension
  and Yandex tab once; preserve the installation/local session.
