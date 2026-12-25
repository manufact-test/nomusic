# CELIKOM — чек-лист запуска сайта · 25.12.2026

Статусы: DONE — подготовлено/проверено; PREVIEW — в закрытой живой CMS; READY — готово в ветке, не развёрнуто; OPEN — требуется выполнение; BLOCKED — зависит от других задач. Это не разрешение на публичный релиз.

| Направление | Статус | Кто/зависимость |
|---|---|---|
| Цена $2,99, 72 часа, единый аккаунт | PREVIEW | Draft v6; проверено 49917803403 |
| Бонусы за песни, реферальная программа, промокоды, примеры | PREVIEW | Правила в контенте; фактическое списание/совмещение скидок — отдельно |
| FAQ, инструкции Windows/Android/Chrome | PREVIEW | 37 вопросов; обновить формулировки под финальные релизы |
| SEO-метаданные | PREVIEW | Финальная проверка после выбора публичных URL |
| Адаптивность, CMS, backup/rollback черновика | DONE | Предыдущие CI и live backup; финальная проверка релизной версии отдельно |
| Политика конфиденциальности, соглашение, оплата/возвраты | PREVIEW | Редакционные проекты 25.12; не окончательная юридическая редакция |
| Контакты и футер | PREVIEW | Почта celikom.music@proton.me, Instagram /celikom.music/, Telegram /celikom_music подтверждены владельцем |
| Перенос юридического пакета в защищённый preview | PREVIEW | FlokiNET run 51830883030 SUCCESS; live render, guard, backup и неизменность CMS подтверждены |
| Действующие стабильные ссылки Windows/Android | DONE (код main) | Автоматическая информация о принятом релизе; проверить на живой странице, не затирать старой копией |
| Chrome Web Store и ссылка на скачивание | BLOCKED | После подтверждённой публикации расширения |
| Установка: единый актуальный блок трёх платформ и FAQ | PREVIEW | Три карточки в preview; текущие Windows/Android stable ссылки сохраняются, Chrome ожидает публикации; финальная сверка FAQ при релизе |
| Наглядный блок цены, скидок и оплаты вне FAQ | PREVIEW | Новый блок $2,99, 72 часа, 20% и 50%; оплата закрыта, без ложного CTA |
| Поддержка, контакты, проверка всех ссылок | OPEN | Можно проверить самостоятельно; доставка обращений и ответственный — отдельная приёмка |
| Юридический оператор/продавец и рынки | BLOCKED | Решение владельца; никакой вымышленной юрисдикции или реквизитов |
| Проверка прав на музыкальные записи и демонстрации, фактической обработки данных | BLOCKED | Владелец и юридическая приёмка, инвентаризацию можно подготовить |
| Окончательная редакция документов и публичные URL | BLOCKED | После определения продавца/оператора и проверки фактов |
| Реальная оплата Stars, TON/USDT, продление, отмена, возвраты | BLOCKED | Платёжный шлюз; ТЗ PAYMENT-REFUND-REQUIREMENTS-20261225.md |
| Кнопки оплаты, инструкции, расчёт и списание скидок | BLOCKED | Подготовлен контракт стыка сайта и шлюза; после подтверждения интеграции и правил бонусов |
| Финальная безопасность, SEO, sitemap/robots, канонические URL | READY (пакет) | SEO план и private release templates; реальные публичные URL, security и HTTP-проверки при запуске |
| Сквозной тест установки → аккаунт → пробный срок → оплата → возврат | BLOCKED | После готовности приложений/платежей, контрольный платёж с владельцем |
| Аналитика и согласия | OPEN / LAST | По прямому указанию владельца только в самом конце |
| Публичное открытие и индексация | BLOCKED | Совместная приёмка и отдельное явное разрешение владельца |

## Интеграция актуального кода
Базовый main 8f2365133041ea3d2bf7aefde586cb9ad382c454. В admin/index.php добавлен только защищённый маршрут документов и footer hook; сохранён AndroidOwnerReleaseInfo и ссылка тестовой APK. Для регрессионной проверки в рабочую ветку синхронизированы CmsV10OwnerMotion и три актуальных release info класса с тестами. Approved template/manifest и данные CMS не меняются. Переносить на сервер только согласованный legal delta (admin/index.php, app/src/CommercialLegalPreview.php, app/Config/commercial-legal-preview.json), после проверки точного текущего исходника. Не переносить всю ветку на сервер. Не изменять текущие release feeds, DB, приложения, gate и published revision.

25.12 — дополнительный пакет: preview-коммерческий блок, карточка Chrome, сохранение действующих релизных ссылок, SEO шаблоны, контракт шлюза и регрессионные проверки. Аналитика не подключена. Развёртывание не подтверждено; не отмечать PREVIEW до проверки живого сайта.

## Повторная проверка 25.12.2026 — размещение остаётся OPEN / BLOCKED
- PR #174 открыт (draft), head `1f487363b8737cca1268c0f286e7f5607406b82b`, три файла website; на момент проверки mergeable, base main `48842bde8678533e364997d68307ed908fd54bdd`. Не сливался и не развёртывался. Все три blob SHA совпадают с проверенным исходником CI `59b383a1c4897fa1cd09d466834bff895099bccd` (run 51805458025).
- Последняя подтверждённая внешняя проверка из этого CI: анонимные / и /admin/ — HTTP 401. Прямой запрос из текущего чата не вернул страницу; авторизованный live smoke, резервная копия нового размещения и визуальная приёмка не выполнены.
- Старый run 49934953437: ошибка временного проверочного скрипта `http.py`; при новом размещении использовать уникальное имя, например `verify_legal_preview.py`, проверять импорт стандартного `http.client` и запуск smoke до замены файлов. Старый payload не переиспользовать, текущий maintenance-request на main относится к завершённому Android 100.30 / A1-556; не изменять его и не повторять старый run.
- Штатный restricted Floki workflow не поддерживает website deploy, административный workflow активен, но для сайта нет подходящей ручной операции, а доступный коннектор не предоставляет запуск нового workflow или SSH. Предыдущий административный запрос был заблокирован; не обходить это ограничение. Hostinger workflows не использовать. Требуется отдельное выполнение через авторизованного оператора/штатный канал FlokiNET с согласованным актуальным пакетом, backup и rollback, проверкой текущего live исходника и сохранением CMS, защиты, загрузок и feeds. Не включать публичные платежи, индексацию или аналитику.
- После установки: авторизованный /admin/?view=preview, четыре страницы документов, футер, цена, FAQ, три карточки установки, стабильные загрузки, desktop/mobile; проверить анонимный HTTP 401, отсутствие изменений в CMS и release feeds. Только после этого отмечать PREVIEW. Коммерческие блокеры выше сохраняются.

## 25.12.2026 — новый пакет установлен на защищённый FlokiNET (актуальный статус)
- Owner-approved PR #174, source `1f487363b8737cca1268c0f286e7f5607406b82b`, three exact website files; administrative request commit `bb6590327b8abd6b0ab470e9fc26d0af7d02d9e4`, [Actions 51830883030](https://github.com/manufact-test/nomusic/actions/runs/51830883030) SUCCESS. Reused the same authorized push-triggered workflow from ordinary chat, without changing permissions or workflow. Fixed Python script name collision; `PYTHON_IMPORT_OK`.
- Server log: `WEBSITE_LEGAL_PREVIEW_LIVE_RENDER_AUTH_AND_ROLLBACK_BACKUP_PASS`, `FLOKI_MAINTENANCE_OPERATION_OK`, `WEBSITE_CMS_STATE_UNCHANGED` (draft 6, published revision 1). Exact three installed blobs checked; backup created; existing published homepage unchanged, anonymous access 401, legal route CMS-session protection checked, read-only rendering of four documents and commercial footer passed. No public activation, payments, analytics or feed modifications. PR source not merged by this operation.
- Supersedes earlier deployment-blocked notes. Owner preview: https://celikom.com/admin/?view=preview. Remaining: authenticated browser visual desktop/mobile acceptance and direct verification of every download/link; no browser session or new screenshots available in this chat. Issue #175 remains open for acceptance. Commercial/legal/payment/Chrome/public-launch blockers remain.
