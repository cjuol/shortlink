package com.cjuol.shortlink.stats;

import java.util.List;

public record ClickStats(
        String shortCode,
        long totalClicks,
        List<DailyCount> byDay,
        List<ReferrerCount> byReferrer,
        List<DeviceCount> byDevice,
        List<BrowserCount> byBrowser
) {

    public record DailyCount(String day, long clicks) {
    }

    public record ReferrerCount(String referrer, long clicks) {
    }

    public record DeviceCount(String device, long clicks) {
    }

    public record BrowserCount(String browser, long clicks) {
    }
}
