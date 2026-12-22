package com.toeic.lms.demo.quiz.dto;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Body của PUT /api/quizzes/{id}/questions/{qid}: giáo viên sửa nội dung câu hỏi.
 * Phải có đúng 4 đáp án (không trùng nhau, kiểm tra ở service) và correctIndex từ 0 đến 3.
 */
public record UpdateQuestionRequest(
        @NotBlank(message = "không được để trống")
        @Size(max = 600, message = "tối đa 600 ký tự")
        String prompt,

        @NotNull(message = "không được để trống")
        @Size(min = 4, max = 4, message = "phải có đúng 4 đáp án")
        List<@NotBlank(message = "đáp án không được để trống") @Size(max = 255) String> options,

        @NotNull(message = "không được để trống")
        @Min(value = 0, message = "phải từ 0 đến 3")
        @Max(value = 3, message = "phải từ 0 đến 3")
        Integer correctIndex) {
}
