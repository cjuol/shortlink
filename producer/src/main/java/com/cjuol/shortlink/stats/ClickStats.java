package com.cjuol.shortlink.stats;

import java.util.List;

public record ClickStats(
        String shortCode,
        long totalClicks,
        List<DailyCount> byDay,
        List<HourCount> byHour,
        List<ReferrerCount> byReferrer,
        List<DeviceCount> byDevice,
        List<BrowserCount> byBrowser,
        List<CountryCount> byCountry
) {

    public record DailyCount(String day, long clicks) {
    }

    public record HourCount(int hour, long clicks) {
    }

    public record ReferrerCount(String referrer, long clicks) {
    }

    public record DeviceCount(String device, long clicks) {
    }

    public record BrowserCount(String browser, long clicks) {
    }

    public record CountryCount(String country, long clicks) {
    }
}
