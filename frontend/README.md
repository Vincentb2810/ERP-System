# Nebenprojekt-Uni – Frontend (Phase 1: Design-Grundlage)

Diese Version ersetzt den Inhalt eures `frontend/`-Ordners. Sie baut auf dem
bisherigen reinen HTML/CSS/JS-Ansatz auf (kein npm, kein Build-Schritt).

## Design & Anordnung

Farben, Schrift und Seitenaufbau sind bewusst wieder an euer vorheriges
Frontend angelehnt (hell, Grau/Weiß, blauer Akzent, Systemschrift statt
Google-Font-Import) statt an einen neu erfundenen Look. Die Sidebar ist
wieder eine schlichte Liste aus Textlinks (kein Icon-Leisten-Umbau, kein
Einklappen), der Seitentitel steht wie vorher direkt im Content (`<h1>` +
Untertitel) statt in einer eigenen Kopfleiste. Unten in der Sidebar stehen
jetzt zusätzlich „Einstellungen“ und „Abmelden“ – neu ist nur, was sich
dahinter verbirgt (siehe unten), nicht die Optik selbst.

## Was neu ist (Funktion, nicht Optik)

- **Theme-System** (`css/theme.css`, `js/theme.js`): Dark/Light-Umschalter
  über „Einstellungen“ in der Sidebar, dazu Live-Anpassung der Akzentfarbe
  (4 Voreinstellungen, Standard ist das bisherige Blau). Bleibt über
  `localStorage` erhalten.
- **Sprachumschaltung DE/EN** (`js/i18n.js`, `js/locales-de.js`,
  `js/locales-en.js`): Alle Texte laufen über `data-i18n`-Attribute, die
  Wörterbücher sind bewusst als reine JS-Objekte (nicht JSON+fetch) gehalten,
  damit auch `index.html` per Doppelklick ohne lokalen Server funktioniert.
- **Übergreifende Währungsumschaltung** (`js/currency.js`): EUR/USD/GBP,
  rechnet alle mit `class="currency" data-eur="…"` ausgezeichneten Beträge
  live um (feste Demo-Kurse, kein Live-FX-Call).
- **Neue Fehlerseiten**:
  - `error.html` – wird von `js/api.js` automatisch angesteuert, sobald ein
    künftiger Backend-Aufruf fehlschlägt (Server nicht erreichbar/Timeout).
  - `404.html` – statische 404-Seite für unbekannte Adressen (für später,
    falls das Ganze mal gehostet wird und ein Server automatisch nach einer
    `404.html` sucht).
- **Kundendetailansicht** (`kunde-detail.html`): von der Kundenliste aus
  anklickbar, zeigt Firmendaten inkl. Webseite, Branche, Adresse,
  Ansprechpartner sowie die zugehörigen Aufträge/Rechnungen des Kunden.
- **Zentrale Testdaten** (`js/testdata.js`): ein Ort für alle Demo-Datensätze
  (Kunden, Produkte, Aufträge, Rechnungen, Benutzer) statt verstreuter Arrays
  pro Seite – macht den späteren Umstieg auf echte API-Daten (Punkt 5)
  leichter, weil die Feldnamen schon wie eine API-Antwort aussehen.
- **`js/api.js`**: dünner `fetch()`-Wrapper für die künftige Spring-Boot-API
  (`http://localhost:8080/api`, über `window.ERP_API_BASE` überschreibbar).
  Schlägt ein Aufruf fehl, landet man automatisch auf `error.html` statt vor
  leeren Tabellen zu stehen.
- **Login-Seite**: zweiter Tab „Neue Firma registrieren“ – reine Vorschau
  mit Beispielfeldern, Button ist deaktiviert (wie gewünscht, noch ohne
  Funktion). Login selbst prüft noch nichts Echtes (kommt mit Punkt 5) –
  jede ausgefüllte Kombination lässt einen rein. Mit der E-Mail
  `tutorial@testfirma.de` wird der Login zusätzlich als Tutorial-Login
  markiert; auf dem Dashboard erscheint dann ein Hinweisbanner als
  Platzhalter – der eigentliche Tutorial-Inhalt (Punkt 4) kommt, sobald du
  sagst, was er zeigen soll.

## Test-Zugang

- Normaler Login: beliebige Firma/E-Mail/Passwort
- Für den Tutorial-Hook: E-Mail genau `tutorial@testfirma.de`

Login-Status bleibt wie bisher über `localStorage` beim Reload erhalten
(echte Backend-Auth kommt mit Punkt 5/Neon).

## Einbauen

```bash
cd ~/Nebenprojekt-Uni
rm -rf frontend
unzip -o /mnt/c/Users/vbonm/Downloads/frontend.zip -d .
cd frontend
python3 -m http.server 8000
```

→ `http://localhost:8000/login.html` öffnen. Doppelklick auf `index.html`
funktioniert ebenfalls (ohne Server), außer für die Verbindungsfehler-Seite,
die echte Backend-Calls braucht.

## Noch offen (nächste Phase, laut deiner Liste)

- Punkt 2: Diagramme im Dashboard (Balken/Kreise), Dashboard selbst
  zusammenstellbar
- Punkt 3 (Rest): Projekte-Bereich (intern/extern, Personalzuweisung)
- Punkt 4: echter Tutorial-Inhalt – wartet auf deine genauen Vorgaben
- Punkt 5: Anbindung ans Spring-Boot-Backend + Neon

Alle Seiten wurden nach dem Redesign erneut per Playwright-Smoketest
geprüft (beliebiger Login, Tutorial-Banner, Dark Mode, Sprache, Währung,
Kundendetail, Logout) – keine Konsolenfehler.
