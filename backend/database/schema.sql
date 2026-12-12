-- Smart Lost & Found Management System - MySQL Schema
CREATE DATABASE IF NOT EXISTS smart_lost_found
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE smart_lost_found;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(30),
    department VARCHAR(120),
    role ENUM('USER', 'MODERATOR', 'ADMIN') NOT NULL DEFAULT 'USER',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    reset_token VARCHAR(128),
    reset_token_expiry DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference_id VARCHAR(32) NOT NULL UNIQUE,
    item_name VARCHAR(160) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description TEXT NOT NULL,
    item_type ENUM('LOST', 'FOUND') NOT NULL,
    color VARCHAR(60),
    brand VARCHAR(80),
    location VARCHAR(180) NOT NULL,
    event_date DATE NOT NULL,
    image_path VARCHAR(255),
    sensitive_details TEXT,
    contact_info VARCHAR(160),
    storage_location VARCHAR(180),
    status ENUM('LOST', 'FOUND', 'CLAIM_PENDING', 'CLAIM_APPROVED', 'CLAIM_REJECTED', 'RECOVERED', 'CLOSED') NOT NULL,
    moderation_status ENUM('PENDING_REVIEW', 'VERIFIED', 'FLAGGED', 'REMOVED') NOT NULL DEFAULT 'PENDING_REVIEW',
    moderation_notes VARCHAR(500),
    reported_by_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_items_reported_by FOREIGN KEY (reported_by_id) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_items_reference_id (reference_id),
    INDEX idx_items_type_status (item_type, status),
    INDEX idx_items_category (category),
    INDEX idx_items_location (location),
    INDEX idx_items_event_date (event_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS claims (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    claim_reference_id VARCHAR(32) NOT NULL UNIQUE,
    item_id BIGINT NOT NULL,
    claimant_id BIGINT NOT NULL,
    ownership_reason TEXT NOT NULL,
    approximate_purchase_date DATE,
    identifying_details TEXT NOT NULL,
    supporting_document_path VARCHAR(255),
    contact_details VARCHAR(160) NOT NULL,
    status ENUM('PENDING', 'FORWARDED', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    reviewed_by_id BIGINT,
    review_remarks TEXT,
    forwarded_by_id BIGINT,
    moderator_remarks TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME,
    CONSTRAINT fk_claims_item FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE,
    CONSTRAINT fk_claims_claimant FOREIGN KEY (claimant_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_claims_reviewed_by FOREIGN KEY (reviewed_by_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_claims_forwarded_by FOREIGN KEY (forwarded_by_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_claims_reference_id (claim_reference_id),
    INDEX idx_claims_status (status),
    INDEX idx_claims_item_claimant (item_id, claimant_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(60) NOT NULL,
    reference_id VARCHAR(40),
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_notifications_user_read (user_id, is_read)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS recoveries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_id BIGINT NOT NULL UNIQUE,
    claimant_id BIGINT NOT NULL,
    handed_over_by_id BIGINT,
    recovery_date DATETIME,
    recovery_status ENUM('AWAITING_HANDOVER', 'HANDED_OVER', 'CONFIRMED_BY_OWNER', 'CLOSED') NOT NULL DEFAULT 'AWAITING_HANDOVER',
    confirmation_details TEXT,
    owner_confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    owner_confirmed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_recoveries_item FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE,
    CONSTRAINT fk_recoveries_claimant FOREIGN KEY (claimant_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_recoveries_handed_over_by FOREIGN KEY (handed_over_by_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    performed_by_id BIGINT,
    performed_by_email VARCHAR(160),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id BIGINT,
    details TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_performed_by FOREIGN KEY (performed_by_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_audit_entity (entity_type, entity_id),
    INDEX idx_audit_created_at (created_at)
) ENGINE=InnoDB;
