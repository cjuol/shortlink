package com.cjuol.shortlink.qr;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class QrValidationServiceTest {

    private static final String URL = "http://shortlink.cjuol.es/AbC1234";

    private final QrEncoder encoder = new QrEncoder();
    private final SvgQrRenderer renderer = new SvgQrRenderer();

    @Test
    void fullDesignWorks() {
        QrDecoder decoder = mock(QrDecoder.class);
        when(decoder.decode(anyString())).thenReturn(URL);
        QrValidationService svc = new QrValidationService(encoder, renderer, decoder);

        QrValidationResult r = svc.validate(URL, QrStyle.ARTISTICO, logo(), "#000000", "#ffffff");

        assertTrue(r.valid());
        assertEquals(QrVariant.FULL, r.variant());
    }

    @Test
    void onlyConservativeVariantWorks() {
        QrDecoder decoder = mock(QrDecoder.class);
        // full fails (null), conservative succeeds (URL)
        when(decoder.decode(anyString())).thenReturn(null, URL);
        QrValidationService svc = new QrValidationService(encoder, renderer, decoder);

        QrValidationResult r = svc.validate(URL, QrStyle.ARTISTICO, logo(), "#000000", "#ffffff");

        assertTrue(r.valid());
        assertEquals(QrVariant.CONSERVATIVE, r.variant());
    }

    @Test
    void neitherVariantWorks() {
        QrDecoder decoder = mock(QrDecoder.class);
        when(decoder.decode(anyString())).thenReturn(null);
        QrValidationService svc = new QrValidationService(encoder, renderer, decoder);

        QrValidationResult r = svc.validate(URL, QrStyle.ARTISTICO, logo(), "#000000", "#ffffff");

        assertFalse(r.valid());
        assertNull(r.variant());
    }

    @Test
    void realFullDesignDecodes() {
        // Integración: la variante completa decodifica de verdad con un logo real.
        QrValidationService svc = new QrValidationService(encoder, renderer, new QrDecoder());
        QrValidationResult r = svc.validate(URL, QrStyle.ARTISTICO, logo(), "#000000", "#ffffff");
        assertTrue(r.valid());
        assertEquals(QrVariant.FULL, r.variant());
    }

    private BufferedImage logo() {
        BufferedImage img = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 200, 200);
        g.setColor(Color.BLACK);
        g.fillOval(40, 40, 120, 120);
        g.dispose();
        return img;
    }
}
