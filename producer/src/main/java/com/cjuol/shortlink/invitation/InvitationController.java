package com.cjuol.shortlink.invitation;

import com.cjuol.shortlink.auth.UserPrincipal;
import com.cjuol.shortlink.user.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/invites")
public class InvitationController {

    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @PostMapping
    public ResponseEntity<InvitationResponse> create(@AuthenticationPrincipal UserPrincipal principal) {
        requireAdmin(principal);
        Invitation invite = invitationService.create();
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(invite));
    }

    @GetMapping
    public List<InvitationResponse> list(@AuthenticationPrincipal UserPrincipal principal) {
        requireAdmin(principal);
        return invitationService.list().stream().map(this::toResponse).toList();
    }

    private void requireAdmin(UserPrincipal principal) {
        if (principal == null || principal.role() != UserRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "admin only");
        }
    }

    private InvitationResponse toResponse(Invitation invite) {
        return new InvitationResponse(invite.getCode(), invite.isUsed(), invite.getUsedBy(), invite.getCreatedAt());
    }
}
