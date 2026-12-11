package com.cjuol.shortlink.link;

import java.time.Instant;

public record LinkResponse(
        String shortCode,
        String longUrl,
        String shortUrl,
        String qrUrl,
        String qrStatus,
        Instant createdAt
) {
}
