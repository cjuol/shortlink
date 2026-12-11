package com.cjuol.shortlink.qr;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QrRendererTest {

    private final QrEncoder encoder = new QrEncoder();
    private final SvgQrRenderer renderer = new SvgQrRenderer();
    private final QrDecoder decoder = new QrDecoder();

    @Test
    void allStylesWithoutLogoDecodeSameUrl() throws Exception {
        String[] urls = {
                "http://localhost:8080/A",
                "http://shortlink.cjuol.es/AbC1234",
                "https://a-very-long-subdomain.example.com/AbC1234"
        };
        for (String url : urls) {
            for (QrStyle style : QrStyle.values()) {
                String svg = renderer.render(encoder.encode(url), style, null, "#000000", "#ffffff");
                assertEquals(url, decoder.decode(svg), "style=" + style + " url=" + url);
            }
        }
    }

    @Test
    void stylesWithLogoDecodeSameUrl() throws Exception {
        String url = "http://shortlink.cjuol.es/AbC1234";
        BufferedImage[] logos = {logo(true), logo(false)};
        for (QrStyle style : new QrStyle[]{QrStyle.MARCA, QrStyle.ARTISTICO}) {
            for (BufferedImage lg : logos) {
                String svg = renderer.render(encoder.encode(url), style, lg, "#1f9d56", "#ffffff");
                assertEquals(url, decoder.decode(svg), "style=" + style);
            }
        }
    }

    @Test
    void generateExamples() throws Exception {
        String url = "http://shortlink.cjuol.es/AbC1234";
        BufferedImage lg = logo(true);
        Path dir = Path.of("target", "qr-examples");
        Files.createDirectories(dir);
        for (QrStyle style : QrStyle.values()) {
            BufferedImage logo = (style == QrStyle.CLASSIC) ? null : lg;
            String svg = renderer.render(encoder.encode(url), style, logo, "#1f9d56", "#ffffff");
            String name = style.name().toLowerCase();
            Files.writeString(dir.resolve("qr-" + name + ".svg"), svg);
            ImageIO.write(decoder.rasterize(svg), "PNG", dir.resolve("qr-" + name + ".png").toFile());
        }
        assertNotNull(decoder.decode(renderer.render(encoder.encode(url), QrStyle.ARTISTICO, lg, "#1f9d56", "#ffffff")));
        assertTrue(Files.exists(dir.resolve("qr-classic.png")));
        assertTrue(Files.exists(dir.resolve("qr-artistico.png")));
    }

    @Test
    void artisticoUsesImageColorsNotUserColors() throws Exception {
        String url = "http://shortlink.cjuol.es/AbC1234";
        BufferedImage redLogo = solidLogo(new Color(200, 30, 30));
        String svg = renderer.render(encoder.encode(url), QrStyle.ARTISTICO, redLogo, "#1f9d56", "#0a0e0c");
        assertFalse(svg.contains("#1f9d56"), "el artístico no debe usar el color del usuario");
        assertFalse(svg.contains("#0a0e0c"), "el artístico no debe usar el fondo del usuario");
        assertTrue(svg.contains("#C81E1E"), "el artístico debe usar el color de la imagen");
        assertEquals(url, decoder.decode(svg));
    }

    private BufferedImage solidLogo(Color c) {
        BufferedImage img = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(c);
        g.fillRect(0, 0, 200, 200);
        g.dispose();
        return img;
    }

    private BufferedImage logo(boolean light) {
        BufferedImage img = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(light ? Color.WHITE : Color.BLACK);
        g.fillRect(0, 0, 200, 200);
        g.setColor(light ? Color.BLACK : Color.WHITE);
        g.fillOval(40, 40, 120, 120);
        g.dispose();
        return img;
    }
}
