# 17.12.2026 — правовые страницы, подвал и контакты

Владелец поручил юридические страницы, футер, контакты. Аналитика только в самом конце. Существующий коммерческий draft v6 и опубликованная ревизия 1 не изменяются.

Реализован owner-only preview через существующий аутентифицированный /admin/?view=preview: блок футера «Документы» и «Связь с нами», 4 страницы /admin/?view=legal&doc=privacy|terms|payment|contacts. Только закрытый staging; отдельные публичные URL не открываются, при наличии production approval legal draft недоступен. Утверждённый шаблон v10, manifest, сайт homepage, аудио, FAQ, CMS БД и приложения не меняются. Тексты хранятся отдельно в приватном JSON, render только с HTML escaping, whitelist doc id, noindex. На каждой странице обозначен статус черновика и редакционные задачи. Пока не добавляются фиктивные контакты, внешние ссылки, аналитика или неработающие CTA.

Проверены источники (17.12.2026): GDPR, ст. 13–14 https://eur-lex.europa.eu/eli/reg/2016/679/oj/eng/ ; Consumer Rights Directive (актуальная консолидация 27.09.2026) https://eur-lex.europa.eu/legal-content/EN/ALL/?uri=CELEX%3A02011L0083-20260927 ; Digital Content Directive https://eur-lex.europa.eu/eli/dir/2019/770/oj ; Telegram Stars https://core.telegram.org/bots/payments-stars (XTR внутри Telegram, /paysupport и refundStarPayment). Применимость конкретных требований зависит от оператора, целевых рынков и фактического продукта; не объявлять тексты юридически утверждёнными. Не заявлять, что лицензии на каталог получены или права проверены.

Для выпуска нужны официальный оператор/юрисдикция/реквизиты, точная Proton-почта, ссылки Instagram/Telegram, условия поставщиков оплаты/возвратов, проверка фактических данных/сроков хранения и лицензий, юридическая приёмка. После согласования отдельный публичный маршрут/версия с механизмом release gate, без редакционных заметок; не открывать автоматически.

CI: PHP lint/render, 4 страницы + футер в Chromium 320/390/768/1440, регрессии коммерческого черновика и MySQL. Live deployment only via existing authorized maintenance, exact source checks and rollback; no public publication.
