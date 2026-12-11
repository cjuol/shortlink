package com.cjuol.shortlink.event;

import java.time.Instant;

/**
 * Emitted every time a short link is resolved, so a consumer can aggregate click analytics.
 */
public record ClickEvent(
        String shortCode,
        Instant clickedAt,
        String referrer,
        String userAgent,
        String ip
) {
}
