package com.cjuol.shortlink.stats;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

/**
 * Aggregated click counts, written by the Python consumer and read by the stats API.
 * One row per (shortCode, day, referrer) bucket.
 */
@Entity
@Table(name = "click_aggregates",
        uniqueConstraints = @UniqueConstraint(columnNames = {"short_code", "day", "referrer"}))
public class ClickAggregate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "short_code", nullable = false, length = 16)
    private String shortCode;

    @Column(nullable = false)
    private LocalDate day;

    @Column(nullable = false, length = 2048)
    private String referrer;

    @Column(nullable = false)
    private long count;

    protected ClickAggregate() {
    }

    public Long getId() {
        return id;
    }

    public String getShortCode() {
        return shortCode;
    }

    public LocalDate getDay() {
        return day;
    }

    public String getReferrer() {
        return referrer;
    }

    public long getCount() {
        return count;
    }
}
