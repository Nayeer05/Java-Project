package com.flightmonitor.model;

import java.time.LocalDateTime;

/**
 * Represents a registered application user.
 * Demonstrates encapsulation: fields are private, accessed only via getters.
 * The password is always stored/passed as a hash, never plain text.
 */
public class User {

    private int id;
    private String username;
    private String passwordHash;
    private LocalDateTime createdAt;

    public User(int id, String username, String passwordHash, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    /** Convenience constructor for a new (not-yet-persisted) user. */
    public User(String username, String passwordHash) {
        this(0, username, passwordHash, LocalDateTime.now());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "'}";
    }
}
