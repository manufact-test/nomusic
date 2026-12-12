# CELIKOM Android A1 — NEXT CHAT

Продолжение существующей разработки. Не начинать с нуля и не менять принятые архитектурные решения.

**GitHub:** manufact-test/nomusic  
**Рабочая ветка:** experiment/android-a1-metrica-init-state-observer-arm13-20261112  
**Android code HEAD:** 44154108c0414c91e8c76d31eb5a715b903b8eb9  
**Documentation HEAD:** текущий HEAD рабочей ветки после этого обновления  
**Frozen audio baseline:** 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN

## Сначала прочитать

1. `docs/android/A1-390-CURRENT-SONG-VERSION-STATUS-UI-20261212.md` — выполненная задача, сборка и критерии проверки.
2. `docs/android/A1-386-EXACT-STOP-FRESH-RESELECT-IN-PROGRESS-20261212.md` — только ограничения. Ничего из аудиозадач не выполнять.

Старые инструкции A1-389 по отображению Track ID устарели и больше не являются задачей.

## Текущее состояние

**A1-390 реализована. Приватная APK собрана и готова к проверке владельцем.** До результата проверки не начинать новые изменения и не собирать следующую APK.

- Build workflow run: `49028400150` — success.
- Code checkout: `44154108c0414c91e8c76d31eb5a715b903b8eb9`.
- APK: `CELIKOM-A1-390-CURRENT-SONG-VERSION-STATUS-HONOR50-20261213.apk`.
- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-d26c8f31e7978de89f2c
- APK SHA-256: `89d1d3b5450a7bfd6c10747480baee476de88a5f65c20bc1cf6bc815ef19c5dd`.
- Signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Signer verified; install mode: `UPDATE_EXISTING`; fresh install запрещён.
- Релиз оставлен draft, продуктовая публикация не выполнялась.

## Что исправлено в A1-390

- Существующий FileInfo API hook и точный `values[known.trackArgumentIndex]` сохранены.
- Используется существующий `rememberFileInfoRequestTrackId()` и сохранённая связь точного publisher Track ID с revision текущей песни.
- Учитывается ранний Stage B prefetch: принятая ревизия повторно читается из сохранённой FileInfo-связи в момент принятия signed grant. Сам FileInfo hook не менялся.
- Signed grant применяется только к той же текущей revision. Неизвестная или уже сменившаяся revision не получает подтверждение.
- Удалены строка ID из панели, её JS-рендеринг и поле `publisherTrackId` из current-song UI event.
- Существующие состояния и правила кнопок `approved / pending / none` сохранены.

## Единственная проверка владельца

Установить APK поверх текущей версии — только `UPDATE_EXISTING`. Не удалять приложение, не очищать данные и не выходить из аккаунта.

Проверять только нижний статус и две кнопки:

- `approved`: «Загрузить версию» и «Предложить песню» скрыты.
- `pending`: обе кнопки скрыты.
- `none`: обе кнопки доступны по существующим правилам.

Не проверять аудио, Start, Stop, Original, диагностику или другие части интерфейса. Runtime/audio test в CI не запускался и не нужен для этой проверки.

## После ответа владельца

- Если статус и кнопки правильные — зафиксировать A1-390 как принятую и остановиться.
- Если есть дефект — исправлять только конкретное расхождение статуса/кнопок, о котором сообщил владелец. Не начинать повторный аудит и не создавать новые способы поиска/сопоставления.

## Жёсткие ограничения

- Не создавать поиск песни, detector, observer, player, polling, дополнительные запросы к Яндексу или новые механизмы слежения.
- Не привязывать publisher Track ID к MediaSession ID, названию или исполнителю.
- Не возвращать ID в пользовательский интерфейс.
- Не менять существующее определение названия/исполнителя.
- Не менять Start / Stop / Original, аудиотракт, MAINLINE-1, frozen baseline, backend, signer и package identity.
- Не собирать диагностические APK и не объявлять работу принятой до проверки владельцем.
