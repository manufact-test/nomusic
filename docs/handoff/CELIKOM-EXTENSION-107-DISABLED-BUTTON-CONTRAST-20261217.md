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
