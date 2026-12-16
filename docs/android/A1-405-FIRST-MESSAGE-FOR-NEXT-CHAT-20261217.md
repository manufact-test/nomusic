# CELIKOM Android A1-405 — первое сообщение следующему чату

Продолжаем существующую разработку CELIKOM Android A1-405. Не начинай с нуля и не меняй код, пока не восстановишь точку старта.

**Обязательно прочитать до любых действий:**
1. docs/android/A1-405-NEXT-CHAT-HANDOFF-20261217.md — единственное актуальное ДЗ.
2. docs/android/A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md — полная история задач, ошибок, откатов и доказательств.

**Repo:** manufact-test/nomusic  
**Единственная рабочая ветка:** experiment/android-a1-405-combined-owner-honor50-20261214  
**Последний source/build commit:** 167e17cdcb20733646a058f15686eac5a43fce28. После него в рамках документационной консолидации были только docs commits. Проверь live HEAD и последние commits.

## Текущая ситуация

Последняя сборка — APK 24025560:
- Build #49910527115: SUCCESS.
- Artifact ID 17049009862.
- Package pro.celikom.yandex.nativeclonelab.
- UPDATE_EXISTING, прежний owner signer.
- В сборке исправляли audio identity: Publisher TrackID берётся из lineage точного текущего source setter, а не из MediaSession.id.
- Build provenance прямо указывает native_runtime_tested=false. В доступной документации нет owner runtime PASS/FAIL на HONOR 50.

## Что делать

**Задача 1 — выяснить результат уже собранной 24025560.**
Проверь текущий контекст и файлы: возможно, владелец уже установил её и сообщил результат. Не проси повторно то, что уже есть. Если результата действительно нет — задай один короткий вопрос о проверке именно 24025560. Не собирай новую APK до этого.

Если звук PASS — заморозь audio code. Если FAIL — не откатывай ветку и не делай новую правку наугад. Сравни точечные изменения 160d0a9 / b32cf275 / 140cc3f с последним явно подтверждённым owner audio PASS на 24025546 и frozen baseline. Найди первую причинную ошибку, затем предложи одну scoped правку и регрессии.

**Задача 2 — status problem #2, «Хлоп-Хлоп».**
Возвращайся к ней отдельно, после подтверждения аудио. Контрольная запись: Yandex track/service_track_id 42498648, title «Хлоп-Хлоп», artist GUF, Птаха, album «Город дорог», duration 163360 ms. В owner diagnostic 24025557 corr=106 получил NOT_INDEXED, хотя HTTP/JSON/callback/apply прошли.

Критически важно: album уже передаётся в status observer с commit 4eef95a5. Не добавляй его повторно. Проверь фактический runtime tuple title/artist/album/duration, который уходит в metadata resolver, и сравни его с известной строкой каталога. Диагностика хранит digest, а не raw tuple, поэтому не выдумывай причину. Если данных не хватает — предложи минимальную privacy-safe диагностику только в status-only слое.

Сохраняй строгий контракт: точные четыре поля, уникальная строка, только server-verified service_track_id. UNKNOWN/NOT_INDEXED не превращать в NONE. MediaSession.id не является service_track_id. Не возвращай искусственный fixture с перестановкой исполнителей/регистром.

## Жёсткие границы

Не трогать ради статуса audio/FileInfo/Cipher/renderer/source setter/grant cache/playback, A1-404 current-song UI/buttons, Account/Passport P0, Windows/extension, package/signer, original Yandex app, production server/DB, платежи. Не начинать variant 3. Не делать whole-branch rollback, новые ветки/PR/merge/rebase/cherry-pick или серию промежуточных APK. Не удалять приложение, не очищать данные, не выходить из аккаунта. Raw owner TXT не коммитить.

**Сначала доказательства, потом минимальная правка. Не объявлять PASS по CI — нужен реальный результат на HONOR 50.**
