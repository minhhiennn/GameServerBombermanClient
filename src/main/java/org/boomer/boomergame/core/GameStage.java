package org.boomer.boomergame.core;

import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.boomer.boomergame.Main;
import org.boomer.boomergame.helpers.GameConfig;
import org.boomer.boomergame.initResource.AssetManager;
import org.boomer.boomergame.initResource.MapLoader;
import org.boomer.boomergame.network.GameStateHandler;
import org.boomer.boomergame.network.NetworkClient;
import org.boomer.boomergame.network.core.*;
import org.boomer.boomergame.objects.core.Player;
import org.boomer.boomergame.objects.core.PlayerCommand;

import java.awt.*;
import java.io.IOException;
import java.util.*;
import java.util.List;


public class GameStage implements GameStateHandler {

    private final List<Player> players = new ArrayList<>();
    private Player localPlayer;

    // State-based input tracking - smoother movement
    private final Set<KeyCode> currentlyPressedKeys = new HashSet<>();
    private PlayerCommand lastSentCommand = PlayerCommand.STOP;

    private NetworkClient networkClient;
    private final GameMap gameMap;
    private GameStatePacket lastState;
    private GameLoop gameLoop;
    private AssetManager assetManager;
    private GameMapRenderer gameMapRenderer;

    private final Canvas canvas = new Canvas(GameConfig.GAMEPLAY_WIDTH, GameConfig.GAMEPLAY_HEIGHT);
    private final GraphicsContext gc = canvas.getGraphicsContext2D();

    private StackPane canvasHolder = new StackPane();

    public GameStage() throws IOException {

        gameMap = new GameMap(MapLoader.load("maps/map1.txt"));
        gameMapRenderer = new GameMapRenderer();

        canvasHolder.getChildren().add(canvas);
        canvasHolder.setPadding(new Insets(14, 0, 14, 0));
        canvasHolder.setBackground(new Background(
                new BackgroundFill(Color.BLACK, CornerRadii.EMPTY, Insets.EMPTY)
        ));
        Main.root.getChildren().add(canvasHolder);
        // init
        assetManager.load();

        addKeyEventListeners();
        gameLoop = new GameLoop(this);
        gameLoop.startLoop();
    }

    public void setNetworkClient(NetworkClient networkClient) {
        this.networkClient = networkClient;
    }

    // =====================
    // INIT
    // =====================
    @Override
    public void initializeLocalPlayer(int playerId, int startX, int startY) {
        localPlayer = new Player(playerId, startX, startY, gameMap);
        players.add(localPlayer);
        System.out.println("[CLIENT] Local player initialized: id=" + playerId + ", spawn=(" + startX + "," + startY + ")");
    }

    // =====================
    // INPUT
    // =====================
    private void addKeyEventListeners() {
        Main.root.getScene().setOnKeyPressed(event -> {
            if (localPlayer == null) return;
            currentlyPressedKeys.add(event.getCode());

            // Handle one-time actions (like placing bombs)
            if (event.getCode() == KeyCode.SPACE) {
                sendCommand(PlayerCommand.PLACE_BOMB);
            }
        });

        Main.root.getScene().setOnKeyReleased(event -> {
            currentlyPressedKeys.remove(event.getCode());
        });
    }

    private void processInput() {
        if (localPlayer == null) return;

        // Determine current command based on pressed keys
        PlayerCommand currentCommand = PlayerCommand.STOP;

        if (currentlyPressedKeys.contains(KeyCode.W)) {
            currentCommand = PlayerCommand.MOVE_UP;
        } else if (currentlyPressedKeys.contains(KeyCode.S)) {
            currentCommand = PlayerCommand.MOVE_DOWN;
        } else if (currentlyPressedKeys.contains(KeyCode.A)) {
            currentCommand = PlayerCommand.MOVE_LEFT;
        } else if (currentlyPressedKeys.contains(KeyCode.D)) {
            currentCommand = PlayerCommand.MOVE_RIGHT;
        }

        // Only send if command changed (reduces network traffic)
        if (currentCommand != lastSentCommand) {
            sendCommand(currentCommand);
            lastSentCommand = currentCommand;
        }
    }

    private void sendCommand(PlayerCommand command) {
        try {
            networkClient.send(new PlayerInputPacket(
                    localPlayer.getId(),
                    command,
                    System.currentTimeMillis()
            ));
        } catch (IOException e) {
            System.err.println("[CLIENT] Failed to send command: " + e.getMessage());
        }
    }

    // =====================
    // GAME STATE SYNC
    // =====================
    @Override
    public void applyGameState(GameStatePacket state) {
        this.lastState = state;

        // --- Map Changes (apply first before players/items) ---
        if (state.mapChanges() != null && !state.mapChanges().isEmpty()) {
            System.out.println("[CLIENT] Received " + state.mapChanges().size() + " map changes");
            for (var change : state.mapChanges()) {
                gameMap.setTile(change.x(), change.y(), change.newType());
                System.out.println("[CLIENT] Map updated: (" + change.x() + "," + change.y() + ") -> " + change.newType());
            }
        }

        // --- Players ---
        for (PlayerState ps : state.players()) {
            Player p = getPlayerById(ps.id());

            if (p == null) {
                p = new Player(ps.id(), ps.x(), ps.y(), gameMap);
                players.add(p);
            }

            // Use pixel position from server for smooth rendering
            p.setPixelPosition(ps.pixelX(), ps.pixelY());
            p.setDirection(ps.direction()); // Update direction from server
            p.setAlive(ps.alive());
//            p.setBombPower(ps.bombPower());
//            p.setMaxBomb(ps.maxBomb());
        }
    }

    private Player getPlayerById(int id) {
        for (Player p : players) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    // =====================
    // UPDATE & RENDER
    // =====================
    public void update() {
        // Process input every frame for smooth movement
        processInput();

        // Client has NO logic update
        // Everything comes from server
    }

    public void draw() throws InterruptedException  {
        // clear
        gc.clearRect(0, 0, GameConfig.GAMEPLAY_WIDTH, GameConfig.GAMEPLAY_HEIGHT);
        gc.setFont(new Font(12));

        // background
//        gc.setFill(Color.WHITE);
        gc.setFill(Color.GREEN);
        gc.fillRect(0, 0, GameConfig.GAMEPLAY_WIDTH, GameConfig.GAMEPLAY_HEIGHT);

        // draw map
        gameMapRenderer.draw(gc, gameMap);

        // draw bombs
        if (lastState != null && lastState.bombs() != null) {
            javafx.scene.image.Image bombImage = AssetManager.getTile(org.boomer.boomergame.objects.core.TileType.BOMB);

            for (var bombState : lastState.bombs()) {
                // Convert grid position to pixel position
                double pixelX = bombState.x() * GameConfig.TILE_SIZE;
                double pixelY = bombState.y() * GameConfig.TILE_SIZE;

                gc.drawImage(bombImage, pixelX, pixelY);

                // Debug: draw bomb timer
                gc.setFill(Color.YELLOW);
                double secondsRemaining = bombState.remainTime() / 1000.0;
                gc.fillText(String.format("%.1fs", secondsRemaining), pixelX, pixelY - 5);
            }
        }

        // draw explosions
        if (lastState != null && lastState.explosions() != null) {
            javafx.scene.image.Image explosionImage = AssetManager.getTile(org.boomer.boomergame.objects.core.TileType.EXPLORE);

            for (var explosionState : lastState.explosions()) {
                // Convert grid position to pixel position
                double pixelX = explosionState.x() * GameConfig.TILE_SIZE;
                double pixelY = explosionState.y() * GameConfig.TILE_SIZE;

                gc.drawImage(explosionImage, pixelX, pixelY);
            }
        }

        // draw players
        for (Player player : players) {
            if (!player.isAlive()) continue;

            // Convert player direction to asset manager direction
            AssetManager.Direction direction = switch (player.getDirection()) {
                case UP -> AssetManager.Direction.UP;
                case DOWN -> AssetManager.Direction.DOWN;
                case LEFT -> AssetManager.Direction.LEFT;
                case RIGHT -> AssetManager.Direction.RIGHT;
                default -> AssetManager.Direction.DOWN; // NONE defaults to DOWN
            };

            // Get current animation frame from player
            AssetManager.AnimFrame frame = player.getAnimationFrame();

            // Get player image (playerId should be 1-4)
            javafx.scene.image.Image playerImage = AssetManager.getPlayer(
                    Math.min(player.getId(), 3), // Ensure within 1-3 range
                    direction,
                    frame
            );

            // Draw player at pixel position from server
            double pixelX = player.getX();
            double pixelY = player.getY();

            gc.drawImage(playerImage, pixelX, pixelY);

            // Debug: draw player ID and position
            gc.setFill(Color.WHITE);
            gc.fillText("P" + player.getId() + " (" + (int) pixelX + "," + (int) pixelY + ")", pixelX, pixelY - 5);
        }

        // Debug info
        if (lastState != null) {
            gc.setFill(Color.WHITE);
            gc.fillText("Server Tick: " + lastState.serverTick(), 10, GameConfig.GAMEPLAY_HEIGHT - 10);
        }
    }
}
