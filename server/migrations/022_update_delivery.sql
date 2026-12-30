-- Per account, installation and exact target. Client reports are operational
-- evidence only, never installation/entitlement authorization.
CREATE TABLE IF NOT EXISTS update_deliveries (
 user_id BIGINT UNSIGNED NOT NULL,
 installation_id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
 kind ENUM('celikom','yandex') NOT NULL,
 identity_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
 target_version VARCHAR(64) CHARACTER SET ascii NOT NULL,
 current_version VARCHAR(64) CHARACTER SET ascii NOT NULL,
 attempt_id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
 attempts INT UNSIGNED NOT NULL,
 failures INT UNSIGNED NOT NULL,
 stage VARCHAR(24) CHARACTER SET ascii NOT NULL,
 reason VARCHAR(80) CHARACTER SET ascii NOT NULL,
 last_failure VARCHAR(80) CHARACTER SET ascii NOT NULL,
 revision BIGINT UNSIGNED NOT NULL,
 started_at DATETIME(6) NOT NULL,
 updated_at DATETIME(6) NOT NULL,
 retry_at DATETIME(6) NULL,
 last_contact_at DATETIME(6) NOT NULL,
 PRIMARY KEY(user_id,installation_id,kind,identity_hash),
 KEY update_delivery_attention(stage,last_contact_at),
 CONSTRAINT update_delivery_user FOREIGN KEY(user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
