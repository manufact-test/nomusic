# CELIKOM — A1-498: 24025629 опубликована; следующий шаг — настоящий OTA на HONOR 50

Сначала прочитай основной handoff:
`docs/android/CELIKOM-A1-498-OTA-DIAGNOSTICS-OLD-UPDATE-CENTER-COMPARISON-AND-HANDOFF-20261221.md`

## Подтверждённое состояние

- Stable versionCode/versionName `24025629` опубликована на `celikom.com` после защищённого owner approval.
- APK SHA-256 `59bfccff9fe05d91cf721e71e58c112919c2d2c409ec56b08fec1ffefe7e1228`; размер `72,536,102`; signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Build [50803471921](https://github.com/manufact-test/nomusic/actions/runs/50803471921), exact verification [50804567900](https://github.com/manufact-test/nomusic/actions/runs/50804567900), owner approval [50811633469](https://github.com/manufact-test/nomusic/actions/runs/50811633469), Floki root publication [50813953123](https://github.com/manufact-test/nomusic/actions/runs/50813953123), independent external HTTPS acceptance [50814190760](https://github.com/manufact-test/nomusic/actions/runs/50814190760) — все SUCCESS.
- External audit подтвердил exact stable manifest, immutable APK и generic APK: HTTP 200; полный размер и SHA совпадают.
- HONOR 50 остаётся на R4 `24025628`. Кандидат `24025629` вручную не устанавливать.

## Следующее действие — проверка телефона

1. Открыть CELIKOM на HONOR 50.
2. Перейти в «Обновления» и нажать «Проверить обновления».
3. Убедиться, что приложение предлагает `24025629`.
4. Запустить штатную загрузку и установку из приложения. Не переходить на ручную установку APK.
5. После установки проверить фактический versionCode и экспортировать диагностический TXT.
6. Затем проверить сохранность аккаунта/данных, музыку, Stop/Start, «Мою волну» и фоновую работу.

Если проверка не предлагает обновление или загрузка/установка падает — не переустанавливать вручную и не собирать новую версию. Сначала получить свежую диагностику HONOR 50 и найти точную точку отказа.

## Неизменные ограничения

- PR #158 остаётся Draft, не сливать.
- MAIN/GOLD `24025620` не менять.
- Не менять музыкальную систему, аккаунт, Stop/Start, «Мою волну» и Windows.
- A1-498 UI-polish уже включён в `24025629`; новых визуальных правок до полного осмотра приложения владельцем не добавлять.
- Будущая многопользовательская схема: отдельная тестовая APK → ручная установка и QA владельцем → после подтверждения перенос в main и owner approval.

---
