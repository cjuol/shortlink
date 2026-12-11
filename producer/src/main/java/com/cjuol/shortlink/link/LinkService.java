package com.cjuol.shortlink.link;

import com.cjuol.shortlink.qr.QrStyle;
import com.cjuol.shortlink.qr.QrValidationResult;
import com.cjuol.shortlink.qr.QrValidationService;
import com.cjuol.shortlink.qr.QrVariant;
import com.cjuol.shortlink.stats.ClickAggregateRepository;
import com.cjuol.shortlink.stats.ClickCountryRepository;
import com.cjuol.shortlink.stats.ClickDeviceRepository;
import com.cjuol.shortlink.stats.ClickHourRepository;
import com.cjuol.shortlink.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;

@Service
public class LinkService {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 7;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final LinkRepository linkRepository;
    private final LogoCodec logoCodec;
    private final ClickAggregateRepository clickAggregateRepository;
    private final ClickDeviceRepository clickDeviceRepository;
    private final ClickHourRepository clickHourRepository;
    private final ClickCountryRepository clickCountryRepository;
    private final QrValidationService qrValidation;
    private final String baseUrl;

    public LinkService(LinkRepository linkRepository, LogoCodec logoCodec,
                       ClickAggregateRepository clickAggregateRepository,
                       ClickDeviceRepository clickDeviceRepository,
                       ClickHourRepository clickHourRepository,
                       ClickCountryRepository clickCountryRepository,
                       QrValidationService qrValidation,
                       @Value("${app.base-url:http://localhost:8080}") String baseUrl) {
        this.linkRepository = linkRepository;
        this.logoCodec = logoCodec;
        this.clickAggregateRepository = clickAggregateRepository;
        this.clickDeviceRepository = clickDeviceRepository;
        this.clickHourRepository = clickHourRepository;
        this.clickCountryRepository = clickCountryRepository;
        this.qrValidation = qrValidation;
        this.baseUrl = baseUrl;
    }

    @Transactional
    public Link create(String longUrl, String logoBase64, String fgColor, String bgColor, String style, User owner) {
        byte[] logo = logoCodec.decode(logoBase64);
        String code = generateUniqueCode();
        String shortUrl = baseUrl + "/" + code;

        QrValidationResult result = qrValidation.validate(
                shortUrl, QrStyle.from(style), decodeLogo(logo), fgColor, bgColor);

        String variant = result.variant() == QrVariant.CONSERVATIVE ? "conservative" : null;
        Link link = new Link(code, longUrl, logo, fgColor, bgColor, style, variant, result.valid());
        link.setOwner(owner);
        return linkRepository.save(link);
    }

    @Transactional(readOnly = true)
    public Link resolve(String shortCode) {
        return linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortLinkNotFoundException(shortCode));
    }

    @Transactional(readOnly = true)
    public Link resolveOwned(String shortCode, User owner) {
        Link link = resolve(shortCode);
        if (link.getOwner() == null || !link.getOwner().getId().equals(owner.getId())) {
            throw new ShortLinkNotFoundException(shortCode);
        }
        return link;
    }

    @Transactional(readOnly = true)
    public List<LinkSummary> listLinks(User owner) {
        return linkRepository.listLinksByOwner(owner.getId()).stream()
                .map(row -> new LinkSummary(
                        (String) row[0],
                        (String) row[1],
                        baseUrl + "/" + row[0],
                        (Instant) row[2],
                        (long) row[3]))
                .toList();
    }

    @Transactional
    public Link updateDestination(String shortCode, String newUrl, User owner) {
        Link link = resolveOwned(shortCode, owner);
        link.setLongUrl(newUrl);
        return linkRepository.save(link);
    }

    @Transactional
    public void delete(String shortCode, User owner) {
        Link link = resolveOwned(shortCode, owner);
        clickAggregateRepository.deleteByShortCode(shortCode);
        clickDeviceRepository.deleteByShortCode(shortCode);
        clickHourRepository.deleteByShortCode(shortCode);
        clickCountryRepository.deleteByShortCode(shortCode);
        linkRepository.delete(link);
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
