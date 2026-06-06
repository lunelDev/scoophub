package com.scoophub.backend.domain.auth;

import com.scoophub.backend.domain.user.Role;
import com.scoophub.backend.domain.user.User;
import com.scoophub.backend.domain.user.UserRepository;
import com.scoophub.backend.global.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static com.scoophub.backend.domain.auth.AuthDto.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Value("${app.jwt.refresh-cookie-name:refresh_token}")
    private String refreshTokenCookieName;

    @Value("${app.jwt.refresh-token-exp-days:14}")
    private int refreshExpDays;

    // ---------------------------
    // Signup
    // ---------------------------
    @PostMapping("/signup")
    public TokenResponse signup(@RequestBody SignupRequest req, HttpServletResponse response) {

        if (req.email() == null || req.email().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "EMAIL_REQUIRED");
        }
        if (req.password() == null || req.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PASSWORD_REQUIRED");
        }

        Optional<User> existed = userRepository.findByEmail(req.email());
        if (existed.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS");
        }

        User user = User.create(
                req.email(),
                passwordEncoder.encode(req.password()),
                Role.USER
        );

        userRepository.save(user);


        String accessToken = jwtService.issueAccessToken(user.getId(), user.getEmail(), user.getRole());

        // Refresh Token 발급 + 쿠키 세팅
        var issued = refreshTokenService.issue(user.getId());
        setRefreshCookie(response, issued.rawToken());

        return new TokenResponse(accessToken);
    }

    // ---------------------------
    // Login
    // ---------------------------
    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest req, HttpServletResponse response) {

        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS"));

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
        }


        String accessToken = jwtService.issueAccessToken(user.getId(), user.getEmail(), user.getRole());

        // Refresh Token 발급 + 쿠키 세팅
        var issued = refreshTokenService.issue(user.getId());
        setRefreshCookie(response, issued.rawToken());

        return new TokenResponse(accessToken);
    }

    // ---------------------------
    // Refresh: 쿠키로 Access 재발급 + Refresh 회전
    // ---------------------------
    @PostMapping("/refresh")
    public TokenResponse refresh(
            @CookieValue(name = "${app.jwt.refresh-cookie-name:refresh_token}", required = false) String rawRefresh,
            HttpServletResponse response
    ) {
        if (rawRefresh == null || rawRefresh.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "NO_REFRESH");
        }

        var rotated = refreshTokenService.verifyAndRotate(rawRefresh);

        User user = userRepository.findById(rotated.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "NO_USER"));

        String accessToken = jwtService.issueAccessToken(user.getId(), user.getEmail(), user.getRole());

        // 새 refresh 쿠키로 갱신
        setRefreshCookie(response, rotated.newRawRefreshToken());

        return new TokenResponse(accessToken);
    }

    // ---------------------------
    // Utils
    // ---------------------------
    private void setRefreshCookie(HttpServletResponse response, String rawRefreshToken) {
        long maxAgeSeconds = 60L * 60 * 24 * refreshExpDays;

        ResponseCookie cookie = ResponseCookie.from(refreshTokenCookieName, rawRefreshToken)
                .httpOnly(true)
                .secure(false)      // 배포(HTTPS)에서는 true로 변경
                .sameSite("Lax")
                .path("/api/auth/refresh")
                .maxAge(maxAgeSeconds)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            @CookieValue(name = "${app.jwt.refresh-cookie-name:refresh_token}", required = false) String rawRefresh,
            HttpServletResponse response
    ) {
        // 쿠키가 없으면 이미 로그아웃 상태로 간주 (멱등)
        if (rawRefresh != null && !rawRefresh.isBlank()) {
            refreshTokenService.revoke(rawRefresh);
        }

        // refresh 쿠키 삭제
        ResponseCookie deleteCookie = ResponseCookie.from(refreshTokenCookieName, "")
                .httpOnly(true)
                .secure(false)      // 배포(HTTPS)에서는 true
                .sameSite("Lax")
                .path("/api/auth/refresh")  // 발급 때 path와 반드시 동일
                .maxAge(0)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, deleteCookie.toString());
    }

}
