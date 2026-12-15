package com.studybuddy.user;

import java.util.List;
import java.util.UUID;

import com.studybuddy.shared.security.CurrentUser;
import com.studybuddy.user.dto.UserDtos.ClassroomResponse;
import com.studybuddy.user.dto.UserDtos.CreateClassroomRequest;
import com.studybuddy.user.dto.UserDtos.SetTeachersRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Everything under /api/v1/admin/** is ADMIN-only (SecurityConfig). */
@Tag(name = "Admin: classrooms")
@RestController
@RequestMapping("/api/v1/admin/classrooms")
public class AdminClassroomController {

    private final ClassroomService classrooms;

    public AdminClassroomController(ClassroomService classrooms) {
        this.classrooms = classrooms;
    }

    @GetMapping
    public List<ClassroomResponse> list(CurrentUser admin) {
        return classrooms.listForSchool(admin);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClassroomResponse create(CurrentUser admin, @Valid @RequestBody CreateClassroomRequest body) {
        return classrooms.create(admin, body);
    }

    @PutMapping("/{id}/teachers")
    public ClassroomResponse setTeachers(CurrentUser admin, @PathVariable UUID id,
                                         @Valid @RequestBody SetTeachersRequest body) {
        return classrooms.setTeachers(admin, id, body.teacherIds());
    }
}
