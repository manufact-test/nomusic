# CELIKOM Android Update Center — A1-496 / 24025621

## Актуальное продолжение 20.12.2026 — owner feedback и следующая объединённая задача

- A1-496 24025621 **построена и подписана** на source `65e67baae514c8f249a88449403dc54b30d01d00` через [run 50660908059](https://github.com/manufact-test/nomusic/actions/runs/50660908059), оба job SUCCESS, artifact `17380093961`. APK 72097830 bytes, SHA-256 `68ea84ca3d4317a18674bb4b44c371f2038676a3542d24999d339cd18eb6c2f5`, persistent owner signer и `UPDATE_EXISTING` подтверждены в provenance.
- Владелец установил на HONOR 50: **«вроде ок, вроде всё работает»**. Это только положительная предварительная оценка без настоящей OTA-проверки. Сообщение невозможности проверки обновления сейчас ожидаемо — production feed/сайт ещё не опубликованы.
- **MAIN/GOLD остаётся 24025620**, PR #158 и кандидат 24025621 не опубликованы автоматически.
- Следующий чат делает **ОДНУ объединённую задачу**: server + real OTA + customer site APK + admin test APK + final protected GitHub approval, по модели Windows. Читать [полный актуальный handoff](CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md). Особенно учесть, что текущий клиент жёстко пинит `a1-stable.json`, а владелец требует отдельно приватную тестовую доставку. Не выдавать незавершённое end-to-end за готовое обновление.

---


**Owner request 20.12.2026:** make Android Update Center the next task after promoting accepted A1-495 to one common main, borrowing Windows update trust and UX while preserving all audio / StopStart / catalogue / account behavior. The user accepted A1-495 **24025620** on HONOR 50. It remains GOLD and the only owner-accepted installed APK until another explicit device acceptance.

## Baselines and status

- Repo: `manufact-test/nomusic`; main promotion verified and CI green; main checkpoint with historical Android audit tool recovery `1426f28f42dc5dfd0e06289ce752ad2d208d573e`.
- Exact signed accepted Android source: `912db04859785b414d94b40e32ced8d468d28e3a`; `android/` tree remains `d8fa1db122752c06c94609751ba60f9aba671313` in main.
- Accepted v24025620 APK SHA256: `aefec8953c449bbc8d1d61b55bb31e903b7e03bf856fc147915daf744781d1ee`.
- Expected installed package: `pro.celikom.yandex.nativeclonelab`; exact owner signing **certificate** SHA256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Update Center development branch: `feature/android-main-update-center-20261220`, candidate `versionCode=24025621`, no automatic public rollout, no production deployment.
- Source-only validation: GitHub Actions `50657866867` success. New build-only owner candidate workflow run `50658727347`, triggered by source `4032c6a5679cb14335f59c3414283063896e9ac7`. **Build status must be checked live; don't assume APK exists or is signed from this document.**

## Scope and user-visible behavior

New **«Обновления»** section in existing CELIKOM C panel. A user can open it / tap **«Проверить обновления»**; Android checks HTTPS release metadata off the playback path. Only an **eligible newer** version shows **«Скачать и установить»**, with download progress and safe failure messages. It downloads to app-private external files using Android DownloadManager, hashes exact downloaded bytes, verifies package name, version and APK signing certificate, then opens **Android's standard installer confirmation**. Installation is always user-confirmed; no silent installs, uninstall, clear-data, account/playlist/track change or audio restart from updater. Dismissal cancels the active download; no new persistent Android background service.

Only the new candidate uses an additive outer clone `REQUEST_INSTALL_PACKAGES` permission, guarded by exact branch/version and base-split scope. The publisher-signed source, original Yandex package, existing GOLD audio/StopStart classes and accepted 24025620 APK are untouched.

## Trust and release-feed contract

Native code pins the HTTPS origin and exact URL `https://celikom.com/updates/android/a1-stable.json`; this endpoint is **not shown as live** and is part of the future hosting integration. A valid JSON manifest must contain:

```json
{
  "schemaVersion": 1,
  "enabled": true,
  "channel": "stable",
  "packageName": "pro.celikom.yandex.nativeclonelab",
  "signerSha256": "048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf",
  "versionCode": 24025622,
  "versionName": "24025622",
  "minSdk": 24,
  "sizeBytes": 12345678,
  "apkSha256": "REPLACE_WITH_EXACT_64_LOWER_HEX_SHA256",
  "apkUrl": "https://celikom.com/releases/android/a1/24025622-REPLACE_WITH_EXACT_64_LOWER_HEX_SHA256.apk",
  "notesRu": "Обновление CELIKOM"
}
```

**Example only, NOT deployable:** the example `sizeBytes`/SHA are placeholders, not actual release data. Do not publish a fake feed or unsigned/wrong-signature APK. Check `GET`, HTTPS, content type, size/hash, cache headers, URL before publish. Publish immutable, versioned APK first; then atomically move stable JSON to it. Never point to a lower `versionCode` as rollback; an installed higher Android code cannot be downgraded in place. The Android installer itself also verifies same package/signer. APK must be signed with **existing persistent owner key**.

The Update Center does **not** make arbitrary server changes into Android native code without APK. Future compatible web/server changes may flow separately only under existing bridges.

## HONOR 50 release gate

1. The source/JVM/DOM/manifest and signed candidate build must pass. Check exact source SHA, persistent signer, `UPDATE_EXISTING` and installed APK code `24025621` before user download.
2. Install candidate **over current 24025620** without uninstall/clear data. Confirm account persists, approved songs, «Моя волна», Stop/Start, pause, lock/unlock, background and status remain unchanged. Candidate is not GOLD until owner GO.
3. Exercise Update Center with feed unavailable: show harmless error, media unaffected. For true E2E, produce a second correctly signed and verified `24025622`, publish its immutable URL and stable JSON, then check newer-version detection.
4. Trigger download, verify progress/SHA/signer and user confirmation, complete OS in-place install and confirm code `24025622`, retained account/data, no duplicate prompt.
5. Test offline, corrupted/partial file, wrong signer, wrong package, downgrade/same-code, insufficient storage, installation denied/cancelled, activity dismissal during download. Existing app must remain usable; no audio/StopStart changes.
6. Owner GO on HONOR 50 only after actual phone test. Then merge approved candidate into main and update version ledger; the accepted 24025620 and A1-487 rollback history remain untouched.

**Open dependency:** official release feed / immutable APK HTTPS hosting and website download/update integration are separate downstream tasks. No assertions of real remote Update Center availability until proven by published links and HONOR 50 tests.
