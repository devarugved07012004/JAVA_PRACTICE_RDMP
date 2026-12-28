\set ON_ERROR_STOP on

\echo '=== DAY 02: RELATIONAL CONCEPTS PRACTICAL ==='

\echo 'This script only changes schema day02_practice inside learn_sql.'

-- Recreate the practice schema.
-- WARNING: Existing data in day02_practice will be deleted.
DROP SCHEMA IF EXISTS day02_practice CASCADE;
CREATE SCHEMA day02_practice;

\echo '1. Create entities and their primary keys'

CREATE TABLE day02_practice.customers (
    customer_id INTEGER PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE day02_practice.products (
    product_id INTEGER PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL
);

CREATE TABLE day02_practice.addresses (
    address_id INTEGER PRIMARY KEY,
    customer_id INTEGER NOT NULL
        REFERENCES day02_practice.customers(customer_id),
    city VARCHAR(100) NOT NULL
);

CREATE TABLE day02_practice.orders (
    order_id INTEGER PRIMARY KEY,
    customer_id INTEGER NOT NULL
        REFERENCES day02_practice.customers(customer_id)
);

CREATE TABLE day02_practice.order_items (
    order_item_id INTEGER PRIMARY KEY,
    order_id INTEGER NOT NULL
        REFERENCES day02_practice.orders(order_id),
    product_id INTEGER NOT NULL
        REFERENCES day02_practice.products(product_id),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    UNIQUE (order_id, product_id)
);

\echo '2. Insert sample data'

INSERT INTO day02_practice.customers
VALUES
    (1, 'Rugved', 'rugved@example.com'),
    (2, 'Rahul', 'rahul@example.com');

INSERT INTO day02_practice.products
VALUES
    (1, 'Laptop'),
    (2, 'Mouse'),
    (3, 'Keyboard');

INSERT INTO day02_practice.addresses
VALUES
    (1, 1, 'Hyderabad'),
    (2, 1, 'Pune'),
    (3, 2, 'Delhi');

INSERT INTO day02_practice.orders
VALUES
    (101, 1),
    (102, 2);

INSERT INTO day02_practice.order_items
VALUES
    (1, 101, 1, 1),
    (2, 101, 2, 2),
    (3, 102, 3, 1),
    (4, 102, 2, 1);

\echo '3. Inspect tables and constraints'

\dt day02_practice.*
\d day02_practice.order_items

\echo '4. Show one-to-many: customer to orders'

SELECT c.customer_name, o.order_id
FROM day02_practice.customers c
JOIN day02_practice.orders o
    ON o.customer_id = c.customer_id
ORDER BY o.order_id;

\echo '5. Show many-to-many through order_items'

SELECT o.order_id, p.product_name, oi.quantity
FROM day02_practice.order_items oi
JOIN day02_practice.orders o
    ON o.order_id = oi.order_id
JOIN day02_practice.products p
    ON p.product_id = oi.product_id
ORDER BY o.order_id, p.product_name;

\echo '6. Show one-to-many: customer to addresses'

SELECT c.customer_name, a.city
FROM day02_practice.customers c
JOIN day02_practice.addresses a
    ON a.customer_id = c.customer_id
ORDER BY c.customer_name, a.city;

\echo '7. Demonstrate a foreign-key violation safely'

DO $$
BEGIN
    BEGIN
        INSERT INTO day02_practice.orders
        VALUES (103, 999);

    EXCEPTION WHEN foreign_key_violation THEN
        RAISE NOTICE
            'Expected FK violation: customer 999 does not exist';
    END;
END
$$;

\echo '8. Demonstrate a duplicate primary key safely'

DO $$
BEGIN
    BEGIN
        INSERT INTO day02_practice.products
        VALUES (1, 'Duplicate laptop');

    EXCEPTION WHEN unique_violation THEN
        RAISE NOTICE
            'Expected PK/unique violation: product 1 already exists';
    END;
END
$$;

\echo '9. Verify row counts'

SELECT 'customers' AS entity, COUNT(*) AS records
FROM day02_practice.customers

UNION ALL

SELECT 'products', COUNT(*)
FROM day02_practice.products

UNION ALL

SELECT 'orders', COUNT(*)
FROM day02_practice.orders

UNION ALL

SELECT 'order_items', COUNT(*)
FROM day02_practice.order_items

UNION ALL

SELECT 'addresses', COUNT(*)
FROM day02_practice.addresses;

\echo '=== DAY 02 COMPLETE ==='