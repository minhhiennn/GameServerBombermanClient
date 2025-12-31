package org.boomer.boomergame.network.core;

import org.boomer.boomergame.objects.core.PlayerCommand;

import java.io.Serializable;

public record PlayerInputPacket(
        int playerId,
        PlayerCommand command,
        long clientTime
) implements Serializable {}
