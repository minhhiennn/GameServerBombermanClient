package org.boomer.boomergame.network.core;

import java.io.Serializable;

public record BombState(int bombId, int x, int y, int ownerId, long remainTime) implements Serializable {
}
