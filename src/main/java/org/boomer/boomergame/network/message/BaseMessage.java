package org.boomer.boomergame.network.message;

public class BaseMessage {
    private RoomEnum type;
    private String roomCode;
    private String userName;

    public BaseMessage(RoomEnum type, String roomCode, String userName) {
        this.type = type;
        this.roomCode = roomCode;
        this.userName = userName;
    }

    public RoomEnum getType() {
        return type;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getUserName() {
        return userName;
    }
}
