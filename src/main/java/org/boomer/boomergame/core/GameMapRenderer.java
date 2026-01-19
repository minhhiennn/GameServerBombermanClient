package org.boomer.boomergame.core;

import javafx.scene.canvas.GraphicsContext;
import org.boomer.boomergame.helpers.GameConfig;
import org.boomer.boomergame.initResource.AssetManager;
import org.boomer.boomergame.objects.core.TileType;

public class GameMapRenderer {
    public void draw(GraphicsContext gc, GameMap map) {
        for (int col = 0; col < map.getCols(); col++) {
            for (int row = 0; row < map.getRows(); row++) {

                TileType type = map.getTileForRender(row, col);
                if (type == TileType.EMPTY) continue;

                gc.drawImage(
                        AssetManager.getTile(type),
                        col * GameConfig.TILE_SIZE, // X
                        row * GameConfig.TILE_SIZE  // Y
                );
            }
        }
    }
}
