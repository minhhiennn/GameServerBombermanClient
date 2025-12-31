package org.boomer.boomergame.objects.lobby.logic;

public class SessionUser {

    private static User user;

    public static User getUser() {
        return user;
    }

    public static void setUser(User user) {
        SessionUser.user = user;
    }
}
