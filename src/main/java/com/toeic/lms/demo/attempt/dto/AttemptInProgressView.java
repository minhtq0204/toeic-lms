package com.toeic.lms.demo.attempt.dto;

import com.toeic.lms.demo.attempt.entity.AttemptStatus;
import com.toeic.lms.demo.quiz.dto.QuestionStudentView;

import java.time.Instant;
import java.util.List;

/** Bài đang làm: câu hỏi dạng QuestionStudentView, không có correctIndex. */
public record AttemptInProgressView(Long attemptId, Long quizId, String quizTitle, AttemptStatus status,
                                    Instant startedAt, List<QuestionStudentView> questions) implements AttemptView {
}
