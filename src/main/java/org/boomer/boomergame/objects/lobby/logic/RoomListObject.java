package org.boomer.boomergame.objects.lobby.logic;

public class RoomListObject {

    private String roomCode;
    private String ownerUsername;
    private int playerCount;
    private int maxPlayers;

    public RoomListObject() {
    }

    public RoomListObject(String roomCode, String ownerUsername, int playerCount, int maxPlayers) {
        this.roomCode = roomCode;
        this.ownerUsername = ownerUsername;
        this.playerCount = playerCount;
        this.maxPlayers = maxPlayers;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }
}
