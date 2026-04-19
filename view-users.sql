-- Query to view all registered users in the database
-- Run this in MySQL after users have registered

USE watchstore;

-- View all users
SELECT
    id,
    username,
    email,
    CONCAT(first_name, ' ', last_name) AS full_name,
    phone,
    CONCAT(address, ', ', city, ', ', state, ' ', zip_code) AS full_address,
    country,
    role,
    enabled,
    created_at,
    updated_at
FROM users
ORDER BY created_at DESC;

-- Count total users
SELECT COUNT(*) as total_users FROM users;

-- View users by role
SELECT role, COUNT(*) as count FROM users GROUP BY role;

-- View recent registrations (last 7 days)
SELECT
    username,
    email,
    CONCAT(first_name, ' ', last_name) AS full_name,
    created_at
FROM users
WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
ORDER BY created_at DESC;