package com.cjuol.shortlink.link;

import com.cjuol.shortlink.stats.ClickAggregateRepository;
import com.cjuol.shortlink.stats.ClickCountryRepository;
import com.cjuol.shortlink.stats.ClickDeviceRepository;
import com.cjuol.shortlink.stats.ClickHourRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public LinkService(LinkRepository linkRepository, LogoCodec logoCodec,
                       ClickAggregateRepository clickAggregateRepository,
                       ClickDeviceRepository clickDeviceRepository,
                       ClickHourRepository clickHourRepository,
                       ClickCountryRepository clickCountryRepository) {
        this.linkRepository = linkRepository;
        this.logoCodec = logoCodec;
        this.clickAggregateRepository = clickAggregateRepository;
        this.clickDeviceRepository = clickDeviceRepository;
        this.clickHourRepository = clickHourRepository;
        this.clickCountryRepository = clickCountryRepository;
    }

    @Transactional
    public Link create(String longUrl, String logoBase64, String fgColor, String bgColor) {
        byte[] logo = logoCodec.decode(logoBase64);
        String code = generateUniqueCode();
        return linkRepository.save(new Link(code, longUrl, logo, fgColor, bgColor));
    }

    @Transactional(readOnly = true)
    public Link resolve(String shortCode) {
        return linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortLinkNotFoundException(shortCode));
    }

    @Transactional(readOnly = true)
    public List<LinkSummary> listLinks() {
        return linkRepository.listLinksWithClicks().stream()
                .map(row -> new LinkSummary(
                        (String) row[0],
                        (String) row[1],
                        baseUrl + "/" + row[0],
                        (Instant) row[2],
                        (long) row[3]))
                .toList();
    }

    @Transactional
    public Link updateDestination(String shortCode, String newUrl) {
        Link link = resolve(shortCode);
        link.setLongUrl(newUrl);
        return linkRepository.save(link);
    }

    @Transactional
    public void delete(String shortCode) {
        Link link = resolve(shortCode);
        clickAggregateRepository.deleteByShortCode(shortCode);
        clickDeviceRepository.deleteByShortCode(shortCode);
        clickHourRepository.deleteByShortCode(shortCode);
        clickCountryRepository.deleteByShortCode(shortCode);
        linkRepository.delete(link);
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
