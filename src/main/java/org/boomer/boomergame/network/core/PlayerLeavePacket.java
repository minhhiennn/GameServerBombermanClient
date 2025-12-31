package org.boomer.boomergame.network.core;

import java.io.Serializable;

public record PlayerLeavePacket(
        int playerId
) implements Serializable {
}
