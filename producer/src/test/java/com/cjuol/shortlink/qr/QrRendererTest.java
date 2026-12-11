package com.cjuol.shortlink.qr;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.LuminanceSource;
import com.google.zxing.ReaderException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.PNGTranscoder;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QrRendererTest {

    private final QrEncoder encoder = new QrEncoder();
    private final SvgQrRenderer renderer = new SvgQrRenderer();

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
                assertEquals(url, decode(rasterize(svg)), "style=" + style + " url=" + url);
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
                assertEquals(url, decode(rasterize(svg)), "style=" + style);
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
            ImageIO.write(rasterize(svg), "PNG", dir.resolve("qr-" + name + ".png").toFile());
        }
        assertTrue(Files.exists(dir.resolve("qr-classic.png")));
        assertTrue(Files.exists(dir.resolve("qr-artistico.png")));
    }

    private BufferedImage rasterize(String svg) throws Exception {
        PNGTranscoder transcoder = new PNGTranscoder();
        TranscoderInput input = new TranscoderInput(new StringReader(svg));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        transcoder.transcode(input, new TranscoderOutput(out));
        return ImageIO.read(new ByteArrayInputStream(out.toByteArray()));
    }

    private String decode(BufferedImage img) {
        LuminanceSource source = new BufferedImageLuminanceSource(img);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
        EnumMap<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        try {
            return new QRCodeReader().decode(bitmap, hints).getText();
        } catch (ReaderException e) {
            hints.put(DecodeHintType.PURE_BARCODE, Boolean.TRUE);
            try {
                return new QRCodeReader().decode(bitmap, hints).getText();
            } catch (ReaderException e2) {
                throw new AssertionError("could not decode QR", e2);
            }
        }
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
