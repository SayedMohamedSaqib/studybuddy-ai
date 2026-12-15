package com.studybuddy.user;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.studybuddy.shared.security.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, UUID> {

    @Query("select u from User u where lower(u.email) = lower(:email)")
    Optional<User> findByEmail(@Param("email") String email);

    @Query("select count(u) > 0 from User u where lower(u.email) = lower(:email)")
    boolean emailExists(@Param("email") String email);

    boolean existsByRole(Role role);

    List<User> findBySchoolIdAndRoleOrderByFullNameAsc(UUID schoolId, Role role);
}
