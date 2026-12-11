package com.cjuol.shortlink.stats;

import com.cjuol.shortlink.auth.UserPrincipal;
import com.cjuol.shortlink.user.User;
import com.cjuol.shortlink.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/links")
public class StatsController {

    private final StatsService statsService;
    private final UserRepository userRepository;

    public StatsController(StatsService statsService, UserRepository userRepository) {
        this.statsService = statsService;
        this.userRepository = userRepository;
    }

    @GetMapping("/{shortCode}/stats")
    public ClickStats stats(@PathVariable String shortCode, @AuthenticationPrincipal UserPrincipal principal) {
        User owner = userRepository.findById(principal.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "user not found"));
        return statsService.statsFor(shortCode, owner);
    }
}
