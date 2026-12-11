package com.cjuol.shortlink.link;

import com.cjuol.shortlink.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

    @Column(length = 16)
    private String qrVariant;

    @Column(columnDefinition = "boolean not null default true")
    private boolean qrValid = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    protected Link() {
    }

    public Link(String shortCode, String longUrl) {
        this(shortCode, longUrl, null, null, null, null);
    }

    public Link(String shortCode, String longUrl, byte[] logo, String fgColor, String bgColor) {
        this(shortCode, longUrl, logo, fgColor, bgColor, null);
    }

    public Link(String shortCode, String longUrl, byte[] logo, String fgColor, String bgColor, String style) {
        this(shortCode, longUrl, logo, fgColor, bgColor, style, null, true);
    }

    public Link(String shortCode, String longUrl, byte[] logo, String fgColor, String bgColor, String style,
                String qrVariant, boolean qrValid) {
        this.shortCode = shortCode;
        this.longUrl = longUrl;
        this.logo = logo;
        this.fgColor = fgColor;
        this.bgColor = bgColor;
        this.style = style;
        this.qrVariant = qrVariant;
        this.qrValid = qrValid;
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

    public void setLongUrl(String longUrl) {
        this.longUrl = longUrl;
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

    public String getQrVariant() {
        return qrVariant;
    }

    public boolean isQrValid() {
        return qrValid;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }
}
