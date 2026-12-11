package com.cjuol.shortlink.qr;

import com.cjuol.shortlink.link.Link;
import com.cjuol.shortlink.link.LinkService;
import com.cjuol.shortlink.link.LogoCodec;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/links")
public class QrController {

    private static final MediaType SVG = MediaType.valueOf("image/svg+xml");

    private final LinkService linkService;
    private final QrService qrService;
    private final LogoCodec logoCodec;
    private final String baseUrl;

    public QrController(LinkService linkService, QrService qrService, LogoCodec logoCodec,
                        @Value("${app.base-url:http://localhost:8080}") String baseUrl) {
        this.linkService = linkService;
        this.qrService = qrService;
        this.logoCodec = logoCodec;
        this.baseUrl = baseUrl;
    }

    @GetMapping("/{shortCode}/qr")
    public ResponseEntity<String> qr(@PathVariable String shortCode) {
        Link link = linkService.resolve(shortCode);
        String shortUrl = baseUrl + "/" + link.getShortCode();
        QrVariant variant = "conservative".equals(link.getQrVariant())
                ? QrVariant.CONSERVATIVE : QrVariant.FULL;
        String svg = qrService.svg(shortUrl, QrStyle.from(link.getStyle()),
                link.getLogo(), link.getFgColor(), link.getBgColor(), variant);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, SVG.toString())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + shortCode + ".svg\"")
                .body(svg);
    }

    @PostMapping("/qr-preview")
    public ResponseEntity<String> preview(@Valid @RequestBody QrPreviewRequest request) {
        byte[] logo = logoCodec.decode(request.logo());
        String svg = qrService.svg(request.data(), QrStyle.from(request.style()),
                logo, request.fgColor(), request.bgColor(), QrVariant.FULL);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, SVG.toString())
                .body(svg);
    }
}
