package com.cjuol.shortlink.stats;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Aggregated click counts by country (ISO 3166-1 alpha-2), written by the Python
 * consumer and read by the stats API. One row per (shortCode, country) bucket.
 */
@Entity
@Table(name = "click_countries",
        uniqueConstraints = @UniqueConstraint(columnNames = {"short_code", "country"}))
public class ClickCountry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "short_code", nullable = false, length = 16)
    private String shortCode;

    @Column(nullable = false, length = 16)
    private String country;

    @Column(nullable = false)
    private long count;

    protected ClickCountry() {
    }

    public Long getId() {
        return id;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getCountry() {
        return country;
    }

    public long getCount() {
        return count;
    }
}
