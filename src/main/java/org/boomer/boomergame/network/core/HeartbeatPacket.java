package org.boomer.boomergame.network.core;

import java.io.Serializable;

public record HeartbeatPacket(long time) implements Serializable {
}
