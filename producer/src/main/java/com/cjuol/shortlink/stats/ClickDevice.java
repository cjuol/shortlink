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
 * Aggregated click counts by device and browser, written by the Python consumer
 * and read by the stats API. One row per (shortCode, day, device, browser) bucket.
 */
@Entity
@Table(name = "click_devices",
        uniqueConstraints = @UniqueConstraint(columnNames = {"short_code", "day", "device", "browser"}))
public class ClickDevice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "short_code", nullable = false, length = 16)
    private String shortCode;

    @Column(nullable = false)
    private LocalDate day;

    @Column(nullable = false, length = 16)
    private String device;

    @Column(nullable = false, length = 32)
    private String browser;

    @Column(nullable = false)
    private long count;

    protected ClickDevice() {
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

    public String getDevice() {
        return device;
    }

    public String getBrowser() {
        return browser;
    }

    public long getCount() {
        return count;
    }
}
