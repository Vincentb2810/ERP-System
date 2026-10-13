## Dokumentationsordner für die jeweiligen Pushes Patches und änderungen, damit man diese immer nachvollziehen kann

# Projekt-Dokumentation

## Über dieses Projekt

Lernprojekt von zwei Studierenden (Vincent & Ozan). Ziel ist es,
sich praktisch mit Themen zu befassen, die fürs Studium und darüber hinaus
relevant sind:

- Java / Spring Boot (Backend) [Beide]
- Zusammenarbeit mit Git & GitHub [Beide]
- Grundlagen der Frontend-Entwicklung [Vincent]
- Cyber Security [Vincent]
- Datenbanken (SQL) [Ozan]
- Deployment / Hosting [Vincent]

Das konkrete fachliche Thema des Projekts ist noch offen und wird hier
ergänzt, sobald es feststeht.

## Tech-Stack

| Bereich       | Technologie                                        |
| ------------- | -------------------------------------------------- |
| Backend       | Java 21, Spring Boot, Maven                        |
| Datenbank     | PostgreSQL – lokal via Docker, zentral via Neon    |
| Frontend      | HTML / CSS / JS (bewusst ohne Framework, zum Üben) |
| CI            | GitHub Actions                                     |
| Versionierung | Git / GitHub (SSH)                                 |
| Kommunikation | Microsoft Teams ("MS Goated Team")                 |

## Setup (lokal)

1. Repo klonen
2. Datenbank starten: `docker compose up -d`
3. Backend starten: `cd backend && ./mvnw spring-boot:run`
4. Frontend öffnen: `frontend/index.html` im Browser

Backend läuft dann unter `http://localhost:8080`, die lokale Datenbank auf
Port `5433`.

## Datenbank

Es gibt zwei Konfigurationen:

- **Lokal (Standard für den Alltag):** Docker-Container, Zugangsdaten in
  `application.properties`
- **Cloud (Neon, für geteilten/zentralen Zugriff):** Zugangsdaten in
  `application-cloud.properties` – diese Datei ist bewusst nicht Teil des
  Repos (`.gitignore`), da sie ein echtes Passwort enthält

## Workflow

- `main` ist immer lauffähig, Änderungen über Pull Requests
- Für größere Aufgaben eigene `feature/<kurzname>`-Branches
- CI muss grün sein, bevor gemergt wird
- Ideen und Absprachen laufen über die Teams-Community

## Offene Punkte

- [ ] Projektthema festlegen
- [ ] Datenmodell definieren
- [ ] Security-Schwerpunkt festlegen
- [ ] Hosting-Ziel klären (Docker weiter lokal, AWS, o. ä.)
- [ ] Erste echte API-Endpoints bauen
