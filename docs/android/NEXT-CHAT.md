# CELIKOM Android A1 — NEXT CHAT (14.12.2026)

**Текущий приоритет: A1-405 — закончить исправление задержки определения Publisher Track ID и статуса текущей песни.**

После song-status fix и полного PASS обязательно объединить отдельную Account / Passport P0 branch. Результат — одна общая owner-test APK для HONOR 50, не две отдельные APK.

## Первое сообщение следующему чату

A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md

## Сначала читать

В current-song branch:
1. A1-405-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md
2. A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md
3. A1-405-CURRENT-SONG-STATUS-LATENCY-SPEC-20261214.md
4. A1-405-HONOR50-DIAGNOSTIC-TEST-PLAN-RU-20261214.txt
5. A1-405-COMBINED-APK-INTEGRATION-PLAN-20261214.md
6. A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt
7. A1-404-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md
8. A1-404-CURRENT-SONG-UI-DIAGNOSTIC-AND-REPAIR-SPEC-20261214.md
9. A1-404-HONOR50-UI-ACCEPTANCE-PLAN-20261214.txt

В account branch:
10. A1-405-ANDROID-ACCOUNT-PROMPT-P0-INVESTIGATION-AND-REPAIR-SPEC-20261214.md
11. A1-405-ACCOUNT-ACCESS-SYNCMANAGER-ROOT-CAUSE-ADDENDUM-20261214.md
12. A1-405-HONOR50-ACCOUNT-PROMPT-ACCEPTANCE-RU-20261214.txt
13. A1-405-HONOR50-OWNER-MANUAL-TEST-RU.txt

## Статус

- Song-status identity-wait label и bounded diagnostic dedup внесены в dc18f1a.
- Test-only run #49286728760 PASS.
- x64 compile #49286270328 PASS.
- clone-alone ARM13 #49286270292 PASS.
- Основная задержка Publisher ID capture/binding НЕ исправлена.
- Полный paired ARM13 25/25 после последних изменений ещё требуется.
- Account branch прошла Redroid install/startup/resume, но run #49285578454 attempt 2 завершился FAILURE на создании Draft Release HTTP 403.
- HONOR 50 owner acceptance обеих задач ещё не выполнена.
- Финальной combined APK нет.

## Контрольные точки

- Current-song branch HEAD до обновления handoff: 21a508f06cde7af9f448c6b39530d7ae18fe217f.
- Current-song runtime commit: dc18f1abe78b271b1f92d14fe7b6b73da4435abd.
- Current-song test workflow commit: 2f721af663b99f166ca2bcf3672d771d7e1fe106.
- Account branch HEAD: 3b191e646089c6a532b149b1ed30c79b60e8f921.
- Account runtime fix: c63ef6c375f4d98fce5b797c96ae11eab860d00f.
- Account workflow/provenance fix: 3431a19067b25d1a194f9221d2139397252a14eb.
- Common base: 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363.
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.

## Что делать

1. Проверить live HEAD обеих веток.
2. Продолжить song-status fix с exact Publisher ID capture/binding; не повторять диагностику с нуля.
3. Сохранить fail-closed CTA, stale callback guards, MAINLINE-1 и frozen audio.
4. Пройти Java/Node/Python/static, x64, paired ARM13 25/25 и clone-alone ARM13.
5. Только после song-status PASS создать integration branch от current-song branch и аккуратно влить account branch.
6. Разрешить конфликты exporter/test files, адаптировать branch guards и объединить workflows.
7. Combined build обязан иметь RESOURCE_NAMESPACE_TRIAL=1, PASSPORT_SYNC_TRIAL=1, OWN_ACCOUNT_TYPE_TRIAL=1 и ALLOW_FRESH_INSTALL=0.
8. Исправить release-token blocker через repository secret CELIKOM_A1_RELEASE_TOKEN, если он ещё не создан. Токен не передавать в чат.
9. Выполнить общий Gradle/x64/ARM13/Redroid/account/song-status/provenance/signer gate.
10. Собрать одну combined owner APK, создать private unpublished Draft, скачать asset обратно и проверить SHA-256.
11. Передать одну ссылку и единый HONOR 50 acceptance checklist. Не публиковать продуктовый релиз.

## Запреты

Не менять MAINLINE-1 и frozen audio; Cipher/decoder/AudioTrack; Start/Stop/Restore; Firebase/NAV17; системные permissions; backend/payment; package/signer identity; не добавлять polling, новый observer, second song source, endpoint или ID heuristics. Не удалять A1-404 Draft. Не выдавать Redroid за HONOR 50 acceptance.
