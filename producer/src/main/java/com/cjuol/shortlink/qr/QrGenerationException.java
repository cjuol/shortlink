package com.cjuol.shortlink.qr;

public class QrGenerationException extends RuntimeException {

    public QrGenerationException(String contents, Throwable cause) {
        super("failed to generate QR code for: " + contents, cause);
    }
}
