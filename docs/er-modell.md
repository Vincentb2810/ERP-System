# ER-Modell

Das Schema entsteht ausschließlich aus der Flyway-Migration
[`V1__init.sql`](../backend/src/main/resources/db/migration/V1__init.sql).

```mermaid
erDiagram
    role ||--o{ role_permission : hat
    permission ||--o{ role_permission : "gehört zu"
    role ||--o{ app_user : "ist Rolle von"
    customer ||--o{ sales_order : bestellt
    app_user ||--o{ sales_order : "legt an"
    sales_order ||--|{ order_position : enthält
    product ||--o{ order_position : "wird bestellt in"
    product ||--|| stock : "hat Bestand"
    sales_order ||--o| invoice : "wird berechnet mit"
    invoice ||--o{ payment : "wird bezahlt durch"

    role {
        bigint id PK
        varchar name UK
    }
    permission {
        bigint id PK
        varchar name UK
    }
    role_permission {
        bigint role_id PK, FK
        bigint permission_id PK, FK
    }
    app_user {
        bigint id PK
        varchar email UK
        varchar password "BCrypt-Hash"
        varchar name
        bigint role_id FK
    }
    customer {
        bigint id PK
        varchar name
        varchar email UK
        varchar billing_address
    }
    product {
        bigint id PK
        varchar article_number UK
        varchar name
        numeric net_price
    }
    stock {
        bigint id PK
        bigint product_id FK, UK
        int quantity
    }
    sales_order {
        bigint id PK
        date order_date
        varchar status "DRAFT … CANCELLED"
        numeric total_amount
        bigint customer_id FK
        bigint user_id FK
    }
    order_position {
        bigint id PK
        bigint sales_order_id FK
        bigint product_id FK
        int quantity
        numeric unit_price "Preis-Snapshot"
    }
    invoice {
        bigint id PK
        varchar invoice_number UK
        date invoice_date
        date due_date
        numeric amount
        bigint sales_order_id FK, UK
    }
    payment {
        bigint id PK
        numeric amount
        date payment_date
        varchar payment_method
        bigint invoice_id FK
    }
```

## Designentscheidungen

- **Rechnungsstatus ohne Spalte:** `invoice` speichert keinen Status. Das
  Backend berechnet ihn bei jeder Abfrage aus Betrag, Summe der Zahlungen und
  Fälligkeit (`OPEN`, `PARTIALLY_PAID`, `PAID`, `OVERDUE`). So kann der Status
  nie im Widerspruch zu den Zahlungen stehen.
- **Preis-Snapshot:** `order_position.unit_price` hält den Preis zum
  Bestellzeitpunkt fest, spätere Preisänderungen am Produkt ändern alte
  Aufträge nicht.
- **Eine Rechnung pro Auftrag:** `invoice.sales_order_id` ist `UNIQUE`.
- **Teilzahlungen:** Eine Rechnung kann beliebig viele Zahlungen haben.
- **Rechte als Daten:** Welche Rolle was darf, steht in `role_permission`,
  nicht im Code. Das Backend lädt die Rechte beim Login als Spring-Security-
  Authorities.
