package org.boomer.boomergame.network;

import org.boomer.boomergame.network.core.GameStatePacket;

/**
 * Interface for handling game state updates from server.
 * This breaks circular dependency between NetworkClient and GameStage.
 */
public interface GameStateHandler {

    /**
     * Initialize the local player with server-assigned ID and spawn position
     */
    void initializeLocalPlayer(int playerId, int startX, int startY);

    /**
     * Apply game state received from server (with reconciliation)
     */
    void applyGameState(GameStatePacket state);
}
