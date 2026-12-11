package com.cjuol.shortlink.qr;

/** Variante de render del estilo artístico (semitono). */
public enum QrVariant {
    /** Centro conserva el bit y los 8 submódulos reproducen la imagen. */
    FULL,
    /** Centro + cruz (5 submódulos) conservan el bit; solo las 4 esquinas reproducen la imagen. */
    CONSERVATIVE
}
