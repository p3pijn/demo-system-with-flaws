INSERT INTO customers (id, name, email, tier, street, zip, city, country) VALUES
(1, 'Ann Jansen', 'ann@example.com', 'GOLD', 'Main Street 1', '1000AA', 'Amsterdam', 'NL'),
(2, 'Bert Peeters', 'bert@example.com', 'STANDARD', 'Ring 5', '2000', 'Antwerp', 'BE'),
(3, 'Carla Muller', 'carla@example.com', 'SILVER', 'Hauptweg 9', '10115', 'Berlin', 'DE');

INSERT INTO products (id, sku, name, category, price, stock) VALUES
(1, 'SKU-100', 'Widget', 'TOOLS', 12.50, 100),
(2, 'SKU-200', 'Gadget', 'TOOLS', 24.00, 40),
(3, 'SKU-300', 'Gizmo', 'HOME', 9.99, 250);

INSERT INTO orders (id, customer_id, status, created_on, coupon_code, total) VALUES
(1, 1, 'NEW', DATE '2026-11-01', NULL, 34.99),
(2, 2, 'PAID', DATE '2026-11-15', 'WELCOME10', 24.00);

INSERT INTO order_lines (id, order_id, product_id, quantity, unit_price) VALUES
(1, 1, 1, 2, 12.50),
(2, 1, 3, 1, 9.99),
(3, 2, 2, 1, 24.00);

INSERT INTO invoices (id, order_id, customer_id, invoice_number, amount, issued_on) VALUES
(1, 2, 2, 'INV-2026-0001', 24.00, DATE '2026-11-16');

INSERT INTO admin_users (id, name, pw) VALUES
(1, 'admin', 'admin123');

ALTER TABLE customers ALTER COLUMN id RESTART WITH 100;
ALTER TABLE products ALTER COLUMN id RESTART WITH 100;
ALTER TABLE orders ALTER COLUMN id RESTART WITH 100;
ALTER TABLE order_lines ALTER COLUMN id RESTART WITH 100;
ALTER TABLE invoices ALTER COLUMN id RESTART WITH 100;
ALTER TABLE admin_users ALTER COLUMN id RESTART WITH 100;
