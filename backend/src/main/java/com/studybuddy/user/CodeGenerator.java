package com.studybuddy.user;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

/** Random join codes and temporary passwords, without look-alike characters (0/O, 1/I/L). */
@Component
public class CodeGenerator {

    private static final String JOIN_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final String LETTERS = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKMNPQRSTUVWXYZ";
    private static final String DIGITS = "23456789";

    private final SecureRandom random = new SecureRandom();

    public String joinCode() {
        return pick(JOIN_ALPHABET, 8);
    }

    /** 10 characters: 7 letters + 3 digits, shuffled. Meets the password policy. */
    public String temporaryPassword() {
        char[] chars = (pick(LETTERS, 7) + pick(DIGITS, 3)).toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char tmp = chars[i];
            chars[i] = chars[j];
            chars[j] = tmp;
        }
        return new String(chars);
    }

    private String pick(String alphabet, int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        return sb.toString();
    }
}
