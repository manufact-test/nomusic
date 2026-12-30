# CELIKOM A1-524 — 100.17 / 24025645 PUBLISHED; HONOR 50 OTA AND ID-B RUNTIME PENDING

**24.12.2026 — ПОЛНАЯ ЗАЩИЩЁННАЯ ПУБЛИКАЦИЯ УСПЕШНА.** Публичная Stable **CELIKOM 100.17 / versionCode `24025645`**, APK подписан постоянным owner signer и доступен только штатным обновлением установленного приложения. **Установка на HONOR 50 не подтверждена; реальное ID-B не доказано**.

## Состав выпуска

Только A1-522 read-only ID-B: независимая связь `original Source parent MediaItem` и `Child invocation item` с fail-closed точными `Source/Wrapper/owner/configuration`. Child call proof и source anchor остаются строгими; никаких эвристик по таймингу, названию или значению. Добавлены JVM регрессии. **ID-A, все статусы и кнопки, audio/Player/MAIN-GOLD 24025620, FileInfo strict join, backend, админка, Windows и A1-514 не менялись**.

## Полная техническая цепочка, SUCCESS

| Этап | Результат |
| --- | --- |
| Source only и protected tests | [51564008558](https://github.com/manufact-test/nomusic/actions/runs/51564008558) SUCCESS |
| Signed owner build, attempt 1 | [51564008766](https://github.com/manufact-test/nomusic/actions/runs/51564008766) SUCCESS |
| Exact independent APK verification | [51565283617](https://github.com/manufact-test/nomusic/actions/runs/51565283617) SUCCESS |
| Isolated Floki CI stage (НЕ root) | [51565399291](https://github.com/manufact-test/nomusic/actions/runs/51565399291) SUCCESS, `A1_497_PRIVATE_SPOOL_READY` |
| Protected owner approval | [51565508116](https://github.com/manufact-test/nomusic/actions/runs/51565508116) SUCCESS, reviewer `manufact-test`, `android-stable-production` |
| Root spool import, independent approval verification, private receipt, HTTPS publish | [51567853752](https://github.com/manufact-test/nomusic/actions/runs/51567853752) SUCCESS |
| Safe no-op maintenance cleanup | [51568545184](https://github.com/manufact-test/nomusic/actions/runs/51568545184) SUCCESS |

### Exact release identity

- Source/build SHA: `0174120ed05789b7b001c01fbe876bf2b1829295`. APK package: `pro.celikom.yandex.nativeclonelab`; versionName: `100.17`; versionCode: `24025645`; mode: `UPDATE_EXISTING`.
- APK SHA-256: `3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757`; APK size: **72 568 870 bytes**.
- Persistent signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Owner build artifact ID `17759521129`, ZIP digest `0f563eadca5752213601e95550966fcfbd49c3c15de6f340d77d5f4752a11cae`, 52 690 347 bytes.
- Exact verify metadata artifact ID `17759329101`, ZIP digest `a1384060551b260a607b23a9665a89b4611e699d033f09747bb5dceedf07fe29`, 465 bytes; verify run SHA `d494eaf2e7060114580e85cb5519022959aac31f`.
- Approval request SHA `6de2f4869ee6a70770d78da6232f1a8c03112b8e`; marker `main:.github/release/android-a1-customer-stable.json` pinned approval run `51565508116`, build run `51564008766`, exact SHA and code.
- Root publication commit `3ddd4a29e78ccd0c00f84f69f58fa3c9711087d8`, root run `51567853752`; cleanup commit `1d5e972334acb5a283308d38b85acad8b868bd6a`, cleanup run `51568545184`. No open root maintenance operation; root timer active.

### Public HTTPS

- Stable feed: `https://celikom.com/updates/android/a1-stable.json`
- Immutable APK: `https://celikom.com/releases/android/a1/24025645-3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757.apk`
- Generic Stable APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`

Root's log independently confirms `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_523_10017_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED` and `A1_523_10017_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Cleanup log independently confirms `A1_523_10017_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION` and `FLOKI_MAINTENANCE_OPERATION_OK`.

## Следующее действие: HONOR 50

Пользователь обновляет через CELIKOM → **Обновления → Проверить обновления → Скачать и установить**, без ручного APK и без сброса данных. Проверить работающий `version_code=24025645`; включить «Мою волну», переключить 10–15 разных песен, некоторые 15–20 секунд. Экспортировать **полный** диагностический TXT.

Сверить `A1_513_IDB_CHILD_CALL_PROOF`, `A1_513_IDB_CHILD_BIRTH`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`; exact `setter → Source → Child → Descriptor → Factory → DataSource → selected Period → MediaItem`; exact issuer/FileInfo/producer; публичный ID, название, исполнитель и альбом должны быть именно для одной выбранной текущей песни, не соседнего prefetch. Поскольку 100.16 давала 13 exact Child proofs и 0 Child births, внимание новому `CHILD_BIRTH_STORED_DISTINCT_SOURCE_PARENT_EXACT_CONTEXT` и остальным причинам отказа. **Не считать успешный source CI доказательством runtime ID-B.**

Любая следующая правка — только узкая read-only диагностика по фактическому логу. Существующую ID-A/UI/audio архитектуру не трогать; не интегрировать ID-B в админку или зелёные статусы до полного доказательства и отдельного задания владельца.

Refer to [A1-522 source research](CELIKOM-A1-522-10016-IDB-EXACT-SOURCE-PARENT-DISTINCT-CHILD-SOURCE-ONLY-20261224.md), [A1-523 preapproval snapshot](CELIKOM-A1-523-10017-OWNER-APPROVAL-WAITING-20261224.md), [A1-497 release procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md).
