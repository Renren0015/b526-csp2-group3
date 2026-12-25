-- Optional demonstration records for printing_db_v2.
-- Import printing_db.sql first, then import this file.

USE printing_db_v2;

INSERT INTO customers (id, name, contact_number)
VALUES
    (1, 'Maria Santos', '0917-100-0001'),
    (2, 'Juan Cruz', '0917-100-0002'),
    (3, 'Ana Reyes', '0917-100-0003');

-- T-Shirt Large Cotton DTF: unit price 200.00, unit cost 130.00
INSERT INTO orders
    (id, customer_id, user_id, service_id, size_option_id, material_option_id,
     print_option_id, quantity, unit_price, unit_cost, total_amount, status)
VALUES
    (1, 1, 2, 1, 1, 2, 3, 10, 200.00, 130.00, 2000.00, 'PRINTING');

INSERT INTO payments (order_id, user_id, amount)
VALUES (1, 2, 1000.00);

-- Mug 11oz Ceramic Sublimation: unit price 150.00, unit cost 90.00
INSERT INTO orders
    (id, customer_id, user_id, service_id, size_option_id, material_option_id,
     print_option_id, quantity, unit_price, unit_cost, total_amount, status)
VALUES
    (2, 2, 2, 2, 4, 5, 6, 12, 150.00, 90.00, 1800.00, 'CLAIMED');

INSERT INTO payments (order_id, user_id, amount)
VALUES (2, 2, 1800.00);

-- Sticker 2x2 Vinyl Print and Cut: unit price 3.00, unit cost 1.50
INSERT INTO orders
    (id, customer_id, user_id, service_id, size_option_id, material_option_id,
     print_option_id, quantity, unit_price, unit_cost, total_amount, status)
VALUES
    (3, 3, 2, 3, 7, 8, 9, 200, 3.00, 1.50, 600.00, 'PENDING');

INSERT INTO payments (order_id, user_id, amount)
VALUES (3, 2, 300.00);

-- Expected report totals after loading this file:
-- Total orders: 3
-- Total sales: PHP 4400.00
-- Payments collected: PHP 3100.00
-- Unpaid balance: PHP 1300.00
-- Estimated cost: PHP 2680.00
-- Estimated profit: PHP 1720.00
