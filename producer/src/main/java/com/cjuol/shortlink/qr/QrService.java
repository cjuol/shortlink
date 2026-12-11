package com.cjuol.shortlink.qr;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;

/**
 * Orquesta codificación (ZXing) + renderizado (SVG). Produce el SVG final.
 */
@Service
public class QrService {

    private final QrEncoder encoder;
    private final SvgQrRenderer renderer;

    public QrService(QrEncoder encoder, SvgQrRenderer renderer) {
        this.encoder = encoder;
        this.renderer = renderer;
    }

    public String svg(String contents, QrStyle style, byte[] logo, String fgColor, String bgColor, QrVariant variant) {
        EncodedQr qr = encoder.encode(contents);
        BufferedImage logoImage = decodeLogo(logo);
        return renderer.render(qr, style, logoImage, fgColor, bgColor, variant);
    }

    private BufferedImage decodeLogo(byte[] logo) {
        if (logo == null || logo.length == 0) {
            return null;
        }
        try {
            return ImageIO.read(new ByteArrayInputStream(logo));
        } catch (IOException e) {
            return null;
        }
    }
}
