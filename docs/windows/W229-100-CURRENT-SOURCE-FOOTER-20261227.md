# W229 — Windows0.24.100/47: playback-source footer

## Выпуск завершён — 27 декабря 2026

Production [52107198042](https://github.com/manufact-test/nomusic/actions/runs/52107198042)
**SUCCESS**. Подтверждение владельца записано; stage161121908849 и публичная
HTTPS-проверка161127654079 завершены успешно. Публичный канал отдаёт0.24.100/47.
Повторное подтверждение, пересборка и повторный dispatch не нужны.

Независимо скачаны публичные latest/immutable манифесты с подписями и полный
установщик85,177,681 байт. Всё совпало с подписанным owner-пакетом; обе P256
проверены доверенным ключом. SHA256 EXE:
`d657fac409e0eff1ef43eb69d4cf385de8bb082662a5c7494d14e200a142fcc0`.

Задержка после подтверждения была в общей очереди Floki: оба runner занимали
браузерные проверки старых сборок расширения52105596476/52106264935.
Они завершились по штатному15-минутному лимиту; Windows stage получил ci02
в12:32:21UTC и прошёл без изменений пакета. Службы/worker не перезапускались,
Android не прерывался, защита выпуска не обходилась. Общий maintenance request
соседнего чата для extension120 прочитан и не изменён.

Реальное обновление99->100 и UI на компьютере владельца ещё не подтверждены.
Все WAITING ниже — исторические состояния до завершения публикации.

Owner requested removal of proposal/upload/moderation duplicates below the current
song. Baseline0.24.99 is published (51938543924 SUCCESS) and shown on his screenshot.

Only current-source presentation changes. Remove the moderation suffix/block and
the mapping-only availability fallback from CompactPopup's footer. CurrentSourceMessage
returns only verified playing original or verified playing CELIKOM; unknown/stale/
paused/stopped/disabled states cannot claim an audible source. Existing pause,
connection/update guidance and real failure handling remain intact. Presence
fetching, caches, contribution guards and green result panels inside both buttons
remain unchanged. Do NOT change backend, audio/native, auth or updater mechanisms.

Regression cases cover requested/reviewed/pending/none/approved/checking/error with
original and unknown sources, real replacement, mapping-only, pause/stop, stale/
disconnected/disabled player, and retained button statuses. Keep typography and
support diagnostics from.99 unchanged. Ordinary main/signed owner/independent
artifact checks and existing protected public release; no manual/private installer
substitution. Require byte-identical Windows source CI/x64/vendors.129/.130/.132/.133, signing,
P256/PE/package/native identity and exact artifact reuse. Record final evidence below.

## Verified release identity

- Final owner source: `43c9937df3d5ee4e346168b42545e90b42470971`.
- Owner-only run: [52105685316](https://github.com/manufact-test/nomusic/actions/runs/52105685316), SUCCESS, revision2.
- Superseded revision1 run52105209796 must never be promoted.
- Version0.24.100, signed sequence47, installer PE0.24.100.0.
- Package85,177,681 bytes; SHA256
  `d657fac409e0eff1ef43eb69d4cf385de8bb082662a5c7494d14e200a142fcc0`.
- Transfer artifact17974757497, outer SHA256
  `b9df9772cf849acb7d8d8b296430c65ae801f76c5d503f7ee95dc1d7c43d3d5f`.
- Independent download verified the outer digest, one transfer archive, exact six
  allowed feed files, pinned public DER SHA256
  `46b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95`,
  both P256 signatures and complete EXE hash/size. Manifest/signature pair identical.
- Native host unchanged:
  `9be7bff0e648e690af12c2de1d48935a0c08d1af41ca4c122844ba88cd022cd0`.
  Renderer unchanged:
  `8a245e7d2e23e2aa227a883624e60c283af1c640ee92c7caa43f84e7c64debff`.
- Complete Windows tree
  `42bf501e6e9f28ba477d44339efbcff879237186` identical at initial
  source6674f7b6, final owner43c9937d, shared-test correction55783086,
  and subsequent Android-only main ecbd2371.
- Windows tests: W15_NATIVE_CONTRACT_PASS713; independent supervisor39;
  GUI and supervisor warnings-as-errors builds pass. Isolated Linux x64 build
  52105209808 SUCCESS with0 warnings/errors.
- Exact Yandex builds5.129,5.130.1,5.132,5.133.2:
  52105209784,52105209753,52105209797,52105209850 SUCCESS.
- Shared CI52106264938 SUCCESS. Initial failures were missing final LF in two
  Android handoff documents (fixed formatting only) and the existing shared
  extension browser smoke expecting a removed catalog footer. Concurrent
  extension work corrected that test in55783086; no Windows implementation drift.
- Publisher static safety gates52105209806 SUCCESS.
- W98 integration52105685293 SUCCESS: Windows job161116767530 and Linux
  job161116767770 both SUCCESS.

## Runner queue investigation

Read-only maintenance52106404663 SUCCESS. Both Floki listeners and workers
were active; the installed dispatch guard and timer were healthy and correctly
skipped expired events while workers were present. No restart, kill, credentials
read, guard weakening or Android intervention. Queued work began normally.
Only the existing maintenance request script was replaced with the read-only
audit; publication/auth/audio code was not changed.

## Publication procedure

One-shot request52107002590 uses the existing production environment, exact owner
run52105685316 and exact transfer digest, with no rebuild. It requires successful
sharedCI/W98/x64/publisher/four-vendor checks, their pinned source commits and
identical full Windows trees and workflow recipes. It also checks main ancestry,
release recipe and owner configuration identity. Cross-commit evidence is allowed
only after byte identity, because independent extension/Android chats share main.
No bypass of a failed check or production approval.

Do not dispatch again, rebuild or provide a substitute installer. After owner
approval continue the SAME production run through public HTTPS manifest/signature,
complete EXE verification, then ordinary in-app99->100. Runtime UI and in-app
installation require the owner's post-release confirmation.

## Final protected handoff — 27 December2026

- One-shot request [52107002590](https://github.com/manufact-test/nomusic/actions/runs/52107002590)
  SUCCESS, all eight required runs checked.
- Actual production run [52107198042](https://github.com/manufact-test/nomusic/actions/runs/52107198042),
  source main887e8293b31cf8817edd12f56ccb2e1613a96180 with identical Windows tree.
- Prepare161121622301 SUCCESS; existing publish_floki/stage161121908849 WAITING.
  GitHub pending_deployments explicitly confirms `windows-stable-production`.
- Owner action: open actual production run, **Review deployments → Approve and
  deploy**. Approval was not performed on the owner's behalf.
- Public0.24.100 and installed runtime are NOT yet claimed. After approval,
  monitor this run only until protected stage and public customer HTTPS verifier
  complete, then owner checks ordinary in-app99->100 and the two footer states.
- Public0.24.99/46 remains the last confirmed published baseline.
