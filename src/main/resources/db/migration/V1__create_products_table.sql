CREATE TABLE products (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    sku VARCHAR(60) NOT NULL,
    description VARCHAR(1000),
    price DECIMAL(12, 2) NOT NULL,
    stock_quantity INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_products_sku UNIQUE (sku)
);

INSERT INTO products (name, sku, description, price, stock_quantity, active)
VALUES
    ('Mechanical Keyboard', 'KEY-MECH-001', 'Hot-swappable mechanical keyboard for developers.', 4999.00, 15, TRUE),
    ('USB-C Hub', 'HUB-USBC-002', '7-in-1 USB-C hub with HDMI, USB 3.0, and card reader.', 2499.00, 25, TRUE),
    ('Noise Cancelling Headphones', 'AUD-NC-003', 'Wireless headphones with active noise cancellation.', 7999.00, 8, TRUE),
    ('Laptop Stand', 'ERG-STAND-004', 'Aluminium ergonomic laptop stand.', 1999.00, 30, TRUE);
