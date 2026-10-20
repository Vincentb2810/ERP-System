-- ERP System fuer Order-to-Cash
-- Uebersetzt aus dem ERM siehe Teams
--Zu klärende Fragen. Was für Produkte kommen in die Datenbank.
--Quantity ist die Frage ob wir dort nicht das Limit sprengen wenn wir die Anzahl nicht cappen. Im Hinblick auf die DB dann
--Was für Rollen willst du haben für den Zugang. (Wahrscheinlich Admin, User, Großkunde, etc.?)
--"Überlegung bei Customer nicht vielleicht Geburtsdatum einbauen, könnte man später vielleicht mal testen ob man so nicht eine autmatische benachrichtigung rein bekommt yk."
-- Rollen und Rechte
CREATE TABLE role (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE -- <----Warum Unique?
);
CREATE TABLE permission (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE -- <----Warum Unique?
);
-- n:m Role <-> Permission
CREATE TABLE role_permission (
    role_id BIGINT NOT NULL REFERENCES role (id),
    permission_id BIGINT NOT NULL REFERENCES permission (id),
    PRIMARY KEY (role_id, permission_id)
);
-- "user" in PostgreSQL schon "reserviert" deswegen app_user
CREATE TABLE app_user (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    -- gehasht speichern (BCrypt), nie im Klartext <-- Wie genau funktioniert das? | Doku ist nicht beschrieben. Könntest du das dort bisschen genauer erklären!
    name VARCHAR(255) NOT NULL,
    role_id BIGINT NOT NULL REFERENCES role (id)
);
-- Stammdaten
CREATE TABLE customer (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    billing_address VARCHAR(500) NOT NULL
);
CREATE TABLE product (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    article_number VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    net_price NUMERIC(12, 2) NOT NULL CHECK (net_price >= 0)
);
-- 1:1 zu Product
CREATE TABLE stock (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id BIGINT NOT NULL UNIQUE REFERENCES product (id),
    quantity INT NOT NULL DEFAULT 0 CHECK (quantity >= 0)
);
-- Bestellung, Positionen
CREATE TABLE sales_order (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_date DATE NOT NULL DEFAULT CURRENT_DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (
        status IN (
            'DRAFT',
            'CONFIRMED',
            'SHIPPED',
            'INVOICED',
            'PAID',
            'CANCELLED'
        )
    ),
    total_amount NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (total_amount >= 0),
    customer_id BIGINT NOT NULL REFERENCES customer (id),
    user_id BIGINT NOT NULL REFERENCES app_user (id)
);
CREATE TABLE order_position (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sales_order_id BIGINT NOT NULL REFERENCES sales_order (id),
    product_id BIGINT NOT NULL REFERENCES product (id),
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(12, 2) NOT NULL CHECK (unit_price >= 0),
    -- Preis-Snapshot zum Bestellzeitpunkt
    UNIQUE (sales_order_id, product_id)
);
-- Rechnung, Zahlung
-- 1:1 zu Sales_Order (UNIQUE damit keine doppelte Rechnungen vorkommen)
CREATE TABLE invoice (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    invoice_number VARCHAR(30) NOT NULL UNIQUE,
    invoice_date DATE NOT NULL DEFAULT CURRENT_DATE,
    due_date DATE NOT NULL,
    amount NUMERIC(12, 2) NOT NULL CHECK (amount >= 0),
    sales_order_id BIGINT NOT NULL UNIQUE REFERENCES sales_order (id),
    CHECK (due_date >= invoice_date)
);
CREATE TABLE payment (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    amount NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    payment_date DATE NOT NULL DEFAULT CURRENT_DATE,
    payment_method VARCHAR(20) NOT NULL CHECK (
        payment_method IN ('BANK_TRANSFER', 'CARD', 'CASH')
    ),
    invoice_id BIGINT NOT NULL REFERENCES invoice (id)
);
-- Indizes auf Fremdschlüssel (Bei PostgreSQL nicht automatisch angelegt)
-- ---------------------------------------------------------
CREATE INDEX idx_app_user_role ON app_user (role_id);
CREATE INDEX idx_sales_order_customer ON sales_order (customer_id);
CREATE INDEX idx_sales_order_user ON sales_order (user_id);
CREATE INDEX idx_sales_order_status ON sales_order (status);
CREATE INDEX idx_order_position_order ON order_position (sales_order_id);
CREATE INDEX idx_order_position_prod ON order_position (product_id);
CREATE INDEX idx_payment_invoice ON payment (invoice_id);