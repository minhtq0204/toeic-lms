package com.toeic.lms.demo.quiz.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/**
 * Body của POST /api/quizzes/{id}/assign.
 * Ví dụ: {"classroomId": 1, "dueAt": "2026-12-31T17:00:00Z"}. dueAt bỏ trống = không có hạn.
 */
public record AssignQuizRequest(
        @NotNull(message = "không được để trống")
        Long classroomId,

        @Future(message = "hạn nộp phải ở tương lai")
        Instant dueAt) {
}
