package org.boomer.boomergame.core;

import org.boomer.boomergame.objects.core.TileType;

public class GameMap {

    private final TileType[][] map = {
            // 0        1              2              3              4              5              6
            {TileType.WALL_HARD, TileType.WALL_HARD, TileType.WALL_HARD, TileType.WALL_HARD, TileType.WALL_HARD, TileType.WALL_HARD, TileType.WALL_HARD}, // y = 0
            {TileType.WALL_HARD, TileType.EMPTY, TileType.EMPTY, TileType.EMPTY, TileType.EMPTY, TileType.EMPTY, TileType.WALL_HARD}, // y = 1  <-- spawn (1,1) & (5,1)
            {TileType.WALL_HARD, TileType.EMPTY, TileType.WALL_HARD, TileType.WALL_HARD, TileType.WALL_HARD, TileType.EMPTY, TileType.WALL_HARD}, // y = 2
            {TileType.WALL_HARD, TileType.EMPTY, TileType.EMPTY, TileType.EMPTY, TileType.EMPTY, TileType.EMPTY, TileType.WALL_HARD}, // y = 3  <-- spawn (1,3) & (5,3)
            {TileType.WALL_HARD, TileType.WALL_HARD, TileType.WALL_HARD, TileType.WALL_HARD, TileType.WALL_HARD, TileType.WALL_HARD, TileType.WALL_HARD}  // y = 4
    };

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

    public TileType getTile(int x, int y) {
        if (!inBounds(x, y)) return TileType.WALL_HARD;
        return map[y][x];
    }

    public boolean hasBomb(int x, int y) {
        if (!inBounds(x, y)) return false;
        return map[y][x] == TileType.BOMB;
    }

    public void setBomb(int x, int y) {
        if (!inBounds(x, y)) return;
        map[y][x] = TileType.BOMB;
    }

    public void clearBomb(int x, int y) {
        if (!inBounds(x, y)) return;
        map[y][x] = TileType.EMPTY;
    }

    public boolean isHardWall(int x, int y) {
        return inBounds(x, y) && map[y][x] == TileType.WALL_HARD;
    }

    public boolean isSoftWall(int x, int y) {
        return inBounds(x, y) && map[y][x] == TileType.WALL_SOFT;
    }

    public void destroySoftWall(int x, int y) {
        if (isSoftWall(x, y)) {
            map[y][x] = TileType.EMPTY;
        }
    }

    public TileType[][] getMapData() {
        return map;
    }
}
