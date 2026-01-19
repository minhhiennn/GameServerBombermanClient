package org.boomer.boomergame.objects.core;

public enum TileType {
    EMPTY(0),
    HARD_WALL(1),
    SOFT_WALL(2),
    BOMB(3),
    EXPLORE(4);

    public final int code;

    TileType(int code) {
        this.code = code;
    }

    public static TileType fromCode(int code) {
        for (TileType t : values()) {
            if (t.code == code) return t;
        }
        throw new IllegalArgumentException("Unknown tile code: " + code);
    }

    public static int getCode(TileType type) {
        return type.code;
    }
}
