package com.cjuol.shortlink.link;

import com.cjuol.shortlink.event.ClickEvent;
import com.cjuol.shortlink.event.ClickPublisher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.Instant;

@RestController
public class LinkController {

    private final LinkService linkService;
    private final ClickPublisher clickPublisher;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public LinkController(LinkService linkService, ClickPublisher clickPublisher) {
        this.linkService = linkService;
        this.clickPublisher = clickPublisher;
    }

    @PostMapping("/api/links")
    public ResponseEntity<LinkResponse> create(@Valid @RequestBody CreateLinkRequest request) {
        Link link = linkService.create(request.url(), request.logo(), request.fgColor(), request.bgColor(), request.style());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(link));
    }

    @GetMapping("/{shortCode:[A-Za-z0-9]{7}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode, HttpServletRequest request) {
        Link link = linkService.resolve(shortCode);
        clickPublisher.publish(new ClickEvent(
                link.getShortCode(),
                Instant.now(),
                request.getHeader(HttpHeaders.REFERER),
                request.getHeader(HttpHeaders.USER_AGENT)
        ));
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(link.getLongUrl()))
                .build();
    }

    private LinkResponse toResponse(Link link) {
        return new LinkResponse(link.getShortCode(), link.getLongUrl(),
                baseUrl + "/" + link.getShortCode(),
                baseUrl + "/api/links/" + link.getShortCode() + "/qr",
                qrStatus(link),
                link.getCreatedAt());
    }

    private String qrStatus(Link link) {
        if (!link.isQrValid()) {
            return "invalid";
        }
        return "conservative".equals(link.getQrVariant()) ? "conservative" : "ok";
    }
}
