package com.cjuol.shortlink.qr;

import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Locale;

/**
 * Renderiza la matriz lógica a SVG, por estilo: clásico (cuadrados), marca
 * (módulos de datos redondeados + logo centrado) y artístico (logo por
 * semitono 3x3). Las zonas funcionales se dibujan siempre sólidas.
 *
 * Se dibuja en una rejilla de submódulos (SCALE=3 por módulo) con coordenadas
 * enteras, para que cada módulo/submódulo caiga en píxeles enteros y no haya
 * suavizado que rompa la decodificación.
 */
@Component
public class SvgQrRenderer {

    public static final int QUIET_ZONE = 4;
    public static final int SCALE = 3;
    public static final int SUB_PX = 6;

    private static final double CORNER_RADIUS = 0.4;
    private static final double LOGO_FRACTION = 0.18;

    public String render(EncodedQr qr, QrStyle style, BufferedImage logo, String fgColor, String bgColor) {
        return render(qr, style, logo, fgColor, bgColor, QrVariant.FULL);
    }

    public String render(EncodedQr qr, QrStyle style, BufferedImage logo, String fgColor, String bgColor,
                         QrVariant variant) {
        // El estilo artístico ignora los colores del usuario: reproduce los colores de la
        // imagen y usa negro/blanco solo para el bit lógico (contraste que se lee).
        boolean artistico = style == QrStyle.ARTISTICO;
        String fg = artistico ? "#000000" : color(fgColor, "#000000");
        String bg = artistico ? "#ffffff" : color(bgColor, "#ffffff");
        int dimension = qr.dimension();
        int total = (dimension + 2 * QUIET_ZONE) * SCALE;

        int[][] halftone = null;
        if (artistico && logo != null) {
            halftone = buildHalftone(logo, 3 * dimension);
        }

        StringBuilder sb = new StringBuilder(4096);
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" xmlns:xlink=\"http://www.w3.org/1999/xlink\" width=\"")
                .append(total * SUB_PX).append("\" height=\"").append(total * SUB_PX)
                .append("\" viewBox=\"0 0 ").append(total).append(' ').append(total)
                .append("\" shape-rendering=\"crispEdges\">");
        sb.append("<rect width=\"").append(total).append("\" height=\"").append(total)
                .append("\" fill=\"").append(bg).append("\"/>");

        int ox = QUIET_ZONE * SCALE;
        for (int y = 0; y < dimension; y++) {
            for (int x = 0; x < dimension; x++) {
                boolean dark = qr.isDark(x, y);
                int px = ox + x * SCALE;
                int py = ox + y * SCALE;
                if (qr.isFunctional(x, y)) {
                    if (dark) {
                        rect(sb, px, py, SCALE, SCALE, fg);
                    }
                    continue;
                }
                switch (style) {
                    case CLASSIC -> {
                        if (dark) {
                            rect(sb, px, py, SCALE, SCALE, fg);
                        }
                    }
                    case MARCA -> {
                        if (dark) {
                            roundedRect(sb, px, py, SCALE, SCALE, SCALE * CORNER_RADIUS, fg);
                        }
                    }
                    case ARTISTICO -> {
                        if (halftone == null) {
                            if (dark) {
                                rect(sb, px, py, SCALE, SCALE, fg);
                            }
                        } else {
                            renderHalftone(sb, px, py, x, y, dark, halftone, fg, bg, variant);
                        }
                    }
                }
            }
        }

        if (style == QrStyle.MARCA && logo != null) {
            appendLogo(sb, logo, total, bg);
        }

        sb.append("</svg>");
        return sb.toString();
    }

    private void renderHalftone(StringBuilder sb, int px, int py, int mx, int my,
                                boolean dark, int[][] halftone, String fg, String bg, QrVariant variant) {
        for (int sy = 0; sy < SCALE; sy++) {
            for (int sx = 0; sx < SCALE; sx++) {
                // FULL: solo el centro es el bit lógico. CONSERVATIVE: centro + cruz (5) son lógicos,
                // solo las 4 esquinas reproducen la imagen (menos peso de la imagen).
                boolean logical = variant == QrVariant.CONSERVATIVE
                        ? (sx == 1 || sy == 1)
                        : (sx == 1 && sy == 1);
                String fill;
                if (logical) {
                    fill = dark ? fg : bg;
                } else {
                    fill = colorHex(halftone[3 * my + sy][3 * mx + sx]);
                }
                roundedRect(sb, px + sx, py + sy, 1, 1, CORNER_RADIUS, fill);
            }
        }
    }

    private int[][] buildHalftone(BufferedImage logo, int size) {
        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = scaled.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(logo, 0, 0, size, size, null);
        } finally {
            g.dispose();
        }
        int[][] ht = new int[size][size];
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                ht[y][x] = scaled.getRGB(x, y) & 0xFFFFFF;
            }
        }
        return ht;
    }

    private String colorHex(int rgb) {
        return String.format(Locale.ROOT, "#%06X", rgb);
    }

    private void appendLogo(StringBuilder sb, BufferedImage logo, int total, String bg) {
        double logoSize = total * LOGO_FRACTION;
        double ratio = (double) logo.getWidth() / logo.getHeight();
        double w = logoSize;
        double h = logoSize;
        if (ratio >= 1.0) {
            h = logoSize / ratio;
        } else {
            w = logoSize * ratio;
        }
        double x = (total - w) / 2.0;
        double y = (total - h) / 2.0;
        double pad = logoSize * 0.12;
        String uri = dataUri(logo);
        sb.append("<rect x=\"").append(num(x - pad)).append("\" y=\"").append(num(y - pad))
                .append("\" width=\"").append(num(w + 2 * pad)).append("\" height=\"").append(num(h + 2 * pad))
                .append("\" rx=\"").append(num(pad)).append("\" fill=\"").append(bg).append("\"/>");
        sb.append("<image x=\"").append(num(x)).append("\" y=\"").append(num(y))
                .append("\" width=\"").append(num(w)).append("\" height=\"").append(num(h))
                .append("\" xlink:href=\"").append(uri).append("\" href=\"").append(uri).append("\"/>");
    }

    private String dataUri(BufferedImage logo) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            ImageIO.write(logo, "PNG", out);
        } catch (IOException e) {
            throw new QrGenerationException("logo", e);
        }
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
    }

    private void rect(StringBuilder sb, int x, int y, int w, int h, String fill) {
        sb.append("<rect x=\"").append(x).append("\" y=\"").append(y)
                .append("\" width=\"").append(w).append("\" height=\"").append(h)
                .append("\" fill=\"").append(fill).append("\"/>");
    }

    private void roundedRect(StringBuilder sb, int x, int y, int w, int h, double r, String fill) {
        sb.append("<rect x=\"").append(x).append("\" y=\"").append(y)
                .append("\" width=\"").append(w).append("\" height=\"").append(h)
                .append("\" rx=\"").append(num(r)).append("\" fill=\"").append(fill).append("\"/>");
    }

    private String color(String hex, String def) {
        return (hex == null || hex.isBlank()) ? def : hex;
    }

    private String num(double v) {
        if (v == Math.floor(v) && !Double.isInfinite(v)) {
            return String.valueOf((long) v);
        }
        return String.format(Locale.ROOT, "%.2f", v);
    }
}
