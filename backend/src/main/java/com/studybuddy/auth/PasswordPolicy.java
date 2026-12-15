package com.studybuddy.auth;

import com.studybuddy.shared.error.ApiException;

/** 8–72 characters (BCrypt's limit), at least one letter and one digit, not the email. */
public final class PasswordPolicy {

    private PasswordPolicy() {
    }

    public static void check(String password, String email) {
        if (password == null || password.length() < 8 || password.length() > 72) {
            throw weak("Password must be 8 to 72 characters long");
        }
        boolean hasLetter = password.chars().anyMatch(Character::isLetter);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw weak("Password must contain at least one letter and one number");
        }
        if (email != null && password.equalsIgnoreCase(email.trim())) {
            throw weak("Password must not be your email address");
        }
    }

    private static ApiException weak(String message) {
        return ApiException.badRequest("WEAK_PASSWORD", message);
    }
}
