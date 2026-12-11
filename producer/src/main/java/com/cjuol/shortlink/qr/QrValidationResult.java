package com.cjuol.shortlink.qr;

/** Resultado de validar que un QR decodifica exactamente el contenido esperado. */
public record QrValidationResult(boolean valid, QrVariant variant) {

    public static QrValidationResult ok(QrVariant variant) {
        return new QrValidationResult(true, variant);
    }

    public static QrValidationResult invalid() {
        return new QrValidationResult(false, null);
    }
}
