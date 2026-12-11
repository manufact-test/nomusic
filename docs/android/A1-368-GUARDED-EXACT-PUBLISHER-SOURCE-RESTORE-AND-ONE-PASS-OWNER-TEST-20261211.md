# A1-368 — единый owner pass, текущий источник истины
11.12.2026. Branch experiment/android-a1-metrica-init-state-observer-arm13-20261112; FROZEN audio 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261; main не трогать.

В source: Stop и Restore отключают future CELIKOM grants, затем вместо
неработающего MediaSession.playFromMediaId пытаются EXACT same-track
publisher d.e(Sl6,J) source reprepare с проверкой активного session Track ID,
времени, selected SLOT_B, PeriodID, exact source и owner epoch.
При отсутствии доказательств — fail closed; это REQUEST, не device PASS.
Штатный pause/stop/skip не вызываются. FileInfo/Cipher/AudioTrack/decoder
не менялись, нет второго аудиоплеера.

Popup загружается до показа WebView, без пустой начальной панели.
Сохранены фикс A1-367 для error="" при version-status, зелёные карточки,
checkbox/forms, админский double-auth диагностики. Ничего реально не
отправлять при ручном тесте.

Открыто: акустическое восстановление не проверено на HONOR 50; позднее
закрытие после установки не атрибутировано. Старый UpdateInstallReceiver
принадлежит другому package, нельзя его объявлять причиной.
Source-only CI и подписанный PRIVATE DRAFT не заменяют owner acceptance.
Единый чеклист: A1-368-HONOR50-ONE-PASS-ACCEPTANCE-RU.txt.

## A1-368 подписанная единая APK — выпуск и ограничения (11.12.2026)

- [Actions #48782878539](https://github.com/manufact-test/nomusic/actions/runs/48782878539) **SUCCESS**, source commit `580c8a061b57338dd4e59cf1c4372d6b9adc224a` (все кодовые изменения до него).
- [Приватный draft GitHub](https://github.com/manufact-test/nomusic/releases/tag/untagged-316ed32c1a2d7f1338dc), asset ID 865361008, exact APK `CELIKOM-A1-368-ORIGINAL-AUDIO-UX-UPDATE-HONOR50-20261211.apk`; 71,946,220 bytes; SHA256 `14148c91f32e7acddc851612507dab0622c9616856d3b6985857d37f78f2d825`.
- Пять asset: APK, README-A1-368-RU.txt, A1-362-CI-RUNTIME-GATE.json, BUILD-PROVENANCE.json, SHA256SUMS.txt. Cert `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с установленным owner; UPDATE_EXISTING only. Global main code не менялся.
- На ARM13 GitHub Actions отработал полностью с явным `OWNER_APPROVED_A1_362_MANUAL_TEST_EXPORT_WITH_NATIVE_NO_GO`. Это разрешённая приватная сборка для ручного телефона, **не native runtime PASS**.
- Source code A1-368: новый strictly verified same-song native ExoPlayer source-setter reprepare при Stop/Restore и после authenticated Start; original grants revoked before stop/restore; не вводятся Yandex pause, guessed seek, второй плеер. **Реальный оригинальный звук после команды не доказан на устройстве**, нельзя заявлять P0 закрытым.
- По позднему выбросу после APK update scan подписанного Yandex 2025 XAPK (offline CI #48781596678) дал `RU_CLOSE_FOR_UPDATE=0`, `RU_APP_MUST_CLOSE=0`, `EN_PACKAGE_INSTALLER=2`. Это не атрибуция runtime caller; **причина и исправление вылета НЕ установлены**. A1-367 read-only install/finish diagnostics сохранены для одного owner-pass.
- Владелец требует **одну общую проверку** по `A1-368-HONOR50-ONE-PASS-ACCEPTANCE-RU.txt` и не согласен на выдачу частичных диагностических APK. Не отправлять real support/upload/suggest, не удалять app, не чистить account, не просить повторять весь альбом.
