package com.studybuddy.auth.dto;

import java.util.List;
import java.util.UUID;

import com.studybuddy.shared.security.Role;
import com.studybuddy.user.UserStatus;
import com.studybuddy.user.dto.UserDtos.ClassroomSummary;
import com.studybuddy.user.dto.UserDtos.UserSummary;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 72) String password) {
    }

    public record SignupRequest(
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 72) String password,
            @NotBlank @Size(max = 20) String joinCode) {
    }

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(max = 72) String newPassword) {
    }

    public record MeResponse(UUID id, String email, String fullName, Role role,
                             boolean mustChangePassword, List<ClassroomSummary> classrooms) {
    }

    /** Body of login / signup / refresh. The refresh token travels only in the httpOnly cookie. */
    public record AuthResponse(String accessToken, long expiresIn, MeResponse user) {
    }

    public record CreateTeacherRequest(
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Email @Size(max = 254) String email) {
    }

    /** The temporary password is shown once to the admin, who passes it to the teacher. */
    public record CreatedAccountResponse(UserSummary user, String temporaryPassword) {
    }

    public record TemporaryPasswordResponse(String temporaryPassword) {
    }

    public record UpdateUserStatusRequest(@NotNull UserStatus status) {
    }
}
