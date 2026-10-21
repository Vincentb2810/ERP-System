# Mini-ERP – Frontend (statischer UI-Prototyp)

Reines HTML/CSS/JS, kein Build-Schritt nötig.

## Starten

`index.html` im Browser öffnen (Doppelklick genügt). Alternativ für eine lokale URL:

```
python3 -m http.server 8000
```

und dann `http://localhost:8000` aufrufen.

## Struktur

```
frontend/
  index.html       Dashboard
  kunden.html       Kundenliste (mit Live-Suche)
  produkte.html     Produkte & Lagerbestand (mit Live-Suche)
  auftraege.html    Aufträge mit Positionen (klickbare Auswahl)
  rechnungen.html   Rechnungen mit Zahlungsstatus
  benutzer.html     Benutzer & Rollen/Berechtigungen
  css/styles.css    gemeinsames Stylesheet
  js/app.js         gemeinsame Hilfsfunktion (formatEUR)
```

## Stand

Alle Daten sind aktuell hart codierte Beispieldaten (passend zum ER-Modell:
Customer, Sales_Order, Order_position, Product, Stock, Invoice, Payment, User,
Role, Permission). Nächster sinnvoller Schritt: die Arrays in den `<script>`-
Blöcken durch `fetch()`-Aufrufe gegen die Spring-Boot-REST-API ersetzen, sobald
die entsprechenden Endpunkte stehen.
