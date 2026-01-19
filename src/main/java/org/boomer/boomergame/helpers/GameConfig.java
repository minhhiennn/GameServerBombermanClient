package org.boomer.boomergame.helpers;

public class GameConfig {
    // ==== WINDOW (FULL GAME SIZE) ====
    public static final int WINDOW_WIDTH = 960;
    public static final int WINDOW_HEIGHT = 540;

    // ==== GAMEPLAY AREA (MAP RENDER ZONE) ====
    public static final int GAMEPLAY_WIDTH = 736;
    public static final int GAMEPLAY_HEIGHT = 512;

    public static final double TITLE_BAR_HEIGHT = 10.0;

    // ==== TILE CONFIG (nếu cần) ====
    public static final int TILE_SIZE = 32;

    // ==== MAP DIMENSIONS (cho gameplay zone) ====
    public static final int MAP_COLS = GAMEPLAY_WIDTH / TILE_SIZE;  // 736 / 32 = 23
    public static final int MAP_ROWS = GAMEPLAY_HEIGHT / TILE_SIZE; // 512 / 32 = 16


    private GameConfig() {
    }
}
