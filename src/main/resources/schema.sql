CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(150),
    tier VARCHAR(20),
    street VARCHAR(150),
    zip VARCHAR(20),
    city VARCHAR(100),
    country VARCHAR(20)
);

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(40),
    name VARCHAR(100),
    category VARCHAR(40),
    price DECIMAL(12, 2),
    stock INT
);

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT,
    status VARCHAR(20),
    created_on DATE,
    coupon_code VARCHAR(30),
    total DECIMAL(12, 2)
);

CREATE TABLE order_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    product_id BIGINT,
    quantity INT,
    unit_price DECIMAL(12, 2)
);

CREATE TABLE invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    customer_id BIGINT,
    invoice_number VARCHAR(40),
    amount DECIMAL(12, 2),
    issued_on DATE
);

CREATE TABLE shipments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    street VARCHAR(150),
    zip VARCHAR(20),
    city VARCHAR(100),
    country VARCHAR(20),
    weight_kg DECIMAL(10, 3),
    service_level VARCHAR(20),
    fragile BOOLEAN,
    cost DECIMAL(12, 2),
    tracking_code VARCHAR(255),
    status VARCHAR(20)
);

CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    amount DECIMAL(12, 2),
    method VARCHAR(20),
    status VARCHAR(20),
    reference VARCHAR(255)
);

CREATE TABLE admin_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(60),
    pw VARCHAR(60)
);

ALTER TABLE customers ALTER COLUMN id SET DEFAULT ON NULL;
ALTER TABLE products ALTER COLUMN id SET DEFAULT ON NULL;
ALTER TABLE orders ALTER COLUMN id SET DEFAULT ON NULL;
ALTER TABLE order_lines ALTER COLUMN id SET DEFAULT ON NULL;
ALTER TABLE invoices ALTER COLUMN id SET DEFAULT ON NULL;
ALTER TABLE shipments ALTER COLUMN id SET DEFAULT ON NULL;
ALTER TABLE payments ALTER COLUMN id SET DEFAULT ON NULL;
ALTER TABLE admin_users ALTER COLUMN id SET DEFAULT ON NULL;
