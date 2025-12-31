package org.boomer.boomergame.network.core;

import java.io.Serializable;

public record ServerWelcomePacket(
        int playerId,
        int roomId,
        String playerName,
        long serverTime,
        int startX,
        int startY
) implements Serializable {
}
