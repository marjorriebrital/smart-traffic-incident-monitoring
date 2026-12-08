CREATE DATABASE IF NOT EXISTS smart_traffic_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_traffic_db;

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    role ENUM('ADMINISTRATOR', 'TRAFFIC_OFFICER') NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_users_username (username),
    KEY idx_users_role_active (role, is_active)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS locations (
    location_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    location_name VARCHAR(120) NOT NULL,
    barangay VARCHAR(100) NOT NULL,
    street_name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (location_id),
    UNIQUE KEY uk_locations_name_barangay (location_name, barangay),
    KEY idx_locations_barangay (barangay)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS incidents (
    incident_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    incident_type ENUM('ACCIDENT', 'ROAD_OBSTRUCTION', 'TRAFFIC_CONGESTION') NOT NULL,
    location_id BIGINT UNSIGNED NOT NULL,
    description TEXT NOT NULL,
    reported_by_user_id BIGINT UNSIGNED NOT NULL,
    reported_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    severity ENUM('LOW', 'MODERATE', 'HIGH', 'CRITICAL') NOT NULL,
    status ENUM('REPORTED', 'IN_PROGRESS', 'RESOLVED') NOT NULL DEFAULT 'REPORTED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (incident_id),
    KEY idx_incidents_type (incident_type),
    KEY idx_incidents_status (status),
    KEY idx_incidents_severity (severity),
    KEY idx_incidents_reported_at (reported_at),
    KEY idx_incidents_location (location_id),
    KEY idx_incidents_reporter (reported_by_user_id),
    CONSTRAINT fk_incidents_location
        FOREIGN KEY (location_id) REFERENCES locations (location_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_incidents_reporter
        FOREIGN KEY (reported_by_user_id) REFERENCES users (user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS activity_logs (
    activity_log_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NULL,
    username VARCHAR(50) NOT NULL,
    action VARCHAR(60) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    occurred_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (activity_log_id),
    KEY idx_activity_logs_user_time (user_id, occurred_at),
    KEY idx_activity_logs_action_time (action, occurred_at),
    CONSTRAINT fk_activity_logs_user
        FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

INSERT INTO locations (location_name, barangay, street_name, description)
VALUES
    ('J.C. Aquino Avenue - Demo Location', 'Barangay 26', 'J.C. Aquino Avenue', 'Demonstration location; verify the exact barangay assignment before operational use.'),
    ('Libertad Road - Demo Location', 'Libertad', 'Libertad Road', 'Demonstration location; verify the exact barangay assignment before operational use.')
ON DUPLICATE KEY UPDATE
    street_name = VALUES(street_name);
