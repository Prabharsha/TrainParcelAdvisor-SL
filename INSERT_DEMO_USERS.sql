-- ============================================================
--  INSERT_DEMO_USERS.sql
--  Sample users for system demonstration — one per role
--  Database: train_parcel_advisor_sl
-- ============================================================
--
--  RECOMMENDED: Use the Spring Boot seeder instead of this SQL
--  so BCrypt hashes are generated correctly by the application:
--
--      ./gradlew bootRun --args="--spring.profiles.active=demo-seed"
--
--  That runs GenerateDemoHashes.java which seeds the users below
--  with properly encoded passwords via BCryptPasswordEncoder.
--
-- ============================================================
--  If you prefer raw SQL, update the password hashes below by
--  running GenerateDemoHashes.java first and copying the output.
--
--  Demo login credentials (all accounts use password: "password"):
--
--  Role            | Username        | Password
--  ----------------|-----------------|----------
--  ADMIN           | admin_demo      | password
--  STATION_MASTER  | stationmaster1  | password
--  CUSTOMER        | customer_demo   | password
--
--  For stronger per-role passwords, use the Spring Boot seeder:
--      ./gradlew bootRun --args="--spring.profiles.active=demo-seed"
--  which sets Admin@123 / StationMaster@123 / Customer@123.
--
-- ============================================================

SET SQL_SAFE_UPDATES = 0;

-- Shared BCrypt(10) hash of "password" (well-known Spring Security test vector)
-- To regenerate:  new BCryptPasswordEncoder().encode("password")
SET @DEMO_HASH = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC//wjAfemsQhX5oBRVC';

-- ============================================================
-- 1. ADMIN USER
-- ============================================================
INSERT INTO `user` (
    user_id,
    username,
    email,
    nic,
    mobile_number,
    password,
    full_name,
    station,
    role,
    user_status,
    failed_login_attempts,
    created_date_time,
    updated_date_time
) VALUES (
    UUID(),
    'admin_demo',
    'admin.demo@trainparcel.lk',
    '199012345678',
    '0771234001',
    @DEMO_HASH,
    'Admin Demo User',
    NULL,                   -- no station for ADMIN
    'ADMIN',
    'ACTIVE',
    0,
    NOW(),
    NOW()
);

INSERT INTO user_roles (user_id, roles)
SELECT id, 'ROLE_ADMIN' FROM `user` WHERE username = 'admin_demo';

-- ============================================================
-- 2. STATION MASTER USER
--    Assigned station: Colombo Fort
-- ============================================================
INSERT INTO `user` (
    user_id,
    username,
    email,
    nic,
    mobile_number,
    password,
    full_name,
    station,
    role,
    user_status,
    failed_login_attempts,
    created_date_time,
    updated_date_time
) VALUES (
    UUID(),
    'stationmaster1',
    'stationmaster1@trainparcel.lk',
    '198523456789',
    '0772345002',
    @DEMO_HASH,
    'Nimal Perera',
    'Colombo Fort',
    'STATION_MASTER',
    'ACTIVE',
    0,
    NOW(),
    NOW()
);

INSERT INTO user_roles (user_id, roles)
SELECT id, 'ROLE_STATION_MASTER' FROM `user` WHERE username = 'stationmaster1';

-- ============================================================
-- 3. CUSTOMER USER
-- ============================================================
INSERT INTO `user` (
    user_id,
    username,
    email,
    nic,
    mobile_number,
    password,
    full_name,
    station,
    role,
    user_status,
    failed_login_attempts,
    created_date_time,
    updated_date_time
) VALUES (
    UUID(),
    'customer_demo',
    'customer.demo@trainparcel.lk',
    '200034567890',
    '0773456003',
    @DEMO_HASH,
    'Sumudu Silva',
    NULL,                   -- no station for CUSTOMER
    'CUSTOMER',
    'ACTIVE',
    0,
    NOW(),
    NOW()
);

INSERT INTO user_roles (user_id, roles)
SELECT id, 'ROLE_CUSTOMER' FROM `user` WHERE username = 'customer_demo';

-- ============================================================
-- Verify inserts
-- ============================================================
SELECT
    id,
    username,
    email,
    full_name,
    role,
    station,
    user_status
FROM `user`
WHERE username IN ('admin_demo', 'stationmaster1', 'customer_demo');

-- ============================================================
-- END OF FILE
-- ============================================================


