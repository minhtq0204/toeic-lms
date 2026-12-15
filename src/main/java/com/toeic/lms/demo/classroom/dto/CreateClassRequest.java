package com.toeic.lms.demo.classroom.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateClassRequest(
        @NotBlank(message = "không được để trống") @Size(max = 100, message = "tối đa 100 ký tự") String name) {
}
