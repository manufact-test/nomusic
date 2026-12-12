# A1-389 — publisher Track ID в current-song UI

<badge-placeholder />

**СТАТУС: ОТКЛОНЕНА ВЛАДЕЛЬЦЕМ. ЗАМЕНЕНА ЗАДАЧЕЙ A1-390.**

Последняя проверка владельцем 12.12.2026 не принята:
- в панели появилась ненужная строка «ID трека: не определён»;
- статус версии остался «Версия песни CELIKOM ещё не загружена»;
- кнопки «Загрузить версию» и «Предложить песню» остались доступными, хотя версия CELIKOM уже воспроизводилась.

Отображение publisher Track ID в пользовательском интерфейсе не является целью. Строку ID и связанный UI-рендеринг убрать. Не продолжать ручную проверку A1-389 и не использовать её критерий приёмки.

Актуальная задача: docs/android/A1-390-CURRENT-SONG-VERSION-STATUS-UI-20261212.md. Она исправляет привязку уже принятого FileInfo signed grant к revision текущей песни через существующую точку FileInfo request capture и восстанавливает правильный статус/кнопки.

---

## Историческая запись A1-389

**Исходная идея:** добавить publisher Track ID в существующий current-song UI event, чтобы отличать его от MediaSession ID.

**Реализация в коде:** в current-song event добавлено поле publisherTrackId; позднее разрешение ID шло через UI-only callback из NativeRendererStreamEvidence в NativeEarlySourceLifecycleBridge. В панели появилась строка data-track-id.

**Почему не продолжать:** это привело к лишней строке интерфейса и не решило исходную задачу статуса версии. Последняя проверка показала «не определён» и неправильное состояние версии. Сам точный publisher ID уже доступен в существующем FileInfo API hook; повторно строить отдельную UI-цепочку не нужно.

## Кодовая точка
- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Android code HEAD на момент A1-389: cf4232a7d8db8e27e5dcdc5f4f268addc5f6c741
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN

## Не использовать
- Не собирать A1-389 APK повторно для проверки ID.
- Не просить пользователя проверять длинный Track ID.
- Не менять MediaSession ID и не выводить publisher ID в UI.
- Не менять аудиотракт, MAINLINE-1, Start / Stop / Original.

См. A1-390 для актуального плана и критериев.
