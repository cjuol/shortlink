package com.cjuol.shortlink.link;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateLinkRequest(
        @NotBlank(message = "url is required")
        @Size(max = 2048, message = "url is too long")
        String url
) {
}
