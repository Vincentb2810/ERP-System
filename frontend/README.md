# Frontend

Weboberfläche des Mini-ERP. Reines HTML/CSS/JavaScript, ohne Framework,
ohne npm und ohne Build-Schritt.

## Starten

```bash
cd frontend
python3 -m http.server 8000
```

Danach `http://localhost:8000/login.html` öffnen. Die Seiten lassen sich auch
direkt per Doppelklick (`file://`) öffnen; nur die Verbindungsfehlerseite
braucht echte Backend-Aufrufe.

## Login (Demo)

Der Login prüft aktuell noch nicht gegen das Backend: Jede vollständig
ausgefüllte Kombination aus Firma, E-Mail und Passwort wird akzeptiert. Der
Anmeldestatus liegt im `localStorage` des Browsers.

Mit der E-Mail `tutorial@testfirma.de` erscheint auf dem Dashboard zusätzlich
ein Tutorial-Hinweis.

## Seiten

| Datei               | Inhalt                                                    |
| ------------------- | --------------------------------------------------------- |
| `login.html`        | Anmeldung, Vorschau „Neue Firma registrieren“ (inaktiv)   |
| `index.html`        | Dashboard mit Kennzahlen, Diagrammen und Aktivitäten      |
| `kunden.html`       | Kundenliste mit Suche                                     |
| `kunde-detail.html` | Stammdaten, Aufträge und Rechnungen eines Kunden          |
| `produkte.html`     | Produkte und Lagerbestand                                 |
| `auftraege.html`    | Aufträge                                                  |
| `rechnungen.html`   | Rechnungen                                                |
| `projekte.html`     | Interne und externe Projekte                              |
| `benutzer.html`     | Benutzer und Rollen                                       |
| `error.html`        | Fehlerseite bei nicht erreichbarem Backend                |
| `404.html`          | Statische 404-Seite                                       |

## Aufbau

- `css/theme.css` – Farben, Abstände und Komponenten als CSS-Variablen,
  inkl. Dark Mode
- `js/shell.js` – Sidebar, Einstellungen und Login-Prüfung für alle Seiten
- `js/theme.js` – Hell/Dunkel und Akzentfarbe (gespeichert im `localStorage`)
- `js/i18n.js`, `js/locales-de.js`, `js/locales-en.js` – Sprachumschaltung
  DE/EN; Texte werden über `data-i18n`-Attribute gesetzt
- `js/currency.js` – Anzeige in EUR, USD oder GBP (feste Demo-Kurse)
- `js/charts.js` – SVG-Diagramme ohne externe Bibliothek
- `js/testdata.js` – Testdaten für alle Seiten, bis diese an die REST-API
  angebunden sind
- `js/api.js` – `fetch()`-Wrapper für das Backend (`http://localhost:8080/api`,
  über `window.ERP_API_BASE` änderbar); leitet bei Verbindungsproblemen auf
  `error.html` um

## Noch offen

- Anbindung aller Seiten an das Spring-Boot-Backend und echter Login
- Anlegen und Bearbeiten von Datensätzen (die „Neu“-Buttons sind bis dahin
  deaktiviert)
- Inhalt der Tutorial-Tour
