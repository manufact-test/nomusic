# CELIKOM A1-600 — передача следующему чату

Продолжить работу над `manufact-test/nomusic`, branch `feature/android-a1-600-suggest-proof-gap-20261229`, target `main`.

**Обязательный документ:** `docs/android/CELIKOM-A1-600-10062-SUGGEST-VERIFIED-GET-SOURCE-GAP-FIX-20261229.md`.

## Что было найдено

Две проблемные песни — «Зачем мне — ТРАВМА, safetypleace» ID-B `141248783` и «Вечно молодой — ГРАНЖ» ID-B `14705437` — обе получили успешный серверный `NONE/NONE` GET. Позже временный Source/MediaSession join gap вызывал `observe(null,...)`, который удалял уже подтверждённый GET. Поэтому WebPanel получал `UNKNOWN` и показывал disabled Suggest.

Дополнительно Source повторно проверялся в resolver, после resolver, а затем дважды внутри requestTrack — до и после получения auth token.

## Что уже реализовано в ветке

- Background сохраняет свежий exact-ID-B GET только для неизменившихся song object, revision, ownerEpoch и accountScope при временно отсутствующем Source join.
- Реальная смена песни/revision/owner/account и другой ID-B по-прежнему инвалидируют старый GET.
- Resolver проверяет свежесть того же GET и snapshot/account/revision, не запускает повторный live Source resolve.
- Убран промежуточный Source check после resolver.
- Оставлен один окончательный exact live ID-B check после token acquisition и непосредственно перед POST.
- ID-A/ID-B identity algorithms, защищённые классы и аудиоядро не менялись.

## Текущая версия и выпуск

Целевая приватная версия — CELIKOM 100.62 / 24025690 поверх 100.61 / 24025689. Тот же package и owner signer. `UPDATE_EXISTING` only. Сборка #52511020861 прошла; artifact 18140992420 зашифрован. Публичный релиз запрещён. Прямую APK-ссылку пока нельзя выдать: отсутствует matching CMS recipient private key.

**PR #179:** https://github.com/manufact-test/nomusic/pull/179. Merged as `ffb61e133c80bb6a99a98e4921fe5713cdcbc7a4`. All source-only/prebuild checks PASS:
- [A1-562 source-only + JVM](https://github.com/manufact-test/nomusic/actions/runs/52509998789) — PASS
- [A1-506 UI/current-song regressions](https://github.com/manufact-test/nomusic/actions/runs/52509998732) — PASS
- [A1-600 private prebuild validation](https://github.com/manufact-test/nomusic/actions/runs/52509998702) — validation PASS; build intentionally skipped
- [A1-563 protected ID-A/ID-B and Android Java compile](https://github.com/manufact-test/nomusic/actions/runs/52509998688) — PASS

Private build #52511020861 SUCCESS; artifact ID `18140992420`. The artifact is encrypted CMS; expected plaintext APK size **72,667,174 bytes**, SHA-256 `e5f85d1ecb6d0c307b6585a482e7d7137b1658f36b22db5e18c841ce9b9ec3aa`. Recipient cert SHA-256 `AA:66:FE:E5:F9:B9:15:2B:62:96:82:3E:37:91:6D:FE:C8:72:ED:E6:AD:DD:E3:29:5F:B8:40:04:61:55:4E:24`. Matching private key is not in the accessible project/library files; no plaintext APK link yet. Do not rebuild. Obtain the matching key, decrypt/verify the existing artifact, then upload the APK to CELIKOM Library and share its Library link. PR #179 уже объединён без build marker. Source-only CI прошёл; приватная сборка запускается отдельным main-коммитом с `[build-only-a1-497]`. Извлечь одну APK из зашифрованного артефакта, проверить versionCode, package, signer, SHA-256 и provenance, передать прямую APK-ссылку в чат. Не публиковать Stable/OTA/Floki/Store.

## Что нельзя трогать

ID-A, ID-B identity resolver/Source creator mapping, `NativeIdBCurrentSongIdentity`, `NativeTrackContributionPresence`, `NativeWindowSongPresence`, `ExitCallsiteWitness`, audio core, FileInfo/Cipher/Exo/DataSource/renderer/MediaPeriod/cache, Start/Stop/playback, server/API/admin/site, Windows, Chrome extension, Stable/OTA/Floki/Stores.

## Проверка владельцем после установки

Проверить две песни из forensic выше, не менее 20 открытий Suggest из шторки для каждой, чередовать с логотипом, убедиться в активности кнопки при свежем `NONE/NONE`, ровно одном POST на одно нажатие, отсутствии старого GET после смены песни/аккаунта и корректных `PENDING/REVIEWED` карточках. Проверить верхнюю «Загрузить версию». A1-598 audio refresh проверить отдельно — он всё ещё не подтверждён.
