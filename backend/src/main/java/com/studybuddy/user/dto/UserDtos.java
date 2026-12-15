package com.studybuddy.user.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.studybuddy.shared.security.Role;
import com.studybuddy.user.Classroom;
import com.studybuddy.user.User;
import com.studybuddy.user.UserStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Request/response shapes of the user module. Entities never leave the API, only these. */
public final class UserDtos {

    private UserDtos() {
    }

    public record UserSummary(UUID id, String email, String fullName, Role role, UserStatus status,
                              boolean mustChangePassword, Instant lastLoginAt, Instant createdAt) {
        public static UserSummary from(User u) {
            return new UserSummary(u.getId(), u.getEmail(), u.getFullName(), u.getRole(), u.getStatus(),
                    u.isMustChangePassword(), u.getLastLoginAt(), u.getCreatedAt());
        }
    }

    public record PersonSummary(UUID id, String fullName, String email) {
        public static PersonSummary from(User u) {
            return new PersonSummary(u.getId(), u.getFullName(), u.getEmail());
        }
    }

    public record ClassroomSummary(UUID id, String name, int grade, String academicYear) {
        public static ClassroomSummary from(Classroom c) {
            return new ClassroomSummary(c.getId(), c.getName(), c.getGrade(), c.getAcademicYear());
        }
    }

    /** joinCode is null for students: only teachers and admins may see it. */
    public record ClassroomResponse(UUID id, String name, int grade, String academicYear,
                                    String joinCode, Instant joinCodeExpiresAt,
                                    List<PersonSummary> teachers, long studentCount) {
    }

    public record StudentResponse(UUID id, String fullName, String email, Instant joinedAt, Instant lastLoginAt) {
    }

    public record CreateClassroomRequest(
            @NotBlank @Size(max = 50) String name,
            @NotNull @Min(1) @Max(12) Integer grade,
            @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}", message = "must look like 2026-27") String academicYear,
            List<UUID> teacherIds) {
    }

    public record SetTeachersRequest(@NotNull List<UUID> teacherIds) {
    }

    public record RegenerateJoinCodeRequest(@Min(1) @Max(365) Integer validForDays) {
    }
}
