-- Drop existing tables if they exist
BEGIN
   FOR cur_rec IN (SELECT object_name, object_type
                   FROM user_objects
                   WHERE object_type IN ('TABLE','VIEW','PACKAGE','PROCEDURE','FUNCTION','SEQUENCE','SYNONYM'))
   LOOP
      BEGIN
         IF cur_rec.object_type = 'TABLE'
         THEN
            EXECUTE IMMEDIATE 'DROP ' || cur_rec.object_type || ' "' || cur_rec.object_name || '" CASCADE CONSTRAINTS';
         ELSE
            EXECUTE IMMEDIATE 'DROP ' || cur_rec.object_type || ' "' || cur_rec.object_name || '"';
         END IF;
      EXCEPTION
         WHEN OTHERS THEN
            NULL;
      END;
   END LOOP;
END;
/

CREATE TABLE customers (
    customer_id NUMBER(19) PRIMARY KEY,
    first_name VARCHAR2(100) NOT NULL,
    last_name VARCHAR2(100) NOT NULL,
    email VARCHAR2(255) NOT NULL UNIQUE,
    phone VARCHAR2(20),
    address VARCHAR2(500),
    city VARCHAR2(100),
    country VARCHAR2(100),
    postal_code VARCHAR2(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

CREATE TABLE products (
    product_id NUMBER(19) PRIMARY KEY,
    name VARCHAR2(255) NOT NULL,
    description VARCHAR2(2000),
    sku VARCHAR2(50) NOT NULL UNIQUE,
    price NUMBER(10,2) NOT NULL CHECK (price >= 0),
    category VARCHAR2(100),
    stock_quantity NUMBER(10) NOT NULL CHECK (stock_quantity >= 0),
    image_url VARCHAR2(500),
    active NUMBER(1) DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

CREATE TABLE orders (
    order_id NUMBER(19) PRIMARY KEY,
    order_number VARCHAR2(50) NOT NULL UNIQUE,
    customer_id NUMBER(19) NOT NULL,
    total_amount NUMBER(10,2) NOT NULL CHECK (total_amount >= 0),
    status VARCHAR2(20) DEFAULT 'PENDING' NOT NULL CHECK (status IN ('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    shipping_address VARCHAR2(500),
    shipping_city VARCHAR2(100),
    shipping_country VARCHAR2(100),
    shipping_postal_code VARCHAR2(20),
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    shipped_date TIMESTAMP,
    delivered_date TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    order_item_id NUMBER(19) PRIMARY KEY,
    order_id NUMBER(19) NOT NULL,
    product_id NUMBER(19) NOT NULL,
    quantity NUMBER(10) NOT NULL CHECK (quantity > 0),
    unit_price NUMBER(10,2) NOT NULL CHECK (unit_price >= 0),
    subtotal NUMBER(10,2) NOT NULL CHECK (subtotal >= 0),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_order_items_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE payments (
    payment_id NUMBER(19) PRIMARY KEY,
    order_id NUMBER(19) NOT NULL UNIQUE,
    payment_method VARCHAR2(50) NOT NULL,
    amount NUMBER(10,2) NOT NULL CHECK (amount >= 0),
    status VARCHAR2(20) DEFAULT 'PENDING' NOT NULL CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED')),
    transaction_id VARCHAR2(100) UNIQUE,
    card_last_four VARCHAR2(4),
    payment_date TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(order_id)
);

CREATE TABLE notifications (
    notification_id NUMBER(19) PRIMARY KEY,
    customer_id NUMBER(19) NOT NULL,
    order_id NUMBER(19),
    type VARCHAR2(50) NOT NULL,
    recipient VARCHAR2(255) NOT NULL,
    subject VARCHAR2(255),
    message VARCHAR2(2000),
    status VARCHAR2(20) DEFAULT 'PENDING' NOT NULL CHECK (status IN ('PENDING', 'SENT', 'FAILED')),
    sent_at TIMESTAMP,
    error_message VARCHAR2(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_notifications_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE SEQUENCE CUSTOMER_SEQ START WITH 100 INCREMENT BY 1;
CREATE SEQUENCE PRODUCT_SEQ START WITH 100 INCREMENT BY 1;
CREATE SEQUENCE ORDER_SEQ START WITH 100 INCREMENT BY 1;
CREATE SEQUENCE ORDER_ITEM_SEQ START WITH 100 INCREMENT BY 1;
CREATE SEQUENCE PAYMENT_SEQ START WITH 100 INCREMENT BY 1;
CREATE SEQUENCE NOTIFICATION_SEQ START WITH 100 INCREMENT BY 1;

CREATE INDEX idx_customers_email ON customers(email);
CREATE INDEX idx_products_sku ON products(sku);
CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_orders_customer ON orders(customer_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_number ON orders(order_number);
CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_items_product ON order_items(product_id);
CREATE INDEX idx_payments_order ON payments(order_id);
CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_notifications_customer ON notifications(customer_id);
CREATE INDEX idx_notifications_status ON notifications(status);

-- =====================================================
-- Sample data
-- =====================================================
INSERT INTO customers (customer_id, first_name, last_name, email, phone, address, city, country, postal_code, created_at)
VALUES (1, 'John', 'Doe', 'john.doe@email.com', '+1-555-0101', '123 Main St', 'New York', 'USA', '10001', CURRENT_TIMESTAMP);

INSERT INTO customers (customer_id, first_name, last_name, email, phone, address, city, country, postal_code, created_at)
VALUES (2, 'Jane', 'Smith', 'jane.smith@email.com', '+1-555-0102', '456 Oak Ave', 'Los Angeles', 'USA', '90001', CURRENT_TIMESTAMP);

INSERT INTO customers (customer_id, first_name, last_name, email, phone, address, city, country, postal_code, created_at)
VALUES (3, 'Bob', 'Johnson', 'bob.johnson@email.com', '+1-555-0103', '789 Pine Rd', 'Chicago', 'USA', '60601', CURRENT_TIMESTAMP);

INSERT INTO products (product_id, name, description, sku, price, category, stock_quantity, active, created_at)
VALUES (1, 'Laptop Pro 15', 'High-performance laptop with 15-inch display', 'LAP-001', 1299.99, 'Electronics', 50, 1, CURRENT_TIMESTAMP);

INSERT INTO products (product_id, name, description, sku, price, category, stock_quantity, active, created_at)
VALUES (2, 'Wireless Mouse', 'Ergonomic wireless mouse with USB receiver', 'MOU-001', 29.99, 'Accessories', 200, 1, CURRENT_TIMESTAMP);

INSERT INTO products (product_id, name, description, sku, price, category, stock_quantity, active, created_at)
VALUES (3, 'USB-C Cable', '6ft USB-C charging cable', 'CAB-001', 19.99, 'Accessories', 500, 1, CURRENT_TIMESTAMP);

INSERT INTO products (product_id, name, description, sku, price, category, stock_quantity, active, created_at)
VALUES (4, 'Mechanical Keyboard', 'RGB mechanical gaming keyboard', 'KEY-001', 149.99, 'Accessories', 75, 1, CURRENT_TIMESTAMP);

INSERT INTO products (product_id, name, description, sku, price, category, stock_quantity, active, created_at)
VALUES (5, 'External SSD 1TB', 'Portable external SSD with 1TB storage', 'SSD-001', 199.99, 'Storage', 100, 1, CURRENT_TIMESTAMP);

COMMIT;

-- Display summary
SELECT 'Database initialization complete!' AS status FROM dual;
SELECT COUNT(*) AS customer_count FROM customers;
SELECT COUNT(*) AS product_count FROM products;
