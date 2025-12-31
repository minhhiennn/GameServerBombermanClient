package org.boomer.boomergame.objects.core;

import org.boomer.boomergame.core.GameMap;

public class Player {
    private int id;
    private int gridX;
    private int gridY;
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

    public Player(int id, int startX, int startY, GameMap gameMap) {
        this.id = id;
        this.gridX = startX;
        this.gridY = startY;
        this.gameMap = gameMap;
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
    }

    // Set position directly (for server reconciliation)
    public void setGridPosition(int x, int y) {
        this.gridX = x;
        this.gridY = y;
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

    // Snapshot record class for prediction
    public record PlayerSnapshot(int id, int gridX, int gridY, Direction direction, boolean alive) {}
}
