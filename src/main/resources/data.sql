MERGE INTO users KEY(username) VALUES
    (1, 'admin', 'admin123', 'ROLE_ADMIN'),
    (2, 'user', 'user123', 'ROLE_USER');

MERGE INTO vehicles KEY(license_plate) VALUES
    (1, 'ABC-123', 'Toyota', 'Corolla', 2018),
    (2, 'XYZ-789', 'Kawasaki', 'Ninja 400', 2020),
    (3, 'OT-111', 'Volkswagen', 'Golf mk4', 1999);

MERGE INTO service_records KEY(id) VALUES
    (1, 'ABC-123', 'Oil and filter replacement', 85.00, 'COMPLETED', '2026-03-15'),
    (2, 'XYZ-789', 'Brake fluid flush and pad inspection', 50.00, 'COMPLETED', '2026-05-10'),
    (3, 'ABC-123', 'Replace windshield wipers', 25.50, 'COMPLETED', '2026-10-02'),
    (4, 'OT-111', 'Replace radiator', 130.00, 'PENDING', '2026-11-13');
