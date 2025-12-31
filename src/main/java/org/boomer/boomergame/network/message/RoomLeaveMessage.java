package org.boomer.boomergame.network.message;

public class RoomLeaveMessage extends BaseMessage {
    private boolean ownerLeaving;

    public RoomLeaveMessage(String roomCode, String userName, boolean ownerLeaving) {
        super(RoomEnum.LEAVE, roomCode, userName);
        this.ownerLeaving = ownerLeaving;
    }

    public boolean isOwnerLeaving() {
        return ownerLeaving;
    }
}
