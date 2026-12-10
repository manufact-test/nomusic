# A1-358 — Android CELIKOM: один клиентский интерфейс вместо диагностической сборки

**Дата:** 2026-12-10  
**Репозиторий/ветка:** `manufact-test/nomusic` / `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Начало этой серии:** `495adfe7b17a49fce5007eb5a961335baaf8f3c2`.  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.  
**Важно:** это разработка кода; итоговая APK и проверка на реальном HONOR 50 ещё не подтверждены.

## Запрос владельца

Никаких новых кругов исследования Яндекса; **одним этапом подготовить почти весь клиентский Android A1 UI**, чтобы затем один раз проверить вход, музыку, промокоды, отправку треков, загрузку MP3 и диагностику администраторов. Не создавать альтернативную админку: всё соединить с действующей серверной архитектурой CELIKOM и общими учётными записями desktop/extension. Прежняя кнопка Diagnostics/TXT не должна быть доступна обычным пользователям. Владелец требует сохранить работающий FileInfo→Cipher→AudioTrack.

## Код и связанные API

### Главный экран и роль
- `ExitCallsiteWitness.java`: маленькая кнопка **CELIKOM** только в `ru.yandex.music.main.MainScreenActivity`. Ранее большая поверхностная TXT-кнопка имела прямой публичный click→экспорт. Теперь кнопка открывает меню аккаунта.
- `NativeOwnerControlPlane.checkDiagnosticAccess`: **каждый раз** `GET /api/v1/auth/me` по реальному bearer, проверка `active`, `id>0`, нормализованной email и **ровно двух исторически разрешённых SHA256** из `android/native-companion/.../DiagnosticAccess.java`. Диагностика скрыта из menu для остальных, **повторный fresh check** непосредственно перед экспортом. Экспорт из consumer menu без проверки невозможен. Это существующая клиентская policy, **не серверная роль веб-админки**; двоих соответствующих пользователей нужно подтвердить на устройстве до выпуска.
- При отсутствии аккаунта CELIKOM **нет подмены**, но обычный Яндекс воспроизводится как прежде. При подтверждённом аккаунте/entitlement A1 запускает прежний signed Resolve; изменений в grant/DTO/Cipher/AudioTrack нет.

### Аккаунт и права
- `/api/v1/auth/register`, `login`, `verify-email`, `resend-verification`, `request-reset`, `reset-password`, `me`, `sessions`, `sessions/revoke`, `logout` — прежние серверные маршруты. Android Session — прежний encrypted AndroidKeyStore; второй системы паролей нет.
- Клиентские экраны `NativeCustomerScreens`: профиль/email, сессии устройств и отзыв других сессий, восстановление пароля по email+6 цифрам, повторное письмо подтверждения, logout с локальной очисткой даже при сетевой ошибке. UI отвечает честно, если удалённый logout не подтверждён.
- `/api/v1/entitlement` и read-only `/api/v1/subscription` (включается серверным флагом) показывают источник/срок действия. **Checkout отсутствует**; никакой «Оплатить» не добавляли, UI сообщает, что подключение платежей готовится.
- `/api/v1/promos/redeem` — активация кода, затем обновление фактического серверного доступа; клиент ничего сам не начисляет.

### Песни и поддержка
- `NativeYandexTrackLink` принимает строгую цифровую Yandex Track ID или официальный HTTPS share URL; ID **не угадывается** по title/artist.
- `/api/v1/track-requests` — заявка на отсутствующую песню (без загруженного файла), `/api/v1/tracks/version-status` — чтение состояния `none/pending/approved`.
- `/api/v1/support` и `/api/v1/support/{id}` — создать тикет, просмотреть последние 5 и перейти на следующую страницу, открыть переписку и пролистать прошлые сообщения. Никаких секретов, диагностических TXT и account cookies в support body автоматически не пересылается.
- **Настоящая MP3 загрузка** из Android:
  - `NativeCustomerScreens.showUpload` сначала читает `/api/v1/config` и проверяет `upload_enabled`.
  - UI запрашивает официальную ссылку/Track ID, исполнителя, название, альбом, длительность **оригинала** `MM:SS` или `HH:MM:SS` и обязательное подтверждение прав на аудиофайл.
  - `NativeCustomerFilePicker` использует штатный Android platform `Fragment.startActivityForResult(ACTION_OPEN_DOCUMENT)` и `onActivityResult`, без несуществующего `Instrumentation.callActivityOnActivityResult`. Кнопка не требует изменения манифеста Яндекса и не касается проигрывателя. **Проверить реальную доставку результата на устройстве обязательно**, т.к. host Activity должна корректно передавать `onActivityResult`.
  - `NativeCustomerUpload` читает только возвращённый `content://` URI, ограничивает 32 MiB/серверным `max_upload_size`, спулирует файл в private cache на воркере, отправляет `multipart/form-data` с точным Content-Length, `request_id UUID`, `declaration=1`, постоянным именем файла и bearer в существующий **`POST /api/v1/uploads`**. После возврата временный файл удаляется; uploader никогда не меняет AudioGrant/FileInfo.
  - Сервер **строго** проверяет реальные MP3 bytes, длительность ±1500ms, доступ, права, дубли, лимиты; все новые кандидаты поступают только в `pending` на модерацию. Успешная загрузка **не равна** одобрению или реальной подмене.
  - Отдельная `customerNetwork` (два потока) для загрузки, support, promo, account views. Audio grant/prefetch и его `network` не блокируются 30МБ upload и длинными пользовательскими запросами.

### UI layout
Меню компактное, системные Android `AlertDialog`/scrollable формы:
- до входа: войти, зарегистрироваться, подтвердить email, повторное письмо, восстановить пароль;
- после входа: профиль, срок доступа/подписки, промокод, загрузить MP3, предложить отсутствующую песню, статус версии, поддержка/история, устройства, проверка подключения, смена аккаунта и выход;
- ровно двум разрешённым администраторам добавляется **TXT** после повторного контроля identity.

Это рабочий пакет интерфейсных функций для одного consolidated owner test, **ещё не маркетинговая вёрстка Pixel-perfect**.

## Тестирование и ограничения

- Существующие аудиоклассы FileInfo/Cipher/Decoder/AudioTrack и оригинальная Yandex binary **не изменены**.
- Изолированные JDK-тесты `NativeDiagnosticAccessTest` и `NativeYandexTrackLinkTest`, статические customer-UI проверки в `.github/workflows/android-a1-account-ui-security-contract.yml`.
- Старый `a1_mainline_runtime_inventory` считал 30 корневых классов до начала consumer UI; сейчас **35** (пять новых pure/client UI helper classes: `NativeDiagnosticAccess`, `NativeYandexTrackLink`, `NativeCustomerUpload`, `NativeCustomerScreens`, `NativeCustomerFilePicker`). Shared 28 и authorized 3 по-прежнему. Total source roots 66, included source count 63 (3 retired exclusions сохранены).
- Устаревший `test_a1_stage_b_audio_evidence` раньше требовал открытую TXT-кнопку. Assertions обновлены на закрытую admin policy; другой Stage B audio код и тесты не ослаблены.
- **Состояние CI:** соответствующие workflow после большой серии incremental commits необходимо проверить на последнем HEAD; изолированный ранний [A1-346 CI #48598803741](https://github.com/manufact-test/nomusic/actions/runs/48598803741) PASS; предшествующий A1-348 exact JVM observer PASS. Сами эти PASS **не подтверждают** компиляцию новых UI классов и реальную SAF отправку. Запуски full ARM13/x64 на новой серии могли быть в очереди; следить за status, не объявлять успех до результатов.
- **Не готово к утверждению владельцем до одного consolidated test:** реальная native UI overlay на Yandex MainScreen, системный MP3 file picker/result delivery, email SMTP на live backend, доступность `user_uploads_enabled`, 2 admin fingerprints, настоящий backend moderation и реальное аудио после UI code changes. Эти проверки отделены от старого owner-accepted альбома; нет необходимости повторять весь прошлый forensic диагностика A1.
- **Оплата/реальные подписки** отдельно, публичную оплату/Store/repo visibility не трогать. Если флаг uploads не включён, честно показывать «Приём MP3 отключён», не обходить.
- Ограничение v1: длительность **оригинальной** песни вводится вручную; автоподстановка из Yandex UI ещё не реализована, чтобы не менять frozen audio/host bindings. Прекращение процесса во время spool может оставить временный app-private файл. UX-v1 использует platform Fragment (API deprecated, работает Android 9+); его восстановление после уничтожения Activity и доставка результата должны быть проверены на владельческом устройстве.
- Нет новой owner test APK/релиза, `[export-mainline-1]` не использовался, нет prod deploy и изменений базы.

## Следующий шаг

1. **Сначала** дождаться результата последнего x64 module compile + MAINLINE-1 JVM + isolated customer UI contract (не нужно owner test до compile).
2. Исправить только клиентский compile/UI, не трогать frozen audio.
3. Подготовить **одну** авторизованную PRIVATE/DRAFT тестовую APK после gate, если владелец подтверждает единый приёмочный прогон.
4. Единственный пользовательский test checklist: вход/регистрация/код, промо+срок, прослушивание нескольких песен, заявка Track ID, SAF MP3 выбор+pending, поддержка, owner TXT/обычный пользователь без TXT, logout/оригинал. Не проводить новую полную диагностику Яндекса.
5. Если все пункты приняты — отметить готовность UX, но не публиковать без отдельного разрешения.

Связанные документы: [A1-345 admin backend](A1-345-EXISTING-ADMIN-READONLY-RESOLVE-READINESS-AND-BILLING-GATES-20261210.md), [A1-348 first customer panel](A1-348-CUSTOMER-ACCOUNT-UI-ADMIN-DIAGNOSTICS-AND-EXISTING-API-20261210.md), [NEXT-CHAT](NEXT-CHAT.md), [rules](CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md).
