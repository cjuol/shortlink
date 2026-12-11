package com.cjuol.shortlink.invitation;

import java.time.Instant;

public record InvitationResponse(String code, boolean used, String usedBy, Instant createdAt) {
}
