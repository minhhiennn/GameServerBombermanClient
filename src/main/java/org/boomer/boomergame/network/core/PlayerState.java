package org.boomer.boomergame.network.core;

import java.io.Serializable;

public record PlayerState(int id,
                          int x,
                          int y,
                          boolean alive,
                          int bombPower,
                          int maxBomb) implements Serializable {
}
