package org.boomer.boomergame.core;

import org.boomer.boomergame.objects.core.TileType;

public class GameMap {

    private final TileType[][] map;

    public GameMap(TileType[][] map) {
        this.map = map;
        System.out.println("Cac " + map.length);
        System.out.println("Cac " + map[0].length);
    }

    public boolean inBounds(int x, int y) {
        return x >= 0
                && y >= 0
                && y < map.length
                && x < map[0].length;
    }

    public boolean isWalkable(int x, int y) {
        if (!inBounds(x, y)) return false;
        return map[y][x] == TileType.EMPTY;
    }

    public TileType getTileForLogic(int row, int col) {
        if (!inBounds(row, col)) return TileType.HARD_WALL;
        return map[row][col];
    }

    // Apply map change from server
    public void setTile(int x, int y, TileType tileType) {
        if (!inBounds(x, y)) return;
        map[y][x] = tileType;
    }

    public TileType getTileForRender(int row, int col) {
        return map[row][col];
    }

    public int getRows() {
        return map.length;
    }

    public int getCols() {
        return map[0].length;
    }
}
