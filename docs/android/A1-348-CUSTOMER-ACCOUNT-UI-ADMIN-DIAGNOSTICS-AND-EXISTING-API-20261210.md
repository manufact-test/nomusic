# A1-348 — клиентский Android A1: аккаунт, диагностика двух администраторов, промокоды и заявки

Дата: 10 декабря 2026  
Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Перед изменениями HEAD был `3d3238ebc6033bddb6491761267a367799f269ae`.  
Принятый owner audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` **не изменён**.

## Принцип и фактический текущий код

Клиентская Android A1 — подписанный собственный клон Яндекс Музыки с `ExitCallsiteWitness` и `NativeOwnerControlPlane`, а **существующая веб-админка** — `server/src/Admin/AdminPanel.php`. Это разные интерфейсы одной системы. CELIKOM должен иметь email-аккаунт, verified session, trial/promo/entitlement для signed Resolve. Оригинальная музыка Яндекса продолжает работать при отсутствии CELIKOM entitlement (fail-open).

Перед правками текущий `ExitCallsiteWitness.attachDiagnosticExportButton` добавлял большую видимую кнопку `CELIKOM: ... TXT` в правый верхний угол каждого Activity, **вызов export был без права пользователя**, а вход по email находился на long-press. Серверный `AuthController` уже имел register/login/verify-email/me/refresh/activate, `Application` — `/api/v1/promos/redeem`, `/api/v1/entitlement`, multipart `/api/v1/track-requests` и `/api/v1/uploads`. Расширение использует те же endpoint. Отдельная админка/учётные записи не создавались.

## Внесённые изменения (A1-346/347)

- В исходном `ExitCallsiteWitness` вместо большого универсального TXT-контрола теперь маленькая кнопка **CELIKOM**, открывающая меню аккаунта. Непосредственный click→export удалён. Элемент остаётся в том же Activity overlay; UI runtime/signer/owner handset **ещё не проверены**.
- `NativeOwnerControlPlane.checkDiagnosticAccess`: проверяет действующий bearer через **fresh `GET /api/v1/auth/me`**, требует `active` и положительный user ID, сверяет нормализованную почту с **ровно двумя email SHA256 отпечатками из прежнего Android `DiagnosticAccess`**. Внешнему пользователю пункт «Экспорт диагностики» не показывается. При нажатии разрешение перепроверяется тем же endpoint. Ошибка сети/смена owner epoch/неподтверждённая учётная запись → отказ; интерфейс и токены не доверяют локальному псевдо-role. Это ограничение приложения, не отдельная серверная privileged export API.
- Добавлена **регистрация** через уже существующий `POST /api/v1/auth/register`; подтверждение кода — прежний `/auth/verify-email`. Существующие encrypted AndroidKeyStore session, login, owner start, signed grant и audio код не переписывались. Вход/активация остаются серверным entitlement gate; новая регистрация не даёт playback сама по себе.
- В меню после входа — **Мой доступ** (read-only `/api/v1/entitlement`; пробный/промо/подписка/нет доступа), **Активировать промокод** (существующий `POST /api/v1/promos/redeem`), **Предложить отсутствующую песню** (существующий authenticated multipart `POST /api/v1/track-requests`), переход в другой аккаунт, повторная проверка соединения. В меню отображается email только после свежего `/auth/me`.
- `NativeYandexTrackLink` принимает **точный числовой Yandex Track ID** или canonical HTTPS share URL `music.yandex.ru/track/{id}` или `/album/{id}/track/{id}`. Не угадывает id по названию. Заявка принимает необязательные title/artist, не пересылает локальные файлы и не активирует доступ.
- Текущий код **не реализует полноценную загрузку аудиофайлов с Android**: `/api/v1/uploads` требует SAF/file picker, проверку длительности/прав, multipart stream и результаты модерации. Не выдавать готовность upload без отдельного клиентского шага. Также нет полной пользовательской формы поддержки, password recovery и управления сессиями; все эти сервисы на сервере частично существуют.

## Проверки и результат

- [Изолированный Java CI #48598803741](https://github.com/manufact-test/nomusic/actions/runs/48598803741) — **PASS** для начального account menu/admin export gate; compiled pure-Java diagnostic policy, static UI no direct-export assertions. [#48598803741] **не** компилирует весь Android модуль и не создаёт APK.
- `NativeDiagnosticAccessTest` проверяет deny ordinary account/invalid user/status/email, точность двух исторических fingerprints. `NativeYandexTrackLinkTest` проверяет правильные Yandex share paths/IDs и отбрасывание поддельных hosts/http/invalid ID.
- Существующая проверка `test_a1_mainline_runtime_inventory.py` привязана к количеству классов: добавлены два клиентских UI helper Java-класса, поэтому count обновлён **30→32** (итог общего source root **61→63**, включённых **58→60**) и отдельно ожидаются оба названия. Нет удаления или изменения классов FileInfo/Cipher/AudioTrack.
- Устаревший `test_a1_stage_b_audio_evidence.py` жёстко требовал прежний **публичный click→TXT** и long-press; обновлён на новую security policy, двойной /auth/me и запрет прямого экспорта. Это обновление UI assertions, не ослабление проверки Stage B/source.
- Все изменения кода находятся в клиентском интерфейсе/неаудиометодах `ExitCallsiteWitness`, `NativeOwnerControlPlane`, новых двух helper-классах и тестах/CI. **Нет изменений FileInfo/Resolve grant/DTO/Cipher/decoder/AudioTrack, backend routes, production DB, payment flags.**
- Новая клиентская APK **не собиралась специально и не устанавливалась** в рамках этой работы; owner не просили повторять альбом. Автоматические CI могут запускать JVM/Android guest validation из-за изменения этих исходников, но нет `[export-mainline-1]`/owner export запроса; **ни публичного релиза, ни production deploy** не выполнялось.

## Ещё не подтверждено и следующий шаг

1. Проверить последний полный relevant CI, включая native Java compile/Gradle (не путать synthetic Java с compile всего hook), прежде чем считать новый Android UI готовым. Старые workflow assertions теперь поправлены, но **не выдавать PASS до фактического результата**. Если native compile найдёт ошибку — исправить отдельно без вмешательства в audio.
2. Отдельный безопасный customer upload: выбор MP3 через Android SAF, multipart streaming в существующий /api/v1/uploads, декларация прав, оригинальная Yandex длительность, запросы и статусы модерации. Не создавать альтернативную upload API.
3. Доработать профиль: восстановление доступа по почте, выход из текущей CELIKOM-сессии, статус промокода/подписки с конкретным сроком, поддержка и заявки. У клиента должна быть понятная навигация, без постоянной публичной диагностики.
4. На отдельном разрешённом **UI-only release acceptance** проверить расположение компактной кнопки и регистрацию на HONOR; не возвращаться к полной диагностике Яндекса и не просить заново весь альбом. Текущий owner-accepted music остается frozen.
5. Если позже понадобится действительно конфиденциальная admin диагностика, перенести определение роли на серверный dedicated authorization capability; текущие два email hashes — прежняя согласованная **локальная UI policy**, а не серверный access token.

Следовать общему регламенту `docs/android/CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md`; никакого APK owner export без отдельного разрешения.
