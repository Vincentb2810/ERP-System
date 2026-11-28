# Architektur

```mermaid
flowchart LR
    Browser["Browser<br/>HTML/CSS/JS ohne Framework"]
    subgraph Backend["Spring Boot (Port 8080)"]
        Static["Statische Seiten<br/>aus frontend/"]
        Security["Spring Security<br/>Session-Login, CSRF, @PreAuthorize"]
        API["REST-Controller<br/>/api/..."]
        Services["Services<br/>Kennzahlen, Rechnungsstatus"]
        Repos["Spring Data JPA"]
    end
    DB[("PostgreSQL<br/>Flyway-Migrationen")]

    Browser -- "GET /*.html" --> Static
    Browser -- "fetch /api/... + Session-Cookie" --> Security --> API --> Services --> Repos --> DB
```

## Backend

Java 21, Spring Boot 4, Maven. Pakete nach Fachbereich:

| Paket | Inhalt |
| --- | --- |
| `security` | Login/Logout (Spring-Formlogin mit JSON-Antwort), `/api/auth/me`, Laden der Rechte |
| `kunde` | Kunden mit Umsatz und Anzahl Aufträge/Rechnungen |
| `bestellung` | Aufträge und Positionen |
| `lager` | Produkte mit Lagerbestand und Bestandsstatus |
| `rechnung` | Rechnungen, Zahlungen, berechneter Rechnungsstatus |
| `benutzer` | Benutzer, Rollen, Rechte |
| `dashboard` | Kennzahlen für die Startseite, je nach Rechten des Benutzers |

Die API ist bewusst nur lesend: Das Projekt zeigt den Order-to-Cash-Prozess
mit sauberer Rechteprüfung, nicht die Pflege der Daten.

### Sicherheit

- **Passwörter** liegen nur als BCrypt-Hash in der Datenbank.
- **Login** über `POST /api/auth/login` (Formularfelder `email`, `password`).
  Spring Security vergibt dabei eine neue Session-ID (Schutz vor Session
  Fixation). Falsche Zugangsdaten liefern immer dieselbe Meldung.
- **CSRF:** Spring legt ein Token im Cookie `XSRF-TOKEN` ab, das Frontend
  schickt es bei jedem POST als Header `X-XSRF-TOKEN` zurück.
- **Rechte:** Jeder Endpoint prüft das nötige Recht mit `@PreAuthorize`, z. B.
  `hasAuthority('INVOICE_READ')`. Ohne Session antwortet die API mit 401, ohne
  Recht mit 403.
- **Gleicher Origin:** Das Backend liefert auch das Frontend aus, daher ist
  keine CORS-Freigabe nötig.
- **SQL:** Nur Spring-Data-Methoden und JPQL mit Parametern, kein
  zusammengesetztes SQL.
- **XSS:** Das Frontend escaped alle Daten aus der API, bevor sie per
  `innerHTML` eingesetzt werden.

### Datenbank und Profile

- `db/migration/V1__init.sql`: Schema, läuft immer.
- `db/demo/V2__demo_data.sql`: Demo-Daten, nur im Profil `demo`. Das ist das
  Standardprofil beim lokalen Start. Mit einem anderen Profil (z. B.
  `SPRING_PROFILES_ACTIVE=prod`) bleibt die Datenbank leer.
- Hibernate validiert beim Start nur (`ddl-auto=validate`), Änderungen am
  Schema kommen als neue Migration `V3__...sql`.

## Frontend

Reines HTML, CSS und JavaScript ohne Build-Schritt. Jede Seite ist eine eigene
HTML-Datei und bindet dieselben Module ein:

| Datei | Aufgabe |
| --- | --- |
| `js/api.js` | `fetch`-Wrapper: CSRF-Token, 401 → Anmeldung, Netzwerkfehler → Fehlerseite |
| `js/shell.js` | Prüft die Session über `/api/auth/me`, baut Sidebar und Einstellungen; Menüpunkte nur mit passendem Recht |
| `js/app.js` | Escaping, Status-Badges, Datums- und Betragsformat |
| `js/i18n.js`, `js/locales-*.js` | Deutsch/Englisch über `data-i18n`-Attribute |
| `js/theme.js`, `css/theme.css` | Hell/Dunkel und Akzentfarbe über CSS-Variablen |
| `js/currency.js` | Anzeige in EUR, USD oder GBP (feste Demo-Kurse) |
| `js/charts.js` | SVG-Diagramme ohne externe Bibliothek |

## Tests

`./mvnw verify` startet eine eingebettete PostgreSQL (zonky embedded-postgres),
spielt Schema und Demo-Daten ein und testet über MockMvc:

- Login, falsches Passwort, Login ohne CSRF-Token, Logout
- 401 ohne Session, 403 bei fehlendem Recht je Rolle
- Kundenumsatz ohne stornierte Aufträge, Auftragspositionen
- Rechnungsstatus mit festem Stichtag, Dashboard je nach Rolle

Dazu Unit-Tests für Rechnungs- und Bestandsstatus. Docker wird für die Tests
nicht gebraucht; GitHub Actions führt dieselben Tests bei jedem Push aus.
