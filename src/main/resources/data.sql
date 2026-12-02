-- Sample data loaded on startup (H2 in-memory database)

INSERT INTO clients (first_name, last_name, email, date_of_birth) VALUES
    ('Ana', 'Petrovic', 'ana.petrovic@example.com', '1990-04-12'),
    ('Marko', 'Jovanovic', 'marko.jovanovic@example.com', '1985-11-03'),
    ('Jelena', 'Nikolic', 'jelena.nikolic@example.com', '1992-07-25');

INSERT INTO policies (policy_number, type, premium, start_date, end_date, client_id) VALUES
    ('POL-2026-0001', 'AUTO', 450.00, '2026-01-01', '2026-12-31', 1),
    ('POL-2026-0002', 'HEALTH', 120.50, '2026-03-01', '2027-02-28', 1),
    ('POL-2026-0003', 'PROPERTY', 980.00, '2026-02-15', '2027-02-14', 2),
    ('POL-2026-0004', 'TRAVEL', 35.90, '2026-06-01', '2026-06-30', 3);
