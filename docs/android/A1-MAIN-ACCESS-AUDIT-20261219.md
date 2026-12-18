# CELIKOM Android A1 — контроль доступа, 19.12.2026

> Продолжение [основной UI-передачи](A1-MAIN-UI-NEXT-CHAT-HANDOFF-20261219.md). Актуальный HEAD всегда читать заново. Это source/security-аудит: **он не доказывает проверку HONOR 50** и не разрешает живые платежи.

## Границы ответственности

- Рабочая ветка: `integration/android-a1-main-app-fixes-20261219`. Установлена v24025587; владелец подтвердил обычную подмену. Последующие правки A1-443 UI ещё не были в этой APK.
- Stop/Start P0 ведёт **другой чат**. Никаких изменений audio hook, Cipher, FileInfo, selected source, Player, Exo, текущего трека.
- Публичный GitHub: никакие raw APK, keystore, секреты, приватные диагностики не размещать в открытых Release/Artifact.

## Аудит по фактическому исходному коду

1. **Анонимно / почта не подтверждена:** сервер `BearerAuthenticator`/активная email-сессия и `EntitlementService` не пропускают `/api/v1/resolve`. `/auth/login` сам по себе не активирует trial; Android `NativeOwnerControlPlane.start()` и браузерный auth-broker обращаются к `/auth/activate` для реального доступа.
2. **3 дня:** `TrialService` создаёт однократное 259200-секундное окно после явной активации, не по часам телефона; записи `account_trials`/ledger принадлежат user ID. Повторные устройства, сессии, гонки и истёкшее окно не создают новую trial. Проверка expiry через UTC-время БД и каждая аудио-Range через `AudioAccessService`.
3. **Сессии и подписанные ссылки:** `/resolve` привязывает URL к session id и TTL; `GET`/`HEAD`/`Range` заново проверяют отзыв сессии и entitlement. Включённый customer-entitlement запрещает устаревшие signed URLs без session id. Старый приватный `API_TEST_TOKEN` разрешён только в Stage0 QA при выключенном entitlement — **не** в обычной 3-дневной или будущей платной конфигурации.
4. **Платное время:** модель `SubscriptionService`, `WebhookService`, `PaidAccessService` проверяет подтверждённое платежное событие, период, единственность, refund/chargeback; не доверяет возврату из checkout. Новый opt-in `FEATURE_PAID_ENTITLEMENT=0` по умолчанию остаётся выключенным. При осознанном включении сервер сверяет paid ledger одинаково при `/auth/activate`, `/entitlement`, `/subscription`, `/resolve` и аудио-Range. Уже оплаченный доступ не сжигает неиспользованный trial.
5. **Платежи ещё НЕ запущены:** нет подключённого производственного checkout/provider и живого webhook-роута. Read-only subscription UI не должен изображать оплату работающей. До отдельной приёмки платежей не включать `FEATURE_PAID_ENTITLEMENT`.
6. **Паритет клиента:** Android auth/activation и `extension/src/auth/auth-broker.ts` используют одинаковый серверный контракт. Полного самостоятельного Windows-native клиента в этой Android-ветке нет — нельзя объявлять проверенным Windows runtime.
7. **Реалистичный предел защиты:** нельзя отзывать уже полученные клиентом/сохранённые аудиобайты. Копирование короткоживущей signed URL тоже может работать в пределах её срока, пока сессия действительна. Ни пароль, ни DRM на клиенте не дают абсолютной гарантии против перепаковки; платный авторитет находится на сервере.

## Исходники/регрессии

- Коммиты основной UI-работы: `26c574d`, `0c0321d`; 449 встроенных JS assertions в предыдущей передаче.
- Ранее проведённый source UI/JVM/HTTP [#50400353301](https://github.com/manufact-test/nomusic/actions/runs/50400353301) PASS и Android compile-only [#50400353401](https://github.com/manufact-test/nomusic/actions/runs/50400353401) SUCCESS. Эти результаты относятся к предшествующему UI снимку.
- Новая изолированная MySQL+extension проверка добавлена в `.github/workflows/android-a1-438-validation.yml`, job `account-paywall-database-regression`; не путать с Android phone acceptance.
- Security source path: `server/src/Application.php`, `server/src/Entitlement/AudioAccessService.php`, `server/src/Auth/AuthService.php`, `server/src/Billing/SubscriptionView.php`, `server/src/Http/AudioController.php`, `server/config/app.php`, `server/tests/entitlement.php`, `server/tests/billing.php`.

## Выпуск

После полного SUCCESS CI собрать только одну signed APK v24025588 (если номер свободен) поверх v24025587, пакет `pro.celikom.yandex.nativeclonelab`, cert SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. x64 workflow хранит APK **только шифротекстом** в public Actions, расшифровывать локально с отдельно сохранённым одноразовым private RSA key; никогда не выкладывать plaintext GitHub. Базовый Android звук не менять, P0 не смешивать. Не деплоить сервер/оплату автоматически. Для завершения UX-приёмки владелец проверяет на HONOR 50 формы и обычную подмену.
