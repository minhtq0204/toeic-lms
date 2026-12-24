package com.toeic.lms.demo.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body của POST /api/auth/student-join. Ví dụ: {"joinCode": "PTV97S", "displayName": "Nguyễn An"} */
public record StudentJoinRequest(
        @NotBlank(message = "không được để trống")
        @Size(min = 6, max = 6, message = "mã lớp gồm 6 ký tự")
        String joinCode,

        @NotBlank(message = "không được để trống")
        @Size(max = 100, message = "tối đa 100 ký tự")
        String displayName) {
}
