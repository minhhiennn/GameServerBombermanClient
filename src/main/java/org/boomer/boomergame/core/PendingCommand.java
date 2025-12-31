package org.boomer.boomergame.core;

import org.boomer.boomergame.objects.core.Player;
import org.boomer.boomergame.objects.core.PlayerCommand;

// Tracks a command sent to server but not yet acknowledged
public class PendingCommand {
    private final PlayerCommand command;
    private final long timestamp;
    private final Player.PlayerSnapshot snapshotBefore;

    public PendingCommand(PlayerCommand command, Player.PlayerSnapshot snapshotBefore) {
        this.command = command;
        this.timestamp = System.currentTimeMillis();
        this.snapshotBefore = snapshotBefore;
    }

    public PlayerCommand command() {
        return command;
    }

    public long timestamp() {
        return timestamp;
    }

    public Player.PlayerSnapshot snapshotBefore() {
        return snapshotBefore;
    }
}
