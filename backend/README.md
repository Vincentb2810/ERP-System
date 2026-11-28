# Backend

Spring-Boot-Anwendung (Java 21, Maven) mit Spring Security, Spring Data JPA,
PostgreSQL und Flyway. Liefert die REST-API unter `/api` und das Frontend aus
`../frontend` als statische Seiten.

## Starten

```bash
./mvnw spring-boot:test-run   # ohne Docker, eingebettete PostgreSQL
./mvnw spring-boot:run        # gegen die Docker-PostgreSQL (docker compose up -d)
```

Die Anwendung läuft dann unter <http://localhost:8080>.

## Tests

```bash
./mvnw verify
```

Startet eine eingebettete PostgreSQL, Docker ist nicht nötig.

## Datenbank

- `src/main/resources/db/migration/V1__init.sql`: Schema
- `src/main/resources/db/demo/V2__demo_data.sql`: Demo-Daten, nur im Profil
  `demo` (Standard). Passwort aller Demo-Benutzer: `Test1234!`

Ausgeführte Migrationen werden nicht mehr verändert, Schemaänderungen kommen in
eine neue Datei `V3__...sql`.

## Konfiguration

| Datei / Variable | Zweck |
| --- | --- |
| `application.properties` | Verbindung zur lokalen Docker-PostgreSQL (Demo-Zugangsdaten), Flyway, Session-Cookie |
| `application-demo.properties` | Profil `demo`: Demo-Daten laden, Frontend direkt aus `../frontend` ausliefern |
| `SPRING_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | Andere Datenbank verwenden |
| `SPRING_PROFILES_ACTIVE=prod` | Beliebiges anderes Profil: ohne Demo-Daten starten |

## Aufbau

Pakete nach Fachbereich (`kunde`, `bestellung`, `lager`, `rechnung`,
`benutzer`, `dashboard`, `security`), jeweils mit Entity, Repository,
Controller und Response-Records. Details in [docs/architektur.md](../docs/architektur.md).
