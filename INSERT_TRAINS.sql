-- ============================================================
--  INSERT_TRAINS.sql
--  Sample train data for system demonstration
--  Database: train_parcel_advisor_sl  |  Table: trains
-- ============================================================
--  Train numbers : 1001 – 1010
--  departure_station = first stop code
--  destination_station = last stop code
--  arrival_time  = estimated (departure + approx journey time)
-- ============================================================

INSERT INTO trains (
    train_number,
    name,
    departure_time,
    arrival_time,
    departure_station,
    destination_station,
    active,
    created_date_time,
    updated_date_time
) VALUES

-- 1001  Ruhunu Kumari  |  Express  |  FOT → BAD  |  ~10 h 30 m
('1001', 'Ruhunu Kumari',   '06:30:00', '17:00:00', 'FOT', 'BAD', 1, NOW(), NOW()),

-- 1002  Podi Menike    |  Express  |  FOT → BAD  |  ~10 h 00 m
('1002', 'Podi Menike',     '09:45:00', '19:45:00', 'FOT', 'BAD', 1, NOW(), NOW()),

-- 1003  Udarata Menike |  Intercity|  FOT → BAD  |  ~10 h 30 m
('1003', 'Udarata Menike',  '08:15:00', '18:45:00', 'FOT', 'BAD', 1, NOW(), NOW()),

-- 1004  Intercity      |  Intercity|  FOT → PDA  |  ~3 h 30 m
('1004', 'Intercity',       '07:00:00', '10:30:00', 'FOT', 'PDA', 1, NOW(), NOW()),

-- 1005  Night Mail     |  Night Mail | FOT → BAD | ~14 h 00 m
('1005', 'Night Mail',      '22:00:00', '12:00:00', 'FOT', 'BAD', 1, NOW(), NOW()),

-- 1006  Local          |  Local    |  FOT → PLG  |  ~2 h 30 m
('1006', 'Local',           '05:40:00', '08:10:00', 'FOT', 'PLG', 1, NOW(), NOW()),

-- 1007  Local          |  Local    |  FOT → WLA  |  ~7 h 30 m
('1007', 'Local',           '10:20:00', '17:50:00', 'FOT', 'WLA', 1, NOW(), NOW()),

-- 1008  Local          |  Local    |  FOT → RGM  |  ~1 h 15 m
('1008', 'Local',           '14:35:00', '15:50:00', 'FOT', 'RGM', 1, NOW(), NOW()),

-- 1009  Expo Rail      |  Special  |  FOT → BAD  |  ~7 h 00 m
('1009', 'Expo Rail',       '07:30:00', '14:30:00', 'FOT', 'BAD', 1, NOW(), NOW()),

-- 1010  Denuwara Menike|  Express  |  FOT → BAD  |  ~10 h 00 m
('1010', 'Denuwara Menike', '15:35:00', '01:35:00', 'FOT', 'BAD', 1, NOW(), NOW());

-- ============================================================
-- Verify inserts
-- ============================================================
SELECT
    train_number,
    name,
    departure_time,
    arrival_time,
    departure_station,
    destination_station,
    active
FROM trains
WHERE train_number IN ('1001','1002','1003','1004','1005','1006','1007','1008','1009','1010')
ORDER BY train_number;

-- ============================================================
-- END OF FILE
-- ============================================================

