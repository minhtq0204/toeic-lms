package com.toeic.lms.demo.quiz.dto;

import com.toeic.lms.demo.quiz.entity.QuestionType;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Body của POST /api/vocab-lists/{id}/quizzes.
 * Ví dụ: {"title": "Unit 1 - Quiz", "questionCount": 10, "types": ["WORD_TO_MEANING", "CLOZE"]}
 */
public record CreateQuizRequest(
        @NotBlank(message = "không được để trống")
        @Size(max = 150, message = "tối đa 150 ký tự")
        String title,

        @NotNull(message = "không được để trống")
        @Min(value = 1, message = "ít nhất 1 câu")
        @Max(value = 100, message = "tối đa 100 câu")
        Integer questionCount,

        @NotEmpty(message = "chọn ít nhất một dạng câu hỏi")
        List<@NotNull QuestionType> types) {
}
