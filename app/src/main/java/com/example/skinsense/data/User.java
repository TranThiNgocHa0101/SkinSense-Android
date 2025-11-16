package com.example.skinsense.data;

public class User {
    public String username;
    public String email;
    public String phone;
    public String passwordHash;

    public User() {

    }

    public User(String username, String email, String phone, String passwordHash) {
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
    }
}
