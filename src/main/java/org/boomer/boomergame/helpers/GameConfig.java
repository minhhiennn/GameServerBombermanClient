package org.boomer.boomergame.helpers;

public class GameConfig {
    // ==== WINDOW (FULL GAME SIZE) ====
    public static final int WINDOW_WIDTH = 960;
    public static final int WINDOW_HEIGHT = 540;

    // ==== GAMEPLAY AREA (MAP RENDER ZONE) ====
    public static final int GAMEPLAY_WIDTH = 720;
    public static final int GAMEPLAY_HEIGHT = 640;

    // ==== TILE CONFIG (nếu cần) ====
    public static final int TILE_SIZE = 48;

    // ==== MAP DIMENSIONS (cho gameplay zone) ====
    public static final int MAP_COLS = GAMEPLAY_WIDTH / TILE_SIZE;  // 720 / 48 = 15
    public static final int MAP_ROWS = GAMEPLAY_HEIGHT / TILE_SIZE; // 640 / 48 = 13

    private GameConfig() {}
}
