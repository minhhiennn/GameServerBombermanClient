package org.boomer.boomergame.network.core;

import java.io.Serializable;

public record ExplosionState(int x, int y, int remainTime) implements Serializable {
}
