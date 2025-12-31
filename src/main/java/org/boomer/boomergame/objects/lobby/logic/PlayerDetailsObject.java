package org.boomer.boomergame.objects.lobby.logic;

public class PlayerDetailsObject {
    String username;
    RoomPlayerRole role;

    public PlayerDetailsObject() {
    }

    public PlayerDetailsObject(String username, RoomPlayerRole role) {
        this.username = username;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public RoomPlayerRole getRole() {
        return role;
    }
}
