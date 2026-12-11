package com.cjuol.shortlink.link;

import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

@Component
public class LogoCodec {

    private static final int MAX_LOGO_BYTES = 512 * 1024;

    public byte[] decode(String logoBase64) {
        if (logoBase64 == null || logoBase64.isBlank()) {
            return null;
        }
        String base64 = logoBase64;
        int comma = base64.indexOf(',');
        if (comma >= 0) {
            base64 = base64.substring(comma + 1);
        }
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(base64.trim());
        } catch (IllegalArgumentException e) {
            throw new InvalidLogoException("logo is not valid base64");
        }
        if (bytes.length == 0) {
            return null;
        }
        if (bytes.length > MAX_LOGO_BYTES) {
            throw new InvalidLogoException("logo is too large (max 512 KB)");
        }
        try {
            if (ImageIO.read(new ByteArrayInputStream(bytes)) == null) {
                throw new InvalidLogoException("logo is not a valid image");
            }
        } catch (IOException e) {
            throw new InvalidLogoException("logo is not a valid image");
        }
        return bytes;
    }
}
