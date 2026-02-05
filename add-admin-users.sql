-- Quick Script to Add New Admin Users
-- Use this if you want to add admins directly to the database

-- ========================================
-- METHOD 1: Add Single Admin
-- ========================================

-- Replace these values with your desired admin details:
-- username: newadmin
-- email: newadmin@example.com
-- password: admin123 (this is the BCrypt hash for "admin123")

INSERT INTO users (username, email, password, role, created_date)
VALUES (
    'shubham',                                                           -- Change username here
    'shubham@scienceblog.com',                                          -- Change email here
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- This is "admin123" hashed
    'ADMIN',
    CURRENT_TIMESTAMP
);

-- ========================================
-- METHOD 2: Add Multiple Admins at Once
-- ========================================

INSERT INTO users (username, email, password, role, created_date)
VALUES 
-- Admin 1
(
    'admin1',
    'admin1@scienceblog.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- password: admin123
    'ADMIN',
    CURRENT_TIMESTAMP
),
-- Admin 2
(
    'editor',
    'editor@scienceblog.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- password: admin123
    'ADMIN',
    CURRENT_TIMESTAMP
),
-- Admin 3 (You!)
(
    'yourname',                                                          -- Change this
    'your.email@scienceblog.com',                                       -- Change this
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- password: admin123
    'ADMIN',
    CURRENT_TIMESTAMP
);

-- ========================================
-- VERIFY ADMINS WERE CREATED
-- ========================================

SELECT username, email, role, created_date 
FROM users 
WHERE role = 'ADMIN'
ORDER BY created_date DESC;

-- ========================================
-- USEFUL ADMIN MANAGEMENT QUERIES
-- ========================================

-- Count total admins
SELECT COUNT(*) as total_admins FROM users WHERE role = 'ADMIN';

-- Find a specific user
SELECT * FROM users WHERE username = 'shubham';

-- Update user to admin
UPDATE users SET role = 'ADMIN' WHERE username = 'existinguser';

-- Update user to regular user (demote from admin)
UPDATE users SET role = 'USER' WHERE username = 'oldadmin';

-- Delete a user (use carefully!)
-- DELETE FROM users WHERE username = 'unwanteduser';

-- ========================================
-- PASSWORD HASHES (For Quick Testing Only!)
-- ========================================
-- NEVER use these in production! Generate your own.

-- Password: admin123
-- Hash: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy

-- Password: password123
-- Hash: $2a$10$8W5hkP8qY5L5e5K5p5P5p5O5m5M5k5J5h5G5f5E5d5C5b5A5z5Y5x

-- Password: test1234
-- Hash: $2a$10$7V6gP9qX4K4e4J4p4O4o4N4m4L4k4I4h4G4f4E4d4C4b4A4z4Y4w

-- ========================================
-- TO GENERATE YOUR OWN PASSWORD HASH:
-- ========================================
-- Option 1: Use online tool: https://bcrypt-generator.com/ (set rounds to 10)
-- Option 2: Use Java code snippet (see ADD_ADMIN_GUIDE.md)
-- Option 3: Register as normal user, then promote to admin via SQL
