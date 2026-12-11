package com.cjuol.shortlink.link;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "links")
public class Link {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 16)
    private String shortCode;

    @Column(nullable = false, length = 2048)
    private String longUrl;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(columnDefinition = "bytea")
    private byte[] logo;

    @Column(length = 7)
    private String fgColor;

    @Column(length = 7)
    private String bgColor;

    @Column(length = 16)
    private String style;

    protected Link() {
    }

    public Link(String shortCode, String longUrl) {
        this(shortCode, longUrl, null, null, null, null);
    }

    public Link(String shortCode, String longUrl, byte[] logo, String fgColor, String bgColor) {
        this(shortCode, longUrl, logo, fgColor, bgColor, null);
    }

    public Link(String shortCode, String longUrl, byte[] logo, String fgColor, String bgColor, String style) {
        this.shortCode = shortCode;
        this.longUrl = longUrl;
        this.logo = logo;
        this.fgColor = fgColor;
        this.bgColor = bgColor;
        this.style = style;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getLongUrl() {
        return longUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public byte[] getLogo() {
        return logo;
    }

    public String getFgColor() {
        return fgColor;
    }

    public String getBgColor() {
        return bgColor;
    }

    public String getStyle() {
        return style;
    }
}
