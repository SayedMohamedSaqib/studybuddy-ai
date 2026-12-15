package com.studybuddy.auth;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.studybuddy.auth.dto.AuthDtos.AuthResponse;
import com.studybuddy.auth.dto.AuthDtos.ChangePasswordRequest;
import com.studybuddy.auth.dto.AuthDtos.CreateTeacherRequest;
import com.studybuddy.auth.dto.AuthDtos.CreatedAccountResponse;
import com.studybuddy.auth.dto.AuthDtos.LoginRequest;
import com.studybuddy.auth.dto.AuthDtos.MeResponse;
import com.studybuddy.auth.dto.AuthDtos.SignupRequest;
import com.studybuddy.shared.config.AppProperties;
import com.studybuddy.shared.error.ApiException;
import com.studybuddy.shared.security.CurrentUser;
import com.studybuddy.shared.security.Role;
import com.studybuddy.user.Classroom;
import com.studybuddy.user.ClassroomService;
import com.studybuddy.user.CodeGenerator;
import com.studybuddy.user.User;
import com.studybuddy.user.UserRepository;
import com.studybuddy.user.UserService;
import com.studybuddy.user.UserStatus;
import com.studybuddy.user.dto.UserDtos.UserSummary;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Sign-up, login, sessions and every change to someone's credentials. */
@Service
public class AuthService {

    private final UserRepository users;
    private final UserService userService;
    private final ClassroomService classrooms;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final CodeGenerator codes;
    private final AppProperties props;
    private final Clock clock;

    /** Used when the email doesn't exist, so "no such user" takes as long as "wrong password". */
    private final String dummyHash;

    public AuthService(UserRepository users, UserService userService, ClassroomService classrooms,
                       PasswordEncoder encoder, TokenService tokens, CodeGenerator codes,
                       AppProperties props, Clock clock) {
        this.users = users;
        this.userService = userService;
        this.classrooms = classrooms;
        this.encoder = encoder;
        this.tokens = tokens;
        this.codes = codes;
        this.props = props;
        this.clock = clock;
        this.dummyHash = encoder.encode("not-a-real-password-1");
    }

    /** Result of anything that starts a session: the JSON body plus the raw refresh token for the cookie. */
    public record Session(AuthResponse body, String refreshToken) {}

    // ---------- public endpoints ----------

    @Transactional(noRollbackFor = ApiException.class) // keep failed-attempt counters even though we throw
    public Session login(LoginRequest req, String userAgent, String ip) {
        Instant now = clock.instant();
        User user = users.findByEmail(req.email().trim()).orElse(null);
        if (user == null) {
            encoder.matches(req.password(), dummyHash);
            throw invalidCredentials();
        }
        if (user.isLockedAt(now)) {
            throw ApiException.locked("Too many failed attempts. Try again in a few minutes.");
        }
        if (!encoder.matches(req.password(), user.getPasswordHash())) {
            user.recordFailedLogin(now, props.auth().maxFailedLogins(), props.auth().lockDuration());
            throw invalidCredentials();
        }
        if (!user.isActive()) {
            throw ApiException.forbidden("ACCOUNT_DISABLED", "This account is disabled. Please contact your school.");
        }
        user.recordSuccessfulLogin(now);
        return startSession(user, UUID.randomUUID(), userAgent, ip);
    }

    @Transactional
    public Session signup(SignupRequest req, String userAgent, String ip) {
        PasswordPolicy.check(req.password(), req.email());
        if (users.emailExists(req.email().trim())) {
            throw ApiException.conflict("EMAIL_TAKEN", "An account with this email already exists");
        }
        Classroom classroom = classrooms.findJoinable(req.joinCode());
        User student = users.save(User.create(classroom.getSchoolId(), req.email(),
                encoder.encode(req.password()), req.fullName(), Role.STUDENT, false));
        classrooms.addStudent(classroom.getId(), student.getId());
        student.recordSuccessfulLogin(clock.instant());
        return startSession(student, UUID.randomUUID(), userAgent, ip);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public Session refresh(String rawRefreshToken, String userAgent, String ip) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw ApiException.unauthorized("NO_SESSION", "Please sign in");
        }
        TokenService.Rotation rotation = tokens.rotate(rawRefreshToken, userAgent, ip);
        User user = users.findById(rotation.userId())
                .orElseThrow(() -> ApiException.unauthorized("NO_SESSION", "Please sign in"));
        if (!user.isActive()) {
            tokens.revokeAllForUser(user.getId());
            throw ApiException.forbidden("ACCOUNT_DISABLED", "This account is disabled. Please contact your school.");
        }
        return new Session(new AuthResponse(tokens.issueAccessToken(user), tokens.accessTokenSeconds(), me(user)),
                rotation.newRefreshToken());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            tokens.revoke(rawRefreshToken);
        }
    }

    // ---------- signed-in user ----------

    @Transactional(readOnly = true)
    public MeResponse me(CurrentUser current) {
        return me(userService.getInSchool(current.id(), current.schoolId()));
    }

    /** Ends every other session and starts a fresh one, so the user stays signed in here. */
    @Transactional
    public Session changePassword(CurrentUser current, ChangePasswordRequest req, String userAgent, String ip) {
        User user = userService.getInSchool(current.id(), current.schoolId());
        if (!encoder.matches(req.currentPassword(), user.getPasswordHash())) {
            // 400, not 401: a 401 would make the web app think the session expired.
            throw ApiException.badRequest("WRONG_PASSWORD", "Your current password is not correct");
        }
        PasswordPolicy.check(req.newPassword(), user.getEmail());
        if (encoder.matches(req.newPassword(), user.getPasswordHash())) {
            throw ApiException.badRequest("SAME_PASSWORD", "Choose a password you haven't used here");
        }
        user.changePassword(encoder.encode(req.newPassword()));
        tokens.revokeAllForUser(user.getId());
        return startSession(user, UUID.randomUUID(), userAgent, ip);
    }

    // ---------- admin ----------

    @Transactional
    public CreatedAccountResponse createTeacher(CurrentUser admin, CreateTeacherRequest req) {
        if (users.emailExists(req.email().trim())) {
            throw ApiException.conflict("EMAIL_TAKEN", "An account with this email already exists");
        }
        String temporary = codes.temporaryPassword();
        User teacher = users.save(User.create(admin.schoolId(), req.email(), encoder.encode(temporary),
                req.fullName(), Role.TEACHER, true));
        return new CreatedAccountResponse(UserSummary.from(teacher), temporary);
    }

    @Transactional
    public String resetPassword(CurrentUser admin, UUID userId) {
        User user = userService.getInSchool(userId, admin.schoolId());
        String temporary = codes.temporaryPassword();
        user.resetPassword(encoder.encode(temporary));
        tokens.revokeAllForUser(user.getId());
        return temporary;
    }

    @Transactional
    public UserSummary setStatus(CurrentUser admin, UUID userId, UserStatus status) {
        if (admin.id().equals(userId)) {
            throw ApiException.badRequest("CANNOT_CHANGE_SELF", "You can't disable your own account");
        }
        User user = userService.getInSchool(userId, admin.schoolId());
        user.setStatus(status);
        if (status == UserStatus.DISABLED) {
            tokens.revokeAllForUser(user.getId());
        }
        return UserSummary.from(user);
    }

    // ---------- helpers ----------

    private Session startSession(User user, UUID familyId, String userAgent, String ip) {
        String refresh = tokens.createRefreshToken(user.getId(), familyId, userAgent, ip);
        AuthResponse body = new AuthResponse(tokens.issueAccessToken(user), tokens.accessTokenSeconds(), me(user));
        return new Session(body, refresh);
    }

    private MeResponse me(User user) {
        return new MeResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole(),
                user.isMustChangePassword(), classrooms.classroomsOf(user.getId()));
    }

    private static ApiException invalidCredentials() {
        return ApiException.unauthorized("INVALID_CREDENTIALS", "Email or password is incorrect");
    }
}
