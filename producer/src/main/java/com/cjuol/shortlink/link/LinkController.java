package com.cjuol.shortlink.link;

import com.cjuol.shortlink.auth.UserPrincipal;
import com.cjuol.shortlink.event.ClickEvent;
import com.cjuol.shortlink.event.ClickPublisher;
import com.cjuol.shortlink.user.User;
import com.cjuol.shortlink.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.Instant;
import java.util.List;

@RestController
public class LinkController {

    private final LinkService linkService;
    private final ClickPublisher clickPublisher;
    private final UserRepository userRepository;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public LinkController(LinkService linkService, ClickPublisher clickPublisher, UserRepository userRepository) {
        this.linkService = linkService;
        this.clickPublisher = clickPublisher;
        this.userRepository = userRepository;
    }

    @PostMapping("/api/links")
    public ResponseEntity<LinkResponse> create(@Valid @RequestBody CreateLinkRequest request,
                                               @AuthenticationPrincipal UserPrincipal principal) {
        Link link = linkService.create(request.url(), request.logo(), request.fgColor(),
                request.bgColor(), request.style(), currentUser(principal));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(link));
    }

    @GetMapping("/api/links")
    public List<LinkSummary> list(@AuthenticationPrincipal UserPrincipal principal) {
        return linkService.listLinks(currentUser(principal));
    }

    @PatchMapping("/api/links/{shortCode:[A-Za-z0-9]{7}}")
    public ResponseEntity<LinkResponse> update(@PathVariable String shortCode,
                                               @Valid @RequestBody UpdateLinkRequest request,
                                               @AuthenticationPrincipal UserPrincipal principal) {
        Link link = linkService.updateDestination(shortCode, request.url(), currentUser(principal));
        return ResponseEntity.ok(toResponse(link));
    }

    @DeleteMapping("/api/links/{shortCode:[A-Za-z0-9]{7}}")
    public ResponseEntity<Void> delete(@PathVariable String shortCode,
                                       @AuthenticationPrincipal UserPrincipal principal) {
        linkService.delete(shortCode, currentUser(principal));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{shortCode:[A-Za-z0-9]{7}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode, HttpServletRequest request) {
        Link link = linkService.resolve(shortCode);
        clickPublisher.publish(new ClickEvent(
                link.getShortCode(),
                Instant.now(),
                request.getHeader(HttpHeaders.REFERER),
                request.getHeader(HttpHeaders.USER_AGENT),
                clientIp(request)
        ));
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(link.getLongUrl()))
                .build();
    }

    private User currentUser(UserPrincipal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "authentication required");
        }
        return userRepository.findById(principal.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "user not found"));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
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
