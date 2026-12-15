package com.studybuddy.user;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.studybuddy.shared.error.ApiException;
import com.studybuddy.shared.security.CurrentUser;
import com.studybuddy.shared.security.Role;
import com.studybuddy.user.dto.UserDtos.ClassroomResponse;
import com.studybuddy.user.dto.UserDtos.ClassroomSummary;
import com.studybuddy.user.dto.UserDtos.CreateClassroomRequest;
import com.studybuddy.user.dto.UserDtos.PersonSummary;
import com.studybuddy.user.dto.UserDtos.StudentResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Classrooms, their members and join codes. Every method checks who is asking. */
@Service
@Transactional
public class ClassroomService {

    private final ClassroomRepository classrooms;
    private final ClassroomMemberRepository members;
    private final UserRepository users;
    private final CodeGenerator codes;
    private final Clock clock;

    public ClassroomService(ClassroomRepository classrooms, ClassroomMemberRepository members,
                            UserRepository users, CodeGenerator codes, Clock clock) {
        this.classrooms = classrooms;
        this.members = members;
        this.users = users;
        this.codes = codes;
        this.clock = clock;
    }

    // ---------- admin ----------

    public ClassroomResponse create(CurrentUser admin, CreateClassroomRequest req) {
        Classroom c = classrooms.save(Classroom.create(
                admin.schoolId(), req.name(), req.grade(), req.academicYear(), uniqueJoinCode()));
        if (req.teacherIds() != null && !req.teacherIds().isEmpty()) {
            addTeachers(admin, c, req.teacherIds());
        }
        return toResponse(c, true);
    }

    @Transactional(readOnly = true)
    public List<ClassroomResponse> listForSchool(CurrentUser admin) {
        return classrooms.findBySchoolIdAndArchivedAtIsNullOrderByGradeAscNameAsc(admin.schoolId()).stream()
                .map(c -> toResponse(c, true))
                .toList();
    }

    public ClassroomResponse setTeachers(CurrentUser admin, UUID classroomId, List<UUID> teacherIds) {
        Classroom c = getInSchool(classroomId, admin.schoolId());
        members.deleteByClassroomAndRole(c.getId(), MemberRole.TEACHER);
        members.flush();
        addTeachers(admin, c, teacherIds);
        return toResponse(c, true);
    }

    // ---------- teachers & students ----------

    @Transactional(readOnly = true)
    public List<ClassroomResponse> myClassrooms(CurrentUser me) {
        if (me.isAdmin()) {
            return listForSchool(me);
        }
        List<UUID> ids = members.findByUser(me.id()).stream().map(ClassroomMember::getClassroomId).toList();
        return classrooms.findAllById(ids).stream()
                .filter(c -> c.getArchivedAt() == null)
                .sorted(Comparator.comparing(Classroom::getGrade).thenComparing(Classroom::getName))
                .map(c -> toResponse(c, me.isTeacher()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> students(CurrentUser me, UUID classroomId) {
        Classroom c = getManageable(me, classroomId);
        List<ClassroomMember> studentLinks = members.findByClassroomAndRole(c.getId(), MemberRole.STUDENT);
        Map<UUID, User> byId = users.findAllById(studentLinks.stream().map(ClassroomMember::getUserId).toList())
                .stream().collect(Collectors.toMap(User::getId, Function.identity()));
        return studentLinks.stream()
                .filter(m -> byId.containsKey(m.getUserId()))
                .map(m -> {
                    User u = byId.get(m.getUserId());
                    return new StudentResponse(u.getId(), u.getFullName(), u.getEmail(), m.getJoinedAt(), u.getLastLoginAt());
                })
                .sorted(Comparator.comparing(StudentResponse::fullName))
                .toList();
    }

    public ClassroomResponse regenerateJoinCode(CurrentUser me, UUID classroomId, Integer validForDays) {
        Classroom c = getManageable(me, classroomId);
        Instant expires = validForDays == null ? null : clock.instant().plus(Duration.ofDays(validForDays));
        c.regenerateJoinCode(uniqueJoinCode(), expires);
        return toResponse(c, true);
    }

    public void removeStudent(CurrentUser me, UUID classroomId, UUID studentId) {
        Classroom c = getManageable(me, classroomId);
        if (members.deleteMember(c.getId(), studentId) == 0) {
            throw ApiException.notFound("Student in this class");
        }
    }

    // ---------- used by the auth module ----------

    /** Finds the class for a sign-up join code, or fails with INVALID_JOIN_CODE. */
    @Transactional(readOnly = true)
    public Classroom findJoinable(String joinCode) {
        String code = joinCode == null ? "" : joinCode.trim().toUpperCase();
        return classrooms.findByJoinCode(code)
                .filter(c -> c.acceptsJoinCodeAt(clock.instant()))
                .orElseThrow(() -> ApiException.unprocessable("INVALID_JOIN_CODE",
                        "That class code is not valid. Check it with your teacher."));
    }

    public void addStudent(UUID classroomId, UUID studentId) {
        members.save(new ClassroomMember(classroomId, studentId, MemberRole.STUDENT, clock.instant()));
    }

    @Transactional(readOnly = true)
    public List<ClassroomSummary> classroomsOf(UUID userId) {
        List<UUID> ids = members.findByUser(userId).stream().map(ClassroomMember::getClassroomId).toList();
        return classrooms.findAllById(ids).stream()
                .filter(c -> c.getArchivedAt() == null)
                .map(ClassroomSummary::from)
                .toList();
    }

    // ---------- helpers ----------

    private Classroom getInSchool(UUID classroomId, UUID schoolId) {
        return classrooms.findById(classroomId)
                .filter(c -> c.getSchoolId().equals(schoolId))
                .orElseThrow(() -> ApiException.notFound("Classroom"));
    }

    /** Admins can manage any class in their school; teachers only classes they teach. */
    private Classroom getManageable(CurrentUser me, UUID classroomId) {
        Classroom c = getInSchool(classroomId, me.schoolId());
        if (me.isAdmin()) {
            return c;
        }
        if (me.isTeacher() && members.isMember(c.getId(), me.id(), MemberRole.TEACHER)) {
            return c;
        }
        throw ApiException.forbidden("FORBIDDEN", "You don't teach this class");
    }

    private void addTeachers(CurrentUser admin, Classroom c, Collection<UUID> teacherIds) {
        List<User> teachers = users.findAllById(new HashSet<>(teacherIds));
        if (teachers.size() != new HashSet<>(teacherIds).size()) {
            throw ApiException.badRequest("UNKNOWN_TEACHER", "One or more teachers were not found");
        }
        Instant now = clock.instant();
        for (User t : teachers) {
            if (t.getRole() != Role.TEACHER || !t.getSchoolId().equals(admin.schoolId())) {
                throw ApiException.badRequest("NOT_A_TEACHER", t.getFullName() + " is not a teacher in this school");
            }
            members.save(new ClassroomMember(c.getId(), t.getId(), MemberRole.TEACHER, now));
        }
    }

    private String uniqueJoinCode() {
        for (int i = 0; i < 10; i++) {
            String code = codes.joinCode();
            if (!classrooms.existsByJoinCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("Could not generate a unique join code");
    }

    private ClassroomResponse toResponse(Classroom c, boolean includeJoinCode) {
        List<UUID> teacherIds = members.findByClassroomAndRole(c.getId(), MemberRole.TEACHER).stream()
                .map(ClassroomMember::getUserId).toList();
        List<PersonSummary> teachers = users.findAllById(teacherIds).stream()
                .map(PersonSummary::from)
                .sorted(Comparator.comparing(PersonSummary::fullName))
                .toList();
        long studentCount = members.countByClassroomAndRole(c.getId(), MemberRole.STUDENT);
        return new ClassroomResponse(c.getId(), c.getName(), c.getGrade(), c.getAcademicYear(),
                includeJoinCode ? c.getJoinCode() : null,
                includeJoinCode ? c.getJoinCodeExpiresAt() : null,
                teachers, studentCount);
    }
}
