package com.cjuol.shortlink.stats;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Aggregated click counts by hour of day (0-23), written by the Python consumer
 * and read by the stats API. One row per (shortCode, hour) bucket.
 */
@Entity
@Table(name = "click_hours",
        uniqueConstraints = @UniqueConstraint(columnNames = {"short_code", "hour"}))
public class ClickHour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "short_code", nullable = false, length = 16)
    private String shortCode;

    @Column(nullable = false)
    private int hour;

    @Column(nullable = false)
    private long count;

    protected ClickHour() {
    }

    public Long getId() {
        return id;
    }

    public String getShortCode() {
        return shortCode;
    }

    public int getHour() {
        return hour;
    }

    public long getCount() {
        return count;
    }
}
