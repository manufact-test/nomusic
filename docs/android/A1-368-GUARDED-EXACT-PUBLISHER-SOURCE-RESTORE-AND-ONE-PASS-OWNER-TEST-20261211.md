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
