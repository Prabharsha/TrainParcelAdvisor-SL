-- Create Destination (Stations) Table for Train Parcel Advisor SL
-- Created: February 22, 2026

CREATE TABLE destination (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(10) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    distance_multiplier DOUBLE NOT NULL,
    description VARCHAR(255),
    active BOOLEAN DEFAULT TRUE,
    created_date_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_date_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create index for faster lookups
CREATE INDEX idx_code ON destination(code);
CREATE INDEX idx_active ON destination(active);

-- Now insert the 54 stations
INSERT INTO destination (code, name, distance_multiplier, description, active, created_date_time, updated_date_time) VALUES
('FOT', 'Colombo Fort', 1.00, 'Main station in Colombo, starting point', 1, NOW(), NOW()),
('MDA', 'Maradana', 1.02, 'Junction station, 2.08 km from Colombo Fort', 1, NOW(), NOW()),
('DAG', 'Dematagoda', 1.05, 'Station on Colombo-Kandy line, 4.54 km', 1, NOW(), NOW()),
('KLA', 'Kelaniya', 1.08, 'Sacred Buddhist site, 7.72 km', 1, NOW(), NOW()),
('WSL', 'Wanawasala', 1.09, 'Suburban station, 9.42 km', 1, NOW(), NOW()),
('HUN', 'Hunupitiya', 1.11, 'Residential area, 10.84 km', 1, NOW(), NOW()),
('EDM', 'Ederamulla', 1.13, 'Suburban junction, 12.58 km', 1, NOW(), NOW()),
('RGM', 'Ragama Junction', 1.16, 'Major junction, 16.42 km', 1, NOW(), NOW()),
('GAN', 'Ganemulla', 1.23, 'Gampaha district, 23.44 km', 1, NOW(), NOW()),
('GPH', 'Gampaha', 1.28, 'Main town in district, 28.4 km', 1, NOW(), NOW()),
('VGD', 'Veyangoda', 1.38, 'Suburban station, 38.3 km', 1, NOW(), NOW()),
('MIG', 'Meerigama', 1.51, 'Main line station, 51.04 km', 1, NOW(), NOW()),
('APS', 'Ambepussa', 1.57, 'Important junction, 56.98 km', 1, NOW(), NOW()),
('ALW', 'Alawwa', 1.66, 'Kurunegala line connection, 66.48 km', 1, NOW(), NOW()),
('PLG', 'Polgahawela Junction', 1.74, 'Major junction, 73.92 km', 1, NOW(), NOW()),
('RBK', 'Rambukkana', 1.85, 'Kandy line station, 85.14 km', 1, NOW(), NOW()),
('KMA', 'Kadigamuwa', 1.90, 'Suburban station, 90.14 km', 1, NOW(), NOW()),
('IKT', 'Ihala Kotte', 1.97, 'Approaching Kandy, 96.74 km', 1, NOW(), NOW()),
('BNA', 'Balana', 2.02, 'Near Kandy, 101.66 km', 1, NOW(), NOW()),
('KGW', 'Kadugannawa', 2.06, 'Kandy plateau entrance, 106.1 km', 1, NOW(), NOW()),
('PLT', 'Pilimatalawa', 2.10, 'Kandy line station, 109.94 km', 1, NOW(), NOW()),
('PDA', 'Peradeniya Junction', 2.15, 'Major junction near Kandy, 115.34 km', 1, NOW(), NOW()),
('GEY', 'Gelioya', 2.20, 'Small Kandy station, 119.92 km', 1, NOW(), NOW()),
('GPL', 'Gampola', 2.27, 'Colombo-Badulla line, 127.38 km', 1, NOW(), NOW()),
('ULP', 'Ulapane', 2.35, 'Central highlands, 134.68 km', 1, NOW(), NOW()),
('NWP', 'Nawalapitiya', 2.42, 'Tea country, 141.64 km', 1, NOW(), NOW()),
('INO', 'Inguruoya', 2.47, 'Highland station, 147.4 km', 1, NOW(), NOW()),
('GBD', 'Galboda', 2.53, 'Central province, 153.12 km', 1, NOW(), NOW()),
('WLA', 'Watawala', 2.63, 'Tea plantation, 162.52 km', 1, NOW(), NOW()),
('IWL', 'Ihala Watawala', 2.64, 'Nuwara Eliya district, 164.4 km', 1, NOW(), NOW()),
('RZL', 'Rozella', 2.68, 'Small highland station, 167.98 km', 1, NOW(), NOW()),
('HTN', 'Hatton', 2.76, 'Scenic highland station, 175.98 km', 1, NOW(), NOW()),
('KGA', 'Kotagala', 2.80, 'Tea region, 180.1 km', 1, NOW(), NOW()),
('TKL', 'Thalawakelle', 2.87, 'Highland station, 187.44 km', 1, NOW(), NOW()),
('WTG', 'Watagoda', 2.94, 'Central highlands, 194.2 km', 1, NOW(), NOW()),
('GWN', 'Great Western', 2.99, 'Scenic highland station, 199.3 km', 1, NOW(), NOW()),
('RDL', 'Radella', 3.03, 'Small highland station, 203.16 km', 1, NOW(), NOW()),
('NOA', 'Nanu Oya', 3.07, 'Access to Nuwara Eliya, 206.9 km', 1, NOW(), NOW()),
('PKP', 'Perakumpura', 3.11, 'Near Nuwara Eliya, 211 km', 1, NOW(), NOW()),
('ABL', 'Ambewela', 3.23, 'Highest station, scenic views, 222.96 km', 1, NOW(), NOW()),
('PPL', 'Pattipola', 3.27, 'High altitude, 226.78 km', 1, NOW(), NOW()),
('OHA', 'Ohiya', 3.31, 'Scenic with waterfall, 231.4 km', 1, NOW(), NOW()),
('IGH', 'Idalgashinna', 3.40, 'Descent to Badulla, 240.28 km', 1, NOW(), NOW()),
('HPT', 'Haputale', 3.48, 'Scenic town, 247.66 km', 1, NOW(), NOW()),
('DLA', 'Diyatalawa', 3.53, 'Badulla district, 252.68 km', 1, NOW(), NOW()),
('BDA', 'Bandarawela', 3.59, 'Town in Badulla, 258.72 km', 1, NOW(), NOW()),
('KNM', 'Kinigama', 3.61, 'Small station, 261 km', 1, NOW(), NOW()),
('HLO', 'Heeloya', 3.65, 'Badulla district, 264.84 km', 1, NOW(), NOW()),
('KEL', 'Kitalella', 3.70, 'Badulla district, 269.83 km', 1, NOW(), NOW()),
('ELL', 'Ella', 3.71, 'Scenic mountain town, 271.03 km', 1, NOW(), NOW()),
('DDR', 'Demodara', 3.78, 'Scenic spiral railway, 278.14 km', 1, NOW(), NOW()),
('UDW', 'Uduwara', 3.83, 'Badulla district, 282.98 km', 1, NOW(), NOW()),
('HEA', 'Hali-Ela', 3.86, 'Approaching Badulla, 285.92 km', 1, NOW(), NOW()),
('BAD', 'Badulla', 3.92, 'Terminal station, 291.6 km', 1, NOW(), NOW());

-- Verify insertion
SELECT COUNT(*) as total_stations FROM destination;
SELECT 'Destination table created and populated successfully!' as status;

