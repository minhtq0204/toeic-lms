package com.toeic.lms.demo.quiz.dto;

import java.time.Instant;

/** Một bài được giao, nhìn từ phía học sinh (GET /api/me/assignments). */
public record StudentAssignmentView(Long assignmentId, Long quizId, String quizTitle,
                                    Instant assignedAt, Instant dueAt) {
}
