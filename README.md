# XO Arena — Full-Stack Tic-Tac-Toe Gaming Platform

**XO Arena** is a modern, neon-themed Tic-Tac-Toe gaming website built for a **College Java Lab Project**. All core game rules, move validation, AI decision-making (including an unbeatable **Minimax** engine), and match persistence are implemented in **Java 17 & Spring Boot**, connected via **REST APIs** to a responsive **HTML/CSS/JavaScript** frontend and backed by an **H2 SQL database**.

---

## Features

- **Dark Neon Gaming UI:** Deep navy/black backdrop, neon cyan `X` and neon purple `O`, glassmorphism cards, animated floating `X`/`O` background, glowing hover effects, and responsive layout for desktop, tablet, and mobile.
- **6 Complete Website Pages:**
  - **Home:** Hero section with animated auto-playing preview board and Play Now CTA.
  - **Play:** Mode selector, AI difficulty & mark selector, player name inputs, interactive 3×3 board, animated winning line & pulse, victory confetti, Restart Game, Reset Score, server-verified move log, and session scoreboard (Wins / Losses / Draws).
  - **Leaderboard:** Top 3 podium and ranked table persisted in H2, with search and Human/AI filter.
  - **History:** Complete match log with timestamps, players, results, move counts, and mini 3×3 board snapshots.
  - **How to Play:** Rules, visual winning line diagrams, and AI tier breakdown.
  - **About:** Project overview, tech stack, and Java/OOP concepts showcase.
- **Game Modes & AI Tiers:**
  - **Player vs Player (PvP):** Local multiplayer with custom player names.
  - **Player vs Computer (PvC):**
    - **Easy:** Random valid move selection.
    - **Medium:** Tactical heuristic (takes immediate wins, blocks opponent threats, favors center and corners).
    - **Hard:** Unbeatable recursive **Minimax algorithm** with depth scoring and alpha-beta pruning in Java.
- **Audio & Visual FX:** Synthesized Web Audio API sound effects with persistent Mute/Unmute toggle and canvas confetti bursts on wins.

---

## Project Folder Structure

```text
tic tac toe/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/xoarena/
    │   │   ├── XoArenaApplication.java
    │   │   ├── ai/
    │   │   │   ├── EasyMoveStrategy.java
    │   │   │   ├── MediumMoveStrategy.java
    │   │   │   └── MinimaxMoveStrategy.java
    │   │   ├── controller/
    │   │   │   └── GameController.java
    │   │   ├── dto/
    │   │   │   ├── CreateGameRequest.java
    │   │   │   ├── GameResponse.java
    │   │   │   ├── LeaderboardEntryResponse.java
    │   │   │   ├── MatchHistoryResponse.java
    │   │   │   └── MoveRequest.java
    │   │   ├── entity/
    │   │   │   ├── MatchRecord.java
    │   │   │   └── PlayerStats.java
    │   │   ├── exception/
    │   │   │   ├── GameNotFoundException.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── InvalidMoveException.java
    │   │   ├── model/
    │   │   │   ├── Board.java
    │   │   │   ├── ComputerPlayer.java
    │   │   │   ├── Difficulty.java
    │   │   │   ├── Game.java
    │   │   │   ├── GameMode.java
    │   │   │   ├── GameStatus.java
    │   │   │   ├── HumanPlayer.java
    │   │   │   ├── Mark.java
    │   │   │   ├── MoveStrategy.java
    │   │   │   └── Player.java
    │   │   ├── repository/
    │   │   │   ├── MatchRecordRepository.java
    │   │   │   └── PlayerStatsRepository.java
    │   │   └── service/
    │   │       └── GameService.java
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html
    │           ├── css/
    │           │   └── styles.css
    │           └── js/
    │               ├── app.js
    │               ├── confetti.js
    │               └── sound.js
    └── test/
        ├── java/com/xoarena/
        │   ├── ai/MoveStrategyTest.java
        │   ├── controller/GameControllerIntegrationTest.java
        │   └── model/
        │       ├── BoardTest.java
        │       └── GameTest.java
        └── resources/
            └── application.properties
```

---

## Prerequisites & Running Locally

### Prerequisites
- **Java Development Kit (JDK) 17** or higher (`java -version`)
- **Apache Maven 3.8+** (`mvn -version`)

### 1. Run Unit & Integration Tests
```bash
mvn test
```

### 2. Start the Application
```bash
mvn spring-boot:run
```

### 3. Open XO Arena in Your Browser
- **Website:** `http://localhost:8080`
- **H2 Database Console:** `http://localhost:8080/h2-console`
  - **JDBC URL:** `jdbc:h2:file:./data/xoarena`
  - **Username:** `sa`
  - **Password:** *(leave blank)*

*(Alternatively, build an executable JAR with `mvn clean package` and run `java -jar target/xo-arena-1.0.0.jar`.)*

---

## REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/games` | Creates a new PvP or PvC game session |
| `GET` | `/api/games/{gameId}` | Retrieves current board state & status |
| `POST` | `/api/games/{gameId}/moves` | Validates and applies a move (and AI reply in PvC) |
| `POST` | `/api/games/{gameId}/restart` | Resets the board for a new round |
| `GET` | `/api/leaderboard` | Fetches ranked player stats from H2 |
| `GET` | `/api/history` | Fetches completed match history from H2 |

---

## Project Architecture Explanation (For College Viva)

### 1. Layered MVC / Service-Repository Architecture
XO Arena separates responsibilities into clean backend layers:
- **Controller Layer (`GameController`):** Exposes REST endpoints (`/api/games`, `/api/leaderboard`, `/api/history`), validates JSON DTOs (`@Valid`), and returns HTTP responses.
- **Service Layer (`GameService`):** Coordinates active sessions (`ConcurrentHashMap<String, Game>`), instantiates `HumanPlayer` / `ComputerPlayer`, wires AI strategies, and saves completed games transactionally (`@Transactional`).
- **Domain Model Layer (`Game`, `Board`, `Player`, `MoveStrategy`):** Contains all core Tic-Tac-Toe business rules in pure Java—independent of HTTP or SQL.
- **Repository & Entity Layer (`MatchRecord`, `PlayerStats`, JPA Repositories):** Uses Spring Data JPA + Hibernate to map Java objects directly to H2 SQL tables (`matches` and `player_stats`).
- **Presentation Layer (`index.html`, `styles.css`, `app.js`):** Sends `fetch()` requests to the REST API and renders only the server-validated state.

### 2. Core Java & OOP Concepts Demonstrated
- **Classes & Objects:** `Board`, `Game`, `Player`, `MatchRecord`, `PlayerStats`.
- **Encapsulation:** `Board` keeps its `Mark[][] grid` private and validates coordinates and occupancy before modifying state.
- **Inheritance & Polymorphism:** Abstract class `Player` defines common attributes (`name`, `mark`) and abstract `isComputer()`; `HumanPlayer` and `ComputerPlayer` extend `Player` and are handled polymorphically inside `Game`.
- **Interfaces & Strategy Pattern:** `MoveStrategy` defines `chooseMove(Board, Mark)`, implemented by `EasyMoveStrategy`, `MediumMoveStrategy`, and `MinimaxMoveStrategy`. `ComputerPlayer` delegates move calculation to the interface without knowing which algorithm is active.
- **Arrays & Collections:** Uses 2D arrays (`Mark[][]`, `int[][][] WINNING_LINES`) and collections (`List<int[]>`, `ArrayList`, `ConcurrentHashMap`).
- **Exception Handling:** Custom exceptions `InvalidMoveException` and `GameNotFoundException` are caught by `@RestControllerAdvice` (`GlobalExceptionHandler`) to prevent crashes and return clean `400`/`404` JSON responses.
- **Constructors & Methods:** Overloaded constructors (including `Board(Board source)` deep-copy constructor for AI search) and clean single-purpose methods.

### 3. How the Minimax Algorithm Works (`MinimaxMoveStrategy`)
- Minimax is a recursive game-tree search algorithm for two-player zero-sum games.
- The AI assumes it is the **maximizing player** and the human is the **minimizing player**.
- Terminal scores:
  - AI wins: `10 - depth` (prefers winning in fewer moves)
  - Human wins: `depth - 10` (delays defeat as long as possible)
  - Draw: `0`
- **Alpha-Beta Pruning** prunes branches that cannot improve the current best move, making AI computation on a 3×3 board virtually instantaneous (`< 5 ms`).

### 4. Why Validate Moves on the Server?
Frontend checks can be bypassed via browser dev tools or direct HTTP calls. Validating in `Board.placeMark()` and `Game.makeMove()` guarantees that out-of-bounds coordinates, duplicate moves on occupied cells, and moves after a match has already finished are always rejected with `InvalidMoveException` (HTTP `400 Bad Request`).
