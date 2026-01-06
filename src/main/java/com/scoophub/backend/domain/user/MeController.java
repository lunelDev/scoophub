package com.scoophub.backend.domain.user;

import com.scoophub.backend.global.security.AuthPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
public class MeController {

    public record MeResponse(Long userId, String email, String role) {}

    @GetMapping("/api/me")
    public MeResponse me(@AuthenticationPrincipal AuthPrincipal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
        }
        return new MeResponse(principal.userId(), principal.email(), principal.role().name());
    }
}
