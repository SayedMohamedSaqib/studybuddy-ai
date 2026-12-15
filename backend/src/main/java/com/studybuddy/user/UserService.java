package com.studybuddy.user;

import java.util.List;
import java.util.UUID;

import com.studybuddy.shared.error.ApiException;
import com.studybuddy.shared.security.Role;
import com.studybuddy.user.dto.UserDtos.UserSummary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Public API of the user module for reading users. Account changes live in the auth module. */
@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public User getInSchool(UUID userId, UUID schoolId) {
        return users.findById(userId)
                .filter(u -> u.getSchoolId().equals(schoolId))
                .orElseThrow(() -> ApiException.notFound("User"));
    }

    public List<UserSummary> listTeachers(UUID schoolId) {
        return users.findBySchoolIdAndRoleOrderByFullNameAsc(schoolId, Role.TEACHER).stream()
                .map(UserSummary::from)
                .toList();
    }
}
