# Backend

Spring-Boot-Anwendung (Java 21, Maven) mit PostgreSQL und Flyway.

## Starten

Die Datenbank läuft per Docker Compose aus dem Projektverzeichnis:

```bash
docker compose up -d
cd backend
./mvnw spring-boot:run
```

Das Backend ist dann unter `http://localhost:8080` erreichbar, die Datenbank
unter `localhost:5433`.

## Tests

```bash
./mvnw verify
```

Die Tests benötigen eine laufende Datenbank (siehe oben).

## Datenbank

Das Schema wird ausschließlich über Flyway-Migrationen in
`src/main/resources/db/migration` angelegt:

- `V1__init.sql` – Tabellen für Rollen/Rechte, Benutzer, Kunden, Produkte,
  Lager, Aufträge, Rechnungen und Zahlungen
- `V2__seed_data.sql` – Testdaten (Passwort aller Test-User: `Test1234!`)

Bereits ausgeführte Migrationen dürfen nicht mehr verändert werden, da Flyway
sonst beim Start einen Prüfsummenfehler meldet. Änderungen am Schema kommen
in eine neue Datei (`V3__...sql`).

## Konfiguration

Die Zugangsdaten in `application.properties` sind Demo-Werte für die lokale
Docker-Datenbank. Für andere Umgebungen lassen sie sich per
Umgebungsvariablen überschreiben (`SPRING_DATASOURCE_URL`,
`SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`) oder über eine
eigene, nicht eingecheckte `application-cloud.properties` mit dem Profil
`cloud`:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=cloud
```
