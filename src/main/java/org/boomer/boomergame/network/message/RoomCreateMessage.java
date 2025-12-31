package org.boomer.boomergame.network.message;

public class RoomCreateMessage extends BaseMessage {
    public RoomCreateMessage(String roomCode, String userName) {
        super(RoomEnum.CREATE, roomCode, userName);
    }
}
