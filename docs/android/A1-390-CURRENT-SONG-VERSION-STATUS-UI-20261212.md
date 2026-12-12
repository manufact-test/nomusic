# A1-390 — статус версии текущей песни и исправление интерфейса

Дата задачи: 12.12.2026  
Результат сборки: 13.12.2026

## Статус

**Реализация завершена. Приватная owner-test APK собрана; ожидается только проверка владельцем нижнего статуса и двух кнопок.**

- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Final checkout/code HEAD: `44154108c0414c91e8c76d31eb5a715b903b8eb9`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN
- Build workflow run: [49028400150](https://github.com/manufact-test/nomusic/actions/runs/49028400150) — success
- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-d26c8f31e7978de89f2c
- APK: `CELIKOM-A1-390-CURRENT-SONG-VERSION-STATUS-HONOR50-20261213.apk`
- APK size: 71,966,700 bytes
- APK SHA-256: `89d1d3b5450a7bfd6c10747480baee476de88a5f65c20bc1cf6bc815ef19c5dd`
- Signer provenance: `PERSISTENT_OWNER_SIGNER`
- Signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- `owner_apk_signer_verified=true`
- `owner_apk_install_mode=UPDATE_EXISTING`
- `single_apk_achieved=true`
- `native_runtime_tested=false`, `audio_or_account_tested=false`, `owner_phone_touched=false`
- Draft only. Product release was not published.

## Исходный дефект

На HONOR 50 текущая песня определялась правильно, а CELIKOM-версия реально воспроизводилась, но нижний статус оставался `none`. Из-за этого кнопки «Загрузить версию» и «Предложить песню» оставались доступными. Дополнительно в A1-389 была выведена ненужная строка Track ID.

Поиск песни не являлся проблемой. Название и исполнитель не менялись.

## Точная существующая связь

- В FileInfo API hook уже есть точный publisher Track ID из `values[known.trackArgumentIndex]`.
- `rememberFileInfoRequestTrackId()` сохраняет digest этого ID и revision текущей песни в момент запроса: `recentFileInfoRequestSongRevisions`.
- `recentFileInfoRequestSongRevision()` возвращает сохранённую revision для точного publisher Track ID с существующим TTL.
- FileInfo hook, его Query/аргумент и порядок извлечения точного ID не переписывались.

### Исправленная передача signed grant

1. `NativeOwnerControlPlane` получает resolver существующей связи через `this::recentFileInfoRequestSongRevision`.
2. В начале prefetch revision используется для проверки уже кэшированного grant.
3. Stage B может начать prefetch раньше, чем FileInfo hook успеет вызвать `rememberFileInfoRequestTrackId()`. Поэтому при принятии grant revision повторно читается из уже сохранённой FileInfo-связи — не используется устаревшее значение `-1`, захваченное при раннем старте prefetch.
4. `NativeCurrentSong.grantRevisionForCurrentSong(requestRevision,current)` принимает grant только если request revision известна и совпадает с текущей revision. Publisher Track ID не сравнивается с внутренним MediaSession ID.
5. Перед обновлением статуса дополнительно проверяются точная request revision, сохранённая revision grant, валидность signed grant, owner epoch и текущая revision.
6. Подтверждение передаётся в состояние именно этой revision. Если revision неизвестна или текущая песня уже сменилась, подтверждение не переносится.

## UI

- Удалена строка «ID трека» и её CSS.
- Удалены поле `publisherTrackId` из current-song UI event и JS-рендеринг ID.
- Существующие название и исполнитель не менялись.
- Логика `canSuggest` / `canUpload` и существующее скрытие кнопок не переписывались.

Ожидаемое поведение:

| Состояние | Нижний статус | «Загрузить версию» | «Предложить песню» |
|---|---|---|---|
| `approved` | Версия CELIKOM доступна для подмены | Скрыта | Скрыта |
| `pending` | Версия CELIKOM на проверке | Скрыта | Скрыта |
| `none` | Версия CELIKOM ещё не загружена | Доступна по существующим правилам | Доступна по существующим правилам |

## Регрессионные проверки

- JVM `NativeCurrentSongTest`: publisher Track ID может отличаться от MediaSession ID; grant для той же request revision принимается.
- Отсутствующая request revision `-1` не привязывается к текущей песне позднее.
- Grant для старой revision R не утверждает новую revision R+1.
- Существующие тесты состояний проверяют `approved / pending / none` и доступность обеих кнопок.
- Python source-contract test проверяет неизменность существующего FileInfo capture, повторное чтение revision при принятии grant, отсутствие сравнения publisher Track ID с MediaSession ID в accepted-grant path и отсутствие ID в UI.
- Build-export tests проверяют отдельное имя A1-390, `UPDATE_EXISTING` и отсутствие runtime report.
- Gradle module build и все тесты финального workflow прошли.

## APK для владельца

[Скачать CELIKOM A1-390 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-d26c8f31e7978de89f2c/CELIKOM-A1-390-CURRENT-SONG-VERSION-STATUS-HONOR50-20261213.apk)

Инструкция: `docs/android/A1-390-HONOR50-OWNER-MANUAL-TEST-RU.txt`.

Установка только `UPDATE_EXISTING`, с прежней подписью. Не удалять приложение, не очищать данные, не выходить из аккаунта.

**Владелец проверяет только нижний статус и доступность двух кнопок.** Аудио, Start, Stop, Original, диагностику и остальные части интерфейса не проверять.

## Ограничения

- Не создавать новые detector, observer, player, polling, поиск песни или дополнительные запросы к Яндексу.
- Не добавлять привязки по названию/исполнителю, renderer-кандидату или произвольному ID.
- Не менять Start / Stop / Original, аудиотракт, MAINLINE-1 и frozen audio baseline.
- Не менять backend, signer и package identity.
- Не собирать следующую APK до результата проверки владельцем.
