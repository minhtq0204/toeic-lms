package com.toeic.lms.demo.classroom.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body của PUT /api/classes/{id}.
 * Hiện tại chỉ cho đổi tên lớp. Mã tham gia (joinCode) không được đổi để học sinh cũ vẫn vào được.
 */
public record UpdateClassRequest(
        @NotBlank(message = "không được để trống")
        @Size(max = 100, message = "tối đa 100 ký tự")
        String name) {
}
