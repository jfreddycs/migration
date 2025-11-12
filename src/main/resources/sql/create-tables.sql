-- Create sequences first
CREATE SEQUENCE users_seq START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE products_seq START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE orders_seq START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE order_items_seq START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- Create users table
CREATE TABLE users (
                       id NUMBER DEFAULT users_seq.NEXTVAL PRIMARY KEY,
                       username VARCHAR2(50) NOT NULL UNIQUE,
                       email VARCHAR2(100) NOT NULL UNIQUE,
                       first_name VARCHAR2(50),
                       last_name VARCHAR2(50),
                       is_active NUMBER(1) DEFAULT 1,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create products table
CREATE TABLE products (
                          id NUMBER DEFAULT products_seq.NEXTVAL PRIMARY KEY,
                          name VARCHAR2(100) NOT NULL,
                          description CLOB,
                          price NUMBER(10,2),
                          sku VARCHAR2(50) UNIQUE NOT NULL,
                          category VARCHAR2(50),
                          stock_quantity NUMBER DEFAULT 0,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create orders table
CREATE TABLE orders (
                        id NUMBER DEFAULT orders_seq.NEXTVAL PRIMARY KEY,
                        order_number VARCHAR2(50) UNIQUE NOT NULL,
                        total_amount NUMBER(10,2),
                        status VARCHAR2(20) DEFAULT 'PENDING',
                        user_id NUMBER NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Create order_items table
CREATE TABLE order_items (
                             id NUMBER DEFAULT order_items_seq.NEXTVAL PRIMARY KEY,
                             order_id NUMBER NOT NULL,
                             product_id NUMBER NOT NULL,
                             quantity NUMBER NOT NULL,
                             unit_price NUMBER(10,2),
                             total_price NUMBER(10,2),
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id),
                             CONSTRAINT fk_order_items_product FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Create indexes for better performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_active ON users(is_active);
CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_sku ON products(sku);
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_order_number ON orders(order_number);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_order_items_product_id ON order_items(product_id);

-- Create triggers for updated_at
CREATE OR REPLACE TRIGGER users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW
BEGIN
:NEW.updated_at := CURRENT_TIMESTAMP;
END;
/

CREATE OR REPLACE TRIGGER products_updated_at
    BEFORE UPDATE ON products
    FOR EACH ROW
BEGIN
:NEW.updated_at := CURRENT_TIMESTAMP;
END;
/

CREATE OR REPLACE TRIGGER orders_updated_at
    BEFORE UPDATE ON orders
    FOR EACH ROW
BEGIN
:NEW.updated_at := CURRENT_TIMESTAMP;
END;
/

CREATE OR REPLACE TRIGGER order_items_updated_at
    BEFORE UPDATE ON order_items
    FOR EACH ROW
BEGIN
:NEW.updated_at := CURRENT_TIMESTAMP;
END;
/

COMMIT;