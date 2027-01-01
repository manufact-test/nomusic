-- Independent analytics; no modification, join lock or foreign key on existing tables.
CREATE TABLE IF NOT EXISTS product_activity_days (
    activity_day DATE NOT NULL,
    user_id BIGINT UNSIGNED NOT NULL,
    platform ENUM('windows','android','extension','unknown') NOT NULL,
    last_hour BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (activity_day,user_id,platform),
    KEY activity_account (user_id,activity_day,platform),
    KEY activity_hour (last_hour,user_id,platform)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS product_download_days (
    activity_day DATE NOT NULL,
    kind ENUM('windows_site','android_site','windows_release','android_release') NOT NULL,
    completed BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (activity_day,kind)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS product_download_offsets (
    file_identity VARCHAR(80) CHARACTER SET ascii COLLATE ascii_bin NOT NULL PRIMARY KEY,
    byte_offset BIGINT UNSIGNED NOT NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;
