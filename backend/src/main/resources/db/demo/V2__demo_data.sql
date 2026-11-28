-- Demo-Daten für das Mini-ERP (Order-to-Cash)
-- Werden nur im Profil "demo" geladen (Standard beim lokalen Start), siehe
-- application-demo.properties. In anderen Umgebungen bleibt die DB leer.
--
-- IDs werden explizit gesetzt (OVERRIDING SYSTEM VALUE), damit die Referenzen
-- lesbar bleiben. Am Ende werden die Identity-Sequenzen nachgezogen.
--
-- Login für ALLE Demo-Benutzer: Passwort "Test1234!"
-- (BCrypt-Hash, Kostenfaktor 10, kompatibel mit Spring Securitys BCryptPasswordEncoder)
-- Bezugsdatum der Daten: Oktober 2026.

-- Rollen
INSERT INTO role (id, name) OVERRIDING SYSTEM VALUE VALUES
    (1, 'ADMIN'),
    (2, 'SALES'),
    (3, 'ACCOUNTING'),
    (4, 'WAREHOUSE');

-- Rechte
INSERT INTO permission (id, name) OVERRIDING SYSTEM VALUE VALUES
    (1, 'USER_MANAGE'),
    (2, 'CUSTOMER_READ'),
    (3, 'CUSTOMER_WRITE'),
    (4, 'PRODUCT_READ'),
    (5, 'PRODUCT_WRITE'),
    (6, 'STOCK_READ'),
    (7, 'STOCK_WRITE'),
    (8, 'ORDER_READ'),
    (9, 'ORDER_WRITE'),
    (10, 'INVOICE_READ'),
    (11, 'INVOICE_WRITE'),
    (12, 'PAYMENT_READ'),
    (13, 'PAYMENT_WRITE');

-- Admin darf alles
INSERT INTO role_permission (role_id, permission_id)
SELECT 1, id FROM permission;

-- Vertrieb: Kunden und Bestellungen pflegen, Rest nur lesen
INSERT INTO role_permission (role_id, permission_id)
SELECT 2, id FROM permission
WHERE name IN ('CUSTOMER_READ', 'CUSTOMER_WRITE', 'PRODUCT_READ', 'STOCK_READ',
               'ORDER_READ', 'ORDER_WRITE', 'INVOICE_READ');

-- Buchhaltung: Rechnungen und Zahlungen
INSERT INTO role_permission (role_id, permission_id)
SELECT 3, id FROM permission
WHERE name IN ('CUSTOMER_READ', 'ORDER_READ', 'INVOICE_READ', 'INVOICE_WRITE',
               'PAYMENT_READ', 'PAYMENT_WRITE');

-- Lager: Produkte und Bestand
INSERT INTO role_permission (role_id, permission_id)
SELECT 4, id FROM permission
WHERE name IN ('PRODUCT_READ', 'PRODUCT_WRITE', 'STOCK_READ', 'STOCK_WRITE', 'ORDER_READ');

-- Benutzer (2 Admins + Fachanwender)
INSERT INTO app_user (id, email, password, name, role_id) OVERRIDING SYSTEM VALUE VALUES
    (1, 'lena.hoffmann@erp.local', '$2a$10$WR0CJ2sRoAYqZgBAnBXPaOFhD.PsZG/pfQmo29euafXkXqROulqce', 'Lena Hoffmann', 1),
    (2, 'jonas.becker@erp.local',  '$2a$10$WR0CJ2sRoAYqZgBAnBXPaOFhD.PsZG/pfQmo29euafXkXqROulqce', 'Jonas Becker',  1),
    (3, 'mara.schulz@erp.local',   '$2a$10$WR0CJ2sRoAYqZgBAnBXPaOFhD.PsZG/pfQmo29euafXkXqROulqce', 'Mara Schulz',   2),
    (4, 'tim.keller@erp.local',    '$2a$10$WR0CJ2sRoAYqZgBAnBXPaOFhD.PsZG/pfQmo29euafXkXqROulqce', 'Tim Keller',    2),
    (5, 'sophie.wagner@erp.local', '$2a$10$WR0CJ2sRoAYqZgBAnBXPaOFhD.PsZG/pfQmo29euafXkXqROulqce', 'Sophie Wagner', 3),
    (6, 'felix.braun@erp.local',   '$2a$10$WR0CJ2sRoAYqZgBAnBXPaOFhD.PsZG/pfQmo29euafXkXqROulqce', 'Felix Braun',   4);

-- Kunden (fiktiv, .example-Domains)
INSERT INTO customer (id, name, email, billing_address) OVERRIDING SYSTEM VALUE VALUES
    (1, 'Müller Bürobedarf GmbH',     'einkauf@mueller-buero.example',     'Hauptstraße 12, 10115 Berlin'),
    (2, 'Schneider & Söhne KG',       'buchhaltung@schneider-soehne.example', 'Industriestraße 5, 70173 Stuttgart'),
    (3, 'Fischer IT Solutions GmbH',  'office@fischer-it.example',         'Am Sandtorkai 3, 20457 Hamburg'),
    (4, 'Weber Handwerk e.K.',        'info@weber-handwerk.example',       'Lindenweg 8, 80331 München'),
    (5, 'Meyer Logistik AG',          'einkauf@meyer-logistik.example',    'Hafenallee 21, 28195 Bremen'),
    (6, 'Praxis Dr. Wagner',          'verwaltung@praxis-wagner.example',  'Marktplatz 1, 50667 Köln'),
    (7, 'Koch Gastronomie GmbH',      'rechnung@koch-gastro.example',      'Ringstraße 44, 60311 Frankfurt am Main'),
    (8, 'Bauer Bildungszentrum e.V.', 'kontakt@bauer-bildung.example',     'Schulstraße 9, 04109 Leipzig');

-- Produkte (Nettopreise in EUR)
INSERT INTO product (id, article_number, name, net_price) OVERRIDING SYSTEM VALUE VALUES
    (1,  'ART-1001', 'Business-Laptop 14"',               899.00),
    (2,  'ART-1002', 'Monitor 27" 4K',                    329.00),
    (3,  'ART-1003', 'USB-C Dockingstation',              149.90),
    (4,  'ART-1004', 'Tastatur kabellos',                  49.90),
    (5,  'ART-1005', 'Ergonomische Maus',                  34.90),
    (6,  'ART-1006', 'Headset mit Mikrofon',               79.00),
    (7,  'ART-1007', 'Ergonomischer Bürostuhl',           289.00),
    (8,  'ART-1008', 'Höhenverstellbarer Schreibtisch',   549.00),
    (9,  'ART-1009', 'Druckerpapier A4 (500 Blatt)',        5.49),
    (10, 'ART-1010', 'Farblaserdrucker',                  419.00);

-- Bestand (1:1 zu Produkt). ART-1010 bewusst ausverkauft, ART-1008 knapp.
INSERT INTO stock (id, product_id, quantity) OVERRIDING SYSTEM VALUE VALUES
    (1,  1,  25),
    (2,  2,  40),
    (3,  3,  30),
    (4,  4, 120),
    (5,  5, 150),
    (6,  6,  60),
    (7,  7,  12),
    (8,  8,   3),
    (9,  9, 800),
    (10, 10,  0);

-- Bestellungen: jeder Status kommt mindestens einmal vor.
-- total_amount wird unten aus den Positionen berechnet.
INSERT INTO sales_order (id, order_date, status, customer_id, user_id) OVERRIDING SYSTEM VALUE VALUES
    (1,  '2026-08-04', 'PAID',      1, 3),
    (2,  '2026-08-18', 'PAID',      2, 4),
    (3,  '2026-09-01', 'PAID',      3, 3),
    (4,  '2026-09-15', 'INVOICED',  5, 4), -- teilweise bezahlt
    (5,  '2026-09-10', 'INVOICED',  7, 3), -- ueberfaellig, unbezahlt
    (6,  '2026-10-14', 'INVOICED',  4, 4), -- offen, noch nicht faellig
    (7,  '2026-10-12', 'SHIPPED',   8, 3),
    (8,  '2026-10-19', 'SHIPPED',   1, 3),
    (9,  '2026-10-20', 'CONFIRMED', 6, 4),
    (10, '2026-10-21', 'CONFIRMED', 3, 1), -- vom Admin angelegt
    (11, '2026-10-22', 'DRAFT',     2, 4),
    (12, '2026-09-25', 'CANCELLED', 5, 3);

-- Positionen (unit_price = Preis-Snapshot zum Bestellzeitpunkt)
INSERT INTO order_position (sales_order_id, product_id, quantity, unit_price) VALUES
    (1,  1,   5, 899.00),
    (1,  2,   5, 329.00),
    (1,  4,   5,  49.90),
    (2,  9, 200,   5.29), -- alter Preis vor Preiserhoehung
    (2,  10,  2, 419.00),
    (3,  3,  10, 149.90),
    (3,  6,  10,  79.00),
    (4,  7,   6, 289.00),
    (4,  8,   6, 549.00),
    (5,  1,   2, 899.00),
    (5,  5,   2,  34.90),
    (6,  6,   4,  79.00),
    (7,  1,  12, 899.00),
    (7,  4,  12,  49.90),
    (7,  5,  12,  34.90),
    (8,  9, 100,   5.49),
    (9,  2,   2, 329.00),
    (9,  3,   2, 149.90),
    (10, 8,   3, 549.00),
    (11, 7,   1, 289.00),
    (12, 10,  1, 419.00);

-- Gesamtbetrag aus den Positionen ableiten, damit alles konsistent ist
UPDATE sales_order so
SET total_amount = p.total
FROM (
    SELECT sales_order_id, SUM(quantity * unit_price) AS total
    FROM order_position
    GROUP BY sales_order_id
) p
WHERE p.sales_order_id = so.id;

-- Rechnungen fuer alle INVOICED/PAID-Bestellungen (Betrag = Bestellsumme)
INSERT INTO invoice (id, invoice_number, invoice_date, due_date, amount, sales_order_id) OVERRIDING SYSTEM VALUE
SELECT v.id, v.invoice_number, v.invoice_date::DATE, v.due_date::DATE, so.total_amount, so.id
FROM (VALUES
    (1, 'RE-2026-0001', '2026-08-06', '2026-08-20', 1),
    (2, 'RE-2026-0002', '2026-08-20', '2026-09-03', 2),
    (3, 'RE-2026-0003', '2026-09-03', '2026-09-17', 3),
    (4, 'RE-2026-0004', '2026-09-12', '2026-09-26', 5),
    (5, 'RE-2026-0005', '2026-09-17', '2026-10-31', 4), -- Grosskunde, 6 Wochen Zahlungsziel
    (6, 'RE-2026-0006', '2026-10-16', '2026-10-30', 6)
) AS v (id, invoice_number, invoice_date, due_date, sales_order_id)
JOIN sales_order so ON so.id = v.sales_order_id;

-- Zahlungen
-- RE-0001: 6389.50 komplett per Ueberweisung
-- RE-0002: 1896.00 komplett per Karte
-- RE-0003: 2289.00 in zwei Raten (Ueberweisung + Bar)
-- RE-0005: 5028.00, davon erst 2000.00 bezahlt
-- RE-0004 und RE-0006: noch keine Zahlung
INSERT INTO payment (amount, payment_date, payment_method, invoice_id) VALUES
    (6389.50, '2026-08-15', 'BANK_TRANSFER', 1),
    (1896.00, '2026-08-20', 'CARD',          2),
    (1289.00, '2026-09-10', 'BANK_TRANSFER', 3),
    (1000.00, '2026-09-16', 'CASH',          3),
    (2000.00, '2026-10-01', 'BANK_TRANSFER', 5);

-- Identity-Sequenzen hinter die gesetzten IDs schieben,
-- sonst schlägt der nächste INSERT aus der App mit Duplicate Key fehl
SELECT setval(pg_get_serial_sequence('role', 'id'),           (SELECT MAX(id) FROM role));
SELECT setval(pg_get_serial_sequence('permission', 'id'),     (SELECT MAX(id) FROM permission));
SELECT setval(pg_get_serial_sequence('app_user', 'id'),       (SELECT MAX(id) FROM app_user));
SELECT setval(pg_get_serial_sequence('customer', 'id'),       (SELECT MAX(id) FROM customer));
SELECT setval(pg_get_serial_sequence('product', 'id'),        (SELECT MAX(id) FROM product));
SELECT setval(pg_get_serial_sequence('stock', 'id'),          (SELECT MAX(id) FROM stock));
SELECT setval(pg_get_serial_sequence('sales_order', 'id'),    (SELECT MAX(id) FROM sales_order));
SELECT setval(pg_get_serial_sequence('invoice', 'id'),        (SELECT MAX(id) FROM invoice));
