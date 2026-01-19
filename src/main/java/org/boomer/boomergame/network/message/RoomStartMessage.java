package org.boomer.boomergame.network.message;

public class RoomStartMessage {
    private RoomEnum type = RoomEnum.START;
    private String roomCode;
    private int matchId;

    private String gameServerHost;
    private int gameServerPort;

    public RoomStartMessage(String roomCode, int matchId, String gameServerHost, int gameServerPort) {
        this.roomCode = roomCode;
        this.matchId = matchId;
        this.gameServerHost = gameServerHost;
        this.gameServerPort = gameServerPort;
    }

    public RoomEnum getType() {
        return type;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public int getMatchId() {
        return matchId;
    }

    public String getGameServerHost() {
        return gameServerHost;
    }

    public int getGameServerPort() {
        return gameServerPort;
    }
}
