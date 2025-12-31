package org.boomer.boomergame.network.core;

import java.io.Serializable;

public record PlayerJoinPacket(
        int playerId,
        String playerName
) implements Serializable {
}
