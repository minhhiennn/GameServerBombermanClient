package org.boomer.boomergame.network.message;

public class RoomJoinMessage extends BaseMessage {
    public RoomJoinMessage(String roomCode, String userName) {
        super(RoomEnum.JOIN, roomCode, userName);
    }
}
