CREATE DATABASE IF NOT EXISTS Jugaadly;
USE Jugaadly;

CREATE TABLE users (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(25),
    role VARCHAR(30) NOT NULL DEFAULT 'user',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE business_profiles (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL UNIQUE,
    organization_name VARCHAR(180) NOT NULL,
    business_type VARCHAR(100),
    verification_status VARCHAR(30) DEFAULT 'pending',
    service_area VARCHAR(255),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;


CREATE TABLE categories (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    prohibited BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS subcategories (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT UNSIGNED NOT NULL,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    UNIQUE (category_id, name),
    FOREIGN KEY (category_id) REFERENCES categories(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS material_listings (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    supplier_id BIGINT UNSIGNED NOT NULL,
    category_id BIGINT UNSIGNED NOT NULL,
    subcategory_id BIGINT UNSIGNED,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    composition VARCHAR(255),
    dimensions VARCHAR(255),
    quantity_total DECIMAL(12,3) NOT NULL,
    quantity_available DECIMAL(12,3) NOT NULL,
    quantity_reserved DECIMAL(12,3) DEFAULT 0,
    quantity_exchanged DECIMAL(12,3) DEFAULT 0,
    unit VARCHAR(30) NOT NULL,
    condition_grade VARCHAR(30),
    location VARCHAR(255),
    latitude DECIMAL(10,7),
    longitude DECIMAL(10,7),
    available_from DATE,
    available_until DATE,
    pickup_details TEXT,
    status VARCHAR(30) DEFAULT 'draft',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    CHECK (
        quantity_total >= 0
        AND quantity_available >= 0
        AND quantity_reserved >= 0
        AND quantity_exchanged >= 0
        AND quantity_available + quantity_reserved
        + quantity_exchanged <= quantity_total
    ),
    FOREIGN KEY (supplier_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (category_id) REFERENCES categories(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (subcategory_id) REFERENCES subcategories(id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    INDEX idx_listings_supplier (supplier_id),
    INDEX idx_listings_category (category_id),
    INDEX idx_listings_status (status),
    INDEX idx_listings_location (location)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS listing_images (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    file_url VARCHAR(2048) NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (listing_id) REFERENCES material_listings(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    INDEX idx_listing_images_listing (listing_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS exchange_requests (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    buyer_id BIGINT UNSIGNED NOT NULL,
    requested_qty DECIMAL(12,3) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    proposed_terms TEXT,
    status VARCHAR(30) DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    CHECK (requested_qty > 0),
    FOREIGN KEY (listing_id) REFERENCES material_listings(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (buyer_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_requests_listing (listing_id),
    INDEX idx_requests_buyer (buyer_id),
    INDEX idx_requests_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS offer_history (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT UNSIGNED NOT NULL,
    offered_by_user_id BIGINT UNSIGNED NOT NULL,
    offered_qty DECIMAL(12,3) NOT NULL,
    terms TEXT,
    response_status VARCHAR(30) DEFAULT 'pending',
    offer_version INT UNSIGNED NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (offered_qty > 0),
    UNIQUE (request_id, offer_version),
    FOREIGN KEY (request_id) REFERENCES exchange_requests(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (offered_by_user_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_offers_request (request_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS exchanges (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT UNSIGNED NOT NULL UNIQUE,
    supplier_id BIGINT UNSIGNED NOT NULL,
    buyer_id BIGINT UNSIGNED NOT NULL,
    agreed_qty DECIMAL(12,3) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    pickup_slot DATETIME,
    collection_location VARCHAR(255),
    status VARCHAR(30) DEFAULT 'confirmed',
    completed_at DATETIME,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    CHECK (agreed_qty > 0),
    FOREIGN KEY (request_id) REFERENCES exchange_requests(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (supplier_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (buyer_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_exchanges_supplier (supplier_id),
    INDEX idx_exchanges_buyer (buyer_id),
    INDEX idx_exchanges_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS handover_confirmations (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    exchange_id BIGINT UNSIGNED NOT NULL,
    confirmed_by_user_id BIGINT UNSIGNED NOT NULL,
    participant_role VARCHAR(30) NOT NULL,
    actual_qty DECIMAL(12,3) NOT NULL,
    notes TEXT,
    proof_url VARCHAR(2048),
    confirmed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (exchange_id, participant_role),
    CHECK (actual_qty >= 0),
    FOREIGN KEY (exchange_id) REFERENCES exchanges(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (confirmed_by_user_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_handover_user (confirmed_by_user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS listing_flags (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    reporter_id BIGINT UNSIGNED NOT NULL,
    reason VARCHAR(80) NOT NULL,
    details TEXT,
    status VARCHAR(30) DEFAULT 'open',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME,
    FOREIGN KEY (listing_id) REFERENCES material_listings(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (reporter_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_flags_listing (listing_id),
    INDEX idx_flags_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS moderation_actions (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    admin_id BIGINT UNSIGNED NOT NULL,
    flag_id BIGINT UNSIGNED,
    action_type VARCHAR(50) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (listing_id) REFERENCES material_listings(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (admin_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (flag_id) REFERENCES listing_flags(id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    INDEX idx_moderation_listing (listing_id),
    INDEX idx_moderation_admin (admin_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS dispute_resolutions (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    exchange_id BIGINT UNSIGNED NOT NULL,
    admin_id BIGINT UNSIGNED NOT NULL,
    resolution_type VARCHAR(50) NOT NULL,
    resolution_notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (exchange_id) REFERENCES exchanges(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (admin_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_disputes_exchange (exchange_id),
    INDEX idx_disputes_admin (admin_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    title VARCHAR(180) NOT NULL,
    message TEXT NOT NULL,
    event_type VARCHAR(80) NOT NULL,
    reference_id BIGINT UNSIGNED,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    INDEX idx_notifications_user_read (user_id, is_read),
    INDEX idx_notifications_event (event_type)
) ENGINE=InnoDB;

SHOW TABLES;