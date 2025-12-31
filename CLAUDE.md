# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build and Run Commands

```bash
# Build the project
./gradlew build

# Run the application
./gradlew run

# Run tests
./gradlew test

# Clean build artifacts
./gradlew clean
```

## Project Overview

BoomerGame is a JavaFX multiplayer Bomberman-style game with client-server architecture. The client connects to a backend server via HTTP (REST API) and WebSocket for real-time gameplay.

**Technology Stack:**
- Java 17 with JPMS (module system)
- JavaFX 17.0.6 for UI
- OkHttp 3.14.9 for HTTP/WebSocket networking
- Gson 2.10.1 for JSON serialization
- BootstrapFX for UI styling
- Gradle for build management

## Architecture

### Core Game Loop

The game uses a 60 FPS game loop pattern implemented in `GameLoop` (extends JavaFX `AnimationTimer`):
- `update()` - Game logic (physics, collisions, state updates)
- `draw()` - Rendering (currently console output for debugging)

Key game state is managed by `GameStage`, which owns:
- Player list (including local player)
- `GameMap` - tile-based grid with hard walls, soft walls, bombs
- Lists of active `Bomb`, `Explosion`, and `Item` objects
- Input handling via key event listeners (WASD + Space)

### Network Architecture

**Dual networking approach:**

1. **HTTP Client** (`HttpClient`): REST API calls for authentication, room management
   - Used for login/registration, room CRUD operations
   - Returns JSON responses deserialized via Gson

2. **WebSocket Client** (`GameWebSocketClient`): Real-time gameplay communication
   - Singleton pattern for persistent connection
   - Bi-directional packet exchange with server

3. **TCP Socket Client** (`NetworkClient`): Alternative/ObjectInputStream-based connection
   - Used for initial server handshake
   - Sends `ClientHelloPacket`, receives `ServerWelcomePacket`

**Network Packet Structure** (`network/core/`):
- `ClientHelloPacket` / `ServerWelcomePacket` - Connection handshake
- `PlayerInputPacket` - Client commands (movement, bomb placement)
- `GameStatePacket` - Server-authoritative game state (players, bombs, explosions, items)
- `PlayerJoinPacket` / `PlayerLeavePacket` - Lobby events
- `HeartbeatPacket` / `ServerHeartbeatPacket` - Keepalive
- State DTOs: `PlayerState`, `BombState`, `ExplosionState`, `ItemState`

### Screen/Scene Management

Screens follow an FXML-based pattern:
- Each screen implements `Screen` interface and `Initializable`
- FXML files in `src/main/resources/org/boomer/boomergame/fxml/`
- Controllers in `screens/lobby/` (MainMenu, RoomList, RoomDetails)
- Navigation: clear `Main.root` (static AnchorPane) and add new screen's pane
- All UI updates must run on JavaFX Application Thread via `Platform.runLater()`

### Game Objects

**Core Objects** (`objects/core/`):
- `Player` - Movement, bomb capacity, power-ups, alive/dead state
- `Bomb` - Timer-based detonation, chain reactions
- `Explosion` - Visual effect with duration, player collision
- `Item` - Power-ups (EXTRA_BOMB, POWER_UP, SPEED_UP)
- `GameMap` - Tile grid, collision detection, wall destruction
- `Direction` enum (UP, DOWN, LEFT, RIGHT, NONE)
- `PlayerCommand` enum (movement actions, PLACE_BOMB, STOP)

**Lobby Objects** (`objects/lobby/`):
- Logic: `User`, `SessionUser`, `RoomDetailsObject`, `RoomListObject`, `PlayerDetailsObject`
- UI: `RoomListItem`, `PlayerSlotView`

## Module System

The project uses Java Platform Module System (JPMS). `module-info.java` defines:
- Required modules: javafx.controls, javafx.fxml, javafx.graphics, okhttp3, gson, bootstrapfx
- Open packages for reflection: FXML controllers to javafx.fxml, DTOs to gson
- Exported packages for module access

**Important:** When adding new libraries or packages that use reflection, update `module-info.java` with appropriate `opens` directives.

## Development Notes

- Server is expected to run on `localhost:5056` (configurable in `NetworkClient.connect()`)
- Game currently uses console output for debugging (see `GameStage.printConsole()`)
- Local player input is captured in `GameStage` but should be sent as `PlayerInputPacket` to server in production
- `GameStage.sendCommand()` is a placeholder - needs to send packets to server instead of local `handleCommand()`
- Game over logic is commented out in `checkGameOver()`
- Item spawn chance is 20% (7% bomb, 7% power, 6% speed)
