package com.studybuddy.user;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/** Links a user (teacher or student) to a classroom. A student can change class each year. */
@Entity
@Table(name = "classroom_members")
public class ClassroomMember {

    @EmbeddedId
    private Key id;

    @Enumerated(EnumType.STRING)
    @Column(name = "member_role", nullable = false)
    private MemberRole memberRole;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;

    protected ClassroomMember() {
        // for JPA
    }

    public ClassroomMember(UUID classroomId, UUID userId, MemberRole memberRole, Instant joinedAt) {
        this.id = new Key(classroomId, userId);
        this.memberRole = memberRole;
        this.joinedAt = joinedAt;
    }

    public UUID getClassroomId() {
        return id.getClassroomId();
    }

    public UUID getUserId() {
        return id.getUserId();
    }

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    @Embeddable
    public static class Key implements Serializable {

        @Column(name = "classroom_id", nullable = false)
        private UUID classroomId;

        @Column(name = "user_id", nullable = false)
        private UUID userId;

        protected Key() {
        }

        public Key(UUID classroomId, UUID userId) {
            this.classroomId = classroomId;
            this.userId = userId;
        }

        public UUID getClassroomId() {
            return classroomId;
        }

        public UUID getUserId() {
            return userId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Key k)) return false;
            return Objects.equals(classroomId, k.classroomId) && Objects.equals(userId, k.userId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(classroomId, userId);
        }
    }
}
