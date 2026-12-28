# CELIKOM — A1-589 / 100.55 / 24025683 — приватное исправление status-only ID-B, handoff 28.12.2026

**Статус:** SOURCE/JVM/OWNER BUILD PASS; HONOR50 RUNTIME PENDING. Не считать проблему закрытой. Версия 100.54 / 24025682 не прошла тест.

## Диагностические выводы и предел доказательств

- HONOR50 100.54, `CELIKOM-A1-Diagnostics-1798465128798.txt`: первая Source s1 находилась и читалась, но `SELECTED_CHILD_NOT_READY` / `CURRENT_SELECTED_MEDIAITEM_NOT_PROVEN`; позднее `WEAK_REFERENCE_OR_SESSION_CHANGED`. Создание Period/child ещё не означает, что selected child подтверждён в активном Timeline. Исторический A1-587/588 wake не гарантировал дополнительной status-only проверки при последующей готовности выбранного оригинального MediaItem. В старой диагностике потеряно 3563 события; точное место первого пропуска события строго не доказано.
- Между альбомом и «Моей волной» `NO_EXACT_IDB_PROOF`, `SOURCE_READY_SESSION_NOT_JOINED`: последняя строка в BackgroundPresence возникает и при полностью отсутствующем ID-B proof, а не только при несинхронном MediaSession. Нельзя на её основании признавать причиной один лишь session join. Источник и новый session-bound latch проверяются независимо; старая MediaSession не получает новый Source ID.
- Epoch17, альбом, `NO_EXACT_ISSUER_EVIDENCE`: точное совпадение issuer FileInfo/Track из источника не доказано. Подставлять ID из метаданных либо другого Source нельзя. Добавлена безопасная ограниченная диагностика `A1589_ISSUER_GATE`, но не обход issuer; статус до нового реального подтверждения fail-closed. Это **отдельная остающаяся runtime гипотеза**, а не подтверждённое исправление issuer.
- A1-588 `identityWakePending` доказанно обрабатывал coalesced wake; сохранён **побайтово без изменений**.

## Реализация A1-589

1. В `ExitCallsiteWitness.currentA1513IdBForStatusRead` на уже существующем статусном запросе, только если latch ID-B пока не разрешился, запускается `attemptA1589CurrentExactStatusRead`. Отсутствие proof не превращается в «NONE» или чужой ID.
2. Требуется живой тот же owner epoch и `CURRENT_CUSTOMER_SONG` object/revision, совпадение текущего original Source/Track/wrapper/album/setter, строго выбранный original MediaItem от неизменённого `NativeRendererStreamEvidence` и его `exactCurrentOriginalMediaItemForPeriod`.
3. Обязательно присутствует **предыдущий реальный signed A1-562 positive DataSource.read join**, полученный `findA1562SignedReadJoin`; нельзя создавать его на статусном пути. A1-513 классификация `classifyA1513IdBCurrentPeriodItem` и issuer сохраняют строгую проверку. Только `rememberA1513StatusReadIdentity` обновляет status latch, не одноразовые submission права.
4. Existing `wakeA1587FirstLateStatus` может повторно отработать лишь на живом первом setter epoch1, никакой новый таймер/бесконечный retry не добавлен. Дополнительные диагностические события: `A1589_STATUS_READ_REPLAY`, `A1589_ISSUER_GATE`.
5. Изменены только `ExitCallsiteWitness.java`, regression `NativeIdBStatusReadLatchTest.java`, status-only CI contract `test_a1_563_idb_contribution_status.py` и строго scoped private version/gates. `NativeCelikomWebPanel.java`, `NativeCelikomBackgroundPresence.java`, `NativeIdBCurrentSongIdentity.java`, `NativeTrackContributionPresence.java`, `NativeRendererStreamEvidence.java` имеют одинаковый Git blob SHA с источником 100.54. Golden audio, ID-A, FileInfo/Cipher, POST/Upload не редактировались.

**Код/история:** `65756d0a5c4d17920acb79f9a720f6bff719ab62` первоначальная status логика; `43bf1bd543cff13c113c6b414f61cf22ace53882` изоляция от защищённого POST-validator scope без ослабления CI; `cc38415bf4fb49e0d9f8a1bffe76f33f16000dbf` исправление имени read-only issuer diagnostic поля; `97a71c59c29512dfed0596c181f8c50e0192d74a` строго отдельная подготовка версии 100.55; `cf9a6339439c20ef87181be1fddc20bd5222d2b1` единственный private owner build trigger. Старые неуспешные CI попытки отработаны, финальные зелёные; bypass проверки не применялся.

## Тесты, сборка, точные артефакты

- A1-562 Golden/source/owner prebuild: [GitHub #52310859180](https://github.com/manufact-test/nomusic/actions/runs/52310859180), SUCCESS.
- A1-563 Android compile/JVM/status and UI/DOM regressions: [GitHub #52310858961](https://github.com/manufact-test/nomusic/actions/runs/52310858961), SUCCESS.
- A1-506 DOM отдельного UI изменения нет: WebPanel Git blob `015529a2fcb7cf8e358f9ea3e414ea21259fb6ba` неизменен с 100.54; исторический [UI/DOM run #52295020337](https://github.com/manufact-test/nomusic/actions/runs/52295020337) SUCCESS.
- Private owner Actions: [#52311859968](https://github.com/manufact-test/nomusic/actions/runs/52311859968), `validate-private-target-generators=SUCCESS` и `build-and-deliver=SUCCESS`. Код/пакет commit `cf9a6339439c20ef87181be1fddc20bd5222d2b1`. Artifact ID `18057238335`, `celikom-a1-497-24025683-update-center-owner-test-private`; ZIP содержит ровно один APK, README, provenance, scope proof и hashes.
- Direct APK (извлечён и передан пользователю отдельным файлом): `CELIKOM-A1-589-10055-UPDATE_EXISTING.apk`, **72 654 886 bytes**, `SHA-256=55f872c428ded995f0c36ce8a8b15cbe63bed6bd0328f44b297368b507b4cee4` (сверено по реальным байтам/receipt/SHA256SUMS).
- APK manifest package `pro.celikom.yandex.nativeclonelab`, code `24025683`; manifest vendor versionName `2025.10.4 #120.1gpr` (не путать с логическим номером CELIKOM 100.55). Подпись APK v2/v3 certificate SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` независимо извлечена из APK и совпала с 100.54.
- Receipt: `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`, `native_runtime_tested=false`. Ни Stable, ни OTA, ни сайт, ни backend, ни Chrome, ни публикация не менялись. Перезапись закрытого лога/raw пользовательского TXT в GitHub запрещена.

## Тестирование на HONOR 50 — ОБЯЗАТЕЛЬНО

Поставить **только поверх установленной 100.54, без удаления/сброса данных**. Минимум 5 холодных стартов, с разными первыми треками: должна появляться корректная статусная метка без ручного переключения. Многократно повторить «Моя волна» → альбом → трек альбома → «Моя волна», 20+ переключений, A→B→A, с VPN/без VPN, проверить NONE/PENDING/REVIEWED/UNKNOWN и Suggest сразу и через 20+ секунд. Не должно быть чужих ID/статусов, прыжков кнопки, дублирующих POST или проблем аудио. Экспортировать **полный** `CELIKOM-A1-Diagnostics-*.txt` с `A1589_STATUS_READ_REPLAY`, `A1589_ISSUER_GATE`, `A1587_FIRST_*`, `A1_585_STATUS_ARCHIVE`, `IDB_PRESENCE_ID_RESOLVE`, `IDB_PRESENCE_GET`, включая счётчик GAP.

**Только пользовательский HONOR50 runtime PASS закрывает A1-589**. Пока статус OPEN / PENDING. Если issuer epoch17 снова без proof, не делать fallback — новая диагностика укажет exact issuerEvidenceStatus. При откате от 100.55 Android потребует специальный higher-code rescue: обычный downgrade `versionCode` не проходит.

## Источники и безопасный scope

[Исходное A1-589 ТЗ](CELIKOM-A1-589-10054-RUNTIME-FAIL-ROOT-CAUSE-AND-10055-IMPLEMENTATION-TZ-20261228.md), [NEXT-CHAT](NEXT-CHAT.md), [версионный журнал](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md).
