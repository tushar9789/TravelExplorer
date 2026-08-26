-- =======================================================
-- TravelExplorer — Database Setup & Schema Script
-- Supports MySQL 5.7+, MySQL 8.x, MariaDB, Railway, Render, Clever Cloud
-- =======================================================

-- Create database if creating locally (uncomment if needed)
-- CREATE DATABASE IF NOT EXISTS tour_db;
-- USE tour_db;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    password VARCHAR(255) NOT NULL,
    is_admin BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Packages Table
CREATE TABLE IF NOT EXISTS packages (
    package_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    short_desc VARCHAR(255),
    price DECIMAL(10, 2) NOT NULL,
    image VARCHAR(255) DEFAULT 'goa.jpg',
    duration VARCHAR(50) DEFAULT 'N/A',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Bookings Table
CREATE TABLE IF NOT EXISTS bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    package_id INT NOT NULL,
    travelers INT NOT NULL DEFAULT 1,
    booking_date DATE NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(30) DEFAULT 'confirmed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX (user_id),
    INDEX (package_id),
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_bookings_package FOREIGN KEY (package_id) REFERENCES packages(package_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Reviews Table
CREATE TABLE IF NOT EXISTS reviews (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    package_id INT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_package (user_id, package_id),
    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_package FOREIGN KEY (package_id) REFERENCES packages(package_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Contacts Table
CREATE TABLE IF NOT EXISTS contacts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    subject VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =======================================================
-- Initial Seed Data
-- =======================================================

-- Admin Account: admin@travelexplorer.com / admin123 (SHA-256 hash)
INSERT INTO users (name, email, phone, password, is_admin)
VALUES ('Admin User', 'admin@travelexplorer.com', '+91 98765 43210', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', TRUE)
ON DUPLICATE KEY UPDATE name=VALUES(name), is_admin=TRUE;

-- Sample User: user@example.com / user123 (SHA-256 hash)
INSERT INTO users (name, email, phone, password, is_admin)
VALUES ('John Doe', 'user@example.com', '+91 98765 12345', '96cae35ce8a9b0244178bf28e4966c2ce1b8385723a96a6b838858cdd6ca0a1e', FALSE)
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- Default Packages (If none exist)
INSERT INTO packages (package_id, title, description, short_desc, price, image, duration)
SELECT 1, 'Goa Beach Vacation', 'Experience the sunny beaches, vibrant nightlife, historic Portuguese architecture, and delicious coastal seafood of Goa. Includes water sports, beach resort stay, and sunset cruise.', 'Beaches, fun and relaxation await you in India''s party capital.', 8999.00, 'goa.jpg', '4 Days, 3 Nights'
WHERE NOT EXISTS (SELECT 1 FROM packages WHERE package_id = 1);

INSERT INTO packages (package_id, title, description, short_desc, price, image, duration)
SELECT 2, 'Romantic Paris Getaway', 'Discover the magic of Paris with iconic landmarks like the Eiffel Tower, Louvre Museum, Notre-Dame Cathedral, and romantic Seine river cruises with gourmet dining.', 'Experience the city of love and lights with unforgettable moments.', 49999.00, 'paris.jpg', '6 Days, 5 Nights'
WHERE NOT EXISTS (SELECT 1 FROM packages WHERE package_id = 2);

INSERT INTO packages (package_id, title, description, short_desc, price, image, duration)
SELECT 3, 'Swiss Alps Explorer', 'Marvel at snow-capped peaks, scenic train rides through the Alps, pristine mountain lakes, and charming Swiss alpine villages like Interlaken and Zermatt.', 'Enjoy scenic beauty and alpine adventures in the heart of Europe.', 79999.00, 'swiss.jpg', '7 Days, 6 Nights'
WHERE NOT EXISTS (SELECT 1 FROM packages WHERE package_id = 3);

INSERT INTO packages (package_id, title, description, short_desc, price, image, duration)
SELECT 4, 'Manali Mountain Escape', 'Breathtaking Himalayan valleys, snow adventures at Solang Valley, Rohtang Pass, apple orchards, river rafting, and serene temples in Himachal Pradesh.', 'Escape to the majestic Himalayas with snow, adventure and pine valleys.', 12499.00, 'manali.jpg', '5 Days, 4 Nights'
WHERE NOT EXISTS (SELECT 1 FROM packages WHERE package_id = 4);

INSERT INTO packages (package_id, title, description, short_desc, price, image, duration)
SELECT 5, 'Kerala Backwaters & Serenity', 'Unwind in traditional houseboats on Alleppey backwaters, lush green tea gardens of Munnar, wildlife at Periyar, and authentic Ayurvedic wellness.', 'Lush greenery, peaceful houseboats and misty hill stations in God''s Own Country.', 15999.00, 'Kerela.jpg', '5 Days, 4 Nights'
WHERE NOT EXISTS (SELECT 1 FROM packages WHERE package_id = 5);
