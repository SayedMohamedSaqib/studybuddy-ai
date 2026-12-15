package com.studybuddy.auth;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.studybuddy.shared.error.ApiException;
import org.junit.jupiter.api.Test;

class PasswordPolicyTest {

    @Test
    void acceptsLettersAndDigits() {
        assertThatCode(() -> PasswordPolicy.check("study2026", "levin@example.com")).doesNotThrowAnyException();
    }

    @Test
    void rejectsShortPasswords() {
        assertThatThrownBy(() -> PasswordPolicy.check("ab12", "a@b.com"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("8 to 72");
    }

    @Test
    void rejectsPasswordsWithoutDigits() {
        assertThatThrownBy(() -> PasswordPolicy.check("onlyletters", "a@b.com"))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void rejectsTheEmailAsPassword() {
        assertThatThrownBy(() -> PasswordPolicy.check("Levin1@x.com", "levin1@x.com"))
                .isInstanceOf(ApiException.class);
    }
}
