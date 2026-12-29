# CELIKOM A1-600 — 100.62 / 24025690: Suggest status survives temporary Source join gaps

**Состояние документа:** PR #179 merged into `main` as `ffb61e133c80bb6a99a98e4921fe5713cdcbc7a4`; all source-only/prebuild CI passed. The private APK build is being triggered separately now. This document does not claim device runtime acceptance.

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
The private build was intentionally skipped in the validation commit and is now triggered by a separate main commit containing `[build-only-a1-497]`.

## 5. Private candidate

- CELIKOM **100.62 / versionCode 24025690**.
- Package: `pro.celikom.yandex.nativeclonelab`.
- `UPDATE_EXISTING` over installed 100.61 / 24025689, no uninstall/data wipe.
- Same owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Private encrypted GitHub Actions delivery only. No public Stable/OTA/Floki/Store release and no first-install.

## 6. HONOR 50 acceptance after APK

1. Install 100.62 over 100.61 without uninstalling or clearing data.
2. Test «Зачем мне — ТРАВМА, safetypleace» ID-B `141248783` and «Вечно молодой — ГРАНЖ» ID-B `14705437`.
3. For each, open/close Suggest from the Android shade at least 20 times, alternate with logo entry, and verify that a fresh `NONE/NONE` GET keeps the button active through a temporary Source join gap.
4. Tap once: no more than one POST. If ID-B actually changes, old GET must not authorize the new song. Test A→B→A and account/owner changes.
5. Verify `PENDING` / `REVIEWED` cards remain correct and cannot create duplicate POSTs.
6. Verify top `Загрузить версию` still works independently.
7. Test A1-598 audio refresh separately. Until the owner tests it on device, audio is neither PASS nor FAIL.

If a failure remains, collect a fresh diagnostic TXT. Do not edit ID-A, ID-B identity resolver, or audio core as a workaround.
