package com.cjuol.shortlink.link;

import com.cjuol.shortlink.qr.QrStyle;
import com.cjuol.shortlink.qr.QrValidationResult;
import com.cjuol.shortlink.qr.QrValidationService;
import com.cjuol.shortlink.qr.QrVariant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.SecureRandom;

@Service
public class LinkService {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 7;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final LinkRepository linkRepository;
    private final LogoCodec logoCodec;
    private final QrValidationService qrValidation;
    private final String baseUrl;

    public LinkService(LinkRepository linkRepository, LogoCodec logoCodec,
                       QrValidationService qrValidation,
                       @Value("${app.base-url:http://localhost:8080}") String baseUrl) {
        this.linkRepository = linkRepository;
        this.logoCodec = logoCodec;
        this.qrValidation = qrValidation;
        this.baseUrl = baseUrl;
    }

    @Transactional
    public Link create(String longUrl, String logoBase64, String fgColor, String bgColor, String style) {
        byte[] logo = logoCodec.decode(logoBase64);
        String code = generateUniqueCode();
        String shortUrl = baseUrl + "/" + code;

        QrValidationResult result = qrValidation.validate(
                shortUrl, QrStyle.from(style), decodeLogo(logo), fgColor, bgColor);

        String variant = result.variant() == QrVariant.CONSERVATIVE ? "conservative" : null;
        return linkRepository.save(new Link(code, longUrl, logo, fgColor, bgColor, style, variant, result.valid()));
    }

    @Transactional(readOnly = true)
    public Link resolve(String shortCode) {
        return linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortLinkNotFoundException(shortCode));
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
