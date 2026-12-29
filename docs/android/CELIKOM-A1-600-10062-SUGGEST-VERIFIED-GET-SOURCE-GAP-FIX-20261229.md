# CELIKOM A1-600 — 100.62 / 24025690: Suggest status survives temporary Source join gaps

**Состояние реализации A1-600:** PR #179 merged в `main` commit `ffb61e133c80bb6a99a98e4921fe5713cdcbc7a4`; все source-only/prebuild checks прошли. Владелец уже проверяет CELIKOM 100.62 / 24025690 на HONOR 50.

**Отдельное runtime-наблюдение после установки 100.62:** владелец сообщил о двух редких случаях, когда внутренняя кнопка «Отправить предложение» становилась визуально тусклой/неактивной после ухода с песни и возврата к той же песне; в другие заходы она работала. Это новое наблюдение пока не объяснено и не считается исправленным этим PR. См. `CELIKOM-A1-600-10062-HONOR50-RUNTIME-FOLLOWUP-20261229.md` и обновлённое первое сообщение `CELIKOM-A1-600-START-NEXT-CHAT-20261229.md`. Новых правок, APK 100.63 или runtime PASS по этому редкому сценарию пока нет.

## 1. Симптом и подтверждённая причина

На двух проблемных песнях кнопка «Отправить предложение» отображалась корректно неактивной, но оставалась заблокированной даже после успешного серверного ответа:

- «Зачем мне — ТРАВМА, safetypleace», ID-B `141248783`, selected-song revision 16.
- «Вечно молодой — ГРАНЖ», ID-B `14705437`, selected-song revision 19.

В обоих случаях диагностика фиксирует успешный exact-ID-B status GET с `requestStatus=NONE` и `audioStatus=NONE`. Позже очередной background warm не мог повторно присоединить временно отсутствующий Source/MediaSession owner tuple. После этого код сбрасывал ранее успешный результат через `contributionPresence.observe(null,...)`. При повторном открытии WebPanel UI получал `UNKNOWN`, поэтому кнопка оставалась disabled.

Это не отказ сервера и не ошибка самой песни. Ранее подтверждённый результат терялся из-за временного провала повторной проверки Source.

## 2. Что изменено

1. **Сохранение свежего GET при кратком Source gap.** В `NativeCelikomBackgroundPresence.scheduleContributionWarm()` для неизменившегося объекта песни, revision, ownerEpoch и accountScope сохраняется ранее подтверждённый `View` с положительным `verifiedSerial`, если текущий Source ID временно недоступен. Старый результат не сохраняется при смене песни, revision, владельца, аккаунта или при обнаружении другого ID-B. Реальный новый ID-B проходит прежний `observe()` и инициирует новый GET.
2. **Удалён повторный live Source resolve до POST.** `resolveVerifiedContributionForSuggest()` повторно проверяет тот же свежий `VerifiedGet` и неизменность song/account/revision, но больше не делает отдельный повторный `currentA1513IdBForStatusRead()`. Это не новая идентификация и не новый GET.
3. **Один окончательный ID-B gate.** Убран промежуточный Source recheck после callback в `NativeCelikomWebPanel`. В `NativeOwnerControlPlane.requestTrack()` current-track predicate теперь выполняется один раз после получения auth token и непосредственно перед POST, а не до и после token acquisition. Финальная проверка сравнивает текущий exact ID-B с ID-B из принятого свежего GET.
4. Удалены дублирующие отрицательные grant checks из Suggest callback: те же состояния уже входят в `canSuggestWindow()`.

## 3. Границы безопасности и неизменённые части

- ID-A и ID-B resolver/identity proof algorithm не менялись.
- Не менялись `NativeIdBCurrentSongIdentity`, `NativeTrackContributionPresence`, `NativeWindowSongPresence`, `ExitCallsiteWitness`, Source creator resolution, publisher ID, owner/account identity, revision model и их защищённые тесты.
- Сохранён один окончательный exact live ID-B check непосредственно перед HTTP POST. Свежий GET сам по себе не отправляет предложение.
- Только свежий серверный `NONE/NONE` GET может разрешить Suggest. `PENDING`, `REVIEWED`, `APPROVED`, stale GET, смена аккаунта/песни/revision и неактуальные callback не превращаются в разрешение POST.
- Upload / «Загрузить версию» остаётся отдельным действием.
- Не менялись аудиоядро, ID-A/ID-B определения, FileInfo, Cipher, Exo, DataSource, renderer, MediaPeriod, source selection, аудиокэш, Start/Stop, playback, API, сервер, админка, Windows, Chrome extension, Stable, OTA, Floki и магазины.
- A1-598 approved-source audio refresh не менялся и не считается проверенным.

## 4. Регрессионные проверки

Добавлены/обновлены source contracts:

- `webpanel-current-song.test.mjs`: тот же fresh exact-ID-B GET переживает same-song Source join gap; реальная смена аккаунта/песни остаётся закрывающим условием; в Suggest action ровно один live Source check; он расположен после auth token и перед POST.
- `test_a1_563_idb_contribution_status.py`: проверяет сохранение verified GET при null Source join, отсутствие повторного ID-B resolve в pre-submit handoff и единственный финальный Source gate.
- Обновлены blob approvals для изменённого background status consumer и private version gates.

**CI status:** PASS. Results:
- [A1-562 source-only + JVM](https://github.com/manufact-test/nomusic/actions/runs/52509998789) — PASS
- [A1-506 UI/current-song regressions](https://github.com/manufact-test/nomusic/actions/runs/52509998732) — PASS
- [A1-600 private prebuild validation](https://github.com/manufact-test/nomusic/actions/runs/52509998702) — validation PASS; build intentionally skipped
- [A1-563 protected ID-A/ID-B and Android Java compile](https://github.com/manufact-test/nomusic/actions/runs/52509998688) — PASS

**Private build:** [Actions #52511020861](https://github.com/manufact-test/nomusic/actions/runs/52511020861) SUCCESS; encrypted artifact ID `18140992420`. The workflow completed APK package, signature, version and provenance gates. CMS decryption is pending the matching private key.

## 5. Private candidate and build facts

- CELIKOM **100.62 / versionCode 24025690**.
- Package: `pro.celikom.yandex.nativeclonelab`.
- `UPDATE_EXISTING` over installed 100.61 / 24025689, no uninstall/data wipe; `first_install_authorized=false`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Build #52511020861 SUCCESS, artifact ID `18140992420`. Expected plaintext APK: **72,667,174 bytes**, SHA-256 `e5f85d1ecb6d0c307b6585a482e7d7137b1658f36b22db5e18c841ce9b9ec3aa`. Encrypted CMS SHA-256 `bddeea82261b1b035fb3aaffc32ff23de3a3fd4e16ccec92e7da12d01c7f5098`.
- Recipient certificate SHA-256: `AA:66:FE:E5:F9:B9:15:2B:62:96:82:3E:37:91:6D:FE:C8:72:ED:E6:AD:DD:E3:29:5F:B8:40:04:61:55:4E:24`.
- No public Stable/OTA/Floki/Store release and no first-install.

## 6. Delivery blocker — recipient private key required

The GitHub Actions artifact contains CMS EnvelopedData, not a plaintext APK. The manifest/provenance provide the expected APK hash and size, and the workflow verified the produced APK before encryption. However, the matching private key for recipient certificate SHA-256 `AA:66:FE:E5:F9:B9:15:2B:62:96:82:3E:37:91:6D:FE:C8:72:ED:E6:AD:DD:E3:29:5F:B8:40:04:61:55:4E:24` is not present in the accessible CELIKOM Library/Project/Conversation files. The available Android signing P12 has a different certificate and was not used. Do not try another unrelated signing key.

**Next:** owner must place the matching PKCS#12/PEM recipient private key in the private CELIKOM Library (or provide an approved secure plaintext delivery route). Then decrypt the existing artifact, verify exact plaintext SHA/size/package/version/signer, upload the APK to CELIKOM Library and share the Library download link. No rebuild is needed.

## 6. HONOR 50 acceptance after APK

1. Install 100.62 over 100.61 without uninstalling or clearing data.
2. Test «Зачем мне — ТРАВМА, safetypleace» ID-B `141248783` and «Вечно молодой — ГРАНЖ» ID-B `14705437`.
3. For each, open/close Suggest from the Android shade at least 20 times, alternate with logo entry, and verify that a fresh `NONE/NONE` GET keeps the button active through a temporary Source join gap.
4. Tap once: no more than one POST. If ID-B actually changes, old GET must not authorize the new song. Test A→B→A and account/owner changes.
5. Verify `PENDING` / `REVIEWED` cards remain correct and cannot create duplicate POSTs.
6. Verify top `Загрузить версию` still works independently.
7. Test A1-598 audio refresh separately. Until the owner tests it on device, audio is neither PASS nor FAIL.

If a failure remains, collect a fresh diagnostic TXT. Do not edit ID-A, ID-B identity resolver, or audio core as a workaround.
