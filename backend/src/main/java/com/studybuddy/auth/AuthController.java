package com.studybuddy.auth;

import java.time.Duration;

import com.studybuddy.auth.dto.AuthDtos.AuthResponse;
import com.studybuddy.auth.dto.AuthDtos.ChangePasswordRequest;
import com.studybuddy.auth.dto.AuthDtos.LoginRequest;
import com.studybuddy.auth.dto.AuthDtos.MeResponse;
import com.studybuddy.auth.dto.AuthDtos.SignupRequest;
import com.studybuddy.shared.config.AppProperties;
import com.studybuddy.shared.error.ApiException;
import com.studybuddy.shared.security.CurrentUser;
import com.studybuddy.shared.security.RateLimiter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    static final String REFRESH_COOKIE = "sb_refresh";
    private static final String COOKIE_PATH = "/api/v1/auth";
    private static final String CSRF_HEADER = "X-CSRF-Guard";

    private final AuthService auth;
    private final RateLimiter rateLimiter;
    private final AppProperties props;

    public AuthController(AuthService auth, RateLimiter rateLimiter, AppProperties props) {
        this.auth = auth;
        this.rateLimiter = rateLimiter;
        this.props = props;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        rateLimiter.check("login", request.getRemoteAddr(), 10, Duration.ofMinutes(1));
        return withSession(HttpStatus.OK, auth.login(body, userAgent(request), request.getRemoteAddr()));
    }

    /** Student self-sign-up with a class join code. */
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest body, HttpServletRequest request) {
        rateLimiter.check("signup", request.getRemoteAddr(), 5, Duration.ofMinutes(1));
        return withSession(HttpStatus.CREATED, auth.signup(body, userAgent(request), request.getRemoteAddr()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            @RequestHeader(name = CSRF_HEADER, required = false) String csrfGuard,
            HttpServletRequest request) {
        requireCsrfGuard(csrfGuard);
        try {
            return withSession(HttpStatus.OK, auth.refresh(refreshToken, userAgent(request), request.getRemoteAddr()));
        } catch (ApiException e) {
            // Clear a dead cookie so the browser stops sending it.
            return ResponseEntity.status(e.getStatus())
                    .header(HttpHeaders.SET_COOKIE, clearCookie().toString())
                    .build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            @RequestHeader(name = CSRF_HEADER, required = false) String csrfGuard) {
        requireCsrfGuard(csrfGuard);
        auth.logout(refreshToken);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, clearCookie().toString())
                .build();
    }

    @GetMapping("/me")
    public MeResponse me(CurrentUser me) {
        return auth.me(me);
    }

    @PostMapping("/change-password")
    public ResponseEntity<AuthResponse> changePassword(CurrentUser me, @Valid @RequestBody ChangePasswordRequest body,
                                                       HttpServletRequest request) {
        return withSession(HttpStatus.OK, auth.changePassword(me, body, userAgent(request), request.getRemoteAddr()));
    }

    // ---------- helpers ----------

    private ResponseEntity<AuthResponse> withSession(HttpStatus status, AuthService.Session session) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, refreshCookie(session.refreshToken()).toString())
                .body(session.body());
    }

    private ResponseCookie refreshCookie(String value) {
        return baseCookie(value).maxAge(props.jwt().refreshTtl()).build();
    }

    private ResponseCookie clearCookie() {
        return baseCookie("").maxAge(0).build();
    }

    /**
     * Production: web and API are on different sites, so the cookie must be SameSite=None; Secure.
     * Local (http://localhost): Secure off and SameSite=Lax, which works because both run on localhost.
     */
    private ResponseCookie.ResponseCookieBuilder baseCookie(String value) {
        boolean secure = props.auth().cookieSecure();
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite(secure ? "None" : "Lax")
                .path(COOKIE_PATH);
    }

    private static void requireCsrfGuard(String value) {
        if (!"1".equals(value)) {
            throw ApiException.forbidden("CSRF_GUARD_MISSING", "Missing X-CSRF-Guard header");
        }
    }

    private static String userAgent(HttpServletRequest request) {
        return request.getHeader(HttpHeaders.USER_AGENT);
    }
}
