> Исторический документ перед owner approval. **100.16 уже опубликована как Public Stable, очистка выполнена.** Актуально [A1-520](CELIKOM-A1-520-10016-PUBLISHED-OTA-AND-IDB-HONOR50-HANDOFF-20261224.md).

# CELIKOM A1-519 — 100.16 / 24025644: подписана и проверена, ждёт owner approval (24.12.2026)

## Точное состояние

- **Владелец отдельно разрешил сделать новую подписанную версию.** A1-518 source-only запрет на выпуск в предыдущем документе исторически завершён; он не разрешает никакие дополнительные изменения за рамками ID-B.
- Public Stable **100.15 / 24025643**, пока не публиковать 100.16 до owner approval. HONOR 50 был подтверждён установленным на 100.15 свежей диагностикой `CELIKOM-A1-Diagnostics-1798100975625.txt`. Работа ID-B ещё не доказана; админка/зелёные отметки закрыты.
- Candidate: **CELIKOM 100.16 / 24025644**, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING`, persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Точный source/build commit:** `a61e4487e7e6c69018b4b0e7f1d0d3de453f962a`; подписанная сборка [51549079214](https://github.com/manufact-test/nomusic/actions/runs/51549079214) SUCCESS attempt 1; owner APK size **72 568 870 bytes**, SHA-256 `9664679d808c7e88a348438941d72c25514c7ba4590c94d6b50617b23950911a`.
- Private Actions artifact: ID `17753891024`, name `celikom-a1-497-24025644-update-center-owner-test-private`, ZIP digest `e1453c1b78146472a0dec44ad59b415ba601e3ac31a98d22c70459ecb6790f6d`.
- Source-only validation [51548874626](https://github.com/manufact-test/nomusic/actions/runs/51548874626) SUCCESS; builder precheck [51548874697](https://github.com/manufact-test/nomusic/actions/runs/51548874697) SUCCESS (build job skipped); Android source/JVM from tagged commit [51549079153](https://github.com/manufact-test/nomusic/actions/runs/51549079153) SUCCESS.
- **Independent signed APK verification:** [51550360297](https://github.com/manufact-test/nomusic/actions/runs/51550360297) SUCCESS; verification metadata artifact ID `17752303903`, ZIP digest `aae1febe82295040a4aa414f0f2c75787dcae74417c96854bfac81386edbf847`.
- **Isolated Floki CI stage (NOT root publication):** [51550468127](https://github.com/manufact-test/nomusic/actions/runs/51550468127) SUCCESS, markers `A1_497_BOTH_EXACT_SIGNED_AND_VERIFIED_ACTIONS_RUNS_PASS` and `A1_497_PRIVATE_SPOOL_READY`, temporary downloads erased.
- **Protected owner approval request:** [51552579782](https://github.com/manufact-test/nomusic/actions/runs/51552579782), `verify-owner-request` SUCCESS, `approved-publication` **WAITING** for environment `android-stable-production`. Request source branch is `feature/android-main-update-center-20261220` only for owner approval; product is in `main`.

## Единственное действие владельца

Открыть **https://github.com/manufact-test/nomusic/actions/runs/51552579782** → **Review deployments → Approve and deploy**. Не просить владельца запускать workflow, устанавливать APK вручную или изменять JSON. Успех approval не означает публикацию.

## После сообщения «нажал»

1. Прочитать фактический GitHub run 51552579782, убедиться в **SUCCESS** protected deployment, наличии точного marker в `main:.github/release/android-a1-customer-stable.json`; ничего не записывать в marker вручную.
2. По [A1-497 secure procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md) выполнить root import одного выбранного APK из GitHub artifacts через одноразовый Floki maintenance payload. Проверить source SHA, signer, package, versionCode, SHA, размер, независимый approval и root HTTPS owner receipt. Не считать изолированный CI spool root spool.
3. Только после root gated promotion подтвердить public immutable APK, generic stable APK, `https://celikom.com/updates/android/a1-stable.json`, exact SHA and size по HTTPS, root timer active.
4. Обязательно заменить `.github/deploy/floki-maintenance-request.sh` на safe no-op, дождаться успешного cleanup run и маркера `A1_..._ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`, обновить APK ledger и handoff.
5. Только затем владелец ставит 100.16 через Update Center на HONOR 50; собрать свежую TXT диагностику и проверить ID-B в My Wave на 10–15 выбранных песнях. Не считать ID-B исправленным без доказанных ID/названия/исполнителя/альбома той же песни, без смещения и prefetch.

## Изменения 100.16

A1-518: только изолированный ID-B, отдельный Wrapper ctor Descriptor допускается как `A1518_IDB_PROVISIONAL_DISTINCT_CTOR_WRAPPER_EXACT_DESCRIPTOR` при точном descriptor/source/creator-scope свидетельстве; до полного selected Period + Factory + DataSource + MediaItem он не даёт ID-B. ID-A, availability/status, buttons, FileInfo strict join/network, воспроизведение, Player, MediaSession, My Wave, Windows и админка не менялись. Типографика `к\u00a0установке` выполнена ранее в 100.15, повторных UI изменений нет.
