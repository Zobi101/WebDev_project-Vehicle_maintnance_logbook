-- This script runs on every startup, so each statement must be re-runnable.

-- Passwords are BCrypt hashes
-- Demo logins: admin / admin123 and user / user123
MERGE INTO users (username, password, role) KEY(username) VALUES
    ('admin', '$2a$10$nc6jViDSs7EsT7WPNmgYBupRddSqn7JEiUdmhIwvCtN2NPPvozGui', 'ROLE_ADMIN'),
    ('user', '$2a$10$K04xe9FUIlQvWydio5KdFOH6awHrnfPorjtAD8End0gf18nI.1KQS', 'ROLE_USER');

MERGE INTO vehicles (license_plate, brand, model, year_of_manufacture) KEY(license_plate) VALUES
    ('ABC-123', 'Toyota', 'Corolla', 2018),
    ('XYZ-789', 'Kawasaki', 'Ninja 400', 2020),
    ('OT-111', 'Volkswagen', 'Golf mk4', 1999),
    ('KLM-456', 'Skoda', 'Octavia', 2021),
    ('DEF-234', 'Ford', 'Transit', 2019),
    ('GHJ-567', 'Opel', 'Astra', 2016),
    ('NPR-890', 'Suzuki', 'Vitara', 2022),
    ('STU-345', 'Renault', 'Kangoo', 2017),
    ('VWZ-678', 'Mercedes-Benz', 'Sprinter', 2020),
    ('LMN-901', 'BMW', '320d', 2023);

-- Service records have no natural unique key, so they are inserted if a table is empty
INSERT INTO service_records (vehicle_license_plate, description, cost, status, service_date)
SELECT * FROM (VALUES
    ('ABC-123', 'Oil and filter replacement', 85.00, 'COMPLETED', DATE '2026-03-15'),
    ('XYZ-789', 'Brake fluid flush and pad inspection', 50.00, 'COMPLETED', DATE '2026-05-10'),
    ('ABC-123', 'Replace windshield wipers', 25.50, 'COMPLETED', DATE '2026-10-02'),
    ('OT-111', 'Replace radiator', 130.00, 'PENDING', DATE '2026-11-13'),
    ('ABC-123', 'Tire rotation and balancing', 40.00, 'COMPLETED', DATE '2026-06-20'),
    ('ABC-123', 'Annual technical inspection', 60.00, 'PENDING', DATE '2026-12-01'),
    ('XYZ-789', 'Chain cleaning, lubrication and adjustment', 30.00, 'COMPLETED', DATE '2026-08-22'),
    ('OT-111', 'Timing belt and water pump replacement', 320.00, 'COMPLETED', DATE '2026-01-28'),
    ('OT-111', 'Rear exhaust silencer replacement', 145.00, 'COMPLETED', DATE '2026-07-09'),
    ('OT-111', 'Battery replacement', 110.00, 'IN_PROGRESS', DATE '2026-11-03'),
    ('KLM-456', 'Scheduled 30,000 km service', 210.00, 'COMPLETED', DATE '2026-04-14'),
    ('KLM-456', 'Cabin air filter replacement', 28.00, 'COMPLETED', DATE '2026-09-30'),
    ('DEF-234', 'Front brake discs and pads replacement', 290.00, 'COMPLETED', DATE '2026-02-11'),
    ('DEF-234', 'Oil and filter replacement', 95.00, 'COMPLETED', DATE '2026-05-27'),
    ('DEF-234', 'Clutch replacement', 780.00, 'IN_PROGRESS', DATE '2026-11-02'),
    ('DEF-234', 'Winter tire changeover', 70.00, 'PENDING', DATE '2026-11-20'),
    ('GHJ-567', 'Air conditioning recharge', 65.00, 'COMPLETED', DATE '2026-06-05'),
    ('GHJ-567', 'Rear shock absorber replacement', 340.00, 'COMPLETED', DATE '2026-10-15'),
    ('NPR-890', 'First scheduled service', 150.00, 'COMPLETED', DATE '2026-03-03'),
    ('STU-345', 'Sliding door mechanism repair', 180.00, 'COMPLETED', DATE '2026-02-19'),
    ('STU-345', 'Oil and filter replacement', 80.00, 'COMPLETED', DATE '2026-08-08'),
    ('VWZ-678', 'Diesel particulate filter cleaning', 260.00, 'COMPLETED', DATE '2026-04-30'),
    ('VWZ-678', 'Wheel alignment', 55.00, 'COMPLETED', DATE '2026-09-12'),
    ('VWZ-678', 'AdBlue sensor replacement', 175.00, 'PENDING', DATE '2026-11-18'),
    ('LMN-901', 'Software update and diagnostics', 90.00, 'COMPLETED', DATE '2026-07-21')
) AS seed (vehicle_license_plate, description, cost, status, service_date)
WHERE NOT EXISTS (SELECT 1 FROM service_records);
