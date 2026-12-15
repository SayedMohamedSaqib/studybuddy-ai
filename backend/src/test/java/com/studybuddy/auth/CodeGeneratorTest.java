package com.studybuddy.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.studybuddy.user.CodeGenerator;
import org.junit.jupiter.api.RepeatedTest;

class CodeGeneratorTest {

    private final CodeGenerator codes = new CodeGenerator();

    @RepeatedTest(50)
    void joinCodesAreEightUnambiguousCharacters() {
        assertThat(codes.joinCode()).matches("[ABCDEFGHJKMNPQRSTUVWXYZ23456789]{8}");
    }

    @RepeatedTest(50)
    void temporaryPasswordsPassThePasswordPolicy() {
        String password = codes.temporaryPassword();
        assertThat(password).hasSize(10);
        assertThatCode(() -> PasswordPolicy.check(password, "teacher@example.com")).doesNotThrowAnyException();
    }
}
