package com.studybuddy.user;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClassroomMemberRepository extends JpaRepository<ClassroomMember, ClassroomMember.Key> {

    @Query("select m from ClassroomMember m where m.id.userId = :userId")
    List<ClassroomMember> findByUser(@Param("userId") UUID userId);

    @Query("select m from ClassroomMember m where m.id.classroomId = :classroomId and m.memberRole = :role")
    List<ClassroomMember> findByClassroomAndRole(@Param("classroomId") UUID classroomId,
                                                 @Param("role") MemberRole role);

    @Query("select count(m) from ClassroomMember m where m.id.classroomId = :classroomId and m.memberRole = :role")
    long countByClassroomAndRole(@Param("classroomId") UUID classroomId, @Param("role") MemberRole role);

    @Query("select count(m) > 0 from ClassroomMember m "
            + "where m.id.classroomId = :classroomId and m.id.userId = :userId and m.memberRole = :role")
    boolean isMember(@Param("classroomId") UUID classroomId, @Param("userId") UUID userId,
                     @Param("role") MemberRole role);

    @Modifying
    @Query("delete from ClassroomMember m where m.id.classroomId = :classroomId and m.memberRole = :role")
    int deleteByClassroomAndRole(@Param("classroomId") UUID classroomId, @Param("role") MemberRole role);

    @Modifying
    @Query("delete from ClassroomMember m where m.id.classroomId = :classroomId and m.id.userId = :userId")
    int deleteMember(@Param("classroomId") UUID classroomId, @Param("userId") UUID userId);
}
