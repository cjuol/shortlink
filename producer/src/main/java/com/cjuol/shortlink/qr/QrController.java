package com.cjuol.shortlink.qr;

import com.cjuol.shortlink.link.Link;
import com.cjuol.shortlink.link.LinkService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/links")
public class QrController {

    private final LinkService linkService;
    private final QrService qrService;
    private final String baseUrl;

    public QrController(LinkService linkService, QrService qrService,
                        @Value("${app.base-url:http://localhost:8080}") String baseUrl) {
        this.linkService = linkService;
        this.qrService = qrService;
        this.baseUrl = baseUrl;
    }

    @GetMapping("/{shortCode}/qr")
    public ResponseEntity<byte[]> qr(@PathVariable String shortCode) {
        Link link = linkService.resolve(shortCode);
        String shortUrl = baseUrl + "/" + link.getShortCode();
        byte[] png = qrService.png(shortUrl, link.getLogo(), link.getFgColor(), link.getBgColor());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + shortCode + ".png\"")
                .body(png);
    }
}
