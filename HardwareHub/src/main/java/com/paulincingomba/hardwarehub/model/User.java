package com.paulincingomba.hardwarehub.model;

public class User {

    private int userId;
    private String name;
    private String username;   // email 
    private String password;
    private String role;

    // No-arg constructor required by JSON Binding
    public User() {
    }

    public User(int userId, String name, String username,
            String password, String role) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Getters
    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    // Setters
    public void setUserId(int v) {
        this.userId = v;
    }

    public void setName(String v) {
        this.name = v;
    }

    public void setUsername(String v) {
        this.username = v;
    }

    public void setPassword(String v) {
        this.password = v;
    }

    public void setRole(String v) {
        this.role = v;
    }
}
