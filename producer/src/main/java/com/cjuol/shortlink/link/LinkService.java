package com.cjuol.shortlink.link;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class LinkService {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 7;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_LOGO_BYTES = 512 * 1024;

    private final LinkRepository linkRepository;

    public LinkService(LinkRepository linkRepository) {
        this.linkRepository = linkRepository;
    }

    @Transactional
    public Link create(String longUrl, String logoBase64, String fgColor, String bgColor) {
        byte[] logo = decodeAndValidateLogo(logoBase64);
        String code = generateUniqueCode();
        return linkRepository.save(new Link(code, longUrl, logo, fgColor, bgColor));
    }

    @Transactional(readOnly = true)
    public Link resolve(String shortCode) {
        return linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortLinkNotFoundException(shortCode));
    }

    private byte[] decodeAndValidateLogo(String logoBase64) {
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

    private String generateUniqueCode() {
        String code;
        do {
            code = generateCode();
        } while (linkRepository.existsByShortCode(code));
        return code;
    }

    private String generateCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
