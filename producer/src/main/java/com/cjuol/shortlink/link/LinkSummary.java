package com.cjuol.shortlink.link;

import java.time.Instant;

public record LinkSummary(
        String shortCode,
        String longUrl,
        String shortUrl,
        Instant createdAt,
        long totalClicks
) {
}
