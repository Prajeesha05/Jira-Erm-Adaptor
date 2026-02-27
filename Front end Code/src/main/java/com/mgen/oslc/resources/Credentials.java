package com.mgen.oslc.resources;

public class Credentials {
    private String username;
    private String password;
    private long timestamp = ConnectionHelper.getTimeStamp();

    public Credentials() {
        super();
    }

    public Credentials(String userName, String password) {
        this.username = userName;
        this.password = password;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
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