package com.studybuddy.shared.config;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * All custom settings under the "studybuddy" prefix in application*.yml.
 * Values come from environment variables in production (see .env.example).
 */
@ConfigurationProperties(prefix = "studybuddy")
public record AppProperties(
        UUID defaultSchoolId,
        Jwt jwt,
        Cors cors,
        Auth auth,
        Admin admin) {

    public record Jwt(String secret, String issuer, Duration accessTtl, Duration refreshTtl) {}

    public record Cors(List<String> allowedOrigins) {}

    public record Auth(boolean cookieSecure, int maxFailedLogins, Duration lockDuration) {}

    public record Admin(String email, String password, String fullName) {}
}
