package com.cjuol.shortlink.stats;

import java.util.List;

public record ClickStats(
        String shortCode,
        long totalClicks,
        List<DailyCount> byDay,
        List<ReferrerCount> byReferrer
) {

    public record DailyCount(String day, long clicks) {
    }

    public record ReferrerCount(String referrer, long clicks) {
    }
}
