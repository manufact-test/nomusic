# CELIKOM Android A1 — NEXT CHAT

Продолжение существующей разработки. Не начинать с нуля и не менять принятые архитектурные решения.

**GitHub:** `manufact-test/nomusic`  
**Ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

**Android code HEAD:** `cf4232a7d8db8e27e5dcdc5f4f268addc5f6c741`  
**Документационная база до A1-389 handoff:** `91c93215ff5f6e88d6801266aa575117e87659c8`  
Актуальные handoff-документы находятся в текущем HEAD ветки.

## Сначала прочитать

1. `docs/android/A1-389-PUBLISHER-TRACK-ID-UI-20261212.md`
2. `docs/android/A1-389-HONOR50-OWNER-MANUAL-TEST-RU.txt`
3. `docs/android/A1-388-CURRENT-TRACK-ID-UI-20261212.md` — предыдущая отклонённая версия.
4. `docs/android/A1-386-EXACT-STOP-FRESH-RESELECT-IN-PROGRESS-20261212.md` — только ограничения.

## Текущая задача

A1-388 была отклонена: UI показывал MediaSession ID `1`. В A1-389 добавлено отдельное поле `publisherTrackId` в существующий event `current-song`. Внутренний `NativeCurrentSong.id` и логика статусов/Suggest/Upload не менялись.

Кодовый коммит: `cf4232a7d8db8e27e5dcdc5f4f268addc5f6c741`.

Сейчас нужно:
1. Проверить результат приватной build-only сборки A1-389.
2. Отдать одну APK с режимом UPDATE_EXISTING через unpublished draft release.
3. Попросить пользователя проверить только ID строки по инструкции A1-389.
4. Не объявлять задачу принятой, пока «Как в 2010» не показывает длинный publisher Track ID и переключение не подтверждено.

## Жёсткие ограничения

- Не менять аудиотракт, MAINLINE-1 или frozen audio baseline.
- Не менять Start / Stop / Original.
- Не создавать поиск песни, detector, observer, player, polling или запросы к Яндексу.
- Не использовать MediaSession mediaId/mediaUri как publisher ID.
- Не показывать произвольный последний ID. При отсутствии точной связи — «не определён».
- Не менять backend, signer, package identity и UPDATE_EXISTING.
- Не выдавать промежуточные диагностические APK.
- Не пересматривать изученную архитектуру без конкретного доказательства ошибки.

**Единственный критерий приёмки:** настоящий publisher Track ID у текущей песни; при переключении старый ID очищается, затем отображается ID нового трека. Название и исполнитель остаются из MediaSession.
