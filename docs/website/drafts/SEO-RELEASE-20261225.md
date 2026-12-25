# CELIKOM — техническое SEO перед запуском

Фактический сайт закрыт; не отключать Basic Auth, X-Robots-Tag noindex, nofollow, noarchive, не публиковать sitemap и не подавать URL в Search Console до отдельного решения. Robots.txt сам по себе не защищает закрытый контент.

## Метаданные после утверждения
| URL | Title | Description |
|---|---|---|
| https://celikom.com/ | CELIKOM — знакомые версии песен в Яндекс Музыке | CELIKOM помогает вернуть знакомое звучание песен в Яндекс Музыке на Windows, Android и Chrome. Узнай об установке, подписке и скидках. |
| https://celikom.com/privacy/ | Политика конфиденциальности — CELIKOM | Как CELIKOM обрабатывает данные аккаунта, защищает сведения пользователей и принимает запросы о персональных данных. |
| https://celikom.com/terms/ | Пользовательское соглашение — CELIKOM | Условия использования CELIKOM, правила аккаунта, подписки и участия в музыкальном каталоге. |
| https://celikom.com/payment-terms/ | Условия оплаты и возврата — CELIKOM | Стоимость подписки, способы оплаты, продление, скидки и порядок возврата средств в CELIKOM. |
| https://celikom.com/contacts/ | Контакты и поддержка — CELIKOM | Официальная почта, Telegram и Instagram CELIKOM, способы обращения в поддержку. |

URL документов — предложенные, НЕ действующие. До создания публичных маршрутов и юридической приёмки не добавлять в sitemap. В закрытом предпросмотре оставить noindex и текущие title; не публиковать фиктивные данные организации, отзывы, цену работающего предложения, FAQ rich results или лицензии. На финальных URL — один self canonical, один H1, уникальные title/description, ru, UTF-8, Open Graph title/description/url/type; og:image только после подтверждения реального файла 1200×630. Настроить один основной HTTPS домен и 301 для альтернативных доменов, не менять DNS автоматически.

## Файлы
Готовые примеры в website/app/Config/seo-release/ находятся вне публичного корня: robots.staging.txt, robots.release.txt, sitemap.xml (только главная, остальные URL после подтверждения). Перед активацией проверить каждый URL GET 200, canonical, отсутствие noindex, отсутствующие редиректы и публичные права. /admin/ остаётся защищённым, downloads и технические запросы не индексируются. Проверить реальные правила nginx до выкладки. Не отправлять sitemap сейчас.

Источники: https://developers.google.com/search/docs/crawling-indexing/robots/intro ; https://developers.google.com/search/docs/crawling-indexing/block-indexing ; https://developers.google.com/search/docs/fundamentals/get-started-developers .
