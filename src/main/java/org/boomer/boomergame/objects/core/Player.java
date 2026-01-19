package org.boomer.boomergame.objects.core;

import org.boomer.boomergame.core.GameMap;
import org.boomer.boomergame.initResource.AssetManager;

public class Player {
    private int id;
    private int gridX;
    private int gridY;

    // Pixel position for smooth movement
    private double x;
    private double y;

    // Player dimensions (from AssetManager: 24x30 pixels)
    private static final int PLAYER_WIDTH = 24;
    private static final int PLAYER_HEIGHT = 30;

    // Tile size (from AssetManager: 32x32 pixels)
    private static final int TILE_SIZE = 32;

    private Direction direction = Direction.NONE;
    private int maxBomb = 1;
    private int activeBomb = 0;
    private boolean alive = true;
    private int bombPower = 2;
    private double speed = 1;
    private static final int MAX_BOMB = 5;
    private static final int MAX_POWER = 5;
    private static final double MAX_SPEED = 3.0;
    private final GameMap gameMap;

    // Track the last bomb grid this player placed (allows them to walk through it)
    private int lastBombGridX = -1;
    private int lastBombGridY = -1;

    // Animation configuration
    private static final long ANIM_FRAME_DURATION_MS = 200; // 200ms per frame

    public Player(int id, int startX, int startY, GameMap gameMap) {
        this.id = id;
        this.gridX = startX;
        this.gridY = startY;
        this.gameMap = gameMap;

        // Initialize pixel position from grid position
        this.x = gridX * TILE_SIZE;
        this.y = gridY * TILE_SIZE;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public Direction getDirection() {
        return direction;
    }

    public void update() {
        if (!alive) {
            return;
        }

        int nextX = gridX;
        int nextY = gridY;

        switch (direction) {
            case UP -> nextY--;
            case DOWN -> nextY++;
            case LEFT -> nextX--;
            case RIGHT -> nextX++;
        }

        if (gameMap.isWalkable(nextX, nextY)) {
            gridX = nextX;
            gridY = nextY;
        }
    }

    /**
     * Move player smoothly based on direction and speed.
     * Uses pixel-based movement with collision detection.
     *
     * @param deltaTime Time elapsed since last frame in seconds
     */
    public void move(double deltaTime) {
        if (!alive || direction == Direction.NONE) {
            return;
        }

        // Calculate movement distance based on speed (pixels per second)
        double moveDistance = speed * 60 * deltaTime; // speed is tiles per second at 60 FPS

        double newX = x;
        double newY = y;

        // Calculate new position based on direction
        switch (direction) {
            case UP -> newY -= moveDistance;
            case DOWN -> newY += moveDistance;
            case LEFT -> newX -= moveDistance;
            case RIGHT -> newX += moveDistance;
        }

        // Check collision before moving
        if (!checkCollisionObject(newX, newY)) {
            x = newX;
            y = newY;

            // Update grid position based on new pixel position
            gridX = (int) (x / TILE_SIZE);
            gridY = (int) (y / TILE_SIZE);
        }
    }

    /**
     * Check if player collides with any game objects at the given position.
     * Uses bounding box collision detection against the tile map.
     *
     * @param newX New X position in pixels
     * @param newY New Y position in pixels
     * @return true if collision detected, false otherwise
     */
    public boolean checkCollisionObject(double newX, double newY) {
        // Calculate player bounding box
        double playerLeft = newX;
        double playerRight = newX + PLAYER_WIDTH;
        double playerTop = newY;
        double playerBottom = newY + PLAYER_HEIGHT;

        // Check all tiles that the player bounding box overlaps with
        int startGridX = (int) (playerLeft / TILE_SIZE);
        int endGridX = (int) (playerRight / TILE_SIZE);
        int startGridY = (int) (playerTop / TILE_SIZE);
        int endGridY = (int) (playerBottom / TILE_SIZE);

        // Calculate player's current grid position (center point)
        int playerCenterGridX = (int) Math.round((newX + PLAYER_WIDTH / 2.0) / TILE_SIZE);
        int playerCenterGridY = (int) Math.round((newY + PLAYER_HEIGHT / 2.0) / TILE_SIZE);

        for (int gy = startGridY; gy <= endGridY; gy++) {
            for (int gx = startGridX; gx <= endGridX; gx++) {
                // Check map bounds
                if (!gameMap.inBounds(gx, gy)) {
                    return true; // Collision with map boundary
                }

                // Get tile type at this position
                TileType tile = gameMap.getTileForLogic(gy, gx);

                // Check collision based on tile type
                if (tile == TileType.HARD_WALL || tile == TileType.SOFT_WALL) {
                    return true; // Collision with wall
                }

                // Bomb collision: player is blocked UNLESS they just placed this bomb
                // and haven't left the grid yet
                if (tile == TileType.BOMB) {
                    // Check if this is the bomb this player just placed
                    // Player can walk through the bomb they just placed until they leave its grid
                    if (gx == lastBombGridX && gy == lastBombGridY) {
                        // Check if player center is still in the bomb grid
                        if (playerCenterGridX == lastBombGridX && playerCenterGridY == lastBombGridY) {
                            // Player is still in the bomb grid, allow movement
                            continue;
                        } else {
                            // Player has left the bomb grid, clear tracking
                            lastBombGridX = -1;
                            lastBombGridY = -1;
                        }
                    }
                    // Not the player's bomb, or they've left the grid - block movement
                    return true; // Collision with bomb
                }
            }
        }

        return false; // No collision
    }

    // Create snapshot for prediction/rollback
    public PlayerSnapshot createSnapshot() {
        return new PlayerSnapshot(id, gridX, gridY, direction, alive);
    }

    // Restore from snapshot (for rollback)
    public void restoreSnapshot(PlayerSnapshot snapshot) {
        this.gridX = snapshot.gridX();
        this.gridY = snapshot.gridY();
        this.direction = snapshot.direction();
        this.alive = snapshot.alive();
        // Sync pixel position with restored grid position
        this.x = gridX * TILE_SIZE;
        this.y = gridY * TILE_SIZE;
    }

    // Set position directly (for server reconciliation)
    public void setGridPosition(int x, int y) {
        this.gridX = x;
        this.gridY = y;
        // Sync pixel position with grid position
        this.x = gridX * TILE_SIZE;
        this.y = gridY * TILE_SIZE;
    }

    // Set pixel position from server (for smooth rendering)
    public void setPixelPosition(double pixelX, double pixelY) {
        this.x = pixelX;
        this.y = pixelY;
        // Update grid position based on pixel position
        this.gridX = (int) (x / TILE_SIZE);
        this.gridY = (int) (y / TILE_SIZE);
    }

    // Set alive state (for server reconciliation)
    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public int getGridX() {
        return gridX;
    }

    public int getGridY() {
        return gridY;
    }

    // Pixel position getters for smooth rendering
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getPlayerWidth() {
        return PLAYER_WIDTH;
    }

    public int getPlayerHeight() {
        return PLAYER_HEIGHT;
    }

    public int getTileSize() {
        return TILE_SIZE;
    }

    public boolean isAlive() {
        return alive;
    }

    public void die() {
        alive = false;
        maxBomb = 1;
        bombPower = 1;
        speed = 1.0;
    }

    public boolean canPlaceBomb() {
        return alive && activeBomb < maxBomb;
    }

    public void onBombPlaced() {
        activeBomb++;
    }

    public void onBombExploded() {
        if (activeBomb > 0) {
            activeBomb--;
        }
    }

    public int getBombPower() {
        return bombPower;
    }

    public void pickItem(Item item) {
        if (!isAlive()) {
            return;
        }

        switch (item.getType()) {
            case EXTRA_BOMB -> {
                if (maxBomb < MAX_BOMB) {
                    maxBomb++;
                }
            }
            case POWER_UP -> {
                if (bombPower < MAX_POWER) {
                    bombPower++;
                }
            }
            case SPEED_UP -> {
                if (speed < MAX_SPEED) {
                    speed += 1;
                }
            }
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /**
     * Get the current animation frame based on player movement.
     * F2 is the default standing frame (when not moving).
     * When moving, cycles through F1 -> F2 -> F3 -> F1... based on global time.
     *
     * @return Current animation frame
     */
    public AssetManager.AnimFrame getAnimationFrame() {
        // If not moving, use default standing frame (F2)
        if (direction == Direction.NONE) {
            return AssetManager.AnimFrame.F2;
        }

        // Calculate current animation frame based on global time
        // All players will be synchronized
        long currentTime = System.currentTimeMillis();
        int frameIndex = (int) ((currentTime / ANIM_FRAME_DURATION_MS) % 3);

        return switch (frameIndex) {
            case 0 -> AssetManager.AnimFrame.F1;
            case 1 -> AssetManager.AnimFrame.F2;
            default -> AssetManager.AnimFrame.F3;
        };
    }

    // Snapshot record class for prediction
    public record PlayerSnapshot(int id, int gridX, int gridY, Direction direction, boolean alive) {}

    /**
     * Set the grid position of the bomb this player just placed.
     * This allows the player to walk through the bomb until they leave its grid.
     *
     * @param gridX Grid X position of the bomb
     * @param gridY Grid Y position of the bomb
     */
    public void setLastBombGrid(int gridX, int gridY) {
        this.lastBombGridX = gridX;
        this.lastBombGridY = gridY;
    }
}
