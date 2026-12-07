package com.parking.parkinglot.entities;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "remember_me_tokens")
public class RememberMeToken implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "username", nullable = false, length = 100)
    private String username;

    @Column(name = "expires_at", nullable = false)
    private long expiresAt;

    public RememberMeToken() {
    }

    public RememberMeToken(String tokenHash, String username, long expiresAt) {
        this.tokenHash = tokenHash;
        this.username = username;
        this.expiresAt = expiresAt;
    }

    public String getUsername() {
        return username;
    }

    public long getExpiresAt() {
        return expiresAt;
    }
}
