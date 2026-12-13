# CELIKOM Android A1 — NEXT CHAT

Продолжение существующей разработки. Не начинать с нуля и не менять MAINLINE-1.

**GitHub:** manufact-test/nomusic  
**Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Последний известный branch HEAD до A1-398 docs updates:** `d6fe4aeff70235533d8598ede54e3bccec0240c3`  
**Последний функциональный runtime code commit A1-397:** `a4b9b20d281bd6701e9227ded988ac5f501cd822`  
**Предыдущая runtime code база:** `705e0b1117fa263a344f721b7d67ae3d39d4977c`  
**Frozen audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Прочитать первым

**[A1-398 — HONOR 50 owner rejection A1-397: song status + account prompts](A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md)**

В нём есть полная точка продолжения:
- результат установки A1-397 на HONOR 50 — NOT ACCEPTED;
- разбор нового диагностического TXT и точные счётчики;
- повторное системное окно доступа к аккаунту Яндекса;
- что доказано про существующий AccountManager bridge и что пока не доказано про trigger самого системного окна;
- почему song status/buttons остаются нестабильными;
- точный порядок задач, запреты и критерии приёмки.

A1-397 original handoff читать только для истории реализации и исходного failing scenario:
`docs/android/A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md`.

## Текущий результат владельца

A1-397 APK установлена через UPDATE_EXISTING и **отклонена**:
- «Моя волна» и наши песни показывают непоследовательные статусы;
- после перезапуска CELIKOM состояние становится смешанным;
- кнопки «Загрузить версию» и «Предложить песню» не всегда соответствуют текущей песне;
- снова появилось системное окно account access.

Не просить владельца удалять приложение, очищать данные, выходить из аккаунта или выдавать неизвестному запросу разрешение. Если окно снова открыто — «Отклонить».

## Две независимые P0-задачи

1. **Account access prompt:** определить точный requesting package, Android API и caller, открывающий системный grant-access экран. Диагностика показывает активный account bridge и повторные denied account-add calls, но не доказывает конкретный API-триггер окна. Не отключать весь bridge и не менять account type/permissions наугад.
2. **Song identity / presence / buttons:** в диагностике A1-397 9 FileInfo requests captured, но только 1 привязан к current revision; зафиксировано только 2 PRESENCE_OK/APPROVED без связи с конкретным видимым треком. Найти, почему запросы остаются unbound; сохранить корректный prefetch; связать title, Publisher Track ID, revision, owner epoch, versionStatus и обе кнопки в одном snapshot.

Это разные контуры. Не менять UI gating, чтобы замаскировать неверную идентичность.

## CI / APK

- Owner build-only run #49134859668 — SUCCESS, приватный Draft Release создан.
- Standard workflow #49134859661: JVM issuer/proxy contract — SUCCESS; native ARM13 job — **FAILURE / NO_GO**, 0/25 resumed observations, FCK response boundary NO_GO.
- Не называть CI полностью зелёным и не использовать manual owner-test exception как PASS.
- **Новую APK пока не собирать.** Сначала доказанное исправление, поведенческие регрессии и честный обязательный CI. Затем одна private UPDATE_EXISTING APK и HONOR 50 test. Product release не публиковать.

## Жёсткие границы

Не трогать внутренний патч Яндекс Музыки, MAINLINE-1, frozen audio baseline, decoder/Cipher/AudioTrack, Start/Stop/«Вернуть оригинал», backend/endpoints, промокод и кнопку «Сохранить диагностику». Не добавлять новый Track ID source, generic observer, detector, polling, альтернативный player или новые запросы к Яндексу.

AccountManager/Passport/permissions теперь открыты к отдельному расследованию только из-за нового owner evidence. Сначала точный call path; никаких spoofed tokens, обхода account ownership, удаления аккаунтов, logout, очистки данных или blanket отключения bridge.

Первое действие: получить live branch HEAD и продолжить строго по A1-398, не повторяя уже выполненную широкую диагностику.
