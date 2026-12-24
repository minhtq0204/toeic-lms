package com.toeic.lms.demo.quiz.dto;

import com.toeic.lms.demo.quiz.entity.QuizAssignment;

import java.time.Instant;

public record AssignmentResponse(Long id, Long quizId, Long classroomId, Instant assignedAt, Instant dueAt) {

    public static AssignmentResponse from(QuizAssignment a) {
        return new AssignmentResponse(a.getId(), a.getQuizId(), a.getClassroomId(), a.getAssignedAt(), a.getDueAt());
    }
}
