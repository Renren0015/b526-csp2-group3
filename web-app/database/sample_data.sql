-- Optional showcase data for a fresh local SQLite database.
-- Load this only when orders is empty because the sample uses fixed IDs.

INSERT INTO customers (id, name, contact_number, created_at) VALUES
    (1, 'Maria Santos', '0917-100-0001', '2026-12-21 09:00:00'),
    (2, 'Juan Cruz', '0917-100-0002', '2026-12-21 09:10:00'),
    (3, 'Ana Reyes', '0917-100-0003', '2026-12-21 09:20:00');

-- T-Shirt + Large + Cotton + DTF:
-- unit price 150 + 0 + 0 + 50 = 200; unit cost 100 + 0 + 0 + 30 = 130
INSERT INTO orders
    (id, customer_id, user_id, service_id, size_option_id, material_option_id, print_option_id,
     quantity, unit_price, unit_cost, total_amount, status, created_at)
VALUES
    (1, 1, 2, 1, 1, 2, 3, 10, 200.00, 130.00, 2000.00, 'PRINTING', '2026-12-21 09:30:00'),
    (2, 2, 2, 2, 4, 5, 6, 12, 150.00, 90.00, 1800.00, 'CLAIMED', '2026-12-21 10:00:00'),
    (3, 3, 2, 3, 7, 8, 9, 200, 3.00, 1.50, 600.00, 'PENDING', '2026-12-21 10:30:00');

INSERT INTO payments (id, order_id, user_id, amount, paid_at) VALUES
    (1, 1, 2, 1000.00, '2026-12-21 09:35:00'),
    (2, 2, 2, 1800.00, '2026-12-21 10:05:00'),
    (3, 3, 2, 300.00, '2026-12-21 10:35:00');

-- Expected report totals after loading this file:
-- Total orders: 3
-- Total sales: PHP 4400.00
-- Payments collected: PHP 3100.00
-- Unpaid balance: PHP 1300.00
-- Estimated cost: PHP 2680.00
-- Estimated profit: PHP 1720.00
