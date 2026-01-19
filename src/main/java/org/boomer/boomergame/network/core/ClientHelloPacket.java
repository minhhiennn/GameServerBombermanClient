package org.boomer.boomergame.network.core;

import java.io.Serializable;

public record ClientHelloPacket(String clientVersion,
                                String playerName, String roomCode) implements Serializable {
}
