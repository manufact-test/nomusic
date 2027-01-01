<?php

declare(strict_types=1);

$value = static fn (string $name, string $default = ''): string => getenv($name) !== false ? (string) getenv($name) : $default;
$boolean = static fn (string $name): bool => filter_var(getenv($name) ?: '0', FILTER_VALIDATE_BOOL);

return [
    'environment' => $value('APP_ENV', $value('CELIKOM_APP_ENV', 'local')),
    'debug' => $boolean('CELIKOM_APP_DEBUG'),
    'version' => '0.4.0',
    'db_host' => $value('DB_HOST', '127.0.0.1'),
    'db_port' => (int) $value('DB_PORT', '3306'),
    'db_name' => $value('DB_NAME'),
    'db_user' => $value('DB_USER'),
    'db_password' => $value('DB_PASSWORD'),
    'storage_driver' => $value('STORAGE_DRIVER', 'local'),
    'storage_path' => $value('STORAGE_PATH', dirname(__DIR__) . '/storage/audio'),
    'audio_signing_key' => $value('AUDIO_SIGNING_KEY'),
    'audio_token_ttl' => (int) $value('AUDIO_TOKEN_TTL_SECONDS', '600'),
    'resolve_cache_ttl_seconds' => (int) $value('RESOLVE_CACHE_TTL_SECONDS', '120'),
    'negative_cache_ttl_seconds' => (int) $value('NEGATIVE_CACHE_TTL_SECONDS', '15'),
    'test_api_token' => $value('API_TEST_TOKEN'),
    'owner_upload_token' => $value('UPLOAD_OWNER_TOKEN'),
    'owner_uploads_enabled' => $boolean('FEATURE_OWNER_UPLOADS'),
    'admin_enabled' => $boolean('FEATURE_ADMIN'),
    'entitlement_enabled' => $boolean('FEATURE_USER_ENTITLEMENT'),
    'user_uploads_enabled' => $boolean('FEATURE_UPLOADS'),
    'auth_enabled' => $boolean('FEATURE_USER_AUTH'),
    // Read-only Stage11 views; never enables payments or subscription entitlement.
    'billing_views_enabled' => $boolean('FEATURE_BILLING_VIEWS'),
    // Independent, fail-closed commercial gate. OFF until a verified
    // payment provider is connected and existing paid accounts reconciled.
    'paid_entitlement_enabled' => $boolean('FEATURE_PAID_ENTITLEMENT'),
    'referrals_enabled' => $boolean('FEATURE_REFERRAL_ATTRIBUTION'),
    'reward_eligibility_enabled' => $boolean('FEATURE_REWARD_ELIGIBILITY'),
    // Private mail credentials; default OFF until the selected transport and DNS are verified.
    'mail_transport' => $value('CELIKOM_MAIL_TRANSPORT'),
    'mail_brevo_api_key' => $value('CELIKOM_BREVO_API_KEY'),
    'mail_host' => $value('CELIKOM_SMTP_HOST'),
    'mail_port' => (int)$value('CELIKOM_SMTP_PORT','0'),
    'mail_user' => $value('CELIKOM_SMTP_USER'),
    'mail_password' => $value('CELIKOM_SMTP_PASSWORD'),
    'mail_from' => $value('CELIKOM_MAIL_FROM'),
    'mail_code_pepper' => $value('CELIKOM_MAIL_CODE_PEPPER'),
    'owner_reports_enabled' => $boolean('FEATURE_OWNER_REPORTS'),
    'owner_report_token' => $value('REPORT_OWNER_TOKEN'),
    'api_enabled' => $boolean('FEATURE_REPLACEMENTS'),
    'analytics_enabled' => $boolean('FEATURE_ANALYTICS'),
    // Independent of the legacy extension events API; OFF until reviewed.
    'product_analytics_enabled' => $boolean('FEATURE_PRODUCT_ANALYTICS'),
    'product_analytics_dir' => $value('PRODUCT_ANALYTICS_DIR'),
    'product_analytics_download_log' => $value('PRODUCT_ANALYTICS_DOWNLOAD_LOG'),
    'analytics_privacy_key' => $value('ANALYTICS_PRIVACY_KEY'),
    'analytics_retention_days' => (int) $value('ANALYTICS_RETENTION_DAYS', '30'),
    'max_audio_size' => (int) $value('MAX_AUDIO_SIZE', '31457280'),
    'minimum_extension_version' => '0.4.0',
    'allowed_origins' => $value('APP_ENV') === 'test' && str_starts_with($value('CELIKOM_TEST_ORIGIN'), 'http://127.0.0.1:')
        ? ['https://music.yandex.ru', $value('CELIKOM_TEST_ORIGIN')]
        : ['https://music.yandex.ru'],
];
