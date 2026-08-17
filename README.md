# Multiplayer Mobile Card Game

A real-time, team-based multiplayer card battle game with a native Android front end and a Java/Spring Boot backend. Players form lobbies, battle in real time over WebSockets, manage a card collection, and track match history and stats.

**Team project** built for a university software development course. This repo reflects my portion of the work — the backend, described below — built alongside teammates who developed the Android front end.

## My Contribution (Backend)

I built the backend service in Java using Spring Boot, including:

- **REST controllers** for core game systems: players (`Person`), cards, the in-game store, lobbies, role requests, bans, and player stats
- **SQL data layer** (JPA/Hibernate over MySQL, H2 for local dev) modeling players, cards, lobbies, and match history
- **Unit and integration tests** for each controller and core service to verify game logic and data handling
- Collaborated with the Android team to define and support the API contract consumed by the mobile client

## Tech Stack

- **Backend:** Java, Spring Boot, Spring Data JPA, MySQL / H2
- **Real-time:** WebSockets (battle and chat sockets)
- **Frontend:** Native Android (Java) — built by teammates
- **Testing:** JUnit

## Architecture

The backend exposes REST endpoints for standard CRUD operations (players, cards, store, lobbies) and WebSocket endpoints for real-time gameplay (`BattleSocket`) and in-game chat (`ChatSocket`). Game state during a match — team placements, scores, forfeits — is tracked server-side per lobby and synced to connected clients as it changes.

## Running the Backend Locally

```bash
cd Backend
./mvnw spring-boot:run
```

The service starts on the default Spring Boot port and uses an in-memory H2 database out of the box (see `application.properties` to point it at MySQL instead).

## Notes

This was a team project — the Android front end (Activities, layouts, WebSocket client) was built by teammates and isn't something I'm claiming credit for. This repo is shared to document my backend work specifically.