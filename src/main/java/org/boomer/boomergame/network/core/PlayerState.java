package org.boomer.boomergame.network.core;

import org.boomer.boomergame.objects.core.Direction;

import java.io.Serializable;

public record PlayerState(int id,
                          int x,           // Grid X (for backward compatibility)
                          int y,           // Grid Y (for backward compatibility)
                          double pixelX,   // Pixel X position for smooth rendering
                          double pixelY,   // Pixel Y position for smooth rendering
                          Direction direction, // Player facing direction
                          boolean alive,
                          int bombPower,
                          int maxBomb) implements Serializable {
}
