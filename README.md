# Mini-ERP · Order-to-Cash

Ein kleines ERP-System für den Order-to-Cash-Prozess: Kunden, Produkte mit
Lagerbestand, Aufträge, Rechnungen und Zahlungen, abgesichert durch Rollen und
Rechte. Entstanden als Nebenprojekt im Zweierteam neben dem Studium der
Wirtschaftsinformatik (B. Sc.).

![Dashboard](docs/images/dashboard.png)

**Tech-Stack:** Java 21 · Spring Boot 4 · Spring Security · Spring Data JPA ·
PostgreSQL · Flyway · HTML/CSS/JavaScript ohne Framework · JUnit · GitHub Actions

## Was die Anwendung kann

- **Anmeldung mit Session** und vier Rollen: Administration, Vertrieb,
  Buchhaltung, Lager. Jede Rolle sieht nur die Bereiche, für die sie Rechte hat,
  und die API prüft dieselben Rechte serverseitig.
- **Dashboard** mit offenen Aufträgen, Umsatzverlauf, offenen Forderungen und
  Lagerwarnungen, berechnet aus den echten Daten.
- **Kunden** mit Umsatz, Aufträgen und Rechnungen.
- **Produkte & Lager** mit Bestandsstatus (auf Lager, knapp, ausverkauft).
- **Aufträge** mit Positionen und Preis-Snapshot zum Bestellzeitpunkt.
- **Rechnungen** mit offenem Betrag; der Status (offen, teilweise bezahlt,
  bezahlt, überfällig) wird aus Zahlungen und Fälligkeit berechnet, nicht
  gespeichert.
- Deutsch/Englisch, heller und dunkler Modus.

| Aufträge mit Positionen | Rechnungen |
| --- | --- |
| ![Aufträge](docs/images/auftraege.png) | ![Rechnungen](docs/images/rechnungen.png) |

| Dashboard der Rolle Lager | Englisch, dunkler Modus |
| --- | --- |
| ![Dashboard Lager](docs/images/dashboard-lager.png) | ![Dashboard dunkel](docs/images/dashboard-dark-en.png) |

## Schnellstart

Voraussetzung: Java 21. Das Backend liefert auch das Frontend aus.

**Variante A, ohne Docker** (eingebettete PostgreSQL, Daten gehen beim Beenden verloren):

```bash
cd backend
./mvnw spring-boot:test-run
```

**Variante B, mit Docker** (PostgreSQL bleibt erhalten):

```bash
docker compose up -d          # PostgreSQL auf localhost:5433
cd backend
./mvnw spring-boot:run
```

Danach <http://localhost:8080> öffnen.

### Demo-Zugänge

Passwort für alle: `Test1234!` (auf der Anmeldeseite per Klick ausfüllbar)

| Rolle | E-Mail | Sieht |
| --- | --- | --- |
| Administration | `lena.hoffmann@erp.local` | alles inkl. Benutzer |
| Vertrieb | `mara.schulz@erp.local` | Kunden, Produkte, Aufträge, Rechnungen |
| Buchhaltung | `sophie.wagner@erp.local` | Kunden, Aufträge, Rechnungen |
| Lager | `felix.braun@erp.local` | Produkte, Aufträge |

Die Demo-Daten (8 Kunden, 10 Produkte, 12 Aufträge, 6 Rechnungen) werden nur im
Standardprofil `demo` geladen, siehe [Architektur](docs/architektur.md).

## API

Alle Endpoints außer Login liefern ohne Session `401` und ohne passendes Recht `403`.

| Methode | Pfad | Recht |
| --- | --- | --- |
| `POST` | `/api/auth/login` (Formular: `email`, `password`) | – |
| `POST` | `/api/auth/logout` | angemeldet |
| `GET` | `/api/auth/me` | angemeldet |
| `GET` | `/api/dashboard` | angemeldet, Inhalt je nach Rechten |
| `GET` | `/api/customers`, `/api/customers/{id}` | `CUSTOMER_READ` |
| `GET` | `/api/customers/{id}/orders` | `CUSTOMER_READ` + `ORDER_READ` |
| `GET` | `/api/customers/{id}/invoices` | `CUSTOMER_READ` + `INVOICE_READ` |
| `GET` | `/api/products` | `PRODUCT_READ` |
| `GET` | `/api/orders`, `/api/orders/{id}` | `ORDER_READ` |
| `GET` | `/api/invoices` | `INVOICE_READ` |
| `GET` | `/api/users` | `USER_MANAGE` |

POST-Anfragen brauchen das CSRF-Token aus dem Cookie `XSRF-TOKEN` als Header
`X-XSRF-TOKEN`.

## Tests

```bash
cd backend
./mvnw verify
```

Die Integrationstests laufen gegen eine eingebettete PostgreSQL, Docker ist
nicht nötig. Geprüft werden unter anderem Login, CSRF, 401/403 je Rolle und der
berechnete Rechnungsstatus.

## Projektstruktur

```
backend/    Spring-Boot-Anwendung (REST-API, Security, Flyway-Migrationen, Tests)
frontend/   Weboberfläche, wird vom Backend unter / ausgeliefert
docs/       Architektur und ER-Modell
```

Mehr dazu: [Architektur](docs/architektur.md) · [ER-Modell](docs/er-modell.md) ·
[Backend](backend/README.md) · [Frontend](frontend/README.md)

## Team

Vincent und Ozan. Backend und Frontend haben wir überwiegend getrennt
bearbeitet und uns gegenseitig geholfen.

## Lizenz

[MIT](LICENSE)
