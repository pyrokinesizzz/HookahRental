package ru.hookahrental.domain;

import java.util.UUID;

public class User {

    private final UUID id;
    private final String username;
    private final String passwordHash;
    private final String role;
    private final UUID customerId;

    public User(
            UUID id,
            String username,
            String passwordHash,
            String role,
            UUID customerId
    ) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.customerId = customerId;
    }

    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}