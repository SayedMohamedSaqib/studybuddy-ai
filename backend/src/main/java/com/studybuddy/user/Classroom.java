package com.studybuddy.user;

import java.time.Instant;
import java.util.UUID;

import com.studybuddy.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "classrooms")
public class Classroom extends BaseEntity {

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "grade", nullable = false)
    private Short grade;

    @Column(name = "academic_year", nullable = false)
    private String academicYear;

    @Column(name = "join_code", nullable = false, unique = true)
    private String joinCode;

    @Column(name = "join_code_expires_at")
    private Instant joinCodeExpiresAt;

    @Column(name = "archived_at")
    private Instant archivedAt;

    protected Classroom() {
        // for JPA
    }

    public static Classroom create(UUID schoolId, String name, int grade, String academicYear, String joinCode) {
        Classroom c = new Classroom();
        c.schoolId = schoolId;
        c.name = name.trim();
        c.grade = (short) grade;
        c.academicYear = academicYear.trim();
        c.joinCode = joinCode;
        return c;
    }

    public boolean acceptsJoinCodeAt(Instant now) {
        return archivedAt == null && (joinCodeExpiresAt == null || joinCodeExpiresAt.isAfter(now));
    }

    public void regenerateJoinCode(String newCode, Instant expiresAt) {
        this.joinCode = newCode;
        this.joinCodeExpiresAt = expiresAt;
    }

    public UUID getSchoolId() {
        return schoolId;
    }

    public String getName() {
        return name;
    }

    public int getGrade() {
        return grade;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public String getJoinCode() {
        return joinCode;
    }

    public Instant getJoinCodeExpiresAt() {
        return joinCodeExpiresAt;
    }

    public Instant getArchivedAt() {
        return archivedAt;
    }
}
