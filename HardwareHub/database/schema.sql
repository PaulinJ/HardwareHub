-- HardwareHub database, for MySQL 8 / MariaDB (XAMPP)
-- Import in phpMyAdmin or run: mysql -u root < database/schema.sql

CREATE DATABASE IF NOT EXISTS hardwarehub_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hardwarehub_db;

DROP TABLE IF EXISTS cart;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    user_id  INT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    username VARCHAR(50)  NOT NULL UNIQUE,
    -- BCrypt hashes are 60 characters long
    password CHAR(60)     NOT NULL,
    role     ENUM('customer', 'admin') NOT NULL DEFAULT 'customer'
) ENGINE=InnoDB;

CREATE TABLE items (
    item_id     INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    color       VARCHAR(50)   NOT NULL DEFAULT '',
    description VARCHAR(255)  NOT NULL DEFAULT '',
    price       DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    available   BOOLEAN       NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE cart (
    cart_id  INT AUTO_INCREMENT PRIMARY KEY,
    user_id  INT NOT NULL,
    item_id  INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity > 0),
    -- one row per user and item; quantity goes up instead
    UNIQUE KEY uq_cart_user_item (user_id, item_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_item FOREIGN KEY (item_id) REFERENCES items (item_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- demo accounts (passwords are in the README)
INSERT INTO users (name, username, password, role) VALUES
('Store Admin',   'admin',    '$2a$12$4I.VSjeT0FRWAKzQbdmqquqrWi/JoXlvszVTuB6GgV7HfVOYPZDuW', 'admin'),
('Demo Customer', 'customer', '$2a$12$nvbMWkSaQSyXETNW3Jf5uex0UlAm5iENgBm6aMiTV3l/5aedSaYKe', 'customer');

INSERT INTO items (name, color, description, price, available) VALUES
('Claw hammer',        'Black',  '450 g steel head with rubber grip',      189.99, TRUE),
('Cordless drill',     'Yellow', '18 V with two batteries and charger',   1499.00, TRUE),
('Screwdriver set',    'Red',    '12 pieces, flat and Phillips',           249.50, TRUE),
('Measuring tape',     'Silver', '8 m, metric and imperial',                99.90, TRUE),
('PVC pipe 20 mm',     'White',  '3 m length',                               54.00, TRUE),
('Wood glue',          'White',  '500 ml, water based',                      79.00, FALSE),
('Safety goggles',     'Clear',  'Anti-fog, fits over glasses',             119.00, TRUE),
('Paint roller kit',   'Blue',   '230 mm roller with tray',                 159.00, TRUE);
