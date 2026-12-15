package com.toeic.lms.demo.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "không được để trống") @Email(message = "sai định dạng") @Size(max = 255) String email,
        @NotBlank(message = "không được để trống") @Size(min = 8, max = 72, message = "phải từ 8 đến 72 ký tự") String password,
        @NotBlank(message = "không được để trống") @Size(max = 100, message = "tối đa 100 ký tự") String fullName) {
}
