package com.cjuol.shortlink.qr;

public enum QrStyle {
    CLASSIC, MARCA, ARTISTICO;

    public static QrStyle from(String value) {
        if (value == null || value.isBlank()) {
            return CLASSIC;
        }
        for (QrStyle s : values()) {
            if (s.name().equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        return CLASSIC;
    }
}
