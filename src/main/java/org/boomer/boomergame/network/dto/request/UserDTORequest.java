package org.boomer.boomergame.network.dto.request;

public class UserDTORequest {
    private String username;
    private String password;

    public UserDTORequest() {
    }

    public UserDTORequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
