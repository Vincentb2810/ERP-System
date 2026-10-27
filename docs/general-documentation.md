# Projekt-Doku — Allgemeine Dokumentation

Stand: 27.10.2026

Mini-ERP-System (Order-to-Cash) für das Uni-Nebenprojekt "Nebenprojekt-Uni".
Diese Doku fasst zusammen, was bisher an Frontend und Backend umgesetzt
wurde: Architektur, Entscheidungen, aktueller Stand, offene Punkte.

---

## 1. Überblick

- **Frontend:** reines HTML/CSS/JS, kein Build-Schritt, kein npm
- **Backend:** Java 21, Spring Boot 4.1.1, Maven
- **Datenbank:** PostgreSQL — lokal via Docker (Entwicklung) und Neon
  (Cloud)
- **Migrationen:** Flyway (`V1__init.sql` Schema, `V2__seed_data.sql`
  Testdaten)
- **Ziel:** Der komplette Order-to-Cash-Prozess (Kunde → Bestellung →
  Lager → Rechnung → Zahlung) läuft durchgängig über das System,
  abgesichert durch Rollen und Rechte.

---

## 2. Frontend

### 2.1 Tech-Stack & Grundprinzip

Bewusst ohne Framework und ohne Build-Tooling: jede Seite ist eine eigene
`.html`-Datei, die dieselben `js/*.js`- und `css/theme.css`-Dateien
einbindet.

```bash
cd frontend
python3 -m http.server 8123
```

(oder Dateien direkt per `file://` öffnen)

Seiten: `index.html` (Dashboard), `login.html`, `kunden.html`,
`kunde-detail.html`, `auftraege.html`, `produkte.html`, `rechnungen.html`,
`projekte.html`, `benutzer.html`, `error.html`, `404.html`.

### 2.2 Design-System & Theming

- Farben/Abstände als CSS-Custom-Properties in `css/theme.css`.
- Dark/Light-Mode über `[data-theme="dark"]` + `prefers-color-scheme`.
- Charts (SVG) nutzen dieselben CSS-Variablen → passen sich automatisch
  beim Theme-Wechsel an.

### 2.3 Mehrsprachigkeit (DE/EN)

- `js/locales-de.js` / `js/locales-en.js`: flache JS-Objekte
  (`window.I18N_DE` / `window.I18N_EN`) mit allen Texten.
- Markup nutzt `data-i18n` / `data-i18n-title` / `data-i18n-placeholder`
  als Schlüssel; `js/i18n.js` → `window.ErpI18n.applyTranslations(root)`
  ersetzt rekursiv alle `data-i18n*`-Attribute im übergebenen DOM-Baum.
- Sprachwechsel feuert Custom Event `erp:lang-changed`, auf das jede
  Seite reagiert (dynamische Inhalte neu übersetzen/labeln).

### 2.4 Währungsumrechnung

- Statische Demo-Wechselkurse, Formatierung über `Intl.NumberFormat`.
- Preis-Elemente: `class="currency" data-eur="<betrag>"`.
- `window.ErpApp.refreshCurrencyDisplays()` läuft bei Seitenaufbau und bei
  Währungswechsel (`erp:currency-changed`) über alle `.currency`-Elemente.

### 2.5 Login / Auth

- **Auf `main`:** weiterhin Fake-Login — beliebige Zugangsdaten werden
  akzeptiert, kein echter Server-Call. Zustand in `localStorage` unter
  `erp.auth`: `{ company, email, tutorial }`.
- **Auf `feature/backend-api-anbindung`:** echter Login gegen das Backend
  (`POST /api/auth/login`), Session-Cookie statt `localStorage`.
  `js/api.js` schickt jeden Request mit `credentials: "include"` und
  leitet bei `401` auf `login.html` um.
- Eigene 404/Verbindungsfehler-Seite für ungültige Routen bzw.
  nicht erreichbares Backend.

### 2.6 App-Shell: Sidebar & Layout

- Flexbox-Layout: `.app-shell` = Sidebar + `.main-col`.
- **Sidebar einklappbar:** `flex: 0 0 auto` + explizite `width`. Zustand
  (`erp.sidebar.collapsed`) in `localStorage` gemerkt. Eingeklappt werden
  Kurz-Kürzel (`.navlink-short`) statt voller Labels gezeigt, mit
  `title`/`aria-label` als Tooltip.
- **Inhalt immer volle Breite:** `.page-content`/`.content` nutzen
  `width: 100%; max-width: none`.
- Beim Ein-/Ausklappen und bei Resize feuern Events
  (`erp:sidebar-toggled`, debounced `resize`), auf die z. B. Charts
  reagieren (SVG-Breite kommt aus `container.clientWidth`).

### 2.7 Dashboard & Charts

- Eigene, abhängigkeitsfreie SVG-Chart-Bibliothek `js/charts.js`
  (`window.ErpCharts.renderBarChart` / `renderDonutChart`), baut SVG
  direkt über `document.createElementNS` — keine externe Chart-Lib.
- Dashboard (`index.html`): KPI-Reihe (responsives Grid), Umsatz-
  Balkendiagramm, Bestell-/Rechnungsstatus als Donuts, Aktivitäts-Tabelle,
  Widget-Picker zum Ein-/Ausblenden einzelner Blöcke.

### 2.8 Projekte-Sektion

- `projekte.html` + Nav-Eintrag "Projekte".
- Spalten: Name, Typ, Kunde, Team, Status.
- Nur **externe** Projekte mit Kunde sind klickbar → Sprung zur
  Kundendetailseite (`kunde-detail.html?id=...`); interne Projekte zeigen
  "—" bei Kunde, nicht klickbar.
- Status-Badges: `geplant`/`laufend` → neutral, `abgeschlossen` → success.

### 2.9 Kundendetailansicht & Firmenregistrierung (Preview)

- Detailseite pro Kunde (Stammdaten, zugehörige Bestellungen/Projekte).
- **Auf `feature/backend-api-anbindung`:** `kunden.html` und
  `kunde-detail.html` laden ihre Daten über `js/api.js` aus der echten
  API statt aus `js/testdata.js`.
- Vorschau-Flow "Neue Firma registrieren" — bisher reines Frontend-
  Preview, noch kein echter Backend-Call.

### 2.10 Fehlerseite

- Eigene 404/Verbindungsfehler-Seite.
- `js/api.js` → `ErpApi.goToConnectionError()` leitet bei Timeout
  (6 s) oder Server-Fehler (`5xx`) auf
  `error.html?reason=connection&from=<seite>` um.

---

## 3. Backend

### 3.1 Tech-Stack

- Spring Boot 4.1.1 (Parent-POM), Java 21, Maven (`./mvnw`)
- Spring Data JPA (Hibernate ORM), Spring Security, Spring Validation,
  Spring Web MVC
- PostgreSQL-Treiber (`org.postgresql:postgresql`), HikariCP
  (Connection-Pool, Default bei Spring Boot)
- Flyway (`spring-boot-starter-flyway` + `org.flywaydb:flyway-database-postgresql`)
- GitHub-Actions-CI für das Backend

### 3.2 Konfiguration: lokal vs. Cloud

Zwei Profile:

- **lokal** (`application.properties`): Postgres via Docker Compose,
  Port `5433`, `spring.jpa.hibernate.ddl-auto=validate` (Schema kommt
  ausschließlich aus Flyway-Migrationen, nicht aus Hibernate-Auto-DDL).

```bash
  docker compose up -d
  ./mvnw spring-boot:run
```

- **cloud** (`application-cloud.properties`): Neon-Connection-String
  (inkl. `sslmode=require&channel_binding=require`, wie von Neon
  gefordert).

```bash
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=cloud
```

Zugangsdaten liegen nur lokal in den `.properties`-Dateien und werden
**nicht** ins Repo gepusht wenn das ganze öffentlich gemacht wird.

### 3.3 Datenbankschema (Flyway `V1__init.sql`)

Abgeleitet aus dem ERM (siehe Teams). Tabellen:

- `role`, `permission`, `role_permission` (n:m) — Rollen/Rechte
- `app_user` (email unique, bcrypt-Passwort, FK auf `role`)
- `customer` (name, email unique, billing_address)
- `product` (article_number unique, name, net_price)
- `stock` (1:1 zu `product`, quantity)
- `sales_order` (status: DRAFT/CONFIRMED/SHIPPED/INVOICED/PAID/CANCELLED,
  FKs auf `customer` und `app_user`)
- `order_position` (Preis-Snapshot zum Bestellzeitpunkt, unique je
  Order+Produkt)
- `invoice` (1:1 zu `sales_order`, unique, **keine eigene status-Spalte**)
- `payment` (payment_method: BANK_TRANSFER/CARD/CASH, FK auf `invoice`)
- Indizes auf allen Fremdschlüsseln (Postgres legt die nicht automatisch an)

Offene Fragen aus den SQL-Kommentaren:
Produktkatalog-Umfang, ob `quantity` gecappt werden muss, ob bei
`customer` ein Geburtsdatum für automatische Benachrichtigungen sinnvoll
wäre. Die Rollenfrage ist durch `V2__seed_data.sql` vorerst beantwortet
(siehe 3.4).

### 3.4 Testdaten (Flyway `V2__seed_data.sql`, 23.10.2026)

Läuft nach `V1__init.sql`, kam über PR #1 (`feature/seed-data`) in `main`.
IDs werden explizit gesetzt (`OVERRIDING SYSTEM VALUE`), damit die
Referenzen lesbar bleiben; am Ende werden die Identity-Sequenzen per
`setval(...)` nachgezogen, sonst kracht der nächste INSERT aus der App mit
Duplicate Key.

- **Rollen:** `ADMIN`, `SALES`, `ACCOUNTING`, `WAREHOUSE`
- **Rechte:** je Bereich `*_READ`/`*_WRITE` (Customer, Product, Stock,
  Order, Invoice, Payment) + `USER_MANAGE` — 13 Stück
  - Admin darf alles
  - Vertrieb: Kunden und Bestellungen pflegen, Rest nur lesen
  - Buchhaltung: Rechnungen und Zahlungen
  - Lager: Produkte und Bestand
- **Benutzer:** 6 Test-User (2 Admins + je Fachrolle), alle mit
  `@erp.local`-Adressen
- **Kunden:** 8 fiktive Firmen mit `.example`-Domains
- **Produkte/Bestand:** 10 Artikel (`ART-1001` – `ART-1010`), Nettopreise
  in EUR; `ART-1010` bewusst ausverkauft, `ART-1008` knapp
- **Bestellungen:** 12 Stück, jeder Status kommt mindestens einmal vor;
  `total_amount` wird aus den Positionen berechnet
- **Rechnungen:** für alle INVOICED/PAID-Bestellungen (6 Stück,
  `RE-2026-0001` – `RE-2026-0006`), Betrag = Bestellsumme
- **Zahlungen:** komplett bezahlt, in Raten bezahlt, teilweise bezahlt,
  überfällig/unbezahlt und offen/noch nicht fällig — damit alle
  Rechnungszustände im Frontend testbar sind

Login für **alle** Test-User: Passwort `Test1234!` (BCrypt-Hash,
Kostenfaktor 10, kompatibel mit Spring Securitys `BCryptPasswordEncoder`).
Bezugsdatum der Testdaten: Oktober 2026.

### 3.5 Flyway-Setup — Stolpersteine & Fixes (21.10.2026)

Drei aufeinanderfolgende Probleme, bis die Migration gegen Neon lief:

1. **Flyway lief komplett stumm, kein Fehler, keine Logzeile.**
   Ursache: Spring Boot 4 hat die Auto-Configuration modularisiert
   ([spring.io – „Modularizing Spring Boot"](https://spring.io/blog/2025/10/28/modularizing-spring-boot/)).
   Nur `flyway-core`/`flyway-database-postgresql` auf dem Klassenpfad
   reicht seit Spring Boot 4 nicht mehr — es braucht zusätzlich den
   Starter `org.springframework.boot:spring-boot-starter-flyway`, sonst
   wird `FlywayAutoConfiguration` gar nicht erst als Kandidat betrachtet
   (bestätigt über den `--debug`-Conditions-Evaluation-Report: Flyway kam
   dort in keiner der beiden Listen vor).
2. **Nach Hinzufügen des Starters: `FlywayException: Unsupported
Database: PostgreSQL 18.6`.**
   Ursache: Spring Boot 4.1.1 pinnt Flyway per BOM auf Version 12.4.0 —
   die kennt PostgreSQL 18 (Neon läuft auf 18.6) noch nicht. Fix: Flyway-
   Version über die von Spring Boots BOM vorgesehene Property
   `flyway.version` auf `13.11.0` angehoben (aktuelle Flyway-Version,
   führt PostgreSQL 18 bereits als verifizierte Version).
3. **Danach weiterhin `Unsupported Database: PostgreSQL 18.6`, jetzt mit
   `flyway-core-13.11.0.jar` im Stacktrace.**
   Ursache: `spring-boot-starter-flyway` bringt zwar die Autoconfig-Glue
   und `flyway-core` mit, aber **nicht** das PostgreSQL-Dialektmodul
   `org.flywaydb:flyway-database-postgresql` — das muss weiterhin separat
   als Dependency angegeben werden (Flyway modularisiert die DB-Support-
   Module unabhängig von Spring Boot). Fix: `flyway-database-postgresql`
   wieder explizit in die `pom.xml` aufgenommen (ohne eigene `<version>`,
   zieht sich die 13.11.0 über die `flyway.version`-Property).

Ergebnis: Migration läuft, Tabellen aus `V1__init.sql` sind in Neon
sichtbar.

### 3.6 Aktueller Implementierungsstand (Packages)

**Auf `main`:** außer `BackendApplication.java` noch kein Java-Code —
Schema und Testdaten liegen nur als Flyway-Migrationen vor.

**Auf `feature/backend-api-anbindung` (26.10.2026, noch nicht gemergt):**

- `benutzer/` — `AppUser`, `Role`, `Permission` + Repositories
- `kunde/` — `Customer`, `CustomerRepository`, `CustomerController`,
  `CustomerResponse` (inkl. Umsatz, Anzahl Bestellungen/Rechnungen)
- `bestellung/` — `SalesOrder`, `OrderPosition`, `OrderStatus` (Enum mit
  denselben Werten wie die DB) + Repositories,
  `SalesOrderSummaryResponse`
- `lager/` — `Product`, `Stock` + Repositories
- `rechnung/` — `Invoice`, `Payment`, `PaymentMethod` + Repositories,
  `InvoiceSummaryResponse`; `InvoiceStatus.compute(...)` leitet den
  Rechnungsstatus ab: Summe Zahlungen ≥ Betrag → `PAID`, `due_date`
  überschritten → `OVERDUE`, sonst `OPEN`
- `security/` — `SecurityConfig`, `AuthController`,
  `CustomUserDetailsService`, `AuthExceptionHandler`

Endpunkte:

| Methode | Pfad                           | Beschreibung                                    |
| ------- | ------------------------------ | ----------------------------------------------- |
| `POST`  | `/api/auth/login`              | Login per E-Mail + Passwort, legt Session an    |
| `POST`  | `/api/auth/logout`             | Session invalidieren                            |
| `GET`   | `/api/auth/me`                 | aktuell eingeloggter User inkl. Rolle           |
| `GET`   | `/api/customers`               | alle Kunden                                     |
| `GET`   | `/api/customers/{id}`          | einzelner Kunde                                 |
| `GET`   | `/api/customers/{id}/orders`   | Bestellungen des Kunden                         |
| `GET`   | `/api/customers/{id}/invoices` | Rechnungen des Kunden inkl. abgeleitetem Status |

Security: `/api/auth/**` offen, alle anderen `/api/**` nur eingeloggt
(sonst `401`), Session-basiert, BCrypt. CORS erlaubt
`localhost:8000`, `127.0.0.1:8000` und `localhost:8123` mit Credentials.

---

## 4. Bekannte Lücken / Abstimmungsbedarf Frontend ↔ Backend

- `sales_order.status` im Frontend (offen/versand/abgeschlossen) vs. DB
  (DRAFT/CONFIRMED/SHIPPED/INVOICED/PAID/CANCELLED) — Werte passen noch
  nicht zusammen.
- `invoice` hat in der DB keine `status`-Spalte; das Frontend zeigt
  offen/bezahlt/überfällig an — auf `feature/backend-api-anbindung` über
  `InvoiceStatus` aus `payment` + `due_date` abgeleitet, auf `main` noch
  offen.
- `project`/Projekte existiert bisher nur im Frontend (Testdaten), noch
  keine Tabelle in der DB.
- Rollen/Rechte werden im Backend noch nicht ausgewertet — eingeloggt
  reicht aktuell für alle `/api/**`-Endpunkte.
- CSRF ist auf dem API-Branch deaktiviert — für die Session-Cookie-Lösung
  vor einem echten Deployment nochmal anschauen.
- Auf `feature/backend-api-anbindung` wurde eine `cookies.txt` (curl-
  Session-Cookie) mitcommittet — vor dem Merge entfernen und in
  `.gitignore` aufnehmen.
- Tutorial nach dem Login: Inhalt noch nicht festgelegt.

---

## 5. Git-Workflow & Commit-Historie

`main` bleibt stabil, Arbeit läuft auf Feature-Branches und kommt per Pull
Request rein:

- `feature/datenbank-anbindung` — am 21.10.2026 für die weitere DB-Arbeit
  angelegt, aktuell ohne zusätzliche Commits gegenüber `main`
- `feature/seed-data` — Testdaten, am 23.10.2026 über **PR #1** gemergt,
  Remote-Branch danach gelöscht
- `feature/backend-api-anbindung` — Entities, Security/Login,
  Kunden-Endpoint, Frontend-Anbindung; noch offen

```bash
git fetch --all --prune
git switch main
git pull --ff-only
```

Bisherige Commit-Historie (neueste zuerst):

| Commit    | Datum      | Beschreibung                                                                                                         |
| --------- | ---------- | -------------------------------------------------------------------------------------------------------------------- |
| `b7db859` | 26.10.2026 | Backend: Entities, Security/Login, Kunden-Endpoint; Frontend: echter Login, Kunden-Seite über API (Branch `feature/backend-api-anbindung`) |
| `5af4720` | 23.10.2026 | README überarbeitet und präziser gemacht (Idee, Tech, Aufteilung, Ziel, Projektstruktur)                             |
| `c075f0f` | 23.10.2026 | Merge PR #1 `feature/seed-data`                                                                                      |
| `1719fbe` | 23.10.2026 | Testdaten: `V2__seed_data.sql` mit Rollen, Rechten, Usern, Kunden, Produkten, Bestellungen, Rechnungen und Zahlungen |
| `8fc65bc` | 21.10.2026 | Doku: aktueller Projektstand und Verlauf                                                                             |
| `1e276e9` | 21.10.2026 | Datenbank-Konfiguration für Spring Boot + PostgreSQL-18-Support für Neon                                             |
| `175b0d3` | 21.10.2026 | Weitere Design-Anpassungen, neue Felder, Strukturanpassung                                                           |
| `fd71a43` | 21.10.2026 | Design-Anpassung ans Frontend: Farben, Sprache, Währung, Fehlerseite, Kundendetails                                  |
| `6a8341b` | 21.10.2026 | Erzeugung des Frontends (Design, CSS, HTML), Lauf über Maven + Docker Compose                                        |
| `37f4f47` | 20.10.2026 | Nachfragen zur Datenbankstruktur / Dateninhalt                                                                       |
| `25d1558` | 18.10.2026 | Flyway-Migration V1: Datenbankschema aus dem ERM                                                                     |
| `7891484` | 16.10.2026 | Typo-Fix                                                                                                             |
| `da42c41` | 16.10.2026 | Projektname eingefügt, Typo in README gefixt                                                                         |
| `e71a426` | 14.10.2026 | Thema festgelegt: Mini-ERP O2C, Grundgerüst Security/Flyway/Domain-Packages                                          |
| `c58babe` | 13.10.2026 | Aufbau Framework/Grundstruktur, Zielplan, Projekt-Richtlinien                                                        |
| `9d50f70` | 13.10.2026 | GitHub-Actions-CI für das Backend                                                                                    |
| `c083da6` | 13.10.2026 | DB-Konfiguration + Spring-Boot-Backend-Skelett für lokales Hosten                                                    |
| `25139cb` | 12.10.2026 | README-Anpassung: Plan & Struktur                                                                                    |
| `09e5ee2` | 12.10.2026 | Dokumentationsordner für Übersicht über Patches/Dateien angelegt                                                     |
| `de5b000` | 12.10.2026 | Struktur Frontend/Backend + jeweilige README                                                                         |
| `00aa9bf` | 12.10.2026 | Docker Compose für die Datenbank + SQL hinzugefügt                                                                   |
| `37a9935` | 12.10.2026 | Initial commit                                                                                                       |

---

## 6. Nächste Schritte

1. `cookies.txt` aus `feature/backend-api-anbindung` entfernen, dann den
   Branch per PR in `main` mergen.
2. Schema final abstimmen (Bestell-Status-Werte Frontend ↔ DB,
   Projekte-Tabelle).
3. Rollen/Rechte aus `role_permission` im Backend auswerten (z. B. pro
   Endpoint).
4. Weitere Endpunkte analog zu `/api/customers`: Bestellungen, Produkte/
   Lager, Rechnungen/Zahlungen — und die zugehörigen Frontend-Seiten von
   `js/testdata.js` auf `js/api.js` umstellen.
5. Tutorial-Inhalt festlegen.
6. Frontend/Backend-Schema-Abweichungen (Abschnitt 4) auflösen.
