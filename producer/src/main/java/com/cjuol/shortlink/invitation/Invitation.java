package com.cjuol.shortlink.invitation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "invitations")
public class Invitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String code;

    @Column(nullable = false)
    private boolean used;

    @Column(length = 255)
    private String usedBy;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Invitation() {
    }

    public Invitation(String code) {
        this.code = code;
        this.used = false;
        this.createdAt = Instant.now();
    }

    public void markUsed(String email) {
        this.used = true;
        this.usedBy = email;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public boolean isUsed() {
        return used;
    }

    public String getUsedBy() {
        return usedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
