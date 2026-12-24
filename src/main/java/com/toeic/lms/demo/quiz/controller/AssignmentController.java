package com.toeic.lms.demo.quiz.controller;

import com.toeic.lms.demo.common.security.CurrentUser;
import com.toeic.lms.demo.quiz.dto.AssignQuizRequest;
import com.toeic.lms.demo.quiz.dto.AssignmentResponse;
import com.toeic.lms.demo.quiz.dto.StudentAssignmentView;
import com.toeic.lms.demo.quiz.service.AssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final CurrentUser currentUser;

    @PostMapping("/quizzes/{quizId}/assign")
    @PreAuthorize("hasRole('TEACHER')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Giáo viên giao quiz cho một lớp của mình. Giao lại cho cùng lớp trả 409")
    public AssignmentResponse assign(@PathVariable Long quizId, @Valid @RequestBody AssignQuizRequest request) {
        return assignmentService.assign(currentUser.teacherId(), quizId, request);
    }

    @GetMapping("/me/assignments")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Học sinh xem các quiz đã giao cho lớp mình")
    public List<StudentAssignmentView> myAssignments() {
        return assignmentService.listForClass(currentUser.student().classId());
    }
}
