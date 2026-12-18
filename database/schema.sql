
CREATE DATABASE IF NOT EXISTS Jugaadly;
USE Jugaadly;

-- 1. USERS
CREATE TABLE users (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    google_id VARCHAR(255) NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(25),
    role VARCHAR(30) NOT NULL DEFAULT 'USER',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. BUSINESS PROFILES
CREATE TABLE business_profiles (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL UNIQUE,
    organization_name VARCHAR(180) NOT NULL,
    business_type VARCHAR(100),
    verification_status VARCHAR(30) DEFAULT 'PENDING',
    service_area VARCHAR(255),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE business_documents (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    business_profile_id BIGINT UNSIGNED NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    public_id VARCHAR(512) NOT NULL,
    resource_type VARCHAR(20) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_business_document_profile
        FOREIGN KEY (business_profile_id) REFERENCES business_profiles(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_business_document_profile (business_profile_id)
) ENGINE=InnoDB;

-- 3. CATEGORIES
CREATE TABLE categories (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    prohibited BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 4. SUBCATEGORIES
CREATE TABLE subcategories (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT UNSIGNED NOT NULL,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    UNIQUE (category_id, name),
    UNIQUE (id, category_id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 5. MATERIAL LISTINGS
-- Category is derived through subcategory_id.
-- Inventory quantities are tracked in inventory_movements.
CREATE TABLE material_listings (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    supplier_id BIGINT UNSIGNED NOT NULL,
    subcategory_id BIGINT UNSIGNED NOT NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    composition VARCHAR(255),
    dimensions VARCHAR(255),
    quantity_total DECIMAL(12,3) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    condition_grade VARCHAR(30),
    location VARCHAR(255),
    latitude DECIMAL(10,7),
    longitude DECIMAL(10,7),
    available_from DATE,
    available_until DATE,
    pickup_details TEXT,
    status VARCHAR(30) DEFAULT 'DRAFT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    CHECK (quantity_total > 0),
    FOREIGN KEY (supplier_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (subcategory_id) REFERENCES subcategories(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_listings_supplier (supplier_id),
    INDEX idx_listings_subcategory (subcategory_id),
    INDEX idx_listings_status (status),
    INDEX idx_listings_location (location)
) ENGINE=InnoDB;

-- 6. LISTING IMAGES
CREATE TABLE listing_images (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    file_url VARCHAR(2048) NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (listing_id) REFERENCES material_listings(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    INDEX idx_listing_images_listing (listing_id)
) ENGINE=InnoDB;

-- 7. INVENTORY MOVEMENTS
-- RESERVE: quantity becomes reserved.
-- RELEASE: reserved quantity becomes available again.
-- COMPLETE: reserved quantity becomes exchanged.
CREATE TABLE inventory_movements (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    exchange_id BIGINT UNSIGNED NULL,
    movement_type VARCHAR(20) NOT NULL,
    quantity DECIMAL(12,3) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (quantity > 0),
    CHECK (movement_type IN ('RESERVE', 'RELEASE', 'COMPLETE')),
    FOREIGN KEY (listing_id) REFERENCES material_listings(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_inventory_listing (listing_id),
    INDEX idx_inventory_exchange (exchange_id)
) ENGINE=InnoDB;

-- 8. EXCHANGE REQUESTS
-- Unit comes from the associated material listing.
-- Negotiation terms are stored in offer_history.
CREATE TABLE exchange_requests (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    buyer_id BIGINT UNSIGNED NOT NULL,
    requested_qty DECIMAL(12,3) NOT NULL,
    status VARCHAR(30) DEFAULT 'PENDING',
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

CREATE TABLE chat_messages (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT UNSIGNED NOT NULL,
    sender_id BIGINT UNSIGNED NOT NULL,
    client_message_id CHAR(36) NOT NULL,
    message_text TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at DATETIME NULL,
    UNIQUE (request_id, sender_id, client_message_id),
    FOREIGN KEY (request_id) REFERENCES exchange_requests(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_chat_request_id (request_id, id),
    INDEX idx_chat_sender_created (sender_id, created_at)
) ENGINE=InnoDB;

-- 9. OFFER HISTORY
-- All offers use the unit of the original listing.
CREATE TABLE offer_history (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT UNSIGNED NOT NULL,
    offered_by_user_id BIGINT UNSIGNED NOT NULL,
    offered_qty DECIMAL(12,3) NOT NULL,
    terms TEXT,
    response_status VARCHAR(30) DEFAULT 'PENDING',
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

-- 10. EXCHANGES
-- Supplier and buyer are derived through request and listing.
-- Unit is derived from material_listings.
CREATE TABLE exchanges (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT UNSIGNED NOT NULL UNIQUE,
    agreed_qty DECIMAL(12,3) NOT NULL,
    pickup_slot DATETIME,
    collection_location VARCHAR(255),
    status VARCHAR(30) DEFAULT 'SCHEDULE_PENDING',
    completed_at DATETIME,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    CHECK (agreed_qty > 0),
    FOREIGN KEY (request_id) REFERENCES exchange_requests(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_exchanges_status (status)
) ENGINE=InnoDB;

-- 11. HANDOVER CONFIRMATIONS
CREATE TABLE handover_confirmations (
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

-- 12. LISTING FLAGS
CREATE TABLE listing_flags (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    reporter_id BIGINT UNSIGNED NOT NULL,
    reason VARCHAR(80) NOT NULL,
    details TEXT,
    status VARCHAR(30) DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME,
    FOREIGN KEY (listing_id) REFERENCES material_listings(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (reporter_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_flags_listing (listing_id),
    INDEX idx_flags_status (status)
) ENGINE=InnoDB;

-- 13. MODERATION ACTIONS
CREATE TABLE moderation_actions (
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

-- 14. DISPUTE RESOLUTIONS
CREATE TABLE dispute_resolutions (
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

-- 15. NOTIFICATIONS
CREATE TABLE notifications (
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

ALTER TABLE inventory_movements
ADD CONSTRAINT fk_inventory_exchange
FOREIGN KEY (exchange_id)
REFERENCES exchanges(id)
ON UPDATE CASCADE
ON DELETE RESTRICT;

select * from inventory_movements;


CREATE OR REPLACE VIEW listing_inventory AS
SELECT
    ml.id AS listing_id,
    ml.title,
    ml.quantity_total,

    ml.quantity_total - COALESCE(SUM(
        CASE
            WHEN im.movement_type = 'RESERVE' THEN im.quantity
            WHEN im.movement_type = 'RELEASE' THEN -im.quantity
            ELSE 0
        END
    ), 0) AS quantity_available,

    COALESCE(SUM(
        CASE
            WHEN im.movement_type = 'RESERVE' THEN im.quantity
            WHEN im.movement_type = 'RELEASE' THEN -im.quantity
            WHEN im.movement_type = 'COMPLETE' THEN -im.quantity
            ELSE 0
        END
    ), 0) AS quantity_reserved,

    COALESCE(SUM(
        CASE
            WHEN im.movement_type = 'COMPLETE' THEN im.quantity
            ELSE 0
        END
    ), 0) AS quantity_exchanged,

    ml.unit
FROM material_listings ml
LEFT JOIN inventory_movements im
    ON ml.id = im.listing_id
GROUP BY
    ml.id, ml.title, ml.quantity_total, ml.unit;
