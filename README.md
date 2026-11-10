# ERP-System | Gemeinsames Projekt im 2er-Team

**Java, SQL, API, UI, Frontend, Backend**

## Wir arbeiten gemeinsam aktiv an diesem Projekt neben unseren Tätigkeiten im Wirtschaftsinformatik (B. Sc.) Studium

Das Projekt ist: ERP-System für Order-to-Cash mit Java Spring Boot

![Dashboard des Mini-ERP](docs/images/dashboard.png)

- **Idee**: Eine Website mit Kunden, Bestellungen, Lagerbestand, Rechnungen, Rollen und ihren entsprechenden Rollenrechten, die von Unternehmen genutzt werden könnte, um ihre Tätigkeiten verfolgen und dokumentieren zu können.

- **Tech**: Java mit Spring Boot, SQL, Docker Compose, APIs

- **Aufteilung**: Backend und Frontend werden separat von einander bearbeitet mit gelegentlicher gegenseitiger Hilfe in dem jeweils anderen Bereich.
Kommunikation und Dokumentation erfolgt stets auf Microsoft Teams und ebenfalls auf GitHub, um möglichst viele Fehler/Probleme zu vermeiden.

- **Ziel**: Der komplette Order-to-Cash-Prozess (Kunde → Bestellung → Lager → Rechnung → Zahlung) läuft durchgängig über das System, abgesichert durch Rollen und Rechte.

## Projektstruktur
**backend/**: Spring Boot Anwendung (REST-API, Datenbankanbindung, Geschäftslogik)
<br>
**frontend/**: Weboberfläche
<br>
**docs/**: Dokumentation (ER-Modell, später UML-Diagramme)

## Lokal starten

Voraussetzungen: Docker, Java 21

```bash
docker compose up -d                 # PostgreSQL auf localhost:5433
cd backend && ./mvnw spring-boot:run # Backend auf http://localhost:8080
cd frontend && python3 -m http.server 8000
```

Danach `http://localhost:8000/login.html` öffnen.

> **Hinweis:** Die Zugangsdaten in `docker-compose.yml` und
> `application.properties` sowie das Test-Passwort der Seed-Daten
> (`V2__seed_data.sql`) sind reine Demo-Werte für die lokale Entwicklung.
> Für echte Umgebungen eigene Zugangsdaten per Umgebungsvariablen
> (z. B. `SPRING_DATASOURCE_PASSWORD`) bzw. eine nicht eingecheckte
> `application-cloud.properties` verwenden.
