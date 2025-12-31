package org.boomer.boomergame.network.core;

import java.io.Serializable;

public record ServerHeartbeatPacket(
        long serverTime
) implements Serializable {
}
