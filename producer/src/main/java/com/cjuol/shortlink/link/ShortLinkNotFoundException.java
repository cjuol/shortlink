package com.cjuol.shortlink.link;

public class ShortLinkNotFoundException extends RuntimeException {

    public ShortLinkNotFoundException(String shortCode) {
        super("No link found for short code: " + shortCode);
    }
}
