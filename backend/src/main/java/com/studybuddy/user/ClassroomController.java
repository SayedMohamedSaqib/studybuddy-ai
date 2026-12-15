package com.studybuddy.user;

import java.util.List;
import java.util.UUID;

import com.studybuddy.shared.security.CurrentUser;
import com.studybuddy.user.dto.UserDtos.ClassroomResponse;
import com.studybuddy.user.dto.UserDtos.RegenerateJoinCodeRequest;
import com.studybuddy.user.dto.UserDtos.StudentResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Classrooms")
@RestController
@RequestMapping("/api/v1/classrooms")
public class ClassroomController {

    private final ClassroomService classrooms;

    public ClassroomController(ClassroomService classrooms) {
        this.classrooms = classrooms;
    }

    /** Classes I teach (with join codes) or am enrolled in (without). */
    @GetMapping
    public List<ClassroomResponse> mine(CurrentUser me) {
        return classrooms.myClassrooms(me);
    }

    @GetMapping("/{id}/students")
    public List<StudentResponse> students(CurrentUser me, @PathVariable UUID id) {
        return classrooms.students(me, id);
    }

    @PostMapping("/{id}/join-code")
    public ClassroomResponse regenerateJoinCode(CurrentUser me, @PathVariable UUID id,
                                                @Valid @RequestBody(required = false) RegenerateJoinCodeRequest body) {
        return classrooms.regenerateJoinCode(me, id, body == null ? null : body.validForDays());
    }

    @DeleteMapping("/{id}/students/{studentId}")
    public ResponseEntity<Void> removeStudent(CurrentUser me, @PathVariable UUID id, @PathVariable UUID studentId) {
        classrooms.removeStudent(me, id, studentId);
        return ResponseEntity.noContent().build();
    }
}
