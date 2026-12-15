package com.studybuddy.auth;

import java.util.List;
import java.util.UUID;

import com.studybuddy.auth.dto.AuthDtos.CreateTeacherRequest;
import com.studybuddy.auth.dto.AuthDtos.CreatedAccountResponse;
import com.studybuddy.auth.dto.AuthDtos.TemporaryPasswordResponse;
import com.studybuddy.auth.dto.AuthDtos.UpdateUserStatusRequest;
import com.studybuddy.shared.security.CurrentUser;
import com.studybuddy.user.UserService;
import com.studybuddy.user.dto.UserDtos.UserSummary;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Everything under /api/v1/admin/** is ADMIN-only (SecurityConfig). */
@Tag(name = "Admin: accounts")
@RestController
@RequestMapping("/api/v1/admin")
public class AdminAccountController {

    private final AuthService auth;
    private final UserService users;

    public AdminAccountController(AuthService auth, UserService users) {
        this.auth = auth;
        this.users = users;
    }

    @GetMapping("/teachers")
    public List<UserSummary> teachers(CurrentUser admin) {
        return users.listTeachers(admin.schoolId());
    }

    /** Returns a one-time temporary password; the teacher must change it at first login. */
    @PostMapping("/teachers")
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedAccountResponse createTeacher(CurrentUser admin, @Valid @RequestBody CreateTeacherRequest body) {
        return auth.createTeacher(admin, body);
    }

    @PostMapping("/users/{id}/reset-password")
    public TemporaryPasswordResponse resetPassword(CurrentUser admin, @PathVariable UUID id) {
        return new TemporaryPasswordResponse(auth.resetPassword(admin, id));
    }

    @PatchMapping("/users/{id}")
    public UserSummary setStatus(CurrentUser admin, @PathVariable UUID id,
                                 @Valid @RequestBody UpdateUserStatusRequest body) {
        return auth.setStatus(admin, id, body.status());
    }
}
