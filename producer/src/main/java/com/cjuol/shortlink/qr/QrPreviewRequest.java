package com.cjuol.shortlink.qr;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record QrPreviewRequest(
        @NotBlank(message = "data is required")
        @Size(max = 1024, message = "data is too long")
        String data,

        String logo,

        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "fgColor must be #RRGGBB")
        String fgColor,

        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "bgColor must be #RRGGBB")
        String bgColor,

        String style
) {
}
