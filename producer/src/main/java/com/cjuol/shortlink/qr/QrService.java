package com.cjuol.shortlink.qr;

import com.cjuol.shortlink.link.InvalidLogoException;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

@Service
public class QrService {

    private static final int SIZE = 300;
    private static final int DEFAULT_FG = 0x000000;
    private static final int DEFAULT_BG = 0xFFFFFF;

    private static final Map<EncodeHintType, Object> HINTS = new EnumMap<>(EncodeHintType.class);

    static {
        HINTS.put(EncodeHintType.MARGIN, 1);
        // Nivel H (~30% recuperable) para tolerar el logo superpuesto.
        HINTS.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
    }

    public byte[] png(String contents, byte[] logo, String fgColor, String bgColor) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(contents, BarcodeFormat.QR_CODE, SIZE, SIZE, HINTS);
            int fg = parseColor(fgColor, DEFAULT_FG);
            int bg = parseColor(bgColor, DEFAULT_BG);
            BufferedImage image = render(matrix, fg, bg);
            if (logo != null && logo.length > 0) {
                overlayLogo(image, logo, bg);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", out);
            return out.toByteArray();
        } catch (WriterException | IOException e) {
            throw new QrGenerationException(contents, e);
        }
    }

    private BufferedImage render(BitMatrix matrix, int fg, int bg) {
        int w = matrix.getWidth();
        int h = matrix.getHeight();
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        int fgOpaque = 0xFF000000 | fg;
        int bgOpaque = 0xFF000000 | bg;
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                image.setRGB(x, y, matrix.get(x, y) ? fgOpaque : bgOpaque);
            }
        }
        return image;
    }

    private void overlayLogo(BufferedImage qr, byte[] logoBytes, int bg) throws IOException {
        BufferedImage logo = ImageIO.read(new ByteArrayInputStream(logoBytes));
        if (logo == null) {
            throw new InvalidLogoException("logo is not a valid image");
        }
        int size = qr.getWidth();
        int box = (int) Math.round(size * 0.22);
        int pad = Math.max(2, box / 10);

        int dw = box;
        int dh = box;
        double ratio = (double) logo.getWidth() / logo.getHeight();
        if (ratio >= 1.0) {
            dh = (int) Math.round(box / ratio);
        } else {
            dw = (int) Math.round(box * ratio);
        }

        int x = (size - dw) / 2;
        int y = (size - dh) / 2;

        Graphics2D g = qr.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setColor(new Color(bg));
            g.fillRoundRect(x - pad, y - pad, dw + pad * 2, dh + pad * 2, pad * 2, pad * 2);
            g.drawImage(logo, x, y, dw, dh, null);
        } finally {
            g.dispose();
        }
    }

    private int parseColor(String hex, int defaultRgb) {
        if (hex == null || hex.isBlank()) {
            return defaultRgb;
        }
        return Integer.parseInt(hex.substring(1), 16);
    }
}
