package com.toeic.lms.demo.attempt.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Body của POST /api/attempts/{id}/submit.
 * Ví dụ: {"answers": [{"questionId": 11, "chosenIndex": 2}, {"questionId": 12, "chosenIndex": 0}]}
 * Câu nào không có trong answers được tính là bỏ trống (sai).
 */
public record SubmitAttemptRequest(
        @NotNull(message = "không được để trống")
        List<@Valid @NotNull Answer> answers) {

    public record Answer(
            @NotNull(message = "không được để trống")
            Long questionId,

            @NotNull(message = "không được để trống")
            @Min(value = 0, message = "phải từ 0 đến 3")
            @Max(value = 3, message = "phải từ 0 đến 3")
            Integer chosenIndex) {
    }
}
