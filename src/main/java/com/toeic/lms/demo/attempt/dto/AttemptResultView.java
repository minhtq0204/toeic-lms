package com.toeic.lms.demo.attempt.dto;

import com.toeic.lms.demo.attempt.entity.AttemptStatus;
import com.toeic.lms.demo.quiz.entity.QuestionType;

import java.time.Instant;
import java.util.List;

/** Bài đã nộp: điểm, và từng câu có đáp án đúng, lựa chọn của học sinh, đúng hay sai. */
public record AttemptResultView(Long attemptId, Long quizId, String quizTitle, AttemptStatus status,
                                Instant startedAt, Instant submittedAt, int score, int totalQuestions,
                                List<AnsweredQuestion> questions) implements AttemptView {

    /** chosenIndex = null nghĩa là học sinh bỏ trống câu này. */
    public record AnsweredQuestion(Long id, int position, QuestionType type, String prompt, List<String> options,
                                   int correctIndex, Integer chosenIndex, boolean isCorrect) {
    }
}
