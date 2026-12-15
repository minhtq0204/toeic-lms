package com.toeic.lms.demo.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "không được để trống") String email,
        @NotBlank(message = "không được để trống") String password) {
}
