# Pac-Man Engine & Autonomous Agent

[![Java CI](https://github.com/IlayOr-Chen/Pacman/actions/workflows/ci.yml/badge.svg)](https://github.com/IlayOr-Chen/Pacman/actions/workflows/ci.yml)

## Overview

A standalone Java implementation of Pac-Man featuring a custom 2D grid engine, double-buffered graphical renderer, and a graph-search autonomous agent. The project supports both real-time manual play and autonomous navigation driven by Breadth-First Search (BFS) distance mapping on cyclic and bounded 2D grids. Originally developed as part of an undergraduate Computer Science course and maintained as a self-contained portfolio project.

## Technical Architecture

The codebase separates game state management, rendering, grid algorithms, and player control behind interfaces (`PacmanGame`, `PacManAlgo`, `GhostCL`, `Map2D`, `Pixel2D`).

```mermaid
classDiagram
    class PacmanMain {
        +main(args)
        +play1()
    }

    class PacmanGame {
        <<interface>>
        +init(playerId, cyclicMode)
        +play()
        +move(dir)
        +getGame(id) int[][]
        +getGhosts(id) GhostCL[]
        +getStatus() int
    }

    class Game {
        -GameMap map
        -Index2D pacman
        -Ghost[] ghosts
        -int score
    }

    class GameMap {
        -int[][] map
        -boolean cyclic
        +step(pos, dir) Index2D
        +isFree(pos) boolean
    }

    class GhostCL {
        <<interface>>
        +getPos(code) String
        +remainTimeAsEatable(code) double
    }

    class Ghost {
        -Index2D pos
        -boolean eatable
        +moveRandom(map)
        +reset(start)
    }

    class GameGui {
        +showStartScreen()
        +drawMap()
    }

    class PacManAlgo {
        <<interface>>
        +getInfo() String
        +move(game) int
    }

    class PacmanAI {
        +move(game) int
    }

    class ManualAlgo {
        +move(game) int
    }

    class Map2D {
        <<interface>>
        +allDistance(start, obsColor) Map2D
        +shortestPath(p1, p2, obsColor) Pixel2D[]
        +fill(start, newColor) int
    }

    class Map {
        -int[][] _map
        -boolean _cyclicFlag
    }

    PacmanGame <|.. Game
    GhostCL <|.. Ghost
    PacManAlgo <|.. PacmanAI
    PacManAlgo <|.. ManualAlgo
    Map2D <|.. Map

    PacmanMain --> Game : drives loop
    PacmanMain --> GameGui : renders frame
    PacmanMain --> PacManAlgo : queries next move
    Game *-- GameMap
    Game *-- Ghost
    GameGui --> Game : reads state
    PacmanAI ..> Map : BFS pathfinding
```

### Project Layout

```text
Pacman/
├── .github/workflows/ci.yml   # GitHub Actions CI running Maven unit tests
├── pom.xml                    # Maven build and JUnit 5 test configuration
├── src/
│   ├── main/                  # Entry point and game loop orchestration (PacmanMain)
│   ├── server/                # Engine state, 21x23 board, ghosts, GUI (StdDraw), interfaces
│   ├── algos/                 # Autonomous BFS agent (PacmanAI) and manual controller (ManualAlgo)
│   ├── utils/                 # 2D coordinate primitives, cyclic/non-cyclic BFS map, WAV audio
│   └── tests/                 # JUnit 5 unit test suite (47 tests)
├── resources/                 # Tile/character sprites and looping WAV audio
└── LICENSE
```

### Core Components

- **Game Engine (`server`)**: `Game` manages the `21x23` grid (`GameMap`), Pac-Man and four `Ghost` instances, scoring (`+1` pellet, `+5` power pellet, `+10` eatable ghost), 7-second timed vulnerability windows, collision handling (including direct step-on and tile-swap detection), and win/loss transitions. `GameGui` renders the board, entities, and HUD onto a double-buffered `620x620` `StdDraw` canvas.
- **Spatial & Graph Utilities (`utils`)**: `Map` (`Map2D`) provides deep-copied grid operations, cyclic coordinate normalization, connected-component flood fill (`fill`), single-source BFS distance fields (`allDistance`), and obstacle-avoiding path reconstruction (`shortestPath`).
- **Decision Layer (`algos`)**: Player control is injected via `PacManAlgo#move(PacmanGame)`, enabling runtime selection between `PacmanAI` and `ManualAlgo`.

## Key Features & Challenges Solved

- **Cyclic Grid Pathfinding**: Standard grid BFS breaks across wrap-around tunnels. `Map` normalizes neighbor coordinates modulo board dimensions when cyclic mode is active, enabling seamless shortest-path and distance-field computation across opposing edges while still supporting bounded grids when cyclic mode is disabled.
- **Single-Pass BFS Autonomous Policy**: On each tick, `PacmanAI` computes a single BFS distance field (`allDistance`) from Pac-Man's position and reuses it across all target evaluations (O(W * H) target lookup instead of repeated per-pellet searches) through a strict four-tier priority pipeline:

```mermaid
flowchart LR
    S["Read Board & Ghosts"] --> BFS["Compute BFS Distance Field"]
    BFS --> M1{"Threat within 6 tiles?"}
    M1 -- Yes --> E["Maximize BFS distance from closest threat"]
    M1 -- No --> M2{"Eatable ghost reachable in time?"}
    M2 -- Yes --> C["Chase via shortest path"]
    M2 -- No --> M3{"Power pellet within 4 tiles & inactive?"}
    M3 -- Yes --> G["Collect power pellet"]
    M3 -- No --> P["Shortest path to nearest pink pellet"]
```

- **Decoupled Engine & Controllers**: Routing both AI and keyboard input through `PacManAlgo` keeps game rules, rendering, and navigation policies independent and unit-testable.
- **Zero External Runtime Dependencies**: Uses only the Java Standard Library (`java.awt`, `javax.swing`, `javax.sound.sampled`) alongside an embedded Princeton `StdDraw` canvas.

## Tech Stack & Requirements

- **Language**: Java 17 or newer (compiled with `--release 17`, verified on JDK 21 and OpenJDK 25)
- **Graphics**: Java AWT / Swing via Princeton `StdDraw`
- **Audio**: `javax.sound.sampled` (`Clip` looping WAV playback)
- **Build & Testing**: Maven, JUnit 5 (`junit-jupiter`), GitHub Actions CI

## How to Run

### 1. Clone the Repository

```bash
git clone https://github.com/IlayOr-Chen/Pacman.git
cd Pacman
```

### 2. Compile and Launch

Run from the repository root so sprite and audio assets in `resources/` resolve correctly.

**Using Maven:**

```bash
mvn compile
java -cp target/classes main.PacmanMain
```

**Without Maven — Windows (PowerShell):**

```powershell
mkdir out -Force | Out-Null
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | Where-Object { $_.DirectoryName -notlike "*\tests*" } | ForEach-Object { $_.FullName }
javac --release 17 -d out $sources
java -cp out main.PacmanMain
```

**Without Maven — Linux / macOS (Bash):**

```bash
mkdir -p out
javac --release 17 -d out $(find src -name "*.java" ! -path "src/tests/*")
java -cp out main.PacmanMain
```

### 3. Controls

- **Start Screen**: Press `A` for Automatic mode or `M` for Manual mode.
- **Manual Movement**: `W` (Up), `A` (Left), `S` (Down), `D` (Right).

### 4. Running Unit Tests

```bash
mvn test
```

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
