-- Backward-compatible marketplace pricing and purchase-request fields.
-- Existing records are preserved; legacy prices remain NULL because no
-- trustworthy price is available for those records.
ALTER TABLE material_listings
    ADD COLUMN price_per_unit DECIMAL(12,2) NULL AFTER quantity_total;

ALTER TABLE exchange_requests
    ADD COLUMN quoted_unit_price DECIMAL(12,2) NULL AFTER requested_qty,
    ADD COLUMN total_amount DECIMAL(22,2) NULL AFTER quoted_unit_price,
    ADD COLUMN preferred_pickup_slot DATETIME NULL AFTER total_amount,
    ADD COLUMN buyer_message TEXT NULL AFTER preferred_pickup_slot;

ALTER TABLE offer_history
    ADD COLUMN offered_unit_price DECIMAL(12,2) NULL AFTER offered_qty;

ALTER TABLE exchanges
    ADD COLUMN agreed_unit_price DECIMAL(12,2) NULL AFTER agreed_qty,
    ADD COLUMN total_amount DECIMAL(22,2) NULL AFTER agreed_unit_price;

CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    exchange_id BIGINT UNSIGNED NOT NULL,
    reviewer_id BIGINT UNSIGNED NOT NULL,
    reviewee_id BIGINT UNSIGNED NOT NULL,
    rating TINYINT NOT NULL,
    feedback TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_review_exchange FOREIGN KEY (exchange_id) REFERENCES exchanges(id),
    CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES users(id),
    CONSTRAINT fk_review_reviewee FOREIGN KEY (reviewee_id) REFERENCES users(id),
    CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT uq_exchange_reviewer UNIQUE (exchange_id, reviewer_id)
) ENGINE=InnoDB;

-- Derive pricing only where a real listing price was recorded. Legacy prices
-- remain NULL rather than being invented.
UPDATE exchange_requests r
JOIN material_listings l ON l.id = r.listing_id
SET r.quoted_unit_price = l.price_per_unit,
    r.total_amount = ROUND(r.requested_qty * l.price_per_unit, 2)
WHERE r.quoted_unit_price IS NULL AND l.price_per_unit IS NOT NULL;

UPDATE offer_history o
JOIN exchange_requests r ON r.id = o.request_id
SET o.offered_unit_price = r.quoted_unit_price
WHERE o.offered_unit_price IS NULL AND r.quoted_unit_price IS NOT NULL;

UPDATE exchanges e
JOIN offer_history o ON o.request_id = e.request_id
    AND o.response_status IN ('ACCEPTED', 'accepted')
SET e.agreed_unit_price = o.offered_unit_price,
    e.total_amount = ROUND(e.agreed_qty * o.offered_unit_price, 2)
WHERE e.agreed_unit_price IS NULL AND o.offered_unit_price IS NOT NULL;

UPDATE exchange_requests r
JOIN exchanges e ON e.request_id = r.id
SET r.preferred_pickup_slot = e.pickup_slot
WHERE r.preferred_pickup_slot IS NULL AND e.pickup_slot IS NOT NULL;

-- Java persists EnumType.STRING values, so stored enum constants are uppercase.
UPDATE users SET role = UPPER(role) WHERE role <> UPPER(role);
UPDATE business_profiles SET verification_status = UPPER(verification_status)
WHERE verification_status <> UPPER(verification_status);
UPDATE material_listings SET unit = UPPER(unit),
    condition_grade = UPPER(condition_grade), status = UPPER(status)
WHERE unit <> UPPER(unit)
   OR (condition_grade IS NOT NULL AND condition_grade <> UPPER(condition_grade))
   OR status <> UPPER(status);
UPDATE exchange_requests SET status = UPPER(status)
WHERE status <> UPPER(status);
UPDATE offer_history SET response_status = CASE
    WHEN LOWER(response_status) = 'countered' THEN 'SUPERSEDED'
    ELSE UPPER(response_status) END
WHERE response_status <> UPPER(response_status);
UPDATE exchanges SET status = CASE
    WHEN LOWER(status) = 'confirmed' THEN 'SCHEDULE_PENDING'
    ELSE UPPER(status) END
WHERE status <> UPPER(status);
UPDATE handover_confirmations SET participant_role = UPPER(participant_role)
WHERE participant_role <> UPPER(participant_role);
UPDATE listing_flags SET status = UPPER(status)
WHERE status <> UPPER(status);
