# Pac-Man Engine & Autonomous Agent

## Overview

A standalone Java implementation of Pac-Man featuring a custom 2D grid engine, double-buffered graphical renderer, and a graph-search autonomous agent. The project supports both real-time manual play and autonomous navigation driven by Breadth-First Search (BFS) distance mapping on a cyclic grid. Originally developed as part of an undergraduate Computer Science course and maintained as a self-contained portfolio project.

## Technical Architecture

The codebase separates game state management, rendering, grid algorithms, and player control behind clean interfaces (`PacmanGame`, `PacManAlgo`, `GhostCL`, `Map2D`, `Pixel2D`).

```text
Pacman/
├── src/
│   ├── main/        # Entry point and game loop orchestration
│   ├── server/      # Game state, 21x23 board, ghosts, GUI (StdDraw), core interfaces
│   ├── algos/       # Autonomous BFS-based agent and keyboard-driven manual controller
│   ├── utils/       # 2D coordinate primitives, cyclic/non-cyclic BFS map, WAV audio player
│   └── tests/       # JUnit 5 unit tests for grid, engine, ghost, and audio components
├── resources/       # Tile/character sprites and looping WAV audio
└── LICENSE
```

### Core Components

- **Game Engine (`server`)**: `Game` manages the `21x23` grid (`GameMap`), Pac-Man and four `Ghost` instances, scoring (`+1` pellet, `+5` power pellet, `+10` eatable ghost), 7-second timed vulnerability windows, and win/loss state transitions. `GameGui` renders the board, entities, and HUD onto a double-buffered `620x620` `StdDraw` canvas.
- **Spatial & Graph Utilities (`utils`)**: `Map` (`Map2D`) provides deep-copied grid operations, cyclic coordinate wrapping via modulo normalization, connected-component flood fill (`fill`), single-source BFS distance fields (`allDistance`), and obstacle-avoiding path reconstruction (`shortestPath`).
- **Decision Layer (`algos`)**: Player control is injected via `PacManAlgo#move(PacmanGame)`, allowing seamless switching between the autonomous BFS agent and `ManualAlgo` at startup.

## Key Features & Challenges Solved

- **Cyclic Grid Pathfinding**: Standard grid BFS fails across wrap-around tunnels. `Map` normalizes neighbor coordinates modulo board dimensions when cyclic mode is active, enabling seamless shortest-path and distance-field computation across opposing edges.
- **Priority-Based Autonomous Decision Policy**: At each decision step, the autonomous agent computes a BFS distance field from Pac-Man's position and evaluates actions in strict priority order:
  1. **Threat Avoidance**: Detects non-eatable ghosts within proximity and selects the legal step maximizing post-move BFS distance from the nearest threat.
  2. **Opportunistic Ghost Capture**: Pursues eatable (white) ghosts when reachable within the remaining vulnerability timer.
  3. **Power Pellet Acquisition**: Diverts to nearby power pellets when ghosts are not currently vulnerable.
  4. **Pellet Collection**: Follows the shortest obstacle-free path to the nearest remaining pink pellet.
- **Decoupled Engine & Controllers**: By routing both AI and manual input through `PacManAlgo`, game rules, rendering, and decision strategies remain independent and testable.
- **Zero External Runtime Dependencies**: Built strictly on the Java Standard Library (`java.awt`, `javax.swing`, `javax.sound.sampled`) and an embedded Princeton `StdDraw` renderer.

## Tech Stack & Requirements

- **Language**: Java (JDK 17 or newer recommended; verified on OpenJDK 25)
- **Graphics**: Java AWT / Swing via Princeton `StdDraw`
- **Audio**: `javax.sound.sampled` (`Clip` looping WAV playback)
- **Testing**: JUnit 5 (`org.junit.jupiter`)

## How to Run

### 1. Clone the Repository

```bash
git clone https://github.com/IlayOr-Chen/Pacman.git
cd Pacman
```

### 2. Compile and Launch

Run from the repository root so sprite and audio assets in `resources/` resolve correctly.

**Windows (PowerShell):**

```powershell
mkdir out -Force | Out-Null
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | Where-Object { $_.DirectoryName -notlike "*\tests*" } | ForEach-Object { $_.FullName }
javac -d out $sources
java -cp out main.Ex3Main_3
```

**Linux / macOS (Bash):**

```bash
mkdir -p out
javac -d out $(find src -name "*.java" ! -path "src/tests/*")
java -cp out main.Ex3Main_3
```

### 3. Controls

- **Start Screen**: Press `A` for Automatic mode or `M` for Manual mode.
- **Manual Movement**: `W` (Up), `A` (Left), `S` (Down), `D` (Right).

### 4. Running Unit Tests

Unit tests under `src/tests/` use JUnit 5 (`junit-jupiter`). Open the project in an IDE with JUnit 5 configured (IntelliJ IDEA, Eclipse, or VS Code with Extension Pack for Java) and run the `tests` package, or execute them via `junit-platform-console-standalone`.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
