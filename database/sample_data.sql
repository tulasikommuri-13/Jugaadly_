
USE Jugaadly;

-- ==========================================
-- 1. USERS (4 suppliers, 2 buyers, 1 admin)
-- ==========================================

INSERT INTO users
(name, email, password_hash, phone, role, active)
VALUES
('Mohan Spintex', 'mohan@example.com', 'DEMO_HASH_1', '9876500001', 'user', TRUE),
('Radhe Krishna Plastics', 'radhe@example.com', 'DEMO_HASH_2', '9876500002', 'user', TRUE),
('Taj Scrap Dealers', 'taj@example.com', 'DEMO_HASH_3', '9876500003', 'user', TRUE),
('VVNR Waste Paper', 'vvnr@example.com', 'DEMO_HASH_4', '9876500004', 'user', TRUE),
('Green Craft Industries', 'green@example.com', 'DEMO_HASH_5', '9876500005', 'user', TRUE),
('Eco Reuse Solutions', 'eco@example.com', 'DEMO_HASH_6', '9876500006', 'user', TRUE),
('Jugaadly Admin', 'admin@example.com', 'DEMO_HASH_7', '9876500007', 'admin', TRUE);


-- ==========================================
-- 2. BUSINESS PROFILES
-- ==========================================

INSERT INTO business_profiles
(user_id, organization_name, business_type,
 verification_status, service_area, address)
VALUES
(1, 'Mohan Spintex India Ltd.', 'Textile Manufacturing',
 'verified', 'Vijayawada', 'Gunadala, Vijayawada, Andhra Pradesh'),
(2, 'Radhe Krishna Plastic Scrap', 'Plastic Recycling',
 'verified', 'Vijayawada', 'Auto Nagar, Vijayawada, Andhra Pradesh'),
(3, 'Taj Scrap Dealers', 'Metal Recycling',
 'verified', 'Vijayawada', 'Governor Peta, Vijayawada, Andhra Pradesh'),
(4, 'VVNR Waste Paper', 'Paper Recycling',
 'pending', 'Vijayawada', 'Bavajipet, Vijayawada, Andhra Pradesh'),
(5, 'Green Craft Industries', 'Craft Manufacturing',
 'verified', 'Vijayawada', 'Kanuru, Vijayawada, Andhra Pradesh'),
(6, 'Eco Reuse Solutions', 'Recycling',
 'pending', 'Vijayawada', 'Bhavanipuram, Vijayawada, Andhra Pradesh');


-- ==========================================
-- 3. CATEGORIES
-- ==========================================

INSERT INTO categories
(name, description, active, prohibited)
VALUES
('Textiles', 'Reusable fabrics and textile waste', TRUE, FALSE),
('Plastics', 'Reusable plastic materials', TRUE, FALSE),
('Metals', 'Metal scrap and reusable metals', TRUE, FALSE),
('Paper', 'Waste paper and cardboard', TRUE, FALSE),
('Wood', 'Reusable wood and plywood', TRUE, FALSE);


-- ==========================================
-- 4. SUBCATEGORIES
-- ==========================================

INSERT INTO subcategories
(category_id, name, description, active)
VALUES
(1, 'Cotton Fabric', 'Cotton fabric offcuts', TRUE),
(2, 'Plastic Scrap', 'Sorted reusable plastic', TRUE),
(3, 'Metal Scrap', 'Iron and mixed metal scrap', TRUE),
(4, 'Waste Paper', 'Recyclable paper bundles', TRUE),
(5, 'Plywood Sheets', 'Reusable plywood sheets', TRUE);


-- ==========================================
-- 5. MATERIAL LISTINGS
-- ==========================================

INSERT INTO material_listings
(supplier_id, subcategory_id, title, description,
 composition, dimensions, quantity_total, unit,
 condition_grade, location, latitude, longitude,
 available_from, available_until, pickup_details, status)
VALUES
(1, 1, 'Cotton Fabric Offcuts',
 'Reusable cotton fabric left over from manufacturing.',
 'Cotton', 'Mixed bundles', 100, 'kg',
 'Good', 'Gunadala, Vijayawada', 16.5062, 80.6480,
 '2026-12-17', '2027-01-31', 'Pickup by appointment', 'active'),

(2, 2, 'Sorted Plastic Scrap',
 'Clean reusable plastic scrap.',
 'Mixed plastic', 'Sorted bundles', 200, 'kg',
 'Good', 'Auto Nagar, Vijayawada', 16.4970, 80.6780,
 '2026-12-17', '2027-02-28', 'Pickup during working hours', 'active'),

(3, 3, 'Mixed Metal Scrap',
 'Reusable iron and metal leftovers.',
 'Iron and aluminium', 'Mixed sizes', 150, 'kg',
 'Fair', 'Governor Peta, Vijayawada', 16.5190, 80.6260,
 '2026-12-17', '2027-01-31', 'Contact supplier before pickup', 'active'),

(4, 4, 'Waste Paper Bundles',
 'Paper suitable for recycling.',
 'Mixed paper', 'Large bundles', 100, 'kg',
 'Good', 'Bavajipet, Vijayawada', 16.5180, 80.6350,
 '2026-12-17', '2027-01-31', 'Pickup by appointment', 'active'),

(1, 1, 'Premium Cotton Remnants',
 'Unused cotton fabric remnants.',
 'Cotton', 'Small bundles', 50, 'kg',
 'Excellent', 'Gunadala, Vijayawada', 16.5062, 80.6480,
 '2026-12-17', '2027-02-28', 'Pickup by appointment', 'active');


-- ==========================================
-- 6. LISTING IMAGES
-- ==========================================

INSERT INTO listing_images
(listing_id, file_url)
VALUES
(1, 'https://example.com/images/cotton.jpg'),
(1, 'https://example.com/images/fabric-bundles.jpg'),
(2, 'https://example.com/images/plastic.jpg'),
(3, 'https://example.com/images/metal.jpg'),
(4, 'https://example.com/images/paper.jpg'),
(5, 'https://example.com/images/cotton-remnants.jpg');


-- ==========================================
-- 7. EXCHANGE REQUESTS
-- ==========================================

INSERT INTO exchange_requests
(listing_id, buyer_id, requested_qty, status)
VALUES
(1, 5, 25, 'accepted'),
(2, 6, 40, 'pending'),
(3, 5, 30, 'pending'),
(4, 6, 20, 'pending');


-- ==========================================
-- 8. OFFER HISTORY
-- ==========================================

INSERT INTO offer_history
(request_id, offered_by_user_id, offered_qty,
 terms, response_status, offer_version)
VALUES
(1, 5, 30, 'Requesting 30 kg of cotton fabric', 'countered', 1),
(1, 1, 25, 'Supplier can provide 25 kg', 'accepted', 2),
(2, 6, 40, 'Requesting 40 kg of plastic scrap', 'pending', 1),
(3, 5, 30, 'Requesting 30 kg of metal scrap', 'pending', 1);


-- ==========================================
-- 9. EXCHANGES
-- ==========================================

INSERT INTO exchanges
(request_id, agreed_qty, pickup_slot,
 collection_location, status, completed_at)
VALUES
(1, 25, '2026-12-18 10:00:00',
 'Gunadala, Vijayawada', 'completed', '2026-12-18 12:00:00');


-- ==========================================
-- 10. INVENTORY MOVEMENTS
-- ==========================================

-- Request 1 reserves 25 kg.
-- The completed exchange converts the reserved quantity
-- into exchanged quantity.

INSERT INTO inventory_movements
(listing_id, exchange_id, movement_type, quantity)
VALUES
(1, 1, 'RESERVE', 25),
(1, 1, 'COMPLETE', 25);


-- ==========================================
-- 11. HANDOVER CONFIRMATIONS
-- ==========================================

INSERT INTO handover_confirmations
(exchange_id, confirmed_by_user_id, participant_role,
 actual_qty, notes, proof_url)
VALUES
(1, 1, 'supplier', 25,
 'Supplier confirmed delivery of 25 kg.',
 'https://example.com/proofs/supplier-1.jpg'),

(1, 5, 'buyer', 24,
 'Buyer reports receiving 24 kg.',
 'https://example.com/proofs/buyer-1.jpg');


-- ==========================================
-- 12. LISTING FLAGS
-- ==========================================

INSERT INTO listing_flags
(listing_id, reporter_id, reason, details, status, reviewed_at)
VALUES
(2, 5, 'Incorrect Information',
 'Please verify the material description and quality.',
 'reviewed', '2026-12-17 15:00:00');


-- ==========================================
-- 13. MODERATION ACTIONS
-- ==========================================

INSERT INTO moderation_actions
(listing_id, admin_id, flag_id, action_type, notes)
VALUES
(2, 7, 1, 'warning',
 'Listing description reviewed. Supplier asked to update details.');


-- ==========================================
-- 14. DISPUTE RESOLUTIONS
-- ==========================================

INSERT INTO dispute_resolutions
(exchange_id, admin_id, resolution_type, resolution_notes)
VALUES
(1, 7, 'quantity_adjustment',
 'Buyer reported 24 kg while supplier confirmed 25 kg. Admin recorded the discrepancy for follow-up.');


-- ==========================================
-- 15. NOTIFICATIONS
-- ==========================================

INSERT INTO notifications
(user_id, title, message, event_type, reference_id, is_read)
VALUES
(1, 'New Exchange Request',
 'A buyer requested 25 kg of your cotton fabric.',
 'exchange_request', 1, FALSE),

(5, 'Exchange Accepted',
 'Your request for cotton fabric has been accepted.',
 'exchange_accepted', 1, FALSE),

(1, 'Handover Confirmation',
 'The buyer has submitted their handover confirmation.',
 'handover_confirmation', 1, FALSE),

(5, 'Exchange Update',
 'Your quantity discrepancy has been recorded for review.',
 'dispute_update', 1, FALSE),

(6, 'Request Submitted',
 'Your plastic scrap request has been submitted.',
 'exchange_request', 2, TRUE);


-- ==========================================
-- VERIFY ALL INSERTED DATA
-- ==========================================

SHOW TABLES;

SELECT * FROM users;
SELECT * FROM business_profiles;
SELECT * FROM categories;
SELECT * FROM subcategories;
SELECT * FROM material_listings;
SELECT * FROM listing_images;
SELECT * FROM exchange_requests;
SELECT * FROM offer_history;
SELECT * FROM exchanges;
SELECT * FROM inventory_movements;
SELECT * FROM handover_confirmations;
SELECT * FROM listing_flags;
SELECT * FROM moderation_actions;
SELECT * FROM dispute_resolutions;
SELECT * FROM notifications;


-- ==========================================
-- CHECK CALCULATED INVENTORY
-- ==========================================



USE Jugaadly;

CREATE OR REPLACE VIEW listing_inventory AS
SELECT
    ml.id AS listing_id,
    ml.title,
    ml.quantity_total,

    ml.quantity_total
    - COALESCE(SUM(
        CASE
            WHEN im.movement_type = 'RESERVE'
            THEN im.quantity
            WHEN im.movement_type = 'RELEASE'
            THEN -im.quantity
            WHEN im.movement_type = 'COMPLETE'
            THEN -im.quantity
            ELSE 0
        END
    ), 0) AS quantity_available,

    COALESCE(SUM(
        CASE
            WHEN im.movement_type = 'RESERVE'
            THEN im.quantity
            WHEN im.movement_type = 'RELEASE'
            THEN -im.quantity
            WHEN im.movement_type = 'COMPLETE'
            THEN -im.quantity
            ELSE 0
        END
    ), 0) AS quantity_reserved,

    COALESCE(SUM(
        CASE
            WHEN im.movement_type = 'COMPLETE'
            THEN im.quantity
            ELSE 0
        END
    ), 0) AS quantity_exchanged,

    ml.unit

FROM material_listings ml
LEFT JOIN inventory_movements im
    ON ml.id = im.listing_id
GROUP BY
    ml.id,
    ml.title,
    ml.quantity_total,
    ml.unit;


SELECT * FROM listing_inventory;
