-- Append-only friend policy versions preserve the rate of prior first payments.
CREATE TABLE IF NOT EXISTS referral_bonus_policy (
    version INT UNSIGNED PRIMARY KEY,
    percent_per_friend TINYINT UNSIGNED NOT NULL,
    monthly_cap_percent TINYINT UNSIGNED NOT NULL,
    effective_at DATETIME(6) NOT NULL,
    configured_by_admin_id BIGINT UNSIGNED NULL,
    UNIQUE KEY referral_policy_effective (effective_at),
    CONSTRAINT referral_policy_owner_fk FOREIGN KEY (configured_by_admin_id) REFERENCES admins(id),
    CONSTRAINT referral_policy_bounds CHECK (percent_per_friend BETWEEN 1 AND 20 AND monthly_cap_percent BETWEEN percent_per_friend AND 20)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
INSERT IGNORE INTO referral_bonus_policy(version,percent_per_friend,monthly_cap_percent,effective_at,configured_by_admin_id)
    VALUES(1,10,20,'1970-01-01 00:00:00.000000',NULL);
