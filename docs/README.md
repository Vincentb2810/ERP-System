# Nebenprojekt-Uni – Mini-ERP (Order-to-Cash)

Lernprojekt zur Vorbereitung auf Klausuren und Studienarbeit.

## Thema

Mini-ERP-Webanwendung für den Order-to-Cash-Prozess: Kunden, Bestellungen,
Lagerbestand, Rechnungen, Rollenrechte.

## Tech-Stack

- Backend: Java / Spring Boot / Maven
- Datenbank: PostgreSQL (lokal via Docker, zentral via Neon), Flyway-Migrationen
- Tests: JUnit
- CI: GitHub Actions

## Struktur

- `backend/` – Spring-Boot-Anwendung (REST-API)
- `frontend/` – Weboberfläche
- `docs/` – Anforderungen, ER-Modell, UML-Diagramme

## Dokumentation

- [User Stories](./user-stories.md)
- [ER-Modell](./er-modell.md)
- [UML-Diagramme](./uml.md)
