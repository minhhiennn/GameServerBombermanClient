package org.boomer.boomergame.objects.lobby.logic;

import java.util.List;

public class RoomDetailsObject {
    String roomCode;
    List<PlayerDetailsObject> players;

    public RoomDetailsObject() {
    }

    public RoomDetailsObject(String roomCode, List<PlayerDetailsObject> players) {
        this.roomCode = roomCode;
        this.players = players;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public List<PlayerDetailsObject> getPlayers() {
        return players;
    }
}
