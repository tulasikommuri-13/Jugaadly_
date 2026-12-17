
USE Jugaadly;

INSERT INTO users
(name, email, password_hash, phone, role, active)
VALUES
('Mohan Spintex India Ltd.', 'mohan.spintex@jugaadly.example', 'DEMO_ONLY_NOT_A_REAL_HASH', NULL, 'user', TRUE),
('Radhe Krishna Plastic Scrap', 'radhe.plastics@jugaadly.example', 'DEMO_ONLY_NOT_A_REAL_HASH', NULL, 'user', TRUE),
('Taj Scrap Dealers', 'taj.scrap@jugaadly.example', 'DEMO_ONLY_NOT_A_REAL_HASH', NULL, 'user', TRUE),
('VVNR Waste Paper', 'vvnr.paper@jugaadly.example', 'DEMO_ONLY_NOT_A_REAL_HASH', NULL, 'user', TRUE),
('OM Mahendra Plywood', 'om.mahendra@jugaadly.example', 'DEMO_ONLY_NOT_A_REAL_HASH', NULL, 'user', TRUE),
('Shree Shyam Plastics', 'shree.shyam@jugaadly.example', 'DEMO_ONLY_NOT_A_REAL_HASH', NULL, 'user', TRUE),
('Metonus Metals', 'metonus.metals@jugaadly.example', 'DEMO_ONLY_NOT_A_REAL_HASH', NULL, 'user', TRUE);

INSERT INTO business_profiles
(user_id, organization_name, business_type, verification_status, service_area, address)
VALUES
(1, 'Mohan Spintex India Ltd.', 'Textile Manufacturing', 'pending', 'Vijayawada', 'Near ESI Bus Stop, Gunadala, Vijayawada, Andhra Pradesh 520004'),
(2, 'Radhe Krishna Plastic Scrap', 'Plastic Scrap Trading', 'pending', 'Vijayawada', 'J R D Tata Industrial Estate, Auto Nagar, Vijayawada, Andhra Pradesh 520007'),
(3, 'Taj Scrap Dealers', 'Scrap and Recycling', 'pending', 'Vijayawada', 'Sivalayam Street, Governor Peta, Vijayawada, Andhra Pradesh 520002'),
(4, 'VVNR Waste Paper', 'Waste Paper Trading', 'pending', 'Vijayawada', 'Bavajipet, Vijayawada, Andhra Pradesh 520003'),
(5, 'OM Mahendra Plywood', 'Plywood and Wood Products', 'pending', 'Vijayawada', 'Gopala Reddy Road, Governor Peta, Vijayawada, Andhra Pradesh 520002'),
(6, 'Shree Shyam Plastics', 'Plastic Scrap and Recycling', 'pending', 'Vijayawada', 'J R D Tata Industrial Estate, Kanuru, Vijayawada, Andhra Pradesh 520007'),
(7, 'Metonus Metals', 'Metal Trading', 'pending', 'Vijayawada', 'Bhavanipuram, Vijayawada, Andhra Pradesh 520012');

INSERT INTO categories
(name, description, active, prohibited)
VALUES
('Textiles', 'Textile fabrics, yarn and manufacturing offcuts', TRUE, FALSE),
('Plastics', 'Reusable plastic materials and plastic scrap', TRUE, FALSE),
('Metals', 'Iron, aluminium, copper and other metal scrap', TRUE, FALSE),
('Paper', 'Waste paper, cardboard and packaging materials', TRUE, FALSE),
('Wood', 'Reusable wood, plywood and wooden materials', TRUE, FALSE),
('Rubber', 'Reusable industrial rubber materials', TRUE, FALSE),
('Glass', 'Reusable glass sheets and glass scrap', TRUE, FALSE);

INSERT INTO subcategories
(category_id, name, description, active)
VALUES
(1, 'Cotton Fabric', 'Cotton fabric and textile offcuts', TRUE),
(2, 'Plastic Scrap', 'Sorted reusable plastic scrap', TRUE),
(3, 'Metal Scrap', 'Iron and mixed metal scrap', TRUE),
(4, 'Waste Paper', 'Recyclable waste paper', TRUE),
(5, 'Plywood Sheets', 'Reusable plywood and wood sheets', TRUE),
(6, 'Industrial Rubber', 'Reusable rubber materials', TRUE),
(7, 'Glass Sheets', 'Reusable glass sheets', TRUE);

INSERT INTO material_listings
(supplier_id, category_id, subcategory_id, title, description,
 composition, dimensions, quantity_total, quantity_available,
 quantity_reserved, quantity_exchanged, unit, condition_grade,
 location, pickup_details, status)
VALUES
(1, 1, 1, 'Textile Fabric Offcuts - Demo Listing',
 'Demonstration listing representing textile manufacturing material.',
 'Cotton and textile fabric', 'Mixed fabric bundles',
 100, 100, 0, 0, 'kg', 'Good',
 'Gunadala, Vijayawada', 'Pickup details to be confirmed', 'draft'),

(2, 2, 2, 'Sorted Plastic Scrap - Demo Listing',
 'Demonstration listing representing reusable plastic scrap.',
 'Mixed plastic', 'Sorted scrap bundles',
 200, 200, 0, 0, 'kg', 'Good',
 'Auto Nagar, Vijayawada', 'Pickup details to be confirmed', 'draft'),

(3, 3, 3, 'Mixed Metal Scrap - Demo Listing',
 'Demonstration listing representing recyclable metal scrap.',
 'Iron and mixed metals', 'Mixed sizes',
 150, 150, 0, 0, 'kg', 'Fair',
 'Governor Peta, Vijayawada', 'Pickup details to be confirmed', 'draft'),

(4, 4, 4, 'Waste Paper - Demo Listing',
 'Demonstration listing representing recyclable waste paper.',
 'Mixed paper', 'Paper bundles',
 100, 100, 0, 0, 'kg', 'Good',
 'Bavajipet, Vijayawada', 'Pickup details to be confirmed', 'draft'),

(5, 5, 5, 'Reusable Plywood Sheets - Demo Listing',
 'Demonstration listing representing reusable plywood materials.',
 'Plywood', 'Standard sheets',
 40, 40, 0, 0, 'pieces', 'Good',
 'Governor Peta, Vijayawada', 'Pickup details to be confirmed', 'draft'),

(6, 2, 2, 'Industrial Plastic Scrap - Demo Listing',
 'Demonstration listing representing industrial plastic scrap.',
 'Mixed plastic polymers', 'Sorted material',
 180, 180, 0, 0, 'kg', 'Good',
 'Kanuru, Vijayawada', 'Pickup details to be confirmed', 'draft'),

(7, 3, 3, 'Metal Materials - Demo Listing',
 'Demonstration listing representing reusable metal materials.',
 'Mixed metals', 'Industrial scrap bundles',
 250, 250, 0, 0, 'kg', 'Good',
 'Bhavanipuram, Vijayawada', 'Pickup details to be confirmed', 'draft');

SELECT * FROM users;
SELECT * FROM business_profiles;
SELECT * FROM categories;
SELECT * FROM subcategories;
SELECT * FROM material_listings;
