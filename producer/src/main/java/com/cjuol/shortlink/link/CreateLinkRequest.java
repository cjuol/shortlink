package com.cjuol.shortlink.link;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateLinkRequest(
        @NotBlank(message = "url is required")
        @Size(max = 2048, message = "url is too long")
        String url,

        String logo,

        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "fgColor must be #RRGGBB")
        String fgColor,

        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "bgColor must be #RRGGBB")
        String bgColor,

        String style
) {
}
