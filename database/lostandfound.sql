-- =====================================================================
--  Lost and Found Box - MySQL database script
--  Author: Osayuki
--
--  Creates the three tables used by the Java application and fills
--  them with sample data.
--
--  How to run it:
--    phpMyAdmin : select your database, open the "Import" (or "SQL") tab,
--                 choose this file and press Go.
--    Command line: mysql -h mi-linux.wlv.ac.uk -u <user> -p <database> < lostandfound.sql
--
--  WARNING: running it again DROPS the three tables first, so any data
--  added through the app since will be replaced by the sample data.
-- =====================================================================

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS claims;
DROP TABLE IF EXISTS persons;
DROP TABLE IF EXISTS items;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- items: every found item. One table for all item types
-- (single-table inheritance). "category" says which Java subclass the
-- row is; type-specific columns are NULL when they do not apply.
-- ---------------------------------------------------------------------
CREATE TABLE items (
    id                   INT          NOT NULL,
    category             VARCHAR(20)  NOT NULL,              -- Electronics, Jewellery, Keys, Document, Clothing, Bag, Accessory, Other
    name                 VARCHAR(100) NOT NULL,
    description          VARCHAR(255) DEFAULT NULL,
    found_by             VARCHAR(100) DEFAULT NULL,
    date_found           DATE         NOT NULL,
    claimed              TINYINT(1)   NOT NULL DEFAULT 0,
    building             VARCHAR(100) DEFAULT NULL,           -- Location (composition)
    room                 VARCHAR(100) DEFAULT NULL,
    brand                VARCHAR(100) DEFAULT NULL,           -- Electronics, Bag
    serial_number        VARCHAR(100) DEFAULT NULL,           -- Electronics
    size                 VARCHAR(30)  DEFAULT NULL,           -- Clothing
    colour               VARCHAR(30)  DEFAULT NULL,           -- Clothing, Bag, Accessory
    document_type        VARCHAR(50)  DEFAULT NULL,           -- Document
    owner_name           VARCHAR(100) DEFAULT NULL,           -- Document
    material             VARCHAR(50)  DEFAULT NULL,           -- Jewellery
    estimated_value      INT          DEFAULT NULL,           -- Jewellery
    number_of_keys       INT          DEFAULT NULL,           -- Keys
    has_keyring          TINYINT(1)   DEFAULT NULL,           -- Keys
    contents_description VARCHAR(255) DEFAULT NULL,           -- Bag
    accessory_type       VARCHAR(50)  DEFAULT NULL,           -- Accessory
    other_type           VARCHAR(50)  DEFAULT NULL,           -- Other
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- persons: people who claim items. Each email can only be used once.
-- ---------------------------------------------------------------------
CREATE TABLE persons (
    id    INT          NOT NULL,
    name  VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(30)  DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY email (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- claims: links an item to the person who collected it.
--   items 1 ---- 0..* claims      persons 1 ---- 0..* claims
-- ---------------------------------------------------------------------
CREATE TABLE claims (
    claim_id   INT  NOT NULL AUTO_INCREMENT,
    item_id    INT  NOT NULL,
    person_id  INT  NOT NULL,
    claim_date DATE NOT NULL,
    PRIMARY KEY (claim_id),
    KEY item_id (item_id),
    KEY person_id (person_id),
    CONSTRAINT claims_ibfk_1 FOREIGN KEY (item_id)   REFERENCES items (id) ON DELETE CASCADE,
    CONSTRAINT claims_ibfk_2 FOREIGN KEY (person_id) REFERENCES persons (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- Sample data
-- ---------------------------------------------------------------------
INSERT INTO items (id, category, name, description, found_by, date_found, claimed, building, room,
                   brand, serial_number, size, colour, document_type, owner_name, material, estimated_value,
                   number_of_keys, has_keyring, contents_description, accessory_type, other_type)
VALUES
    (1, 'Electronics', 'Phone',        'Blue case, cracked screen', 'Amara', '2026-10-24', 0, 'Library',     '2nd floor',
        'Samsung', 'SN-48213', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    (2, 'Jewellery',   'Ring',         'Small stone',               'Lee',   '2026-07-01', 0, 'Sports Hall', 'Changing room',
        NULL, NULL, NULL, NULL, NULL, NULL, 'Silver', 120, NULL, NULL, NULL, NULL, NULL),
    (3, 'Jewellery',   'Necklace',     'Gold chain',                'Tom',   '2026-10-10', 0, NULL, NULL,
        NULL, NULL, NULL, NULL, NULL, NULL, 'Gold', 300, NULL, NULL, NULL, NULL, NULL),
    (4, 'Clothing',    'Scarf',        'Wool, striped',             'Tom',   '2026-09-01', 0, NULL, NULL,
        NULL, NULL, 'One size', 'Red', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    (5, 'Keys',        'House keys',   'Blue tag',                  'Amara', '2026-10-25', 0, NULL, NULL,
        NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, 1, NULL, NULL, NULL),
    (6, 'Document',    'Student card', 'Photo ID',                  'Lee',   '2026-10-20', 1, NULL, NULL,
        NULL, NULL, NULL, NULL, 'Student ID', 'Sam Patel', NULL, NULL, NULL, NULL, NULL, NULL, NULL);

INSERT INTO persons (id, name, email, phone) VALUES
    (1, 'Amara', 'amara@wlv.ac.uk', '07700 900001'),
    (2, 'Lee',   'lee@wlv.ac.uk',   '07700 900002'),
    (3, 'Tom',   'tom@wlv.ac.uk',   '07700 900003');

INSERT INTO claims (claim_id, item_id, person_id, claim_date) VALUES
    (1, 6, 3, '2026-10-22');

-- ---------------------------------------------------------------------
-- Example CRUD queries (the same SQL the Java app runs with
-- PreparedStatement; "?" values are filled in safely by JDBC).
-- Left commented out so the script only creates and fills the tables.
-- ---------------------------------------------------------------------
-- CREATE : INSERT INTO items (id, category, name, description, found_by, date_found, claimed)
--          VALUES (7, 'Other', 'Umbrella', 'Black, folding', 'Lee', '2026-11-01', 0);
-- READ   : SELECT * FROM items WHERE id = 7;
--          SELECT claims.claim_id, claims.item_id, claims.claim_date, persons.name, persons.email
--          FROM claims JOIN persons ON claims.person_id = persons.id ORDER BY claims.claim_id;
-- UPDATE : UPDATE items SET description = 'Black, broken handle', claimed = 0 WHERE id = 7;
-- DELETE : DELETE FROM items WHERE id = 7;
