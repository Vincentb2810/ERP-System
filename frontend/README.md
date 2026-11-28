# Frontend

Weboberfläche des Mini-ERP: reines HTML, CSS und JavaScript, ohne Framework und
ohne Build-Schritt. Das Backend liefert die Seiten aus, gestartet wird also
immer über das Backend (siehe [README](../README.md#schnellstart)). Im Profil
`demo` werden Änderungen an den Dateien hier ohne Neustart sichtbar.

## Seiten

| Datei | Inhalt | Nötiges Recht |
| --- | --- | --- |
| `login.html` | Anmeldung mit Demo-Zugängen | – |
| `index.html` | Dashboard mit Kennzahlen und Diagrammen | angemeldet |
| `kunden.html`, `kunde-detail.html` | Kunden mit Umsatz, Aufträgen, Rechnungen | `CUSTOMER_READ` |
| `produkte.html` | Produkte mit Lagerbestand | `PRODUCT_READ` |
| `auftraege.html` | Aufträge, per Klick mit Positionen | `ORDER_READ` |
| `rechnungen.html` | Rechnungen mit offenem Betrag und Status | `INVOICE_READ` |
| `benutzer.html` | Benutzer und Rollen | `USER_MANAGE` |
| `error.html` | Server nicht erreichbar | – |
| `error/404.html` | Seite nicht gefunden (von Spring Boot ausgeliefert) | – |

## Aufbau

- `js/api.js`: Zugriff auf die REST-API inkl. CSRF-Token
- `js/shell.js`: Anmeldeprüfung, Sidebar je nach Rechten, Einstellungen
- `js/app.js`: Escaping, Status-Badges, Datums- und Betragsformat
- `js/i18n.js`, `js/locales-de.js`, `js/locales-en.js`: Deutsch/Englisch
- `js/theme.js`, `css/theme.css`: Hell/Dunkel, Akzentfarbe
- `js/currency.js`: Anzeige in EUR, USD oder GBP (feste Demo-Kurse)
- `js/charts.js`: SVG-Diagramme ohne externe Bibliothek
