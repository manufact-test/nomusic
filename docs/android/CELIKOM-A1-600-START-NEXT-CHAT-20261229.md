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

Целевая приватная версия — CELIKOM 100.62 / 24025690 поверх 100.61 / 24025689. Тот же package и owner signer. `UPDATE_EXISTING` only. Публичный релиз запрещён.

**PR #179:** https://github.com/manufact-test/nomusic/pull/179. It is open and mergeable; source-only CI is pending. Do not declare the work complete before source-only CI, private build and APK provenance/signature/SHA verification. После зелёного source-only CI создать/проверить PR, затем merge с существующим private build trigger `[build-only-a1-497]`. Извлечь одну APK из зашифрованного артефакта, проверить versionCode, package, signer, SHA-256 и provenance, передать прямую APK-ссылку в чат. Не публиковать Stable/OTA/Floki/Store.

## Что нельзя трогать

ID-A, ID-B identity resolver/Source creator mapping, `NativeIdBCurrentSongIdentity`, `NativeTrackContributionPresence`, `NativeWindowSongPresence`, `ExitCallsiteWitness`, audio core, FileInfo/Cipher/Exo/DataSource/renderer/MediaPeriod/cache, Start/Stop/playback, server/API/admin/site, Windows, Chrome extension, Stable/OTA/Floki/Stores.

## Проверка владельцем после установки

Проверить две песни из forensic выше, не менее 20 открытий Suggest из шторки для каждой, чередовать с логотипом, убедиться в активности кнопки при свежем `NONE/NONE`, ровно одном POST на одно нажатие, отсутствии старого GET после смены песни/аккаунта и корректных `PENDING/REVIEWED` карточках. Проверить верхнюю «Загрузить версию». A1-598 audio refresh проверить отдельно — он всё ещё не подтверждён.
