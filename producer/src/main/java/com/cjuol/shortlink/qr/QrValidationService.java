package com.cjuol.shortlink.qr;

import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;

/**
 * Valida que un QR decodifique exactamente el contenido esperado. Para el
 * estilo artístico, si la variante completa no se lee, prueba la variante
 * conservadora (menos peso de la imagen).
 */
@Component
public class QrValidationService {

    private final QrEncoder encoder;
    private final SvgQrRenderer renderer;
    private final QrDecoder decoder;

    public QrValidationService(QrEncoder encoder, SvgQrRenderer renderer, QrDecoder decoder) {
        this.encoder = encoder;
        this.renderer = renderer;
        this.decoder = decoder;
    }

    public QrValidationResult validate(String contents, QrStyle style, BufferedImage logo, String fg, String bg) {
        EncodedQr qr = encoder.encode(contents);
        if (decodes(qr, style, logo, fg, bg, QrVariant.FULL, contents)) {
            return QrValidationResult.ok(QrVariant.FULL);
        }
        if (style == QrStyle.ARTISTICO
                && decodes(qr, style, logo, fg, bg, QrVariant.CONSERVATIVE, contents)) {
            return QrValidationResult.ok(QrVariant.CONSERVATIVE);
        }
        return QrValidationResult.invalid();
    }

    private boolean decodes(EncodedQr qr, QrStyle style, BufferedImage logo, String fg, String bg,
                            QrVariant variant, String expected) {
        String svg = renderer.render(qr, style, logo, fg, bg, variant);
        return expected.equals(decoder.decode(svg));
    }
}
