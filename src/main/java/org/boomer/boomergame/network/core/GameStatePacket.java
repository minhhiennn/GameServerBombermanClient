package org.boomer.boomergame.network.core;

import java.io.Serializable;
import java.util.List;

public record GameStatePacket(
        int serverTick,
        List<PlayerState> players,
        List<BombState> bombs,
        List<ExplosionState> explosions,
        List<ItemState> items,
        List<MapChange> mapChanges  // Map updates (destroyed walls, cleared bombs, etc.)
) implements Serializable {
}
