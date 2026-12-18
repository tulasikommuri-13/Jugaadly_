-- Keep existing review rows while aligning the physical type with Java Integer.
ALTER TABLE reviews
    MODIFY COLUMN rating INT NOT NULL;

-- MySQL commonly uses case-insensitive collations. Binary comparisons ensure
-- that legacy lowercase EnumType.STRING values are actually rewritten.
UPDATE users
SET role = CASE
    WHEN UPPER(role) IN ('BUYER', 'SUPPLIER') THEN 'USER'
    ELSE UPPER(role)
END
WHERE BINARY role <> BINARY UPPER(role)
   OR UPPER(role) IN ('BUYER', 'SUPPLIER');

UPDATE business_profiles
SET verification_status = UPPER(verification_status)
WHERE BINARY verification_status <> BINARY UPPER(verification_status);

UPDATE material_listings
SET unit = UPPER(unit),
    condition_grade = CASE
        WHEN condition_grade IS NULL THEN NULL
        ELSE UPPER(condition_grade)
    END,
    status = UPPER(status)
WHERE BINARY unit <> BINARY UPPER(unit)
   OR (condition_grade IS NOT NULL
       AND BINARY condition_grade <> BINARY UPPER(condition_grade))
   OR BINARY status <> BINARY UPPER(status);

UPDATE inventory_movements
SET movement_type = UPPER(movement_type)
WHERE BINARY movement_type <> BINARY UPPER(movement_type);

UPDATE exchange_requests
SET status = UPPER(status)
WHERE BINARY status <> BINARY UPPER(status);

UPDATE offer_history
SET response_status = CASE
    WHEN LOWER(response_status) = 'countered' THEN 'SUPERSEDED'
    ELSE UPPER(response_status)
END
WHERE BINARY response_status <> BINARY UPPER(response_status);

UPDATE exchanges
SET status = CASE
    WHEN LOWER(status) = 'confirmed' THEN 'SCHEDULE_PENDING'
    ELSE UPPER(status)
END
WHERE BINARY status <> BINARY UPPER(status);

UPDATE handover_confirmations
SET participant_role = UPPER(participant_role)
WHERE BINARY participant_role <> BINARY UPPER(participant_role);
