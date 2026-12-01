-- ============================================
-- Online Milk Collection Dairy Manager
-- Database Schema for MySQL
-- ============================================

-- NOTE: If you already ran this script before and have an existing database,
-- you can migrate your existing tables to support secure hashed passwords
-- and optional SNF by running these ALTER commands:
--
--   ALTER TABLE admin MODIFY password VARCHAR(255) NOT NULL;
--   ALTER TABLE farmer MODIFY password VARCHAR(255) NOT NULL;
--   ALTER TABLE buyer MODIFY password VARCHAR(255) NOT NULL;
--   ALTER TABLE milk_collection MODIFY snf DECIMAL(4,1) NULL;

CREATE DATABASE IF NOT EXISTS dairy_db;
USE dairy_db;

-- ---------- Admin ----------
CREATE TABLE IF NOT EXISTS admin (
	id INT PRIMARY KEY AUTO_INCREMENT,
	username VARCHAR(50) UNIQUE NOT NULL,
	password VARCHAR(255) NOT NULL
);

-- Default admin credential: username 'admin', password 'admin123'
-- Automatically upgraded to salted hash on first login
INSERT INTO admin (username, password)
SELECT 'admin', 'admin123'
WHERE NOT EXISTS (SELECT 1 FROM admin WHERE username = 'admin');

-- ---------- Farmer (Milk Seller) ----------
CREATE TABLE IF NOT EXISTS farmer (
	farmer_id VARCHAR(10) PRIMARY KEY,
	name VARCHAR(100) NOT NULL,
	contact VARCHAR(20),
	address VARCHAR(200),
	username VARCHAR(50) UNIQUE NOT NULL,
	password VARCHAR(255) NOT NULL
);

-- ---------- Buyer (Milk Customer) ----------
CREATE TABLE IF NOT EXISTS buyer (
	buyer_id VARCHAR(10) PRIMARY KEY,
	name VARCHAR(100) NOT NULL,
	contact VARCHAR(20),
	address VARCHAR(200),
	username VARCHAR(50) UNIQUE NOT NULL,
	password VARCHAR(255) NOT NULL
);

-- ---------- Rate Master ----------
-- category: 'Farmer' (purchase rate) or 'Buyer' (sale rate)
CREATE TABLE IF NOT EXISTS rate_master (
	id INT PRIMARY KEY AUTO_INCREMENT,
	category VARCHAR(10) NOT NULL,
	milk_type VARCHAR(10) NOT NULL,
	fat_from DECIMAL(4,1) NOT NULL,
	fat_to DECIMAL(4,1) NOT NULL,
	snf_from DECIMAL(4,1) NOT NULL,
	snf_to DECIMAL(4,1) NOT NULL,
	rate_per_liter DECIMAL(6,2) NOT NULL
);

-- Sample Farmer purchase rates (based on fat & snf slabs)
INSERT INTO rate_master (category, milk_type, fat_from, fat_to, snf_from, snf_to, rate_per_liter)
SELECT 'Farmer', 'Cow', 3.0, 3.5, 8.0, 8.5, 32.00
WHERE NOT EXISTS (SELECT 1 FROM rate_master WHERE category='Farmer' AND milk_type='Cow' AND fat_from=3.0);

INSERT INTO rate_master (category, milk_type, fat_from, fat_to, snf_from, snf_to, rate_per_liter)
SELECT 'Farmer', 'Cow', 3.5, 4.5, 8.5, 9.0, 35.00
WHERE NOT EXISTS (SELECT 1 FROM rate_master WHERE category='Farmer' AND milk_type='Cow' AND fat_from=3.5);

INSERT INTO rate_master (category, milk_type, fat_from, fat_to, snf_from, snf_to, rate_per_liter)
SELECT 'Farmer', 'Buffalo', 6.0, 6.5, 9.0, 9.5, 45.00
WHERE NOT EXISTS (SELECT 1 FROM rate_master WHERE category='Farmer' AND milk_type='Buffalo' AND fat_from=6.0);

INSERT INTO rate_master (category, milk_type, fat_from, fat_to, snf_from, snf_to, rate_per_liter)
SELECT 'Farmer', 'Buffalo', 6.5, 7.5, 9.5, 10.0, 48.00
WHERE NOT EXISTS (SELECT 1 FROM rate_master WHERE category='Farmer' AND milk_type='Buffalo' AND fat_from=6.5);

-- Sample Buyer sale rates (flat rate per milk type -- covers full fat/snf range)
INSERT INTO rate_master (category, milk_type, fat_from, fat_to, snf_from, snf_to, rate_per_liter)
SELECT 'Buyer', 'Cow', 0, 100, 0, 100, 40.00
WHERE NOT EXISTS (SELECT 1 FROM rate_master WHERE category='Buyer' AND milk_type='Cow');

INSERT INTO rate_master (category, milk_type, fat_from, fat_to, snf_from, snf_to, rate_per_liter)
SELECT 'Buyer', 'Buffalo', 0, 100, 0, 100, 55.00
WHERE NOT EXISTS (SELECT 1 FROM rate_master WHERE category='Buyer' AND milk_type='Buffalo');

-- ---------- Daily Milk Collection (Farmer -> Dairy) ----------
CREATE TABLE IF NOT EXISTS milk_collection (
	id INT PRIMARY KEY AUTO_INCREMENT,
	farmer_id VARCHAR(10) NOT NULL,
	entry_date DATE NOT NULL,
	shift VARCHAR(10) NOT NULL,
	milk_type VARCHAR(10) NOT NULL,
	fat DECIMAL(4,1) NOT NULL,
	snf DECIMAL(4,1) NULL,
	quantity DECIMAL(6,2) NOT NULL,
	rate DECIMAL(6,2) NOT NULL,
	amount DECIMAL(8,2) NOT NULL,
	FOREIGN KEY (farmer_id) REFERENCES farmer(farmer_id)
);

-- ---------- Daily Milk Sale (Dairy -> Buyer) ----------
CREATE TABLE IF NOT EXISTS milk_sale (
	id INT PRIMARY KEY AUTO_INCREMENT,
	buyer_id VARCHAR(10) NOT NULL,
	entry_date DATE NOT NULL,
	milk_type VARCHAR(10) NOT NULL,
	quantity DECIMAL(6,2) NOT NULL,
	rate DECIMAL(6,2) NOT NULL,
	amount DECIMAL(8,2) NOT NULL,
	FOREIGN KEY (buyer_id) REFERENCES buyer(buyer_id)
);

-- ---------- Bills ----------
CREATE TABLE IF NOT EXISTS bill (
	id INT PRIMARY KEY AUTO_INCREMENT,
	type VARCHAR(10) NOT NULL,      -- 'Seller' or 'Buyer'
	ref_id VARCHAR(10) NOT NULL,    -- farmer_id or buyer_id
	from_date DATE NOT NULL,
	to_date DATE NOT NULL,
	total_amount DECIMAL(10,2) NOT NULL,
	status VARCHAR(10) DEFAULT 'Unpaid'
);
